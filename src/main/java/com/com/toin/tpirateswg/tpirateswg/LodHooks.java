package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;

/** Porta publica do mixin para {@link SmpLodClient}. */
public final class LodHooks {
    private LodHooks() {}

    public static void leaving(ClientLevel level, LevelChunk chunk) { SmpLodClient.leaving(level, chunk); }
}
