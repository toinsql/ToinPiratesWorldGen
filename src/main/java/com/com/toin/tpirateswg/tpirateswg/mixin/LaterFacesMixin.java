package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O FerriteCore procurava cada face entre todas as ja feitas, com uma trava, no meio da montagem dos modelos. O FbShare faz essa divisao depois da
 * carga, fora do caminho e por inteiro (a face toda, e nao so os pontos), entao aqui ela so atrasava a abertura.
 */
@Pseudo @Mixin(targets = "malte0811.ferritecore.impl.Deduplicator", remap = false)
public class LaterFacesMixin {
    @Inject(method = "deduplicate", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$later(CallbackInfo ci) { ci.cancel(); }
}
