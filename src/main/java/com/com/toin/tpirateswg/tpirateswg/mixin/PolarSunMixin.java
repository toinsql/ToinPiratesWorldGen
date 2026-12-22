package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpRemakeWorld;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nos polos e nas ilhas de noite eterna o sol não queima ninguém. */
@Mixin(Mob.class)
public class PolarSunMixin {
    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$noBurn(CallbackInfoReturnable<Boolean> cir) {
        if (SmpRemakeWorld.sunless((Mob) (Object) this)) cir.setReturnValue(false);
    }
}
