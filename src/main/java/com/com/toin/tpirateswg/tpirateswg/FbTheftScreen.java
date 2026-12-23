package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** A mao no bolso: um dedo corre por um arco e e preciso fechar a mao no trecho dourado. */
final class FbTheftScreen extends Screen {
    private final int target, time;
    private final float zone, from;
    private float t = -5;
    private int result = -1, close;

    FbTheftScreen(int target, float zone, int time) {
        super(Component.literal("Furto"));
        this.target = target; this.zone = zone; this.time = time;
        from = .3f + (float) Math.random() * (.62f - zone);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}
    @Override public void onClose() { answer(false); super.onClose(); }

    private void answer(boolean ok) {
        if (result >= 0) return;
        result = ok ? 1 : 0;
        close = 9;
        FbNet.up("roubo", FbNet.tag("ok", ok));
        FbDraw.sound(ok ? SoundEvents.BUNDLE_REMOVE_ONE : SoundEvents.WOOL_HIT, ok ? 1.5f : .7f, .8f);
    }

    @Override public void tick() {
        if (result >= 0) { if (--close <= 0) minecraft.setScreen(null); return; }
        if (minecraft.level == null || minecraft.level.getEntity(target) == null) answer(false);
    }

    private void hit() { if (t < 0) return; float k = t / time; answer(k >= from && k <= from + zone); }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        if (result < 0) { t += partial; if (t > time) answer(false); }
        float in = FbDraw.ease((t + 5) / 5) * (result >= 0 ? Math.min(1, close / 6f) : 1), cx = width / 2f, cy = height / 2f + 10, r = 44;
        FbDraw.image(g, "vinheta", 0, 0, width, height, 0, .75f * in);
        // Arco aberto embaixo, do ombro ao bolso.
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i <= 96; i++) {
            float k = i / 96f, a = angle(k);
            boolean gold = k >= from && k <= from + zone;
            float x = cx + Mth.cos(a) * r, y = cy + Mth.sin(a) * r;
            if (pass == 0) FbDraw.ring(g, x, y, gold ? 4.6f : 3.4f, SmpQuestHud.alpha(0x120C10, in * .9f));
            else FbDraw.ring(g, x, y, gold ? 3.2f : 1.8f, SmpQuestHud.alpha(gold ? result == 0 ? 0x8A7440 : FbDraw.GOLD : 0x6E5A48, in));
        }
        float k = Mth.clamp(t / time, 0, 1), a = angle(k), x = cx + Mth.cos(a) * r, y = cy + Mth.sin(a) * r;
        int c = result == 1 ? 0x9FE07A : result == 0 ? 0xE0644F : FbDraw.CREAM;
        FbDraw.glow(g, x, y, 13, c, in * .8f);
        FbDraw.ring(g, x, y, 5, SmpQuestHud.alpha(0x2A1A14, in));
        FbDraw.ring(g, x, y, 3.6f, SmpQuestHud.alpha(c, in));
        FbDraw.image(g, "f_ladrao", cx - 11, cy - 13, 22, 22, 0xFFFFFF, in * .35f);
        FbDraw.center(g, result == 1 ? "Peguei" : result == 0 ? "Escapou" : "Clique no dourado", FbDraw.PIRATE, cx, cy + r + 8, 1.05f, c, in, true);
    }

    private static float angle(float k) { return (float) Math.toRadians(150 + 240 * k); }
    @Override public boolean mouseClicked(double mx, double my, int button) { hit(); return true; }
    @Override public boolean keyPressed(int code, int scan, int mod) { if (code == 32) { hit(); return true; } return super.keyPressed(code, scan, mod); }
}
