package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Seed-dependent placement of individual rural pieces without terrain clearing. */
final class SmpGrainIsland {
    private record Site(SmpModels.Model model, int x, int y, int z) {}
    private static final Map<NaturalChunkGenerator, Map<NaturalIslands.Island, List<Site>>> CACHE = new WeakHashMap<>();
    private static final String[] PIECES = {"grain_mill", "grain_workshop", "grain_wheat", "grain_orchard", "grain_pen", "grain_harvest", "grain_home_1", "grain_home_2", "grain_home_3"};

    static void decorate(NaturalChunkGenerator generator, WorldGenLevel level, ChunkAccess chunk,
                         NaturalIslands.Island island, SmpPorts district) {
        List<Site> plan;
        synchronized (CACHE) {
            var plans = CACHE.computeIfAbsent(generator, g -> new java.util.HashMap<>());
            plan = plans.computeIfAbsent(island, i -> plan(generator, level, i));
        }
        var cp = chunk.getPos(); var pos = new BlockPos.MutableBlockPos();
        for (var site : plan) {
            var model = site.model(); int left = site.x()-model.width()/2, top = site.z()-model.length()/2;
            if (left > cp.getMaxBlockX() || top > cp.getMaxBlockZ() || left+model.width()-1 < cp.getMinBlockX() || top+model.length()-1 < cp.getMinBlockZ()) continue;
            for (var cell : model.cells()) {
                int x=left+cell.x(), z=top+cell.z();
                if (x<cp.getMinBlockX() || x>cp.getMaxBlockX() || z<cp.getMinBlockZ() || z>cp.getMaxBlockZ() || cell.state().isAir()) continue;
                chunk.setBlockState(pos.set(x,site.y()+cell.y(),z),cell.state(),false);
            }
        }
    }
    private static List<Site> plan(NaturalChunkGenerator generator, WorldGenLevel level, NaturalIslands.Island island) {
        var sites = new ArrayList<Site>();
        var randomState = level.getLevel().getChunkSource().randomState();
        int reach = Math.max(1,(int)(island.radius()*.57));
        for (String name : PIECES) {
            var rng = new SplittableRandom(island.salt() ^ name.hashCode());
            Site best = null; int bestScore = Integer.MAX_VALUE;
            for (int n=0;n<600;n++) {
                int turn=rng.nextInt(4); var model=SmpModels.coastal(name,turn);
                if(model==null) break;
                int x=island.x()+rng.nextInt(-reach,reach+1), z=island.z()+rng.nextInt(-reach,reach+1);
                int extent=Math.max(model.width(),model.length())/2;
                if(island.interior(x,z)<extent+32)continue;
                boolean collision=false;
                for(var other:sites) if(Math.abs(x-other.x()) < (model.width()+other.model().width())/2+16
                        && Math.abs(z-other.z()) < (model.length()+other.model().length())/2+16) {collision=true;break;}
                if(collision)continue;
                int lo=320,hi=-64;
                for(int dx:new int[]{-model.width()/2,0,(model.width()-1)/2})
                    for(int dz:new int[]{-model.length()/2,0,(model.length()-1)/2}) {
                        int y=generator.getBaseHeight(x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG,level,randomState);
                        lo=Math.min(lo,y);hi=Math.max(hi,y);
                    }
                if(lo<=64 || hi-lo>2)continue;
                int score=(hi-lo)*100 + (int)(Math.hypot(x-island.x(),z-island.z())/20);
                if(score<bestScore) {bestScore=score;best=new Site(model,x,lo-1,z);}
            }
            if(best==null) com.mojang.logging.LogUtils.getLogger().error("SMP grain missing terrain or model {} island {}",name,island.salt());
            else sites.add(best);
        }
        return List.copyOf(sites);
    }
}
