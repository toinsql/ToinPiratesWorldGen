package com.com.toin.tpirateswg.tpirateswg;

/** Ponte publica entre o Iris e a vista ao longe. */
public final class SmpLodFar {
    static boolean pushed;

    private SmpLodFar() {}

    public static int push(int far) {
        pushed = true;
        return SmpLodClient.active() ? (int) Math.max(far, far + (Math.max(640, far * 1.6f) - far) * SmpLodClient.clarity()) : far;
    }
}
