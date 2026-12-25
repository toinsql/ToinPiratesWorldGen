package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import foundry.veil.api.client.render.post.PostPipeline;
import foundry.veil.api.client.render.post.PostProcessingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Depois da mao, o Veil copiava a profundidade dela para a imagem do jogo numa passada de tela inteira, em todo quadro.
 * So um efeito de tela dele le essa profundidade; sem nenhum ligado, a passada nao muda um pixel.
 */
@Pseudo @Mixin(targets = "foundry.veil.impl.client.render.pipeline.VeilFirstPersonRenderer", remap = false)
public class HandDepthMixin {
    @WrapWithCondition(method = "unbind", at = @At(value = "INVOKE", target = "Lfoundry/veil/api/client/render/post/PostProcessingManager;runPipeline(Lfoundry/veil/api/client/render/post/PostPipeline;Z)V"), require = 0)
    private static boolean tpirateswg$needed(PostProcessingManager all, PostPipeline hand, boolean resolve) { return com.com.toin.tpirateswg.tpirateswg.FbPace.passes || !all.getActivePipelines().isEmpty(); }
}
