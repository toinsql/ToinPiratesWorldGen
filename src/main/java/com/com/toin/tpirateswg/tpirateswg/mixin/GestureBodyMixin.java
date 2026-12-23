package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPose;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deitado na praia ou nos bracos de alguem. */
@Mixin(value = PlayerRenderer.class, priority = 1800)
public class GestureBodyMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$arms(AbstractClientPlayer p, PoseStack pose, float bob, float yaw, float partial, float scale, CallbackInfo ci) { if (FbPose.cradle(p, pose, partial)) ci.cancel(); }

    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("TAIL"))
    private void tpirateswg$body(AbstractClientPlayer p, PoseStack pose, float bob, float yaw, float partial, float scale, CallbackInfo ci) { FbPose.whole(p, pose, partial); }
}
