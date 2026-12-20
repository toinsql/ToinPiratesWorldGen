package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;

/** Keeps an early, fitted outpost intact while this chunk still receives worldgen writes. */
public final class SmpOutpostGuard {
    public interface Access {
        void tpirateswg$protectOutpost(Map<Long,BlockState> cells);
        void tpirateswg$extendOutpost(Map<Long,BlockState> cells);
    }

    private SmpOutpostGuard() {}

    static void reserve(ChunkAccess chunk,int kind,String name,SmpModels.Placement placed,int turn) {
        boolean clownDiscovery=kind==SmpClownPlacement.KIND && name.startsWith("palhacos_");
        if(!(chunk instanceof Access guard) || !(clownDiscovery || applies(kind,name)))return;
        var model=placed.model;
        int area=model.width()*model.length();
        var floor=new java.util.BitSet(area);
        var roof=new java.util.BitSet(area);
        var cells=new HashMap<Long,BlockState>();
        for(var cell:model.cells()) {
            if(cell.state().isAir())continue;
            var pos=new BlockPos(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z());
            if(!chunk.getBlockState(pos).equals(cell.state()))continue;
            cells.put(pos.asLong(),cell.state());
            int column=cell.z()*model.width()+cell.x();
            if(cell.y()==0)floor.set(column);
            if(cell.y()>=3)roof.set(column);
        }
        // Protect only the two empty walking cells between an actual floor and
        // overhead construction. Unbuilt gaps and open sky remain in the biome.
        floor.and(roof);
        for(int col=floor.nextSetBit(0);col>=0;col=floor.nextSetBit(col+1)) {
            var foot=new BlockPos(placed.x+col%model.width(),placed.y,placed.z+col/model.width());
            for(int y=1;y<=2;y++) {
                var air=foot.above(y);
                if(chunk.getBlockState(air).isAir())cells.putIfAbsent(air.asLong(),Blocks.AIR.defaultBlockState());
            }
        }
        if(isDominadaRange(kind,name)) {
            for(var air:firingLane(placed,turn)) {
                if(chunk.getBlockState(air).isAir())cells.putIfAbsent(air.asLong(),Blocks.AIR.defaultBlockState());
            }
        }
        if(kind==SmpPorts.kind("ilha_pirata") && name.equals("tent"))
            SmpPirateCove.reserveTentEntrance(chunk,placed,turn,cells);
        SmpShipyardSite.protectOutpostApproach(chunk,kind,name,placed,cells);
        if(!cells.isEmpty())guard.tpirateswg$protectOutpost(Map.copyOf(cells));
    }

    static void reserveRoute(NaturalChunkGenerator gen,NaturalIslands.Island island,
                             WorldGenRegion region,RandomState random,ChunkAccess chunk) {
        var district=SmpPorts.get(island.biomeIndex());
        if(district==null || !district.routes() || !SmpRoutes.nearby(district,island,chunk.getPos()))return;
        switch(district.id()) {
            case "ilha_da_grecia", "ilha_dos_espadachins", "ilha_dos_correios",
                 "ilha_dos_peixes", "ilha_da_musica", "ilha_dos_homens" ->
                    gen.routes.protect(gen,island,region,random,chunk);
            default -> { }
        }
    }

    static void protect(ChunkAccess chunk,SmpRoutes.Site site) {
        if(!(chunk instanceof Access guard))return;
        var bounds=chunk.getPos();
        var model=site.model();
        if(Math.abs(bounds.getMiddleBlockX()-site.x())>8+model.width()/2
                || Math.abs(bounds.getMiddleBlockZ()-site.z())>8+model.length()/2)return;
        var states=new HashMap<Long,BlockState>();
        var floors=new HashMap<Long,Integer>();
        var ceilings=new HashMap<Long,Integer>();
        for(var cell:model.cells()) {
            var state=cell.state();
            if(state.isAir())continue;
            var pos=site.at(cell);
            if(!bounds.equals(new ChunkPos(pos)))continue;
            states.put(pos.asLong(),state);
            if(!state.blocksMotion() || state.is(net.minecraft.tags.BlockTags.LOGS)
                    || state.is(net.minecraft.tags.BlockTags.LEAVES))continue;
            long column=BlockPos.asLong(pos.getX(),0,pos.getZ());
            if(cell.y()<=3) floors.merge(column,pos.getY(),Math::min);
            if(cell.y()>=3) ceilings.merge(column,pos.getY(),Math::max);
        }
        // Leave every unsheltered column untouched, including planted courtyards.
        for(var entry:floors.entrySet()) {
            int high=ceilings.getOrDefault(entry.getKey(),entry.getValue());
            var base=BlockPos.of(entry.getKey());
            for(int y=entry.getValue()+1;y<high;y++) {
                var pos=new BlockPos(base.getX(),y,base.getZ());
                if(states.containsKey(pos.asLong()))continue;
                var old=chunk.getBlockState(pos);
                if(old.is(net.minecraft.tags.BlockTags.LOGS) || old.is(net.minecraft.tags.BlockTags.LEAVES)) {
                    chunk.setBlockState(pos,Blocks.AIR.defaultBlockState(),false);
                    old=chunk.getBlockState(pos);
                }
                if(old.isAir())states.put(pos.asLong(),Blocks.AIR.defaultBlockState());
            }
        }
        if(!states.isEmpty())guard.tpirateswg$protectOutpost(Map.copyOf(states));
    }

    static boolean canFitRange(ChunkAccess chunk,int kind,String name,SmpModels.Placement placed,int turn) {
        if(!isDominadaRange(kind,name))return true;
        var lane=firingLane(placed,turn);
        if(lane.size()!=10)return false;
        var pos=chunk.getPos();
        for(var cell:lane) {
            if((cell.getX()>>4)!=pos.x || (cell.getZ()>>4)!=pos.z || !chunk.getBlockState(cell).isAir())
                return false;
        }
        return true;
    }

    private static List<BlockPos> firingLane(SmpModels.Placement placed,int turn) {
        var direction=Direction.WEST;
        for(int n=0;n<Math.floorMod(turn,4);n++)direction=direction.getClockWise();
        var lane=new ArrayList<BlockPos>(10);
        for(var cell:placed.model.cells()) {
            if(!cell.state().is(Blocks.TARGET))continue;
            var target=new BlockPos(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z());
            for(int distance=1;distance<=4;distance++)lane.add(target.relative(direction,distance));
            lane.add(target.relative(direction,4).below());
        }
        return lane;
    }

    private static boolean isDominadaRange(int kind,String name) {
        return kind==SmpPorts.kind("ilha_real_dominada") && name.equals("archery");
    }

    private static boolean applies(int kind,String name) {
        if(kind==SmpPorts.kind("ilha_do_parque") || kind==SmpPorts.kind("ilha_das_mares")
                || kind==SmpPorts.kind("ilha_do_farol")
                || kind==SmpTerrain.GUITAR)return true;
        if(SmpRepeatBiomes.guard(kind,name) || SmpSavannaCamp.appliesGuard(kind,name))return true;
        return kind==SmpPorts.kind("ilha_do_cassino") && (name.equals("bard")
                    || name.equals("bandstand") || name.startsWith("cassino_"))
                || kind==SmpPorts.kind("ilha_pirata") && (name.equals("tent") || name.equals("fishing")
                    || name.startsWith("pirata_"))
                || kind==SmpPorts.kind("ilha_real_dominada") && (name.equals("rt_shepherd_1")
                    || name.equals("archery") || SmpRealDominadaLanding.forestOutpost(name))
                || SmpShipyardSite.appliesGuard(kind,name)
                || SmpWoodlandCamp.appliesGuard(kind,name)
                || SmpSeasonCamp.appliesGuard(kind,name);
    }
}
