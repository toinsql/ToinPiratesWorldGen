package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbHelm;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Mao no Leme: curvas bruscas. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.compat.aeronautics.SableSubLevelHandler", remap = false)
public class HelmTurnMixin {
    @ModifyVariable(method = "applyYawMoment", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static double tpirateswg$sharp(double moment, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos block) { return moment * FbHelm.turn(level, block); }
}
