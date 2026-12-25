package com.com.toin.tpirateswg.tpirateswg;

/** Ligado so enquanto a fisica dos navios calcula. So o tique do servidor le e escreve. */
public final class FbStep {
    public static boolean inside;
    /** Passos guardados, para o roteiro de teste provar que a guarda continua no lugar com outros mods de fisica. */
    static int guarded;
    public static void enter() { inside = true; guarded++; }
    private static boolean told;
    private FbStep() {}

    public static void missing(int x, int z) {
        if (told) return;
        told = true;
        com.mojang.logging.LogUtils.getLogger().info("Batida de navio perguntou pelo pedaco ausente {} {}: respondido vazio", x, z);
    }
}
