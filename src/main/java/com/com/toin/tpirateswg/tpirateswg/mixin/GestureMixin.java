package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gestos do FLOODBORN por cima de qualquer outra animacao. */
@Mixin(value = PlayerModel.class, priority = 9000)
public class GestureMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void tpirateswg$gesture(LivingEntity entity, float limb, float amount, float age, float yaw, float pitch, CallbackInfo ci) { FbPose.apply((HumanoidModel<?>) (Object) this, entity, age); }
}
