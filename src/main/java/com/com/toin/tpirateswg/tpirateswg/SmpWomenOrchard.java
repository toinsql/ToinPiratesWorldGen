package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.ToIntFunction;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

final class SmpWomenOrchard {
    static final String ID = "ilha_das_mulheres";
    static final String RANGE = ID + "_alvos";
    static final int KIND = -61;
    private static final int QUAY_LENGTH = 9;
    private static final net.minecraft.world.level.block.Block[] FLOWERS = {
            Blocks.PINK_TULIP, Blocks.ALLIUM, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.POPPY
    };
    record Landing(Point bank,int height) {
        int deck(int distance) {
            return Math.max(63,height-distance);
        }
    }
    private static final int[] DISTANCES = {12,22,32};
    private static final SmpModels.Model COURSE = course();
    private static final java.util.Map<SmpModels.Model,SmpModels.Model> CLEAN_MODELS =
            new java.util.concurrent.ConcurrentHashMap<>();

    private SmpWomenOrchard() {}

    static SmpModels.Model architecture(SmpModels.Model model) {
        return CLEAN_MODELS.computeIfAbsent(model,key -> new SmpModels.Model(key.width(),key.length(),
                java.util.Arrays.stream(key.cells()).filter(cell -> cell.y()!=0
                        || !cell.state().is(BlockTags.DIRT) && !cell.state().is(Blocks.DIRT_PATH))
                        .toArray(SmpModels.Cell[]::new)));
    }

    static SmpModels.Model range() {
        return COURSE;
    }

    private static SmpModels.Model course() {
        var cells = new ArrayList<SmpModels.Cell>();
        for (int i=0;i<DISTANCES.length;i++) {
            int x=2+5*i,z=1+DISTANCES[i];
            for (int dx=-1;dx<=1;dx++) {
                cells.add(new SmpModels.Cell(x+dx,0,1,Blocks.WHITE_WOOL.defaultBlockState()));
                cells.add(new SmpModels.Cell(x+dx,1,z,Blocks.HAY_BLOCK.defaultBlockState()));
                cells.add(new SmpModels.Cell(x+dx,2,z,
                        (dx==0?Blocks.TARGET:Blocks.HAY_BLOCK).defaultBlockState()));
            }
            cells.add(new SmpModels.Cell(x,3,z,Blocks.REDSTONE_LAMP.defaultBlockState()));
        }
        return new SmpModels.Model(15,35,cells.toArray(SmpModels.Cell[]::new));
    }

    static boolean rangeFits(SmpRoutes.Site site,SmpRouteHeights heights) {
        for (int i=0;i<DISTANCES.length;i++) {
            int x=site.x()-site.model().width()/2+2+5*i;
            int front=site.z()-site.model().length()/2+1;
            for (int dz=0;dz<=DISTANCES[i];dz++) {
                int y=heights.at(x,front+dz);
                if (y < site.y()-3 || y > site.y()+(dz>0 && dz<DISTANCES[i] ? 1:0)) return false;
            }
            for (int side : new int[]{-1,1}) {
                int ground=heights.at(x+side,front+DISTANCES[i]);
                if (ground < site.y()-3 || ground > site.y()) return false;
            }
        }
        return true;
    }

    static void protectRange(SmpRoutes.Site site,ChunkAccess chunk) {
        var cp=chunk.getPos();
        var cells=new java.util.HashMap<Long,net.minecraft.world.level.block.state.BlockState>();
        for (int i=0;i<DISTANCES.length;i++) {
            int x=site.x()-site.model().width()/2+2+5*i;
            int z=site.z()-site.model().length()/2+1;
            for (int dz=0;dz<=DISTANCES[i];dz++) for (int dx=-1;dx<=1;dx++) {
                var foot=new BlockPos(x+dx,site.y()+1,z+dz);
                if (!cp.equals(new ChunkPos(foot))) continue;
                for (int dy=0;dy<=3;dy++) SmpFlashDiscoveries.reserveAir(chunk,cells,foot.above(dy));
            }
        }
        SmpFlashDiscoveries.protect(chunk,cells);
    }

    static void supportTargets(SmpRoutes.Site site,ChunkAccess chunk) {
        var cp=chunk.getPos();
        if (Math.abs(site.x()-cp.getMiddleBlockX())>site.model().width()/2+8
                || Math.abs(site.z()-cp.getMiddleBlockZ())>site.model().length()/2+8)return;
        for (var cell:site.model().cells()) {
            if (cell.y()>1)continue;
            var foot=site.at(cell).below();
            if (!cp.equals(new ChunkPos(foot)))continue;
            var ground=foot;
            while (foot.getY()-ground.getY()<4 && chunk.getBlockState(ground).isAir())ground=ground.below();
            if (!chunk.getBlockState(ground).isSolid())continue;
            for (var at=ground.above();at.getY()<=foot.getY();at=at.above())
                chunk.setBlockState(at,Blocks.COARSE_DIRT.defaultBlockState(),false);
        }
    }

    static List<Point> landing(SmpRoutes.Site tower,int coast,Point entrance,ToIntFunction<Point> surface,
                               ToIntFunction<Point> seabed) {
        for (int dx : new int[]{0,8,-8,16,-16,24,-24,32,-32}) {
            int x=tower.x()+dx;
            for (int z=coast+26;z>Math.max(tower.z()+14,coast-45);z--) {
                var point=new Point(x,z);
                int y=surface.applyAsInt(point);
                if (y<64 || y>66 || !quayFits(new Landing(point,y),seabed)) continue;
                var route=SmpPathfinder.link(point,Set.of(entrance),surface,4800);
                if (!route.isEmpty())return route;
                break;
            }
        }
        return List.of();
    }

    private static boolean quayFits(Landing landing, ToIntFunction<Point> seabed) {
        for (int dz=1;dz<=QUAY_LENGTH+3;dz++) for (int dx=-1;dx<=1;dx++) {
            int bed=seabed.applyAsInt(landing.bank().move(dx,dz));
            if (bed >= landing.deck(dz) || (dz>=QUAY_LENGTH-1 && bed>61)
                    || (dz<=QUAY_LENGTH && bed<52)) return false;
        }
        return true;
    }

    static void drawQuay(Landing landing,ChunkAccess chunk) {
        if (landing==null) return;
        var bank=landing.bank();
        var cp=chunk.getPos();
        var cells=new java.util.HashMap<Long,net.minecraft.world.level.block.state.BlockState>();
        for (int dz=1;dz<=QUAY_LENGTH;dz++) for (int dx=-1;dx<=1;dx++) {
            var pos=new BlockPos(bank.x()+dx,landing.deck(dz),bank.z()+dz);
            if (!cp.equals(new ChunkPos(pos)) || !emptyDeck(chunk,pos)) continue;
            boolean rise=landing.deck(dz-1)>pos.getY();
            var deck=rise ? Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,Direction.NORTH) : Blocks.DARK_OAK_PLANKS.defaultBlockState();
            chunk.setBlockState(pos,deck,false);
            cells.put(pos.asLong(),deck);
            if (dx==0) {
                SmpFlashDiscoveries.reserveAir(chunk,cells,pos.above());
                SmpFlashDiscoveries.reserveAir(chunk,cells,pos.above(2));
            }
            if (dx==0 || dz%3!=0) continue;
            var foot=pos.below();
            while (foot.getY()>=52 && !chunk.getBlockState(foot).isSolid()) foot=foot.below();
            if (foot.getY()<51 || !chunk.getBlockState(foot).isSolid()) continue;
            for (var pile=foot.above();pile.getY()<pos.getY();pile=pile.above()) {
                var timber=Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
                chunk.setBlockState(pile,timber,false);
                cells.put(pile.asLong(),timber);
            }
            if (dz<QUAY_LENGTH) {
                var post=Blocks.DARK_OAK_FENCE.defaultBlockState();
                var lamp=Blocks.LANTERN.defaultBlockState();
                chunk.setBlockState(pos.above(),post,false);
                chunk.setBlockState(pos.above(2),lamp,false);
                cells.put(pos.above().asLong(),post);
                cells.put(pos.above(2).asLong(),lamp);
            }
        }
        SmpFlashDiscoveries.protect(chunk,cells);
    }

    private static boolean emptyDeck(ChunkAccess chunk,BlockPos pos) {
        var state=chunk.getBlockState(pos);
        return (state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.SHORT_GRASS))
                && chunk.getBlockState(pos.above()).isAir() && chunk.getBlockState(pos.above(2)).isAir();
    }

    static void grow(NaturalIslands.Island island,List<SmpRoutes.Site> sites,ChunkAccess chunk,
                     Predicate<Point> road) {
        if (sites.isEmpty())return;
        var tower=sites.getFirst();
        var cp=chunk.getPos();
        int cx=cp.getMiddleBlockX(),cz=cp.getMiddleBlockZ();
        if (Math.abs(cx-tower.x())>125 || cz<tower.z()-115 || cz>tower.z()+44)return;
        var rng=new SplittableRandom(island.salt()^cp.toLong());
        for (int n=0;n<29;n++) {
            int x=cp.getBlockX(rng.nextInt(16)),z=cp.getBlockZ(rng.nextInt(16));
            var point=new Point(x,z);
            if (road.test(point) || sites.stream().anyMatch(lot -> SmpLanes.inside(lot,point))) continue;
            if (sites.stream().noneMatch(lot -> Math.abs(x-lot.x())<=lot.model().width()/2+10
                    && Math.abs(z-lot.z())<=lot.model().length()/2+10)) continue;
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
            var pos=new BlockPos(x,y+1,z);
            if (y>=64 && chunk.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)
                    && (chunk.getBlockState(pos).isAir() || chunk.getBlockState(pos).is(Blocks.SHORT_GRASS)))
                chunk.setBlockState(pos,FLOWERS[rng.nextInt(FLOWERS.length)].defaultBlockState(),false);
        }
        for (int n=0;n<22;n++) {
            var tree=SmpModels.coastal(n<6?"grain_oak_medium":"grain_oak_small",rng.nextInt(4));
            if (tree==null || tree.width()>14 || tree.length()>14)continue;
            int x=cp.getMinBlockX()+tree.width()/2+1+rng.nextInt(15-tree.width());
            int z=cp.getMinBlockZ()+tree.length()/2+1+rng.nextInt(15-tree.length());
            if (sites.stream().anyMatch(site->site.overlaps(x,z,tree)))continue;
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
            if (y<64 || y>tower.y()+20 || !fitsTree(chunk,tree,x,y,z,road))continue;
            var foliage=Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
            for (var cell:tree.cells()) {
                if (cell.y()==0 || cell.state().isAir())continue;
                var at=new BlockPos(x-tree.width()/2+cell.x(),y+cell.y(),z-tree.length()/2+cell.z());
                chunk.setBlockState(at,cell.state().is(BlockTags.LEAVES)?foliage:cell.state(),false);
            }
            return;
        }
    }

    private static boolean fitsTree(ChunkAccess chunk,SmpModels.Model tree,int x,int y,int z,Predicate<Point> road) {
        for (var cell:tree.cells()) {
            if(cell.y()==0 || cell.state().isAir())continue;
            var at=new BlockPos(x-tree.width()/2+cell.x(),y+cell.y(),z-tree.length()/2+cell.z());
            var old=chunk.getBlockState(at);
            if (!old.isAir() && !old.is(Blocks.SHORT_GRASS) && !old.is(BlockTags.FLOWERS)) return false;
            if (cell.y()<=4 && road.test(new Point(at.getX(),at.getZ()))) return false;
            if (cell.y()==1 && cell.state().is(BlockTags.LOGS)
                    && !chunk.getBlockState(at.below()).is(Blocks.GRASS_BLOCK))return false;
        }
        return true;
    }
}
