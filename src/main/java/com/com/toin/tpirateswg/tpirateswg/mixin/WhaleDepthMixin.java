package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** A baleia do Naturalist e comprida: na borda do mar pronto, perguntava se a cauda estava na agua de um trecho que nem nasceu, e o servidor parava (15 s medidos). Ali ela conta como submersa. */
@Pseudo
@Mixin(targets = "com.crispytwig.naturalist.world.entity.animal.whale.Whale", remap = false)
public abstract class WhaleDepthMixin {
    @WrapOperation(method = "isPartAboveWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isWaterAt(Lnet/minecraft/core/BlockPos;)Z"), require = 0)
    private boolean tpirateswg$born(Level level, BlockPos pos, Operation<Boolean> original) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null || original.call(level, pos);
    }
}
