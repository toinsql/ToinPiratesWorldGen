package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** A chegada: a camera desce do ceu girando ate a pessoa caida na areia; escuro; a pessoa abre os olhos e levanta. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbScene {
    private static final int FALL = 280, DARK = 320, UP = FbArrival.SCENE;
    private static final String[] LINES = {"Que dor de cabeça...", "O que aconteceu?", "Onde estou?"};
    private static int t = -1;
    private static CameraType before = CameraType.FIRST_PERSON;
    /** Escuro pedido pelo servidor: entrar, segurar, sair. */
    private static int fadeIn, fadeHold, fadeOut, fade = -1;

    private FbScene() {}

    static boolean active() { return t >= 0 || FbDivine.scene() || FbPoseShow.on(); }

    static void begin() {
        var mc = Minecraft.getInstance();
        before = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        t = 0;
        mc.setScreen(null);
        FbDraw.sound(SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_RARE, .6f, .5f);
    }

    static void dark(int in, int hold, int out) { fadeIn = in; fadeHold = hold; fadeOut = out; fade = 0; }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { t = fade = -1; return; }
        if (mc.isPaused()) return;
        if (fade >= 0 && ++fade > fadeIn + fadeHold + fadeOut) fade = -1;
        if (t < 0) return;
        t++;
        if (t == 60 || t == 130 || t == 200) FbDraw.sound(SoundEvents.WARDEN_HEARTBEAT, .8f, .7f);
        if (t == DARK) { mc.options.setCameraType(CameraType.FIRST_PERSON); FbDraw.sound(SoundEvents.PLAYER_BREATH, .7f, .8f); }
        if (t == DARK + 30) FbDraw.sound(SoundEvents.SAND_STEP, .8f, 1);
        if (t >= UP) { t = -1; mc.options.setCameraType(before); FbNet.up("acordei"); }
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) { if (t >= 0) Minecraft.getInstance().options.setCameraType(before); t = fade = -1; }

    public static SmpTalkClient.Shot shot(Vec3 pos, float yaw, float pitch, float partial) {
        var take = FbTake.shot(partial); if (take != null) return take; var pose = FbPoseShow.shot(partial); if (pose != null) return pose;
        var p = Minecraft.getInstance().player;
        if (p == null) return null;
        if (t < 0) { var fim = FbKingsClient.shot(partial); return fim != null ? fim : FbDivine.shot(partial); }
        float now = t + partial;
        var feet = p.getPosition(partial);
        if (now < DARK) {
            // Espiral: rapida la em cima, quase parada perto do rosto.
            float k = Mth.clamp(now / FALL, 0, 1), e = 1 - (float) Math.pow(1 - k, 2.4);
            double h = Mth.lerp(e, 74, 2.1), r = Mth.lerp(e, 46, 1.5), a = Math.toRadians(p.yBodyRot + 40 + 235 * e + now * .05);
            var head = feet.add(0, .3, 0);
            var at = head.add(Math.cos(a) * r, h, Math.sin(a) * r);
            // Nunca atravessa folhas ou rochas: chega mais perto se algo tapa.
            var hit = p.level().clip(new ClipContext(head.add(0, .8, 0), at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
            if (hit.getType() != HitResult.Type.MISS && h < 26) at = head.add(0, .8, 0).lerp(hit.getLocation(), .92);
            var to = head.subtract(at);
            return new SmpTalkClient.Shot(at, (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90, (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        }
        float k = FbDraw.ease((now - DARK - 18) / (UP - DARK - 22f)), wob = (1 - k) * Mth.sin(now * .13f);
        return new SmpTalkClient.Shot(feet.add(0, Mth.lerp(k, .28, p.getEyeHeight()), 0), yaw + 5 * wob, Mth.lerp(k, -68, pitch) + 3 * wob);
    }

    @SubscribeEvent static void roll(ViewportEvent.ComputeCameraAngles event) {
        if (t < 0) return;
        float now = t + (float) event.getPartialTick();
        event.setRoll(now < DARK ? 9 * Mth.sin(now * .016f) : 26 * (1 - FbDraw.ease((now - DARK - 14) / (UP - DARK - 26f))));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void clean(RenderGuiLayerEvent.Pre event) { if (t >= 0) event.setCanceled(true); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void draw(RenderGuiEvent.Post event) {
        var g = event.getGuiGraphics();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        if (t >= 0) scene(g, t + partial);
        if (fade >= 0) { float f = fade + partial; veil(g, f < fadeIn ? f / fadeIn : f < fadeIn + fadeHold ? 1 : 1 - (f - fadeIn - fadeHold) / fadeOut); }
    }

    private static void veil(GuiGraphics g, float a) { if (a > .01f) { g.pose().pushPose(); g.pose().translate(0, 0, 900); g.fill(0, 0, g.guiWidth(), g.guiHeight(), SmpQuestHud.alpha(0, Math.min(1, a))); g.pose().popPose(); } }

    private static void scene(GuiGraphics g, float now) {
        int w = g.guiWidth(), h = g.guiHeight();
        float black = now < 30 ? 1 - now / 30 : now < FALL - 24 ? 0 : now < FALL ? (now - FALL + 24) / 24 : now < DARK + 14 ? 1 : 1 - FbDraw.ease((now - DARK - 14) / 60f);
        // Palpebras: duas faixas que abrem devagar, piscando uma vez.
        if (now >= DARK) {
            float k = (now - DARK - 10) / 55f, open = Mth.clamp(k < .45f ? k * .9f : k < .6f ? .4f - (k - .45f) * 2.4f : (k - .6f) * 2.6f, 0, 1);
            int lid = (int) (h * .5f * (1 - open));
            g.fill(0, 0, w, lid, 0xFF000000); g.fill(0, h - lid, w, h, 0xFF000000);
            FbDraw.image(g, "vinheta", -w * .1f, -h * .1f, w * 1.2f, h * 1.2f, 0, .9f * (1 - FbDraw.ease((now - DARK) / 100f)));
        } else {
            int bar = (int) (h * .1f);
            g.fill(0, 0, w, bar, 0xFF000000); g.fill(0, h - bar, w, h, 0xFF000000);
            FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .55f);
        }
        if (now < DARK + 14) { if (black > .01f) g.fill(0, 0, w, h, SmpQuestHud.alpha(0, black)); }
        for (int i = 0; i < 3; i++) {
            float at = now - 48 - i * 72, a = Math.min(at / 16f, (68 - at) / 14f);
            if (a <= 0) continue;
            FbDraw.center(g, LINES[i], FbDraw.SLANT, w / 2f, h * .78f - FbDraw.ease(at / 40f) * 4, 1.9f, FbDraw.CREAM, Math.min(1, a), true);
        }
    }
}
