package com.com.toin.tpirateswg.tpirateswg;

enum LogPoseSea {
    SALMOURA(SeaBarriers.NORTH, SeaBarriers.SOUTH, 0xf6ddac, "log_pose_"),
    LARIMAR(-13000, SeaBarriers.NORTH - 1, 0x8ac9ff, "log_pose_larimar_"),
    HELIOTROPIO(SeaBarriers.SOUTH + 1, 13000, 0x87ce8e, "log_pose_heliotropio_");

    final int minZ;
    final int maxZ;
    final int labelColor;
    final String spritePrefix;

    LogPoseSea(int minZ, int maxZ, int labelColor, String spritePrefix) {
        this.minZ = minZ;
        this.maxZ = maxZ;
        this.labelColor = labelColor;
        this.spritePrefix = spritePrefix;
    }

    boolean contains(int z) {
        return z >= minZ && z <= maxZ;
    }

    int nearestZ(int z) {
        return Math.clamp(z, minZ, maxZ);
    }
}
