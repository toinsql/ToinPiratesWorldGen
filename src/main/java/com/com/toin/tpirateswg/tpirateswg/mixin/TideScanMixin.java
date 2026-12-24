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

/** O Tide procura enfeites de pesca em volta da pessoa e fazia o servidor esperar terreno que ainda nao nasceu. */
@Pseudo
@Mixin(targets = "com.li64.tide.data.informational.FishingInfoManager", remap = false)
public abstract class TideScanMixin {
    @WrapOperation(method = "scanForNearbyInformationalBlocks", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"), require = 0)
    private static BlockState tpirateswg$ready(ServerLevel level, BlockPos pos, Operation<BlockState> original) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null ? Blocks.AIR.defaultBlockState() : original.call(level, pos);
    }
}
