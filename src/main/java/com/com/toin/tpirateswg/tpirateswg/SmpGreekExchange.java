package com.com.toin.tpirateswg.tpirateswg;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import static net.minecraft.world.level.block.Blocks.*;

/** Author's templo-comercial.png, looking north from the sea. */
final class SmpGreekExchange {
    static final String NAME="ilha_da_grecia_templo";
    private final Map<BlockPos,BlockState> cells=new LinkedHashMap<>();
    private static final class Hall {
        static final SmpModels.Model MODEL=new SmpGreekExchange().build();
    }

    static SmpModels.Model model(int turn) {
        var m=Hall.MODEL;
        for(int n=0;n<Math.floorMod(turn,4);n++)m=m.clockwise();
        return m;
    }

    static double seaView(SmpRoutes.Site hall,NaturalIslands.Island island,
                          SmpRouteHeights heights,int coastZ) {
        int water=hall.z()+140;
        for(int z=hall.z()+18;z<hall.z()+210;z+=4) {
            if(z<coastZ-24)continue;
            if(heights.at(hall.x(),z)<=63 && heights.at(hall.x(),z+8)<=63) {
                water=z+8;
                break;
            }
        }
        int span=water-hall.z();
        double obstruction=0;
        for(int step=18;step<span;step+=4) {
            double top=hall.y()+14.;
            double sight=top+(65.-top)*step/span;
            for(int side:new int[]{-8,0,8}) {
                int land=heights.at(hall.x()+side,hall.z()+step);
                // On a dry rise allow for the wooded skyline as well as the rock itself.
                if(land>=68)land+=9;
                obstruction=Math.max(obstruction,land-sight);
            }
        }
        double inland=island.interior(hall.x(),hall.z());
        return 10*obstruction+Math.max(0,inland-56)*2.4+Math.max(0,hall.y()-82)*1.8;
    }

    static final int SUPPORT_DEPTH=3;

    static void support(SmpRoutes.Site hall,net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-hall.x())>20 || Math.abs(cp.getMiddleBlockZ()-hall.z())>26)return;
        for(var cell:hall.model().cells()) {
            if(cell.y()!=0)continue;
            var at=hall.at(cell);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(at)))continue;
            for(int depth=1;depth<=SUPPORT_DEPTH;depth++) {
                var foot=at.below(depth);
                var found=chunk.getBlockState(foot);
                if(found.isFaceSturdy(chunk,foot,Direction.UP)) {
                    for(int step=1;step<depth;step++)
                        chunk.setBlockState(at.below(step),QUARTZ_BRICKS.defaultBlockState(),false);
                    break;
                }
                if(!found.isAir())break;
            }
        }
    }

    private void put(int x,int y,int z,Block b) { put(x,y,z,b.defaultBlockState()); }
    private void put(int x,int y,int z,BlockState s) {
        if(Math.abs(x)>12 || y<0 || y>=18 || z<0 || z>=35)throw new IllegalArgumentException();
        cells.put(new BlockPos(x+12,y,z),s);
    }

    private void column(int x,int z) {
        for(int y=3;y<=9;y++)put(x,y,z,y==3 || y==9?CHISELED_QUARTZ_BLOCK:QUARTZ_PILLAR);
        for(var d:Direction.Plane.HORIZONTAL) {
            int u=x+d.getStepX(),v=z+d.getStepZ();
            put(u,3,v,QUARTZ_SLAB);
            put(u,9,v,QUARTZ_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
        }
    }

    private void light(int x,int z) {
        for(int y=9;y<=11;y++)put(x,y,z,CHAIN);
        put(x,8,z,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
    }

    private void stall(int x,int z,Block trade) {
        for(int i=-1;i<=1;i++) {
            put(x,3,z+i,i==0?trade:SPRUCE_PLANKS);
            put(x-Integer.signum(x),3,z+i,BLUE_CARPET);
            put(x,6,z+i,i==0?WHITE_WOOL:BLUE_WOOL);
        }
        for(int i:new int[]{-1,1}) {
            put(x,4,z+i,DARK_OAK_FENCE);
            put(x,5,z+i,DARK_OAK_FENCE);
        }
    }

    private SmpModels.Model build() {
        for(int x=-12;x<=12;x++)for(int z=0;z<=31;z++) {
            for(int y=0;y<=2;y++)put(x,y,z,y==2?SMOOTH_QUARTZ:QUARTZ_BRICKS);
            boolean edge=Math.abs(x)==12 || z==0 || z==31;
            if(edge) {
                put(x,10,z,QUARTZ_BRICKS);
                put(x,11,z,(x+z)%3==0?CHISELED_QUARTZ_BLOCK:BLUE_GLAZED_TERRACOTTA);
            }
            put(x,12,z,SMOOTH_QUARTZ);
            int h=17-(Math.abs(x)+2)/3;
            if(z==1 || z==30)for(int y=13;y<h;y++)put(x,y,z,QUARTZ_BRICKS);
            int band=Math.abs(x)%3;
            if(Math.abs(x)==12)put(x,h,z,BRICK_SLAB);
            else if(x!=0 && band==2 && z>0 && z<31)
                put(x,h,z,BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
                        x<0?Direction.EAST:Direction.WEST));
            else put(x,h,z,BRICKS);
            if(h>13)put(x,h-1,z,edge?QUARTZ_BRICKS:TERRACOTTA);
        }
        for(int x=-4;x<=4;x++)for(int step=0;step<3;step++) {
            for(int y=0;y<step;y++)put(x,y,34-step,QUARTZ_BRICKS);
            put(x,step,34-step,QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        }
        for(int side:new int[]{-1,1}) {
            for(int z=1;z<=29;z+=4)column(11*side,z);
            for(int x:new int[]{4,8})for(int z:new int[]{1,29})column(side*x,z);
            for(int z:new int[]{5,11,17,23,28})light(6*side,z);
            light(2*side,29);
            for(int y=5;y<=10;y++)for(int x=5;x<=6;x++)put(x*side,y,30,
                    y==10?DARK_OAK_PLANKS:y==5?YELLOW_TERRACOTTA:y==7 && x==5?WHITE_CONCRETE:BLUE_WOOL);
            for(int z:new int[]{5,11,17,23})stall(side*8,z,z==11?LOOM:BARREL);
            stall(side*3,10,side>0?CARTOGRAPHY_TABLE:SMITHING_TABLE);
            stall(side*3,18,side>0?FLETCHING_TABLE:BARREL);
            for(int x:new int[]{5,10}) {
                put(side*x,3,31,CHISELED_QUARTZ_BLOCK);
                put(side*x,4,31,POTTED_OAK_SAPLING);
            }
            put(3*side,14,31,CHAIN);
            put(3*side,13,31,YELLOW_TERRACOTTA);
            for(int x:new int[]{2,4})put(side*x,13,31,
                    WAXED_CUT_COPPER_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
        }
        for(int x=-3;x<=3;x++)put(x,15,31,YELLOW_CONCRETE);
        for(int y=13;y<=16;y++)put(0,y,31,YELLOW_CONCRETE);
        var result=cells.entrySet().stream().map(e->new SmpModels.Cell(e.getKey().getX(),
                e.getKey().getY(),e.getKey().getZ(),e.getValue())).toArray(SmpModels.Cell[]::new);
        return new SmpModels.Model(25,35,result);
    }
}
