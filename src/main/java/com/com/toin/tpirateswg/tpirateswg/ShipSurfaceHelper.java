package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.server.level.ServerLevel;

public final class ShipSurfaceHelper {
    private ShipSurfaceHelper() {
    }

    public static double resolveOverworldSurfaceY(ServerLevel overworld, double x, double z) {
        int surfaceHeight = PiratesChunkGenerator.getIslandHeight((int) Math.floor(x), (int) Math.floor(z));
        double minimumArrivalY = Config.SABLE_OVERWORLD_MIN_ARRIVAL_Y.get();
        double targetY = Math.max(minimumArrivalY, surfaceHeight + 1.0d);

        int minBuildHeight = overworld.getMinBuildHeight();
        int maxBuildHeight = overworld.getMaxBuildHeight() - 1;
        return Math.min(Math.max(targetY, minBuildHeight), maxBuildHeight);
    }
}
