package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Morrer e afundar: a luz da superficie fica longe, uma vela se apaga e o mar decide. */
final class FbDeathScreen extends Screen {
    private final CompoundTag t;
    private final int lives;
    private final boolean last;
    private float age, leaving = -1;
    private boolean out, gone;
    private int ticks;

    FbDeathScreen(CompoundTag t) { super(Component.literal("O mar levou você")); this.t = t; lives = t.getInt("v"); last = t.getBoolean("f"); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}
    @Override protected void init() { if (age == 0) FbDraw.sound(SoundEvents.AMBIENT_UNDERWATER_ENTER, .5f, .9f); }

    @Override public void tick() {
        if (age > 66 && !out) { out = true; FbDraw.sound(SoundEvents.CANDLE_EXTINGUISH, .7f, 1.4f); }
        // A vida zerada chega um pouco depois da tela; so vale voltar depois de ter morrido de fato.
        if (minecraft.player != null && !minecraft.player.isAlive()) gone = true;
        if (minecraft.player != null && minecraft.player.isAlive() && minecraft.player.deathTime == 0 && (gone || ++ticks > 100)) { FbClient.death = null; minecraft.setScreen(null); FbScene.dark(1, 4, 40); }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        float in = FbDraw.ease(age / 26), deep = FbDraw.ease(age / 150);
        // A agua escurece de cima para baixo.
        g.fillGradient(0, 0, width, height, SmpQuestHud.alpha(FbFx.mix(0x2C7C92, 0x0C2C40, deep), .93f * in), SmpQuestHud.alpha(FbFx.mix(0x0A3448, 0x01060C, deep), .98f * in));
        // Raios da superficie, cada vez mais fracos.
        for (int i = 0; i < 9; i++) {
            float x = width * (.12f + i * .095f) + 14 * Mth.sin(age * .02f + i * 1.7f), a = .085f * in * (1 - deep * .75f) * (.6f + .4f * Mth.sin(age * .035f + i * 2.3f));
            for (int k = 0; k < 14; k++) FbDraw.line(g, x + (i - 4) * k * 1.4f, height * k / 20f, x + (i - 4) * (k + 1) * 1.4f, height * (k + 1) / 20f, 9 + k * 2.2f, SmpQuestHud.alpha(0xBFF0F0, Math.max(.017f, a * (1 - k / 14f))));
        }
        FbDraw.glow(g, width / 2f, -10, 120 * (1 - .4f * deep), 0xD8F8F4, .4f * in * (1 - .6f * deep));
        for (int i = 0; i < 46; i++) {
            float seed = (i * 7919 % 997) / 997f, sp = .35f + seed * .9f, y = height + 20 - (age * sp + seed * 900) % (height + 40), x = (i * 6271 % 991) / 991f * width + 6 * Mth.sin(age * .05f + i), r = .7f + seed * 2.1f;
            FbDraw.ring(g, x, y, r, SmpQuestHud.alpha(0xCFF4F4, .2f * in));
            FbDraw.ring(g, x - r * .3f, y - r * .3f, r * .35f, SmpQuestHud.alpha(0xFFFFFF, .5f * in));
        }
        FbDraw.image(g, "vinheta", -width * .05f, -height * .05f, width * 1.1f, height * 1.1f, 0, in);
        float cy = height * .27f, a = FbDraw.ease((age - 18) / 26);
        FbDraw.center(g, last ? "Seu corpo ficou" : "O mar levou você", FbDraw.PIRATE, width / 2f, cy - 6 * (1 - a), 2.9f, 0xEAF6F2, a, true);
        FbDraw.fit(g, t.getString("c"), FbDraw.SLANT, width / 2f, cy + 33, 1.1f, width * .8f, 0xA9D4D8, FbDraw.ease((age - 34) / 20), true);
        FbDraw.center(g, "Dia " + t.getInt("d"), FbDraw.BOOK, width / 2f, cy + 47, .9f, 0x7FAEB8, FbDraw.ease((age - 40) / 20), true);
        float ca = FbDraw.ease((age - 46) / 14);
        g.pose().pushPose();
        g.pose().translate(width / 2f, height * .56f, 0);
        g.pose().scale(1.9f, 1.9f, 1);
        // Ate a hora certa ainda ha uma vela a mais acesa.
        FbClient.lives(g, 0, 0, out ? lives : lives + 1, ca);
        if (out && age < 110) for (int i = 0; i < 6; i++) { float k = (age - 66) / 44f + i * .06f; if (k < 1) FbDraw.ring(g, (lives - 2) * 13 + 2.5f * Mth.sin(k * 7 + i), -4 - k * 15, 1 + k * 1.8f, SmpQuestHud.alpha(0xB8C4C8, .3f * (1 - k))); }
        g.pose().popPose();
        String text = last ? "Sem vidas, você fica rondando o próprio corpo até alguém trazer a Âncora da Alma." : lives == 1 ? "Resta uma vida." : "Restam " + lives + " vidas.";
        FbDraw.wrap(g, text, FbDraw.BOOK, width / 2f - 140, height * .56f + 30, 280, 1, 11, 0xCFE6E4, FbDraw.ease((age - 74) / 16), true);
        float ba = FbDraw.ease((age - 88) / 14);
        boolean hot = ba > .9f && button(mx, my);
        if (ba > .03f) {
            float y = height * .8f, w = hot ? 78 : 70;
            FbDraw.rect(g, width / 2f - w, y + 19, width / 2f + w, y + 20, SmpQuestHud.alpha(hot ? FbDraw.GOLD : 0x9ADCE8, ba * .8f));
            FbDraw.center(g, last ? "Levantar como fantasma" : "Voltar à superfície", FbDraw.PIRATE, width / 2f, y, 1.4f, hot ? FbDraw.GOLD : 0xEAF6F2, ba, true);
        }
        if (leaving >= 0) { leaving += partial; g.fill(0, 0, width, height, SmpQuestHud.alpha(0, FbDraw.ease(leaving / 16))); if (leaving > 18 && leaving < 900) { leaving = 1000; FbNet.up("renascer"); } if (leaving > 1080) leaving = 17; }
    }

    private boolean button(double mx, double my) { return FbDraw.over(mx, my, width / 2f - 90, height * .8f - 5, 180, 30); }
    @Override public boolean mouseClicked(double mx, double my, int b) { if (age > 98 && leaving < 0 && button(mx, my)) { leaving = 0; FbDraw.sound(SoundEvents.AMBIENT_UNDERWATER_EXIT, .8f, 1); return true; } return false; }
    @Override public boolean keyPressed(int code, int scan, int mod) { if (age > 98 && leaving < 0 && (code == 257 || code == 32)) { leaving = 0; return true; } return false; }
}
