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
        if(district==null || !district.uniqueClearings())return List.of();
        return sites.computeIfAbsent(island,i->{
            List<Site> result=new ArrayList<>();
            int reach=(int)Math.ceil(i.radius()/16.);
            for(String name:district.outposts()) {
                var rng=new SplittableRandom(i.salt()^name.hashCode());
                Site best=null;
                int least=3;
                for(int n=0;n<192;n++) {
                    var cp=new ChunkPos((i.x()>>4)+rng.nextInt(-reach,reach+1),
                            (i.z()>>4)+rng.nextInt(-reach,reach+1));
                    int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
                    double inland=i.interior(x,z);
                    if(inland<55 || inland>i.radius()*.8 || SmpSalmoura.margin(i,x,z)<100
                            || district.theme().equals("tide") && SmpTideCoast.near(i,district,x,z,32)
                            || result.stream().anyMatch(s->s.chunk.getChessboardDistance(cp)<12))continue;
                    int turn=rng.nextInt(4);
                    var model=SmpModels.coastal(name,turn);
                    if(model==null || model.width()>14 || model.length()>14)break;
                    int low=320,high=-64;
                    for(int dx:new int[]{-model.width()/2,0,(model.width()-1)/2})
                        for(int dz:new int[]{-model.length()/2,0,(model.length()-1)/2}) {
                            int y=generator.getBaseHeight(x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG,level,random);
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
