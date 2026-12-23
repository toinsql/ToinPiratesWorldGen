package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** O jogador abriu um tesouro perdido. Publico para o mod de mapas e para o futuro sistema de horizonte. */
public final class SmpTreasureFoundEvent extends PlayerEvent {
    private final String islandId;
    private final BlockPos pos;

    SmpTreasureFoundEvent(ServerPlayer player, String islandId, BlockPos pos) {
        super(player);
        this.islandId = islandId;
        this.pos = pos;
    }

    public String islandId() { return islandId; }
    public BlockPos pos() { return pos; }
}
