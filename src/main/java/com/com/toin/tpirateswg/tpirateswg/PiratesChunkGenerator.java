package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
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
import java.util.List;
import java.util.Random;

public class PiratesChunkGenerator extends ChunkGenerator {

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

        for (int x = 0; x < 16; x++) {
            int realX = startX + x;
            for (int z = 0; z < 16; z++) {
                int realZ = startZ + z;

                int surfaceHeight = getIslandHeight(realX, realZ);
                boolean baseIsOcean = surfaceHeight < 191;
                double caveMask = Math.sin(realX * 0.015) + Math.cos(realZ * 0.015);

                double noiseX = Math.sin(realX * 0.04) + Math.sin(realX * 0.015 + 2.0);
                double noiseZ = Math.cos(realZ * 0.04) + Math.cos(realZ * 0.015 + 1.0);
                int naturalFloor = 151 + (int) ((noiseX + noiseZ) * 2.2 * 1.2);

                for (int y = getMinY(); y <= 800; y++) {
                    BlockPos pos = new BlockPos(x, y, z);

                    if (y >= 641) {
                        chunk.setBlockState(pos, air, false);
                        continue;
                    }

                    if (y <= 15) {
                        if (y == getMinY()) chunk.setBlockState(pos, bedrock, false);
                        else chunk.setBlockState(pos, air, false);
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
                        isOcean = effectiveSurface < 191;
                    }

                    if (y <= effectiveSurface || archState != 0) {
                        boolean isCave = false;

                        if (archState == 0) {
                            if (y > 25 && y < effectiveSurface - 5 && caveMask > 0.0 && y <= 450) {
                                int idx = y - getMinY();
                                double tunnel = sinX[x] * cosY[idx] + sinY[idx] * cosZ[z] + sinZ[z] * cosX[x];
                                if (Math.abs(tunnel) < 0.15) isCave = true;
                            }

                            if (hasEntrance && !isOcean && y <= effectiveSurface && y > 191 && y <= 450) {
                                double currentHoleX = entX + (effectiveSurface - y) * driftX;
                                double currentHoleZ = entZ + (effectiveSurface - y) * driftZ;
                                double distSq = (x - currentHoleX) * (x - currentHoleX) + (z - currentHoleZ) * (z - currentHoleZ);
                                if (distSq < 3.5) isCave = true;
                            }
                        }

                        if (archState == 1) {
                            chunk.setBlockState(pos, y <= 191 ? water : air, false);
                        } else if (archState == 2) {
                            chunk.setBlockState(pos, cobble, false);
                        } else if (isCave) {
                            if (y < 40) chunk.setBlockState(pos, lava, false);
                            else if (isOcean && y <= 191) chunk.setBlockState(pos, water, false);
                            else chunk.setBlockState(pos, air, false);
                        } else {
                            if (effectiveSurface >= 191) {
                                if (y == effectiveSurface) chunk.setBlockState(pos, effectiveSurface <= 193 ? sand : grass, false);
                                else if (y > effectiveSurface - 4) chunk.setBlockState(pos, effectiveSurface <= 193 ? sand : dirt, false);
                                else chunk.setBlockState(pos, stone, false);
                            } else {
                                chunk.setBlockState(pos, y == effectiveSurface ? sand : stone, false);
                            }
                        }
                    } else if (y <= 191) {
                        chunk.setBlockState(pos, water, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }
            }
        }

        return CompletableFuture.completedFuture(chunk);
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
        boolean isStructureCall = false;
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (element.getClassName().contains("Structure") || element.getClassName().contains("Jigsaw")) {
                isStructureCall = true; break;
            }
        }
        if (isStructureCall && surface < 191) return 191 - 30;
        return surface;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        int height = getIslandHeight(x, z);
        BlockState[] states = new BlockState[Math.max(height, 191) - getMinY()];
        for (int i = 0; i < states.length; i++) {
            int y = getMinY() + i;
            states[i] = y <= height ? Blocks.STONE.defaultBlockState() : Blocks.WATER.defaultBlockState();
        }
        return new NoiseColumn(getMinY(), states);
    }

    @Override
    public int getGenDepth() { return 864; }

    @Override
    public int getSeaLevel() { return 191; }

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
            wallHeight = 191 + (int)(factor * 150);
        } else if (distToSouthWall < wallWidth) {
            double factor = Math.cos((distToSouthWall / wallWidth) * (Math.PI / 2));
            wallHeight = 191 + (int)(factor * 150);
        }

        double distToXEdge = 15000 - Math.abs(realX);
        double distToZEdge = 15000 - Math.abs(realZ);
        double edgeWidth = 150.0;

        if (distToXEdge < edgeWidth) {
            double factor = 1.0 - Math.max(0, distToXEdge / edgeWidth);
            wallHeight = Math.max(wallHeight, 191 + (int)(Math.pow(factor, 2) * 250));
        }
        if (distToZEdge < edgeWidth) {
            double factor = 1.0 - Math.max(0, distToZEdge / edgeWidth);
            wallHeight = Math.max(wallHeight, 191 + (int)(Math.pow(factor, 2) * 250));
        }

        int islandHeight = 0;
        for (int cx = currentCellX - 2; cx <= currentCellX + 2; cx++) {
            for (int cz = currentCellZ - 2; cz <= currentCellZ + 2; cz++) {
                IslandMath.IslandData island = new IslandMath.IslandData(cx, cz);
                if (!island.isValid) continue;

                double adjustedDistance = island.getAdjustedDistance(realX, realZ);

                if (adjustedDistance < island.islandRadius) {
                    double factor = 1.0 - (adjustedDistance / island.islandRadius);
                    double maxHillHeight = (island.isSmall ? 25.0 : 55.0) * island.hillMultiplier;
                    double hillHeight = Math.sin(factor * Math.PI / 2) * maxHillHeight;
                    islandHeight = 191 + (int) hillHeight + (int) (terrainNoise * factor);
                }
                else if (adjustedDistance - island.islandRadius < 45.0) {
                    double slopeFactor = 1.0 - ((adjustedDistance - island.islandRadius) / 45.0);
                    islandHeight = baseHeight + (int) (slopeFactor * (191 - baseHeight));
                }
            }
        }
        return Math.max(Math.max(baseHeight, islandHeight), wallHeight);
    }
}