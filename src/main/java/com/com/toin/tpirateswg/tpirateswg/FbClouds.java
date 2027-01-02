package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Nuvens de verdade em blocos: puffs no tempo bom, torres escuras na tempestade, no lugar onde a chuva esta.
 * A forma e montada fora da thread do jogo em pedacos que so mudam de detalhe com a distancia; a placa de video recebe malha pronta e mais nada.
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbClouds {
    static final int BASE = 192, DEEP = -84, N = 32, TALL = 320, REACH = 4000;
    /** No Mar do Ceu as ilhas boiam acima de um mar de nuvens; no resto do mundo as nuvens ficam sobre a cabeca. */
    static int base(double wx) { return wx > 47000 ? DEEP : BASE; }
    /** 1 = enxerga; cegueira e escuridao apagam as nuvens junto com o resto do mundo. */
    private static float sight = 1, sightBefore = 1;
    static float sight(float partial) { return Mth.lerp(partial, sightBefore, sight); }
    private static float eyes(net.minecraft.world.entity.LivingEntity p) {
        if (p.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)) return 0;
        // Debaixo d'agua, na lava ou na neve fofa a nevoa cobre tudo antes de chegar nelas.
        if (net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return 0;
        var dark = p.getEffect(net.minecraft.world.effect.MobEffects.DARKNESS);
        return dark == null ? 1 : 1 - dark.getBlendFactor(p, 1);
    }
    /** Deriva das frentes de SmpClimate.front, para nuvem e chuva andarem juntas. */
    static final double DX = 1500 / 26000., DZ = -1500 / 61000.;
    private static final int[] SPLIT = {0, 440, 1150}, LIFE = {160, 420, 900};

    private static ShaderInstance shader;
    private static final Map<Long, Node> NODES = new HashMap<>();
    private static final AtomicInteger BUSY = new AtomicInteger();
    private static final ThreadLocal<ByteBufferBuilder[]> MEMORY = ThreadLocal.withInitial(() -> new ByteBufferBuilder[]{new ByteBufferBuilder(1 << 20), new ByteBufferBuilder(1 << 18)});
    private static final Random RANDOM = new Random();
    private static ExecutorService worker;
    private static boolean storms;
    private static int epoch;
    private static long seed = Long.MIN_VALUE;
    private static byte[] table = new byte[512];
    private static Vec3 flashAt = Vec3.ZERO;
    private static float flash, flashBefore;
    private static final java.util.concurrent.atomic.AtomicBoolean HELD = new java.util.concurrent.atomic.AtomicBoolean();
    static int drawn, quads, faces;
    static long worked;

    private FbClouds() {}

    private static final class Node {
        final int level, x, z;
        VertexBuffer solid, soft;
        /** Primeiro quadrado de cada lado (oeste, leste, baixo, cima, norte, sul) na malha solida, e o total no fim. */
        int[] sides = new int[7];
        long built = Long.MIN_VALUE, seen;
        boolean asked, ready;
        float top;

        Node(int level, int x, int z) { this.level = level; this.x = x; this.z = z; }
        int size() { return 256 << level; }
        void close() { if (solid != null) solid.close(); if (soft != null) soft.close(); solid = soft = null; }
    }

    private record Work(Node node, int epoch, long time, MeshData solid, MeshData soft, float top, int[] sides) {}

    private static final java.util.concurrent.ConcurrentLinkedQueue<Work> DONE = new java.util.concurrent.ConcurrentLinkedQueue<>();

    // ---- Forma ---------------------------------------------------------------------------------------------------------

    private static double grad(int h, double x, double y, double z) {
        return switch (h & 15) {
            case 0, 12 -> x + y; case 1, 13 -> y - x; case 2 -> x - y; case 3 -> -x - y; case 4 -> x + z; case 5 -> z - x; case 6 -> x - z; case 7 -> -x - z;
            case 8 -> y + z; case 9, 14 -> z - y; case 10 -> y - z; default -> -y - z;
        };
    }

    static double noise(byte[] p, double x, double y, double z) {
        int xi = Mth.floor(x), yi = Mth.floor(y), zi = Mth.floor(z);
        x -= xi; y -= yi; z -= zi;
        xi &= 255; yi &= 255; zi &= 255;
        double u = x * x * x * (x * (x * 6 - 15) + 10), v = y * y * y * (y * (y * 6 - 15) + 10), w = z * z * z * (z * (z * 6 - 15) + 10);
        int a = (p[xi] & 255) + yi, b = (p[xi + 1] & 255) + yi, aa = (p[a & 255] & 255) + zi, ab = (p[a + 1 & 255] & 255) + zi, ba = (p[b & 255] & 255) + zi, bb = (p[b + 1 & 255] & 255) + zi;
        return Mth.lerp(w, Mth.lerp(v, Mth.lerp(u, grad(p[aa & 255], x, y, z), grad(p[ba & 255], x - 1, y, z)), Mth.lerp(u, grad(p[ab & 255], x, y - 1, z), grad(p[bb & 255], x - 1, y - 1, z))),
                Mth.lerp(v, Mth.lerp(u, grad(p[aa + 1 & 255], x, y, z - 1), grad(p[ba + 1 & 255], x - 1, y, z - 1)), Mth.lerp(u, grad(p[ab + 1 & 255], x, y - 1, z - 1), grad(p[bb + 1 & 255], x - 1, y - 1, z - 1))));
    }

    /** Quanto de nuvem ha nesta coluna; acima de zero, tem. */
    static double body(byte[] p, double x, double z, double morph, float humid, float rain) {
        double c = .5 + .62 * noise(p, x / 430, morph * .22, z / 430) + .34 * noise(p, x / 170 + 40, morph * .5, z / 170) + .14 * noise(p, x / 66, morph, z / 66 + 90);
        return (c - Mth.lerp(rain, Mth.lerp(humid, .64, .44), .08)) / .30;
    }

    /** Monta um pedaco. Roda fora da thread do jogo e so le dados imutaveis. */
    private static Work build(Node node, int epoch, long now, byte[] p, boolean storms) {
        long began = System.nanoTime();
        int voxel = 8 << node.level, tall = TALL / voxel, side = N + 2;
        double ox = (double) node.x * node.size(), oz = (double) node.z * node.size(), wx = ox + now * DX, wz = oz + now * DZ;
        var clima = SmpClimate.CLIENT;
        // O clima muda devagar: uma amostra a cada quatro blocos de nuvem basta.
        int grid = 10;
        float[][] wet = new float[3][grid * grid];
        for (int i = 0; i < grid; i++) for (int k = 0; k < grid; k++) {
            double x = wx + (i * 4 - 1) * voxel, z = wz + (k * 4 - 1) * voxel;
            float rain = clima.rain(x, z, now);
            wet[0][i + k * grid] = storms ? rain * .6f : clima.humid(x, z, now);
            wet[1][i + k * grid] = rain;
            wet[2][i + k * grid] = rain > .02f ? clima.thunder(x, z, now) : 0;
        }
        byte[] cell = new byte[side * side * tall];
        float[] gloom = new float[side * side];
        double morph = now / 2600.;
        int highest = 0;
        for (int i = 0; i < side; i++) for (int k = 0; k < side; k++) {
            float gx = i / 4f, gz = k / 4f;
            int g = Math.min(grid - 2, (int) gx), h = Math.min(grid - 2, (int) gz);
            float fx = gx - g, fz = gz - h;
            float[] w = new float[3];
            for (int n = 0; n < 3; n++) w[n] = Mth.lerp(fz, Mth.lerp(fx, wet[n][g + h * grid], wet[n][g + 1 + h * grid]), Mth.lerp(fx, wet[n][g + (h + 1) * grid], wet[n][g + 1 + (h + 1) * grid]));
            boolean deep = wx > 47000;
            float humid = deep ? .9f : w[0], rain = deep ? Math.min(.35f, w[1]) : w[1], storm = deep ? 0 : w[2];
            gloom[i + k * side] = Math.min(1, rain * .55f + storm * .45f);
            if (storms && rain < .03f) continue;
            double x = ox + (i - .5) * voxel, z = oz + (k - .5) * voxel;
            double body = body(p, x, z, morph, humid, rain);
            if (body < -.12) continue;
            double lift = Math.min(1.25, Math.max(0, body));
            double tower = Mth.clamp(.5 + 1.1 * noise(p, x / 210 + 7, morph * .3, z / 210 - 31), 0, 1);
            double high = lift * (34 + 62 * humid + 22 * rain) * (.55 + .95 * tower) + storm * lift * (30 + 190 * tower * tower);
            if (deep) high = Math.min(high, 62);
            double low = (1 - Math.min(1, lift * 1.7)) * 22 * (1 - .6 * rain);
            int most = Math.min(tall, (int) ((high * 1.9 + 26) / voxel) + 1);
            for (int y = 0; y < most; y++) {
                double at = (y + .5) * voxel;
                double puff = .95 * noise(p, x / 74, at / 58 - morph * .8, z / 74) + (node.level < 2 ? .55 * noise(p, x / 30 + 11, at / 26 - morph, z / 30) : 0);
                double in = Math.min(high * (1 + .95 * puff) - at, at - low - 15 * puff) + (body < 0 ? body * 90 : 0);
                if (in > 0) cell[i + side * (k + side * y)] = 2;
                else if (in > -5.5 && node.level == 0) cell[i + side * (k + side * y)] = 1;
                else continue;
                highest = Math.max(highest, y + 1);
            }
        }
        // Luz que chega de cima: quanto mais nuvem por cima, mais escuro.
        byte[] light = new byte[cell.length];
        for (int i = 0; i < side; i++) for (int k = 0; k < side; k++) {
            float over = 0;
            for (int y = tall - 1; y >= 0; y--) {
                int at = i + side * (k + side * y);
                light[at] = (byte) Math.round(15 * (.12f + .88f * (float) Math.exp(-over / 62)));
                if (cell[at] == 2) over += voxel;
            }
        }
        var memory = MEMORY.get();
        var solid = new BufferBuilder(memory[0], VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_NORMAL);
        var soft = new BufferBuilder(memory[1], VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_NORMAL);
        // Um lado de cada vez, para o desenho pular os que estao de costas. Faixas iguais e vizinhas viram um quadrado so.
        int[] sides = new int[7], made = new int[1];
        for (int f = 0; f < 6; f++) {
            sides[f] = made[0];
            int nx = f == 0 ? -1 : f == 1 ? 1 : 0, ny = f == 2 ? -1 : f == 3 ? 1 : 0, nz = f == 4 ? -1 : f == 5 ? 1 : 0;
            boolean alongZ = nx != 0, flat = ny != 0;
            // Nas faces deitadas a faixa cresce de fila em fila; nas de pe, de andar em andar.
            for (int o = 0; o < (flat ? highest : N); o++) {
                List<int[]> open = new ArrayList<>(), next = new ArrayList<>();
                for (int step = 0; step < (flat ? N : highest); step++) {
                    int y = flat ? o : step, row = (flat ? step : o) + 1, from = -1, kind = 0;
                    for (int s = 1; s <= N + 1; s++) {
                        int here = 0;
                        if (s <= N) {
                            int i = alongZ ? row : s, k = alongZ ? s : row, at = i + side * (k + side * y), me = cell[at];
                            if (me != 0) {
                                int up = y + ny, other = up < 0 || up >= tall ? 0 : cell[i + nx + side * (k + nz + side * up)];
                                if (other < me && !(me == 1 && other != 0)) {
                                    int l = other == 0 && up >= 0 && up < tall && ny == 0 ? Math.max(light[at], light[i + nx + side * (k + nz + side * up)]) : light[at];
                                    here = me << 12 | l << 4 | Math.round(15 * gloom[i + k * side]) | 1 << 16;
                                }
                            }
                        }
                        if (here == kind) continue;
                        if (kind != 0) next.add(grown(open, from - 1, s - 1, kind, step));
                        from = s;
                        kind = here;
                    }
                    for (var r : open) if (r[4] == step) face(r, o, solid, soft, voxel, f, made, nx, ny, nz);
                    var spare = open; open = next; next = spare; next.clear();
                }
                for (var r : open) face(r, o, solid, soft, voxel, f, made, nx, ny, nz);
            }
        }
        sides[6] = made[0];
        worked += System.nanoTime() - began;
        return new Work(node, epoch, now, solid.build(), soft.build(), highest * voxel, sides);
    }

    /** Faixa {comeco, fim, cor, primeira fila, fila seguinte a ultima}: continua a de baixo quando e igual, ou comeca outra. */
    private static int[] grown(List<int[]> open, int a, int b, int kind, int at) {
        for (var r : open) if (r[0] == a && r[1] == b && r[2] == kind && r[4] == at) { r[4] = at + 1; return r; }
        return new int[]{a, b, kind, at, at + 1};
    }

    private static void face(int[] r, int o, BufferBuilder solid, BufferBuilder soft, int v, int f, int[] made, int nx, int ny, int nz) {
        int kind = r[2], me = kind >> 12 & 3, a = r[0] * v, b = r[1] * v, c = r[3] * v, d = r[4] * v, e = o * v;
        var out = me == 2 ? solid : soft;
        if (me == 2) made[0]++;
        float x0, x1, y0, y1, z0, z1;
        if (ny != 0) { x0 = a; x1 = b; z0 = c; z1 = d; y0 = e; y1 = e + v; }
        else if (nx != 0) { z0 = a; z1 = b; y0 = c; y1 = d; x0 = e; x1 = e + v; }
        else { x0 = a; x1 = b; y0 = c; y1 = d; z0 = e; z1 = e + v; }
        int color = (me == 2 ? 255 : 92) << 24 | (kind >> 4 & 15) * 17 << 16 | (kind & 15) * 17 << 8;
        float[][] q = switch (f) {
            case 0 -> new float[][]{{x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}};
            case 1 -> new float[][]{{x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}};
            case 2 -> new float[][]{{x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}, {x0, y0, z1}};
            case 3 -> new float[][]{{x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}, {x0, y1, z0}};
            case 4 -> new float[][]{{x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}, {x1, y1, z0}};
            default -> new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
        };
        for (var w : q) out.addVertex(w[0], w[1], w[2]).setColor(color).setNormal(nx, ny, nz);
    }

    /** Quanto a camera esta dentro de uma nuvem, 0 a 1. Mesma conta da malha, num ponto so. */
    static float inside(double wx, double wy, double wz, long now) {
        boolean deep = wx > 47000;
        double at = wy - base(wx);
        if (flat() || at < -12 || at > TALL || wx < -47000 || seed == Long.MIN_VALUE || SmpClimate.CLIENT.rules == null) return 0;
        var p = table;
        var clima = SmpClimate.CLIENT;
        float rain = clima.rain(wx, wz, now), humid = storms ? rain * .6f : clima.humid(wx, wz, now), storm = rain > .02f ? clima.thunder(wx, wz, now) : 0;
        if (storms && rain < .03f) return 0;
        if (deep) { humid = .9f; rain = Math.min(.35f, rain); storm = 0; }
        double x = wx - now * DX, z = wz - now * DZ, morph = now / 2600.;
        double body = body(p, x, z, morph, humid, rain);
        if (body < -.12) return 0;
        double lift = Math.min(1.25, Math.max(0, body)), tower = Mth.clamp(.5 + 1.1 * noise(p, x / 210 + 7, morph * .3, z / 210 - 31), 0, 1);
        double high = lift * (34 + 62 * humid + 22 * rain) * (.55 + .95 * tower) + storm * lift * (30 + 190 * tower * tower);
        if (deep) high = Math.min(high, 62);
        double low = (1 - Math.min(1, lift * 1.7)) * 22 * (1 - .6 * rain);
        double puff = .95 * noise(p, x / 74, at / 58 - morph * .8, z / 74) + .55 * noise(p, x / 30 + 11, at / 26 - morph, z / 30);
        double in = Math.min(high * (1 + .95 * puff) - at, at - low - 15 * puff) + (body < 0 ? body * 90 : 0);
        return (float) Mth.clamp((in + 3) / 11, 0, 1);
    }

    // ---- Vida dos pedacos ---------------------------------------------------------------------------------------------------

    private static Node node(int level, int x, int z) { return NODES.computeIfAbsent((long) level << 60 | (x & 0x3FFFFFFFL) << 30 | z & 0x3FFFFFFFL, k -> new Node(level, x, z)); }

    static void clear() {
        epoch++;
        FbFlatClouds.clear();
        NODES.values().forEach(Node::close);
        NODES.clear();
        for (Work w; (w = DONE.poll()) != null; ) drop(w);
    }

    private static void drop(Work w) { if (w.solid != null) w.solid.close(); if (w.soft != null) w.soft.close(); HELD.set(false); BUSY.decrementAndGet(); }

    private static VertexBuffer upload(VertexBuffer old, MeshData mesh) {
        if (mesh == null) { if (old != null) old.close(); return null; }
        if (old == null) old = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        old.bind();
        old.upload(mesh);
        return old;
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { clear(); flash = 0; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        flashBefore = flash;
        sightBefore = sight;
        sight += (eyes(mc.player) - sight) * .35f;
        flash = Math.max(0, flash * (RANDOM.nextInt(4) == 0 ? 1.25f : .74f) - .02f);
        long now = mc.level.getGameTime();
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        if (mc.level.getSkyFlashTime() > 0 && flash < .5f) { flash = 1.3f; flashAt = new Vec3(eye.x + RANDOM.nextGaussian() * 90, base(eye.x) + 30, eye.z + RANDOM.nextGaussian() * 90); }
        else if (flash < .05f && RANDOM.nextInt(26) == 0 && SmpClimate.rules(mc.level)) {
            double a = RANDOM.nextDouble() * Math.TAU, d = 150 + 2200 * RANDOM.nextDouble(), x = eye.x + Math.cos(a) * d, z = eye.z + Math.sin(a) * d;
            if (SmpClimate.CLIENT.thunder(x, z, now) > .4f) { flash = 1; flashAt = new Vec3(x, base(x) + 25 + RANDOM.nextInt(60), z); }
        }
        if (now % 40 == 0) NODES.values().removeIf(n -> { if (n.asked || now - n.seen < 200 && n.seen <= now) return false; n.close(); return true; });
    }

    // ---- Desenho ------------------------------------------------------------------------------------------------------------

    /** So a folha de quadrados, como as nuvens do jogo. Com pacote de shader quem manda e a opcao dele. */
    static boolean flat() { return FbGraphics.get(FbGraphics.Opt.VOLUME) == 0 && !SmpLodClient.shaderpack(); }

    private static final List<Node> SHOW = new ArrayList<>();
    private static Node wanted;
    private static double want;

    private static double far(Node n, double x, double z) {
        double s = n.size(), dx = Math.max(Math.max(n.x * s - x, x - (n.x + 1) * s), 0), dz = Math.max(Math.max(n.z * s - z, z - (n.z + 1) * s), 0);
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static void ask(Node n, double d, long now, Frustum view) {
        n.seen = now;
        if (n.asked) return;
        long age = n.built == Long.MIN_VALUE ? Long.MAX_VALUE : now - n.built;
        if (age < LIFE[n.level] && age >= 0) return;
        // Primeiro o que falta, depois o mais velho; o que esta atras da camera espera.
        double s = n.size(), score = (n.ready ? 6000 - Math.min(5000, age) + d * .3 : d) + (view.isVisible(new AABB(n.x * s, ground, n.z * s, (n.x + 1) * s, ground + TALL, (n.z + 1) * s)) ? 0 : 900);
        if (score < want) { want = score; wanted = n; }
    }

    /** Desce para pedacos menores perto da camera. O pedaco grande continua na tela ate os quatro menores existirem. */
    private static void walk(Node n, double x, double z, long now, Frustum view, double reach) {
        double d = far(n, x, z);
        if (d > reach) return;
        if (n.level > 0 && d < SPLIT[n.level] * FbGraphics.of(FbGraphics.Opt.VOLUME, .5f, .5f, 1)) {
            boolean all = true;
            var sub = new Node[4];
            for (int i = 0; i < 4; i++) { sub[i] = node(n.level - 1, n.x * 2 + (i & 1), n.z * 2 + (i >> 1)); all &= sub[i].ready; }
            if (all || !n.ready) { for (var s : sub) walk(s, x, z, now, view, reach); if (!all) ask(n, d * .5, now, view); return; }
            for (var s : sub) ask(s, far(s, x, z), now, view);
            n.seen = now;
        } else ask(n, d, now, view);
        if (n.ready) SHOW.add(n);
    }

    /** Verdadeiro quando estas nuvens tomaram o lugar das do jogo. */
    public static boolean render(ClientLevel level, Matrix4f view, Matrix4f projection, float partial, double cx, double cy, double cz) {
        if (shader == null || !SmpClimate.rules(level)) return false;
        if (SmpLodClient.shaderpack()) return FbPackClouds.active(); // desenhadas depois da imagem do pacote
        if (cx < -47000) return true;
        // Dentro da fumaca do vulcao nao ha ceu nenhum.
        FbProbe.begin();
        draw(level, view, projection, partial, cx, cy, cz, false, 1 - Math.min(1, SmpVolcanoSmokeClient.strength() * 1.6f));
        FbProbe.end("NUVENS");
        return true;
    }

    static void draw(ClientLevel level, Matrix4f view, Matrix4f projection, float partial, double cx, double cy, double cz, boolean only, float alpha) {
        var mc = Minecraft.getInstance();
        alpha *= sight(partial);
        // Do diluvio em diante o ceu e dela: a fenda se abre onde estariam as nuvens.
        if (FbZenith.ON) alpha *= FbDelugeClient.clouds();
        if (shader == null || alpha < .01f || SmpClimate.CLIENT.rules == null || !FbGraphics.on(FbGraphics.Opt.NUVENS)) return;
        long now = level.getGameTime(), s = SmpClimate.CLIENT.rules.seed();
        if (storms != only || seed != s) {
            clear();
            storms = only;
            seed = s;
            var order = new byte[512];
            var r = new Random(s ^ 0x4E5556454DL);
            for (int i = 0; i < 256; i++) order[i] = (byte) i;
            for (int i = 255; i > 0; i--) { int j = r.nextInt(i + 1); byte t = order[i]; order[i] = order[j]; order[j] = t; }
            System.arraycopy(order, 0, order, 256, 256);
            table = order;
        }
        boolean flat = !only && flat();
        float seen = alpha;
        if (flat && !NODES.isEmpty() && BUSY.get() == 0) { NODES.values().forEach(Node::close); NODES.clear(); }
        for (int n = 0; n < 3; n++) {
            var w = DONE.poll();
            if (w == null) break;
            if (w.epoch != epoch) { drop(w); continue; }
            w.node.solid = upload(w.node.solid, w.solid);
            w.node.soft = upload(w.node.soft, w.soft);
            HELD.set(false);
            VertexBuffer.unbind();
            w.node.built = w.time;
            w.node.top = w.top;
            w.node.sides = w.sides;
            w.node.ready = true;
            w.node.asked = false;
            BUSY.decrementAndGet();
        }
        boolean fancy = mc.options.cloudStatus().get() == CloudStatus.FANCY || only;
        final int BASE = base(cx);
        ground = BASE;
        double time = now + partial, x = cx - time * DX, z = cz - time * DZ, reach = (fancy ? REACH : 2200) * FbGraphics.of(FbGraphics.Opt.NUVENS, 0, .35f, .65f, 1);
        if (flat) {
            drawn = 0;
            FbFlatClouds.draw(view, projection, x, BASE - cy, z, now, table, () -> light(FbFlatClouds.shader, level, view, projection, partial, seen, FbFlatClouds.reach()));
            return;
        }
        // O jogo corta a vista em quatro vezes a distancia de blocos; as nuvens vao muito alem.
        float f0 = .05f, f1 = 7000;
        var frustum = new Frustum(view, new Matrix4f(projection).m22(-(f1 + f0) / (f1 - f0)).m32(-2 * f1 * f0 / (f1 - f0)));
        frustum.prepare(x, cy, z);
        SHOW.clear();
        wanted = null;
        want = Double.MAX_VALUE;
        int r = (int) (reach / 1024) + 1, nx = Mth.floor(x / 1024), nz = Mth.floor(z / 1024);
        for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k++) walk(node(2, nx + i, nz + k), x, z, now, frustum, reach);
        if (wanted != null && BUSY.get() < 2) {
            if (worker == null) worker = Executors.newSingleThreadExecutor(t -> { var th = new Thread(t, "Nuvens"); th.setDaemon(true); th.setPriority(Thread.MIN_PRIORITY); return th; });
            var node = wanted;
            var p = table;
            int e = epoch;
            boolean o = only;
            node.asked = true;
            BUSY.incrementAndGet();
            worker.execute(() -> {
                try {
                    // A memoria so pode ser reaproveitada depois que a malha anterior foi enviada.
                    while (HELD.get()) Thread.sleep(2);
                    var made = build(node, e, now, p, o);
                    HELD.set(true);
                    DONE.add(made);
                } catch (Throwable t) { com.mojang.logging.LogUtils.getLogger().warn("Nuvem {} {} {}: {}", node.level, node.x, node.z, t.toString()); BUSY.decrementAndGet(); }
            });
        }
        if (SHOW.isEmpty()) { drawn = 0; return; }
        SHOW.removeIf(n -> n.solid == null && n.soft == null || !frustum.isVisible(new AABB(n.x * (double) n.size(), BASE, n.z * (double) n.size(), (n.x + 1) * (double) n.size(), BASE + n.top, (n.z + 1) * (double) n.size())));
        SHOW.sort((a, b) -> Double.compare(far(a, x, z), far(b, x, z)));
        drawn = SHOW.size();

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableCull();
        RenderSystem.setShader(() -> shader);
        light(shader, level, view, projection, partial, alpha, (float) reach);
        shader.safeGetUniform("Flash").set((float) (flashAt.x - cx), (float) (flashAt.y - cy), (float) (flashAt.z - cz), Mth.lerp(partial, flashBefore, flash));
        shader.apply();
        var offset = shader.getUniform("Offset");
        quads = faces = 0;
        // Onde a nuvem se dissolve, a profundidade vai antes: sem isso a parede de tras aparece por dentro.
        RenderSystem.colorMask(false, false, false, false);
        for (var n : SHOW) if (n.solid != null && (alpha < .99f || far(n, x, z) < 24 && cy > BASE - 24 || far(n, x, z) + n.size() * 1.42 > reach * .6)) one(n, n.solid, offset, x, cy, z);
        RenderSystem.colorMask(true, true, true, true);
        for (var n : SHOW) if (n.solid != null) one(n, n.solid, offset, x, cy, z);
        if (fancy && (only || FbGraphics.get(FbGraphics.Opt.VOLUME) > 2)) {
            RenderSystem.depthMask(false);
            for (int i = SHOW.size() - 1; i >= 0; i--) if (SHOW.get(i).soft != null) one(SHOW.get(i), SHOW.get(i).soft, offset, x, cy, z);
            RenderSystem.depthMask(true);
        }
        VertexBuffer.unbind();
        shader.clear();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** Cor da hora, do clima e do horizonte, e a emenda da profundidade com a vista ao longe. */
    private static void light(ShaderInstance shader, ClientLevel level, Matrix4f view, Matrix4f projection, float partial, float alpha, float reach) {
        var mc = Minecraft.getInstance();
        float a = -projection.m22(), b = -projection.m32(), near = mc.options.getEffectiveRenderDistance() * 16;
        float angle = level.getTimeOfDay(partial), sun = level.getSunAngle(partial), day = Mth.clamp(Mth.cos(angle * Mth.TWO_PI) * 2 + .5f, 0, 1);
        float wet = SmpClimateClient.rain;
        var base = SmpClimateClient.sky(new Vec3(day * .9 + .10, day * .9 + .11, day * .84 + .17), true).scale(1 - .16 * wet);
        float[] dawn = level.effects().getSunriseColor(angle, partial);
        float glow = dawn == null ? 0 : dawn[3] * (1 - .8f * wet) * (1 - SmpClimateClient.eclipse);
        var fog = RenderSystem.getShaderFogColor();
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, view, projection, mc.getWindow());
        shader.safeGetUniform("Slab").set(a, b, Math.max(b * .3f, b - (a - 1) * near * 1.1f));
        shader.safeGetUniform("Day").set((float) base.x, (float) base.y, (float) base.z, alpha);
        shader.safeGetUniform("Dawn").set(dawn == null ? 0 : dawn[0], dawn == null ? 0 : dawn[1], dawn == null ? 0 : dawn[2], glow);
        shader.safeGetUniform("Sun").set(-Mth.sin(sun), Mth.cos(sun), 0f);
        shader.safeGetUniform("Haze").set(fog[0], fog[1], fog[2], reach);
    }

    private static int ground = BASE;

    private static void one(Node n, VertexBuffer mesh, com.mojang.blaze3d.shaders.Uniform offset, double x, double y, double z) {
        if (offset == null) return;
        double ox = n.x * (double) n.size() - x, oy = ground - y, oz = n.z * (double) n.size() - z;
        offset.set((float) ox, (float) oy, (float) oz);
        offset.upload();
        mesh.bind();
        if (mesh != n.solid) { mesh.draw(); quads++; return; }
        // Lado que esta de costas para a camera em todo o pedaco nem vai para o video.
        int seen = (ox + n.size() > 0 ? 1 : 0) | (ox < 0 ? 2 : 0) | (oy + n.top > 0 ? 4 : 0) | (oy < 0 ? 8 : 0) | (oz + n.size() > 0 ? 16 : 0) | (oz < 0 ? 32 : 0);
        // A lista de indices e uma so para o jogo inteiro e troca de tamanho quando cresce.
        var type = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS).type();
        for (int f = 0; f < 6; f++) {
            if ((seen >> f & 1) == 0) continue;
            int g = f;
            while (g < 5 && (seen >> g + 1 & 1) != 0) g++;
            int from = n.sides[f] * 6, count = n.sides[g + 1] * 6 - from;
            if (count > 0) { GL11.glDrawElements(GL11.GL_TRIANGLES, count, type.asGLType, (long) from * type.bytes); quads++; faces += count / 6; }
            f = g;
        }
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent static void shaders(RegisterShadersEvent e) throws java.io.IOException {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "nuvem"), DefaultVertexFormat.POSITION_COLOR_NORMAL), s -> shader = s);
            e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "nuvemplana"), DefaultVertexFormat.POSITION_COLOR), s -> FbFlatClouds.shader = s);
        }
    }
}
