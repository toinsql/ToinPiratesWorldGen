package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public class ModRegistries {
    public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, "tpirateswg");

    public static final DeferredRegister<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, "tpirateswg");

    // AQUI ESTÁ A LINHA QUE FALTAVA: A "gaveta" de itens do mod!
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("tpirateswg");
    public static final DeferredRegister<MapCodec<? extends net.minecraft.world.level.levelgen.DensityFunction>> DENSITY_TYPES =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, tpirateswg.MODID);

    public static final DeferredRegister<MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, tpirateswg.MODID);
    static { LOOT_MODIFIERS.register("loot_por_mar", () -> SmpLoot.CODEC); }
    public static final DeferredRegister<net.minecraft.world.level.storage.loot.entries.LootPoolEntryType> LOOT_ENTRIES =
            DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, tpirateswg.MODID);
    static final Supplier<net.minecraft.world.level.storage.loot.entries.LootPoolEntryType> OPTIONAL_ITEM =
            LOOT_ENTRIES.register("item_opcional", () -> new net.minecraft.world.level.storage.loot.entries.LootPoolEntryType(SmpOptionalItem.CODEC));
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, tpirateswg.MODID);

    static final Supplier<PlacementModifierType<SmpSkyRockFilter>> SKY_ROCK_FILTER =
            PLACEMENT_TYPES.register("sky_rock_filter", () -> () -> SmpSkyRockFilter.CODEC);

    static {
        DENSITY_TYPES.register("tectonic_input", TectonicInput.CODEC::codec);
        DENSITY_TYPES.register("shared_terrain_density", SharedTerrainDensity.CODEC::codec);
    }

    public static final Supplier<MapCodec<PiratesBiomeSource>> PIRATES_SOURCE =
            BIOME_SOURCES.register("gerador_de_fronteira", () -> PiratesBiomeSource.CODEC);

    public static final Supplier<MapCodec<PiratesChunkGenerator>> PIRATES_GENERATOR =
            CHUNK_GENERATORS.register("pirates_generator", () -> PiratesChunkGenerator.CODEC);

    public static final Supplier<MapCodec<NaturalBiomeSource>> NATURAL_SOURCE =
            BIOME_SOURCES.register("natural_islands", () -> NaturalBiomeSource.CODEC);
    public static final Supplier<MapCodec<NaturalChunkGenerator>> NATURAL_GENERATOR =
            CHUNK_GENERATORS.register("natural_islands", () -> NaturalChunkGenerator.CODEC);

    public static final Supplier<LoguePoseItem> LOGUE_POSE = pose("logue_pose", LogPoseSea.SALMOURA, 1);
    public static final Supplier<LoguePoseItem> LOGUE_POSE_LARIMAR = pose("logue_pose_larimar", LogPoseSea.LARIMAR, 1);
    public static final Supplier<LoguePoseItem> LOGUE_POSE_HELIOTROPIO = pose("logue_pose_heliotropio", LogPoseSea.HELIOTROPIO, 1);
    public static final Supplier<LoguePoseItem> TRIPLE_POSE_SALMOURA = pose("triple_logue_pose_salmoura", LogPoseSea.SALMOURA, 3);
    public static final Supplier<LoguePoseItem> TRIPLE_POSE_LARIMAR = pose("triple_logue_pose_larimar", LogPoseSea.LARIMAR, 3);
    public static final Supplier<LoguePoseItem> TRIPLE_POSE_HELIOTROPIO = pose("triple_logue_pose_heliotropio", LogPoseSea.HELIOTROPIO, 3);
    static final java.util.List<Supplier<LoguePoseItem>> LOG_POSES = java.util.List.of(LOGUE_POSE,
            LOGUE_POSE_LARIMAR, LOGUE_POSE_HELIOTROPIO, TRIPLE_POSE_SALMOURA, TRIPLE_POSE_LARIMAR, TRIPLE_POSE_HELIOTROPIO);

    private static Supplier<LoguePoseItem> pose(String id, LogPoseSea sea, int heads) {
        return ITEMS.register(id, () -> new LoguePoseItem(new Item.Properties().stacksTo(1), sea, heads));
    }

    // Registrando o Pirate Studio Item (Configurador de Biomas In-Game)
    public static final Supplier<Item> STUDIO_ITEM = ITEMS.register("pirate_studio",
            () -> new StudioItem(new Item.Properties().stacksTo(1)));

    // Registrando o Detector de Estruturas
    public static final Supplier<Item> STRUCTURE_DETECTOR = ITEMS.register("structure_detector",
            () -> new StructureDetectorItem(new Item.Properties().stacksTo(1)));

    // As 4 Angel Pieces únicas do SMP (Américio, Selênio, Afrodite, Núcleo do Inferno)
    public static final Supplier<Item> ASA_DO_SILENCIO = ITEMS.register("asa_do_silencio",
            () -> new SmpAngelPieces.AngelPieceItem(SmpAngelPieces.Piece.SILENCIO));
    public static final Supplier<Item> ASA_DA_RUINA = ITEMS.register("asa_da_ruina",
            () -> new SmpAngelPieces.AngelPieceItem(SmpAngelPieces.Piece.RUINA));
    public static final Supplier<Item> ASA_DA_ASCENSAO = ITEMS.register("asa_da_ascensao",
            () -> new SmpAngelPieces.AngelPieceItem(SmpAngelPieces.Piece.ASCENSAO));
    public static final Supplier<Item> ASA_DAS_CINZAS = ITEMS.register("asa_das_cinzas",
            () -> new SmpAngelPieces.AngelPieceItem(SmpAngelPieces.Piece.CINZAS));

    /** Caco de uma estrela que caiu. Usado ao ar livre, chama o ceu bonito: aurora de noite, arco-iris de dia. */
    public static final Supplier<Item> FRAGMENTO_ESTELAR = ITEMS.register("fragmento_estelar",
            () -> new SmpStarItem(new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, tpirateswg.MODID);
    public static final Supplier<net.minecraft.world.entity.EntityType<SmpNpcEntity>> NPC = ENTITIES.register("npc",
            () -> net.minecraft.world.entity.EntityType.Builder.of(SmpNpcEntity::new, net.minecraft.world.entity.MobCategory.MISC).sized(.6f, 1.95f).eyeHeight(1.62f).clientTrackingRange(10).build("npc"));

    static void attributes(net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) { event.put(NPC.get(), SmpNpcEntity.attributes().build()); }
}
