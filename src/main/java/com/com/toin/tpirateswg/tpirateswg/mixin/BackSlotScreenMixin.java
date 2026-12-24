package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O espaco das costas do Arsenal nao existe neste pacote: nao aparece, nao recebe clique e nao tem atalho. */
@Pseudo
@Mixin(targets = "com.moonfazer.arsenal.client.BackSlotClientEvents", remap = false)
public class BackSlotScreenMixin {
    @Inject(method = {"onClientTick", "onScreenRender", "onMousePressed"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$none(CallbackInfo ci) { ci.cancel(); }
}
