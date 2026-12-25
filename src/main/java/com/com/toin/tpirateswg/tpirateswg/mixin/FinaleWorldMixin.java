package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbQuiet;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Enquanto a cena final gravada cobre a tela, o mundo por tras nao e desenhado: e o momento mais leve do jogo. */
@Mixin(GameRenderer.class)
public abstract class FinaleWorldMixin {
    @Inject(method = "renderLevel", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$rest(DeltaTracker time, CallbackInfo ci) { if (FbQuiet.covered()) ci.cancel(); }
}
