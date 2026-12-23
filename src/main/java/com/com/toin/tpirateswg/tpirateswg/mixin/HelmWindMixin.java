package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbHelm;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Anota de qual navio e o vento que esta sendo calculado. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.navigation.Navigation", remap = false)
public class HelmWindMixin {
    @Inject(method = "wind", at = @At("HEAD"), require = 0)
    private static void tpirateswg$ship(Level level, BlockPos pos, CallbackInfoReturnable<?> cir) { FbHelm.sail(level, pos); }
}
