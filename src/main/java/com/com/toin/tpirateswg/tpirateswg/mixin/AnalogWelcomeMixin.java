package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O FLOODBORN ja baixa o que o radio precisa sozinho: a tela de pergunta nao aparece. */
@Pseudo
@Mixin(targets = "com.palm1.analoglib.client.gui.WelcomeScreenHelper", remap = false)
public class AnalogWelcomeMixin {
    @Inject(method = {"checkAndShowOnTick", "checkAndShowOnScreen"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$quiet(CallbackInfo ci) { ci.cancel(); }
}
