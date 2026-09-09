package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
    }

    private static final Map<String, List<BiomeStructureConfig>> STRUCTURES_PER_BIOME = new ConcurrentHashMap<>();
    private static final Map<String, StructureTemplate> TEMPLATE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, CachedJigsawParams> JIGSAW_PARAMS_CACHE = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    // Set of AABB regions [minX, minZ, maxX, maxZ] where mob spawn restrictions are relaxed
    public static final Set<Long> STRUCTURE_CHUNK_WHITELIST = Collections.newSetFromMap(new ConcurrentHashMap<>());
    // Tracks structures successfully generated natively to avoid duplicate NBT placement
    public static final Set<String> SPAWNED_NATIVE_STRUCTURES = Collections.newSetFromMap(new ConcurrentHashMap<>());

    // Thread-local worldgen context: set in generateRegisteredStructures, read in placeCustomStructures.
    // This avoids passing additional parameters through callers we don't control.
    private static final ThreadLocal<net.minecraft.core.RegistryAccess> THREAD_REGISTRY_ACCESS = new ThreadLocal<>();
    private static final ThreadLocal<ChunkGenerator> THREAD_CHUNK_GENERATOR = new ThreadLocal<>();
    private static final ThreadLocal<net.minecraft.world.level.chunk.ChunkGeneratorStructureState> THREAD_STRUCTURE_STATE = new ThreadLocal<>();
    private static final ThreadLocal<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager> THREAD_TEMPLATE_MANAGER = new ThreadLocal<>();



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

        // Suffix/Fuzzy match within the same namespace
        for (var entry : registry.entrySet()) {
            ResourceLocation regId = entry.getKey().location();
            if (regId.getNamespace().equals(rl.getNamespace())) {
                if (regId.getPath().equals(rl.getPath()) || regId.getPath().endsWith("/" + rl.getPath()) || regId.getPath().contains(rl.getPath())) {
                    return Map.entry(regId, entry.getValue());
                }
            }
        }
        return null;
    }

    public static boolean isCustomJigsawStructure(ResourceLocation id) {
        if (id == null) return false;
        String fullId = id.toString();
        String path = id.getPath();
        for (List<BiomeStructureConfig> list : STRUCTURES_PER_BIOME.values()) {
            for (BiomeStructureConfig cfg : list) {
                if (cfg.name == null || cfg.name.isBlank()) continue;
                String clean = cfg.name.endsWith(".nbt") ? cfg.name.substring(0, cfg.name.length() - 4) : cfg.name;
                if (fullId.equals(clean)) return true;
                ResourceLocation cfgRl = ResourceLocation.tryParse(clean);
                if (cfgRl != null && id.getNamespace().equals(cfgRl.getNamespace())) {
                    if (path.equals(cfgRl.getPath()) || path.endsWith("/" + cfgRl.getPath())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static Map.Entry<ResourceLocation, StructureTemplatePool> findTemplatePool(net.minecraft.core.Registry<StructureTemplatePool> registry, String name) {
        if (name == null || name.isBlank() || registry == null) return null;
        String clean = name.endsWith(".nbt") ? name.substring(0, name.length() - 4) : name;
        ResourceLocation rl = ResourceLocation.tryParse(clean);
        if (rl == null) return null;

        var opt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, rl));
        if (opt.isPresent()) {
            LOGGER.info("[PiratesWG Debug] Found exact template pool: {}", rl);
            return Map.entry(rl, opt.get());
        }

        // Try known mod subfolders
        String[] subfolders = {"candy_cavity/", "abyssal_chasm/", "forlorn_hollows/", "magnetic_caves/", "primordial_caves/", "toxic_caves/"};
        for (String sub : subfolders) {
            ResourceLocation subRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath());
            if (subRl != null) {
                var subOpt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, subRl));
                if (subOpt.isPresent()) {
                    LOGGER.info("[PiratesWG Debug] Found template pool in subfolder: {}", subRl);
                    return Map.entry(subRl, subOpt.get());
                }
            }
            for (String suffix : List.of("/start_pool", "/start", "/root", "/center", "/base", "/town_center", "/town_centers", "_1", "_2", "/donut_arch", "/gingerbread_town")) {
                ResourceLocation poolRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath() + suffix);
                if (poolRl != null) {
                    var poolOpt = registry.getOptional(ResourceKey.create(Registries.TEMPLATE_POOL, poolRl));
                    if (poolOpt.isPresent()) {
                        LOGGER.info("[PiratesWG Debug] Found template pool with suffix: {}", poolRl);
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
                    LOGGER.info("[PiratesWG Debug] Found template pool via fuzzy search: {}", regId);
                    return Map.entry(regId, entry.getValue());
                }
            }
        }
        LOGGER.warn("[PiratesWG Debug] No template pool found matching '{}'", name);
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
                            LOGGER.info("[PiratesWG Debug] Found StructureTemplatePool via method {}: {}", m.getName(), pool);
                            return pool;
                        }
                        if (val instanceof net.minecraft.core.Holder<?> holder) {
                            if (holder.isBound() && holder.value() instanceof StructureTemplatePool pool) {
                                LOGGER.info("[PiratesWG Debug] Found bound Holder<StructureTemplatePool> via method {}: {}", m.getName(), pool);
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
                        LOGGER.info("[PiratesWG Debug] Found direct StructureTemplatePool in field {}: {}", f.getName(), pool);
                        return pool;
                    }

                    // Holder<StructureTemplatePool>
                    if (val instanceof net.minecraft.core.Holder<?> holder) {
                        if (holder.isBound() && holder.value() instanceof StructureTemplatePool pool) {
                            LOGGER.info("[PiratesWG Debug] Found bound Holder<StructureTemplatePool> in field {}: {}", f.getName(), pool);
                            return pool;
                        }
                        if (holder.unwrapKey().isPresent()) {
                            ResourceLocation poolLoc = holder.unwrapKey().get().location();
                            LOGGER.info("[PiratesWG Debug] Holder in field {} unwrapped key: {}", f.getName(), poolLoc);
                            if (poolReg != null) {
                                var opt = poolReg.getOptional(poolLoc);
                                if (opt.isPresent()) {
                                    LOGGER.info("[PiratesWG Debug] Resolved StructureTemplatePool from poolReg: {}", poolLoc);
                                    return opt.get();
                                }
                            }
                        }
                    }

                    // ResourceLocation pointing directly to a registered TemplatePool
                    if (val instanceof ResourceLocation poolLoc && poolReg != null) {
                        LOGGER.info("[PiratesWG Debug] Field {} contained ResourceLocation: {}", f.getName(), poolLoc);
                        var opt = poolReg.getOptional(poolLoc);
                        if (opt.isPresent()) {
                            LOGGER.info("[PiratesWG Debug] Resolved StructureTemplatePool from ResourceLocation field {}: {}", f.getName(), poolLoc);
                            return opt.get();
                        }
                    }

                    // ResourceKey<StructureTemplatePool>
                    if (val instanceof net.minecraft.resources.ResourceKey<?> key &&
                        net.minecraft.core.registries.Registries.TEMPLATE_POOL.equals(key.registryKey()) &&
                        poolReg != null) {
                        ResourceLocation poolLoc = key.location();
                        LOGGER.info("[PiratesWG Debug] Field {} contained ResourceKey<StructureTemplatePool>: {}", f.getName(), poolLoc);
                        var opt = poolReg.getOptional(poolLoc);
                        if (opt.isPresent()) {
                            LOGGER.info("[PiratesWG Debug] Resolved StructureTemplatePool from ResourceKey field {}: {}", f.getName(), poolLoc);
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
                } catch (Throwable t) {
                    LOGGER.warn("[PiratesWG Debug] Error inspecting structure field {}: {}", f.getName(), t.getMessage());
                }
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
            if (templates.isEmpty()) {
                LOGGER.warn("[PiratesWG Debug] TemplatePool has no templates!");
                return null;
            }
            var structManager = level.getServer().getStructureManager();

            for (StructurePoolElement element : templates) {
                LOGGER.info("[PiratesWG Debug] Inspecting pool element: {} -> toString: {}", element.getClass().getName(), element);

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
                                    if (st != null) {
                                        LOGGER.info("[PiratesWG Debug] Extracted template via method {}: size={}", m.getName(), st.getSize());
                                        return st;
                                    }
                                } else if (m.getParameterCount() == 1 && m.getParameterTypes()[0].isAssignableFrom(structManager.getClass())) {
                                    StructureTemplate st = (StructureTemplate) m.invoke(subEl, structManager);
                                    if (st != null) {
                                        LOGGER.info("[PiratesWG Debug] Extracted template via method {}(manager): size={}", m.getName(), st.getSize());
                                        return st;
                                    }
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

                                // Direct StructureTemplate
                                if (val instanceof StructureTemplate st) {
                                    LOGGER.info("[PiratesWG Debug] Extracted direct StructureTemplate from field {}: size={}", f.getName(), st.getSize());
                                    return st;
                                }

                                // Holder<?>
                                if (val instanceof net.minecraft.core.Holder<?> holder) {
                                    if (holder.isBound() && holder.value() instanceof StructureTemplate st) {
                                        LOGGER.info("[PiratesWG Debug] Extracted StructureTemplate from bound Holder field {}: size={}", f.getName(), st.getSize());
                                        return st;
                                    }
                                    if (holder.unwrapKey().isPresent()) {
                                        ResourceLocation rl = holder.unwrapKey().get().location();
                                        var opt = structManager.get(rl);
                                        if (opt.isPresent()) {
                                            LOGGER.info("[PiratesWG Debug] Extracted StructureTemplate via unbound Holder key {}: {}", f.getName(), rl);
                                            return opt.get();
                                        }
                                    }
                                }

                                // ResourceLocation
                                if (val instanceof ResourceLocation rl) {
                                    var opt = structManager.get(rl);
                                    if (opt.isPresent()) {
                                        LOGGER.info("[PiratesWG Debug] Extracted StructureTemplate via ResourceLocation field {}: {}", f.getName(), rl);
                                        return opt.get();
                                    }
                                }

                                // com.mojang.datafixers.util.Either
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
                                        if (opt.isPresent()) {
                                            LOGGER.info("[PiratesWG Debug] Extracted StructureTemplate via Either left ResourceLocation {}: {}", f.getName(), rl);
                                            return opt.get();
                                        }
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
                            if (opt.isPresent()) {
                                LOGGER.info("[PiratesWG Debug] Successfully extracted StructureTemplate from element.toString() regex: {}", candRl);
                                return opt.get();
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("[PiratesWG Debug] Could not extract template from pool: {}", e.getMessage(), e);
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

    public static void generateRegisteredStructures(ChunkGenerator chunkGenerator, net.minecraft.core.RegistryAccess registryAccess, net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager) {
        if (!initialized) reloadStructures();

        // Store context in thread-locals so placeCustomStructures (called from applyBiomeDecoration on the same thread) can access it for Jigsaw surface assembly
        THREAD_REGISTRY_ACCESS.set(registryAccess);
        THREAD_CHUNK_GENERATOR.set(chunkGenerator);
        THREAD_STRUCTURE_STATE.set(structureState);
        THREAD_TEMPLATE_MANAGER.set(templateManager);

        ChunkPos cPos = chunk.getPos();

        int minX = cPos.getMinBlockX();
        int minZ = cPos.getMinBlockZ();
        int sampleX = minX + 8;
        int sampleZ = minZ + 8;
        int surfaceY = chunkGenerator.getBaseHeight(sampleX, sampleZ, Heightmap.Types.WORLD_SURFACE_WG, chunk, structureState.randomState());
        if (surfaceY < 191) return;

        net.minecraft.world.level.biome.BiomeSource biomeSource = chunkGenerator.getBiomeSource();
        net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biomeHolder = biomeSource.getNoiseBiome(sampleX >> 2, surfaceY >> 2, sampleZ >> 2, structureState.randomState().sampler());
        ResourceLocation biomeId = biomeHolder.unwrapKey().map(k -> k.location()).orElse(null);
        if (biomeId == null) return;
        List<BiomeStructureConfig> list = STRUCTURES_PER_BIOME.get(biomeId.getPath());
        if (list == null) list = STRUCTURES_PER_BIOME.get(biomeId.toString());
        if (list == null || list.isEmpty()) return;

        RandomSource random = RandomSource.create(structureState.getLevelSeed() + cPos.toLong());
        IslandMath.IslandData island = null;
        int cellX = Math.floorDiv(sampleX, IslandMath.CELL_SIZE);
        int cellZ = Math.floorDiv(sampleZ, IslandMath.CELL_SIZE);
        for (int cx = cellX - 2; cx <= cellX + 2; cx++) {
            for (int cz = cellZ - 2; cz <= cellZ + 2; cz++) {
                IslandMath.IslandData cand = new IslandMath.IslandData(cx, cz);
                if (cand.isValid && Math.hypot(sampleX - cand.centerX, sampleZ - cand.centerZ) <= cand.islandRadius * 1.35) {
                    island = cand; break;
                }
            }
            if (island != null) break;
        }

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
                LOGGER.info("[PiratesWG Debug] Attempting native spawn for {} (resolved: {}) at {}", cfg.name, structId, cPos);
                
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
                    // For island_surface placements, reject any native start that generated underground.
                    // Alex's Caves cave structures (gingerbread_town, donut_arch) target cave Y-coords
                    // and will generate below bedrock (Y~< 0). We must reject these and let the NBT
                    // surface fallback in placeCustomStructures place them at the correct island Y instead.
                    boolean isSurfacePlacement = !"underground".equalsIgnoreCase(cfg.placement);
                    int nativeMinY = start.getBoundingBox().minY();
                    if (isSurfacePlacement && nativeMinY < 193) {
                        LOGGER.warn("[PiratesWG Debug] Native start for {} is underground (minY={}) but placement is '{}'. Rejecting native start so NBT surface fallback can place it correctly.", cfg.name, nativeMinY, cfg.placement);
                        // Do NOT add to SPAWNED_NATIVE_STRUCTURES — let placeCustomStructures handle it on the surface
                    } else {
                        chunk.setStartForStructure(structure, start);
                        chunk.addReferenceForStructure(structure, cPos.toLong());
                        structureManager.setStartForStructure(net.minecraft.core.SectionPos.bottomOf(chunk), structure, start, chunk);
                        STRUCTURE_CHUNK_WHITELIST.add(cPos.toLong());

                        // Register references on every chunk the native structure occupies
                        int nativeMinX = start.getBoundingBox().minX() >> 4;
                        int nativeMaxX = start.getBoundingBox().maxX() >> 4;
                        int nativeMinZ = start.getBoundingBox().minZ() >> 4;
                        int nativeMaxZ = start.getBoundingBox().maxZ() >> 4;
                        for (int nx = nativeMinX; nx <= nativeMaxX; nx++) {
                            for (int nz = nativeMinZ; nz <= nativeMaxZ; nz++) {
                                long chunkIdLong = ChunkPos.asLong(nx, nz);
                                STRUCTURE_CHUNK_WHITELIST.add(chunkIdLong);
                                if (nx == cPos.x && nz == cPos.z) {
                                    continue;
                                }

                                ChunkAccess neighbour = getChunkIfLoaded(level, nx, nz);
                                if (neighbour != null) {
                                    neighbour.addReferenceForStructure(structure, cPos.toLong());
                                    if (structureManager != null) {
                                        try {
                                            structureManager.setStartForStructure(
                                                    net.minecraft.core.SectionPos.of(nx, 0, nz),
                                                    structure,
                                                    start,
                                                    neighbour
                                            );
                                            structureManager.addReferenceForStructure(
                                                    net.minecraft.core.SectionPos.of(nx, 0, nz),
                                                    structure,
                                                    cPos.toLong(),
                                                    neighbour
                                            );
                                        } catch (Throwable ignored) {}
                                    }
                                }
                            }
                        }

                        String spawnedKey = (island != null ? (island.cx + "," + island.cz) : (cPos.x + "," + cPos.z)) + "#" + cfg.name;
                        SPAWNED_NATIVE_STRUCTURES.add(spawnedKey);

                        LOGGER.info("[PiratesWG Debug] Native Jigsaw structure {} ({}) successfully generated natively at {}, box: {}", cfg.name, structId, cPos, start.getBoundingBox());
                    }
                } else {
                    LOGGER.warn("[PiratesWG Debug] Native Jigsaw structure {} ({}) returned invalid start at {}, will fall back to surface placement", cfg.name, structId, cPos);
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

    private static class CachedJigsawParams {
        final net.minecraft.core.Holder<StructureTemplatePool> startPoolHolder;
        final int maxDepth;
        final int maxDistFromCenter;
        final boolean useExpansionHack;

        CachedJigsawParams(net.minecraft.core.Holder<StructureTemplatePool> startPoolHolder, int maxDepth, int maxDistFromCenter, boolean useExpansionHack) {
            this.startPoolHolder = startPoolHolder;
            this.maxDepth = maxDepth;
            this.maxDistFromCenter = maxDistFromCenter;
            this.useExpansionHack = useExpansionHack;
        }
    }

    public static void placeCustomStructures(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        if (!initialized) reloadStructures();

        ChunkPos cPos = chunk.getPos();
        int minX = cPos.getMinBlockX();
        int minZ = cPos.getMinBlockZ();
        int sampleX = minX + 8;
        int sampleZ = minZ + 8;
        int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, 8, 8);
        if (surfaceY < 191) return;

        ResourceLocation biomeId = level.getBiome(new BlockPos(sampleX, surfaceY, sampleZ))
                .unwrapKey().map(k -> k.location()).orElse(null);
        if (biomeId == null) return;
        List<BiomeStructureConfig> list = STRUCTURES_PER_BIOME.get(biomeId.getPath());
        if (list == null) list = STRUCTURES_PER_BIOME.get(biomeId.toString());
        if (list == null || list.isEmpty()) return;

        // Create a thread-safe, chunk-deterministic random - NEVER use level.getRandom() on worldgen threads
        RandomSource random = RandomSource.create(cPos.toLong() * 0x9e3779b97f4a7c15L ^ level.getSeed());
        IslandMath.IslandData island = null;
        int cellX = Math.floorDiv(sampleX, IslandMath.CELL_SIZE);
        int cellZ = Math.floorDiv(sampleZ, IslandMath.CELL_SIZE);
        for (int cx = cellX - 2; cx <= cellX + 2; cx++) {
            for (int cz = cellZ - 2; cz <= cellZ + 2; cz++) {
                IslandMath.IslandData cand = new IslandMath.IslandData(cx, cz);
                if (cand.isValid && Math.hypot(sampleX - cand.centerX, sampleZ - cand.centerZ) <= cand.islandRadius * 1.35) {
                    island = cand; break;
                }
            }
            if (island != null) break;
        }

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
                        if (isSurfacePlacement && groundY <= 192) {
                            continue; // In the ocean/water (sea level is 192). Skip!
                        }
                        int placeY = "underground".equalsIgnoreCase(cfg.placement) ? (140 + rand.nextInt(50)) : (groundY + 1);
                        // Try Jigsaw surface assembly first (for multi-piece structures like gingerbread_town, donut_arch)
                        boolean jigsawPlaced = false;
                        net.minecraft.core.RegistryAccess regAccess = THREAD_REGISTRY_ACCESS.get();
                        net.minecraft.world.level.chunk.ChunkGeneratorStructureState structState = THREAD_STRUCTURE_STATE.get();
                        net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager tmplMgr = THREAD_TEMPLATE_MANAGER.get();
                        ChunkGenerator chunkGen = THREAD_CHUNK_GENERATOR.get();
                        if (regAccess != null && structState != null && tmplMgr != null && chunkGen != null) {
                            jigsawPlaced = tryJigsawAssemblyAtSurface(level, regAccess, structState, tmplMgr, chunkGen, cfg, cPos, groundY, island, chunk);
                        }
                        if (!jigsawPlaced) {
                            placeStructure(level, chunk, structureManager, cfg, new BlockPos(targetWorldX, placeY, targetWorldZ), random, minX, minZ);
                        }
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
            if (isSurfacePlacement && groundY <= 192) {
                continue; // In the ocean/water (sea level is 192). Skip!
            }
            int placeY = "underground".equalsIgnoreCase(cfg.placement) ? (140 + random.nextInt(Math.max(1, groundY - 160))) : (groundY + 1);
            // Try Jigsaw surface assembly first (for multi-piece structures like gingerbread_town, donut_arch)
            boolean jigsawPlaced = false;
            net.minecraft.core.RegistryAccess regAccess = THREAD_REGISTRY_ACCESS.get();
            net.minecraft.world.level.chunk.ChunkGeneratorStructureState structState = THREAD_STRUCTURE_STATE.get();
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager tmplMgr = THREAD_TEMPLATE_MANAGER.get();
            ChunkGenerator chunkGen = THREAD_CHUNK_GENERATOR.get();
            if (regAccess != null && structState != null && tmplMgr != null && chunkGen != null) {
                jigsawPlaced = tryJigsawAssemblyAtSurface(level, regAccess, structState, tmplMgr, chunkGen, cfg, cPos, groundY, island, chunk);
            }
            if (!jigsawPlaced) {
                placeStructure(level, chunk, structureManager, cfg, new BlockPos(worldX, placeY, worldZ), random, minX, minZ);
            }
        }
    }

    // ====================================================================
    // ZONE POSITION CALCULATOR
    // ====================================================================
    private static int[] computeZonePosition(IslandMath.IslandData island, BiomeStructureConfig cfg, Random rand) {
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
    // JIGSAW SURFACE ASSEMBLY — Force-assemble multi-piece Jigsaw structures
    // at island surface Y by bypassing the underground height provider.
    // ====================================================================
    private static boolean tryJigsawAssemblyAtSurface(
            WorldGenLevel level,
            net.minecraft.core.RegistryAccess registryAccess,
            net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState,
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager,
            ChunkGenerator chunkGenerator,
            BiomeStructureConfig cfg,
            ChunkPos cPos,
            int groundY,
            IslandMath.IslandData island,
            ChunkAccess chunk) {

        if (level.getServer() == null) return false;

        try {
            var structureReg = registryAccess.registry(Registries.STRUCTURE).orElse(null);
            var poolReg = registryAccess.registry(Registries.TEMPLATE_POOL).orElse(null);
            if (structureReg == null || poolReg == null) return false;

            // Lookup structure by ResourceLocation from registry
            net.minecraft.world.level.levelgen.structure.Structure structure = null;
            {
                ResourceLocation structRl = ResourceLocation.tryParse(cfg.name);
                if (structRl != null) {
                    var opt = structureReg.getOptional(structRl);
                    if (opt.isPresent()) structure = opt.get();
                }
                if (structure == null) {
                    // Fuzzy match: look for a structure whose path equals cfg.name (ignoring namespace)
                    String namePath = cfg.name.contains(":") ? cfg.name.substring(cfg.name.indexOf(':') + 1) : cfg.name;
                    for (var e : structureReg.entrySet()) {
                        if (e.getKey().location().getPath().equals(namePath) ||
                            e.getKey().location().toString().equals(cfg.name)) {
                            structure = e.getValue();
                            break;
                        }
                    }
                }
            }
            if (structure == null) return false;


            // Try cached reflection results to avoid re-inspecting JigsawStructure fields on every chunk.
            CachedJigsawParams cachedParams = JIGSAW_PARAMS_CACHE.get(cfg.name);

            net.minecraft.core.Holder<StructureTemplatePool> startPoolHolder;
            int maxDepth;
            int maxDistFromCenter;
            boolean useExpansionHack;

            if (cachedParams != null) {
                startPoolHolder = cachedParams.startPoolHolder;
                maxDepth = cachedParams.maxDepth;
                maxDistFromCenter = cachedParams.maxDistFromCenter;
                useExpansionHack = cachedParams.useExpansionHack;
            } else {
                // Extract start pool and parameters from the JigsawStructure via reflection
                startPoolHolder = null;
                maxDepth = 7;
                maxDistFromCenter = 80;
                useExpansionHack = false;

                Class<?> curr = structure.getClass();
                while (curr != null && curr != Object.class) {
                    for (java.lang.reflect.Field f : curr.getDeclaredFields()) {
                        try {
                            f.setAccessible(true);
                            Object val = f.get(structure);
                            if (val instanceof net.minecraft.core.Holder<?> h && h.isBound() && h.value() instanceof StructureTemplatePool) {
                                @SuppressWarnings("unchecked")
                                net.minecraft.core.Holder<StructureTemplatePool> cast = (net.minecraft.core.Holder<StructureTemplatePool>) h;
                                startPoolHolder = cast;
                            } else if (val instanceof net.minecraft.core.Holder<?> h && h.unwrapKey().isPresent()) {
                                var poolOpt = poolReg.getOptional(h.unwrapKey().get().location());
                                if (poolOpt.isPresent()) {
                                    // Wrap in a direct holder
                                    startPoolHolder = net.minecraft.core.Holder.direct(poolOpt.get());
                                }
                            }
                            // Try to get maxDepth / size
                            if (f.getType() == int.class && f.getName().toLowerCase().contains("depth")) {
                                int v = (int) val; if (v > 0 && v < 20) maxDepth = v;
                            }
                            if (f.getType() == int.class && (f.getName().toLowerCase().contains("dist") || f.getName().toLowerCase().contains("size") || f.getName().toLowerCase().contains("radius"))) {
                                int v = (int) val; if (v > 0 && v < 500) maxDistFromCenter = v;
                            }
                            if (f.getType() == boolean.class && f.getName().toLowerCase().contains("expand")) {
                                useExpansionHack = (boolean) val;
                            }
                        } catch (Throwable ignored) {}
                    }
                    curr = curr.getSuperclass();
                }
            }

            if (startPoolHolder == null) {
                var poolEntry = findTemplatePool(poolReg, cfg.name);
                if (poolEntry != null) {
                    startPoolHolder = net.minecraft.core.Holder.direct(poolEntry.getValue());
                }
            }

            if (cachedParams == null && startPoolHolder != null) {
                JIGSAW_PARAMS_CACHE.put(cfg.name, new CachedJigsawParams(startPoolHolder, maxDepth, maxDistFromCenter, useExpansionHack));
            }

            if (startPoolHolder == null) {
                LOGGER.warn("[PiratesWG Jigsaw] Could not find start pool for '{}', cannot assemble", cfg.name);
                return false;
            }

            // Determine a deterministic target position on the island surface
            int targetX, targetZ;
            if (island != null && cfg.max_count > 0) {
                long seed = (((long) island.cx * 3128911L) ^ ((long) island.cz * 9871147L) ^ cfg.name.hashCode() ^ 7777777L) & 0xFFFFFFFFL;
                Random rand = new Random(seed);
                int[] pos = computeZonePosition(island, cfg, rand);
                targetX = pos[0];
                targetZ = pos[1];
            } else {
                targetX = cPos.getMiddleBlockX();
                targetZ = cPos.getMiddleBlockZ();
            }

            // Only place in the current chunk
            if (targetX < cPos.getMinBlockX() || targetX > cPos.getMaxBlockX() ||
                targetZ < cPos.getMinBlockZ() || targetZ > cPos.getMaxBlockZ()) {
                return false;
            }

            BlockPos startPos = new BlockPos(targetX, groundY + 1, targetZ);
            LOGGER.info("[PiratesWG Jigsaw] Attempting surface Jigsaw assembly for '{}' at {}", cfg.name, startPos);

            // Build a Structure.GenerationContext for JigsawPlacement.addPieces
            WorldgenRandom assemblyRandom = new WorldgenRandom(new XoroshiroRandomSource(
                    structureState.getLevelSeed() ^ (long) cfg.name.hashCode() ^ cPos.toLong()));
            // Note: setDecoratorSeed does not exist in this version; XoroshiroRandomSource seed is sufficient

            net.minecraft.world.level.levelgen.structure.Structure.GenerationContext genCtx =
                    new net.minecraft.world.level.levelgen.structure.Structure.GenerationContext(
                            registryAccess,
                            chunkGenerator,
                            chunkGenerator.getBiomeSource(),
                            structureState.randomState(),
                            templateManager,
                            structureState.getLevelSeed(),
                            cPos,
                            level,
                            holder -> true // all biomes allowed — forcing surface placement
                    );

            // Call JigsawPlacement.addPieces with the full 1.21.1 signature:
            // (GenerationContext, Holder<Pool>, Optional<ResourceLocation>, int depth, BlockPos,
            //  boolean keepJigsaws, Optional<Heightmap.Types>, int maxDist,
            //  PoolAliasLookup, DimensionPadding, LiquidSettings)
            var stubOpt = JigsawPlacement.addPieces(
                    genCtx,
                    startPoolHolder,
                    java.util.Optional.empty(),           // no start jigsaw name override
                    maxDepth,
                    startPos,
                    useExpansionHack,
                    java.util.Optional.of(Heightmap.Types.WORLD_SURFACE_WG), // natural island surface heightmap
                    maxDistFromCenter,
                    net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup.EMPTY,
                    net.minecraft.world.level.levelgen.structure.pools.DimensionPadding.ZERO,
                    net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings.APPLY_WATERLOGGING
            );

            if (stubOpt.isEmpty()) {
                LOGGER.warn("[PiratesWG Jigsaw] JigsawPlacement.addPieces returned empty for '{}' (pool: {})", cfg.name, startPoolHolder.value());
                return false;
            }

            net.minecraft.world.level.levelgen.structure.Structure.GenerationStub stub = stubOpt.get();

            // stub.generator() returns Either<Consumer<StructurePiecesBuilder>, StructurePiecesBuilder>
            // Use var to avoid full generic type declaration
            var either = stub.generator();
            net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder piecesBuilder;
            if (either.right().isPresent()) {
                // Right side: the builder is already fully assembled
                piecesBuilder = either.right().get();
            } else {
                // Left side: a consumer that populates a fresh builder
                piecesBuilder = new net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder();
                either.left().ifPresent(consumer -> consumer.accept(piecesBuilder));
            }

            net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer container = piecesBuilder.build();
            java.util.List<net.minecraft.world.level.levelgen.structure.StructurePiece> pieces = container.pieces();

            if (pieces.isEmpty()) {
                LOGGER.warn("[PiratesWG Jigsaw] Built 0 pieces for '{}' (pool: {})", cfg.name, startPoolHolder.value());
                return false;
            }

            LOGGER.info("[PiratesWG Jigsaw] Assembled {} pieces for '{}'", pieces.size(), cfg.name);

            // Build the bounding box from all pieces
            net.minecraft.world.level.levelgen.structure.BoundingBox totalBox = pieces.get(0).getBoundingBox();
            for (net.minecraft.world.level.levelgen.structure.StructurePiece piece : pieces) {
                totalBox = net.minecraft.world.level.levelgen.structure.BoundingBox.encapsulatingBoxes(
                        java.util.Arrays.asList(totalBox, piece.getBoundingBox())).orElse(totalBox);
            }

            // Create and register the StructureStart
            net.minecraft.world.level.levelgen.structure.StructureStart start =
                    new net.minecraft.world.level.levelgen.structure.StructureStart(structure, cPos, 0, container);

            if (!start.isValid()) {
                LOGGER.warn("[PiratesWG Jigsaw] StructureStart not valid for '{}'", cfg.name);
                return false;
            }

            // Use non-blocking chunk access for registration to avoid deadlock
            long startChunkPosLong = cPos.toLong();
            net.minecraft.world.level.StructureManager sm = (level.getLevel() != null) ? level.getLevel().structureManager() : null;

            // Origin chunk → use the current chunk that is being decorated (provided directly)
            chunk.setStartForStructure(structure, start);
            chunk.addReferenceForStructure(structure, startChunkPosLong);
            if (sm != null) {
                try {
                    sm.setStartForStructure(net.minecraft.core.SectionPos.bottomOf(chunk), structure, start, chunk);
                } catch (Throwable ignored) {}
                try {
                    sm.addReferenceForStructure(net.minecraft.core.SectionPos.bottomOf(chunk), structure, startChunkPosLong, chunk);
                } catch (Throwable ignored) {}
            }

            // Iterate over every chunk the bounding box touches and register references
            int boxMinCX = totalBox.minX() >> 4;
            int boxMaxCX = totalBox.maxX() >> 4;
            int boxMinCZ = totalBox.minZ() >> 4;
            int boxMaxCZ = totalBox.maxZ() >> 4;
            for (int cx = boxMinCX; cx <= boxMaxCX; cx++) {
                for (int cz = boxMinCZ; cz <= boxMaxCZ; cz++) {
                    long chunkId = ChunkPos.asLong(cx, cz);
                    STRUCTURE_CHUNK_WHITELIST.add(chunkId);

                    // Always register a reference for every chunk in the bounding box,
                    // regardless of whether the neighbor chunk is loaded.
                    if (sm != null) {
                        try {
                            sm.addReferenceForStructure(net.minecraft.core.SectionPos.of(cx, 0, cz), structure, startChunkPosLong, chunk);
                        } catch (Throwable ignored) {}
                    }

                    if (cx == cPos.x && cz == cPos.z) {
                        continue; // origin chunk already handled
                    }

                    try {
                        ChunkAccess neighbour = getChunkIfLoaded(level, cx, cz);
                        if (neighbour != null) {
                            neighbour.addReferenceForStructure(structure, startChunkPosLong);
                            if (sm != null) {
                                try {
                                    sm.setStartForStructure(net.minecraft.core.SectionPos.of(cx, 0, cz), structure, start, neighbour);
                                } catch (Throwable ignored) {}
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            }

            STRUCTURE_CHUNK_WHITELIST.add(cPos.toLong());
            String spawnedKey = (island != null ? (island.cx + "," + island.cz) : (cPos.x + "," + cPos.z)) + "#" + cfg.name;
            SPAWNED_NATIVE_STRUCTURES.add(spawnedKey);

            // Place all pieces into every chunk they overlap, using a proper chunk bounding box
            // derived from the chunk coordinate rather than the piece's own bounding box.
            for (int cx = boxMinCX; cx <= boxMaxCX; cx++) {
                for (int cz = boxMinCZ; cz <= boxMaxCZ; cz++) {
                    int chunkMinX = cx * 16;
                    int chunkMinZ = cz * 16;
                    int chunkMaxX = cx * 16 + 15;
                    int chunkMaxZ = cz * 16 + 15;
                    net.minecraft.world.level.levelgen.structure.BoundingBox chunkBox =
                            new net.minecraft.world.level.levelgen.structure.BoundingBox(
                                    chunkMinX, level.getMinBuildHeight(), chunkMinZ,
                                    chunkMaxX, level.getMaxBuildHeight(), chunkMaxZ);

                    ChunkPos chunkPos = new ChunkPos(cx, cz);
                    for (net.minecraft.world.level.levelgen.structure.StructurePiece piece : pieces) {
                        if (sm != null && piece.getBoundingBox().intersects(chunkBox)) {
                            piece.postProcess(level, sm, chunkGenerator, assemblyRandom, chunkBox, chunkPos, startPos);
                        }
                    }
                }
            }

            // Register with DungeonManager (deferred to server thread to avoid deadlock)
            final net.minecraft.world.level.levelgen.structure.BoundingBox dungeonBox = totalBox;
            final String structName = cfg.name;
            final String bossId = cfg.boss;
            final String mobId = cfg.mobs;
            if (level.getServer() != null) {
                level.getServer().execute(() -> DungeonManager.registerDungeon(level.getLevel(), structName, bossId, mobId, dungeonBox));
            }

            LOGGER.info("[PiratesWG Jigsaw] ✅ Surface Jigsaw assembly succeeded for '{}' at {}, bbox={}", cfg.name, startPos, totalBox);
            return true;

        } catch (Throwable e) {
            LOGGER.error("[PiratesWG Jigsaw] Error during surface Jigsaw assembly for '{}': {}", cfg.name, e.getMessage(), e);
            return false;
        }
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
        net.minecraft.world.level.levelgen.structure.BoundingBox bb = template.getBoundingBox(settings, placePos);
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
                        STRUCTURE_CHUNK_WHITELIST.add(chunkId);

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
            LOGGER.error("[PiratesWG Debug] Failed to inject Dummy StructureStart for {}", name, e);
        }

        // Also ensure origin chunk is in whitelist
        STRUCTURE_CHUNK_WHITELIST.add(ChunkPos.asLong(chunkMinX >> 4, chunkMinZ >> 4));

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
                    LOGGER.info("[PiratesWG] Loaded custom structure template from file: {}", f.getName());
                    return template;
                } catch (Exception e) {
                    LOGGER.error("[PiratesWG] Failed to load StructureTemplate from file {}", n, e);
                }
            }

            // 2. Try Minecraft / Modded StructureManager (Alex's Caves, Dungeons Arise, Vanilla, etc.)
            try {
                if (level != null && level.getServer() != null) {
                    String clean = n.endsWith(".nbt") ? n.substring(0, n.length() - 4) : n;
                    ResourceLocation rl = ResourceLocation.tryParse(clean);
                    if (rl != null) {
                        var opt = level.getServer().getStructureManager().get(rl);
                        if (opt.isPresent()) {
                            LOGGER.info("[PiratesWG] Loaded modded structure template via StructureManager: {}", rl);
                            return opt.get();
                        }
                    }
                    // Try with original string if different
                    ResourceLocation origRl = ResourceLocation.tryParse(n);
                    if (origRl != null && !origRl.equals(rl)) {
                        var opt2 = level.getServer().getStructureManager().get(origRl);
                        if (opt2.isPresent()) {
                            LOGGER.info("[PiratesWG] Loaded modded structure template via StructureManager: {}", origRl);
                            return opt2.get();
                        }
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
                                        if (optKnown.isPresent()) {
                                            LOGGER.info("[PiratesWG] Loaded Alex's Caves template via known path '{}' for '{}'", candRl, n);
                                            return optKnown.get();
                                        }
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
                                if (optSub.isPresent()) {
                                    LOGGER.info("[PiratesWG Debug] Found structure in subfolder fallback: {}", subRl);
                                    return optSub.get();
                                }
                            }
                            for (String variant : List.of("_1", "_2", "_3", "/start", "/start_pool", "/root", "/center", "/town_center", "/donut_arch_1", "/donut_arch_2", "/donut_arch_3")) {
                                ResourceLocation varRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + sub + rl.getPath() + variant);
                                if (varRl != null) {
                                    var optVar = level.getServer().getStructureManager().get(varRl);
                                    if (optVar.isPresent()) {
                                        LOGGER.info("[PiratesWG Debug] Found structure variant in subfolder: {}", varRl);
                                        return optVar.get();
                                    }
                                }
                            }
                        }

                        // Also try direct variants without subfolders (e.g. alexscaves:donut_arch_1)
                        for (String variant : List.of("_1", "_2", "_3", "/start", "/start_pool", "/root", "/center")) {
                            ResourceLocation directVarRl = ResourceLocation.tryParse(rl.getNamespace() + ":" + rl.getPath() + variant);
                            if (directVarRl != null) {
                                var optDirect = level.getServer().getStructureManager().get(directVarRl);
                                if (optDirect.isPresent()) {
                                    LOGGER.info("[PiratesWG Debug] Found structure variant directly: {}", directVarRl);
                                    return optDirect.get();
                                }
                            }
                        }
                    }

                    LOGGER.warn("[PiratesWG Debug] StructureManager failed to find structure: '{}' (parsed as {})", n, rl);
                }
            } catch (Exception e) {
                LOGGER.warn("[PiratesWG Debug] Exception while loading structure {} via StructureManager: {}", n, e.getMessage());
            }

            // 3. Try getting Start Template Pool directly from registered Structure
            try {
                if (level != null) {
                    var structReg = level.registryAccess().registry(Registries.STRUCTURE).orElse(null);
                    var poolReg = level.registryAccess().registry(Registries.TEMPLATE_POOL).orElse(null);
                    if (structReg != null) {
                        var structureEntry = findRegisteredStructure(structReg, n);
                        if (structureEntry != null) {
                            StructureTemplatePool pool = getStartPoolFromStructure(structureEntry.getValue(), poolReg);
                            if (pool != null) {
                                LOGGER.info("[PiratesWG Debug] Found start pool directly from registered structure {}: {}", structureEntry.getKey(), pool);
                                StructureTemplate poolTemplate = extractTemplateFromPool(level, pool);
                                if (poolTemplate != null) {
                                    LOGGER.info("[PiratesWG] Successfully extracted StructureTemplate from structure's start pool for {}", n);
                                    return poolTemplate;
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("[PiratesWG Debug] Exception while checking registered structure start pool for {}: {}", n, e.getMessage());
            }

            // 4. Try Minecraft Template Pool Registry (Jigsaw structures like gingerbread_town, donut_arch)
            try {
                if (level != null) {
                    var poolReg = level.registryAccess().registry(Registries.TEMPLATE_POOL).orElse(null);
                    if (poolReg != null) {
                        var poolEntry = findTemplatePool(poolReg, n);
                        if (poolEntry != null) {
                            StructureTemplate poolTemplate = extractTemplateFromPool(level, poolEntry.getValue());
                            if (poolTemplate != null) {
                                LOGGER.info("[PiratesWG] Loaded structure template from TemplatePool {}: {}", poolEntry.getKey(), n);
                                return poolTemplate;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("[PiratesWG Debug] Exception while checking TemplatePool for {}: {}", n, e.getMessage());
            }

            // 5. Diagnostic Dump if structure cannot be loaded
            try {
                if (level != null) {
                    var poolReg = level.registryAccess().registry(Registries.TEMPLATE_POOL).orElse(null);
                    if (poolReg != null) {
                        LOGGER.warn("[PiratesWG Diagnostic] Failed to load '{}'. Available alexscaves/candy/donut/ginger pools in registry:", n);
                        for (var k : poolReg.keySet()) {
                            if (k.getNamespace().equals("alexscaves") || k.getPath().contains("candy") || k.getPath().contains("donut") || k.getPath().contains("ginger") || k.getPath().contains("cake")) {
                                LOGGER.warn("   -> Pool: {}", k);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}

            LOGGER.warn("[PiratesWG Debug] FATAL: Structure '{}' could not be loaded at all!", n);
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
        TEMPLATE_CACHE.clear();
        JIGSAW_PARAMS_CACHE.clear();
        STRUCTURE_CHUNK_WHITELIST.clear();
        File biomeDir = resolveBiomeDir();
        if (biomeDir != null && biomeDir.exists()) {
            File[] files = biomeDir.listFiles((d, name) -> name.endsWith(".json"));
            if (files != null) {
                for (File f : files) {
                    try {
                        String id = f.getName().replace(".json", "");
                        String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                        JsonObject obj = JsonParser.parseString(content).getAsJsonObject();

                        if (obj.has("structures") && obj.get("structures").isJsonArray()) {
                            JsonArray arr = obj.getAsJsonArray("structures");
                            List<BiomeStructureConfig> list = new ArrayList<>();
                            for (JsonElement el : arr) {
                                if (el.isJsonObject()) {
                                    JsonObject sObj = el.getAsJsonObject();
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
                            STRUCTURES_PER_BIOME.put("tpirateswg:" + id, list);
                        }
                    } catch (Exception e) {
                        LOGGER.error("[PiratesWG] Error reading structures in biome {}", f.getName(), e);
                    }
                }
            }
        }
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

