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

    static boolean covers(double inland) {
        return inland>=-9;
    }

    static int roofY(NaturalIslands.Island island,int x,int z,double inland) {
        double dome=NaturalIslands.fade(Math.clamp(inland/(island.radius()*.85),0,1));
        double relief=NaturalIslands.noise(island.salt()^452,x/84.,z/84.);
        return 226+(int)Math.round(46*dome+6*relief);
    }

    static void grow(ChunkAccess chunk,NaturalIslands.Island island,int approachX) {
        var cp=chunk.getPos();
        int span=(int)Math.ceil(island.radius())+32;
        if(Math.abs(cp.getMiddleBlockX()-island.x())>span || Math.abs(cp.getMiddleBlockZ()-island.z())>span)return;
        var at=new BlockPos.MutableBlockPos();
        long seed=island.salt();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
            double inland=island.interior(x,z);
            if(!covers(inland))continue;
            int high=roofY(island,x,z,inland);
            int dx=x-island.x(),dz=z-island.z();
            double radius=Math.hypot(dx,dz);
            double grain=NaturalIslands.noise(seed^451,x/11.,z/11.);
            double rib=Math.cos(8*Math.atan2(dz,dx)+.38*grain);
            int thickness=2+(inland<24?1:0);
            int underside=high-thickness;
            int ribDepth=(int)(Math.max(0,rib-.67)*13);
            int roll=Math.floorMod(net.minecraft.util.Mth.getSeed(x,(int)seed,z),997);
            boolean maritimeGate=dz>0 && Math.abs(x-approachX)<92;
            boolean spring=inland<0 && !maritimeGate && Math.floorMod(
                    net.minecraft.util.Mth.getSeed(x,(int)(seed>>>32),z),1297)==0;
            // Read the terrain before placing the canopy in this same column.
            int surface=radius<70 || spring
                    ?chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z):0;
            if(grain>.42) {
                int crown=1+(grain>.72?1:0);
                var leaves=(roll%11==0?FLOWERING_AZALEA_LEAVES:JUNGLE_LEAVES).defaultBlockState()
                        .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
                for(int y=high+crown;y>high;y--)put(chunk,at,x,y,z,leaves);
            }

            // Install the top first so a new roof column raises each heightmap only once.
            for(int y=high;y>=underside-ribDepth;y--) {
                var layer=y==high?MOSS_BLOCK:y==high-1?TUFF:y<underside?BASALT:SMOOTH_BASALT;
                put(chunk,at,x,y,z,layer.defaultBlockState());
            }
            if(radius<70) {
                for(int y=surface+1;y<underside-ribDepth;y++) {
                    double t=Math.clamp((y-68.)/197,0,1);
                    double limit=12+18*t*t+Math.max(0,rib-.55)*76*(1-t)+3*grain;
                    if(radius<limit) {
                        var layer=(roll%17==0 && Math.floorMod(y,13)==0)?SHROOMLIGHT:
                                grain>.2?MUDDY_MANGROVE_ROOTS:roll%3==0?BASALT:STRIPPED_DARK_OAK_LOG;
                        put(chunk,at,x,y,z,layer.defaultBlockState());
                    }
                }
            } else if(spring && surface==62
                    && chunk.getBlockState(at.set(x,62,z)).is(WATER)) {
                if(put(chunk,at,x,underside-ribDepth-1,z,WATER.defaultBlockState()))
                    chunk.markPosForPostprocessing(at.immutable());
            } else if(inland>16 && roll%73==0) {
                int bottom=underside-ribDepth-2-roll%6;
                for(int y=bottom+1;y<underside-ribDepth;y++)
                    put(chunk,at,x,y,z,MANGROVE_ROOTS.defaultBlockState());
                put(chunk,at,x,bottom,z,SHROOMLIGHT.defaultBlockState());
            }
        }
    }

    static void lightPlotApproach(ChunkAccess chunk,SmpRoutes.Site site) {
        var model=site.model();
        int left=site.x()-model.width()/2;
        int front=site.z()-model.length()/2+model.length();
        for(int x:new int[]{left-1,left+model.width()}) {
            for(int z=front;z<=front+2;z++) {
                if((x>>4)!=chunk.getPos().x || (z>>4)!=chunk.getPos().z)continue;
                int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,x,z);
                if(Math.abs(y-site.y())>2)continue;
                var foot=new BlockPos(x,y,z);
                if(!chunk.getBlockState(foot).is(net.minecraft.tags.BlockTags.DIRT))continue;
                if(lightVerge(chunk,foot))break;
            }
        }
    }

    static boolean lightVerge(ChunkAccess chunk,BlockPos ground) {
        var at=ground.above();
        if(!chunk.getBlockState(at).isAir() || !chunk.getBlockState(at.above()).isAir()
                || !chunk.getBlockState(ground).isFaceSturdy(chunk,ground,net.minecraft.core.Direction.UP))
            return false;
        chunk.setBlockState(at,LANTERN.defaultBlockState(),false);
        return true;
    }

    private static boolean put(ChunkAccess chunk,BlockPos.MutableBlockPos at,int x,int y,int z,
                               net.minecraft.world.level.block.state.BlockState block) {
        at.set(x,y,z);
        if(!chunk.getBlockState(at).isAir())return false;
        chunk.setBlockState(at,block,false);
        return true;
    }
}
