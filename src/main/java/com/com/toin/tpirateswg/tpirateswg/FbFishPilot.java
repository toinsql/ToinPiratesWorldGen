package com.com.toin.tpirateswg.tpirateswg;

import java.lang.reflect.Method;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** So pras gravacoes: joga os minigames da pescaria do Reel and Ripple, com o tempo de reacao de uma pessoa. */
@EventBusSubscriber(modid = "tpirateswg", value = Dist.CLIENT)
public final class FbFishPilot {
    public static boolean on; static int rest; static String said = "";
    private static Class<?> state, hand;

    static Object get(Object o, String m) throws Exception { Method q = o.getClass().getMethod(m); q.setAccessible(true); return q.invoke(o); }
    static float num(Object o, String m) throws Exception { return ((Number) get(o, m)).floatValue(); }
    static boolean arc(float a, float s, float w) { float d = ((a - s) % 360 + 360) % 360; return d > w * .2f && d < w * .8f; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (!on) return;
        try {
            if (state == null) { state = Class.forName("br.com.toin.reelandripple.client.ClientFishingState"); hand = Class.forName("br.com.toin.reelandripple.client.input.FishingInputHandler"); }
            Object me = state.getField("INSTANCE").get(null);
            if (!(boolean) get(me, "isActive")) { tell("sem peixe"); float_(); return; }
            Object g = get(me, "engine"); if (g == null) return;
            String phase = get(g, "phase").toString();
            if (!phase.equals("CHALLENGE")) { tell(phase + " " + num(g, "progress")); return; }
            Object w = get(g, "currentWave"); if (w == null) return;
            String kind = get(w, "type").toString(); float half = Math.max(.02f, num(w, "targetWidth") * .32f);
            tell(kind);
            if (rest > 0) { rest--; return; }
            boolean hit = switch (kind) {
                case "RAPID_CLICK" -> true;
                case "LINEAR_SWEEP" -> Math.abs(num(g, "linearPos") - num(g, "linearZoneCenter")) < half;
                case "RADIAL_LOOP" -> arc(num(g, "radialAngleDeg"), num(g, "radialTargetStartDeg"), num(g, "radialTargetSpanDeg"));
                case "TRI_SECTOR" -> { int s = (int) get(g, "triActiveSector"); yield !((boolean[]) get(g, "triCleared"))[s] && arc(num(g, "radialAngleDeg"), ((float[]) get(g, "triStartDeg"))[s], ((float[]) get(g, "triSpanDeg"))[s]); }
                case "PULSE_RING" -> Math.abs(num(g, "pulseRadius") - .72f) < half;
                case "PENDULUM_ARC" -> Math.abs(num(g, "pendulumPos") - num(g, "pendulumTargetCenter")) < half;
                case "ABYSSAL_SPIRAL" -> { var gates = (float[]) g.getClass().getField("SPIRAL_GATES").get(null); var open = (boolean[]) get(g, "spiralGateOpen"); float p = num(g, "spiralPos"); boolean y = false; for (int i = 0; i < gates.length; i++) if (!open[i] && Math.abs(p - gates[i]) < .035f) y = true; yield y; }
                case "RISING_BUBBLES" -> { var y = (float[]) get(g, "bubbleY"); var gone = (boolean[]) get(g, "bubblePopped"); boolean n = false; for (int i = 0; i < y.length; i++) if (!gone[i] && Math.abs(y[i] - .22f) < half * .7f) n = true; yield n; }
                default -> false;
            };
            if (hit) { hand.getMethod("triggerFishingAction").invoke(null); rest = kind.equals("RAPID_CLICK") ? 2 : 6; }
        } catch (Throwable x) { FbRemoteQa.log("FALHA pesca " + x + " " + x.getCause()); on = false; }
    }

    private static java.lang.reflect.Field bite; private static int dry;
    /** Joga a linha de novo quando ela volta e fisga na hora da puxada. */
    private static void float_() throws Exception {
        var mc = net.minecraft.client.Minecraft.getInstance(); if (mc.player == null) return; var hook = mc.player.fishing;
        if (rest > 0) { rest--; return; }
        if (hook == null) { if (++dry > 60 && mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.FishingRodItem) { dry = 0; rest = 20; net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey()); } return; }
        dry = 0; if (bite == null) { bite = net.minecraft.world.entity.projectile.FishingHook.class.getDeclaredField("biting"); bite.setAccessible(true); }
        if (bite.getBoolean(hook)) { rest = 30; FbRemoteQa.log("pesca fisgou"); net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey()); }
    }

    private static void tell(String s) { String k = s.split(" ")[0]; if (!k.equals(said)) { said = k; FbRemoteQa.log("pesca " + s); } }
    static void start(net.minecraft.server.level.ServerPlayer p, String kind, String quality, String item) throws Exception {
        var c = Class.forName("br.com.toin.reelandripple.fishing.ServerFishingManager"); var fish = new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(item)));
        for (var m : c.getMethods()) if (m.getName().equals("startDebugSession") && m.getParameterCount() == 5) { var t = m.getParameterTypes(); m.invoke(c.getField("INSTANCE").get(null), p, t[1].getField(kind).get(null), fish, 1.4, t[4].getField(quality).get(null)); }
    }
    private FbFishPilot() {}
}
