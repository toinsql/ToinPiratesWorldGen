package com.com.toin.tpirateswg.tpirateswg;

/** Ligado so enquanto a fisica dos navios calcula. So o tique do servidor le e escreve. */
public final class FbStep {
    public static boolean inside;
    private static boolean told;
    private FbStep() {}

    public static void missing(int x, int z) {
        if (told) return;
        told = true;
        com.mojang.logging.LogUtils.getLogger().info("Batida de navio perguntou pelo pedaco ausente {} {}: respondido vazio", x, z);
    }
}
