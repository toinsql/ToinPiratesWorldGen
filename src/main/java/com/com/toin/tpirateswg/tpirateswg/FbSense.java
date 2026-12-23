package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.nbt.IntArrayTag;
import net.minecraft.server.level.ServerPlayer;

/** O navegador le o ceu: o tempo das proximas horas onde ele esta. */
final class FbSense {
    static final int STEPS = 12, EVERY = 1000;

    private FbSense() {}

    /** 0 limpo, 1 nublado/nevoeiro, 2 chuva, 3 tempestade. Vazio para quem nao e navegador. */
    static IntArrayTag forecast(ServerPlayer p) {
        if (!FbPerson.is(p, FbPerson.Role.NAVEGADOR) || !SmpClimate.rules(p.level())) return new IntArrayTag(new int[0]);
        var out = new int[STEPS];
        for (int i = 0; i < STEPS; i++) {
            long t = p.level().getGameTime() + (long) i * EVERY, day = p.level().getDayTime() + (long) i * EVERY;
            var s = SmpClimate.SERVER;
            out[i] = s.thunder(p.getX(), p.getZ(), t) > .5f ? 3 : s.rain(p.getX(), p.getZ(), t) > .4f ? 2 : s.fog(p.getX(), p.getZ(), t, day) > .4f ? 1 : 0;
        }
        return new IntArrayTag(out);
    }
}
