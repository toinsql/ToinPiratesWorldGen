package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** O Sable Beyond pesa quem pisa no navio e pergunta se a pessoa esta na agua. Quem saiu do conves por teletransporte ja estava em terra que nem nasceu, e o servidor parava (15 s medidos). Ali ela nao pesa. */
@Pseudo
@Mixin(targets = "me.yassigame.sable_beyond.event.EntityMassOnSublevelListener", remap = false)
public abstract class DeckWeightMixin {
    @WrapOperation(method = "onEntityMassOnSublevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"), require = 0)
    private static FluidState tpirateswg$gone(ServerLevel level, BlockPos pos, Operation<FluidState> original) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null ? Fluids.WATER.defaultFluidState() : original.call(level, pos);
    }
}
