package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A capa pode sumir entre a conferencia e o desenho (o carregador de aparencias troca a textura em segundo plano): sem isto o jogo caia. */
@Mixin(CapeLayer.class)
public class CapeMixin {
    @Unique private static final ResourceLocation tpirateswg$NONE = ResourceLocation.fromNamespaceAndPath("tpirateswg", "textures/misc/vazio.png");

    @ModifyArg(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;entityTranslucent(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
    private ResourceLocation tpirateswg$soft(ResourceLocation at) { return at == null ? tpirateswg$NONE : at; }

    @ModifyArg(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;entitySolid(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
    private ResourceLocation tpirateswg$solid(ResourceLocation at) { return at == null ? tpirateswg$NONE : at; }
}
