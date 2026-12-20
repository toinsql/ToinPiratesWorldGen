package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Marks the route to the wood camp without cutting an aisle through the woodland. */
final class SmpGuitarTrail {
    private final Map<NaturalIslands.Island,Map<Long,List<Point>>> routes=new ConcurrentHashMap<>();

    void draw(ChunkAccess chunk,NaturalIslands.Island island,SmpClearings.Site camp,
              NaturalChunkGenerator generator,net.minecraft.world.level.LevelHeightAccessor level,
              net.minecraft.world.level.levelgen.RandomState random) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-island.x())>80
                || cp.getMiddleBlockZ()<camp.chunk().getMiddleBlockZ()-24
                || cp.getMiddleBlockZ()>island.z()+24)return;
        var route=routes.computeIfAbsent(island,i->plan(i,camp,new SmpRouteHeights(generator,level,random)));
        for(var point:route.getOrDefault(cp.toLong(),List.of())) {
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,point.x()&15,point.z()&15);
            var at=new BlockPos(point.x(),y,point.z());
            if(y<64 || !chunk.getBlockState(at).is(BlockTags.DIRT)
                    || !chunk.getBlockState(at.above()).isAir()
                    || !chunk.getBlockState(at.above(2)).isAir())continue;
            chunk.setBlockState(at,Blocks.COARSE_DIRT.defaultBlockState(),false);
        }
    }

    private static Map<Long,List<Point>> plan(NaturalIslands.Island island,SmpClearings.Site camp,
                                             SmpRouteHeights heights) {
        int x=island.x(),z=island.z()+SmpGuitarCamp.workshopOffset(island);
        var entrance=new Point(x+10,z-29);
        ToIntFunction<Point> floor=p->{
            if(Math.abs(p.x()-x)>64 || p.z()>z+8 || p.z()<camp.chunk().getMiddleBlockZ()-16
                    || SmpSalmoura.margin(island,p.x(),p.z())<=0)return SmpPathfinder.BLOCKED;
            int y=heights.at(p.x(),p.z());
            return y>=64?y:SmpPathfinder.BLOCKED;
        };
        var sites=Set.of(new Point(camp.chunk().getMiddleBlockX(),camp.chunk().getMaxBlockZ()+1),
                         new Point(camp.chunk().getMaxBlockX()+1,camp.chunk().getMiddleBlockZ()));
        var path=SmpPathfinder.link(entrance,sites,floor,9000);
        if(path.isEmpty())
            com.mojang.logging.LogUtils.getLogger().warn("SMP ilha_violao no dry camp trail {}",island.salt());
        var byChunk=new HashMap<Long,List<Point>>();
        for(var p:path)byChunk.computeIfAbsent(p.chunk(),k->new ArrayList<>()).add(p);
        // Reach the last dry step at the sound hole without paving the strand or the water.
        for(int dx:new int[]{10,14,6,-8}) {
            boolean linked=false;
            for(int v=z-23;v<=z+8;v++) {
                var bank=new Point(x+dx,v);
                if(floor.applyAsInt(bank)==SmpPathfinder.BLOCKED
                        || heights.at(bank.x(),bank.z()+1)>63)continue;
                var spur=SmpPathfinder.link(bank,Set.of(entrance),floor,1400);
                if(spur.isEmpty())continue;
                for(var p:spur)byChunk.computeIfAbsent(p.chunk(),k->new ArrayList<>()).add(p);
                linked=true;
                break;
            }
            if(linked)break;
        }
        byChunk.replaceAll((key,points)->List.copyOf(points));
        return Map.copyOf(byChunk);
    }
}
