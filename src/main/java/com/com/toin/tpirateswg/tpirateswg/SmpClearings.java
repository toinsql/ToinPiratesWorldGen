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
    private final ConcurrentHashMap<NaturalIslands.Island,List<Site>> sites=new ConcurrentHashMap<>();

    List<Site> plan(NaturalChunkGenerator generator, NaturalIslands.Island island,
                    LevelHeightAccessor level, RandomState random) {
        var district=SmpPorts.get(island.biomeIndex());
        if(island.biomeIndex()==SmpTerrain.EGG)
            return sites.computeIfAbsent(island,i->SmpEggPasture.plan(generator,i,level,random));
        if(district==null || !district.uniqueClearings())return List.of();
        return sites.computeIfAbsent(island,i->{
            List<Site> result=new ArrayList<>();
            int reach=(int)Math.ceil(i.radius()/16.);
            var heights=district.repeat()?new SmpRouteHeights(generator,level,random):null;
            for(String name:district.outposts()) {
                var rng=new SplittableRandom(i.salt()^name.hashCode());
                Site best=null;
                int least=3;
                for(int n=0;n<192;n++) {
                    var cp=new ChunkPos((i.x()>>4)+rng.nextInt(-reach,reach+1),
                            (i.z()>>4)+rng.nextInt(-reach,reach+1));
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
                    if(inland<(district.repeat()?26:55) || inland>i.radius()*.8 || SmpSalmoura.margin(i,x,z)<100
                            || district.theme().equals("tide") && SmpTideCoast.near(i,district,x,z,32)
                            || !district.repeat() && result.stream().anyMatch(s->s.chunk.getChessboardDistance(candidate)<12))continue;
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
                    if(low<=64 || high-low>=least)continue;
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
