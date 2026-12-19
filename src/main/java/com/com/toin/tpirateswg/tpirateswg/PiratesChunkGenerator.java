package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.LevelHeightAccessor;
import java.util.concurrent.CompletableFuture;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PiratesChunkGenerator extends ChunkGenerator {

    // Pre-computed list of custom Jigsaw structure entries for applyBiomeDecoration.
    // Rebuilt lazily on first decoration call; reset to null when structures reload.
    private static volatile List<java.util.Map.Entry<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure>, net.minecraft.world.level.levelgen.structure.Structure>> cachedCustomJigsawEntries = null;

    public static void invalidateCustomJigsawCache() {
        cachedCustomJigsawEntries = null;
    }

    public static final MapCodec<PiratesChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, PiratesChunkGenerator::new)
    );

    public PiratesChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public static int getArchState(int realX, int realY, int realZ) {
        double distZ1 = Math.abs(realZ - (-2000));
        double distZ2 = Math.abs(realZ - 2000);
        double deltaX = Math.abs(realX);

        double wallWidth = 75.0;

        if (distZ1 < wallWidth && deltaX <= 50.0) {
            double archHeight = 271.0 + Math.sqrt(2500.0 - deltaX * deltaX);
            if (realY < archHeight) {
                if (deltaX > 45) return 2;
                return 1;
            }
            if (realY >= archHeight && realY < archHeight + 6) return 2;
        }
        else if (distZ2 < wallWidth && deltaX <= 50.0) {
            double archHeight = 271.0 + Math.sqrt(2500.0 - deltaX * deltaX);
            if (realY < archHeight) {
                if (deltaX > 45) return 2;
                return 1;
            }
            if (realY >= archHeight && realY < archHeight + 6) return 2;
        }
        return 0;
    }

    private static boolean isArchPotential(int realX, int realZ) {
        double deltaX = Math.abs(realX);
        double distZ1 = Math.abs(realZ - (-2000));
        double distZ2 = Math.abs(realZ - 2000);
        double wallWidth = 75.0;
        return deltaX <= 50.0 && (distZ1 < wallWidth || distZ2 < wallWidth);
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int startX = chunkPos.getMinBlockX();
        int startZ = chunkPos.getMinBlockZ();

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState sand = Blocks.SAND.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState lava = Blocks.LAVA.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();

        Random chunkRand = new Random(chunkPos.toLong());

        double[] sinX = new double[16]; double[] cosX = new double[16];
        double[] sinZ = new double[16]; double[] cosZ = new double[16];
        for (int i = 0; i < 16; i++) {
            sinX[i] = Math.sin((startX + i) * 0.05);
            cosX[i] = Math.cos((startX + i) * 0.05);
            sinZ[i] = Math.sin((startZ + i) * 0.05);
            cosZ[i] = Math.cos((startZ + i) * 0.05);
        }

        double[] sinY = new double[865]; double[] cosY = new double[865];
        for (int y = getMinY(); y <= 800; y++) {
            int idx = y - getMinY();
            sinY[idx] = Math.sin(y * 0.05);
            cosY[idx] = Math.cos(y * 0.05);
        }

        boolean hasEntrance = chunkRand.nextDouble() < 0.15;
        double entX = chunkRand.nextInt(16);
        double entZ = chunkRand.nextInt(16);
        double driftX = (chunkRand.nextDouble() - 0.5) * 0.6;
        double driftZ = (chunkRand.nextDouble() - 0.5) * 0.6;

        // Pre-cache island data for this chunk so getIslandHeight reuses immutable data
        // instead of allocating 25 IslandData objects for every single column.
        int minCellX = Math.floorDiv(startX, IslandMath.CELL_SIZE) - 2;
        int maxCellX = Math.floorDiv(startX + 15, IslandMath.CELL_SIZE) + 2;
        int minCellZ = Math.floorDiv(startZ, IslandMath.CELL_SIZE) - 2;
        int maxCellZ = Math.floorDiv(startZ + 15, IslandMath.CELL_SIZE) + 2;
        for (int cx = minCellX; cx <= maxCellX; cx++) {
            for (int cz = minCellZ; cz <= maxCellZ; cz++) {
                IslandMath.getCachedIslandData(cx, cz);
            }
        }

        // Cache per-column biome surface to avoid 256 map lookups per chunk.
        // We sample biome at surface Y — this is identical to what the original loop did.
        @SuppressWarnings("unchecked")
        CustomBiomeSurfaceHelper.BiomeSurface[] surfaceCache = new CustomBiomeSurfaceHelper.BiomeSurface[256];

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = 0; x < 16; x++) {
            int realX = startX + x;
            for (int z = 0; z < 16; z++) {
                int realZ = startZ + z;

                int surfaceHeight = getIslandHeight(realX, realZ);
                boolean baseIsOcean = surfaceHeight <= 192;
                double caveMask = Math.sin(realX * 0.015) + Math.cos(realZ * 0.015);

                double noiseX = Math.sin(realX * 0.04) + Math.sin(realX * 0.015 + 2.0);
                double noiseZ = Math.cos(realZ * 0.04) + Math.cos(realZ * 0.015 + 1.0);
                int naturalFloor = 151 + (int) ((noiseX + noiseZ) * 2.2 * 1.2);

                // Cache surface once per column — avoids 256 getSurface() map lookups per chunk.
                int cacheIdx = x * 16 + z;
                CustomBiomeSurfaceHelper.BiomeSurface surface = surfaceCache[cacheIdx];
                if (surface == null) {
                    Holder<Biome> biomeHolder = this.getBiomeSource().getNoiseBiome(realX >> 2, surfaceHeight >> 2, realZ >> 2, randomState.sampler());
                    ResourceLocation biomeLoc = biomeHolder.unwrapKey().map(k -> k.location()).orElse(null);
                    surface = CustomBiomeSurfaceHelper.getSurface(biomeLoc);
                    surfaceCache[cacheIdx] = surface;
                }

                boolean archPotential = isArchPotential(realX, realZ);
                int maxYForColumn = archPotential ? 800 : Math.min(800, Math.max(193, Math.max(surfaceHeight, naturalFloor) + 2));

                for (int y = getMinY(); y <= maxYForColumn; y++) {
                    pos.set(x, y, z);

                    if (y >= 641) {
                        // Chunk sections above 640 are already air by default — no write needed.
                        break;
                    }

                    if (y <= 15) {
                        if (y == getMinY()) chunk.setBlockState(pos, bedrock, false);
                        // y 1..15: already air by default — skip explicit air write.
                        continue;
                    }

                    if (y >= 16 && y <= 18) {
                        chunk.setBlockState(pos, bedrock, false);
                        continue;
                    }

                    int archState = getArchState(realX, y, realZ);
                    int effectiveSurface = surfaceHeight;
                    boolean isOcean = baseIsOcean;

                    if (archState != 0 && y <= naturalFloor) {
                        archState = 0;
                        effectiveSurface = naturalFloor;
                        isOcean = effectiveSurface <= 192;
                    }

                    if (y <= effectiveSurface || archState != 0) {
                        boolean isCave = false;

                        if (archState == 0) {
                            if (y > 25 && y < effectiveSurface - 5 && caveMask > 0.0 && y <= 450) {
                                int idx = y - getMinY();
                                double tunnel = sinX[x] * cosY[idx] + sinY[idx] * cosZ[z] + sinZ[z] * cosX[x];
                                if (Math.abs(tunnel) < 0.15) isCave = true;
                            }

                            if (hasEntrance && !isOcean && y <= effectiveSurface && y > 192 && y <= 450) {
                                double currentHoleX = entX + (effectiveSurface - y) * driftX;
                                double currentHoleZ = entZ + (effectiveSurface - y) * driftZ;
                                double distSq = (x - currentHoleX) * (x - currentHoleX) + (z - currentHoleZ) * (z - currentHoleZ);
                                if (distSq < 3.5) isCave = true;
                            }
                        }

                        if (archState == 1) {
                            chunk.setBlockState(pos, y <= 192 ? water : air, false);
                        } else if (archState == 2) {
                            chunk.setBlockState(pos, cobble, false);
                        } else if (isCave) {
                            if (y < 40) chunk.setBlockState(pos, lava, false);
                            else if (isOcean && y <= 192) chunk.setBlockState(pos, water, false);
                            // else: cave air above water — already air by default, skip write
                        } else {
                            if (effectiveSurface >= 193) {
                                if (y == effectiveSurface) chunk.setBlockState(pos, effectiveSurface <= 194 ? surface.underwater : surface.top, false);
                                else if (y > effectiveSurface - 4) chunk.setBlockState(pos, effectiveSurface <= 194 ? surface.underwater : surface.under, false);
                                else chunk.setBlockState(pos, surface.stone, false);
                            } else {
                                chunk.setBlockState(pos, y == effectiveSurface ? surface.underwater : surface.stone, false);
                            }
                        }
                    } else if (y <= 192) {
                        chunk.setBlockState(pos, water, false);
                    }
                    // else: y > 192 and above surface — already air by default, no write needed.
                }
                // No explicit air-fill loop above maxYForColumn: chunk sections above surface
                // are air by default, writing them is pure wasted work.
            }
        }

        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void createStructures(net.minecraft.core.RegistryAccess registryAccess, net.minecraft.world.level.chunk.ChunkGeneratorStructureState structureState, StructureManager structureManager, ChunkAccess chunk, net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templateManager) {
        // Skip vanilla/mod structure generation — PiratesWorldGen uses its own
        // static NBT placement via CustomBiomeStructureSpawner in applyBiomeDecoration.
        // Calling super here triggers expensive per-chunk Jigsaw placement from every
        // registered mod structure, causing severe worldgen lag.
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        // PERF FIX: Only run vanilla biome features (ores, trees, springs, monster rooms, etc.) for
        // island chunks. Ocean chunks (surfaceY ≤ 192) are ~90% of the world and gain nothing from
        // vanilla decoration — they have no valid terrain above sea level for features to place in.
        // Running super on every ocean chunk was the primary cause of in-game stuttering.
        int surfaceY = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, 8, 8);
        if (surfaceY > 192) {
            super.applyBiomeDecoration(level, chunk, structureManager);
        }

        registerDungeonStarts(level, chunk, false);
        CustomBiomeOreSpawner.placeCustomOres(level, chunk);
        CustomBiomeStructureSpawner.placeCustomStructures(level, chunk, structureManager);
    }

    static void registerDungeonStarts(WorldGenLevel level, ChunkAccess chunk, boolean configuredOnly) {
        var starts = chunk.getAllStarts();
        if (starts.isEmpty()) return;
        var structureReg = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        net.minecraft.resources.ResourceLocation biomeId = level.getBiome(chunk.getPos().getWorldPosition()).unwrapKey().map(k -> k.location()).orElse(null);
        for (java.util.Map.Entry<net.minecraft.world.level.levelgen.structure.Structure, net.minecraft.world.level.levelgen.structure.StructureStart> entry : starts.entrySet()) {
            net.minecraft.world.level.levelgen.structure.StructureStart start = entry.getValue();
            if (start != null && start.isValid()) {
                net.minecraft.resources.ResourceLocation id = structureReg.getKey(entry.getKey());
                if (id != null) {
                    String bossId = null;
                    String mobId = null;
                    if (biomeId != null) {
                        CustomBiomeStructureSpawner.BiomeStructureConfig cfg = CustomBiomeStructureSpawner.getConfigForStructure(biomeId, id.toString());
                        if (cfg != null) {
                            bossId = cfg.boss;
                            mobId = cfg.mobs;
                        }
                    }
                    if (!configuredOnly || (bossId != null && !bossId.isBlank()) || (mobId != null && !mobId.isBlank())) {
                        DungeonManager.registerDungeon(level.getLevel(), id.toString(), bossId, mobId, start.getBoundingBox());
                    }
                }
            }
        }
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState randomState, ChunkAccess chunk) {}

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving carving) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {}

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos) {}

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
        int surface = getIslandHeight(x, z);
        // For OCEAN_FLOOR / WORLD_SURFACE queries on underwater columns, return a sensible
        // value so structure placement doesn't try to build below sea level.
        // We no longer walk the call stack here — that caused huge GC pressure and CPU waste.
        if (surface < 192) {
            if (type == Heightmap.Types.OCEAN_FLOOR_WG || type == Heightmap.Types.OCEAN_FLOOR) {
                return surface; // actual ocean floor
            }
            // For WORLD_SURFACE queries on ocean columns, report slightly below sea level
            // so Jigsaw structures know this is water and can decide accordingly.
            return surface;
        }
        return surface;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        int height = getIslandHeight(x, z);
        BlockState[] states = new BlockState[Math.max(height, 192) - getMinY()];
        for (int i = 0; i < states.length; i++) {
            int y = getMinY() + i;
            states[i] = y <= height ? Blocks.STONE.defaultBlockState() : Blocks.WATER.defaultBlockState();
        }
        return new NoiseColumn(getMinY(), states);
    }

    @Override
    public int getGenDepth() { return 864; }

    @Override
    public int getSeaLevel() { return 192; }

    @Override
    public int getMinY() { return -64; }

    public static int getIslandHeight(int realX, int realZ) {
        int currentCellX = Math.floorDiv(realX, IslandMath.CELL_SIZE);
        int currentCellZ = Math.floorDiv(realZ, IslandMath.CELL_SIZE);

        double noiseX = Math.sin(realX * 0.04) + Math.sin(realX * 0.015 + 2.0);
        double noiseZ = Math.cos(realZ * 0.04) + Math.cos(realZ * 0.015 + 1.0);
        double terrainNoise = (noiseX + noiseZ) * 2.2;

        int baseHeight = 151 + (int) (terrainNoise * 1.2);
        int wallHeight = 0;

        double distToNorthWall = Math.abs(realZ - (-2000));
        double distToSouthWall = Math.abs(realZ - 2000);
        double wallWidth = 75.0;

        if (distToNorthWall < wallWidth) {
            double factor = Math.cos((distToNorthWall / wallWidth) * (Math.PI / 2));
            wallHeight = 192 + (int)(factor * 150);
        } else if (distToSouthWall < wallWidth) {
            double factor = Math.cos((distToSouthWall / wallWidth) * (Math.PI / 2));
            wallHeight = 192 + (int)(factor * 150);
        }

        double distToXEdge = 15000 - Math.abs(realX);
        double distToZEdge = 15000 - Math.abs(realZ);
        double edgeWidth = 150.0;

        if (distToXEdge < edgeWidth) {
            double factor = 1.0 - Math.max(0, distToXEdge / edgeWidth);
            wallHeight = Math.max(wallHeight, 192 + (int)(Math.pow(factor, 2) * 250));
        }
        if (distToZEdge < edgeWidth) {
            double factor = 1.0 - Math.max(0, distToZEdge / edgeWidth);
            wallHeight = Math.max(wallHeight, 192 + (int)(Math.pow(factor, 2) * 250));
        }

        int islandHeight = 0;
        for (int cx = currentCellX - 2; cx <= currentCellX + 2; cx++) {
            for (int cz = currentCellZ - 2; cz <= currentCellZ + 2; cz++) {
                IslandMath.IslandData island = IslandMath.getCachedIslandData(cx, cz);
                if (!island.isValid) continue;

                double adjustedDistance = island.getAdjustedDistance(realX, realZ);

                if (adjustedDistance < island.islandRadius) {
                    double factor = 1.0 - (adjustedDistance / island.islandRadius);
                    double maxHillHeight = (island.isSmall ? 25.0 : 55.0) * island.hillMultiplier;
                    double hillHeight = Math.sin(factor * Math.PI / 2) * maxHillHeight;
                    islandHeight = 192 + (int) hillHeight + (int) (terrainNoise * factor);
                }
                else if (adjustedDistance - island.islandRadius < 45.0) {
                    double slopeFactor = 1.0 - ((adjustedDistance - island.islandRadius) / 45.0);
                    islandHeight = baseHeight + (int) (slopeFactor * (192 - baseHeight));
                }
            }
        }
        return Math.max(Math.max(baseHeight, islandHeight), wallHeight);
    }
}
