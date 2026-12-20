package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.BlockState;

/** Coastal siting and exact model protection for the Japanese hillside village. */
final class SmpSakuraVillage {
    static final String ID="ilha_do_japao";

    static double seaScore(NaturalIslands.Island island,SmpRouteHeights heights,int x,int y,int z,int roof) {
        int deck=SmpGrainIsland.coastalTarget(island,x)+128;
        int run=Math.max(16,deck-z);
        double cost=Math.abs(run-160)*.4;
        for(int step=8;step<run;step+=8) {
            double ray=y+roof+(67-y-roof)*(double)step/run;
            // Leave the native trees in place; prefer a slope falling away beneath the roof.
            int h=heights.at(x,z+step);
            if(h>63)cost+=Math.max(0,h+9-ray)*2;
        }
        return cost;
    }

    static void protect(List<SmpRoutes.Site> sites,ChunkAccess chunk) {
        if(!(chunk instanceof SmpOutpostGuard.Access guard))return;
        var pos=chunk.getPos();
        var cells=new HashMap<Long,BlockState>();
        for(var site:sites)for(var cell:site.model().cells()) {
            if(cell.state().isAir())continue;
            var at=site.at(cell);
            if(!pos.equals(new ChunkPos(at)) || !chunk.getBlockState(at).equals(cell.state()))continue;
            cells.put(at.asLong(),cell.state());
        }
        if(!cells.isEmpty())guard.tpirateswg$extendOutpost(Map.copyOf(cells));
    }
}
