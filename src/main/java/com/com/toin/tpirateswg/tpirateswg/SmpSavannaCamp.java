package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.RandomState;

/** Match the tent and its small enclosure to a genuinely level patch of the savanna. */
final class SmpSavannaCamp {
    static final String ID="bioma_baobab_savanna";
    private record Fit(SmpClearings.Site site,double cost) {}

    static boolean model(String name) {
        return name.equals("savanna_shelter") || name.equals("savanna_fold");
    }

    static boolean beforeVegetation(SmpPorts district,String name) {
        return district.id().equals(ID) && model(name);
    }

    static boolean appliesGuard(int kind,String name) {
        return kind==SmpPorts.kind(ID) && model(name);
    }

    static List<SmpClearings.Site> plan(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                       LevelHeightAccessor level,RandomState random) {
        var heights=new SmpRouteHeights(gen,level,random);
        var rng=new SplittableRandom(island.salt()^0x534156414e4e41L);
        int reach=(int)Math.ceil(island.radius()/16.);
        var tents=new ArrayList<Fit>();
        for(int n=0;n<640;n++) {
            var cp=new ChunkPos((island.x()>>4)+rng.nextInt(-reach,reach+1),
                    (island.z()>>4)+rng.nextInt(-reach,reach+1));
            int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
            double inland=island.interior(x,z);
            if(inland<28 || inland>165)continue;
            int y=heights.at(x,z);
            if(y<65 || y>108)continue;
            int turn=rng.nextInt(4);
            var fit=fit(heights,cp,"savanna_shelter",turn);
            if(fit==null)continue;
            double score=Math.abs(inland-58)+2*Math.abs(fit.y()-78);
            tents.add(new Fit(fit,score));
        }
        tents.sort(Comparator.comparingDouble(Fit::cost));
        for(var tent:tents) {
            var cp=tent.site().chunk();
            Fit best=null;
            for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++) {
                if(u==0 && v==0)continue;
                var next=new ChunkPos(cp.x+u,cp.z+v);
                int x=next.getMiddleBlockX(),z=next.getMiddleBlockZ();
                if(island.interior(x,z)<20 || Math.abs(heights.at(x,z)-tent.site().y())>3)continue;
                for(int turn=0;turn<4;turn++) {
                    var fold=fit(heights,next,"savanna_fold",turn);
                    if(fold==null)continue;
                    double cost=4*Math.abs(fold.y()-tent.site().y())
                            +8*Math.hypot(u,v);
                    if(best==null || cost<best.cost())best=new Fit(fold,cost);
                }
            }
            if(best!=null) {
                com.mojang.logging.LogUtils.getLogger().info("Savanna paired camp {} {}",tent.site(),best.site());
                return List.of(tent.site(),best.site());
            }
        }
        com.mojang.logging.LogUtils.getLogger().error("No natural paired savanna camp {} (tent candidates {})",
                island.salt(),tents.size());
        return List.of();
    }

    private static SmpClearings.Site fit(SmpRouteHeights heights,ChunkPos cp,String name,int turn) {
        var model=SmpModels.coastal(name,turn);
        if(model==null)return null;
        int left=cp.getMiddleBlockX()-model.width()/2,north=cp.getMiddleBlockZ()-model.length()/2;
        int lo=320,hi=-64;
        var columns=new java.util.BitSet(model.width()*model.length());
        var feet=new java.util.BitSet(model.width()*model.length());
        for(var cell:model.cells())if(!cell.state().isAir()) {
            int index=cell.z()*model.width()+cell.x();
            columns.set(index);
            if(cell.y()==1)feet.set(index);
        }
        int footing=-1;
        for(int i=columns.nextSetBit(0);i>=0;i=columns.nextSetBit(i+1)) {
            int h=heights.at(left+i%model.width(),north+i/model.width());
            if(h<64)return null;
            lo=Math.min(lo,h);
            hi=Math.max(hi,h);
            if(hi-lo>1)return null;
            if(feet.get(i)) {
                if(footing<0)footing=h;
                else if(footing!=h)return null;
            }
        }
        if(footing!=hi)return null;
        return new SmpClearings.Site(name,cp,hi,turn);
    }
}
