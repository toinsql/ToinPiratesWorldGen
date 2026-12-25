package com.com.toin.tpirateswg.tpirateswg;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Mostruario das poses, so na branch telas-gravador. poses.txt: "nome | onde | cena | x y z rumo corpo bracos pulo atraso funcao ; ..." e, na cena perto, camera propria. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbPoseShow {
    private record Item(String name, String use, String scene, List<FbCast.Spot> spots, List<Integer> roles) {}
    private static List<Item> items = List.of(); private static final List<AbstractClientPlayer> DOLLS = new ArrayList<>();
    static int t = -1, each = 60; private static final int LEAD = 60;
    private FbPoseShow() {}
    static boolean on() { return t >= 0; }

    static void start(String v) {
        try {
            var l = new ArrayList<Item>();
            for (var line : Files.readAllLines(Minecraft.getInstance().gameDirectory.toPath().resolve("poses.txt"))) {
                var p = line.split("\\|"); if (p.length < 4 || line.startsWith("#")) continue; var spots = new ArrayList<FbCast.Spot>(); var roles = new ArrayList<Integer>();
                for (var one : p[3].split(";")) { var q = one.trim().split("\\s+"); spots.add(new FbCast.Spot(f(q[0]), f(q[1]), f(q[2]), f(q[3]), q[4], q[5], f(q[6]), f(q[7]))); roles.add(Integer.parseInt(q[8])); }
                l.add(new Item(p[0].trim(), p[1].trim(), p[2].trim(), spots, roles));
            }
            items = l; if (!v.isBlank()) each = Integer.parseInt(v.trim());
            DOLLS.clear(); for (int i = 0; i < 20; i++) DOLLS.add(FbKingsClient.extra(i));
            if (!FbStage.up()) FbRemoteQa.log("poses " + l.size() + " navio " + FbStage.raise()); t = 0;
        } catch (java.io.IOException | RuntimeException e) { FbRemoteQa.log("poses " + e); }
    }
    static void stop() { t = -1; FbStage.close(); }
    private static float f(String s) { return Float.parseFloat(s); }
    static int length() { return LEAD + items.size() * each; }
    private static Item now(float at) { return items.get(Math.clamp((int) ((at - LEAD) / each), 0, items.size() - 1)); }
    private static float[] lens(float at) {
        var i = now(at); if (!i.scene.equals("perto")) return FbStage.path(i.scene, Math.max(0, (at - LEAD) % each) / 20, true);
        var c = new float[15]; c[0] = 6.5f; c[1] = 8.6f; c[2] = 27.75f + .25f * Math.max(0, (at - LEAD) % each) / each; c[4] = -.122f; c[5] = .9925f; c[9] = 50; return c;
    }
    static SmpTalkClient.Shot shot(float partial) { if (!on() || !FbStage.up()) return null; var c = lens(t + partial); return c == null ? null : FbStage.shot(c); }
    @SubscribeEvent static void tick(ClientTickEvent.Post e) { if (on() && !Minecraft.getInstance().isPaused()) { FbStage.tick(); t++; if (t > length() + 40) stop(); } }
    @SubscribeEvent static void pre(RenderFrameEvent.Pre e) {
        if (!on() || !FbStage.up()) return; float at = t + e.getPartialTick().getGameTimeDeltaPartialTick(true); var i = now(at);
        var l = new ArrayList<FbCast.Actor>(); var used = new java.util.HashSet<Integer>();
        for (int k = 0; k < i.spots.size(); k++) { int d = i.roles.get(k); while (used.contains(d)) d += 10; used.add(d); l.add(new FbCast.Actor(DOLLS.get(d % 20), i.spots.get(k), i.spots.get(k).arms())); }
        String s = i.scene.equals("perto") ? "reis" : i.scene; FbStage.light(s); FbStage.people(l, DOLLS, s, at);
    }
    @SubscribeEvent(priority = EventPriority.LOW) static void fov(ViewportEvent.ComputeFov e) { if (on() && FbStage.up()) { var c = lens(t + (float) e.getPartialTick()); if (c != null) e.setFOV(c[9]); } }
    @SubscribeEvent static void quiet(RenderGuiLayerEvent.Pre e) { if (on()) e.setCanceled(true); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void text(RenderGuiEvent.Post e) {
        if (!on() || t < LEAD) return; var g = e.getGuiGraphics(); int w = g.guiWidth(), h = g.guiHeight(); var i = now(t); int n = items.indexOf(i) + 1;
        g.fillGradient(0, (int) (h * .8f), w, h, 0, 0xD0060A12);
        FbStage.glow(g, w, h, 1); FbDraw.center(g, n + ". " + i.name, FbDraw.PIRATE, w / 2f, h * .87f, 1.8f, 0xFFF4DC, 1, true);
        FbDraw.center(g, i.use, FbDraw.SLANT, w / 2f, h * .87f + 21, 1.2f, 0xFFD76A, 1, true);
    }
}
