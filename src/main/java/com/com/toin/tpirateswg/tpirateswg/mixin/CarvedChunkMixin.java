package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** As cavernas sao o ultimo passo que usa as contas de relevo. O jogo as guardava ate o pedaco ficar pronto, e os da borda nunca ficam: viajando rapido, enchiam a memoria. */
@Mixin(targets = "net.minecraft.world.level.chunk.status.ChunkStatusTasks")
abstract class CarvedChunkMixin {
    @Inject(method = "generateCarvers", at = @At("RETURN"))
    private static void tpirateswg$drop(CallbackInfoReturnable<?> done, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) ChunkAccess chunk) {
        ((SpentNoiseMixin) chunk).tpirateswg$noise(null);
    }
}
