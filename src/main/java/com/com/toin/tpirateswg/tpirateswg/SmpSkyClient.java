package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Aurora, eclipse, arco-iris e estrelas cadentes num passe so de ceu; chuva ao longe e estrelas que caem no mundo. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpSkyClient {
    private static ShaderInstance shader;
    private static final List<SmpClimate.Star> STARS = new ArrayList<>();
    private static float seconds;

    private SmpSkyClient() {}

    static void star(SmpClimate.Star s) { STARS.add(s); }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) { STARS.clear(); }

    @SubscribeEvent static void render(RenderLevelStageEvent event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !SmpClimate.rules(mc.level)) return;
        boolean pack = SmpLodClient.shaderpack();
        // Com pacote as nuvens e as estrelas entram depois dele: antes, ele as pintaria de rosa.
        if (event.getStage() == (pack ? RenderLevelStageEvent.Stage.AFTER_LEVEL : RenderLevelStageEvent.Stage.AFTER_PARTICLES)) {
            var stack = RenderSystem.getModelViewStack();
            if (pack) {
                mc.getMainRenderTarget().bindWrite(false);
                stack.pushMatrix().set(event.getModelViewMatrix());
                RenderSystem.applyModelViewMatrix();
            }
            shafts(event, mc);
            falling(event, mc);
            if (pack) { stack.popMatrix(); RenderSystem.applyModelViewMatrix(); }
        }
        if (event.getStage() != (pack ? RenderLevelStageEvent.Stage.AFTER_LEVEL : RenderLevelStageEvent.Stage.AFTER_SKY)) return;
        if (shader == null || event.getCamera().getFluidInCamera() != FogType.NONE || event.getCamera().getPosition().x < -47000) return;
        float open = 1 - Math.max(SmpClimateClient.fog, SmpRemakeClient.murk());
        float aurora = SmpClimateClient.aurora * open, eclipse = SmpClimateClient.eclipse, bow = SmpClimateClient.rainbow * open * Math.clamp((mc.level.getSkyDarken(1) - .35f) * 2.2f, 0, 1), stars = SmpClimateClient.stars * open;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        if (pack && eclipse > .003f) shade(mc, eclipse);
        if (pack && SmpClimateClient.fog > .01f && event.getCamera().getPosition().y < 150) {
            float light = Math.clamp(mc.level.getSkyDarken(1), .10f, 1);
            mist(event, mc, .78f * light, .83f * light, .87f * light, SmpClimateClient.fog);
        }
        if (pack && SmpClimateClient.glow > .01f) mist(event, mc, (float) (62.9 - event.getCamera().getPosition().y), 0, 0, -SmpClimateClient.glow);
        if (aurora + eclipse + bow + stars < .004f) return;
        seconds = (mc.level.getGameTime() % 72000 + partial) / 20f;
        double sun = mc.level.getSunAngle(partial);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        if (pack) { mc.getMainRenderTarget().bindWrite(false); RenderSystem.enableDepthTest(); RenderSystem.depthFunc(515); }
        else RenderSystem.disableDepthTest();
        shader.safeGetUniform("Unseen").set(new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert());
        // Com pacote de shader a imagem ja passou pelo brilho dele: a aurora entra um pouco mais forte para nao sumir.
        shader.safeGetUniform("Power").set(aurora * (pack ? 1.15f : 1f), eclipse, bow, stars);
        double lean = pack ? tilt() : 0;
        shader.safeGetUniform("Sun").set((float) -Math.sin(sun), (float) (Math.cos(sun) * Math.cos(lean)), (float) (-Math.cos(sun) * Math.sin(lean)));
        shader.safeGetUniform("Time").set(seconds);
        quad(shader);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** O pacote ignora a nevoa do jogo. Esta mede a distancia de cada pixel e cobre o que ele desenhou. */
    private static void mist(RenderLevelStageEvent event, Minecraft mc, float r, float g, float l, float power) {
        if (!SmpLodSea.copy(mc)) return;
        mc.getMainRenderTarget().bindWrite(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        shader.setSampler("SceneDepth", SmpLodSea.depth());
        shader.setSampler("Scene", SmpLodSea.picture());
        shader.safeGetUniform("Unseen").set(new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert());
        shader.safeGetUniform("Mist").set(r, g, l, power);
        quad(shader);
        shader.safeGetUniform("Mist").set(0f, 0f, 0f, 0f);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static double tilt;
    private static long asked = -1;

    /** Muito pacote inclina o caminho do sol. A lua do eclipse precisa cobrir o sol que ele desenha. */
    private static double tilt() {
        long now = System.nanoTime() / 2_000_000_000L;
        if (now == asked) return tilt;
        asked = now;
        try {
            var manager = Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager").invoke(null);
            var line = manager.getClass().getMethod("getPipelineNullable").invoke(manager);
            tilt = line == null ? 0 : Math.toRadians(((Number) Class.forName("net.irisshaders.iris.pipeline.WorldRenderingPipeline").getMethod("getSunPathRotation").invoke(line)).doubleValue());
        } catch (ReflectiveOperationException | RuntimeException e) { tilt = 0; }
        return tilt;
    }

    private static void quad(ShaderInstance s) {
        RenderSystem.setShader(() -> s);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.addVertex(-1, -1, 0); b.addVertex(1, -1, 0); b.addVertex(1, 1, 0); b.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** O pacote ilumina pelo proprio sol. Um veu frio multiplicado por cima apaga o mundo inteiro junto com ele. */
    private static void shade(Minecraft mc, float k) {
        mc.getMainRenderTarget().bindWrite(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(), com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float r = Mth.lerp(k, 1, .17f), g = Mth.lerp(k, 1, .17f), l = Mth.lerp(k, 1, .27f);
        b.addVertex(-1, -1, 0).setColor(r, g, l, 1); b.addVertex(1, -1, 0).setColor(r, g, l, 1); b.addVertex(1, 1, 0).setColor(r, g, l, 1); b.addVertex(-1, 1, 0).setColor(r, g, l, 1);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.restoreProjectionMatrix();
        stack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static BufferBuilder begin(boolean add) {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, add ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    private static void end(BufferBuilder b) {
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void v(BufferBuilder b, double x, double y, double z, double r, double g, double l, double a) {
        b.addVertex((float) x, (float) y, (float) z).setColor((float) Math.clamp(r, 0, 1), (float) Math.clamp(g, 0, 1), (float) Math.clamp(l, 0, 1), (float) Math.clamp(a, 0, 1));
    }

    private record Front(double x, double z, double d, float rain, float storm, double near, long seed) {}

    /** A chuva dos outros: nuvens em blocos, escuras, com fios de chuva inclinados embaixo, onde a frente esta de verdade. */
    private static void shafts(RenderLevelStageEvent event, Minecraft mc) {
        var cam = event.getCamera().getPosition();
        if (Math.abs(cam.x) > 47000 || cam.y < 40) return;
        // De dentro da chuva quem fecha o ceu e a propria tempestade; isto so existe para quem olha de fora.
        double outside = 1 - SmpClimate.step(.15, .7, SmpClimateClient.rain);
        if (outside < .01) return;
        var clima = SmpClimate.CLIENT;
        double now = mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double most = Math.min(900, mc.options.getEffectiveRenderDistance() * 16 * 3.8);
        double day = Math.clamp(mc.level.getSkyDarken(1), .14f, 1);
        var look = event.getCamera().getLookVector();
        int cell = 72, r = (int) (most / cell) + 1, ox = Mth.floor(cam.x / cell), oz = Mth.floor(cam.z / cell);
        var fronts = new ArrayList<Front>();
        for (int i = -r; i <= r; i++) for (int j = -r; j <= r; j++) {
            double x = (ox + i + .5) * cell, z = (oz + j + .5) * cell, dx = x - cam.x, dz = z - cam.z, d = Math.hypot(dx, dz);
            if (d < 110 || d > most || Math.abs(look.y()) < .6 && dx * look.x() + dz * look.z() < -.2 * d) continue;
            float rain = clima.rain(x, z, now);
            if (rain < .08f) continue;
            fronts.add(new Front(x, z, d, rain, clima.thunder(x, z, now), SmpClimate.step(110, 230, d) * (1 - SmpClimate.step(most * .8, most, d)) * outside, SmpClimate.mix((ox + i) * 341873128712L ^ (oz + j) * 132897987541L)));
        }
        if (fronts.isEmpty()) return;
        fronts.sort((p, q) -> Double.compare(q.d, p.d));
        var b = begin(false);
        for (var f : fronts) {
            double a = Math.atan2(f.z - cam.z, f.x - cam.x) + Math.PI / 2, ux = Math.cos(a), uz = Math.sin(a), c = .50 * day, top = 199 - cam.y, low = 62 - cam.y;
            // Fios separados, cada um com seu ritmo: de longe viram chuva e nao parede.
            for (int k = 0; k < 14; k++) {
                long h = SmpClimate.mix(f.seed + k * 7919L);
                double at = ((h & 1023) / 1023. * 2 - 1) * cell * .62, w = 1.5 + (h >>> 10 & 7) * .8, beat = .55 + .45 * Math.sin(now * (.02 + (h >>> 14 & 7) * .006) + (h >>> 18 & 63));
                double al = .34 * f.near * f.rain * beat, lean = 20, bx = f.x - cam.x + ux * at, bz = f.z - cam.z + uz * at + ((h >>> 26 & 31) - 15);
                v(b, bx - ux * w, low, bz - uz * w, c * .92, c * 1.02, c * 1.18, al * .30); v(b, bx + ux * w, low, bz + uz * w, c * .92, c * 1.02, c * 1.18, al * .30);
                v(b, bx + ux * w + lean, top, bz + uz * w, c * .8, c * .88, c, al); v(b, bx - ux * w + lean, top, bz - uz * w, c * .8, c * .88, c, al);
            }
        }
        end(b);
        b = begin(false);
        // Nuvem escreve profundidade: bloco da frente cobre o de tras, como na nuvem do jogo.
        RenderSystem.depthMask(true);
        for (var f : fronts) {
            boolean lit = f.storm > .4f && SmpClimate.mix(f.seed ^ (long) now / 5) % 37 == 0;
            double g = lit ? 1 : (.62 - .16 * f.rain - .16 * f.storm) * day, al = .86 * f.near * Math.min(1, f.rain * 2.2);
            if (al < .03) continue;
            for (int k = 0; k < 9; k++) {
                long h = SmpClimate.mix(f.seed + k * 104729L + 5);
                if ((h & 127) > 34 + 100 * f.rain) continue;
                double x0 = f.x - cell / 2. + k % 3 * 24 - cam.x, z0 = f.z - cell / 2. + k / 3 * 24 - cam.z, x1 = x0 + 24, z1 = z0 + 24;
                double y0 = 198 - (h >>> 8 & 1) * 4 - cam.y, y1 = y0 + 8 + (h >>> 10 & 3) * 5 * f.rain, t = 1 + ((h >>> 14 & 7) - 3.5) * .012, side = g * t, under = g * .80 * t, over = Math.min(1, g * 1.14) * t;
                if (y0 > 0) { v(b, x0, y0, z0, under, under, under * 1.08, al); v(b, x1, y0, z0, under, under, under * 1.08, al); v(b, x1, y0, z1, under, under, under * 1.08, al); v(b, x0, y0, z1, under, under, under * 1.08, al); }
                else { v(b, x0, y1, z0, over, over, over * 1.05, al); v(b, x1, y1, z0, over, over, over * 1.05, al); v(b, x1, y1, z1, over, over, over * 1.05, al); v(b, x0, y1, z1, over, over, over * 1.05, al); }
                double fx = x0 > 0 ? x0 : x1, fz = z0 > 0 ? z0 : z1, s2 = side * .93;
                v(b, fx, y0, z0, side, side, side * 1.06, al); v(b, fx, y0, z1, side, side, side * 1.06, al); v(b, fx, y1, z1, side, side, side * 1.06, al); v(b, fx, y1, z0, side, side, side * 1.06, al);
                v(b, x0, y0, fz, s2, s2, s2 * 1.06, al); v(b, x1, y0, fz, s2, s2, s2 * 1.06, al); v(b, x1, y1, fz, s2, s2, s2 * 1.06, al); v(b, x0, y1, fz, s2, s2, s2 * 1.06, al);
            }
        }
        end(b);
    }

    /** O risco da estrela ate o chao e a coluna de luz que marca o lugar. */
    private static void falling(RenderLevelStageEvent event, Minecraft mc) {
        if (STARS.isEmpty()) return;
        double now = mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var cam = event.getCamera().getPosition();
        var left = new Vec3(event.getCamera().getLeftVector());
        var b = begin(true);
        for (var s : STARS) {
            double wait = s.at() - now;
            var spot = new Vec3(s.x() - cam.x, s.y() - cam.y, s.z() - cam.z);
            if (wait > 0) {
                var way = new Vec3(.55, 1, -.3).normalize();
                var head = spot.add(way.scale(wait * 7));
                for (int k = 0; k < 10; k++) {
                    var p = head.add(way.scale(k * 6)); var q = head.add(way.scale(k * 6 + 6));
                    double w0 = 1.3 * (1 - k / 10.), w1 = 1.3 * (1 - (k + 1) / 10.), a0 = .9 * (1 - k / 10.), a1 = .9 * (1 - (k + 1) / 10.);
                    v(b, p.x - left.x * w0, p.y, p.z - left.z * w0, 1, .95, .7, a0); v(b, p.x + left.x * w0, p.y, p.z + left.z * w0, .7, .9, 1, a0);
                    v(b, q.x + left.x * w1, q.y, q.z + left.z * w1, .6, .8, 1, a1); v(b, q.x - left.x * w1, q.y, q.z - left.z * w1, 1, .85, .6, a1);
                }
            } else {
                double age = -wait / 20, fade = Math.min(1, age * 3) * Math.clamp((60 - age) / 20, 0, 1), pulse = .75 + .25 * Math.sin(age * 2.2);
                for (int k = 0; k < 2; k++) {
                    double w = k == 0 ? .22 : .8, h = 90, al = (k == 0 ? .55 : .16) * fade * pulse;
                    v(b, spot.x - left.x * w, spot.y, spot.z - left.z * w, .75, .9, 1, al); v(b, spot.x + left.x * w, spot.y, spot.z + left.z * w, .75, .9, 1, al);
                    v(b, spot.x + left.x * w, spot.y + h, spot.z + left.z * w, .6, .75, 1, 0); v(b, spot.x - left.x * w, spot.y + h, spot.z - left.z * w, .6, .75, 1, 0);
                }
            }
        }
        end(b);
    }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || STARS.isEmpty() || mc.isPaused()) return;
        long now = mc.level.getGameTime();
        for (var s : STARS) {
            if (s.at() - now == 38) mc.level.playLocalSound(s.x(), s.y() + 40, s.z(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.WEATHER, 6, .6f, false);
            if (s.at() != now) continue;
            mc.level.playLocalSound(s.x(), s.y(), s.z(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.WEATHER, 4, .5f, false);
            mc.level.playLocalSound(s.x(), s.y(), s.z(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR, SoundSource.WEATHER, 4, .7f, false);
            for (int n = 0; n < 60; n++) {
                double a = Math.random() * Math.TAU, k = .12 + .3 * Math.random();
                mc.level.addAlwaysVisibleParticle(n % 3 == 0 ? ParticleTypes.FIREWORK : ParticleTypes.END_ROD, true, s.x(), s.y() + .3, s.z(), Math.cos(a) * k, .1 + .35 * Math.random(), Math.sin(a) * k);
            }
        }
        STARS.removeIf(s -> now - s.at() > 1200);
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent static void shaders(RegisterShadersEvent event) throws java.io.IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "celeste"), DefaultVertexFormat.POSITION), s -> shader = s);
        }
    }
}
