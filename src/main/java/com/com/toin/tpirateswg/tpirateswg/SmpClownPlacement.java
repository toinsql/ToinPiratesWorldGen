package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Selects a natural coastal shelf. Writes are local to the active chunk and to occupied cells. */
final class SmpClownPlacement {
    static final int KIND=-38;
    static boolean active(NaturalBiomeSource source,NaturalIslands.Island island) {
        return source.chart()!=null && source.chart().atlas.version()==2 && island.biomeIndex()==KIND;
    }

    record Pose(int x,int floor,int z,Rotation turn) {
        BlockPos at(int u,int y,int v) {
            return new BlockPos(u,y,v).rotate(turn).offset(x,floor,z);
        }
        BlockPos at(BlockPos p) {return p.rotate(turn).offset(x,floor,z);}
    }
    record Plan(Pose pose,Map<Long,List<SmpClownModel.Cell>> cells,Map<Long,List<BlockPos>> piles) {
        BlockPos anchor(BlockPos relative) {return pose.at(relative);}
    }
    private record Candidate(Pose base,double score) {}
    private record Grade(int low,int high) {}
    private final Map<NaturalIslands.Island,Optional<Plan>> plans=new ConcurrentHashMap<>();

    Optional<Plan> plan(NaturalChunkGenerator gen,NaturalIslands.Island island,
                        LevelHeightAccessor level,RandomState random) {
        return plans.computeIfAbsent(island,key->select(gen,key,level,random));
    }

    private static Optional<Plan> select(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                         LevelHeightAccessor level,RandomState random) {
        var model=SmpClownModel.get();
        var floor=model.cells().stream().filter(c->c.point().getY()==0).map(SmpClownModel.Cell::point).toList();
        var heights=new SmpRouteHeights(gen,level,random);
        var candidates=new ArrayList<Candidate>();
        int bearing=Math.floorMod(island.salt(),4);
        for(int v=0;v<4;v++) {
            var turn=Rotation.values()[(v+bearing)%4];
            var islandCenter=new Pose(island.x(),0,island.z(),turn);
            for(int offset=-3;offset<=3;offset++) {
                int lateral=offset*(int)(island.radius()*.16);
                for(int dist:new int[]{46,58,72,90,112,138}) {
                    var edge=coast(island,islandCenter,lateral);
                    var point=islandCenter.at(lateral,0,edge-dist);
                    var base=new Pose(point.getX(),0,point.getZ(),turn);
                    var grade=roughGrade(base,heights);
                    if(grade.low<63 || grade.high>113 || grade.high-grade.low>22)continue;
                    var front=base.at(0,0,47);
                    var rear=base.at(0,0,-46);
                    int bank=heights.at(front.getX(),front.getZ());
                    int exit=heights.at(rear.getX(),rear.getZ());
                    if(bank<63 || grade.high+1-bank>15 || grade.high+1-exit>15)continue;
                    int flank=Math.min(height(base,heights,-44,18),height(base,heights,44,18));
                    double score=(grade.high-grade.low)*4+Math.abs(grade.high-bank)*2
                            + dist*.21 - Math.clamp(flank-grade.high,0,24)*.65+v*.7;
                    candidates.add(new Candidate(base,score));
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(Candidate::score));
        for(var c:candidates) {
            var base=c.base;
            var grade=exactGrade(gen,island,base,floor,heights,level,random);
            if(grade.low<63 || grade.high-grade.low>16 || grade.high>=level.getMaxBuildHeight()-33)continue;
            var pose=new Pose(base.x,grade.high+1,base.z,base.turn);
            var front=approach(gen,pose,heights,level,random,1);
            var rear=approach(gen,pose,heights,level,random,-1);
            if(front.isEmpty() || rear.isEmpty())continue;
            LogUtils.getLogger().info("SMP ilha_dos_palhacos arena x={} y={} z={} turn={} surface={}–{}",
                    pose.x,pose.floor,pose.z,pose.turn,grade.low,grade.high);
            return Optional.of(assemble(pose,model,front.get(),rear.get()));
        }
        LogUtils.getLogger().error("No natural site for ilha_dos_palhacos {}",island.salt());
        return Optional.empty();
    }

    private static int coast(NaturalIslands.Island island,Pose center,int lateral) {
        int low=0,high=(int)island.radius()+180;
        while(high-low>1) {
            int mid=(low+high)/2;
            var p=center.at(lateral,0,mid);
            if(island.interior(p.getX(),p.getZ())>0)low=mid;
            else high=mid;
        }
        return low;
    }

    private static int height(Pose base,SmpRouteHeights heights,int x,int z) {
        var p=base.at(x,0,z);
        return heights.at(p.getX(),p.getZ());
    }

    private static Grade roughGrade(Pose base,SmpRouteHeights heights) {
        int low=320,high=-64;
        for(int x:new int[]{-30,-15,0,15,30})for(int z:new int[]{-30,-15,0,15,30}) {
            if(Math.hypot(x,z)>36)continue;
            int h=height(base,heights,x,z);
            low=Math.min(low,h);
            high=Math.max(high,h);
        }
        return new Grade(low,high);
    }

    private static Grade exactGrade(NaturalChunkGenerator gen,NaturalIslands.Island island,Pose base,
                                    List<BlockPos> floor,SmpRouteHeights heights,
                                    LevelHeightAccessor level,RandomState random) {
        int low=320,high=-64;
        var ownership=new java.util.HashSet<ChunkPos>();
        for(var cell:floor) {
            var p=base.at(cell);
            var cp=new ChunkPos(p);
            if(ownership.add(cp) && !island.equals(gen.naturalBiomes().layout().cellAt(
                    cp.getMiddleBlockX(),cp.getMiddleBlockZ())))return new Grade(-64,320);
            int h=heights.at(p.getX(),p.getZ());
            if(h==63 && pileAt(cell))h=ground(gen,level,random,p);
            low=Math.min(low,h);
            high=Math.max(high,h);
            if(low<63 || high-low>16)return new Grade(low,320);
        }
        return new Grade(low,high);
    }

    private static int ground(NaturalChunkGenerator gen,LevelHeightAccessor level,RandomState random,BlockPos p) {
        return gen.getBaseHeight(p.getX(),p.getZ(),Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
    }

    private static boolean pileAt(BlockPos cell) {
        return cell.getY()==0 && Math.floorMod(cell.getX(),7)==0 && Math.floorMod(cell.getZ(),7)==0;
    }

    private static Optional<List<BlockPos>> approach(NaturalChunkGenerator gen,Pose pose,SmpRouteHeights heights,
                                                     LevelHeightAccessor level,RandomState random,int side) {
        var route=new ArrayList<BlockPos>();
        int previous=pose.floor, limit=side==1?39:40;
        for(int step=0;step<22;step++) {
            int z=side*(limit+step);
            int h=height(pose,heights,0,z);
            if(h==63)h=ground(gen,level,random,pose.at(0,0,z));
            if(h>=previous-1 && h<=previous+1 && h>=63)return Optional.of(List.copyOf(route));
            if(h>previous || h<62)return Optional.empty();
            int next=previous-1;
            for(int x=-1;x<=1;x++) {
                if(height(pose,heights,x,z)>next)return Optional.empty();
                route.add(pose.at(x,next-pose.floor,z));
            }
            previous=next;
        }
        return Optional.empty();
    }

    private static Plan assemble(Pose pose,SmpClownModel.Model model,List<BlockPos> front,List<BlockPos> rear) {
        Map<Long,List<SmpClownModel.Cell>> cells=new HashMap<>();
        Map<Long,List<BlockPos>> piles=new HashMap<>();
        for(var cell:model.cells()) {
            var p=pose.at(cell.point());
            cells.computeIfAbsent(ChunkPos.asLong(p),key->new ArrayList<>())
                    .add(new SmpClownModel.Cell(p,cell.state().rotate(pose.turn)));
            if(pileAt(cell.point()))
                piles.computeIfAbsent(ChunkPos.asLong(p),key->new ArrayList<>()).add(p);
        }
        for(var route:List.of(front,rear))for(var p:route) {
            long key=ChunkPos.asLong(p);
            cells.computeIfAbsent(key,ignored->new ArrayList<>())
                    .add(new SmpClownModel.Cell(p,Blocks.DARK_OAK_PLANKS.defaultBlockState()));
            piles.computeIfAbsent(key,ignored->new ArrayList<>()).add(p);
        }
        return new Plan(pose,Map.copyOf(cells),Map.copyOf(piles));
    }

    void build(NaturalChunkGenerator gen,NaturalIslands.Island island,LevelHeightAccessor level,
               RandomState random,ChunkAccess chunk) {
        var candidate=plan(gen,island,level,random);
        if(candidate.isEmpty())return;
        var plan=candidate.get();
        long key=chunk.getPos().toLong();
        boolean obstructed=false;
        for(var cell:plan.cells.getOrDefault(key,List.of())) {
            var old=chunk.getBlockState(cell.point());
            if(old.equals(cell.state()))continue;
            if(!old.isAir() && !old.canBeReplaced()) {obstructed=true;continue;}
            if(!old.getFluidState().isEmpty()) {obstructed=true;continue;}
            chunk.setBlockState(cell.point(),cell.state(),false);
            if(chunk instanceof ProtoChunk && cell.state().hasBlockEntity()) {
                var tag=new CompoundTag();
                tag.putString("id","DUMMY");
                tag.putInt("x",cell.point().getX());
                tag.putInt("y",cell.point().getY());
                tag.putInt("z",cell.point().getZ());
                chunk.setBlockEntityNbt(tag);
            }
        }
        if(obstructed)LogUtils.getLogger().warn("SMP ilha_dos_palhacos terrain obstructs occupied cells in {}",chunk.getPos());
        for(var head:plan.piles.getOrDefault(key,List.of())) {
            if(chunk.getBlockState(head).isAir())continue;
            for(int n=1;n<=17;n++) {
                var p=head.below(n);
                if(!chunk.getBlockState(p).isAir())break;
                chunk.setBlockState(p,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),false);
            }
        }
        var chest=plan.anchor(SmpClownModel.get().cache());
        if(chunk instanceof ProtoChunk && key==ChunkPos.asLong(chest) && chunk.getBlockState(chest).is(Blocks.CHEST)) {
            var tag=new CompoundTag();
            tag.putString("id","minecraft:chest");
            tag.putInt("x",chest.getX());
            tag.putInt("y",chest.getY());
            tag.putInt("z",chest.getZ());
            tag.putString("LootTable","minecraft:chests/simple_dungeon");
            tag.putLong("LootTableSeed",island.salt()^chest.asLong());
            chunk.setBlockEntityNbt(tag);
        }
    }
}
