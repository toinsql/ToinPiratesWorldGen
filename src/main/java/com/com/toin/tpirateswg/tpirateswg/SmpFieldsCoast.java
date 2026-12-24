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
        var shores=new LinkedHashSet<SmpPathfinder.Point>();
        int radius=(int)island.radius();
        // Walk the southern contour in horizontal strips. The first dry terrace
        // must border real open water, measured with the actual generator.
        // Cada faixa e independente: medir em paralelo da o mesmo resultado, na mesma ordem.
        java.util.stream.IntStream.rangeClosed(0,radius*3/4*2/12).parallel().mapToObj(n->{
            var strip=new SmpRouteHeights(gen,level,random);
            int x=island.x()-radius*3/4+n*12;
            for(int dz=radius*11/10;dz>=radius/3;dz-=2) {
                int z=island.z()+dz;
                int h=strip.at(x,z);
                if(h<64 || h>66 || strip.at(x,z+4)>63)continue;
                if(gen.getBaseHeight(x,z+8,Heightmap.Types.OCEAN_FLOOR_WG,level,random)>62)continue;
                return new SmpPathfinder.Point(x,z);
            }
            return null;
        }).filter(java.util.Objects::nonNull).forEachOrdered(shores::add);
        record Candidate(SmpRoutes.Site barn,int rise,SmpPathfinder.Point shore) {}
        var candidates=new ArrayList<Candidate>();
        var tested=new HashSet<Long>();
        // Scan the whole reachable belt on a regular lattice with a seed offset.
        // A random handful of lots can miss a narrow natural terrace entirely.
        int offsetX=rng.nextInt(-2,3), offsetZ=rng.nextInt(-2,3);
        record Lot(int x,int z,SmpPathfinder.Point shore) {}
        var lots=new ArrayList<Lot>();
        for(var shore:shores)for(int dx=-64;dx<=64;dx+=8)for(int dz=24;dz<=224;dz+=8) {
            int x=shore.x()+dx+offsetX,z=shore.z()-dz+offsetZ;
            if(!tested.add(net.minecraft.world.level.ChunkPos.asLong(x,z)))continue;
            if(island.interior(x,z)<20)continue;
            lots.add(new Lot(x,z,shore));
        }
        // Lotes vizinhos na mesma tarefa: dividem as colunas ja medidas. A ordem final e a de sempre.
        var tiles=new LinkedHashMap<Long,List<Integer>>();
        for(int n=0;n<lots.size();n++)tiles.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(lots.get(n).x()>>6,lots.get(n).z()>>6),k->new ArrayList<>()).add(n);
        var results=new Candidate[lots.size()];
        tiles.values().parallelStream().forEach(tile->{
            var local=new SmpRouteHeights(gen,level,random);
            for(int n:tile) {
                var lot=lots.get(n);
                int lo=320, hi=-64;
                // Reprovado nao volta atras: para de medir assim que passa do limite.
                sample:
                for(int u:new int[]{-7,0,7})for(int v:new int[]{-8,0,8}) {
                    int h=local.at(lot.x()+u,lot.z()+v);
                    lo=Math.min(lo,h);
                    hi=Math.max(hi,h);
                    if(lo<65 || hi>135 || hi-lo>3)break sample;
                }
                if(lo<65 || hi>135 || hi-lo>3)continue;
                results[n]=new Candidate(new SmpRoutes.Site("campos_barn",lot.x(),hi-1,lot.z(),0,model),hi-lo,lot.shore());
            }
        });
        for(var one:results)if(one!=null)candidates.add(one);
        candidates.sort(Comparator.comparingDouble(c->c.rise()*35
                +Math.abs(c.barn().y()-77)*1.5
                +Math.abs(c.shore().z()-c.barn().z()-70)*.1
                +Math.abs(c.barn().x()-c.shore().x())*.2));
        int assessed=0;
        for(var candidate:candidates) {
            if(++assessed>80)break;
            var barn=candidate.barn();
            boolean supported=true;
            for(var cell:model.cells()) {
                if(cell.y()>1 || cell.state().isAir())continue;
                var at=barn.at(cell);
                int ground=heights.at(at.getX(),at.getZ());
                if(ground<barn.y()-2 || ground>barn.y()+1) {supported=false;break;}
            }
            if(!supported)continue;
            var access=new SmpPathfinder.Point(barn.x(),barn.z()+model.length()/2);
            int accessY=heights.at(access.x(),access.z());
            if(Math.abs(accessY-barn.y())>1)continue;
            var targets=new LinkedHashSet<SmpPathfinder.Point>();
            for(var shore:shores)if(shore.distance(access)<=220)targets.add(shore);
            if(targets.isEmpty())continue;
            var road=SmpPathfinder.link(access,targets,p->{
                if(Math.abs(p.x()-barn.x())<=model.width()/2
                        && Math.abs(p.z()-barn.z())<model.length()/2)return SmpPathfinder.BLOCKED;
                int h=heights.at(p.x(),p.z());
                return h>=64&&h<145?h:SmpPathfinder.BLOCKED;
            },8400);
            if(road.isEmpty())continue;
            var counter=new BlockPos(access.x()+3,heights.at(access.x()+3,access.z())+1,access.z());
            if(Math.abs(counter.getY()-accessY-1)>1)continue;
            com.mojang.logging.LogUtils.getLogger().info("Campos coast barn {} y={} z={} shore={} route={} candidates={}",
                    barn.x(),barn.y(),barn.z(),road.getFirst(),road.size(),assessed);
            return new Plan(barn,counter,Set.copyOf(road));
        }
        com.mojang.logging.LogUtils.getLogger().warn("Campos coast search shores={} candidates={} assessed={}",shores.size(),candidates.size(),assessed);
        com.mojang.logging.LogUtils.getLogger().error("No coastal Campos barn {}",island.salt());
        return null;
    }

    static void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,LevelHeightAccessor level,RandomState random,ChunkAccess chunk) {
        var plan=plan(gen,island,level,random);
        if(plan==null)return;
        var barn=plan.barn();
        var cp=chunk.getPos();
        var p=new BlockPos.MutableBlockPos();
        // Extend support by at most two blocks beneath actual low model cells.
        // No land between the model columns is filled or levelled.
        for(var cell:barn.model().cells()) {
            if(cell.y()!=0 || cell.state().isAir())continue;
            var at=barn.at(cell);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(at)))continue;
            for(int depth=1;depth<=2;depth++) {
                var below=at.below(depth);
                if(chunk.getBlockState(below).isSolid())break;
                if(!chunk.getBlockState(below).isAir())break;
                chunk.setBlockState(below,COBBLESTONE.defaultBlockState(),false);
            }
        }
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
        if(Math.abs(cp.getMiddleBlockX()-barn.x())>100||Math.abs(cp.getMiddleBlockZ()-barn.z())>126)return;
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
        if(dz<-42 || dz>105 || Math.abs(dx)>72+15*Math.sin(dz/15.))return false;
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
