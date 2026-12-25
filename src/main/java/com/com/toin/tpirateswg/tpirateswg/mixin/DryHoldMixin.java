package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Porao seco nao tem agua para desenhar: o casco inteiro era percorrido bloco a bloco em todo quadro para concluir isso. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.client.FloodRenderer", remap = false)
public class DryHoldMixin {
    @Inject(method = "renderShip", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$dry(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) float[] shown) {
        for (float f : shown) if (f > 0) return;
        cir.setReturnValue(false);
    }
}
