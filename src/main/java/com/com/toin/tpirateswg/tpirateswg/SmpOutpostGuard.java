package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Keeps an early, fitted outpost intact while this chunk still receives worldgen writes. */
public final class SmpOutpostGuard {
    public interface Access {
        void tpirateswg$protectOutpost(Map<Long,BlockState> cells);
    }

    private SmpOutpostGuard() {}

    static void reserve(ChunkAccess chunk,int kind,String name,SmpModels.Placement placed,int turn) {
        if(!(chunk instanceof Access guard) || !applies(kind,name))return;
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
        SmpShipyardSite.protectOutpostApproach(chunk,kind,name,placed,cells);
        if(!cells.isEmpty())guard.tpirateswg$protectOutpost(Map.copyOf(cells));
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
        if(SmpSavannaCamp.appliesGuard(kind,name))return true;
        return kind==SmpPorts.kind("ilha_do_cassino") && name.equals("bard")
                || kind==SmpPorts.kind("ilha_pirata") && (name.equals("tent") || name.equals("fishing"))
                || kind==SmpPorts.kind("ilha_real_dominada") && (name.equals("rt_shepherd_1") || name.equals("archery"))
                || SmpShipyardSite.appliesGuard(kind,name)
                || SmpWoodlandCamp.appliesGuard(kind,name)
                || SmpSeasonCamp.appliesGuard(kind,name);
    }
}
