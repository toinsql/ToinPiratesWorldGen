package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

/**
 * Fumaça da Garganta, tremor e ambiente do Inferno, só no cliente.
 *
 * <p>A fumaça são rolos no mundo, com posição, volume e sombra próprios: uma coluna que sai da cratera e aparece de
 * longe, a que o jogador atravessa no túnel e a que escapa pela boca da calha. Todos são função do tempo e do índice
 * (nenhuma entidade nem partícula guardada), testam profundidade e somem perto da câmera.
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpVolcanoSmokeClient {
    private static final RandomSource RANDOM = RandomSource.create();
    private static final int PLUME = 340, MOUTH = 70;
    /** Lado da célula dos rolos em volta de quem desce, e alcance em células. */
    private static final double CELL = 5.5;
    private static final int REACH = 4;
    private static final double GOLDEN = 2.399963229728653;

    private static float target, current, shakeTarget, shake;
    private static SmpVolcanoScene scene;
    private static ResourceLocation texture;
    private static float fogR = .2f, fogG = .05f, fogB = .04f;

    private SmpVolcanoSmokeClient() {}

    static void set(float strength, float shakeAmount) {
        target = Math.clamp(strength, 0f, 1f);
        shakeTarget = Math.clamp(shakeAmount, 0f, 1f);
    }

    static void scene(SmpVolcanoScene s) { scene = s; }
    static float strength() { return current; }
    static float shake() { return shake; }

    /** Câmera dentro do Inferno (mesmo Overworld, X = −96.000). */
    public static boolean inHell() {
        var mc = Minecraft.getInstance();
        if (scene == null || mc.level == null || mc.gameRenderer == null) return false;
        var p = mc.gameRenderer.getMainCamera().getPosition();
        return Math.abs(p.x - scene.coreX()) < SmpAtlas.HELL_RADIUS + 1500 && Math.abs(p.z - scene.coreZ()) < SmpAtlas.HELL_RADIUS + 1500;
    }

    /** Sem céu, sol nem lua: no Inferno e durante toda a descida. */
    public static boolean noSky() { return current > .02f || inHell(); }

    @SubscribeEvent
    static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        scene = null;
        target = current = shakeTarget = shake = 0;
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        current += Math.clamp(target - current, -.03f, .05f);
        shake += Math.clamp(shakeTarget - shake, -.05f, .08f);
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        if (inHell()) { // a cor muda devagar de um anel para o outro
            int c = mc.level.getBiome(BlockPos.containing(eye)).value().getFogColor();
            // Biomas de névoa clara pareceriam céu aberto: limita o brilho e mantém a cor.
            float dim = Math.min(1, 74f / Math.max(1, Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255)))) / 255f;
            fogR += ((c >> 16 & 255) * dim - fogR) * .03f;
            fogG += ((c >> 8 & 255) * dim - fogG) * .03f;
            fogB += ((c & 255) * dim - fogB) * .03f;
        }
        if (shake > .05f && RANDOM.nextFloat() < .04f + .08f * shake)
            mc.level.playLocalSound(eye.x, eye.y - 3, eye.z, RANDOM.nextBoolean() ? SoundEvents.LAVA_AMBIENT : SoundEvents.BASALT_BREAK,
                    SoundSource.AMBIENT, .6f + shake, .5f + RANDOM.nextFloat() * .3f, false);
        // Brasas soltas dentro da fumaça.
        for (int i = (int) (current * 7); i > 0; i--)
            mc.level.addParticle(i % 3 == 0 ? ParticleTypes.LAVA : ParticleTypes.ASH, eye.x + (RANDOM.nextDouble() - .5) * 14,
                    eye.y + (RANDOM.nextDouble() - .5) * 7, eye.z + (RANDOM.nextDouble() - .5) * 14, 0, 0, 0);
    }

    // ------------------------------------------------------------------ rolos de fumaça

    record Puff(float x, float y, float z, float size, float spin, int variant, float alpha, float shade, float glow, float far) {}

    @SubscribeEvent
    static void onRender(RenderLevelStageEvent event) {
        // Depois das nuvens: antes disso elas apareciam por cima da fumaca.
        if (!FbInk.now(event, RenderLevelStageEvent.Stage.AFTER_WEATHER) || scene == null) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var cam = event.getCamera().getPosition();
        double t = (mc.level.getGameTime() % 240000 + event.getPartialTick().getGameTimeDeltaPartialTick(false)) / 20.0;
        var puffs = new ArrayList<Puff>(700);
        float day = inHell() ? .75f : Math.clamp(mc.level.getSkyDarken(1), .3f, 1f);
        plume(puffs, cam, t, day, mc.gameRenderer.getRenderDistance() * 3.4);
        int few = FbGraphics.get(FbGraphics.Opt.FUMACA);
        // So a coluna ao longe rareia. A fumaca do tunel esconde a passagem e fica sempre inteira.
        if (few < 2) { int[] n = {0}; int keep = few == 0 ? 3 : 2; puffs.removeIf(p -> n[0]++ % keep != 0); puffs.replaceAll(p -> new Puff(p.x, p.y, p.z, p.size * (keep == 3 ? 1.45f : 1.25f), p.spin, p.variant, Math.min(1, p.alpha * 1.2f), p.shade, p.glow, p.far)); }
        mouth(puffs, cam, t);
        around(puffs, cam, t);
        if (puffs.isEmpty()) return;
        puffs.sort((a, b) -> Float.compare(b.far, a.far));
        FbInk.world(event, () -> draw(puffs, event.getCamera().getLeftVector(), event.getCamera().getUpVector()));
    }

    static double hash(int i, int salt) {
        return Mth.frac(Math.sin(i * 12.9898 + salt * 78.233) * 43758.5453);
    }

    /** Coluna da cratera. Além do alcance do mundo carregado ela é trazida para perto mantendo o tamanho aparente. */
    static void plume(List<Puff> out, Vec3 cam, double t, float day, double reach) {
        double ox = scene.craterX() + .5 - cam.x, oz = scene.craterZ() + .5 - cam.z;
        double flat = Math.hypot(ox, oz);
        if (flat > 6000) return;
        double pull = Math.min(1, reach / (flat + 1));
        for (int i = 0; i < PLUME; i++) {
            double age = Mth.frac(t / 55 + (i + hash(i, 1) * .8) / PLUME);
            double up = Math.pow(age, .85);
            double ring = Math.sqrt(hash(i, 2)) * (30 + 95 * up);
            double a = i * GOLDEN + t * .05 * (1 - age);
            double x = ox + Math.cos(a) * ring + 150 * up * up;
            double y = 68 + 400 * up - cam.y;
            double z = oz + Math.sin(a) * ring + 40 * up * up;
            float alpha = (float) (Math.min(1, age / .04) * Math.min(1, (1 - age) / .3));
            float shade = (float) (.22 + .2 * up + .09 * hash(i, 3)) * day;
            float glow = (float) Math.max(0, 1 - up / .16) * .8f;
            add(out, x, y, z, 20 + (46 + 50 * hash(i, 17)) * up, (hash(i, 4) - .5) * .9 + Math.sin(t * .1 + i) * .12, i, alpha, shade, glow, pull, 9);
        }
    }

    /** Fumaça que sai pela boca do túnel e escorre pelo teto da caverna da calha. */
    private static void mouth(List<Puff> out, Vec3 cam, double t) {
        double ox = scene.hellX() + .5 - cam.x, oy = 252 - cam.y, oz = scene.hellZ() - 24 - cam.z;
        if (Math.hypot(ox, oz) > 420) return;
        for (int i = 0; i < MOUTH; i++) {
            double age = Mth.frac(t / 38 + (i + hash(i, 5)) / MOUTH);
            double spread = 5 + 22 * age;
            double x = ox + (hash(i, 6) - .5) * 2 * spread;
            double y = oy + (hash(i, 7) - .4) * 14 - 190 * .25 * age + 8 * age;
            double z = oz + 8 - 190 * age;
            float alpha = (float) (Math.min(1, age / .06) * Math.pow(1 - age, .8)) * .8f;
            add(out, x, y, z, 8 + 15 * age, (hash(i, 8) - .5) * 1.2, i, alpha, .3f, .25f * (1 - (float) age), 1, 5);
        }
    }

    /** Rolos que quem desce atravessa. A malha é presa ao trilho: continua igual quando o salto troca de lado. */
    private static void around(List<Puff> out, Vec3 cam, double t) {
        if (current < .02f) return;
        boolean hell = inHell();
        double ax = (hell ? scene.hellX() : scene.craterX()) + .5, ay = hell ? 250 : -40, az = hell ? scene.hellZ() + 80 : scene.jumpZ();
        double px = cam.x - ax, py = cam.y - ay - t * .7, pz = cam.z - az;
        int cx = Mth.floor(px / CELL), cy = Mth.floor(py / CELL), cz = Mth.floor(pz / CELL);
        for (int i = -REACH; i <= REACH; i++) for (int j = -2; j <= 2; j++) for (int k = -REACH; k <= REACH; k++) {
            int gx = cx + i, gy = cy + j, gz = cz + k;
            int id = (gx * 7919 ^ gy * 104729 ^ gz * 1299709) & 0xFFFFF;
            if (hash(id, 9) > .25 + .7 * current) continue;
            double x = (gx + hash(id, 10)) * CELL - px, y = (gy + hash(id, 11)) * CELL - py, z = (gz + hash(id, 12)) * CELL - pz;
            double d = Math.sqrt(x * x + y * y + z * z), edge = REACH * CELL;
            float alpha = (float) (Math.clamp((edge - d) / 6, 0, 1) * Math.min(1, .35 + current));
            add(out, x, y, z, 4.2 + 2.6 * hash(id, 13), (hash(id, 14) - .5) * 2 + t * .05, id, alpha,
                    .22f + .2f * (float) hash(id, 15), .3f * (float) hash(id, 16), 1, 2.6);
        }
    }

    static void add(List<Puff> out, double x, double y, double z, double size, double spin, int variant, float alpha,
                            float shade, float glow, double pull, double nearFade) {
        double d = Math.sqrt(x * x + y * y + z * z);
        // Some ao encostar na câmera, senão um rolo só cobriria a tela de repente.
        alpha *= (float) Math.clamp((d - nearFade * .3) / nearFade, 0, 1);
        if (alpha < .01f) return;
        out.add(new Puff((float) (x * pull), (float) (y * pull), (float) (z * pull), (float) (size * pull), (float) spin,
                variant & 3, alpha, shade, glow, (float) (d * pull)));
    }

    static void draw(List<Puff> puffs, Vector3f left, Vector3f up) {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture());
        RenderSystem.setShaderColor(1, 1, 1, 1);
        var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        int[][] corners = {{1, 1}, {1, -1}, {-1, -1}, {-1, 1}};
        for (var p : puffs) {
            float c = Mth.cos(p.spin), s = Mth.sin(p.spin);
            float u0 = (p.variant & 1) * .5f, v0 = (p.variant >> 1) * .5f;
            for (var k : corners) {
                float a = (k[0] * c - k[1] * s) * p.size, b = (k[0] * s + k[1] * c) * p.size;
                // Luz de cima, brasa por baixo.
                float lit = p.shade * (b > 0 ? 1.16f : .8f), warm = p.glow * (b > 0 ? .45f : 1f);
                buffer.addVertex(p.x + left.x * a + up.x * b, p.y + left.y * a + up.y * b, p.z + left.z * a + up.z * b)
                        .setUv(u0 + (k[0] < 0 ? .498f : .002f), v0 + (k[1] < 0 ? .498f : .002f))
                        .setColor(Math.min(1, lit * 1.06f + warm * .75f), Math.min(1, lit * .94f + warm * .26f),
                                Math.min(1, lit * .9f + warm * .05f), p.alpha);
            }
        }
        var mesh = buffer.build(); // sem nenhum rolo visível não há malha: buildOrThrow derrubava o jogo
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** Quatro rolos com relevo: densidade de ruído dentro de um disco macio e sombra calculada com luz de cima. */
    private static ResourceLocation texture() {
        if (texture != null) return texture;
        int n = 128;
        var image = new NativeImage(n * 2, n * 2, false);
        var argb = pixels(n);
        for (int x = 0; x < n * 2; x++) for (int y = 0; y < n * 2; y++) image.setPixelRGBA(x, y, argb[y * n * 2 + x]);
        var tex = new DynamicTexture(image);
        tex.setFilter(true, false);
        return texture = Minecraft.getInstance().getTextureManager().register("tpirateswg_volcano_smoke", tex);
    }

    static int[] pixels(int n) {
        var out = new int[n * n * 4];
        for (int v = 0; v < 4; v++) {
            var h = new float[n][n];
            for (int x = 0; x < n; x++) for (int y = 0; y < n; y++) {
                double u = (x + .5) / n * 2 - 1, w = (y + .5) / n * 2 - 1, r = Math.sqrt(u * u + w * w);
                double f = 0, amp = .56, k = 1.7;
                for (int o = 0; o < 4; o++, amp *= .42, k *= 2.1)
                    f += amp * (1 - Math.abs(NaturalIslands.noise(0x534D4FL + v * 31L + o, u * k + v * 9, w * k)));
                h[x][y] = (float) Math.max(0, (1 - r * r) * .95 + (f - .62) * 1.15 * (1 - r * .4) - .12);
                if (r >= .985) h[x][y] = 0;
            }
            for (int x = 0; x < n; x++) for (int y = 0; y < n; y++) {
                float d = h[x][y];
                float above = h[x][Math.max(0, y - 5)], side = h[Math.max(0, x - 4)][y];
                double up = 1 - (y + .5) / n * 2, across = (x + .5) / n * 2 - 1;
                double light = Math.clamp(.7 + .3 * up - .12 * across + (d - above) * 1.5 + (d - side) * .5, .3, 1);
                double r = Math.hypot((x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1);
                double alpha = Mth.smoothstep(Math.clamp(d / .5, 0, 1)) * Math.clamp((1 - r) / .22, 0, 1);
                int l = (int) (light * 255);
                out[((v >> 1) * n + y) * n * 2 + (v & 1) * n + x] = (int) (alpha * 245) << 24 | l << 16 | l << 8 | l;
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ névoa, cor e câmera

    /** Ainda no trilho da Garganta, com fumaca ou tremor chegando do servidor. */
    static boolean riding() { return scene != null && (shakeTarget > .02f || current > .05f); }
    static boolean hellSide() { return inHell(); }

    static float smoke() { return Math.min(1, current * 4); }

    @SubscribeEvent
    static void onFog(ViewportEvent.RenderFog event) {
        boolean hell = event.getType() == FogType.NONE && inHell();
        if (current < .01f && !hell) return;
        float far = event.getFarPlaneDistance(), near = event.getNearPlaneDistance();
        if (hell) {
            far = Math.min(Math.min(far, Minecraft.getInstance().gameRenderer.getRenderDistance()), 288) * .92f;
            near = far * .12f;
        }
        float k = current;
        event.setNearPlaneDistance(near * (1 - Math.min(1, k * 3)));
        event.setFarPlaneDistance((float) (Math.pow(far, 1 - k) * Math.pow(4.5, k)));
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() == FogType.NONE && inHell()) {
            event.setRed(fogR);
            event.setGreen(fogG);
            event.setBlue(fogB);
        }
        float k = Math.min(1, current * 3.2f);
        if (k < .01f) return;
        event.setRed(event.getRed() + (.215f - event.getRed()) * k);
        event.setGreen(event.getGreen() + (.155f - event.getGreen()) * k);
        event.setBlue(event.getBlue() + (.13f - event.getBlue()) * k);
    }

    @SubscribeEvent
    static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shake < .01f) return;
        double t = (Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime()) + event.getPartialTick();
        float amp = 1.6f * shake;
        float yaw = (float) (Math.sin(t * 1.9) * .5 + Math.sin(t * 4.7 + 1.3) * .35 + Math.sin(t * 11.3) * .15);
        float pitch = (float) (Math.sin(t * 2.3 + .7) * .5 + Math.sin(t * 6.1) * .35 + Math.sin(t * 13.7 + 2.1) * .15);
        float roll = (float) (Math.sin(t * 1.3 + 2.0) * .6 + Math.sin(t * 5.3) * .4);
        event.setYaw(event.getYaw() + yaw * amp);
        event.setPitch(event.getPitch() + pitch * amp);
        event.setRoll(event.getRoll() + roll * amp * 1.4f);
    }
}
