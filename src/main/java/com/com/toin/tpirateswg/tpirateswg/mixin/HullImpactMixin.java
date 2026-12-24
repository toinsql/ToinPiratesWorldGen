package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Quando o outro lado da batida nao tem bloco, a fisica manda a posicao (0, 0, 0), que e pedra. Com esse pedaco fora da memoria, a resposta continua sendo pedra e o dano no casco nao muda. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.compat.aeronautics.HullCollisionCallback", remap = false)
abstract class HullImpactMixin {
    @WrapOperation(method = "sable$onCollision", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState tpirateswg$stone(ServerLevel level, BlockPos pos, Operation<BlockState> original) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null ? Blocks.STONE.defaultBlockState() : original.call(level, pos);
    }
}
