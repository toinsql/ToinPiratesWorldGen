package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpRemakeWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O funil do redemoinho e as grandes quedas d'água são esculpidos: a água deles não escorre nem seca. */
@Mixin(FlowingFluid.class)
abstract class RegionFlowMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$frozenShape(Level level, BlockPos pos, FluidState state, CallbackInfo ci) {
        if (SmpRemakeWorld.sculptedWater(level, pos)) ci.cancel();
    }
}
