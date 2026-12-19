package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Server-side hook for Horizonte. Fires once per player and island location in this world. */
public final class SmpIslandDiscoveredEvent extends PlayerEvent {
    public final String islandId, sea;
    public final int centerX, centerZ;
    /** True only for the player's first landfall in this sea or infernal ring. */
    public final boolean firstInRegion;

    SmpIslandDiscoveredEvent(ServerPlayer player, String islandId, String sea, int centerX, int centerZ,
                             boolean firstInRegion) {
        super(player);
        this.islandId=islandId;
        this.sea=sea;
        this.centerX=centerX;
        this.centerZ=centerZ;
        this.firstInRegion=firstInRegion;
    }
}
