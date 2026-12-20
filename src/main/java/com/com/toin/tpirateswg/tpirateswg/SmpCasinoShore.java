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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Links the existing forecourt to a naturally navigable landing without grading the slope. */
final class SmpCasinoShore {
    private record Landing(Map<Long,List<BlockPos>> path,Map<Long,List<BlockPos>> pier) {}
    private final Map<NaturalIslands.Island,Landing> plans=new ConcurrentHashMap<>();

    void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
              LevelHeightAccessor level,RandomState random,ChunkAccess chunk) {
        var plan=plans.computeIfAbsent(island,i->route(gen,i,district,level,random));
        long key=chunk.getPos().toLong();
        for(var foot:plan.path().getOrDefault(key,List.of())) {
            var ground=chunk.getBlockState(foot);
            if(!(ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND) || ground.is(BlockTags.BASE_STONE_OVERWORLD)))continue;
            if(!chunk.getBlockState(foot.above()).isAir() || !chunk.getBlockState(foot.above(2)).isAir())continue;
            chunk.setBlockState(foot,Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),false);
        }
        for(var board:plan.pier().getOrDefault(key,List.of())) {
            var old=chunk.getBlockState(board);
            if(!(old.isAir() || old.is(Blocks.WATER) || old.is(BlockTags.SAND))
                    || !(chunk.getBlockState(board.above()).isAir()
                         || chunk.getBlockState(board.above()).is(Blocks.WATER)))continue;
            chunk.setBlockState(board,Blocks.DARK_OAK_PLANKS.defaultBlockState(),false);
            for(int depth=1;depth<=10;depth++) {
                var below=board.below(depth);
                if(!chunk.getBlockState(below).is(Blocks.WATER))break;
                chunk.setBlockState(below,Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(),false);
            }
        }
    }

    static void protectHall(ChunkAccess chunk,SmpPorts district,NaturalIslands.Island island) {
        if(!(chunk instanceof SmpOutpostGuard.Access guard))return;
        var model=SmpModels.coastal(district.landmark(),0);
        if(model==null)return;
        var placement=new SmpModels.Placement(model,district.centerX(island),district.floor(),
                district.centerZ(island)-49);
        var cp=chunk.getPos();
        if(cp.getMaxBlockX()<placement.x || cp.getMinBlockX()>=placement.x+model.width()
                || cp.getMaxBlockZ()<placement.z || cp.getMinBlockZ()>=placement.z+model.length())return;
        var protectedCells=new HashMap<Long,BlockState>();
        var roof=new HashMap<BlockPos,Integer>();
        for(var cell:model.cells()) {
            var pos=new BlockPos(placement.x+cell.x(),placement.y+cell.y(),placement.z+cell.z());
            if(!cp.equals(new ChunkPos(pos)) || cell.state().isAir()
                    || !chunk.getBlockState(pos).equals(cell.state()))continue;
            protectedCells.put(pos.asLong(),cell.state());
            if(cell.y()>=5)roof.merge(pos.atY(placement.y),pos.getY(),Math::max);
        }
        for(var entry:roof.entrySet()) {
            var floor=entry.getKey();
            if(!protectedCells.containsKey(floor.asLong()))continue;
            for(int y=floor.getY()+1;y<entry.getValue();y++) {
                var cell=floor.atY(y);
                var state=chunk.getBlockState(cell);
                if(state.isAir())protectedCells.putIfAbsent(cell.asLong(),state);
            }
        }
        if(!protectedCells.isEmpty())guard.tpirateswg$protectOutpost(Map.copyOf(protectedCells));
    }

    private static Landing route(NaturalChunkGenerator gen,NaturalIslands.Island island,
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
        var waterDirections=new HashMap<Point,Point>();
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
                int dx=Integer.signum(x-previousX),dz=Integer.signum(z-previousZ);
                sector.stream().sorted(byDistance).limit(2).forEach(p->{
                    bank.add(p);
                    waterDirections.putIfAbsent(p,new Point(dx,dz));
                });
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
            return new Landing(Map.copyOf(cells), pier(landing,waterDirections.get(landing),ground,bed,sea));
        }
        com.mojang.logging.LogUtils.getLogger().warn("No walkable natural landing for ilha_do_cassino {} across {} bank candidates",
                island.salt(),bank.size());
        return new Landing(Map.of(),Map.of());
    }

    private static Map<Long,List<BlockPos>> pier(Point landing,Point direction,
                                                 java.util.function.ToIntFunction<Point> ground,
                                                 java.util.function.ToIntFunction<Point> bed,int sea) {
        if(direction==null || direction.x()==0 && direction.z()==0)return Map.of();
        int y=Math.max(sea,ground.applyAsInt(landing));
        var boards=new HashMap<Long,List<BlockPos>>();
        int dx=direction.x(),dz=direction.z();
        for(int step=1;step<=12;step++) {
            var center=landing.move(dx*step,dz*step);
            if(bed.applyAsInt(center)>y)return Map.of();
            for(int across=-1;across<=1;across++) {
                var p=center.move(-dz*across,dx*across);
                if(bed.applyAsInt(p)>y)continue;
                boards.computeIfAbsent(p.chunk(),key->new ArrayList<>()).add(new BlockPos(p.x(),y,p.z()));
                if(dx!=0 && dz!=0) {
                    var joint=p.move(-dx,0);
                    if(bed.applyAsInt(joint)<=y)boards.computeIfAbsent(joint.chunk(),key->new ArrayList<>())
                            .add(new BlockPos(joint.x(),y,joint.z()));
                }
            }
            if(step>=4 && bed.applyAsInt(center)<=sea-3)break;
        }
        return Map.copyOf(boards);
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
