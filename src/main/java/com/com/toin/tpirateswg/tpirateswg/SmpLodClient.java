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
    record Relief(byte[] top, byte[] crown, byte[] under, byte[] base, int[] ground, int[] soil, int[] flank, int[] leaf, int[] twig) {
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
        /** Corta na borda dos chunks; e transparente, em duas passadas. */
        boolean edge, veil;
        double away;
        /** Quadro dele no atlas de cores, ou -1, e o nivel de qualidade em que a malha foi montada. */
        int page = -1, built = -1;
        Mesh fine, coarse, shown;
        Patch(int x, int z) { this.x = x; this.z = z; }
        void close() {
            if (fine != null) fine.close();
            if (coarse != null) coarse.close();
            fine = coarse = shown = null;
            SmpLodAtlas.free(page);
            page = -1;
        }
    }

    /** Um cubo de espaco do marco, relativo ao canto dele. */
    private record Chunk(Mesh mesh, double x0, double y0, double z0, double x1, double y1, double z1) {}

    /**
     * Parte 0: a escultura, vista desde a borda dos chunks. Parte 1: o chao em volta, que so entra onde os pedacos finos acabam.
     * Cada parte em tres tamanhos de cubo: de longe o cubo original nao chega a dois pontos na tela.
     */
    private record Mark(int x, int z, int range, int cell, double midX, double midZ, java.util.List<java.util.List<java.util.List<Chunk>>> parts) {
        void close() { for (var part : parts) for (var size : part) for (var c : size) c.mesh.close(); }
    }

    /** Quanto a vista pode gastar. Alcance, colunas de perto e de longe, onde troca uma pela outra, tamanho aceito de um cubo de marco na tela. */
    enum Quality {
        BATATA(.55f, null, new SmpLodMesh.Shape(8, 3, 5, false, false), 0, 2000, 14),
        BAIXA(.8f, new SmpLodMesh.Shape(4, 2, 3, false, true), new SmpLodMesh.Shape(8, 3, 5, false, true), 90, 2400, 9),
        MEDIA(1, new SmpLodMesh.Shape(4, 1, 2, true, true), new SmpLodMesh.Shape(8, 2, 4, false, true), 210, 3700, 6),
        ALTA(1, new SmpLodMesh.Shape(2, 0, 0, true, true), new SmpLodMesh.Shape(4, 0, 1, true, true), 210, 60000, 3.5f);
        final float reach, dot;
        final SmpLodMesh.Shape fine, coarse;
        /** Ate onde vai a coluna fina se sobrar folga, e o teto de faces por quadro que decide isso. */
        final int turn, faces;
        Quality(float reach, SmpLodMesh.Shape fine, SmpLodMesh.Shape coarse, int turn, int faces, float dot) { this.faces = faces; this.reach = reach; this.fine = fine; this.coarse = coarse; this.turn = turn; this.dot = dot; }
    }

    static Quality quality() { return Quality.values()[Math.clamp(FbGraphics.get(FbGraphics.Opt.VISTA) - 1, 0, 3)]; }

    private static final Map<Long, Patch> PATCHES = new HashMap<>();
    private static final Map<String, Mark> MARKS = new HashMap<>();
    private static final ConcurrentLinkedQueue<Runnable> UPLOADS = new ConcurrentLinkedQueue<>();
    private static ExecutorService mesher;
    /** shader faz tudo (borda, sumico, shaderpack); os outros sao as versoes enxutas para o que esta inteiro na tela. */
    private static ShaderInstance shader, map, mapEdge, box, tide, now;
    private static VertexBuffer sea;
    private static Mesh flood;
    private static float floodStart, floodEnd;
    private static ClientLevel world;
    private static boolean on;
    private static float eyeHeight, drowned;
    /** So o QA desliga, para comparar os quadros por segundo. */
    static boolean muted;
    /** Partes que o QA desliga para medir: 1 mar, 2 ilhas, 4 marcos, 8 leitura da agua, 16 corte de lados, 32 segunda passada, 64 pintura. */
    static int skip;
    private static int epoch;
    /** Visibilidade (tempestade, cegueira, fumaca), presenca de mar e cor da agua, todas com transicao suave. */
    private static float clear, wet, setFog, realFog = 1e6f;
    private static float[] water;
    /** Cor da agua na borda do mapa carregado, em volta da camera: de perto ela muda de bioma para bioma, e o mar de longe acompanha cada lado. */
    static final int SIDES = 16;
    private static final float[][] round = new float[SIDES][], goal = new float[SIDES][];
    private static final float[] tones = new float[SIDES * 4];
    private static boolean balanced;
    /** Ate onde o mapa ja chegou em todos os lados. Navegando depressa, ou num servidor lento, e bem menos que a distancia pedida. */
    private static float arrived, arriving;

    static void hello(SmpLod.Hello p) { on = p.on(); }

    static boolean active() { return on && !muted && FbGraphics.on(FbGraphics.Opt.VISTA) && shader != null && map != null && mapEdge != null && box != null && tide != null && clear > .004f; }

    private static int range() {
        var q = quality();
        return q.reach >= 1 ? SmpLod.RANGE : Math.min(SmpLod.RANGE, Math.max((int) (SmpLod.RANGE * q.reach), Minecraft.getInstance().options.getEffectiveRenderDistance() * 16 + 64));
    }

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
        if (!on || level != world || level.dimension() != Level.OVERWORLD || !FbGraphics.on(FbGraphics.Opt.VISTA)) return;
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
            SmpLodMesh.merge(cells, paint, spot, v.solid());
            var parts = java.util.List.<java.util.List<java.util.List<Chunk>>>of(java.util.List.of(new java.util.ArrayList<>(), new java.util.ArrayList<>(), new java.util.ArrayList<>()),
                    java.util.List.of(new java.util.ArrayList<>(), new java.util.ArrayList<>(), new java.util.ArrayList<>()));
            int w = v.w(), h = v.h(), l = v.l(), s = v.cell(), span = 24;
            for (int size = 0; size < 3; size++) {
                if (size > 0) { cells = SmpLodMesh.shrink(cells, w, h, l); w = w + 1 >> 1; h = h + 1 >> 1; l = l + 1 >> 1; s *= 2; }
                var open = SmpLodMesh.outside(cells, w, h, l);
                for (int part = 0; part < 2; part++) for (int y = 0; y < h; y += span) for (int z = 0; z < l; z += span) for (int x = 0; x < w; x += span) {
                    int a = w, b = h, c = l, d = s, x0 = x, y0 = y, z0 = z, from = part == 0 ? 1 : v.solid() + 1, to = part == 0 ? v.solid() : 255;
                    var now = cells;
                    var list = parts.get(part).get(size);
                    mesh(false, out -> SmpLodMesh.voxels(out, paint, spot, now, open, from, to, a, b, c, d, x0, y0, z0, span), at, vb -> {
                        if (vb != null) list.add(new Chunk(vb, x0 * d, y0 * d, z0 * d, (x0 + span) * d, (y0 + span) * d, (z0 + span) * d));
                    });
                }
            }
            UPLOADS.add(() -> {
                var made = new Mark(v.x(), v.z(), v.range(), v.cell(), v.x() + v.w() * v.cell() / 2.0, v.z() + v.l() * v.cell() / 2.0, parts);
                if (at != epoch) { made.close(); return; }
                var old = MARKS.put(v.id(), made);
                if (old != null) old.close();
            });
        });
    }

    /** Quadrados desenhados no ultimo quadro, so para o QA. */
    private static int drawn, painted;

    /** Faces de uma malha ainda na memoria, separadas pelo lado para que olham: oeste, leste, norte, sul, cima e baixo. */
    static final class Faces {
        /** Colorida pela textura: a face leva no lugar da cor o jeito de achar o ponto, e nao tem salpico proprio. */
        final boolean mapped;
        Faces(boolean mapped) { this.mapped = mapped; }
        Faces() { this(false); }
        void quad(int d, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int key) {
            for (float f : new float[]{ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz}) sides[d].add(Float.floatToRawIntBits(f));
            sides[d].add(key);
        }
        final it.unimi.dsi.fastutil.ints.IntArrayList[] sides = new it.unimi.dsi.fastutil.ints.IntArrayList[6];
        { for (int i = 0; i < 6; i++) sides[i] = new it.unimi.dsi.fastutil.ints.IntArrayList(); }
    }

    /**
     * Malha que so desenha os lados virados para quem olha. A placa descartaria os outros de qualquer jeito, mas depois de ja ter
     * calculado cada canto deles: assim metade da ilha nem e enviada.
     */
    static final class Mesh extends VertexBuffer {
        /** Vizinhos na fila sao os que se veem juntos: quase sempre basta uma ordem de desenho para os lados. */
        static final int[] ORDER = {0, 2, 1, 3, 4, 5};
        final int[] first = new int[7];
        Mesh() { super(Usage.STATIC); }

        void range(int from, int count) {
            var type = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS).type();
            com.mojang.blaze3d.platform.GlStateManager._drawElements(org.lwjgl.opengl.GL11.GL_TRIANGLES, count * 6, type.asGLType, (long) from * 6 * type.bytes);
        }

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

    /** Poe as faces em fila, lado por lado, e anota onde cada lado comeca. */
    static MeshData pack(Faces faces, ByteBufferBuilder memory, int[] first) {
        var out = new BufferBuilder(memory, VertexFormat.Mode.QUADS, faces.mapped ? DefaultVertexFormat.POSITION_COLOR : DefaultVertexFormat.POSITION_COLOR_NORMAL);
        int step = faces.mapped ? 13 : 14;
        for (int i = 0; i < 6; i++) {
            var side = faces.sides[Mesh.ORDER[i]];
            for (int q = 0; q < side.size(); q += step) for (int v = 0; v < 12; v += 3) {
                out.addVertex(Float.intBitsToFloat(side.getInt(q + v)), Float.intBitsToFloat(side.getInt(q + v + 1)), Float.intBitsToFloat(side.getInt(q + v + 2)))
                        .setColor(side.getInt(q + 12));
                if (faces.mapped) continue;
                int spot = side.getInt(q + 13);
                out.setNormal((spot >> 16 & 255) / 255f, (spot >> 8 & 255) / 255f, (spot & 255) / 255f);
            }
            first[i + 1] = first[i] + side.size() / step;
        }
        return out.build();
    }

    /** Monta fora da thread de video e entrega pronta para subir. */
    private static void mesh(boolean mapped, Consumer<Faces> draw, int at, Consumer<Mesh> done) {
        var memory = new ByteBufferBuilder(1 << 16);
        var first = new int[7];
        MeshData data;
        try {
            var faces = new Faces(mapped);
            draw.accept(faces);
            data = pack(faces, memory, first);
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
    static void quad(Faces o, int d, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int rgb, int spot, double k) {
        var to = o.sides[d];
        for (float f : new float[]{ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz}) to.add(Float.floatToRawIntBits(f));
        to.add(255 - (rgb >>> 24) << 24 | SmpLod.shade(rgb & 0xFFFFFF, k));
        to.add(SmpLod.shade(spot & 0xFFFFFF, k));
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
        SmpLodAtlas.clear();
        SmpLodColors.forget();
        water = null;
        java.util.Arrays.fill(round, null);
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
            look(mc, level, eye);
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
                if (d > 520) {
                    // A ilha visitada fica na lembranca, sem malha: na volta aparece como e, nao como se imaginava.
                    if (p.seen == 0 || PATCHES.size() > 1200) { p.close(); return true; }
                    if (!p.building && (p.fine != null || p.coarse != null || p.page >= 0)) { p.close(); p.dirty = true; }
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
        for (int i = 0; i < SIDES; i++) for (int k = 0; k < 3; k++) round[i][k] += (goal[i][k] - round[i][k]) * .04f;
        arrived += (arriving - arrived) * .08f;
        wet = ease(wet, seaNear ? 1 : 0, .03f);
    }

    /** Em cada direcao, a agua mais afastada que ja chegou. Lado sem agua repete o vizinho mais perto que tenha. */
    private static void look(Minecraft mc, ClientLevel level, Vec3 eye) {
        balanced = net.neoforged.fml.ModList.get().isLoaded("sableseas");
        int far = mc.options.getEffectiveRenderDistance() * 16 - 8;
        var found = new float[SIDES][];
        arriving = far;
        for (int i = 0; i < SIDES; i++) {
            double a = i * Math.TAU / SIDES;
            boolean any = false;
            for (int d = far; d > 0 && found[i] == null; d -= 16) {
                var p = BlockPos.containing(eye.x + Math.cos(a) * d, SmpLod.BASE, eye.z + Math.sin(a) * d);
                if (!loaded(level, p.getX() >> 4, p.getZ() >> 4)) continue;
                if (!any) arriving = Math.min(arriving, d);
                any = true;
                if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)) found[i] = tint(level, p);
            }
        }
        for (int i = 0; i < SIDES; i++) {
            var c = found[i];
            for (int n = 1; c == null && n <= SIDES / 2; n++) c = found[i + n & SIDES - 1] != null ? found[i + n & SIDES - 1] : found[i - n & SIDES - 1];
            goal[i] = c != null ? c : goal[i] != null ? goal[i] : tint(level, BlockPos.containing(eye));
            if (round[i] == null) round[i] = goal[i].clone();
        }
    }

    /** Cor que o bioma da a agua. O Sable Seas clareia os azuis fechados antes de desenhar; aqui vai a mesma conta. */
    static float[] tint(ClientLevel level, BlockPos p) {
        int c = level.getBiome(p).value().getWaterColor();
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        if (balanced) { r = Math.max(.20f, r + .2f * (.45f - r)); g = Math.max(.32f, g + .2f * (.60f - g)); b = Math.max(.45f, b + .2f * (.85f - b)); }
        return new float[]{Math.max(.05f, r), Math.max(.05f, g), Math.max(.05f, b)};
    }

    /** Cor do mar de longe na direcao de um ponto, a partir da camera. */
    private static void sendTide(double x, double z, float[] fog, float drown) {
        double k = Math.atan2(z, x) / Math.TAU * SIDES + SIDES;
        int i = ((int) k & SIDES - 1) * 4, j = ((int) k + 1 & SIDES - 1) * 4;
        float f = (float) (k - Math.floor(k));
        send("Tide", Mth.lerp(drown, fog[0], Mth.lerp(f, tones[i], tones[j])), Mth.lerp(drown, fog[1], Mth.lerp(f, tones[i + 1], tones[j + 1])), Mth.lerp(drown, fog[2], Mth.lerp(f, tones[i + 2], tones[j + 2])), clear);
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
            for (int n = 0; n < 8 && !UPLOADS.isEmpty(); n++) UPLOADS.poll().run();
        }
        // O Iris nao deixa shader de fora desenhar no meio do quadro. Com pacote ativo a vista entra depois da
        // composicao dele, atras de tudo o que ja tem profundidade.
        boolean pack = shaderpack();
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
        // O ultimo pedaco que chegou ainda nao aparece: o jogo espera os vizinhos dele.
        float edge = Math.max(32, Math.min(far, arrived) - 20);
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
            mc.getMainRenderTarget().bindWrite(true);
            if (wet > .5f && eye.y > 62.8) SmpLodSea.sample(mc, eye, event.getCamera().getYRot(), event.getModelViewMatrix(), event.getProjectionMatrix(), (int) Math.min(far * .62f, edge * .75f * SmpLodSea.shown));
        }
        float[] real = SmpLodSea.color();
        // O por do sol acende a bruma do lado dele, como faz com o ceu.
        var glow = pack ? null : mc.level.effects().getSunriseColor(mc.level.getTimeOfDay(partial), partial);
        eyeHeight = (float) (eye.y - SmpLod.BASE);
        var old = RenderSystem.getShaderColor().clone();
        RenderSystem.setShaderColor(lr, lg, lb, clear);
        for (var each : new ShaderInstance[]{shader, map, mapEdge, box, tide}) {
            each.setDefaultUniforms(VertexFormat.Mode.QUADS, event.getModelViewMatrix(), projection, mc.getWindow());
            each.safeGetUniform("FogColor").set(fog[0], fog[1], fog[2], 1);
            each.safeGetUniform("Through").set(whole ? 12f : pack ? far * .14f : 0f);
            each.safeGetUniform("Glow").set(glow == null ? 0 : glow[0], glow == null ? 0 : glow[1], glow == null ? 0 : glow[2], glow == null ? 0 : glow[3] * (Mth.sin(mc.level.getSunAngle(partial)) > 0 ? -1 : 1));
            // Com pacote, tudo cabe numa fatia fina logo atras do ultimo chunk: nenhuma agua ou navio de verdade e coberto.
            each.safeGetUniform("Slab").set(pack ? a : 0f, b, whole ? far * 1.03f : far * .78f);
        }
        RenderSystem.setShaderColor(old[0], old[1], old[2], old[3]);
        map.setSampler("Atlas", SmpLodAtlas.texture());
        mapEdge.setSampler("Atlas", SmpLodAtlas.texture());
        var quality = quality();
        // Continuar a agua do pacote custa uma copia da tela e dezenas de leituras por ponto: so nos dois niveis de cima.
        boolean copied = pack && quality.ordinal() >= Quality.MEDIA.ordinal() && wet > .01f && eye.y > 62.8 && SmpLodSea.copy(mc);
        shader.safeGetUniform("Edge").set(copied ? whole ? edge : Math.min(edge, far * .74f) : 0f);
        shader.safeGetUniform("Fan").set(quality == Quality.ALTA ? 5 : 2);
        if (copied) {
            var seen = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
            shader.safeGetUniform("Seen").set(seen);
            shader.safeGetUniform("Unseen").set(new Matrix4f(seen).invert());
            SmpLodSea.bind(shader);
        }
        now = null;
        // Com pacote vale a cor lida da tela. Sem pacote nao se le: a agua e meio transparente e mostraria o proprio tapete, cada vez mais claro.
        // A textura dela devolve .61 da cor do bioma, medido em fotos com dois tapetes de cores diferentes por baixo da mesma agua.
        float north = SmpClimateClient.aurora * SmpClimateClient.north();
        for (int i = 0; i < SIDES; i++) for (int k = 0; k < 3; k++)
            tones[i * 4 + k] = pack ? real != null ? real[k] : water[k] * .75f * (k == 0 ? lr : k == 1 ? lg : lb)
                : round[i][k] * .61f * (k == 0 ? lr : k == 1 ? lg : lb)
                    + (k == 0 ? 0 : k == 1 ? .07f * SmpClimateClient.glow + .05f * north : .10f * SmpClimateClient.glow + .03f * north);
        float[] tone = tones;
        float drown = eye.y > 62.8 ? wet : 0;
        drowned = drown;
        try {
            if ((skip & 1) == 0 && wet > .01f && eye.y > 62.8) {
                RenderSystem.depthMask(false);
                RenderSystem.disableCull();
                if (!pack) {
                    // Um tapete de cor lisa. Vai tambem por baixo dos chunks: a agua de verdade e translucida e sem ele mostraria o ceu.
                    if (flood == null || floodStart != start || floodEnd != end) {
                        if (flood != null) flood.close();
                        flood = carpet(floodStart = start, floodEnd = end);
                    }
                    RenderSystem.disableDepthTest();
                    if (clear * wet > .996f) RenderSystem.disableBlend();
                    use(tide);
                    send("ColorModulator", 1, 1, 1, clear * wet);
                    for (int i = 0; i < 4; i++) { var u = now.getUniform("Round" + i); if (u != null) { u.set(new Matrix4f().set(tones, i * 16)); u.upload(); } }
                    send("Reach", 0, start, end, 1e6f);
                    send("Offset", 0, (float) (62.86 - eye.y), 0);
                    flood.bind();
                    slices(event, eye);
                    RenderSystem.enableDepthTest();
                    RenderSystem.enableBlend();
                } else {
                    use(shader);
                    if (sea == null) sea = disc();
                    send("ColorModulator", tone[0], tone[1], tone[2], clear * wet);
                    // Comeca ja perto da camera: quem navega depressa ve mapa que ainda nao chegou, e ali ficava o ceu branco.
                    // A profundidade o deixa atras de tudo o que o jogo desenhou.
                    send("Reach", whole ? 24 : cut, start, end, 1e6f);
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
                }
                RenderSystem.enableCull();
                RenderSystem.depthMask(true);
            }
            // Com o tempo quase fechado a transparencia volta: na tempestade nao pode sobrar nem a sombra da ilha.
            boolean thin = pack || clear < .35f;
            // O jogo corta a vista em quatro vezes a distancia de blocos; os marcos vao alem.
            float f0 = .05f, f1 = 7000;
            var wide = new net.minecraft.client.renderer.culling.Frustum(event.getModelViewMatrix(), new Matrix4f(event.getProjectionMatrix()).m22(-(f1 + f0) / (f1 - f0)).m32(-2 * f1 * f0 / (f1 - f0)));
            wide.prepare(eye.x, eye.y, eye.z);
            painted = drawn;
            drawn = 0;
            // Pontos de tela por bloco a um bloco de distancia: diz de que tamanho cada coisa aparece.
            float dots = Math.min(1080, mc.getWindow().getHeight()) * event.getProjectionMatrix().m11() / 2;
            if ((skip & 4) == 0) giants(eye, cut, start, thin, wide, dots, quality);
            select(eye, cut, event, quality, thin);
            if ((skip & 2) != 0) SHOWN.clear();
            if (!SHOWN.isEmpty()) {
                RenderSystem.disableBlend();
                boolean first = true;
                for (var p : SHOWN) if (!p.edge) {
                    if (first) { use(map); band(cut, start, end, range(), 1, FADE); first = false; }
                    patch(p, eye, cut, start, end, dots);
                }
                RenderSystem.enableBlend();
                first = true;
                boolean veil = false;
                for (var p : SHOWN) if (p.edge) {
                    veil |= p.veil;
                    if (first) { use(mapEdge); band(cut, start, end, range(), 1, FADE); first = false; }
                    if (!p.veil) patch(p, eye, cut, start, end, dots);
                }
                if (veil) twice(() -> { for (var p : SHOWN) if (p.veil) patch(p, eye, cut, start, end, dots); });
            }
        } finally {
            if (now != null) now.clear();
            now = null;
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

    private static void use(ShaderInstance next) {
        if (now == next) return;
        if (now != null) now.clear();
        now = next;
        next.apply();
    }

    private static java.lang.invoke.MethodHandle iris, irisShadow;
    private static boolean irisChecked;

    static boolean shaderpack() {
        if (!irisChecked) {
            irisChecked = true;
            try {
                var api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                var one = api.getMethod("getInstance").invoke(null);
                irisShadow = java.lang.invoke.MethodHandles.publicLookup().unreflect(api.getMethod("isRenderingShadowPass")).bindTo(one);
                iris = java.lang.invoke.MethodHandles.publicLookup().unreflect(api.getMethod("isShaderPackInUse")).bindTo(one);
            } catch (ReflectiveOperationException | LinkageError e) { iris = null; }
        }
        if (iris == null) return false;
        try { return (boolean) iris.invoke(); } catch (Throwable e) { return false; }
    }

    static boolean shadowPass() {
        if (!shaderpack() || irisShadow == null) return false;
        try { return (boolean) irisShadow.invokeExact(); } catch (Throwable ignored) { return false; }
    }

    private static void giants(Vec3 eye, int cut, float start, boolean soft, net.minecraft.client.renderer.culling.Frustum view, float dots, Quality quality) {
        double town = Math.hypot(eye.x, eye.z);
        var skyline = SmpSkylineClient.mesh(dots / Math.max(1, town - SmpSkyline.HALF * .6), quality.dot, quality.faces * 2);
        if (skyline != null && town < SmpSkyline.RANGE + 340 && view.isVisible(new AABB(-SmpSkyline.HALF, SmpLod.BASE - 8, -SmpSkyline.HALF, SmpSkyline.HALF, 640, SmpSkyline.HALF))) {
            double x = Math.max(0, Math.abs(eye.x) - SmpSkyline.HALF), z = Math.max(0, Math.abs(eye.z) - SmpSkyline.HALF);
            boolean fading = soft || town > SmpSkyline.RANGE - 260;
            var at = new Vec3(-eye.x, -eye.y, -eye.z);
            giant(fading, Math.hypot(x, z) < cut, 1, () -> band(cut, start, SmpSkyline.RANGE * 1.25f, SmpSkyline.RANGE, .85f, 260), at, () -> {
                skyline.bind();
                skyline.draw(-SmpSkyline.HALF - eye.x, SmpSkyline.HALF - eye.x, -SmpSkyline.HALF - eye.z, SmpSkyline.HALF - eye.z, SmpLod.BASE - eye.y, 1);
            });
        }
        for (var m : MARKS.values()) {
            double d = Math.hypot(m.midX - eye.x, m.midZ - eye.z);
            if (d > m.range + 700) continue;
            double half = m.midX - m.x, dot = dots / Math.max(1, d - half * .5);
            int size = m.cell * 4 * dot <= quality.dot ? 2 : m.cell * 2 * dot <= quality.dot ? 1 : 0;
            var at = new Vec3(m.x - eye.x, SmpLod.BASE - eye.y, m.z - eye.z);
            for (int part = 0; part < 2; part++) {
                float near = part == 0 ? cut : Math.max(cut, range() - FADE);
                // Escultura cheia de faces aceita cubos maiores na tela antes de pesar no quadro.
                int use = size;
                while (use < 2 && weight(m.parts.get(part).get(use)) > quality.faces * 1.5 && m.cell * (2 << use) * dot <= quality.dot * 1.7) use++;
                // Perto da borda ou sumindo, o programa completo; o resto, que e quase tudo, no enxuto.
                var whole = new java.util.ArrayList<Chunk>();
                var close = new java.util.ArrayList<Chunk>();
                var going = new java.util.ArrayList<Chunk>();
                for (var c : m.parts.get(part).get(use)) {
                    if (!view.isVisible(new AABB(m.x + c.x0, SmpLod.BASE + c.y0, m.z + c.z0, m.x + c.x1, SmpLod.BASE + c.y1, m.z + c.z1))) continue;
                    double x = Math.max(0, Math.max(at.x + c.x0, -at.x - c.x1)), z = Math.max(0, Math.max(at.z + c.z0, -at.z - c.z1));
                    double fx = Math.max(Math.abs(at.x + c.x0), Math.abs(at.x + c.x1)), fz = Math.max(Math.abs(at.z + c.z0), Math.abs(at.z + c.z1));
                    if (Math.hypot(fx, fz) < near || Math.hypot(x, z) > m.range) continue;
                    (Math.hypot(x, z) < near ? close : soft || Math.hypot(fx, fz) > m.range * .7f ? going : whole).add(c);
                }
                // Do perto para o longe: o que a escultura tapa dela mesma nao chega a ser pintado.
                var order = java.util.Comparator.<Chunk>comparingDouble(c -> Math.pow(at.x + (c.x0 + c.x1) / 2, 2) + Math.pow(at.y + (c.y0 + c.y1) / 2, 2) + Math.pow(at.z + (c.z0 + c.z1) / 2, 2));
                whole.sort(order);
                close.sort(order);
                Runnable air = () -> band(near, start, m.range * 1.2f, m.range, .84f, m.range * .3f);
                float grain = (float) Math.max(1, Math.pow(2, Math.ceil(Math.log(1.2 / dot) / Math.log(2))));
                if (!whole.isEmpty()) giant(false, false, grain, air, at, () -> chunks(whole, at));
                if (!going.isEmpty()) giant(true, false, grain, air, at, () -> chunks(going, at));
                if (!close.isEmpty()) giant(soft, true, grain, air, at, () -> chunks(close, at));
            }
        }
    }

    private static int weight(java.util.List<Chunk> list) {
        int faces = 0;
        for (var c : list) faces += c.mesh.first[6];
        return faces;
    }

    private static void chunks(java.util.List<Chunk> list, Vec3 at) {
        for (var c : list) {
            c.mesh.bind();
            c.mesh.draw(at.x + c.x0, at.x + c.x1, at.z + c.z0, at.z + c.z1, at.y + c.y0, at.y + c.y1);
        }
    }

    private static void giant(boolean fading, boolean near, float grain, Runnable air, Vec3 at, Runnable draw) {
        boolean lean = !fading && !near;
        use(lean ? box : shader);
        air.run();
        send("Offset", (float) at.x, (float) at.y, (float) at.z);
        sendTide(at.x, at.z, RenderSystem.getShaderFogColor(), drowned);
        if (lean) { send("Grain", grain); RenderSystem.disableBlend(); }
        // So o que esta sumindo precisa da passada extra de profundidade.
        if (fading) twice(draw); else draw.run();
        if (lean) RenderSystem.enableBlend();
    }

    private static void band(float near, float start, float end, float range, float haze, float fade) {
        send("Reach", near, start, end, range);
        // Bruma: nasce em zero na borda dos chunks, para a emenda nao aparecer, e fecha perto do limite da vista. Chuva a engrossa.
        send("Veil", (haze < 1 ? .5f : 1.1f) + 2.2f * (1 - clear), near, eyeHeight);
        haze(haze, fade);
    }

    /** Distancia em que a coluna fina vira a larga agora. */
    private static float turn = 110;
    private static final java.util.ArrayList<Patch> SHOWN = new java.util.ArrayList<>();

    /** Escolhe os pedacos do quadro e manda montar os que mudaram, poucos por vez. */
    private static void select(Vec3 eye, int cut, RenderLevelStageEvent event, Quality quality, boolean thin) {
        int jobs = 0;
        SHOWN.clear();
        for (var p : PATCHES.values()) {
            double dx = Math.max(0, Math.abs((p.x + .5) * TILE - eye.x) - TILE / 2.), dz = Math.max(0, Math.abs((p.z + .5) * TILE - eye.z) - TILE / 2.), d = Math.hypot(dx, dz);
            if (d > range() + 80) continue;
            if ((p.dirty || p.built != quality.ordinal()) && !p.building && jobs < 3) {
                if (p.page < 0 && (p.page = SmpLodAtlas.take()) < 0) continue;
                jobs++;
                p.dirty = false;
                p.building = true;
                build(p, quality);
            }
            p.shown = d < turn && p.fine != null || p.coarse == null ? p.fine : p.coarse;
            // Quem some na frente de um marco tem o marco atras, e nao o ceu: ali o sumico e transparente.
            p.veil = thin || Math.hypot(Math.abs((p.x + .5) * TILE - eye.x) + TILE / 2., Math.abs((p.z + .5) * TILE - eye.z) + TILE / 2.) > range() - FADE && marked((p.x + .5) * TILE - eye.x, (p.z + .5) * TILE - eye.z, eye);
            p.edge = p.veil || !p.open && d < cut;
            if (d > range() || p.shown == null || !p.open && d + 91 < cut) continue;
            if (event.getFrustum().isVisible(new AABB(p.x * TILE, SmpLod.BASE, p.z * TILE, p.x * TILE + TILE, SmpLod.BASE + p.highest + 2, p.z * TILE + TILE))) { p.away = d; SHOWN.add(p); }
        }
        // Ilha leve ganha detalhe ate mais longe; ilha pesada troca antes. O quadro custa parecido nas duas.
        int faces = 0, next = 0;
        double nearest = 1e9;
        for (var p : SHOWN) {
            faces += p.shown.first[6];
            if (p.shown == p.coarse && p.fine != null && p.away < nearest) { nearest = p.away; next = p.fine.first[6] - p.coarse.first[6]; }
        }
        if (faces > quality.faces) turn -= 1;
        else if (faces + next < quality.faces * .95) turn += .5f;
        turn = Math.clamp(turn, Math.min(64, quality.turn), quality.turn);
        // Do mais perto para o mais longe: o que esta atras de um morro nem chega a ser pintado.
        SHOWN.sort(java.util.Comparator.comparingDouble(p -> p.away));
    }

    /** Ha um marco atras deste pedaco, na mesma direcao do olhar? */
    private static boolean marked(double x, double z, Vec3 eye) {
        for (var m : MARKS.values()) if (behind(x, z, m.midX - eye.x, m.midZ - eye.z, m.midX - m.x, m.range)) return true;
        return behind(x, z, -eye.x, -eye.z, SmpSkyline.HALF, SmpSkyline.RANGE);
    }

    private static boolean behind(double x, double z, double mx, double mz, double half, double reach) {
        double far = Math.hypot(mx, mz), d = Math.max(1, Math.hypot(x, z));
        if (far > reach + half || half <= 0) return false;
        if (far < half * 1.5) return true;
        double side = Math.abs(x * mz - z * mx) / d, ahead = (x * mx + z * mz) / d;
        return ahead > 0 && side < half * 1.42 + TILE * far / d;
    }

    /** Largura da faixa em que uma ilha some. */
    private static final int FADE = 90;

    private static void patch(Patch p, Vec3 eye, int cut, float start, float end, float dots) {
        if (p.edge) send("Reach", p.open ? 0 : cut, start, end, range());
        // Quando o bloco fica menor que um ponto da tela, vale a copia menor da textura.
        send("Page", SmpLodAtlas.x(p.page), SmpLodAtlas.y(p.page), dots / (p.away + 32) > 1 ? 0 : dots / (p.away + 32) > .5 ? 1 : 2);
        send("Offset", (float) (p.x * TILE - eye.x), (float) (SmpLod.BASE - eye.y), (float) (p.z * TILE - eye.z));
        sendTide((p.x + .5) * TILE - eye.x, (p.z + .5) * TILE - eye.z, RenderSystem.getShaderFogColor(), drowned);
        p.shown.bind();
        double x = p.x * TILE - eye.x, z = p.z * TILE - eye.z, y = SmpLod.BASE - eye.y;
        p.shown.draw(x, x + TILE, z, z + TILE, y, y + p.highest + 2);
    }

    private static void build(Patch p, Quality quality) {
        var copy = new Relief(N * N);
        int high = 0;
        for (int k = 0; k < N * N; k++) {
            copy.take(p.tile, k, k);
            high = Math.max(high, Math.max(SmpLod.lift(copy.top[k]), SmpLod.lift(copy.crown[k])));
        }
        p.highest = high + 2;
        p.built = quality.ordinal();
        int at = epoch;
        later(() -> {
            var colors = SmpLodMesh.paint(copy, p.x, p.z);
            UPLOADS.add(() -> {
                if (at == epoch && p.page >= 0) SmpLodAtlas.upload(p.page, colors);
                for (var c : colors) org.lwjgl.system.MemoryUtil.memFree(c);
            });
            mesh(true, o -> { if (quality.fine != null) SmpLodMesh.build(o, copy, quality.fine); }, at, vb -> { if (p.fine != null) p.fine.close(); p.fine = keep(p, vb); });
            mesh(true, o -> SmpLodMesh.build(o, copy, quality.coarse), at, vb -> { if (p.coarse != null) p.coarse.close(); p.coarse = keep(p, vb); p.building = false; });
        });
    }

    /** O pedaco pode ter saido do mapa enquanto a malha era montada. */
    private static Mesh keep(Patch p, Mesh vb) {
        if (PATCHES.get(ChunkPos.asLong(p.x, p.z)) == p) return vb;
        if (vb != null) vb.close();
        return null;
    }

    private static void haze(float most, float fade) {
        var u = now.getUniform("Haze");
        if (u == null) return;
        u.set(most, fade);
        u.upload();
    }

    private static void send(String name, float a) {
        var u = now.getUniform(name);
        if (u == null) return;
        u.set(a);
        u.upload();
    }

    private static void send(String name, float a, float b, float c) {
        var u = now.getUniform(name);
        if (u == null) return;
        u.set(a, b, c);
        u.upload();
    }

    private static void send(String name, float a, float b, float c, float d) {
        var u = now.getUniform(name);
        if (u == null) return;
        u.set(a, b, c, d);
        u.upload();
    }

    private static final int SLICES = 48, BANDS = 4;

    /** O mar em fatias, do centro para fora: tapete perto, faixa que se enevoa e resto ja da cor da nevoa. */
    private static Mesh carpet(float start, float end) {
        try (var memory = new ByteBufferBuilder(1 << 14)) {
            var o = new BufferBuilder(memory, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            // O primeiro anel quase no centro ja tem a cor do seu lado: no centro exato as cores se misturariam ate a borda dos chunks.
            float[] rings = {.05f, start, (start + end) / 2, end, Math.max(2400, end * 2)};
            for (int k = 0; k < SLICES; k++) for (int r = 0; r < BANDS; r++) {
                double a = k * Math.TAU / SLICES, b = (k + 1) * Math.TAU / SLICES;
                for (var p : new double[][]{{a, rings[r]}, {b, rings[r]}, {b, rings[r + 1]}, {a, rings[r + 1]}})
                    o.addVertex((float) (Math.cos(p[0]) * p[1]), 0, (float) (Math.sin(p[0]) * p[1]));
            }
            var vb = new Mesh();
            vb.bind();
            vb.upload(o.buildOrThrow());
            return vb;
        }
    }

    /** So as fatias que cabem na tela. Olhando para baixo, todas. */
    private static void slices(RenderLevelStageEvent event, Vec3 eye) {
        var look = event.getCamera().getLookVector();
        double flat = Math.hypot(look.x, look.z), wide = Math.atan(Math.hypot(1 / event.getProjectionMatrix().m00(), 1 / event.getProjectionMatrix().m11()) / Math.max(.01, flat * flat * flat)) + .15;
        if (flat < .6 || wide > 2.8) { flood.range(0, SLICES * BANDS); return; }
        double step = Math.TAU / SLICES, mid = Math.atan2(look.z, look.x);
        int from = (int) Math.floor((mid - wide) / step), count = Math.min(SLICES, (int) Math.ceil((mid + wide) / step) - from), first = Math.floorMod(from, SLICES), here = Math.min(count, SLICES - first);
        flood.range(first * BANDS, here * BANDS);
        if (count > here) flood.range(0, (count - here) * BANDS);
    }

    private static VertexBuffer disc() {
        try (var memory = new ByteBufferBuilder(1 << 16)) {
            var o = new BufferBuilder(memory, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            int[] rings = {0, 40, 90, 160, 260, 400, 650, 1100, 2400};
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

    /** Grava o relevo recebido e a camera, para o QA medir malhas fora do jogo. */
    static void dump(java.io.File file) {
        var eye = Minecraft.getInstance().gameRenderer.getMainCamera();
        try (var o = new java.io.DataOutputStream(new java.io.BufferedOutputStream(new java.io.FileOutputStream(file)))) {
            for (double v : new double[]{eye.getPosition().x, eye.getPosition().y, eye.getPosition().z, eye.getYRot(), eye.getXRot()}) o.writeDouble(v);
            o.writeInt(PATCHES.size());
            for (var p : PATCHES.values()) {
                o.writeInt(p.x);
                o.writeInt(p.z);
                for (var b : new byte[][]{p.tile.top, p.tile.crown, p.tile.under, p.tile.base}) o.write(b);
                for (var b : new int[][]{p.tile.ground, p.tile.soil, p.tile.flank, p.tile.leaf, p.tile.twig}) for (int v : b) o.writeInt(v);
            }
        } catch (java.io.IOException e) { LogUtils.getLogger().warn("SMP LOD dump", e); }
    }

    private static String sizes() {
        var out = new StringBuilder();
        for (var m : MARKS.values()) for (var part : m.parts) { for (var size : part) out.append(' ').append(weight(size)); out.append(" |"); }
        return out + SmpSkylineClient.sizes();
    }

    /** Numeros para o QA: pedacos guardados, desenhaveis e marcos. */
    static String stats() {
        return "LOD cor=" + java.util.Arrays.toString(SmpLodSea.color()) + " chegou=" + arrived + " desenhado=" + SmpLodSea.shown + " pedacos=" + PATCHES.size() + " vistos=" + PATCHES.values().stream().filter(p -> p.seen != 0).count() + " quadrados=" + painted + " troca=" + (int) turn + " marcos=" + MARKS.keySet() + sizes() + " claro=" + clear + " mar=" + wet + " nevoa=" + realFog + " capital=" + SmpSkylineClient.quads() + " agua=" + java.util.Arrays.toString(SmpLodSea.color()) + "/" + java.util.Arrays.toString(water);
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent
        static void shaders(RegisterShadersEvent event) throws java.io.IOException {
one(event, "lod", DefaultVertexFormat.POSITION_COLOR_NORMAL, s -> shader = s);
            one(event, "lodmark", DefaultVertexFormat.POSITION_COLOR_NORMAL, s -> box = s);
            one(event, "lodmap", DefaultVertexFormat.POSITION_COLOR, s -> map = s);
            one(event, "lodmapedge", DefaultVertexFormat.POSITION_COLOR, s -> mapEdge = s);
            one(event, "lodsea", DefaultVertexFormat.POSITION, s -> tide = s);
        }

        private static void one(RegisterShadersEvent event, String name, VertexFormat format, Consumer<ShaderInstance> put) throws java.io.IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, name), format), put);
        }
    }
}
