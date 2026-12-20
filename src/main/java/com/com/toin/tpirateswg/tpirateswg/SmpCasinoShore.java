package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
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
        int sea=gen.getSeaLevel();
        var sampled=new HashMap<Point,Integer>();
        java.util.function.ToIntFunction<Point> bed=p->sampled.computeIfAbsent(p,q->
                gen.getBaseHeight(q.x(),q.z(),Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
        java.util.function.ToIntFunction<Point> ground=p->{
            int x=p.x(),z=p.z();
            if(island.interior(x,z)<-44 || Math.abs(x-cx)>island.radius()*1.65 || Math.abs(z-cz)>island.radius()*1.65)
                return SmpPathfinder.BLOCKED;
            int approx=heights.at(x,z);
            int y=approx<=sea?bed.applyAsInt(p):approx;
            return y>=sea-1?y:SmpPathfinder.BLOCKED;
        };
        var bank=new LinkedHashSet<Point>();
        var byDistance=java.util.Comparator.comparingInt(start::distance).thenComparingInt(Point::x).thenComparingInt(Point::z);
        double heading=Math.atan2(cz-island.z(),cx-island.x());
        for(int n=0;n<16;n++) {
            double angle=heading+Math.PI/8*(n%2==0?n/2.0:-(n+1)/2.0);
            int previousX=cx,previousZ=cz;
            for(int length=4;length<=island.radius()*1.6;length+=4) {
                int x=cx+(int)Math.round(Math.cos(angle)*length),z=cz+(int)Math.round(Math.sin(angle)*length);
                if(island.interior(x,z)>4) {previousX=x;previousZ=z;continue;}
                var sector=new ArrayList<Point>();
                collectBank(ground,bed,sea,previousX,previousZ,Integer.signum(x-previousX),Integer.signum(z-previousZ),sector);
                sector.stream().sorted(byDistance).limit(2).forEach(bank::add);
                break;
            }
        }
        // Search the distinct shore sectors together, so an early cliff does
        // not consume all attempts on adjacent points on the same beach.
        var path=SmpPathfinder.link(start,Set.copyOf(bank),ground,48000);
        if(!path.isEmpty()) {
            var cells=new HashMap<Long,List<BlockPos>>();
            for(var p:path)cells.computeIfAbsent(p.chunk(),k->new ArrayList<>())
                    .add(new BlockPos(p.x(),ground.applyAsInt(p),p.z()));
            var landing=path.getLast();
            com.mojang.logging.LogUtils.getLogger().info("SMP ilha_do_cassino desembarque {},{} extensão {}",
                    landing.x(),landing.z(),path.size());
            return Map.copyOf(cells);
        }
        com.mojang.logging.LogUtils.getLogger().warn("No walkable natural landing for ilha_do_cassino {} across {} bank candidates",
                island.salt(),bank.size());
        return Map.of();
    }

    private static void collectBank(java.util.function.ToIntFunction<Point> ground,
                                    java.util.function.ToIntFunction<Point> bed,int sea,
                                    int x,int z,int dx,int dz,List<Point> bank) {
        for(int across=-24;across<=24;across+=8)for(int depth=-24;depth<=32;depth+=2) {
            int px=x-dz*across+dx*depth,pz=z+dx*across+dz*depth;
            var candidate=new Point(px,pz);
            int y=ground.applyAsInt(candidate);
            if(y<sea-1 || y>sea+4)continue;
            // A shallow strand can have several dry or wading blocks before
            // navigable water; verify both the first water and the outer bed.
            int firstWater=0;
            for(int step:new int[]{2,5,8,12}) {
                if(bed.applyAsInt(candidate.move(dx*step,dz*step))<sea-1) {firstWater=step;break;}
            }
            if(firstWater==0)continue;
            int outer=firstWater+7;
            if(bed.applyAsInt(candidate.move(dx*outer,dz*outer))<=sea-3
                    && bed.applyAsInt(candidate.move(dx*(outer+8),dz*(outer+8)))<=sea-3)bank.add(candidate);
        }
    }
}
