package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Path;
import com.com.toin.tpirateswg.tpirateswg.FbPerson.Title;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** O livro do horizonte: o sol sobe sobre o mar conforme a pessoa cresce, e cada caminho e uma estrela. */
final class FbBookScreen extends Screen {
    private static final String[] TABS = {"Horizonte", "Funções", "História", "Bando", "Diário"};
    static final int[] COLORS = {0xA8322E, 0x2E5E8C, 0x3E7A4A, 0x5B3A7A, 0x20242E, 0xC98A2B, 0x2F8A8A, 0xD8D2C2};
    static final String[] SIGNS = {"caveira", "estrela", "f_timoneiro", "f_navegador", "f_guerreiro", "f_artilheiro", "f_mergulhador", "f_ladrao"};
    private static CompoundTag data = new CompoundTag();
    private static int tab;

    private float age, turned = 99, left, top;
    private int flip = 1, page, color, sign;
    private EditBox name;
    /** Areas clicaveis do quadro atual. */
    private record Hot(float x, float y, float w, float h, Runnable run) {}
    private final List<Hot> hots = new ArrayList<>();
    private Component tip;

    FbBookScreen() { super(Component.literal("Livro do horizonte")); }

    static void fill(CompoundTag t) { data = t; }

    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}

    @Override protected void init() {
        left = (width - 300) / 2f;
        top = (height - 190) / 2f + 4;
        String old = name == null ? "" : name.getValue();
        name = new EditBox(font, (int) left + 24, (int) top + 58, 112, 14, Component.literal("Nome do bando"));
        name.setMaxLength(24);
        name.setValue(old);
        name.setBordered(false);
        name.setTextColor(0xFF000000 | FbDraw.INK);
        name.setTextShadow(false);
        name.setHint(Component.literal("Nome do bando").withColor(0xA08868));
        addWidget(name);
        if (age == 0) FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, .7f, 1);
    }

    private void open(int n) {
        if (n == tab && page == 0) return;
        flip = n > tab ? 1 : -1;
        tab = n; page = 0; turned = 0;
        FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, .9f + (float) Math.random() * .2f, 1);
    }

    private void leaf(int by, int pages) { int n = Mth.clamp(page + by, 0, pages - 1); if (n != page) { flip = by; page = n; turned = 0; FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, 1.1f, 1); } }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        turned += partial;
        hots.clear();
        tip = null;
        float in = SmpQuestHud.out(age / 9);
        g.fill(0, 0, width, height, SmpQuestHud.alpha(0x05070C, .6f * in));
        FbDraw.image(g, "vinheta", 0, 0, width, height, 0, .7f * in);
        var p = g.pose();
        p.pushPose();
        p.translate(0, 26 * (1 - in), 0);
        // Fitas saem de tras do livro.
        for (int i = 0; i < TABS.length; i++) {
            float x = left + 28 + i * 50, out = tab == i ? 27 : FbDraw.over(mx, my, x, top - 16, 46, 18) ? 25 : 23;
            FbDraw.image(g, "fita_" + i, x, top + 6 - out, 46, 40, 0xFFFFFF, in);
            FbDraw.fit(g, TABS[i], FbDraw.PIRATE, x + 21, top + 9 - out, .8f, 42, FbDraw.CREAM, in, true);
            int n = i;
            hots.add(new Hot(x, top - 16, 46, 20, () -> open(n)));
        }
        FbDraw.image(g, "livro", left, top, 300, 190, 0xFFFFFF, in);
        switch (tab) { case 0 -> horizon(g, mx, my); case 1 -> roles(g); case 2 -> story(g, mx, my); case 3 -> crew(g, mx, my, partial); default -> diary(g, mx, my); }
        name.visible = tab == 3 && !data.contains("bando");
        if (!name.visible) name.setFocused(false);
        // Folha virando.
        if (turned < 9) {
            float k = turned / 9, a = FbDraw.ease(k), x0 = left + 150, w = 136 * Mth.cos(a * Mth.PI) * flip;
            float lx = Math.min(x0, x0 + w), rx = Math.max(x0, x0 + w);
            FbDraw.rect(g, lx, top + 8 - 5 * Mth.sin(a * Mth.PI), rx, top + 182 - 5 * Mth.sin(a * Mth.PI), SmpQuestHud.alpha(0xE9D6AC, 1));
            FbDraw.rect(g, w > 0 ? rx - 7 : lx, top + 8 - 5 * Mth.sin(a * Mth.PI), w > 0 ? rx : lx + 7, top + 182 - 5 * Mth.sin(a * Mth.PI), SmpQuestHud.alpha(0x6A4A2A, .25f));
        }
        p.popPose();
        if (tip != null) g.renderTooltip(font, font.split(tip, 180), mx, my);
    }

    private float lx() { return left + 20; }
    private float rx() { return left + 164; }
    private void head(GuiGraphics g, String s, float x) { FbDraw.fit(g, s, FbDraw.PIRATE, x + 58, top + 15, 1.35f, 114, FbDraw.INK, 1, false); FbDraw.rect(g, x + 14, top + 30, x + 102, top + 30.6f, SmpQuestHud.alpha(FbDraw.SEPIA, .55f)); }

    private void button(GuiGraphics g, String s, float x, float y, float w, int mx, int my, Runnable run) {
        boolean hot = FbDraw.over(mx, my, x, y, w, 14);
        FbDraw.rect(g, x, y, x + w, y + 14, SmpQuestHud.alpha(FbDraw.SEPIA, hot ? .34f : .18f));
        FbDraw.rect(g, x, y + 13.3f, x + w, y + 14, SmpQuestHud.alpha(FbDraw.INK, .6f));
        FbDraw.fit(g, s, FbDraw.PIRATE, x + w / 2, y + 2, 1, w - 4, hot ? FbDraw.RED : FbDraw.INK, 1, false);
        hots.add(new Hot(x, y, w, 14, () -> { FbDraw.sound(SoundEvents.UI_BUTTON_CLICK.value(), 1, .4f); run.run(); }));
    }

    // ---- Horizonte ---------------------------------------------------------------------------------------

    private void horizon(GuiGraphics g, int mx, int my) {
        var me = FbPerson.mine;
        var title = me.title();
        float x = lx(), y = top + 15, w = 116, h = 92, now = FbClient.clock() + age % 1;
        // 0 na noite do naufrago, 1 com o sol inteiro no alto.
        double total = me.total();
        int o = title.ordinal();
        double to = o + 1 < Title.values().length ? Title.values()[o + 1].need : title.need + 1400;
        float sun = (float) Math.min(1, (o + Math.min(1, (total - title.need) / (to - title.need))) / 6);
        sun *= FbDraw.ease((age - 4) / 40);
        float sea = y + h * .66f, sy = sea + 13 - sun * 62, cx = x + w / 2;
        int skyTop = tone(sun, 0x070B1C, 0x1E2C58, 0x3E78B4), skyLow = tone(sun, 0x141C3A, 0xE0794A, 0xF6D898), water = tone(sun, 0x0A1226, 0x3A4468, 0x2C7E9A);
        FbDraw.rect(g, x - 2, y - 2, x + w + 2, y + h + 2, 0xFF4A2E1E);
        FbDraw.rect(g, x - 1, y - 1, x + w + 1, y + h + 1, 0xFFC79A54);
        g.enableScissor((int) x, (int) y, (int) (x + w), (int) (y + h));
        int bands = 24;
        for (int i = 0; i < bands; i++) FbDraw.rect(g, x, y + (sea - y) * i / bands, x + w, y + (sea - y) * (i + 1) / bands + .2f, 0xFF000000 | FbFx.mix(skyTop, skyLow, (float) Math.pow(i / (bands - 1f), 1.5)));
        for (int i = 0; i < 34; i++) { float a = (1 - sun * 1.5f) * (.4f + .4f * Mth.sin(now * .08f + i * 2)); if (a > .03f) { float px = x + (i * 7919 % 997) / 997f * w, py = y + (i * 6271 % 991) / 991f * h * .5f; FbDraw.rect(g, px, py, px + .6f, py + .6f, SmpQuestHud.alpha(0xFFF4DC, a)); } }
        FbDraw.glow(g, cx, sy, 40, tone(sun, 0xB06A48, 0xFFB060, 0xFFF0C0), .5f + .3f * sun);
        FbDraw.ring(g, cx, sy, 11, 0xFF000000 | tone(sun, 0xC8603A, 0xFFC060, 0xFFF6D0));
        FbDraw.ring(g, cx, sy, 8.5f, 0xFF000000 | tone(sun, 0xDC7A48, 0xFFD890, 0xFFFFF0));
        for (int i = 0; i < 16; i++) FbDraw.rect(g, x, sea + i * (y + h - sea) / 16, x + w, sea + (i + 1) * (y + h - sea) / 16 + .2f, 0xFF000000 | FbFx.mix(FbFx.mix(water, skyLow, .3f), FbFx.mix(water, 0x040810, .45f), i / 15f));
        for (int i = 0; i < 14; i++) { float yy = sea + 1 + i * 2.2f, ww = (4 + i * 1.7f) * (.7f + .3f * Mth.sin(now * .11f + i * 1.9f)); FbDraw.rect(g, cx - ww + Mth.sin(now * .05f + i), yy, cx + ww, yy + .8f, SmpQuestHud.alpha(tone(sun, 0xD08050, 0xFFC880, 0xFFF4C8), (.25f + .5f * sun) * (1 - i / 16f))); }
        // O navio cresce com o nome: do bote ao veleiro.
        ship(g, x + 26 + 3 * Mth.sin(now * .02f), sea + 7 + .7f * Mth.sin(now * .07f), .55f + o * .11f, o, FbFx.mix(0x05070E, 0x2A1C18, sun));
        g.disableScissor();
        // Embaixo do quadro: rosto, nome e titulo.
        var mc = minecraft;
        FbDraw.rect(g, x - 1, y + h + 7, x + 25, y + h + 33, 0xFF4A2E1E);
        FbDraw.face(g, mc.player.getSkin().texture(), x, y + h + 8, 24);
        FbDraw.text(g, mc.player.getGameProfile().getName(), FbDraw.BOOK, x + 30, y + h + 8, Math.min(1, 84f / FbDraw.width(mc.player.getGameProfile().getName(), FbDraw.BOOK)), FbDraw.INK, 1, false);
        FbDraw.text(g, title.label, FbDraw.PIRATE, x + 30, y + h + 19, 1.25f, FbDraw.RED, 1, false);
        FbClient.lives(g, x + 31, y + h + 46, me.lives(), 1);
        FbDraw.text(g, me.lives() == 1 ? "1 vida" : me.lives() + " vidas", FbDraw.SLANT, x + 68, y + h + 45, .95f, FbDraw.SEPIA, 1, false);
        if (FbDraw.over(mx, my, x, y + h + 40, 100, 16)) tip = Component.literal("Cada vela é uma vida. Sem nenhuma, você vira fantasma até alguém usar a Âncora da Alma no seu corpo.");
        if (me.bounty() > 0) { FbDraw.text(g, "Procurado: " + FbMoney.text(me.bounty()), FbDraw.BOOK, x, y + h + 60, .85f, FbDraw.RED, 1, false); }
        // Pagina direita: os sete caminhos.
        head(g, "Sete caminhos", rx());
        float yy = top + 36;
        for (var path : Path.values()) {
            int n = FbHorizon.star(me.path(path));
            FbDraw.image(g, "estrela", rx(), yy + 1, 13, 13, n > 0 ? FbFx.mix(0x9A7A52, FbFx.mix(path.color, 0x2A1810, .15f), .4f + n * .12f) : 0xB79E78, n > 0 ? 1 : .7f);
            FbDraw.text(g, path.label, FbDraw.PIRATE, rx() + 17, yy - 1, .88f, FbDraw.INK, 1, false);
            for (int i = 0; i < 5; i++) FbDraw.image(g, "estrela", rx() + 17 + i * 8, yy + 11.5f, 6, 6, i < n ? FbFx.mix(path.color, 0x2A1810, .25f) : 0xB79E78, i < n ? 1 : .6f);
            if (FbDraw.over(mx, my, rx(), yy, 116, 18)) tip = Component.literal(path.label).withColor(path.color).append(Component.literal("\n" + path.motto + "\n").withStyle(ChatFormatting.WHITE)).append(Component.literal(HOW[path.ordinal()]).withStyle(ChatFormatting.GRAY));
            yy += 20;
        }
        FbDraw.center(g, "Só a primeira vez conta.", FbDraw.SLANT, rx() + 58, top + 177 - 2, .75f, FbDraw.SEPIA, .9f, false);
    }

    private static final String[] HOW = {
            "Cresce ao descobrir ilhas e lugares. Dá velocidade, passo alto e quedas mais leves.",
            "Cresce ao navegar por águas novas. Dá fôlego e nado mais rápido.",
            "Cresce ao vencer cada criatura e chefe pela primeira vez. Dá dano, vida e firmeza.",
            "Cresce a cada espécie nova que você pesca. Dá sorte e agilidade na água.",
            "Cresce ao criar e montar o que nunca montou. Dá alcance e mineração mais rápida.",
            "Cresce com tesouros, cadeados e furtos. Dá sorte, passo furtivo e mão leve.",
            "Cresce ao negociar com gente e portos diferentes. Baixa os preços."};

    private static int tone(float k, int a, int b, int c) { return k < .5f ? FbFx.mix(a, b, k * 2) : FbFx.mix(b, c, k * 2 - 1); }

    private static void ship(GuiGraphics g, float x, float y, float s, int grade, int c) {
        var p = g.pose();
        p.pushPose();
        p.translate(x, y, 0);
        p.scale(s, s, 1);
        int k = 0xFF000000 | c;
        for (int i = 0; i < 6; i++) FbDraw.rect(g, -14 + i * .9f, -5 + i, 13 - i * 1.3f, -4 + i, k);
        FbDraw.line(g, 11, -5, 18, -9, 1, k);
        if (grade > 0) for (int m = 0; m < Math.min(3, 1 + grade / 2); m++) {
            float mx = m == 0 ? -1 : m == 1 ? -9 : 7, mh = m == 0 ? 25 : 19;
            FbDraw.rect(g, mx - .5f, -5 - mh, mx + .5f, -5, k);
            int sails = grade >= 3 ? 3 : 2;
            for (int i = 0; i < sails; i++) { float sy = -4 - mh + 2 + i * (mh - 6) / sails, sw = 4.2f + i * 1.3f; for (int j = 0; j < 5; j++) FbDraw.rect(g, mx - sw + .3f * j, sy + j, mx + sw + (float) Math.sin(j / 4f * Math.PI) * 1.4f, sy + j + 1, k); }
            if (grade >= 4) FbDraw.rect(g, mx, -7 - mh, mx + 5, -5 - mh, k);
        }
        p.popPose();
    }

    // ---- Funcoes ------------------------------------------------------------------------------------------------

    private void roles(GuiGraphics g) {
        var me = FbPerson.mine;
        for (int i = 0; i < 2; i++) {
            float x = i == 0 ? lx() : rx();
            var r = me.role(i);
            if (r == null) { FbDraw.center(g, "Lugar vago", FbDraw.SLANT, x + 58, top + 82, 1.1f, FbDraw.SEPIA, .8f, false); FbDraw.wrap(g, "Você embarcou com uma função só.", FbDraw.BOOK, x + 6, top + 96, 104, .9f, 10, FbDraw.SEPIA, .8f, true); continue; }
            var act = FbRoles.of(r);
            FbDraw.image(g, "anel", x + 37, top + 12, 42, 42, 0xFFFFFF, 1);
            FbDraw.image(g, "f_" + r.key(), x + 45, top + 20, 26, 26, 0xFFFFFF, 1);
            FbDraw.center(g, r.label, FbDraw.PIRATE, x + 58, top + 53, 1.35f, FbDraw.INK, 1, false);
            float y = top + 72;
            for (var line : FbRoles.PASSIVE[r.ordinal()]) y = FbDraw.wrap(g, "• " + line, FbDraw.BOOK, x + 2, y, 114, .8f, 8.6f, FbDraw.INK, 1, false) + 1;
            y += 4;
            FbDraw.fit(g, act.label + "  [" + (i == 0 ? FbClient.FIRST : FbClient.SECOND).getTranslatedKeyMessage().getString() + "]", FbDraw.PIRATE, x + 58, y, 1.05f, 114, FbDraw.RED, 1, false);
            y = FbDraw.wrap(g, act.text, FbDraw.BOOK, x + 2, y + 14, 114, .8f, 8.6f, FbDraw.INK, 1, false);
        }
        var sky = data.getIntArray("previsao");
        if (sky.length > 0) {
            // O navegador le o ceu: doze horas a frente.
            float x = me.role(0) == FbPerson.Role.NAVEGADOR ? lx() : rx(), y = top + 162;
            FbDraw.text(g, "Tempo aqui", FbDraw.SLANT, x + 2, y - 9, .85f, FbDraw.SEPIA, 1, false);
            for (int i = 0; i < sky.length; i++) {
                int c = switch (sky[i]) { case 3 -> 0x4A3A6A; case 2 -> 0x4A7AA0; case 1 -> 0xA8A49A; default -> 0xD8A040; };
                FbDraw.ring(g, x + 7 + i * 9.4f, y + 5, 3.4f, 0xFF000000 | c);
                if (sky[i] >= 2) for (int k = -1; k <= 1; k++) FbDraw.line(g, x + 7 + i * 9.4f + k * 2, y + 9, x + 6 + i * 9.4f + k * 2, y + 12, .6f, 0xFF000000 | c);
            }
        }
    }

    // ---- Historia do bando principal e contratos --------------------------------------------------------------------

    private void story(GuiGraphics g, int mx, int my) {
        int cap = data.getInt("cap");
        if (cap >= FbCrew.STORY.size()) { head(g, "Fim da rota", lx()); FbDraw.wrap(g, "Não há mais nada escrito daqui para a frente. O resto é horizonte.", FbDraw.BOOK, lx(), top + 40, 114, 1, 11, FbDraw.INK, 1, false); }
        else {
            var c = FbCrew.STORY.get(cap);
            FbDraw.center(g, "Bando principal, capítulo " + (cap + 1) + " de " + FbCrew.STORY.size(), FbDraw.SLANT, lx() + 58, top + 10, .8f, FbDraw.SEPIA, 1, false);
            FbDraw.fit(g, c.nome(), FbDraw.PIRATE, lx() + 58, top + 19, 1.25f, 114, FbDraw.INK, 1, false);
            float y = FbDraw.wrap(g, c.historia(), FbDraw.BOOK, lx(), top + 37, 116, .84f, 8.6f, FbDraw.INK, 1, false) + 4;
            var done = data.getList("frentes", Tag.TAG_COMPOUND);
            for (int i = 0; i < c.frentes().size(); i++) {
                var f = c.frentes().get(i);
                int v = i < done.size() ? done.getCompound(i).getInt("v") : 0;
                boolean ok = v >= f.n();
                float y0 = y;
                FbDraw.rect(g, lx(), y + 1, lx() + 5, y + 6, SmpQuestHud.alpha(FbDraw.INK, .75f));
                if (!ok) FbDraw.rect(g, lx() + 1, y + 2, lx() + 4, y + 5, 0xFFEBD9B0); else { FbDraw.line(g, lx() - .5f, y + 2.5f, lx() + 2, y + 6, 1.4f, 0xFF3E7A3A); FbDraw.line(g, lx() + 2, y + 6, lx() + 7, y - 2, 1.4f, 0xFF3E7A3A); }
                y = FbDraw.wrap(g, f.texto() + (f.n() > 1 && !ok ? "  (" + (f.n() >= 1000 ? FbMoney.brief(v) + "/" + FbMoney.brief(f.n()) : v + "/" + f.n()) + ")" : ""), FbDraw.BOOK, lx() + 9, y, 106, .82f, 8.4f, ok ? FbDraw.SEPIA : FbDraw.INK, 1, false) + 2;
                var who = i < done.size() ? done.getCompound(i).getList("por", Tag.TAG_STRING) : new net.minecraft.nbt.ListTag();
                if (!who.isEmpty() && FbDraw.over(mx, my, lx(), y0, 116, y - y0)) { var s = new StringBuilder("Ajudaram: "); for (int k = 0; k < who.size(); k++) s.append(k > 0 ? ", " : "").append(who.getString(k)); tip = Component.literal(s.toString()); }
            }
            if (c.frentes().stream().anyMatch(f -> f.tipo().equals("entregar") || f.tipo().equals("doar"))) button(g, "Entregar o que trago", lx() + 8, top + 163, 100, mx, my, () -> FbNet.up("bando", FbNet.tag("a", "entregar")));
        }
        head(g, "Contratos", rx());
        var now = data.getCompound("contrato");
        float y = top + 36;
        if (!now.isEmpty()) {
            y = FbDraw.wrap(g, "Em andamento", FbDraw.SLANT, rx(), y, 116, .9f, 11, FbDraw.SEPIA, 1, false);
            y = contract(g, now, y);
            if (now.getString("t").equals("entregar")) { button(g, "Entregar", rx(), y + 4, 54, mx, my, () -> FbNet.up("bando", FbNet.tag("a", "entregar"))); }
            button(g, "Largar", rx() + 60, y + 4, 54, mx, my, () -> FbNet.up("bando", FbNet.tag("a", "contrato", "n", -1)));
        } else {
            y = FbDraw.wrap(g, "Recados do dia no " + data.getString("mar"), FbDraw.SLANT, rx(), y, 116, .85f, 10, FbDraw.SEPIA, 1, false) + 2;
            var list = data.getList("ofertas", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) { int n = i; y = contract(g, list.getCompound(i), y); button(g, "Aceitar", rx() + 62, y - 1, 52, mx, my, () -> FbNet.up("bando", FbNet.tag("a", "contrato", "n", n))); y += 18; }
        }
    }

    private float contract(GuiGraphics g, CompoundTag c, float y) {
        String id = c.getString("a"), text = switch (c.getString("t")) {
            case "vencer" -> "Derrotar " + FbCrew.foe(id).getString();
            case "entregar" -> "Levar " + c.getInt("n") + " de " + BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)).getDescription().getString();
            default -> "Desenterrar um tesouro";
        };
        if (c.getString("t").equals("entregar")) { g.pose().pushPose(); g.pose().translate(rx() - 1, y - 1, 0); g.pose().scale(.8f, .8f, 1); g.renderFakeItem(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))), 0, 0); g.pose().popPose(); }
        else FbDraw.image(g, c.getString("t").equals("vencer") ? "f_guerreiro" : "f_mergulhador", rx(), y, 11, 11, 0xFFFFFF, 1);
        y = Math.max(y + 9, FbDraw.wrap(g, text, FbDraw.BOOK, rx() + 14, y, 102, .85f, 8.8f, FbDraw.INK, 1, false));
        FbDraw.text(g, FbMoney.text(c.getLong("v")), FbDraw.WANTED, rx() + 14, y + 1, .7f, FbDraw.RED, 1, false);
        return y + 2;
    }

    // ---- Bando proprio -------------------------------------------------------------------------------------------------

    static void flag(GuiGraphics g, float x, float y, float w, int color, int sign, float t) {
        float h = w * .66f;
        FbDraw.rect(g, x - 2.5f, y - 3, x - .5f, y + h + 16, 0xFF4A2E1E);
        for (int i = 0; i < 24; i++) { float x0 = x + w * i / 24, dy = Mth.sin(t * .09f + i * .33f) * (i / 24f) * 2.2f, shade = .5f + .5f * Mth.sin(t * .09f + i * .33f + 1.2f); FbDraw.rect(g, x0, y + dy, x0 + w / 24 + .15f, y + h + dy, 0xFF000000 | FbFx.mix(FbFx.mix(color, 0x000000, .28f), color, shade)); }
        boolean dark = sign >= 2, light = ((color >> 16 & 255) + (color >> 8 & 255) + (color & 255)) > 480;
        FbDraw.image(g, SIGNS[sign], x + w / 2 - h * .37f, y + h * .13f, h * .74f, h * .74f, dark ? 0xFFFFFF : light ? 0x20242E : 0xF4ECDA, 1);
    }

    private void crew(GuiGraphics g, int mx, int my, float partial) {
        var c = data.getCompound("bando");
        float now = FbClient.clock() + age % 1;
        if (!data.contains("bando")) {
            head(g, "Fundar um bando", lx());
            FbDraw.wrap(g, "Sem bandeira própria, você navega com o bando principal.", FbDraw.BOOK, lx(), top + 35, 116, .8f, 8.4f, FbDraw.SEPIA, 1, false);
            FbDraw.rect(g, lx() + 2, top + 68, lx() + 114, top + 68.7f, SmpQuestHud.alpha(FbDraw.INK, .7f));
            name.setPosition((int) lx() + 4, (int) top + 58);
            name.render(g, mx, my, partial);
            for (int i = 0; i < 8; i++) {
                float x = lx() + 3 + i * 14, y = top + 76;
                int n = i;
                FbDraw.ring(g, x + 5, y + 5, color == i ? 6 : 5, 0xFF3A2218); FbDraw.ring(g, x + 5, y + 5, color == i ? 4.6f : 4.2f, 0xFF000000 | COLORS[i]);
                hots.add(new Hot(x - 1, y - 1, 13, 13, () -> color = n));
                if (sign == i) FbDraw.rect(g, x - 1, y + 27, x + 11, y + 28, 0xFF9C2F2A);
                FbDraw.image(g, SIGNS[i], x, y + 16, 10, 10, i < 2 ? FbDraw.INK : 0xFFFFFF, sign == i ? 1 : .55f);
                hots.add(new Hot(x - 1, y + 14, 13, 14, () -> sign = n));
            }
            flag(g, lx() + 36, top + 111, 50, COLORS[color], sign, now);
            button(g, "Hastear a bandeira", lx() + 10, top + 163, 96, mx, my, () -> FbNet.up("bando", FbNet.tag("a", "criar", "n", name.getValue(), "c", COLORS[color], "s", sign)));
            head(g, "No mar agora", rx());
            float y = top + 38;
            var people = data.getList("gente", Tag.TAG_STRING);
            for (int i = 0; i < Math.min(12, people.size()); i++) { person(g, people.getString(i), rx(), y); y += 11; }
            return;
        }
        FbDraw.fit(g, c.getString("nome"), FbDraw.PIRATE, lx() + 58, top + 15, 1.4f, 112, FbDraw.INK, 1, false);
        flag(g, lx() + 18, top + 40, 80, c.getInt("cor"), Math.floorMod(c.getInt("simbolo"), 8), now);
        FbDraw.wrap(g, "Quem usa a mesma bandeira não se fere e divide contratos. Com os outros, vale tudo.", FbDraw.BOOK, lx(), top + 118, 116, .85f, 9, FbDraw.SEPIA, 1, false);
        button(g, "Baixar a bandeira e sair", lx() + 4, top + 163, 108, mx, my, () -> FbNet.up("bando", FbNet.tag("a", "sair")));
        head(g, "Tripulação", rx());
        var me = minecraft.player.getUUID();
        boolean boss = c.hasUUID("capitao") && c.getUUID("capitao").equals(me);
        float y = top + 37;
        var in = new ArrayList<String>();
        for (var m : c.getList("membros", Tag.TAG_COMPOUND)) {
            var t = (CompoundTag) m;
            var id = t.getUUID("id");
            in.add(t.getString("n"));
            FbDraw.face(g, FbDraw.skin(id).texture(), rx(), y, 9);
            FbDraw.text(g, t.getString("n"), FbDraw.BOOK, rx() + 13, y + 1, .95f, FbDraw.INK, 1, false);
            if (c.hasUUID("capitao") && c.getUUID("capitao").equals(id)) FbDraw.text(g, "capitania", FbDraw.SLANT, rx() + 82, y + 1, .8f, FbDraw.RED, 1, false);
            else if (boss) { FbDraw.text(g, "tirar", FbDraw.SLANT, rx() + 95, y + 1, .85f, FbDraw.over(mx, my, rx() + 92, y, 24, 10) ? FbDraw.RED : FbDraw.SEPIA, 1, false); hots.add(new Hot(rx() + 92, y, 24, 10, () -> FbNet.up("bando", FbNet.tag("a", "expulsar", "id", id)))); }
            y += 12;
            if (y > top + 170) return;
        }
        if (!boss) return;
        y += 4;
        boolean first = true;
        var people = data.getList("gente", Tag.TAG_STRING);
        for (int i = 0; i < people.size() && y < top + 168; i++) {
            String n = people.getString(i);
            if (in.contains(n)) continue;
            if (first) { FbDraw.text(g, "Chamar", FbDraw.SLANT, rx(), y, .9f, FbDraw.SEPIA, 1, false); y += 11; first = false; }
            person(g, n, rx(), y);
            FbDraw.text(g, "convidar", FbDraw.SLANT, rx() + 82, y + 1, .85f, FbDraw.over(mx, my, rx() + 78, y, 38, 10) ? FbDraw.RED : FbDraw.SEPIA, 1, false);
            hots.add(new Hot(rx() + 78, y, 38, 10, () -> FbNet.up("bando", FbNet.tag("a", "convidar", "n", n))));
            y += 11;
        }
    }

    private void person(GuiGraphics g, String n, float x, float y) {
        var info = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(n);
        if (info == null) return;
        FbDraw.face(g, info.getSkin().texture(), x, y, 9);
        FbDraw.text(g, n, FbDraw.BOOK, x + 13, y + 1, .95f, FbDraw.INK, 1, false);
    }

    // ---- Diario -------------------------------------------------------------------------------------------------------------

    private void diary(GuiGraphics g, int mx, int my) {
        var list = FbPerson.mine.d.getList("diario", Tag.TAG_COMPOUND);
        var n = data.getIntArray("contas");
        float ly = top + 36;
        int per = 12, pages = Math.max(1, (list.size() + per - 1) / per + 1);
        int from = list.size() - 1;
        if (page == 0) {
            head(g, "Até aqui", lx());
            String[] what = {"ilhas pisadas", "lugares achados", "espécies pescadas", "criaturas vencidas", "tesouros abertos", "primeiras vezes"};
            for (int i = 0; i < what.length && i < n.length; i++) { FbDraw.text(g, String.valueOf(n[i]), FbDraw.PIRATE, lx() + 26 - FbDraw.width(String.valueOf(n[i]), FbDraw.PIRATE), ly - 2, 1, FbDraw.RED, 1, false); FbDraw.text(g, what[i], FbDraw.BOOK, lx() + 31, ly, .85f, FbDraw.INK, 1, false); ly += 13.5f; }
            powers(g, mx, my, ly + 4);
            entries(g, list, from, rx(), per / 2);
        } else { from -= per / 2 + (page - 1) * per; entries(g, list, from, lx(), per / 2); entries(g, list, from - per / 2, rx(), per / 2); }
        pages = 1 + Math.max(0, (list.size() - per / 2 + per - 1) / per);
        if (page > 0) { FbDraw.text(g, "‹", FbDraw.PIRATE, lx() - 4, top + 164, 1.8f, FbDraw.SEPIA, 1, false); hots.add(new Hot(lx() - 8, top + 160, 24, 20, () -> leaf(-1, 99))); }
        if (page < pages - 1) { int max = pages; FbDraw.text(g, "›", FbDraw.PIRATE, rx() + 110, top + 164, 1.8f, FbDraw.SEPIA, 1, false); hots.add(new Hot(rx() + 100, top + 160, 24, 20, () -> leaf(1, max))); }
    }

    private String dropping = "";

    /** Fruta, estilo e escolas de magia. Largar pede dois cliques. */
    private void powers(GuiGraphics g, int mx, int my, float y) {
        var d = FbPerson.mine.d;
        FbDraw.rect(g, lx() + 14, y - 3, lx() + 102, y - 2.5f, SmpQuestHud.alpha(FbDraw.SEPIA, .55f));
        if (!d.getString("fruta").isEmpty()) { FbDraw.fit(g, "Fruta " + FbPowers.name(d.getString("fruta")), FbDraw.PIRATE, lx() + 58, y + 6, 1.2f, 110, FbDraw.RED, 1, false); FbDraw.center(g, "Sem magia e sem estilo", FbDraw.SLANT, lx() + 58, y + 24, .85f, FbDraw.SEPIA, 1, false); return; }
        var all = new java.util.ArrayList<String>();
        if (!d.getString("estilo").isEmpty()) all.add(d.getString("estilo"));
        int styles = all.size();
        d.getList("escolas", Tag.TAG_STRING).forEach(s -> all.add(s.getAsString()));
        if (all.isEmpty()) { FbDraw.wrap(g, "Sem estilo e sem magia. Cabem três escolas, ou um estilo e duas.", FbDraw.SLANT, lx() + 4, y + 4, 108, .85f, 9, FbDraw.SEPIA, .9f, true); return; }
        for (int i = 0; i < all.size(); i++) {
            String id = all.get(i);
            float yy = y + i * 10.5f;
            boolean hot = FbDraw.over(mx, my, lx(), yy, 116, 10), sure = dropping.equals(id);
            FbDraw.text(g, i < styles ? "Estilo" : "Magia", FbDraw.SLANT, lx() + 4, yy + 1, .8f, FbDraw.SEPIA, 1, false);
            FbDraw.text(g, FbPowers.name(id), FbDraw.BOOK, lx() + 31, yy + .5f, .9f, FbDraw.INK, 1, false);
            if (hot || sure) FbDraw.text(g, sure ? "Certeza?" : "Largar", FbDraw.SLANT, lx() + 88, yy + 1, .8f, FbDraw.RED, 1, false);
            hots.add(new Hot(lx(), yy, 116, 10, () -> { if (sure) { FbNet.up("largar_poder", FbNet.tag("id", id)); dropping = ""; } else dropping = id; }));
        }
    }

    private void entries(GuiGraphics g, net.minecraft.nbt.ListTag list, int from, float x, int count) {
        float y = top + 16;
        if (list.isEmpty() && x == rx()) { FbDraw.wrap(g, "Nada escrito ainda.", FbDraw.SLANT, x, y + 30, 116, 1, 10, FbDraw.SEPIA, 1, true); return; }
        for (int i = from; i > from - count && i >= 0; i--) {
            var e = list.getCompound(i);
            var path = Path.values()[Math.clamp(e.getInt("p"), 0, 6)];
            FbDraw.image(g, "estrela", x, y, 7, 7, FbFx.mix(path.color, 0x2A1810, .25f), 1);
            FbDraw.text(g, "Dia " + e.getInt("d"), FbDraw.SLANT, x + 10, y, .85f, FbDraw.SEPIA, 1, false);
            y = Math.max(y + 24, FbDraw.wrap(g, e.getString("t"), FbDraw.BOOK, x + 10, y + 8.5f, 106, .85f, 8.6f, FbDraw.INK, 1, false) + 3);
            if (y > top + 164) break;
        }
    }

    // ---- Entrada ------------------------------------------------------------------------------------------------------------------

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (name.visible && name.mouseClicked(mx, my, button)) { setFocused(name); name.setFocused(true); return true; }
        name.setFocused(false);
        for (var h : List.copyOf(hots)) if (FbDraw.over(mx, my, h.x, h.y, h.w, h.h)) { h.run.run(); return true; }
        return false;
    }

    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { if (tab == 4) leaf(dy > 0 ? -1 : 1, 1 + Math.max(0, (FbPerson.mine.d.getList("diario", Tag.TAG_COMPOUND).size() + 5) / 12)); else open(Math.floorMod(tab + (dy > 0 ? -1 : 1), TABS.length)); return true; }

    @Override public boolean keyPressed(int code, int scan, int mod) {
        if (name.isFocused()) { if (code == 256) { name.setFocused(false); return true; } return name.keyPressed(code, scan, mod) || code != 258; }
        if (FbClient.BOOK.matches(code, scan) || minecraft.options.keyInventory.matches(code, scan)) { onClose(); return true; }
        return super.keyPressed(code, scan, mod);
    }
    @Override public boolean charTyped(char c, int mod) { return name.isFocused() && name.charTyped(c, mod); }
}
