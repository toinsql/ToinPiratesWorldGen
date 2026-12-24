package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O servidor tambem recusa guardar item nas costas pelo Arsenal. */
@Pseudo
@Mixin(targets = "com.moonfazer.arsenal.backslot.BackSlot", remap = false)
public class BackSlotMixin {
    @Inject(method = {"clickInventorySlot", "quickSwapSelected"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$none(CallbackInfo ci) { ci.cancel(); }
}
