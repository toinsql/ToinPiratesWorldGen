package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkAccess;

import static net.minecraft.world.level.block.Blocks.*;

/** Author drawings autor-1912. The lower car, cache and finish clue share one axis. */
final class SmpParkRides {
    static final int TRACK_X=7,TRACK_Z=-7;

    private final ChunkAccess chunk;
    private final int ox,oy,oz;
    private final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();

    SmpParkRides(ChunkAccess chunk,int x,int y,int z) {
        this.chunk=chunk;
        ox=x;
        oy=y;
        oz=z;
    }

    private void set(int x,int h,int z,Block b) {
        put(x,h,z,b.defaultBlockState());
    }

    private void put(int x,int h,int z,BlockState state) {
        if(((ox+x)>>4)!=chunk.getPos().x || ((oz+z)>>4)!=chunk.getPos().z)return;
        int wx=ox+x,wz=oz+z;
        if(h==0 && state.isSolid()) {
            // Support actual platforms and frame members from the existing slope.
            for(int y=oy-1;y>=Math.max(63,oy-18);y--) {
                pos.set(wx,y,wz);
                if(!chunk.getBlockState(pos).isAir())break;
                chunk.setBlockState(pos,STRIPPED_SPRUCE_LOG.defaultBlockState(),false);
            }
        }
        chunk.setBlockState(pos.set(wx,oy+h,wz),state,false);
    }

    void build() {
        wheel();
        new SmpParkRides(chunk,ox+TRACK_X,oy,oz+TRACK_Z).stationAndTrack();
        // Follow the brass studs from the accessible car to the station's open side.
        for(int x=1;x<=14+TRACK_X;x++)set(x,0,1,x%4==2?CUT_COPPER:STONE_BRICKS);
        for(int z=0;z>=-6+TRACK_Z;z--)set(14+TRACK_X,0,z,z%4==0?CUT_COPPER:STONE_BRICKS);
    }

    private void stationAndTrack() {
        coaster();
        // Keep the platform beside the starting rail, at the same level as its support.
        for(int x=11;x<=15;x++)for(int z=-6;z<=-5;z++)set(x,0,z,SPRUCE_PLANKS);
        for(int x:new int[]{11,15}) {
            for(int h=1;h<=4;h++)set(x,h,-5,STRIPPED_SPRUCE_LOG);
            set(x,5,-5,RED_NETHER_BRICKS);
            set(x,4,-6,SHROOMLIGHT);
        }
        for(int x=12;x<=14;x++)set(x,5,-5,RED_NETHER_BRICKS);

    }

    private void wheel() {
        // 25 wide, y=0..28, z=-6..-2. The ramp extends into the forecourt.
        for(int x=-12;x<=12;x++)for(int z=-6;z<=-2;z++) {
            set(x,0,z,(x+z)%7==0?MOSSY_STONE_BRICKS:STONE_BRICKS);
            if(z==-2 && Math.abs(x)>4)set(x,1,z,IRON_BARS);
        }
        for(int sign:new int[]{-1,1}) {
            for(int z:new int[]{-6,-4}) {
                for(int h=1;h<=16;h++) {
                    int x=sign*(int)Math.round((16-h)*.47);
                    set(x,h,z,h<4?POLISHED_ANDESITE:h%4==0?CUT_COPPER:WAXED_WEATHERED_CUT_COPPER);
                    if(h<=3)set(x+sign,h,z,STONE_BRICKS);
                }
            }
            int x=sign*12;
            for(int h=1;h<=4;h++)set(x,h,-2,h==1?STONE_BRICKS:DARK_OAK_FENCE);
            set(x,5,-2,LANTERN);
        }
        for(int x=-12;x<=12;x++)for(int v=-12;v<=12;v++) {
            double r=Math.hypot(x,v);
            if(Math.abs(r-12)<.58 || Math.abs(r-6)<.53)
                set(x,16+v,-5,Math.abs(x+v)%4==0?WAXED_EXPOSED_CUT_COPPER:WAXED_WEATHERED_CUT_COPPER);
        }
        for(int n=0;n<12;n++) {
            double a=n*Math.PI/6;
            for(int t=0;t<=24;t++) {
                int x=(int)Math.round(Math.sin(a)*t/2),h=16-(int)Math.round(Math.cos(a)*t/2);
                set(x,h,-5,t>=23?CUT_COPPER:WAXED_EXPOSED_CUT_COPPER);
            }
            int u=(int)Math.round(Math.sin(a)*6),v=16-(int)Math.round(Math.cos(a)*6);
            set(u,v,-4,SHROOMLIGHT);
            int x=(int)Math.round(Math.sin(a)*11),h=16-(int)Math.round(Math.cos(a)*11);
            set(x,h,-4,CUT_COPPER);
            car(x,h,n==0);
        }
        for(int x=-2;x<=2;x++)for(int v=-2;v<=2;v++) {
            if(Math.abs(x)+Math.abs(v)>3)continue;
            set(x,16+v,-4,WAXED_WEATHERED_CUT_COPPER);
            set(x,16+v,-3,x==0 || v==0?YELLOW_CONCRETE:CUT_COPPER);
        }
        set(0,16,-2,SHROOMLIGHT);
        set(0,-1,-3,GOLD_BLOCK);
        // Boarding ramp, recessed wicket to the right and copper canopy.
        put(0,1,0,SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        set(0,1,-1,STONE_BRICKS);
        put(0,2,-1,SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.NORTH));
        for(int sign:new int[]{-1,1}) {
            for(int z=-1;z<=0;z++) {
                set(sign,1,z,CUT_COPPER);
                set(sign,2,z,DARK_OAK_FENCE);
            }
            for(int h=1;h<=5;h++)set(sign*3,h,-2,STRIPPED_DARK_OAK_LOG);
            set(sign*2,4,-2,SHROOMLIGHT);
        }
        for(int x=-4;x<=4;x++)set(x,Math.abs(x)<=1?6:5,-2,WAXED_WEATHERED_CUT_COPPER);
        for(int h=1;h<=3;h++)set(4,h,-2,STRIPPED_SPRUCE_LOG);
        for(int x=2;x<=4;x++)set(x,3,-1,WAXED_EXPOSED_CUT_COPPER);
        set(3,1,-1,BARREL);
        set(3,2,-1,LANTERN);
        set(-3,1,-1,SPRUCE_STAIRS);
    }

    private void car(int x,int h,boolean boarding) {
        for(int u=-1;u<=1;u++)for(int z=-4;z<=-2;z++) {
            set(x+u,h-3,z,boarding?RED_TERRACOTTA:DARK_OAK_PLANKS);
            set(x+u,h,z,u==0?BIRCH_PLANKS:BIRCH_SLAB);
            if(u!=0) {
                set(x+u,h-2,z,IRON_BARS);
                if(z!=-3)set(x+u,h-1,z,DARK_OAK_FENCE);
            }
        }
        set(x,h-2,-4,SPRUCE_STAIRS);
        if(!boarding)set(x,h-2,-2,IRON_BARS);
        set(x,h,-2,SHROOMLIGHT);
    }

    // Local support height, with a horizontal rail on each of the four corners.
    static int height(int x,int z) {
        if(z==-7)return Math.clamp(9-x,0,24);
        if(z==-15)return Math.clamp(16-x,1,31);
        return x<0?24+(-8-z):Math.min(3,Math.min(-8-z,z+15));
    }

    private void coaster() {
        for(int x=-16;x<=16;x++)for(int z=-15;z<=-7;z++) {
            boolean end=Math.abs(x)==16,front=z==-7,back=z==-15;
            if(!end && !front && !back)continue;
            int h=height(x,z);
            int column=end?z+15:x+16;
            for(int v=0;v<h;v++) {
                int u=column%4;
                if(u==0 || v%6==0 || u==v%6 && column%8<4
                        || 4-u==v%6 && column%8>=4 || v==h-1)
                    set(x,v,z,v==0?STONE_BRICKS:u==0?STRIPPED_SPRUCE_LOG:
                            v%6==0 || v==h-1?SPRUCE_PLANKS:OAK_LOG);
            }
            boolean corner=end && (front || back);
            RailShape shape;
            if(corner)shape=x>0?(front?RailShape.NORTH_WEST:RailShape.SOUTH_WEST)
                    :(front?RailShape.NORTH_EAST:RailShape.SOUTH_EAST);
            else if(end)shape=height(x,z-1)>h
                    ?RailShape.ASCENDING_NORTH:height(x,z+1)>h?RailShape.ASCENDING_SOUTH:RailShape.NORTH_SOUTH;
            else shape=height(x-1,z)>h?RailShape.ASCENDING_WEST:RailShape.EAST_WEST;
            boolean power=!corner && (shape.isAscending() || column%3==0 || x==12 || z==-11);
            // Adjacent powered rails carry current along the incline. Keep the timber fascia visible.
            boolean feed=power && (!shape.isAscending() || column%4==0 || x==0 || z==-11 || column==1);
            set(x,h,z,feed?REDSTONE_BLOCK:SPRUCE_PLANKS);
            put(x,h+1,z,power?POWERED_RAIL.defaultBlockState().setValue(PoweredRailBlock.SHAPE,shape)
                    .setValue(PoweredRailBlock.POWERED,true):RAIL.defaultBlockState().setValue(RailBlock.SHAPE,shape));
        }
        // Stone footings and cross ties at the high end, outside the running envelope.
        for(int x=-15;x<=-3;x+=4) {
            int high=height(x,-7);
            for(int z=-14;z<=-8;z++)for(int v=0;v<high;v++) {
                int u=z+15;
                if(u==4 || v%6==0 || v==high-1 || v%6==u%4)
                    set(x,v,z,v==0?STONE_BRICKS:u==4?DARK_OAK_LOG:SPRUCE_PLANKS);
            }
            set(x,high,-8,SPRUCE_PLANKS);
            set(x,high+1,-8,LANTERN);
        }
        for(int x=9;x<=15;x++)for(int z=-11;z<=-8;z++) {
            set(x,0,z,SPRUCE_PLANKS);
            if((x==9 || x==15) && (z==-11 || z==-8)) {
                for(int v=1;v<=4;v++)set(x,v,z,v==1?STONE_BRICKS:STRIPPED_SPRUCE_LOG);
            }
        }
        for(int x=9;x<=15;x++)for(int z=-11;z<=-7;z++) {
            int rise=(3-Math.abs(x-12))/2;
            set(x,5+rise,z,z==-7 || z==-11?OAK_PLANKS:RED_NETHER_BRICKS);
            if(Math.abs(x-12)==2 && (z==-8 || z==-11))set(x,4,z,SHROOMLIGHT);
        }
        set(11,1,-10,BARREL);
        set(11,2,-10,LANTERN);
    }
}
