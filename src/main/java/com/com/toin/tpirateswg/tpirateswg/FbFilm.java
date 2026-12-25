package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** As cenas da batalha final: a entrada do grupo, a queda de cada fase e a passagem entre os palcos. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbFilm {
    private record Face(UUID id, String name, String role, Vec3 at) {}
    private static String id = "";
    private static int t = -1, length;
    private static Vec3 stage = Vec3.ZERO;
    private static List<Face> cast = List.of();
    private static CameraType before = CameraType.FIRST_PERSON;
    private static float turn;
    private static int held, named;
    /** Clarao que cobre a troca de lugar. */
    private static int veil = -1;
    private static float shade;

    private FbFilm() {}

    static boolean on() { return t >= 0 || veil >= 0; }
    static String now() { return t >= 0 ? id : ""; }
    static int time() { return t; }
    static Vec3 stage() { return stage; }

    static void init() {
        FbNet.onClient("cena", m -> {
            id = m.getString("id"); stage = new Vec3(m.getInt("x") + .5, m.getInt("y"), m.getInt("z") + .5);
            var l = new ArrayList<Face>();
            for (var x : m.getList("q", 10)) { var c = (net.minecraft.nbt.CompoundTag) x; l.add(new Face(c.getUUID("id"), c.getString("n"), c.getString("f"), new Vec3(c.getDouble("x"), c.getDouble("y"), c.getDouble("z")))); }
            cast = l;
            length = switch (id) { case "despertar" -> FbDivinity.INTRO + 238; case "queda" -> 96; case "rasgo" -> 132; case "fenda" -> 172; case "subida" -> 134; case "noite" -> 196; case "fim" -> 240; default -> 60; };
            // Com o Zenith, quem dita o tempo e o gesto dela.
            int own = m.getInt("d"); named = own > 0 ? m.getInt("n") : 0; if (own > 0) length = own;
            if (FbZenith.ON) FbDelugeClient.begin();
            turn = id.equals("despertar") ? FbDivine.clearest(stage) : 0;
            var mc = Minecraft.getInstance();
            if (t < 0) { before = mc.options.getCameraType(); if (before == CameraType.THIRD_PERSON_FRONT) before = CameraType.FIRST_PERSON; }
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.setScreen(null);
            t = 0; held = 0;
        });
        FbNet.onClient("div_escuro", m -> veil = 0);
        FbNet.onClient("div_corta", m -> stop());
    }

    static void stop() { if (t >= 0) Minecraft.getInstance().options.setCameraType(before); t = -1; }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { stop(); veil = -1; shade = 0; }
    @SubscribeEvent static void still(MovementInputUpdateEvent e) { if (t < 0) return; var i = e.getInput(); i.forwardImpulse = i.leftImpulse = 0; i.up = i.down = i.left = i.right = i.jumping = i.shiftKeyDown = false; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        // O servidor pode andar mais devagar que a tela: a cena espera por ele antes de devolver o controle.
        if (t == length - 17 && held++ < 300) for (var x : mc.level.entitiesForRendering()) if (x instanceof FbDivinity d && d.scene()) { t--; break; }
        if (FbZenith.ON && t == length - 17 && held < 300 && FbDelugeClient.scene()) t--;
        if (t >= 0 && ++t > length) stop();
        if (veil >= 0) { veil++; if (veil > 14 && !(mc.screen instanceof ReceivingLevelScreen) || veil > 240) veil = -1; }
        shade = Mth.approach(shade, veil >= 0 ? 1 : 0, veil >= 0 ? .25f : .04f);
        if (t == 0) return;
        if (id.equals("despertar") && t == 6) FbDraw.sound(SoundEvents.BELL_RESONATE, .5f, .8f);
        if (id.equals("despertar") && t > 40 && t < FbDivinity.INTRO - 10 && !cast.isEmpty() && (t - 40) % each() == 0) FbDraw.sound(SoundEvents.PLAYER_ATTACK_SWEEP, .5f, .7f);
        int title = title();
        if (title > 0 && t == title) { FbDraw.sound(SoundEvents.WARDEN_SONIC_BOOM, .5f, .5f); FbDraw.sound(SoundEvents.BELL_RESONATE, .4f, .8f); }
    }

    private static int title() { return named != 0 ? named : switch (id) { case "despertar" -> FbDivinity.INTRO + 176; case "queda" -> 58; case "fenda" -> 128; case "noite" -> 126; default -> -1; }; }
    private static int each() { return Math.max(16, (FbDivinity.INTRO - 44) / Math.max(1, Math.min(6, cast.size()))); }

    // ---- Camera --------------------------------------------------------------------------------------------------------------

    private static Vec3 where(Face f, float partial) { var p = Minecraft.getInstance().level.getPlayerByUUID(f.id); return p == null ? f.at : p.getPosition(partial); }

    static SmpTalkClient.Shot aim(Vec3 at, Vec3 to, float shake, float time) {
        var d = to.subtract(at);
        return new SmpTalkClient.Shot(at, (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90 + shake * Mth.sin(time * 2.3f), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())) + shake * Mth.sin(time * 3.1f));
    }

    static SmpTalkClient.Shot shot(float partial) {
        if (t < 0) return null;
        var mc = Minecraft.getInstance();
        float now = t + partial, k = FbDraw.ease(now / length);
        FbDivinity boss = null; EnderDragon dragon = null;
        for (var e : mc.level.entitiesForRendering()) { if (e instanceof FbDivinity d) boss = d; if (e instanceof EnderDragon d && d.distanceToSqr(stage) < 200 * 200) dragon = d; }
        if (FbZenith.ON && !id.equals("despertar")) { var own = FbDelugeClient.shot(id, stage, now, length, partial); if (own != null) return own; }
        var her = boss == null ? stage.add(0, 3, 0) : boss.getPosition(partial);
        switch (id) {
            case "despertar" -> {
                if (now < FbDivinity.INTRO && !cast.isEmpty()) return entrance(now, partial);
                return FbDivine.rise(stage, turn, Math.max(0, now - FbDivinity.INTRO));
            }
            case "queda" -> { float a = .4f + 1.5f * k; return aim(her.add(Math.cos(a) * Mth.lerp(k, 24, 15), Mth.lerp(k, 1, 9), Math.sin(a) * Mth.lerp(k, 24, 15)), her.add(0, 9, 0), now > 20 && now < 80 ? .5f : 0, now); }
            case "rasgo" -> { float a = 1.9f - .5f * k; return aim(stage.add(Math.cos(a) * 31, Mth.lerp(k, 2.5f, 5), Math.sin(a) * 31), her.add(0, Mth.lerp(FbDraw.ease((now - 40) / 50), 7, 24), 0), now > 58 ? .7f : .1f, now); }
            case "fenda" -> {
                if (now < 34 || now < 76 && dragon == null) { float j = FbDraw.ease(now / 60); return aim(stage.add(Mth.lerp(j, -54, -36), Mth.lerp(j, 26, 12), Mth.lerp(j, 60, 44)), stage.add(0, 9, 0), .1f, now); }
                if (now < 76) { var d = dragon.getPosition(partial); float j = (now - 34) / 42; double a = 2.2 + j * .9; return aim(d.add(Math.cos(a) * 15, Mth.lerp(j, -2, 5), Math.sin(a) * 15), d.add(0, 2.4, 0), .35f, now); }
                float j = FbDraw.ease((now - 76) / 96), a = 1.2f + .6f * j; return aim(stage.add(Math.cos(a) * Mth.lerp(j, 27, 20), Mth.lerp(j, 6, 2.2f), Math.sin(a) * Mth.lerp(j, 27, 20)), her.add(0, 8, 0), now > 132 && now < 150 ? 1.2f : 0, now);
            }
            case "subida" -> {
                if (now < 44) { float a = .5f + .3f * k; return aim(her.add(Math.cos(a) * 19, -7, Math.sin(a) * 19), her.add(0, 9, 0), .3f, now); }
                float j = FbDraw.ease((now - 44) / 82); var me = mc.player.getPosition(partial).add(0, 1, 0); double a = 2.3 - j * 1.1; return aim(me.add(Math.cos(a) * Mth.lerp(j, 9, 5.5f), Mth.lerp(j, 2.5f, -4), Math.sin(a) * Mth.lerp(j, 9, 5.5f)), me.add(0, Mth.lerp(j, .3f, 1.6f), 0), .3f, now);
            }
            case "noite" -> {
                if (now < 64) { float j = FbDraw.ease(now / 64); return aim(stage.add(Mth.lerp(j, 40, 18), Mth.lerp(j, 26, 9), Mth.lerp(j, 48, 32)), stage.add(0, Mth.lerp(j, -14, 0), 0), 0, now); }
                float j = FbDraw.ease((now - 64) / 90); return aim(stage.add(0, Mth.lerp(j, 6, 2.2f), Mth.lerp(j, 25, 19)), new Vec3(stage.x, Mth.lerp(j, stage.y + 1, stage.y + 24), stage.z - 40), now > 124 && now < 160 ? 1 : 0, now);
            }
            case "fim" -> { float a = 1.57f + 1.3f * k, r = Mth.lerp(k, 11, 25); return aim(her.add(Math.cos(a) * r, Mth.lerp(k, 1.5f, 5), Math.sin(a) * r), her.add(0, 2, 0), .1f + .9f * k, now); }
            default -> { return null; }
        }
    }

    /** O grupo entra: um plano de todos e depois um de cada pessoa. */
    private static SmpTalkClient.Shot entrance(float now, float partial) {
        var mid = Vec3.ZERO;
        for (var f : cast) mid = mid.add(where(f, partial));
        mid = mid.scale(1d / cast.size());
        if (now < 42) {
            var in = stage.subtract(mid).multiply(1, 0, 1); in = in.lengthSqr() < 1 ? new Vec3(0, 0, 1) : in.normalize();
            float j = FbDraw.ease(now / 42), wide = 6 + cast.size() * .9f;
            var side = new Vec3(-in.z, 0, in.x);
            return aim(mid.add(in.scale(wide)).add(side.scale(Mth.lerp(j, -3.4f, .8f))).add(0, Mth.lerp(j, .5f, 1.5f), 0), mid.add(0, 1.3, 0), 0, now);
        }
        int n = Math.min(6, cast.size()), i = Math.min(n - 1, (int) ((now - 42) / each()));
        float j = Math.min(1, (now - 42 - i * each()) / each());
        var p = where(cast.get(i), partial);
        var in = stage.subtract(p).multiply(1, 0, 1); in = in.lengthSqr() < 1 ? new Vec3(0, 0, 1) : in.normalize();
        var way = in.yRot((i % 2 == 0 ? 1 : -1) * Mth.lerp(j, .75f, .45f));
        return aim(p.add(way.scale(Mth.lerp(j, 3.4f, 2.7f))).add(0, .75, 0), p.add(0, 1.35, 0).add(new Vec3(-way.z, 0, way.x).scale(i % 2 == 0 ? .7 : -.7)), 0, now);
    }

    // ---- Tela ---------------------------------------------------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH) static void clean(RenderGuiLayerEvent.Pre e) { if (t >= 0) e.setCanceled(true); }

    private static void cover(GuiGraphics g) { if (shade > .01f) { g.pose().pushPose(); g.pose().translate(0, 0, 900); g.fill(0, 0, g.guiWidth(), g.guiHeight(), SmpQuestHud.alpha(0xF4F0FF, shade)); g.pose().popPose(); } }
    /** Sem tela de carregamento entre os palcos: so o clarao. */
    @SubscribeEvent static void loading(ScreenEvent.Render.Pre e) { if (veil >= 0 && e.getScreen() instanceof ReceivingLevelScreen) { e.setCanceled(true); e.getGuiGraphics().fill(0, 0, e.getScreen().width, e.getScreen().height, 0xFFF4F0FF); } }

    @SubscribeEvent(priority = EventPriority.LOW) static void draw(RenderGuiEvent.Post e) {
        var g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        if (t >= 0) {
            float now = t + e.getPartialTick().getGameTimeDeltaPartialTick(true);
            int b = (int) (h * .11f * FbDraw.ease(now / 14) * (1 - FbDraw.ease((now - length + 16) / 16)));
            g.fill(0, 0, w, b, 0xFF000000); g.fill(0, h - b, w, h, 0xFF000000);
            FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .55f);
            if (now < 14 && shade <= .01f) g.fill(0, 0, w, h, SmpQuestHud.alpha(0, 1 - now / 14));
            if (id.equals("despertar") && now >= 42 && now < FbDivinity.INTRO && !cast.isEmpty()) face(g, w, h, now);
            if (id.equals("despertar") && now > FbDivinity.INTRO - 7 && now < FbDivinity.INTRO + 8) g.fill(0, 0, w, h, SmpQuestHud.alpha(0, 1 - Math.abs(now - FbDivinity.INTRO) / 8));
            switch (id) {
                case "despertar" -> name(g, w, h, now, "A Divindade", FbZenith.ON ? "Ismaré, Mãe do Dilúvio" : "Aquela que afundou o mundo");
                case "queda" -> name(g, w, h, now, "O Dilúvio", "Segunda fase");
                case "fenda" -> name(g, w, h, now, "O Fim", "Terceira fase");
                case "noite" -> name(g, w, h, now, "O Silêncio", "Última fase");
                default -> {}
            }
        }
        cover(g);
    }

    private static void name(GuiGraphics g, int w, int h, float now, String big, String small) {
        float a = now - title(), in = FbDraw.ease(a / 12), out = 1 - FbDraw.ease((now - length + 14) / 12);
        if (a < 0) return;
        FbDraw.center(g, big, FbDraw.PIRATE, w / 2f, h * .6f, 3.2f + 1.2f * (1 - in), 0xEAF6FF, in * out, true);
        FbDraw.center(g, small, FbDraw.SLANT, w / 2f, h * .6f + 37, 1.1f, 0x9ADCE8, FbDraw.ease((a - 8) / 14) * out, true);
    }

    private static void face(GuiGraphics g, int w, int h, float now) {
        int n = Math.min(6, cast.size()), i = Math.min(n - 1, (int) ((now - 42) / each()));
        var f = cast.get(i);
        float j = now - 42 - i * each(), a = FbDraw.ease(j / 6) * (1 - FbDraw.ease((j - each() + 5) / 5)), slide = (1 - FbDraw.ease(j / 10)) * 40;
        boolean left = i % 2 == 0;
        float x = left ? w * .08f - slide : w * .92f + slide - Math.max(FbDraw.width(f.name, FbDraw.PIRATE) * 2.4f, FbDraw.width(f.role, FbDraw.SLANT) * 1.2f);
        FbDraw.text(g, f.name, FbDraw.PIRATE, x, h * .66f, 2.4f, 0xFFF4DC, a, true);
        if (!f.role.isEmpty()) FbDraw.text(g, f.role, FbDraw.SLANT, x + 2, h * .66f + 28, 1.2f, 0xFFCF8A, a, true);
    }
}
