package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbTake;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.DeltaTracker$Timer")
public abstract class TakeClockMixin {
    @Shadow private float deltaTicks;
    @Shadow private float deltaTickResidual;

    @Inject(method = "advanceGameTime", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$film(long ms, CallbackInfoReturnable<Integer> ci) {
        float step = FbTake.step();
        if (step < 0) return;
        deltaTicks = step; deltaTickResidual += step;
        int n = (int) deltaTickResidual; deltaTickResidual -= n;
        if (n > 0) FbTake.ticking(n);
        ci.setReturnValue(n);
    }
}
