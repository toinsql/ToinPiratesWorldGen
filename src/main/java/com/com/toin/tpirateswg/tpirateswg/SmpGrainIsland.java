package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** The installed mill faces +Z. Keep the shared lot and street solver in charge of access. */
final class SmpGrainIsland {
    static int coastalTarget(NaturalIslands.Island island, int x) {
        int low=island.z(), high=low+(int)island.radius()+151;
        while(high-low>1) {
            int mid=low+(high-low)/2;
            if(island.interior(x,mid)>0)low=mid;
            else high=mid;
        }
        return low-84;
    }

    // Sample from the lower sail to the deck. Reject occlusion without clearing the hillside.
    static boolean visible(SmpRouteHeights heights, int x, int y, int z, NaturalIslands.Island island,
                           NaturalChunkGenerator gen, net.minecraft.world.level.LevelHeightAccessor level,
                           net.minecraft.world.level.levelgen.RandomState random) {
        int deck=coastalTarget(island,x)+84+44;
        if(deck-z<70 || deck-z>168)return false;
        for(int d=12;d<deck-z;d+=5) {
            double t=(d-8.0)/(deck-z-8);
            double ray=(y+11)*(1-t)+67*t;
            if(heights.at(x-(int)Math.round(5*(1-t)),z+d)>=ray-1)return false;
        }
        // Route heights clamp everything below dry land to 63, including deep water.
        return gen.getBaseHeight(x,deck,Heightmap.Types.OCEAN_FLOOR_WG,level,random)<=61;
    }

    // Extend the grain plots across open ground. Skip occupied soil, verge and access columns.
    static void sow(ChunkAccess chunk, NaturalIslands.Island island, List<SmpRoutes.Site> sites) {
        if(sites.isEmpty() || !sites.getFirst().name().equals("grain_mill"))return;
        var mill=sites.getFirst();
        var cp=chunk.getPos();
        grove(chunk,island,mill,sites);
        if(Math.abs(cp.getMiddleBlockX()-mill.x())>66 || Math.abs(cp.getMiddleBlockZ()-mill.z())>66)return;
        var pos=new BlockPos.MutableBlockPos();
        record Bed(int x,int z,int y) {}
        var beds=new java.util.LinkedHashMap<Bed,java.util.List<BlockPos>>();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)
            for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
                int dx=x-mill.x(), dz=z-mill.z();
                if(dz<10 || dz>56 || Math.abs(dx)>52 || island.interior(x,z)<16)continue;
                double bend=NaturalIslands.noise(island.salt(),x/21.,z/18.)*5;
                if(Math.abs(dx-bend)<3 || Math.abs(dx)>46+bend || Math.floorMod(dz+(int)bend,13)<2)continue;
                if(nearLot(sites,x,z))continue;
                int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
                if(y<65 || y>mill.y()+2 || !chunk.getBlockState(pos.set(x,y+1,z)).isAir()
                        || !chunk.getBlockState(pos.setY(y+2)).isAir())continue;
                if(!soil(chunk.getBlockState(pos.setY(y))))continue;
                var bed=new Bed((x&15)/8,(z&15)/8,y);
                beds.computeIfAbsent(bed,key->new java.util.ArrayList<>()).add(new BlockPos(x,y,z));
            }
        // Select a covered water source on each level from the actual free cells.
        // Every crop it feeds is at most four blocks away in each horizontal axis.
        for(var cells:beds.values()) {
            BlockPos water=null;
            int best=0;
            for(var candidate:cells) {
                int coverage=0;
                for(var other:cells)if(Math.abs(other.getX()-candidate.getX())<=4
                        && Math.abs(other.getZ()-candidate.getZ())<=4)coverage++;
                if(coverage>best) {best=coverage;water=candidate;}
            }
            if(best<4)continue;
            chunk.setBlockState(water,Blocks.OAK_SLAB.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,true),false);
            for(var at:cells) {
                if(at.equals(water) || Math.abs(at.getX()-water.getX())>4
                        || Math.abs(at.getZ()-water.getZ())>4)continue;
                chunk.setBlockState(at,Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7),false);
                chunk.setBlockState(at.above(),((net.minecraft.world.level.block.CropBlock)Blocks.WHEAT)
                        .getStateForAge(7),false);
            }
        }
    }

    private static boolean soil(net.minecraft.world.level.block.state.BlockState state) {
        if(state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT))return true;
        var key=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getNamespace().equals("regions_unexplored")
                && (key.getPath().equals("silt_grass_block") || key.getPath().equals("silt_dirt"));
    }

    // Fit a complete MVS crown inside this chunk. The source dirt at y=0 stays out.
    private static void grove(ChunkAccess chunk, NaturalIslands.Island island, SmpRoutes.Site mill,
                              List<SmpRoutes.Site> sites) {
        var cp=chunk.getPos();
        int cx=cp.getMiddleBlockX(),cz=cp.getMiddleBlockZ();
        int dx=cx-mill.x(),dz=cz-mill.z();
        // Trees behind the settlement frame the blades. On the seaward flanks,
        // keep the central sightline and the cultivated field strips open.
        boolean front=dz>=-24;
        if(dz>94 || dz< -118 || Math.abs(dx)>126
                || front && Math.abs(dx)<48 || island.interior(cx,cz)<24)return;
        var rng=new java.util.SplittableRandom(island.salt()^cp.toLong());
        if(NaturalIslands.noise(island.salt(),cx/44.,cz/44.)+rng.nextDouble()<(front?.24:.48))return;
        var pos=new BlockPos.MutableBlockPos();
        boolean tall=rng.nextBoolean();
        search: for(int attempt=0;attempt<24;attempt++) {
            var m=SmpModels.coastal(tall && attempt<8?"grain_oak_medium":"grain_oak_small",rng.nextInt(4));
            if(m==null || m.width()>16 || m.length()>16)continue;
            int left=cp.getMinBlockX()+rng.nextInt(17-m.width());
            int north=cp.getMinBlockZ()+rng.nextInt(17-m.length());
            int x=left+m.width()/2,z=north+m.length()/2;
            for(var site:sites)if(site.overlaps(x,z,m))continue search;
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
            if(y<65 || y>chunk.getMaxBuildHeight()-20)continue;
            for(var cell:m.cells()) {
                if(cell.y()==0)continue;
                int u=left+cell.x(),v=north+cell.z();
                if(cell.y()==1 && !soil(chunk.getBlockState(pos.set(u,y,v))))continue search;
                if(!chunk.getBlockState(pos.set(u,y+cell.y(),v)).isAir())continue search;
            }
            for(var cell:m.cells())if(cell.y()>0)
                chunk.setBlockState(pos.set(left+cell.x(),y+cell.y(),north+cell.z()),cell.state(),false);
            return;
        }
    }

    static SmpRoutes.Site quay(NaturalIslands.Island island, SmpRouteHeights heights,
                               NaturalChunkGenerator gen, net.minecraft.world.level.LevelHeightAccessor level,
                               net.minecraft.world.level.levelgen.RandomState random, SmpRoutes.Site mill,
                               java.util.Set<Point> plots, java.util.Set<Point> network, List<List<Point>> paths) {
        var model=SmpModels.coastal("grain_quay",0);
        if(model==null || network.isEmpty() || mill.turn()!=0)return null;
        int attempts=0;
        // The steps fall four blocks in four metres. Fit them to a bank facing the sea.
        for(int n=0;n<55;n++) {
            int x=mill.x()+(n%2==0?1:-1)*((n+1)/2)*3;
            int coast=coastalTarget(island,x)+84;
            int lo=coast-42,hi=coast+36;
            while(hi-lo>1) {
                int mid=lo+(hi-lo)/2;
                if(heights.at(x,mid)>=66)lo=mid;
                else hi=mid;
            }
            int z=lo+1;
            if(z-mill.z()<28 || z-mill.z()>148)continue;
            int landing=heights.at(x,z-1);
            if(landing<66 || landing>68)continue;
            var dock=new SmpRoutes.Site("grain_quay",x,62,z+6,0,model);
            if(plots.stream().anyMatch(p->SmpLanes.inside(dock,p)))continue;
            boolean clear=true;
            for(int d=0;d<=11 && clear;d++)for(int side=-2;side<=2;side+=2) {
                if(heights.at(x+side,z+d)>Math.max(63,66-d)) {clear=false;break;}
            }
            if(!clear || gen.getBaseHeight(x,z+11,Heightmap.Types.OCEAN_FLOOR_WG,level,random)>61)continue;
            if(++attempts>3)break;
            var route=SmpPathfinder.link(new Point(x,z-1),network,p->{
                if(plots.contains(p) || SmpLanes.inside(dock,p))return SmpPathfinder.BLOCKED;
                int y=heights.at(p.x(),p.z());
                return y>=64 && y<=245?y:SmpPathfinder.BLOCKED;
            },3800);
            if(route.isEmpty())continue;
            paths.add(route);
            network.addAll(route);
            SmpLanes.reserve(dock,plots);
            return dock;
        }
        return null;
    }

    private static boolean nearLot(List<SmpRoutes.Site> sites,int x,int z) {
        for(var s:sites)if(Math.abs(x-s.x())<=s.model().width()/2+2
                && Math.abs(z-s.z())<=s.model().length()/2+2)return true;
        return false;
    }
}
