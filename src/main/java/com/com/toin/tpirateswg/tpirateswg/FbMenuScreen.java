package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Menu de abertura: o mar no fim da tarde, o galeao e quatro escolhas. */
final class FbMenuScreen extends TitleScreen {
    private record Row(String text, Runnable run) {}

    private final List<Row> rows = new ArrayList<>();
    private float[] glow = new float[6];
    private final FbPerson last = FbMenu.last();
    private float age, leave;
    private boolean asking;
    private int over = -1, pick = -1;
    private Runnable go;

    FbMenuScreen() { super(false); fill(); }

    private void fill() {
        rows.clear();
        if (asking) {
            rows.add(new Row("Continuar a viagem", () -> sail(true)));
            rows.add(new Row("Começar outra", () -> sail(false)));
            rows.add(new Row("Voltar", () -> { asking = false; fill(); }));
        } else {
            rows.add(new Row("Entrar no mar", () -> { if (FbMenu.address().isEmpty() && FbMenu.saved()) { asking = true; fill(); } else sail(false); }));
            rows.add(new Row("Aparência", () -> minecraft.setScreen(new FbSkinScreen(this))));
            rows.add(new Row("Opções", () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
            rows.add(new Row("Sair", () -> minecraft.stop()));
        }
        glow = new float[6];
        pick = -1;
    }

    private void sail(boolean again) { leave = .01f; go = () -> FbMenu.enter(this, again); }

    @Override protected void init() { leave = 0; go = null; FbUpdate.look(); }
    @Override public void tick() {}
    @Override public void added() {}
    @Override public boolean shouldCloseOnEsc() { return asking; }
    @Override public void onClose() { asking = false; fill(); }

    @Override public Music getBackgroundMusic() {
        return BuiltInRegistries.SOUND_EVENT.getHolder(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "musica.vela")).map(h -> new Music(h, 20, 200, true)).orElse(null);
    }

    private float scale() { return Mth.clamp(Math.min(width / 480f, height / 270f), .7f, 1.6f); }
    private float left() { return Math.max(18, width * .07f); }
    private float rowY(int i) { return height * .43f + i * 21 * scale(); }

    private int at(double mx, double my) {
        for (int i = 0; i < rows.size(); i++) if (FbDraw.over(mx, my, left() - 6, rowY(i) - 3, 150 * scale(), 20 * scale())) return i;
        return -1;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        if (leave > 0) leave = Math.min(1, leave + partial / 16);
        float in = FbDraw.ease(age / 30), s = scale(), x = left();
        FbMenu.backdrop(g, mx, my, FbDraw.ease(age / 22) * (1 - FbDraw.ease(leave)), 1);
        float a = in * (1 - FbDraw.ease(leave * 1.6f));
        FbMenu.logo(g, x - 4 * s, height * .17f - 6 * (1 - in), 262 * s, a);
        int now = at(mx, my);
        if (now >= 0) pick = now;
        if (pick != over) { over = pick; if (pick >= 0) FbMenu.hover(); }
        for (int i = 0; i < rows.size(); i++) {
            glow[i] += ((i == pick ? 1 : 0) - glow[i]) * Math.min(1, .28f * partial);
            FbMenu.item(g, rows.get(i).text, x, rowY(i), s, glow[i], a * FbDraw.ease((age - 8 - i * 4) / 14));
        }
        horizon(g, a * FbDraw.ease((age - 26) / 20), s);
        String radio = FbGuests.note();
        if (!radio.isEmpty()) FbDraw.text(g, radio, FbDraw.BOOK, width - FbDraw.width(radio, FbDraw.BOOK) * .85f * s - 13, height - 16, .85f * s, 0xE4CDB0, a * .8f, true);
        FbUpdate.tick();
        String news = FbUpdate.text();
        if (!news.isEmpty()) {
            float w = FbDraw.width(news, FbDraw.BOOK) * s;
            boolean ready = FbUpdate.state == FbUpdate.State.PRONTO, hot = ready && FbDraw.over(mx, my, width - w - 20, 6, w + 20, 18 * s);
            if (ready) FbDraw.rect(g, width - w - 20, 7, width - 6, 7 + 15 * s, SmpQuestHud.alpha(hot ? 0x9A5E2C : 0x4A3020, .85f * a));
            FbDraw.text(g, news, FbDraw.BOOK, width - w - 13, 10, s, hot ? 0xFFE3A8 : 0xF1DFC8, a, true);
        }
        if (leave >= 1 && go != null) { var run = go; go = null; leave = 0; age = 0; run.run(); }
    }

    /** Quem voltou ao cais ve o proprio nome, o titulo e as sete estrelas. */
    private void horizon(GuiGraphics g, float a, float s) {
        if (a < .02f) return;
        String who = minecraft.getUser().getName();
        float w = 132 * s, h = 46 * s, x = left(), y = height - h - 12;
        var skin = FbSkinsClient.mine();
        FbDraw.rect(g, x - 1, y + 3 * s, x + 31 * s, y + 35 * s, SmpQuestHud.alpha(0xE9C78E, .9f * a));
        if (a > .5f) FbDraw.face(g, skin.texture(), x, y + 4 * s, 30 * s);
        FbDraw.text(g, who, FbDraw.BOOK, x + 38 * s, y + .5f * s, s, 0xF6E7CB, a, true);
        if (!last.chosen()) { FbDraw.text(g, "Ninguém ainda conhece esse nome.", FbDraw.SLANT, x + 38 * s, y + 16 * s, .95f * s, 0xE4C3A2, a, true); return; }
        var title = last.title();
        FbDraw.text(g, title.label, FbDraw.PIRATE, x + 38 * s, y + 13 * s, 1.35f * s, 0xFFD27A, a, true);
        int i = 0;
        for (var p : FbPerson.Path.values()) {
            int n = FbHorizon.star(last.path(p));
            FbDraw.image(g, "estrela", x + (38 + i * 13) * s, y + 28 * s, 10 * s, 10 * s, n > 0 ? FbFx.mix(0xB98F6A, p.color, .3f + .07f * n) : 0x8A6A58, a * (n > 0 ? 1 : .55f));
            i++;
        }
        if (last.bounty() > 0) FbDraw.text(g, "Procurado: " + FbMoney.text(last.bounty()), FbDraw.BOOK, x + 135 * s, y + 29 * s, .9f * s, 0xF2C8A0, a, true);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (FbUpdate.state == FbUpdate.State.PRONTO && FbDraw.over(mx, my, width - FbDraw.width(FbUpdate.text(), FbDraw.BOOK) * scale() - 20, 6, width, 18 * scale())) { FbMenu.press(); return FbUpdate.finish(); }
        int i = at(mx, my);
        if (i < 0 || leave > 0) return false;
        FbMenu.press();
        rows.get(i).run.run();
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S || key == GLFW.GLFW_KEY_TAB) { pick = (pick + 1) % rows.size(); return true; }
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W) { pick = (pick <= 0 ? rows.size() : pick) - 1; return true; }
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE) && pick >= 0 && leave <= 0) { FbMenu.press(); rows.get(pick).run.run(); return true; }
        if (key == GLFW.GLFW_KEY_F8) { FbMenu.vanilla(); return true; }
        if (key == GLFW.GLFW_KEY_ESCAPE && FbUpdate.later()) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE && asking) { onClose(); return true; }
        return false;
    }
}
