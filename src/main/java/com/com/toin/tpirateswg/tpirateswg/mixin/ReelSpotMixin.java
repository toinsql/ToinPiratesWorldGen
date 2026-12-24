package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Os pontos de pesca do Reel and Ripple eram sorteados tambem em mar que ainda nao nasceu, e o servidor esperava por ele (34 s medidos). */
@Pseudo
@Mixin(targets = "br.com.toin.reelandripple.events.CommonEvents", remap = false)
public abstract class ReelSpotMixin {
    @Inject(method = "findOpenWaterSurface", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$ready(ServerLevel level, int x, int y, int z, CallbackInfoReturnable<BlockPos> cir) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
            if (level.getChunkSource().getChunkNow(x + dx >> 4, z + dz >> 4) == null) { cir.setReturnValue(null); return; }
    }
}
