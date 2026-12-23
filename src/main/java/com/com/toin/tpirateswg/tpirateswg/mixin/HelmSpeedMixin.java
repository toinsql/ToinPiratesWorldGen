package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbHelm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Timoneiro no leme: o navio alcanca mais velocidade. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.navigation.SailingMath", remap = false)
public class HelmSpeedMixin {
    @Inject(method = "targetSpeed", at = @At("RETURN"), cancellable = true, require = 0)
    private static void tpirateswg$faster(double mass, double along, double across, double trim, CallbackInfoReturnable<Double> cir) {
        double k = FbHelm.speed();
        if (k != 1) cir.setReturnValue(cir.getReturnValueD() * k);
    }
}
