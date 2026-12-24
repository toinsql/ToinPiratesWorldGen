package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Os seis planos de cada caixa ja tem comprimento um: dispensa seis raizes e vinte e quatro divisoes por corte. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.hull.HullQuadClip", remap = false)
public abstract class HullPlaneMixin {
    @Shadow @Final private double[][] planes;

    @Inject(method = "plane", at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$unit(int i, double x, double y, double z, double offset, CallbackInfo ci) {
        if (x * x + y * y + z * z != 1) return;
        var p = planes[i];
        p[0] = x; p[1] = y; p[2] = z; p[3] = offset;
        ci.cancel();
    }
}
