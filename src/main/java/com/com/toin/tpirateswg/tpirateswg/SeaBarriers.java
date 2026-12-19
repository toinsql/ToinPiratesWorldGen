package com.com.toin.tpirateswg.tpirateswg;

final class SeaBarriers {
    static final int NORTH = -2000;
    static final int SOUTH = 2000;
    static final int HALF_WIDTH = 75;
    static final int COAST_CLEARANCE = 40;
    static final int PASSAGE_HALF_WIDTH = 45;
    static final int ARCH_HALF_WIDTH = 50;
    static final int HEIGHT = 150;
    static final int PASSAGE_DEPTH = 28;

    private SeaBarriers() {}

    static int distance(int z, int boundary) {
        return Math.abs(Math.abs(z) - boundary);
    }

    static boolean contains(int z, int boundary) {
        return distance(z, boundary) < HALF_WIDTH;
    }

    static boolean passage(int x) {
        return x >= -PASSAGE_HALF_WIDTH && x <= PASSAGE_HALF_WIDTH;
    }

    static double crown(int x, int seaLevel) {
        return seaLevel + 79 + Math.sqrt(ARCH_HALF_WIDTH * ARCH_HALF_WIDTH - x * x);
    }

    static int top(int z, int seaLevel, int boundary) {
        return seaLevel + (int) (HEIGHT * Math.cos(distance(z, boundary) * Math.PI / (2 * HALF_WIDTH)));
    }
}
