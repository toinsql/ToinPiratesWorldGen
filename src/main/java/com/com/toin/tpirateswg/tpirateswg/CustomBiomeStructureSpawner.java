package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CustomBiomeStructureSpawner {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static class BiomeStructureConfig {
        public String name;
        public String placement; // "surface", "underground", "air"
        public String zone; // "center", "borders", "peaks", "uniform"
        public int weight; // 1-100
        public int max_count; // 0 = unlimited
        public String boss; // Boss entity ID
        public String mobs; // Mob entity ID
        boolean villagePiece;
    }

    // ====================================================================
    // VILLAGE CONFIG — in-game procedural village generator from Studio
    // ====================================================================
    public static class VillageConfig {
        public String centerPiece;          // Center .nbt structure ID
        public List<String> buildingIds;    // List of building piece IDs
        public int[] buildingWeights;       // Weights parallel to buildingIds
        public int[] buildingMaxCounts;     // Max counts per island, 0 = unlimited
        public String pathBlock;            // Block ID for roads ("" = no path)
        public int pathWidth;               // Road width in blocks
        public int spawnChance;             // 1-100, per-island spawn probability %
        public int minBuildings;            // Minimum buildings per village
        public int maxBuildings;            // Maximum buildings per village
        public String zone;                 // center/borders/peaks/uniform
        public long seed;                   // RNG seed
    }

    private static final Map<String, VillageConfig> VILLAGE_CONFIGS = new ConcurrentHashMap<>();

    private static final Map<String, List<BiomeStructureConfig>> STRUCTURES_PER_BIOME = new ConcurrentHashMap<>();
    private static final Map<String, StructureTemplate> TEMPLATE_CACHE = new ConcurrentHashMap<>();

    // Pre-indexed structure registry cache: avoids repeated entrySet() scans on hot worldgen paths.
    private static final Map<String, net.minecraft.world.level.levelgen.structure.Structure> STRUCTURE_REGISTRY_CACHE = new ConcurrentHashMap<>();
    // Pre-computed set of custom jigsaw structure IDs for O(1) isCustomJigsawStructure() lookup.
    private static final Set<String> CUSTOM_JIGSAW_IDS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static boolean initialized = false;

    // Set of chunk positions (encoded longs) where structures have been spawned — used to whitelist mob spawning.
    // BOUNDED: automatically trimmed to prevent OOM as the world is explored.
    public static final Set<Long> STRUCTURE_CHUNK_WHITELIST = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final int WHITELIST_MAX = 50_000;

    // Tracks structures successfully generated natively to avoid duplicate NBT placement.
    // BOUNDED: automatically trimmed to prevent OOM.
    public static final Set<String> SPAWNED_NATIVE_STRUCTURES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final int SPAWNED_MAX = 10_000;

    /** Add a chunk position to the whitelist, trimming the oldest entries if over the cap. */
    public static void addToWhitelist(long chunkKey) {
        if (STRUCTURE_CHUNK_WHITELIST.size() >= WHITELIST_MAX) {
            // Remove ~10% of entries to make room (fast clear rather than one-by-one)
            java.util.Iterator<Long> it = STRUCTURE_CHUNK_WHITELIST.iterator();
            int toRemove = WHITELIST_MAX / 10;
            while (it.hasNext() && toRemove-- > 0) { it.next(); it.remove(); }
        }
        STRUCTURE_CHUNK_WHITELIST.add(chunkKey);
    }

    /** Record a spawned native structure key, trimming if over cap. */
    public static void addSpawnedNative(String key) {
        if (SPAWNED_NATIVE_STRUCTURES.size() >= SPAWNED_MAX) {
            java.util.Iterator<String> it = SPAWNED_NATIVE_STRUCTURES.iterator();
            int toRemove = SPAWNED_MAX / 10;
            while (it.hasNext() && toRemove-- > 0) { it.next(); it.remove(); }
        }
        SPAWNED_NATIVE_STRUCTURES.add(key);
    }

    // Thread-safe chunk generation context: set in generateRegisteredStructures and read in placeCustomStructures.
    // This avoids relying on worker-thread ThreadLocals, which may not be shared across pipeline stages.
    private static final Map<Long, GenerationContextInfo> GENERATION_CONTEXT = new ConcurrentHashMap<>();

    private static class GenerationContextInfo {
        final net.minecraft.core.RegistryAccess registryAccess;
        final ChunkGenerator chunkGenerator;
        final net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState;
        final net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager;

        GenerationContextInfo(net.minecraft.core.RegistryAccess registryAccess, ChunkGenerator chunkGenerator,
                              net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState,
                              net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager) {
            this.registryAccess = registryAccess;
            this.chunkGenerator = chunkGenerator;
            this.structureState = structureState;
            this.templateManager = templateManager;
        }
    }

    public static BiomeStructureConfig getConfigForStructure(ResourceLocation biomeId, String structureName) {
        if (biomeId == null || structureName == null) return null;
        List<BiomeStructureConfig> list = STRUCTURES_PER_BIOME.get(biomeId.getPath());
        if (list == null) list = STRUCTURES_PER_BIOME.get(biomeId.toString());
        if (list != null) {
            ResourceLocation targetRl = ResourceLocation.tryParse(structureName);
            for (BiomeStructureConfig cfg : list) {
                if (cfg.name == null) continue;
                if (cfg.name.equals(structureName)) return cfg;
                if (targetRl != null) {
                    ResourceLocation cfgRl = ResourceLocation.tryParse(cfg.name);
                    if (cfgRl != null && cfgRl.getNamespace().equals(targetRl.getNamespace())) {
                        if (targetRl.getPath().endsWith(cfgRl.getPath()) || cfgRl.getPath().endsWith(targetRl.getPath())) {
                            return cfg;
                        }
                    }
                }
            }
        }
        return null;
    }

    public static Map.Entry<ResourceLocation, net.minecraft.world.level.levelgen.structure.Structure> findRegisteredStructure(net.minecraft.core.Registry<net.minecraft.world.level.levelgen.structure.Structure> registry, String name) {
        if (name == null || name.isBlank() || registry == null) return null;
        String clean = name.endsWith(".nbt") ? name.substring(0, name.length() - 4) : name;
        ResourceLocation rl = ResourceLocation.tryParse(clean);
        if (rl == null) return null;

        var opt = registry.getOptional(ResourceKey.create(Registries.STRUCTURE, rl));
        if (opt.isPresent()) {
            return Map.entry(rl, opt.get());
        }

        // Try known mod subfolders (e.g. Alex's Caves: candy_cavity/, etc.)
        String[] subfolders = {"candy_cavity/", "abyssal_chasm/", "forlorn_hollows/", "magnetic_caves/", "primordial_caves/", "toxic_caves/"};
        for (String sub : subfolders) {
            ResourceLocation subRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath());
            if (subRl != null) {
                var subOpt = registry.getOptional(ResourceKey.create(Registries.STRUCTURE, subRl));
                if (subOpt.isPresent()) {
                    return Map.entry(subRl, subOpt.get());
                }
            }
        }

        // Suffix/Fuzzy match within the same namespace — cache result to avoid repeat scans.
        for (var entry : registry.entrySet()) {
            ResourceLocation regId = entry.getKey().location();
            if (regId.getNamespace().equals(rl.getNamespace())) {
                if (regId.getPath().equals(rl.getPath()) || regId.getPath().endsWith("/" + rl.getPath()) || regId.getPath().contains(rl.getPath())) {
                    // Cache the fuzzy match so subsequent calls skip this scan.
                    STRUCTURE_REGISTRY_CACHE.put(name, entry.getValue());
                    return Map.entry(regId, entry.getValue());
                }
            }
        }
        return null;
    }

    public static boolean isCustomJigsawStructure(ResourceLocation id) {
        if (id == null) return false;
        // O(1) lookup using pre-built set — avoids nested loop over all biome configs every chunk.
        return CUSTOM_JIGSAW_IDS.contains(id.toString()) || CUSTOM_JIGSAW_IDS.contains(id.getPath());
    }

    public static Map.Entry<ResourceLocation, StructureTemplatePool> findTemplatePool(net.minecraft.core.Registry<StructureTemplatePool> registry, String name) {
        if (name == null || name.isBlank() || registry == null) return null;
        String clean = name.endsWith(".nbt") ? name.substring(0, name.length() - 4) : name;
        ResourceLocation rl = ResourceLocation.tryParse(clean);
        if (rl == null) return null;

        if (rl.getNamespace().equals("tpirateswg") && rl.getPath().startsWith("gingerbread_town")) {
            ResourceLocation townCenter = ResourceLocation.tryParse("tpirateswg:gingerbread_town/town_center");
            if (townCenter != null) {
                var townOpt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, townCenter));
                if (townOpt.isPresent()) {
                    return Map.entry(townCenter, townOpt.get());
                }
            }
        }

        var opt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, rl));
        if (opt.isPresent()) {
            return Map.entry(rl, opt.get());
        }

        // Try known mod subfolders
        String[] subfolders = {"candy_cavity/", "abyssal_chasm/", "forlorn_hollows/", "magnetic_caves/", "primordial_caves/", "toxic_caves/"};
        for (String sub : subfolders) {
            ResourceLocation subRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath());
            if (subRl != null) {
                var subOpt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, subRl));
                if (subOpt.isPresent()) {
                    return Map.entry(subRl, subOpt.get());
                }
            }
            for (String suffix : List.of("/start_pool", "/start", "/root", "/center", "/base", "/town_center", "/town_centers", "_1", "_2", "/donut_arch", "/gingerbread_town")) {
                ResourceLocation poolRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath() + suffix);
                if (poolRl != null) {
                    var poolOpt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, poolRl));
                    if (poolOpt.isPresent()) {
                        return Map.entry(poolRl, poolOpt.get());
                    }
                }
            }
        }

        // Fuzzy/suffix search across the registry
        for (var entry : registry.entrySet()) {
            ResourceLocation regId = entry.getKey().location();
            if (regId.getNamespace().equals(rl.getNamespace())) {
                String path = regId.getPath();
                if (path.equals(rl.getPath()) || path.endsWith("/" + rl.getPath()) || path.contains(rl.getPath())) {
                    return Map.entry(regId, entry.getValue());
                }
            }
        }
        return null;
    }

    public static StructureTemplatePool getStartPoolFromStructure(net.minecraft.world.level.levelgen.structure.Structure structure, net.minecraft.core.Registry<StructureTemplatePool> poolReg) {
        if (structure == null) return null;

        // Class hierarchy inspection (fields + zero-arg methods)
        Class<?> curr = structure.getClass();
        while (curr != null && curr != Object.class) {
            // Check zero-arg methods returning StructureTemplatePool or Holder
            for (java.lang.reflect.Method m : curr.getDeclaredMethods()) {
                if (m.getParameterCount() == 0) {
                    try {
                        m.setAccessible(true);
                        Object val = m.invoke(structure);
                        if (val instanceof StructureTemplatePool pool) {
                            return pool;
                        }
                        if (val instanceof net.minecraft.core.Holder<?> holder) {
                            if (holder.isBound() && holder.value() instanceof StructureTemplatePool pool) {
                                return pool;
                            }
                            if (holder.unwrapKey().isPresent() && poolReg != null) {
                                var opt = poolReg.getOptional(holder.unwrapKey().get().location());
                                if (opt.isPresent()) return opt.get();
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            }

            // Check declared fields
            for (java.lang.reflect.Field f : curr.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Object val = f.get(structure);
                    if (val == null) continue;

                    // Direct StructureTemplatePool
                    if (val instanceof StructureTemplatePool pool) {
                        return pool;
                    }

                    // Holder<StructureTemplatePool>
                    if (val instanceof net.minecraft.core.Holder<?> holder) {
                        if (holder.isBound() && holder.value() instanceof StructureTemplatePool pool) {
                            return pool;
                        }
                        if (holder.unwrapKey().isPresent()) {
                            ResourceLocation poolLoc = holder.unwrapKey().get().location();
                            if (poolReg != null) {
                                var opt = poolReg.getOptional(poolLoc);
                                if (opt.isPresent()) {
                                    return opt.get();
                                }
                            }
                        }
                    }

                    // ResourceLocation pointing directly to a registered TemplatePool
                    if (val instanceof ResourceLocation poolLoc && poolReg != null) {
                        var opt = poolReg.getOptional(poolLoc);
                        if (opt.isPresent()) {
                            return opt.get();
                        }
                    }

                    // ResourceKey<StructureTemplatePool>
                    if (val instanceof net.minecraft.resources.ResourceKey<?> key &&
                        net.minecraft.core.registries.Registries.TEMPLATE_POOL.equals(key.registryKey()) &&
                        poolReg != null) {
                        ResourceLocation poolLoc = key.location();
                        var opt = poolReg.getOptional(poolLoc);
                        if (opt.isPresent()) {
                            return opt.get();
                        }
                    }

                    // Nested object inspection (1-level deep)
                    if (!val.getClass().getName().startsWith("java.") && !val.getClass().isPrimitive()) {
                        for (java.lang.reflect.Field subF : val.getClass().getDeclaredFields()) {
                            try {
                                subF.setAccessible(true);
                                Object subVal = subF.get(val);
                                if (subVal instanceof StructureTemplatePool pool) return pool;
                                if (subVal instanceof net.minecraft.core.Holder<?> holder) {
                                    if (holder.isBound() && holder.value() instanceof StructureTemplatePool pool) return pool;
                                    if (holder.unwrapKey().isPresent() && poolReg != null) {
                                        var opt = poolReg.getOptional(holder.unwrapKey().get().location());
                                        if (opt.isPresent()) return opt.get();
                                    }
                                }
                            } catch (Throwable ignored) {}
                        }
                    }
                } catch (Throwable ignored) {}
            }
            curr = curr.getSuperclass();
        }
        return null;
    }

    public static StructureTemplate extractTemplateFromPool(WorldGenLevel level, StructureTemplatePool pool) {
        return extractTemplateFromPool(level, pool, RandomSource.create());
    }

    public static StructureTemplate extractTemplateFromPool(WorldGenLevel level, StructureTemplatePool pool, RandomSource safeRandom) {
        if (pool == null || level == null || level.getServer() == null) return null;
        try {
            // Use safeRandom - NEVER use level.getRandom() on worldgen threads (crashes LegacyRandomSource)
            var templates = pool.getShuffledTemplates(safeRandom);
            if (templates.isEmpty()) return null;
            var structManager = level.getServer().getStructureManager();

            for (StructurePoolElement element : templates) {
                List<StructurePoolElement> elementsToInspect = new ArrayList<>();
                elementsToInspect.add(element);
                try {
                    Class<?> listClass = Class.forName("net.minecraft.world.level.levelgen.structure.pools.ListPoolElement");
                    if (listClass.isInstance(element)) {
                        for (java.lang.reflect.Field lf : listClass.getDeclaredFields()) {
                            lf.setAccessible(true);
                            Object lVal = lf.get(element);
                            if (lVal instanceof List<?> lList) {
                                for (Object item : lList) {
                                    if (item instanceof StructurePoolElement spe) {
                                        elementsToInspect.add(spe);
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {}

                for (StructurePoolElement subEl : elementsToInspect) {
                    // 1. Try public/declared methods on the element (e.g. getTemplate(manager) or getTemplate())
                    for (java.lang.reflect.Method m : subEl.getClass().getMethods()) {
                        if (StructureTemplate.class.isAssignableFrom(m.getReturnType())) {
                            try {
                                m.setAccessible(true);
                                if (m.getParameterCount() == 0) {
                                    StructureTemplate st = (StructureTemplate) m.invoke(subEl);
                                    if (st != null) return st;
                                } else if (m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(structManager.getClass())) {
                                    StructureTemplate st = (StructureTemplate) m.invoke(subEl, structManager);
                                    if (st != null) return st;
                                }
                            } catch (Throwable ignored) {}
                        }
                    }

                    // 2. Try all fields across element class hierarchy
                    Class<?> curr = subEl.getClass();
                    while (curr != null && curr != Object.class) {
                        for (java.lang.reflect.Field f : curr.getDeclaredFields()) {
                            try {
                                f.setAccessible(true);
                                Object val = f.get(subEl);
                                if (val == null) continue;

                                if (val instanceof StructureTemplate st) return st;

                                if (val instanceof net.minecraft.core.Holder<?> holder) {
                                    if (holder.isBound() && holder.value() instanceof StructureTemplate st) return st;
                                    if (holder.unwrapKey().isPresent()) {
                                        var opt = structManager.get(holder.unwrapKey().get().location());
                                        if (opt.isPresent()) return opt.get();
                                    }
                                }

                                if (val instanceof ResourceLocation rl) {
                                    var opt = structManager.get(rl);
                                    if (opt.isPresent()) return opt.get();
                                }

                                if (val instanceof com.mojang.datafixers.util.Either<?, ?> either) {
                                    Object right = either.right().orElse(null);
                                    if (right instanceof StructureTemplate st) return st;
                                    if (right instanceof net.minecraft.core.Holder<?> holder) {
                                        if (holder.isBound() && holder.value() instanceof StructureTemplate st) return st;
                                        if (holder.unwrapKey().isPresent()) {
                                            var opt = structManager.get(holder.unwrapKey().get().location());
                                            if (opt.isPresent()) return opt.get();
                                        }
                                    }
                                    Object left = either.left().orElse(null);
                                    if (left instanceof ResourceLocation rl) {
                                        var opt = structManager.get(rl);
                                        if (opt.isPresent()) return opt.get();
                                    }
                                    if (left instanceof net.minecraft.core.Holder<?> holder) {
                                        if (holder.isBound() && holder.value() instanceof StructureTemplate st) return st;
                                        if (holder.unwrapKey().isPresent()) {
                                            var opt = structManager.get(holder.unwrapKey().get().location());
                                            if (opt.isPresent()) return opt.get();
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {}
                        }
                        curr = curr.getSuperclass();
                    }

                    // 3. Fallback: Parse ResourceLocation from element.toString()
                    String elStr = subEl.toString();
                    java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("([a-z0-9_.-]+:[a-z0-9_./-]+)").matcher(elStr);
                    while (matcher.find()) {
                        String candidate = matcher.group(1);
                        ResourceLocation candRl = ResourceLocation.tryParse(candidate);
                        if (candRl != null) {
                            var opt = structManager.get(candRl);
                            if (opt.isPresent()) return opt.get();
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Could not extract template from pool: {}", e.getMessage(), e);
        }
        return null;
    }

    public static void populateLootContainer(WorldGenLevel level, BlockPos pos, RandomizableContainerBlockEntity rc, ResourceKey<LootTable> lootKey) {
        if (rc == null || lootKey == null) return;
        try {
            // Use a local seed derived from position - NEVER use level.getRandom() on worldgen threads
            long localSeed = pos.asLong() * 6364136223846793005L + 1442695040888963407L;
            rc.setLootTable(lootKey, localSeed);

            // Directly fill the inventory as well, ensuring it is 100% never empty!
            if (level.getServer() != null) {
                LootTable table = level.getServer().reloadableRegistries().getLootTable(lootKey);
                if (table == LootTable.EMPTY) {
                    lootKey = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse("minecraft:chests/simple_dungeon"));
                    table = level.getServer().reloadableRegistries().getLootTable(lootKey);
                }

                if (table != null && table != LootTable.EMPTY && level.getLevel() instanceof ServerLevel sl) {
                    LootParams params = new LootParams.Builder(sl)
                            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                            .create(LootContextParamSets.CHEST);
                    long fillSeed = pos.asLong() * 0x9e3779b97f4a7c15L;
                    table.fill(rc, params, fillSeed);
                }
            }
            rc.setChanged();
        } catch (Exception e) {
            LOGGER.warn("[PiratesWG] Failed to populate loot container at {}: {}", pos, e.getMessage());
        }
    }

    private record PlacementIsland(int cx, int cz, int centerX, int centerZ, double islandRadius) {
    }

    private static PlacementIsland placementIsland(ChunkGenerator generator, int x, int z) {
        if (generator instanceof NaturalChunkGenerator natural) {
            NaturalBiomeSource source = natural.naturalBiomes();
            int cx = Math.floorDiv(x, NaturalIslands.CELL_SIZE);
            int cz = Math.floorDiv(z, NaturalIslands.CELL_SIZE);
            if (source.sculptureAt(x, z) != null) {
                return new PlacementIsland(cx, cz, cx * NaturalIslands.CELL_SIZE + NaturalIslands.CELL_SIZE / 2,
                        cz * NaturalIslands.CELL_SIZE + NaturalIslands.CELL_SIZE / 2, NaturalIslands.CELL_SIZE * .43);
            }
            var island = source.layout().cellAt(x, z);
            return source.coastDistance(x, z) > -25
                    ? new PlacementIsland(island.cellX(), island.cellZ(), island.x(), island.z(), island.radius()) : null;
        }
        int cellX = Math.floorDiv(x, IslandMath.CELL_SIZE);
        int cellZ = Math.floorDiv(z, IslandMath.CELL_SIZE);
        for (int cx = cellX - 2; cx <= cellX + 2; cx++) {
            for (int cz = cellZ - 2; cz <= cellZ + 2; cz++) {
                IslandMath.IslandData island = IslandMath.getCachedIslandData(cx, cz);
                if (island.isValid && Math.hypot(x - island.centerX, z - island.centerZ) <= island.islandRadius * 1.35) {
                    return new PlacementIsland(cx, cz, island.centerX, island.centerZ, island.islandRadius);
                }
            }
        }
        return null;
    }

    public static void generateRegisteredStructures(ChunkGenerator chunkGenerator, net.minecraft.core.RegistryAccess registryAccess, net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager) {
        if (!initialized) reloadStructures();

        ChunkPos cPos = chunk.getPos();

        // Store generation context so Jigsaw assembly can use the actual parameters on the decoration thread.
        GENERATION_CONTEXT.put(cPos.toLong(), new GenerationContextInfo(registryAccess, chunkGenerator, structureState, templateManager));

        int minX = cPos.getMinBlockX();
        int minZ = cPos.getMinBlockZ();
        int sampleX = minX + 8;
        int sampleZ = minZ + 8;
        int seaLevel = chunkGenerator.getSeaLevel();
        int surfaceY = chunkGenerator.getBaseHeight(sampleX, sampleZ, Heightmap.Types.WORLD_SURFACE_WG, chunk, structureState.randomState());
        if (surfaceY < seaLevel - 1) return;

        net.minecraft.world.level.biome.BiomeSource biomeSource = chunkGenerator.getBiomeSource();
        net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biomeHolder = biomeSource.getNoiseBiome(sampleX >> 2, surfaceY >> 2, sampleZ >> 2, structureState.randomState().sampler());
        ResourceLocation biomeId = biomeHolder.unwrapKey().map(k -> k.location()).orElse(null);
        if (biomeId == null) return;
        List<BiomeStructureConfig> list = STRUCTURES_PER_BIOME.get(biomeId.getPath());
        if (list == null) list = STRUCTURES_PER_BIOME.get(biomeId.toString());
        if (list == null || list.isEmpty()) return;

        RandomSource random = RandomSource.create(structureState.getLevelSeed() + cPos.toLong());
        PlacementIsland island = placementIsland(chunkGenerator, sampleX, sampleZ);

        var structureReg = registryAccess.registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);

        for (BiomeStructureConfig cfg : list) {
            if (cfg.name == null || cfg.name.isBlank()) continue;
            var structureEntry = findRegisteredStructure(structureReg, cfg.name);
            if (structureEntry == null) continue; // Skip if not a registered structure in game

            ResourceLocation structId = structureEntry.getKey();
            net.minecraft.world.level.levelgen.structure.Structure structure = structureEntry.getValue();
            if (structure == null) continue;

            if (island != null) {
                double distToCenter = Math.hypot(sampleX - island.centerX, sampleZ - island.centerZ);
                double r = distToCenter / island.islandRadius;
                String zone = (cfg.zone != null && !cfg.zone.isBlank()) ? cfg.zone.toLowerCase().trim() : "uniform";
                if ("center".equals(zone) && r > 0.35) continue;
                else if ("peaks".equals(zone) && r > 0.20) continue;
                else if (("borders".equals(zone) || "beach".equals(zone) || "outer_ring".equals(zone)) && (r < 0.60 || r > 1.10)) continue;
                else if (!"uniform".equals(zone) && !"surface".equals(zone) && r > 1.15) continue;
            }

            boolean shouldSpawn = false;
            if (cfg.max_count > 0 && island != null) {
                for (int i = 0; i < cfg.max_count; i++) {
                    long seed = (((long) island.cx * 3128911L) ^ ((long) island.cz * 9871147L) ^ cfg.name.hashCode() ^ ((long) i * 1442968193L)) & 0xFFFFFFFFL;
                    Random rand = new Random(seed);
                    if (rand.nextInt(100) >= cfg.weight) continue;
                    int[] targetPos = computeZonePosition(island, cfg, rand);
                    if (targetPos[0] >= minX && targetPos[0] < minX + 16 && targetPos[1] >= minZ && targetPos[1] < minZ + 16) {
                        shouldSpawn = true; break;
                    }
                }
            } else {
                double spawnChance = Math.min(1.0, cfg.weight / 100.0);
                if (random.nextDouble() < spawnChance) shouldSpawn = true;
            }

            if (shouldSpawn) {
                
                // MOCK CHUNK GENERATOR TRICK: Provide a fake chunk generator to bypass custom hardcoded biome checks in other mods
                net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> targetBiome = structure.biomes().stream().findFirst().orElse(null);
                if (targetBiome == null) {
                    targetBiome = chunkGenerator.getBiomeSource().possibleBiomes().stream().findFirst().orElse(null);
                }
                
                ChunkGenerator genToUse = chunkGenerator;
                if (targetBiome != null) {
                    genToUse = new MockChunkGenerator(chunkGenerator, targetBiome, 205);
                }

                net.minecraft.world.level.levelgen.structure.StructureStart start = structure.generate(
                    registryAccess, genToUse, genToUse.getBiomeSource(), structureState.randomState(), templateManager,
                    structureState.getLevelSeed(), cPos, 0, chunk, b -> true
                );
                
                if (start != null && start.isValid()) {
                    // Force native Jigsaw starts above island surface. Do not reject cave Y starts.
                    int localSurfaceX = sampleX - minX;
                    int localSurfaceZ = sampleZ - minZ;
                    int groundY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localSurfaceX, localSurfaceZ);

                    int nativeMinY = start.getBoundingBox().minY();
                    int deltaY = (groundY + 1) - nativeMinY;
                    if (deltaY != 0) {
                        java.util.List<net.minecraft.world.level.levelgen.structure.StructurePiece> pieces = start.getPieces();
                        for (net.minecraft.world.level.levelgen.structure.StructurePiece piece : pieces) {
                            piece.move(0, deltaY, 0);
                        }
                    }

                    // Rebuild the StructureStart using the shifted PiecesContainer so the bounding box recalculates.
                    net.minecraft.world.level.levelgen.structure.StructureStart shiftedStart =
                            new net.minecraft.world.level.levelgen.structure.StructureStart(structure, cPos, 0, new net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer(start.getPieces()));
                    if (!shiftedStart.isValid()) {
                        shiftedStart = start;
                    }

                    net.minecraft.world.level.levelgen.structure.BoundingBox bb = shiftedStart.getBoundingBox();
                    if (NaturalChunkGenerator.isVillage(cfg.name) && chunkGenerator instanceof NaturalChunkGenerator natural
                            && !natural.safeVillageFootprint(chunk, structureState.randomState(), bb)) continue;

                    chunk.setStartForStructure(structure, shiftedStart);
                    chunk.addReferenceForStructure(structure, cPos.toLong());
                    structureManager.setStartForStructure(net.minecraft.core.SectionPos.bottomOf(chunk), structure, shiftedStart, chunk);
                    addToWhitelist(cPos.toLong());

                    // Multi-chunk reference registration for advancements and /locate.
                    long originChunkLong = cPos.toLong();
                    int minRefCX = bb.minX() >> 4;
                    int maxRefCX = bb.maxX() >> 4;
                    int minRefCZ = bb.minZ() >> 4;
                    int maxRefCZ = bb.maxZ() >> 4;
                    for (int refCx = minRefCX; refCx <= maxRefCX; refCx++) {
                        for (int refCz = minRefCZ; refCz <= maxRefCZ; refCz++) {
                            long refChunkLong = ChunkPos.asLong(refCx, refCz);
                            addToWhitelist(refChunkLong);
                            if (structureManager != null) {
                                try {
                                    structureManager.addReferenceForStructure(net.minecraft.core.SectionPos.of(refCx, 0, refCz), structure, originChunkLong, chunk);
                                } catch (Throwable ignored) {}
                            }
                        }
                    }

                    String spawnedKey = (island != null ? (island.cx + "," + island.cz) : (cPos.x + "," + cPos.z)) + "#" + cfg.name;
                    addSpawnedNative(spawnedKey);
                }

            }
        }
    }

    public static class DummyPiece extends net.minecraft.world.level.levelgen.structure.StructurePiece {
        public DummyPiece(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext context, net.minecraft.nbt.CompoundTag tag) {
            super(tpirateswg.DUMMY_PIECE.get(), tag);
        }
        public DummyPiece(net.minecraft.world.level.levelgen.structure.BoundingBox bb) {
            super(tpirateswg.DUMMY_PIECE.get(), 0, bb);
        }
        @Override
        protected void addAdditionalSaveData(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext context, net.minecraft.nbt.CompoundTag tag) {}
        @Override
        public void postProcess(net.minecraft.world.level.WorldGenLevel level, net.minecraft.world.level.StructureManager structureManager, net.minecraft.world.level.chunk.ChunkGenerator chunkGenerator, net.minecraft.util.RandomSource random, net.minecraft.world.level.levelgen.structure.BoundingBox box, net.minecraft.world.level.ChunkPos chunkPos, net.minecraft.core.BlockPos pos) {}
    }

    public static void placeCustomStructures(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        if (!initialized) reloadStructures();

        ChunkPos cPos = chunk.getPos();
        GenerationContextInfo ctx = GENERATION_CONTEXT.remove(cPos.toLong());

        int minX = cPos.getMinBlockX();
        int minZ = cPos.getMinBlockZ();
        int sampleX = minX + 8;
        int sampleZ = minZ + 8;
        int seaLevel = level.getSeaLevel();
        int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, 8, 8);
        if (surfaceY < seaLevel - 1) return;

        ResourceLocation biomeId = level.getBiome(new BlockPos(sampleX, surfaceY, sampleZ))
                .unwrapKey().map(k -> k.location()).orElse(null);
        if (biomeId == null) return;
        List<BiomeStructureConfig> list = STRUCTURES_PER_BIOME.get(biomeId.getPath());
        if (list == null) list = STRUCTURES_PER_BIOME.get(biomeId.toString());
        if (list == null || list.isEmpty()) return;

        // Create a thread-safe, chunk-deterministic random - NEVER use level.getRandom() on worldgen threads
        RandomSource random = RandomSource.create(cPos.toLong() * 0x9e3779b97f4a7c15L ^ level.getSeed());
        PlacementIsland island = placementIsland(level.getLevel().getChunkSource().getGenerator(), sampleX, sampleZ);

        for (BiomeStructureConfig cfg : list) {
            if (cfg.name == null || cfg.name.isBlank()) continue;

            // Check if already placed natively on this island/chunk to avoid double-placement
            String spawnedKey = (island != null ? (island.cx + "," + island.cz) : (cPos.x + "," + cPos.z)) + "#" + cfg.name;
            if (SPAWNED_NATIVE_STRUCTURES.contains(spawnedKey)) {
                continue;
            }

            if (island != null) {
                double distToCenter = Math.hypot(sampleX - island.centerX, sampleZ - island.centerZ);
                double r = distToCenter / island.islandRadius;
                String zone = (cfg.zone != null && !cfg.zone.isBlank()) ? cfg.zone.toLowerCase().trim() : "uniform";
                if ("center".equals(zone) && r > 0.35) continue;
                else if ("peaks".equals(zone) && r > 0.20) continue;
                else if (("borders".equals(zone) || "beach".equals(zone) || "outer_ring".equals(zone)) && (r < 0.60 || r > 1.10)) continue;
                else if (!"uniform".equals(zone) && !"surface".equals(zone) && r > 1.15) continue;
            }

            if (cfg.max_count > 0 && island != null) {
                for (int i = 0; i < cfg.max_count; i++) {
                    long seed = (((long) island.cx * 3128911L) ^ ((long) island.cz * 9871147L) ^ cfg.name.hashCode() ^ ((long) i * 1442968193L)) & 0xFFFFFFFFL;
                    Random rand = new Random(seed);
                    if (rand.nextInt(100) >= cfg.weight) continue;
                    int[] targetPos = computeZonePosition(island, cfg, rand);
                    int targetWorldX = targetPos[0];
                    int targetWorldZ = targetPos[1];
                    if (targetWorldX >= minX && targetWorldX < minX + 16 && targetWorldZ >= minZ && targetWorldZ < minZ + 16) {
                        int localX = targetWorldX - minX;
                        int localZ = targetWorldZ - minZ;
                        int groundY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
                        boolean isSurfacePlacement = !"underground".equalsIgnoreCase(cfg.placement);
                        if (isSurfacePlacement && groundY <= seaLevel) {
                            continue; // In the ocean/water (sea level is 192). Skip!
                        }
                        int placeY = "underground".equalsIgnoreCase(cfg.placement) ? (seaLevel - 52 + rand.nextInt(50)) : (groundY + 1);
                        placeStructure(level, chunk, structureManager, cfg, new BlockPos(targetWorldX, placeY, targetWorldZ), random, minX, minZ);
                    }
                }
                continue;
            }

            double spawnChance = Math.min(1.0, cfg.weight / 100.0);
            if (random.nextDouble() >= spawnChance) continue;
            int localX = random.nextInt(16);
            int localZ = random.nextInt(16);
            int worldX = minX + localX;
            int worldZ = minZ + localZ;
            int groundY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
            boolean isSurfacePlacement = !"underground".equalsIgnoreCase(cfg.placement);
            if (isSurfacePlacement && groundY <= seaLevel) {
                continue; // In the ocean/water (sea level is 192). Skip!
            }
            int placeY = "underground".equalsIgnoreCase(cfg.placement) ? (seaLevel - 52 + random.nextInt(Math.max(1, groundY - seaLevel + 32))) : (groundY + 1);
            placeStructure(level, chunk, structureManager, cfg, new BlockPos(worldX, placeY, worldZ), random, minX, minZ);
        }
        // =========================================================
        // VILLAGE GENERATOR — placeVillage hook (TASK-27)
        // Each chunk evaluates the same seeded plan and places only its own pieces.
        // =========================================================
        if (island != null) {
            String biomePath = biomeId.getPath();
            VillageConfig vc = VILLAGE_CONFIGS.get(biomePath);
            if (vc == null) vc = VILLAGE_CONFIGS.get(biomeId.toString());
            if (vc != null) {
                double reach = Math.max(30.0, island.islandRadius * 0.45) + island.islandRadius * 0.10 + 16;
                if (Math.abs(cPos.getMiddleBlockX() - island.centerX) <= reach
                        && Math.abs(cPos.getMiddleBlockZ() - island.centerZ) <= reach) {
                    placeVillage(level, chunk, structureManager, island, vc, random);
                }
            }
        }
    }

    // ====================================================================
    // VILLAGE PLACEMENT ENGINE — TASK-26
    // Procedurally generates a village on the island surface using seeded RNG.
    // RULES: never call level.getRandom(), never call getChunk() on worldgen
    //        threads, never call addFreshEntity() without server.execute().
    // ====================================================================
    private static void placeVillage(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager,
                                     PlacementIsland island, VillageConfig vc, RandomSource baseRandom) {
        // --- Seeded RNG: mulberry32-equivalent using XoroshiroRandomSource ---
        long villageSeed = (island.cx * 0x6C62272E07BB0142L) ^ (island.cz * 0x517CC1B727220A95L) ^ vc.seed;
        RandomSource rng = new XoroshiroRandomSource(villageSeed, villageSeed ^ 0xdeadbeefcafeL);

        // --- Spawn chance roll ---
        int spawnRoll = (int)(Math.abs(rng.nextLong()) % 100);
        if (spawnRoll >= vc.spawnChance) return;

        // --- Village center position: near island center, on surface ---
        int centerX = island.centerX + (int)((rng.nextFloat() - 0.5f) * island.islandRadius * 0.2);
        int centerZ = island.centerZ + (int)((rng.nextFloat() - 0.5f) * island.islandRadius * 0.2);
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();

        // --- Place center structure ---
        if (vc.centerPiece != null && !vc.centerPiece.isBlank()) {
            BiomeStructureConfig centerCfg = new BiomeStructureConfig();
            centerCfg.name = vc.centerPiece;
            centerCfg.placement = "island_surface";
            centerCfg.zone = "center";
            centerCfg.weight = 100;
            centerCfg.max_count = 1;
            centerCfg.boss = "";
            centerCfg.mobs = "";
            centerCfg.villagePiece = true;
            // Only place if center is within this chunk
            if (centerX >= minX && centerX < minX + 16 && centerZ >= minZ && centerZ < minZ + 16) {
                int localCx = centerX - minX;
                int localCz = centerZ - minZ;
                int groundY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localCx, localCz);
                if (groundY >= level.getSeaLevel() + 4) {
                    placeStructure(level, chunk, structureManager, centerCfg,
                            new BlockPos(centerX, groundY + 1, centerZ), baseRandom, minX, minZ);
                    LOGGER.info("[PiratesWG] Village center '{}' placed at {},{},{}", vc.centerPiece, centerX, groundY + 1, centerZ);
                }
            }
        }

        // --- Determine building count for this island ---
        if (vc.buildingIds == null || vc.buildingIds.isEmpty()) return;
        int range = Math.max(1, vc.maxBuildings - vc.minBuildings);
        int buildingCount = vc.minBuildings + (int)(Math.abs(rng.nextLong()) % range);

        // --- Total weight for weighted random selection ---
        int totalWeight = 0;
        for (int w : vc.buildingWeights) totalWeight += w;
        if (totalWeight <= 0) totalWeight = 1;

        // --- Per-building per-island usage counts for maxCount ---
        int[] usageCounts = new int[vc.buildingIds.size()];

        // --- Radius for building scatter around the center ---
        double villageRadius = Math.max(30.0, island.islandRadius * 0.45);

        int placed = 0;
        int attempts = 0;
        int maxAttempts = buildingCount * 8;

        while (placed < buildingCount && attempts < maxAttempts) {
            attempts++;

            // Weighted selection of a building type
            int r = (int)(Math.abs(rng.nextLong()) % totalWeight);
            int selIdx = 0;
            for (int i = 0; i < vc.buildingWeights.length; i++) {
                r -= vc.buildingWeights[i];
                if (r <= 0) { selIdx = i; break; }
            }
            String buildingId = vc.buildingIds.get(selIdx);
            int maxCount = vc.buildingMaxCounts[selIdx];
            if (maxCount > 0 && usageCounts[selIdx] >= maxCount) continue;

            // Place building radially around village center
            double angle = (rng.nextFloat() * 2.0 * Math.PI);
            double dist = villageRadius * (0.35 + rng.nextFloat() * 0.65);
            int bx = centerX + (int)(Math.cos(angle) * dist);
            int bz = centerZ + (int)(Math.sin(angle) * dist);

            // Zone constraint
            if (!"uniform".equalsIgnoreCase(vc.zone)) {
                double distFromIslandCenter = Math.hypot(bx - island.centerX, bz - island.centerZ);
                double ratio = distFromIslandCenter / island.islandRadius;
                if ("center".equalsIgnoreCase(vc.zone) && ratio > 0.60) continue;
                if ("borders".equalsIgnoreCase(vc.zone) && (ratio < 0.55 || ratio > 1.05)) continue;
                if ("peaks".equalsIgnoreCase(vc.zone) && ratio > 0.25) continue;
            }

            // The same candidates and limits apply no matter which chunk is generated first.
            usageCounts[selIdx]++;
            placed++;
            if (bx < minX || bx >= minX + 16 || bz < minZ || bz >= minZ + 16) continue;

            int lx = bx - minX;
            int lz = bz - minZ;
            int groundY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz);
            if (groundY < level.getSeaLevel() + 4) continue;

            BiomeStructureConfig buildingCfg = new BiomeStructureConfig();
            buildingCfg.name = buildingId;
            buildingCfg.placement = "island_surface";
            buildingCfg.zone = vc.zone;
            buildingCfg.weight = vc.buildingWeights[selIdx];
            buildingCfg.max_count = maxCount;
            buildingCfg.boss = "";
            buildingCfg.mobs = "";
            buildingCfg.villagePiece = true;

            placeStructure(level, chunk, structureManager, buildingCfg,
                    new BlockPos(bx, groundY + 1, bz), baseRandom, minX, minZ);

            // --- Road from building toward village center (if pathBlock set) ---
            if (vc.pathBlock != null && !vc.pathBlock.isBlank()) {
                try {
                    ResourceLocation pathRl = ResourceLocation.tryParse(vc.pathBlock);
                    if (pathRl != null) {
                        BlockState pathState = BuiltInRegistries.BLOCK.getOptional(pathRl)
                                .map(net.minecraft.world.level.block.Block::defaultBlockState)
                                .orElse(Blocks.DIRT_PATH.defaultBlockState());

                        // Simple Bresenham line from building to center
                        int dx = centerX - bx;
                        int dz = centerZ - bz;
                        int steps = Math.max(Math.abs(dx), Math.abs(dz));
                        if (steps > 0) {
                            for (int step = 0; step < steps; step++) {
                                int rx = bx + (int)((dx * step) / (double)steps);
                                int rz = bz + (int)((dz * step) / (double)steps);
                                // Only place road blocks within this chunk
                                if (rx < minX || rx >= minX + 16 || rz < minZ || rz >= minZ + 16) break;
                                int rlx = rx - minX;
                                int rlz = rz - minZ;
                                int roadY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, rlx, rlz);
                                if (roadY >= level.getSeaLevel() + 4 && safeVillageFootprint(level, chunk,
                                        new net.minecraft.world.level.levelgen.structure.BoundingBox(rx, roadY, rz, rx, roadY, rz))) {
                                    RandomSource roadRandom = RandomSource.create(villageSeed ^ BlockPos.asLong(rx, roadY, rz));
                                    for (int pw = 0; pw < Math.max(1, vc.pathWidth); pw++) {
                                        // Offset perpendicular to road direction for width
                                        int px = rx + (int)((roadRandom.nextFloat() - 0.5f) * pw * 2);
                                        int pz = rz + (int)((roadRandom.nextFloat() - 0.5f) * pw * 2);
                                        if (px >= minX && px < minX + 16 && pz >= minZ && pz < minZ + 16) {
                                            BlockPos roadPos = new BlockPos(px, roadY, pz);
                                            level.setBlock(roadPos, pathState, Block.UPDATE_CLIENTS);
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable t) {
                    LOGGER.warn("[PiratesWG] Village road placement failed: {}", t.getMessage());
                }
            }

            LOGGER.debug("[PiratesWG] Village building '{}' placed at {},{},{}", buildingId, bx, groundY + 1, bz);
        }
    }

    private static int[] computeZonePosition(PlacementIsland island, BiomeStructureConfig cfg, Random rand) {
        String zoneType = (cfg.zone != null && !cfg.zone.isBlank()) ? cfg.zone : cfg.placement;
        double angle = rand.nextDouble() * Math.PI * 2;
        double distFactor;
        if ("center".equalsIgnoreCase(zoneType)) {
            distFactor = rand.nextDouble() * 0.25; // Close to center (0–25% of radius)
        } else if ("borders".equalsIgnoreCase(zoneType) || "beach".equalsIgnoreCase(zoneType) || "outer_ring".equalsIgnoreCase(zoneType)) {
            distFactor = 0.65 + (rand.nextDouble() * 0.30); // Close to coast (65–95% of radius)
        } else if ("peaks".equalsIgnoreCase(zoneType)) {
            distFactor = rand.nextDouble() * 0.15; // Peak core (0–15% of radius)
        } else {
            distFactor = rand.nextDouble() * 0.75; // Uniform across island
        }
        int targetWorldX = island.centerX + (int)(Math.cos(angle) * island.islandRadius * distFactor);
        int targetWorldZ = island.centerZ + (int)(Math.sin(angle) * island.islandRadius * distFactor);
        return new int[]{targetWorldX, targetWorldZ};
    }

    // ====================================================================
    // NON-BLOCKING CHUNK ACCESSOR — Never use level.getChunk() on worldgen threads
    // ====================================================================
    private static ChunkAccess getChunkIfLoaded(WorldGenLevel level, int cx, int cz) {
        try {
            if (level.getLevel() instanceof ServerLevel sl) {
                if (sl.getChunkSource() instanceof ServerChunkCache scc) {
                    return scc.getChunkNow(cx, cz);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    // ====================================================================
    // STRUCTURE PLACEMENT — with precise foundation fill and loot processing
    // ====================================================================
    private static void placeStructure(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager, BiomeStructureConfig cfg, BlockPos placePos, RandomSource random, int chunkMinX, int chunkMinZ) {
        String name = cfg.name;
        StructureTemplate template = getOrLoadTemplate(level, name);
        if (template == null) {
            LOGGER.warn("[PiratesWG] StructureTemplate '{}' could not be found or loaded — checking if it's a Jigsaw structure for surface assembly.", name);
            return;
        }

        Rotation rot = Rotation.getRandom(random);
        Mirror mirror = random.nextBoolean() ? Mirror.NONE : Mirror.FRONT_BACK;
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rot)
                .setMirror(mirror)
                .setIgnoreEntities(false);
        var bb = template.getBoundingBox(settings, placePos);
        if ((cfg.villagePiece || NaturalChunkGenerator.isVillage(name)) && !safeVillageFootprint(level, chunk, bb)) return;

        // Place structure in the world
        template.placeInWorld(level, placePos, placePos, settings, random, Block.UPDATE_CLIENTS);

        // ================================================================
        // DATA MARKER & LOOT PROCESSING
        // ================================================================
        for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(placePos, settings, Blocks.STRUCTURE_BLOCK)) {
            if (info.nbt() != null) {
                String metadata = info.nbt().getString("metadata");
                if ((metadata == null || metadata.isBlank()) && info.nbt().contains("metaData")) {
                    metadata = info.nbt().getString("metaData");
                }
                if ((metadata == null || metadata.isBlank()) && info.nbt().contains("name")) {
                    metadata = info.nbt().getString("name");
                }
                
                String m = metadata != null ? metadata.toLowerCase(Locale.ROOT).trim() : "";
                boolean handled = false;

                // 1. CHEST / LOOT DATA MARKER
                if (!m.isEmpty() && (m.contains("chest") || m.contains("loot") || m.contains("treasure") || m.contains("barrel") || m.contains("chests/"))) {
                    BlockPos belowPos = info.pos().below();
                    BlockEntity belowEntity = level.getBlockEntity(belowPos);
                    String lootTableId = getLootTableFromMetadata(metadata, cfg);
                    ResourceLocation lootRl = ResourceLocation.tryParse(lootTableId);
                    ResourceKey<LootTable> lootKey = 
                        lootRl != null ? ResourceKey.create(Registries.LOOT_TABLE, lootRl) : null;

                    if (belowEntity instanceof RandomizableContainerBlockEntity rcBelow) {
                        populateLootContainer(level, belowPos, rcBelow, lootKey);
                    } else {
                        level.setBlock(info.pos(), Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
                        BlockEntity chestBe = level.getBlockEntity(info.pos());
                        if (chestBe instanceof RandomizableContainerBlockEntity rc) {
                            populateLootContainer(level, info.pos(), rc, lootKey);
                        }
                    }
                    handled = true;
                }

                // 2. ENTITY SPAWNER (Boss or mob)
                if (!handled && !m.isEmpty()) {
                    Optional<net.minecraft.world.entity.EntityType<?>> entityTypeOpt = Optional.empty();

                    // Try exact ResourceLocation
                    ResourceLocation entityLoc = ResourceLocation.tryParse(metadata);
                    if (entityLoc != null) {
                        entityTypeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(entityLoc);
                    }

                    // Try mod namespaces if not found
                    if (entityTypeOpt.isEmpty()) {
                        for (String ns : List.of("alexscaves", "minecraft", "cataclysm")) {
                            ResourceLocation nsLoc = ResourceLocation.tryParse(ns + ":" + m);
                            if (nsLoc != null) {
                                entityTypeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(nsLoc);
                                if (entityTypeOpt.isPresent()) break;
                            }
                        }
                    }

                    // Fuzzy match on path
                    if (entityTypeOpt.isEmpty()) {
                        for (var entry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
                            String path = entry.getKey().location().getPath();
                            if (path.equalsIgnoreCase(m) || m.contains(path)) {
                                entityTypeOpt = Optional.of(entry.getValue());
                                break;
                            }
                        }
                    }

                    if (entityTypeOpt.isPresent()) {
                        if (level.getServer() == null) continue;
                        final var finalEntityType = entityTypeOpt.get();
                        final BlockPos finalSpawnPos = info.pos();
                        final WorldGenLevel finalLevel = level;
                        // CRITICAL: defer entity spawning to the server thread.
                        // Calling addFreshEntity on a worldgen worker thread can deadlock the integrated server.
                        level.getServer().execute(() -> {
                            net.minecraft.world.entity.Entity entity = finalEntityType.create(finalLevel.getLevel());
                            if (entity != null) {
                                entity.setPos(finalSpawnPos.getX() + 0.5, finalSpawnPos.getY(), finalSpawnPos.getZ() + 0.5);
                                if (entity instanceof net.minecraft.world.entity.Mob mob) {
                                    DifficultyInstance diff = new DifficultyInstance(finalLevel.getLevel().getDifficulty(), 0L, 0L, 0.0F);
                                    mob.finalizeSpawn(finalLevel, diff, net.minecraft.world.entity.MobSpawnType.STRUCTURE, null);
                                    mob.setPersistenceRequired();
                                }
                                finalLevel.getLevel().addFreshEntity(entity);
                                LOGGER.info("[PiratesWG] Spawned structure entity {} at {} (deferred)", finalEntityType, finalSpawnPos);
                            }
                        });
                        handled = true;
                    }
                }

                // If not converted into a chest, remove the structure block marker
                if (!level.getBlockState(info.pos()).is(Blocks.CHEST)) {
                    level.setBlock(info.pos(), Blocks.AIR.defaultBlockState(), 3);
                }
            } else {
                level.setBlock(info.pos(), Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Clear JIGSAW blocks to prevent visual artifacts
        for (StructureTemplate.StructureBlockInfo info : template.filterBlocks(placePos, settings, Blocks.JIGSAW)) {
            level.setBlock(info.pos(), Blocks.AIR.defaultBlockState(), 3);
        }

        // Get the structure's exact bounding box after rotation
        int bbMinX = bb.minX();
        int bbMinY = bb.minY();
        int bbMinZ = bb.minZ();
        int bbMaxX = bb.maxX();
        int bbMaxY = bb.maxY();
        int bbMaxZ = bb.maxZ();

        // Audit all container blocks (chests, barrels, trapped chests) placed by the template so NO CONTAINER IS EMPTY!
        for (StructureTemplate.StructureBlockInfo chestInfo : template.filterBlocks(placePos, settings, Blocks.CHEST)) {
            BlockEntity be = level.getBlockEntity(chestInfo.pos());
            if (be instanceof RandomizableContainerBlockEntity rc && rc.isEmpty() && rc.getLootTable() == null) {
                String lootId = getLootTableFromMetadata("", cfg);
                ResourceLocation rl = ResourceLocation.tryParse(lootId);
                if (rl != null) {
                    populateLootContainer(level, chestInfo.pos(), rc, ResourceKey.create(Registries.LOOT_TABLE, rl));
                }
            }
        }
        for (StructureTemplate.StructureBlockInfo chestInfo : template.filterBlocks(placePos, settings, Blocks.TRAPPED_CHEST)) {
            BlockEntity be = level.getBlockEntity(chestInfo.pos());
            if (be instanceof RandomizableContainerBlockEntity rc && rc.isEmpty() && rc.getLootTable() == null) {
                String lootId = getLootTableFromMetadata("", cfg);
                ResourceLocation rl = ResourceLocation.tryParse(lootId);
                if (rl != null) {
                    populateLootContainer(level, chestInfo.pos(), rc, ResourceKey.create(Registries.LOOT_TABLE, rl));
                }
            }
        }
        for (StructureTemplate.StructureBlockInfo barrelInfo : template.filterBlocks(placePos, settings, Blocks.BARREL)) {
            BlockEntity be = level.getBlockEntity(barrelInfo.pos());
            if (be instanceof RandomizableContainerBlockEntity rc && rc.isEmpty() && rc.getLootTable() == null) {
                String lootId = getLootTableFromMetadata("", cfg);
                ResourceLocation rl = ResourceLocation.tryParse(lootId);
                if (rl != null) {
                    populateLootContainer(level, barrelInfo.pos(), rc, ResourceKey.create(Registries.LOOT_TABLE, rl));
                }
            }
        }

        // Register with DungeonManager for custom boss/mob logic & full 3D bounding box detection
        DungeonManager.registerDungeon(level.getLevel(), name, cfg.boss, cfg.mobs, bb);

        // Multi-chunk structure registration across all chunks overlapped by the bounding box
        try {
            var structureEntry = findRegisteredStructure(level.registryAccess().registryOrThrow(Registries.STRUCTURE), name);
            if (structureEntry != null) {
                var structure = structureEntry.getValue();
                DummyPiece dummyPiece = new DummyPiece(bb);
                net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer container = new net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer(java.util.List.of(dummyPiece));
                net.minecraft.world.level.levelgen.structure.StructureStart dummyStart = new net.minecraft.world.level.levelgen.structure.StructureStart(structure, chunk.getPos(), 0, container);
                
                chunk.setStartForStructure(structure, dummyStart);
                long startChunkPosLong = chunk.getPos().toLong();
                // Register reference for the origin chunk so advancement detection works
                chunk.addReferenceForStructure(structure, startChunkPosLong);
                try {
                    structureManager.setStartForStructure(net.minecraft.core.SectionPos.bottomOf(chunk), structure, dummyStart, chunk);
                } catch (Throwable ignored) {}

                int minChunkX = bbMinX >> 4;
                int maxChunkX = bbMaxX >> 4;
                int minChunkZ = bbMinZ >> 4;
                int maxChunkZ = bbMaxZ >> 4;

                for (int cx = minChunkX; cx <= maxChunkX; cx++) {
                    for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                        long chunkId = ChunkPos.asLong(cx, cz);
                        addToWhitelist(chunkId);

                        // Ensure a reference exists in the structure manager for every chunk the structure touches.
                        if (structureManager != null) {
                            try {
                                structureManager.addReferenceForStructure(
                                        net.minecraft.core.SectionPos.of(cx, 0, cz),
                                        structure,
                                        startChunkPosLong,
                                        chunk
                                );
                            } catch (Throwable ignored) {}
                        }

                        if (cx == chunk.getPos().x && cz == chunk.getPos().z) {
                            continue; // origin chunk already handled
                        }

                        try {
                            // CRITICAL: use non-blocking getChunkIfLoaded to avoid deadlock.
                            // level.getChunk() blocks waiting for chunk gen which may itself be blocked.
                            ChunkAccess c = getChunkIfLoaded(level, cx, cz);
                            if (c != null) {
                                c.addReferenceForStructure(structure, startChunkPosLong);
                                if (structureManager != null) {
                                    try {
                                        structureManager.setStartForStructure(
                                                net.minecraft.core.SectionPos.of(cx, 0, cz),
                                                structure,
                                                dummyStart,
                                                c
                                        );
                                    } catch (Throwable ignored) {}
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Failed to inject StructureStart for {}", name, e);
        }

        // Also ensure origin chunk is in whitelist
        addToWhitelist(ChunkPos.asLong(chunkMinX >> 4, chunkMinZ >> 4));

        // Guaranteed Boss & Mob Spawning for Licowitch Tower
        if (name.contains("licowitch_tower")) {
            boolean hasLicowitchNearby = false;
            if (level.getLevel() != null) {
                AABB searchBox = new AABB(bbMinX, bbMinY, bbMinZ, bbMaxX, bbMaxY + 20, bbMaxZ).inflate(16);
                for (Entity e : level.getLevel().getEntities((Entity) null, searchBox, e -> e.getType().toString().contains("licowitch"))) {
                    hasLicowitchNearby = true;
                    break;
                }
                if (!hasLicowitchNearby) {
                    var licowitchType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("alexscaves:licowitch"));
                    if (licowitchType.isPresent() && level.getServer() != null) {
                        final var licoType = licowitchType.get();
                        final int spawnX = (bbMinX + bbMaxX) / 2;
                        final int spawnZ = (bbMinZ + bbMaxZ) / 2;
                        final int spawnY = Math.max(placePos.getY() + 10, bbMinY + 10);
                        final WorldGenLevel finalLevel = level;
                        // CRITICAL: defer entity spawning to server thread to prevent deadlock
                        level.getServer().execute(() -> {
                            Entity licowitch = licoType.create(finalLevel.getLevel());
                            if (licowitch != null) {
                                licowitch.setPos(spawnX + 0.5, spawnY, spawnZ + 0.5);
                                if (licowitch instanceof Mob mob) {
                                    DifficultyInstance diff = new DifficultyInstance(finalLevel.getLevel().getDifficulty(), 0L, 0L, 0.0F);
                                    mob.finalizeSpawn(finalLevel, diff, MobSpawnType.STRUCTURE, null);
                                    mob.setPersistenceRequired();
                                }
                                finalLevel.getLevel().addFreshEntity(licowitch);
                                LOGGER.info("[PiratesWG] Spawned guaranteed Licowitch boss at {} (deferred)", licowitch.blockPosition());
                            }
                        });
                    }
                }
            }

            // Spawn tower minion guardians (caniac & gumbeeper) — deferred to server thread
            if (level.getServer() != null) {
                final WorldGenLevel finalLevelMinions = level;
                final int fBbMinX = bbMinX, fBbMinZ = bbMinZ, fBbMaxX = bbMaxX, fBbMaxZ = bbMaxZ;
                final int fPlaceY = placePos.getY();
                final long fSeed = placePos.asLong();
                level.getServer().execute(() -> {
                    java.util.Random minionRand = new java.util.Random(fSeed);
                    for (String minionId : List.of("alexscaves:caniac", "alexscaves:gumbeeper")) {
                        var minionType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(minionId));
                        if (minionType.isPresent()) {
                            for (int mm = 0; mm < 2; mm++) {
                                Entity minion = minionType.get().create(finalLevelMinions.getLevel());
                                if (minion != null) {
                                    int mx = fBbMinX + 2 + minionRand.nextInt(Math.max(1, fBbMaxX - fBbMinX - 4));
                                    int mz = fBbMinZ + 2 + minionRand.nextInt(Math.max(1, fBbMaxZ - fBbMinZ - 4));
                                    int my = fPlaceY + 2 + minionRand.nextInt(8);
                                    minion.setPos(mx + 0.5, my, mz + 0.5);
                                    if (minion instanceof Mob mob) {
                                        DifficultyInstance diff = new DifficultyInstance(finalLevelMinions.getLevel().getDifficulty(), 0L, 0L, 0.0F);
                                        mob.finalizeSpawn(finalLevelMinions, diff, MobSpawnType.STRUCTURE, null);
                                        mob.setPersistenceRequired();
                                    }
                                    finalLevelMinions.getLevel().addFreshEntity(minion);
                                    LOGGER.info("[PiratesWG] Spawned structure minion {} at {} (deferred)", minionId, minion.blockPosition());
                                }
                            }
                        }
                    }
                });
            }
        }

        // ================================================================
        // FOUNDATION FILL — ONLY fill directly beneath actual physical blocks
        // at the structure's bottom (min Y) if they are floating in the air.
        // Never extend arches, air gaps, leaves or overhangs downward!
        // ================================================================
        try {
            int baseY = bbMinY; // The Y coordinate where the structure base sits

            for (int wx = bbMinX; wx <= bbMaxX; wx++) {
                for (int wz = bbMinZ; wz <= bbMaxZ; wz++) {
                    BlockPos bottomPos = new BlockPos(wx, baseY, wz);
                    BlockState bottomBlock = level.getBlockState(bottomPos);

                    // ONLY proceed if the structure actually has a physical solid block at baseY
                    if (bottomBlock.isAir() || bottomBlock.is(Blocks.WATER) || bottomBlock.is(Blocks.LAVA)
                            || bottomBlock.is(Blocks.STRUCTURE_BLOCK) || bottomBlock.is(Blocks.JIGSAW)) {
                        continue; // Do NOT fill columns that are open air / empty in the structure
                    }

                    // Check if block directly underneath is floating in air or water
                    BlockPos belowPos = bottomPos.below();
                    BlockState belowState = level.getBlockState(belowPos);
                    if (belowState.isAir() || belowState.is(Blocks.WATER)) {
                        // Fill downward until hitting solid ground (max 16 blocks down)
                        int maxDepth = 16;
                        for (int dy = 1; dy <= maxDepth; dy++) {
                            BlockPos fillPos = new BlockPos(wx, baseY - dy, wz);
                            BlockState cur = level.getBlockState(fillPos);
                            if (cur.isAir() || cur.is(Blocks.WATER)) {
                                level.setBlock(fillPos, bottomBlock, Block.UPDATE_CLIENTS);
                            } else {
                                break; // Hit solid ground
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("[PiratesWG] Foundation fill error for structure {}: {}", name, e.getMessage());
        }
    }

    private static boolean safeVillageFootprint(WorldGenLevel level, ChunkAccess chunk,
                                                net.minecraft.world.level.levelgen.structure.BoundingBox footprint) {
        var chunks = level.getLevel().getChunkSource();
        if (chunks.getGenerator() instanceof NaturalChunkGenerator natural) {
            return natural.safeVillageFootprint(chunk, chunks.randomState(), footprint);
        }
        int x = footprint.getCenter().getX();
        int z = footprint.getCenter().getZ();
        var island = IslandMath.getCachedIslandData(Math.floorDiv(x, IslandMath.CELL_SIZE), Math.floorDiv(z, IslandMath.CELL_SIZE));
        return island.isValid && Math.hypot(x - island.centerX, z - island.centerZ) < island.islandDiameter / 2.0 - 32
                && chunks.getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, chunk, chunks.randomState())
                        >= level.getSeaLevel() + 4;
    }

    private static String getLootTableFromMetadata(String metadata, BiomeStructureConfig cfg) {
        String m = metadata != null ? metadata.toLowerCase().trim() : "";
        String structName = (cfg != null && cfg.name != null) ? cfg.name.toLowerCase() : "";
        
        if (m.contains(":") && m.contains("chests/")) return m;
        if (m.startsWith("chests/")) return "minecraft:" + m;

        if (m.contains("candy") || m.contains("sweet") || structName.contains("candy") || structName.contains("licowitch") || structName.contains("gingerbread") || structName.contains("donut")) {
            return "alexscaves:chests/candy_cavity";
        }
        if (m.contains("pirate") || m.contains("ship") || structName.contains("ship") || structName.contains("pirate")) {
            return "minecraft:chests/shipwreck_treasure";
        }
        if (m.contains("temple") || m.contains("jungle") || structName.contains("temple")) {
            return "minecraft:chests/jungle_temple";
        }
        if (m.contains("desert") || m.contains("pyramid") || structName.contains("desert")) {
            return "minecraft:chests/desert_pyramid";
        }
        if (m.contains("village") || m.contains("house") || structName.contains("village") || structName.contains("town")) {
            return "minecraft:chests/village/village_weaponsmith";
        }
        if (m.contains("nether") || m.contains("fortress") || structName.contains("nether")) {
            return "minecraft:chests/nether_bridge";
        }
        if (m.contains("end") || m.contains("city") || structName.contains("end")) {
            return "minecraft:chests/end_city_treasure";
        }
        if (m.contains("buried") || m.contains("treasure") || structName.contains("treasure")) {
            return "minecraft:chests/buried_treasure";
        }
        if (m.contains("mineshaft") || m.contains("mine") || structName.contains("mineshaft")) {
            return "minecraft:chests/abandoned_mineshaft";
        }
        return "minecraft:chests/simple_dungeon";
    }

    private static StructureTemplate getOrLoadTemplate(WorldGenLevel level, String name) {
        return TEMPLATE_CACHE.computeIfAbsent(name, n -> {
            // 1. Try local schematic / NBT files on disk
            File f = findStructureFile(n);
            if (f != null && f.exists()) {
                try {
                    CompoundTag tag = NbtIo.readCompressed(f.toPath(), NbtAccounter.unlimitedHeap());
                    StructureTemplate template = new StructureTemplate();
                    template.load(BuiltInRegistries.BLOCK.asLookup(), tag);
                    return template;
                } catch (Exception e) {
                    LOGGER.error("[PiratesWG] Failed to load StructureTemplate from file {}", n, e);
                }
            }

            String bundledName = n.endsWith(".nbt") ? n : n + ".nbt";
            ResourceLocation bundledId = ResourceLocation.tryParse(n.contains(":") ? bundledName : tpirateswg.MODID + ":" + bundledName);
            if (bundledId != null) {
                for (String folder : List.of("structures/", "structures/trees/")) {
                    String asset = "/data/" + bundledId.getNamespace() + "/" + folder + bundledId.getPath();
                    try (var in = CustomBiomeStructureSpawner.class.getResourceAsStream(asset)) {
                        if (in == null) continue;
                        StructureTemplate template = new StructureTemplate();
                        template.load(BuiltInRegistries.BLOCK.asLookup(), NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()));
                        return template;
                    } catch (IOException e) {
                        LOGGER.warn("[PiratesWG] Could not read bundled structure {}", bundledId, e);
                    }
                }
            }

            // 2. Try Minecraft / Modded StructureManager (Alex's Caves, Dungeons Arise, Vanilla, etc.)
            try {
                if (level != null && level.getServer() != null) {
                    String clean = n.endsWith(".nbt") ? n.substring(0, n.length() - 4) : n;
                    ResourceLocation rl = ResourceLocation.tryParse(clean);
                    if (rl != null) {
                        var opt = level.getServer().getStructureManager().get(rl);
                        if (opt.isPresent()) return opt.get();
                    }
                    // Try with original string if different
                    ResourceLocation origRl = ResourceLocation.tryParse(n);
                    if (origRl != null && !origRl.equals(rl)) {
                        var opt2 = level.getServer().getStructureManager().get(origRl);
                        if (opt2.isPresent()) return opt2.get();
                    }
                    
                    // Known exact Alex's Caves template resource paths (these are how their templates are registered)
                    if (rl != null && rl.getNamespace().equals("alexscaves")) {
                        Map<String, List<String>> knownPaths = new java.util.LinkedHashMap<>();
                        knownPaths.put("gingerbread_town", List.of(
                            "alexscaves:candy_cavity/gingerbread_town/town_center",
                            "alexscaves:candy_cavity/gingerbread_town/gingerbread_town",
                            "alexscaves:candy_cavity/gingerbread_town/start",
                            "alexscaves:candy_cavity/gingerbread_town/gingerbread_house_1",
                            "alexscaves:candy_cavity/gingerbread_town/gingerbread_house_2",
                            "alexscaves:candy_cavity/gingerbread_town/gingerbread_house_3"
                        ));
                        knownPaths.put("donut_arch", List.of(
                            "alexscaves:candy_cavity/donut_arch/donut_arch",
                            "alexscaves:candy_cavity/donut_arch/donut_arch_1",
                            "alexscaves:candy_cavity/donut_arch/donut_arch_2",
                            "alexscaves:candy_cavity/donut_arch/start",
                            "alexscaves:candy_cavity/donut_arch/donut_arch_3"
                        ));
                        String path = rl.getPath();
                        for (var kv : knownPaths.entrySet()) {
                            if (path.equals(kv.getKey()) || path.endsWith("/" + kv.getKey())) {
                                for (String candidatePath : kv.getValue()) {
                                    ResourceLocation candRl = ResourceLocation.tryParse(candidatePath);
                                    if (candRl != null) {
                                        var optKnown = level.getServer().getStructureManager().get(candRl);
                                        if (optKnown.isPresent()) return optKnown.get();
                                    }
                                }
                            }
                        }
                    }

                    // Known tpirateswg structure paths — map structure IDs to their actual NBT resource locations.
                    // Required because the structure ID (e.g. tpirateswg:gingerbread_town) differs from the
                    // NBT path (tpirateswg:gingerbread_town/gingerbread_town_center).
                    if (rl != null && rl.getNamespace().equals("tpirateswg")) {
                        Map<String, List<String>> tpKnownPaths = new java.util.LinkedHashMap<>();
                        tpKnownPaths.put("gingerbread_town", List.of(
                            "tpirateswg:gingerbread_town/gingerbread_town_center",
                            "tpirateswg:gingerbread_town/town_center"
                        ));
                        String path = rl.getPath();
                        for (var kv : tpKnownPaths.entrySet()) {
                            if (path.equals(kv.getKey()) || path.endsWith("/" + kv.getKey())) {
                                for (String candidatePath : kv.getValue()) {
                                    ResourceLocation candRl = ResourceLocation.tryParse(candidatePath);
                                    if (candRl != null) {
                                        var optKnown = level.getServer().getStructureManager().get(candRl);
                                        if (optKnown.isPresent()) return optKnown.get();
                                    }
                                }
                            }
                        }
                    }

                    // Fallback: If it's an alexscaves structure, they often use biome subfolders (e.g. candy_cavity/donut_arch)
                    if (rl != null && rl.getNamespace().equals("alexscaves")) {
                        String[] subfolders = {"candy_cavity/", "abyssal_chasm/", "forlorn_hollows/", "magnetic_caves/", "primordial_caves/", "toxic_caves/"};
                        for (String sub : subfolders) {
                            ResourceLocation subRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath());
                            if (subRl != null) {
                                var optSub = level.getServer().getStructureManager().get(subRl);
                                if (optSub.isPresent()) return optSub.get();
                            }
                            for (String variant : List.of("_1", "_2", "_3", "/start", "/start_pool", "/root", "/center", "/town_center", "/donut_arch_1", "/donut_arch_2", "/donut_arch_3")) {
                                ResourceLocation varRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath() + variant);
                                if (varRl != null) {
                                    var optVar = level.getServer().getStructureManager().get(varRl);
                                    if (optVar.isPresent()) return optVar.get();
                                }
                            }
                        }

                        // Also try direct variants without subfolders (e.g. alexscaves:donut_arch_1)
                        for (String variant : List.of("_1", "_2", "_3", "/start", "/start_pool", "/root", "/center")) {
                            ResourceLocation directVarRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + rl.getPath() + variant);
                            if (directVarRl != null) {
                                var optDirect = level.getServer().getStructureManager().get(directVarRl);
                                if (optDirect.isPresent()) return optDirect.get();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.error("[PiratesWG] Exception loading structure {} via StructureManager: {}", n, e.getMessage());
            }

            LOGGER.warn("[PiratesWG] Structure '{}' could not be loaded.", n);
            return null;
        });
    }

    private static File findStructureFile(String name) {
        if (!name.endsWith(".nbt")) name = name + ".nbt";

        // Avoid invalid characters on Windows if name is a ResourceLocation with colon
        if (name.contains(":")) {
            String[] parts = name.split(":", 2);
            String ns = parts[0];
            String path = parts[1];
            List<File> modCandidates = List.of(
                    new File("src/main/resources/data/" + ns + "/structures/" + path),
                    new File("src/main/resources/data/" + ns + "/structure/" + path),
                    new File("datapacks/tpirateswg_custom/data/" + ns + "/structures/" + path)
            );
            for (File c : modCandidates) {
                if (c.exists()) return c;
            }
            return null;
        }

        List<File> candidates = List.of(
                new File("src/main/resources/data/tpirateswg/structures/" + name),
                new File("src/main/resources/data/tpirateswg/structures/trees/" + name),
                new File("run/schematics/" + name),
                new File("schematics/" + name)
        );

        for (File c : candidates) {
            if (c.exists()) return c;
        }

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File c1 = new File(runParent, "src/main/resources/data/tpirateswg/structures/" + name);
            if (c1.exists()) return c1;
            File c2 = new File(runParent, "src/main/resources/data/tpirateswg/structures/trees/" + name);
            if (c2.exists()) return c2;
            File c3 = new File(runParent, "run/schematics/" + name);
            if (c3.exists()) return c3;
        }

        return null;
    }

    public static synchronized void reloadStructures() {
        STRUCTURES_PER_BIOME.clear();
        VILLAGE_CONFIGS.clear();
        TEMPLATE_CACHE.clear();
        STRUCTURE_REGISTRY_CACHE.clear();
        STRUCTURE_CHUNK_WHITELIST.clear();
        BiomeConfigDocuments.read(resolveBiomeDir()).forEach((biome, obj) -> {
            try {
                String id = biome.getPath();

                if (obj.has("structures") && obj.get("structures").isJsonArray()) {
                    JsonArray arr = obj.getAsJsonArray("structures");
                    List<BiomeStructureConfig> list = new ArrayList<>();
                    for (JsonElement el : arr) {
                        if (el.isJsonObject()) {
                            JsonObject sObj = el.getAsJsonObject();

                            // ---- village_config special entry (TASK-25) ----
                            if (sObj.has("_type") && "village_config".equals(sObj.get("_type").getAsString())) {
                                try {
                                    VillageConfig vc = new VillageConfig();
                                    vc.centerPiece = sObj.has("centerPiece") ? sObj.get("centerPiece").getAsString() : "";
                                    vc.pathBlock = sObj.has("pathBlock") ? sObj.get("pathBlock").getAsString() : "";
                                    vc.pathWidth = sObj.has("pathWidth") ? sObj.get("pathWidth").getAsInt() : 2;
                                    vc.spawnChance = sObj.has("spawnChance") ? sObj.get("spawnChance").getAsInt() : 60;
                                    vc.minBuildings = sObj.has("minBuildings") ? sObj.get("minBuildings").getAsInt() : 3;
                                    vc.maxBuildings = sObj.has("maxBuildings") ? sObj.get("maxBuildings").getAsInt() : 8;
                                    vc.zone = sObj.has("zone") ? sObj.get("zone").getAsString() : "center";
                                    vc.seed = sObj.has("seed") ? sObj.get("seed").getAsLong() : 42L;

                                    // Parse buildings array
                                    if (sObj.has("buildings") && sObj.get("buildings").isJsonArray()) {
                                        JsonArray buildings = sObj.getAsJsonArray("buildings");
                                        List<String> ids = new ArrayList<>();
                                        int[] weights = new int[buildings.size()];
                                        int[] maxCounts = new int[buildings.size()];
                                        for (int bi = 0; bi < buildings.size(); bi++) {
                                            JsonObject b = buildings.get(bi).getAsJsonObject();
                                            ids.add(b.has("id") ? b.get("id").getAsString() : "");
                                            weights[bi] = b.has("weight") ? b.get("weight").getAsInt() : 1;
                                            maxCounts[bi] = b.has("maxCount") ? b.get("maxCount").getAsInt() : 0;
                                        }
                                        vc.buildingIds = ids;
                                        vc.buildingWeights = weights;
                                        vc.buildingMaxCounts = maxCounts;
                                    } else {
                                        vc.buildingIds = new ArrayList<>();
                                        vc.buildingWeights = new int[0];
                                        vc.buildingMaxCounts = new int[0];
                                    }

                                    VILLAGE_CONFIGS.put(id, vc);
                                    VILLAGE_CONFIGS.put(biome.toString(), vc);
                                    LOGGER.info("[PiratesWG] Loaded village_config for biome '{}': {} buildings, {}% spawn chance",
                                            id, vc.buildingIds.size(), vc.spawnChance);
                                } catch (Exception vcEx) {
                                    LOGGER.error("[PiratesWG] Failed to parse village_config in biome {}: {}", id, vcEx.getMessage());
                                }
                                continue; // Do NOT add to STRUCTURES_PER_BIOME
                            }

                            // ---- Normal structure config ----
                            BiomeStructureConfig cfg = new BiomeStructureConfig();
                            cfg.name = sObj.has("name") ? sObj.get("name").getAsString() : "";
                            cfg.placement = sObj.has("placement") ? sObj.get("placement").getAsString() : "surface";
                            cfg.zone = sObj.has("zone") ? sObj.get("zone").getAsString() : "uniform";
                            cfg.weight = sObj.has("weight") ? sObj.get("weight").getAsInt() : 50;
                            cfg.max_count = sObj.has("max_count") ? sObj.get("max_count").getAsInt() : (sObj.has("max") ? sObj.get("max").getAsInt() : 0);
                            cfg.boss = sObj.has("boss") ? sObj.get("boss").getAsString() : "";
                            cfg.mobs = sObj.has("mobs") ? sObj.get("mobs").getAsString() : "";
                            list.add(cfg);
                        } else if (el.isJsonPrimitive()) {
                            BiomeStructureConfig cfg = new BiomeStructureConfig();
                            cfg.name = el.getAsString();
                            cfg.placement = "surface";
                            cfg.zone = "uniform";
                            cfg.weight = 50;
                            cfg.max_count = 0;
                            cfg.boss = "";
                            cfg.mobs = "";
                            list.add(cfg);
                        }
                    }
                    STRUCTURES_PER_BIOME.put(id, list);
                    STRUCTURES_PER_BIOME.put(biome.toString(), list);
                }
            } catch (Exception e) {
                LOGGER.error("[PiratesWG] Error reading structures in biome {}", biome, e);
            }
        });
        // Rebuild the pre-computed custom jigsaw ID set for O(1) isCustomJigsawStructure() lookup.
        CUSTOM_JIGSAW_IDS.clear();
        for (List<BiomeStructureConfig> list : STRUCTURES_PER_BIOME.values()) {
            for (BiomeStructureConfig cfg : list) {
                if (cfg.name == null || cfg.name.isBlank()) continue;
                String clean = cfg.name.endsWith(".nbt") ? cfg.name.substring(0, cfg.name.length() - 4) : cfg.name;
                CUSTOM_JIGSAW_IDS.add(clean);
                ResourceLocation cfgRl = ResourceLocation.tryParse(clean);
                if (cfgRl != null) {
                    CUSTOM_JIGSAW_IDS.add(cfgRl.getPath()); // also index by path alone
                }
            }
        }
        // Invalidate the pre-built jigsaw entry list in PiratesChunkGenerator so it rebuilds.
        PiratesChunkGenerator.invalidateCustomJigsawCache();
        initialized = true;
    }

    private static File resolveBiomeDir() {
        File srcBiome = new File("src/main/resources/data/tpirateswg/worldgen/biome");
        if (srcBiome.exists()) return srcBiome;

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File candidate = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/biome");
            if (candidate.exists()) return candidate;
        }

        return new File(FMLPaths.GAMEDIR.get().toFile(), "datapacks/tpirateswg_custom/data/tpirateswg/worldgen/biome");
    }
}

