package com.com.toin.tpirateswg.tpirateswg;

import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** O cadeado aberto ao meio. Empurre os pinos na ordem certa: quem erra derruba os outros. */
final class FbPickScreen extends Screen {
    private final int pins;
    private final float skill;
    private final boolean[] set;
    private final float[] up, shake;
    private int at, asked = -1, done = -1, end = -1;
    private float pick, push, broken, age;

    FbPickScreen(int pins, float skill) { super(Component.literal("Cadeado")); this.pins = pins; this.skill = skill; set = new boolean[pins]; up = new float[pins]; shake = new float[pins]; }

    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}
    @Override public void removed() { FbNet.up("pino_sair"); }

    private float s() { return Math.min(1, (height - 40) / 170f); }
    private float x(int i) { return (i - (pins - 1) / 2f) * Math.min(24, 150f / pins); }

    void answer(CompoundTag t) {
        int n = t.getInt("n");
        asked = -1;
        if (n < 0 || n >= pins) return;
        if (t.getBoolean("ok")) { set[n] = true; FbDraw.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.3f + .08f * t.getInt("a"), .6f); if (t.getBoolean("fim")) { done = 0; FbDraw.sound(SoundEvents.IRON_DOOR_OPEN, 1.5f, .8f); } return; }
        Arrays.fill(set, false);
        for (int k : t.getIntArray("o")) set[k] = true;
        shake[n] = 1;
        if (t.getBoolean("q")) { broken = 1; FbDraw.sound(SoundEvents.ITEM_BREAK, 1.3f, .9f); } else FbDraw.sound(SoundEvents.CHAIN_HIT, .7f, .8f);
    }

    /** O servidor encerrou: com sucesso espera o cadeado abrir. */
    void finish() { end = done >= 0 ? 16 : 10; }

    @Override public void tick() { if (end > 0 && --end == 0) onClose(); if (done >= 0) done++; }

    private void push() {
        if (asked >= 0 || end >= 0 || broken > .1f || set[at]) return;
        asked = at;
        push = 1;
        FbNet.up("pino", FbNet.tag("n", at));
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        float in = SmpQuestHud.out(age / 10), s = s();
        g.fill(0, 0, width, height, SmpQuestHud.alpha(0x050608, .62f * in));
        FbDraw.image(g, "vinheta", 0, 0, width, height, 0, .8f * in);
        if (end < 0) {
            float want = (mx - width / 2f) / s;
            int best = 0;
            for (int i = 1; i < pins; i++) if (Math.abs(x(i) - want) < Math.abs(x(best) - want)) best = i;
            if (Math.abs(want - lastMouse) > .5f) at = best;
            lastMouse = want;
        }
        push += (0 - push) * Math.min(1, .22f * partial);
        broken = Math.max(0, broken - .045f * partial);
        pick += (x(at) - pick) * Math.min(1, .45f * partial);
        String kind = pins <= 4 ? "cobre" : pins <= 6 ? "ferro" : "diamante";
        int metal = pins <= 4 ? 0xD98A5A : pins <= 6 ? 0xD4D8DE : 0x9FF0E6;
        var p = g.pose();
        p.pushPose();
        p.translate(width / 2f, height / 2f + 14 + 40 * (1 - in), 0);
        p.scale(s, s, 1);
        // Arco do cadeado: sobe quando abre.
        float open = done >= 0 ? SmpQuestHud.back((done + partial) / 8f) : 0;
        for (int side = -1; side <= 1; side += 2) { FbDraw.rect(g, side * 52 - 8, -104 - 16 * open, side * 52 + 8, (side < 0 ? -58 : -58 - 16 * open), 0xFF2A2C30); FbDraw.rect(g, side * 52 - 5, -104 - 16 * open, side * 52 + 3, -58 - (side > 0 ? 16 * open : 0), 0xFF9BA0A8); FbDraw.rect(g, side * 52 - 4, -104 - 16 * open, side * 52 - 1, -58 - (side > 0 ? 16 * open : 0), 0xFFD8DCE2); }
        for (int i = 0; i < 40; i++) { double a = Math.PI * i / 39; float cx = (float) (Math.cos(a) * 52), cy = (float) (-104 - 16 * open - Math.sin(a) * 26); FbDraw.disc(g, cx, cy, 8, 0xFF2A2C30); }
        for (int i = 0; i < 40; i++) { double a = Math.PI * i / 39; float cx = (float) (Math.cos(a) * 52), cy = (float) (-104 - 16 * open - Math.sin(a) * 26); FbDraw.disc(g, cx - .5f, cy - .5f, 5, 0xFF9BA0A8); FbDraw.disc(g, cx - 1.5f, cy - 1.8f, 2, 0xFFD8DCE2); }
        FbDraw.image(g, "cadeado_" + kind, -100, -65, 200, 130, 0xFFFFFF, 1);
        // Pinos: mola em cima, pino embaixo. Preso = alinhado com a linha de corte.
        for (int i = 0; i < pins; i++) {
            float goal = set[i] ? 1 : asked == i ? .75f : 0;
            up[i] += (goal - up[i]) * Math.min(1, (goal > up[i] ? .5f : .25f) * partial);
            shake[i] = Math.max(0, shake[i] - .06f * partial);
            float x = x(i) + shake[i] * 1.6f * Mth.sin(age * 2.6f), y = 18 - 15 * up[i], top = -44;
            FbDraw.rect(g, x - 6, top, x + 6, 21, 0xAA0A0808);
            int coils = 6;
            for (int k = 0; k < coils; k++) { float cy = top + 2 + (y - 26 - top - 4) * k / (coils - 1f); FbDraw.line(g, x - 4, cy, x + 4, cy + 1.6f, 1.1f, 0xFFB8BCC4); }
            FbDraw.rect(g, x - 5, y - 26, x + 5, y - 14, 0xFF3A2A18); FbDraw.rect(g, x - 4, y - 25, x + 4, y - 15, 0xFFB98A3C); FbDraw.rect(g, x - 3, y - 25, x - 1, y - 15, 0xFFE9C878);
            FbDraw.rect(g, x - 5, y - 13, x + 5, y + 3, 0xFF26282C); FbDraw.rect(g, x - 4, y - 12, x + 4, y + 2, 0xFF000000 | (set[i] ? 0xF2C75C : metal)); FbDraw.rect(g, x - 3, y - 12, x - 1, y + 2, 0x77FFFFFF);
            FbDraw.rect(g, x - 2.6f, y + 3, x + 2.6f, y + 5, 0xFF000000 | (set[i] ? 0xC99A3A : 0x8A8E96));
            if (i == at && end < 0) FbDraw.glow(g, x, 25, 7, FbDraw.GOLD, .55f);
            if (set[i]) FbDraw.glow(g, x, y - 5, 9, FbDraw.GOLD, .35f);
        }
        // A gazua entra pela direita e encosta embaixo do pino escolhido.
        float py = 27 - 11 * (float) Math.sin(Math.min(1, push) * Math.PI) - 1, fallen = broken * 26;
        if (end < 0 || done >= 0) {
            p.pushPose();
            p.translate(pick, py + (broken > 0 ? (1 - broken) * 6 : 0), 0);
            p.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-2.5f * push + (broken > 0 ? 8 * Mth.sin(broken * 9) : 0)));
            FbDraw.image(g, "gazua", -8, -10, 200, 30, 0xFFFFFF, broken > 0 ? 1 - broken * .6f : 1);
            p.popPose();
        }
        p.popPose();
        FbDraw.center(g, done >= 0 ? "Aberto" : "Cadeado de " + pins + " pinos", FbDraw.PIRATE, width / 2f, height / 2f + 14 + 72 * s, 1.35f, done >= 0 ? 0xBFE3A0 : FbDraw.CREAM, in, true);
        if (end < 0) FbDraw.center(g, "Mouse escolhe o pino, clique empurra. A ordem é sempre a mesma neste cadeado.", FbDraw.BOOK, width / 2f, Math.min(height - 12, height / 2f + 14 + 89 * s), .85f, FbDraw.CREAM, in * .65f, true);
    }
    private float lastMouse = -999;

    @Override public boolean mouseClicked(double mx, double my, int button) { push(); return true; }
    @Override public boolean keyPressed(int code, int scan, int mod) {
        var o = minecraft.options;
        if (o.keyLeft.matches(code, scan) || code == 263) { at = Math.max(0, at - 1); return true; }
        if (o.keyRight.matches(code, scan) || code == 262) { at = Math.min(pins - 1, at + 1); return true; }
        if (o.keyUp.matches(code, scan) || code == 265 || code == 32) { push(); return true; }
        if (o.keyInventory.matches(code, scan)) { onClose(); return true; }
        return super.keyPressed(code, scan, mod);
    }
}
