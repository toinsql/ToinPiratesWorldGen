package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Peso das pancadas: tremor, clarao e o tranco de acertar. Quem desliga a distorcao de tela no jogo recebe pouco ou nada. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbJuice {
    private static float shake, before, light, lightBefore, kick, kickBefore;
    private static int tint = 0xFFFFFF;

    /** O ceu da batalha: hora do dia, chuva e trovoada mudam com a fase da luta, so para quem esta nela. */
    private static float mood, hour = 12800;
    static float rain, thunder, blood;
    private static int bolt;

    private FbJuice() {}

    public static long sky(long day) {
        if (mood <= 0) return day;
        float now = Math.floorMod(day, 24000L), way = Mth.wrapDegrees((hour - now) / 24000f * 360) / 360 * 24000;
        return day + (long) (way * FbDraw.ease(mood));
    }

    private static void sky(Minecraft mc) {
        FbDivinity foe = null;
        if (mc.level != null && mc.player != null) for (var x : mc.level.entitiesForRendering()) if (x instanceof FbDivinity d && d.distanceToSqr(mc.player) < 130 * 130) foe = d;
        float h = hour, r = 0, t = 0, b = 0;
        if (foe != null) switch (foe.phase()) {
            case DESPERTAR -> { h = 12900; r = .35f; }
            case CORPO -> { h = 13050; r = .5f; }
            case ASAS -> { h = 13300; r = .8f; t = .5f; }
            case CAIDA -> { h = 13200; r = .2f; }
            case DILUVIO -> { h = 13500; r = 1; t = .9f; }
            case ABISMO -> { h = 18000; r = .6f; t = 1; b = 1; }
            case QUEDA, RASGO -> { h = 14500; r = 1; t = 1; }
            case FIM -> h = 23300;
            default -> h = 18000;
        }
        mood = Mth.clamp(mood + (foe != null ? .012f : -.012f), 0, 1);
        float gap = Mth.wrapDegrees((h - hour) / 24000 * 360) / 360 * 24000;
        hour = Math.floorMod((int) (hour + Mth.clamp(gap, -45, 45)), 24000);
        rain += Mth.clamp(r - rain, -.012f, .012f);
        thunder += Mth.clamp(t - thunder, -.012f, .012f);
        blood += Mth.clamp(b - blood, -.012f, .012f);
        if (foe == null || thunder < .3f || --bolt > 0) return;
        // Raios de verdade em volta da arena, longe de quem luta. So desenho e som.
        var rng = mc.level.random;
        bolt = (int) Mth.lerp(thunder, 150, 45) + rng.nextInt(60);
        var one = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(mc.level);
        if (one == null) return;
        double a = rng.nextDouble() * Math.TAU, far = 58 + rng.nextDouble() * 45;
        one.setId(-900000 - rng.nextInt(90000));
        one.setVisualOnly(true);
        one.moveTo(foe.getX() + Math.cos(a) * far, foe.getY() - 6, foe.getZ() + Math.sin(a) * far);
        mc.level.addEntity(one);
    }

    /** Nevoa vermelha do abismo, para quem joga sem shader. */
    @SubscribeEvent(priority = EventPriority.LOW) static void fog(ViewportEvent.ComputeFogColor e) {
        if (blood < .01f) return;
        e.setRed(Mth.lerp(.8f * blood, e.getRed(), .24f)); e.setGreen(Mth.lerp(.8f * blood, e.getGreen(), .02f)); e.setBlue(Mth.lerp(.8f * blood, e.getBlue(), .05f));
    }

    static void init() {
        FbNet.onClient("tremor", t -> shake(t.getFloat("f")));
        FbNet.onClient("clarao", t -> flash(t.getInt("c"), t.getFloat("f")));
        FbNet.onClient("golpe", t -> {
            float f = t.getFloat("f");
            kick = Math.max(kick, .25f + .75f * f);
            shake(.12f + .3f * f);
            FbDraw.sound(SoundEvents.AMETHYST_BLOCK_BREAK, t.getBoolean("c") ? 1.5f : 1.05f + .2f * f, .7f);
            FbDraw.sound(SoundEvents.PLAYER_ATTACK_STRONG, .75f, .5f + .4f * f);
        });
        FbNet.onClient("vitoria", t -> FbScore.win());
    }

    static void shake(float f) { shake = Math.min(3.4f, Math.max(shake, f)); }
    static void flash(int color, float f) { if (f >= light) { light = f; tint = color; } }

    private static float comfort() { return Minecraft.getInstance().options.screenEffectScale().get().floatValue(); }
    private static float tremor() { return FbGraphics.of(FbGraphics.Opt.TREMOR, 0, .35f, .65f, 1); }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (!Minecraft.getInstance().isPaused()) sky(Minecraft.getInstance());
        before = shake; lightBefore = light; kickBefore = kick;
        shake = shake < .02f ? 0 : shake * .86f;
        light = light < .02f ? 0 : light * .84f;
        kick = kick < .02f ? 0 : kick * .55f;
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { shake = light = kick = mood = rain = thunder = blood = 0; }

    @SubscribeEvent(priority = EventPriority.LOW) static void camera(ViewportEvent.ComputeCameraAngles e) {
        float p = (float) e.getPartialTick(), f = Mth.lerp(p, before, shake) * comfort() * tremor();
        if (f <= .01f) return;
        double t = (System.nanoTime() / 1e9) % 1000;
        e.setYaw(e.getYaw() + f * .8f * (float) (Math.sin(t * 41) + .5 * Math.sin(t * 67 + 1)));
        e.setPitch(e.getPitch() + f * .7f * (float) (Math.sin(t * 47 + 2) + .5 * Math.sin(t * 73)));
        e.setRoll(e.getRoll() + f * .9f * (float) Math.sin(t * 37 + 4));
    }

    @SubscribeEvent static void fov(ViewportEvent.ComputeFov e) {
        float f = Mth.lerp((float) e.getPartialTick(), kickBefore, kick) * comfort();
        if (f > .01f && e.usedConfiguredFov()) e.setFOV(e.getFOV() * (1 - .035 * f));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void veil(RenderGuiEvent.Pre e) {
        float f = Mth.lerp(e.getPartialTick().getGameTimeDeltaPartialTick(true), lightBefore, light) * (.35f + .65f * comfort()) * FbGraphics.of(FbGraphics.Opt.CLAROES, .15f, .5f, 1);
        if (f > .01f) e.getGuiGraphics().fill(0, 0, e.getGuiGraphics().guiWidth(), e.getGuiGraphics().guiHeight(), SmpQuestHud.alpha(tint, Math.min(.85f, f)));
    }
}
