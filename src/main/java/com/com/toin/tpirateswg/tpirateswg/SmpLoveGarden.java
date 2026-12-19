package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.world.level.ChunkPos;

/** The gazebo overlooks a single picnic and apiary on either side of the approach. */
final class SmpLoveGarden {
    static List<SmpClearings.Site> plan(NaturalIslands.Island i,SmpRouteHeights heights) {
        var rng=new SplittableRandom(i.salt()^0x524f534553L);
        var garden=new ArrayList<SmpClearings.Site>();
        int cx=i.x()+(int)(i.radius()*rng.nextDouble(-.35,.35));
        int lo=i.z(),hi=lo+(int)(i.radius()*1.25)+75;
        while(hi-lo>1) {
            int mid=lo+(hi-lo)/2;
            if(i.interior(cx,mid)>58)lo=mid;else hi=mid;
        }
        int cz=lo;
        int side=rng.nextBoolean()?1:-1;
        for(String name:List.of("bandstand","apiary","picnic")) {
            boolean core=name.equals("bandstand");
            int tx=cx+(core?0:name.equals("apiary")?side*24:-side*24);
            int tz=cz+(core?0:name.equals("apiary")?8:21);
            double best=Double.POSITIVE_INFINITY;
            SmpClearings.Site choice=null;
            var tried=new java.util.HashSet<ChunkPos>();
            for(int n=0;n<128;n++) {
                int extent=12+n/2;
                var cp=new ChunkPos((tx+rng.nextInt(-extent,extent+1))>>4,
                        (tz+rng.nextInt(-extent,extent+1))>>4);
                int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
                if(!tried.add(cp) || garden.stream().anyMatch(a->cp.equals(a.chunk()))
                        || i.interior(x,z)<17)continue;
                int h=heights.at(x,z);
                if(h<64 || h>225)continue;
                int bottom=h,top=h;
                int reach=core?3:name.equals("apiary")?1:2;
                for(int dx:new int[]{-reach,reach})for(int dz:new int[]{-reach,reach}) {
                    int y=heights.at(x+dx,z+dz);
                    bottom=Math.min(bottom,y);
                    top=Math.max(top,y);
                }
                if(bottom<64 || top-bottom>1)continue;
                double score=Math.hypot(x-tx,z-tz)+10*(top-bottom);
                if(!garden.isEmpty())score+=4*Math.abs(top-garden.getFirst().y()+2);
                if(score<best) {
                    choice=new SmpClearings.Site(name,cp,top,rng.nextInt(4));
                    best=score;
                }
                if(best<15)break;
            }
            if(choice==null) {
                com.mojang.logging.LogUtils.getLogger().error("SMP ilha_do_amor missing {}",name);
                continue;
            }
            garden.add(choice);
            if(core) {
                cx=choice.chunk().getMiddleBlockX();
                cz=choice.chunk().getMiddleBlockZ();
            }
        }
        return List.copyOf(garden);
    }
}
