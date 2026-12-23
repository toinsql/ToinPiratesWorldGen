package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/** Bussola com o chao em volta. So quem navega tem. */
final class FbMinimap {
    private static final int N = 128, STEP = 2, ROWS = 6;
    private static final int[] HEIGHT = new int[N * N];
    private static DynamicTexture map;
    private static Object world;
    private static int row;

    private FbMinimap() {}

    static boolean on() { return FbPerson.mine.role(0) == FbPerson.Role.NAVEGADOR || FbPerson.mine.role(1) == FbPerson.Role.NAVEGADOR; }

    /** Refaz algumas linhas por tick. O desenho da a volta em si mesmo, entao andar nao apaga o que ja foi visto. */
    static void tick() {
        var mc = Minecraft.getInstance();
        if (!on() || mc.level == null || mc.player == null) return;
        if (map == null) map = new DynamicTexture(N, N, true);
        var img = map.getPixels();
        if (world != mc.level) { world = mc.level; img.fillRect(0, 0, N, N, 0); }
        int px = Mth.floor(mc.player.getX() / STEP), pz = Mth.floor(mc.player.getZ() / STEP);
        var pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < ROWS; n++) {
            row = (row + 1) % N;
            int gz = pz - N / 2 + row;
            LevelChunk chunk = null;
            for (int i = 0; i < N; i++) {
                int gx = px - N / 2 + i, x = gx * STEP, z = gz * STEP, u = Math.floorMod(gx, N), v = Math.floorMod(gz, N);
                if (chunk == null || chunk.getPos().x != x >> 4) chunk = (LevelChunk) mc.level.getChunkSource().getChunk(x >> 4, z >> 4, ChunkStatus.FULL, false);
                if (chunk == null) { img.setPixelRGBA(u, v, 0); continue; }
                int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
                var state = chunk.getBlockState(pos.set(x, y, z));
                while (y > mc.level.getMinBuildHeight() && state.getMapColor(mc.level, pos) == MapColor.NONE) state = chunk.getBlockState(pos.set(x, --y, z));
                int color = state.getMapColor(mc.level, pos).col;
                float shade;
                if (!state.getFluidState().isEmpty()) {
                    int deep = 0;
                    while (deep < 14 && !chunk.getFluidState(pos.set(x, y - deep, z)).isEmpty()) deep++;
                    shade = 1.12f - deep * .035f;
                    if (state.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) color = 0x5E97A6;
                } else {
                    int north = HEIGHT[u + Math.floorMod(gz - 1, N) * N];
                    shade = y > north ? 1.1f : y < north ? .84f : .98f;
                }
                HEIGHT[u + v * N] = y;
                color = FbFx.mix(color, 0xD9B983, .26f);
                int r = Math.min(255, (int) ((color >> 16 & 255) * shade)), g = Math.min(255, (int) ((color >> 8 & 255) * shade)), b = Math.min(255, (int) ((color & 255) * shade));
                img.setPixelRGBA(u, v, 0xFF000000 | b << 16 | g << 8 | r);
            }
        }
        map.upload();
    }

    static void draw(GuiGraphics g, int w, int h) {
        var mc = Minecraft.getInstance();
        if (map == null || mc.getDebugOverlay().showDebugScreen()) return;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(true), r = 34, cx = w - r - 12, cy = r + 12;
        // Os efeitos do jogo moram no mesmo canto.
        boolean good = false, bad = false;
        for (var e : mc.player.getActiveEffects()) if (e.showIcon()) { if (e.getEffect().value().isBeneficial()) good = true; else bad = true; }
        cy += bad ? 52 : good ? 26 : 0;
        double x = Mth.lerp(partial, mc.player.xo, mc.player.getX()) / STEP, z = Mth.lerp(partial, mc.player.zo, mc.player.getZ()) / STEP;
        FbDraw.glow(g, cx, cy + 2, r * 1.35f, 0, .55f);
        disc(g, cx, cy, r + 1, 0xFFE2C48F);
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, map.getId());
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        RenderSystem.bindTexture(map.getId());
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        Matrix4f m = g.pose().last().pose();
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_TEX);
        float u = (float) (Mth.positiveModulo(x, N) / N), v = (float) (Mth.positiveModulo(z, N) / N), span = .46f;
        b.addVertex(m, cx, cy, 0).setUv(u, v);
        for (int i = 48; i >= 0; i--) { float a = i * Mth.TWO_PI / 48; b.addVertex(m, cx + Mth.cos(a) * r, cy + Mth.sin(a) * r, 0).setUv(u + Mth.cos(a) * span, v + Mth.sin(a) * span); }
        BufferUploader.drawWithShader(b.buildOrThrow());
        // Aro de latao com um risco por rumo.
        ring(g, cx, cy, r + 3.4f, r + 4.6f, 0xFF3A2415, 0xFF3A2415);
        ring(g, cx, cy, r - .4f, r + 3.4f, 0xFF8A5A2B, 0xFFE9C06A);
        ring(g, cx, cy, r - 1.4f, r - .4f, 0xB03A2415, 0xFF3A2415);
        for (int i = 0; i < 16; i++) if (i % 4 != 0) { float a = i * Mth.TWO_PI / 16, l = i % 2 == 0 ? 2.6f : 1.6f; FbDraw.line(g, cx + Mth.cos(a) * (r + 3), cy + Mth.sin(a) * (r + 3), cx + Mth.cos(a) * (r + 3 - l), cy + Mth.sin(a) * (r + 3 - l), .7f, 0xFF4A2D18); }
        String[] way = {"L", "S", "O", "N"};
        for (int i = 0; i < 4; i++) {
            float a = i * Mth.HALF_PI, lx = cx + Mth.cos(a) * (r + 1.5f), ly = cy + Mth.sin(a) * (r + 1.5f);
            disc(g, lx, ly, 4.2f, 0xFF3A2415);
            FbDraw.center(g, way[i], FbDraw.WANTED, lx, ly - 3, .7f, i == 3 ? 0xF07A5A : 0xF4DDA6, 1, false);
        }
        double k = r / (span * N);
        var band = FbPerson.mine.d.getString("bando");
        if (!band.isEmpty()) for (var p : mc.level.players()) if (p != mc.player && FbPerson.other(p).getString("bando").equals(band)) dot(g, cx, cy, r, (p.getX() / STEP - x) * k, (p.getZ() / STEP - z) * k);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(mc.player.getViewYRot(partial) + 180));
        arrow(g, 5.4f, 0xFF2A1810);
        arrow(g, 4.1f, 0xFFF6E7C1);
        g.pose().popPose();
        String place = "";
        for (var e : FbChartNames.islands) { var t = (CompoundTag) e; if (Math.hypot(t.getInt("x") - x * STEP, t.getInt("z") - z * STEP) < t.getInt("r") * 1.05) place = t.getString("n"); }
        if (!place.isEmpty()) FbDraw.fit(g, place, FbDraw.PIRATE, cx, cy + r + 8, .85f, 92, FbDraw.CREAM, 1, true);
    }

    private static void dot(GuiGraphics g, float cx, float cy, float r, double dx, double dz) {
        double d = Math.hypot(dx, dz), f = d > r - 4 ? (r - 4) / d : 1;
        disc(g, cx + (float) (dx * f), cy + (float) (dz * f), 2.4f, 0xFF2A1810);
        disc(g, cx + (float) (dx * f), cy + (float) (dz * f), 1.6f, 0xFF7FD0E0);
    }

    private static void arrow(GuiGraphics g, float s, int color) {
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        var m = g.pose().last().pose();
        float[][] p = {{0, -s}, {-s * .7f, s * .75f}, {0, s * .3f}, {0, -s}, {0, s * .3f}, {s * .7f, s * .75f}};
        for (var q : p) b.addVertex(m, q[0], q[1], 0).setColor(color);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
    }

    private static void disc(GuiGraphics g, float cx, float cy, float r, int color) { ring(g, cx, cy, 0, r, color, color); }

    private static void ring(GuiGraphics g, float cx, float cy, float a, float b, int in, int out) {
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var t = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        var m = g.pose().last().pose();
        for (int i = 0; i <= 48; i++) {
            float w = i * Mth.TWO_PI / 48, c = Mth.cos(w), s = Mth.sin(w);
            t.addVertex(m, cx + c * a, cy + s * a, 0).setColor(in);
            t.addVertex(m, cx + c * b, cy + s * b, 0).setColor(out);
        }
        BufferUploader.drawWithShader(t.buildOrThrow());
        RenderSystem.enableCull();
    }
}
