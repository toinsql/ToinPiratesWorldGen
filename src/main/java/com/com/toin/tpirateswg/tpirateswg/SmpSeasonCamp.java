package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Find the picnic's imported barrel in the selected and already loaded clearing. */
final class SmpSeasonCamp {
    static BlockPos counter(NaturalChunkGenerator generator, NaturalIslands.Island island, ServerLevel level) {
        var sites=generator.clearings.plan(generator,island,level,level.getChunkSource().randomState());
        for(var site:sites) {
            if(!site.model().equals("picnic"))continue;
            var cp=site.chunk();
            var chunk=level.getChunkSource().getChunkNow(cp.x,cp.z);
            if(chunk==null)return null;
            var pos=new BlockPos.MutableBlockPos();
            for(int x=cp.getMinBlockX()+1;x<cp.getMaxBlockX();x++)
                for(int z=cp.getMinBlockZ()+1;z<cp.getMaxBlockZ();z++)
                    for(int y=site.y()-5;y<=site.y()+7;y++) {
                        if(!chunk.getBlockState(pos.set(x,y,z)).is(Blocks.BARREL))continue;
                        for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                            var next=chunk.getBlockState(pos.relative(dir));
                            if(next.is(Blocks.RED_CARPET)||next.is(Blocks.BLUE_CARPET))
                                return pos.immutable();
                        }
                    }
        }
        return null;
    }
}
