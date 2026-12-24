package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** A coluna de agua dos Pilares do Ceu, desenhada inteira: miolo claro, veu correndo para cima e coroa de espuma no alto. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbJetsClient {
    static BlockPos spot;
    private FbJetsClient() {}

    static void init() { FbNet.onClient("pilares", t -> spot = new BlockPos(t.getInt("x"), 63, t.getInt("z"))); }
    @SubscribeEvent static void out(ClientPlayerNetworkEvent.LoggingOut e) { spot = null; }

    /** 0 a 1: quanto a coluna subiu. */
    private static double height(int i, double now) {
        double t = ((now + i * 131) % FbJets.CYCLE + FbJets.CYCLE) % FbJets.CYCLE - FbJets.QUIET - FbJets.WARN;
        if (t < 0) return 0;
        return t < 16 ? 1 - Math.pow(1 - t / 16, 3) : t > FbJets.BLAST - 34 ? Math.pow((FbJets.BLAST - t) / 34, 1.6) : 1;
    }

    private static double away(Vec3 at) { return Math.hypot(at.x - spot.getX(), at.z - spot.getZ()); }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (spot == null || mc.level == null || mc.isPaused() || mc.level.dimension() != net.minecraft.world.level.Level.OVERWORLD || away(mc.gameRenderer.getMainCamera().getPosition()) > 330) return;
        var r = mc.level.random;
        long now = mc.level.getGameTime();
        for (int i = 0; i < FbJets.SPREAD.length; i++) {
            double x = spot.getX() + FbJets.SPREAD[i][0] + .5, z = spot.getZ() + FbJets.SPREAD[i][1] + .5, h = height(i, now);
            int t = FbJets.phase(i, now);
            if (h <= 0 && t < FbJets.QUIET) continue;
            for (int k = 0; k < (h > 0 ? 9 : 5); k++) {
                double a = r.nextDouble() * Math.TAU, d = h > 0 ? FbJets.WIDE * (.8 + r.nextDouble() * .9) : FbJets.WIDE * Math.sqrt(r.nextDouble());
                if (h > 0) mc.level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, x + d * Math.cos(a), 63.5 + r.nextDouble() * 3, z + d * Math.sin(a), .25 * Math.cos(a), .12 + r.nextDouble() * .2, .25 * Math.sin(a));
                else mc.level.addAlwaysVisibleParticle(ParticleTypes.SPLASH, true, x + d * Math.cos(a), 63.1, z + d * Math.sin(a), 0, .3, 0);
            }
            if (h > .5) for (int k = 0; k < 5; k++) {
                double a = r.nextDouble() * Math.TAU, d = 6 + r.nextDouble() * 9, y = 63 + r.nextDouble() * (FbJets.TOP - 63) * h;
                mc.level.addAlwaysVisibleParticle(ParticleTypes.FALLING_WATER, true, x + d * Math.cos(a), y, z + d * Math.sin(a), 0, 0, 0);
            }
        }
    }

    @SubscribeEvent static void render(RenderLevelStageEvent event) {
        var mc = Minecraft.getInstance();
        if (spot == null || mc.level == null || mc.level.dimension() != net.minecraft.world.level.Level.OVERWORLD || event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
        var cam = event.getCamera().getPosition();
        double far = away(cam);
        if (far > 1400) return;
        double now = mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float day = Math.clamp(mc.level.getSkyDarken(1), .25f, 1);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.mul(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        for (int i = 0; i < FbJets.SPREAD.length; i++) {
            double h = height(i, now);
            if (h <= .01) continue;
            var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            column(b, spot.getX() + FbJets.SPREAD[i][0] + .5 - cam.x, 63 - cam.y, spot.getZ() + FbJets.SPREAD[i][1] + .5 - cam.z, h, now, day, far > 500 ? 10 : 20, far > 500 ? 22 : 44);
            var mesh = b.build();
            if (mesh != null) BufferUploader.drawWithShader(mesh);
        }
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void column(BufferBuilder b, double x, double y, double z, double h, double now, float day, int around, int rows) {
        double tall = (FbJets.TOP - 63) * h;
        for (int layer = 0; layer < 3; layer++) {
            double[] prev = null, rad = new double[around + 1];
            for (int j = 0; j <= rows; j++) {
                double v = (double) j / rows, base = FbJets.WIDE * (layer == 0 ? .55 : layer == 1 ? .8 : 1) * (1 + .9 * Math.pow(1 - v, 9) + 1.7 * Math.pow(v, 14)) * (.92 + .08 * Math.sin(now * .5 + v * 25));
                double[] cur = new double[around + 1];
                for (int k = 0; k <= around; k++) {
                    double a = k * Math.TAU / around;
                    cur[k] = base * (1 + .13 * Math.sin(a * 3 + v * 19 - now * .55 + layer) + .08 * Math.sin(a * 7 - v * 47 - now * .9));
                }
                if (prev != null) for (int k = 0; k < around; k++) for (int c = 0; c < 4; c++) {
                    boolean up = c > 1;
                    int q = c == 1 || c == 2 ? k + 1 : k;
                    double vv = up ? v : v - 1. / rows, a = q * Math.TAU / around + vv * 1.4 * (layer - 1), r = (up ? cur : prev)[q];
                    double foam = .5 + .5 * Math.sin(Math.floorMod(q, around) * 2.4 + vv * 60 - now * 1.1 + layer * 2), edge = Math.max(Math.pow(1 - vv, 6), Math.pow(vv, 7));
                    float w = (float) Math.min(1, .45 + .4 * foam + .5 * edge);
                    float al = (float) ((layer == 0 ? .85 : layer == 1 ? .5 : .28 + .3 * foam) * (1 - .75 * Math.pow(vv, 10)));
                    b.addVertex((float) (x + r * Math.cos(a)), (float) (y + vv * tall), (float) (z + r * Math.sin(a))).setColor((.35f + .65f * w) * day, (.72f + .28f * w) * day, (.9f + .1f * w) * day, al);
                }
                prev = cur;
            }
        }
    }
}
