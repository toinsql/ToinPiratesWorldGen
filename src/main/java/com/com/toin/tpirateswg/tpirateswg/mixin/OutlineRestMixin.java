package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O jogo cola a camada do contorno brilhante na tela inteira em todo quadro, mesmo vazia. Sem nada brilhando, ela nao entra. */
@Mixin(LevelRenderer.class)
public class OutlineRestMixin {
    @Unique private boolean tpirateswg$glow;

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void tpirateswg$none(CallbackInfo ci) { tpirateswg$glow = false; }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(F)V"))
    private void tpirateswg$some(CallbackInfo ci) { tpirateswg$glow = true; }

    @WrapWithCondition(method = "doEntityOutline", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;blitToScreen(IIZ)V"), require = 0)
    private boolean tpirateswg$needed(RenderTarget layer, int w, int h, boolean solid) { return tpirateswg$glow || com.com.toin.tpirateswg.tpirateswg.FbPace.passes; }
}
