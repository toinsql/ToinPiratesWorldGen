package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** O fim de tudo, sobre cenas gravadas dentro do jogo (FbReel): o sol nasce, cada um que derrubou a Divindade ganha seu momento e o grupo posa junto como os novos Reis dos Mares. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbKingsClient {
    private record King(UUID id, String name, Role a, Role b, int times, Doll doll) {}
    private static List<King> kings = List.of();
    private static int t = -1, wait;
    private static boolean trial;
    private static final int OPEN = 150, GROUP = 330, FADE = 50;
    /** Que pose cada funcao faz. */
    private static final class Doll extends RemotePlayer {
        private final PlayerSkin skin;
        Doll(net.minecraft.client.multiplayer.ClientLevel l, GameProfile p, PlayerSkin s) { super(l, p); skin = s; }
        @Override public PlayerSkin getSkin() { return skin; }
        @Override public boolean isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart part) { return true; }
        @Override public boolean shouldShowName() { return false; }
        @Override public boolean isSpectator() { return false; }
        @Override public boolean isCreative() { return false; }
    }

    private FbKingsClient() {}

    static boolean on() { return t >= 0; }

    static void init() {
        FbNet.onClient("reis", m -> {
            var mc = Minecraft.getInstance();
            if (mc.level == null) return;
            var l = new ArrayList<King>();
            for (var x : m.getList("q", 10)) {
                var c = (CompoundTag) x; var id = c.getUUID("id");
                var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
                Role a = c.getInt("f0") < 0 ? null : Role.values()[c.getInt("f0")], b = c.getInt("f1") < 0 ? null : Role.values()[c.getInt("f1")];
                Doll d = null;
                try { d = doll(mc, id, c.getString("n"), info == null ? FbDraw.skin(id) : info.getSkin(), a); } catch (RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] sem modelo de {} na tela final: {}", c.getString("n"), e.toString()); }
                l.add(new King(id, c.getString("n"), a, b, c.getInt("v"), d));
            }
            shut(); kings = l; trial = m.getBoolean("e"); t = 0; wait = 0;
            mc.setScreen(null);
            FbScore.kings(length());
        });
    }

    private static Doll doll(Minecraft mc, UUID id, String name, PlayerSkin skin, Role a) {
        var d = new Doll(mc.level, new GameProfile(id, name), skin);
        var real = mc.level.getPlayerByUUID(id);
        if (real != null) for (var s : EquipmentSlot.values()) if (s.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) d.setItemSlot(s, real.getItemBySlot(s).copy());
        d.setItemSlot(EquipmentSlot.HEAD, new ItemStack(FbRelics.CROWN.get()));
        var hold = a == null ? new ItemStack(Items.TRIDENT) : switch (a) {
            case ARTILHEIRO -> new ItemStack(Items.FIRE_CHARGE); case LADRAO -> new ItemStack(FbItems.PICK.get()); case GUERREIRO -> new ItemStack(Items.TRIDENT); case COZINHEIRO -> new ItemStack(Items.GOLDEN_CARROT); case MEDICO -> new ItemStack(FbItems.SHELL.get());
            case TIMONEIRO -> new ItemStack(Items.RECOVERY_COMPASS); case BARDO -> new ItemStack(FbItems.GUITAR.get()); case NAVEGADOR -> new ItemStack(Items.SPYGLASS); case MERGULHADOR -> new ItemStack(FbRelics.TRIDENT.get()); case CARPINTEIRO -> new ItemStack(Items.NETHERITE_AXE); };
        d.setItemSlot(EquipmentSlot.MAINHAND, hold);
        FbPose.act(id, "rei" + (a == null ? 2 : a.ordinal()), length(20) + 400);
        return d;
    }

    private static int each() { return kings.size() > 6 ? 72 : 104; }
    private static int length(int n) { return OPEN + n * 104 + GROUP + FADE; }
    private static int length() { return OPEN + kings.size() * each() + GROUP + FADE; }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { t = -1; kings = List.of(); shut(); }
    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (t < 0 || mc.level == null || mc.isPaused()) return;
        if (t == 0 && mc.level.dimension() != Level.OVERWORLD && ++wait < 100) return;
        t++;
        if (t == 2) FbDraw.sound(SoundEvents.TOTEM_USE, .5f, .8f);
        int k = t - OPEN;
        if (k >= 0 && k < kings.size() * each() && k % each() == 4) { FbDraw.sound(SoundEvents.BELL_RESONATE, .6f, .9f); FbDraw.sound(SoundEvents.PLAYER_LEVELUP, .7f, .6f); }
        if (k == kings.size() * each() + 10) FbDraw.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .6f, 1);
        // Agachar por um segundo pula, mas so depois da propria vez.
        if (mc.options.keyShift.isDown() && t > OPEN + kings.size() * each() + 60 && t < length() - FADE) t = length() - FADE;
        if (t > length()) { t = -1; kings = List.of(); shut(); }
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void clean(RenderGuiLayerEvent.Pre e) { if (t >= 0) e.setCanceled(true); }

    // ---- Cenas gravadas ------------------------------------------------------------------------------------------------------------

    /** Na ordem em que se revezam. A cor e a luz da cena, que tambem banha as pessoas. */
    private enum Set {
        AURORA("aurora", 0xFFFFFF, false), PROA("proa", 0xFFE2C4, false), LEME("leme", 0xFFE6D0, false), CONVES("conves", 0xFFE8D2, false), MASTRO("mastro", 0xFFE4C8, false), REIS("reis", 0xFFE2C6, true);
        final String file; final int light; final boolean loop;
        Set(String f, int l, boolean r) { file = f; light = l; loop = r; }
    }
    private static final Set[] TURN = {Set.PROA, Set.LEME, Set.CONVES, Set.MASTRO};
    /** Quanto uma cena entra por cima da outra, em ticks, e com quanta folga o arquivo dela e aberto antes. */
    private static final int BLEND = 12, READY = 30;
    /** Uma vez por corte: a mesma cena pode voltar com outra pessoa. */
    private static final java.util.Map<Integer, FbReel> REELS = new java.util.HashMap<>();

    private static void shut() { REELS.values().forEach(FbReel::close); REELS.clear(); }
    private static int cuts() { return kings.size() + 2; }
    private static Set set(int cut) { return cut == 0 ? Set.AURORA : cut > kings.size() ? Set.REIS : TURN[(cut - 1) % TURN.length]; }
    private static int begins(int cut) { return cut == 0 ? 0 : OPEN + (cut - 1) * each(); }
    private static FbReel reel(int cut) { return REELS.computeIfAbsent(cut, c -> new FbReel(set(c).file, set(c).loop)); }

    /** A cena tapa a tela inteira: o mundo por tras nao precisa ser desenhado. Volta um pouco antes do fim, para estar pronto. */
    static boolean covers() { return t > 2 && t < length() - FADE - 20 && REELS.values().stream().anyMatch(FbReel::live); }

    private static void film(GuiGraphics g, int w, int h, float now, float a) {
        int cut = 0; while (cut + 1 < cuts() && now >= begins(cut + 1)) cut++;
        int last = cut; REELS.entrySet().removeIf(e -> { if (e.getKey() >= last - (now < begins(last) + BLEND ? 1 : 0)) return false; e.getValue().close(); return true; });
        if (cut + 1 < cuts() && now > begins(cut + 1) - READY) reel(cut + 1).warm();
        float in = cut == 0 ? 1 : FbDraw.ease((now - begins(cut)) / BLEND);
        if (cut > 0 && in < 1) roll(g, w, h, cut - 1, now, a);
        if (!roll(g, w, h, cut, now, a * in) && in >= 1) FbDraw.image(g, "menu_mar", 0, 0, w, h, 0xFFFFFF, a);
        FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .3f * a);
    }
    private static boolean roll(GuiGraphics g, int w, int h, int cut, float now, float a) {
        var r = reel(cut); float age = Math.max(0, now - begins(cut));
        r.draw(g, age / 20, set(cut) == Set.REIS ? 1 + .05f * FbDraw.ease(age / GROUP) : 1, 1, a);
        return r.live() && !r.failed();
    }

    /** Sombra que so escurece o lado do texto, sem caixa. */
    private static void shade(GuiGraphics g, float x0, float x1, int h, float a) {
        // Degrade continuo, em poucas faixas emendadas, para nao aparecer risco.
        var m = g.pose().last().pose(); var b = g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui()); int n = 12;
        for (int i = 0; i < n; i++) {
            float u = i / (float) n, v = (i + 1) / (float) n, xa = x0 + (x1 - x0) * u, xb = x0 + (x1 - x0) * v; int ca = SmpQuestHud.alpha(0x060A12, soft(1 - u) * a), cb = SmpQuestHud.alpha(0x060A12, soft(1 - v) * a);
            if (xa > xb) { float x = xa; xa = xb; xb = x; int c = ca; ca = cb; cb = c; }
            b.addVertex(m, xa, 0, 0).setColor(ca); b.addVertex(m, xa, h, 0).setColor(ca); b.addVertex(m, xb, h, 0).setColor(cb); b.addVertex(m, xb, 0, 0).setColor(cb);
        }
        g.flush();
    }
    private static float soft(float k) { return k * k * (3 - 2 * k); }
    private static void fall(GuiGraphics g, int w, int h, float part, float a) { int y = (int) (h * part); g.fillGradient(0, 0, w, y, SmpQuestHud.alpha(0x060A12, a), 0); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void draw(RenderGuiEvent.Post e) {
        if (t < 0) return;
        var g = e.getGuiGraphics();
        float now = t + e.getPartialTick().getGameTimeDeltaPartialTick(true);
        int w = g.guiWidth(), h = g.guiHeight();
        float out = 1 - FbDraw.ease((now - length() + FADE) / FADE);
        g.pose().pushPose(); g.pose().translate(0, 0, 400);
        film(g, w, h, now, out);
        float intro = FbDraw.ease((now - 34) / 24) * (1 - FbDraw.ease((now - OPEN + 16) / 14));
        if (intro > 0) { FbDraw.center(g, "A Nova Era", FbDraw.PIRATE, w / 2f, h * .2f, 4.4f, 0xFFF4DC, intro, true); FbDraw.center(g, "O silêncio acabou. O mar ficou.", FbDraw.SLANT, w / 2f, h * .2f + 52, 1.3f, 0xFFF4DC, intro * FbDraw.ease((now - 58) / 22), true); }
        float k = now - OPEN;
        int i = (int) Math.floor(k / each());
        if (k >= 0 && i < kings.size()) one(g, w, h, kings.get(i), k - i * each(), i, now, out);
        if (k >= kings.size() * each()) all(g, w, h, k - kings.size() * each(), now, out);
        if (now < 26) g.fill(0, 0, w, h, SmpQuestHud.alpha(0xFFFFFF, 1 - FbDraw.ease(now / 26)));
        g.pose().popPose();
    }

    /** Sombra curta no chao, para os pes nao flutuarem. */
    private static void feet(GuiGraphics g, float x, float y, float size, float a) {
        var p = g.pose(); p.pushPose(); p.translate(x, y, 0); p.scale(1, .26f, 1);
        g.drawManaged(() -> { for (int i = 5; i >= 1; i--) FbDraw.disc(g, 0, 0, size * .1f * i, SmpQuestHud.alpha(0, .13f * a)); }); p.popPose();
    }

    private static void model(GuiGraphics g, King k, float x, float feet, float size, float turn, int light) {
        if (k.doll == null) { FbDraw.bust(g, FbDraw.skin(k.id), x - size * .5f, feet - size * 1.6f, size); return; }
        var d = k.doll;
        d.tickCount = t; d.yBodyRot = d.yBodyRotO = 180 + turn; d.setYRot(180 + turn * .6f); d.yRotO = d.getYRot(); d.yHeadRot = d.yHeadRotO = 180 + turn * .35f; d.setXRot(-6); d.xRotO = -6;
        var up = new Quaternionf().rotateZ(Mth.PI); up.mul(new Quaternionf().rotateX(-.09f));
        g.pose().pushPose();
        g.flush(); com.mojang.blaze3d.systems.RenderSystem.setShaderColor((light >> 16 & 255) / 255f, (light >> 8 & 255) / 255f, (light & 255) / 255f, 1);
        try { InventoryScreen.renderEntityInInventory(g, x, feet, size, new Vector3f(0, 0, 0), up, null, d); } catch (RuntimeException e) { FbDraw.bust(g, FbDraw.skin(k.id), x - size * .5f, feet - size * 1.6f, size); }
        g.flush(); com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1);
        g.pose().popPose();
    }

    /** Uma linha de texto comprido, com sombra. Devolve onde terminou. */
    private static float words(GuiGraphics g, String s, float x, float y, float max, float scale, float a) {
        var font = Minecraft.getInstance().font;
        for (var line : font.split(FbDraw.say(s, FbDraw.BOOK), (int) (max / scale))) { g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(scale, scale, 1); if (a > .03f) g.drawString(font, line, 0, 0, SmpQuestHud.alpha(0xF4F0E4, a), true); g.pose().popPose(); y += 10 * scale; }
        return y;
    }

    private static void one(GuiGraphics g, int w, int h, King k, float now, int i, float t, float a) {
        float in = FbDraw.ease((now - 4) / 12), go = 1 - FbDraw.ease((now - each() + 10) / 10), v = in * go * a;
        var spot = reel(i + 1).mark(0, now / 20, w, h);
        if (spot == null) spot = new float[]{w * (i % 2 == 0 ? .29f : .71f), h * .92f, h * .33f};
        boolean left = spot[0] < w / 2f;
        // A pessoa entra e sai com a cena, ja no lugar dela no conves.
        if (v > .25f) { feet(g, spot[0], spot[1], spot[2], v); model(g, k, spot[0], spot[1], spot[2], (left ? -26 : 26) + 3 * Mth.sin(t * .03f), set(i + 1).light); }
        // Janela pequena: o bloco de texto encolhe inteiro para caber.
        float fit = Math.min(1, h / 310f); shade(g, left ? w : 0, left ? w * .3f : w * .7f, h, .74f * v);
        g.pose().pushPose(); g.pose().scale(fit, fit, 1); w = Math.round(w / fit); h = Math.round(h / fit);
        float x = left ? w * .52f : w * .07f, max = w * .41f, y = h * .13f, slide = (1 - in) * (left ? 18 : -18);
        FbDraw.text(g, k.times > 1 ? "Rei dos Mares outra vez" : "Novo Rei dos Mares", FbDraw.SLANT, x + slide, y, 1.4f, 0xFFD76A, v, true);
        float s = Math.min(3.4f, max / Math.max(1, FbDraw.width(k.name, FbDraw.PIRATE)));
        FbDraw.text(g, k.name, FbDraw.PIRATE, x + slide, y + 24, s, 0xFFFFFF, v, true);
        y += 24 + s * 11 + 9;
        int n = 0;
        for (var r : new Role[]{k.a, k.b}) {
            if (r == null) continue;
            float q = v * FbDraw.ease((now - 18 - n * 10) / 12);
            FbDraw.image(g, "anel", x, y + 3, 26, 26, 0xFFFFFF, q); FbDraw.image(g, "f_" + r.key(), x + 5, y + 8, 16, 16, 0xFFFFFF, q);
            FbDraw.text(g, r.label, FbDraw.SLANT, x + 33, y - 2, 1, 0xD8CDB4, q, true);
            FbDraw.text(g, FbKings.GIFT[r.ordinal()][0], FbDraw.PIRATE, x + 33, y + 14, Math.min(1.4f, (max - 34) / FbDraw.width(FbKings.GIFT[r.ordinal()][0], FbDraw.PIRATE)), 0xFFE9B0, q, true);
            y = words(g, FbKings.GIFT[r.ordinal()][1], x + 33, y + 31, max - 34, 1, q) + 11; n++;
        }
        float q = v * FbDraw.ease((now - 40) / 12);
        FbDraw.text(g, "+10 corações, habilidades que voltam três vezes mais rápido", FbDraw.SLANT, x, y, Math.min(1, max / FbDraw.width("+10 corações, habilidades que voltam três vezes mais rápido", FbDraw.SLANT)), 0xFFF4DC, q, true);
        g.pose().popPose();
    }

    /** Lugar de cada um: a cena traz as pontas da fila da frente e da de tras. */
    private static float[] place(int row, float u, float seconds, int w, int h) {
        var r = reel(cuts() - 1); var a = r.mark(row * 2, seconds, w, h); var b = r.mark(row * 2 + 1, seconds, w, h);
        if (a == null || b == null) { a = new float[]{w * .1f, h * (row == 0 ? .93f : .84f), h * (row == 0 ? .24f : .2f)}; b = new float[]{w * .9f, a[1], a[2]}; }
        return new float[]{a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u, a[2] + (b[2] - a[2]) * u};
    }

    private static void all(GuiGraphics g, int w, int h, float now, float t, float a) {
        float in = FbDraw.ease(now / 26) * a, seconds = now / 20;
        int n = kings.size(), front = Math.min(n, n > 6 ? (n + 1) / 2 : n);
        for (int row = n > front ? 1 : 0; row >= 0; row--) {
            int from = row == 0 ? 0 : front, m = row == 0 ? front : n - front;
            var l = place(row, 0, seconds, w, h); var r = place(row, 1, seconds, w, h);
            // Ombro a ombro no meio do conves; so abre ate as pontas quando ha gente para isso.
            float span = Math.abs(r[0] - l[0]), step = m < 2 ? 0 : Math.min(span / (m - 1), l[2] * 1.12f), shrink = m < 2 ? 1 : Math.min(1, step / (l[2] * .8f));
            for (int i = 0; i < m; i++) {
                float u = .5f + (i - (m - 1) / 2f) * step / Math.max(1, span), rise = FbDraw.ease((now - 8 - i * 4) / 14);
                var s = place(row, u, seconds, w, h);
                if (rise <= .4f || a < .35f) continue;
                var k = kings.get(from + i);
                feet(g, s[0], s[1], s[2] * shrink, rise * a);
                model(g, k, s[0], s[1], s[2] * shrink, (s[0] - w / 2f) / w * -46, Set.REIS.light);
                float wide = Math.max(1, FbDraw.width(k.name, FbDraw.BOOK));
// Fila apertada: os nomes se revezam em duas alturas, para nenhum cobrir o vizinho.
                boolean tight = m > 1 && step < 62; float room = tight ? step * 1.9f : Math.max(step, 60) * .95f, off = tight && i % 2 == 1 ? 9 : 0;
                if (row == 0) FbDraw.center(g, k.name, FbDraw.BOOK, s[0], Math.min(h - (tight ? 20 : 12), s[1] + 4) + off, Math.min(tight ? .85f : 1, room / wide), 0xFFF0D0, in * rise, true);
                else FbDraw.center(g, k.name, FbDraw.BOOK, s[0], s[1] - s[2] * shrink * 2.25f - off, Math.min(tight ? .8f : .9f, room / wide), 0xFFF0D0, in * rise, true);
            }
        }
        fall(g, w, h, .42f, .5f * in);
        float s = Math.min(4.2f, w * .9f / FbDraw.width("Os Novos Reis dos Mares", FbDraw.PIRATE));
        FbDraw.center(g, n > 1 ? "Os Novos Reis dos Mares" : "O Novo Rei dos Mares", FbDraw.PIRATE, w / 2f, h * .07f - (1 - in) * 8, s, 0xFFF4DC, in, true);
        FbDraw.center(g, trial ? "Ensaio: na luta de verdade, tudo isto fica para sempre." : "O mundo afundou. Vocês o fizeram flutuar.", FbDraw.SLANT, w / 2f, h * .07f + s * 11 + 2, 1.3f, 0xFFF4DC, in * FbDraw.ease((now - 40) / 24), true);
        if (now > 90) FbDraw.text(g, "Agachar: voltar ao mar", FbDraw.SLANT, w - 8 - .9f * FbDraw.width("Agachar: voltar ao mar", FbDraw.SLANT), h - 12, .9f, 0xE0D8C0, .6f * in, true);
    }
}
