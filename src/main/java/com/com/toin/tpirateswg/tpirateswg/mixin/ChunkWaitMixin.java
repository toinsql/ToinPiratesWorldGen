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
}
