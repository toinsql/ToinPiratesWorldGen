package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionSpecialEffects.class)
public class OverworldEffectsMixin {
    
    @Inject(method = "getCloudHeight", at = @At("HEAD"), cancellable = true)
    public void onGetCloudHeight(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof DimensionSpecialEffects.OverworldEffects) {
            cir.setReturnValue(Float.NaN);
        }
    }
}
