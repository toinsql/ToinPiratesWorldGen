package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O pano das velas anda 60 passos por segundo. Sem folga, o passo do quadro que ja tem tique fica para o quadro seguinte, e quadro longo nao cobra os passos atrasados todos de uma vez. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.navigation.CanvasMesh", remap = false)
public abstract class SailRestMixin {
    @Shadow private double last;

    @Inject(method = "simulate", at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$rest(double now, int n, double a, double b, double c, double d, double e, double f, int g, byte[] h, double i, double j, double k, double l, double m, CallbackInfo ci) {
        if (FbPace.level() == 0 || !Double.isFinite(last) || now < last || now - last >= .5) return;
        if (FbPace.heavy() && now - last < .06) { ci.cancel(); return; }
        double most = FbPace.level() > 2 ? .0345 : .055;
        if (now - last > most) last = now - most;
    }
}
