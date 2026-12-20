package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Links the existing forecourt to a naturally navigable landing without grading the slope. */
final class SmpCasinoShore {
    private final Map<NaturalIslands.Island,Map<Long,List<BlockPos>>> plans=new ConcurrentHashMap<>();

    void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
              LevelHeightAccessor level,RandomState random,ChunkAccess chunk) {
        var plan=plans.computeIfAbsent(island,i->route(gen,i,district,level,random));
        for(var foot:plan.getOrDefault(chunk.getPos().toLong(),List.of())) {
            var ground=chunk.getBlockState(foot);
            if(!(ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND) || ground.is(BlockTags.BASE_STONE_OVERWORLD)))continue;
            if(!chunk.getBlockState(foot.above()).isAir() || !chunk.getBlockState(foot.above(2)).isAir())continue;
            chunk.setBlockState(foot,Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),false);
        }
    }

    private static Map<Long,List<BlockPos>> route(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                                SmpPorts district,LevelHeightAccessor level,RandomState random) {
        var heights=new SmpRouteHeights(gen,level,random);
        int cx=district.centerX(island),cz=district.centerZ(island);
        var start=new Point(cx,cz-8);
        var bank=new ArrayList<Point>();
        int sea=gen.getSeaLevel();
        double heading=Math.atan2(cz-island.z(),cx-island.x());
        for(int n=0;n<16;n++) {
            double angle=heading+Math.PI/8*(n%2==0?n/2.0:-(n+1)/2.0);
            int previousX=cx,previousZ=cz;
            for(int length=4;length<=island.radius()*1.6;length+=4) {
                int x=cx+(int)Math.round(Math.cos(angle)*length),z=cz+(int)Math.round(Math.sin(angle)*length);
                if(island.interior(x,z)>4) {previousX=x;previousZ=z;continue;}
                collectBank(gen,level,random,heights,sea,previousX,previousZ,
                        Integer.signum(x-previousX),Integer.signum(z-previousZ),bank);
                break;
            }
        }
        bank.sort(java.util.Comparator.comparingInt(start::distance).thenComparingInt(Point::x).thenComparingInt(Point::z));
        var ground=(java.util.function.ToIntFunction<Point>)p->{
            int x=p.x(),z=p.z();
            if(island.interior(x,z)<1 || Math.abs(x-cx)>island.radius()*1.6 || Math.abs(z-cz)>island.radius()*1.6)
                return SmpPathfinder.BLOCKED;
            int y=heights.at(x,z);
            return y>=sea?y:SmpPathfinder.BLOCKED;
        };
        for(var landing:bank.stream().distinct().limit(5).toList()) {
            var path=SmpPathfinder.link(start,Set.of(landing),ground,24000);
            if(path.isEmpty())continue;
            var cells=new HashMap<Long,List<BlockPos>>();
            for(var p:path)cells.computeIfAbsent(p.chunk(),k->new ArrayList<>())
                    .add(new BlockPos(p.x(),ground.applyAsInt(p),p.z()));
            com.mojang.logging.LogUtils.getLogger().info("SMP ilha_do_cassino desembarque {},{} extensão {}",
                    landing.x(),landing.z(),path.size());
            return Map.copyOf(cells);
        }
        com.mojang.logging.LogUtils.getLogger().warn("No walkable natural landing for ilha_do_cassino {}",island.salt());
        return Map.of();
    }

    private static void collectBank(NaturalChunkGenerator gen,LevelHeightAccessor level,RandomState random,
                                    SmpRouteHeights heights,int sea,int x,int z,int dx,int dz,List<Point> bank) {
        for(int across=-12;across<=12;across+=4)for(int depth=-4;depth<=4;depth+=2) {
            int px=x-dz*across+dx*depth,pz=z+dx*across+dz*depth;
            int y=heights.at(px,pz);
            if(y<sea || y>sea+2)continue;
            int floor=gen.getBaseHeight(px,pz,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
            int water=gen.getBaseHeight(px+2*dx,pz+2*dz,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
            if(floor>=sea-1 && water<=sea-3)bank.add(new Point(px,pz));
        }
    }
}
