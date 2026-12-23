package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimate;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Rajada de tempestade so para quem navega dentro dela. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.navigation.Navigation", remap = false)
public class SeaWindMixin {
    @Redirect(method = "wind", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isThundering()Z"), require = 0)
    private static boolean tpirateswg$thunder(Level level, @Local(argsOnly = true) BlockPos pos) { return SmpClimate.storm(level, pos); }

    @Redirect(method = "wind", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isRaining()Z"), require = 0)
    private static boolean tpirateswg$rain(Level level, @Local(argsOnly = true) BlockPos pos) { return SmpClimate.wet(level, pos); }
}
