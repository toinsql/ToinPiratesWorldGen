package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

/** Céu, clima, sons e visões das ilhas refeitas. Tudo é desenhado no mundo, com profundidade, e só no cliente. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpRemakeClient {
    private static final RandomSource RANDOM = RandomSource.create();
    private static final ResourceLocation MONO = ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "shaders/post/monocromatico.json");
    private static final int[] BANDS = {0xF0303A, 0xFF8A1E, 0xFFE03A, 0x3FD95A, 0x2FC6EE, 0x3F62F0, 0xA544E6};
    private static SmpRemakeScene scene;
    private static double shown = -1;
    private static long raw;
    private static float snow, sand, eyes, spooky, peak;
    private static int nextScare = 200;
    private static ResourceLocation eyeTexture;
    private static final Map<Long, Float> MIRAGE = new HashMap<>();
    private static LivingEntity[] ghosts;
    private static net.minecraft.client.multiplayer.ClientLevel ghostLevel;

    private SmpRemakeClient() {}

    static void scene(SmpRemakeScene s) { scene = s; }

    static void pull(SmpPull f) {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        var body = p.getRootVehicle();
        if (!body.isControlledByLocalInstance()) body = p;
        body.setDeltaMovement(SmpPull.mix(body.getDeltaMovement(), new Vec3(f.x(), f.y(), f.z()), f.keep(), f.cap()));
    }

    @SubscribeEvent
    static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        scene = null;
        shown = -1;
        snow = sand = eyes = spooky = peak = 0;
        MIRAGE.clear();
        ghosts = null;
        ghostLevel = null;
    }

    public static long dayTime(long real) {
        raw = real;
        return shown < 0 || scene == null ? real : real - Math.floorMod(real, 24000L) + (long) shown;
    }

    static long realDay() {
        var level = Minecraft.getInstance().level;
        if (level == null) return 0;
        long now = level.getLevelData().getDayTime();
        return shown < 0 ? now : raw;
    }

    static boolean ownTime() { return shown >= 0; }

    private static SmpRemakeScene.Spot spot(String id) {
        if (scene != null) for (var s : scene.spots()) if (s.id().equals(id)) return s;
        return null;
    }

    private static double far(String id, double x, double z) {
        var s = spot(id);
        return s == null ? 1e9 : s.far(x, z);
    }

    /** Tempestade de areia ou de neve em volta do jogador, 0 a 1. */
    static float murk() { return Math.min(1, 1.5f * Math.max(snow, sand)); }

    static boolean clockwork(double x, double z) { return far("ilha_do_relogio", x, z) < 200; }

    private static float ease(float v, boolean on) { return Math.clamp(v + (on ? .02f : -.02f), 0, 1); }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || scene == null || mc.isPaused()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        double x = eye.x, z = eye.z;
        long now = mc.level.getGameTime(), goal = SmpRemakeScene.localTime(scene.polar(), scene.spots(), x, z, now);
        // So nas fotos de QA: os polos giram depressa demais para fotografar; trava o meio-dia deles.
        if (!System.getProperty("tpirateswg.islandsQa", "").isBlank() && !SmpSurvivalQa.ON && goal >= 0 && far("ilha_dos_olhos", x, z) > 300 && far("ilha_fantasma", x, z) > 300
                && far("ilha_da_aurora_morta", x, z) > 300 && far("ilha_halloween", x, z) > 300 && far("ilha_do_relogio", x, z) > 300) goal = 6000;
        mc.level.getLevelData().getDayTime();
        if (goal >= 0 || shown >= 0) {
            double at = goal >= 0 ? goal : Math.floorMod(raw, 24000L);
            if (shown < 0) shown = Math.floorMod(raw, 24000L);
            double diff = Mth.positiveModulo(at - shown + 12000, 24000) - 12000, step = clockwork(x, z) ? 2600 : 260;
            shown = Mth.positiveModulo(shown + Math.clamp(diff, -step, step), 24000);
            if (goal < 0 && Math.abs(diff) <= step) shown = -1;
        }
        boolean out = mc.level.getBrightness(LightLayer.SKY, BlockPos.containing(eye)) > 4 && eye.y > 50;
        snow = ease(snow, out && (far("ilha_da_nevoa", x, z) < 90 || far("ilha_da_escalada", x, z) < -60 && y(eye, 165, 345)));
        sand = ease(sand, out && (far("deserto_infinito", x, z) < 90 || far("ilha_do_redemoinho_de_areia", x, z) < -300 && eye.y < 90));
        eyes = ease(eyes, far("ilha_dos_olhos", x, z) < 220);
        spooky = ease(spooky, far("ilha_halloween", x, z) < 60);
        peak = ease(peak, far("ilha_da_escalada", x, z) < 0 && eye.y > 165);
        mono(mc, far("ilha_monocromatica", x, z) < 40);
        scare(mc, eye);
        if (snow > .4f && now % 47 == 0) mc.level.playLocalSound(x, eye.y + 6, z, SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, .16f * snow, .7f, false);
        if (sand > .4f && now % 47 == 0) mc.level.playLocalSound(x, eye.y + 6, z, SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, .2f * sand, .45f, false);
        if (Math.hypot(x - SmpAbyss.X, z - SmpAbyss.Z) < SmpAbyss.R + 60 && eye.y < SmpAbyss.CEILING + 10) for (int n = 0; n < 6; n++) {
            var e = SmpAbyss.exit(n);
            if (Math.hypot(e.getX() - x, e.getZ() - z) > 130) continue;
            for (int i = 0; i < 26; i++) {
                double a = RANDOM.nextDouble() * Math.TAU, r = 4 * Math.sqrt(RANDOM.nextDouble());
                mc.level.addAlwaysVisibleParticle(ParticleTypes.BUBBLE_COLUMN_UP, true, e.getX() + .5 + r * Math.cos(a), -34 + RANDOM.nextDouble() * 70, e.getZ() + .5 + r * Math.sin(a), 0, .4, 0);
            }
            mc.level.addAlwaysVisibleParticle(ParticleTypes.GLOW, true, e.getX() + .5 + RANDOM.nextDouble() * 6 - 3, -30 + RANDOM.nextDouble() * 60, e.getZ() + .5 + RANDOM.nextDouble() * 6 - 3, 0, .2, 0);
        }
        var f = spot("ilha_da_cachoeira");
        if (f != null && Math.hypot(x - f.x(), z - f.z()) < 190) {
            for (int i = 0; i < 9; i++) {
                double h = RANDOM.nextDouble() * 190, a = h / 11 + now * .11 + (i % 3) * 2.094, r = 8 + 2 * Math.sin(h / 30);
                mc.level.addAlwaysVisibleParticle(i % 3 == 0 ? ParticleTypes.GLOW : ParticleTypes.END_ROD, true, f.x() + 46.5 + r * Math.cos(a), 64 + h, f.z() + 22.5 + r * Math.sin(a), -Math.sin(a) * .12, .22, Math.cos(a) * .12);
            }
            for (int i = 0; i < 8; i++) mc.level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, f.x() + (RANDOM.nextDouble() - .5) * 46, 63.5, f.z() - 40 + RANDOM.nextDouble() * 16, (RANDOM.nextDouble() - .5) * .16, .08 + RANDOM.nextDouble() * .1, .06);
        }
    }

    private static boolean y(Vec3 e, double low, double high) { return e.y > low && e.y < high; }

    private static void mono(Minecraft mc, boolean on) {
        var now = mc.gameRenderer.currentEffect();
        boolean ours = now != null && now.getName().equals(MONO.toString());
        if (on && !ours) mc.gameRenderer.loadEffect(MONO);
        else if (!on && ours) mc.gameRenderer.shutdownEffect();
    }

    /** Barulhos sem dono, quase sempre pelas costas. */
    private static void scare(Minecraft mc, Vec3 eye) {
        if (spooky < .5f || --nextScare > 0) return;
        nextScare = 90 + RANDOM.nextInt(260);
        SoundEvent[] list = {SoundEvents.AMBIENT_CAVE.value(), SoundEvents.WITCH_CELEBRATE, SoundEvents.WITCH_AMBIENT, SoundEvents.GHAST_SCREAM, SoundEvents.ENDERMAN_STARE, SoundEvents.WARDEN_HEARTBEAT, SoundEvents.WARDEN_NEARBY_CLOSEST,
                SoundEvents.VEX_AMBIENT, SoundEvents.WOLF_HOWL, SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundEvents.PHANTOM_AMBIENT, SoundEvents.EVOKER_PREPARE_SUMMON, SoundEvents.CAT_HISS, SoundEvents.CHAIN_STEP};
        double a = Math.toRadians(mc.player.getYRot() + 90 + 180 + (RANDOM.nextDouble() - .5) * 130), d = 4 + RANDOM.nextDouble() * 13;
        var s = list[RANDOM.nextInt(list.length)];
        float pitch = .45f + RANDOM.nextFloat() * .5f;
        for (int i = s == SoundEvents.CHAIN_STEP || s == SoundEvents.WARDEN_HEARTBEAT ? 3 : 1; i > 0; i--)
            mc.level.playLocalSound(eye.x + d * Math.cos(a) + i, eye.y, eye.z + d * Math.sin(a), s, SoundSource.AMBIENT, 1.1f, pitch - i * .03f, false);
        if (RANDOM.nextInt(4) == 0) nextScare = 25;
    }

    // ------------------------------------------------------------------ névoa

    @SubscribeEvent(priority = EventPriority.LOW)
    static void onFog(ViewportEvent.RenderFog event) {
        if (scene == null || event.getType() != FogType.NONE) return;
        float k = Math.max(Math.max(snow, sand), Math.max(eyes, spooky));
        if (k < .01f || event.getCamera().getPosition().y < 40) return;
        float end = snow > 0 ? peak > .5f ? 62 : 46 : sand > 0 ? 42 : eyes > 0 ? 150 : 96;
        float far = event.getFarPlaneDistance();
        event.setNearPlaneDistance(Mth.lerp(k, event.getNearPlaneDistance(), end * .06f));
        event.setFarPlaneDistance(Mth.lerp(k, far, Math.min(far, end)));
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void onFogColor(ViewportEvent.ComputeFogColor event) {
        var mc = Minecraft.getInstance();
        if (scene == null || mc.level == null) return;
        var at = event.getCamera().getPosition();
        if (Math.hypot(at.x - SmpAbyss.X, at.z - SmpAbyss.Z) < SmpAbyss.R + 60 && at.y < SmpAbyss.CEILING + 10) {
            float pulse = (float) (.5 + .5 * Math.sin(mc.level.getGameTime() / 90.));
            tint(event, 1, .02f, .20f + .03f * pulse, .33f + .04f * pulse);
            return;
        }
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        float day = Math.clamp(mc.level.getSkyDarken(1) * 1.1f - .1f, .12f, 1);
        tint(event, snow, .80f * day, .85f * day, .91f * day);
        tint(event, sand, .80f * day, .60f * day, .34f * day);
        tint(event, eyes, .035f, .075f, .045f);
        tint(event, spooky, .20f * day + .03f, .09f * day + .02f, .05f * day + .03f);
    }

    private static void tint(ViewportEvent.ComputeFogColor e, float k, float r, float g, float b) {
        if (k <= 0) return;
        e.setRed(Mth.lerp(k, e.getRed(), r));
        e.setGreen(Mth.lerp(k, e.getGreen(), g));
        e.setBlue(Mth.lerp(k, e.getBlue(), b));
    }

    // ------------------------------------------------------------------ desenho

    private static BufferBuilder begin(boolean additive, boolean depth) {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, additive ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(depth);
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

    private static void v(BufferBuilder b, double x, double y, double z, float r, float g, float l, float a) {
        b.addVertex((float) x, (float) y, (float) z).setColor(Math.clamp(r, 0, 1), Math.clamp(g, 0, 1), Math.clamp(l, 0, 1), Math.clamp(a, 0, 1));
    }

    @SubscribeEvent
    static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || scene == null) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var cam = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = mc.level.getGameTime() + partial, t = now % 240000 / 20.0, reach = mc.gameRenderer.getRenderDistance();
        float day = Math.clamp(mc.level.getSkyDarken(1), .2f, 1f);
        var left = event.getCamera().getLeftVector();
        var up = event.getCamera().getUpVector();
        for (var r : scene.roads()) rainbow(r, cam, t);
        for (var s : scene.spots()) {
            double d = s.far(cam.x, cam.z);
            if (d > reach * 3) continue;
            switch (s.id()) {
                case "ilha_da_aurora_morta" -> aurora(s, cam, t, day);
                case "ilha_da_cachoeira" -> veil(s, cam, t, day);
                case "ilha_dos_redemoinhos" -> whirl(s, cam, t, day);
                case "ilha_do_redemoinho_de_areia" -> dune(s, cam, t, day, left, up);
                case "ilha_do_tornado" -> tornado(s, cam, now, t, day, left, up);
                case "ilha_das_miragens" -> { if (d < 0) mirages(mc, s, cam, partial, now); }
                default -> { }
            }
        }
        if (Math.hypot(cam.x - SmpAbyss.X, cam.z - SmpAbyss.Z) < SmpAbyss.R + 60 && cam.y < SmpAbyss.CEILING + 10) bubbles(cam, t);
        if (eyes > .01f) eyes(cam, t, reach, left, up);
        if (snow > .01f) flakes(cam, t, left, up, snow, day, false);
        if (sand > .01f) flakes(cam, t, left, up, sand, day, true);
    }

    /** Fita sólida de sete cores com espessura, brilho em volta e faíscas; o jogador anda por cima dela. */
    private static void rainbow(SmpRainbow.Road r, Vec3 cam, double t) {
        double l = r.length(), ux = (r.x1() - r.x0()) / l, uz = (r.z1() - r.z0()) / l;
        double mid = (cam.x - r.x0()) * ux + (cam.z - r.z0()) * uz, across = Math.abs(-(cam.x - r.x0()) * uz + (cam.z - r.z0()) * ux);
        double reach = 760;
        if (mid < -reach || mid > l + reach || across > reach) return;
        double from = Math.max(0, mid - reach), to = Math.min(l, mid + reach);
        for (int pass = 0; pass < 2; pass++) {
            var b = begin(pass == 1, pass == 0);
            for (double a = Math.floor(from / 4) * 4; a < to; a += 4) {
                double t0 = Math.max(0, a / l), t1 = Math.min(1, (a + 4) / l);
                for (int k = 0; k < 7; k++) {
                    double w = pass == 0 ? 0 : 1.6, o0 = -7 + k * 2 - (k == 0 ? w : 0), o1 = -5 + k * 2 + (k == 6 ? w : 0);
                    var p = r.at(t0, o0); var q = r.at(t0, o1); var m = r.at(t1, o1); var n = r.at(t1, o0);
                    int c = BANDS[k];
                    float wave = (float) (.86 + .14 * Math.sin(a * .09 - t * 2.4 + k * .5)), al = pass == 0 ? .84f : .2f;
                    float cr = (c >> 16 & 255) / 255f * wave, cg = (c >> 8 & 255) / 255f * wave, cb = (c & 255) / 255f * wave;
                    double top = (pass == 0 ? .02 : .3) - cam.y, low = (pass == 0 ? -1.1 : -1.6) - cam.y;
                    v(b, p[0] - cam.x, p[1] + top, p[2] - cam.z, cr, cg, cb, al); v(b, q[0] - cam.x, q[1] + top, q[2] - cam.z, cr, cg, cb, al);
                    v(b, m[0] - cam.x, m[1] + top, m[2] - cam.z, cr, cg, cb, al); v(b, n[0] - cam.x, n[1] + top, n[2] - cam.z, cr, cg, cb, al);
                    float s = .8f;
                    v(b, p[0] - cam.x, p[1] + low, p[2] - cam.z, cr * s, cg * s, cb * s, al); v(b, q[0] - cam.x, q[1] + low, q[2] - cam.z, cr * s, cg * s, cb * s, al);
                    v(b, m[0] - cam.x, m[1] + low, m[2] - cam.z, cr * s, cg * s, cb * s, al); v(b, n[0] - cam.x, n[1] + low, n[2] - cam.z, cr * s, cg * s, cb * s, al);
                    if (k == 0 || k == 6) {
                        var e = k == 0 ? p : q; var f = k == 0 ? n : m;
                        v(b, e[0] - cam.x, e[1] + top, e[2] - cam.z, cr, cg, cb, al); v(b, f[0] - cam.x, f[1] + top, f[2] - cam.z, cr, cg, cb, al);
                        v(b, f[0] - cam.x, f[1] + low, f[2] - cam.z, cr * .7f, cg * .7f, cb * .7f, al); v(b, e[0] - cam.x, e[1] + low, e[2] - cam.z, cr * .7f, cg * .7f, cb * .7f, al);
                    }
                }
            }
            end(b);
        }
    }

    /** As saídas do reino: colunas claras de água subindo até o teto. */
    private static void bubbles(Vec3 cam, double t) {
        var b = begin(true, false);
        for (int n = 0; n < 6; n++) {
            var e = SmpAbyss.exit(n);
            for (int k = 0; k < 20; k++) for (int j = 0; j < 12; j++) for (int c = 0; c < 4; c++) {
                double a = (c == 1 || c == 2 ? k + 1 : k) * Math.TAU / 20, h = (c > 1 ? j + 1 : j) / 12., y = -40 + 84 * h, r = 4.3 + .4 * Math.sin(a * 3 + h * 14 - t * 3);
                float w = (float) (.13 + .09 * Math.sin(a * 4 + h * 22 - t * 5));
                v(b, e.getX() + .5 + r * Math.cos(a) - cam.x, y - cam.y, e.getZ() + .5 + r * Math.sin(a) - cam.z, .55f, .95f, 1f, w * (float) Math.min(1, h * 6));
            }
        }
        end(b);
    }

    /** Cortinas de luz em camadas que ondulam sobre a ilha. */
    private static void aurora(SmpRemakeScene.Spot s, Vec3 cam, double t, float day) {
        var b = begin(true, false);
        float power = Mth.lerp(day, .95f, .42f);
        for (int i = 0; i < 7; i++) {
            double base = 176 + 13 * (i % 3), row = (i - 3) * 135;
            double[] last = null;
            for (int k = 0; k <= 130; k++) {
                double u = (k - 65) * 13, w = row + 62 * Math.sin(u / 150 + t * .11 + i * 1.7) + 24 * Math.sin(u / 47 - t * .23 + i) + 7 * Math.sin(u / 14 + t * .5);
                double fold = .5 + .5 * Math.sin(u / 23 + t * .7 + i * 2.1), high = 74 + 40 * Math.sin(u / 90 + i) + 26 * fold;
                double edge = Math.clamp((65 - Math.abs(k - 65)) / 18., 0, 1);
                float a = (float) (power * edge * (.24 + .5 * fold * fold));
                double[] p = {s.x() + u - cam.x, base + 9 * Math.sin(u / 60 + t * .3) - cam.y, s.z() + w - cam.z, high, a};
                if (last != null) {
                    double[][] q = {last, p};
                    float[][] c = {{.12f, .5f, .32f, .0f}, {.16f, 1f, .55f, 1f}, {.18f, .8f, .85f, .55f}, {.66f, .22f, .95f, 0f}};
                    double[] h = {-.07, .06, .42, 1};
                    for (int j = 0; j < 3; j++) {
                        v(b, q[0][0], q[0][1] + h[j] * q[0][3], q[0][2], c[j][0], c[j][1], c[j][2], (float) (c[j][3] * q[0][4]));
                        v(b, q[1][0], q[1][1] + h[j] * q[1][3], q[1][2], c[j][0], c[j][1], c[j][2], (float) (c[j][3] * q[1][4]));
                        v(b, q[1][0], q[1][1] + h[j + 1] * q[1][3], q[1][2], c[j + 1][0], c[j + 1][1], c[j + 1][2], (float) (c[j + 1][3] * q[1][4]));
                        v(b, q[0][0], q[0][1] + h[j + 1] * q[0][3], q[0][2], c[j + 1][0], c[j + 1][1], c[j + 1][2], (float) (c[j + 1][3] * q[0][4]));
                    }
                }
                last = p;
            }
        }
        end(b);
    }

    /** Véu branco despencando na frente da grande queda, com névoa na base. */
    private static void veil(SmpRemakeScene.Spot s, Vec3 cam, double t, float day) {
        var b = begin(false, false);
        float w = .45f + .55f * day;
        for (int k = -19; k < 19; k++) for (int j = 0; j < 36; j++) for (int c = 0; c < 4; c++) {
            double u = k + (c == 1 || c == 2 ? 1 : 0), y = 63 + (c > 1 ? j + 1 : j) * 3.03, z = -38.2 + (171 - y) / 60 - u * u * .002;
            double run = NaturalIslands.noise(5, u * .9, y / 13 + t * 2.6), fine = NaturalIslands.noise(6, u * 2.1, y / 5 + t * 5.2);
            double a = Math.clamp(.34 + .75 * run + .35 * fine + .5 * Math.pow(Math.max(0, (92 - y) / 29), 2) + .3 * Math.max(0, (y - 160) / 12), 0, .93);
            v(b, s.x() + .5 + u - cam.x, y - cam.y, s.z() + z - cam.z, .90f * w, .97f * w, w, (float) a);
        }
        end(b);
    }

    /** Espuma em espiral correndo pela parede do funil e pela água em volta. */
    private static void whirl(SmpRemakeScene.Spot s, Vec3 cam, double t, float day) {
        var b = begin(false, false);
        double[] radii = new double[40];
        for (int i = 0; i < 40; i++) radii[i] = 9 + 139 * Math.pow(i / 39., 1.25);
        int n = 120;
        for (int i = 0; i + 1 < 40; i++) for (int k = 0; k < n; k++) {
            for (int c = 0; c < 4; c++) {
                double r = radii[c == 1 || c == 2 ? i + 1 : i], a = (c > 1 ? k + 1 : k) * Math.TAU / n;
                double y = r < 71 ? 18 + 44 * Math.pow((r - 9) / 62, 1 / 1.9) + 1.35 : 63.05;
                double p = Math.sin(4 * a + 15 * Math.log(r) + t * 3.1), q = Math.sin(7 * a + 21 * Math.log(r) + t * 4.3);
                double foam = Math.pow(Math.max(0, .62 * p + .38 * q), 1.5), rim = Math.clamp((148 - r) / 60, 0, 1);
                float w = (float) (.25 + .75 * foam) * (.35f + .65f * day);
                v(b, s.x() + .5 + r * Math.cos(a) - cam.x, y - cam.y, s.z() + .5 + r * Math.sin(a) - cam.z, .55f * w + .3f * w, .88f * w, .98f * w, (float) ((.16 + .74 * foam) * rim));
            }
        }
        end(b);
    }

    private static void dune(SmpRemakeScene.Spot s, Vec3 cam, double t, float day, Vector3f left, Vector3f up) {
        var b = begin(false, false);
        int n = 110;
        for (int i = 0; i < 34; i++) for (int k = 0; k < n; k++) for (int c = 0; c < 4; c++) {
            double r = 9 + 158 * (c == 1 || c == 2 ? i + 1 : i) / 34., a = (c > 1 ? k + 1 : k) * Math.TAU / n, q = 1 - r / 170;
            double y = 66 - 92 * Math.pow(q, 1.25) + 3.6;
            double foam = Math.pow(Math.max(0, Math.sin(5 * a + r / 9 + t * 3.4)), 2);
            float w = .55f + .45f * day;
            v(b, s.x() + .5 + r * Math.cos(a) - cam.x, y - cam.y, s.z() + .5 + r * Math.sin(a) - cam.z, .93f * w, .77f * w, .48f * w, (float) (.62 * foam * Math.min(1, q * 6)));
        }
        end(b);
        var puffs = new ArrayList<SmpVolcanoSmokeClient.Puff>(420);
        for (int i = 0; i < 420; i++) {
            double age = Mth.frac(t / 13 + SmpVolcanoSmokeClient.hash(i, 1)), r = 12 + 150 * Math.pow(1 - age, 1.1), a = i * 2.39996 + t * (.55 + 26 / (r + 16)), q = 1 - r / 170;
            double y = 66 - 92 * Math.pow(Math.max(0, q), 1.25) + 5 + 30 * SmpVolcanoSmokeClient.hash(i, 2) * (1 - .4 * age);
            SmpVolcanoSmokeClient.add(puffs, s.x() + r * Math.cos(a) - cam.x, y - cam.y, s.z() + r * Math.sin(a) - cam.z, 5 + 7 * SmpVolcanoSmokeClient.hash(i, 3), a, i,
                    (float) (.34 * Math.min(1, age * 6) * Math.min(1, (1 - age) * 6)), .62f * day + .12f, .3f * day, 1, 6);
        }
        puffs.sort((p, q) -> Float.compare(q.far(), p.far()));
        SmpVolcanoSmokeClient.draw(puffs, left, up);
    }

    private static void tornado(SmpRemakeScene.Spot s, Vec3 cam, double now, double t, float day, Vector3f left, Vector3f up) {
        var at = SmpRemakeWorld.tornado(s.x(), s.z(), s.r(), now);
        if (at[2] <= 0) return;
        float k = (float) at[2];
        var puffs = new ArrayList<SmpVolcanoSmokeClient.Puff>(1700);
        double ox = at[0] - cam.x, oz = at[1] - cam.z, drop = (1 - k) * 170;
        for (int i = 0; i < 1500; i++) {
            double h = Math.pow(SmpVolcanoSmokeClient.hash(i, 1), .8), y = 64 + 176 * h;
            if (y < 64 + drop) continue; // o funil desce da nuvem
            double lean = 20 * Math.sin(h * 2.6 + t * .35) * h, lz = 15 * Math.cos(h * 2.1 + t * .28) * h;
            double r = 4 + 46 * Math.pow(h, 2.1) + 3 * Math.sin(h * 19 - t * 3), wall = r * (.82 + .3 * SmpVolcanoSmokeClient.hash(i, 2));
            double a = i * 2.39996 - t * (7.5 - 4.6 * h) + h * 9;
            float shade = (float) (.24 + .16 * SmpVolcanoSmokeClient.hash(i, 3) + .13 * Math.cos(a - .8)) * (.4f + .6f * day);
            SmpVolcanoSmokeClient.add(puffs, ox + lean + wall * Math.cos(a), y - cam.y, oz + lz + wall * Math.sin(a), 3.4 + 12 * Math.pow(h, 1.4), a * .4, i, .82f * k, shade, 0, 1, 5);
        }
        for (int i = 0; i < 260; i++) { // saia de poeira e destroços
            double a = i * 2.39996 - t * 4.2, r = 10 + 34 * SmpVolcanoSmokeClient.hash(i, 5), y = 64 + 15 * Math.pow(SmpVolcanoSmokeClient.hash(i, 6), 2) * k;
            SmpVolcanoSmokeClient.add(puffs, ox + r * Math.cos(a), y - cam.y, oz + r * Math.sin(a), 5 + 7 * SmpVolcanoSmokeClient.hash(i, 7), a, i, .5f * k, .42f * (.4f + .6f * day), .08f, 1, 5);
        }
        puffs.sort((p, q) -> Float.compare(q.far(), p.far()));
        SmpVolcanoSmokeClient.draw(puffs, left, up);
        var b = begin(false, true);
        for (int i = 0; i < 90; i++) {
            double h = SmpVolcanoSmokeClient.hash(i, 8), a = i * 2.39996 - t * (5 - 2 * h), r = 7 + 48 * Math.pow(h, 1.7), y = 65 + 130 * h + 4 * Math.sin(t * 2 + i), z = .35 + .6 * SmpVolcanoSmokeClient.hash(i, 9);
            double cx = ox + r * Math.cos(a), cy = y - cam.y, cz = oz + r * Math.sin(a), spin = t * 6 + i;
            float c = i % 3 == 0 ? .3f : .22f;
            for (int e = 0; e < 4; e++) {
                double q = spin + e * Math.PI / 2, m = z * Math.cos(q), w = z * Math.sin(q);
                v(b, cx + left.x() * m + up.x() * w, cy + left.y() * m + up.y() * w, cz + left.z() * m + up.z() * w, c, c * .8f, c * .55f, k);
            }
        }
        end(b);
    }

    /** Neve ou areia que passa pela câmera levada pelo vento. */
    private static void flakes(Vec3 cam, double t, Vector3f left, Vector3f up, float k, float day, boolean dust) {
        var b = begin(false, false);
        double box = 34, wx = dust ? 27 : 13, wy = dust ? -1.4 : -7, wz = dust ? 9 : 5, n = Math.sqrt(wx * wx + wy * wy + wz * wz);
        int count = (int) (k * (dust ? 2300 : 2700));
        float light = .3f + .7f * day;
        for (int i = 0; i < count; i++) {
            double gust = 1 + .3 * SmpVolcanoSmokeClient.hash(i, 4);
            double x = Mth.frac(SmpVolcanoSmokeClient.hash(i, 1) + (wx * t * gust - cam.x) / box) * box - box / 2, y = Mth.frac(SmpVolcanoSmokeClient.hash(i, 2) + (wy * t * gust + Math.sin(t * 1.7 + i) - cam.y) / box) * box - box / 2,
                    z = Mth.frac(SmpVolcanoSmokeClient.hash(i, 3) + (wz * t * gust + Math.cos(t * 1.3 + i) - cam.z) / box) * box - box / 2;
            double d = Math.sqrt(x * x + y * y + z * z);
            if (d < 1.2 || d > box / 2) continue;
            float a = (float) (Math.min(1, (box / 2 - d) / 5) * (dust ? .55 : .9));
            double len = dust ? .75 : .13 + .1 * SmpVolcanoSmokeClient.hash(i, 5), w = dust ? .022 : .035 + .04 * SmpVolcanoSmokeClient.hash(i, 6);
            double sx = wx / n * len, sy = wy / n * len, sz = wz / n * len;
            float r = dust ? .87f * light : light, g = dust ? .68f * light : light, l = dust ? .4f * light : light;
            v(b, x - up.x() * w, y - up.y() * w, z - up.z() * w, r, g, l, a); v(b, x + sx - up.x() * w, y + sy - up.y() * w, z + sz - up.z() * w, r, g, l, a);
            v(b, x + sx + up.x() * w, y + sy + up.y() * w, z + sz + up.z() * w, r, g, l, a); v(b, x + up.x() * w, y + up.y() * w, z + up.z() * w, r, g, l, a);
        }
        end(b);
    }

    // ------------------------------------------------------------------ olhos

    private static void eyes(Vec3 cam, double t, double reach, Vector3f left, Vector3f up) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, eyeTexture());
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        double dome = Math.min(reach * 2.4, 420);
        for (int i = 0; i < 54; i++) {
            double a = i * 2.39996, h = .13 + .8 * SmpVolcanoSmokeClient.hash(i, 1), f = Math.sqrt(1 - h * h), size = dome * (.03 + .075 * Math.pow(SmpVolcanoSmokeClient.hash(i, 2), 2));
            eye(b, dome * f * Math.cos(a), dome * h, dome * f * Math.sin(a), size, i, t, left, up, eyes);
        }
        var s = spot("ilha_dos_olhos");
        if (s != null) {
            for (int i = 0; i < 40; i++) {
                double a = i * 2.39996, d = 24 + s.r() * .7 * Math.sqrt(i / 40.), y = roof(s.x() + d * Math.cos(a), s.z() + d * Math.sin(a)) + 7 + 34 * SmpVolcanoSmokeClient.hash(i, 3) + 2 * Math.sin(t * .6 + i);
                eye(b, s.x() + d * Math.cos(a) - cam.x, y - cam.y, s.z() + d * Math.sin(a) - cam.z, 3.5 + 7 * SmpVolcanoSmokeClient.hash(i, 4), i + 100, t, left, up, eyes);
            }
            eye(b, s.x() - cam.x, roof(s.x(), s.z()) + 72 + 3 * Math.sin(t * .4) - cam.y, s.z() - cam.z, 46, 777, t, left, up, eyes);
        }
        var mesh = b.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static double roof(double x, double z) {
        return Math.max(90, Minecraft.getInstance().level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)));
    }

    /** Globo com pálpebras que piscam; a íris sempre termina apontada para a câmera. */
    private static void eye(BufferBuilder b, double x, double y, double z, double size, int id, double t, Vector3f left, Vector3f up, float alpha) {
        double d = Math.sqrt(x * x + y * y + z * z), near = Math.clamp((d - size) / 6, 0, 1), beat = Mth.positiveModulo(t + SmpVolcanoSmokeClient.hash(id, 7) * 9, 5 + 5 * SmpVolcanoSmokeClient.hash(id, 8));
        double open = Math.clamp(Math.abs(beat - .18) / .18, .05, 1);
        // Olhadas rápidas para os lados e de volta para o jogador.
        double glance = Mth.positiveModulo(t * .5 + SmpVolcanoSmokeClient.hash(id, 9) * 7, 7) < .5 ? .18 * size : 0;
        quad(b, x, y, z, size, size * open, 0, left, up, alpha * (float) near);
        double k = .995, g = glance * (id % 2 == 0 ? 1 : -1);
        quad(b, x * k + left.x() * g, y * k + left.y() * g, z * k + left.z() * g, size * .46, size * .46 * Math.min(1, open * 1.05), 1, left, up, alpha * (float) near);
    }

    private static void quad(BufferBuilder b, double x, double y, double z, double w, double h, int half, Vector3f left, Vector3f up, float a) {
        float u0 = half * .5f, u1 = u0 + .5f;
        for (int[] c : new int[][]{{1, 1}, {1, -1}, {-1, -1}, {-1, 1}})
            b.addVertex((float) (x + left.x() * w * c[0] + up.x() * h * c[1]), (float) (y + left.y() * w * c[0] + up.y() * h * c[1]), (float) (z + left.z() * w * c[0] + up.z() * h * c[1]))
                    .setUv(c[0] > 0 ? u0 : u1, c[1] > 0 ? 0 : 1).setColor(1f, 1f, 1f, a);
    }

    private static ResourceLocation eyeTexture() {
        if (eyeTexture != null) return eyeTexture;
        int n = 256;
        var image = new NativeImage(n * 2, n, false);
        for (int x = 0; x < n; x++) for (int y = 0; y < n; y++) {
            double u = (x + .5) / n * 2 - 1, w = (y + .5) / n * 2 - 1, r = Math.hypot(u, w);
            // Esclera amendoada com veias; borda escura das pálpebras.
            double lid = .62 * Math.pow(Math.max(0, 1 - u * u), .75), in = (lid - Math.abs(w)) / .62;
            double vein = Math.abs(NaturalIslands.noise(31, u * 6 + Math.atan2(w, u) * 2, r * 5)), red = Math.clamp(r * .8 - .22 + (vein < .07 ? .5 : 0), 0, 1), shade = Math.clamp(in * 4, 0, 1);
            double a = Math.clamp(in / .05 + .8, 0, 1);
            image.setPixelRGBA(x, y, rgba((232 - 40 * red) * shade + 24 * (1 - shade), (222 - 170 * red) * shade + 4 * (1 - shade), (205 - 160 * red) * shade + 8 * (1 - shade), in < -.04 ? 0 : a * 255));
            // Íris vermelha raiada com pupila em fenda.
            double ray = .6 + .4 * NaturalIslands.noise(77, Math.atan2(w, u) * 9, r * 2), pupil = Math.hypot(u * 3.1, w * 1.12), glow = Math.hypot(u + .3, w + .34) < .13 ? 1 : 0;
            double c = pupil < .8 ? 0 : 1, rim = Math.clamp((1 - r) * 9, 0, 1), k = c * (.35 + .65 * rim);
            image.setPixelRGBA(n + x, y, rgba(Math.max((255 * (.55 + .45 * ray)) * k, 255 * glow), Math.max((120 * ray * (1.15 - r)) * k, 240 * glow), Math.max(18 * k, 230 * glow), Math.clamp((1 - r) * 40, 0, 1) * 255));
        }
        var tex = new DynamicTexture(image);
        tex.setFilter(true, false);
        return eyeTexture = Minecraft.getInstance().getTextureManager().register("tpirateswg_eye", tex);
    }

    private static int rgba(double r, double g, double b, double a) {
        return (int) Math.clamp(a, 0, 255) << 24 | (int) Math.clamp(b, 0, 255) << 16 | (int) Math.clamp(g, 0, 255) << 8 | (int) Math.clamp(r, 0, 255);
    }

    // ------------------------------------------------------------------ miragens

    private static final Block[] TREASURE = {Blocks.CHEST, Blocks.DIAMOND_ORE, Blocks.GOLD_BLOCK, Blocks.EMERALD_ORE, Blocks.CHEST, Blocks.DIAMOND_BLOCK, Blocks.ANCIENT_DEBRIS, Blocks.ENDER_CHEST};

    /** Baús, minérios e monstros que não existem: tremem de longe e se desfazem devagar quando alguém chega perto. */
    private static long mirageClock;

    /** Chão visível perto da altura dos olhos: nem topo de cogumelo gigante, nem fundo de caverna. */
    private static double standing(net.minecraft.client.multiplayer.ClientLevel level, int x, int eye, int z) {
        var p = new BlockPos.MutableBlockPos();
        int open = 0;
        for (int y = eye + 10; y > eye - 22; y--) {
            var b = level.getBlockState(p.set(x, y, z));
            if (b.getCollisionShape(level, p).isEmpty() && b.getFluidState().isEmpty()) { open++; continue; }
            if (open >= 3 && b.isCollisionShapeFullBlock(level, p) && !b.is(net.minecraft.tags.BlockTags.LEAVES) && !b.is(net.minecraft.tags.BlockTags.LOGS)
                    && !(b.getBlock() instanceof net.minecraft.world.level.block.HugeMushroomBlock)) return y + 1;
            open = 0;
        }
        return Double.NaN;
    }

    private static void mirages(Minecraft mc, SmpRemakeScene.Spot s, Vec3 cam, float partial, double now) {
        if (ghostLevel != mc.level || ghosts == null) { ghostLevel = mc.level; ghosts = ghosts(mc.level); }
        var source = mc.renderBuffers().bufferSource();
        long nano = System.nanoTime();
        float dt = (float) Math.min(.25, (nano - mirageClock) / 1e9);
        mirageClock = nano;
        int cell = 18, cx = Mth.floor(cam.x / cell), cz = Mth.floor(cam.z / cell);
        for (int i = -3; i <= 3; i++) for (int k = -3; k <= 3; k++) {
            int gx = cx + i, gz = cz + k;
            long key = Mth.getSeed(gx, 9, gz);
            int roll = (int) Math.floorMod(key >> 16, 1000L);
            if (roll > 560) continue;
            double x = gx * cell + 3 + Math.floorMod(key >> 9, 16L) + .5, z = gz * cell + 3 + Math.floorMod(key >> 21, 16L) + .5;
            if (s.far(x, z) > -14 || !mc.level.hasChunk(Mth.floor(x) >> 4, Mth.floor(z) >> 4)) continue;
            double y = standing(mc.level, Mth.floor(x), Mth.floor(cam.y), Mth.floor(z));
            if (Double.isNaN(y)) continue;
            double d = Math.sqrt(cam.distanceToSqr(x, y + 1, z));
            float goal = d < 13 || d > 64 ? 0 : 1, a = MIRAGE.getOrDefault(key, 0f);
            // Some em cerca de um segundo e meio, em qualquer taxa de quadros; demora bem mais para reaparecer.
            a = Math.clamp(a + (goal > a ? .4f : -.7f) * dt, 0, 1);
            MIRAGE.put(key, a);
            if (a < .02f) continue;
            var pose = new PoseStack();
            double heat = .05 * Math.sin(now * .13 + roll);
            pose.translate(x - cam.x + heat, y - cam.y, z - cam.z);
            pose.scale((float) (1 + heat), (float) (1 + .5 * Math.sin(now * .09 + roll) * .08), 1);
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(x, y + 1, z));
            float show = a * (float) (.86 + .14 * Math.sin(now * .21 + roll));
            if (roll < 330) {
                var state = TREASURE[roll % TREASURE.length].defaultBlockState();
                boolean chest = state.is(Blocks.CHEST) || state.is(Blocks.ENDER_CHEST);
                int stack = chest ? 1 : 2 + roll % 3;
                for (int n = 0; n < stack; n++) {
                    pose.pushPose();
                    pose.translate(-.5 + (n == 2 ? 1 : 0), n == 1 ? 1 : 0, -.5 + (n == 3 ? 1 : 0));
                    mc.getBlockRenderer().renderSingleBlock(state, pose, type -> new Fade(source.getBuffer(chest ? RenderType.entityTranslucentCull(Sheets.CHEST_SHEET) : Sheets.translucentCullBlockSheet()), show), light, OverlayTexture.NO_OVERLAY);
                    pose.popPose();
                }
            } else {
                var ghost = ghosts[roll % ghosts.length];
                ghost.setPos(x, y, z);
                float yaw = (float) Math.toDegrees(Math.atan2(cam.z - z, cam.x - x)) - 90;
                ghost.yBodyRot = ghost.yBodyRotO = ghost.yHeadRot = ghost.yHeadRotO = yaw;
                ghost.setYRot(yaw);
                ghost.yRotO = yaw;
                ghost.tickCount = (int) now + roll;
                // O modo "invisível para este jogador" usa mistura; o alfa fixo dele (38/255) é compensado aqui.
                MultiBufferSource faded = type -> new Fade(source.getBuffer(type), show * 255 / 38f);
                mc.getEntityRenderDispatcher().getRenderer(ghost).render(ghost, yaw, partial, pose, faded, light);
            }
        }
        source.endBatch();
        if (MIRAGE.size() > 4000) MIRAGE.clear();
    }

    private static LivingEntity[] ghosts(net.minecraft.client.multiplayer.ClientLevel level) {
        return new LivingEntity[]{
                new Zombie(EntityType.ZOMBIE, level) { @Override public boolean isInvisible() { return true; } @Override public boolean isInvisibleTo(Player p) { return false; } },
                new Creeper(EntityType.CREEPER, level) { @Override public boolean isInvisible() { return true; } @Override public boolean isInvisibleTo(Player p) { return false; } },
                new WitherSkeleton(EntityType.WITHER_SKELETON, level) { @Override public boolean isInvisible() { return true; } @Override public boolean isInvisibleTo(Player p) { return false; } },
                new Ravager(EntityType.RAVAGER, level) { @Override public boolean isInvisible() { return true; } @Override public boolean isInvisibleTo(Player p) { return false; } },
                new Warden(EntityType.WARDEN, level) { @Override public boolean isInvisible() { return true; } @Override public boolean isInvisibleTo(Player p) { return false; } }};
    }

    private record Fade(VertexConsumer to, float alpha) implements VertexConsumer {
        @Override public VertexConsumer addVertex(float x, float y, float z) { to.addVertex(x, y, z); return this; }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) { to.setColor(r, g, b, Math.clamp(Math.round(a * alpha), 0, 255)); return this; }
        @Override public VertexConsumer setUv(float u, float v) { to.setUv(u, v); return this; }
        @Override public VertexConsumer setUv1(int u, int v) { to.setUv1(u, v); return this; }
        @Override public VertexConsumer setUv2(int u, int v) { to.setUv2(u, v); return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { to.setNormal(x, y, z); return this; }
    }
}
