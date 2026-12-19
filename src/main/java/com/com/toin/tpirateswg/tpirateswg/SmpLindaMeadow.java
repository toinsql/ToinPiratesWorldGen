package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.world.level.ChunkPos;

/** A single pair of landmarks separated by the rise from a sheltered cove. */
final class SmpLindaMeadow {
    static List<SmpClearings.Site> plan(NaturalIslands.Island i,SmpRouteHeights heights) {
        var rng=new SplittableRandom(i.salt()^0x4d4541444f57L);
        var sites=new ArrayList<SmpClearings.Site>();
        double start=rng.nextDouble(Math.PI*2);
        for(String name:List.of("garden_ruin","picnic")) {
            boolean ruin=name.equals("garden_ruin");
            SmpClearings.Site best=null;
            double score=Double.POSITIVE_INFINITY;
            for(int n=0;n<160;n++) {
                double angle=start+rng.nextDouble(-.45,.45);
                double radius=i.radius()*rng.nextDouble(.72,.93);
                int x=i.x()+(int)(radius*Math.cos(angle)), z=i.z()+(int)(radius*Math.sin(angle));
                if(!ruin && !sites.isEmpty()) {
                    var head=sites.getFirst().chunk();
                    x=head.getMiddleBlockX()+(int)(rng.nextDouble(36,84)*Math.cos(angle));
                    z=head.getMiddleBlockZ()+(int)(rng.nextDouble(36,84)*Math.sin(angle));
                }
                var cp=new ChunkPos(x>>4,z>>4);
                x=cp.getMiddleBlockX();
                z=cp.getMiddleBlockZ();
                double inland=i.interior(x,z);
                if(inland<17 || !sites.isEmpty() && cp.getChessboardDistance(sites.getFirst().chunk())<2)continue;
                int y=heights.at(x,z);
                if(y<64 || y>240)continue;
                int lo=y,hi=y;
                for(int dx:new int[]{-3,3})for(int dz:new int[]{-3,3}) {
                    int h=heights.at(x+dx,z+dz);
                    lo=Math.min(lo,h);
                    hi=Math.max(hi,h);
                }
                if(lo<64 || hi-lo>1)continue;
                double cost=(hi-lo)*14+Math.abs(inland-(ruin?92:36));
                if(!ruin && !sites.isEmpty())cost+=Math.abs(y-sites.getFirst().y()+5);
                if(cost<score) {
                    best=new SmpClearings.Site(name,cp,hi,rng.nextInt(4));
                    score=cost;
                }
                if(score<8)break;
            }
            if(best!=null)sites.add(best);
            else com.mojang.logging.LogUtils.getLogger().error("SMP ilha_linda missing {}",name);
        }
        return List.copyOf(sites);
    }
}
