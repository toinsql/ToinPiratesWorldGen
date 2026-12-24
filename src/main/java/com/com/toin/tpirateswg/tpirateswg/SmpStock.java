package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Autor 24/12: nenhum bau, barril ou caixa das ilhas fica vazio. O que nasceu vazio recebe o que combina com o lugar. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpStock {
    private SmpStock() {}

    static final String MINE = "fb_meu", SEEN = "fb_visto";

    @SubscribeEvent static void placed(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof net.minecraft.world.entity.player.Player)) return;
        var be = event.getLevel().getBlockEntity(event.getPos());
        if (be instanceof RandomizableContainerBlockEntity) be.getPersistentData().putBoolean(MINE, true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void open(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ServerPlayer) fill(level, event.getPos());
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void broken(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getPlayer() instanceof ServerPlayer p && !p.isCreative()) fill(level, event.getPos());
    }

    static void fill(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity box) || !fresh(box)) return;
        var state = level.getBlockState(pos);
        // Bau duplo: as duas metades sao do mesmo dono.
        RandomizableContainerBlockEntity other = null;
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                && level.getBlockEntity(pos.relative(ChestBlock.getConnectedDirection(state))) instanceof RandomizableContainerBlockEntity o) {
            if (!fresh(o)) { box.getPersistentData().putBoolean(SEEN, true); return; }
            other = o;
        }
        box.getPersistentData().putBoolean(SEEN, true);
        if (other != null) other.getPersistentData().putBoolean(SEEN, true);
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        var src = g.naturalBiomes();
        var island = src.layout().cellAt(pos.getX(), pos.getZ());
        var def = src.chart().definition(island);
        if (def == null || island.interior(pos.getX(), pos.getZ()) < -200 && src.chart().atlas.realm(pos.getX()) != SmpAtlas.HELL) return;
        box.setLootTable(table(def.id(), box instanceof BarrelBlockEntity, pos.asLong() ^ level.getSeed()), SmpClimate.mix(pos.asLong() ^ level.getSeed()));
        box.setChanged();
        if (other != null) { other.setLootTable(table(def.id(), false, pos.asLong() * 31 ^ level.getSeed()), SmpClimate.mix(pos.asLong() * 31 ^ level.getSeed())); other.setChanged(); }
    }

    /** Barril que ja tem algo dentro ganha mais um pouco do lugar. */
    static void extra(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity box) || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        box.getPersistentData().putBoolean(SEEN, true);
        var def = g.naturalBiomes().chart().definition(g.naturalBiomes().layout().cellAt(pos.getX(), pos.getZ()));
        var table = level.getServer().reloadableRegistries().getLootTable(table(def == null ? "" : def.id(), false, pos.asLong()));
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(pos)).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        int slot = 0;
        for (var s : table.getRandomItems(params)) { while (slot < box.getContainerSize() && !box.getItem(slot).isEmpty()) slot++; if (slot >= box.getContainerSize()) break; box.setItem(slot, s); slot += 2; }
    }

    private static boolean fresh(RandomizableContainerBlockEntity box) {
        if (box instanceof ShulkerBoxBlockEntity || box.getLootTable() != null) return false;
        var data = box.getPersistentData();
        if (data.getBoolean(MINE) || data.getBoolean(SEEN)) return false;
        for (int i = 0; i < box.getContainerSize(); i++) if (!box.getItem(i).isEmpty()) return false;
        return true;
    }

    private static final List<String> CHEST = List.of("village/village_plains_house", "village/village_savanna_house", "village/village_taiga_house", "village/village_cartographer", "village/village_temple",
            "village/village_toolsmith", "village/village_weaponsmith", "simple_dungeon", "abandoned_mineshaft", "shipwreck_treasure", "stronghold_corridor");
    private static final List<String> BARREL = List.of("village/village_fisher", "village/village_butcher", "shipwreck_supply", "village/village_plains_house", "village/village_mason", "village/village_shepherd", "village/village_fletcher");
    /** Pistas no nome da ilha que mudam o que se guarda nela. */
    private static final Map<String, List<String>> THEMES = Map.ofEntries(
            Map.entry("inferno", List.of("nether_bridge", "ruined_portal", "bastion_other")), Map.entry("anel_", List.of("nether_bridge", "bastion_other", "bastion_bridge", "ruined_portal")),
            Map.entry("egito", List.of("desert_pyramid")), Map.entry("deserto", List.of("desert_pyramid", "village/village_desert_house")), Map.entry("areia", List.of("desert_pyramid", "village/village_desert_house")),
            Map.entry("ouro", List.of("desert_pyramid", "bastion_treasure", "village/village_temple")), Map.entry("dourada", List.of("bastion_treasure", "stronghold_corridor")),
            Map.entry("jaya", List.of("jungle_temple")), Map.entry("selva", List.of("jungle_temple")), Map.entry("indigena", List.of("jungle_temple", "village/village_savanna_house")),
            Map.entry("gelo", List.of("igloo_chest", "village/village_snowy_house")), Map.entry("nev", List.of("igloo_chest", "village/village_snowy_house")), Map.entry("natal", List.of("village/village_snowy_house", "woodland_mansion")),
            Map.entry("submer", List.of("underwater_ruin_big", "buried_treasure")), Map.entry("subaquatic", List.of("underwater_ruin_big", "buried_treasure")), Map.entry("sereias", List.of("underwater_ruin_big")), Map.entry("poseidon", List.of("underwater_ruin_big", "buried_treasure")),
            Map.entry("pirata", List.of("pillager_outpost", "shipwreck_treasure", "buried_treasure")), Map.entry("dominada", List.of("pillager_outpost", "stronghold_crossing", "village/village_weaponsmith")),
            Map.entry("castelo", List.of("woodland_mansion", "stronghold_crossing")), Map.entry("vampiros", List.of("woodland_mansion")), Map.entry("fantasma", List.of("shipwreck_treasure", "woodland_mansion")), Map.entry("halloween", List.of("woodland_mansion")),
            Map.entry("warden", List.of("ancient_city", "ancient_city_ice_box")), Map.entry("biblioteca", List.of("stronghold_library")), Map.entry("magos", List.of("stronghold_library", "woodland_mansion")),
            Map.entry("celeste", List.of("end_city_treasure", "stronghold_corridor")), Map.entry("deus", List.of("end_city_treasure")), Map.entry("arena", List.of("end_city_treasure", "stronghold_crossing")), Map.entry("coliseu", List.of("village/village_weaponsmith", "village/village_armorer")),
            Map.entry("espadachins", List.of("village/village_weaponsmith", "village/village_toolsmith")), Map.entry("mulheres", List.of("village/village_fletcher", "village/village_armorer")));

    static ResourceKey<LootTable> table(String island, boolean barrel, long salt) {
        var rng = new java.util.SplittableRandom(salt);
        var pool = barrel ? BARREL : CHEST;
        for (var e : THEMES.entrySet()) if (island.contains(e.getKey()) && rng.nextInt(barrel ? 5 : 100) < (barrel ? 1 : 65)) { pool = e.getValue(); break; }
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("chests/" + pool.get(rng.nextInt(pool.size()))));
    }
}
