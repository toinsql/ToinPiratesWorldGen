package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbTune;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A malha do mar perguntava a luz de milhares de pontos a cada quadro. A resposta vale por quatro a sete tiques, com a troca espalhada entre os pontos. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.client.OceanRenderer", remap = false)
public class SeaLightMixin {
    @Unique private static final int tpirateswg$N = 1 << 15;
    @Unique private static final long[] tpirateswg$key = new long[tpirateswg$N];
    @Unique private static final int[] tpirateswg$until = new int[tpirateswg$N], tpirateswg$value = new int[tpirateswg$N];
    @Unique private static Object tpirateswg$level;

    @Unique private static int tpirateswg$slot(long k) { k *= 0x9E3779B97F4A7C15L; return (int) (k >>> 49); }
    @Unique private static long tpirateswg$at(double x, double z, float y, int sea) {
        return ((long) Math.floor(x) & 0x3FFFFFF) << 38 | ((long) Math.floor(z) & 0x3FFFFFF) << 12 | Math.max((int) Math.ceil(y + .25f), sea) + 1024 & 0xFFF;
    }

    @Inject(method = "sampleWaterLight", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$read(ClientLevel level, double x, double z, float y, int sea, CallbackInfoReturnable<Integer> cir) {
        if (!FbTune.light) return;
        if (tpirateswg$level != level) { tpirateswg$level = level; java.util.Arrays.fill(tpirateswg$until, 0); }
        long k = tpirateswg$at(x, z, y, sea); int i = tpirateswg$slot(k), left = tpirateswg$until[i] - (int) level.getGameTime();
        if (tpirateswg$key[i] == k && left > 0 && left < 9) cir.setReturnValue(tpirateswg$value[i]);
    }

    @Inject(method = "sampleWaterLight", at = @At("RETURN"), require = 0)
    private static void tpirateswg$keep(ClientLevel level, double x, double z, float y, int sea, CallbackInfoReturnable<Integer> cir) {
        if (!FbTune.light) return;
        long k = tpirateswg$at(x, z, y, sea); int i = tpirateswg$slot(k);
        tpirateswg$key[i] = k; tpirateswg$value[i] = cir.getReturnValue(); tpirateswg$until[i] = (int) level.getGameTime() + 4 + (int) ((k >>> 12 ^ k >>> 38) & 3);
    }
}
