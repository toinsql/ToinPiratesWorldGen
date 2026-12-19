package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class IslandMath {
    // A base resolution of 750 allows us to perfectly scale to 1500 and 2250 grids!
    public static final int CELL_SIZE = 750;

    private static final Map<Long, IslandData> ISLAND_DATA_CACHE = new ConcurrentHashMap<>();

    public static IslandData getCachedIslandData(int cx, int cz) {
        long key = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
        return ISLAND_DATA_CACHE.computeIfAbsent(key, k -> new IslandData(cx, cz));
    }

    public static void clearIslandDataCache() {
        ISLAND_DATA_CACHE.clear();
    }

    // ====================================================================
    // ISLAND SHAPE REGISTRY
    // Reads shape_distribution from biome JSONs so the user's configured
    // probabilities are actually respected.
    // Shape indices: 0=round, 1=trilobe, 2=pentagon, 3=hexagon, 4=atoll, 5=star
    // ====================================================================
    public static class IslandShapeRegistry {
        private static final Logger LOGGER = LogUtils.getLogger();
        // default weights [round, trilobe, pentagon, hexagon, atoll, star]
        private static int[] globalWeights = {40, 25, 10, 15, 5, 5};
        private static final Map<String, int[]> PER_BIOME = new ConcurrentHashMap<>();
        private static final Map<String, int[]> PER_SEA = new ConcurrentHashMap<>();
        private static volatile boolean initialized = false;

        public static synchronized void reload() {
            PER_BIOME.clear();
            PER_SEA.clear();
            IslandMath.ISLAND_DATA_CACHE.clear();
            globalWeights = new int[]{40, 25, 10, 15, 5, 5};
            File biomeDir = resolveBiomeDir();
            if (biomeDir != null && biomeDir.exists()) {
                File[] files = biomeDir.listFiles((d, n) -> n.endsWith(".json"));
                if (files != null) {
                    for (File f : files) {
                        try {
                            String id = f.getName().replace(".json", "");
                            String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                            JsonObject obj = JsonParser.parseString(content).getAsJsonObject();
                            if (obj.has("shape_distribution") && obj.get("shape_distribution").isJsonObject()) {
                                JsonObject sd = obj.getAsJsonObject("shape_distribution");
                                int round    = sd.has("round")    ? sd.get("round").getAsInt()    : 40;
                                int trilobe  = sd.has("trilobe")  ? sd.get("trilobe").getAsInt()  : 25;
                                int pentagon = sd.has("pentagon") ? sd.get("pentagon").getAsInt() : 10;
                                int hexagon  = sd.has("hexagon")  ? sd.get("hexagon").getAsInt()  : 15;
                                int atoll    = sd.has("atoll")    ? sd.get("atoll").getAsInt()    : 5;
                                int star     = sd.has("star")     ? sd.get("star").getAsInt()     : 5;
                                int[] w = {round, trilobe, pentagon, hexagon, atoll, star};
                                PER_BIOME.put(id, w);
                                PER_BIOME.put("tpirateswg:" + id, w);

                                String targetSea = obj.has("target_sea") ? obj.get("target_sea").getAsString().toLowerCase() : "";
                                if (!targetSea.isBlank()) {
                                    String seaKey = targetSea.replace("minecraft:", "").replace("tpirateswg:", "").replace("mar_", "").replace("polo_", "").trim();
                                    PER_SEA.put(seaKey, w);
                                }
                            }
                        } catch (Exception e) {
                            LOGGER.error("[PiratesWG] IslandShapeRegistry error reading {}", f.getName(), e);
                        }
                    }
                }
            }
            initialized = true;
        }

        public static void ensureLoaded() {
            if (!initialized) reload();
        }

        /**
         * Picks a shape index (0-5) respecting the specific sea/biome shape distribution.
         * @param centerZ Z coordinate of the island center (determines sea zone)
         * @param rand a [0.0, 1.0) deterministic random derived from the island seed
         */
        public static int pickShapeForSea(int centerZ, double rand) {
            ensureLoaded();

            String sea;
            if (centerZ < -13000) sea = "americio";
            else if (centerZ < -2000) sea = "larimar";
            else if (centerZ <= 2000) sea = "salmoura";
            else if (centerZ <= 13000) sea = "heliotropio";
            else sea = "selenio";

            int[] weights = PER_SEA.get(sea);
            if (weights == null) {
                // If sea not directly mapped, check if any biome in PER_BIOME matches
                for (Map.Entry<String, int[]> e : PER_BIOME.entrySet()) {
                    if (e.getKey().toLowerCase().contains(sea)) {
                        weights = e.getValue();
                        break;
                    }
                }
            }

            if (weights == null) {
                return pickShapeIndex(rand);
            }

            int total = 0;
            for (int w : weights) total += w;
            if (total <= 0) return 0;
            int pick = (int)(rand * total);
            int cumul = 0;
            for (int i = 0; i < weights.length; i++) {
                cumul += weights[i];
                if (pick < cumul) return i;
            }
            return 0;
        }

        /**
         * Picks a shape index (0-5) using the blended average of all biome shape configs.
         * @param rand a [0.0, 1.0) deterministic random derived from the island seed
         */
        public static int pickShapeIndex(double rand) {
            ensureLoaded();
            int[] weights;
            if (PER_BIOME.isEmpty()) {
                weights = globalWeights;
            } else {
                weights = new int[6];
                java.util.Set<String> seen = new java.util.HashSet<>();
                for (Map.Entry<String, int[]> e : PER_BIOME.entrySet()) {
                    String key = e.getKey().replace("tpirateswg:", "");
                    if (seen.add(key)) {
                        int[] bw = e.getValue();
                        for (int i = 0; i < 6; i++) weights[i] += bw[i];
                    }
                }
                int n = Math.max(1, seen.size());
                for (int i = 0; i < 6; i++) weights[i] /= n;
            }
            int total = 0;
            for (int w : weights) total += w;
            if (total <= 0) return 0;
            int pick = (int)(rand * total);
            int cumul = 0;
            for (int i = 0; i < weights.length; i++) {
                cumul += weights[i];
                if (pick < cumul) return i;
            }
            return 0;
        }

        private static File resolveBiomeDir() {
            File src = new File("src/main/resources/data/tpirateswg/worldgen/biome");
            if (src.exists()) return src;
            File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
            if (runParent != null) {
                File c = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/biome");
                if (c.exists()) return c;
            }
            File runBiomes = new File(FMLPaths.GAMEDIR.get().toFile(), "worldgen/biome");
            if (runBiomes.exists()) return runBiomes;
            return null;
        }
    }

    // ====================================================================
    // ISLAND DATA
    // ====================================================================
    public static class IslandData {
        public final int cx, cz;
        public final int centerX, centerZ;
        public final int islandRadius, islandDiameter;
        public final boolean isSmall, isStar;
        public final int templateType;
        public final double phase1, phase2;
        public final int freq1, freq2;
        public final double biomeFactor;
        public final double hillMultiplier;

        public final boolean isValid;
        public final double biomeSeed;

        public IslandData(int cx, int cz) {
            this.cx = cx;
            this.cz = cz;

            long cellSeed = ((long) cx * 341873128712L + (long) cz * 132897987541L) ^ 0x5DEECE66DL;
            Random rand = new Random(cellSeed);
            this.biomeSeed = rand.nextDouble();

            int offsetX = (int)(CELL_SIZE * 0.2) + rand.nextInt((int)(CELL_SIZE * 0.6));
            int offsetZ = (int)(CELL_SIZE * 0.2) + rand.nextInt((int)(CELL_SIZE * 0.6));
            this.centerX = cx * CELL_SIZE + offsetX;
            this.centerZ = cz * CELL_SIZE + offsetZ;

            // ====================================================================
            // DUAL-GRID SYSTEM (2250 vs 1500 Spacing)
            // ====================================================================
            boolean isOuter = this.centerZ < -2000 || this.centerZ > 2000;
            boolean validGrid = true;

            // Outer Seas: Only spawn on every 3rd cell (750 * 3 = 2250 grid)
            if (isOuter && (Math.abs(cx) % 3 != 0 || Math.abs(cz) % 3 != 0)) validGrid = false;
            // Brine Tear: Only spawn on every 2nd cell (750 * 2 = 1500 grid)
            if (!isOuter && (Math.abs(cx) % 2 != 0 || Math.abs(cz) % 2 != 0)) validGrid = false;

            // Radius limits (Outer: Max 800 diameter | Brine: Max 500 diameter)
            this.islandDiameter = isOuter ? (400 + rand.nextInt(401)) : (250 + rand.nextInt(251));
            this.islandRadius = islandDiameter / 2;
            this.isSmall = islandDiameter < 350;

            this.biomeFactor = 1.7 + rand.nextDouble() * 0.8;
            this.hillMultiplier = rand.nextFloat() < 0.4f ? (0.15 + rand.nextDouble() * 0.25) : (0.6 + rand.nextDouble() * 0.6);

            // ====================================================================
            // SHAPE DISTRIBUTION — driven by sea/biome JSON config
            // ====================================================================
            double shapeRand = rand.nextDouble(); // deterministic per-island
            int shapeIdx = IslandShapeRegistry.pickShapeForSea(this.centerZ, shapeRand);
            // 5 = star, otherwise map to templateType 0-4
            this.isStar = (shapeIdx == 5);
            this.templateType = this.isStar ? 0 : shapeIdx; // 0=round,1=trilobe,2=pentagon,3=hexagon,4=atoll

            this.phase1 = rand.nextDouble() * Math.PI * 2;
            this.phase2 = rand.nextDouble() * Math.PI * 2;
            this.freq1 = 3 + rand.nextInt(4);
            this.freq2 = 6 + rand.nextInt(5);

            // ====================================================================
            // FRONTIER PROTECTION (Expanded to +/- 15000)
            // ====================================================================
            int seaMinZ, seaMaxZ;
            if (this.centerZ < -13000) { seaMinZ = -15000; seaMaxZ = -13000; }
            else if (this.centerZ < -2000) { seaMinZ = -13000; seaMaxZ = -2000; }
            else if (this.centerZ <= 2000) { seaMinZ = -2000; seaMaxZ = 2000; }
            else if (this.centerZ <= 13000) { seaMinZ = 2000; seaMaxZ = 13000; }
            else { seaMinZ = 13000; seaMaxZ = 15000; }

            int maxReach = (int) (this.islandRadius * this.biomeFactor) + 50;

            if (this.centerZ - maxReach < seaMinZ || this.centerZ + maxReach > seaMaxZ ||
                    Math.abs(this.centerX) + maxReach > 15000) {
                validGrid = false;
            }

            this.isValid = validGrid;
        }

        public double getAdjustedDistance(int x, int z) {
            double deltaX = x - this.centerX;
            double deltaZ = z - this.centerZ;
            double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            double angle = Math.atan2(deltaZ, deltaX);

            double proceduralWave = Math.sin(angle * freq1 + phase1) * (islandRadius * 0.04) +
                    Math.cos(angle * freq2 + phase2) * (islandRadius * 0.03);

            double baseWave = 0;
            if (isStar) {
                baseWave = Math.sin(angle * 8.0) * (islandRadius * 0.48);
            } else {
                if (templateType == 1) {
                    // trilobe
                    baseWave = Math.sin(angle * 3.0 + phase1) * (islandRadius * 0.12);
                } else if (templateType == 2) {
                    // pentagon
                    baseWave = Math.sin(angle * 5.0 + phase2) * (islandRadius * 0.15);
                } else if (templateType == 3) {
                    // hexagon
                    baseWave = Math.cos(angle * 6.0 + phase1) * (islandRadius * 0.09);
                } else if (templateType == 4) {
                    // atoll / donut — ring shape: subtract center
                    double ringFactor = Math.abs(distance - islandRadius * 0.55);
                    return ringFactor + Math.abs(proceduralWave);
                }
            }
            return distance - (baseWave + proceduralWave);
        }

        public boolean isInsideDemarcation(int x, int z, double bufferBlocks) {
            if (!this.isValid) return false;
            return getAdjustedDistance(x, z) < (this.islandRadius + bufferBlocks);
        }
    }
}

