package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Trecho novo entrando em jogo recalcula cada agua marcada na geracao, todas no mesmo tique: era mais da metade do servidor na chegada a uma ilha.
 * Fonte cercada de agua parada ou pedra nao tem para onde correr; a que tem corre nos tres segundos seguintes, com a mesma conta do jogo.
 */
@Mixin(LevelChunk.class)
public abstract class StillWaterMixin {
    @WrapOperation(method = "postProcessGeneration", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private void tpirateswg$still(FluidState fluid, Level level, BlockPos pos, Operation<Void> original) {
        if (!(level instanceof ServerLevel) || !(fluid.getType() instanceof FlowingFluid)) { original.call(fluid, level, pos); return; }
        if (fluid.isSource() && tpirateswg$closed(fluid, level, pos)) return;
        level.scheduleTick(pos.immutable(), fluid.getType(), 1 + (pos.getX() * 31 + pos.getY() * 17 + pos.getZ() * 7 & 63));
    }

    @Unique private static boolean tpirateswg$closed(FluidState fluid, Level level, BlockPos pos) {
        var at = new BlockPos.MutableBlockPos();
        for (var d : Direction.values()) {
            if (d == Direction.UP) continue;
            var near = level.getBlockState(at.setWithOffset(pos, d));
            var there = near.getFluidState();
            if (there.isSource() && there.getType().isSame(fluid.getType())) continue;
            if (!there.isEmpty() || !near.blocksMotion() || near.getBlock() instanceof LiquidBlockContainer) return false;
        }
        return true;
    }
}
