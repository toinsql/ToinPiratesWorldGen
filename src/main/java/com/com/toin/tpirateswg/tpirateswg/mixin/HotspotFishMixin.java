package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPace;
import com.com.toin.tpirateswg.tpirateswg.FbRelief;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** O ponto de pesca desenha ate quatro peixes inteiros so para servirem de sombra debaixo d'agua. Sem folga nenhuma, uma sombra basta; no conjunto mais leve ficam so os aneis na agua. */
@Pseudo @Mixin(targets = "br.com.toin.reelandripple.client.render.FishingHotspotRenderer", remap = false)
public abstract class HotspotFishMixin {
    @WrapOperation(method = "render(Lbr/com/toin/reelandripple/entity/FishingHotspotEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I", ordinal = 0), require = 0)
    private int tpirateswg$few(int a, int b, Operation<Integer> original) { int n = original.call(a, b); return FbRelief.bare() ? 0 : FbPace.level() >= FbPace.TOP ? Math.min(n, 1) : n; }
}
