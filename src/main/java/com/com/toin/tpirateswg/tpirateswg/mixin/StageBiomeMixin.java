package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** O Progressive Stages perguntava o bioma de quem acabou de chegar numa ilha nova, e o servidor parava ate o chunk nascer (15 s medidos). */
@Pseudo
@Mixin(targets = "com.enviouse.progressivestages.server.rehaul.MinecraftConditionContextFactory", remap = false)
public abstract class StageBiomeMixin {
    @Redirect(method = "create", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"), require = 0)
    private static Holder<Biome> tpirateswg$biome(Level level, BlockPos pos) {
        if (level instanceof ServerLevel s)
            for (int dx = -2; dx <= 2; dx += 4) for (int dz = -2; dz <= 2; dz += 4)
                if (s.getChunkSource().getChunkNow(pos.getX() + dx >> 4, pos.getZ() + dz >> 4) == null)
                    return s.getUncachedNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2);
        return level.getBiome(pos);
    }
}
