package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Atravessar uma nuvem: a neblina fecha em volta, nada mais se ve, e a umidade escorre pela tela depois. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbCloudDive {
    private static float in, before, wet, wetBefore, run, runBefore, gloom;
    private static Vec3 last = Vec3.ZERO, move = Vec3.ZERO;

    /** Tiques de nuvem mandados pelo servidor: esconde o salto do navio entre mares. */
    private static int crossing;

    private FbCloudDive() {}

    static void init() { FbNet.onClient("travessia", t -> crossing = t.getFloat("f") > 0 ? 240 : 0); }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        before = in; wetBefore = wet; runBefore = run;
        if (mc.level == null || mc.player == null) { in = wet = crossing = 0; return; }
        if (mc.isPaused()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        move = eye.distanceToSqr(last) > 400 ? Vec3.ZERO : eye.subtract(last);
        last = eye;
        float to = SmpClimate.rules(mc.level) && FbGraphics.on(FbGraphics.Opt.NUVENS) && (!SmpLodClient.shaderpack() || FbPackClouds.active()) ? FbClouds.inside(eye.x, eye.y, eye.z, mc.level.getGameTime()) : 0;
        if (crossing > 0) { crossing--; to = 1; }
        if (to > .3f && in < .12f && before <= in) FbDraw.sound(SoundEvents.BREEZE_IDLE_AIR, .55f, .35f);
        in += (to - in) * .3f;
        if (in < .004f) in = 0;
        gloom += (SmpClimateClient.rain - gloom) * .1f;
        run += .012f + (float) Math.min(2, move.length()) * .055f;
        wet = Math.max(0, Math.min(1, wet + (in > .35f ? .03f : -.012f)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void fog(ViewportEvent.RenderFog e) {
        float k = Mth.lerp((float) e.getPartialTick(), before, in);
        if (k < .01f) return;
        e.setNearPlaneDistance(Mth.lerp(k, e.getNearPlaneDistance(), -6));
        e.setFarPlaneDistance(Mth.lerp((float) Math.sqrt(k), e.getFarPlaneDistance(), 14));
        e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void color(ViewportEvent.ComputeFogColor e) {
        float k = Mth.lerp((float) e.getPartialTick(), before, in);
        if (k < .01f) return;
        int c = tone();
        e.setRed(Mth.lerp(k, e.getRed(), (c >> 16 & 255) / 255f)); e.setGreen(Mth.lerp(k, e.getGreen(), (c >> 8 & 255) / 255f)); e.setBlue(Mth.lerp(k, e.getBlue(), (c & 255) / 255f));
    }

    private static int tone() {
        var level = Minecraft.getInstance().level;
        float day = level == null ? 1 : Mth.clamp(Mth.cos(level.getTimeOfDay(1) * Mth.TWO_PI) * 2 + .5f, 0, 1);
        return FbFx.mix(FbFx.mix(0x1A2030, 0xE8EEF6, day), FbFx.mix(0x10131C, 0x7C8694, day), gloom);
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void draw(RenderGuiEvent.Pre e) {
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(false), drops = Mth.lerp(partial, wetBefore, wet);
        if (drops < .01f || Minecraft.getInstance().options.hideGui) return;
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        float t = Mth.lerp(partial, runBefore, run);
        // Gotas quadradas que juntam nas bordas e escorrem.
        if (drops > .01f) for (int i = 0; i < 30; i++) {
            float seed = (i * 6271 % 991) / 991f, seed2 = (i * 3571 % 983) / 983f, side = i % 2 == 0 ? seed * .26f : 1 - seed * .26f;
            float slide = Mth.frac(seed2 + t * .12f * (.4f + seed)), y = (float) Math.pow(slide, 1.6) * h, s = seed2 > .6f ? 2 : 1, a = drops * (.35f + .4f * seed) * (1 - slide * .5f);
            if (seed > drops) continue;
            int x = (int) (side * w);
            g.fill(x, (int) y, x + (int) s, (int) y + 2 * (int) s, SmpQuestHud.alpha(0xDDEBFA, a));
            g.fill(x, (int) (y - 9 * s), x + (int) s, (int) y, SmpQuestHud.alpha(0xCFE2F6, a * .22f));
        }
    }

    // ---- A neblina de dentro -------------------------------------------------------------------------------------------

    private static final int LAYERS = 18, COLS = 14, ROWS = 9;

    private static float puff(double x, double y, double z) {
        return (float) (Math.sin(x * .9 + 1.7 * Math.sin(z * .43)) * Math.cos(z * .8 + 1.3 * Math.sin(y * .7)) + .6 * Math.sin(y * 1.3 + x * .5 - z * .37));
    }

    /** Cortinas de nevoa em varias distancias, dentro do mundo: a mao aparece, o conves some, e a dez blocos nao ha mais nada. Vale com e sem pacote de shader. */
    @SubscribeEvent(priority = EventPriority.LOWEST) static void mist(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        float k = Math.min(1, Mth.lerp(e.getPartialTick().getGameTimeDeltaPartialTick(false), before, in) * 1.7f);
        if (k < .01f) return;
        var mc = Minecraft.getInstance();
        var cam = e.getCamera();
        var eye = cam.getPosition();
        Vec3 ahead = new Vec3(cam.getLookVector()), up = new Vec3(cam.getUpVector()), left = new Vec3(cam.getLeftVector());
        float tall = 1.12f / e.getProjectionMatrix().m11(), wide = 1.12f / e.getProjectionMatrix().m00();
        double wind = (mc.level.getGameTime() % 100000 + e.getPartialTick().getGameTimeDeltaPartialTick(false)) * .03;
        int tone = tone();
        mc.getMainRenderTarget().bindWrite(true);
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(e.getProjectionMatrix(), com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
        var b = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
        int[] row = new int[(COLS + 1) * (ROWS + 1)];
        for (int n = LAYERS - 1; n >= 0; n--) {
            float d = 1.1f * (float) Math.pow(1.15, n);
            for (int j = 0; j <= ROWS; j++) for (int i = 0; i <= COLS; i++) {
                double sx = (i * 2f / COLS - 1) * wide * d, sy = (j * 2f / ROWS - 1) * tall * d;
                var at = eye.add(ahead.scale(d)).add(up.scale(sy)).add(left.scale(-sx));
                float lump = puff(at.x * .55 + wind, at.y * .55, at.z * .55 + wind * .4), thick = Mth.clamp(.23f + .10f * lump, .05f, .5f);
                row[j * (COLS + 1) + i] = SmpQuestHud.alpha(FbFx.mix(tone, lump > 0 ? 0xFFFFFF : 0x8E9BB2, Math.min(.16f, Math.abs(lump) * .09f)), thick * k);
            }
            for (int j = 0; j < ROWS; j++) for (int i = 0; i < COLS; i++) {
                float x0 = (i * 2f / COLS - 1) * wide * d, x1 = ((i + 1) * 2f / COLS - 1) * wide * d, y0 = (j * 2f / ROWS - 1) * tall * d, y1 = ((j + 1) * 2f / ROWS - 1) * tall * d;
                int o = j * (COLS + 1) + i;
                b.addVertex(x0, y0, -d).setColor(row[o]); b.addVertex(x1, y0, -d).setColor(row[o + 1]);
                b.addVertex(x1, y1, -d).setColor(row[o + COLS + 2]); b.addVertex(x0, y1, -d).setColor(row[o + COLS + 1]);
            }
        }
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.restoreProjectionMatrix();
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
    }
}
