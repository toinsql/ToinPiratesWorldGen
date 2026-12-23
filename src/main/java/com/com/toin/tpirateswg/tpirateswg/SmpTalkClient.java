package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

/** A cena da conversa: a camera chega perto da pessoa por cima do ombro, as tarjas fecham e o resto da tela some. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpTalkClient {
    private static final float IN = 22, OUT = 16;
    private static LivingEntity npc;
    private static boolean open;
    private static float k, before;
    private static Vec3 eye = Vec3.ZERO, spot = Vec3.ZERO;
    private static float yaw, pitch, swayX, swayY;
    static SmpTalk.Say last;

    public record Shot(Vec3 pos, float yaw, float pitch) {}

    private SmpTalkClient() {}

    public static boolean active() { return open || k > .02f; }
    static LivingEntity npc() { return npc; }
    static float blend(float partial) { float t = Mth.lerp(partial, before, k); return t < .5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2; }

    /** Quanto esta pessoa esta falando agora, para os gestos. */
    static float talking(LivingEntity e) { return open && e == npc && Minecraft.getInstance().screen instanceof SmpTalkScreen s ? s.speaking() : 0; }

    static void say(SmpTalk.Say s) {
        var mc = Minecraft.getInstance();
        if (s.npc() < 0) { close(false); return; }
        if (mc.level == null || !(mc.level.getEntity(s.npc()) instanceof LivingEntity who)) { send("fim"); return; }
        if (npc != who || !open) { npc = who; open = true; frame(); }
        last = s;
        if (mc.screen instanceof SmpTalkScreen screen) screen.say(s);
        else if (!(mc.screen instanceof SmpTradeScreen)) mc.setScreen(new SmpTalkScreen(s));
    }

    static void send(String id) { if (Minecraft.getInstance().getConnection() != null) PacketDistributor.sendToServer(new SmpTalk.Pick(id)); }

    static void close(boolean tell) {
        if (tell && open) send("fim");
        open = false;
        var mc = Minecraft.getInstance();
        if (mc.screen instanceof SmpTalkScreen || mc.screen instanceof SmpTradeScreen) mc.setScreen(null);
    }

    /** Escolhe o lado livre: a pessoa fica a esquerda do quadro e a conversa a direita. */
    private static void frame() {
        var mc = Minecraft.getInstance();
        eye = npc.getEyePosition();
        var to = mc.player.getEyePosition().subtract(eye).multiply(1, 0, 1);
        if (to.lengthSqr() < .01) to = Vec3.directionFromRotation(0, npc.yHeadRot);
        to = to.normalize();
        double scale = npc.isBaby() ? .8 : 1;
        // Em lugar apertado a camera gira em volta da pessoa ate achar espaco, comecando pelo lado do jogador.
        Vec3 right = null, goal = null;
        double best = -1;
        for (int turn : new int[] {0, 25, -25, 50, -50, 80, -80, 115, -115, 150, -150, 180}) {
            var way = to.yRot((float) Math.toRadians(turn));
            var side = new Vec3(way.z, 0, -way.x);
            var at = eye.add(way.scale(2.5 * scale)).add(side.scale(.42)).add(0, .06, 0);
            var hit = mc.level.clip(new ClipContext(eye, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, npc));
            if (hit.getType() != HitResult.Type.MISS) at = eye.lerp(hit.getLocation(), Math.max(.35, 1 - .25 / Math.max(.3, hit.getLocation().distanceTo(eye))));
            double room = at.distanceTo(eye);
            if (room > best + .15) { best = room; goal = at; right = side; }
            if (hit.getType() == HitResult.Type.MISS) break;
        }
        spot = goal;
        var look = eye.add(right.scale(.82 * scale)).add(0, -.2, 0).subtract(goal);
        yaw = (float) Math.toDegrees(Math.atan2(look.z, look.x)) - 90;
        pitch = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
    }

    public static Shot shot(Vec3 pos, float fromYaw, float fromPitch, float partial) {
        float b = blend(partial);
        if (b < .001f || npc == null) return null;
        double time = (npc.tickCount + partial) * .03;
        // Respiro leve de camera na mao, e o cursor puxa um pouco o olhar.
        return new Shot(pos.lerp(spot.add(0, .012 * Math.sin(time * 1.7), 0), b), Mth.rotLerp(b, fromYaw, yaw + swayX * 2.2f + .25f * (float) Math.sin(time)), Mth.lerp(b, fromPitch, pitch + swayY * 1.4f));
    }

    static void sway(float x, float y) { swayX += (x - swayX) * .06f; swayY += (y - swayY) * .06f; }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        before = k;
        k = Math.clamp(k + (open ? 1 / IN : -1 / OUT), 0, 1);
        if (mc.level == null) { open = false; k = 0; npc = null; return; }
        if (!open) { if (k == 0) npc = null; return; }
        if (npc == null || npc.isRemoved() || !npc.isAlive()) { close(true); return; }
        // Alguma outra tela tomou o lugar (peixaria, por exemplo): a cena termina.
        if (mc.screen == null && k > .3f) close(true);
        npc.yBodyRot = Mth.rotLerp(.25f, npc.yBodyRot, yaw + 180 - 14);
        npc.yHeadRot = Mth.rotLerp(.35f, npc.yHeadRot, yaw + 180);
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) { open = false; k = before = 0; npc = null; }

    @SubscribeEvent static void trade(ScreenEvent.Opening event) {
        if (open && event.getNewScreen() instanceof MerchantScreen s && !(event.getNewScreen() instanceof SmpTradeScreen)) {
            var mc = Minecraft.getInstance();
            event.setNewScreen(new SmpTradeScreen(s.getMenu(), mc.player.getInventory(), s.getTitle()));
        }
    }

    @SubscribeEvent static void zoom(ViewportEvent.ComputeFov event) {
        float b = blend((float) event.getPartialTick());
        if (b > .001f) event.setFOV(Mth.lerp(b, event.getFOV(), Math.min(event.getFOV(), 58)));
    }

    @SubscribeEvent static void hand(RenderHandEvent event) { if (active()) event.setCanceled(true); }

    private static final Set<ResourceLocation> STAY = Set.of(VanillaGuiLayers.SUBTITLE_OVERLAY, VanillaGuiLayers.DEBUG_OVERLAY, VanillaGuiLayers.SAVING_INDICATOR, VanillaGuiLayers.TAB_LIST);

    @SubscribeEvent static void clean(RenderGuiLayerEvent.Pre event) { if (active() && !STAY.contains(event.getName())) event.setCanceled(true); }

    @SubscribeEvent static void bars(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (active() && !(mc.screen instanceof SmpTalkScreen) && !(mc.screen instanceof SmpTradeScreen)) letterbox(event.getGuiGraphics(), event.getPartialTick().getGameTimeDeltaPartialTick(true));
    }

    static void letterbox(GuiGraphics g, float partial) {
        int h = Math.round(g.guiHeight() * .085f * blend(partial));
        g.fill(0, 0, g.guiWidth(), h, 0xFF000000);
        g.fill(0, g.guiHeight() - h, g.guiWidth(), g.guiHeight(), 0xFF000000);
    }

    static ResourceLocation art(String name) { return ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/gui/npc/" + name + ".png"); }

    /** Moldura que estica o miolo e preserva os cantos. */
    static void nine(GuiGraphics g, String name, int x, int y, int w, int h, int tw, int th, int l, int t, int r, int b, float a) {
        var tex = art(name);
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, a);
        int[] sx = {0, l, tw - r, tw}, sy = {0, t, th - b, th}, dx = {x, x + l, x + w - r, x + w}, dy = {y, y + t, y + h - b, y + h};
        for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) {
            int dw = dx[i + 1] - dx[i], dh = dy[j + 1] - dy[j];
            if (dw > 0 && dh > 0) g.blit(tex, dx[i], dy[j], dw, dh, sx[i], sy[j], sx[i + 1] - sx[i], sy[j + 1] - sy[j], tw, th);
        }
        g.setColor(1, 1, 1, 1);
    }
}
