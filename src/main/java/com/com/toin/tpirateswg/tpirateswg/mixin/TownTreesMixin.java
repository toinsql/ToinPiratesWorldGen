package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpTownTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Arvore nao nasce em cima da rua nem dentro do lote de uma casa do povoado. */
@Mixin(ConfiguredFeature.class)
public abstract class TownTreesMixin {
    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$town(WorldGenLevel level, ChunkGenerator gen, RandomSource random, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (SmpTownTrees.refuse((ConfiguredFeature<?, ?>) (Object) this, level, gen, pos)) cir.setReturnValue(false);
    }
}
