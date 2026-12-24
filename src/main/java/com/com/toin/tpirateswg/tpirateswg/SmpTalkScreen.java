package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Fala na placa de baixo, letra por letra, e as respostas a direita. */
final class SmpTalkScreen extends Screen {
    private static final int BRASS = 0xDCA84B, CREAM = 0xEBE5D8, MUTED = 0x93A3B2;
    private SmpTalk.Say say;
    private float shown, age, answers;
    private int length, chosen = -1, picked = -1, wait;
    private final float[] hover = new float[12];

    SmpTalkScreen(SmpTalk.Say say) { super(Component.literal("Conversa")); say(say); }

    void say(SmpTalk.Say s) {
        say = s;
        length = s.text().getString().length();
        shown = 0;
        answers = 0;
        picked = -1;
        chosen = -1;
        wait = 0;
    }

    float speaking() { return shown < length ? 1 : Math.max(0, 1 - answers / 8); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) { }
    @Override public void onClose() { SmpTalkClient.close(true); }

    @Override public void tick() {
        age++;
        if (age < 9) return;
        if (shown < length) {
            int from = (int) shown;
            var text = say.text().getString();
            char c = text.charAt(Math.min(from, length - 1));
            // Respira na pontuacao, como quem fala.
            shown = Math.min(length, shown + (c == '.' || c == '?' || c == '!' ? .5f : c == ',' ? .8f : 2.1f));
            if (age % 2 == 0 && Character.isLetter(c) && SmpTalkClient.npc() != null)
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), SmpTalk.pitch(SmpTalkClient.npc()) * (.55f + .16f * (Character.toLowerCase(c) * 7 % 5) / 4f), .10f));
        } else answers++;
        if (picked >= 0 && ++wait == 3) SmpTalkClient.send(say.choices().get(picked).id().isEmpty() ? "fim" : say.choices().get(picked).id());
        if (wait == 60) { picked = -1; wait = 0; }
    }

    private int columnX() { return width - buttonW() - 14; }
    private int buttonW() { int need = 0; for (var c : say.choices()) need = Math.max(need, font.width(c.label()) + 48); return Math.min(Math.max(need, 196), width * 46 / 100); }
    private int rowY(int i) { int n = say.choices().size(); return Math.round(height * .47f - n * 12.5f) + i * 25; }

    private int at(double mx, double my) {
        if (answers < 3) return -1;
        for (int i = 0; i < say.choices().size(); i++) if (mx >= columnX() && mx < columnX() + buttonW() && my >= rowY(i) && my < rowY(i) + 22) return i;
        return -1;
    }

    private void choose(int i) {
        if (i < 0 || i >= say.choices().size() || picked >= 0) return;
        picked = i;
        wait = 0;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.1f, .3f));
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (shown < length) { shown = length; return true; }
        choose(at(mx, my));
        return true;
    }

    @Override public void mouseMoved(double mx, double my) { int i = at(mx, my); if (i >= 0) focus(i); }

    private void focus(int i) {
        if (i != chosen) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 1.5f, .12f));
        chosen = i;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        int n = say.choices().size();
        if (key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        if (shown < length && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_E)) { shown = length; return true; }
        if (n == 0 || shown < length) return true;
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S) { focus(Math.floorMod(chosen + 1, n)); return true; }
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W) { focus(chosen < 0 ? n - 1 : Math.floorMod(chosen - 1, n)); return true; }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_E) { choose(chosen); return true; }
        if (key >= GLFW.GLFW_KEY_1 && key < GLFW.GLFW_KEY_1 + n) { choose(key - GLFW.GLFW_KEY_1); return true; }
        return true;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        SmpTalkClient.letterbox(g, partial);
        SmpTalkClient.sway(Mth.clamp((mx - width / 2f) / (width / 2f), -1, 1), Mth.clamp((my - height / 2f) / (height / 2f), -1, 1));
        float in = SmpQuestHud.out((age + partial - 6) / 12);
        if (in <= .02f) return;
        int bar = Math.round(height * .085f), w = Math.min(330, Math.max(210, width * 52 / 100)), h = 74, x = 14 - Math.round((1 - in) * 20), y = height - bar - h - 6;
        if (say.choices().size() > 2) w = Math.min(w, Math.max(170, columnX() - 14 - 8));
        SmpTalkClient.nine(g, "dialogue", x, y, w, h, 180, 48, 22, 20, 22, 16, in);
        var npc = SmpTalkClient.npc();
        if (npc != null) {
            var title = SmpNpcSkins.title(npc);
            g.drawString(font, title.name(), x + 16, y + 6, SmpQuestHud.alpha(BRASS, in), false);
            g.drawString(font, title.job(), x + w - 14 - font.width(title.job()), y + 6, SmpQuestHud.alpha(MUTED, in), false);
        }
        int line = y + 24, left = (int) (shown + (shown < length ? partial * 1.5f : 0));
        for (FormattedText row : font.getSplitter().splitLines(say.text(), w - 32, Style.EMPTY)) {
            if (left <= 0) break;
            int size = row.getString().length();
            var part = left >= size ? row : font.substrByWidth(row, font.width(row.getString().substring(0, left)) + 1);
            g.drawString(font, net.minecraft.locale.Language.getInstance().getVisualOrder(part), x + 16, line, SmpQuestHud.alpha(CREAM, in), false);
            left -= size + 1;
            line += 10;
            if (line > y + h - 10) break;
        }
        answers(g, partial);
    }

    private void answers(GuiGraphics g, float partial) {
        List<SmpTalk.Choice> list = say.choices();
        int x = columnX(), w = buttonW();
        for (int i = 0; i < list.size(); i++) {
            float t = SmpQuestHud.back((shown < length ? 0 : answers + partial - i * 1.6f) / 9);
            if (t <= .02f) continue;
            boolean on = i == chosen;
            hover[i] += ((on ? 1 : 0) - hover[i]) * .25f;
            float a = Math.min(1, t) * (picked >= 0 && picked != i ? .35f : 1), press = picked == i ? 1 : 0;
            int bx = x + Math.round((1 - t) * 36 - hover[i] * 5 + press * 2), y = rowY(i);
            SmpTalkClient.nine(g, on || press > 0 ? "btn_steel_hover" : "btn_steel", bx, y, w, 22, 60, 19, 8, 7, 8, 7, a);
            g.setColor(1, 1, 1, a);
            g.pose().pushPose();
            g.pose().translate(bx + 13, y + 11, 0);
            float z = .82f + .2f * hover[i];
            g.pose().scale(z, z, 1);
            g.renderItem(list.get(i).icon(), -8, -8);
            g.pose().popPose();
            g.setColor(1, 1, 1, 1);
            var label = list.get(i).label();
            g.drawString(font, font.plainSubstrByWidth(label, w - 44), bx + 27, y + 7, SmpQuestHud.alpha(on ? 0xFFF1C9 : CREAM, a), true);
            g.drawString(font, String.valueOf(i + 1), bx + w - 13, y + 7, SmpQuestHud.alpha(MUTED, a * .8f), true);
        }
    }
}
