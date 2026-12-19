package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MockChunkGenerator extends ChunkGenerator {

    private final ChunkGenerator delegate;
    private final BiomeSource proxyBiomeSource;
    private final int fakeSurfaceHeight;

    public MockChunkGenerator(ChunkGenerator delegate, Holder<Biome> fakeBiome, int fakeSurfaceHeight) {
        super(new FixedBiomeSource(fakeBiome));
        this.delegate = delegate;
        this.proxyBiomeSource = new FixedBiomeSource(fakeBiome);
        this.fakeSurfaceHeight = fakeSurfaceHeight;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return null; // Wont be serialized
    }

    @Override
    public void applyCarvers(net.minecraft.server.level.WorldGenRegion pLevel, long pSeed, RandomState pRandom, BiomeManager pBiomeManager, StructureManager pStructureManager, ChunkAccess pChunk, GenerationStep.Carving pStep) {}

    @Override
    public void buildSurface(net.minecraft.server.level.WorldGenRegion pLevel, StructureManager pStructureManager, RandomState pRandom, ChunkAccess pChunk) {}

    @Override
    public void spawnOriginalMobs(net.minecraft.server.level.WorldGenRegion pLevel) {}

    @Override
    public int getGenDepth() {
        return delegate.getGenDepth();
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender pBlender, RandomState pRandom, StructureManager pStructureManager, ChunkAccess pChunk) {
        return CompletableFuture.completedFuture(pChunk);
    }

    @Override
    public int getSeaLevel() {
        return delegate.getSeaLevel();
    }

    @Override
    public int getMinY() {
        return delegate.getMinY();
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        if (fakeSurfaceHeight > 0) {
            return fakeSurfaceHeight;
        }
        return delegate.getBaseHeight(x, z, type, level, random);
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return delegate.getBaseColumn(x, z, level, random);
    }

    @Override
    public void addDebugScreenInfo(List<String> list, RandomState random, BlockPos pos) {}
}
