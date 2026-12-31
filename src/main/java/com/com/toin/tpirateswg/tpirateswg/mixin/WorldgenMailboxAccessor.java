package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTaskPriorityQueueSorter;
import net.minecraft.util.thread.ProcessorHandle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Fila em que o jogo gera chunks, um passo por vez. */
@Mixin(ChunkMap.class)
public interface WorldgenMailboxAccessor {
    @Accessor("worldgenMailbox") ProcessorHandle<ChunkTaskPriorityQueueSorter.Message<Runnable>> tpirateswg$worldgen();
}
