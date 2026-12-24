package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpChunkWait;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Quem esta gerando um chunk nunca espera por outro: a espera so terminaria quando ele mesmo terminasse. */
@Mixin(ServerChunkCache.class)
public abstract class ChunkWaitMixin {
    @Shadow @Final Thread mainThread;
    @Shadow @Final public ServerLevel level;
    @Shadow private ChunkHolder getVisibleChunkIfPresent(long pos) { throw new AssertionError(); }

    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$noWait(int x, int z, ChunkStatus status, boolean load, CallbackInfoReturnable<ChunkAccess> cir) {
        if (Thread.currentThread() == mainThread || !SmpChunkWait.generating()) return;
        var holder = getVisibleChunkIfPresent(net.minecraft.world.level.ChunkPos.asLong(x, z));
        var ready = holder == null ? null : holder.getChunkIfPresent(status);
        cir.setReturnValue(ready != null || !load ? ready : SmpChunkWait.blank(level, x, z));
    }

    /**
     * "Esta carregado?" no jogo so diz que alguem pediu o chunk. Varios mods perguntam isso e leem um bloco em seguida, e o servidor
     * inteiro para ate o terreno nascer: era o tranco ao chegar em mar novo. Aqui a resposta e sobre o chunk pronto.
     */
    @Inject(method = "hasChunk", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$really(int x, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || Thread.currentThread() != mainThread) return;
        var holder = getVisibleChunkIfPresent(net.minecraft.world.level.ChunkPos.asLong(x, z));
        // Bloco de navio mora num trecho proprio do Sable, sempre pronto: outra classe de ChunkHolder, que nao guarda o estagio.
        if (holder != null && holder.getClass() == ChunkHolder.class && holder.currentlyLoading == null && holder.getChunkIfPresent(ChunkStatus.FULL) == null) cir.setReturnValue(false);
    }
}
