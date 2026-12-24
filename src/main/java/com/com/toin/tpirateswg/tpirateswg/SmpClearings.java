package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** One clearing per named piece. No chunk requests or first-generated-wins decisions. */
final class SmpClearings {
    record Site(String model, ChunkPos chunk, int y, int turn) {}

    static boolean beforeVegetation(SmpPorts district,String model) {
        if(district.id().equals("ilha_do_parque") || district.id().equals("ilha_das_mares")
                || district.id().equals("ilha_do_farol"))return true;
        if(SmpRepeatBiomes.beforeVegetation(district,model) || SmpSavannaCamp.beforeVegetation(district,model))return true;
        return district.id().equals("ilha_do_cassino") && (model.equals("bard")
                    || model.equals("bandstand") || model.startsWith("cassino_"))
                || district.id().equals("ilha_pirata") && (model.equals("tent") || model.equals("fishing")
                    || model.startsWith("pirata_"))
                || district.id().equals("ilha_real_dominada") && (model.equals("rt_shepherd_1")
                    || model.equals("archery") || SmpRealDominadaLanding.forestOutpost(model))
                || SmpShipyardSite.beforeVegetation(district,model)
                || SmpWoodlandCamp.beforeVegetation(district,model)
                || SmpSeasonCamp.beforeVegetation(district,model);
    }
    private final ConcurrentHashMap<NaturalIslands.Island,List<Site>> sites=new ConcurrentHashMap<>();

    List<Site> plan(NaturalChunkGenerator generator, NaturalIslands.Island island,
                    LevelHeightAccessor level, RandomState random) {
        if(island.biomeIndex()==SmpTerrain.MEADOW)
            return sites.computeIfAbsent(island,i->SmpLindaMeadow.plan(i,new SmpRouteHeights(generator,level,random)));
        if(island.biomeIndex()==SmpTerrain.GUITAR)
            return sites.computeIfAbsent(island,i->SmpGuitarCamp.plan(i,new SmpRouteHeights(generator,level,random)));
        var district=SmpPorts.get(island.biomeIndex());
        if(island.biomeIndex()==SmpTerrain.EGG)
            return sites.computeIfAbsent(island,i->SmpEggPasture.plan(generator,i,level,random));
        if(island.biomeIndex()==SmpTerrain.ROSES)
            return sites.computeIfAbsent(island,i->SmpLoveGarden.plan(i,new SmpRouteHeights(generator,level,random)));
        if (generator.naturalBiomes().chart().atlas.version() == 2 && SmpRepeatBiomes.hasDiscoveries(district)) {
            return sites.computeIfAbsent(island, i -> {
                var camp = district.id().equals(SmpSavannaCamp.ID) ? SmpSavannaCamp.plan(generator,i,level,random)
                        : district.id().equals(SmpWoodlandCamp.ID) ? SmpWoodlandCamp.planSites(generator,i,level,random)
                        : List.<Site>of();
                return SmpRepeatBiomes.extend(generator,i,district,level,random,camp);
            });
        }
        if(district==null || !district.uniqueClearings())return List.of();
        if(district.id().equals(SmpSavannaCamp.ID))
            return sites.computeIfAbsent(island,i->SmpSavannaCamp.plan(generator,i,level,random));
        if(district.id().equals(SmpWoodlandCamp.ID))
            return sites.computeIfAbsent(island,i->SmpWoodlandCamp.planSites(generator,i,level,random));
        if (district.theme().equals("wreck"))
            return sites.computeIfAbsent(island,i->SmpShipyardSite.planClearings(generator,i,district,level,random));
        if (district.theme().equals("mangrove"))
            return sites.computeIfAbsent(island,i->{
                var sampled=new java.util.HashMap<Long,Integer>();
                var mouth=generator.naturalBiomes().chart().atlas.version()==2
                        ?generator.mangrove.mouth(generator,i,district,level,random):null;
                return SmpMangroveLanding.planBanks(i,district,(x,z)->sampled.computeIfAbsent(
                        ChunkPos.asLong(x,z),key->generator.getBaseHeight(x,z,
                                net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1),mouth);
            });
        if(district.theme().equals("seasons"))
            return sites.computeIfAbsent(island,i->SmpSeasonCamp.plan(generator,i,district,level,random));
        return sites.computeIfAbsent(island,i->{
            List<Site> result=new ArrayList<>();
            int reach=(int)Math.ceil(i.radius()/16.);
            boolean casino=district.id().equals("ilha_do_cassino");
            boolean pirate=district.id().equals("ilha_pirata");
            boolean crown=district.id().equals("ilha_real_dominada")
                    && generator.naturalBiomes().chart().atlas.version()==2;
            var heights=district.repeat() || casino || pirate || crown ? new SmpRouteHeights(generator,level,random) : null;
            int centerX=crown?district.centerX(i):i.x(),centerZ=crown?district.centerZ(i):i.z();
            int extent=crown?16:reach;
            for(String name:district.outposts()) {
                boolean forestOutpost=crown && SmpRealDominadaLanding.forestOutpost(name);
                boolean casinoDiscovery=casino && name.startsWith("cassino_");
                boolean harbourLot=pirate && name.startsWith("pirata_porto_");
                boolean pirateDiscovery=pirate && name.startsWith("pirata_") && !harbourLot;
                boolean pirateTent=pirate && name.equals("tent");
                boolean coreto=casino && name.equals("bandstand");
                boolean cabin=district.theme().equals("light") && name.equals("sea_pair");
                var rng=new SplittableRandom(i.salt()^name.hashCode()^(cabin?0x50414952L:0));
                Site best=null;
                int least=3;
                double bestCampCost=Double.POSITIVE_INFINITY;
                for(int n=0;n<(forestOutpost && !crown || casinoDiscovery || harbourLot || pirateDiscovery?768:
                        cabin || coreto || pirateTent?384:crown?1600:192);n++) {
                    // Real Dominada: se o terreno desta seed nao deu lote perfeito, aceita um degrau a mais e vizinho mais perto.
                    if(crown && n>=(forestOutpost?768:320)) { if(best!=null)break; least=5; }
                    var cp=new ChunkPos((centerX>>4)+rng.nextInt(-extent,extent+1),
                            (centerZ>>4)+rng.nextInt(-extent,extent+1));
                    if(harbourLot || pirateTent) {
                        cp=new ChunkPos((district.centerX(i)>>4)+rng.nextInt(-7,8),
                                (district.centerZ(i)>>4)+rng.nextInt(harbourLot?-8:-7,harbourLot?1:5));
                    }
                    if(coreto) {
                        cp=new ChunkPos((district.centerX(i)>>4)+rng.nextInt(2,6),
                                ((district.centerZ(i)-27)>>4)+rng.nextInt(-3,4));
                    }
                    if(district.theme().equals("wreck")) {
                        // Search the natural flanks behind the working dock, close enough
                        // to walk back with salvaged material.
                        int cx=district.centerX(i)>>4,cz=district.centerZ(i)>>4;
                        cp=new ChunkPos(cx+rng.nextInt(-10,11),cz+rng.nextInt(-11,2));
                    }
                    // One coastal camp per occurrence. Keep its second piece within walking distance.
                    if(district.repeat() && !result.isEmpty()) {
                        var anchor=result.getFirst().chunk();
                        int radius=district.theme().equals("baobab")?1:2;
                        int dx=rng.nextInt(-radius,radius+1),dz=rng.nextInt(-radius,radius+1);
                        if(dx==0 && dz==0)continue;
                        cp=new ChunkPos(anchor.x+dx,anchor.z+dz);
                    }
                    int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
                    double inland=i.interior(x,z);
                    var candidate=cp;
                    if(district.repeat() && inland>district.habitat().shore()+32)continue;
                    int minInland=harbourLot || pirateTent || pirateDiscovery ? 24 : district.repeat()?26:
                            district.theme().equals("wreck")?24:55;
                    int minMargin=harbourLot || pirateTent?12:pirateDiscovery?65:
                            district.theme().equals("wreck")?18:crown?24:coreto?12:casinoDiscovery?45:100;
                    int minSeparation=harbourLot?2:pirateDiscovery?5:district.theme().equals("wreck")?2:
                            crown?n>=768?3:5:coreto?3:casinoDiscovery?5:12;
                    if(inland<minInland || inland>i.radius()*.8 || SmpSalmoura.margin(i,x,z)<minMargin
                            || district.theme().equals("tide") && SmpTideCoast.near(i,district,x,z,32)
                            || !district.repeat() && result.stream().anyMatch(s->s.chunk.getChessboardDistance(candidate)<minSeparation))continue;
                    if(harbourLot && (Math.abs(x-district.centerX(i))>101 || z>district.centerZ(i)-7))continue;
                    if(pirateDiscovery && (name.equals("pirata_bote") || name.equals("pirata_facho"))
                            && inland>150)continue;
                    if(crown && (z>centerZ+37 || Math.hypot(x-centerX,z-centerZ)>238))continue;
                    if(forestOutpost && Math.hypot(x-centerX,z-centerZ)<112)continue;
                    if(district.theme().equals("light")) {
                        if(name.equals("sea_hut") && inland>i.radius()*.27)continue;
                        if(name.equals("sea_pair") && inland>i.radius()*.34)continue;
                    }
                    int turn=rng.nextInt(4);
                    var model=SmpModels.coastal(name,turn);
                    if(model==null || model.width()>14 || model.length()>14)break;
                    int low=320,high=-64;
                    for(int dx:new int[]{-model.width()/2,0,(model.width()-1)/2})
                        for(int dz:new int[]{-model.length()/2,0,(model.length()-1)/2}) {
                            int y=heights!=null?heights.at(x+dx,z+dz)+1:
                                    generator.getBaseHeight(x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG,level,random);
                            low=Math.min(low,y);
                            high=Math.max(high,y);
                        }
                    if(low<=64)continue;
                    if(district.theme().equals("wreck")) {
                        if(high-low>1)continue;
                        int dx=x-district.centerX(i), dz=z-district.centerZ(i);
                        double cost=Math.abs(Math.hypot(dx,dz)-72)+8*(high-low)+3*Math.abs(low-78);
                        if(cost>=bestCampCost)continue;
                        bestCampCost=cost;
                        best=new Site(name,cp,(low+high)/2-1,turn);
                        continue;
                    }
                    if(district.id().equals("bioma_baobab_savanna")) {
                        if(high-low>1)continue;
                        double distance=Math.abs(inland-48);
                        double cost=distance+5*(high-low)+2*Math.abs(low-78);
                        if(!result.isEmpty()) {
                            var tent=result.getFirst();
                            cost+=Math.abs(low-1-tent.y())*9;
                        }
                        if(cost>=bestCampCost)continue;
                        bestCampCost=cost;
                        best=new Site(name,cp,(low+high)/2-1,turn);
                        continue;
                    }
                    if(district.id().equals("bioma_woodland")) {
                        if(high-low>1)continue;
                        double cost=Math.abs(inland-55)+6*(high-low)+2*Math.abs(low-79);
                        if(!result.isEmpty()) {
                            var shelter=result.getFirst();
                            cost+=Math.abs(low-1-shelter.y())*8;
                            cost+=shelter.chunk().getChessboardDistance(cp)*6;
                        }
                        if(cost>=bestCampCost)continue;
                        bestCampCost=cost;
                        best=new Site(name,cp,(low+high)/2-1,turn);
                        continue;
                    }
                    if(high-low>=least)continue;
                    if(crown || casino && !name.equals("picnic") || harbourLot || pirateDiscovery
                            || pirate && (name.equals("fishing") || pirateTent)) {
                        var columns=new java.util.BitSet(model.width()*model.length());
                        for(var cell:model.cells())if(!cell.state().isAir())columns.set(cell.z()*model.width()+cell.x());
                        for(int column=columns.nextSetBit(0);column>=0;column=columns.nextSetBit(column+1)) {
                            int y=heights.at(x-model.width()/2+column%model.width(),
                                    z-model.length()/2+column/model.width())+1;
                            low=Math.min(low,y);
                            high=Math.max(high,y);
                            if(low<=64 || high-low>=least)break;
                        }
                        if(low<=64 || high-low>=least)continue;
                    }
                    if(district.theme().equals("light") && (name.equals("sea_pair") || name.equals("sea_hut"))
                            && !SmpLighthouseWreck.clearance(generator,level,random,model,x,z,high))continue;
                    if(crown && (high-low>(n>=768?3:1) || !forestOutpost
                            && !SmpRealDominadaLanding.courtReachable(i,district,heights,cp)))continue;
                    least=high-low;
                    best=new Site(name,cp,(low+high)/2-1,turn);
                    if(least==0)break;
                }
                if(best==null)com.mojang.logging.LogUtils.getLogger().error("SMP missing clearing {} {}",district.id(),name);
                else result.add(best);
            }
            return List.copyOf(result);
        });
    }
}
