package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Path;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** O horizonte sobe sozinho: a primeira vez de cada coisa e que conta. Nada de barra nem de numero para a pessoa. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbHorizon {
    private static final int DIARY = 60;

    private FbHorizon() {}

    private static CompoundTag marks(ServerPlayer p) { var d = FbPerson.of(p).d; if (!d.contains("marcos")) d.put("marcos", new CompoundTag()); return d.getCompound("marcos"); }
    static int seen(ServerPlayer p, String mark) { return marks(p).getInt(mark); }

    /** Uma façanha. value = quanto vale a primeira vez; repeticao vale quase nada e some. */
    static boolean deed(ServerPlayer p, Path path, String mark, double value, String diary) {
        var m = marks(p);
        int n = m.getInt(mark);
        m.putInt(mark, n + 1);
        if (n > 0) {
            // Marcos redondos ainda contam um pouco: 10, 50, 250.
            double v = n + 1 == 10 ? value * .25 : n + 1 == 50 ? value * .35 : n + 1 == 250 ? value * .4 : n < 10 ? value * .02 : 0;
            if (v > 0) add(p, path, v);
            return false;
        }
        add(p, path, value);
        if (diary != null) note(p, path, diary);
        return true;
    }

    static void add(ServerPlayer p, Path path, double v) {
        var me = FbPerson.of(p);
        var before = me.title();
        var c = me.d.getCompound("caminhos");
        double was = c.getDouble(path.key());
        c.putDouble(path.key(), was + v);
        me.d.put("caminhos", c);
        me.touch(false);
        var now = me.title();
        if (now != before) {
            me.touch(true);
            strengthen(p);
            FbNet.send(p, "titulo", FbNet.tag("t", now.ordinal()));
            note(p, path, "Passei a ser conhecido como " + now.label + ".");
            for (var q : p.server.getPlayerList().getPlayers()) if (q != p) q.sendSystemMessage(net.minecraft.network.chat.Component.literal(p.getGameProfile().getName() + " agora é " + now.label + ".").withColor(now.color));
        } else if (star(was) != star(was + v)) { strengthen(p); FbNet.send(p, "estrela", FbNet.tag("p", path.ordinal(), "n", star(was + v))); }
    }

    /** Quantas pontas da estrela do caminho estao acesas (0 a 5). */
    static int star(double v) { return v < 12 ? 0 : v < 45 ? 1 : v < 110 ? 2 : v < 230 ? 3 : v < 420 ? 4 : 5; }

    static void note(ServerPlayer p, Path path, String text) {
        var d = FbPerson.of(p).d;
        var list = d.getList("diario", Tag.TAG_COMPOUND);
        list.add(FbNet.tag("t", text, "p", path.ordinal(), "d", (int) (p.level().getDayTime() / 24000) + 1));
        while (list.size() > DIARY) list.remove(0);
        d.put("diario", list);
        FbPerson.of(p).touch(false);
    }

    // ---- O que cada caminho da ao corpo ------------------------------------

    private static final Map<Path, List<Object[]>> GIFTS = Map.of(
            Path.COMBATENTE, List.of(gift(Attributes.ATTACK_DAMAGE, .35, Operation.ADD_MULTIPLIED_BASE), gift(Attributes.MAX_HEALTH, 10, Operation.ADD_VALUE), gift(Attributes.ARMOR_TOUGHNESS, 5, Operation.ADD_VALUE), gift(Attributes.KNOCKBACK_RESISTANCE, .25, Operation.ADD_VALUE)),
            Path.EXPLORADOR, List.of(gift(Attributes.MOVEMENT_SPEED, .14, Operation.ADD_MULTIPLIED_BASE), gift(Attributes.SAFE_FALL_DISTANCE, 5, Operation.ADD_VALUE), gift(Attributes.STEP_HEIGHT, .5, Operation.ADD_VALUE), gift(Attributes.JUMP_STRENGTH, .05, Operation.ADD_VALUE)),
            Path.NAVEGADOR, List.of(gift(Attributes.OXYGEN_BONUS, 2.5, Operation.ADD_VALUE), gift(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, .3, Operation.ADD_VALUE)),
            Path.PESCADOR, List.of(gift(Attributes.LUCK, 1.5, Operation.ADD_VALUE), gift(Attributes.WATER_MOVEMENT_EFFICIENCY, .35, Operation.ADD_VALUE)),
            Path.ARTIFICE, List.of(gift(Attributes.BLOCK_BREAK_SPEED, .5, Operation.ADD_VALUE), gift(Attributes.BLOCK_INTERACTION_RANGE, 1.5, Operation.ADD_VALUE)),
            Path.CACADOR, List.of(gift(Attributes.LUCK, 1.5, Operation.ADD_VALUE), gift(Attributes.SNEAKING_SPEED, .25, Operation.ADD_VALUE)),
            Path.COMERCIANTE, List.of());

    private static Object[] gift(Holder<Attribute> a, double v, Operation op) { return new Object[]{a, v, op}; }

    @SuppressWarnings("unchecked") static void strengthen(ServerPlayer p) {
        var me = FbPerson.of(p);
        for (var path : Path.values()) {
            double k = me.mastery(path);
            int i = 0;
            for (var g : GIFTS.get(path)) modify(p, (Holder<Attribute>) g[0], path.key() + "_" + i++, (double) g[1] * k, (Operation) g[2]);
        }
        FbRoles.strengthen(p);
    }

    static void modify(LivingEntity e, Holder<Attribute> a, String id, double v, Operation op) {
        var i = e.getAttribute(a);
        if (i == null) return;
        var key = ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "fb_" + id);
        i.removeModifier(key);
        if (Math.abs(v) > 1e-6) i.addTransientModifier(new AttributeModifier(key, v, op));
    }

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent event) { if (event.getEntity() instanceof ServerPlayer p) strengthen(p); }
    @SubscribeEvent static void back(PlayerEvent.PlayerRespawnEvent event) { if (event.getEntity() instanceof ServerPlayer p) { strengthen(p); p.setHealth(p.getMaxHealth()); } }

    // ---- De onde vem ---------------------------------------------------------

    static String sea(String id) { int i = SmpAtlas.SEAS.indexOf(id); return i < 0 || i >= SmpAtlas.SEA_NAMES.size() ? id : SmpAtlas.SEA_NAMES.get(i); }

    static double grade(ServerPlayer p) {
        if (!(p.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return 0;
        return g.naturalBiomes().chart().grade(p.getBlockX(), p.getBlockZ());
    }

    /** Mar onde a pessoa esta, pelo mapa de regioes. */
    static String sea(ServerPlayer p) { var here = island(p); return here == null ? "" : here.sea(); }

    static SmpAtlas.Definition island(ServerPlayer p) {
        if (!(p.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return null;
        return g.naturalBiomes().chart().definition(g.naturalBiomes().layout().cellAt(p.getBlockX(), p.getBlockZ()));
    }

    @SubscribeEvent static void island(SmpIslandDiscoveredEvent e) {
        var p = (ServerPlayer) e.getEntity();
        double g = grade(p);
        var def = island(p);
        String name = def == null ? "uma ilha nova" : def.name();
        // Ilha do mesmo tipo em outro lugar vale menos que uma ilha que a pessoa nunca viu.
        boolean fresh = seen(p, "tipo/" + e.islandId) == 0;
        marks(p).putInt("tipo/" + e.islandId, seen(p, "tipo/" + e.islandId) + 1);
        deed(p, Path.EXPLORADOR, "ilha/" + e.centerX + "," + e.centerZ, (fresh ? 9 : 4) + g * 2, "Cheguei a " + name + ".");
        deed(p, Path.NAVEGADOR, "rota/" + e.centerX + "," + e.centerZ, 4 + g * 2.2, null);
        if (e.firstInRegion) { add(p, Path.EXPLORADOR, 20); add(p, Path.NAVEGADOR, 25); note(p, Path.NAVEGADOR, "Pela primeira vez, naveguei neste mar: " + FbHorizon.sea(e.sea) + "."); }
    }

    @SubscribeEvent static void structure(SmpStructureDiscoveredEvent e) { deed((ServerPlayer) e.getEntity(), Path.EXPLORADOR, "lugar/" + e.template, 3 + grade((ServerPlayer) e.getEntity()), null); }

    @SubscribeEvent static void treasure(SmpTreasureFoundEvent e) {
        var p = (ServerPlayer) e.getEntity();
        double g = grade(p);
        deed(p, Path.CACADOR, "tesouro/" + e.pos().asLong(), 16 + g * 4, "Desenterrei um tesouro que alguém escondeu.");
        var shard = FbItems.magnet(sea(p));
        if (shard != null) FbTheft.give(p, new ItemStack(shard));
        // A Concha da Vida e rara de verdade: so no fundo de um tesouro, melhor longe de casa.
        if (p.getRandom().nextFloat() < .03 + .015 * g) FbTheft.give(p, new ItemStack(FbItems.SHELL.get()));
        // Fruta do poder: uma de cada no mundo inteiro, tao rara quanto a Concha.
        if (p.getRandom().nextFloat() < .025 + .012 * g) {
            var fruit = FbPowers.loose(p, g);
            if (!fruit.isEmpty()) { FbTheft.give(p, fruit); FbRoles.tell(p, "No fundo do baú há uma fruta estranha. Ninguém mais no mundo tem uma igual."); }
        }
        FbMoney.pay(p, (long) (700 + 900 * g), "Tesouro");
        FbBounty.add(p, (long) (300 + 350 * g), "tesouro");
    }

    @SubscribeEvent static void quest(SmpQuestEvent e) {
        if (e.stage() != SmpQuestEvent.Stage.COMPLETED) return;
        var p = (ServerPlayer) e.getEntity();
        double g = grade(p);
        var def = island(p);
        deed(p, Path.EXPLORADOR, "missao/" + e.quest(), 14 + g * 3, "Terminei o que " + (def == null ? "a ilha" : def.name()) + " me pediu.");
        FbMoney.pay(p, (long) (450 + 400 * g), "Missão concluída");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void kill(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p) return;
        var dead = e.getEntity();
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString();
        double hp = dead.getMaxHealth(), power = Math.sqrt(hp) * (1 + dead.getAttributeValue(Attributes.ATTACK_DAMAGE) / 12);
        if (dead instanceof ServerPlayer foe) { deed(p, Path.COMBATENTE, "rival/" + foe.getUUID(), 20, "Venci " + foe.getGameProfile().getName() + " em combate."); return; }
        if (!(dead instanceof Enemy) && dead.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) == false) { deed(p, Path.COMBATENTE, "mob/" + id, .5, null); return; }
        boolean boss = FbBounty.boss(dead);
        deed(p, Path.COMBATENTE, "mob/" + id, boss ? 30 + power * 1.6 : Math.min(16, 1 + power * .45), boss ? "Derrubei " + dead.getType().getDescription().getString() + "." : null);
    }

    @SubscribeEvent static void fish(ItemFishedEvent e) { if (e.getEntity() instanceof ServerPlayer p) e.getDrops().forEach(s -> caught(p, s)); }

    /** Tambem chamado pelos minijogos de pesca. */
    static void caught(ServerPlayer p, ItemStack s) {
        if (s.isEmpty()) return;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        double rare = Math.max(0, SmpLoot.level(s));
        deed(p, Path.PESCADOR, "peixe/" + id, 3.5 + rare * 2, "Pesquei: " + s.getHoverName().getString() + ".");
    }

    @SubscribeEvent static void craft(PlayerEvent.ItemCraftedEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getCrafting().isEmpty()) return;
        var key = BuiltInRegistries.ITEM.getKey(e.getCrafting().getItem());
        double v = switch (key.getNamespace()) { case "minecraft" -> .35; case "create", "createbigcannons", "aeronautics", "sableseas", "createpropulsion" -> 1.8; default -> .7; };
        deed(p, Path.ARTIFICE, "fiz/" + key, v + SmpLoot.level(e.getCrafting()) * .5, null);
    }

    @SubscribeEvent static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var key = BuiltInRegistries.BLOCK.getKey(e.getPlacedBlock().getBlock());
        if (!key.getNamespace().equals("minecraft")) deed(p, Path.ARTIFICE, "pus/" + key, .5, null);
    }

    @SubscribeEvent static void trade(TradeWithVillagerEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var o = e.getMerchantOffer();
        deed(p, Path.COMERCIANTE, "troca/" + BuiltInRegistries.ITEM.getKey(o.getResult().getItem()) + "/" + BuiltInRegistries.ITEM.getKey(o.getItemCostA().item().value()), 1.6, null);
        var def = island(p);
        if (def != null) deed(p, Path.COMERCIANTE, "porto/" + def.id(), 5 + grade(p), "Fechei negócio em " + def.name() + ".");
        // Volume tambem conta, mas so ao dobrar o que ja foi negociado.
        var d = FbPerson.of(p).d;
        long sum = d.getLong("negociado") + FbMoney.value(o.getCostA()) + FbMoney.value(o.getResult());
        d.putLong("negociado", sum);
        if (sum >= Math.max(1000, d.getLong("negociado_marco") * 2)) { d.putLong("negociado_marco", sum); add(p, Path.COMERCIANTE, 6); }
    }

    /** Distancia de mar: cada trecho longo conta uma vez, na regiao em que aconteceu. */
    @SubscribeEvent static void sail(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 100 != 13 || p.isSpectator() || !SmpNpcs.smp(p.level())) return;
        if (island(p) != null || !(p.isPassenger() || FbShips.on(p) != null)) return;
        deed(p, Path.NAVEGADOR, "mar/" + (p.getBlockX() >> 9) + "," + (p.getBlockZ() >> 9), .7 + grade(p) * .25, null);
    }
}
