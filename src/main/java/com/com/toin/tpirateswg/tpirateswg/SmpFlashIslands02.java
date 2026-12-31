package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/** Private, independent encounters for the six FLASH-2012-02 islands. */
final class SmpFlashIslands02 {
    private record Plan(List<SmpRoutes.Site> sites,BlockPos waterfall) {}
    private static final Map<NaturalChunkGenerator,Map<NaturalIslands.Island,Plan>> PLANS=new WeakHashMap<>();
    private static List<String> names(int kind) {
        if(kind==SmpTerrain.MAPLES)return List.of("maple_camp","maple_well","maple_shrine","maple_cabin","maple_watch");
        if(kind==SmpTerrain.MEADOW)return List.of("linda_castle_ruins","linda_tree_monument","linda_pillars","linda_lectern_garden","linda_stone_fountain","linda_ruined_temple");
        if(kind==SmpTerrain.ROSES)return List.of("amor_park","amor_garden","amor_fountain","amor_well","amor_cottage","amor_rose_garden");
        if(kind==SmpTerrain.FIELDS)return List.of("campos_wheat_farm","campos_horse_camp","campos_farmhouse","campos_shepherd","campos_field","campos_well");
        if(kind==SmpPorts.kind("ilha_do_japao"))return List.of("japao_temple","japao_gate","japao_lodge","japao_mason","japao_large_house");
        if(kind==SmpPorts.kind("ilha_das_estacoes"))return List.of("estacoes_winter","estacoes_winter_temple","estacoes_autumn","estacoes_spring","estacoes_summer");
        return List.of();
    }

    static boolean active(NaturalIslands.Island island) {
        return !names(island.biomeIndex()).isEmpty();
    }

    private static Plan plan(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                             LevelHeightAccessor level,RandomState random) {
        Map<NaturalIslands.Island,Plan> map;
        synchronized(PLANS) {
            map=PLANS.computeIfAbsent(gen,g->new ConcurrentHashMap<>());
        }
        return map.computeIfAbsent(island,i->find(gen,i,level,random));
    }

    private static Plan find(NaturalChunkGenerator gen,NaturalIslands.Island i,
                                              LevelHeightAccessor level,RandomState random) {
        int kind=i.biomeIndex();
        var heights=new SmpRouteHeights(gen,level,random);
        var reserved=new ArrayList<SmpRoutes.Site>();
        if(kind==SmpTerrain.MAPLES) {
            var lodge=SmpMapleWatch.lodge(gen,i,level,random);
            if(lodge!=null)reserve(reserved,lodge);
        } else if(kind==SmpTerrain.FIELDS) {
            var farm=SmpFieldsCoast.plan(gen,i,level,random);
            if(farm!=null)reserved.add(farm.barn());
        } else if(kind==SmpPorts.kind("ilha_do_japao")) {
            reserved.addAll(gen.routes.plan(gen,i,level,random));
        } else {
            for(var site:gen.clearings.plan(gen,i,level,random))reserve(reserved,site);
        }
        var result=new ArrayList<SmpRoutes.Site>();
        var list=names(kind);
        double start=new SplittableRandom(i.salt()^0x464c415348L).nextDouble(Math.PI*2);
        for(int index=0;index<list.size();index++) {
            String name=list.get(index);
            if(SmpModels.coastal(name,0)==null) {
                com.mojang.logging.LogUtils.getLogger().error("FLASH02 missing model {}",name);
                continue;
            }
            var rng=new SplittableRandom(i.salt()^name.hashCode());
            SmpRoutes.Site best=null;
            double score=Double.POSITIVE_INFINITY;
            double angle=start+2*Math.PI*index/list.size();
            boolean seasonal=kind==SmpPorts.kind("ilha_das_estacoes");
            // The first monumental piece faces the southern sea. Other encounters
            // occupy separate natural shelves in a seed-dependent arc.
            if(kind==SmpTerrain.MEADOW && index==0)angle=Math.PI/2;
            int limit=seasonal?480:400;
            for(int n=0;n<limit;n++) {
                double bearing=angle+rng.nextDouble(-.7,.7);
                double radius=i.radius()*rng.nextDouble(.42,.96);
                if(n>limit/2)bearing=rng.nextDouble(Math.PI*2);
                if(seasonal)bearing=switch(name) {
                    case "estacoes_winter","estacoes_winter_temple" -> rng.nextDouble(Math.PI,Math.PI*1.5);
                    case "estacoes_autumn" -> rng.nextDouble(Math.PI/2,Math.PI);
                    case "estacoes_spring" -> rng.nextDouble(Math.PI*1.5,Math.PI*2);
                    default -> rng.nextDouble(0,Math.PI/2);
                };
                int x=i.x()+(int)(radius*Math.cos(bearing));
                int z=i.z()+(int)(radius*Math.sin(bearing));
                int turn=rng.nextInt(4);
                var model=SmpModels.coastal(name,turn);
                double inland=i.interior(x,z);
                if(inland<Math.max(model.width(),model.length())/2.+14 || inland>i.radius()*.72)continue;
                if(kind==SmpTerrain.FIELDS && reserved.stream().anyMatch(s->Math.abs(s.x()-x)<95 && Math.abs(s.z()-z)<110))continue;
                if(reserved.stream().anyMatch(s->s.overlaps(x,z,model) || Math.hypot(x-s.x(),z-s.z())<38))continue;
                if(seasonal && !season(gen,name,x,z))continue;
                int y=fit(heights,model,x,z);
                if(y==Integer.MIN_VALUE)continue;
                double wanted=kind==SmpTerrain.MEADOW && index==0 ? 70:100;
                double cost=Math.abs(inland-wanted)*.4+Math.abs(y-85)*.8;
                if(kind==SmpTerrain.MEADOW && index==0)cost+=Math.abs(bearing-angle)*40;
                if(cost<score) {
                    score=cost;
                    best=new SmpRoutes.Site(name,x,y,z,turn,model);
                }
                if(score<9 && n>=40)break;
            }
            if(best==null) {
                com.mojang.logging.LogUtils.getLogger().error("FLASH02 no fit {} {}",name,i.salt());
                continue;
            }
            result.add(best);
            reserved.add(best);
            com.mojang.logging.LogUtils.getLogger().info("FLASH02 planned {} x={} y={} z={} turn={}",
                    best.name(),best.x(),best.y(),best.z(),best.turn());
        }
        BlockPos fall=kind==SmpTerrain.ROSES?waterfall(i,heights,reserved):null;
        return new Plan(List.copyOf(result),fall);
    }

    /** Seek a naturally confined spring above an open drop to the sea. The
     * model pond is separate; never excavate a channel or clear vegetation. */
    private static BlockPos waterfall(NaturalIslands.Island island,SmpRouteHeights heights,List<SmpRoutes.Site> sites) {
        var garden=sites.stream().filter(s->s.name().equals("amor_garden")).findFirst().orElse(null);
        if(garden==null)return null;
        BlockPos best=null;
        double cost=Double.POSITIVE_INFINITY;
        for(int dx=-144;dx<=144;dx+=4) {
            int x=garden.x()+dx;
            if(Math.abs(x-island.x())>island.radius()*.8)continue;
            int shore=SmpGrainIsland.coastalTarget(island,x)+84;
            for(int distance=20;distance<=120;distance+=2) {
                int z=shore-distance,y=heights.at(x,z);
                if(y<74 || y>120 || island.interior(x,z)<12)continue;
                if(sites.stream().anyMatch(s->Math.abs(x-s.x())<s.model().width()/2+25
                        && Math.abs(z-s.z())<s.model().length()/2+25))continue;
                if(heights.at(x-1,z)<=y || heights.at(x+1,z)<=y || heights.at(x,z-1)<=y
                        || heights.at(x,z+1)>y-3 || heights.at(x,z+4)>y-4)continue;
                double score=Math.hypot(x-garden.x(),z-garden.z())+Math.abs(y-90);
                if(score<cost) {cost=score;best=new BlockPos(x,y+1,z);}
            }
        }
        if(best!=null)com.mojang.logging.LogUtils.getLogger().info("FLASH02 amor waterfall source {}",best);
        else com.mojang.logging.LogUtils.getLogger().warn("FLASH02 no confined coastal waterfall; garden pond retained");
        return best;
    }

    private static boolean season(NaturalChunkGenerator gen,String name,int x,int z) {
        var actual=gen.naturalBiomes().islandBiome(x,z).unwrapKey();
        if(actual.isEmpty())return false;
        String expected=switch(name) {
            case "estacoes_winter","estacoes_winter_temple" -> SmpSeasonCamp.WINTER_ID;
            case "estacoes_autumn" -> SmpSeasonCamp.AUTUMN_ID;
            case "estacoes_spring" -> SmpSeasonCamp.SPRING_ID;
            default -> SmpSeasonCamp.SUMMER_ID;
        };
        return actual.get().location().toString().equals(expected);
    }

    private static void reserve(List<SmpRoutes.Site> sites,SmpClearings.Site site) {
        var model=SmpModels.coastal(site.model(),site.turn());
        if(model!=null)sites.add(new SmpRoutes.Site(site.model(),site.chunk().getMiddleBlockX(),
                site.y(),site.chunk().getMiddleBlockZ(),site.turn(),model));
    }

    /** Test actual low-lying columns. Leave the unbuilt ground and all gaps alone. */
    static int fit(SmpRouteHeights heights,SmpModels.Model model,int x,int z) {
        int lo=320,hi=-64;
        int left=x-model.width()/2,north=z-model.length()/2;
        for(int u:new int[]{left,x,left+model.width()-1})for(int v:new int[]{north,z,north+model.length()-1}) {
            int h=heights.at(u,v);
            if(h<64 || h>160)return Integer.MIN_VALUE;
            lo=Math.min(lo,h);hi=Math.max(hi,h);
            if(hi-lo>3)return Integer.MIN_VALUE;
        }
        var bottom=new java.util.BitSet(model.width()*model.length());
        for(var c:model.cells())if(c.y()<=1 && !c.state().isAir())bottom.set(c.z()*model.width()+c.x());
        if(bottom.isEmpty())return Integer.MIN_VALUE;
        for(int n=bottom.nextSetBit(0);n>=0;n=bottom.nextSetBit(n+1)) {
            int h=heights.at(left+n%model.width(),north+n/model.width());
            lo=Math.min(lo,h);hi=Math.max(hi,h);
            if(lo<64 || hi-lo>2)return Integer.MIN_VALUE;
        }
        return hi;
    }

    static void beforeVegetation(NaturalChunkGenerator gen,NaturalIslands.Island island,LevelHeightAccessor level,
                                 RandomState random,ChunkAccess chunk) {
        int kind=island.biomeIndex();
        if(kind==SmpTerrain.MAPLES) {
            var lodge=SmpMapleWatch.lodge(gen,island,level,random);
            if(lodge!=null) {
                var model=SmpModels.coastal(lodge.model(),lodge.turn());
                if(model!=null)drawSite(new SmpRoutes.Site(lodge.model(),lodge.chunk().getMiddleBlockX(),
                        lodge.y(),lodge.chunk().getMiddleBlockZ(),lodge.turn(),model),chunk);
            }
        } else if(kind==SmpTerrain.MEADOW || kind==SmpTerrain.ROSES) {
            for(var site:gen.clearings.plan(gen,island,level,random))if(site.chunk().equals(chunk.getPos()))
                if(!SmpSalmoura.placeClearing(chunk,island,site,placed->protectPlaced(placed,chunk)))
                    com.mojang.logging.LogUtils.getLogger().error("FLASH02 rejected flower clearing {}",site);
        } else if(kind==SmpTerrain.FIELDS) {
            var farm=SmpFieldsCoast.plan(gen,island,level,random);
            if(farm!=null)drawSite(farm.barn(),chunk);
        } else if(kind==SmpPorts.kind("ilha_do_japao")) {
            for(var site:gen.routes.plan(gen,island,level,random))drawSite(site,chunk);
        }
        var plan=plan(gen,island,level,random);
        for(var site:plan.sites())drawSite(site,chunk);
        var fall=plan.waterfall();
        if(fall!=null && (fall.getX()>>4)==chunk.getPos().x && (fall.getZ()>>4)==chunk.getPos().z
                && chunk.getBlockState(fall).isAir() && chunk.getBlockState(fall.below()).isSolid()) {
            chunk.setBlockState(fall,Blocks.WATER.defaultBlockState(),false);
            chunk.markPosForPostprocessing(fall);
            if(chunk instanceof SmpOutpostGuard.Access guard)
                guard.tpirateswg$extendOutpost(Map.of(fall.asLong(),Blocks.WATER.defaultBlockState()));
        }
    }

    private static void protectPlaced(SmpRoutes.Site site,ChunkAccess chunk) {
        // The existing clearing placer already handled loot and support.
        // Capture the actual states, including the amber clue.
        var guarded=new HashMap<Long,BlockState>();
        int width=site.model().width(),length=site.model().length();
        var floor=new java.util.BitSet(width*length);
        var roof=new java.util.BitSet(width*length);
        for(var cell:site.model().cells()) {
            if(cell.state().isAir())continue;
            var at=site.at(cell);
            if((at.getX()>>4)!=chunk.getPos().x || (at.getZ()>>4)!=chunk.getPos().z)continue;
            var actual=chunk.getBlockState(at);
            if(!actual.isAir())guarded.put(at.asLong(),actual);
            int col=cell.z()*width+cell.x();
            if(cell.y()<=1 && actual.isSolid())floor.set(col);
            if(cell.y()>=3 && actual.isSolid())roof.set(col);
            if(site.name().equals("garden_ruin") && actual.is(Blocks.YELLOW_STAINED_GLASS)
                    && chunk.getBlockState(at.above()).is(Blocks.CHEST))
                guarded.put(at.above().asLong(),chunk.getBlockState(at.above()));
        }
        floor.and(roof);
        for(int col=floor.nextSetBit(0);col>=0;col=floor.nextSetBit(col+1)) {
            var at=new BlockPos(site.x()-width/2+col%width,site.y(),site.z()-length/2+col/width);
            for(int dy=1;dy<=3;dy++)if(chunk.getBlockState(at.above(dy)).isAir())
                guarded.putIfAbsent(at.above(dy).asLong(),Blocks.AIR.defaultBlockState());
        }
        if(chunk instanceof SmpOutpostGuard.Access guard && !guarded.isEmpty())
            guard.tpirateswg$extendOutpost(Map.copyOf(guarded));
    }

    private static void drawSite(SmpRoutes.Site site,ChunkAccess chunk) {
        var cp=chunk.getPos();
        var model=site.model();
        if(Math.abs(cp.getMiddleBlockX()-site.x())>8+model.width()/2
                || Math.abs(cp.getMiddleBlockZ()-site.z())>8+model.length()/2)return;
        int area=model.width()*model.length();
        int[] bottom=new int[area],top=new int[area];
        java.util.Arrays.fill(bottom,Integer.MAX_VALUE);
        java.util.Arrays.fill(top,Integer.MIN_VALUE);
        var guarded=new HashMap<Long,BlockState>();
        for(var cell:model.cells())if(cell.state().isSolid())
            bottom[cell.z()*model.width()+cell.x()]=Math.min(bottom[cell.z()*model.width()+cell.x()],cell.y());
        for(var cell:model.cells()) {
            if(cell.state().isAir())continue;
            var pos=site.at(cell);
            if((pos.getX()>>4)!=cp.x || (pos.getZ()>>4)!=cp.z)continue;
            int col=cell.z()*model.width()+cell.x();
            // Supports below actual low model cells only, at most two levels.
            if(cell.y()<=1 && cell.y()==bottom[col] && cell.state().isSolid()) {
                for(int depth=1;depth<=2;depth++) {
                    var below=pos.below(depth);
                    if(!chunk.getBlockState(below).isAir())break;
                    chunk.setBlockState(below,Blocks.COBBLESTONE.defaultBlockState(),false);
                }
            }
            if(cell.state().isSolid())top[col]=Math.max(top[col],cell.y());
            guarded.put(pos.asLong(),cell.state());
        }
        site.draw(chunk);
        for(int col=0;col<area;col++) {
            if(bottom[col]>1 || top[col]<3)continue;
            int x=site.x()-model.width()/2+col%model.width(),z=site.z()-model.length()/2+col/model.width();
            if((x>>4)!=cp.x || (z>>4)!=cp.z)continue;
            for(int y=bottom[col]+1;y<top[col];y++) {
                var pos=new BlockPos(x,site.y()+y,z);
                if(chunk.getBlockState(pos).isAir())guarded.putIfAbsent(pos.asLong(),Blocks.AIR.defaultBlockState());
            }
        }
        if(chunk instanceof SmpOutpostGuard.Access guard && !guarded.isEmpty())
            guard.tpirateswg$extendOutpost(Map.copyOf(guarded));
    }

    /** Ilhas cuja decoracao nativa ganha cerejeiras, carvalhos floridos ou roseiras. */
    static boolean blossoms(NaturalIslands.Island island) {
        return island.biomeIndex()==SmpTerrain.MEADOW || island.biomeIndex()==SmpTerrain.ROSES;
    }

    /** Preserve the native flower biomes; supplement only empty patches with installed flowering trees. */
    static void flowers(WorldGenLevel level,NaturalChunkGenerator gen,NaturalIslands.Island island,ChunkAccess chunk) {
        var random=level.getLevel().getChunkSource().randomState();
        var extras=plan(gen,island,level,random).sites();
        var core=gen.clearings.plan(gen,island,level,random);
        trees(level,gen,island,chunk,(x,z)->
                island.interior(x,z)>=12 && NaturalIslands.noise(island.salt(),x/40.,z/40.)>=-.35
                && extras.stream().noneMatch(s->Math.abs(x-s.x())<s.model().width()/2+10 && Math.abs(z-s.z())<s.model().length()/2+10)
                && core.stream().noneMatch(s->Math.hypot(x-s.chunk().getMiddleBlockX(),z-s.chunk().getMiddleBlockZ())<16));
    }

    interface Spot { boolean open(int x,int z); }

    static void trees(WorldGenLevel level,NaturalChunkGenerator gen,NaturalIslands.Island island,ChunkAccess chunk,Spot spot) {
        var cp=chunk.getPos();
        var rand=new XoroshiroRandomSource(island.salt()^cp.toLong()^0x464c4f574552L);
        var registry=level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        boolean love=island.biomeIndex()==SmpTerrain.ROSES;
        var cherry=registry.getHolder(net.minecraft.data.worldgen.features.TreeFeatures.CHERRY);
        var oak=registry.getHolder(net.minecraft.resources.ResourceKey.<ConfiguredFeature<?,?>>create(Registries.CONFIGURED_FEATURE,
                ResourceLocation.parse("biomesoplenty:big_flowering_oak_tree")));
        var rose=registry.getHolder(net.minecraft.resources.ResourceKey.<ConfiguredFeature<?,?>>create(Registries.CONFIGURED_FEATURE,
                ResourceLocation.parse("biomeswevegone:florus_rose_1")));
        for(int n=0;n<(love?6:4);n++) {
            int x=cp.getBlockX(rand.nextInt(16)),z=cp.getBlockZ(rand.nextInt(16));
            if(!spot.open(x,z))continue;
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
            var soil=new BlockPos(x,y,z);
            var state=chunk.getBlockState(soil);
            var key=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
            boolean silt=key.getNamespace().equals("regions_unexplored")
                    && java.util.Set.of("silt_grass_block","silt_dirt","silt_podzol").contains(key.getPath());
            var above=chunk.getBlockState(soil.above());
            if(y<64 || !(state.is(BlockTags.DIRT) || silt) || !above.getFluidState().isEmpty()
                    || !(above.isAir() || above.canBeReplaced() || above.is(BlockTags.FLOWERS)))continue;
            var tree=love
                    ? rand.nextInt(5)==0 && rose.isPresent()?rose:cherry
                    : rand.nextInt(3)==0?cherry:oak.isPresent()?oak:cherry;
            if(tree.isPresent() && level.ensureCanWrite(soil.above()))tree.get().value().place(level,gen,rand,soil.above());
        }
    }
}
