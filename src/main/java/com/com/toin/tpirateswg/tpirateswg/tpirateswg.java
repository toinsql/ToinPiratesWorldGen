package com.com.toin.tpirateswg.tpirateswg;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// IMPORTAÇÕES ADICIONADAS PARA O CLIENTE
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(tpirateswg.MODID)
public class tpirateswg {
    public static final String MODID = "tpirateswg";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> PIECE_TYPES = DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", BlockBehaviour.Properties.of().mapColor(MapColor.STONE));
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", new Item.Properties().food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType, net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> DUMMY_PIECE = PIECE_TYPES.register("dummy_piece", () -> (context, tag) -> new CustomBiomeStructureSpawner.DummyPiece(context, tag));

    // ====================================================================
    // ABA DO SEU MOD: "Pirates World Gen" COM O LOGUE POSE!
    // ====================================================================
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PIRATES_TAB = CREATIVE_MODE_TABS.register("pirates_tab", () -> CreativeModeTab.builder()
            .title(Component.literal("Toin's Pirates World Gen")) // Nome que vai aparecer na aba
            .icon(() -> ModRegistries.LOGUE_POSE.get().getDefaultInstance()) // Ícone da aba será o próprio Logue Pose
            .displayItems((parameters, output) -> {
                ModRegistries.LOG_POSES.forEach(pose -> output.accept(pose.get()));
                output.accept(ModRegistries.STUDIO_ITEM.get());
                output.accept(ModRegistries.STRUCTURE_DETECTOR.get());
                output.accept(ModRegistries.ASA_DO_SILENCIO.get());
                output.accept(ModRegistries.ASA_DA_RUINA.get());
                output.accept(ModRegistries.ASA_DA_ASCENSAO.get());
                output.accept(ModRegistries.ASA_DAS_CINZAS.get());
                output.accept(ModRegistries.FRAGMENTO_ESTELAR.get());
                for (int v : new int[]{10, 100, 1000, FbMoney.WAD}) output.accept(FbMoney.of(v));
                FbItems.all().forEach(i -> output.accept(i.get()));
                FbRelics.all().forEach(i -> output.accept(i.get()));
                output.accept(FbBlocks.MURAL_ITEM.get());
            }).build());

    public tpirateswg(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(StudioBiomeStore::registerPack);
        modEventBus.addListener(StudioTransfers::register);
        modEventBus.addListener(SmpHullSync::register);
        modEventBus.addListener(SmpVolcanoSmoke::register);
        modEventBus.addListener(SmpVolcanoPath::register);
        modEventBus.addListener(SmpVolcanoScene::register);
        modEventBus.addListener(SmpRemakeScene::register);
        modEventBus.addListener(SmpCartography::register);
        modEventBus.addListener(SmpSkyline::register);
        modEventBus.addListener(SmpLod::register);
        modEventBus.addListener(SmpClimate::register);
        modEventBus.addListener(SmpQuests::register);
        modEventBus.addListener(SmpTalk::register);
        modEventBus.addListener(FbNet::register);
        FbPerson.TYPES.register(modEventBus);
        FbMoney.COMPONENTS.register(modEventBus);
        FbItems.init();
        FbEntities.init();
        FbEffects.TYPES.register(modEventBus);
        FbRelics.register(modEventBus);
        FbBlocks.register(modEventBus);
        modEventBus.addListener(FbEntities::attributes);
        modEventBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, FbUnused::tabs);
        FbRoles.init(); FbFall.init(); FbBounty.init(); FbTheft.init(); FbLocks.init(); FbCrew.init(); SmpErrands.serverSide(); FbArrival.init(); FbPowers.init(); FbPort.init(); FbPush.init(); FbSkins.init(); FbLogin.init(); FbZenith.init(); FbKings.init();

        BLOCKS.register(modEventBus);
        SmpPastureNest.REGISTER.register(modEventBus);
        SmpBlocks.REGISTER.register(modEventBus);
        ITEMS.register(modEventBus);
        ModRegistries.ENTITIES.register(modEventBus);
        SmpAmbience.SOUNDS.register(modEventBus);
        modEventBus.addListener(ModRegistries::attributes);
        CREATIVE_MODE_TABS.register(modEventBus);
        PIECE_TYPES.register(modEventBus);
        SmpCanopyNest.REGISTER.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(FbOldPieces.class);
        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        ModRegistries.BIOME_SOURCES.register(modEventBus);
        ModRegistries.DENSITY_TYPES.register(modEventBus);
        ModRegistries.PLACEMENT_TYPES.register(modEventBus);
        ModRegistries.LOOT_MODIFIERS.register(modEventBus);
        ModRegistries.LOOT_ENTRIES.register(modEventBus);
        ModRegistries.CHUNK_GENERATORS.register(modEventBus);
        ModRegistries.ITEMS.register(modEventBus);

        NeoForge.EVENT_BUS.addListener(ModCommands::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(NaturalChunkGenerator::setInitialSpawn);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerAboutToStartEvent event) -> {
            CustomBiomeStructureSpawner.reloadStructures();
            CustomBiomeOreSpawner.reloadOres();
        });
        AeroPortalsCompat.register();
        StudioHttpServer.startServer();
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent e) -> e.enqueueWork(FbTrim::loaded));
        NeoForge.EVENT_BUS.addListener(FbTrim::count);

        // AQUI: Registramos a matemática do Logue Pose apenas se estivermos jogando (dist == CLIENT)
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FbTune.libraries();
            FbAnimations.register(modEventBus);
            FbProfile.register();
            modEventBus.addListener(ExampleModClient::onClientSetup);
            FbClient.register(modEventBus);
            modEventBus.addListener(ExampleModClient::registerPoseFrames);
            modEventBus.addListener(ExampleModClient::bakeTriplePoses);
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        BiomeDimensionSyncHelper.syncLegacyPreset();
        // Eagerly load island shape registry so no worker thread triggers file I/O during worldgen.
        IslandMath.IslandShapeRegistry.reload();
        CustomBiomeSurfaceHelper.reloadSurfaces();
        CustomBiomeStructureSpawner.reloadStructures();
        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }
        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());
        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");

        // Export all entity types to studio/game_entities.js for autocomplete
        try {
            java.io.File studioDir = new java.io.File("studio");
            if (!studioDir.exists()) studioDir.mkdirs();
            java.io.File file = new java.io.File(studioDir, "game_entities.js");
            StringBuilder sb = new StringBuilder();
            sb.append("const GAME_ENTITIES = [\n");
            for (net.minecraft.resources.ResourceLocation loc : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet()) {
                sb.append("  \"").append(loc.toString()).append("\",\n");
            }
            sb.append("];\n");
            java.nio.file.Files.writeString(file.toPath(), sb.toString(), java.nio.charset.StandardCharsets.UTF_8);
            LOGGER.info("[PiratesWG] Exported {} entities to studio/game_entities.js", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet().size());
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Failed to export entities to studio/game_entities.js", e);
        }
    }

    /** O Inferno fica no Overworld, onde piglins, brutes e hoglins virariam zumbis em 15 s. */
    @SubscribeEvent
    public void onHellNative(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof net.minecraft.server.level.ServerLevel level)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)
                || !SmpHell.active(gen.naturalBiomes(), event.getEntity().getBlockX())) return;
        if (event.getEntity() instanceof net.minecraft.world.entity.monster.piglin.AbstractPiglin piglin) piglin.setImmuneToZombification(true);
        else if (event.getEntity() instanceof net.minecraft.world.entity.monster.hoglin.Hoglin hoglin) hoglin.setImmuneToZombification(true);
    }

    @SubscribeEvent
    public void onLevelTick(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            DungeonManager.tick(serverLevel);
        }
    }
}
