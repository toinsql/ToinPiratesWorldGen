package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Nuvens como as do jogo: uma folha so de quadrados lisos no ceu. Ficam no mesmo lugar das nuvens de volume, onde o clima manda, e escurecem onde chove.
 * A folha inteira e uma malha e um desenho; so e refeita, fora da thread do jogo, quando a camera anda ou o clima muda.
 */
final class FbFlatClouds {
    /** Lado de um quadrado, o mesmo do jogo, e quantos ha em cada lado da folha. */
    static final int CELL = 12, N = 128;
    /** Quadrado maior que isto faria o sumico da beirada sair em riscos, porque a cor e dada nos cantos. */
    private static final int LIFE = 400, MOST = 6;
    static ShaderInstance shader;
    private static ExecutorService worker;
    private static ByteBufferBuilder memory;
    private static VertexBuffer mesh;
    private static final AtomicReference<Made> DONE = new AtomicReference<>();
    private static volatile boolean busy;
    private static boolean empty;
    private static int epoch, atX, atZ;
    private static long built = Long.MIN_VALUE;
    static int quads;

    private FbFlatClouds() {}

    private record Made(MeshData mesh, int epoch, int x, int z, long time, int quads) {}

    static float reach() { return CELL * N / 2f * .94f; }

    static void clear() {
        epoch++;
        built = Long.MIN_VALUE;
        if (mesh != null) mesh.close();
        mesh = null;
        empty = true;
    }

    /** Quadrados {x0, z0, x1, z1, tom} que cobrem a folha; vizinhos do mesmo tom viram um so. O tom vai de 1 (limpo) a 16 (temporal). */
    static java.util.List<int[]> sheet(byte[] tone, int n) {
        var out = new java.util.ArrayList<int[]>();
        for (int z = 0; z < n; z++) for (int x = 0; x < n; x++) {
            int t = tone[x + z * n];
            if (t == 0) continue;
            int w = 1, h = 1;
            while (w < MOST && x + w < n && tone[x + w + z * n] == t) w++;
            grow: for (; h < MOST && z + h < n; h++) for (int i = 0; i < w; i++) if (tone[x + i + (z + h) * n] != t) break grow;
            for (int k = 0; k < h; k++) java.util.Arrays.fill(tone, x + (z + k) * n, x + w + (z + k) * n, (byte) 0);
            out.add(new int[]{x, z, x + w, z + h, t});
        }
        return out;
    }

    /** Flocos soltos no tempo bom, mais deles no ar umido e ceu fechado onde chove. */
    static boolean cloud(byte[] p, double x, double z, double morph, float humid, float rain) {
        double c = .5 + .30 * FbClouds.noise(p, x / 330, morph * .15, z / 330) + .42 * FbClouds.noise(p, x / 120 + 40, morph * .3, z / 120) + .34 * FbClouds.noise(p, x / 44, morph * .5, z / 44 + 90);
        return c > Mth.lerp(rain, Mth.lerp(humid, .70, .55), .10);
    }

    private static Made build(int epoch, int cx, int cz, long now, byte[] table) {
        var tone = new byte[N * N];
        int grid = N / 4 + 1;
        float[] humid = new float[grid * grid], rain = new float[grid * grid], storm = new float[grid * grid];
        var clima = SmpClimate.CLIENT;
        double ox = (cx - N / 2) * (double) CELL, oz = (cz - N / 2) * (double) CELL, sx = ox + now * FbClouds.DX, sz = oz + now * FbClouds.DZ;
        // O clima muda devagar: uma amostra a cada quatro quadrados basta.
        for (int i = 0; i < grid; i++) for (int k = 0; k < grid; k++) {
            double x = sx + i * 4 * CELL, z = sz + k * 4 * CELL; int at = i + k * grid;
            rain[at] = clima.rain(x, z, now); humid[at] = clima.humid(x, z, now); storm[at] = rain[at] > .02f ? clima.thunder(x, z, now) : 0;
        }
        for (int i = 0; i < N; i++) for (int k = 0; k < N; k++) {
            int g = i >> 2, h = k >> 2, at = g + h * grid; float fx = (i & 3) / 4f, fz = (k & 3) / 4f;
            boolean deep = sx + i * CELL > 47000;
            float wet = lerp(rain, at, grid, fx, fz), damp = deep ? .9f : lerp(humid, at, grid, fx, fz), bolt = deep ? 0 : lerp(storm, at, grid, fx, fz);
            if (deep) wet = Math.min(.35f, wet);
            if (!cloud(table, ox + (i + .5) * CELL, oz + (k + .5) * CELL, now / 2600., damp, wet)) continue;
            tone[i + k * N] = (byte) (1 + Math.round(15 * Math.min(1, wet * .55f + bolt * .45f)));
        }
        if (memory == null) memory = new ByteBufferBuilder(1 << 18);
        var out = new BufferBuilder(memory, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        var all = sheet(tone, N);
        for (var q : all) {
            int c = 0xFFFF0000 | (q[4] - 1) * 17 << 8; float x0 = q[0] * CELL, z0 = q[1] * CELL, x1 = q[2] * CELL, z1 = q[3] * CELL;
            out.addVertex(x0, 0, z0).setColor(c); out.addVertex(x0, 0, z1).setColor(c); out.addVertex(x1, 0, z1).setColor(c); out.addVertex(x1, 0, z0).setColor(c);
        }
        return new Made(out.build(), epoch, cx - N / 2, cz - N / 2, now, all.size());
    }
    private static float lerp(float[] v, int at, int grid, float x, float z) { return Mth.lerp(z, Mth.lerp(x, v[at], v[at + 1]), Mth.lerp(x, v[at + grid], v[at + grid + 1])); }

    /** x e z ja sem a deriva do vento, na conta das nuvens. */
    static void draw(Matrix4f view, Matrix4f projection, double x, double y, double z, long now, byte[] table, Runnable uniforms) {
        var made = DONE.getAndSet(null);
        if (made != null) {
            if (made.epoch == epoch) {
                empty = made.mesh == null;
                if (!empty) {
                    if (mesh == null) mesh = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
                    mesh.bind(); mesh.upload(made.mesh); VertexBuffer.unbind();
                }
                atX = made.x; atZ = made.z; built = made.time; quads = made.quads;
            } else if (made.mesh != null) made.mesh.close();
            busy = false;
        }
        int cx = Mth.floor(x / CELL), cz = Mth.floor(z / CELL);
        // A beirada some antes do fim da folha, entao ha seis quadrados de sobra para andar sem refazer nada.
        boolean old = built == Long.MIN_VALUE || now - built > LIFE || now < built || Math.abs(cx - atX - N / 2) > 3 || Math.abs(cz - atZ - N / 2) > 3;
        if (old && !busy) {
            busy = true;
            if (worker == null) worker = Executors.newSingleThreadExecutor(t -> { var th = new Thread(t, "Nuvens lisas"); th.setDaemon(true); th.setPriority(Thread.MIN_PRIORITY); return th; });
            int e = epoch;
            worker.execute(() -> {
                try { DONE.set(build(e, cx, cz, now, table)); }
                catch (Throwable t) { com.mojang.logging.LogUtils.getLogger().warn("Nuvens lisas: {}", t.toString()); busy = false; }
            });
        }
        if (empty || mesh == null || shader == null) return;
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.disableCull();
        RenderSystem.setShader(() -> shader);
        uniforms.run();
        shader.safeGetUniform("Offset").set((float) (atX * (double) CELL - x), (float) y, (float) (atZ * (double) CELL - z));
        mesh.bind();
        mesh.drawWithShader(view, projection, shader);
        VertexBuffer.unbind();
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
}
