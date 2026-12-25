package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** A barra da Divindade: moldura propria, rastro do dano, quatro fases e o acontecimento da vez com relogio. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbDivineHud {
    private static final String[] NAME = {"", "A Divindade", "O Dilúvio", "O Fim", "O Silêncio"};
    private static final int[][] TINT = {{0, 0}, {0x2F8FD8, 0x9FE8FF}, {0x1E5FD0, 0x6FF0E0}, {0x7A2AD0, 0xE8A0FF}, {0xD8902A, 0xFFF0B8}};
    private static float show, trail = 1, life = 1, bump;
    private static int stage = 1, left, total;
    private static String event = "";
    private static float eventK;
    private static boolean shield, weak;

    private FbDivineHud() {}

    static void init() { FbNet.onClient("div_evento", t -> { String s = t.getString("t"); if (!s.isEmpty()) event = s; int n = t.getInt("n"); if (s.isEmpty()) left = -1; else { left = n; if (n > total || total == 0 || left <= 0) total = n; } live = !s.isEmpty(); if (!live) total = 0; }); }
    private static boolean live;
    static boolean on() { return show > .05f; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) { show = 0; live = false; return; }
        if (mc.isPaused()) return;
        FbDivinity boss = null;
        for (var x : mc.level.entitiesForRendering()) if (x instanceof FbDivinity d && !d.stageOnly()) boss = d;
        boolean want = boss != null && boss.phase() != FbDivinity.Act.FIM && !FbFilm.on() && !FbKingsClient.on();
        show = Mth.approach(show, want ? 1 : 0, .06f);
        eventK = Mth.approach(eventK, live && want ? 1 : 0, .1f);
        if (left > 0) left--;
        bump *= .8f;
        if (boss == null) { live = false; return; }
        float k = boss.getHealth() / boss.getMaxHealth();
        if (boss.stage() != stage) { stage = boss.stage(); trail = 1; }
        if (k < life - .0005f) bump = Math.min(1, bump + .35f + (life - k) * 8);
        life = k;
        trail = k > trail ? k : trail - Math.max(.0008f, (trail - k) * .07f);
        if (trail < k) trail = k;
        shield = boss.shielded() || boss.phase() == FbDivinity.Act.ASAS;
        weak = boss.doing() == FbDivinity.Move.TONTA || boss.form() == 3 || boss.phase() == FbDivinity.Act.CAIDA;
    }

    /** As barras de outros chefes esperam: esta ocupa o alto da tela. */
    @SubscribeEvent static void others(CustomizeGuiOverlayEvent.BossEventProgress e) { if (on()) e.setCanceled(true); }

    @SubscribeEvent static void draw(RenderGuiEvent.Post e) {
        if (show <= .02f || Minecraft.getInstance().options.hideGui) return;
        var g = e.getGuiGraphics();
        float t = FbClient.clock() + e.getPartialTick().getGameTimeDeltaPartialTick(true), a = FbDraw.ease(show);
        // Medidas da arte: 512x72, janela da barra de 46 a 466 por 30 a 52.
        float w = Math.min(330, g.guiWidth() * .62f), s = w / 512, x = g.guiWidth() / 2f - w / 2 + bump * 2.2f * Mth.sin(t * 5), y = 4 - 40 * (1 - a) + bump * 1.4f * Mth.cos(t * 6);
        float x0 = x + 47 * s, x1 = x + 465 * s, y0 = y + 31 * s, y1 = y + 51.5f * s, full = x1 - x0;
        int low = TINT[stage][0], high = TINT[stage][1];
        if (stage == 2 && life < .36f || stage == 4 && life < .35f) { low = 0xB01818; high = 0xFF8A5A; }
        FbDraw.rect(g, x0, y0, x1, y1, SmpQuestHud.alpha(0x080A14, .88f * a));
        FbDraw.rect(g, x0, y0, x0 + full * trail, y1, SmpQuestHud.alpha(0xFFF2D0, .9f * a));
        float xe = x0 + full * life, half = (y0 + y1) / 2;
        FbDraw.rect(g, x0, y0, xe, half, SmpQuestHud.alpha(FbFx.mix(high, 0xFFFFFF, bump * .5f), a));
        FbDraw.rect(g, x0, half, xe, y1, SmpQuestHud.alpha(FbFx.mix(low, 0xFFFFFF, bump * .4f), a));
        for (int i = 0; i < 9; i++) { float u = (i / 9f + t * .004f) % 1; if (u < life) FbDraw.rect(g, x0 + full * u, y0, Math.min(xe, x0 + full * u + 5 * s), y1, SmpQuestHud.alpha(0xFFFFFF, .16f * a)); }
        for (int i = 1; i < 10; i++) FbDraw.rect(g, x0 + full * i / 10 - .3f, y0, x0 + full * i / 10 + .3f, y1, SmpQuestHud.alpha(0, .35f * a));
        if (shield) for (int i = 0; i < 14; i++) { float u = i / 14f; FbDraw.rect(g, x0 + full * u, y0, x0 + full * (u + 1 / 28f), y1, SmpQuestHud.alpha(0xCFF4FF, (.35f + .2f * Mth.sin(t * .2f + i)) * a)); }
        FbDraw.image(g, "barra_divina", x, y, w, 72 * s, 0xFFFFFF, a);
        for (int i = 1; i <= 4; i++) { float px = g.guiWidth() / 2f + (i - 2.5f) * 13 * s * 2, py = y + 62 * s; FbDraw.glow(g, px, py, 5.5f * s * 2, i < stage ? 0x404858 : TINT[i][1], (i == stage ? .9f + .1f * Mth.sin(t * .2f) : .35f) * a); FbDraw.disc(g, px, py, 2.4f * s * 1.6f, SmpQuestHud.alpha(i < stage ? 0x303844 : TINT[i][1], (i > stage ? .5f : 1) * a)); }
        FbDraw.center(g, NAME[stage], FbDraw.PIRATE, g.guiWidth() / 2f, y + 62 * s + 6, 1.15f, weak ? 0xFFE08A : 0xEAF6FF, a, true);
        if (eventK <= .02f) return;
        float ey = y + 62 * s + 23, ew = Math.max(96, FbDraw.width(event, FbDraw.BOOK) * 1f + 18), k = a * FbDraw.ease(eventK), cx = g.guiWidth() / 2f;
        FbDraw.rect(g, cx - ew / 2, ey, cx + ew / 2, ey + (total > 0 ? 17 : 13), SmpQuestHud.alpha(0x0A0E1C, .72f * k));
        FbDraw.center(g, event, FbDraw.BOOK, cx, ey + 3, 1, 0xFFE9B0, k, true);
        if (total > 0) { float u = Mth.clamp(left / (float) total, 0, 1); FbDraw.rect(g, cx - ew / 2 + 5, ey + 13, cx - ew / 2 + 5 + (ew - 10) * u, ey + 14.6f, SmpQuestHud.alpha(FbFx.mix(0xFF4A32, 0x8FE8FF, u), k)); }
    }
}
