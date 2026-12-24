package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbStep;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Batida de navio perto da borda do mapa carregado travava o servidor para sempre: o aviso da batida pedia um pedaco ausente, o jogo parava para carregar,
 * o carregamento mudava um bloco e a fisica esperava por ela mesma. Durante o passo da fisica, pedaco ausente responde vazio.
 */
@Mixin(ServerChunkCache.class)
abstract class StepChunkMixin {
    @Shadow @Final ServerLevel level;
    @Shadow public abstract LevelChunk getChunkNow(int x, int z);

    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", cancellable = true,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;getChunkFutureMainThread(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Ljava/util/concurrent/CompletableFuture;"))
    private void tpirateswg$never(int x, int z, ChunkStatus status, boolean load, CallbackInfoReturnable<ChunkAccess> cir) {
        if (!FbStep.inside) return;
        var now = getChunkNow(x, z);
        if (now == null) FbStep.missing(x, z);
        cir.setReturnValue(now != null || !load ? now : new EmptyLevelChunk(level, new ChunkPos(x, z), level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.OCEAN)));
    }
}
