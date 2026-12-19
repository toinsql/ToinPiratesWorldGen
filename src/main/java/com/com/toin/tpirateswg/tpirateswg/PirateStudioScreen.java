package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.*;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@OnlyIn(Dist.CLIENT)
public class PirateStudioScreen extends Screen {

    private final Screen parentScreen;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Active Navigation Tab
    public enum Tab {
        EXPLORER("📚 Biomas"),
        GENERAL("🏝️ Geral"),
        ATMOSPHERE("🎨 Cores"),
        MOBS("🦜 Mobs (3D)"),
        TREES("🌳 Árvores (3D)"),
        OCEAN("🌊 Oceano (3D)"),
        ORES("💎 Minérios"),
        SHAPES("📐 Ilhas (3D)"),
        STRUCTURES("⛵ Estruturas (3D)"),
        MISODE("⚙️ Misode"),
        PRESETS("⚡ Presets");

        public final String title;
        Tab(String title) { this.title = title; }
    }

    private Tab currentTab = Tab.EXPLORER;

    // 3D Viewport Orbit & Drag State
    private float previewRotationYaw = 45f;
    private float previewRotationPitch = 25f;
    private boolean isDraggingPreview = false;
    private double lastMouseX = 0;
    private double lastMouseY = 0;

    // ==========================================
    // BIOME CONFIGURATION STATE
    // ==========================================
    private String biomeId = "tropical_lagoon";
    private String biomeNamespace = tpirateswg.MODID;
    private JsonObject loadedBiomeDefinition;
    private JsonObject loadedBiomeProjection;
    private float temperature = 0.85f;
    private float downfall = 0.90f;
    private float creatureSpawnProb = 0.12f;
    private boolean hasPrecipitation = true;
    private String temperatureModifier = "none";
    private String grassColorModifier = "none";

    // Surface blocks
    private String surfaceTop = "minecraft:grass_block";
    private String surfaceUnder = "minecraft:dirt";
    private String surfaceUnderwater = "minecraft:sand";
    private String surfaceStone = "minecraft:stone";

    // Colors
    private String skyColor = "#77A8FF";
    private String fogColor = "#C0D8FF";
    private String waterColor = "#3F76E4";
    private String waterFogColor = "#050533";
    private String foliageColor = "#2D8C4E";
    private String grassColor = "#55C755";

    // Misode Extra Effects
    private String particleType = "minecraft:trial_omen";
    private float particleProbability = 0.01f;
    private String ambientSound = "minecraft:ambient.underwater";
    private String moodSound = "minecraft:ambient.cave";
    private String musicSound = "minecraft:music.overworld.jungle_and_forest";
    private boolean hasCaveCarvers = true;
    private boolean hasCanyonCarvers = true;

    // Ocean & Marine Features State (Supports Vanilla & Mods)
    private boolean oceanCorals = true;
    private String oceanCoralType = "minecraft:warm_ocean_vegetation";
    private int oceanCoralDensity = 8;
    private boolean oceanKelp = true;
    private int oceanKelpHeight = 12;
    private boolean oceanSeagrass = true;
    private boolean oceanSeaPickles = true;
    private boolean oceanMagmaVents = true;
    private boolean oceanBioluminescence = true;
    private String oceanFloorBlock = "minecraft:sand";
    private String oceanDeepBedBlock = "minecraft:gravel";
    private boolean oceanStormsEvent = true;
    private boolean oceanWhirlpoolsEvent = true;
    private boolean oceanGhostShipEvent = false;
    private final List<String> oceanStructures = new ArrayList<>(List.of(
            "minecraft:shipwreck",
            "minecraft:ocean_ruin_warm",
            "minecraft:monument"
    ));

    // Mob Spawns
    public static class MobEntry {
        public String entityId;
        public int weight;
        public int minCount;
        public int maxCount;

        public MobEntry(String entityId, int weight, int minCount, int maxCount) {
            this.entityId = entityId;
            this.weight = weight;
            this.minCount = minCount;
            this.maxCount = maxCount;
        }
    }

    private String currentMobCategory = "monster";
    private final Map<String, List<MobEntry>> mobSpawns = new LinkedHashMap<>();
    private String previewMobId = "minecraft:drowned";
    private LivingEntity cachedPreviewEntity = null;

    // Sorting Mode
    public enum SortMode {
        BY_MOD("Por Mod"),
        BY_NAME("Por Nome (A-Z)");

        public final String label;
        SortMode(String label) { this.label = label; }
    }

    // Mob Browser State
    private boolean showMobBrowser = false;
    private SortMode mobSortMode = SortMode.BY_MOD;
    private String mobBrowserSearch = "";
    private int mobBrowserPage = 0;
    private int mobSpawnPage = 0;
    private static final int MOBS_PER_PAGE = 7;

    // Block Browser State
    private boolean showBlockBrowser = false;
    private String blockBrowserTarget = "surfaceTop";
    private SortMode blockSortMode = SortMode.BY_MOD;
    private String blockBrowserSearch = "";
    private int blockBrowserPage = 0;
    private static final int BLOCKS_PER_PAGE = 7;

    // Structure Browser State
    private boolean showStructureBrowser = false;
    private SortMode structureSortMode = SortMode.BY_MOD;
    private String structureBrowserSearch = "";
    private int structureBrowserPage = 0;
    private int structureListPage = 0;
    private static final int STRUCTURES_PER_PAGE = 7;

    // Ores State
    private int orePage = 0;
    private EditBox editCustomOreInput;

    // Biomes Explorer State
    public static class BiomeFileInfo {
        public String id;
        public String filename;
        public File file;
        public JsonObject data;

        public BiomeFileInfo(String id, String filename, File file, JsonObject data) {
            this.id = id;
            this.filename = filename;
            this.file = file;
            this.data = data;
        }
    }
    private final List<BiomeFileInfo> existingBiomes = new ArrayList<>();
    private String explorerSearch = "";
    private int explorerPage = 0;
    private static final int BIOMES_PER_PAGE = 6;
    private BiomeFileInfo selectedExplorerBiome = null;

    // Tree Generator State
    private String treeTrunk = "minecraft:jungle_log";
    private String treeLeaf = "minecraft:jungle_leaves";
    private int treeDensity = 6;
    private int treeHeight = 9;
    private int treeRadius = 4;
    private int treeBendAngle = 18;
    private int treeCurveDir = 45;
    private int treeThickness = 1;
    private float treeWavyFactor = 0.2f;
    private int treeBranchSplits = 1;
    private String treePattern = "palm";
    private float treeBeesChance = 0.05f;
    private boolean treeVines = true;
    private boolean treeCocoa = false;
    
    private int editingOreIndex = -1;
    private boolean showOreEditDialog = false;

    // Custom Ores State
    public static class OreEntry {
        public String block;
        public String target;
        public int size;
        public int count;
        public int minY;
        public int maxY;
        public String pattern; // "uniform", "triangle", "buried"

        public OreEntry(String block, String target, int size, int count, int minY, int maxY) {
            this(block, target, size, count, minY, maxY, "uniform");
        }

        public OreEntry(String block, String target, int size, int count, int minY, int maxY, String pattern) {
            this.block = block;
            this.target = target;
            this.size = size;
            this.count = count;
            this.minY = minY;
            this.maxY = maxY;
            this.pattern = (pattern != null && !pattern.isBlank()) ? pattern : "uniform";
        }
    }
    private final List<OreEntry> customOres = new ArrayList<>();

    // Island Shapes Distribution
    private int shapeRound = 40;
    private int shapeStar = 5;
    private int shapeTrilobe = 25;
    private int shapePentagon = 10;
    private int shapeHexagon = 15;
    private int shapeAtoll = 5;

    public static class StructureEntry {
        public String id;
        public String placement; // "surface", "island_surface", "center", "borders", "peaks", "ocean_floor", "ocean_surface"
        public String zone; // "uniform", "center", "borders", "peaks", "outer_ring"
        public int weight; // 1 - 100
        public int maxCount; // 0 = unlimited, 1 = max 1 per island

        public StructureEntry(String id, String placement, String zone, int weight, int maxCount) {
            this.id = id;
            this.placement = placement;
            this.zone = zone;
            this.weight = weight;
            this.maxCount = maxCount;
        }
    }

    // Sea Spawn Region
    public static final String[] AVAILABLE_SEAS = {
            "mar_salmoura",
            "larimar",
            "mar_heliotropio",
            "polo_americio",
            "polo_selenio"
    };
    private String targetSea = "mar_salmoura";

    // Structures State
    private final List<StructureEntry> activeStructures = new ArrayList<>(List.of(
            new StructureEntry("minecraft:shipwreck", "ocean_floor", "uniform", 40, 1),
            new StructureEntry("minecraft:ocean_ruin_warm", "ocean_floor", "uniform", 30, 1)
    ));
    private String previewStructureId = "minecraft:shipwreck";
    private Map<BlockPos, BlockState> cachedStructureVoxels = null;
    private String cachedStructureId = "";
    private boolean isLoadingStructure = false;
    private boolean showStructureEditDialog = false;
    private int editingStructureIndex = -1;

    // Toast message for notifications
    private String toastMessage = "";
    private long toastExpiryTime = 0;

    // UI Widgets
    private EditBox editBiomeId;
    private EditBox editSurfaceTop;
    private EditBox editSurfaceUnder;
    private EditBox editSurfaceUnderwater;
    private EditBox editSurfaceStone;
    private EditBox editOceanFloor;
    private EditBox editOceanDeepBed;
    private EditBox editSkyColor;
    private EditBox editFogColor;
    private EditBox editWaterColor;
    private EditBox editWaterFogColor;
    private EditBox editFoliageColor;
    private EditBox editGrassColor;
    private EditBox editMobIdInput;
    private EditBox editMobBrowserSearch;
    private EditBox editBlockBrowserSearch;
    private EditBox editStructureBrowserSearch;
    private EditBox editCustomStructureInput;
    private EditBox editExplorerSearch;
    private EditBox editTreeTrunk;
    private EditBox editTreeLeaf;

    public PirateStudioScreen(Screen parentScreen) {
        super(Component.literal("Pirate Biome Creator Studio"));
        this.parentScreen = parentScreen;
        initDefaultData();
        scanExistingBiomes();
    }

    private void initDefaultData() {
        mobSpawns.put("monster", new ArrayList<>(List.of(
                new MobEntry("minecraft:drowned", 100, 2, 4),
                new MobEntry("minecraft:skeleton", 80, 1, 3),
                new MobEntry("minecraft:creeper", 60, 1, 2)
        )));
        mobSpawns.put("creature", new ArrayList<>(List.of(
                new MobEntry("minecraft:parrot", 40, 1, 2),
                new MobEntry("minecraft:pig", 30, 2, 4)
        )));
        mobSpawns.put("ambient", new ArrayList<>(List.of(
                new MobEntry("minecraft:bat", 10, 1, 2)
        )));
        mobSpawns.put("water_creature", new ArrayList<>(List.of(
                new MobEntry("minecraft:dolphin", 5, 1, 2),
                new MobEntry("minecraft:squid", 10, 2, 4)
        )));
        mobSpawns.put("water_ambient", new ArrayList<>(List.of(
                new MobEntry("minecraft:tropical_fish", 25, 4, 8)
        )));
        mobSpawns.put("axolotls", new ArrayList<>());
        mobSpawns.put("misc", new ArrayList<>());

        customOres.add(new OreEntry("minecraft:gold_ore", "minecraft:stone", 9, 4, -64, 32));
        customOres.add(new OreEntry("minecraft:diamond_ore", "minecraft:deepslate", 8, 2, -64, 16));
    }

    private File getBiomeDirectory() {
        File srcBiome = new File("src/main/resources/data/tpirateswg/worldgen/biome");
        if (srcBiome.exists()) return srcBiome;

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File candidate = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/biome");
            if (candidate.exists()) return candidate;
        }

        File dp = new File(FMLPaths.GAMEDIR.get().toFile(), "datapacks/tpirateswg_custom/data/tpirateswg/worldgen/biome");
        if (dp.exists()) return dp;

        return srcBiome;
    }

    private void scanExistingBiomes() {
        existingBiomes.clear();
        BiomeConfigDocuments.read(getBiomeDirectory()).forEach((id, biome) ->
                existingBiomes.add(new BiomeFileInfo(id.toString(), id.getPath() + ".json", null, biome)));
        if (!existingBiomes.isEmpty()) {
            if (selectedExplorerBiome == null || existingBiomes.stream().noneMatch(b -> b.id.equals(selectedExplorerBiome.id))) {
                selectedExplorerBiome = existingBiomes.get(0);
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        scanExistingBiomes();
        rebuildUI();
    }

    private net.minecraft.client.gui.Font getSafeFont() {
        if (this.font != null) return this.font;
        if (this.minecraft != null && this.minecraft.font != null) return this.minecraft.font;
        return Minecraft.getInstance().font;
    }

    private void rebuildUI() {
        this.clearWidgets();

        int topY = 32;
        int navHeight = 22;
        int tabWidth = (this.width - 20) / Tab.values().length;

        // Top Navigation Bar
        for (int i = 0; i < Tab.values().length; i++) {
            Tab tab = Tab.values()[i];
            int x = 10 + (i * tabWidth);
            boolean isSelected = (tab == currentTab);
            this.addRenderableWidget(Button.builder(
                    Component.literal((isSelected ? "§6§l" : "§7") + tab.title),
                    btn -> {
                        this.currentTab = tab;
                        this.showMobBrowser = false;
                        this.showBlockBrowser = false;
                        this.showStructureBrowser = false;
                        this.rebuildUI();
                    }
            ).tooltip(Tooltip.create(Component.literal("Acessar aba: " + tab.title)))
             .bounds(x, 6, tabWidth - 2, navHeight).build());
        }

        // Bottom Action Bar
        int bottomY = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("§6Gerar livro"), btn -> saveBiomeJsonDirectly())
                .tooltip(Tooltip.create(Component.literal("Salva um rascunho e entrega o código do bioma em um livro")))
                .bounds(10, bottomY, 130, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("🌐 Abrir Web Studio"), btn -> StudioClientBridge.openStudio())
          .tooltip(Tooltip.create(Component.literal("Abre o Studio deste cliente no navegador")))
          .bounds(145, bottomY, 130, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("✕ Fechar"), btn -> {
            if (this.minecraft != null) this.minecraft.setScreen(this.parentScreen);
        }).tooltip(Tooltip.create(Component.literal("Fechar o estúdio e retornar ao jogo")))
          .bounds(this.width - 90, bottomY, 80, 20).build());

        // Content Area Layout per Tab
        int contentY = topY + 6;

        if (showBlockBrowser) {
            buildBlockBrowserOverlay(15, contentY);
            return;
        }

        if (showStructureBrowser) {
            buildStructureBrowserOverlay(15, contentY);
            return;
        }

        switch (currentTab) {
            case EXPLORER -> buildExplorerTab(contentY);
            case GENERAL -> buildGeneralTab(contentY);
            case ATMOSPHERE -> buildAtmosphereTab(contentY);
            case MOBS -> buildMobsTab(contentY);
            case TREES -> buildTreesTab(contentY);
            case OCEAN -> buildOceanTab(contentY);
            case ORES -> buildOresTab(contentY);
            case SHAPES -> buildShapesTab(contentY);
            case STRUCTURES -> buildStructuresTab(contentY);
            case MISODE -> buildMisodeTab(contentY);
            case PRESETS -> buildPresetsTab(contentY);
        }

        updatePreviewEntity();
    }

    // ====================================================================
    // TAB 1: IN-GAME BIOMES EXPLORER & COMPLETE MULTI-SECTION LOADER
    // ====================================================================
    private void buildExplorerTab(int y) {
        int leftX = 15;
        int listW = 220;

        editExplorerSearch = new EditBox(getSafeFont(), leftX, y, listW, 18, Component.literal("Search Biomes"));
        editExplorerSearch.setValue(explorerSearch);
        editExplorerSearch.setResponder(val -> {
            this.explorerSearch = val;
            this.explorerPage = 0;
            rebuildUI();
        });
        this.addRenderableWidget(editExplorerSearch);

        String filter = explorerSearch.trim().toLowerCase();
        List<BiomeFileInfo> filtered = existingBiomes.stream()
                .filter(b -> b.id.toLowerCase().contains(filter) || b.filename.toLowerCase().contains(filter))
                .collect(Collectors.toList());

        int totalPages = Math.max(1, (int) Math.ceil((double) filtered.size() / BIOMES_PER_PAGE));
        if (explorerPage >= totalPages) explorerPage = totalPages - 1;

        int startIndex = explorerPage * BIOMES_PER_PAGE;
        int endIndex = Math.min(startIndex + BIOMES_PER_PAGE, filtered.size());

        int itemY = y + 24;
        for (int i = startIndex; i < endIndex; i++) {
            BiomeFileInfo biome = filtered.get(i);
            boolean isSel = (selectedExplorerBiome != null && selectedExplorerBiome.id.equals(biome.id));

            this.addRenderableWidget(Button.builder(
                    Component.literal((isSel ? "§6▶ §e" : "§7") + biome.id.replace("tpirateswg:", "")),
                    btn -> {
                        this.selectedExplorerBiome = biome;
                        try {
                            JsonObject freshData = biome.data;
                            if (biome.file != null && biome.file.exists()) {
                                try (FileReader reader = new FileReader(biome.file, StandardCharsets.UTF_8)) {
                                    freshData = JsonParser.parseReader(reader).getAsJsonObject();
                                } catch (Exception e) {
                                    tpirateswg.LOGGER.error("Failed to read biome file from disk", e);
                                }
                            }
                            loadBiomeDataFromJson(biome.id, freshData);
                            this.currentTab = Tab.GENERAL;
                            this.rebuildUI();
                            showToast("✔ Bioma " + biome.id + " carregado no editor!");
                        } catch (Exception e) {
                            tpirateswg.LOGGER.error("Error loading biome data into GUI", e);
                            showToast("❌ Erro ao carregar bioma: " + e.getMessage());
                        }
                    }
            ).tooltip(Tooltip.create(Component.literal("Clique para carregar este bioma no editor e modificar seus parâmetros")))
             .bounds(leftX, itemY + ((i - startIndex) * 22), listW, 20).build());
        }

        int pagY = itemY + (BIOMES_PER_PAGE * 22) + 2;
        this.addRenderableWidget(Button.builder(Component.literal("◀"), btn -> {
            if (explorerPage > 0) { explorerPage--; rebuildUI(); }
        }).bounds(leftX, pagY, 30, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((explorerPage + 1) + "/" + totalPages), btn -> {})
                .bounds(leftX + 34, pagY, listW - 68, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("▶"), btn -> {
            if (explorerPage < totalPages - 1) { explorerPage++; rebuildUI(); }
        }).bounds(leftX + listW - 30, pagY, 30, 18).build());

    }

    private void loadBiomeDataFromJson(String fullId, JsonObject data) {
        biomeNamespace = fullId.startsWith(StudioBiomeStore.PROJECT_NAMESPACE + ":")
                ? StudioBiomeStore.PROJECT_NAMESPACE : tpirateswg.MODID;
        if (data == null) return;
        String cleanName = fullId.replace("tpirateswg:", "").toLowerCase().trim();
        this.biomeId = cleanName;

        // Target Sea
        if (data.has("target_sea")) {
            this.targetSea = data.get("target_sea").getAsString();
        } else if (cleanName.contains("larimar")) {
            this.targetSea = "larimar";
        } else if (cleanName.contains("heliotropio")) {
            this.targetSea = "mar_heliotropio";
        } else if (cleanName.contains("americio")) {
            this.targetSea = "polo_americio";
        } else if (cleanName.contains("selenio")) {
            this.targetSea = "polo_selenio";
        } else {
            this.targetSea = "mar_salmoura";
        }

        // Climate
        if (data.has("temperature")) this.temperature = data.get("temperature").getAsFloat();
        if (data.has("downfall")) this.downfall = data.get("downfall").getAsFloat();
        if (data.has("has_precipitation")) this.hasPrecipitation = data.get("has_precipitation").getAsBoolean();
        if (data.has("temperature_modifier")) this.temperatureModifier = data.get("temperature_modifier").getAsString();
        if (data.has("creature_spawn_probability")) this.creatureSpawnProb = data.get("creature_spawn_probability").getAsFloat();

        // Effects / Atmosphere
        if (data.has("effects") && data.get("effects").isJsonObject()) {
            JsonObject eff = data.getAsJsonObject("effects");
            if (eff.has("sky_color")) this.skyColor = String.format("#%06X", eff.get("sky_color").getAsInt());
            if (eff.has("fog_color")) this.fogColor = String.format("#%06X", eff.get("fog_color").getAsInt());
            if (eff.has("water_color")) this.waterColor = String.format("#%06X", eff.get("water_color").getAsInt());
            if (eff.has("water_fog_color")) this.waterFogColor = String.format("#%06X", eff.get("water_fog_color").getAsInt());
            if (eff.has("foliage_color")) this.foliageColor = String.format("#%06X", eff.get("foliage_color").getAsInt());
            if (eff.has("grass_color")) this.grassColor = String.format("#%06X", eff.get("grass_color").getAsInt());
            if (eff.has("grass_color_modifier")) this.grassColorModifier = eff.get("grass_color_modifier").getAsString();

            if (eff.has("particle") && eff.get("particle").isJsonObject()) {
                JsonObject part = eff.getAsJsonObject("particle");
                if (part.has("options") && part.getAsJsonObject("options").has("type")) {
                    this.particleType = part.getAsJsonObject("options").get("type").getAsString();
                }
                if (part.has("probability")) this.particleProbability = part.get("probability").getAsFloat();
            }
            if (eff.has("mood_sound") && eff.getAsJsonObject("mood_sound").has("sound")) {
                this.moodSound = eff.getAsJsonObject("mood_sound").get("sound").getAsString();
            }
            if (eff.has("music") && eff.getAsJsonObject("music").has("sound")) {
                this.musicSound = eff.getAsJsonObject("music").get("sound").getAsString();
            }
        }

        // Surface Blocks
        if (data.has("surface_blocks") && data.get("surface_blocks").isJsonObject()) {
            JsonObject sb = data.getAsJsonObject("surface_blocks");
            if (sb.has("top")) this.surfaceTop = sb.get("top").getAsString();
            if (sb.has("under")) this.surfaceUnder = sb.get("under").getAsString();
            if (sb.has("underwater")) this.surfaceUnderwater = sb.get("underwater").getAsString();
            if (sb.has("stone")) this.surfaceStone = sb.get("stone").getAsString();
        } else {
            if (cleanName.contains("radioativo")) {
                this.surfaceTop = "minecraft:podzol";
                this.surfaceUnder = "minecraft:dirt";
                this.surfaceUnderwater = "minecraft:mud";
                this.surfaceStone = "minecraft:deepslate";
            } else if (cleanName.contains("selenio")) {
                this.surfaceTop = "minecraft:purple_concrete_powder";
                this.surfaceUnder = "minecraft:purple_concrete";
                this.surfaceUnderwater = "minecraft:obsidian";
                this.surfaceStone = "minecraft:end_stone";
            } else if (cleanName.contains("salmoura")) {
                this.surfaceTop = "minecraft:sand";
                this.surfaceUnder = "minecraft:sandstone";
                this.surfaceUnderwater = "minecraft:prismarine";
                this.surfaceStone = "minecraft:stone";
            } else if (cleanName.contains("snowy") || cleanName.contains("ice")) {
                this.surfaceTop = "minecraft:snow_block";
                this.surfaceUnder = "minecraft:dirt";
                this.surfaceUnderwater = "minecraft:ice";
                this.surfaceStone = "minecraft:stone";
            } else if (cleanName.contains("larimar")) {
                this.surfaceTop = "minecraft:light_blue_concrete_powder";
                this.surfaceUnder = "minecraft:clay";
                this.surfaceUnderwater = "minecraft:prismarine_bricks";
                this.surfaceStone = "minecraft:calcite";
            } else if (cleanName.contains("heliotropio")) {
                this.surfaceTop = "minecraft:moss_block";
                this.surfaceUnder = "minecraft:mud";
                this.surfaceUnderwater = "minecraft:clay";
                this.surfaceStone = "minecraft:tuff";
            } else {
                this.surfaceTop = "minecraft:grass_block";
                this.surfaceUnder = "minecraft:dirt";
                this.surfaceUnderwater = "minecraft:sand";
                this.surfaceStone = "minecraft:stone";
            }
        }
        this.oceanFloorBlock = this.surfaceUnderwater;

        // Shape Distribution
        if (data.has("shape_distribution") && data.get("shape_distribution").isJsonObject()) {
            JsonObject sd = data.getAsJsonObject("shape_distribution");
            if (sd.has("round")) this.shapeRound = sd.get("round").getAsInt();
            if (sd.has("star")) this.shapeStar = sd.get("star").getAsInt();
            if (sd.has("trilobe")) this.shapeTrilobe = sd.get("trilobe").getAsInt();
            if (sd.has("pentagon")) this.shapePentagon = sd.get("pentagon").getAsInt();
            if (sd.has("hexagon")) this.shapeHexagon = sd.get("hexagon").getAsInt();
            if (sd.has("atoll")) this.shapeAtoll = sd.get("atoll").getAsInt();
        }

        // Tree Configuration
        if (data.has("treeConfig") && data.get("treeConfig").isJsonObject()) {
            JsonObject tc = data.getAsJsonObject("treeConfig");
            if (tc.has("trunk")) this.treeTrunk = tc.get("trunk").getAsString();
            if (tc.has("leaves")) this.treeLeaf = tc.get("leaves").getAsString();
            if (tc.has("foliagePattern")) this.treePattern = tc.get("foliagePattern").getAsString();
            if (tc.has("height")) this.treeHeight = tc.get("height").getAsInt();
            if (tc.has("vines")) this.treeVines = tc.get("vines").getAsBoolean();
            if (tc.has("beesChance")) this.treeBeesChance = tc.get("beesChance").getAsFloat();
            if (tc.has("curveDir")) this.treeCurveDir = tc.get("curveDir").getAsInt();
            if (tc.has("bendAngle")) this.treeBendAngle = tc.get("bendAngle").getAsInt();
            if (tc.has("thickness")) this.treeThickness = tc.get("thickness").getAsInt();
            if (tc.has("wavyFactor")) this.treeWavyFactor = tc.get("wavyFactor").getAsFloat();
            if (tc.has("branchSplits")) this.treeBranchSplits = tc.get("branchSplits").getAsInt();
        } else {
            if (cleanName.contains("radioativo")) {
                this.treeTrunk = "minecraft:dark_oak_log";
                this.treeLeaf = "minecraft:dark_oak_leaves";
                this.treePattern = "blob";
                this.treeHeight = 8;
                this.treeBeesChance = 0.0f;
                this.treeVines = true;
            } else if (cleanName.contains("selenio")) {
                this.treeTrunk = "minecraft:warped_stem";
                this.treeLeaf = "minecraft:warped_wart_block";
                this.treePattern = "palm";
                this.treeHeight = 9;
                this.treeBeesChance = 0.0f;
                this.treeVines = false;
            } else if (cleanName.contains("salmoura")) {
                this.treeTrunk = "minecraft:acacia_log";
                this.treeLeaf = "minecraft:acacia_leaves";
                this.treePattern = "palm";
                this.treeHeight = 8;
                this.treeBeesChance = 0.05f;
                this.treeVines = false;
            } else if (cleanName.contains("birch")) {
                this.treeTrunk = "minecraft:birch_log";
                this.treeLeaf = "minecraft:birch_leaves";
                this.treePattern = "sphere";
                this.treeHeight = 7;
                this.treeBeesChance = 0.10f;
                this.treeVines = false;
            } else if (cleanName.contains("snowy") || cleanName.contains("taiga")) {
                this.treeTrunk = "minecraft:spruce_log";
                this.treeLeaf = "minecraft:spruce_leaves";
                this.treePattern = "pine";
                this.treeHeight = 10;
                this.treeBeesChance = 0.0f;
                this.treeVines = false;
            } else {
                this.treeTrunk = "minecraft:jungle_log";
                this.treeLeaf = "minecraft:jungle_leaves";
                this.treePattern = "palm";
                this.treeHeight = 9;
                this.treeBeesChance = 0.05f;
                this.treeVines = true;
            }
        }

        // Ocean Marine Config
        if (data.has("ocean_marine_config") && data.get("ocean_marine_config").isJsonObject()) {
            JsonObject oc = data.getAsJsonObject("ocean_marine_config");
            if (oc.has("corals")) this.oceanCorals = oc.get("corals").getAsBoolean();
            if (oc.has("kelp")) this.oceanKelp = oc.get("kelp").getAsBoolean();
            if (oc.has("seagrass")) this.oceanSeagrass = oc.get("seagrass").getAsBoolean();
            if (oc.has("sea_pickles")) this.oceanSeaPickles = oc.get("sea_pickles").getAsBoolean();
            if (oc.has("magma_vents")) this.oceanMagmaVents = oc.get("magma_vents").getAsBoolean();
            if (oc.has("bioluminescence")) this.oceanBioluminescence = oc.get("bioluminescence").getAsBoolean();
            if (oc.has("storms_event")) this.oceanStormsEvent = oc.get("storms_event").getAsBoolean();
            if (oc.has("whirlpools_event")) this.oceanWhirlpoolsEvent = oc.get("whirlpools_event").getAsBoolean();
            if (oc.has("ghost_ship_event")) this.oceanGhostShipEvent = oc.get("ghost_ship_event").getAsBoolean();
        }

        // Custom Ores
        this.customOres.clear();
        if (data.has("custom_ores") && data.get("custom_ores").isJsonArray()) {
            for (JsonElement el : data.getAsJsonArray("custom_ores")) {
                if (el != null && el.isJsonObject()) {
                    JsonObject o = el.getAsJsonObject();
                    String blk = o.has("block") ? o.get("block").getAsString() : "minecraft:iron_ore";
                    String tgt = o.has("target") ? o.get("target").getAsString() : "minecraft:stone";
                    int sz = o.has("size") ? o.get("size").getAsInt() : 8;
                    int ct = o.has("count") ? o.get("count").getAsInt() : 6;
                    int minY = o.has("minY") ? o.get("minY").getAsInt() : -32;
                    int maxY = o.has("maxY") ? o.get("maxY").getAsInt() : 80;
                    String pat = o.has("pattern") ? o.get("pattern").getAsString() : (o.has("triangle") && o.get("triangle").getAsBoolean() ? "triangle" : "uniform");
                    customOres.add(new OreEntry(blk, tgt, sz, ct, minY, maxY, pat));
                }
            }
        } else if (data.has("features") && data.get("features").isJsonArray()) {
            JsonArray feats = data.getAsJsonArray("features");
            for (JsonElement stepEl : feats) {
                if (stepEl != null && stepEl.isJsonArray()) {
                    for (JsonElement el : stepEl.getAsJsonArray()) {
                        if (el == null) continue;
                        String str = el.getAsString().toLowerCase();
                        if (str.contains("gold")) customOres.add(new OreEntry("minecraft:gold_ore", "minecraft:stone", 9, 4, -64, 32));
                        else if (str.contains("diamond")) customOres.add(new OreEntry("minecraft:diamond_ore", "minecraft:deepslate", 8, 2, -64, 16));
                        else if (str.contains("emerald")) customOres.add(new OreEntry("minecraft:emerald_ore", "minecraft:stone", 4, 3, -16, 64));
                        else if (str.contains("copper")) customOres.add(new OreEntry("minecraft:copper_ore", "minecraft:stone", 10, 6, -16, 112));
                        else if (str.contains("iron")) customOres.add(new OreEntry("minecraft:iron_ore", "minecraft:stone", 9, 8, -32, 80));
                        else if (str.contains("coal")) customOres.add(new OreEntry("minecraft:coal_ore", "minecraft:stone", 17, 16, 0, 192));
                        else if (str.contains("lapis")) customOres.add(new OreEntry("minecraft:lapis_ore", "minecraft:stone", 7, 2, -64, 64));
                        else if (str.contains("redstone")) customOres.add(new OreEntry("minecraft:redstone_ore", "minecraft:stone", 8, 4, -64, 16));
                    }
                }
            }
        }
        if (this.customOres.isEmpty()) {
            customOres.add(new OreEntry("minecraft:gold_ore", "minecraft:stone", 9, 4, -64, 32));
            customOres.add(new OreEntry("minecraft:diamond_ore", "minecraft:deepslate", 8, 2, -64, 16));
        }

        // Carvers
        if (data.has("carvers") && data.getAsJsonObject("carvers").has("air")) {
            JsonArray ca = data.getAsJsonObject("carvers").getAsJsonArray("air");
            boolean cave = false, canyon = false;
            for (JsonElement el : ca) {
                if (el.getAsString().contains("cave")) cave = true;
                if (el.getAsString().contains("canyon")) canyon = true;
            }
            this.hasCaveCarvers = cave;
            this.hasCanyonCarvers = canyon;
        }

        // Structures
        this.activeStructures.clear();
        if (data.has("structures") && data.get("structures").isJsonArray()) {
            for (JsonElement el : data.getAsJsonArray("structures")) {
                if (el != null && el.isJsonObject()) {
                    JsonObject sObj = el.getAsJsonObject();
                    String name = sObj.has("name") ? sObj.get("name").getAsString() : (sObj.has("id") ? sObj.get("id").getAsString() : "");
                    String placement = sObj.has("placement") ? sObj.get("placement").getAsString() : "surface";
                    String zone = sObj.has("zone") ? sObj.get("zone").getAsString() : "uniform";
                    int weight = sObj.has("weight") ? sObj.get("weight").getAsInt() : 40;
                    int maxCount = sObj.has("max_count") ? sObj.get("max_count").getAsInt() : (sObj.has("max") ? sObj.get("max").getAsInt() : 0);
                    if (!name.isBlank()) activeStructures.add(new StructureEntry(name, placement, zone, weight, maxCount));
                } else if (el != null && el.isJsonPrimitive()) {
                    String name = el.getAsString();
                    if (!name.isBlank()) activeStructures.add(new StructureEntry(name, "surface", "uniform", 40, 0));
                }
            }
        }
        if (this.activeStructures.isEmpty()) {
            activeStructures.add(new StructureEntry("minecraft:shipwreck", "ocean_floor", "uniform", 40, 1));
            activeStructures.add(new StructureEntry("minecraft:ocean_ruin_warm", "ocean_floor", "uniform", 30, 1));
        }
        this.previewStructureId = activeStructures.get(0).id;

        // Mobs / Spawners
        if (data.has("spawners") && data.get("spawners").isJsonObject()) {
            JsonObject sp = data.getAsJsonObject("spawners");
            for (String cat : mobSpawns.keySet()) {
                List<MobEntry> list = mobSpawns.get(cat);
                list.clear();
                if (sp.has(cat) && sp.get(cat).isJsonArray()) {
                    JsonArray arr = sp.getAsJsonArray(cat);
                    for (JsonElement el : arr) {
                        if (el != null && el.isJsonObject()) {
                            JsonObject mObj = el.getAsJsonObject();
                            String type = mObj.has("type") ? mObj.get("type").getAsString() : "minecraft:zombie";
                            int weight = mObj.has("weight") ? mObj.get("weight").getAsInt() : 100;
                            int min = mObj.has("minCount") ? mObj.get("minCount").getAsInt() : 1;
                            int max = mObj.has("maxCount") ? mObj.get("maxCount").getAsInt() : 4;
                            list.add(new MobEntry(type, weight, min, max));
                        }
                    }
                }
            }
        }

        // Reset all navigation pages so all tabs display their first page
        this.mobSpawnPage = 0;
        this.mobBrowserPage = 0;
        this.structureListPage = 0;
        this.structureBrowserPage = 0;
        this.blockBrowserPage = 0;
        this.orePage = 0;
        loadedBiomeDefinition = data.deepCopy();
        loadedBiomeProjection = buildBiomeJson();
    }

    // ====================================================================
    // TAB 2: GENERAL & SURFACE
    // ====================================================================
    private void buildGeneralTab(int y) {
        int leftX = 20;
        int inputWidth = 200;

        editBiomeId = new EditBox(getSafeFont(), leftX, y + 14, inputWidth, 18, Component.literal("Biome ID"));
        editBiomeId.setValue(biomeId);
        editBiomeId.setResponder(val -> this.biomeId = val);
        this.addRenderableWidget(editBiomeId);

        int col2X = leftX + inputWidth + 20;
        editSurfaceTop = new EditBox(getSafeFont(), col2X, y + 14, 150, 18, Component.literal("Top Block"));
        editSurfaceTop.setValue(surfaceTop);
        editSurfaceTop.setResponder(val -> this.surfaceTop = val);
        this.addRenderableWidget(editSurfaceTop);
        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("surfaceTop"))
                .tooltip(Tooltip.create(Component.literal("Buscar bloco na lista completa de blocos do jogo e mods")))
                .bounds(col2X + 154, y + 14, 24, 18).build());

        editSurfaceUnder = new EditBox(getSafeFont(), col2X, y + 44, 150, 18, Component.literal("Under Block"));
        editSurfaceUnder.setValue(surfaceUnder);
        editSurfaceUnder.setResponder(val -> this.surfaceUnder = val);
        this.addRenderableWidget(editSurfaceUnder);
        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("surfaceUnder"))
                .tooltip(Tooltip.create(Component.literal("Buscar bloco subsuperficial (camada abaixo do topo)")))
                .bounds(col2X + 154, y + 44, 24, 18).build());

        editSurfaceUnderwater = new EditBox(getSafeFont(), col2X, y + 74, 150, 18, Component.literal("Underwater Bed"));
        editSurfaceUnderwater.setValue(surfaceUnderwater);
        editSurfaceUnderwater.setResponder(val -> {
            this.surfaceUnderwater = val;
            this.oceanFloorBlock = val;
        });
        this.addRenderableWidget(editSurfaceUnderwater);
        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("surfaceUnderwater"))
                .tooltip(Tooltip.create(Component.literal("Buscar bloco do leito aquático/marinho")))
                .bounds(col2X + 154, y + 74, 24, 18).build());

        editSurfaceStone = new EditBox(getSafeFont(), col2X, y + 104, 150, 18, Component.literal("Stone Bed"));
        editSurfaceStone.setValue(surfaceStone);
        editSurfaceStone.setResponder(val -> this.surfaceStone = val);
        this.addRenderableWidget(editSurfaceStone);
        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("surfaceStone"))
                .tooltip(Tooltip.create(Component.literal("Buscar bloco base de pedra da ilha")))
                .bounds(col2X + 154, y + 104, 24, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Temp: " + String.format("%.2f", temperature)), btn -> {
            temperature += 0.1f;
            if (temperature > 2.0f) temperature = -0.7f;
            btn.setMessage(Component.literal("Temp: " + String.format("%.2f", temperature)));
        }).tooltip(Tooltip.create(Component.literal("Temperatura: Controla congelamento de água, neve e cálculo de cores de folhagens")))
          .bounds(leftX, y + 50, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Umidade: " + String.format("%.2f", downfall)), btn -> {
            downfall += 0.1f;
            if (downfall > 1.0f) downfall = 0.0f;
            btn.setMessage(Component.literal("Umidade: " + String.format("%.2f", downfall)));
        }).tooltip(Tooltip.create(Component.literal("Downfall / Umidade: Controla a frequência de chuva e vegetação viçosa")))
          .bounds(leftX + 100, y + 50, 95, 20).build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("Chuva / Neve (Precipitation)"), getSafeFont())
                .pos(leftX, y + 76)
                .selected(hasPrecipitation)
                .onValueChange((cb, val) -> this.hasPrecipitation = val)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("🌊 Mar: §b" + targetSea), btn -> {
            int currentIdx = 0;
            for (int i = 0; i < AVAILABLE_SEAS.length; i++) {
                if (AVAILABLE_SEAS[i].equals(targetSea)) {
                    currentIdx = (i + 1) % AVAILABLE_SEAS.length;
                    break;
                }
            }
            targetSea = AVAILABLE_SEAS[currentIdx];
            btn.setMessage(Component.literal("🌊 Mar: §b" + targetSea));
        }).tooltip(Tooltip.create(Component.literal("Região oceânica / Mar onde este bioma irá gerar exclusivamente (larimar, mar_heliotropio, mar_salmoura, polo_americio, polo_selenio)")))
          .bounds(leftX, y + 104, 200, 20).build());
    }

    private void openBlockPicker(String targetField) {
        this.blockBrowserTarget = targetField;
        this.showBlockBrowser = true;
        this.blockBrowserPage = 0;
        rebuildUI();
    }

    // ====================================================================
    // UNIVERSAL BLOCK BROWSER OVERLAY
    // ====================================================================
    private void buildBlockBrowserOverlay(int leftX, int y) {
        int listW = 280;

        editBlockBrowserSearch = new EditBox(getSafeFont(), leftX, y, 160, 18, Component.literal("Search Blocks"));
        editBlockBrowserSearch.setValue(blockBrowserSearch);
        editBlockBrowserSearch.setResponder(val -> {
            this.blockBrowserSearch = val;
            this.blockBrowserPage = 0;
            rebuildUI();
        });
        this.addRenderableWidget(editBlockBrowserSearch);

        this.addRenderableWidget(Button.builder(
                Component.literal("Ord: §e" + blockSortMode.label),
                btn -> {
                    blockSortMode = (blockSortMode == SortMode.BY_NAME) ? SortMode.BY_MOD : SortMode.BY_NAME;
                    rebuildUI();
                }
        ).tooltip(Tooltip.create(Component.literal("Alternar ordenação entre agrupamento por Mod ou ordem alfabética")))
         .bounds(leftX + 165, y, 115, 18).build());

        List<String> allBlockIds = BuiltInRegistries.BLOCK.keySet().stream()
                .map(ResourceLocation::toString)
                .collect(Collectors.toList());

        String filter = blockBrowserSearch.trim().toLowerCase();
        List<String> filteredBlocks = allBlockIds.stream()
                .filter(id -> id.toLowerCase().contains(filter))
                .collect(Collectors.toList());

        if (blockSortMode == SortMode.BY_MOD) {
            filteredBlocks.sort((a, b) -> {
                String modA = a.split(":")[0];
                String modB = b.split(":")[0];
                int modComp = modA.compareTo(modB);
                return modComp != 0 ? modComp : a.compareTo(b);
            });
        } else {
            filteredBlocks.sort(String::compareTo);
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) filteredBlocks.size() / BLOCKS_PER_PAGE));
        if (blockBrowserPage >= totalPages) blockBrowserPage = totalPages - 1;

        int startIndex = blockBrowserPage * BLOCKS_PER_PAGE;
        int endIndex = Math.min(startIndex + BLOCKS_PER_PAGE, filteredBlocks.size());

        int itemY = y + 22;
        for (int i = startIndex; i < endIndex; i++) {
            String blockId = filteredBlocks.get(i);
            String modName = blockId.contains(":") ? blockId.split(":")[0] : "minecraft";
            String simpleName = blockId.contains(":") ? blockId.split(":")[1] : blockId;

            this.addRenderableWidget(Button.builder(
                    Component.literal("§e" + simpleName + " §8(" + modName + ")"),
                    btn -> {
                        applySelectedBlock(blockId);
                        this.showBlockBrowser = false;
                        rebuildUI();
                        showToast("Bloco selecionado: " + blockId);
                    }
            ).tooltip(Tooltip.create(Component.literal("Clique para aplicar: " + blockId)))
             .bounds(leftX, itemY + ((i - startIndex) * 20), listW, 18).build());
        }

        int pagY = itemY + (BLOCKS_PER_PAGE * 20) + 2;
        this.addRenderableWidget(Button.builder(Component.literal("◀"), btn -> {
            if (blockBrowserPage > 0) { blockBrowserPage--; rebuildUI(); }
        }).bounds(leftX, pagY, 30, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((blockBrowserPage + 1) + "/" + totalPages), btn -> {})
                .bounds(leftX + 34, pagY, listW - 68, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("▶"), btn -> {
            if (blockBrowserPage < totalPages - 1) { blockBrowserPage++; rebuildUI(); }
        }).bounds(leftX + listW - 30, pagY, 30, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("↩ Cancelar / Voltar"), btn -> {
            this.showBlockBrowser = false;
            rebuildUI();
        }).bounds(leftX, pagY + 22, listW, 20).build());
    }

    private void applySelectedBlock(String blockId) {
        switch (blockBrowserTarget) {
            case "surfaceTop" -> this.surfaceTop = blockId;
            case "surfaceUnder" -> this.surfaceUnder = blockId;
            case "surfaceUnderwater" -> {
                this.surfaceUnderwater = blockId;
                this.oceanFloorBlock = blockId;
            }
            case "surfaceStone" -> this.surfaceStone = blockId;
            case "treeTrunk" -> this.treeTrunk = blockId;
            case "treeLeaf" -> this.treeLeaf = blockId;
            case "oceanFloor" -> this.oceanFloorBlock = blockId;
            case "oceanDeepBed" -> this.oceanDeepBedBlock = blockId;
            case "customOre" -> {
                if (editCustomOreInput != null) {
                    editCustomOreInput.setValue(blockId);
                }
            }
            case "editingOreBlock" -> {
                if (editingOreIndex >= 0 && editingOreIndex < customOres.size()) {
                    customOres.get(editingOreIndex).block = blockId;
                }
            }
            case "editingOreTarget" -> {
                if (editingOreIndex >= 0 && editingOreIndex < customOres.size()) {
                    customOres.get(editingOreIndex).target = blockId;
                }
            }
        }
    }

    // ====================================================================
    // TAB 3: ATMOSPHERE & COLORS
    // ====================================================================
    private void buildAtmosphereTab(int y) {
        int leftX = 30;
        int inputW = 140;

        editSkyColor = new EditBox(getSafeFont(), leftX, y + 16, inputW, 18, Component.literal("Sky Color"));
        editSkyColor.setValue(skyColor);
        editSkyColor.setResponder(val -> this.skyColor = val);
        this.addRenderableWidget(editSkyColor);

        editFogColor = new EditBox(getSafeFont(), leftX, y + 54, inputW, 18, Component.literal("Fog Color"));
        editFogColor.setValue(fogColor);
        editFogColor.setResponder(val -> this.fogColor = val);
        this.addRenderableWidget(editFogColor);

        editWaterColor = new EditBox(getSafeFont(), leftX, y + 92, inputW, 18, Component.literal("Water Color"));
        editWaterColor.setValue(waterColor);
        editWaterColor.setResponder(val -> this.waterColor = val);
        this.addRenderableWidget(editWaterColor);

        int col2X = leftX + inputW + 70;
        editWaterFogColor = new EditBox(getSafeFont(), col2X, y + 16, inputW, 18, Component.literal("Water Fog"));
        editWaterFogColor.setValue(waterFogColor);
        editWaterFogColor.setResponder(val -> this.waterFogColor = val);
        this.addRenderableWidget(editWaterFogColor);

        editFoliageColor = new EditBox(getSafeFont(), col2X, y + 54, inputW, 18, Component.literal("Foliage Color"));
        editFoliageColor.setValue(foliageColor);
        editFoliageColor.setResponder(val -> this.foliageColor = val);
        this.addRenderableWidget(editFoliageColor);

        editGrassColor = new EditBox(getSafeFont(), col2X, y + 92, inputW, 18, Component.literal("Grass Color"));
        editGrassColor.setValue(grassColor);
        editGrassColor.setResponder(val -> this.grassColor = val);
        this.addRenderableWidget(editGrassColor);
    }

    // ====================================================================
    // TAB 4: MOBS & SPAWNS
    // ====================================================================
    private void buildMobsTab(int y) {
        int leftX = 15;
        int listWidth = 260;

        if (showMobBrowser) {
            buildMobBrowserOverlay(leftX, y);
            return;
        }

        String[] cats = {"monster", "creature", "ambient", "water_creature", "water_ambient"};
        int catBtnW = listWidth / cats.length;
        for (int i = 0; i < cats.length; i++) {
            String cat = cats[i];
            boolean active = cat.equals(currentMobCategory);
            this.addRenderableWidget(Button.builder(Component.literal((active ? "§6§l" : "§7") + cat.substring(0, Math.min(3, cat.length())).toUpperCase()), btn -> {
                currentMobCategory = cat;
                rebuildUI();
            }).tooltip(Tooltip.create(Component.literal("Categoria de spawn: " + cat)))
              .bounds(leftX + (i * catBtnW), y, catBtnW - 1, 18).build());
        }

        List<MobEntry> entries = mobSpawns.getOrDefault(currentMobCategory, new ArrayList<>());
        int entryY = y + 22;

        int totalPages = Math.max(1, (int) Math.ceil((double) entries.size() / 4));
        if (mobSpawnPage >= totalPages) mobSpawnPage = totalPages - 1;
        if (mobSpawnPage < 0) mobSpawnPage = 0;

        int startIndex = mobSpawnPage * 4;
        int endIndex = Math.min(startIndex + 4, entries.size());

        for (int i = startIndex; i < endIndex; i++) {
            MobEntry entry = entries.get(i);
            int idx = i;
            int displayIdx = i - startIndex;

            this.addRenderableWidget(Button.builder(Component.literal("§b" + entry.entityId.replace("minecraft:", "")), btn -> {
                this.previewMobId = entry.entityId;
                updatePreviewEntity();
            }).tooltip(Tooltip.create(Component.literal("Clique para visualizar o modelo 3D ao vivo deste mob")))
              .bounds(leftX, entryY + (displayIdx * 22), 140, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("W:" + entry.weight), btn -> {
                entry.weight = (entry.weight >= 100) ? 10 : entry.weight + 20;
                btn.setMessage(Component.literal("W:" + entry.weight));
            }).tooltip(Tooltip.create(Component.literal("Peso de spawn relativo na categoria")))
              .bounds(leftX + 144, entryY + (displayIdx * 22), 45, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal(entry.minCount + "-" + entry.maxCount), btn -> {
                entry.maxCount = (entry.maxCount >= 6) ? 2 : entry.maxCount + 1;
                btn.setMessage(Component.literal(entry.minCount + "-" + entry.maxCount));
            }).tooltip(Tooltip.create(Component.literal("Contagem mínima e máxima por grupo")))
              .bounds(leftX + 192, entryY + (displayIdx * 22), 42, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("§c✕"), btn -> {
                entries.remove(idx);
                rebuildUI();
            }).tooltip(Tooltip.create(Component.literal("Remover mob deste bioma")))
              .bounds(leftX + 237, entryY + (displayIdx * 22), 22, 20).build());
        }

        int pagY = entryY + (4 * 22) + 2;
        this.addRenderableWidget(Button.builder(Component.literal("<"), btn -> {
            if (mobSpawnPage > 0) { mobSpawnPage--; rebuildUI(); }
        }).bounds(leftX, pagY, 20, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((mobSpawnPage + 1) + "/" + totalPages), btn -> {})
          .bounds(leftX + 22, pagY, 215, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(">"), btn -> {
            if (mobSpawnPage < totalPages - 1) { mobSpawnPage++; rebuildUI(); }
        }).bounds(leftX + 239, pagY, 20, 18).build());

        int addY = pagY + 22;
        editMobIdInput = new EditBox(getSafeFont(), leftX, addY, 180, 18, Component.literal("Entity ID"));
        editMobIdInput.setValue(previewMobId);
        editMobIdInput.setResponder(val -> {
            this.previewMobId = val;
            updatePreviewEntity();
        });
        this.addRenderableWidget(editMobIdInput);

        this.addRenderableWidget(Button.builder(Component.literal("§a+ Add"), btn -> {
            String val = editMobIdInput.getValue().trim();
            if (!val.isEmpty()) {
                if (!val.contains(":")) val = "minecraft:" + val;
                entries.add(new MobEntry(val, 80, 1, 3));
                rebuildUI();
                showToast("Adicionado mob: " + val);
            }
        }).tooltip(Tooltip.create(Component.literal("Adicionar este mob à categoria atual")))
          .bounds(leftX + 185, addY, 74, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("📖 Explorador Completo de Mobs"), btn -> {
            this.showMobBrowser = true;
            this.rebuildUI();
        }).tooltip(Tooltip.create(Component.literal("Abrir lista de todas as entidades do Minecraft e de mods")))
          .bounds(leftX, addY + 22, 259, 20).build());

        buildAutocompleteButtons(leftX, addY + 44);
    }

    private void buildAutocompleteButtons(int x, int y) {
        String input = previewMobId.trim().toLowerCase();
        List<String> matches = BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                .map(ResourceLocation::toString)
                .filter(id -> id.toLowerCase().contains(input))
                .limit(3)
                .collect(Collectors.toList());

        for (int i = 0; i < matches.size(); i++) {
            String matchId = matches.get(i);
            this.addRenderableWidget(Button.builder(
                    Component.literal("§7Sugg: §e" + matchId.replace("minecraft:", "")),
                    btn -> {
                        this.previewMobId = matchId;
                        if (editMobIdInput != null) editMobIdInput.setValue(matchId);
                        updatePreviewEntity();
                    }
            ).tooltip(Tooltip.create(Component.literal("Sugestão rápida para: " + matchId)))
             .bounds(x + (i * 88), y, 84, 16).build());
        }
    }

    private void buildMobBrowserOverlay(int leftX, int y) {
        int listW = 260;

        editMobBrowserSearch = new EditBox(getSafeFont(), leftX, y, 140, 18, Component.literal("Search Mobs"));
        editMobBrowserSearch.setValue(mobBrowserSearch);
        editMobBrowserSearch.setResponder(val -> {
            this.mobBrowserSearch = val;
            this.mobBrowserPage = 0;
            rebuildUI();
        });
        this.addRenderableWidget(editMobBrowserSearch);

        this.addRenderableWidget(Button.builder(
                Component.literal("Ord: §e" + mobSortMode.label),
                btn -> {
                    mobSortMode = (mobSortMode == SortMode.BY_NAME) ? SortMode.BY_MOD : SortMode.BY_NAME;
                    rebuildUI();
                }
        ).tooltip(Tooltip.create(Component.literal("Ordenar entidades por Mod ou por Nome")))
         .bounds(leftX + 144, y, 115, 18).build());

        List<String> allMobIds = BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                .map(ResourceLocation::toString)
                .collect(Collectors.toList());

        String filter = mobBrowserSearch.trim().toLowerCase();
        List<String> filteredMobs = allMobIds.stream()
                .filter(id -> id.toLowerCase().contains(filter))
                .collect(Collectors.toList());

        if (mobSortMode == SortMode.BY_MOD) {
            filteredMobs.sort((a, b) -> {
                String modA = a.split(":")[0];
                String modB = b.split(":")[0];
                int modComp = modA.compareTo(modB);
                return modComp != 0 ? modComp : a.compareTo(b);
            });
        } else {
            filteredMobs.sort(String::compareTo);
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) filteredMobs.size() / MOBS_PER_PAGE));
        if (mobBrowserPage >= totalPages) mobBrowserPage = totalPages - 1;

        int startIndex = mobBrowserPage * MOBS_PER_PAGE;
        int endIndex = Math.min(startIndex + MOBS_PER_PAGE, filteredMobs.size());

        int itemY = y + 22;
        for (int i = startIndex; i < endIndex; i++) {
            String mobId = filteredMobs.get(i);
            boolean isSelected = mobId.equals(previewMobId);

            String modName = mobId.contains(":") ? mobId.split(":")[0] : "minecraft";
            String simpleName = mobId.contains(":") ? mobId.split(":")[1] : mobId;

            this.addRenderableWidget(Button.builder(
                    Component.literal((isSelected ? "§6▶ §e" : "§f") + simpleName + " §8(" + modName + ")"),
                    btn -> {
                        this.previewMobId = mobId;
                        if (editMobIdInput != null) editMobIdInput.setValue(mobId);
                        updatePreviewEntity();
                        rebuildUI();
                    }
            ).tooltip(Tooltip.create(Component.literal("Selecionar: " + mobId)))
             .bounds(leftX, itemY + ((i - startIndex) * 20), listW, 18).build());
        }

        int pagY = itemY + (MOBS_PER_PAGE * 20) + 2;
        this.addRenderableWidget(Button.builder(Component.literal("◀"), btn -> {
            if (mobBrowserPage > 0) { mobBrowserPage--; rebuildUI(); }
        }).bounds(leftX, pagY, 30, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((mobBrowserPage + 1) + "/" + totalPages), btn -> {})
                .bounds(leftX + 34, pagY, listW - 68, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("▶"), btn -> {
            if (mobBrowserPage < totalPages - 1) { mobBrowserPage++; rebuildUI(); }
        }).bounds(leftX + listW - 30, pagY, 30, 18).build());

        int actY = pagY + 22;
        this.addRenderableWidget(Button.builder(Component.literal("§a➕ Add Selecionado"), btn -> {
            List<MobEntry> entries = mobSpawns.getOrDefault(currentMobCategory, new ArrayList<>());
            entries.add(new MobEntry(previewMobId, 80, 1, 3));
            showToast("Adicionado: " + previewMobId);
        }).tooltip(Tooltip.create(Component.literal("Adicionar mob selecionado ao bioma")))
          .bounds(leftX, actY, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("↩ Voltar"), btn -> {
            this.showMobBrowser = false;
            this.rebuildUI();
        }).bounds(leftX + 155, actY, 104, 20).build());
    }

    // ====================================================================
    // TAB 5: TREE GENERATOR
    // ====================================================================
    private void buildTreesTab(int y) {
        int leftX = 20;
        int inputW = 160;

        editTreeTrunk = new EditBox(getSafeFont(), leftX, y + 14, inputW, 18, Component.literal("Trunk Block"));
        editTreeTrunk.setValue(treeTrunk);
        editTreeTrunk.setResponder(val -> this.treeTrunk = val);
        this.addRenderableWidget(editTreeTrunk);
        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("treeTrunk"))
                .tooltip(Tooltip.create(Component.literal("Buscar bloco de tronco para as árvores")))
                .bounds(leftX + inputW + 4, y + 14, 24, 18).build());

        editTreeLeaf = new EditBox(getSafeFont(), leftX, y + 44, inputW, 18, Component.literal("Leaf Block"));
        editTreeLeaf.setValue(treeLeaf);
        editTreeLeaf.setResponder(val -> this.treeLeaf = val);
        this.addRenderableWidget(editTreeLeaf);
        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("treeLeaf"))
                .tooltip(Tooltip.create(Component.literal("Buscar bloco de folha para a copa das árvores")))
                .bounds(leftX + inputW + 4, y + 44, 24, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Densidade: " + treeDensity), btn -> {
            treeDensity = (treeDensity >= 16) ? 1 : treeDensity + 2;
            btn.setMessage(Component.literal("Densidade: " + treeDensity));
        }).tooltip(Tooltip.create(Component.literal("Quantidade média de árvores por chunk")))
          .bounds(leftX, y + 74, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Altura: " + treeHeight), btn -> {
            treeHeight = (treeHeight >= 18) ? 4 : treeHeight + 2;
            btn.setMessage(Component.literal("Altura: " + treeHeight));
        }).tooltip(Tooltip.create(Component.literal("Altura média do tronco em blocos")))
          .bounds(leftX + 100, y + 74, 95, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Copa: " + treePattern.toUpperCase()), btn -> {
            String[] patterns = {"palm", "sphere", "pine", "blob", "balloon"};
            int cur = Arrays.asList(patterns).indexOf(treePattern);
            treePattern = patterns[(cur + 1) % patterns.length];
            btn.setMessage(Component.literal("Copa: " + treePattern.toUpperCase()));
        }).tooltip(Tooltip.create(Component.literal("Padrão geométrico de geração da folhagem")))
          .bounds(leftX, y + 98, 195, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Abelhas / Colmeia: " + (int)(treeBeesChance * 100) + "%"), btn -> {
            treeBeesChance += 0.05f;
            if (treeBeesChance > 1.0f) treeBeesChance = 0.0f;
            btn.setMessage(Component.literal("Abelhas / Colmeia: " + (int)(treeBeesChance * 100) + "%"));
        }).tooltip(Tooltip.create(Component.literal("Chance das árvores gerarem colmeias com abelhas")))
          .bounds(leftX, y + 122, 195, 20).build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("Cipós / Vines no Tronco"), getSafeFont())
                .pos(leftX, y + 146)
                .selected(treeVines)
                .onValueChange((cb, val) -> this.treeVines = val)
                .build());
    }

    // ====================================================================
    // TAB 6: OCEAN, CORALS, SEAWEED, EVENTS & MOD COMPATIBILITY
    // ====================================================================
    private void buildOceanTab(int y) {
        int leftX = 20;

        // Row 1: Corals & Seaweed Toggles
        this.addRenderableWidget(Checkbox.builder(Component.literal("Recifes de Corais (Coral Reefs)"), getSafeFont())
                .pos(leftX, y + 8)
                .selected(oceanCorals)
                .onValueChange((cb, val) -> this.oceanCorals = val)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Densidade Corais: " + oceanCoralDensity), btn -> {
            oceanCoralDensity = (oceanCoralDensity >= 20) ? 2 : oceanCoralDensity + 3;
            btn.setMessage(Component.literal("Densidade Corais: " + oceanCoralDensity));
        }).tooltip(Tooltip.create(Component.literal("Densidade de estruturas de recifes e colônias de corais")))
          .bounds(leftX + 165, y + 6, 120, 18).build());

        // Row 2: Kelp & Seagrass
        this.addRenderableWidget(Checkbox.builder(Component.literal("Florestas de Algas (Kelp Forests)"), getSafeFont())
                .pos(leftX, y + 30)
                .selected(oceanKelp)
                .onValueChange((cb, val) -> this.oceanKelp = val)
                .build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("Grama Marinha (Seagrass)"), getSafeFont())
                .pos(leftX + 165, y + 30)
                .selected(oceanSeagrass)
                .onValueChange((cb, val) -> this.oceanSeagrass = val)
                .build());

        // Row 3: Sea Pickles & Hydrothermal Magma Vents
        this.addRenderableWidget(Checkbox.builder(Component.literal("Pepinos do Mar (Sea Pickles / Luz)"), getSafeFont())
                .pos(leftX, y + 52)
                .selected(oceanSeaPickles)
                .onValueChange((cb, val) -> this.oceanSeaPickles = val)
                .build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("Fendas de Magma / Vents"), getSafeFont())
                .pos(leftX + 165, y + 52)
                .selected(oceanMagmaVents)
                .onValueChange((cb, val) -> this.oceanMagmaVents = val)
                .build());

        // Row 4: Custom Ocean Bed Blocks (With Universal Block Picker!)
        editOceanFloor = new EditBox(getSafeFont(), leftX, y + 76, 120, 18, Component.literal("Floor Bed"));
        editOceanFloor.setValue(oceanFloorBlock);
        editOceanFloor.setResponder(val -> this.oceanFloorBlock = val);
        this.addRenderableWidget(editOceanFloor);
        this.addRenderableWidget(Button.builder(Component.literal("🔍 Leito"), btn -> openBlockPicker("oceanFloor"))
                .tooltip(Tooltip.create(Component.literal("Escolher bloco do leito do oceano (areia, cascalho, prismarinho, etc.)")))
                .bounds(leftX + 124, y + 76, 50, 18).build());

        editOceanDeepBed = new EditBox(getSafeFont(), leftX + 180, y + 76, 60, 18, Component.literal("Deep Bed"));
        editOceanDeepBed.setValue(oceanDeepBedBlock);
        editOceanDeepBed.setResponder(val -> this.oceanDeepBedBlock = val);
        this.addRenderableWidget(editOceanDeepBed);
        this.addRenderableWidget(Button.builder(Component.literal("🔍 Fundo"), btn -> openBlockPicker("oceanDeepBed"))
                .tooltip(Tooltip.create(Component.literal("Escolher bloco das fossas marinhas e abissais")))
                .bounds(leftX + 244, y + 76, 45, 18).build());

        // Row 5: Ocean Events & Atmospheric Hazards
        this.addRenderableWidget(Checkbox.builder(Component.literal("⚡ Tempestades e Névoa Densa (Sea Storms)"), getSafeFont())
                .pos(leftX, y + 102)
                .selected(oceanStormsEvent)
                .onValueChange((cb, val) -> this.oceanStormsEvent = val)
                .build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("🌀 Redemoinhos & Correntes (Whirlpools)"), getSafeFont())
                .pos(leftX, y + 122)
                .selected(oceanWhirlpoolsEvent)
                .onValueChange((cb, val) -> this.oceanWhirlpoolsEvent = val)
                .build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("✨ Bioluminescência Noturna (Glow Vents)"), getSafeFont())
                .pos(leftX, y + 142)
                .selected(oceanBioluminescence)
                .onValueChange((cb, val) -> this.oceanBioluminescence = val)
                .build());
    }

    // ====================================================================
    // TAB 7: ORES & FLORA
    // ====================================================================
    private void buildOresTab(int y) {
        int leftX = 30;
        
        if (showOreEditDialog && editingOreIndex >= 0 && editingOreIndex < customOres.size()) {
            buildOreEditDialog(leftX, y);
            return;
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) customOres.size() / 4));
        if (orePage >= totalPages) orePage = totalPages - 1;
        if (orePage < 0) orePage = 0;

        int startIndex = orePage * 4;
        int endIndex = Math.min(startIndex + 4, customOres.size());

        for (int i = startIndex; i < endIndex; i++) {
            OreEntry ore = customOres.get(i);
            int idx = i;
            int displayIdx = i - startIndex;
            int rowY = y + (displayIdx * 26);

            this.addRenderableWidget(Button.builder(Component.literal("§e" + ore.block.replace("minecraft:", "").replace("_ore", "")), btn -> {})
                    .tooltip(Tooltip.create(Component.literal("Minério gerado nas cavernas e subsolo")))
                    .bounds(leftX, rowY, 135, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("✏️"), btn -> {
                this.editingOreIndex = idx;
                this.showOreEditDialog = true;
                this.rebuildUI();
            }).tooltip(Tooltip.create(Component.literal("Editar Minério, Alvo, Padrão, Y, etc")))
              .bounds(leftX + 138, rowY, 22, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("§c✕"), btn -> {
                customOres.remove(idx);
                rebuildUI();
            }).tooltip(Tooltip.create(Component.literal("Remover este minério do bioma")))
              .bounds(leftX + 163, rowY, 22, 20).build());
        }

        int pagY = y + (4 * 26) + 2;
        this.addRenderableWidget(Button.builder(Component.literal("<"), btn -> {
            if (orePage > 0) { orePage--; rebuildUI(); }
        }).bounds(leftX, pagY, 20, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((orePage + 1) + "/" + totalPages), btn -> {})
          .bounds(leftX + 22, pagY, 139, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(">"), btn -> {
            if (orePage < totalPages - 1) { orePage++; rebuildUI(); }
        }).bounds(leftX + 163, pagY, 22, 18).build());

        int addY = pagY + 22;
        
        if (editCustomOreInput == null) {
            editCustomOreInput = new EditBox(getSafeFont(), leftX, addY, 110, 18, Component.literal("Ore ID"));
            editCustomOreInput.setValue("minecraft:emerald_ore");
        }
        editCustomOreInput.setY(addY);
        this.addRenderableWidget(editCustomOreInput);

        this.addRenderableWidget(Button.builder(Component.literal("🔍"), btn -> openBlockPicker("customOre"))
                .tooltip(Tooltip.create(Component.literal("Explorar todos os blocos do Minecraft e de Mods para usar como Minério")))
                .bounds(leftX + 114, addY, 24, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("§a+ Add Minério"), btn -> {
            String oreId = editCustomOreInput.getValue().trim();
            if (!oreId.isEmpty()) {
                if (!oreId.contains(":")) oreId = "minecraft:" + oreId;
                int defaultSize = 8;
                int defaultCount = 4;
                if (oreId.contains("diamond") || oreId.contains("emerald") || oreId.contains("debris")) { defaultSize = 4; defaultCount = 2; }
                if (oreId.contains("coal")) { defaultSize = 17; defaultCount = 16; }
                
                customOres.add(new OreEntry(oreId, "minecraft:stone", defaultSize, defaultCount, -64, 64));
                orePage = (customOres.size() - 1) / 4;
                rebuildUI();
                showToast("Minério adicionado: " + oreId);
            }
        }).tooltip(Tooltip.create(Component.literal("Adicionar uma nova camada de minério ao bioma")))
          .bounds(leftX + 142, addY, 80, 18).build());
    }

    private void buildOreEditDialog(int leftX, int y) {
        OreEntry st = customOres.get(editingOreIndex);

        this.addRenderableWidget(Button.builder(Component.literal("§6⚙️ Editando: §e" + st.block.replace("minecraft:", "")), btn -> {})
                .bounds(leftX, y + 10, 185, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("🔍 Bloco"), btn -> {
            this.blockBrowserTarget = "editingOreBlock";
            this.showBlockBrowser = true;
            this.rebuildUI();
        }).tooltip(Tooltip.create(Component.literal("Selecionar o bloco de minério (O que vai ser gerado)"))).bounds(leftX, y + 34, 85, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("🔍 Substitui: " + st.target.replace("minecraft:", "")), btn -> {
            this.blockBrowserTarget = "editingOreTarget";
            this.showBlockBrowser = true;
            this.rebuildUI();
        }).tooltip(Tooltip.create(Component.literal("Selecionar o bloco alvo (Qual bloco será substituído)"))).bounds(leftX + 90, y + 34, 95, 20).build());

        String[] patterns = {"uniform", "triangle"};
        this.addRenderableWidget(Button.builder(Component.literal("Padrão: " + st.pattern), btn -> {
            int cur = 0;
            for (int i = 0; i < patterns.length; i++) {
                if (patterns[i].equalsIgnoreCase(st.pattern)) { cur = (i + 1) % patterns.length; break; }
            }
            st.pattern = patterns[cur];
            btn.setMessage(Component.literal("Padrão: " + st.pattern));
        }).tooltip(Tooltip.create(Component.literal("Padrão de distribuição (uniform, triangle)"))).bounds(leftX, y + 58, 185, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cl: " + st.size), btn -> {
            st.size = (st.size >= 32) ? 1 : st.size + 1;
            btn.setMessage(Component.literal("Cl: " + st.size));
        }).tooltip(Tooltip.create(Component.literal("Tamanho do cluster (blocos por veio)"))).bounds(leftX, y + 82, 90, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Veios: " + st.count), btn -> {
            st.count = (st.count >= 20) ? 1 : st.count + 1;
            btn.setMessage(Component.literal("Veios: " + st.count));
        }).tooltip(Tooltip.create(Component.literal("Frequência de veios por chunk"))).bounds(leftX + 95, y + 82, 90, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Min Y: " + st.minY), btn -> {
            st.minY = (st.minY >= st.maxY) ? -64 : st.minY + 10;
            btn.setMessage(Component.literal("Min Y: " + st.minY));
        }).tooltip(Tooltip.create(Component.literal("Altura Mínima"))).bounds(leftX, y + 106, 90, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Max Y: " + st.maxY), btn -> {
            st.maxY = (st.maxY >= 256) ? st.minY + 1 : st.maxY + 10;
            btn.setMessage(Component.literal("Max Y: " + st.maxY));
        }).tooltip(Tooltip.create(Component.literal("Altura Máxima"))).bounds(leftX + 95, y + 106, 90, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§a✔ Concluído"), btn -> {
            this.showOreEditDialog = false;
            this.rebuildUI();
        }).bounds(leftX, y + 130, 185, 20).build());
    }

    // ====================================================================
    // TAB 8: ISLAND SHAPES
    // ====================================================================
    private void buildShapesTab(int y) {
        int leftX = 20;
        int btnW = 110;

        this.addRenderableWidget(Button.builder(Component.literal("Redonda: " + shapeRound + "%"), btn -> {
            shapeRound = (shapeRound >= 80) ? 10 : shapeRound + 10;
            btn.setMessage(Component.literal("Redonda: " + shapeRound + "%"));
        }).tooltip(Tooltip.create(Component.literal("Fração de ilhas com formato circular clássico")))
          .bounds(leftX, y + 14, btnW, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Estrela: " + shapeStar + "%"), btn -> {
            shapeStar = (shapeStar >= 40) ? 0 : shapeStar + 5;
            btn.setMessage(Component.literal("Estrela: " + shapeStar + "%"));
        }).tooltip(Tooltip.create(Component.literal("Fração de ilhas com pontas pontiagudas / estrela")))
          .bounds(leftX, y + 38, btnW, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Trilobada: " + shapeTrilobe + "%"), btn -> {
            shapeTrilobe = (shapeTrilobe >= 50) ? 0 : shapeTrilobe + 10;
            btn.setMessage(Component.literal("Trilobada: " + shapeTrilobe + "%"));
        }).tooltip(Tooltip.create(Component.literal("Fração de ilhas com 3 lobos naturais")))
          .bounds(leftX, y + 62, btnW, 20).build());

        int col2X = leftX + btnW + 10;
        this.addRenderableWidget(Button.builder(Component.literal("Pentágono: " + shapePentagon + "%"), btn -> {
            shapePentagon = (shapePentagon >= 40) ? 0 : shapePentagon + 10;
            btn.setMessage(Component.literal("Pentágono: " + shapePentagon + "%"));
        }).tooltip(Tooltip.create(Component.literal("Fração de ilhas com formato pentagonal")))
          .bounds(col2X, y + 14, btnW, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Hexágono: " + shapeHexagon + "%"), btn -> {
            shapeHexagon = (shapeHexagon >= 40) ? 0 : shapeHexagon + 10;
            btn.setMessage(Component.literal("Hexágono: " + shapeHexagon + "%"));
        }).tooltip(Tooltip.create(Component.literal("Fração de ilhas com formato hexagonal natural")))
          .bounds(col2X, y + 38, btnW, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Atol: " + shapeAtoll + "%"), btn -> {
            shapeAtoll = (shapeAtoll >= 30) ? 0 : shapeAtoll + 5;
            btn.setMessage(Component.literal("Atol: " + shapeAtoll + "%"));
        }).tooltip(Tooltip.create(Component.literal("Fração de ilhas anelares com lagoa marinha no centro")))
          .bounds(col2X, y + 62, btnW, 20).build());
    }

    // ====================================================================
    // TAB 9: STRUCTURES
    // ====================================================================
    private void buildStructuresTab(int y) {
        int leftX = 20;

        if (showStructureEditDialog && editingStructureIndex >= 0 && editingStructureIndex < activeStructures.size()) {
            buildStructureEditDialog(leftX, y);
            return;
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) activeStructures.size() / 4));
        if (structureListPage >= totalPages) structureListPage = totalPages - 1;
        if (structureListPage < 0) structureListPage = 0;

        int startIndex = structureListPage * 4;
        int endIndex = Math.min(startIndex + 4, activeStructures.size());

        for (int i = startIndex; i < endIndex; i++) {
            StructureEntry st = activeStructures.get(i);
            int idx = i;
            int displayIdx = i - startIndex;
            int rowY = y + 14 + (displayIdx * 24);
            boolean isSel = st.id.equals(previewStructureId);

            String label = (isSel ? "§6▶ §e" : "§b") + st.id.replace("minecraft:", "");
            if (st.maxCount > 0) label += " §7(x" + st.maxCount + ")";

            this.addRenderableWidget(Button.builder(
                    Component.literal(label),
                    btn -> {
                        this.previewStructureId = st.id;
                        rebuildUI();
                    }
            ).tooltip(Tooltip.create(Component.literal("Clique para visualizar em 3D: " + st.id + " | Pos: " + st.placement + " (" + st.zone + ") | Peso: " + st.weight + " | Max: " + (st.maxCount == 0 ? "Ilimitado" : st.maxCount + " por ilha"))))
             .bounds(leftX, rowY, 135, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("✏️"), btn -> {
                this.editingStructureIndex = idx;
                this.showStructureEditDialog = true;
                this.rebuildUI();
            }).tooltip(Tooltip.create(Component.literal("Editar Posição, Zona, Peso e Máximo desta estrutura")))
              .bounds(leftX + 138, rowY, 22, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("§c✕"), btn -> {
                activeStructures.remove(idx);
                if (previewStructureId.equals(st.id) && !activeStructures.isEmpty()) {
                    previewStructureId = activeStructures.get(0).id;
                }
                rebuildUI();
            }).tooltip(Tooltip.create(Component.literal("Remover esta estrutura do bioma")))
              .bounds(leftX + 163, rowY, 22, 20).build());
        }

        int pagY = y + 14 + (4 * 24) + 4;
        
        this.addRenderableWidget(Button.builder(Component.literal("<"), btn -> {
            if (structureListPage > 0) { structureListPage--; rebuildUI(); }
        }).bounds(leftX, pagY, 20, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((structureListPage + 1) + "/" + totalPages), btn -> {})
          .bounds(leftX + 22, pagY, 139, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(">"), btn -> {
            if (structureListPage < totalPages - 1) { structureListPage++; rebuildUI(); }
        }).bounds(leftX + 163, pagY, 22, 18).build());

        int addY = pagY + 22;

        editCustomStructureInput = new EditBox(getSafeFont(), leftX, addY, 120, 18, Component.literal("Structure ID"));
        editCustomStructureInput.setValue(previewStructureId);
        this.addRenderableWidget(editCustomStructureInput);

        this.addRenderableWidget(Button.builder(Component.literal("§a+ Add"), btn -> {
            String val = editCustomStructureInput.getValue().trim();
            if (!val.isEmpty()) {
                if (!val.contains(":")) val = "minecraft:" + val;
                String finalVal = val;
                if (activeStructures.stream().noneMatch(s -> s.id.equals(finalVal))) {
                    activeStructures.add(new StructureEntry(finalVal, "surface", "uniform", 40, 0));
                    previewStructureId = finalVal;
                    rebuildUI();
                    showToast("Estrutura adicionada: " + finalVal);
                }
            }
        }).tooltip(Tooltip.create(Component.literal("Adicionar estrutura digitada")))
          .bounds(leftX + 124, addY, 61, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("📖 Explorador de Estruturas"), btn -> {
            this.showStructureBrowser = true;
            this.rebuildUI();
        }).tooltip(Tooltip.create(Component.literal("Ver lista completa de estruturas do jogo e de mods")))
          .bounds(leftX, addY + 22, 185, 20).build());
    }

    private void buildStructureEditDialog(int leftX, int y) {
        StructureEntry st = activeStructures.get(editingStructureIndex);

        this.addRenderableWidget(Button.builder(Component.literal("§6⚙️ Editando: §e" + st.id.replace("minecraft:", "")), btn -> {})
                .bounds(leftX, y + 10, 185, 20).build());

        // Placement Option
        String[] placements = {"surface", "center", "borders", "peaks", "ocean_floor", "ocean_surface"};
        this.addRenderableWidget(Button.builder(Component.literal("Pos: " + st.placement), btn -> {
            int cur = 0;
            for (int i = 0; i < placements.length; i++) {
                if (placements[i].equalsIgnoreCase(st.placement)) { cur = (i + 1) % placements.length; break; }
            }
            st.placement = placements[cur];
            btn.setMessage(Component.literal("Pos: " + st.placement));
        }).tooltip(Tooltip.create(Component.literal("Local de spawn (surface, center, borders, peaks, ocean_floor, ocean_surface)")))
          .bounds(leftX, y + 34, 185, 20).build());

        // Zone Option
        String[] zones = {"uniform", "center", "borders", "peaks", "outer_ring"};
        this.addRenderableWidget(Button.builder(Component.literal("Zona: " + st.zone), btn -> {
            int cur = 0;
            for (int i = 0; i < zones.length; i++) {
                if (zones[i].equalsIgnoreCase(st.zone)) { cur = (i + 1) % zones.length; break; }
            }
            st.zone = zones[cur];
            btn.setMessage(Component.literal("Zona: " + st.zone));
        }).tooltip(Tooltip.create(Component.literal("Zona da Ilha (uniform, center, borders, peaks, outer_ring)")))
          .bounds(leftX, y + 58, 185, 20).build());

        // Max Count per Island
        this.addRenderableWidget(Button.builder(Component.literal("Máx: " + (st.maxCount == 0 ? "Ilimitado" : st.maxCount + "/ilha")), btn -> {
            st.maxCount = (st.maxCount >= 5) ? 0 : st.maxCount + 1;
            btn.setMessage(Component.literal("Máx: " + (st.maxCount == 0 ? "Ilimitado" : st.maxCount + "/ilha")));
        }).tooltip(Tooltip.create(Component.literal("Limite máximo desta estrutura por ilha. Se for 1, nasce exatamente no máximo 1 por ilha! 0 = Sem limite.")))
          .bounds(leftX, y + 82, 185, 20).build());

        // Weight
        this.addRenderableWidget(Button.builder(Component.literal("Peso/Chance: " + st.weight), btn -> {
            st.weight = (st.weight >= 100) ? 10 : st.weight + 10;
            btn.setMessage(Component.literal("Peso/Chance: " + st.weight));
        }).tooltip(Tooltip.create(Component.literal("Probabilidade de geração (1 a 100)")))
          .bounds(leftX, y + 106, 185, 20).build());

        // Done button
        this.addRenderableWidget(Button.builder(Component.literal("§a✔ Concluir Edição"), btn -> {
            this.showStructureEditDialog = false;
            this.editingStructureIndex = -1;
            this.rebuildUI();
            showToast("✔ Configuração salva para " + st.id);
        }).tooltip(Tooltip.create(Component.literal("Salvar parâmetros e retornar à lista de estruturas")))
          .bounds(leftX, y + 132, 185, 20).build());
    }

    private List<String> getAllGameStructures() {
        Set<String> set = new TreeSet<>();

        try {
            if (this.minecraft != null && this.minecraft.level != null) {
                var reg = this.minecraft.level.registryAccess().registry(Registries.STRUCTURE);
                if (reg.isPresent()) {
                    for (var key : reg.get().keySet()) {
                        set.add(key.toString());
                    }
                }
            }
        } catch (Exception ignored) {}

        try {
            for (ResourceLocation loc : BuiltInRegistries.STRUCTURE_TYPE.keySet()) {
                set.add(loc.toString());
            }
        } catch (Exception ignored) {}

        // Scan actual schematic files in run/schematics and mod structures
        try {
            File modDir = new File(FMLPaths.GAMEDIR.get().toFile(), "config/" + tpirateswg.MODID + "/structures");
            if (modDir.exists() && modDir.isDirectory()) {
                File[] files = modDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.getName().endsWith(".nbt")) {
                            set.add("tpirateswg:" + f.getName().replace(".nbt", ""));
                        }
                    }
                }
            }

            File schematicsDir = new File(FMLPaths.GAMEDIR.get().toFile(), "schematics");
            if (schematicsDir.exists() && schematicsDir.isDirectory()) {
                File[] files = schematicsDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.getName().endsWith(".nbt")) {
                            set.add("minecraft:" + f.getName().replace(".nbt", ""));
                        }
                    }
                }
            }
        } catch (Exception ignored) {}

        String[] defaults = {
                "minecraft:shipwreck", "minecraft:shipwreck_beached", "minecraft:ocean_ruin_warm", "minecraft:ocean_ruin_cold",
                "minecraft:monument", "minecraft:village_plains", "minecraft:village_desert", "minecraft:village_savanna",
                "minecraft:village_snowy", "minecraft:village_taiga", "minecraft:pillager_outpost", "minecraft:mansion",
                "minecraft:desert_pyramid", "minecraft:jungle_pyramid", "minecraft:swamp_hut", "minecraft:ancient_city",
                "minecraft:trail_ruins", "minecraft:buried_treasure", "minecraft:mineshaft", "minecraft:fortress",
                "minecraft:bastion_remnant", "minecraft:end_city", "tpirateswg:pirate_ship_sable", "tpirateswg:pirate_outpost",
                "alexscaves:cake_cave", "alexscaves:donut_arch", "alexscaves:gingerbread_town", "alexscaves:licowitch_tower",
                "alexscaves:soda_bottle", "alexscaves:abyssal_ruins", "alexscaves:toxic_ruins", "alexscaves:forlorn_canyon",
                "cataclysm:sunken_city", "cataclysm:ancient_factory", "cataclysm:burning_arena", "cataclysm:soul_black_smith",
                "cataclysm:frosted_citadel", "dungeons_arise:illager_corsair", "dungeons_arise:illager_galley",
                "dungeons_arise:undead_pirate_ship", "dungeons_arise:heavenly_challenger", "dungeons_arise:foundry",
                "t_and_t:village_ocean", "t_and_t:outpost_ocean", "takesapillage:bastille", "takesapillage:siege_engine",
                "betteroceanmonuments:ocean_monument", "illagerinvasion:illusioner_tower", "mvs:voyager_ship",
                "mss:floating_island", "unseaworthy:sunken_galleon"
        };
        set.addAll(Arrays.asList(defaults));

        return new ArrayList<>(set);
    }

    private void buildStructureBrowserOverlay(int leftX, int y) {
        int listW = 280;

        if (editStructureBrowserSearch == null) {
            editStructureBrowserSearch = new EditBox(getSafeFont(), leftX, y, 160, 18, Component.literal("Search Structures"));
            editStructureBrowserSearch.setValue(structureBrowserSearch);
        }
        editStructureBrowserSearch.setX(leftX);
        editStructureBrowserSearch.setY(y);
        editStructureBrowserSearch.setResponder(val -> {
            if (!val.equals(this.structureBrowserSearch)) {
                this.structureBrowserSearch = val;
                this.structureBrowserPage = 0;
                rebuildUI();
                if (editStructureBrowserSearch != null) editStructureBrowserSearch.setFocused(true);
            }
        });
        this.addRenderableWidget(editStructureBrowserSearch);

        this.addRenderableWidget(Button.builder(
                Component.literal("Ord: §e" + structureSortMode.label),
                btn -> {
                    structureSortMode = (structureSortMode == SortMode.BY_NAME) ? SortMode.BY_MOD : SortMode.BY_NAME;
                    rebuildUI();
                }
        ).tooltip(Tooltip.create(Component.literal("Alternar ordenação entre agrupamento por Mod ou por Nome")))
         .bounds(leftX + 165, y, 115, 18).build());

        List<String> allStructs = getAllGameStructures();

        String filter = structureBrowserSearch.trim().toLowerCase();
        List<String> filteredStructs = allStructs.stream()
                .filter(id -> id.toLowerCase().contains(filter))
                .collect(Collectors.toList());

        if (structureSortMode == SortMode.BY_MOD) {
            filteredStructs.sort((a, b) -> {
                String modA = a.split(":")[0];
                String modB = b.split(":")[0];
                int modComp = modA.compareTo(modB);
                return modComp != 0 ? modComp : a.compareTo(b);
            });
        } else {
            filteredStructs.sort(String::compareTo);
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) filteredStructs.size() / STRUCTURES_PER_PAGE));
        if (structureBrowserPage >= totalPages) structureBrowserPage = totalPages - 1;

        int startIndex = structureBrowserPage * STRUCTURES_PER_PAGE;
        int endIndex = Math.min(startIndex + STRUCTURES_PER_PAGE, filteredStructs.size());

        int itemY = y + 22;
        for (int i = startIndex; i < endIndex; i++) {
            String structId = filteredStructs.get(i);
            String modName = structId.contains(":") ? structId.split(":")[0] : "minecraft";
            String simpleName = structId.contains(":") ? structId.split(":")[1] : structId;

            this.addRenderableWidget(Button.builder(
                    Component.literal("§6⛵ " + simpleName + " §8(" + modName + ")"),
                    btn -> {
                        if (activeStructures.stream().noneMatch(s -> s.id.equals(structId))) {
                            activeStructures.add(new StructureEntry(structId, "surface", "uniform", 40, 1));
                        }
                        this.previewStructureId = structId;
                        this.showStructureBrowser = false;
                        rebuildUI();
                        showToast("Estrutura adicionada: " + structId);
                    }
            ).tooltip(Tooltip.create(Component.literal("Clique para adicionar: " + structId)))
             .bounds(leftX, itemY + ((i - startIndex) * 20), listW, 18).build());
        }

        int pagY = itemY + (STRUCTURES_PER_PAGE * 20) + 2;
        this.addRenderableWidget(Button.builder(Component.literal("◀"), btn -> {
            if (structureBrowserPage > 0) { structureBrowserPage--; rebuildUI(); }
        }).bounds(leftX, pagY, 30, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal((structureBrowserPage + 1) + "/" + totalPages), btn -> {})
                .bounds(leftX + 34, pagY, listW - 68, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("▶"), btn -> {
            if (structureBrowserPage < totalPages - 1) { structureBrowserPage++; rebuildUI(); }
        }).bounds(leftX + listW - 30, pagY, 30, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("↩ Cancelar / Voltar"), btn -> {
            this.showStructureBrowser = false;
            rebuildUI();
        }).bounds(leftX, pagY + 22, listW, 20).build());
    }

    // ====================================================================
    // TAB 10: MISODE & ADVANCED EFFECTS
    // ====================================================================
    private void buildMisodeTab(int y) {
        int leftX = 20;

        this.addRenderableWidget(Button.builder(Component.literal("Partícula: " + particleType.replace("minecraft:", "")), btn -> {
            String[] parts = {"trial_omen", "spore_blossom_air", "cherry_leaves", "white_ash", "crimson_spore", "warped_spore"};
            int cur = 0;
            for (int i = 0; i < parts.length; i++) {
                if (particleType.contains(parts[i])) { cur = i; break; }
            }
            particleType = "minecraft:" + parts[(cur + 1) % parts.length];
            btn.setMessage(Component.literal("Partícula: " + particleType.replace("minecraft:", "")));
        }).tooltip(Tooltip.create(Component.literal("Partícula atmosférica flutuante que aparece no ar do bioma")))
          .bounds(leftX, y + 14, 210, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Chance Partícula: " + String.format("%.2f", particleProbability)), btn -> {
            particleProbability += 0.01f;
            if (particleProbability > 0.10f) particleProbability = 0.005f;
            btn.setMessage(Component.literal("Chance Partícula: " + String.format("%.2f", particleProbability)));
        }).tooltip(Tooltip.create(Component.literal("Probabilidade de geração de partículas por tick")))
          .bounds(leftX, y + 38, 210, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Música: " + musicSound.replace("minecraft:music.", "").replace("overworld.", "")), btn -> {
            String[] musics = {
                "minecraft:music.overworld.forest",
                "minecraft:music.overworld.lush_caves",
                "minecraft:music.overworld.swamp",
                "minecraft:music.under_water",
                "minecraft:music.overworld.deep_dark"
            };
            int cur = 0;
            for (int i = 0; i < musics.length; i++) {
                if (musicSound.equals(musics[i])) { cur = i; break; }
            }
            musicSound = musics[(cur + 1) % musics.length];
            btn.setMessage(Component.literal("Música: " + musicSound.replace("minecraft:music.", "").replace("overworld.", "")));
        }).tooltip(Tooltip.create(Component.literal("Trilha sonora temática reproduzida ao explorar este bioma")))
          .bounds(leftX, y + 62, 210, 20).build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("Escavadores de Cavernas (Cave Carvers)"), getSafeFont())
                .pos(leftX, y + 88)
                .selected(hasCaveCarvers)
                .onValueChange((cb, val) -> this.hasCaveCarvers = val)
                .build());

        this.addRenderableWidget(Checkbox.builder(Component.literal("Escavadores de Cânions (Canyon Carvers)"), getSafeFont())
                .pos(leftX, y + 108)
                .selected(hasCanyonCarvers)
                .onValueChange((cb, val) -> this.hasCanyonCarvers = val)
                .build());
    }

    // ====================================================================
    // TAB 11: PRESETS
    // ====================================================================
    private void buildPresetsTab(int y) {
        int leftX = 30;
        int btnW = 160;

        String[] presets = {"tropical_lagoon", "forestnew", "birchnew", "plainsnew", "snowytaiganew", "mar_salmoura", "mar_radioativo", "polo_selenio"};
        for (int i = 0; i < presets.length; i++) {
            String p = presets[i];
            int col = i % 2;
            int row = i / 2;
            int px = leftX + (col * (btnW + 20));
            int py = y + 14 + (row * 26);

            this.addRenderableWidget(Button.builder(Component.literal("🗺️ " + p), btn -> loadBiomePreset(p))
                    .tooltip(Tooltip.create(Component.literal("Carregar preset completo de configuração para " + p)))
                    .bounds(px, py, btnW, 20).build());
        }
    }

    // ====================================================================
    // GENUINE MINECRAFT 3D BLOCKS & VOXEL RENDERER
    // ====================================================================
    private BlockState getBlockState(String blockId, Block fallback) {
        try {
            if (blockId != null && !blockId.isEmpty()) {
                ResourceLocation loc = ResourceLocation.tryParse(blockId);
                if (loc != null && BuiltInRegistries.BLOCK.containsKey(loc)) {
                    return BuiltInRegistries.BLOCK.get(loc).defaultBlockState();
                }
            }
        } catch (Exception ignored) {}
        return fallback.defaultBlockState();
    }

    private void render3DVoxelScene(GuiGraphics guiGraphics, int x, int y, int w, int h, Map<BlockPos, BlockState> blocks, float scale) {
        if (blocks == null || blocks.isEmpty()) return;

        guiGraphics.enableScissor(x + 2, y + 26, x + w - 2, y + h - 2);

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();

        int centerX = x + (w / 2);
        int centerY = y + (h / 2) + 12;

        poseStack.translate(centerX, centerY, 250.0);
        poseStack.scale(scale, -scale, scale);

        poseStack.mulPose(Axis.XP.rotationDegrees(previewRotationPitch));
        poseStack.mulPose(Axis.YP.rotationDegrees(previewRotationYaw));

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : blocks.keySet()) {
            if (p.getX() < minX) minX = p.getX();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getY() > maxY) maxY = p.getY();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        float midX = (minX + maxX) / 2.0f;
        float midY = (minY + maxY) / 2.0f;
        float midZ = (minZ + maxZ) / 2.0f;
        poseStack.translate(-midX, -midY, -midZ);

        Lighting.setupFor3DItems();

        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState state = entry.getValue();
            if (state == null || state.isAir()) continue;

            poseStack.pushPose();
            poseStack.translate(pos.getX(), pos.getY(), pos.getZ());

            try {
                blockRenderer.renderSingleBlock(state, poseStack, bufferSource, 0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            } catch (Throwable t) {
                try {
                    blockRenderer.renderSingleBlock(state, poseStack, bufferSource, 0xF000F0, OverlayTexture.NO_OVERLAY);
                } catch (Throwable ignored) {}
            }

            poseStack.popPose();
        }

        bufferSource.endBatch();
        Lighting.setupForFlatItems();

        poseStack.popPose();
        guiGraphics.disableScissor();
    }

    private Map<BlockPos, BlockState> generateTreeVoxels() {
        Map<BlockPos, BlockState> voxels = new HashMap<>();

        BlockState trunkState = getBlockState(treeTrunk, Blocks.JUNGLE_LOG);
        BlockState leafState = getBlockState(treeLeaf, Blocks.JUNGLE_LEAVES);
        BlockState beeNestState = Blocks.BEE_NEST.defaultBlockState();
        BlockState cocoaState = Blocks.COCOA.defaultBlockState();

        int height = Math.max(4, Math.min(treeHeight, 14));
        int bendMax = (int) (Math.tan(Math.toRadians(treeBendAngle)) * (height * 0.4));

        for (int y = 0; y < height; y++) {
            double prog = (double) y / height;
            int bx = (int) (prog * prog * bendMax);
            voxels.put(new BlockPos(bx, y, 0), trunkState);
        }

        int topX = bendMax;
        int topY = height;

        if ("palm".equals(treePattern)) {
            voxels.put(new BlockPos(topX, topY, 0), leafState);
            voxels.put(new BlockPos(topX, topY + 1, 0), leafState);

            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
            for (int[] d : dirs) {
                for (int r = 1; r <= treeRadius; r++) {
                    int dropY = (r >= 3) ? -1 : 0;
                    if (r == treeRadius) dropY = -2;
                    voxels.put(new BlockPos(topX + (d[0] * r), topY + dropY, d[1] * r), leafState);
                }
            }
            if (treeCocoa) {
                voxels.put(new BlockPos(topX + 1, topY - 2, 0), cocoaState);
                voxels.put(new BlockPos(topX - 1, topY - 2, 0), cocoaState);
            }
        } else if ("pine".equals(treePattern)) {
            int tiers = 3;
            for (int t = 0; t < tiers; t++) {
                int tierY = topY - (t * 2);
                int r = t + 1;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) <= r + 1) {
                            voxels.put(new BlockPos(topX + dx, tierY, dz), leafState);
                        }
                    }
                }
            }
            voxels.put(new BlockPos(topX, topY + 1, 0), leafState);
        } else {
            int rad = Math.max(2, treeRadius);
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dy = -rad + 1; dy <= rad; dy++) {
                    for (int dz = -rad; dz <= rad; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= rad * rad + 1) {
                            voxels.put(new BlockPos(topX + dx, topY + dy, dz), leafState);
                        }
                    }
                }
            }
        }

        if (treeBeesChance > 0) {
            voxels.put(new BlockPos(topX + 1, Math.max(1, height / 2), 0), beeNestState);
        }

        return voxels;
    }

    private Map<BlockPos, BlockState> generateIslandVoxels() {
        Map<BlockPos, BlockState> voxels = new HashMap<>();

        BlockState topState = getBlockState(surfaceTop, Blocks.GRASS_BLOCK);
        BlockState underState = getBlockState(surfaceUnder, Blocks.DIRT);
        BlockState stoneState = getBlockState(surfaceStone, Blocks.STONE);
        BlockState sandState = getBlockState(surfaceUnderwater, Blocks.SAND);
        BlockState waterState = Blocks.WATER.defaultBlockState();
        BlockState logState = getBlockState(treeTrunk, Blocks.OAK_LOG);
        BlockState leafState = getBlockState(treeLeaf, Blocks.OAK_LEAVES);

        int rad = 4;
        for (int x = -rad; x <= rad; x++) {
            for (int z = -rad; z <= rad; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist > rad + 0.5) continue;

                if (dist > rad - 1.2) {
                    voxels.put(new BlockPos(x, 0, z), sandState);
                    voxels.put(new BlockPos(x, 1, z), waterState);
                } else {
                    voxels.put(new BlockPos(x, 1, z), topState);
                    voxels.put(new BlockPos(x, 0, z), underState);
                    voxels.put(new BlockPos(x, -1, z), stoneState);
                }
            }
        }

        for (int ty = 2; ty <= 5; ty++) {
            voxels.put(new BlockPos(0, ty, 0), logState);
        }
        voxels.put(new BlockPos(0, 6, 0), leafState);
        voxels.put(new BlockPos(1, 6, 0), leafState);
        voxels.put(new BlockPos(-1, 6, 0), leafState);
        voxels.put(new BlockPos(0, 6, 1), leafState);
        voxels.put(new BlockPos(0, 6, -1), leafState);

        return voxels;
    }

    /**
     * Genuine 3D Ocean, Coral Reef, Kelp & Underwater Voxel Scene Generator
     */
    private Map<BlockPos, BlockState> generateOceanVoxels() {
        Map<BlockPos, BlockState> voxels = new HashMap<>();

        BlockState floorState = getBlockState(oceanFloorBlock, Blocks.SAND);
        BlockState deepState = getBlockState(oceanDeepBedBlock, Blocks.GRAVEL);
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState fireCoral = Blocks.FIRE_CORAL_BLOCK.defaultBlockState();
        BlockState tubeCoral = Blocks.TUBE_CORAL_BLOCK.defaultBlockState();
        BlockState brainCoral = Blocks.BRAIN_CORAL_BLOCK.defaultBlockState();
        BlockState kelp = Blocks.KELP_PLANT.defaultBlockState();
        BlockState kelpTop = Blocks.KELP.defaultBlockState();
        BlockState seaPickle = Blocks.SEA_PICKLE.defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();

        // 1. Ocean Bed Layer
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                voxels.put(new BlockPos(x, -1, z), deepState);
                voxels.put(new BlockPos(x, 0, z), floorState);
            }
        }

        // 2. Underwater Water Volume
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = 1; y <= 4; y++) {
                    voxels.put(new BlockPos(x, y, z), water);
                }
            }
        }

        // 3. Coral Reef Structures
        if (oceanCorals) {
            voxels.put(new BlockPos(-2, 1, -1), fireCoral);
            voxels.put(new BlockPos(-2, 2, -1), fireCoral);
            voxels.put(new BlockPos(-1, 1, -1), tubeCoral);
            voxels.put(new BlockPos(-1, 2, -1), tubeCoral);
            voxels.put(new BlockPos(-2, 1, 0), brainCoral);
        }

        // 4. Kelp Forests
        if (oceanKelp) {
            for (int ky = 1; ky <= 3; ky++) voxels.put(new BlockPos(2, ky, -1), kelp);
            voxels.put(new BlockPos(2, 4, -1), kelpTop);

            for (int ky = 1; ky <= 2; ky++) voxels.put(new BlockPos(2, ky, 0), kelp);
            voxels.put(new BlockPos(2, 3, 0), kelpTop);
        }

        // 5. Hydrothermal Magma Vents / Whirlpools
        if (oceanMagmaVents) {
            voxels.put(new BlockPos(0, 0, 0), magma);
        }

        // 6. Bioluminescence / Sea Pickles
        if (oceanSeaPickles || oceanBioluminescence) {
            voxels.put(new BlockPos(1, 0, 2), seaLantern);
            voxels.put(new BlockPos(1, 1, 2), seaPickle);
        }

        return voxels;
    }

    private Map<BlockPos, BlockState> generateStructureVoxels() {
        if (previewStructureId == null || previewStructureId.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        if (previewStructureId.equals(cachedStructureId) && cachedStructureVoxels != null) {
            return cachedStructureVoxels;
        }

        if (!previewStructureId.equals(cachedStructureId) && !isLoadingStructure) {
            loadStructureNbtAsync(previewStructureId);
        }

        if (cachedStructureVoxels != null && !cachedStructureVoxels.isEmpty()) {
            return cachedStructureVoxels;
        }

        return generateProceduralStructureVoxels(previewStructureId);
    }

    private void loadStructureNbtAsync(String structureId) {
        this.isLoadingStructure = true;
        this.cachedStructureId = structureId;

        CompletableFuture.runAsync(() -> {
            Map<BlockPos, BlockState> result = null;
            try {
                File file = findStructureFile(structureId);
                if (file != null && file.exists()) {
                    CompoundTag tag;
                    try {
                        tag = NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap());
                    } catch (Exception e) {
                        tag = NbtIo.read(file.toPath());
                    }

                    if (tag != null) {
                        List<BlockState> paletteStates = new ArrayList<>();
                        if (tag.contains("palette")) {
                            ListTag palTag = tag.getList("palette", Tag.TAG_COMPOUND);
                            for (int i = 0; i < palTag.size(); i++) {
                                CompoundTag blockTag = palTag.getCompound(i);
                                String blockName = blockTag.getString("Name");
                                paletteStates.add(getBlockState(blockName, Blocks.AIR));
                            }
                        }

                        Map<BlockPos, BlockState> voxels = new HashMap<>();
                        if (tag.contains("blocks")) {
                            ListTag blocksTag = tag.getList("blocks", Tag.TAG_COMPOUND);
                            int maxBlocks = Math.min(blocksTag.size(), 16000);
                            for (int i = 0; i < maxBlocks; i++) {
                                CompoundTag b = blocksTag.getCompound(i);
                                int stateIdx = b.getInt("state");
                                if (stateIdx >= 0 && stateIdx < paletteStates.size()) {
                                    BlockState state = paletteStates.get(stateIdx);
                                    if (state != null && !state.isAir()) {
                                        ListTag posTag = b.getList("pos", Tag.TAG_INT);
                                        if (posTag.size() == 3) {
                                            voxels.put(new BlockPos(posTag.getInt(0), posTag.getInt(1), posTag.getInt(2)), state);
                                        }
                                    }
                                }
                            }
                        }
                        if (!voxels.isEmpty()) {
                            result = voxels;
                        }
                    }
                }
            } catch (Throwable ignored) {}

            if (result == null || result.isEmpty()) {
                result = generateProceduralStructureVoxels(structureId);
            }

            final Map<BlockPos, BlockState> finalResult = result;
            Minecraft.getInstance().execute(() -> {
                this.cachedStructureVoxels = finalResult;
                this.isLoadingStructure = false;
            });
        });
    }

    private File findStructureFile(String name) {
        String clean = name;
        if (clean.contains(":")) {
            clean = clean.substring(clean.indexOf(':') + 1);
        }
        if (!clean.endsWith(".nbt") && !clean.endsWith(".litematic")) {
            clean = clean + ".nbt";
        }

        // 1. Mod structures folder
        File base = new File("src/main/resources/data/tpirateswg/structures");
        File f = new File(base, clean);
        if (f.exists()) return f;

        File treeF = new File(new File(base, "trees"), clean);
        if (treeF.exists()) return treeF;

        // 2. Relative to run directory
        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File runBase = new File(runParent, "src/main/resources/data/tpirateswg/structures");
            File rf = new File(runBase, clean);
            if (rf.exists()) return rf;
            File rtf = new File(new File(runBase, "trees"), clean);
            if (rtf.exists()) return rtf;
        }

        // 3. Schematics directory
        File schematicsDir = new File(FMLPaths.GAMEDIR.get().toFile(), "schematics");
        File schF = new File(schematicsDir, clean);
        if (schF.exists()) return schF;

        return null;
    }

    private Map<BlockPos, BlockState> generateProceduralStructureVoxels(String structureId) {
        Map<BlockPos, BlockState> voxels = new HashMap<>();
        String s = (structureId != null) ? structureId.toLowerCase() : "";

        if (s.contains("shipwreck") || s.contains("ship") || s.contains("boat")) {
            BlockState logState = Blocks.DARK_OAK_LOG.defaultBlockState();
            BlockState plankState = Blocks.OAK_PLANKS.defaultBlockState();
            BlockState fenceState = Blocks.OAK_FENCE.defaultBlockState();
            BlockState woolState = Blocks.WHITE_WOOL.defaultBlockState();
            BlockState chestState = Blocks.CHEST.defaultBlockState();
            BlockState lanternState = Blocks.LANTERN.defaultBlockState();

            for (int z = -4; z <= 4; z++) voxels.put(new BlockPos(0, 0, z), logState);
            for (int z = -3; z <= 3; z++) {
                voxels.put(new BlockPos(1, 1, z), plankState);
                voxels.put(new BlockPos(-1, 1, z), plankState);
                voxels.put(new BlockPos(2, 2, z), plankState);
                voxels.put(new BlockPos(-2, 2, z), plankState);
            }
            voxels.put(new BlockPos(0, 2, -4), plankState);
            voxels.put(new BlockPos(0, 3, -5), fenceState);
            voxels.put(new BlockPos(0, 3, 4), plankState);
            for (int y = 1; y <= 7; y++) voxels.put(new BlockPos(0, y, 0), fenceState);
            for (int x = -2; x <= 2; x++) {
                voxels.put(new BlockPos(x, 5, 0), woolState);
                voxels.put(new BlockPos(x, 6, 0), woolState);
            }
            voxels.put(new BlockPos(0, 1, 2), chestState);
            voxels.put(new BlockPos(0, 2, -2), lanternState);

        } else if (s.contains("ocean_ruin") || s.contains("monument") || s.contains("ruin")) {
            BlockState prismarine = Blocks.PRISMARINE_BRICKS.defaultBlockState();
            BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
            BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
            BlockState sand = Blocks.SAND.defaultBlockState();

            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    voxels.put(new BlockPos(x, 0, z), sand);
                }
            }
            for (int y = 1; y <= 4; y++) {
                voxels.put(new BlockPos(-2, y, -2), prismarine);
                voxels.put(new BlockPos(2, y, -2), prismarine);
                voxels.put(new BlockPos(-2, y, 2), prismarine);
                voxels.put(new BlockPos(2, y, 2), prismarine);
            }
            for (int x = -2; x <= 2; x++) {
                voxels.put(new BlockPos(x, 4, -2), prismarine);
                voxels.put(new BlockPos(x, 4, 2), prismarine);
            }
            voxels.put(new BlockPos(0, 1, 0), gold);
            voxels.put(new BlockPos(0, 2, 0), seaLantern);

        } else if (s.contains("village") || s.contains("house") || s.contains("mansion")) {
            BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
            BlockState log = Blocks.OAK_LOG.defaultBlockState();
            BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
            BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
            BlockState torch = Blocks.TORCH.defaultBlockState();

            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    voxels.put(new BlockPos(x, 0, z), cobble);
                }
            }
            for (int y = 1; y <= 4; y++) {
                voxels.put(new BlockPos(-2, y, -2), log);
                voxels.put(new BlockPos(2, y, -2), log);
                voxels.put(new BlockPos(-2, y, 2), log);
                voxels.put(new BlockPos(2, y, 2), log);

                voxels.put(new BlockPos(-2, y, 0), planks);
                voxels.put(new BlockPos(2, y, 0), planks);
                voxels.put(new BlockPos(0, y, -2), (y == 2) ? glass : planks);
                voxels.put(new BlockPos(0, y, 2), (y == 1 || y == 2) ? Blocks.AIR.defaultBlockState() : planks);
            }
            for (int x = -3; x <= 3; x++) {
                voxels.put(new BlockPos(x, 5, 0), cobble);
                voxels.put(new BlockPos(x, 5, -1), planks);
                voxels.put(new BlockPos(x, 5, 1), planks);
                voxels.put(new BlockPos(x, 6, 0), planks);
            }
            voxels.put(new BlockPos(1, 2, 3), torch);

        } else if (s.contains("outpost") || s.contains("tower") || s.contains("fortress")) {
            BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
            BlockState darkLog = Blocks.DARK_OAK_LOG.defaultBlockState();
            BlockState planks = Blocks.DARK_OAK_PLANKS.defaultBlockState();
            BlockState fence = Blocks.DARK_OAK_FENCE.defaultBlockState();

            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    voxels.put(new BlockPos(x, 0, z), cobble);
                    voxels.put(new BlockPos(x, 1, z), cobble);
                }
            }
            for (int y = 2; y <= 7; y++) {
                voxels.put(new BlockPos(-2, y, -2), darkLog);
                voxels.put(new BlockPos(2, y, -2), darkLog);
                voxels.put(new BlockPos(-2, y, 2), darkLog);
                voxels.put(new BlockPos(2, y, 2), darkLog);
            }
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    voxels.put(new BlockPos(x, 7, z), planks);
                    if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                        voxels.put(new BlockPos(x, 8, z), fence);
                    }
                }
            }
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    voxels.put(new BlockPos(x, 10, z), planks);
                }
            }

        } else if (s.contains("ancient_city") || s.contains("dungeon")) {
            BlockState deepslate = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            BlockState sculk = Blocks.SCULK_CATALYST.defaultBlockState();
            BlockState soulLantern = Blocks.SOUL_LANTERN.defaultBlockState();

            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    voxels.put(new BlockPos(x, 0, z), deepslate);
                }
            }
            for (int y = 1; y <= 5; y++) {
                voxels.put(new BlockPos(-2, y, -2), deepslate);
                voxels.put(new BlockPos(2, y, -2), deepslate);
                voxels.put(new BlockPos(-2, y, 2), deepslate);
                voxels.put(new BlockPos(2, y, 2), deepslate);
            }
            voxels.put(new BlockPos(0, 1, 0), sculk);
            voxels.put(new BlockPos(0, 2, 0), soulLantern);

        } else {
            BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
            BlockState ironBars = Blocks.IRON_BARS.defaultBlockState();
            BlockState chest = Blocks.CHEST.defaultBlockState();
            BlockState lantern = Blocks.LANTERN.defaultBlockState();

            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    voxels.put(new BlockPos(x, 0, z), stoneBricks);
                }
            }
            for (int y = 1; y <= 4; y++) {
                voxels.put(new BlockPos(-3, y, -3), stoneBricks);
                voxels.put(new BlockPos(3, y, -3), stoneBricks);
                voxels.put(new BlockPos(-3, y, 3), stoneBricks);
                voxels.put(new BlockPos(3, y, 3), stoneBricks);
                voxels.put(new BlockPos(0, y, -3), ironBars);
                voxels.put(new BlockPos(0, y, 3), ironBars);
            }
            voxels.put(new BlockPos(0, 1, 0), chest);
            voxels.put(new BlockPos(0, 2, 0), lantern);
        }

        return voxels;
    }

    // ====================================================================
    // MOUSE DRAG & ORBIT FOR 3D VIEWPORT
    // ====================================================================
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int rightBoxX = this.width - 180;
        int rightBoxY = 36 + 6;
        int rightBoxW = 164;
        int rightBoxH = this.height - 84;

        if (mouseX >= rightBoxX && mouseX <= rightBoxX + rightBoxW &&
            mouseY >= rightBoxY && mouseY <= rightBoxY + rightBoxH) {
            isDraggingPreview = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        isDraggingPreview = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isDraggingPreview) {
            previewRotationYaw += (float) (mouseX - lastMouseX) * 1.5f;
            previewRotationPitch += (float) (mouseY - lastMouseY) * 1.5f;
            if (previewRotationPitch > 80f) previewRotationPitch = 80f;
            if (previewRotationPitch < -80f) previewRotationPitch = -80f;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private void updatePreviewEntity() {
        if (this.minecraft == null || this.minecraft.level == null) return;

        try {
            ResourceLocation loc = ResourceLocation.tryParse(previewMobId);
            if (loc != null && BuiltInRegistries.ENTITY_TYPE.containsKey(loc)) {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(loc);
                Entity entity = type.create(this.minecraft.level);
                if (entity instanceof LivingEntity living) {
                    this.cachedPreviewEntity = living;
                    return;
                }
            }
        } catch (Exception ignored) {}

        try {
            this.cachedPreviewEntity = EntityType.DROWNED.create(this.minecraft.level);
        } catch (Exception ignored) {}
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!isDraggingPreview) {
            previewRotationYaw += 0.4f;
            if (previewRotationYaw > 360f) previewRotationYaw -= 360f;
        }

        guiGraphics.fill(0, 0, this.width, this.height, 0xF0090C14);
        guiGraphics.fill(6, 28, this.width - 6, this.height - 34, 0xCC141A2A);
        guiGraphics.renderOutline(6, 28, this.width - 12, this.height - 62, 0x44FFC83B);

        guiGraphics.drawString(getSafeFont(), "§6§lPIRATE BIOME STUDIO §7- In-Game Biome Configurator", 12, 10, 0xFFFFFF, true);

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int topY = 36;
        int rightBoxX = this.width - 180;
        int rightBoxY = topY + 6;
        int rightBoxW = 164;
        int rightBoxH = this.height - 84;

        if (currentTab == Tab.MOBS) {
            render3DMobBox(guiGraphics, rightBoxX, rightBoxY, rightBoxW, rightBoxH, mouseX, mouseY);
        } else if (currentTab == Tab.TREES) {
            render3DTreeBox(guiGraphics, rightBoxX, rightBoxY, rightBoxW, rightBoxH);
        } else if (currentTab == Tab.OCEAN) {
            render3DOceanBox(guiGraphics, rightBoxX, rightBoxY, rightBoxW, rightBoxH);
        } else if (currentTab == Tab.GENERAL || currentTab == Tab.SHAPES) {
            render3DIslandBox(guiGraphics, rightBoxX, rightBoxY, rightBoxW, rightBoxH);
        } else if (currentTab == Tab.STRUCTURES) {
            render3DStructureBox(guiGraphics, rightBoxX, rightBoxY, rightBoxW, rightBoxH);
        } else if (currentTab == Tab.ATMOSPHERE) {
            renderAtmosphereLabels(guiGraphics, topY);
        } else if (currentTab == Tab.EXPLORER && selectedExplorerBiome != null) {
            renderExplorerDetails(guiGraphics, topY);
        }

        // Notification Toast
        if (System.currentTimeMillis() < toastExpiryTime && !toastMessage.isEmpty()) {
            int toastW = getSafeFont().width(toastMessage) + 24;
            int toastX = (this.width - toastW) / 2;
            int toastY = this.height - 56;
            guiGraphics.fill(toastX, toastY, toastX + toastW, toastY + 20, 0xEE1E824C);
            guiGraphics.renderOutline(toastX, toastY, toastW, 20, 0xFF3ED583);
            guiGraphics.drawCenteredString(getSafeFont(), toastMessage, this.width / 2, toastY + 6, 0xFFFFFF);
        }
    }

    private void render3DMobBox(GuiGraphics guiGraphics, int x, int y, int w, int h, int mouseX, int mouseY) {
        guiGraphics.fill(x, y, x + w, y + h, 0xAA080B12);
        guiGraphics.renderOutline(x, y, w, h, 0x662BD9D9);
        guiGraphics.drawString(getSafeFont(), "§e§lModelo 3D Original", x + 16, y + 8, 0xFFFFFF, true);
        guiGraphics.drawString(getSafeFont(), "§7" + previewMobId, x + 10, y + 22, 0xAAAAAA, false);

        if (this.cachedPreviewEntity != null && this.minecraft != null && this.minecraft.level != null) {
            try {
                InventoryScreen.renderEntityInInventoryFollowsMouse(
                        guiGraphics,
                        x + 10, y + 30, x + w - 10, y + h - 10,
                        40, 0.0625f, (float) mouseX, (float) mouseY, this.cachedPreviewEntity
                );
            } catch (Exception e) {
                guiGraphics.drawString(getSafeFont(), "§c(Erro no modelo)", x + 10, y + 50, 0xFF5555, false);
            }
        }
    }

    private void render3DTreeBox(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        guiGraphics.fill(x, y, x + w, y + h, 0xAA080B12);
        guiGraphics.renderOutline(x, y, w, h, 0x6627AE60);
        guiGraphics.drawString(getSafeFont(), "§a§lÁrvore 3D Real (Blocos)", x + 10, y + 8, 0xFFFFFF, true);
        guiGraphics.drawString(getSafeFont(), "§7" + treePattern.toUpperCase() + " (" + treeHeight + "m)", x + 10, y + 20, 0xAAAAAA, false);

        Map<BlockPos, BlockState> voxels = generateTreeVoxels();
        render3DVoxelScene(guiGraphics, x, y, w, h, voxels, 9.0f);

        guiGraphics.drawString(getSafeFont(), "§8(Arraste para girar)", x + 24, y + h - 12, 0x777777, false);
    }

    private void render3DOceanBox(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        guiGraphics.fill(x, y, x + w, y + h, 0xAA080B12);
        guiGraphics.renderOutline(x, y, w, h, 0x6600FFFF);
        guiGraphics.drawString(getSafeFont(), "§b§lRecife 3D (Oceano)", x + 14, y + 8, 0xFFFFFF, true);
        guiGraphics.drawString(getSafeFont(), "§7Corais, Algas & Vents", x + 10, y + 20, 0xAAAAAA, false);

        Map<BlockPos, BlockState> voxels = generateOceanVoxels();
        render3DVoxelScene(guiGraphics, x, y, w, h, voxels, 8.0f);

        guiGraphics.drawString(getSafeFont(), "§8(Arraste para girar)", x + 24, y + h - 12, 0x777777, false);
    }

    private void render3DIslandBox(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        guiGraphics.fill(x, y, x + w, y + h, 0xAA080B12);
        guiGraphics.renderOutline(x, y, w, h, 0x66FFC83B);
        guiGraphics.drawString(getSafeFont(), "§6§lIlha 3D Real (Blocos)", x + 14, y + 8, 0xFFFFFF, true);
        guiGraphics.drawString(getSafeFont(), "§7Terreno Voxel & Oceano", x + 10, y + 20, 0xAAAAAA, false);

        Map<BlockPos, BlockState> voxels = generateIslandVoxels();
        render3DVoxelScene(guiGraphics, x, y, w, h, voxels, 7.5f);

        guiGraphics.drawString(getSafeFont(), "§8(Arraste para girar)", x + 24, y + h - 12, 0x777777, false);
    }

    private void render3DStructureBox(GuiGraphics guiGraphics, int x, int y, int w, int h) {
        guiGraphics.fill(x, y, x + w, y + h, 0xAA080B12);
        guiGraphics.renderOutline(x, y, w, h, 0x663498DB);
        guiGraphics.drawString(getSafeFont(), "§b§lEstrutura 3D Real", x + 12, y + 8, 0xFFFFFF, true);
        
        String displayStatus = isLoadingStructure ? "§eCarregando NBT..." : "§7" + previewStructureId.replace("minecraft:", "");
        guiGraphics.drawString(getSafeFont(), displayStatus, x + 10, y + 20, 0xAAAAAA, false);

        Map<BlockPos, BlockState> voxels = generateStructureVoxels();
        float dynamicScale = 8.0f;
        if (voxels != null && !voxels.isEmpty()) {
            int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
            int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
            int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
            for (BlockPos p : voxels.keySet()) {
                if (p.getX() < minX) minX = p.getX();
                if (p.getX() > maxX) maxX = p.getX();
                if (p.getY() < minY) minY = p.getY();
                if (p.getY() > maxY) maxY = p.getY();
                if (p.getZ() < minZ) minZ = p.getZ();
                if (p.getZ() > maxZ) maxZ = p.getZ();
            }
            int sizeX = Math.max(1, maxX - minX + 1);
            int sizeY = Math.max(1, maxY - minY + 1);
            int sizeZ = Math.max(1, maxZ - minZ + 1);
            int maxDim = Math.max(sizeX, Math.max(sizeY, sizeZ));
            dynamicScale = Math.max(1.5f, Math.min(14.0f, 90.0f / maxDim));
        }

        render3DVoxelScene(guiGraphics, x, y, w, h, voxels, dynamicScale);

        guiGraphics.drawString(getSafeFont(), "§8(Arraste para girar)", x + 24, y + h - 12, 0x777777, false);
    }

    private void renderAtmosphereLabels(GuiGraphics guiGraphics, int topY) {
        int leftX = 30;
        int col2X = leftX + 140 + 70;

        guiGraphics.drawString(getSafeFont(), "§b1. Céu (Sky Color)", leftX, topY + 4, 0xFFFFFF, false);
        renderColorSwatch(guiGraphics, leftX + 144, topY + 16, parseColor(skyColor));

        guiGraphics.drawString(getSafeFont(), "§b2. Neblina do Céu (Fog Color)", leftX, topY + 42, 0xFFFFFF, false);
        renderColorSwatch(guiGraphics, leftX + 144, topY + 54, parseColor(fogColor));

        guiGraphics.drawString(getSafeFont(), "§b3. Água do Mar (Water Color)", leftX, topY + 80, 0xFFFFFF, false);
        renderColorSwatch(guiGraphics, leftX + 144, topY + 92, parseColor(waterColor));

        guiGraphics.drawString(getSafeFont(), "§34. Neblina Subaquática (Water Fog)", col2X, topY + 4, 0xFFFFFF, false);
        renderColorSwatch(guiGraphics, col2X + 144, topY + 16, parseColor(waterFogColor));

        guiGraphics.drawString(getSafeFont(), "§a5. Folhagem das Árvores (Foliage)", col2X, topY + 42, 0xFFFFFF, false);
        renderColorSwatch(guiGraphics, col2X + 144, topY + 54, parseColor(foliageColor));

        guiGraphics.drawString(getSafeFont(), "§a6. Grama do Chão (Grass Color)", col2X, topY + 80, 0xFFFFFF, false);
        renderColorSwatch(guiGraphics, col2X + 144, topY + 92, parseColor(grassColor));
    }

    private void renderExplorerDetails(GuiGraphics guiGraphics, int topY) {
        int rightX = 15 + 220 + 20;
        int detailY = topY + 10;
        guiGraphics.drawString(getSafeFont(), "§6§lDetalhes do Bioma: §f" + selectedExplorerBiome.id, rightX, detailY, 0xFFFFFF, true);
        guiGraphics.drawString(getSafeFont(), "§7Arquivo: §f" + selectedExplorerBiome.filename, rightX, detailY + 16, 0xAAAAAA, false);

        JsonObject data = selectedExplorerBiome.data;
        if (data != null) {
            float temp = data.has("temperature") ? data.get("temperature").getAsFloat() : 0.8f;
            float down = data.has("downfall") ? data.get("downfall").getAsFloat() : 0.5f;
            guiGraphics.drawString(getSafeFont(), "§eTemperatura: §f" + temp + "  §bUmidade: §f" + down, rightX, detailY + 34, 0xFFFFFF, false);

            if (data.has("effects") && data.getAsJsonObject("effects").has("water_color")) {
                int wc = data.getAsJsonObject("effects").get("water_color").getAsInt();
                guiGraphics.drawString(getSafeFont(), "§3Cor da Água:", rightX, detailY + 52, 0xFFFFFF, false);
                renderColorSwatch(guiGraphics, rightX + 80, detailY + 48, wc);
            }

            if (data.has("spawners") && data.getAsJsonObject("spawners").isJsonObject()) {
                int mobCount = 0;
                JsonObject sp = data.getAsJsonObject("spawners");
                for (String key : sp.keySet()) {
                    if (sp.get(key).isJsonArray()) mobCount += sp.getAsJsonArray(key).size();
                }
                guiGraphics.drawString(getSafeFont(), "§aTotal de Mobs Configurados: §f" + mobCount, rightX, detailY + 74, 0xFFFFFF, false);
            }
        }
    }

    private void renderColorSwatch(GuiGraphics guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x, y, x + 16, y + 16, color | 0xFF000000);
        guiGraphics.renderOutline(x, y, 16, 16, 0xFFFFFFFF);
    }

    private int parseColor(String hex) {
        try {
            if (hex.startsWith("#")) hex = hex.substring(1);
            return (int) Long.parseLong(hex, 16);
        } catch (Exception e) {
            return 0xFFFFFF;
        }
    }

    private void showToast(String message) {
        this.toastMessage = message;
        this.toastExpiryTime = System.currentTimeMillis() + 3000;
    }

    // ====================================================================
    // JSON SERIALIZATION AND BIOME BOOK
    // ====================================================================
    private JsonObject buildBiomeJson() {
        JsonObject root = new JsonObject();
        root.addProperty("target_sea", targetSea);
        root.addProperty("has_precipitation", hasPrecipitation);
        root.addProperty("temperature", temperature);
        root.addProperty("temperature_modifier", temperatureModifier);
        root.addProperty("downfall", downfall);
        root.addProperty("creature_spawn_probability", Math.min(0.99f, Math.max(0.0f, creatureSpawnProb)));

        JsonObject effects = new JsonObject();
        effects.addProperty("sky_color", parseColor(skyColor));
        effects.addProperty("fog_color", parseColor(fogColor));
        effects.addProperty("water_color", parseColor(waterColor));
        effects.addProperty("water_fog_color", parseColor(waterFogColor));
        effects.addProperty("foliage_color", parseColor(foliageColor));
        effects.addProperty("grass_color", parseColor(grassColor));
        effects.addProperty("grass_color_modifier", grassColorModifier);

        JsonObject particleObj = new JsonObject();
        JsonObject optionsObj = new JsonObject();
        optionsObj.addProperty("type", particleType);
        particleObj.add("options", optionsObj);
        particleObj.addProperty("probability", particleProbability);
        effects.add("particle", particleObj);

        JsonObject moodObj = new JsonObject();
        moodObj.addProperty("sound", moodSound);
        moodObj.addProperty("tick_delay", 6000);
        moodObj.addProperty("block_search_extent", 8);
        moodObj.addProperty("offset", 2.0);
        effects.add("mood_sound", moodObj);

        JsonObject musicObj = new JsonObject();
        musicObj.addProperty("sound", musicSound);
        musicObj.addProperty("min_delay", 12000);
        musicObj.addProperty("max_delay", 24000);
        musicObj.addProperty("replace_current_music", false);
        effects.add("music", musicObj);

        root.add("effects", effects);

        // Surface Blocks
        JsonObject sb = new JsonObject();
        sb.addProperty("top", surfaceTop);
        sb.addProperty("under", surfaceUnder);
        sb.addProperty("underwater", surfaceUnderwater);
        sb.addProperty("stone", surfaceStone);
        root.add("surface_blocks", sb);

        // Spawners
        JsonObject spawners = new JsonObject();
        for (Map.Entry<String, List<MobEntry>> entry : mobSpawns.entrySet()) {
            JsonArray arr = new JsonArray();
            for (MobEntry m : entry.getValue()) {
                JsonObject mobObj = new JsonObject();
                mobObj.addProperty("type", m.entityId);
                mobObj.addProperty("weight", m.weight);
                mobObj.addProperty("minCount", m.minCount);
                mobObj.addProperty("maxCount", m.maxCount);
                arr.add(mobObj);
            }
            spawners.add(entry.getKey(), arr);
        }
        root.add("spawners", spawners);
        root.add("spawn_costs", new JsonObject());

        // Structures
        JsonArray structArr = new JsonArray();
        for (StructureEntry st : activeStructures) {
            JsonObject sObj = new JsonObject();
            sObj.addProperty("name", st.id);
            sObj.addProperty("placement", st.placement);
            sObj.addProperty("zone", st.zone);
            sObj.addProperty("weight", st.weight);
            sObj.addProperty("max_count", st.maxCount);
            structArr.add(sObj);
        }
        root.add("structures", structArr);

        // Features with Step 0 to Step 10 DAG compliance
        JsonArray features = new JsonArray();
        for (int i = 0; i < 11; i++) {
            JsonArray stepArr = new JsonArray();
            if (i == 1) {
                stepArr.add("minecraft:lake_lava_underground");
                stepArr.add("minecraft:lake_lava_surface");
            } else if (i == 3) {
                stepArr.add("minecraft:monster_room");
                stepArr.add("minecraft:monster_room_deep");
            } else if (i == 6) {
                // We no longer add vanilla ores here because they are handled manually 
                // by CustomBiomeOreSpawner or fully customized by the user.
            } else if (i == 8) {
                stepArr.add("minecraft:spring_water");
                stepArr.add("minecraft:spring_lava");
                if (oceanMagmaVents) stepArr.add("minecraft:underwater_magma");
            } else if (i == 9) {
                stepArr.add("minecraft:trees_birch_and_oak");
                stepArr.add("minecraft:flower_plains");
                stepArr.add("minecraft:patch_grass_plain");
                if (oceanSeagrass) stepArr.add("minecraft:seagrass_normal");
                if (oceanKelp) stepArr.add("minecraft:kelp_warm");
                if (oceanCorals) stepArr.add("minecraft:warm_ocean_vegetation");
                if (oceanSeaPickles) stepArr.add("minecraft:sea_pickle");
            }
            features.add(stepArr);
        }
        root.add("features", features);

        JsonObject carvers = new JsonObject();
        JsonArray airCarvers = new JsonArray();
        if (hasCaveCarvers) {
            airCarvers.add("minecraft:cave");
            airCarvers.add("minecraft:cave_extra_underground");
        }
        if (hasCanyonCarvers) {
            airCarvers.add("minecraft:canyon");
        }
        carvers.add("air", airCarvers);
        root.add("carvers", carvers);

        // Ocean & Marine Configuration (Events, Phenomena & Mod Hooks)
        JsonObject oceanObj = new JsonObject();
        oceanObj.addProperty("corals", oceanCorals);
        oceanObj.addProperty("kelp", oceanKelp);
        oceanObj.addProperty("seagrass", oceanSeagrass);
        oceanObj.addProperty("sea_pickles", oceanSeaPickles);
        oceanObj.addProperty("magma_vents", oceanMagmaVents);
        oceanObj.addProperty("bioluminescence", oceanBioluminescence);
        oceanObj.addProperty("storms_event", oceanStormsEvent);
        oceanObj.addProperty("whirlpools_event", oceanWhirlpoolsEvent);
        oceanObj.addProperty("ghost_ship_event", oceanGhostShipEvent);
        root.add("ocean_marine_config", oceanObj);

        // Shape Distribution
        JsonObject shapeDist = new JsonObject();
        shapeDist.addProperty("round", shapeRound);
        shapeDist.addProperty("star", shapeStar);
        shapeDist.addProperty("trilobe", shapeTrilobe);
        shapeDist.addProperty("pentagon", shapePentagon);
        shapeDist.addProperty("hexagon", shapeHexagon);
        shapeDist.addProperty("atoll", shapeAtoll);
        root.add("shape_distribution", shapeDist);

        // Tree Config
        JsonObject treeCfg = new JsonObject();
        treeCfg.addProperty("trunk", treeTrunk);
        treeCfg.addProperty("leaves", treeLeaf);
        treeCfg.addProperty("foliagePattern", treePattern);
        treeCfg.addProperty("height", treeHeight);
        treeCfg.addProperty("vines", treeVines);
        treeCfg.addProperty("beesChance", treeBeesChance);
        treeCfg.addProperty("curveDir", treeCurveDir);
        treeCfg.addProperty("bendAngle", treeBendAngle);
        treeCfg.addProperty("thickness", treeThickness);
        treeCfg.addProperty("wavyFactor", treeWavyFactor);
        treeCfg.addProperty("branchSplits", treeBranchSplits);
        root.add("treeConfig", treeCfg);

        // Custom Ores
        JsonArray oreArr = new JsonArray();
        for (OreEntry o : customOres) {
            JsonObject oObj = new JsonObject();
            oObj.addProperty("block", o.block);
            oObj.addProperty("target", o.target != null ? o.target : "minecraft:stone");
            oObj.addProperty("size", o.size);
            oObj.addProperty("count", o.count);
            oObj.addProperty("minY", o.minY);
            oObj.addProperty("maxY", o.maxY);
            oObj.addProperty("pattern", o.pattern != null ? o.pattern : "uniform");
            oreArr.add(oObj);
        }
        root.add("custom_ores", oreArr);

        return root;
    }

    private void saveBiomeJsonDirectly() {
        var current = buildBiomeJson();
        var definition = loadedBiomeDefinition == null ? current : loadedBiomeDefinition.deepCopy();
        if (loadedBiomeProjection != null) {
            current.entrySet().forEach(entry -> {
                String key = entry.getKey();
                if ("effects".equals(key)) {
                    var originalEffects = definition.getAsJsonObject(key);
                    var previousEffects = loadedBiomeProjection.getAsJsonObject(key);
                    entry.getValue().getAsJsonObject().entrySet().forEach(effect -> {
                        if (!effect.getValue().equals(previousEffects.get(effect.getKey()))) {
                            originalEffects.add(effect.getKey(), effect.getValue());
                        }
                    });
                } else if (!entry.getValue().equals(loadedBiomeProjection.get(key))) {
                    definition.add(key, entry.getValue());
                }
            });
        }
        String cleanId = biomeId.replace("tpirateswg:", "").trim();
        if (StudioBiomeStore.PROJECT_NAMESPACE.equals(biomeNamespace)) cleanId = biomeNamespace + ":" + cleanId;
        try {
            String code = new StudioBiomeStore.Draft(cleanId, definition).encode();
            StudioClientBridge.send(StudioTransfers.BOOK, code).whenComplete((result, error) ->
                    Minecraft.getInstance().execute(() -> showToast(error == null
                            ? result.message() : "O Minecraft não confirmou a entrega do livro.")));
        } catch (Exception e) {
            showToast("Erro ao salvar: " + e.getMessage());
        }
    }

    private void loadBiomePreset(String presetName) {
        biomeNamespace = tpirateswg.MODID;
        loadedBiomeDefinition = null;
        loadedBiomeProjection = null;
        this.biomeId = presetName;
        if (presetName.contains("radioativo")) {
            this.waterColor = "#1B4D3E";
            this.skyColor = "#507548";
            this.fogColor = "#2A402A";
            this.surfaceTop = "minecraft:podzol";
        } else if (presetName.contains("selenio")) {
            this.waterColor = "#4A154B";
            this.skyColor = "#7B1FA2";
            this.surfaceTop = "minecraft:purple_concrete_powder";
        } else if (presetName.contains("salmoura")) {
            this.waterColor = "#006699";
            this.surfaceTop = "minecraft:sand";
        } else {
            this.waterColor = "#3F76E4";
            this.surfaceTop = "minecraft:grass_block";
        }
        rebuildUI();
        showToast("Preset carregado: " + presetName);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
