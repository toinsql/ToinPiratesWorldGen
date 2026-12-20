package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;

/** The quay uses individual piles. The surrounding bank and bed remain in terrain generation. */
final class SmpPirateCove {
    private SmpPirateCove() {}

    static double berthDensity(NaturalIslands.Island island,int x,int y,int z,double density,boolean preliminary) {
        if(z<40 || z>82 || Math.abs(x)>17 || y<52)return density;
        double center=2*NaturalIslands.noise(island.salt(),z/15.,7);
        double swell=1.5*NaturalIslands.noise(island.salt(),x/8.,z/12.);
        double end=Math.min(z-40,82-z)/9.;
        double side=(17-Math.abs(x-center))/5.;
        double weight=NaturalIslands.fade(Math.clamp(Math.min(end,side),0,1));
        double bed=(57+swell-y)/8+(preliminary?.4:0);
        return Math.min(density,net.minecraft.util.Mth.lerp(weight,density,bed));
    }

    static void reserveTentEntrance(ChunkAccess chunk,SmpModels.Placement placement,int turn,
                                    Map<Long,BlockState> cells) {
        var direction=Direction.WEST;
        for(int quarter=0;quarter<Math.floorMod(turn,4);quarter++)direction=direction.getClockWise();
        int radius=direction.getAxis()==Direction.Axis.X ? placement.model.width()/2 : placement.model.length()/2;
        var center=new BlockPos(placement.x+placement.model.width()/2,placement.y,
                placement.z+placement.model.length()/2);
        var side=direction.getClockWise();
        for(int distance=radius-1;distance<=radius+3;distance++) {
            for(int across=-1;across<=1;across++) {
                var foot=center.relative(direction,distance).relative(side,across);
                if(!chunk.getPos().equals(new ChunkPos(foot)))continue;
                var walk=chunk.getBlockState(foot);
                if(!walk.isSolid())continue;
                for(int dy=1;dy<=3;dy++) {
                    var point=foot.above(dy);
                    var state=chunk.getBlockState(point);
                    if(state.isAir())cells.putIfAbsent(point.asLong(),state);
                }
            }
        }
    }

    static final class Paths {
        private record Lot(int x,int z,int width,int length,boolean harbour) {
            boolean touches(Point point) {
                return Math.abs(point.x()-x)<=width/2+2 && Math.abs(point.z()-z)<=length/2+2;
            }
        }

        private final Map<NaturalIslands.Island,Map<Long,List<BlockPos>>> plans=new ConcurrentHashMap<>();

        void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
                  LevelHeightAccessor level,RandomState random,ChunkAccess chunk,List<SmpClearings.Site> sites) {
            var plan=plans.computeIfAbsent(island,key->plan(gen,key,district,level,random,sites));
            for(var point:plan.getOrDefault(chunk.getPos().toLong(),List.of())) {
                var soil=chunk.getBlockState(point);
                if(!(soil.is(BlockTags.DIRT) || soil.is(BlockTags.SAND)
                        || soil.is(BlockTags.BASE_STONE_OVERWORLD)))continue;
                if(!chunk.getBlockState(point.above()).isAir() || !chunk.getBlockState(point.above(2)).isAir())continue;
                chunk.setBlockState(point,Blocks.MOSSY_COBBLESTONE.defaultBlockState(),false);
            }
        }

        private static Map<Long,List<BlockPos>> plan(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                                    SmpPorts district,LevelHeightAccessor level,RandomState random,
                                                    List<SmpClearings.Site> sites) {
            var lots=new ArrayList<Lot>();
            for(var site:sites) {
                var model=SmpModels.coastal(site.model(),site.turn());
                if(model!=null)lots.add(new Lot(site.chunk().getMiddleBlockX(),site.chunk().getMiddleBlockZ(),
                        model.width(),model.length(),site.model().startsWith("pirata_porto_")));
            }
            int cx=district.centerX(island),cz=district.centerZ(island);
            var heights=new SmpRouteHeights(gen,level,random);
            var ground=new HashMap<Point,Integer>();
            ToIntFunction<Point> walkable=p->ground.computeIfAbsent(p,key->{
                if(Math.abs(key.x()-cx)>128 || Math.abs(key.z()-cz)>150 || island.interior(key.x(),key.z())<10)
                    return SmpPathfinder.BLOCKED;
                for(var lot:lots)if(lot.touches(key))return SmpPathfinder.BLOCKED;
                int height=heights.at(key.x(),key.z());
                return height>=63 && height<=140 ? height : SmpPathfinder.BLOCKED;
            });
            var links=new HashMap<Long,List<BlockPos>>();
            var start=new Point(cx,cz+8);
            for(var lot:lots) {
                if(!lot.harbour)continue;
                var candidates=Set.of(new Point(lot.x+lot.width/2+3,lot.z),new Point(lot.x-lot.width/2-3,lot.z),
                        new Point(lot.x,lot.z+lot.length/2+3),new Point(lot.x,lot.z-lot.length/2-3));
                var path=SmpPathfinder.link(start,candidates,walkable,12000);
                for(var node:path)links.computeIfAbsent(node.chunk(),ignored->new ArrayList<>())
                        .add(new BlockPos(node.x(),walkable.applyAsInt(node),node.z()));
            }
            return Map.copyOf(links);
        }
    }

    static void decks(SmpPorts port,NaturalIslands.Island island,ChunkAccess chunk) {
        int cx=port.centerX(island),cz=port.centerZ(island),y=port.floor();
        var cp=chunk.getPos();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
            int u=x-cx,v=z-cz;
            boolean gangway=Math.abs(u)<=2 && v>=8 && v<=58;
            boolean beachLink=u>=-20 && u<=11 && v>=29 && v<=31;
            boolean westJetty=u>=-21 && u<=-17 && v>=32 && v<=45;
            boolean eastSteps=u>=8 && u<=11 && v>=32 && v<=37;
            if(!gangway && !beachLink && !westJetty && !eastSteps)continue;
            var at=new BlockPos(x,y,z);
            chunk.setBlockState(at,Blocks.SPRUCE_PLANKS.defaultBlockState(),false);
            boolean support=(u==-2 || u==2 || u==-21 || u==11) && v%6==0;
            if(!support)continue;
            for(int depth=1;depth<=18;depth++) {
                var below=at.below(depth);
                var old=chunk.getBlockState(below);
                if(!old.isAir() && !old.is(Blocks.WATER))break;
                chunk.setBlockState(below,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(),false);
            }
            if(chunk.getBlockState(at.above()).isAir())
                chunk.setBlockState(at.above(),Blocks.LANTERN.defaultBlockState(),false);
        }
    }
}
