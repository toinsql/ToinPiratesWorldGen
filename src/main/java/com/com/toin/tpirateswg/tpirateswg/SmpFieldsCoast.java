package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import static net.minecraft.world.level.block.Blocks.*;

/** The Salmoura farm follows a sheltered coastal slope and leaves native barley between beds. */
final class SmpFieldsCoast {
    record Plan(SmpRoutes.Site barn, BlockPos counter, Set<SmpPathfinder.Point> road) {}
    private static final Map<NaturalChunkGenerator, Map<NaturalIslands.Island, Optional<Plan>>> PLANS = new WeakHashMap<>();

    static Plan plan(NaturalChunkGenerator gen, NaturalIslands.Island island, LevelHeightAccessor level, RandomState random) {
        Map<NaturalIslands.Island, Optional<Plan>> plans;
        synchronized (PLANS) {
            plans = PLANS.computeIfAbsent(gen, ignored -> new ConcurrentHashMap<>());
        }
        return plans.computeIfAbsent(island, i -> Optional.ofNullable(find(gen, i, level, random))).orElse(null);
    }

    private static Plan find(NaturalChunkGenerator gen, NaturalIslands.Island island, LevelHeightAccessor level, RandomState random) {
        var model = SmpModels.coastal("campos_barn", 0);
        if (model == null) return null;
        var heights = new SmpRouteHeights(gen, level, random);
        var rng = new SplittableRandom(island.salt());
        var candidates = new ArrayList<SmpRoutes.Site>();
        for (int n=0;n<350;n++) {
            int x=island.x()+rng.nextInt(-(int)(island.radius()*.65),(int)(island.radius()*.65)+1);
            int z=island.z()+rng.nextInt((int)(island.radius()*.35),(int)(island.radius()*.95)+1);
            double inland=island.interior(x,z);
            if(inland<38 || inland>95) continue;
            int lo=320, hi=-64;
            for(int dx:new int[]{-7,0,7}) for(int dz:new int[]{-8,0,8}) {
                int h=heights.at(x+dx,z+dz);
                lo=Math.min(lo,h);
                hi=Math.max(hi,h);
            }
            if(lo<67 || hi>104 || hi-lo>1) continue;
            var barn=new SmpRoutes.Site("campos_barn",x,hi-1,z,0,model);
            candidates.add(barn);
        }
        candidates.sort(Comparator.comparingDouble(b->Math.abs(island.interior(b.x(),b.z())-65)
                +Math.abs(b.y()-77)*2));
        for(var barn:candidates) {
            boolean supported=true;
            for(var cell:model.cells()) {
                if(cell.y()>1 || cell.state().isAir())continue;
                var at=barn.at(cell);
                int ground=heights.at(at.getX(),at.getZ());
                if(ground<barn.y() || ground>barn.y()+1) {supported=false;break;}
            }
            if(!supported)continue;
            var access=new SmpPathfinder.Point(barn.x(),barn.z()+model.length()/2);
            int accessY=heights.at(access.x(),access.z());
            if(Math.abs(accessY-barn.y()-1)>1)continue;
            var targets=new LinkedHashSet<SmpPathfinder.Point>();
            for(int dx=-35;dx<=35;dx+=5)for(int dz=20;dz<=120;dz+=4) {
                var p=new SmpPathfinder.Point(barn.x()+dx,barn.z()+dz);
                int h=heights.at(p.x(),p.z());
                if((h==64 || h==65) && heights.at(p.x(),p.z()+8)<=63
                        && gen.getBaseHeight(p.x(),p.z()+12,Heightmap.Types.OCEAN_FLOOR_WG,level,random)<=62)
                    targets.add(p);
            }
            if(targets.isEmpty())continue;
            var road=SmpPathfinder.link(access,targets,p->{
                if(Math.abs(p.x()-barn.x())<=model.width()/2
                        && Math.abs(p.z()-barn.z())<model.length()/2)return SmpPathfinder.BLOCKED;
                int h=heights.at(p.x(),p.z());
                return h>=64&&h<130?h:SmpPathfinder.BLOCKED;
            },6000);
            if(road.isEmpty())continue;
            var counter=new BlockPos(access.x()+3,heights.at(access.x()+3,access.z())+1,access.z());
            if(Math.abs(counter.getY()-accessY-1)>1)continue;
            return new Plan(barn,counter,Set.copyOf(road));
        }
        com.mojang.logging.LogUtils.getLogger().error("No coastal Campos barn {}",island.salt());
        return null;
    }

    static void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,LevelHeightAccessor level,RandomState random,ChunkAccess chunk) {
        var plan=plan(gen,island,level,random);
        if(plan==null)return;
        var barn=plan.barn();
        var cp=chunk.getPos();
        var p=new BlockPos.MutableBlockPos();
        barn.draw(chunk);
        if(cp.equals(new net.minecraft.world.level.ChunkPos(plan.counter()))) {
            var stand=plan.counter();
            if(chunk.getBlockState(stand).isAir() && soil(chunk.getBlockState(stand.below())))
                chunk.setBlockState(stand,FLETCHING_TABLE.defaultBlockState(),false);
        }
        for(var point:plan.road())if(cp.toLong()==point.chunk()) {
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,point.x()&15,point.z()&15);
            if(soil(chunk.getBlockState(p.set(point.x(),y,point.z()))) && chunk.getBlockState(p.above()).isAir())
                chunk.setBlockState(p,DIRT_PATH.defaultBlockState(),false);
        }
        if(Math.abs(cp.getMiddleBlockX()-barn.x())>66||Math.abs(cp.getMiddleBlockZ()-barn.z())>78)return;
        var rng=new SplittableRandom(island.salt()^cp.toLong());
        for(int u=4;u<=11;u+=7)for(int v=4;v<=11;v+=7) {
            int x=cp.getBlockX(u+rng.nextInt(-1,2)),z=cp.getBlockZ(v+rng.nextInt(-1,2));
            if(!plantable(plan,island,chunk,x,z,p))continue;
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
            var plots=new ArrayList<BlockPos>();
            for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++) {
                if(dx==0&&dz==0||dx*dx+dz*dz>15)continue;
                int wx=x+dx,wz=z+dz;
                if(!cp.equals(new net.minecraft.world.level.ChunkPos(new BlockPos(wx,y,wz))))continue;
                if(chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,wx&15,wz&15)!=y)continue;
                if(plantable(plan,island,chunk,wx,wz,p))plots.add(new BlockPos(wx,y,wz));
            }
            if(plots.size()<6)continue;
            chunk.setBlockState(p.set(x,y,z),OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),false);
            CropBlock crop=(CropBlock)switch(rng.nextInt(9)) {case 0->CARROTS; case 1,2->POTATOES; default->WHEAT;};
            for(var at:plots) {
                chunk.setBlockState(at,FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7),false);
                chunk.setBlockState(at.above(),crop.getStateForAge(crop.getMaxAge()),false);
            }
        }
    }

    private static boolean plantable(Plan plan,NaturalIslands.Island island,ChunkAccess chunk,int x,int z,BlockPos.MutableBlockPos p) {
        var barn=plan.barn();
        if(island.interior(x,z)<22 || Math.abs(x-barn.x())<=barn.model().width()/2+3
                && Math.abs(z-barn.z())<=barn.model().length()/2+3)return false;
        if(plan.road().contains(new SmpPathfinder.Point(x,z)) || plan.counter().getX()==x && plan.counter().getZ()==z)return false;
        double dx=x-barn.x(),dz=z-barn.z();
        if(dz<-22 || dz>65 || Math.abs(dx)>46+10*Math.sin(dz/15.))return false;
        if(NaturalIslands.noise(island.salt(),x/18.,z/18.)<-.15)return false;
        int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
        return y>64 && soil(chunk.getBlockState(p.set(x,y,z))) && chunk.getBlockState(p.above()).isAir();
    }

    private static boolean soil(net.minecraft.world.level.block.state.BlockState state) {
        if(state.is(GRASS_BLOCK)||state.is(DIRT)||state.is(COARSE_DIRT))return true;
        var key=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getNamespace().equals("regions_unexplored")
                && (key.getPath().equals("silt_dirt")||key.getPath().equals("silt_grass_block"));
    }
}
