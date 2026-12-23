package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** A escolha das funcoes, uma vez na vida. Cinco por linha, detalhe embaixo. */
final class FbRoleScreen extends Screen {
    private final List<Role> picked = new ArrayList<>();
    private final float[] lift = new float[Role.values().length];
    private Role look = Role.ARTILHEIRO;
    private float age, sure;
    private boolean asking;

    FbRoleScreen() { super(Component.literal("Quem é você no bando?")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}

    private float cw() { return Math.min(70, (width - 60) / 5f); }
    private float x(int i) { return width / 2f - cw() * 2.5f + cw() * (i % 5) + cw() / 2; }
    private float y(int i) { return height * .5f - 78 + (i / 5) * 58; }
    private int at(double mx, double my) { for (int i = 0; i < lift.length; i++) if (Math.abs(mx - x(i)) < cw() / 2 - 2 && my > y(i) - 24 && my < y(i) + 30) return i; return -1; }
    private boolean onGo(double mx, double my) { return !picked.isEmpty() && FbDraw.over(mx, my, width / 2f - 62, height - 34, 124, 22); }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        float a = FbDraw.ease(age / 16);
        // Mar a noite, com o horizonte ainda escuro.
        g.fillGradient(0, 0, width, (int) (height * .62f), 0xFF060A16, 0xFF16283C);
        g.fillGradient(0, (int) (height * .62f), width, height, 0xFF0E2030, 0xFF04080F);
        FbDraw.glow(g, width / 2f, height * .62f, width * .3f, 0xE9A860, .16f);
        for (int i = 0; i < 60; i++) { float sx = (i * 7919 % 997) / 997f * width, sy = (i * 6271 % 991) / 991f * height * .55f; FbDraw.rect(g, sx, sy, sx + .7f, sy + .7f, SmpQuestHud.alpha(0xF5E6C4, .25f + .25f * Mth.sin(age * .06f + i))); }
        for (int i = 0; i < 26; i++) { float w = 12 + i * 9 + 5 * Mth.sin(age * .05f + i), y = height * .625f + i * i * .23f; FbDraw.rect(g, width / 2f - w / 2 + 3 * Mth.sin(age * .04f + i * 2), y, width / 2f + w / 2, y + .8f, SmpQuestHud.alpha(0xE9A860, .10f * (1 - i / 26f))); }
        FbDraw.center(g, "Quem é você no bando?", FbDraw.PIRATE, width / 2f, Math.max(6, height * .5f - 140), 2.1f, FbDraw.GOLD, a, true);
        FbDraw.center(g, "Escolha até duas funções. A escolha vale para sempre.", FbDraw.SLANT, width / 2f, Math.max(6, height * .5f - 140) + 24, 1, FbDraw.CREAM, a * .85f, true);
        int over = asking ? -1 : at(mx, my);
        if (over >= 0) look = Role.values()[over];
        for (int i = 0; i < lift.length; i++) {
            var r = Role.values()[i];
            boolean on = picked.contains(r);
            lift[i] += ((over == i || on ? 1 : 0) - lift[i]) * Math.min(1, .3f * partial);
            float in = FbDraw.ease((age - 6 - i * 1.6f) / 12), x = x(i), y = y(i) - 3 * lift[i] + 10 * (1 - in), s = 38 + 4 * lift[i];
            if (on) FbDraw.glow(g, x, y, s * .8f, FbDraw.GOLD, .7f * in);
            FbDraw.image(g, "anel", x - s / 2, y - s / 2, s, s, on || over == i ? 0xFFFFFF : 0xCFC4B4, in);
            FbDraw.image(g, "f_" + r.key(), x - s * .3f, y - s * .3f, s * .6f, s * .6f, 0xFFFFFF, in);
            FbDraw.fit(g, r.label, FbDraw.PIRATE, x, y + s / 2 + 2, 1, cw() - 4, on ? FbDraw.GOLD : FbDraw.CREAM, in * (on || over == i ? 1 : .75f), true);
        }
        float top = height * .5f + 46;
        var act = FbRoles.of(look);
        int w = Math.min(width - 24, 372);
        FbDraw.image(g, "bilhete", width / 2f - w / 2f, top, w, height - 40 - top, 0xFFFFFF, a);
        float lx = width / 2f - w / 2f + 16, cy = top + 9;
        FbDraw.text(g, look.label, FbDraw.PIRATE, lx, cy, 1.35f, FbDraw.INK, a, false);
        float py = cy + 17;
        for (var line : FbRoles.PASSIVE[look.ordinal()]) py = FbDraw.wrap(g, "• " + line, FbDraw.BOOK, lx, py, w / 2 - 26, .88f, 9, FbDraw.INK, a, false);
        float rx = width / 2f + 8;
        FbDraw.text(g, act.label, FbDraw.PIRATE, rx, cy + 3, 1.05f, FbDraw.RED, a, false);
        FbDraw.wrap(g, act.text, FbDraw.BOOK, rx, cy + 17, w / 2 - 26, .88f, 9, FbDraw.INK, a, false);
        FbDraw.text(g, "Espera: " + FbRoles.time(act.wait), FbDraw.SLANT, rx, height - 40 - 17, .85f, FbDraw.SEPIA, a, false);
        if (!picked.isEmpty()) {
            boolean hot = onGo(mx, my);
            FbDraw.image(g, "bilhete", width / 2f - 62, height - 34, 124, 22, hot ? 0xFFFFFF : 0xE2D4BC, 1);
            FbDraw.center(g, picked.size() == 2 ? "Embarcar" : "Embarcar com uma só", FbDraw.PIRATE, width / 2f, height - 28, 1.05f, hot ? FbDraw.RED : FbDraw.INK, 1, false);
        } else FbDraw.center(g, "Toque numa função para escolher", FbDraw.BOOK, width / 2f, height - 28, .95f, FbDraw.CREAM, .6f + .2f * Mth.sin(age * .1f), true);
        sure += ((asking ? 1 : 0) - sure) * Math.min(1, .35f * partial);
        if (sure > .02f) ask(g, mx, my);
    }

    private void ask(GuiGraphics g, int mx, int my) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(0, 0, width, height, SmpQuestHud.alpha(0, .7f * sure));
        float w = 230, h = 92, x = width / 2f - w / 2, y = height / 2f - h / 2 + 10 * (1 - sure);
        FbDraw.image(g, "bilhete", x, y, w, h, 0xFFFFFF, sure);
        FbDraw.fit(g, picked.get(0).label + (picked.size() > 1 ? " e " + picked.get(1).label : ""), FbDraw.PIRATE, width / 2f, y + 14, 1.5f, w - 30, FbDraw.INK, sure, false);
        FbDraw.center(g, "Não dá para trocar depois. É isso mesmo?", FbDraw.BOOK, width / 2f, y + 35, .95f, FbDraw.INK, sure, false);
        boolean yes = FbDraw.over(mx, my, width / 2f - 84, y + 56, 76, 20), no = FbDraw.over(mx, my, width / 2f + 8, y + 56, 76, 20);
        FbDraw.center(g, "É isso", FbDraw.PIRATE, width / 2f - 46, y + 59, 1.2f, yes ? FbDraw.RED : FbDraw.INK, sure, false);
        FbDraw.center(g, "Voltar", FbDraw.PIRATE, width / 2f + 46, y + 59, 1.2f, no ? FbDraw.RED : FbDraw.INK, sure, false);
        g.pose().popPose();
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (asking) {
            float y = height / 2f - 46;
            if (FbDraw.over(mx, my, width / 2f - 84, y + 52, 76, 26)) { FbNet.up("funcoes", FbNet.tag("a", picked.get(0).key(), "b", picked.size() > 1 ? picked.get(1).key() : "")); FbDraw.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .9f, .5f); onClose(); }
            else { asking = false; FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, 1, .7f); }
            return true;
        }
        if (onGo(mx, my)) { asking = true; FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, .8f, 1); return true; }
        int i = at(mx, my);
        if (i < 0) return false;
        var r = Role.values()[i];
        look = r;
        if (!picked.remove(r)) { if (picked.size() == 2) picked.remove(0); picked.add(r); FbDraw.sound(SoundEvents.CHAIN_PLACE, 1.2f, .8f); }
        else FbDraw.sound(SoundEvents.CHAIN_PLACE, .8f, .6f);
        return true;
    }
}
