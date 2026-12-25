package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Quem derrubou a Divindade: um dom para sempre, conforme a funcao, e o nome de Rei dos Mares. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbKings {
    /** Na ordem de Role: nome do dom e o que ele faz. */
    static final String[][] GIFT = {
            {"Pólvora Divina", "Seus tiros de canhão abrem crateras três vezes maiores e nunca erram o navio marcado."},
            {"Passo Entre Mundos", "Agachado, você some de vez. Um golpe saído da sombra vale por três."},
            {"Vontade do Conquistador", "Seu dano quase dobra, a dor cai pela metade e cada golpe devolve vida."},
            {"Sabor do Fim do Mundo", "Quem anda com você não sente fome e ganha corações extras."},
            {"Mãos de Milagre", "Quem luta ao seu lado se cura sozinho. Você levanta quem caiu num instante."},
            {"Vento Próprio", "Com você no leme, qualquer navio corre quase o dobro."},
            {"Canção Eterna", "Todo o bando por perto corre mais e bate mais forte, sem você tocar."},
            {"Olho dos Mares", "Você enxerga todas as ilhas ao redor, o tempo todo, e a noite não existe para você."},
            {"Filho do Abismo", "A água é sua casa: respira, voa por ela e, molhado, bate muito mais forte."},
            {"Casco Divino", "Navio com você a bordo não fura e se remenda sozinho."}};
    private static final ThreadLocal<Boolean> BUSY = ThreadLocal.withInitial(() -> false);

    private FbKings() {}

    static boolean king(Player p) { return p != null && FbPerson.of(p).d.getInt("rei") > 0; }
    static boolean king(Player p, Role r) { return king(p) && FbPerson.is(p, r); }
    static ListTag names(List<ServerPlayer> all) { var l = new ListTag(); for (var p : all) l.add(StringTag.valueOf(p.getGameProfile().getName())); return l; }

    // ---- Como as telas finais aparecem ---------------------------------------------------------------------------------------------

    /** Escolha de quem administra, guardada no mundo e valendo para todos: as cenas dentro do jogo (padrao) ou as gravadas, mais leves. */
    private static final class Choice extends net.minecraft.world.level.saveddata.SavedData {
        boolean film;
        @Override public CompoundTag save(CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { t.putBoolean("gravadas", film); return t; }
        static Choice of(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(new Factory<>(Choice::new, (t, r) -> { var c = new Choice(); c.film = t.getBoolean("gravadas"); return c; }, null), "tpirateswg_telas_finais"); }
    }
    static boolean ingame(MinecraftServer s) { return !Choice.of(s).film; }
    static void ingame(MinecraftServer s, boolean on) { var c = Choice.of(s); c.film = !on; c.setDirty(); for (var p : s.getPlayerList().getPlayers()) tell(p); }
    private static void tell(ServerPlayer p) { FbNet.send(p, "telas", FbNet.tag("jogo", ingame(p.server))); }
    @SubscribeEvent static void joins(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) tell(p); }
    static void init() { FbNet.onServer("telas", (p, t) -> { if (p.hasPermissions(2)) { ingame(p.server, t.getBoolean("jogo")); p.displayClientMessage(Component.literal(said(p.server)), true); } }); }
    static String said(MinecraftServer s) { return ingame(s) ? "Telas finais: dentro do jogo, para todos." : "Telas finais: cenas gravadas, para todos."; }

    /** Entrega tudo e devolve o que a tela final mostra. */
    static CompoundTag crown(MinecraftServer server, List<ServerPlayer> all, boolean trial, boolean rematch) {
        var out = new ListTag();
        for (var p : all) {
            var me = FbPerson.of(p);
            var t = FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName(), "f0", me.role(0) == null ? -1 : me.role(0).ordinal(), "f1", me.role(1) == null ? -1 : me.role(1).ordinal(), "v", me.d.getInt("rei") + 1);
            out.add(t);
            if (trial) continue;
            boolean first = me.d.getInt("rei") == 0;
            me.d.putInt("rei", me.d.getInt("rei") + 1);
            me.touch(true);
            FbMoney.pay(p, first ? 250_000 : 60_000, "A Divindade");
            FbBounty.add(p, 500_000, "divindade");
            if (first) { FbTheft.give(p, new ItemStack(FbItems.SHELL.get())); FbTheft.give(p, new ItemStack(FbItems.TEAR.get())); FbTheft.give(p, new ItemStack(FbRelics.CROWN.get())); }
            FbTheft.give(p, new ItemStack(FbRelics.SHARD.get(), first ? 8 : 4));
            for (var path : FbPerson.Path.values()) FbHorizon.deed(p, path, "divindade/" + path, 60, path == FbPerson.Path.COMBATENTE ? "Vencemos quem afundou o mundo." : null);
            FbHorizon.strengthen(p);
            p.setHealth(p.getMaxHealth());
            p.refreshDisplayName(); p.refreshTabListName();
        }
        if (!trial && !all.isEmpty()) FbCrew.mark(all.getFirst(), "divindade", 1);
        return FbNet.tag("q", out, "e", trial, "jogo", ingame(server));
    }

    /** Chamado junto com os outros bonus. */
    static void strengthen(ServerPlayer p) {
        boolean k = king(p);
        FbHorizon.modify(p, Attributes.MAX_HEALTH, "rei", k ? 20 : 0, Operation.ADD_VALUE);
        FbHorizon.modify(p, net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, "rei_mar", king(p, Role.MERGULHADOR) ? 1.2 : 0, Operation.ADD_VALUE);
    }

    private static void give(LivingEntity e, net.minecraft.core.Holder<MobEffect> what, int ticks, int level) { e.addEffect(new MobEffectInstance(what, ticks, level, true, false, true)); }

    @SubscribeEvent static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 20 != 0 || p.isSpectator() || !king(p)) return;
        var me = FbPerson.of(p);
        if (!me.state().isEmpty()) return;
        var crew = new ArrayList<>(FbCrew.near(p, 32));
        if (!crew.contains(p)) crew.add(p);
        if (me.is(Role.COZINHEIRO)) for (var q : crew) { if (q.getFoodData().getFoodLevel() < 20) q.getFoodData().setFoodLevel(q.getFoodData().getFoodLevel() + 1); if (p.tickCount % 1200 < 20 && !q.hasEffect(MobEffects.ABSORPTION)) give(q, MobEffects.ABSORPTION, 1200, 1); }
        if (me.is(Role.MEDICO)) for (var q : crew) if (q.getHealth() < q.getMaxHealth() && q.getHealth() > 0) q.heal(1);
        if (me.is(Role.BARDO)) for (var q : crew) { give(q, MobEffects.MOVEMENT_SPEED, 60, 0); give(q, MobEffects.DAMAGE_BOOST, 60, 0); }
        if (me.is(Role.NAVEGADOR)) { give(p, MobEffects.NIGHT_VISION, 320, 0); if (p.tickCount % 400 < 20) FbRoles.islands(p, 500); }
        if (me.is(Role.MERGULHADOR) && p.isInWaterOrRain()) { give(p, MobEffects.CONDUIT_POWER, 60, 0); give(p, MobEffects.DOLPHINS_GRACE, 60, 0); p.setAirSupply(p.getMaxAirSupply()); }
        if (me.is(Role.LADRAO) && p.isShiftKeyDown()) give(p, MobEffects.INVISIBILITY, 30, 0);
    }

    @SubscribeEvent static void hurt(LivingIncomingDamageEvent e) {
        var s = e.getSource();
        if (s.getEntity() instanceof ServerPlayer p && p != e.getEntity() && king(p)) {
            if (FbPerson.is(p, Role.GUERREIRO)) e.setAmount(e.getAmount() * 1.8f);
            if (FbPerson.is(p, Role.MERGULHADOR) && p.isInWaterOrRain()) e.setAmount(e.getAmount() * 1.6f);
            if (FbPerson.is(p, Role.LADRAO) && p.isInvisible()) { e.setAmount(e.getAmount() * 3); p.removeEffect(MobEffects.INVISIBILITY); }
        }
        if (e.getEntity() instanceof ServerPlayer p && king(p, Role.GUERREIRO) && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setAmount(e.getAmount() * .5f);
    }
    @SubscribeEvent static void drain(LivingDamageEvent.Post e) { if (e.getSource().getEntity() instanceof ServerPlayer p && p != e.getEntity() && king(p, Role.GUERREIRO) && e.getNewDamage() > 0) p.heal(Math.min(4, e.getNewDamage() * .15f)); }

    /** O tiro do artilheiro coroado estoura de novo onde caiu. */
    static void crater(net.minecraft.server.level.ServerLevel l, net.minecraft.world.phys.Vec3 at, ServerPlayer by) {
        if (!king(by, Role.ARTILHEIRO) || BUSY.get()) return;
        BUSY.set(true);
        try { l.explode(by, at.x, at.y, at.z, 7, net.minecraft.world.level.Level.ExplosionInteraction.TNT); } finally { BUSY.set(false); }
    }

    @SubscribeEvent(priority = EventPriority.LOW) static void name(PlayerEvent.NameFormat e) { if (e.getEntity() instanceof ServerPlayer p && king(p)) e.setDisplayname(crowned(e.getDisplayname())); }
    @SubscribeEvent(priority = EventPriority.LOW) static void list(PlayerEvent.TabListNameFormat e) { if (e.getEntity() instanceof ServerPlayer p && king(p)) e.setDisplayName(crowned(e.getDisplayName() == null ? Component.literal(p.getGameProfile().getName()) : e.getDisplayName())); }
    private static Component crowned(Component c) { return Component.empty().append(Component.literal("♛ ").withColor(0xFFD76A)).append(c.copy().withColor(0xFFE9A8)); }
}
