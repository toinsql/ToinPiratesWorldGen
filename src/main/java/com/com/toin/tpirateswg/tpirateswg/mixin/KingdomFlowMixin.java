package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
abstract class KingdomFlowMixin {
    // Leave internal water circulation and the shared ocean alone. Stop an incoming
    // stream before it can uproot a garden, dislodge lighting or destroy a block.
    @Inject(method="spreadTo", at=@At("HEAD"), cancellable=true)
    private void tpirateswg$protectBank(LevelAccessor level, BlockPos target, BlockState block,
                                        Direction direction, FluidState fluid, CallbackInfo ci) {
        if (direction.getAxis().isHorizontal() && SmpKingdom.protectedAt(level,target)
                && !SmpKingdom.protectedAt(level,target.relative(direction.getOpposite()))) ci.cancel();
    }
}
