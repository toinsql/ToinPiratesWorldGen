package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class CustomBiomeOreSpawner {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static class CustomOreConfig {
        public String blockId;
        public String targetStone; // "minecraft:stone", "minecraft:deepslate", "any"
        public int size; // Cluster size 1 - 64
        public int count; // Veins per chunk 1 - 32
        public int minY;
        public int maxY;
        public String pattern; // "uniform", "triangle", "buried"
    }

    private static final Map<String, List<CustomOreConfig>> ORES_PER_BIOME = new ConcurrentHashMap<>();
    private static final Map<String, String> BIOME_STONE_MAP = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    public static void placeCustomOres(WorldGenLevel level, ChunkAccess chunk) {
        if (!initialized) {
            reloadOres();
        }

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
        String bKey = biomeId.getPath();
        List<CustomOreConfig> list = ORES_PER_BIOME.get(bKey);
        if (list == null) list = ORES_PER_BIOME.get(biomeId.toString());
        if (list == null || list.isEmpty()) return;

        String biomeStoneId = BIOME_STONE_MAP.get(bKey);
        if (biomeStoneId == null) biomeStoneId = BIOME_STONE_MAP.get(biomeId.toString());
        Block biomeStoneBlock = (biomeStoneId != null && !biomeStoneId.isBlank())
                ? BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(biomeStoneId)) : null;

        // Create a thread-safe random seeded by chunk position - NEVER use level.getRandom() on worldgen threads
        RandomSource random = RandomSource.create(cPos.toLong() * 0x9e3779b97f4a7c15L);

        for (CustomOreConfig ore : list) {
            if (ore.blockId == null || ore.blockId.isBlank()) continue;

            Block oreBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(ore.blockId));
            if (oreBlock == null || oreBlock == Blocks.AIR) continue;
            BlockState oreState = oreBlock.defaultBlockState();

            Block targetBlock = null;
            if (ore.targetStone != null && !ore.targetStone.isBlank() && !"any".equalsIgnoreCase(ore.targetStone)) {
                targetBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(ore.targetStone));
            }

            int veinCount = Math.max(1, ore.count);
            int yMin = Math.max(-64, ore.minY);
            int yMax = Math.min(320, ore.maxY);
            if (yMax <= yMin) yMax = yMin + 1;

            for (int v = 0; v < veinCount; v++) {
                int localX = random.nextInt(16);
                int localZ = random.nextInt(16);
                int worldX = minX + localX;
                int worldZ = minZ + localZ;

                int y;
                if ("triangle".equalsIgnoreCase(ore.pattern)) {
                    int mid = (yMin + yMax) / 2;
                    int r1 = yMin + random.nextInt(Math.max(1, mid - yMin + 1));
                    int r2 = mid + random.nextInt(Math.max(1, yMax - mid + 1));
                    y = (r1 + r2) / 2;
                } else if ("buried".equalsIgnoreCase(ore.pattern)) {
                    double p = random.nextDouble();
                    y = yMin + (int) (p * p * (yMax - yMin));
                } else {
                    y = yMin + random.nextInt(yMax - yMin + 1);
                }

                generateVein(chunk, worldX, y, worldZ, ore.size, oreState, targetBlock, biomeStoneBlock, random);
            }
        }
    }

    private static void generateVein(ChunkAccess chunk, int centerX, int centerY, int centerZ, int size, BlockState oreState, Block targetBlock, Block biomeStoneBlock, RandomSource random) {
        float f = random.nextFloat() * (float) Math.PI;
        double d0 = (float) (centerX + 8) + Math.sin(f) * (float) size / 8.0F;
        double d1 = (float) (centerX + 8) - Math.sin(f) * (float) size / 8.0F;
        double d2 = (float) (centerZ + 8) + Math.cos(f) * (float) size / 8.0F;
        double d3 = (float) (centerZ + 8) - Math.cos(f) * (float) size / 8.0F;
        double d4 = centerY + random.nextInt(3) - 2;
        double d5 = centerY + random.nextInt(3) - 2;

        int minChunkX = chunk.getPos().getMinBlockX();
        int minChunkZ = chunk.getPos().getMinBlockZ();

        for (int i = 0; i < size; i++) {
            float progress = (float) i / (float) size;
            double curX = d0 + (d1 - d0) * progress;
            double curY = d4 + (d5 - d4) * progress;
            double curZ = d2 + (d3 - d2) * progress;
            double reach = random.nextDouble() * (double) size / 16.0D;
            double maxDist = (double) (Math.sin((float) Math.PI * progress) + 1.0F) * reach + 1.0D;

            int xStart = (int) Math.floor(curX - maxDist / 2.0D);
            int yStart = (int) Math.floor(curY - maxDist / 2.0D);
            int zStart = (int) Math.floor(curZ - maxDist / 2.0D);
            int xEnd = (int) Math.floor(curX + maxDist / 2.0D);
            int yEnd = (int) Math.floor(curY + maxDist / 2.0D);
            int zEnd = (int) Math.floor(curZ + maxDist / 2.0D);

            for (int x = xStart; x <= xEnd; x++) {
                int localX = x - minChunkX;
                if (localX < 0 || localX >= 16) continue;

                for (int y = yStart; y <= yEnd; y++) {
                    if (y < chunk.getMinBuildHeight() || y >= chunk.getMaxBuildHeight()) continue;

                    for (int z = zStart; z <= zEnd; z++) {
                        int localZ = z - minChunkZ;
                        if (localZ < 0 || localZ >= 16) continue;

                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState existing = chunk.getBlockState(pos);

                        if (existing.isAir() || existing.is(Blocks.WATER) || existing.is(Blocks.LAVA) || existing.is(Blocks.BEDROCK)) continue;

                        boolean canReplace = false;
                        if ("any".equalsIgnoreCase(targetBlock == null ? "" : targetBlock.toString())) {
                            canReplace = true;
                        } else if (targetBlock != null && existing.is(targetBlock)) {
                            canReplace = true;
                        } else if (targetBlock != null && targetBlock == Blocks.STONE && biomeStoneBlock != null && existing.is(biomeStoneBlock)) {
                            canReplace = true;
                        } else if (targetBlock == null) {
                            canReplace = (existing.is(Blocks.STONE) || existing.is(Blocks.DEEPSLATE) || (biomeStoneBlock != null && existing.is(biomeStoneBlock)) || existing.is(Blocks.TUFF) || existing.is(Blocks.ANDESITE) || existing.is(Blocks.DIORITE) || existing.is(Blocks.GRANITE));
                        }

                        if (canReplace) {
                            chunk.setBlockState(pos, oreState, false);
                        }
                    }
                }
            }
        }
    }

    public static synchronized void reloadOres() {
        ORES_PER_BIOME.clear();
        BIOME_STONE_MAP.clear();
        BiomeConfigDocuments.read(resolveBiomeDir()).forEach((biome, obj) -> {
            try {
                String id = biome.getPath();

                if (obj.has("surface_blocks") && obj.get("surface_blocks").isJsonObject()) {
                    JsonObject sb = obj.getAsJsonObject("surface_blocks");
                    if (sb.has("stone")) {
                        String stoneId = sb.get("stone").getAsString();
                        BIOME_STONE_MAP.put(id, stoneId);
                        BIOME_STONE_MAP.put(biome.toString(), stoneId);
                    }
                }

                if (obj.has("custom_ores") && obj.get("custom_ores").isJsonArray()) {
                    JsonArray arr = obj.getAsJsonArray("custom_ores");
                    List<CustomOreConfig> list = new ArrayList<>();
                    for (JsonElement el : arr) {
                        if (el.isJsonObject()) {
                            JsonObject sObj = el.getAsJsonObject();
                            CustomOreConfig cfg = new CustomOreConfig();
                            cfg.blockId = sObj.has("block") ? sObj.get("block").getAsString() : "";
                            cfg.targetStone = sObj.has("target") ? sObj.get("target").getAsString() : "minecraft:stone";
                            cfg.size = sObj.has("size") ? sObj.get("size").getAsInt() : 9;
                            cfg.count = sObj.has("count") ? sObj.get("count").getAsInt() : 8;
                            cfg.minY = sObj.has("minY") ? sObj.get("minY").getAsInt() : -32;
                            cfg.maxY = sObj.has("maxY") ? sObj.get("maxY").getAsInt() : 80;
                            cfg.pattern = sObj.has("pattern") ? sObj.get("pattern").getAsString() : (sObj.has("triangle") && sObj.get("triangle").getAsBoolean() ? "triangle" : "uniform");
                            list.add(cfg);
                        }
                    }
                    ORES_PER_BIOME.put(id, list);
                    ORES_PER_BIOME.put(biome.toString(), list);
                }
            } catch (Exception e) {
                LOGGER.error("[PiratesWG] Error reading custom_ores in biome {}", biome, e);
            }
        });
        initialized = true;
    }

    /** Call this after an in-game biome save so the next chunk decoration picks up new ores. */
    public static synchronized void forceReload() {
        initialized = false;
        ORES_PER_BIOME.clear();
        BIOME_STONE_MAP.clear();
    }

    private static File resolveBiomeDir() {
        File srcBiome = new File("src/main/resources/data/tpirateswg/worldgen/biome");
        if (srcBiome.exists()) return srcBiome;

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File candidate = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/biome");
            if (candidate.exists()) return candidate;
        }

        File runDir = FMLPaths.GAMEDIR.get().toFile();
        File runBiomes = new File(runDir, "worldgen/biome");
        if (runBiomes.exists()) return runBiomes;

        return null;
    }
}
