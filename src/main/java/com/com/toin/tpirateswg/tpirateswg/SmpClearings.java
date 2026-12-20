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
        return district.id().equals("ilha_do_cassino") && model.equals("bard")
                || district.id().equals("ilha_pirata") && (model.equals("tent") || model.equals("fishing"))
                || district.id().equals("ilha_real_dominada") && (model.equals("rt_shepherd_1") || model.equals("archery"));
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
        if(district==null || !district.uniqueClearings())return List.of();
        if (district.theme().equals("mangrove"))
            return sites.computeIfAbsent(island,i->SmpMangroveLanding.planBanks(i,district,
                    new SmpRouteHeights(generator,level,random)));
        if(district.theme().equals("seasons"))return sites.computeIfAbsent(island,i->{
            // Choose the picnic on native ground near the union of the four seasons.
            var heights=new SmpRouteHeights(generator,level,random);
            var center=new ChunkPos(i.x()>>4,i.z()>>4);
            var selected=new ArrayList<Site>();
            for(String name:district.outposts()) {
                var rng=new SplittableRandom(i.salt()^name.hashCode());
                Site best=null;
                double cost=Double.POSITIVE_INFINITY;
                boolean picnic=name.equals("picnic");
                var anchor=selected.isEmpty()?center:selected.getFirst().chunk();
                int span=picnic?3:2;
                for(int u=-span;u<=span;u++)for(int v=-span;v<=span;v++) {
                    var cp=new ChunkPos(anchor.x+u,anchor.z+v);
                    if(selected.stream().anyMatch(s->s.chunk().equals(cp)))continue;
                    int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
                    double distance=Math.hypot(x-anchor.getMiddleBlockX(),z-anchor.getMiddleBlockZ());
                    if(!picnic && (distance<14 || distance>39) || i.interior(x,z)<18)continue;
                    int y=heights.at(x,z),lo=y,hi=y;
                    int extent=picnic?2:1;
                    for(int dx:new int[]{-extent,0,extent})for(int dz:new int[]{-extent,0,extent}) {
                        int h=heights.at(x+dx,z+dz);
                        lo=Math.min(lo,h);
                        hi=Math.max(hi,h);
                    }
                    if(lo<64 || hi-lo>1)continue;
                    boolean hive=name.equals("apiary");
                    int anchorY=selected.isEmpty()?78:selected.getFirst().y();
                    double score=distance+Math.abs(y-anchorY)*3+8*(hi-lo)+rng.nextDouble(6)
                            +(hive && (u<0 || v>0)?14:0);
                    if(score<cost) {
                        best=new Site(name,cp,hi,rng.nextInt(4));
                        cost=score;
                    }
                }
                if(best!=null)selected.add(best);
                else com.mojang.logging.LogUtils.getLogger().error("Missing seasonal site {} {}",name,i.salt());
            }
            return List.copyOf(selected);
        });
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
                boolean cabin=district.theme().equals("light") && name.equals("sea_pair");
                var rng=new SplittableRandom(i.salt()^name.hashCode()^(cabin?0x50414952L:0));
                Site best=null;
                int least=3;
                double bestCampCost=Double.POSITIVE_INFINITY;
                for(int n=0;n<(cabin?384:crown?320:192);n++) {
                    var cp=new ChunkPos((centerX>>4)+rng.nextInt(-extent,extent+1),
                            (centerZ>>4)+rng.nextInt(-extent,extent+1));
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
                    if(inland<(district.repeat()?26:district.theme().equals("wreck")?24:55) || inland>i.radius()*.8
                            || SmpSalmoura.margin(i,x,z)<(district.theme().equals("wreck")?18:crown?24:100)
                            || district.theme().equals("tide") && SmpTideCoast.near(i,district,x,z,32)
                            || !district.repeat() && result.stream().anyMatch(s->s.chunk.getChessboardDistance(candidate)<(district.theme().equals("wreck")?2:crown?5:12)))continue;
                    if(crown && (z>centerZ+37 || Math.hypot(x-centerX,z-centerZ)>238))continue;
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
                    if(crown || casino && !name.equals("picnic") || pirate && (name.equals("fishing") || name.equals("tent"))) {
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
                    if(crown && (high-low>1 || !SmpRealDominadaLanding.courtReachable(i,district,heights,cp)))continue;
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
