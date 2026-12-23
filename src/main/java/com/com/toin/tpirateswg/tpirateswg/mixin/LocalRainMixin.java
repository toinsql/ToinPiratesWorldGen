package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chove onde a frente esta, e o eclipse escurece o mundo para os monstros tambem. */
@Mixin(Level.class)
public abstract class LocalRainMixin {
    @Shadow private int skyDarken;

    @Inject(method = "isRainingAt", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$here(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        var local = SmpClimate.rainingAt((Level) (Object) this, pos);
        if (local != null) cir.setReturnValue(local);
    }

    @Inject(method = "updateSkyBrightness", at = @At("TAIL"))
    private void tpirateswg$eclipse(CallbackInfo ci) { skyDarken = Math.max(skyDarken, SmpClimate.dim((Level) (Object) this)); }
}
