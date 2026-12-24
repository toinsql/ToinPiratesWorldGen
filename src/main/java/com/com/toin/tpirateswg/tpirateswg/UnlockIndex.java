package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Quem espera por qual receita, sem percorrer a lista inteira a cada receita liberada. */
public interface UnlockIndex {
    void tpirateswg$unlocked(ServerPlayer player, ResourceLocation recipe);
}
