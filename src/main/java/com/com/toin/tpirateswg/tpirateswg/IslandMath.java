package com.com.toin.tpirateswg.tpirateswg;

import java.util.Random;

public class IslandMath {
    // A base resolution of 750 allows us to perfectly scale to 1500 and 2250 grids!
    public static final int CELL_SIZE = 750;

    public static class IslandData {
        public final int cx, cz;
        public final int centerX, centerZ;
        public final int islandRadius;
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
            int islandDiameter = isOuter ? (400 + rand.nextInt(401)) : (250 + rand.nextInt(251));
            this.islandRadius = islandDiameter / 2;
            this.isSmall = islandDiameter < 350;

            this.biomeFactor = 1.7 + rand.nextDouble() * 0.8;
            this.hillMultiplier = rand.nextFloat() < 0.4f ? (0.15 + rand.nextDouble() * 0.25) : (0.6 + rand.nextDouble() * 0.6);

            this.isStar = rand.nextFloat() < 0.10f;
            this.templateType = rand.nextInt(4);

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
                    baseWave = Math.sin(angle * 3.0 + phase1) * (islandRadius * 0.12);
                } else if (templateType == 2) {
                    baseWave = Math.sin(angle * 5.0 + phase2) * (islandRadius * 0.15);
                } else if (templateType == 3) {
                    baseWave = Math.cos(angle * 6.0 + phase1) * (islandRadius * 0.09);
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