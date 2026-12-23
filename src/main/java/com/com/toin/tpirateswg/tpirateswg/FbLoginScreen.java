package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Pergunta a senha uma vez por computador. Depois disso a entrada e automatica. */
final class FbLoginScreen extends Screen {
    private final byte[] salt, nonce;
    private final boolean fresh;
    private final StringBuilder[] text = {new StringBuilder(), new StringBuilder()};
    private int field;
    private boolean keep = true, busy;
    private float age, shake;
    private String said = "";

    private FbLoginScreen(CompoundTag t) {
        super(Component.literal("Senha"));
        salt = t.getByteArray("s"); nonce = t.getByteArray("n"); fresh = t.getBoolean("novo");
        if (t.getBoolean("errou")) { said = "Não é essa. Tente de novo."; shake = 12; }
    }

    // ---- Chave guardada neste computador ------------------------------------------------------------------------

    private static java.nio.file.Path file() { return FbMenu.folder().resolve("chaves.json"); }
    private static JsonObject keys() { try { if (Files.exists(file())) return JsonParser.parseString(Files.readString(file())).getAsJsonObject(); } catch (IOException | RuntimeException e) { return new JsonObject(); } return new JsonObject(); }
    private static void store(byte[] salt, byte[] key) {
        var all = keys();
        String k = Base64.getEncoder().encodeToString(salt);
        if (key == null) all.remove(k); else all.addProperty(k, Base64.getEncoder().encodeToString(key));
        try { Files.createDirectories(FbMenu.folder()); Files.writeString(file(), all.toString()); } catch (IOException e) { com.mojang.logging.LogUtils.getLogger().warn("Chave nao guardada"); }
    }

    static void ask(CompoundTag t) {
        var saved = keys().get(Base64.getEncoder().encodeToString(t.getByteArray("s")));
        if (saved != null && !t.getBoolean("novo") && !t.getBoolean("errou")) { reply(Base64.getDecoder().decode(saved.getAsString()), t.getByteArray("n"), false); return; }
        if (t.getBoolean("errou")) store(t.getByteArray("s"), null);
        Minecraft.getInstance().setScreen(new FbLoginScreen(t));
    }

    static void done() { if (Minecraft.getInstance().screen instanceof FbLoginScreen) Minecraft.getInstance().setScreen(null); }

    private static void reply(byte[] key, byte[] nonce, boolean fresh) {
        var t = new CompoundTag();
        if (fresh) t.putByteArray("v", key); else t.putByteArray("r", FbLogin.answer(key, nonce));
        FbNet.up("senha", t);
    }

    // ---- Tela -------------------------------------------------------------------------------------------------------

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) { super.renderBlurredBackground(partial); }

    private float s() { return Mth.clamp(Math.min(width / 480f, height / 270f), .7f, 1.6f); }
    private float cx() { return width / 2f; }
    private float fy(int i) { return height * .44f + i * 27 * s(); }
    private float by() { return fy(fresh ? 2 : 1) + 18 * s(); }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        shake = Math.max(0, shake - partial);
        float in = FbDraw.ease(age / 10), s = s(), w = 170 * s, x = cx() - w / 2 + 3 * Mth.sin(shake * 1.7f) * shake / 12;
        renderBlurredBackground(partial);
        FbDraw.rect(g, 0, 0, width, height, SmpQuestHud.alpha(0x070B16, .78f * in));
        FbDraw.center(g, fresh ? "Escolha uma senha" : "Quem vem lá?", FbDraw.PIRATE, cx(), height * .19f, 2.3f * s, 0xFFE3A8, in, true);
        FbDraw.wrap(g, fresh ? "Ela impede que outra pessoa entre com o seu nome. Não use a mesma senha de outro lugar." : "Digite a senha que você criou neste servidor.", FbDraw.SLANT, cx() - 115 * s, height * .19f + 29 * s, (int) (230 * s), s, 11 * s, 0xE9CDAF, in, true);
        for (int i = 0; i < (fresh ? 2 : 1); i++) {
            boolean on = i == field;
            FbDraw.rect(g, x - 1, fy(i) - 1, x + w + 1, fy(i) + 19 * s, SmpQuestHud.alpha(on ? 0xE9B36A : 0x6A5444, in));
            FbDraw.rect(g, x, fy(i), x + w, fy(i) + 18 * s, SmpQuestHud.alpha(0x141420, in));
            String dots = "•".repeat(text[i].length());
            if (dots.isEmpty() && !on) FbDraw.text(g, i == 0 ? "Senha" : "De novo", FbDraw.SLANT, x + 7, fy(i) + 5 * s, s, 0x9A8670, in, false);
            else g.drawString(font, dots + (on && (int) (age / 10) % 2 == 0 ? "_" : ""), (int) x + 7, (int) (fy(i) + 5 * s), 0xFFF4E4C8, false);
        }
        FbDraw.rect(g, x, by() - 13 * s, x + 7 * s, by() - 6 * s, SmpQuestHud.alpha(0x8A6A4A, in));
        if (keep) FbDraw.rect(g, x + 1.5f * s, by() - 11.5f * s, x + 5.5f * s, by() - 7.5f * s, SmpQuestHud.alpha(0xFFD27A, in));
        FbDraw.text(g, "Lembrar neste computador", FbDraw.BOOK, x + 11 * s, by() - 13 * s, .95f * s, 0xDCC6A8, in, false);
        boolean hot = FbDraw.over(mx, my, x, by(), w, 20 * s);
        FbDraw.rect(g, x, by(), x + w, by() + 20 * s, SmpQuestHud.alpha(hot ? 0x9A5E2C : 0x6B4526, in));
        FbDraw.center(g, busy ? "Um instante..." : fresh ? "Guardar e entrar" : "Entrar", FbDraw.PIRATE, x + w / 2, by() + 5 * s, 1.2f * s, FbDraw.CREAM, in, true);
        FbDraw.center(g, "Sair do servidor", FbDraw.SLANT, cx(), by() + 28 * s, s, FbDraw.over(mx, my, cx() - 50, by() + 26 * s, 100, 13 * s) ? 0xFFD27A : 0xB9A48A, in, true);
        if (!said.isEmpty()) FbDraw.center(g, said, FbDraw.BOOK, cx(), by() + 44 * s, s, 0xF08A6A, in, true);
    }

    private void go() {
        if (busy) return;
        if (text[0].length() < 4) { fail("Use pelo menos quatro letras."); return; }
        if (fresh && !text[0].toString().contentEquals(text[1])) { fail("As duas não são iguais."); return; }
        busy = true;
        var secret = text[0].toString().toCharArray();
        CompletableFuture.supplyAsync(() -> FbLogin.derive(secret, salt)).thenAcceptAsync(k -> { if (keep) store(salt, k); reply(k, nonce, fresh); }, minecraft);
    }

    private void fail(String s) { said = s; shake = 12; FbDraw.sound(SoundEvents.VILLAGER_NO, 1, .5f); }

    @Override public boolean charTyped(char c, int mods) { if (!busy && c >= ' ' && text[field].length() < 48) text[field].append(c); return true; }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        var t = text[field];
        if (key == GLFW.GLFW_KEY_BACKSPACE && !t.isEmpty()) { if (hasControlDown()) t.setLength(0); else t.setLength(t.length() - 1); }
        else if (key == GLFW.GLFW_KEY_TAB || key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_UP) { if (fresh) field ^= 1; }
        else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { if (fresh && field == 0) field = 1; else go(); }
        else if (isPaste(key)) for (char c : minecraft.keyboardHandler.getClipboard().toCharArray()) charTyped(c, 0);
        return true;
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        float s = s(), w = 170 * s, x = cx() - w / 2;
        for (int i = 0; i < (fresh ? 2 : 1); i++) if (FbDraw.over(mx, my, x, fy(i), w, 18 * s)) field = i;
        if (FbDraw.over(mx, my, x, by() - 15 * s, w, 12 * s)) keep = !keep;
        if (FbDraw.over(mx, my, x, by(), w, 20 * s)) { FbMenu.press(); go(); }
        if (FbDraw.over(mx, my, cx() - 50, by() + 26 * s, 100, 13 * s)) { minecraft.level.disconnect(); minecraft.disconnect(); minecraft.setScreen(new FbMenuScreen()); }
        return true;
    }
}
