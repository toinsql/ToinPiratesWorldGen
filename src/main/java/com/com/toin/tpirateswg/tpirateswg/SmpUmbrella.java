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
            boolean maritimeGate=dz>0 && Math.abs(x-approachX)<45;
            boolean spring=inland<0 && !maritimeGate
                    && Math.floorMod(x+7,47)<2 && Math.floorMod(z-13,47)<2;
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
                // Build a thin falling sheet only where its full column reaches open sea.
                int lip=underside-ribDepth-1;
                boolean clear=true;
                for(int y=63;y<=lip && clear;y++)clear=chunk.getBlockState(at.set(x,y,z)).isAir();
                if(clear) {
                    var falling=WATER.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,8);
                    for(int y=63;y<lip;y++)put(chunk,at,x,y,z,falling);
                    if(put(chunk,at,x,lip,z,WATER.defaultBlockState()))
                        chunk.markPosForPostprocessing(at.immutable());
                }
            } else if(inland>16 && roll%73==0) {
                int bottom=underside-ribDepth-2-roll%6;
                for(int y=bottom+1;y<underside-ribDepth;y++)
                    put(chunk,at,x,y,z,MANGROVE_ROOTS.defaultBlockState());
                put(chunk,at,x,bottom,z,SHROOMLIGHT.defaultBlockState());
            }
        }
    }

    static void lightDistrict(ChunkAccess chunk,SmpRoutes.Site landmark) {
        var cp=chunk.getPos();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
            if(Math.abs(x-landmark.x())>68 || Math.abs(z-landmark.z())>72
                    || Math.floorMod(x+z,7)!=0 || Math.floorMod(x-z,7)!=0)continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,x,z);
            if(y<63 || Math.abs(y-landmark.y())>34)continue;
            var foot=new BlockPos(x,y,z);
            var soil=chunk.getBlockState(foot);
            if(!soil.is(net.minecraft.tags.BlockTags.DIRT) && !soil.is(STONE))continue;
            var lamp=foot.above();
            if(!chunk.getBlockState(lamp).isAir() || !chunk.getBlockState(lamp.above()).isAir()
                    || !chunk.getBlockState(lamp.above(2)).isAir())continue;
            chunk.setBlockState(lamp,STRIPPED_JUNGLE_LOG.defaultBlockState(),false);
            chunk.setBlockState(lamp.above(),LANTERN.defaultBlockState(),false);
        }
    }

    static java.util.Map<Long,net.minecraft.world.level.block.state.BlockState> protectVillage(
            ChunkAccess chunk,java.util.List<SmpRoutes.Site> sites) {
        var cp=chunk.getPos();
        var preserve=new java.util.HashMap<Long,net.minecraft.world.level.block.state.BlockState>();
        for(var site:sites) {
            var model=site.model();
            var floors=new java.util.HashMap<Long,Integer>();
            var roofs=new java.util.HashMap<Long,Integer>();
            site.draw(chunk);
            for(var cell:model.cells()) {
                if(cell.state().isAir())continue;
                var at=site.at(cell);
                if((at.getX()>>4)!=cp.x || (at.getZ()>>4)!=cp.z)continue;
                preserve.put(at.asLong(),chunk.getBlockState(at));
                long key=at.atY(0).asLong();
                if(cell.y()==0)floors.put(key,at.getY());
                else if(cell.y()>=3)roofs.merge(key,at.getY(),Math::min);
            }
            for(var e:floors.entrySet()) {
                var roof=roofs.get(e.getKey());
                if(roof==null)continue;
                var ground=BlockPos.of(e.getKey()).atY(e.getValue());
                for(int h=1;h<=2;h++) {
                    var air=ground.above(h);
                    if(air.getY()<roof && chunk.getBlockState(air).isAir())
                        preserve.put(air.asLong(),AIR.defaultBlockState());
                }
            }
        }
        return java.util.Map.copyOf(preserve);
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
