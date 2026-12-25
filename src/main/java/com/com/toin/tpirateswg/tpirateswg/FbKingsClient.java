package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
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

/** O fim de tudo, sobre cenas gravadas dentro do jogo (FbReel): o sol nasce, cada um que derrubou a Divindade ganha seu momento e o grupo posa junto como os novos Reis dos Mares. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbKingsClient {
    private record King(UUID id, String name, Role a, Role b, int times, Doll doll) {}
    private static List<King> kings = List.of();
    private static int t = -1, wait;
    private static boolean trial;
    /** As cenas das pessoas acontecem no jogo, e nao no clipe gravado. Quem administra escolhe; sem onde por o navio, vale o clipe. */
    private static boolean live;
    /** O que esta escolhido no servidor agora, para o menu de pausa de quem administra. */
    static boolean ingame = true;
    private static final int OPEN = 150, GROUP = 330, FADE = 50;
    /** Que pose cada funcao faz. */
    private static final class Doll extends RemotePlayer {
        private final PlayerSkin skin;
        Doll(net.minecraft.client.multiplayer.ClientLevel l, GameProfile p, PlayerSkin s) { super(l, p); skin = s; }
        @Override public PlayerSkin getSkin() { return skin; }
        @Override public boolean isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart part) { return true; }
        @Override public boolean shouldShowName() { return false; }
        // No mundo de verdade ela so posa: nada de andar, cair ou empurrar.
        @Override public void tick() { tickCount++; }
        @Override public boolean isPushable() { return false; }
        @Override public boolean isPickable() { return false; }
        @Override public boolean isSpectator() { return false; }
        @Override public boolean isCreative() { return false; }
    }

    private FbKingsClient() {}

    static boolean on() { return t >= 0; }

    static void init() {
        FbNet.onClient("telas", m -> ingame = m.getBoolean("jogo"));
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
            shut(); FbCast.load(); kings = l; cast = choose(l); trial = m.getBoolean("e"); live = m.getBoolean("jogo"); touring = false; held = 0; tired = false; swap = -1; counted = -1; t = 0; wait = 0;
            mc.setScreen(null);
            FbScore.kings(length());
        });
    }

    static net.minecraft.client.player.AbstractClientPlayer extra(int i) { var id = UUID.nameUUIDFromBytes(("extra" + i).getBytes()); return doll(Minecraft.getInstance(), id, "extra" + i, net.minecraft.client.resources.DefaultPlayerSkin.get(id), Role.values()[i % 10]); }
    private static Doll doll(Minecraft mc, UUID id, String name, PlayerSkin skin, Role a) {
        var d = new Doll(mc.level, new GameProfile(UUID.nameUUIDFromBytes(("rei:" + id).getBytes()), name), skin);
        var real = mc.level.getPlayerByUUID(id);
        if (real != null) for (var s : EquipmentSlot.values()) if (s.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) d.setItemSlot(s, real.getItemBySlot(s).copy());
        d.setItemSlot(EquipmentSlot.HEAD, new ItemStack(FbRelics.CROWN.get()));
        var hold = a == null ? new ItemStack(Items.TRIDENT) : switch (a) {
            case ARTILHEIRO -> new ItemStack(Items.FIRE_CHARGE); case LADRAO -> new ItemStack(FbItems.PICK.get()); case GUERREIRO -> new ItemStack(Items.TRIDENT); case COZINHEIRO -> new ItemStack(Items.GOLDEN_CARROT); case MEDICO -> new ItemStack(FbItems.SHELL.get());
            case TIMONEIRO -> new ItemStack(Items.RECOVERY_COMPASS); case BARDO -> new ItemStack(FbItems.GUITAR.get()); case NAVEGADOR -> new ItemStack(Items.SPYGLASS); case MERGULHADOR -> new ItemStack(FbRelics.TRIDENT.get()); case CARPINTEIRO -> new ItemStack(Items.NETHERITE_AXE); };
        d.setItemSlot(EquipmentSlot.MAINHAND, hold);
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
        if (live) stage();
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

    /** Cada uma com seu arquivo gravado; so a do grupo repete. */
    private enum Set {
        AURORA("aurora", false), PROA("proa", false), LEME("leme", false), CANHAO("canhao", false), MASTRO("mastro", false), REIS("reis", true), FROTA("frota", true);
        final String file; final boolean loop;
        Set(String f, boolean r) { file = f; loop = r; }
    }
    private static final Set[] TURN = {Set.PROA, Set.LEME, Set.CANHAO, Set.MASTRO};
    private static Set[] cast = {};
    /** O lugar do navio que combina com a funcao; se a pessoa anterior acabou de estar la, o seguinte da roda. */
    private static Set[] choose(List<King> l) {
        var o = new Set[l.size()];
        for (int i = 0; i < o.length; i++) {
            var r = l.get(i).a;
            var s = r == null ? TURN[i % 4] : switch (r) { case TIMONEIRO, COZINHEIRO -> Set.LEME; case ARTILHEIRO, BARDO, MEDICO -> Set.CANHAO; case NAVEGADOR, GUERREIRO, MERGULHADOR -> Set.PROA; case CARPINTEIRO, LADRAO -> Set.MASTRO; };
            while (i > 0 && s == o[i - 1]) s = TURN[(java.util.Arrays.asList(TURN).indexOf(s) + 1) % 4];
            o[i] = s;
        }
        return o;
    }
    /** O que a pessoa faz com os bracos nas cenas em que esta segurando a coisa da funcao dela. */
    static String arms(Role r, String set) {
        if (r == Role.BARDO && !set.equals("leme")) return "violao";
        if (set.equals("encosto")) return r == Role.CARPINTEIRO ? "baixo" : r == Role.LADRAO ? "colo" : "cruza";
        if (!set.equals("item") || r == null) return set.equals("item") ? "ergue" : set;
        return switch (r) { case NAVEGADOR -> "luneta"; case MEDICO, COZINHEIRO, LADRAO -> "colo"; case CARPINTEIRO, TIMONEIRO -> "baixo"; default -> "ergue"; };
    }
    /** Quanto uma cena entra por cima da outra, em ticks, e com quanta folga o arquivo dela e aberto antes. */
    private static final int BLEND = 12, READY = 30;
    /** Uma vez por corte: a mesma cena pode voltar com outra pessoa. */
    private static final java.util.Map<Integer, FbReel> REELS = new java.util.HashMap<>();

    private static void shut() { REELS.values().forEach(FbReel::close); REELS.clear(); FbCast.close(); FbStage.close(); }
    private static int cuts() { return kings.size() + 2; }
    private static Set set(int cut) { return cut == 0 ? Set.AURORA : cut > kings.size() ? kings.size() > 11 ? Set.FROTA : Set.REIS : cast[cut - 1]; }
    private static int begins(int cut) { return cut == 0 ? 0 : OPEN + (cut - 1) * each(); }
    private static FbReel reel(int cut) { return REELS.computeIfAbsent(cut, c -> new FbReel(set(c).file, set(c).loop)); }

    /** A cena tapa a tela inteira: o mundo por tras nao precisa ser desenhado. Volta um pouco antes do fim, para estar pronto. */
    static boolean covers() { return t > 2 && (!live || t < OPEN && !FbStage.ready()) && t < length() - FADE - 20 && REELS.values().stream().anyMatch(FbReel::live); }

    private static void film(GuiGraphics g, int w, int h, float now, float a) {
        int cut = 0; while (cut + 1 < cuts() && now >= begins(cut + 1)) cut++;
        int last = cut; REELS.entrySet().removeIf(e -> { if (e.getKey() >= last - (now < begins(last) + BLEND ? 1 : 0)) return false; e.getValue().close(); return true; });
        if ((!live || tired) && cut + 1 < cuts() && now > begins(cut + 1) - READY) reel(cut + 1).warm();
        float in = cut == 0 ? 1 : FbDraw.ease((now - begins(cut)) / BLEND);
        if (live && cut > 0) {
            // O mundo ja esta desenhado por baixo; a cena que sai vem por cima e some.
            if (now >= length() - FADE) { FbStage.last(g, w, h, a); return; }
            FbStage.glow(g, w, h, 1);
            if (now > ends(cut) - 12) FbStage.keep();
            if (in < 1) { if (cut == 1) roll(g, w, h, 0, now, 1 - in); else FbStage.last(g, w, h, 1 - in); }
            FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .3f * a); return;
        }
        // Cada cena leva junto as pessoas dela: a que sai continua inteira por baixo enquanto a outra entra por cima.
        if (cut > 0 && in < 1 && cut == swap) { if (!roll(g, w, h, cut, now, a)) FbDraw.image(g, "menu_mar", 0, 0, w, h, 0xFFFFFF, a); people(g, cut, now, a); FbStage.last(g, w, h, a * (1 - in)); FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .3f * a); return; }
        if (cut > 0 && in < 1) { roll(g, w, h, cut - 1, now, a); people(g, cut - 1, now, a); }
        if (!roll(g, w, h, cut, now, a * in) && in >= 1) FbDraw.image(g, "menu_mar", 0, 0, w, h, 0xFFFFFF, a);
        people(g, cut, now, a * in);
        FbDraw.image(g, "vinheta", 0, 0, w, h, 0, .3f * a);
    }
    private static boolean roll(GuiGraphics g, int w, int h, int cut, float now, float a) {
        var r = reel(cut); float age = Math.max(0, now - begins(cut)) + (cut == 0 ? held : 0);
        r.draw(g, age / 20, set(cut).loop ? near() + .05f * FbDraw.ease(age / GROUP) : 1, 1, a);
        return r.live() && !r.failed();
    }

    private static int ends(int cut) { return cut + 1 < cuts() ? begins(cut + 1) : length() - FADE; }
    private static int cut(float now) { int c = 0; while (c + 1 < cuts() && now >= begins(c + 1)) c++; return c; }

    // ---- Dentro do jogo ----------------------------------------------------------------------------------------------------------------

    /** O mundo volta a ser desenhado um pouco antes da primeira cena, para o navio ja estar montado quando a abertura acabar. */
    private static final int SURE = 28, WAIT = 100;
    /** Enquanto a abertura toca, a camera passa por tras em cada cena que vai aparecer, para o jogo montar o navio antes. */
    private static final List<Integer> TOUR = new java.util.ArrayList<>(); private static int stop, stayed, frames, held;
    // Cada computador mede a si mesmo: se desenhar o navio pesa, ele passa sozinho para as cenas gravadas, sem ninguem mexer em nada.
    private static final int HARD = 12; private static long since, last; private static int drawn, counted = -1, swap = -1; private static boolean tired;
    private static void count(int part) {
        long now = System.nanoTime(); if (part != counted) { counted = part; since = now; drawn = 0; }
        // Uma parada isolada (coleta de memoria, disco) nao conta como computador fraco.
        else if (now - last > 400_000_000L && drawn > 20) since += now - last - 50_000_000L;
        else drawn++;
        last = now;
    }
    /** Quadros desenhados desde que o jogo abriu, para os testes medirem. */
    static long DRAWN;
    private static float speed() { long d = last - since; return drawn < 3 || d <= 0 ? 0 : drawn * 1e9f / d; }
    private static void judge() {
        if (t < OPEN) return;
        int c = cut(t); if (c + 1 < cuts() && t == begins(c + 1) - READY - 4) com.mojang.logging.LogUtils.getLogger().warn("[floodborn] tela final: cena {} a {} quadros por segundo", set(c).file, speed());
        if (patience > 0) return; if (!tired && c + 1 < cuts() && t == begins(c + 1) - READY - 4 && counted == c && speed() < HARD) { tired = true; com.mojang.logging.LogUtils.getLogger().warn("[floodborn] tela final: {} quadros por segundo; a proxima cena vai gravada", Math.round(speed())); }
        if (tired && c > 0 && t == begins(c)) { live = false; swap = c; FbStage.clear(); }
    }
    /** So nos testes, em maquina sem placa de video: quantos tiques a abertura pode esperar o navio montar. */
    static int patience;
    private static boolean touring;
    private static void tour() {
        if (t > OPEN - SURE || !FbStage.ready()) return;
        if (!touring) { touring = true; TOUR.clear(); stop = stayed = frames = 0; var seen = new java.util.HashSet<String>(); for (int c = 1; c < cuts(); c++) if (seen.add(set(c).file)) TOUR.add(c); }
        if (stop < TOUR.size()) { stayed++; if (FbStage.built(actors(TOUR.get(stop)), stayed >= 12 && frames >= 12) && frames >= 4) { stop++; stayed = frames = 0; } }
        if (t != OPEN - SURE) return;
        // Computador fraco demora mais para montar: a abertura espera um pouco por ele.
        if (stop < TOUR.size() && held < Math.max(WAIT, patience)) { if (held % 40 == 0) com.mojang.logging.LogUtils.getLogger().warn("[floodborn] tela final: espera {} cena {}: {}", held, set(TOUR.get(stop)).file, FbStage.state(actors(TOUR.get(stop)))); held++; t--; return; }
        // Nem assim: melhor a cena gravada que um navio pela metade.
        if (stop < TOUR.size()) { live = false; FbStage.close(); }
        com.mojang.logging.LogUtils.getLogger().warn("[floodborn] tela final: navio montado em {} de {} cenas, espera {}{}", stop, TOUR.size(), held, live ? "" : "; seguem as gravadas");
    }
    /** A cena que a camera ve: antes da hora, a que esta sendo montada. */
    private static int view(float now) { return now < OPEN && stop < TOUR.size() ? TOUR.get(stop) : Math.max(1, cut(now)); }
    private static void stage() {
        // Quem acabou de voltar dos ceus ainda esta recebendo o mar: tenta algumas vezes durante a abertura.
        if (!FbStage.up() && t <= OPEN - SURE && (t + held) % 10 == 3) FbStage.raise();
        if (!FbStage.up() && t == OPEN - SURE) { if (held++ < Math.max(WAIT, patience)) t--; else live = false; }
        FbStage.tick(); if (live && FbStage.up()) tour(); if (live && FbStage.up()) judge();
        if (t == length() - FADE + 1) FbStage.clear();
    }
    private static float[] lens(float now) { int c = view(now); return FbStage.path(set(c).file, Math.max(0, now - begins(c)) / 20, set(c).loop); }
    private static boolean onStage(float now) { return live && FbStage.up() && (touring || now >= OPEN) && now < length() - FADE; }
    /** Chamado pela camera do jogo, antes de o quadro ser desenhado. */
    static SmpTalkClient.Shot shot(float partial) {
        float now = t + partial; if (t < 0 || !onStage(now)) return null;
        var c = lens(now); if (c == null) return null; return FbStage.shot(c);
    }
    @SubscribeEvent static void before(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e) {
        DRAWN++; float now = t + e.getPartialTick().getGameTimeDeltaPartialTick(true); if (t < 0 || !onStage(now)) return;
        int c = view(now); if (now < OPEN) frames++; if (now >= OPEN) count(cut(now));
        try { FbStage.light(set(c).file); FbStage.people(actors(c), kings.stream().map(King::doll).toList(), set(c).file, now); }
        catch (RuntimeException x) { live = false; FbStage.close(); com.mojang.logging.LogUtils.getLogger().warn("[floodborn] tela final dentro do jogo falhou; seguem as cenas gravadas", x); }
    }
    @SubscribeEvent(priority = EventPriority.LOW) static void fov(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov e) {
        float now = t + (float) e.getPartialTick(); if (t < 0 || !onStage(now)) return;
        // A mesma altura de cena das gravadas; em janela estreita, abre para caber a largura.
        var c = lens(now); if (c == null) return; var win = Minecraft.getInstance().getWindow(); double wide = win.getWidth() / (double) Math.max(1, win.getHeight()), v = Math.tan(Math.toRadians(c[9] / 2));
        e.setFOV(2 * Math.toDegrees(Math.atan(wide < 16 / 9d ? v * 16 / 9 / wide : v)));
    }

    private static List<FbCast.Actor> actors(int cut) {
        var l = new ArrayList<FbCast.Actor>(); int n = kings.size();
        if (cut <= n) { var k = kings.get(cut - 1); var spots = FbCast.spots(set(cut).file); if (k.doll != null && !spots.isEmpty()) l.add(new FbCast.Actor(k.doll, spots.getFirst(), arms(k.a, spots.getFirst().arms()))); }
        else {
            var spots = FbCast.spots(n <= 15 ? "foto" + n : "fotao");
            for (int i = 0; i < n && !spots.isEmpty(); i++) { var k = kings.get(i); var s = spots.get(i % spots.size()); if (k.doll != null) l.add(new FbCast.Actor(k.doll, s, arms(k.a, s.arms()))); }
        }
        return l;
    }
    /** Quem aparece nesta cena, no lugar e na pose de cada um. */
    private static void people(GuiGraphics g, int cut, float now, float a) {
        if (cut == 0) return;
        var film = reel(cut); var cam = film.view((now - begins(cut)) / 20); if (cam == null) return;
        FbCast.draw(g, set(cut).file, cam, film.crop(), actors(cut), now, now - (float) Math.floor(now), a);
    }

    /** Pouca gente: a foto chega mais perto. */
    private static float near() { int n = kings.size(); return n <= 3 ? 1.06f : 1; }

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
    private static void rise(GuiGraphics g, int w, int h, float part, float a) { g.fillGradient(0, (int) (h * (1 - part)), w, h, 0, SmpQuestHud.alpha(0x060A12, a)); }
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

    /** Uma linha de texto comprido, com sombra. Devolve onde terminou. */
    private static float words(GuiGraphics g, String s, float x, float y, float max, float scale, float a) {
        var font = Minecraft.getInstance().font;
        for (var line : font.split(FbDraw.say(s, FbDraw.BOOK), (int) (max / scale))) { g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(scale, scale, 1); if (a > .03f) g.drawString(font, line, 0, 0, SmpQuestHud.alpha(0xF4F0E4, a), true); g.pose().popPose(); y += 10 * scale; }
        return y;
    }

    private static void one(GuiGraphics g, int w, int h, King k, float now, int i, float t, float a) {
        float in = FbDraw.ease((now - 4) / 12), go = 1 - FbDraw.ease((now - each() + 10) / 10), v = in * go * a;
        var film = live ? null : reel(i + 1); var cam = live ? FbStage.path(set(i + 1).file, now / 20, false) : film.view(now / 20); var scene = set(i + 1).file; var spots = FbCast.spots(scene);
        boolean left = i % 2 == 1;
        if (cam != null && !spots.isEmpty() && k.doll != null) {
            var s = spots.getFirst(); left = FbCast.where(cam, live ? new float[]{1, 1} : film.crop(), s.x(), s.y() + 1, s.z())[0] < .5f;
        } else FbDraw.bust(g, FbDraw.skin(k.id), w * (left ? .16f : .68f), h * .4f, h * .3f);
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

    /** Foto em grupo. De uma a quinze pessoas, um arranjo para cada quantidade; ate onze, com a camera mais perto. Acima disso, as filas do elenco se completam em ordem. */
    private static void all(GuiGraphics g, int w, int h, float now, float t, float a) {
        float in = FbDraw.ease(now / 26) * a;
        int n = kings.size();
        fall(g, w, h, n > 7 ? .3f : .42f, .5f * in);
        float fit = Math.min(1, h / 330f); // janela pequena: letras menores, para nao tapar ninguem
        float s = Math.min((n > 7 ? 2.6f : 3.2f) * fit, w * .9f / FbDraw.width("Os Novos Reis dos Mares", FbDraw.PIRATE)); float top = h * (n > 7 ? .035f : .05f);
        FbDraw.center(g, n > 1 ? "Os Novos Reis dos Mares" : "O Novo Rei dos Mares", FbDraw.PIRATE, w / 2f, top - (1 - in) * 8, s, 0xFFF4DC, in, true);
        FbDraw.center(g, trial ? "Ensaio: na luta de verdade, tudo isto fica para sempre." : "O mundo afundou. Vocês o fizeram flutuar.", FbDraw.SLANT, w / 2f, top + s * 11 + 2, (n > 7 ? 1.1f : 1.3f) * fit, 0xFFF4DC, in * FbDraw.ease((now - 40) / 24), true);
        rise(g, w, h, .3f, .55f * in);
        // Legenda da foto: todos os nomes, em quantas linhas precisar.
        var font = Minecraft.getInstance().font; float size = (n > 7 ? .8f : 1) * fit; var line = String.join("  ·  ", kings.stream().map(King::name).toList());
        var rows = font.split(FbDraw.say(line, FbDraw.BOOK), (int) (w * (n > 7 ? .94f : .82f) / size)); float y = h - (n > 7 ? 15 : 12) - rows.size() * 11 * size;
        if (in > .03f) for (var r : rows) { g.pose().pushPose(); g.pose().translate(w / 2f - font.width(r) * size / 2, y, 0); g.pose().scale(size, size, 1); g.drawString(font, r, 0, 0, SmpQuestHud.alpha(0xFFF0D0, in * FbDraw.ease((now - 24) / 20)), true); g.pose().popPose(); y += 11 * size; }
        if (now > 90) FbDraw.text(g, "Agachar: voltar ao mar", FbDraw.SLANT, w - 8 - .9f * FbDraw.width("Agachar: voltar ao mar", FbDraw.SLANT), h - 12, .9f, 0xE0D8C0, .6f * in, true);
    }
}
