package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.RandomState;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.tags.BlockTags;

/** Restores the water approach and connects it to the imported Trek tower. */
final class SmpMangroveLanding {
    static final int TOWER_TOWARD_MOUTH = 62;
    private static final int LIFT = 2;
    private static final int LOWEST_RUNG = 63;

    private record Access(BlockPos platform, boolean addStep) {}
    @FunctionalInterface interface Seabed { int height(int x,int z); }

    private final Map<NaturalIslands.Island,Optional<SmpPathfinder.Point>> mouths=new ConcurrentHashMap<>();

    SmpPathfinder.Point mouth(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
                              LevelHeightAccessor level,RandomState random) {
        return mouths.computeIfAbsent(island,key->{
            var depth=new HashMap<Long,Integer>();
            Seabed seabed=(x,z)->depth.computeIfAbsent(ChunkPos.asLong(x,z),packed->
                    gen.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
            int cx=district.centerX(key),cz=district.centerZ(key)+TOWER_TOWARD_MOUTH;
            var offsets=new int[]{0,-10,10,-22,22,-40,40,-62,62,-90,90};
            for (int dz:new int[]{0,9,20,-8,34,52,76,104}) for (int dx:offsets) {
                int x=cx+dx,z=cz+dz;
                if (seabed.height(x,z)>61 || seabed.height(x,z)<47) continue;
                if (!openChannel(seabed,x,z)) continue;
                com.mojang.logging.LogUtils.getLogger().info("SMP mangrove mouth {} x={} z={}",key.salt(),x,z);
                return Optional.of(new SmpPathfinder.Point(x,z));
            }
            com.mojang.logging.LogUtils.getLogger().warn("SMP Mangue: no open channel mouth for {}",key.salt());
            return Optional.empty();
        }).orElse(null);
    }

    private static boolean openChannel(Seabed bed,int x,int z) {
        for (int side:new int[]{-5,0,5}) {
            for (int dz=-5;dz<=34;dz+=3) {
                int floor=bed.height(x+side,z+dz);
                if (floor>61 || dz<=6 && floor<46) return false;
            }
        }
        return true;
    }

    SmpPathfinder.Point beforeVegetation(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                         SmpPorts district,LevelHeightAccessor level,RandomState random,
                                         ChunkAccess chunk) {
        var point=mouth(gen,island,district,level,random);
        var model=SmpModels.coastal(district.landmark(),0);
        if (point!=null && model!=null)
            draw(chunk,new SmpModels.Placement(model,point.x(),district.floor(),point.z()),model);
        return point;
    }

    List<SmpRoutes.Site> occupied(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                  SmpPorts district,LevelHeightAccessor level,RandomState random,
                                  SmpPathfinder.Point mouth) {
        var sites=new ArrayList<SmpRoutes.Site>();
        var tower=SmpModels.coastal(district.landmark(),0);
        if (mouth!=null && tower!=null)
            sites.add(new SmpRoutes.Site(district.landmark(),mouth.x(),district.floor(),mouth.z(),0,tower));
        for (var post:gen.clearings.plan(gen,island,level,random)) {
            var model=SmpModels.coastal(post.model(),post.turn());
            if (model!=null) sites.add(new SmpRoutes.Site(post.model(),post.chunk().getMiddleBlockX(),
                    post.y(),post.chunk().getMiddleBlockZ(),post.turn(),model));
        }
        return sites;
    }

    static void draw(ChunkAccess chunk, SmpModels.Placement placement, SmpModels.Model model) {
        var cp=chunk.getPos();
        if (cp.getMinBlockX()>placement.x+model.width() || cp.getMaxBlockX()<placement.x
                || cp.getMinBlockZ()>placement.z+model.length() || cp.getMaxBlockZ()<placement.z) return;
        var protectedCells = new HashMap<Long,BlockState>();
        for (var cell : model.cells()) {
            if (cell.y() == 0 || cell.y() == 1 && !cell.state().is(Blocks.MANGROVE_LOG)) continue;
            if (cell.state().isAir() || cell.state().is(Blocks.VINE) || cell.state().is(BlockTags.LEAVES)) continue;
            var pos = new BlockPos(placement.x + cell.x(), placement.y + cell.y() + LIFT,placement.z + cell.z());
            if (!owns(chunk, pos)) continue;
            if (cell.y() == 1) timberToBed(chunk,pos.below(),protectedCells);
            write(chunk,pos,cell.state(),protectedCells);
        }
        int deckY = placement.y + LIFT + 3;
        var topRung = new BlockPos(placement.x + 7,deckY,placement.z + 7);
        var support = topRung.north().below();
        if (owns(chunk,support)) timberToBed(chunk,support,protectedCells);
        if (owns(chunk,topRung)) {
            boolean passable=true;
            for (int y=LOWEST_RUNG;y<=deckY;y++) {
                var old=chunk.getBlockState(topRung.atY(y));
                if (!old.isAir() && !old.is(Blocks.WATER)) {passable=false;break;}
            }
            if (passable) for (int y=LOWEST_RUNG;y<=deckY;y++) {
                var rung=topRung.atY(y);
                var old=chunk.getBlockState(rung);
                write(chunk,rung,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH)
                        .setValue(LadderBlock.WATERLOGGED,old.is(Blocks.WATER)),protectedCells);
            }
        }
        // Protect the boat lane directly beneath the open hatch; all adjacent habitat remains native.
        for (int z=7;z<=9;z++) for (int y=63;y<deckY;y++) {
            var pass=new BlockPos(placement.x+7,y,placement.z+z);
            if (owns(chunk,pass) && replaceable(chunk.getBlockState(pass)))
                protectedCells.putIfAbsent(pass.asLong(),chunk.getBlockState(pass));
        }
        protect(chunk,protectedCells);
        SmpFlashDiscoveries.protectModel(chunk,model,placement.x,placement.y+LIFT,placement.z,deckY+1);
    }

    static List<SmpClearings.Site> planBanks(NaturalIslands.Island island, SmpPorts district,
                                             Seabed seabed,SmpPathfinder.Point mouth) {
        int cx=mouth==null?district.centerX(island):mouth.x();
        int cz=mouth==null?district.centerZ(island)+TOWER_TOWARD_MOUTH:mouth.z();
        var chosen = new ArrayList<SmpClearings.Site>();
        var random = new SplittableRandom(island.salt());
        int towerZ=cz;
        boolean left = random.nextBoolean();
        for (var name : district.outposts()) {
            SmpClearings.Site best = null;
            int bestScore = Integer.MAX_VALUE;
            for (int n = 0; n < 120; n++) {
                int side = (left ? -1 : 1) * (n < 96 ? 1 : -1);
                var chunk = new ChunkPos((cx+side*random.nextInt(14,61)) >> 4,
                        (cz+random.nextInt(-48,61)) >> 4);
                int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
                if (chosen.stream().anyMatch(other -> other.chunk().equals(chunk))
                        || island.interior(x,z) < -35
                        || Math.abs(x-cx) <= 16 && Math.abs(z-towerZ) <= 16) continue;
                int turn = random.nextInt(4);
                var model = SmpModels.coastal(name,turn);
                if (model == null) break;
                int low = 319, high = -64;
                for (var cell : model.cells()) {
                    if (cell.y() > 2 || !architectural(cell)) continue;
                    int floor = seabed.height(x-model.width()/2+cell.x(),z-model.length()/2+cell.z());
                    low = Math.min(low,floor);
                    high = Math.max(high,floor);
                }
                if (high > 62 || high < 51 || low < 46 || low > 61) continue;
                int score = 8*Math.abs(high-61) + 2*(high-low)
                        + Math.abs(z-cz) + Math.abs(x-cx);
                if (score < bestScore) {
                    bestScore=score;
                    best = new SmpClearings.Site(name,chunk,63,turn);
                }
            }
            if (best == null) com.mojang.logging.LogUtils.getLogger().warn("Mangue sem margem {} {}", name,island.salt());
            else chosen.add(best);
            left=!left;
        }
        return List.copyOf(chosen);
    }

    static boolean placeBank(ChunkAccess chunk, SmpClearings.Site site) {
        var cp = chunk.getPos();
        for (int rotation = 0; rotation < 4; rotation++) {
            int turn = (site.turn()+rotation)%4;
            var model = SmpModels.coastal(site.model(),turn);
            if (model == null) continue;
            for (int dz : new int[]{0,-2,2}) for (int dx : new int[]{0,-2,2}) {
                int x=cp.getMiddleBlockX()+dx,z=cp.getMiddleBlockZ()+dz;
                var placement = new SmpModels.Placement(model,x,site.y(),z);
                var access = validateBank(chunk,model,placement);
                if (access == null) continue;
                var protectedCells=new HashMap<Long,BlockState>();
                for (var cell : model.cells()) {
                    if (!architectural(cell)) continue;
                    var pos = at(placement,cell);
                    if (cell.y()<=1 && cell.state().is(BlockTags.LOGS)) timberToBed(chunk,pos.below(),protectedCells);
                    write(chunk,pos,cell.state(),protectedCells);
                    if (cell.state().hasBlockEntity() && chunk instanceof net.minecraft.world.level.chunk.ProtoChunk) {
                        var tag = new net.minecraft.nbt.CompoundTag();
                        tag.putString("id","DUMMY");
                        tag.putInt("x",pos.getX());
                        tag.putInt("y",pos.getY());
                        tag.putInt("z",pos.getZ());
                        chunk.setBlockEntityNbt(tag);
                    }
                }
                if (access.addStep()) {
                    timberToBed(chunk,access.platform().below(),protectedCells);
                    write(chunk,access.platform(),Blocks.SPRUCE_PLANKS.defaultBlockState(),protectedCells);
                }
                for (int dy=1;dy<=2;dy++) {
                    var air=access.platform().above(dy);
                    if (chunk.getBlockState(air).isAir()) protectedCells.putIfAbsent(air.asLong(),Blocks.AIR.defaultBlockState());
                }
                protect(chunk,protectedCells);
                SmpFlashDiscoveries.protectModel(chunk,model,placement.x,placement.y,placement.z,placement.y+1);
                com.mojang.logging.LogUtils.getLogger().info("Mangue {} x={} y={} z={} turn={} access={}",
                        site.model(),x,site.y(),z,turn,access.platform());
                return true;
            }
        }
        return false;
    }

    private static Access validateBank(ChunkAccess chunk, SmpModels.Model model, SmpModels.Placement placement) {
        Access access = null;
        for (var cell : model.cells()) {
            if (!architectural(cell)) continue;
            var pos = at(placement,cell);
            if (!owns(chunk,pos) || !replaceable(chunk.getBlockState(pos))) return null;
            if (cell.y() <= 1 && cell.state().is(BlockTags.LOGS)
                    && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,pos.getX()&15,pos.getZ()&15)<51) return null;
            if (access != null || cell.y()>1 || !(cell.state().getBlock() instanceof StairBlock)
                    || cell.state().getValue(StairBlock.HALF) != Half.BOTTOM) continue;
            var direction=cell.state().getValue(StairBlock.FACING).getOpposite();
            var approach=pos.relative(direction).atY(placement.y);
            var run=approach.relative(direction);
            if (!owns(chunk,approach) || !owns(chunk,run)) continue;
            if (occupies(model,placement,approach) || occupies(model,placement,approach.above())
                    || occupies(model,placement,run)) continue;
            if (!replaceable(chunk.getBlockState(approach)) || !replaceable(chunk.getBlockState(approach.above()))
                    || !replaceable(chunk.getBlockState(run))) continue;
            boolean water = chunk.getBlockState(run.below()).is(Blocks.WATER);
            if (!water && !chunk.getBlockState(approach.below()).isSolid()) continue;
            if (cell.y()==1 && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,approach.getX()&15,approach.getZ()&15)<51) continue;
            access=new Access(approach,cell.y()==1);
        }
        return access;
    }

    private static boolean occupies(SmpModels.Model model, SmpModels.Placement placement, BlockPos pos) {
        for (var cell : model.cells()) if (architectural(cell) && at(placement,cell).equals(pos)) return true;
        return false;
    }

    private static BlockPos at(SmpModels.Placement placement,SmpModels.Cell cell) {
        return new BlockPos(placement.x+cell.x(),placement.y+cell.y(),placement.z+cell.z());
    }

    private static boolean architectural(SmpModels.Cell cell) {
        var state=cell.state();
        return !state.isAir() && !state.is(BlockTags.DIRT) && !state.is(BlockTags.FLOWERS)
                && !state.is(Blocks.WATER) && !state.is(Blocks.SHORT_GRASS) && !state.is(Blocks.VINE)
                && !state.is(BlockTags.LEAVES);
    }

    private static boolean replaceable(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.canBeReplaced()
                && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS);
    }

    private static void write(ChunkAccess chunk,BlockPos pos,BlockState state,Map<Long,BlockState> cells) {
        chunk.setBlockState(pos,state,false);
        cells.put(pos.asLong(),state);
    }

    private static void protect(ChunkAccess chunk,Map<Long,BlockState> cells) {
        if (!cells.isEmpty() && chunk instanceof SmpOutpostGuard.Access access)
            access.tpirateswg$protectOutpost(Map.copyOf(cells));
    }

    private static void timberToBed(ChunkAccess chunk,BlockPos start,Map<Long,BlockState> cells) {
        for (var pos = start; pos.getY() >= 45; pos = pos.below()) {
            var old = chunk.getBlockState(pos);
            if (!old.isAir() && !old.is(Blocks.WATER)) break;
            write(chunk,pos,Blocks.MANGROVE_LOG.defaultBlockState(),cells);
        }
    }

    private static boolean owns(ChunkAccess chunk, BlockPos pos) {
        return chunk.getPos().equals(new ChunkPos(pos));
    }
}
