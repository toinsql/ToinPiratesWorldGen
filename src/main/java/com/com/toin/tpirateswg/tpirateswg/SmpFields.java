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
            double path = Math.sin(z/10.);
            long grain = net.minecraft.util.Mth.getSeed(wx,0,wz) ^ salt;
            if (Math.abs(x-path)<=1.6 && z>=-6 && z<=55 || Math.abs(z-22)<=1 && Math.abs(x)<=44) {
                chunk.setBlockState(pos, (grain%5==0?COARSE_DIRT:DIRT_PATH).defaultBlockState(),false);
                continue;
            }
            if (Math.abs(x)==3 && z>=0 && z<=55 && z%16==0) {
                for (int h=1;h<=2;h++) chunk.setBlockState(pos.setY(y+h),SPRUCE_FENCE.defaultBlockState(),false);
                chunk.setBlockState(pos.setY(y+3),LANTERN.defaultBlockState(),false);
                continue;
            }
            // A level 9x9 bed with one covered source in its centre. The rim separates terraces.
            int row=Math.floorDiv(z+5,11), col=Math.floorDiv(Math.abs(x)+5,11);
            int u=Math.abs(x)-11*col, v=z-11*row;
            if (row>=-3 && row<=5 && col>=1 && col<=4 && Math.abs(u)<=4 && Math.abs(v)<=4
                    && row!=2 && (row>0 || col>=3) && inland>=34) {
                if (u==0 && v==0) {
                    chunk.setBlockState(pos,OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),false);
                } else {
                    chunk.setBlockState(pos,FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7),false);
                    CropBlock crop=(CropBlock)switch (Math.floorMod(salt+col*3+row+(x<0?2:0),7)) {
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
