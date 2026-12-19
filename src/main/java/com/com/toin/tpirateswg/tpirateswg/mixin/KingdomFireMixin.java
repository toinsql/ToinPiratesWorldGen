package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireBlock.class)
abstract class KingdomFireMixin {
    // checkBurnOut targets the neighbour before the flammability roll or its TNT callback.
    @Inject(method="checkBurnOut", at=@At("HEAD"), cancellable=true)
    private void tpirateswg$protectFuel(Level level, BlockPos target, int chance, RandomSource random,
                                        int age, Direction face, CallbackInfo ci) {
        if (SmpKingdom.protectedAt(level,target)) ci.cancel();
    }
}
