package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Menu de debug dos navios do autor: arrastar o .nbt, conferir em miniatura, escolher a vaga e soltar na agua. */
final class FbOwnScreen extends Screen {
    private static final String[] PLACES = {"Pequeno", "Médio", "Grande", "Oferta", "Guardado"};
    private static FbPortScreen.Hull hull;
    private static String hullId = "";
    private CompoundTag data;
    private int pick = -1, scroll;
    private float age, turn = 35, tilt = 20, zoom = 1, sure, sayAge, sending = -1;
    private boolean drag, dirty;
    private String say = "", place = "guardado", bow = "north";
    private int water = 2;
    private EditBox name, text, price;

    FbOwnScreen(CompoundTag data) { super(Component.literal("Navios do porto")); this.data = data; }

    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}
    @Override public void removed() { drop(); }
    private static void drop() { if (hull != null) hull.close(); hull = null; hullId = ""; }

    private List<CompoundTag> rows() { return data.getList("l", Tag.TAG_COMPOUND).stream().map(t -> (CompoundTag) t).toList(); }
    private CompoundTag row() { var l = rows(); return pick >= 0 && pick < l.size() ? l.get(pick) : new CompoundTag(); }
    private boolean good() { return pick >= 0 && row().getString("erro").isEmpty(); }

    // ---- Medidas ------------------------------------------------------------------------------------------------------

    private int side() { return Math.min(130, width / 4); }
    private int form() { return Math.max(150, Math.min(196, width / 3)); }
    private float left() { return side() + 14; }
    private float right() { return width - form() - 10; }
    private float line(int n) { return 34 + n * 25; }
    private int seen() { return Math.max(1, (height - 74) / 22); }

    private EditBox box(EditBox old, int n, int max, String hint) {
        var b = new EditBox(font, (int) right() + 4, (int) line(n) + 12, form() - 8, 10, Component.literal(hint));
        b.setMaxLength(max);
        b.setBordered(false);
        b.setTextColor(0xFF000000 | FbDraw.CREAM);
        if (old != null) b.setValue(old.getValue());
        b.setResponder(s -> dirty = true);
        return addWidget(b);
    }

    @Override protected void init() {
        boolean was = dirty, first = name == null;
        name = box(name, 0, 32, "Nome");
        text = box(text, 1, 160, "Frase");
        price = box(price, 2, 9, "Preço");
        price.setFilter(s -> s.chars().allMatch(Character::isDigit));
        dirty = was;
        if (first) refresh(data);
    }

    void refresh(CompoundTag t) {
        String keep = t.getString("sel").isEmpty() ? row().getString("id") : t.getString("sel");
        data = t;
        sending = -1;
        if (!t.getString("diz").isEmpty()) { say = t.getString("diz"); sayAge = 0; }
        var l = rows();
        int to = l.isEmpty() ? -1 : 0;
        for (int i = 0; i < l.size(); i++) if (l.get(i).getString("id").equals(keep)) to = i;
        pick(to);
    }

    static void hull(CompoundTag t) {
        if (!(Minecraft.getInstance().screen instanceof FbOwnScreen s) || !s.row().getString("id").equals(t.getString("id"))) return;
        drop();
        hull = new FbPortScreen.Hull(t);
        hullId = t.getString("id") + s.row().getString("m");
    }

    private void pick(int i) {
        pick = i;
        sure = 0;
        var o = row();
        boolean ok = good();
        name.setValue(o.getString("n"));
        text.setValue(o.getString("t"));
        price.setValue(ok ? "" + o.getInt("p") : "");
        for (var b : new EditBox[]{name, text, price}) { b.setVisible(ok); b.moveCursorToStart(false); }
        place = o.getString("vaga");
        bow = ok ? o.getString("proa") : "north";
        water = o.getInt("agua");
        dirty = false;
        if (!ok) drop();
        else if (!hullId.equals(o.getString("id") + o.getString("m"))) { drop(); FbNet.up("navio_casco", FbNet.tag("id", o.getString("id"))); }
        if (i >= 0) scroll = Mth.clamp(scroll, Math.max(0, i - seen() + 1), i);
    }

    private CompoundTag form(String id) {
        int cost = price.getValue().isEmpty() ? 0 : Math.min(100_000_000, Integer.parseInt(price.getValue()));
        return FbNet.tag("id", id, "titulo", name.getValue(), "texto", text.getValue(), "preco", cost, "proa", bow, "agua", water, "vaga", place);
    }

    // ---- Envio --------------------------------------------------------------------------------------------------------------

    @Override public void onFilesDrop(List<Path> files) { for (var f : files) send(f); }

    void send(Path file) {
        String n = file.getFileName().toString();
        if (!n.toLowerCase(java.util.Locale.ROOT).endsWith(".nbt")) { tell("Só aceito arquivos .nbt. Este é " + n + "."); return; }
        try {
            long size = Files.size(file);
            if (size == 0 || size > FbOwnShips.MAX) { tell(size == 0 ? "O arquivo está vazio." : "O arquivo passa de 8 MB."); return; }
            var all = Files.readAllBytes(file);
            int parts = (all.length + FbOwnShips.CHUNK - 1) / FbOwnShips.CHUNK;
            sending = 0;
            for (int i = 0; i < parts; i++) FbNet.up("navio_parte", FbNet.tag("i", i, "n", parts, "nome", n, "b", new net.minecraft.nbt.ByteArrayTag(java.util.Arrays.copyOfRange(all, i * FbOwnShips.CHUNK, Math.min(all.length, (i + 1) * FbOwnShips.CHUNK)))));
        } catch (IOException e) { tell("Não consegui abrir " + n + "."); }
    }

    private void tell(String s) { say = s; sayAge = 0; }

    /** A janela de arquivos do sistema fica em outra linha de execucao para o jogo nao parar. */
    private void browse() {
        var dir = minecraft.gameDirectory.toPath().resolve("schematics");
        String from = (Files.isDirectory(dir) ? dir : minecraft.gameDirectory.toPath()).toAbsolutePath() + java.io.File.separator;
        var t = new Thread(() -> {
            String got;
            try (var stack = MemoryStack.stackPush()) {
                var only = stack.mallocPointer(1);
                only.put(stack.UTF8("*.nbt")).flip();
                got = TinyFileDialogs.tinyfd_openFileDialog("Escolha o navio", from, only, "Navio (.nbt)", true);
            }
            if (got != null) Minecraft.getInstance().execute(() -> { if (Minecraft.getInstance().screen == this) for (String s : got.split("\\|")) send(Path.of(s)); });
        }, "tpirateswg-escolher-navio");
        t.setDaemon(true);
        t.start();
    }

    // ---- Desenho -------------------------------------------------------------------------------------------------------------

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial; sayAge += partial;
        if (!drag) turn += partial * .3f;
        sure = Math.max(0, sure - partial);
        float in = FbDraw.ease(age / 8), mid = (left() + right()) / 2;
        int half = Math.round(height * .6f);
        g.fillGradient(0, 0, width, half, SmpQuestHud.alpha(0x0B1526, .97f * in), SmpQuestHud.alpha(0x1C4258, .95f * in));
        g.fillGradient(0, half, width, height, SmpQuestHud.alpha(0x1C4258, .95f * in), SmpQuestHud.alpha(0x0A1A2A, .98f * in));
        if (hull != null) {
            hull.bow = Direction.byName(bow);
            hull.line = water;
            hull.arrow = true;
            g.flush();
            hull.draw(g.pose(), mid, height * .56f, Math.min(right() - left(), height * .95f) * zoom, turn, tilt, age, in);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        } else if (good()) FbDraw.spin(g, "anel", mid, height * .5f, 24, age * 9, FbDraw.CREAM, .7f * in);
        else {
            FbDraw.center(g, "Arraste o seu .nbt para cá", FbDraw.PIRATE, mid, height * .42f, 1.4f, FbDraw.CREAM, in, true);
            FbDraw.center(g, pick < 0 ? "ou use o botão Escolher arquivo" : row().getString("erro"), FbDraw.BOOK, mid, height * .42f + 20, 1, pick < 0 ? 0xA9C3CB : 0xF0A35C, in, true);
        }
        list(g, mx, my, in);
        if (good()) sheet(g, mx, my, partial, in);
        String s = sending >= 0 ? "Enviando..." : say;
        float a = sending >= 0 ? 1 : FbDraw.ease((260 - sayAge) / 30);
        if (!s.isEmpty() && a > .02f) {
            int w = (int) (right() - left() - 12), n = FbDraw.lines(s, FbDraw.BOOK, w);
            FbDraw.rect(g, left() + 2, 28, right() - 6, 34 + n * 10, SmpQuestHud.alpha(FbDraw.NIGHT, .75f * a * in));
            FbDraw.wrap(g, s, FbDraw.BOOK, left() + 6, 31, w, 1, 10, FbDraw.GOLD, a * in, false);
        }
        FbDraw.text(g, "Navios do porto", FbDraw.PIRATE, 10, 8, 1.2f, FbDraw.GOLD, in, true);
    }

    private void button(GuiGraphics g, String s, float x, float y, float w, float h, boolean on, int mx, int my, int rgb, float in) {
        boolean over = FbDraw.over(mx, my, x, y, w, h);
        FbDraw.rect(g, x, y, x + w, y + h, SmpQuestHud.alpha(on ? 0xA86A34 : over ? FbFx.mix(rgb, 0xFFFFFF, .18f) : rgb, .92f * in));
        FbDraw.rect(g, x, y, x + w, y + 1, SmpQuestHud.alpha(on || over ? FbDraw.GOLD : 0x5E7A84, in));
        FbDraw.fit(g, s, FbDraw.PIRATE, x + w / 2, y + (h - 9) / 2 + 1, 1, w - 4, on ? FbDraw.GOLD : FbDraw.CREAM, in, true);
    }

    private void list(GuiGraphics g, int mx, int my, float in) {
        var l = rows();
        FbDraw.rect(g, 8, 28, side() + 8, height - 38, SmpQuestHud.alpha(FbDraw.NIGHT, .55f * in));
        if (l.isEmpty()) FbDraw.wrap(g, "Nenhum navio seu ainda. Enquanto isso o porto vende os provisórios.", FbDraw.BOOK, 13, 34, side() - 10, 1, 10, 0xA9C3CB, in, false);
        for (int k = 0; k < seen() && k + scroll < l.size(); k++) {
            var o = l.get(k + scroll);
            float y = 31 + k * 22;
            boolean on = k + scroll == pick, over = FbDraw.over(mx, my, 10, y, side() - 4, 20), bad = !o.getString("erro").isEmpty();
            if (on || over) FbDraw.rect(g, 10, y, side() + 6, y + 20, SmpQuestHud.alpha(on ? 0x6B4526 : 0x24556B, .8f * in));
            String n = o.getString("n");
            FbDraw.text(g, n, FbDraw.PIRATE, 14, y + 2, Math.min(1, (side() - 12f) / Math.max(1, FbDraw.width(n, FbDraw.PIRATE))), on ? FbDraw.GOLD : FbDraw.CREAM, in, true);
            FbDraw.text(g, bad ? "com problema" : PLACES[Math.max(0, FbOwnShips.PLACES.indexOf(o.getString("vaga")))], FbDraw.SLANT, 14, y + 12, .75f, bad ? 0xF0A35C : 0x8FB2BC, in, false);
        }
        button(g, "Escolher arquivo", 8, height - 32, side(), 22, false, mx, my, 0x24556B, in);
    }

    private void sheet(GuiGraphics g, int mx, int my, float partial, float in) {
        var o = row();
        float x = right(), w = form();
        String[] tags = {"Nome", "Frase do vendedor", "Preço em Rerís"};
        for (int i = 0; i < 3; i++) {
            FbDraw.text(g, tags[i], FbDraw.SLANT, x, line(i), .85f, 0x8FB2BC, in, true);
            FbDraw.rect(g, x, line(i) + 9, x + w, line(i) + 22, SmpQuestHud.alpha(FbDraw.NIGHT, .6f * in));
        }
        name.render(g, mx, my, partial); text.render(g, mx, my, partial); price.render(g, mx, my, partial);
        float y = line(3);
        FbDraw.text(g, "Onde vender", FbDraw.SLANT, x, y, .85f, 0x8FB2BC, in, true);
        for (int i = 0; i < 5; i++) button(g, PLACES[i], x + i * w / 5, y + 9, w / 5 - 2, 15, FbOwnShips.PLACES.get(i).equals(place), mx, my, 0x0E1C2B, in);
        y = line(4) + 2;
        FbDraw.text(g, "Proa", FbDraw.SLANT, x, y, .85f, 0x8FB2BC, in, true);
        button(g, "Girar a seta", x, y + 9, w / 2 - 3, 15, false, mx, my, 0x0E1C2B, in);
        FbDraw.text(g, "Blocos na água", FbDraw.SLANT, x + w / 2 + 2, y, .85f, 0x8FB2BC, in, true);
        button(g, "-", x + w / 2 + 2, y + 9, 18, 15, false, mx, my, 0x0E1C2B, in);
        FbDraw.center(g, "" + water, FbDraw.PIRATE, x + w * .75f + 1, y + 12, 1.1f, FbDraw.CREAM, in, true);
        button(g, "+", x + w - 18, y + 9, 18, 15, false, mx, my, 0x0E1C2B, in);
        y = line(5) + 4;
        String facts = String.format(java.util.Locale.GERMANY, "%d x %d x %d, %,d blocos, %d %s.", o.getInt("x"), o.getInt("alto"), o.getInt("z"), o.getInt("b"), o.getInt("v"), o.getInt("v") == 1 ? "vela" : "velas");
        var lacks = new java.util.ArrayList<String>();
        if (o.getInt("v") == 0) lacks.add("vela aberta na verga");
        if (o.getInt("timao") == 0) lacks.add("timão");
        if (o.getInt("leme") == 0) lacks.add(o.getInt("mancal") > 0 ? "leme (salve com ele parado)" : "leme");
        if (o.getInt("ancora") == 0) lacks.add("âncora");
        y = FbDraw.wrap(g, facts, FbDraw.BOOK, x, y, (int) w, 1, 10, FbDraw.CREAM, in, false);
        y = line(5) + 4 + FbDraw.lines(facts, FbDraw.BOOK, (int) w) * 10;
        if (!lacks.isEmpty()) { String s = "Não achei: " + String.join(", ", lacks) + "."; FbDraw.wrap(g, s, FbDraw.BOOK, x, y, (int) w, 1, 10, 0xF0C08A, in, false); y += FbDraw.lines(s, FbDraw.BOOK, (int) w) * 10; }
        if (o.getInt("faltam") > 0) FbDraw.wrap(g, "Blocos de mod que não está instalado: " + o.getString("falta") + (o.getInt("faltam") > 6 ? " e outros." : "."), FbDraw.BOOK, x, y, (int) w, 1, 10, 0xF0825C, in, false);
        float third = w / 3, b = height - 32;
        button(g, "Testar na água", x, b - 26, w, 22, false, mx, my, 0x2C6B52, in);
        button(g, dirty ? "Salvar *" : "Salvar", x, b, third * 2 - 3, 22, dirty, mx, my, 0x6B4526, in);
        button(g, sure > 0 ? "Certeza?" : "Tirar", x + third * 2, b, third, 22, false, mx, my, sure > 0 ? 0x9C2F2A : 0x3A2A2C, in);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (FbDraw.over(mx, my, 8, height - 32, side(), 22)) { click(); browse(); return true; }
        if (FbDraw.over(mx, my, 8, 28, side(), height - 66)) {
            int k = (int) ((my - 31) / 22) + scroll;
            if (k >= 0 && k < rows().size() && k != pick) { click(); pick(k); }
            return true;
        }
        if (mx < right()) { drag = true; setFocused(null); return true; }
        if (!good()) return true;
        float x = right(), w = form(), third = w / 3, b = height - 32;
        for (var e : new EditBox[]{name, text, price}) if (FbDraw.over(mx, my, x, e.getY() - 3, w, 13)) { setFocused(e); e.mouseClicked(Math.max(mx, e.getX()), e.getY() + 2, button); return true; }
        setFocused(null);
        for (int i = 0; i < 5; i++) if (FbDraw.over(mx, my, x + i * w / 5, line(3) + 9, w / 5 - 2, 15)) { click(); place = FbOwnShips.PLACES.get(i); dirty = true; return true; }
        float y = line(4) + 11;
        if (FbDraw.over(mx, my, x, y, w / 2 - 3, 15)) { click(); bow = Direction.byName(bow).getClockWise().getName(); dirty = true; return true; }
        if (FbDraw.over(mx, my, x + w / 2 + 2, y, 18, 15)) { click(); water = Math.max(0, water - 1); dirty = true; return true; }
        if (FbDraw.over(mx, my, x + w - 18, y, 18, 15)) { click(); water = Math.min(60, water + 1); dirty = true; return true; }
        if (FbDraw.over(mx, my, x, b - 26, w, 22)) { click(); test(); return true; }
        if (FbDraw.over(mx, my, x, b, third * 2 - 3, 22)) { click(); store(); return true; }
        if (FbDraw.over(mx, my, x + third * 2, b, third, 22)) {
            click();
            if (sure <= 0) sure = 70; else { sure = 0; FbNet.up("navio_apaga", FbNet.tag("id", row().getString("id"))); }
        }
        return true;
    }

    void sell(String where) { place = where; dirty = true; }
    void store() { FbNet.up("navio_salva", form(row().getString("id"))); }
    void test() { FbNet.up("navio_testa", form(row().getString("id"))); }
    private static void click() { FbDraw.sound(SoundEvents.UI_BUTTON_CLICK.value(), 1, .4f); }

    @Override public boolean mouseReleased(double mx, double my, int button) { drag = false; return true; }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) { if (drag) { turn += (float) dx * .8f; tilt = Mth.clamp(tilt + (float) dy * .5f, -15, 80); } return true; }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mx < left()) scroll = Mth.clamp(scroll - (int) Math.signum(sy), 0, Math.max(0, rows().size() - seen()));
        else zoom = Mth.clamp(zoom + (float) sy * .1f, .4f, 3);
        return true;
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ENTER && good()) { store(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
