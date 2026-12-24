package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbQuiet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A caixa de nomes do Jade fica no mesmo lugar da barra da Divindade: some na luta e nas cenas. */
@Pseudo
@Mixin(targets = "snownee.jade.overlay.OverlayRenderer", remap = false)
abstract class QuietJadeMixin {
    @Inject(method = "shouldShow", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$quiet(CallbackInfoReturnable<Boolean> cir) { if (FbQuiet.bar() || FbQuiet.jailed()) cir.setReturnValue(false); }
}
