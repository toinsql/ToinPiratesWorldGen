package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.server.level.ServerLevel;

public final class ShipSurfaceHelper {
    private ShipSurfaceHelper() {
    }

    public static double resolveOverworldSurfaceY(ServerLevel overworld, double x, double z) {
        var chunks = overworld.getChunkSource();
        var generator = chunks.getGenerator();
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        int surfaceHeight = generator instanceof PiratesChunkGenerator
                ? PiratesChunkGenerator.getIslandHeight(blockX, blockZ)
                : generator.getBaseHeight(blockX, blockZ,
                        net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                        overworld, chunks.randomState()) - 1;
        double minimumArrivalY = generator instanceof PiratesChunkGenerator
                ? Config.SABLE_OVERWORLD_MIN_ARRIVAL_Y.get() : generator.getSeaLevel();
        double targetY = Math.max(minimumArrivalY, surfaceHeight + 1.0d);

        int minBuildHeight = overworld.getMinBuildHeight();
        int maxBuildHeight = overworld.getMaxBuildHeight() - 1;
        return Math.min(Math.max(targetY, minBuildHeight), maxBuildHeight);
    }
}
