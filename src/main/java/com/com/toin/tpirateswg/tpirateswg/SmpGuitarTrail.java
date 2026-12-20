package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Marks the route to the wood camp without cutting an aisle through the woodland. */
final class SmpGuitarTrail {
    static final int SEARCH_WIDTH=108;
    private final Map<NaturalIslands.Island,Map<Long,List<Point>>> routes=new ConcurrentHashMap<>();

    void draw(ChunkAccess chunk,NaturalIslands.Island island,SmpClearings.Site camp,
              NaturalChunkGenerator generator,net.minecraft.world.level.LevelHeightAccessor level,
              net.minecraft.world.level.levelgen.RandomState random) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-island.x())>SEARCH_WIDTH+8
                || cp.getMiddleBlockZ()<camp.chunk().getMiddleBlockZ()-36
                || cp.getMiddleBlockZ()>island.z()+52)return;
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
        ToIntFunction<Point> floor=p->{
            if(Math.abs(p.x()-x)>SEARCH_WIDTH || p.z()>z+16 || p.z()<camp.chunk().getMiddleBlockZ()-28
                    || SmpSalmoura.margin(island,p.x(),p.z())<=0)return SmpPathfinder.BLOCKED;
            int y=heights.at(p.x(),p.z());
            return y>=64 && island.interior(p.x(),p.z())>0?y:SmpPathfinder.BLOCKED;
        };
        int stage=SmpSalmoura.floor(SmpTerrain.GUITAR,0,-32);
        var doors=new LinkedHashSet<Point>();
        for(int dx:new int[]{-10,10})for(int dz=-36;dz<=-27;dz++) {
            var edge=new Point(x+dx,z+dz);
            if(Math.abs((long)floor.applyAsInt(edge)-stage)<=1)doors.add(edge);
        }
        for(int dx=-5;dx<=5;dx++) {
            var edge=new Point(x+dx,z-25);
            if(Math.abs((long)floor.applyAsInt(edge)-stage)<=1)doors.add(edge);
        }
        var plot=camp.chunk();
        var paths=List.of(new Point(plot.getMiddleBlockX(),plot.getMaxBlockZ()+1),
                          new Point(plot.getMinBlockX()-1,plot.getMiddleBlockZ()),
                          new Point(plot.getMaxBlockX()+1,plot.getMiddleBlockZ()),
                          new Point(plot.getMiddleBlockX(),plot.getMinBlockZ()-1));
        List<Point> path=List.of();
        for(var access:paths) {
            int y=floor.applyAsInt(access);
            if(Math.abs((long)y-camp.y())>3)continue;
            path=SmpPathfinder.link(access,doors,floor,15000);
            if(!path.isEmpty())break;
        }
        if(path.isEmpty())
            com.mojang.logging.LogUtils.getLogger().warn("SMP ilha_violao no dry camp trail {} entrances={}",
                    island.salt(),doors.size());
        else com.mojang.logging.LogUtils.getLogger().info("SMP ilha_violao camp trail {} steps {} to {}",
                path.size(),path.getFirst(),path.getLast());
        var byChunk=new HashMap<Long,List<Point>>();
        for(var p:path)byChunk.computeIfAbsent(p.chunk(),k->new ArrayList<>()).add(p);
        // Reach the last dry step at the sound hole without paving the strand or the water.
        for(int dx:new int[]{10,14,6,-8}) {
            boolean linked=false;
            for(int v=z-23;v<=z+8;v++) {
                var bank=new Point(x+dx,v);
                if(floor.applyAsInt(bank)==SmpPathfinder.BLOCKED
                        || heights.at(bank.x(),bank.z()+1)>63)continue;
                var spur=SmpPathfinder.link(bank,doors,floor,1400);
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
