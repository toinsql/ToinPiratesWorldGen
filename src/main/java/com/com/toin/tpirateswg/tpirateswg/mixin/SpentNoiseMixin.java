package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** As contas de relevo de um pedaco do mapa. */
@Mixin(ChunkAccess.class)
public interface SpentNoiseMixin {
    @Accessor("noiseChunk") void tpirateswg$noise(NoiseChunk noise);
}
