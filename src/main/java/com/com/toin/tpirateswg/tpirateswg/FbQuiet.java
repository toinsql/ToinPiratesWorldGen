package com.com.toin.tpirateswg.tpirateswg;

/** Quando a tela e da historia, o resto dos avisos espera. */
public final class FbQuiet {
    private FbQuiet() {}
    public static boolean scene() { return FbScene.active() || FbKingsClient.on(); }
    public static boolean bar() { return scene() || FbDivineHud.on(); }
}
