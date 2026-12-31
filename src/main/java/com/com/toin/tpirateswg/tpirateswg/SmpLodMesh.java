package com.com.toin.tpirateswg.tpirateswg;

import java.nio.ByteBuffer;
import java.util.Arrays;
import org.lwjgl.system.MemoryUtil;

import static com.com.toin.tpirateswg.tpirateswg.SmpLod.N;
import static com.com.toin.tpirateswg.tpirateswg.SmpLod.TILE;

/**
 * Relevo distante com o minimo de faces. O custo da vista e o numero de cantos que a placa calcula, nao os pixels: por isso a cor
 * sai da face e vai para uma textura (um ponto por bloco), e tudo o que tem a mesma altura vira uma face so.
 */
final class SmpLodMesh {
    /** Lado, em pontos, do quadro de um pedaco no atlas: quatro partes de 64, uma por materia. */
    static final int PAGE = 2 * TILE, MIPS = 3;
    private static final int GROUND = 0, FLANK = 1, LEAF = 2, MISC = 3;
    /** Como o shader acha o ponto da textura: de cima, lado leste/oeste, lado norte/sul, materia lisa nos dois lados e no fundo. */
    private static final int FLAT = 0, EAST = 1, SOUTH = 2, PLAIN_EAST = 3, PLAIN_SOUTH = 4, PLAIN_FLAT = 5;
    private static final int ROCK = 0, TRUNK = 32;
    private static final int[] DX = {-1, 1, 0, 0}, DZ = {0, 0, -1, 1};

    private SmpLodMesh() {}

    /** O que cada nivel de qualidade desenha: lado da coluna, folga na altura do chao e da copa, e se ha vao sob a copa. */
    record Shape(int cell, int step, int leafStep, boolean trunks, boolean open) {}

    static void build(SmpLodClient.Faces o, SmpLodClient.Relief t, Shape shape) {
        int s = shape.cell, n = TILE / s;
        int[] top = new int[n * n], crown = new int[n * n], under = new int[n * n], base = new int[n * n];
        boolean[] shallow = new boolean[n * n];
        if (s < 4) refine(t, n, top, crown, under, base, shallow); else gather(t, n, top, crown, under, base, shallow);
        settle(top, n, shape.step);
        settle(crown, n, shape.leafStep);
        if (shape.open) settle(under, n, shape.leafStep);
        for (int k = 0; k < n * n; k++) {
            if (crown[k] <= 0) { crown[k] = under[k] = 0; continue; }
            if (!shape.open) { under[k] = top[k]; if (crown[k] <= top[k]) crown[k] = under[k] = 0; }
            else if (crown[k] < under[k]) crown[k] = under[k];
        }
        flat(o, n, s, top, 1, 4, FLAT, GROUND, 255);
        flat(o, n, s, crown, 1, 4, FLAT, LEAF, 255);
        if (shape.open) flat(o, n, s, under, 0, 5, FLAT, LEAF, 128);
        flat(o, n, s, base, 0, 5, PLAIN_FLAT, MISC, 128);
        if (shape.trunks) for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) trunk(o, n, s, i, j, top, crown, under);
        // Cada lado sai na ordem em que e visto: so olha para a face leste quem esta a leste, e a coluna mais a leste tapa as outras.
        for (int d = 0; d < 4; d++) for (int row = 0; row < n; row++) {
            int line = (d & 1) == 0 ? row : n - 1 - row;
            Run dirt = new Run(), rock = new Run(), leaf = new Run();
            for (int p = 0; p < n; p++) {
                int i = d < 2 ? line : p, j = d < 2 ? p : line, k = j * n + i, u = i + DX[d], v = j + DZ[d], q = v * n + u;
                boolean edge = u < 0 || v < 0 || u >= n || v >= n;
                int high = top[k] > 0 ? top[k] + 1 : 0, low = high, turf = high;
                if (high > 0) {
                    // Na borda do pedaco a saia esconde a emenda com o vizinho, que pode estar em outra qualidade.
                    low = edge ? base[k] > 0 ? base[k] : Math.max(0, top[k] - 14) : top[q] > 0 && base[q] <= base[k] ? Math.max(top[q] + 1, base[k]) : base[k];
                    // De longe o barranco baixo e so terra e o alto e so pedra: uma face em vez de duas.
                    turf = !shallow[k] ? low : s < 8 ? Math.max(low, top[k] - 4) : high - low > 9 ? high : low;
                    if (!edge && top[q] > 0 && base[q] > base[k]) side(o, d, line, p, p + 1, s, base[k], base[q], MISC);
                }
                dirt.next(o, d, line, p, s, turf, high, FLANK);
                rock.next(o, d, line, p, s, low, turf, MISC);
                boolean canopy = crown[k] > 0;
                int foot = !canopy ? 0 : edge || crown[q] == 0 || under[q] > under[k] + 3 ? under[k] : Math.max(under[k], crown[q] + 1);
                leaf.next(o, d, line, p, s, foot, canopy ? crown[k] + 1 : 0, LEAF);
            }
            dirt.next(o, d, line, n, s, 0, 0, FLANK);
            rock.next(o, d, line, n, s, 0, 0, MISC);
            leaf.next(o, d, line, n, s, 0, 0, LEAF);
        }
    }

    /** Cada coluna copia a altura da vizinha ja acertada se a diferenca couber na folga: saem patamares grandes, e nenhum erra mais que ela. */
    static void settle(int[] height, int n, int slack) {
        if (slack < 1) return;
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i, h = height[k];
            if (h <= 0 || h == 999) continue;
            int a = i > 0 ? height[k - 1] : 0, b = j > 0 ? height[k - n] : 0;
            if (a > 0 && a != 999 && Math.abs(a - h) <= slack && (b <= 0 || b == 999 || Math.abs(a - h) <= Math.abs(b - h))) height[k] = a;
            else if (b > 0 && b != 999 && Math.abs(b - h) <= slack) height[k] = b;
        }
    }

    /** Faixa de lados vizinhos com o mesmo pe e a mesma altura. */
    private static final class Run {
        int from, low, high;
        void next(SmpLodClient.Faces o, int d, int line, int p, int s, int lo, int hi, int slot) {
            if (lo >= hi) lo = hi = 0;
            if (lo == low && hi == high) return;
            if (high > low) side(o, d, line, from, p, s, low, high, slot);
            from = p;
            low = lo;
            high = hi;
        }
    }

    private static void side(SmpLodClient.Faces o, int d, int line, int from, int to, int s, int low, int high, int slot) {
        float k = (line + (d & 1)) * s;
        // A faixa de quatro pontos do atlas em que a altura passeia fica dentro da coluna dona da face.
        int strip = slot == MISC ? ROCK : line * s + (d & 1) * Math.max(0, s - 4) & ~3;
        side(o, d, k, from * s, to * s, low, high, slot == MISC ? d < 2 ? PLAIN_EAST : PLAIN_SOUTH : d < 2 ? EAST : SOUTH, slot, strip);
    }

    /** Lado d (0 oeste, 1 leste, 2 norte, 3 sul) no plano k, de a ate b. */
    private static void side(SmpLodClient.Faces o, int d, float k, float a, float b, float low, float high, int kind, int slot, int strip) {
        int light = d < 2 ? 184 : 214;
        switch (d) {
            case 0 -> o.quad(d, k, low, a, k, low, b, k, high, b, k, high, a, key(kind, slot, light, strip));
            case 1 -> o.quad(d, k, low, b, k, low, a, k, high, a, k, high, b, key(kind, slot, light, strip));
            case 2 -> o.quad(d, b, low, k, a, low, k, a, high, k, b, high, k, key(kind, slot, light, strip));
            default -> o.quad(d, a, low, k, b, low, k, b, high, k, a, high, k, key(kind, slot, light, strip));
        }
    }

    private static int key(int kind, int slot, int light, int strip) { return 255 << 24 | kind + 8 * slot << 16 | light << 8 | strip; }

    /** Retangulos de mesma altura, os maiores que couberem. */
    private static void flat(SmpLodClient.Faces o, int n, int s, int[] height, int add, int side, int kind, int slot, int light) {
        var used = new boolean[n * n];
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i, h = height[k];
            if (h <= 0 || used[k]) continue;
            int w = 1, l = 1;
            while (i + w < n && height[k + w] == h && !used[k + w]) w++;
            grow:
            while (j + l < n) {
                for (int a = 0; a < w; a++) if (height[k + l * n + a] != h || used[k + l * n + a]) break grow;
                l++;
            }
            for (int b = 0; b < l; b++) Arrays.fill(used, k + b * n, k + b * n + w, true);
            float x0 = i * s, x1 = (i + w) * s, z0 = j * s, z1 = (j + l) * s, y = h + add;
            if (side == 4) o.quad(4, x0, y, z0, x0, y, z1, x1, y, z1, x1, y, z0, key(kind, slot, light, 0));
            else o.quad(5, x0, y, z0, x1, y, z0, x1, y, z1, x0, y, z1, key(kind, slot, light, 0));
        }
    }

    /** Um tronco por copa, na celula mais alta dela: a folhagem nao flutua nem vira um pilar verde. */
    private static void trunk(SmpLodClient.Faces o, int n, int s, int i, int j, int[] top, int[] crown, int[] under) {
        int k = j * n + i, gap = under[k] - top[k];
        if (crown[k] == 0 || top[k] == 0 || gap <= 2 || gap >= 40) return;
        for (int d = 0; d < 4; d++) {
            int u = i + DX[d], v = j + DZ[d];
            if (u >= 0 && v >= 0 && u < n && v < n && (d % 2 == 0 ? crown[v * n + u] >= crown[k] : crown[v * n + u] > crown[k])) return;
        }
        float w = gap > 12 ? 2 : 1, x = i * s + (s - w) / 2, z = j * s + (s - w) / 2;
        for (int d = 0; d < 4; d++) side(o, d, d < 2 ? x + (d & 1) * w : z + (d & 1) * w, d < 2 ? z : x, d < 2 ? z + w : x + w, top[k] + 1, under[k], d < 2 ? PLAIN_EAST : PLAIN_SOUTH, MISC, TRUNK);
    }

    private static void gather(SmpLodClient.Relief t, int n, int[] top, int[] crown, int[] under, int[] base, boolean[] shallow) {
        int group = N / n;
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i, sum = 0, count = 0, leaves = 0, soil = 0;
            under[k] = base[k] = 999;
            for (int b = 0; b < group; b++) for (int a = 0; a < group; a++) {
                int q = (j * group + b) * N + i * group + a, h = SmpLod.lift(t.top()[q]), c = SmpLod.lift(t.crown()[q]);
                if (h > 0) { sum += h; count++; soil += t.flank()[q] >>> 24 & 1; base[k] = Math.min(base[k], SmpLod.lift(t.base()[q])); }
                if (c > 0) { leaves++; crown[k] = Math.max(crown[k], c); under[k] = Math.min(under[k], SmpLod.lift(t.under()[q])); }
            }
            // Uma coluna so de quatro nao engrossa a costa nem a copa.
            if (count * 2 >= group * group) top[k] = Math.max(1, sum / count);
            if (leaves * 2 < group * group) crown[k] = 0;
            if (base[k] == 999) base[k] = 0;
            shallow[k] = soil * 2 >= Math.max(1, count);
        }
    }

    /** Colunas de 2 blocos: a ladeira sobe de um em um, como a de verdade, e a copa perde os cantos. */
    private static void refine(SmpLodClient.Relief t, int n, int[] top, int[] crown, int[] under, int[] base, boolean[] shallow) {
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i, x = i >> 1, z = j >> 1, q = z * N + x, sx = (i & 1) * 2 - 1, sz = (j & 1) * 2 - 1, h = SmpLod.lift(t.top()[q]);
            if (h > 0) {
                int a = near(t.top(), x + sx, z, h), b = near(t.top(), x, z + sz, h), c = near(t.top(), x + sx, z + sz, h);
                top[k] = Math.max(1, (9 * h + 3 * a + 3 * b + c + 8) / 16);
                base[k] = SmpLod.lift(t.base()[q]);
                shallow[k] = (t.flank()[q] >>> 24 & 1) != 0;
            }
            int leaf = SmpLod.lift(t.crown()[q]);
            if (leaf == 0) continue;
            boolean openX = bare(t, x + sx, z), openZ = bare(t, x, z + sz);
            int low = SmpLod.lift(t.under()[q]), deep = leaf - low;
            if (openX && openZ && deep > 1) continue;
            boolean rim = (openX || openZ) && deep > 2;
            crown[k] = leaf - (rim ? 1 + (i * 7 + j * 13 + leaf & 1) : 0);
            under[k] = low + (rim ? 1 : 0);
        }
    }

    private static int near(byte[] top, int x, int z, int h) {
        if (x < 0 || z < 0 || x >= N || z >= N) return h;
        int v = SmpLod.lift(top[z * N + x]);
        return v == 0 || Math.abs(v - h) > 5 ? h : v;
    }

    private static boolean bare(SmpLodClient.Relief t, int x, int z) { return x >= 0 && z >= 0 && x < N && z < N && t.crown()[z * N + x] == 0; }

    // ---------------------------------------------------------------- cores

    /** Um ponto por bloco, com o salpico ja sorteado, e as copias menores. */
    static ByteBuffer[] paint(SmpLodClient.Relief t, int px, int pz) {
        var full = new int[PAGE * PAGE];
        // A coluna larga cobre celulas sem copa ou sem chao: elas pintam com a cor da vizinha que tem.
        int[] ground = owners(t.top()), leaf = owners(t.crown());
        int seed = px * 73 + pz * 179;
        for (int j = 0; j < TILE; j++) for (int i = 0; i < TILE; i++) {
            int q = ground[j / 4 * N + i / 4], f = leaf[j / 4 * N + i / 4];
            double dice = SmpLod.hash(px * TILE + i, pz * TILE + j), other = SmpLod.hash(px * TILE + i + 7919, pz * TILE + j + 104729);
            full[j * PAGE + i] = pick(t.ground()[q], t.soil()[q], dice);
            full[j * PAGE + TILE + i] = pick(t.flank()[q], t.soil()[q], other);
            full[(j + TILE) * PAGE + i] = pick(t.leaf()[f], t.twig()[f], dice);
            full[(j + TILE) * PAGE + TILE + i] = j < TRUNK ? pick(0x5A7D7D7B, 0x6C6A67, other) : pick(0x60624B35, 0x4A3826, other);
        }
        var out = new ByteBuffer[MIPS];
        for (int m = 0, w = PAGE; m < MIPS; m++, w /= 2) {
            var b = out[m] = MemoryUtil.memAlloc(w * w * 4);
            for (int p : full) b.put((byte) (p >> 16)).put((byte) (p >> 8)).put((byte) p).put((byte) -1);
            b.flip();
            // A copia menor escolhe um dos quatro pontos em vez da media: papoula com capim daria marrom, e de longe se veem os dois.
            var half = new int[w * w / 4];
            for (int j = 0; j < w / 2; j++) for (int i = 0; i < w / 2; i++) {
                int one = (int) (SmpLod.hash(i + seed, j + 31 * m) * 3.999);
                half[j * w / 2 + i] = full[(j * 2 + (one >> 1)) * w + i * 2 + (one & 1)];
            }
            full = half;
        }
        return out;
    }

    private static int[] owners(byte[] height) {
        var out = new int[N * N];
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            int k = j * N + i, best = k;
            if (height[k] == 0) {
                // Primeiro as outras tres da mesma coluna de 8 blocos, depois as em volta.
                for (int n = 1; n < 4 && best == k; n++) { int q = (j ^ n >> 1) * N + (i ^ n & 1); if (height[q] != 0) best = q; }
                for (int n = 0; n < 9 && best == k; n++) { int u = i + n % 3 - 1, v = j + n / 3 - 1; if (u >= 0 && v >= 0 && u < N && v < N && height[v * N + u] != 0) best = v * N + u; }
            }
            out[k] = best;
        }
        return out;
    }

    private static int pick(int main, int spot, double dice) { return dice * 255 < main >>> 24 ? spot : main & 0xFFFFFF; }

    // ---------------------------------------------------------------- marcos

    /** Junta cubos de dois em dois: vale o que enche ao menos tres dos oito, com a cor que mais aparece. */
    static byte[] shrink(byte[] cells, int w, int h, int l) {
        int a = w + 1 >> 1, b = h + 1 >> 1, c = l + 1 >> 1;
        var out = new byte[a * b * c];
        var seen = new int[8];
        for (int y = 0; y < b; y++) for (int z = 0; z < c; z++) for (int x = 0; x < a; x++) {
            int count = 0, best = 0, votes = 0;
            for (int n = 0; n < 8; n++) {
                int u = x * 2 + (n & 1), v = z * 2 + (n >> 1 & 1), t = y * 2 + (n >> 2);
                if (u >= w || v >= l || t >= h || cells[(t * l + v) * w + u] == 0) continue;
                seen[count++] = cells[(t * l + v) * w + u] & 255;
            }
            if (count < 3) continue;
            for (int i = 0; i < count; i++) { int same = 0; for (int k = 0; k < count; k++) if (seen[k] == seen[i]) same++; if (same > votes) { votes = same; best = seen[i]; } }
            out[(y * c + z) * a + x] = (byte) best;
        }
        return out;
    }

    /** Ar que chega de fora. Oco fechado por dentro da escultura nunca e visto, e as paredes dele nao precisam existir. */
    static boolean[] outside(byte[] cells, int w, int h, int l) {
        var open = new boolean[cells.length];
        var queue = new it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue();
        for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
            int k = (y * l + z) * w + x;
            if ((x == 0 || z == 0 || y == h - 1 || x == w - 1 || z == l - 1) && cells[k] == 0) { open[k] = true; queue.enqueue(k); }
        }
        while (!queue.isEmpty()) {
            int k = queue.dequeueInt(), x = k % w, z = k / w % l, y = k / w / l;
            for (int d = 0; d < 6; d++) {
                int u = x + (d == 0 ? 1 : d == 1 ? -1 : 0), v = z + (d == 2 ? 1 : d == 3 ? -1 : 0), t = y + (d == 4 ? 1 : d == 5 ? -1 : 0);
                if (u < 0 || v < 0 || t < 0 || u >= w || v >= l || t >= h) continue;
                int q = (t * l + v) * w + u;
                if (cells[q] == 0 && !open[q]) { open[q] = true; queue.enqueue(q); }
            }
        }
        return open;
    }

    /** Um trecho da escultura em faces, com as iguais e vizinhas fundidas em retangulos. */
    static void voxels(SmpLodClient.Faces o, int[] paint, int[] spots, byte[] cells, boolean[] open, int from, int to, int w, int h, int l, int s, int x0, int y0, int z0, int span) {
        int[] low = {x0, y0, z0}, high = {Math.min(w, x0 + span), Math.min(h, y0 + span), Math.min(l, z0 + span)}, at = new int[3], step = {1, w * l, w}, size = {w, h, l};
        var mask = new int[span * span];
        for (int side = 0; side < 6; side++) {
            int axis = side < 2 ? 0 : side < 4 ? 2 : 1, a = axis == 0 ? 2 : 0, b = axis == 1 ? 2 : 1, way = side == 1 || side == 3 || side == 4 ? 1 : -1;
            double light = side < 2 ? .72 : side < 4 ? .84 : side == 4 ? 1 : .5;
            int na = high[a] - low[a], nb = high[b] - low[b];
            for (int n = low[axis]; n < high[axis]; n++) {
                if (side == 5 && n == 0) continue;
                boolean last = way > 0 ? n == size[axis] - 1 : n == 0, any = false;
                at[axis] = n;
                for (int v = 0; v < nb; v++) for (int u = 0; u < na; u++) {
                    at[a] = low[a] + u;
                    at[b] = low[b] + v;
                    int k = at[1] * step[1] + at[2] * w + at[0], c = cells[k] & 255;
                    boolean seen = c >= from && c <= to && (last || open[k + way * step[axis]]);
                    mask[v * span + u] = seen ? c : 0;
                    any |= seen;
                }
                if (!any) continue;
                for (int v = 0; v < nb; v++) for (int u = 0; u < na; ) {
                    int c = mask[v * span + u], wide = 1, tall = 1;
                    if (c == 0) { u++; continue; }
                    while (u + wide < na && mask[v * span + u + wide] == c) wide++;
                    grow:
                    while (v + tall < nb) {
                        for (int i = 0; i < wide; i++) if (mask[(v + tall) * span + u + i] != c) break grow;
                        tall++;
                    }
                    for (int q = 0; q < tall; q++) Arrays.fill(mask, (v + q) * span + u, (v + q) * span + u + wide, 0);
                    float a0 = (low[a] + u) * s, a1 = a0 + wide * s, b0 = (low[b] + v) * s, b1 = b0 + tall * s, k = (n + (way > 0 ? 1 : 0)) * s;
                    int rgb = paint[c - 1], spot = spots[c - 1];
                    switch (side) {
                        case 0 -> SmpLodClient.quad(o, side, k, b0, a0, k, b0, a1, k, b1, a1, k, b1, a0, rgb, spot, light);
                        case 1 -> SmpLodClient.quad(o, side, k, b0, a1, k, b0, a0, k, b1, a0, k, b1, a1, rgb, spot, light);
                        case 2 -> SmpLodClient.quad(o, side, a1, b0, k, a0, b0, k, a0, b1, k, a1, b1, k, rgb, spot, light);
                        case 3 -> SmpLodClient.quad(o, side, a0, b0, k, a1, b0, k, a1, b1, k, a0, b1, k, rgb, spot, light);
                        case 4 -> SmpLodClient.quad(o, side, a0, k, b0, a0, k, b1, a1, k, b1, a1, k, b0, rgb, spot, light);
                        default -> SmpLodClient.quad(o, side, a0, k, b0, a1, k, b0, a1, k, b1, a0, k, b1, rgb, spot, light);
                    }
                    u += wide;
                }
            }
        }
    }

    /** Tons quase iguais viram um so, com os outros como salpico: assim as faces vizinhas se fundem sem a escultura ficar lisa. */
    static void merge(byte[] cells, int[] paint, int[] spots, int solid) {
        var count = new int[paint.length];
        for (byte c : cells) if (c != 0) count[(c & 255) - 1]++;
        var to = new int[paint.length];
        Arrays.fill(to, -1);
        for (int part = 0; part < 2; part++) {
            int from = part == 0 ? 0 : solid, end = part == 0 ? Math.min(solid, paint.length) : paint.length;
            while (true) {
                int lead = -1;
                for (int i = from; i < end; i++) if (to[i] < 0 && count[i] > 0 && (lead < 0 || count[i] > count[lead])) lead = i;
                if (lead < 0) break;
                long[] sum = new long[4];
                for (int i = from; i < end; i++) {
                    if (to[i] >= 0 || count[i] == 0) continue;
                    int far = 0;
                    for (int n = 0; n <= 16; n += 8) { int d = (paint[i] >> n & 255) - (paint[lead] >> n & 255); far += d * d; }
                    if (far > 1300) continue;
                    to[i] = lead;
                    if (i == lead) continue;
                    for (int n = 0; n < 3; n++) sum[n] += (long) (paint[i] >> 8 * n & 255) * count[i];
                    sum[3] += count[i];
                }
                if (sum[3] == 0) continue;
                spots[lead] = (int) (sum[2] / sum[3]) << 16 | (int) (sum[1] / sum[3]) << 8 | (int) (sum[0] / sum[3]);
                paint[lead] = (int) Math.min(120, 255 * sum[3] / (sum[3] + count[lead])) << 24 | paint[lead] & 0xFFFFFF;
            }
        }
        for (int k = 0; k < cells.length; k++) if (cells[k] != 0) cells[k] = (byte) (to[(cells[k] & 255) - 1] + 1);
    }
}
