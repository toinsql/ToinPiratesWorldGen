package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** A recompensa: sobe com o que a pessoa faz no mar, aparece nos murais e muda como as cidades a tratam. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbBounty {
    private static final TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("c", "bosses"));
    /** A partir daqui os guardas reconhecem o rosto. */
    static final long WANTED = 25_000;

    /** Todos os cartazes, inclusive de quem esta fora do jogo. */
    static final class Board extends SavedData {
        private static final Factory<Board> FACTORY = new Factory<>(Board::new, (t, r) -> { var s = new Board(); s.data.merge(t); return s; });
        final CompoundTag data = new CompoundTag();
        static Board get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_recompensas"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { return t.merge(data); }
    }

    private static final Map<UUID, Long> PENDING = new HashMap<>();

    private FbBounty() {}

    static void init() { FbNet.onServer("mural", (p, t) -> open(p)); }

    static boolean boss(LivingEntity e) { return e.getType().is(BOSSES) || e instanceof Enemy && e.getMaxHealth() >= 140 || e.getMaxHealth() >= 250; }

    static void add(ServerPlayer p, long n, String why) {
        if (n <= 0 || !SmpNpcs.smp(p.level())) return;
        var me = FbPerson.of(p);
        long was = me.bounty(), now = was + n;
        me.d.putLong("recompensa", now);
        me.touch(true);
        post(p);
        FbNet.send(p, "recompensa", FbNet.tag("n", now, "d", n, "s", why));
        // Marcos fazem o mar inteiro saber.
        for (long m = 10_000; m <= 1_000_000_000L; m *= 10) for (long k : new long[]{m, m * 3}) if (was < k && now >= k)
            for (var q : p.server.getPlayerList().getPlayers()) FbNet.send(q, "cartaz", FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName(), "v", now));
    }

    private static void post(ServerPlayer p) {
        var b = Board.get(p.serverLevel());
        var t = FbNet.tag("n", p.getGameProfile().getName(), "v", FbPerson.of(p).bounty(), "t", FbPerson.of(p).title().ordinal());
        // A pele vai junto para o cartaz continuar certo com a pessoa fora do jogo.
        for (var x : p.getGameProfile().getProperties().get("textures")) { t.putString("x", x.value()); if (x.hasSignature()) t.putString("y", x.signature()); }
        b.data.put(p.getUUID().toString(), t);
        FbNet.all(p.server, "cartazes", FbNet.tag("l", list(p.serverLevel())));
        b.setDirty();
    }

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent event) { if (event.getEntity() instanceof ServerPlayer p && SmpNpcs.smp(p.level())) post(p); }

    /** Lista do mural, do maior para o menor. */
    /** So para o teste automatico. */
    static void fake(ServerPlayer p, UUID id, String name, long v, int title) { var b = Board.get(p.serverLevel()); b.data.put(id.toString(), FbNet.tag("n", name, "v", v, "t", title)); FbNet.all(p.server, "cartazes", FbNet.tag("l", list(p.serverLevel()))); }

    static void set(ServerPlayer p, long n) { var me = FbPerson.of(p); me.d.putLong("recompensa", n); me.touch(true); post(p); }

    static ListTag list(ServerLevel level) {
        var data = Board.get(level).data;
        var out = new ListTag();
        data.getAllKeys().stream().sorted(java.util.Comparator.comparingLong(k -> -data.getCompound(k).getLong("v"))).limit(24).forEach(k -> { var t = data.getCompound(k).copy(); t.putUUID("id", UUID.fromString(k)); out.add(t); });
        return out;
    }

    static void open(ServerPlayer p) { FbNet.send(p, "mural", FbNet.tag("l", list(p.serverLevel()))); }

    static boolean hunted(ServerPlayer p) { return FbPerson.of(p).bounty() >= WANTED; }
    /** Quanto mais famoso, de mais longe o guarda reconhece. */
    static double reach(ServerPlayer p) { return Math.min(30, 7 + 5 * Math.log10(Math.max(1, FbPerson.of(p).bounty() / (double) WANTED) + 1) * 2); }
    /** 0 a 1: quanto medo a pessoa causa. */
    static double fear(ServerPlayer p) { double b = FbPerson.of(p).bounty(); return b / (b + 150_000); }

    // ---- O que aumenta ------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.LOWEST) static void kill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getEntity() == p) return;
        var dead = event.getEntity();
        if (dead instanceof ServerPlayer foe) {
            // Leva parte da fama do outro, e o premio dele em dinheiro.
            long prize = FbPerson.of(foe).bounty();
            add(p, 2_000 + prize / 5, "duelo");
            if (prize > 0) { FbMoney.pay(p, prize / 10, "Recompensa de " + foe.getGameProfile().getName()); FbPerson.of(foe).d.putLong("recompensa", prize - prize / 4); FbPerson.of(foe).touch(true); post(foe); }
            return;
        }
        if (SmpNpcs.person(dead)) { add(p, 1_500, "morador"); FbTheft.shout(p, dead, 40); return; }
        if (dead instanceof FbGuard) { add(p, 3_000, "guarda"); return; }
        if (!(dead instanceof Enemy)) return;
        double hp = dead.getMaxHealth();
        if (boss(dead)) add(p, (long) (hp * 55 * (1 + FbHorizon.grade(p) * .35)), "chefe");
        else if (hp >= 30 || dead instanceof net.minecraft.world.entity.Mob m && FbPrison.captor(m)) {
            // Monstro comum repetido perde valor.
            String mark = "fama/" + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType());
            var d = FbPerson.of(p).d.getCompound("fama");
            int n = d.getInt(mark);
            d.putInt(mark, n + 1);
            FbPerson.of(p).d.put("fama", d);
            long v = (long) (hp * 6 / (1 + n * .25));
            if (v >= 5) PENDING.merge(p.getUUID(), v, Long::sum);
            if (PENDING.getOrDefault(p.getUUID(), 0L) >= 400) add(p, PENDING.remove(p.getUUID()), "fama");
        }
    }

    // ---- O medo baixa o preco --------------------------------------------------------------------

    @SubscribeEvent static void haggle(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(event.getContainer() instanceof MerchantMenu m) || !SmpNpcs.smp(p.level())) return;
        double cut = (FbItems.masked(p) ? 0 : fear(p) * .28) + FbPerson.of(p).mastery(FbPerson.Path.COMERCIANTE) * .25;
        for (var o : m.getOffers()) {
            o.resetSpecialPriceDiff();
            if (FbMoney.priced(o.getItemCostA())) o.addToSpecialPriceDiff(-(int) Math.round(FbMoney.price(o.getItemCostA()) * cut / FbMoney.STEP));
        }
    }

    @SubscribeEvent static void close(PlayerContainerEvent.Close event) { if (!event.getEntity().level().isClientSide && event.getContainer() instanceof MerchantMenu m) m.getOffers().forEach(net.minecraft.world.item.trading.MerchantOffer::resetSpecialPriceDiff); }

    static double power(LivingEntity e) { return e.getMaxHealth() + (e.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? e.getAttributeValue(Attributes.ATTACK_DAMAGE) * 6 : 0); }
}
