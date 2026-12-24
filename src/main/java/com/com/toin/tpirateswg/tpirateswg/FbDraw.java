package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Tracos comuns de todas as telas do FLOODBORN: letras, papel, rostos e brilho. */
final class FbDraw {
    static final int INK = 0x3A2218, SEPIA = 0x7A5636, RED = 0x9C2F2A, GOLD = 0xF2C75C, CREAM = 0xF5E6C4, NIGHT = 0x0B1220;
    static final Style PIRATE = font("pirata"), BOOK = font("livro"), SLANT = font("italico"), WANTED = font("cartaz");

    private FbDraw() {}

    private static Style font(String id) { return Style.EMPTY.withFont(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id)); }
    static ResourceLocation art(String name) { return ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/gui/fb/" + name + ".png"); }
    static Component say(String s, Style style) { return Component.literal(s).withStyle(style); }
    static int width(String s, Style style) { return Minecraft.getInstance().font.width(say(s, style)); }

    static void text(GuiGraphics g, String s, Style style, float x, float y, float scale, int rgb, float a, boolean shadow) {
        if (a < .03f || s.isEmpty()) return;
        var p = g.pose();
        p.pushPose();
        p.translate(x, y, 0);
        p.scale(scale, scale, 1);
        g.drawString(Minecraft.getInstance().font, say(s, style), 0, 0, SmpQuestHud.alpha(rgb, a), shadow);
        p.popPose();
    }

    static void center(GuiGraphics g, String s, Style style, float x, float y, float scale, int rgb, float a, boolean shadow) { text(g, s, style, x - width(s, style) * scale / 2f, y, scale, rgb, a, shadow); }

    /** Diminui para caber. */
    static void fit(GuiGraphics g, String s, Style style, float x, float y, float scale, float max, int rgb, float a, boolean shadow) { center(g, s, style, x, y, Math.min(scale, max / Math.max(1, width(s, style))), rgb, a, shadow); }

    static int lines(String s, Style style, int w) { return Minecraft.getInstance().font.split(say(s, style), w).size(); }

    /** Texto quebrado em linhas. Devolve onde terminou. */
    static float wrap(GuiGraphics g, String s, Style style, float x, float y, int w, float scale, float step, int rgb, float a, boolean center) {
        List<FormattedCharSequence> out = Minecraft.getInstance().font.split(say(s, style), (int) (w / scale));
        var p = g.pose();
        for (var line : out) {
            p.pushPose();
            p.translate(center ? x + (w - Minecraft.getInstance().font.width(line) * scale) / 2f : x, y, 0);
            p.scale(scale, scale, 1);
            g.drawString(Minecraft.getInstance().font, line, 0, 0, SmpQuestHud.alpha(rgb, a), false);
            p.popPose();
            y += step;
        }
        return y;
    }

    static void image(GuiGraphics g, String name, float x, float y, float w, float h, int rgb, float a) { image(g, art(name), x, y, w, h, rgb, a); }

    static void image(GuiGraphics g, ResourceLocation tex, float x, float y, float w, float h, int rgb, float a) {
        if (a < .01f) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, a);
        var p = g.pose();
        p.pushPose();
        p.translate(x, y, 0);
        p.scale(w / 256f, h / 256f, 1);
        g.blit(tex, 0, 0, 0, 0, 256, 256, 256, 256);
        p.popPose();
        g.setColor(1, 1, 1, 1);
    }

    static void spin(GuiGraphics g, String name, float cx, float cy, float size, float deg, int rgb, float a) {
        var p = g.pose();
        p.pushPose();
        p.translate(cx, cy, 0);
        p.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(deg));
        image(g, name, -size / 2, -size / 2, size, size, rgb, a);
        p.popPose();
    }

    /** Clarao redondo: a vinheta ao contrario. */
    static void glow(GuiGraphics g, float cx, float cy, float r, int rgb, float a) {
        if (a < .006f) return;
        // Tudo num envio so: cada tira solta custava uma chamada inteira de video, e o clarao tem centenas delas.
        g.drawManaged(() -> { for (int i = 6; i >= 1; i--) { float k = r * i / 6f; ring(g, cx, cy, k, SmpQuestHud.alpha(rgb, 1) & 0xFFFFFF | Math.max(1, (int) (a * 255 * (7 - i) / 22)) << 24); } });
    }

    /** Disco cheio, desenhado em faixas finas. */
    static void disc(GuiGraphics g, float cx, float cy, float r, int argb) { g.drawManaged(() -> ring(g, cx, cy, r, argb)); }

    private static void ring(GuiGraphics g, float cx, float cy, float r, int argb) {
        var p = g.pose();
        p.pushPose();
        p.translate(cx, cy, 0);
        p.scale(.25f, .25f, 1);
        int n = (int) (r * 4);
        for (int y = -n; y < n; y += 2) { int w = (int) Math.sqrt(Math.max(0, n * (double) n - (y + 1.0) * (y + 1))); if (w > 0) g.fill(-w, y, w, y + 2, argb); }
        p.popPose();
    }

    static void bar(GuiGraphics g, float x, float y, float w, float h, float k, int rgb, float a) {
        rect(g, x - 1, y - 1, x + w + 1, y + h + 1, SmpQuestHud.alpha(0x120C10, a * .85f));
        rect(g, x, y, x + w * Mth.clamp(k, 0, 1), y + h, SmpQuestHud.alpha(rgb, a));
        rect(g, x, y, x + w * Mth.clamp(k, 0, 1), y + h * .4f, SmpQuestHud.alpha(0xFFFFFF, a * .22f));
    }

    static void rect(GuiGraphics g, float x0, float y0, float x1, float y1, int argb) {
        var p = g.pose();
        p.pushPose();
        p.scale(.125f, .125f, 1);
        g.fill(Math.round(x0 * 8), Math.round(y0 * 8), Math.round(x1 * 8), Math.round(y1 * 8), argb);
        p.popPose();
    }

    static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float w, int argb) {
        var p = g.pose();
        p.pushPose();
        p.translate(x0, y0, 0);
        p.mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(y1 - y0, x1 - x0)));
        rect(g, 0, -w / 2, (float) Math.hypot(x1 - x0, y1 - y0), w / 2, argb);
        p.popPose();
    }

    static void face(GuiGraphics g, ResourceLocation skin, float x, float y, float size) {
        var p = g.pose();
        p.pushPose();
        p.translate(x, y, 0);
        p.scale(size / 8f, size / 8f, 1);
        RenderSystem.enableBlend();
        g.blit(skin, 0, 0, 8, 8, 8, 8, 64, 64);
        p.translate(-.25, -.25, 0);
        p.scale(8.5f / 8, 8.5f / 8, 1);
        g.blit(skin, 0, 0, 40, 8, 8, 8, 64, 64);
        p.popPose();
    }

    /** Cabeca e ombros, como a foto de um cartaz. */
    static void bust(GuiGraphics g, PlayerSkin skin, float x, float y, float size) {
        var t = skin.texture();
        boolean slim = skin.model() == PlayerSkin.Model.SLIM;
        float u = size / 13f;
        var p = g.pose();
        p.pushPose();
        p.translate(x, y, 0);
        p.scale(u, u, 1);
        RenderSystem.enableBlend();
        int aw = slim ? 3 : 4;
        g.setColor(.86f, .84f, .82f, 1);
        g.blit(t, 3, 9, 20, 20, 8, 5, 64, 64);
        g.blit(t, 3 - aw, 9, 44, 20, aw, 5, 64, 64);
        g.blit(t, 11, 9, 36, 52, aw, 5, 64, 64);
        g.blit(t, 3, 9, 20, 36, 8, 5, 64, 64);
        g.blit(t, 3 - aw, 9, 44, 36, aw, 5, 64, 64);
        g.blit(t, 11, 9, 52, 52, aw, 5, 64, 64);
        g.setColor(1, 1, 1, 1);
        p.popPose();
        face(g, t, x + u * 2.6f, y + u * .6f, u * 8.8f);
    }

    static PlayerSkin skin(UUID id) {
        var mc = Minecraft.getInstance();
        var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
        return info != null ? info.getSkin() : DefaultPlayerSkin.get(id);
    }

    static void sound(SoundEvent s, float pitch, float volume) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch, volume)); }
    static boolean over(double mx, double my, float x, float y, float w, float h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    static float ease(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
}
