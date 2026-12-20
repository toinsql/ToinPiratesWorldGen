package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import static net.minecraft.world.level.block.Blocks.*;

/** A sheltered farm valley. Coordinates are relative to the island centre. */
final class SmpFields {
    static int floor(int x,int z) {
        if (Math.abs(x)<=10 && Math.abs(z+16)<=12) return 78;
        return 76-Math.floorDiv(z+5,11)+Math.floorDiv(Math.abs(x)+5,22);
    }

    static void decorate(ChunkAccess chunk, NaturalIslands.Island island) {
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        var barn = SmpModels.coastal("campos_barn",0);
        if (barn!=null) new SmpModels.Placement(barn,island.x(),77,island.z()-16).draw(chunk,pos);
        long salt = island.salt();
        for (int a=0;a<16;a++) for (int b=0;b<16;b++) {
            int wx=cp.getBlockX(a), wz=cp.getBlockZ(b);
            int x=wx-island.x(), z=wz-island.z();
            double inland=island.interior(wx,wz);
            if (Math.abs(x)>52 || z< -39 || z>61 || inland<0 || Math.abs(x)<=7 && Math.abs(z+16)<=9) continue;
            int y=floor(x,z);
            if (y<65) continue;
            pos.set(wx,y,wz);
            // Preserve vegetation and structures at the actual planting cell.
            var state=chunk.getBlockState(pos);
            var soil=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
            boolean silt=soil.getNamespace().equals("regions_unexplored")
                    && (soil.getPath().equals("silt_grass_block") || soil.getPath().equals("silt_dirt"));
            if(!(silt || state.is(GRASS_BLOCK) || state.is(DIRT) || state.is(COARSE_DIRT))
                    || !chunk.getBlockState(pos.above()).isAir())continue;
            double path = 4*Math.sin(z/13.)+2*Math.sin(z/7.);
            long grain = net.minecraft.util.Mth.getSeed(wx,0,wz) ^ salt;
            if (Math.abs(x-path)<=1.6 && z>=-6 && z<=55 || Math.abs(z-22)<=1 && Math.abs(x)<=32 && Math.abs(x-path)<32) {
                chunk.setBlockState(pos, (grain%5==0?COARSE_DIRT:DIRT_PATH).defaultBlockState(),false);
                continue;
            }
            if (Math.abs(x-Math.round(path))==3 && z>=0 && z<=55 && z%16==0
                    && chunk.getBlockState(pos.above(2)).isAir() && chunk.getBlockState(pos.above(3)).isAir()) {
                for (int h=1;h<=2;h++) chunk.setBlockState(pos.setY(y+h),SPRUCE_FENCE.defaultBlockState(),false);
                chunk.setBlockState(pos.setY(y+3),LANTERN.defaultBlockState(),false);
                continue;
            }
            // On each terrace the outer rows taper into the barley. Keep every crop
            // within four blocks of a covered source at the same elevation.
            int row=Math.floorDiv(z+5,11);
            if(row< -3 || row>5 || row==2 || inland<34)continue;
            int side=x<0?-1:1;
            int shift=Math.floorMod(net.minecraft.util.Mth.getSeed(side,row,(int)salt),3)-1;
            int col=Math.floorDiv(Math.abs(x)-shift+4,9);
            int u=Math.abs(x)-shift-9*col, v=z-11*row;
            if(col<1 || col>5 || row<=0 && col<3 || Math.abs(v)>4)continue;
            int sourceX=side*(9*col+shift);
            if(floor(sourceX,row*11)!=y || island.interior(island.x()+sourceX,island.z()+row*11)<34)continue;
            double fringe=37+9*Math.sin(z*.09+side*(salt&7))-Math.abs(v)*.9
                    +6*NaturalIslands.noise(salt,wx/19.,wz/19.);
            // Preserve native pockets of barley between the beds. Keep the central
            // irrigation source if any adjacent cells in the bed are cultivated.
            double pocket=NaturalIslands.noise(salt^917L,wx/13.,wz/13.);
            if((u!=0 || v!=0) && (pocket<-.24 || Math.abs(x)>fringe))continue;
            if(Math.abs(x)>fringe && u>0)continue;
            if(col==5 && 45+shift>44+4*Math.sin(row*11*.13+side*(salt&7)))continue;
            {
                if (u==0 && v==0) {
                    chunk.setBlockState(pos,OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),false);
                } else {
                    chunk.setBlockState(pos,FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7),false);
                    CropBlock crop=(CropBlock)switch (Math.floorMod(salt+col*3+row+(x<0?2:0),9)) {
                        case 0 -> CARROTS;
                        case 1 -> POTATOES;
                        default -> WHEAT;
                    };
                    chunk.setBlockState(pos.setY(y+1),crop.getStateForAge(crop.getMaxAge()),false);
                }
                continue;
            }
        }
    }
}
