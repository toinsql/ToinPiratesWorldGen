package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbStep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marca o tempo em que a fisica dos navios segura a propria tranca. */
@Pseudo @Mixin(targets = "dev.ryanhcode.sable.physics.impl.rapier.RapierPhysicsPipeline", remap = false)
abstract class PhysicsStepMixin {
    @Inject(method = "physicsTick", require = 0, at = @At(value = "INVOKE", target = "Ldev/ryanhcode/sable/physics/impl/rapier/Rapier3D;step(JD)V"))
    private void tpirateswg$enter(CallbackInfo ci) { FbStep.inside = true; }

    @Inject(method = "physicsTick", require = 0, at = @At(value = "INVOKE", target = "Ldev/ryanhcode/sable/physics/impl/rapier/Rapier3D;step(JD)V", shift = At.Shift.AFTER))
    private void tpirateswg$leave(CallbackInfo ci) { FbStep.inside = false; }
}
