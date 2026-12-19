package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import static net.minecraft.world.level.block.Blocks.*;

/** Basalt strata around the open bandstand. No imported terrain or inhabited tree. */
final class SmpUmbrella {
    private record Bank(NaturalIslands.Island island,int x,int z) {}
    private static final ThreadLocal<Bank> LAST=new ThreadLocal<>();

    static int shore(NaturalIslands.Island island,int x) {
        var last=LAST.get();
        if(last!=null && island.equals(last.island) && x==last.x)return last.z;
        int lo=island.z(),hi=lo+(int)(island.radius()*1.3)+128;
        while(hi-lo>1) {
            int mid=lo+(hi-lo)/2;
            if(island.interior(x,mid)>25)lo=mid;
            else hi=mid;
        }
        LAST.set(new Bank(island,x,lo));
        return lo;
    }

    static void grow(ChunkAccess chunk, SmpRoutes.Site hub, long seed) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-hub.x())>52 || Math.abs(cp.getMiddleBlockZ()-hub.z())>52)return;
        var at=new BlockPos.MutableBlockPos();
        for(int wx=cp.getMinBlockX(); wx<=cp.getMaxBlockX(); wx++)
            for(int wz=cp.getMinBlockZ(); wz<=cp.getMaxBlockZ(); wz++) {
                int x=wx-hub.x(),z=wz-hub.z();
                double r=Math.hypot(x,z);
                double grain=NaturalIslands.noise(seed^451,x/5.,z/5.);
                double swell=NaturalIslands.noise(seed^452,x/14.,z/14.);
                double rim=36+4*swell+2*grain-r;
                if(rim<0)continue;
                int roll=Math.floorMod(net.minecraft.util.Mth.getSeed(wx,(int)seed,wz),997);
                int top=32+(int)Math.round(1.6*swell+grain-r*r/360);
                int floor=top-1-(int)Math.min(3,rim*.18);
                // Four roots touch the planted corners, outside every approach to the stage.
                int root=Math.max(Math.abs(x),Math.abs(z));
                boolean leg=Math.abs(x)==3 && Math.abs(z)==3;
                double rib=Math.cos(8*Math.atan2(z,x)+grain*.48);
                int base=leg?1:root<=3?10:Math.min(floor,11+(int)Math.ceil((r-3)*(rib>.64?.8:2.6)));
                boolean pendant=r>7 && rim>4 && roll%61==0;
                int drop=pendant?Math.max(0,base-9-roll%4):rim<5 && roll%4==0?2+roll%7:0;
                // At the seaward lip only release a spring if the whole fall meets open water.
                if(z>18 && rim<2 && drop==0 && Math.abs(x)>7 && swell>-.3) {
                    int y=hub.y()+base-1;
                    while(y>62 && chunk.getBlockState(at.set(wx,y,wz)).isAir())y--;
                    if(y==62 && chunk.getBlockState(at.set(wx,y,wz)).is(WATER)) {
                        at.set(wx,hub.y()+base-1,wz);
                        chunk.setBlockState(at,WATER.defaultBlockState(),false);
                        chunk.markPosForPostprocessing(at.immutable());
                    }
                }
                for(int h=top;h>=base-drop;h--) {
                    at.set(wx,hub.y()+h,wz);
                    if(!chunk.getBlockState(at).isAir())continue;
                    var stone=pendant && h==base-drop || leg && h==6 ? SHROOMLIGHT:
                            h<base?MANGROVE_ROOTS:h==top?MOSS_BLOCK:
                            h==base && roll%29==0?SHROOMLIGHT:
                            h<floor? (grain>.16?MUDDY_MANGROVE_ROOTS:BASALT):
                            h==floor+1?TUFF:grain>.32?MOSS_BLOCK:SMOOTH_BASALT;
                    chunk.setBlockState(at,stone.defaultBlockState(),false);
                }
                int crown=2+(int)Math.round(2*swell+2*grain);
                for(int n=1;n<=crown;n++) {
                    at.set(wx,hub.y()+top+n,wz);
                    if(!chunk.getBlockState(at).isAir())break;
                    var leaves=roll%13==0?FLOWERING_AZALEA_LEAVES:JUNGLE_LEAVES;
                    chunk.setBlockState(at,leaves.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true),false);
                }
            }
    }
}
