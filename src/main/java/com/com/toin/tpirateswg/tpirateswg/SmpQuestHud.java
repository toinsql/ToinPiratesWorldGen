package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.math.Axis;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Missao na tela: faixa no centro ao achar, cartao no canto enquanto dura, festa ao concluir. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpQuestHud {
    private static final int GOLD = 0xF4CA5E, BRASS = 0xDCA84B, CREAM = 0xEBE5D8, MUTED = 0xB4C0CC, INK = 0x0E1218, GREEN = 0x8FD98A;
    private static final int W = 154;
    /** Tempo da faixa em tiques: entra, fica, voa para o canto. */
    private static final float IN = 14, STAY = 74, FLY = 16, WON = 118;

    private record Banner(SmpQuests.Show show, boolean won) {}
    private static final ArrayDeque<Banner> QUEUE = new ArrayDeque<>();
    private static Banner banner;
    private static float top = 8, clock, slide, bar, pulse = 99, hold;
    private static SmpQuests.Show active;
    private static boolean island;
    private static SmpPurpose.State state = SmpPurpose.State.NENHUMA;

    private SmpQuestHud() {}

    /** A ilha ainda esconde uma missao? Os moradores mostram isso com um sinal. */
    static boolean announcing() { return banner != null; }
    static boolean hidden() { return state == SmpPurpose.State.ESCONDIDA; }
    static SmpQuests.Show active() { return active; }

    /** Pedido de morador usa a mesma faixa, mas nao ocupa o cartao da ilha. */
    private static boolean errand(SmpQuests.Show s) { return s.tipo().length() == 1; }

    /** Onde termina o cartao da ilha; os pedidos ficam logo abaixo. */
    static int bottom() { return cardTop() + (active != null && slide > .02f ? Math.round((cardHeight(Minecraft.getInstance().font, active) + 3) * out(slide)) : 0); }

    static void show(SmpQuests.Show s) {
        if (errand(s)) { QUEUE.add(new Banner(s, s.phase() == SmpQuests.Phase.FIM)); return; }
        state = s.state();
        switch (s.phase()) {
            case SAIDA -> island = false;
            case LUGAR -> {
                island = true;
                if (s.state() == SmpPurpose.State.ATIVA) { active = s; bar = ratio(s); hold = 0; }
                else if (banner == null) active = null;
            }
            case INICIO -> { island = true; QUEUE.add(new Banner(s, false)); }
            case AVANCO -> { if (active != null) pulse = 0; active = s; hold = 0; if (banner == null) play(SoundEvents.NOTE_BLOCK_CHIME.value(), .8f + .7f * ratio(s), .35f); }
            case FIM -> { active = s; pulse = 0; QUEUE.add(new Banner(s, true)); state = SmpPurpose.State.FEITA; }
        }
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) { QUEUE.clear(); banner = null; active = null; island = false; slide = 0; state = SmpPurpose.State.NENHUMA; }

    private static float ratio(SmpQuests.Show s) { return Math.clamp(s.value() / (float) Math.max(1, s.total()), 0, 1); }

    private static void play(SoundEvent sound, float pitch, float volume) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume)); }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        pulse++;
        hold++;
        if (banner == null) {
            // A faixa espera a conversa acabar para nao cobrir quem fala.
            if (!QUEUE.isEmpty() && !SmpTalkClient.active() && !FbClient.announcing()) {
                banner = QUEUE.poll();
                clock = 0;
                if (banner.won) { play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, .9f); play(SoundEvents.AMETHYST_BLOCK_CHIME, .7f, 1); }
                else { play(SoundEvents.UI_TOAST_IN, .7f, 1); play(SoundEvents.NOTE_BLOCK_HARP.value(), .75f, .7f); }
            }
        } else if (!SmpTalkClient.active()) {
            clock++;
            if (!banner.won) {
                if (clock == 4) play(SoundEvents.NOTE_BLOCK_HARP.value(), 1f, .7f);
                if (clock == 8) play(SoundEvents.NOTE_BLOCK_HARP.value(), 1.5f, .8f);
                if (clock == IN + STAY) play(SoundEvents.UI_TOAST_OUT, 1.3f, .8f);
                if (clock >= IN + STAY + FLY && errand(banner.show)) banner = null;
                else if (clock >= IN + STAY + FLY) { active = banner.show; bar = ratio(active); hold = 0; pulse = 0; slide = 1; banner = null; }
            } else {
                if (clock == 34 || clock == 42) play(SoundEvents.ITEM_PICKUP, clock == 34 ? .9f : 1.2f, .7f);
                if (clock >= WON) { if (!errand(banner.show)) { active = null; slide = 0; } banner = null; }
            }
        }
        boolean out = island && active != null && !SmpTalkClient.active() && !(banner != null && !errand(banner.show) && (!banner.won || clock > 12));
        slide = Math.clamp(slide + (out ? .08f : -.08f), 0, 1);
        if (active != null) bar += (ratio(active) - bar) * .18f;
    }

    static float out(float t) { t = Math.clamp(t, 0, 1); return 1 - (1 - t) * (1 - t) * (1 - t); }
    private static float both(float t) { t = Math.clamp(t, 0, 1); return t < .5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2; }
    /** Passa um pouco do ponto e volta. */
    static float back(float t) { t = Math.clamp(t, 0, 1) - 1; return 1 + 2.7f * t * t * t + 1.7f * t * t; }
    static int alpha(int rgb, float a) { return Math.clamp((int) (a * 255), 4, 255) << 24 | rgb & 0xFFFFFF; }

    static ItemStack icon(String tipo) {
        return new ItemStack(switch (tipo) {
            case "caca" -> Items.IRON_SWORD; case "elite" -> Items.NETHERITE_SWORD; case "coleta" -> Items.BUNDLE; case "minera" -> Items.IRON_PICKAXE;
            case "cria" -> Items.WHEAT; case "pesca" -> Items.FISHING_ROD; case "mergulho" -> Items.TURTLE_HELMET; case "topo" -> Items.FEATHER;
            case "fundo" -> Items.LANTERN; case "rota" -> Items.COMPASS;
            case "E" -> Items.BUNDLE; case "M" -> Items.IRON_SWORD; case "B" -> Items.CAMPFIRE; case "A" -> Items.SPYGLASS; case "R" -> Items.LEAD; case "V" -> Items.SOUL_LANTERN;
            case "D" -> Items.SHIELD; case "C" -> Items.PAPER; case "P" -> Items.FISHING_ROD; case "N" -> Items.IRON_PICKAXE; default -> Items.CLOCK;
        });
    }

    @SubscribeEvent static void render(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.level == null || !SmpClimate.rules(mc.level) || FbScene.active() || mc.screen instanceof FbTheftScreen || mc.screen instanceof FbPickScreen || mc.screen instanceof FbDeathScreen) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        var g = event.getGuiGraphics();
        if (active != null && slide > .001f) card(g, mc.font, partial);
        if (banner != null && !SmpTalkClient.active()) { if (banner.won) won(g, mc, partial); else begin(g, mc, partial); }
    }

    private static int cardHeight(Font font, SmpQuests.Show s) { return 31 + 9 * Math.min(3, font.split(s.goal(), W - 34).size()); }
    /** Os efeitos de pocao moram no canto; o cartao desce para nao cobrir. */
    private static int corner() {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        // Aviso de receita nova ocupa o canto por alguns segundos.
        if (mc.getToasts().getToast(net.minecraft.client.gui.components.toasts.RecipeToast.class, net.minecraft.client.gui.components.toasts.Toast.NO_TOKEN) != null) return 40;
        return p == null || p.getActiveEffects().stream().noneMatch(e -> e.showIcon()) ? 8 : p.getActiveEffects().stream().anyMatch(e -> !e.getEffect().value().isBeneficial() && e.showIcon()) ? 58 : 32;
    }
    /** Abaixo do minimapa do navegador, quando ele esta na tela. */
    private static int cardTop() { return corner() + (FbMinimap.on() ? 96 : 0); }

    private static void card(GuiGraphics g, Font font, float partial) {
        var s = active;
        // Depois de um tempo parado o cartao fica discreto; qualquer avanco o acende.
        float calm = 1 - .45f * Math.clamp((hold + partial - 200) / 40, 0, 1), hit = Math.max(0, 1 - (pulse + partial) / 16);
        float k = out(slide);
        int h = cardHeight(font, s), x = g.guiWidth() - 8 - W + Math.round((1 - k) * (W + 12)), y = Math.round(top += (cardTop() - top) * .12f);
        plate(g, x, y, W, h, k * calm, hit);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x + 14, y + 14, 0);
        float z = 1 + .35f * hit;
        pose.scale(z, z, 1);
        g.setColor(1, 1, 1, k * calm);
        g.renderItem(icon(s.tipo()), -8, -8);
        g.setColor(1, 1, 1, 1);
        pose.popPose();
        g.drawString(font, s.name(), x + 27, y + 6, alpha(BRASS, k * calm), true);
        int line = y + 17, n = 0;
        for (var row : font.split(s.goal(), W - 34)) { if (n++ == 3) break; g.drawString(font, row, x + 27, line, alpha(CREAM, k * calm), true); line += 9; }
        // Barra com o numero.
        String count = s.total() > 1 ? (s.tipo().equals("noite") ? Math.round(ratio(s) * 100) + "%" : s.value() + "/" + s.total()) : "";
        int bx = x + 8, by = y + h - 9, bw = W - 16 - (count.isEmpty() ? 0 : font.width(count) + 5);
        g.fill(bx - 1, by - 1, bx + bw + 1, by + 4, alpha(INK, .75f * k * calm));
        int fill = Math.round(bw * bar);
        g.fill(bx, by, bx + fill, by + 3, alpha(Mth.color(Mth.lerp(hit, .86f, 1), Mth.lerp(hit, .66f, 1), Mth.lerp(hit, .29f, .85f)), k * calm));
        g.fill(bx, by, bx + fill, by + 1, alpha(0xFFE9A8, .8f * k * calm));
        if (!count.isEmpty()) {
            pose.pushPose();
            float c = 1 + .3f * hit;
            pose.translate(x + W - 8 - font.width(count) / 2f, by + 2, 0);
            pose.scale(c, c, 1);
            g.drawString(font, count, -font.width(count) / 2, -4, alpha(hit > .3f ? 0xFFF4B8 : MUTED, k * calm), true);
            pose.popPose();
        }
    }

    /** Placa escura com filete de latao e cantos recortados. */
    static void plate(GuiGraphics g, int x, int y, int w, int h, float a, float glow) {
        g.fill(x + 1, y, x + w - 1, y + h, alpha(INK, .62f * a));
        g.fill(x, y + 1, x + 1, y + h - 1, alpha(INK, .62f * a)); g.fill(x + w - 1, y + 1, x + w, y + h - 1, alpha(INK, .62f * a));
        int trim = alpha(BRASS, (.55f + .45f * glow) * a);
        g.fill(x + 3, y + 1, x + w - 3, y + 2, trim); g.fill(x + 3, y + h - 2, x + w - 3, y + h - 1, trim);
        g.fill(x + 1, y + 3, x + 2, y + h - 3, trim); g.fill(x + w - 2, y + 3, x + w - 1, y + h - 3, trim);
        for (int i = 0; i < 4; i++) { int cx = i % 2 == 0 ? x + 2 : x + w - 3, cy = i < 2 ? y + 2 : y + h - 3; g.fill(cx, cy, cx + 1, cy + 1, alpha(GOLD, a)); }
        if (glow > 0) g.fill(x + 2, y + 2, x + w - 2, y + h - 2, alpha(0xFFE9A8, .22f * glow * a));
    }

    private static void centered(GuiGraphics g, Font font, Component text, float y, float scale, int color) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, y, 0);
        pose.scale(scale, scale, 1);
        g.drawString(font, text, -font.width(text) / 2, 0, color, true);
        pose.popPose();
    }

    /** Filete que abre do centro, com um losango no meio. */
    private static void rule(GuiGraphics g, float y, float half, float a) {
        int h = Math.round(half), t = Math.round(y);
        g.fillGradient(-h, t, 0, t + 1, alpha(BRASS, a), alpha(BRASS, a));
        g.fill(0, t, h, t + 1, alpha(BRASS, a));
        for (int i = 0; i < 12; i++) { g.fill(-h - 12 + i, t, -h - 11 + i, t + 1, alpha(BRASS, a * i / 12f)); g.fill(h + 11 - i, t, h + 12 - i, t + 1, alpha(BRASS, a * i / 12f)); }
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, t + .5f, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(45));
        g.fill(-3, -3, 3, 3, alpha(INK, a)); g.fill(-2, -2, 2, 2, alpha(GOLD, a));
        pose.popPose();
    }

    private static void veil(GuiGraphics g, int y, int h, float a) {
        int w = g.guiWidth();
        g.fillGradient(0, y - 26, w, y, alpha(INK, 0), alpha(INK, .6f * a));
        g.fill(0, y, w, y + h, alpha(INK, .6f * a));
        g.fillGradient(0, y + h, w, y + h + 26, alpha(INK, .6f * a), alpha(INK, 0));
    }

    private static void begin(GuiGraphics g, Minecraft mc, float partial) {
        var s = banner.show;
        var font = mc.font;
        float t = clock + partial, in = out(t / IN), fly = both((t - IN - STAY) / FLY), a = in * (1 - .25f * fly);
        float cx = g.guiWidth() / 2f, cy = g.guiHeight() * .30f;
        int h = cardHeight(font, s);
        float tx = g.guiWidth() - 8 - W / 2f, ty = cardTop() + h / 2f;
        veil(g, Math.round(cy) - 34, 86, in * (1 - fly));
        var pose = g.pose();
        pose.pushPose();
        // Curva suave ate o canto, encolhendo.
        pose.translate(Mth.lerp(fly, cx, tx), Mth.lerp(fly, cy, ty) - 26 * Mth.sin(fly * Mth.PI) * .4f, 400);
        float k = Mth.lerp(fly, 1, .42f);
        pose.scale(k, k, 1);
        float up = 10 * (1 - in);
        centered(g, font, Component.literal(errand(s) ? "NOVO PEDIDO" : "NOVA MISSÃO"), -32 - up * .4f, 1, alpha(GOLD, a));
        rule(g, -18, 96 * out((t - 2) / 16), a);
        centered(g, font, s.name(), -10 + up, 2, alpha(CREAM, a));
        float late = out((t - 8) / 14) * (1 - fly);
        var rows = font.split(s.goal(), 260);
        float y = 13;
        for (FormattedCharSequence row : rows) { g.drawString(font, row, -font.width(row) / 2, Math.round(y + 6 * (1 - late)), alpha(0xFFFFFF, late), true); y += 10; }
        float later = out((t - 16) / 14) * (1 - fly);
        g.drawString(font, s.intro(), -font.width(s.intro()) / 2, Math.round(y + 2), alpha(MUTED, later), true);
        reward(g, font, s.reward(), Math.round(y + 14), t - 22, 1 - fly);
        pose.popPose();
    }

    private static void reward(GuiGraphics g, Font font, List<ItemStack> list, int y, float t, float a) {
        if (list.isEmpty() || t <= 0 || a <= .02f) return;
        String label = "Recompensa";
        int w = font.width(label) + 6 + list.size() * 20, x = -w / 2;
        g.drawString(font, label, x, y + 5, alpha(BRASS, a * Math.min(1, t / 6)), true);
        x += font.width(label) + 6;
        for (int i = 0; i < list.size(); i++) {
            float k = back((t - 4 * i) / 10);
            if (k <= 0) continue;
            g.pose().pushPose();
            g.pose().translate(x + 8 + 20 * i, y + 8, 0);
            g.pose().scale(k, k, 1);
            g.renderItem(list.get(i), -8, -8);
            g.renderItemDecorations(font, list.get(i), -8, -8);
            g.pose().popPose();
        }
    }

    private static void won(GuiGraphics g, Minecraft mc, float partial) {
        var s = banner.show;
        var font = mc.font;
        float t = clock + partial, in = out(t / 12), leave = both((t - WON + 18) / 18), a = in * (1 - leave);
        float cx = g.guiWidth() / 2f, cy = g.guiHeight() * .30f;
        veil(g, Math.round(cy) - 34, 84, a);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 400);
        // Raios que giram devagar atras do titulo.
        for (int i = 0; i < 14; i++) {
            pose.pushPose();
            pose.translate(0, -4, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(i * 360f / 14 + t * .7f));
            float len = (i % 2 == 0 ? 120 : 84) * out((t - 1) / 14), wide = i % 2 == 0 ? 5 : 3;
            for (int k = 0; k < 6; k++) g.fill(Math.round(-wide * (k + 1) / 6f), Math.round(len * k / 6), Math.round(wide * (k + 1) / 6f) + 1, Math.round(len * (k + 1) / 6), alpha(0xFFDD8A, .13f * a * (1 - k / 6f)));
            pose.popPose();
        }
        // Fagulhas que saltam do centro e caem.
        var random = RandomSource.create(7);
        for (int i = 0; i < 34; i++) {
            float ang = random.nextFloat() * Mth.TWO_PI, v = 1.6f + 3.2f * random.nextFloat(), life = 26 + 22 * random.nextFloat(), p = t - 3 - random.nextFloat() * 4;
            if (p < 0 || p > life) continue;
            float x = Mth.cos(ang) * v * p * 1.5f / (1 + p * .02f), y = Mth.sin(ang) * v * p * .7f + .045f * p * p - 4;
            int size = random.nextInt(3) == 0 ? 2 : 1, color = random.nextBoolean() ? GOLD : random.nextBoolean() ? 0xFFFFFF : GREEN;
            g.fill(Math.round(x), Math.round(y), Math.round(x) + size, Math.round(y) + size, alpha(color, a * (1 - p / life)));
        }
        rule(g, -18, 110 * out((t - 2) / 14), a);
        float pop = back(t / 11);
        pose.pushPose();
        pose.translate(0, -2, 0);
        pose.scale(pop, pop, 1);
        centered(g, font, Component.literal(errand(s) ? "Pedido cumprido" : "Missão concluída"), -9, 2, alpha(GOLD, a));
        pose.popPose();
        centered(g, font, s.name(), 16, 1, alpha(CREAM, out((t - 9) / 10) * a));
        reward(g, font, s.reward(), 28, t - 30, a);
        // Clarao curto no instante em que fecha.
        float flash = Math.max(0, 1 - t / 7);
        pose.popPose();
        if (flash > 0) g.fill(0, 0, g.guiWidth(), g.guiHeight(), alpha(0xFFF6D8, .22f * flash));
    }
}
