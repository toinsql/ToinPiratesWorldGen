package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.lwjgl.glfw.GLFW;

/** Tudo o que o FLOODBORN mostra sem abrir tela: habilidades, dinheiro, avisos, queda, titulo e estrelas. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbClient {
    private static final String GROUP = "key.categories.floodborn";
    static final KeyMapping BOOK = new KeyMapping("key.tpirateswg.livro", GLFW.GLFW_KEY_J, GROUP),
            FIRST = new KeyMapping("key.tpirateswg.habilidade_1", GLFW.GLFW_KEY_GRAVE_ACCENT, GROUP),
            SECOND = new KeyMapping("key.tpirateswg.habilidade_2", GLFW.GLFW_KEY_CAPS_LOCK, GROUP);

    private record Note(String text, int color, long born) {}
    private static final ArrayDeque<Note> NOTES = new ArrayDeque<>();
    /** Ganhos que somam enquanto aparecem. */
    private static long gain, gainShown, gainAt = -999, fame, fameNow, fameAt = -999;
    private static String gainWhy = "", fameWhy = "";
    /** Letreiros grandes, um de cada vez. */
    private record Banner(String kind, String top, String main, String text, int color, int icon) {}
    private static final ArrayDeque<Banner> BANNERS = new ArrayDeque<>();
    private static Banner banner;
    private static int bannerAge;
    static ListTag posters = new ListTag();
    static CompoundTag flags = new CompoundTag();
    private static CompoundTag fall = new CompoundTag();
    private static float left = 1, leftBefore = 1, help, helpBefore;
    private static int saving; private static float savingK; private static String savingName = "";
    private static int penalty = -1; private static CompoundTag pena = new CompoundTag();
    private static String invite = ""; private static int inviteLeft;
    static CompoundTag death;
    private static int specter; private static java.util.UUID specterWho; private static net.minecraft.world.phys.Vec3 specterAt = net.minecraft.world.phys.Vec3.ZERO;

    private FbClient() {}

    static void register(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> { e.register(BOOK); e.register(FIRST); e.register(SECOND); });
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            var id = ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "quantia");
            // Moeda, moedas, nota, notas, maco.
            ItemProperties.register(FbMoney.RERI.get(), id, (s, l, en, n) -> { int v = FbMoney.value(s); return v < 50 ? 0 : v < 250 ? .2f : v < 1000 ? .4f : v < 4000 ? .6f : .8f; });
            ItemProperties.register(FbItems.GUITAR.get(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "tocando"), (s, l, en, n) -> en != null && en.isUsingItem() && en.getUseItem() == s ? 1 : 0);
            ItemProperties.register(FbMoney.BAG.get(), id, (s, l, en, n) -> FbMoney.value(s) > 0 ? 1 : 0);
        }));
        bus.addListener(FbTiles::register);
        bus.addListener(FbDivine::layers);
        bus.addListener(FbPose::layers);
        bus.addListener(FbFx::models);
        FbDivine.init(); FbJuice.init();
        messages();
    }

    private static void messages() {
        FbPerson.client();
        FbFx.init();
        FbJetsClient.init(); FbCloudDive.init();
        SmpErrandsClient.init();
        FbNet.onClient("aviso", t -> note(t.getString("t"), FbDraw.CREAM));
        FbNet.onClient("dinheiro", t -> { long now = clock(); gain = now - gainAt < 60 ? gain + t.getLong("n") : t.getLong("n"); gainAt = now; gainWhy = t.getString("s"); FbDraw.sound(SoundEvents.CHAIN_PLACE, 1.7f, .35f); });
        FbNet.onClient("recompensa", t -> { long now = clock(); fame = now - fameAt < 60 ? fame + t.getLong("d") : t.getLong("d"); fameNow = t.getLong("n"); fameAt = now; fameWhy = t.getString("s"); });
        FbNet.onClient("cartazes", t -> posters = t.getList("l", Tag.TAG_COMPOUND));
        FbNet.onClient("mural", t -> { posters = t.getList("l", Tag.TAG_COMPOUND); Minecraft.getInstance().setScreen(new FbMuralScreen()); });
        FbNet.onClient("pele", FbSkinsClient::receive);
        FbNet.onClient("senha", FbLoginScreen::ask);
        FbNet.onClient("senha_ok", t -> FbLoginScreen.done());
        FbNet.onClient("ilhas", t -> FbChartNames.fill(t));
        FbNet.onClient("porto", t -> { if (Minecraft.getInstance().screen instanceof FbPortScreen s) s.refresh(t); else Minecraft.getInstance().setScreen(new FbPortScreen(t)); });
        FbNet.onClient("porto_casco", t -> FbPortScreen.hull(t));
        FbNet.onClient("navios", t -> { if (Minecraft.getInstance().screen instanceof FbOwnScreen s) s.refresh(t); else Minecraft.getInstance().setScreen(new FbOwnScreen(t)); });
        FbNet.onClient("navio_casco", FbOwnScreen::hull);
        FbNet.onClient("porto_feito", t -> {
            var mc = Minecraft.getInstance();
            if (mc.screen instanceof FbPortScreen || mc.screen instanceof FbOwnScreen) mc.setScreen(null);
            double dx = t.getInt("x") - mc.player.getX(), dz = t.getInt("z") - mc.player.getZ();
            String[] way = {"leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste"};
            banner(new Banner("capitulo", "Navio novo", t.getString("n"), "Na água, a " + Math.round(Math.hypot(dx, dz)) + " passos, a " + way[Math.floorMod(Math.round((float) (Math.atan2(dz, dx) / (Math.PI / 4))), 8)] + " daqui", FbDraw.GOLD, 0));
            FbDraw.sound(SoundEvents.BELL_BLOCK, .7f, 1);
        });
        FbNet.onClient("cartaz", t -> { banner(new Banner("cartaz", "Nova recompensa", t.getString("n"), FbMoney.text(t.getLong("v")), FbDraw.GOLD, 0)); FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, .7f, 1); });
        FbNet.onClient("bandeiras", t -> flags = t);
        FbNet.onClient("gesto", t -> FbPose.act(t.getUUID("id"), t.getString("g"), t.getInt("t")));
        FbNet.onClient("escolher", t -> Minecraft.getInstance().setScreen(new FbRoleScreen()));
        FbNet.onClient("acordar", t -> FbScene.begin());
        FbNet.onClient("escuro", t -> FbScene.dark(t.getInt("a"), t.getInt("h"), t.getInt("b")));
        FbNet.onClient("livro", FbBookScreen::fill);
        FbNet.onClient("titulo", t -> { var n = FbPerson.Title.values()[t.getInt("t")]; banner(new Banner("titulo", "O horizonte mudou", n.label, "", n.color, 0)); FbDraw.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .8f, .7f); });
        FbNet.onClient("estrela", t -> { var p = FbPerson.Path.values()[t.getInt("p")]; banner(new Banner("estrela", p.label, "Uma estrela acendeu", p.motto, p.color, t.getInt("n"))); FbDraw.sound(SoundEvents.AMETHYST_BLOCK_CHIME, .8f, 1.2f); });
        FbNet.onClient("historia", t -> banner(new Banner("capitulo", "Capítulo 1", t.getString("n"), t.getString("h"), FbDraw.CREAM, 0)));
        FbNet.onClient("capitulo", t -> { banner(new Banner("capitulo", "Concluído: " + t.getString("f"), t.getString("n").isEmpty() ? "Fim" : t.getString("n"), t.getString("h"), FbDraw.CREAM, 0)); FbDraw.sound(SoundEvents.RAID_HORN.value(), .8f, .4f); });
        FbNet.onClient("frente", t -> note(t.getString("t") + "  " + (t.getInt("n") >= 1000 ? FbMoney.brief(t.getInt("v")) + " de " + FbMoney.brief(t.getInt("n")) : t.getInt("v") + " de " + t.getInt("n")), 0xBFE3A0));
        FbNet.onClient("convite", t -> { invite = t.getString("p") + " chama você para o bando " + t.getString("n"); inviteLeft = 600; FbDraw.sound(SoundEvents.BELL_BLOCK, 1.2f, .7f); });
        FbNet.onClient("caido", t -> { fall = t; left = t.getFloat("r"); help = t.getFloat("v"); });
        FbNet.onClient("socorrendo", t -> { saving = 6; savingK = t.getFloat("v"); savingName = t.contains("l") ? t.getString("l") : "Levantando " + t.getString("n"); });
        FbNet.onClient("levantou", t -> { FbFx.dropRescue(); FbDraw.sound(SoundEvents.PLAYER_BREATH, 1, 1); });
        FbNet.onClient("preso", t -> { banner(new Banner("preso", "", "Preso", "Seus pertences estão guardados na torre ao lado. Alguém tem a chave.", 0xC9C4B8, 0)); penalty = 300; });
        FbNet.onClient("pena", t -> pena = t);
        FbNet.onClient("livre", t -> { pena = new CompoundTag(); banner(new Banner("livre", "", "Livre", "", 0xBFE3A0, 0)); });
        FbNet.onClient("vida", t -> { int v = t.getInt("v"); banner(new Banner("vida", "O mar devolveu você", v == 1 ? "Última vida" : v + " vidas", "", 0x9ADCE8, v)); });
        FbNet.onClient("morte", t -> death = t);
        FbNet.onClient("aparicao", t -> { specterAt = new net.minecraft.world.phys.Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")); specterWho = t.getUUID("id"); if (t.getUUID("q").equals(Minecraft.getInstance().player.getUUID())) { specter = 46; FbDraw.sound(SoundEvents.WARDEN_NEARBY_CLOSE, .8f, .9f); FbDraw.sound(SoundEvents.SOUL_ESCAPE.value(), .6f, 1); } });
        FbNet.onClient("roubar", t -> Minecraft.getInstance().setScreen(new FbTheftScreen(t.getInt("i"), t.getFloat("z"), t.getInt("t"))));
        FbNet.onClient("trancado", t -> { note("Trancado: " + t.getInt("n") + " pinos. Use a chave ou uma gazua.", 0xE8C98A); });
        FbNet.onClient("gazua", t -> Minecraft.getInstance().setScreen(new FbPickScreen(t.getInt("n"), t.getFloat("k"))));
        FbNet.onClient("pino", t -> { if (Minecraft.getInstance().screen instanceof FbPickScreen s) s.answer(t); });
        FbNet.onClient("gazua_fim", t -> { if (Minecraft.getInstance().screen instanceof FbPickScreen s) s.finish(); });
        FbNet.onClient("efeito", t -> { if (Minecraft.getInstance().player != null && t.getUUID("id").equals(Minecraft.getInstance().player.getUUID())) flash = 14; });
    }

    private static int flash;
    /** Hora do servidor aproximada, para as recargas que chegam em ticks do mundo. */
    static long clock() { var l = Minecraft.getInstance().level; return l == null ? 0 : l.getGameTime(); }
    static void changed() {}

    static void note(String s, int color) { NOTES.addLast(new Note(s, color, clock())); while (NOTES.size() > 4) NOTES.removeFirst(); }
    static void era(String who) { banner(new Banner("capitulo", "A Nova Era", "A Divindade caiu", who, FbDraw.GOLD, 0)); }
    static boolean announcing() { return banner != null; }
    private static void banner(Banner b) { BANNERS.addLast(b); }
    static boolean carrying() { var p = Minecraft.getInstance().player; return p != null && (p.getFirstPassenger() instanceof Player || p.getFirstPassenger() instanceof FbBody); }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        NOTES.clear(); BANNERS.clear(); FbChartNames.islands = new net.minecraft.nbt.ListTag(); FbSkinsClient.forget(); banner = null; fall = new CompoundTag(); pena = new CompoundTag(); death = null; invite = ""; FbPerson.mine = new FbPerson(); FbPerson.OTHERS.clear(); FbPose.clear(); posters = new ListTag();
        gainAt = fameAt = -999;
    }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        leftBefore = Mth.lerp(.5f, leftBefore, left);
        helpBefore = Mth.lerp(.5f, helpBefore, help);
        if (saving > 0) saving--;
        if (flash > 0) flash--;
        if (specter > 0) specter--;
        if (inviteLeft > 0) inviteLeft--;
        if (penalty > 0) penalty--;
        long now = clock();
        FbMinimap.tick();
        NOTES.removeIf(n -> now - n.born > 90 || n.born > now);
        if (banner == null && !BANNERS.isEmpty() && !FbDivine.near() && !SmpQuestHud.announcing() && !FbScene.active() && !SmpTalkClient.active() && mc.screen == null) { banner = BANNERS.pollFirst(); bannerAge = 0; }
        else if (banner != null && ++bannerAge > life(banner)) banner = null;
        FbShove.tick(mc);
        String state = FbPerson.mine.state();
        // A pessoa caida continua rastejando tambem no proprio cliente.
        if (state.equals("caido")) mc.player.setForcedPose(net.minecraft.world.entity.Pose.SWIMMING);
        else if (mc.player.getForcedPose() == net.minecraft.world.entity.Pose.SWIMMING) mc.player.setForcedPose(null);
        // Quem esta no colo nao desce sozinho: some a dica de montaria do jogo.
        if (state.equals("caido") && mc.player.isPassenger()) mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.empty(), false);
        while (BOOK.consumeClick()) if (mc.screen == null && FbPerson.mine.chosen()) { FbNet.up("livro"); mc.setScreen(new FbBookScreen()); }
        while (FIRST.consumeClick()) { if (state.equals("fantasma")) FbNet.up("assombrar"); else if (inviteLeft > 0) { inviteLeft = 0; FbNet.up("bando", FbNet.tag("a", "aceitar")); } else FbNet.up("habilidade", FbNet.tag("n", 0)); }
        while (SECOND.consumeClick()) FbNet.up("habilidade", FbNet.tag("n", 1));
    }

    /** Agachado e com alguem nos bracos, o botao direito poe a pessoa no chao. */
    @SubscribeEvent static void drop(InputEvent.InteractionKeyMappingTriggered e) {
        if (!e.isUseItem() || !carrying() || !Minecraft.getInstance().player.isShiftKeyDown()) return;
        e.setCanceled(true);
        e.setSwingHand(false);
        FbNet.up("largar");
    }

    @SubscribeEvent static void joined(ClientPlayerNetworkEvent.LoggingIn e) { FbSkinsClient.tell(); }

    /** Agachado e de maos vazias, a mao passa pelo mato e chega em quem esta atras dele. */
    @SubscribeEvent static void reach(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered e) {
        var mc = Minecraft.getInstance();
        if (!e.isUseItem() || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND || mc.player == null || !mc.player.isCrouching() || !mc.player.getMainHandItem().isEmpty()
                || !(mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !FbPrison.plant(mc.level.getBlockState(hit.getBlockPos()))) return;
        double far = mc.player.entityInteractionRange();
        var from = mc.player.getEyePosition(); var dir = mc.player.getViewVector(1); var to = from.add(dir.scale(far));
        // Parede continua sendo parede: so a colisao de verdade segura a mao.
        var wall = mc.level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
        double reach = wall.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? far * far : wall.getLocation().distanceToSqr(from);
        var got = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(mc.player, from, to, mc.player.getBoundingBox().expandTowards(dir.scale(far)).inflate(1), x -> !x.isSpectator() && x.isPickable(), reach);
        if (got == null) return;
        e.setCanceled(true);
        e.setSwingHand(false);
        if (mc.gameMode.interactAt(mc.player, got.getEntity(), got, e.getHand()).consumesAction()) return;
        mc.gameMode.interact(mc.player, got.getEntity(), e.getHand());
    }

    @SubscribeEvent static void deathScreen(ScreenEvent.Opening e) { if (e.getNewScreen() instanceof DeathScreen && death != null) e.setNewScreen(new FbDeathScreen(death)); }

    private static int life(Banner b) { return b.kind.equals("capitulo") ? 260 : b.kind.equals("preso") ? 170 : 110; }

    /** Caido ou fantasma: some o que nao serve. */
    @SubscribeEvent static void clean(RenderGuiLayerEvent.Pre e) {
        // Carregado por um guarda ou colega: a vida dele nao e a minha montaria.
        if (e.getName().equals(VanillaGuiLayers.VEHICLE_HEALTH) && net.minecraft.client.Minecraft.getInstance().player != null && (net.minecraft.client.Minecraft.getInstance().player.getVehicle() instanceof SmpNpcEntity || net.minecraft.client.Minecraft.getInstance().player.getVehicle() instanceof net.minecraft.world.entity.player.Player || net.minecraft.client.Minecraft.getInstance().player.getVehicle() instanceof net.minecraft.world.entity.decoration.ArmorStand)) { e.setCanceled(true); return; }
        String s = FbPerson.mine.state();
        if (!s.equals("caido") && !s.equals("fantasma")) return;
        var n = e.getName();
        if (n.getNamespace().equals("appleskin") || n.equals(VanillaGuiLayers.HOTBAR) || n.equals(VanillaGuiLayers.PLAYER_HEALTH) || n.equals(VanillaGuiLayers.FOOD_LEVEL) || n.equals(VanillaGuiLayers.ARMOR_LEVEL) || n.equals(VanillaGuiLayers.EXPERIENCE_BAR) || n.equals(VanillaGuiLayers.EXPERIENCE_LEVEL) || n.equals(VanillaGuiLayers.CROSSHAIR) || n.equals(VanillaGuiLayers.SELECTED_ITEM_NAME)) e.setCanceled(true);
    }

    // ---- Desenho ----------------------------------------------------------------------------------

    @SubscribeEvent static void render(RenderGuiEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || FbScene.active()) return;
        var g = e.getGuiGraphics();
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(true), now = clock() + partial;
        int w = g.guiWidth(), h = g.guiHeight();
        String state = FbPerson.mine.state();
        if (specter > 0) specter(g, w, h, specter - partial);
        if (state.equals("caido")) downed(g, w, h, now, partial);
        else if (state.equals("fantasma")) ghost(g, w, h, now);
        else if (!SmpTalkClient.active() && mc.screen == null) abilities(g, w, h, now);
        if (state.equals("preso")) jail(g, w, h);
        if (saving > 0) { FbDraw.center(g, savingName, FbDraw.PIRATE, w / 2f, h / 2f + 22, 1, FbDraw.CREAM, 1, true); FbDraw.bar(g, w / 2f - 50, h / 2f + 38, 100, 4, savingK, 0x8FD98A, 1); }
        if (carrying() && mc.screen == null) FbDraw.center(g, "Agachado + botão direito: pôr no chão", FbDraw.BOOK, w / 2f, h - 66, .85f, FbDraw.CREAM, .8f, true);
        if (inviteLeft > 0) { float a = Math.min(1, inviteLeft / 20f); FbDraw.image(g, "bilhete", w / 2f - 100, 20, 200, 44, 0xFFFFFF, a); FbDraw.fit(g, invite, FbDraw.BOOK, w / 2f, 31, 1, 180, FbDraw.INK, a, false); FbDraw.center(g, FIRST.getTranslatedKeyMessage().getString() + " aceita", FbDraw.PIRATE, w / 2f, 45, .8f, FbDraw.RED, a, false); }
        if (FbMinimap.on() && !SmpTalkClient.active() && mc.screen == null && !state.equals("fantasma")) FbMinimap.draw(g, w, h);
        money(g, w, h, now);
        notes(g, w, h, now);
        if (banner != null && mc.screen == null) banner(g, w, h, bannerAge + partial);
    }

    private static void abilities(GuiGraphics g, int w, int h, float now) {
        var me = FbPerson.mine;
        for (int i = 0; i < 2; i++) {
            var r = me.role(i);
            if (r == null) continue;
            // Coluna na beira direita, acima dos paineis de combate: ao lado da barra ficam o dash, a mao de apoio e o aviso de armadura.
            float cx = w - 17, cy = h - 92 - i * 30;
            long ready = me.d.getLong("recarga" + i), wait = Math.max(1, me.d.getLong("espera" + i)), until = me.d.getLong("ativa" + i);
            float cool = Mth.clamp((ready - now) / wait, 0, 1);
            boolean on = until > now;
            if (on) { FbDraw.glow(g, cx, cy, 16 + Mth.sin(now * .3f), 0xF2C75C, .8f); }
            if (flash > 0) FbDraw.glow(g, cx, cy, 24, 0xFFFFFF, flash / 18f);
            FbDraw.image(g, "anel", cx - 12, cy - 12, 24, 24, cool > 0 && !on ? 0x8C8478 : 0xFFFFFF, .96f);
            FbDraw.image(g, "f_" + r.key(), cx - 7.5f, cy - 7.5f, 15, 15, 0xFFFFFF, cool > 0 && !on ? .45f : 1);
            if (cool > 0 && !on) FbDraw.center(g, cool * wait > 1200 ? (int) Math.ceil(cool * wait / 1200) + "m" : String.valueOf((int) Math.ceil(cool * wait / 20)), FbDraw.PIRATE, cx, cy - 6, .95f, FbDraw.CREAM, 1, true);
            String key = (i == 0 ? FIRST : SECOND).getTranslatedKeyMessage().getString();
            FbDraw.fit(g, key.equalsIgnoreCase("caps lock") ? "Caps" : key, FbDraw.BOOK, cx - 24, cy - 3, .7f, 22, FbDraw.CREAM, .75f, true);
        }
    }

    private static void downed(GuiGraphics g, int w, int h, float now, float partial) {
        float k = Mth.lerp(partial, leftBefore, left), beat = (float) Math.pow(Math.max(0, Mth.sin(now * (.16f + .22f * (1 - k)))), 6);
        // O frio entra pelas bordas e a cor vai embora.
        g.fill(0, 0, w, h, SmpQuestHud.alpha(0x1A0408, .12f + .34f * (1 - k)));
        float grow = 1.05f + .35f * k - .06f * beat;
        for (int i = 0; i < 2; i++) FbDraw.image(g, "vinheta", w / 2f - w * grow / 2, h / 2f - h * grow / 2, w * grow, h * grow, i == 0 ? 0x4A0A10 : 0x0A0204, i == 0 ? .95f : .5f + .5f * (1 - k));
        boolean chased = fall.getBoolean("c"), friend = fall.getBoolean("a");
        float s = fall.getFloat("s"), y = h * .7f, bw = 132;
        FbDraw.center(g, chased ? "Estão levando você" : fall.getString("n").isEmpty() ? "Você caiu" : fall.getString("n") + " está com você", FbDraw.PIRATE, w / 2f, y - 26, 1.7f, FbDraw.CREAM, 1, true);
        if (help > 0) FbDraw.bar(g, w / 2f - bw / 2, y, bw, 5, Mth.lerp(partial, helpBefore, help), 0x8FD98A, 1);
        else FbDraw.bar(g, w / 2f - bw / 2, y, bw, 5, k, s > 1 ? 0xF2F0E8 : friend || chased ? 0xD9A441 : 0xC23A34, 1);
        String text = chased ? "Não dá para desistir agora." : s > 1 ? "Deixando ir..." : friend ? "Tem alguém por perto. O tempo parou." : "Um aliado com um kit médico pode levantar você.";
        FbDraw.center(g, text, FbDraw.BOOK, w / 2f, y + 12, .95f, FbDraw.CREAM, .9f, true);
        if (!chased) FbDraw.center(g, fall.getBoolean("m") ? "Segure agachar para desistir. Segundo Fôlego está pronto." : "Segure agachar para desistir.", FbDraw.SLANT, w / 2f, y + 24, .85f, 0xC9BBA0, .7f, true);
    }

    private static void ghost(GuiGraphics g, int w, int h, float now) {
        FbDraw.image(g, "vinheta", -w * .05f, -h * .05f, w * 1.1f, h * 1.1f, 0x0C2A38, .95f);
        FbDraw.center(g, "Seu corpo ficou. Você, não.", FbDraw.PIRATE, w / 2f, h - 54, 1.25f, 0xBFE8F0, .85f + .1f * Mth.sin(now * .05f), true);
        long wait = FbPerson.mine.d.getLong("assombro") - clock();
        FbDraw.center(g, wait > 0 ? "Assombrar de novo em " + (wait / 20 + 1) + " s" : FIRST.getTranslatedKeyMessage().getString() + " assombra quem estiver por perto", FbDraw.BOOK, w / 2f, h - 36, .9f, 0xBFE8F0, .75f, true);
    }

    private static void specter(GuiGraphics g, int w, int h, float t) {
        float a = (float) Math.pow(Mth.clamp(t / 46f, 0, 1), 1.5), k = 1 + (46 - t) * .012f, size = h * .62f * k;
        g.fill(0, 0, w, h, SmpQuestHud.alpha(0x021018, a * .72f));
        if (specterWho == null) return;
        var r = Minecraft.getInstance().font;
        float jx = (float) Math.sin(t * 9.1) * 3 * a;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(.45f, .85f, .95f, a * .8f);
        FbDraw.face(g, FbDraw.skin(specterWho).texture(), w / 2f - size / 2 + jx, h / 2f - size / 2, size);
        g.setColor(1, 1, 1, 1);
        FbDraw.image(g, "vinheta", 0, 0, w, h, 0, a);
    }

    private static void jail(GuiGraphics g, int w, int h) {
        if (pena.isEmpty()) return;
        FbDraw.center(g, "Preso há " + pena.getInt("d") + (pena.getInt("d") == 1 ? " dia" : " dias") + " de 14", FbDraw.PIRATE, w / 2f, 8, 1, 0xC9C4B8, .85f, true);
        if (penalty > 0) FbDraw.center(g, "O carcereiro leva a chave. Vá por trás, agachado, de mãos vazias.", FbDraw.BOOK, w / 2f, 22, .85f, 0xC9C4B8, Math.min(1, penalty / 40f) * .8f, true);
    }

    private static void money(GuiGraphics g, int w, int h, float now) {
        float t = now - gainAt;
        if (t < 80) {
            float a = Math.min(Math.min(1, t / 5), (80 - t) / 14), up = SmpQuestHud.out(t / 10) * 6;
            gainShown = gainShown > gain ? gain : (long) Mth.lerp(.25, gainShown, gain + 1);
            if (t < 1) gainShown = 0;
            FbDraw.center(g, "+" + FbMoney.text(Math.min(gain, gainShown)), FbDraw.WANTED, w / 2f, h * .60f - up, 1.15f, FbDraw.GOLD, a, true);
            FbDraw.center(g, gainWhy, FbDraw.BOOK, w / 2f, h * .60f + 13 - up, .85f, FbDraw.CREAM, a * .8f, true);
        }
        t = now - fameAt;
        if (t < 90 && fame >= 50) {
            float a = Math.min(Math.min(1, t / 6), (90 - t) / 14), x = w - 8 - 74 * SmpQuestHud.out(t / 9), y = h * .5f - 20;
            FbDraw.image(g, "bilhete", x, y, 80, 34, 0xFFFFFF, a);
            FbDraw.center(g, "Recompensa", FbDraw.PIRATE, x + 37, y + 5, .7f, FbDraw.SEPIA, a, false);
            FbDraw.fit(g, FbMoney.text(fameNow), FbDraw.WANTED, x + 37, y + 14, .85f, 64, FbDraw.INK, a, false);
        }
    }

    private static void notes(GuiGraphics g, int w, int h, float now) {
        float y = h - 88;
        var list = new ArrayList<>(NOTES);
        java.util.Collections.reverse(list);
        for (var n : list) {
            float t = now - n.born, a = Math.min(Math.min(1, t / 5), (90 - t) / 16);
            FbDraw.fit(g, n.text, FbDraw.BOOK, w / 2f, y - 4 * (1 - SmpQuestHud.out(t / 8)), 1, w * .7f, n.color, a, true);
            y -= 13;
        }
    }

    private static void banner(GuiGraphics g, int w, int h, float t) {
        int life = life(banner);
        float a = Math.min(Math.min(1, t / 14), (life - t) / 18), y = h * .2f, e = SmpQuestHud.out(t / 24);
        if (a <= 0) return;
        float half = Math.min(w * .42f, 170) * e;
        // Faixa escura que some para os lados.
        for (int i = 0; i < 96; i++) { float x0 = w / 2f - half + half * 2 * i / 96, k = FbDraw.ease((1 - Math.abs(i - 47.5f) / 48f) * 1.6f); if (k > .04f) FbDraw.rect(g, x0, y - 10, x0 + half / 48, y + (banner.kind.equals("capitulo") ? 62 : 42), SmpQuestHud.alpha(0x080A10, .6f * a * k)); }
        if (!banner.top.isEmpty()) FbDraw.center(g, banner.top, FbDraw.SLANT, w / 2f, y - 6, .95f, 0xD8C49A, a, true);
        FbDraw.fit(g, banner.main, FbDraw.PIRATE, w / 2f, y + 8, 2, w * .7f, banner.color, a, true);
        if (banner.kind.equals("estrela")) for (int i = 0; i < 10; i++) { boolean lit = i < banner.icon; float s = i == banner.icon - 1 ? 8 + 5 * (1 - SmpQuestHud.out((t - 10) / 14)) : 8; FbDraw.image(g, "estrela", w / 2f - 54 + i * 12 - s / 2, y + 36 - s / 2, s, s, lit ? i < 5 ? banner.color : 0xFFD45E : 0x4A4C58, a); }
        else if (banner.kind.equals("vida")) lives(g, w / 2f, y + 37, banner.icon, a);
        else if (!banner.text.isEmpty()) FbDraw.wrap(g, banner.text, banner.kind.equals("cartaz") ? FbDraw.WANTED : FbDraw.BOOK, w / 2f - 130, y + 29, 260, .9f, 10, FbDraw.CREAM, a * .92f, true);
    }

    /** Cinco velas: as apagadas sao as vidas que o mar ja levou. */
    static void lives(GuiGraphics g, float cx, float y, int n, float a) {
        float now = clock();
        for (int i = 0; i < FbPerson.LIVES; i++) {
            float x = cx + (i - 2) * 13;
            FbDraw.rect(g, x - 2, y, x + 2, y + 9, SmpQuestHud.alpha(i < n ? 0xEFE3C8 : 0x8A8272, a));
            FbDraw.rect(g, x - 2, y + 7, x + 2, y + 9, SmpQuestHud.alpha(0x9C8B68, a));
            FbDraw.rect(g, x - .3f, y - 2, x + .3f, y, SmpQuestHud.alpha(0x2A2020, a));
            if (i >= n) continue;
            float f = Mth.sin(now * .5f + i * 2.1f);
            FbDraw.glow(g, x, y - 4, 6 + f * .5f, 0xFF9A3C, a * .8f);
            FbDraw.ring(g, x + f * .25f, y - 3.6f, 1.7f, SmpQuestHud.alpha(0xFFB648, a));
            FbDraw.ring(g, x + f * .4f, y - 5.4f, 1, SmpQuestHud.alpha(0xFFE9A0, a));
        }
    }

    static List<String> online() { var c = Minecraft.getInstance().getConnection(); return c == null ? List.of() : c.getOnlinePlayers().stream().map(i -> i.getProfile().getName()).toList(); }
    static boolean key(int code, int scan, KeyMapping k) { return k.isActiveAndMatches(InputConstants.getKey(code, scan)); }
    static Role[] roles() { return Role.values(); }
}
