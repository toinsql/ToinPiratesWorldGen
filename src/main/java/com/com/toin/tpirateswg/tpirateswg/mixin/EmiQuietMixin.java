package com.com.toin.tpirateswg.tpirateswg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O EMI monta 67 mil receitas logo depois de a pessoa entrar no mundo. Em PC de poucos nucleos isso tirava quadros do jogo: agora ele cede a vez. */
@Pseudo
@Mixin(targets = "dev.emi.emi.runtime.EmiReloadManager$ReloadWorker", remap = false)
public class EmiQuietMixin {
    @Inject(method = "run", at = @At("HEAD"))
    private void tpirateswg$last(CallbackInfo ci) { Thread.currentThread().setPriority(Thread.MIN_PRIORITY); }
}
