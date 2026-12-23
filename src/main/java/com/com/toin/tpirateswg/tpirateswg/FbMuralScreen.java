package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** Os cartazes de perto. */
final class FbMuralScreen extends Screen {
    private int page, focus = -1;
    private float age, zoom;
    private final float[] lift = new float[8];

    FbMuralScreen() { super(Component.literal("Procurados")); }
    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}

    private int cols() { return width >= 400 ? 4 : 3; }
    private int each() { return cols() * 2; }
    private int pages() { return Math.max(1, (FbClient.posters.size() + each() - 1) / each()); }
    private float cell() { return Math.min((width - 50) / (float) cols(), 96); }
    private float ph() { return Math.min((height - 60) / 2f - 6, (cell() - 8) * 1.413f); }
    private float x(int i) { return width / 2f + (i % cols() - (cols() - 1) / 2f) * cell(); }
    private float y(int i) { return 30 + ph() / 2 + (i / cols()) * (ph() + 7); }
    private int at(double mx, double my) { for (int i = 0; i < each(); i++) if (page * each() + i < FbClient.posters.size() && Math.abs(mx - x(i)) < ph() * .354 && Math.abs(my - y(i)) < ph() / 2) return i; return -1; }

    /** Um cartaz com altura h, centrado. */
    static void poster(GuiGraphics g, CompoundTag t, float cx, float cy, float h, float deg, float dark) {
        float w = h * 300 / 424f, u = h / 424f;
        var p = g.pose();
        p.pushPose();
        p.translate(cx, cy, 0);
        p.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(deg));
        FbDraw.rect(g, -w / 2 + 2, -h / 2 + 3, w / 2 + 3, h / 2 + 3, 0x55000000);
        FbDraw.image(g, "cartaz", -w / 2, -h / 2, w, h, 0xFFFFFF, 1);
        float size = 206 * u;
        FbDraw.bust(g, FbTiles.skin(t), -size * .5f, -h / 2 + 84 * u, size * .97f);
        FbDraw.fit(g, t.getString("n").toUpperCase(java.util.Locale.ROOT), FbDraw.WANTED, 0, -h / 2 + 328 * u, 2.5f * u, 250 * u, 0x46281C, 1, false);
        FbDraw.fit(g, FbMoney.text(t.getLong("v")), FbDraw.WANTED, 0, -h / 2 + 358 * u, 2.9f * u, 246 * u, 0x46281C, 1, false);
        if (dark > 0) FbDraw.rect(g, -w / 2, -h / 2, w / 2, h / 2, SmpQuestHud.alpha(0, dark));
        p.popPose();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        // Tabuas do mural.
        for (int i = 0, n = 0; i < height; i += 24, n++) {
            int c = FbFx.mix(0x4A2F1E, 0x5C3C26, (n * 37 % 10) / 10f);
            g.fill(0, i, width, i + 24, 0xFF000000 | c);
            g.fill(0, i, width, i + 1, 0xFF6E4A30); g.fill(0, i + 23, width, i + 24, 0xFF2A1810);
            for (int k = 0; k < 5; k++) { int y = i + 4 + k * 4, x = (n * 131 + k * 217) % Math.max(1, width); g.fill(x, y, Math.min(width, x + 40 + k * 17), y + 1, 0x22000000); }
        }
        FbDraw.image(g, "vinheta", 0, 0, width, height, 0, .9f);
        FbDraw.center(g, "Procurados", FbDraw.PIRATE, width / 2f, 7, 1.7f, FbDraw.GOLD, 1, true);
        if (FbClient.posters.isEmpty()) { FbDraw.center(g, "Nenhuma recompensa. Por enquanto.", FbDraw.SLANT, width / 2f, height / 2f, 1.3f, FbDraw.CREAM, .9f, true); return; }
        int over = focus >= 0 ? -1 : at(mx, my);
        for (int i = 0; i < each(); i++) {
            int n = page * each() + i;
            if (n >= FbClient.posters.size()) break;
            lift[i] += ((over == i ? 1 : 0) - lift[i]) * Math.min(1, .35f * partial);
            float in = FbDraw.ease((age - i * 2) / 10), lean = ((n * 53 % 9) - 4) * .8f;
            if (in <= 0) continue;
            poster(g, FbClient.posters.getCompound(n), x(i), y(i) - 12 * (1 - in), ph() * (1 + .05f * lift[i]), lean * (1 - lift[i]), .12f * (1 - lift[i]));
        }
        if (pages() > 1) { FbDraw.center(g, "‹", FbDraw.PIRATE, 16, height / 2f - 10, 2.4f, FbDraw.CREAM, page > 0 ? 1 : .3f, true); FbDraw.center(g, "›", FbDraw.PIRATE, width - 16, height / 2f - 10, 2.4f, FbDraw.CREAM, page < pages() - 1 ? 1 : .3f, true); }
        zoom += ((focus >= 0 ? 1 : 0) - zoom) * Math.min(1, .3f * partial);
        if (focus >= 0 && focus < FbClient.posters.size()) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(0, 0, width, height, SmpQuestHud.alpha(0, .72f * zoom));
            var t = FbClient.posters.getCompound(focus);
            float h = (height - 24) * (.7f + .3f * zoom);
            poster(g, t, width / 2f - 58, height / 2f, h, 0, 0);
            float x = width / 2f - 58 + h * .354f + 14;
            var title = FbPerson.Title.values()[Math.clamp(t.getInt("t"), 0, FbPerson.Title.values().length - 1)];
            FbDraw.text(g, "Conhecido como", FbDraw.SLANT, x, height / 2f - 37, .95f, FbDraw.CREAM, zoom * .8f, true);
            FbDraw.text(g, title.label, FbDraw.PIRATE, x, height / 2f - 22, 1.5f, title.color, zoom, true);
            FbDraw.text(g, "Lugar no mural", FbDraw.SLANT, x, height / 2f, .95f, FbDraw.CREAM, zoom * .8f, true);
            FbDraw.text(g, (focus + 1) + "º", FbDraw.PIRATE, x, height / 2f + 14, 1.5f, FbDraw.GOLD, zoom, true);
            g.pose().popPose();
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (focus >= 0) { focus = -1; FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, 1.2f, .7f); return true; }
        int i = at(mx, my);
        if (i >= 0) { focus = page * each() + i; zoom = 0; FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, .8f, 1); return true; }
        if (mx < 32 && page > 0 || mx > width - 32 && page < pages() - 1) { page += mx < 32 ? -1 : 1; age = 0; FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, 1, 1); return true; }
        return super.mouseClicked(mx, my, button);
    }
    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { page = Mth.clamp(page - (int) Math.signum(dy), 0, pages() - 1); return true; }
    @Override public boolean keyPressed(int code, int scan, int mod) { if (minecraft.options.keyInventory.matches(code, scan)) { onClose(); return true; } return super.keyPressed(code, scan, mod); }
}
