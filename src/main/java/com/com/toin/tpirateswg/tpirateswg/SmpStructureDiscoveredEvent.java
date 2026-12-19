package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** First supported visit to an individual placed template. Emitted on the game bus by the server. */
public final class SmpStructureDiscoveredEvent extends PlayerEvent {
    public final String islandId, template;
    public final BlockPos origin;

    SmpStructureDiscoveredEvent(ServerPlayer player, String islandId, String template, BlockPos origin) {
        super(player);
        this.islandId=islandId;
        this.template=template;
        this.origin=origin.immutable();
    }
}
