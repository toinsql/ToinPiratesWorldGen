package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.zip.Inflater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;

import static com.com.toin.tpirateswg.tpirateswg.SmpLod.N;
import static com.com.toin.tpirateswg.tpirateswg.SmpLod.TILE;

/** Desenha a vista ao longe: mar ate o horizonte, relevo ate 350 blocos e marcos gigantes, atras dos chunks de verdade. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpLodClient {
    /** O pedaco ja em cores: a que domina (com a parte do salpico no byte alto) e a do salpico, para chao e copa. */
    private record Relief(byte[] top, byte[] crown, byte[] under, byte[] base, int[] ground, int[] soil, int[] flank, int[] leaf, int[] twig) {
        Relief(int n) { this(new byte[n], new byte[n], new byte[n], new byte[n], new int[n], new int[n], new int[n], new int[n], new int[n]); }

        void take(Relief a, int i, int k) {
            top[k] = a.top[i];
            crown[k] = a.crown[i];
            under[k] = a.under[i];
            base[k] = a.base[i];
            ground[k] = a.ground[i];
            soil[k] = a.soil[i];
            flank[k] = a.flank[i];
            leaf[k] = a.leaf[i];
            twig[k] = a.twig[i];
        }
    }

    /** Um pedaco do mapa: o que o servidor estimou, trocado pelo que o jogador ja viu de perto. */
    private static final class Patch {
        final Relief tile = new Relief(N * N);
        final int x, z;
        int seen, highest;
        boolean dirty = true, building, open;
        boolean fading;
        double away;
        Mesh fine, coarse, shown;
        Patch(int x, int z) { this.x = x; this.z = z; }
        void close() {
            if (fine != null) fine.close();
            if (coarse != null) coarse.close();
            fine = coarse = shown = null;
        }
    }

    private record Mark(int x, int z, int range, double midX, double midZ, Mesh[] mesh) {
        /** 0: a escultura, vista desde a borda dos chunks. 1: o chao em volta, que so entra onde os pedacos finos acabam. */
        void close() { for (var m : mesh) if (m != null) m.close(); }
    }

    private static final Map<Long, Patch> PATCHES = new HashMap<>();
    private static final Map<String, Mark> MARKS = new HashMap<>();
    private static final ConcurrentLinkedQueue<Runnable> UPLOADS = new ConcurrentLinkedQueue<>();
    private static ExecutorService mesher;
    private static ShaderInstance shader;
    private static VertexBuffer sea;
    private static ClientLevel world;
    private static boolean on;
    private static float eyeHeight;
    /** So o QA desliga, para comparar os quadros por segundo. */
    static boolean muted;
    /** Partes que o QA desliga para medir: 1 mar, 2 ilhas, 4 marcos, 8 leitura da agua, 16 corte de lados, 32 segunda passada, 64 pintura. */
    static int skip;
    private static int epoch;
    /** Visibilidade (tempestade, cegueira, fumaca), presenca de mar e cor da agua, todas com transicao suave. */
    private static float clear, wet, setFog, realFog = 1e6f;
    private static float[] water;

    static void hello(SmpLod.Hello p) { on = p.on(); }

    static boolean active() { return on && !muted && FbGraphics.on(FbGraphics.Opt.VISTA) && shader != null && clear > .004f; }

    private static int range() { return FbGraphics.get(FbGraphics.Opt.VISTA) > 1 ? SmpLod.RANGE : Math.min(SmpLod.RANGE, Math.max((int) (SmpLod.RANGE * .55f), Minecraft.getInstance().options.getEffectiveRenderDistance() * 16 + 64)); }

    static float clarity() { return clear; }

    // ---------------------------------------------------------------- dados

    static void receive(SmpLod.Tile t) {
        var patch = PATCHES.computeIfAbsent(ChunkPos.asLong(t.x(), t.z()), k -> new Patch(t.x(), t.z()));
        var tile = patch.tile;
        for (int k = 0; k < N * N; k++) {
            // O que o jogador ja viu de perto vale mais do que a estimativa.
            if ((patch.seen >> (k / N / 4 * 4 + k % N / 4) & 1) != 0) continue;
            tile.top[k] = t.top()[k];
            tile.crown[k] = t.crown()[k];
            tile.under[k] = t.under()[k];
            tile.base[k] = t.base()[k];
            double tone = .95 + .08 * SmpLod.hash(t.x() * N + k % N, t.z() * N + k / N);
            tile.ground[k] = SmpLodColors.resolve(t.ground()[k], tone, tile.soil, k);
            tile.flank[k] = SmpLodColors.flank(t.ground()[k], tone, tile.ground[k]);
            tile.leaf[k] = SmpLodColors.resolve(t.leaf()[k], tone, tile.twig, k);
        }
        patch.dirty = true;
    }

    /** O chunk que sai de perto deixa a silhueta real no lugar da estimada, com arvores, casas e obras do jogador. */
    static void leaving(ClientLevel level, LevelChunk chunk) {
        if (!on || level != world || level.dimension() != Level.OVERWORLD) return;
        var cp = chunk.getPos();
        if (cp.getMinBlockX() < -47000) return;
        long key = ChunkPos.asLong(cp.x >> 2, cp.z >> 2);
        var patch = PATCHES.get(key);
        var pos = new BlockPos.MutableBlockPos();
        boolean any = false;
        var one = new Relief(16);
        for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++) any |= read(chunk, level, one, j * 4 + i, i * 4, j * 4, pos);
        if (patch == null) {
            if (!any) return;
            PATCHES.put(key, patch = new Patch(cp.x >> 2, cp.z >> 2));
        }
        int a = cp.x & 3, b = cp.z & 3;
        patch.seen |= 1 << (b * 4 + a);
        for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++) patch.tile.take(one, j * 4 + i, (b * 4 + j) * N + a * 4 + i);
        patch.dirty = true;
    }

    private static boolean read(LevelChunk chunk, ClientLevel level, Relief out, int k, int x, int z, BlockPos.MutableBlockPos pos) {
        int y = -64, ox = chunk.getPos().getMinBlockX(), oz = chunk.getPos().getMinBlockZ(), bx = 0, bz = 0;
        // Quatro pontos e vale o segundo mais alto: poste, cerca e galho fino nao viram um cubo de 4 blocos.
        int first = -64, fx = 0, fz = 0;
        for (int s = 0; s < 4; s++) {
            int px = x + 1 + (s & 1) * 2, pz = z + 1 + (s >> 1) * 2, h = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, px, pz);
            if (h > first) { y = first; bx = fx; bz = fz; first = h; fx = ox + px; fz = oz + pz; }
            else if (h > y) { y = h; bx = ox + px; bz = oz + pz; }
        }
        if (y <= SmpLod.BASE) return false;
        var state = chunk.getBlockState(pos.set(bx, y, bz));
        if (!state.getFluidState().isEmpty()) return false;
        int biome = SmpPaint.biome(level.registryAccess(), level.getNoiseBiome(bx >> 2, y >> 2, bz >> 2));
        double tone = .95 + .08 * SmpLod.hash(ox + x >> 2, oz + z >> 2);
        int bottom = y;
        while (bottom > SmpLod.BASE && chunk.getBlockState(pos.set(bx, bottom - 1, bz)).blocksMotion()) bottom--;
        boolean solid = bottom <= SmpLod.BASE;
        if (!solid && !(state.getBlock() instanceof LeavesBlock)) {
            // Caverna nao e vao: so barriga, ponte e arco, com espaco alto e ceu chegando embaixo, ficam abertos.
            int gap = 0;
            while (gap < 24 && bottom - gap - 1 > SmpLod.BASE && !chunk.getBlockState(pos.set(bx, bottom - gap - 1, bz)).blocksMotion()) gap++;
            solid = gap < 24 && (gap < 6 || level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos.set(bx, bottom - gap, bz)) == 0);
        }
        int ground = y;
        if (!solid) {
            out.crown[k] = SmpLod.level(y);
            out.under[k] = SmpLod.level(bottom);
            out.leaf[k] = SmpLodColors.resolve(look(chunk, x, z, bottom, 400, pos).paint(biome), tone, out.twig, k);
            ground = bottom - 1;
            while (ground > SmpLod.BASE && !chunk.getBlockState(pos.set(bx, ground, bz)).blocksMotion() && chunk.getBlockState(pos).getFluidState().isEmpty()) ground--;
            state = chunk.getBlockState(pos.set(bx, ground, bz));
        }
        if (ground > SmpLod.BASE && state.getFluidState().isEmpty()) {
            out.top[k] = SmpLod.level(ground);
            SmpPaint.Blend blend;
            if (solid) blend = look(chunk, x, z, ground - 2, ground + 2, pos);
            else {
                var over = chunk.getBlockState(pos.set(bx, ground + 1, bz));
                int plant = SmpSwatch.cover(over);
                blend = new SmpPaint.Blend();
                blend.add(over, plant);
                blend.add(state, 8 - plant);
            }
            var paint = blend.paint(biome);
            out.ground[k] = SmpLodColors.resolve(paint, tone, out.soil, k);
            out.flank[k] = SmpLodColors.flank(paint, tone, out.ground[k]);
            // So as ilhas do ceu tem fundo; na superficie a coluna desce ate o mar.
            if (ox > 47000) {
                int low = ground;
                while (low > SmpLod.BASE && ground - low < 90 && !chunk.getBlockState(pos.set(bx, low - 1, bz)).isAir()) low--;
                out.base[k] = SmpLod.level(low);
            }
        }
        return true;
    }

    /** O que aparece de cima nos 16 blocos da celula, com flores, capim e neve por cima do solo. */
    private static SmpPaint.Blend look(LevelChunk chunk, int x, int z, int from, int to, BlockPos.MutableBlockPos pos) {
        var out = new SmpPaint.Blend();
        int ox = chunk.getPos().getMinBlockX() + x, oz = chunk.getPos().getMinBlockZ() + z;
        for (int s = 0; s < 16; s++) {
            int u = s & 3, v = s >> 2, y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x + u, z + v);
            if (y < from || y > to) continue;
            var state = chunk.getBlockState(pos.set(ox + u, y, oz + v));
            if (state.isAir() || !state.getFluidState().isEmpty() && !state.blocksMotion()) continue;
            var over = chunk.getBlockState(pos.set(ox + u, y + 1, oz + v));
            int plant = SmpSwatch.cover(over);
            out.add(over, plant);
            out.add(state, 8 - plant);
        }
        return out;
    }

    static void receive(SmpLod.Voxels v) {
        int at = epoch;
        var paint = new int[v.palette().size()];
        var spot = new int[paint.length];
        for (int i = 0; i < paint.length; i++) paint[i] = SmpLodColors.resolve(v.palette().get(i), 1, spot, i);
        later(() -> {
            var cells = new byte[v.w() * v.h() * v.l()];
            var zip = new Inflater();
            try {
                zip.setInput(v.packed());
                if (zip.inflate(cells) != cells.length) return;
            } catch (java.util.zip.DataFormatException e) {
                LogUtils.getLogger().warn("SMP LOD marco {} ilegivel", v.id(), e);
                return;
            } finally { zip.end(); }
            var both = new Mark(v.x(), v.z(), v.range(), v.x() + v.w() * v.cell() / 2.0, v.z() + v.l() * v.cell() / 2.0, new Mesh[2]);
            mesh(out -> voxels(out, v, paint, spot, cells, 1, v.solid()), at, vb -> both.mesh[0] = vb);
            mesh(out -> voxels(out, v, paint, spot, cells, v.solid() + 1, 255), at, vb -> {
                both.mesh[1] = vb;
                var old = MARKS.put(v.id(), both);
                if (old != null) old.close();
            });
        });
    }

    /** Quadrados desenhados no ultimo quadro, so para o QA. */
    private static int drawn, painted;

    /** Faces de uma malha ainda na memoria, separadas pelo lado para que olham: oeste, leste, norte, sul, cima e baixo. */
    private static final class Faces {
        final it.unimi.dsi.fastutil.ints.IntArrayList[] sides = new it.unimi.dsi.fastutil.ints.IntArrayList[6];
        { for (int i = 0; i < 6; i++) sides[i] = new it.unimi.dsi.fastutil.ints.IntArrayList(); }
    }

    /**
     * Malha que so desenha os lados virados para quem olha. A placa descartaria os outros de qualquer jeito, mas depois de ja ter
     * calculado cada canto deles: assim metade da ilha nem e enviada.
     */
    private static final class Mesh extends VertexBuffer {
        /** Vizinhos na fila sao os que se veem juntos: quase sempre basta uma ordem de desenho para os lados. */
        static final int[] ORDER = {0, 2, 1, 3, 4, 5};
        final int[] first = new int[7];
        Mesh() { super(Usage.STATIC); }

        /** O volume ocupado, em relacao ao olho. */
        void draw(double x0, double x1, double z0, double z1, double low, double high) {
            if ((skip & 16) != 0) { drawn += first[6]; draw(); return; }
            boolean[] shown = {x1 > 0, z1 > 0, x0 < 0, z0 < 0, low < 0, high > 0};
            var type = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS).type();
            for (int i = 0; i < 6; i++) {
                if (!shown[i]) continue;
                int from = first[i];
                while (i + 1 < 6 && shown[i + 1]) i++;
                int count = first[i + 1] - from;
                drawn += count;
                if (count > 0) com.mojang.blaze3d.platform.GlStateManager._drawElements(org.lwjgl.opengl.GL11.GL_TRIANGLES, count * 6, type.asGLType, (long) from * 6 * type.bytes);
            }
        }
    }

    private static void later(Runnable job) {
        if (mesher == null) mesher = Executors.newSingleThreadExecutor(r -> {
            var t = new Thread(r, "SMP LOD mesh");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            return t;
        });
        mesher.execute(() -> {
            try { job.run(); } catch (Throwable e) { LogUtils.getLogger().warn("SMP LOD perdeu uma malha", e); }
        });
    }

    /** Monta fora da thread de video e entrega pronta para subir. */
    private static void mesh(Consumer<Faces> draw, int at, Consumer<Mesh> done) {
        var memory = new ByteBufferBuilder(1 << 16);
        var first = new int[7];
        MeshData data;
        try {
            var faces = new Faces();
            draw.accept(faces);
            var out = new BufferBuilder(memory, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_NORMAL);
            for (int i = 0; i < 6; i++) {
                var side = faces.sides[Mesh.ORDER[i]];
                for (int q = 0; q < side.size(); q += 14) for (int v = 0; v < 12; v += 3) {
                    int spot = side.getInt(q + 13);
                    out.addVertex(Float.intBitsToFloat(side.getInt(q + v)), Float.intBitsToFloat(side.getInt(q + v + 1)), Float.intBitsToFloat(side.getInt(q + v + 2)))
                            .setColor(side.getInt(q + 12)).setNormal((spot >> 16 & 255) / 255f, (spot >> 8 & 255) / 255f, (spot & 255) / 255f);
                }
                first[i + 1] = first[i] + side.size() / 14;
            }
            data = out.build();
        } catch (RuntimeException e) {
            memory.close();
            throw e;
        }
        UPLOADS.add(() -> {
            Mesh vb = null;
            try {
                if (data != null && at == epoch) {
                    vb = new Mesh();
                    System.arraycopy(first, 0, vb.first, 0, 7);
                    vb.bind();
                    vb.upload(data);
                    VertexBuffer.unbind();
                } else if (data != null) data.close();
            } finally { memory.close(); }
            if (at == epoch) done.accept(vb);
        });
    }

    // ---------------------------------------------------------------- malhas

    /** A cor leva no alfa quanto da face e salpico (255 = nada), e a cor do salpico viaja no lugar da normal. */
    private static void quad(Faces o, int d, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int rgb, int spot, double k) {
        var to = o.sides[d];
        for (float f : new float[]{ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz}) to.add(Float.floatToRawIntBits(f));
        to.add(255 - (rgb >>> 24) << 24 | SmpLod.shade(rgb & 0xFFFFFF, k));
        to.add(SmpLod.shade(spot & 0xFFFFFF, k));
    }

    private static void top(Faces o, float x, float y, float z, float s, int rgb, int spot) { quad(o, 4, x, y, z, x, y, z + s, x + s, y, z + s, x + s, y, z, rgb, spot, 1); }

    private static void bottom(Faces o, float x, float y, float z, float s, int rgb, int spot) { quad(o, 5, x, y, z, x + s, y, z, x + s, y, z + s, x, y, z + s, rgb, spot, .5); }

    /** Lado d: 0 oeste, 1 leste, 2 norte, 3 sul. */
    private static void side(Faces o, int d, float x, float z, float s, float low, float high, int rgb, int spot) {
        if (low >= high) return;
        float x0 = d == 1 || d == 2 ? x + s : x, z0 = d == 1 || d == 3 ? z + s : z, x1 = d == 1 || d == 3 ? x + s : x, z1 = d == 0 || d == 3 ? z + s : z;
        quad(o, d, x0, low, z0, x1, low, z1, x1, high, z1, x0, high, z0, rgb, spot, d < 2 ? .72 : .84);
    }

    private static final int TRUNK = 0x60624B35;
    private static final int[] DX = {-1, 1, 0, 0}, DZ = {0, 0, -1, 1};

    /** Pedra que aparece embaixo do solo num barranco e no fundo das ilhas que flutuam. */
    private static final int ROCK = 0x5A7D7D7B, GRIT = 0x6C6A67;

    /** Colunas de 4 blocos (perto) ou de 8 (longe). */
    private static void columns(Faces o, Relief t, int group) {
        int n = N / group;
        float s = (float) TILE / n;
        int[] top = new int[n * n], crown = new int[n * n], under = new int[n * n], base = new int[n * n], ground = new int[n * n], leaf = new int[n * n], soil = new int[n * n], flank = new int[n * n], twig = new int[n * n];
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i, sum = 0, count = 0, leaves = 0;
            under[k] = 999;
            base[k] = 999;
            for (int b = 0; b < group; b++) for (int a = 0; a < group; a++) {
                int q = (j * group + b) * N + i * group + a, h = SmpLod.lift(t.top[q]), c = SmpLod.lift(t.crown[q]);
                if (h > 0) { sum += h; count++; ground[k] = t.ground[q]; soil[k] = t.soil[q]; flank[k] = t.flank[q]; base[k] = Math.min(base[k], SmpLod.lift(t.base[q])); }
                if (c > 0) { leaves++; crown[k] = Math.max(crown[k], c); under[k] = Math.min(under[k], SmpLod.lift(t.under[q])); leaf[k] = t.leaf[q]; twig[k] = t.twig[q]; }
            }
            // Uma coluna so de quatro nao engrossa a costa nem a copa.
            if (count * 2 >= group * group) top[k] = Math.max(1, sum / count);
            if (leaves * 2 < group * group) crown[k] = 0;
            if (base[k] == 999) base[k] = 0;
        }
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i;
            float x = i * s, z = j * s;
            if (top[k] > 0) {
                top(o, x, top[k] + 1, z, s, ground[k], soil[k]);
                if (base[k] > 0) { boolean shallow = (flank[k] >>> 24 & 1) != 0; bottom(o, x, base[k], z, s, shallow ? ROCK : flank[k], shallow ? GRIT : soil[k]); }
            }
            boolean canopy = crown[k] > 0;
            if (canopy) {
                top(o, x, crown[k] + 1, z, s, leaf[k], twig[k]);
                bottom(o, x, under[k], z, s, leaf[k], twig[k]);
                // Um tronco por copa, na celula mais alta dela: a folhagem nao flutua nem vira um pilar verde.
                if (group == 1 && top[k] > 0 && under[k] - top[k] > 2 && under[k] - top[k] < 40) {
                    boolean peak = true;
                    for (int d = 0; d < 4 && peak; d++) {
                        int u = i + DX[d], v = j + DZ[d];
                        if (u >= 0 && v >= 0 && u < n && v < n) peak = d % 2 == 0 ? crown[v * n + u] < crown[k] : crown[v * n + u] <= crown[k];
                    }
                    float w = under[k] - top[k] > 12 ? 2 : 1;
                    if (peak) for (int d = 0; d < 4; d++) side(o, d, x + (s - w) / 2, z + (s - w) / 2, w, top[k] + 1, under[k], TRUNK, 0x4A3826);
                }
            }
            for (int d = 0; d < 4; d++) {
                int u = i + DX[d], v = j + DZ[d];
                boolean edge = u < 0 || v < 0 || u >= n || v >= n;
                int q = v * n + u;
                if (top[k] > 0) {
                    // Na borda do pedaco a saia esconde a emenda com o vizinho, que pode estar em outra qualidade.
                    int low = edge ? base[k] > 0 ? base[k] : Math.max(0, top[k] - 14) : top[q] > 0 && base[q] <= base[k] ? Math.max(top[q] + 1, base[k]) : base[k];
                    boolean shallow = (flank[k] >>> 24 & 1) != 0;
                    int turf = shallow ? Math.max(low, top[k] - 4) : low;
                    // Na encosta aparece o lado dos blocos, e as flores do degrau de baixo na frente dele.
                    side(o, d, x, z, s, turf, top[k] + 1, flank[k], soil[k]);
                    if (shallow) side(o, d, x, z, s, low, turf, ROCK, GRIT);
                    if (!edge && top[q] > 0 && base[q] > base[k]) side(o, d, x, z, s, base[k], base[q], shallow ? ROCK : flank[k], shallow ? GRIT : soil[k]);
                }
                if (canopy) side(o, d, x, z, s, edge || crown[q] == 0 || under[q] > under[k] + 3 ? under[k] : Math.max(under[k], crown[q] + 1), crown[k] + 1, leaf[k], twig[k]);
            }
        }
    }

    /** Cubos do marco com as faces iguais em linha fundidas numa so. */
    private static void voxels(Faces o, SmpLod.Voxels v, int[] paint, int[] spots, byte[] cells, int from, int to) {
        int w = v.w(), h = v.h(), l = v.l(), s = v.cell();
        for (int y = 0; y < h; y++) {
            for (int z = 0; z < l; z++) for (int up = 0; up < 2; up++) for (int x = 0; x < w; ) {
                int c = face(cells, from, to, w, h, l, x, y, z, 0, up == 1 ? 1 : -1, 0), end = x + 1;
                if (c == 0 || up == 0 && y == 0) { x++; continue; }
                while (end < w && face(cells, from, to, w, h, l, end, y, z, 0, up == 1 ? 1 : -1, 0) == c) end++;
                float x0 = x * s, x1 = end * s, z0 = z * s, z1 = z0 + s, t = (y + up) * s;
                int rgb = paint[c - 1], spot = spots[c - 1];
                if (up == 1) quad(o, 4, x0, t, z0, x0, t, z1, x1, t, z1, x1, t, z0, rgb, spot, 1);
                else quad(o, 5, x0, t, z0, x1, t, z0, x1, t, z1, x0, t, z1, rgb, spot, .5);
                x = end;
            }
            float low = y * s, high = low + s;
            for (int d = 0; d < 4; d++) for (int line = 0; line < (d < 2 ? w : l); line++) for (int p = 0, n = d < 2 ? l : w; p < n; ) {
                int c = d < 2 ? face(cells, from, to, w, h, l, line, y, p, DX[d], 0, 0) : face(cells, from, to, w, h, l, p, y, line, 0, 0, DZ[d]), end = p + 1;
                if (c == 0) { p++; continue; }
                while (end < n && (d < 2 ? face(cells, from, to, w, h, l, line, y, end, DX[d], 0, 0) : face(cells, from, to, w, h, l, end, y, line, 0, 0, DZ[d])) == c) end++;
                float a = p * s, b = end * s, k = (line + (d & 1)) * s;
                int rgb = paint[c - 1], spot = spots[c - 1];
                switch (d) {
                    case 0 -> quad(o, d, k, low, a, k, low, b, k, high, b, k, high, a, rgb, spot, .72);
                    case 1 -> quad(o, d, k, low, b, k, low, a, k, high, a, k, high, b, rgb, spot, .72);
                    case 2 -> quad(o, d, b, low, k, a, low, k, a, high, k, b, high, k, rgb, spot, .84);
                    default -> quad(o, d, a, low, k, b, low, k, b, high, k, a, high, k, rgb, spot, .84);
                }
                p = end;
            }
        }
    }

    /** Cor da face virada para (dx,dy,dz), ou zero se ela nao existe ou esta tapada. */
    private static int face(byte[] cells, int from, int to, int w, int h, int l, int x, int y, int z, int dx, int dy, int dz) {
        int c = cells[(y * l + z) * w + x] & 255;
        if (c < from || c > to) return 0;
        x += dx; y += dy; z += dz;
        return x < 0 || y < 0 || z < 0 || x >= w || y >= h || z >= l || cells[(y * l + z) * w + x] == 0 ? c : 0;
    }

    // ---------------------------------------------------------------- estado

    @SubscribeEvent
    static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        on = false;
        reset();
    }

    private static void reset() {
        epoch++;
        PATCHES.values().forEach(Patch::close);
        PATCHES.clear();
        MARKS.values().forEach(Mark::close);
        MARKS.clear();
        clear = wet = 0;
        SmpLodSea.forget();
        SmpLodColors.forget();
        water = null;
        realFog = 1e6f;
        seaNear = true;
    }

    private static float ease(float v, float goal, float step) { return v + Math.clamp(goal - v, -step, step); }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level != world) { reset(); world = mc.level; }
        if (!on || mc.level == null || mc.player == null || mc.level.dimension() != Level.OVERWORLD) { clear = 0; return; }
        var level = mc.level;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        var at = BlockPos.containing(eye);
        clear = ease(clear, sight(mc, level, eye, at), .025f);
        if (water == null || mc.player.tickCount % 10 == 0) {
            int wanted = level.getBiome(at).value().getWaterColor();
            if (water == null) water = new float[]{(wanted >> 16 & 255) / 255f, (wanted >> 8 & 255) / 255f, (wanted & 255) / 255f, wanted};
            water[3] = wanted;
            int land = 0, open = 0;
            int reach = Math.min(100, mc.options.getEffectiveRenderDistance() * 16 - 24);
            for (int i = 0; i < 12; i++) {
                var p = BlockPos.containing(eye.x + reach * Math.cos(i * Math.PI / 6), SmpLod.BASE, eye.z + reach * Math.sin(i * Math.PI / 6));
                if (!loaded(level, p.getX() >> 4, p.getZ() >> 4)) continue;
                if (level.getFluidState(p).isEmpty()) land++; else open++;
            }
            // Chunk que ainda nao chegou nao diz nada: fica como estava.
            if (land + open > 0) seaNear = open > 0;
            int cut = near(mc);
            PATCHES.values().removeIf(p -> {
                double d = Math.hypot((p.x + .5) * TILE - eye.x, (p.z + .5) * TILE - eye.z);
                if (d > 900) {
                    // A ilha visitada fica na lembranca, sem malha: na volta aparece como e, nao como se imaginava.
                    if (p.seen == 0 || PATCHES.size() > 1200) { p.close(); return true; }
                    if (p.fine != null || p.coarse != null) { p.close(); p.dirty = true; }
                    return false;
                }
                p.open = false;
                if (d < cut + 64) for (int i = 0; i < 16 && !p.open; i++) {
                    int cx = p.x * 4 + (i & 3), cz = p.z * 4 + (i >> 2);
                    p.open = Math.hypot(cx * 16 + 8 - eye.x, cz * 16 + 8 - eye.z) < cut && !loaded(level, cx, cz);
                }
                return false;
            });
        }
        int c = (int) water[3];
        for (int i = 0; i < 3; i++) water[i] += ((c >> 16 - 8 * i & 255) / 255f - water[i]) * .04f;
        wet = ease(wet, seaNear ? 1 : 0, .03f);
    }

    private static boolean seaNear = true;

    /** ClientLevel.hasChunk responde sempre verdadeiro. */
    static boolean loaded(ClientLevel level, int cx, int cz) {
        return level.getChunkSource().getChunk(cx, cz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) != null;
    }

    /** 1 = ar limpo. Areia, nevasca, fumaca, cegueira ou qualquer nevoa de outro mod apagam a vista aos poucos. */
    private static float sight(Minecraft mc, ClientLevel level, Vec3 eye, BlockPos at) {
        if (eye.x < -47000 || eye.y < 40 || Math.hypot(eye.x - SmpAbyss.X, eye.z - SmpAbyss.Z) < SmpAbyss.R + 60) return 0;
        if (mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS)) return 0;
        if (setFog > 0 && realFog < setFog * .6f) return 0;
        float k = 1 - Math.max(Math.max(SmpRemakeClient.murk(), SmpClimateClient.fog), SmpVolcanoSmokeClient.smoke()), rain = level.getRainLevel(1), thunder = level.getThunderLevel(1);
        if (rain > 0) {
            var fall = level.getBiome(at).value().getPrecipitationAt(at);
            // Neve caindo e deserto em dia de tempestade fecham o horizonte; chuva comum so o encurta.
            k *= 1 - rain * (fall == Biome.Precipitation.SNOW ? 1 : fall == Biome.Precipitation.NONE ? thunder : .3f + .35f * thunder);
        }
        return Math.clamp(k, 0, 1);
    }

    /** Ate onde os chunks de verdade cobrem a vista. */
    private static int near(Minecraft mc) { return Math.max(16, mc.options.getEffectiveRenderDistance() * 16 - 40); }

    // ---------------------------------------------------------------- nevoa e desenho

    private static float fogStart(Minecraft mc) { return Math.max(110, mc.options.getEffectiveRenderDistance() * 16 * .6f); }

    private static float fogEnd(Minecraft mc) { return Math.max(640, mc.options.getEffectiveRenderDistance() * 16 * 1.6f); }

    /** Os chunks deixam de sumir numa parede branca: a nevoa deles e a mesma do que vem depois. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void fog(ViewportEvent.RenderFog event) {
        setFog = 0;
        if (!active() || event.getType() != FogType.NONE || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        var mc = Minecraft.getInstance();
        if (event.getFarPlaneDistance() < mc.options.getEffectiveRenderDistance() * 16 * .7f) return;
        event.setNearPlaneDistance(Mth.lerp(clear, event.getNearPlaneDistance(), fogStart(mc)));
        setFog = Mth.lerp(clear, event.getFarPlaneDistance(), fogEnd(mc));
        event.setFarPlaneDistance(setFog);
        event.setFogShape(FogShape.CYLINDER);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void draw(RenderLevelStageEvent event) {
        FbProbe.begin();
        view(event);
        FbProbe.end("TERRA DISTANTE");
    }

    private static void view(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) { realFog = RenderSystem.getShaderFogEnd(); return; }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            if (SmpLodQa.ON) SmpLodQa.frame();
            for (int n = 0; n < 4 && !UPLOADS.isEmpty(); n++) UPLOADS.poll().run();
        }
        // O Iris nao deixa shader de fora desenhar no meio do quadro. Com pacote ativo a vista entra depois da
        // composicao dele, atras de tudo o que ja tem profundidade.
        boolean pack = shaderpack();
        if (!pack && event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            // Tambem sem pacote o mar de longe empresta a cor da agua que ja esta na tela: outro mod pode ter mudado a dela.
            var now = Minecraft.getInstance();
            var at = event.getCamera().getPosition();
            if ((skip & 8) == 0 && active() && now.level != null && now.level == world && wet > .5f && at.y > 62.8 && event.getCamera().getFluidInCamera() == FogType.NONE) {
                now.getMainRenderTarget().bindWrite(false);
                SmpLodSea.sample(now, at, event.getCamera().getYRot(), event.getModelViewMatrix(), event.getProjectionMatrix(), (int) (now.options.getEffectiveRenderDistance() * 16 * .62f));
            }
            return;
        }
        if (event.getStage() != (pack ? RenderLevelStageEvent.Stage.AFTER_LEVEL : RenderLevelStageEvent.Stage.AFTER_SKY)) return;
        var mc = Minecraft.getInstance();
        if (!active() || mc.level == null || mc.level != world || water == null || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        var eye = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float sun = Math.clamp(Mth.cos(mc.level.getSunAngle(partial)) * 2 + .5f, 0, 1);
        // A noite do jogo e azulada, nao preta: medida na agua de verdade.
        float wetSky = (1 - .3f * mc.level.getRainLevel(partial)) * (pack ? 1 : 1 - .80f * SmpClimateClient.eclipse);
        float lr = (.21f + .79f * sun) * wetSky, lg = (.20f + .80f * sun) * wetSky, lb = Math.min(1, (.29f + .74f * sun) * wetSky);
        // O pacote apaga os chunks no ultimo terco da distancia. A vista entra em degrade por cima dessa faixa.
        float far = mc.options.getEffectiveRenderDistance() * 16;
        // Com a borda do pacote empurrada para o horizonte (IrisFarMixin) nada se dissolve: a vista so ocupa o que ficou vazio.
        boolean whole = pack && SmpLodFar.pushed;
        int cut = pack && !whole ? (int) (far * .76f) : near(mc);
        float start = fogStart(mc), end = fogEnd(mc);
        // Mesma camera do jogo, sem plano de fundo. O jogo escreve a - b/d; aqui e 1 - c/d, com c escolhido para o chunk de
        // verdade ganhar sempre que existir.
        float a = -event.getProjectionMatrix().m22(), b = -event.getProjectionMatrix().m32();
        var projection = new Matrix4f(event.getProjectionMatrix()).m22(-1f).m32(-Math.max(b * .3f, b - (a - 1) * far * 1.1f));
        var fog = RenderSystem.getShaderFogColor();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        SmpLodSea.dusk = Math.clamp((.42f - Mth.cos(mc.level.getSunAngle(partial))) * 5, 0, 1);
        shader.safeGetUniform("Dusk").set(SmpLodSea.dusk);
        if (pack) {
            mc.getMainRenderTarget().bindWrite(false);
            if (wet > .5f && eye.y > 62.8) SmpLodSea.sample(mc, eye, event.getCamera().getYRot(), event.getModelViewMatrix(), event.getProjectionMatrix(), (int) (far * .62f));
        }
        float[] real = SmpLodSea.color();
        var old = RenderSystem.getShaderColor().clone();
        RenderSystem.setShaderColor(lr, lg, lb, clear);
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, event.getModelViewMatrix(), projection, mc.getWindow());
        RenderSystem.setShaderColor(old[0], old[1], old[2], old[3]);
        shader.safeGetUniform("FogColor").set(fog[0], fog[1], fog[2], 1);
        shader.safeGetUniform("Through").set(whole ? 12f : pack ? far * .14f : 0f);
        boolean copied = pack && wet > .01f && eye.y > 62.8 && SmpLodSea.copy(mc);
        shader.safeGetUniform("Edge").set(copied ? whole ? far - 20f : far * .74f : 0f);
        if (copied) {
            var seen = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            shader.safeGetUniform("Seen").set(seen);
            shader.safeGetUniform("Unseen").set(new Matrix4f(seen).invert());
            SmpLodSea.bind(shader);
        }
        // O por do sol acende a bruma do lado dele, como faz com o ceu.
        var glow = pack ? null : mc.level.effects().getSunriseColor(mc.level.getTimeOfDay(partial), partial);
        shader.safeGetUniform("Glow").set(glow == null ? 0 : glow[0], glow == null ? 0 : glow[1], glow == null ? 0 : glow[2], glow == null ? 0 : glow[3] * (Mth.sin(mc.level.getSunAngle(partial)) > 0 ? -1 : 1));
        eyeHeight = (float) (eye.y - SmpLod.BASE);
        // Com pacote, tudo cabe numa fatia fina logo atras do ultimo chunk: nenhuma agua ou navio de verdade e coberto.
        shader.safeGetUniform("Slab").set(pack ? a : 0f, b, whole ? far * 1.03f : far * .78f);
        shader.apply();
        try {
            if ((skip & 1) == 0 && wet > .01f && eye.y > 62.8) {
                // Debaixo dos chunks prontos o mar de longe nunca aparece: nem se desenha.
                int hole = pack || !whole(mc.level, eye, cut) ? 0 : cut;
                if (sea == null || hole != seaHole) {
                    if (sea != null) sea.close();
                    sea = disc(seaHole = hole);
                }
                RenderSystem.depthMask(false);
                RenderSystem.disableCull();
                if (real != null) send("ColorModulator", real[0], real[1], real[2], clear * wet);
                else send("ColorModulator", water[0] * .74f * lr, water[1] * .74f * lg + .07f * SmpClimateClient.glow + .05f * SmpClimateClient.aurora * SmpClimateClient.north(), water[2] * .80f * lb + .10f * SmpClimateClient.glow + .03f * SmpClimateClient.aurora * SmpClimateClient.north(), clear * wet);
                send("Reach", pack ? cut : 0, start, end, 1e6f);
                haze(1, 1);
                send("Veil", 0, 0, 0);
                send("Sea", (mc.level.getGameTime() % 24000 + partial) / 20f + .01f, (float) (eye.x % 4096), (float) (eye.z % 4096));
                send("Offset", 0, (float) (62.86 - eye.y), 0);
                sea.bind();
                sea.draw();
                if (copied && whole) {
                    send("Rim", 1);
                    send("Reach", 24, start, end, 1e6f);
                    RenderSystem.depthFunc(519);
                    sea.draw();
                    RenderSystem.depthFunc(515);
                    send("Rim", 0);
                }
                send("Sea", 0, 0, 0);
                send("ColorModulator", lr, lg, lb, clear);
                RenderSystem.enableCull();
                RenderSystem.depthMask(true);
            }
            boolean soft = pack || clear < .996f;
            // O jogo corta a vista em quatro vezes a distancia de blocos; os marcos vao alem.
            float f0 = .05f, f1 = 7000;
            var wide = new net.minecraft.client.renderer.culling.Frustum(event.getModelViewMatrix(), new Matrix4f(event.getProjectionMatrix()).m22(-(f1 + f0) / (f1 - f0)).m32(-2 * f1 * f0 / (f1 - f0)));
            wide.prepare(eye.x, eye.y, eye.z);
            painted = drawn;
            drawn = 0;
            if ((skip & 4) == 0) giants(eye, cut, start, soft, wide);
            select(eye, cut, event);
            if ((skip & 2) != 0) SHOWN.clear();
            band(cut, start, end, range(), 1, FADE);
            if ((skip & 64) != 0) send("Mute", 1);
            for (var p : SHOWN) if (!soft && !p.fading) patch(p, eye, cut, start, end);
            twice(() -> { for (var p : SHOWN) if (soft || p.fading) patch(p, eye, cut, start, end); });
        } finally {
            shader.clear();
            VertexBuffer.unbind();
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }

    /** Primeiro so a profundidade, depois a cor: a transparencia da nevoa nunca mostra o avesso do proprio morro. */
    private static void twice(Runnable draw) {
        if ((skip & 32) != 0) { draw.run(); return; }
        RenderSystem.colorMask(false, false, false, false);
        send("Mute", 1);
        draw.run();
        send("Mute", 0);
        RenderSystem.colorMask(true, true, true, true);
        draw.run();
    }

    /** So o que esta sumindo precisa da passada extra de profundidade. */
    private static void once(Runnable draw, boolean fading) { if (fading) twice(draw); else draw.run(); }

    private static java.lang.invoke.MethodHandle iris;
    private static boolean irisChecked;

    static boolean shaderpack() {
        if (!irisChecked) {
            irisChecked = true;
            try {
                var api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                var one = api.getMethod("getInstance").invoke(null);
                iris = java.lang.invoke.MethodHandles.publicLookup().unreflect(api.getMethod("isShaderPackInUse")).bindTo(one);
            } catch (ReflectiveOperationException | LinkageError e) { iris = null; }
        }
        if (iris == null) return false;
        try { return (boolean) iris.invoke(); } catch (Throwable e) { return false; }
    }

    private static void giants(Vec3 eye, int cut, float start, boolean soft, net.minecraft.client.renderer.culling.Frustum view) {
        var town = SmpSkylineClient.mesh(Math.hypot(eye.x, eye.z));
        if (town != null && Math.hypot(eye.x, eye.z) < SmpSkyline.RANGE + 340 && view.isVisible(new AABB(-SmpSkyline.HALF, SmpLod.BASE - 8, -SmpSkyline.HALF, SmpSkyline.HALF, 640, SmpSkyline.HALF))) {
            band(cut, start, SmpSkyline.RANGE * 1.25f, SmpSkyline.RANGE, .85f, 260);
            send("Offset", (float) -eye.x, (float) -eye.y, (float) -eye.z);
            town.bind();
            once(town::draw, soft || Math.hypot(eye.x, eye.z) > SmpSkyline.RANGE - 260 - SmpSkyline.HALF * 1.42);
        }
        for (var m : MARKS.values()) {
            double d = Math.hypot(m.midX - eye.x, m.midZ - eye.z);
            if (d > m.range + 700 || !view.isVisible(new AABB(m.x, SmpLod.BASE - 8, m.z, 2 * m.midX - m.x, 640, 2 * m.midZ - m.z))) continue;
            for (int part = 0; part < 2; part++) {
                if (m.mesh[part] == null) continue;
                band(part == 0 ? cut : Math.max(cut, range() - 70), start, m.range * 1.2f, m.range, .84f, m.range * .3f);
                send("Offset", (float) (m.x - eye.x), (float) (SmpLod.BASE - eye.y), (float) (m.z - eye.z));
                var mesh = m.mesh[part];
                mesh.bind();
                once(() -> mesh.draw(m.x - eye.x, 2 * m.midX - m.x - eye.x, m.z - eye.z, 2 * m.midZ - m.z - eye.z, SmpLod.BASE - eye.y, 640 - eye.y), soft || d > m.range * .7f - 250);
            }
        }
    }

    private static void band(float near, float start, float end, float range, float haze, float fade) {
        send("Reach", near, start, end, range);
        // Bruma: nasce em zero na borda dos chunks, para a emenda nao aparecer, e fecha perto do limite da vista. Chuva a engrossa.
        send("Veil", (haze < 1 ? .5f : 1.1f) + 2.2f * (1 - clear), near, eyeHeight);
        haze(haze, fade);
    }

    private static final java.util.ArrayList<Patch> SHOWN = new java.util.ArrayList<>();

    /** Escolhe os pedacos do quadro e manda montar os que mudaram, poucos por vez. */
    private static void select(Vec3 eye, int cut, RenderLevelStageEvent event) {
        int jobs = 0;
        SHOWN.clear();
        for (var p : PATCHES.values()) {
            double dx = Math.max(0, Math.abs((p.x + .5) * TILE - eye.x) - TILE / 2.), dz = Math.max(0, Math.abs((p.z + .5) * TILE - eye.z) - TILE / 2.), d = Math.hypot(dx, dz);
            if (d > range() + 80) continue;
            if (p.dirty && !p.building && jobs < 3) {
                jobs++;
                p.dirty = false;
                p.building = true;
                build(p);
            }
            // So o canto que passa da faixa precisa das duas passadas; as outras desenham uma vez.
            p.fading = Math.hypot(Math.abs((p.x + .5) * TILE - eye.x) + TILE / 2., Math.abs((p.z + .5) * TILE - eye.z) + TILE / 2.) > range() - FADE;
            p.shown = d < 230 && p.fine != null || p.coarse == null ? p.fine : p.coarse;
            if (d > range() || p.shown == null || !p.open && d + 91 < cut) continue;
            if (event.getFrustum().isVisible(new AABB(p.x * TILE, SmpLod.BASE, p.z * TILE, p.x * TILE + TILE, SmpLod.BASE + p.highest + 2, p.z * TILE + TILE))) { p.away = d; SHOWN.add(p); }
        }
        // Do mais perto para o mais longe: o que esta atras de um morro nem chega a ser pintado.
        SHOWN.sort(java.util.Comparator.comparingDouble(p -> p.away));
    }

    /** Largura da faixa em que uma ilha some. */
    private static final int FADE = 90;

    private static void patch(Patch p, Vec3 eye, int cut, float start, float end) {
        send("Reach", p.open ? 0 : cut, start, end, range());
        send("Offset", (float) (p.x * TILE - eye.x), (float) (SmpLod.BASE - eye.y), (float) (p.z * TILE - eye.z));
        p.shown.bind();
        double x = p.x * TILE - eye.x, z = p.z * TILE - eye.z, y = SmpLod.BASE - eye.y;
        p.shown.draw(x, x + TILE, z, z + TILE, y, y + p.highest + 2);
    }

    private static void build(Patch p) {
        var copy = new Relief(N * N);
        int high = 0;
        for (int k = 0; k < N * N; k++) {
            copy.take(p.tile, k, k);
            high = Math.max(high, Math.max(SmpLod.lift(copy.top[k]), SmpLod.lift(copy.crown[k])));
        }
        p.highest = high;
        int at = epoch;
        later(() -> {
            mesh(o -> columns(o, copy, 1), at, vb -> { if (p.fine != null) p.fine.close(); p.fine = keep(p, vb); });
            mesh(o -> columns(o, copy, 2), at, vb -> { if (p.coarse != null) p.coarse.close(); p.coarse = keep(p, vb); p.building = false; });
        });
    }

    /** O pedaco pode ter saido do mapa enquanto a malha era montada. */
    private static Mesh keep(Patch p, Mesh vb) {
        if (PATCHES.get(ChunkPos.asLong(p.x, p.z)) == p) return vb;
        if (vb != null) vb.close();
        return null;
    }

    private static void haze(float most, float fade) {
        var u = shader.getUniform("Haze");
        if (u == null) return;
        u.set(most, fade);
        u.upload();
    }

    private static void send(String name, float a) {
        var u = shader.getUniform(name);
        if (u == null) return;
        u.set(a);
        u.upload();
    }

    private static void send(String name, float a, float b, float c) {
        var u = shader.getUniform(name);
        if (u == null) return;
        u.set(a, b, c);
        u.upload();
    }

    private static void send(String name, float a, float b, float c, float d) {
        var u = shader.getUniform(name);
        if (u == null) return;
        u.set(a, b, c, d);
        u.upload();
    }

    private static int seaHole;
    private static long wholeAt;
    private static boolean wholeNow;

    /** Todos os chunks ate essa distancia ja chegaram. Confere dez vezes por segundo. */
    private static boolean whole(ClientLevel level, Vec3 eye, int radius) {
        long now = System.currentTimeMillis();
        if (now - wholeAt < 100) return wholeNow;
        wholeAt = now;
        int x = Mth.floor(eye.x) >> 4, z = Mth.floor(eye.z) >> 4, r = (radius >> 4) + 1;
        for (int i = -r; i <= r; i++) for (int j = -r; j <= r; j++)
            if (Math.hypot(i, j) * 16 < radius + 12 && !loaded(level, x + i, z + j)) return wholeNow = false;
        return wholeNow = true;
    }

    private static VertexBuffer disc(int hole) {
        try (var memory = new ByteBufferBuilder(1 << 16)) {
            var o = new BufferBuilder(memory, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            int[] rings = java.util.stream.IntStream.concat(java.util.stream.IntStream.of(hole), java.util.stream.IntStream.of(40, 90, 160, 260, 400, 650, 1100, 2400).filter(r -> r > hole)).toArray();
            for (int r = 0; r + 1 < rings.length; r++) for (int k = 0; k < 48; k++) {
                double a = k * Math.PI / 24, b = (k + 1) * Math.PI / 24;
                for (var p : new double[][]{{a, rings[r]}, {b, rings[r]}, {b, rings[r + 1]}, {a, rings[r + 1]}})
                    o.addVertex((float) (Math.cos(p[0]) * p[1]), 0, (float) (Math.sin(p[0]) * p[1])).setColor(-1);
            }
            var vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
            vb.bind();
            vb.upload(o.buildOrThrow());
            return vb;
        }
    }

    /** Numeros para o QA: pedacos guardados, desenhaveis e marcos. */
    static String stats() {
        return "LOD pedacos=" + PATCHES.size() + " vistos=" + PATCHES.values().stream().filter(p -> p.seen != 0).count() + " quadrados=" + painted + " marcos=" + MARKS.keySet() + " claro=" + clear + " mar=" + wet + " nevoa=" + realFog + " capital=" + SmpSkylineClient.quads() + " agua=" + java.util.Arrays.toString(SmpLodSea.color()) + "/" + java.util.Arrays.toString(water);
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent
        static void shaders(RegisterShadersEvent event) throws java.io.IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "lod"), DefaultVertexFormat.POSITION_COLOR_NORMAL), s -> shader = s);
        }
    }
}
