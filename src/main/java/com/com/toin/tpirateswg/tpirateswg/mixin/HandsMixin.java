package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPose;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gesto ou mapa aberto: as maos sao so as nossas. Entra antes de qualquer mod que troque os bracos. */
@Mixin(value = ItemInHandRenderer.class, priority = 100)
public class HandsMixin {
    @Shadow private float mainHandHeight, oMainHandHeight, offHandHeight, oOffHandHeight;

    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$hands(float partial, PoseStack pose, MultiBufferSource.BufferSource buffers, LocalPlayer player, int light, CallbackInfo ci) {
        if (FbPose.takeOver(partial, pose, buffers, player, light, 1 - net.minecraft.util.Mth.lerp(partial, oMainHandHeight, mainHandHeight), 1 - net.minecraft.util.Mth.lerp(partial, oOffHandHeight, offHandHeight))) { buffers.endBatch(); ci.cancel(); }
    }
}
