package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Pausa no mesmo traco do menu. */
final class FbPauseScreen extends PauseScreen {
    private record Row(String text, Runnable run) {}

    private List<Row> rows;
    private final float[] glow = new float[8];
    private float age;
    private int pick = -1;

    FbPauseScreen() {
        super(true);
        fill();
    }

    private void fill() {
        var out = new java.util.ArrayList<>(List.of(new Row("Voltar ao mar", () -> { minecraft.setScreen(null); minecraft.mouseHandler.grabMouse(); }),
                new Row("Horizonte", () -> { if (FbPerson.mine.chosen()) { FbNet.up("livro"); minecraft.setScreen(new FbBookScreen()); } }),
                new Row("Aparência", () -> minecraft.setScreen(new FbSkinScreen(this))),
                new Row("Opções", () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))),
                new Row("Deixar o navio", this::leave)));
        // So aparece com um pacote de shader ligado.
        if (SmpLodClient.shaderpack()) out.add(4, new Row(FbPackClouds.on() ? "Nuvens: do FLOODBORN" : "Nuvens: do shader", () -> { FbPackClouds.toggle(); fill(); }));
        // Quem administra escolhe como as telas finais aparecem para todo mundo.
        var me = net.minecraft.client.Minecraft.getInstance().player; if (me != null && me.hasPermissions(2)) out.add(out.size() - 1, new Row(FbKingsClient.ingame ? "Telas finais: no jogo" : "Telas finais: gravadas", () -> { FbKingsClient.ingame = !FbKingsClient.ingame; FbNet.up("telas", FbNet.tag("jogo", FbKingsClient.ingame)); fill(); }));
        rows = out;
    }

    private void leave() {
        boolean local = minecraft.isLocalServer();
        if (minecraft.level != null) minecraft.level.disconnect();
        if (local) minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel"))); else minecraft.disconnect();
        minecraft.setScreen(new FbMenuScreen());
    }

    @Override protected void init() {}
    @Override public void tick() {}
    @Override protected void renderBlurredBackground(float partial) { super.renderBlurredBackground(partial); }

    private float scale() { return Mth.clamp(Math.min(width / 480f, height / 270f), .7f, 1.6f); }
    private float left() { return Math.max(18, width * .07f); }
    private float rowY(int i) { return height * .36f + i * 21 * scale(); }
    private int at(double mx, double my) { for (int i = 0; i < rows.size(); i++) if (FbDraw.over(mx, my, left() - 6, rowY(i) - 3, 150 * scale(), 20 * scale())) return i; return -1; }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        float in = FbDraw.ease(age / 8), s = scale(), x = left();
        renderBlurredBackground(partial);
        g.drawManaged(() -> { for (int i = 0, w = (int) (width * .6f); i < w; i++) g.fill(i, 0, i + 1, height, SmpQuestHud.alpha(0x080C16, .82f * in * (1 - i / (float) w))); });
        FbDraw.text(g, FbMenu.NAME, FbDraw.PIRATE, x, height * .16f, 2.6f * s, 0xFFE3A8, in, true);
        FbDraw.text(g, FbPerson.mine.chosen() ? FbPerson.mine.title().label : FbMenu.MOTTO, FbDraw.SLANT, x + 1, height * .16f + 29 * s, 1.15f * s, 0xF6D7B0, in, true);
        int now = at(mx, my);
        if (now >= 0 && now != pick) { pick = now; FbMenu.hover(); }
        for (int i = 0; i < rows.size(); i++) {
            glow[i] += ((i == pick ? 1 : 0) - glow[i]) * Math.min(1, .35f * partial);
            FbMenu.item(g, rows.get(i).text, x - 10 * (1 - in), rowY(i), s, glow[i], in);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int i = at(mx, my);
        if (i < 0) return false;
        FbMenu.press();
        rows.get(i).run.run();
        return true;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_TAB) { pick = (pick + 1) % rows.size(); return true; }
        if (key == GLFW.GLFW_KEY_UP) { pick = (pick <= 0 ? rows.size() : pick) - 1; return true; }
        if (key == GLFW.GLFW_KEY_ENTER && pick >= 0) { FbMenu.press(); rows.get(pick).run.run(); return true; }
        if (key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        return false;
    }
}
