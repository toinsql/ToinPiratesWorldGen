package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O botao de configuracao do Create Deep Seas nao fica mais no canto do menu nem da pausa. As opcoes seguem na tela de mods. */
@Pseudo
@Mixin(targets = "com.maxenonyme.createsubmarine.submarine.client.DeepSeasMenuButton", remap = false)
public class DeepSeasButtonMixin {
    @Inject(method = "onScreenInit", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$none(CallbackInfo ci) { ci.cancel(); }
}
