package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpFishing;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** O tipo do cardume depende de onde se pesca. */
@Pseudo
@Mixin(targets = "br.com.toin.reelandripple.entity.FishingHotspotEntity", remap = false)
public class FishSpotMixin {
    @Redirect(method = "populateForBiome", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F", ordinal = 0), require = 0)
    private float tpirateswg$roll(RandomSource rng, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos) { return SmpFishing.roll(level, pos, rng.nextFloat()); }
}
