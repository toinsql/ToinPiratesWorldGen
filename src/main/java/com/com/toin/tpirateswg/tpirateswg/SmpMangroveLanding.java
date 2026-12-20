package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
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
    static final int TOWER_TOWARD_MOUTH = 24;
    private static final int LIFT = 2;
    private static final int LOWEST_RUNG = 63;

    private record Access(BlockPos platform, boolean addStep) {}

    private SmpMangroveLanding() {}

    static void draw(ChunkAccess chunk, SmpModels.Placement placement, SmpModels.Model model) {
        for (var cell : model.cells()) {
            if (cell.y() == 0 || cell.y() == 1 && !cell.state().is(Blocks.MANGROVE_LOG)) continue;
            if (cell.state().isAir()) continue;
            var pos = new BlockPos(placement.x + cell.x(), placement.y + cell.y() + LIFT,
                    placement.z + cell.z());
            if (!owns(chunk, pos)) continue;
            if (cell.y() == 1) timberToBed(chunk, pos.below());
            chunk.setBlockState(pos, cell.state(), false);
        }

        // The original deck has an opening at (7, 7). Approach from the south,
        // between the piles, and ascend on the north side of that opening.
        int deckY = placement.y + LIFT + 3;
        var topRung = new BlockPos(placement.x + 7, deckY, placement.z + 7);
        var support = topRung.north().below();
        if (owns(chunk, support)) timberToBed(chunk, support);
        if (!owns(chunk, topRung)) return;

        for (int y = LOWEST_RUNG; y <= deckY; y++) {
            var old = chunk.getBlockState(topRung.atY(y));
            if (!old.isAir() && !old.is(Blocks.WATER)) return;
        }
        for (int y = LOWEST_RUNG; y <= deckY; y++) {
            var rung = topRung.atY(y);
            var old = chunk.getBlockState(rung);
            chunk.setBlockState(rung, Blocks.LADDER.defaultBlockState()
                    .setValue(LadderBlock.FACING, Direction.SOUTH)
                    .setValue(LadderBlock.WATERLOGGED, old.is(Blocks.WATER)), false);
        }
    }

    static List<SmpClearings.Site> planBanks(NaturalIslands.Island island, SmpPorts district,
                                             SmpRouteHeights heights) {
        int cx = district.centerX(island), cz = district.centerZ(island);
        var chosen = new ArrayList<SmpClearings.Site>();
        var random = new SplittableRandom(island.salt());
        boolean left = random.nextBoolean();
        for (var name : district.outposts()) {
            SmpClearings.Site best = null;
            int bestScore = Integer.MAX_VALUE;
            for (int n = 0; n < 120; n++) {
                int side = (left ? -1 : 1) * (n < 96 ? 1 : -1);
                var chunk = new ChunkPos((cx+side*random.nextInt(14,61)) >> 4,
                        (cz+random.nextInt(9,82)) >> 4);
                int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
                if (chosen.stream().anyMatch(other -> other.chunk().equals(chunk))
                        || island.interior(x,z) < -35
                        || Math.abs(x-cx) < 12) continue;
                int turn = random.nextInt(4);
                var model = SmpModels.coastal(name,turn);
                if (model == null) break;
                int low = 319, high = -64;
                for (var cell : model.cells()) {
                    if (cell.y() > 2 || !architectural(cell)) continue;
                    int floor = heights.at(x-model.width()/2+cell.x(),z-model.length()/2+cell.z());
                    low = Math.min(low,floor);
                    high = Math.max(high,floor);
                }
                if (high > 62 || high < 54 || low < 50 || low > 61) continue;
                int score = 8*Math.abs(high-61) + 2*(high-low)
                        + Math.abs(z-cz-TOWER_TOWARD_MOUTH) + Math.abs(x-cx);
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
                for (var cell : model.cells()) {
                    if (!architectural(cell)) continue;
                    var pos = at(placement,cell);
                    if (cell.y()<=1 && cell.state().is(BlockTags.LOGS)) timberToBed(chunk,pos.below());
                    chunk.setBlockState(pos,cell.state(),false);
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
                    timberToBed(chunk,access.platform().below());
                    chunk.setBlockState(access.platform(),Blocks.SPRUCE_PLANKS.defaultBlockState(),false);
                }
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
                    && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,pos.getX()&15,pos.getZ()&15)<54) return null;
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
            if (cell.y()==1 && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,approach.getX()&15,approach.getZ()&15)<54) continue;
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
                && !state.is(Blocks.WATER) && !state.is(Blocks.SHORT_GRASS);
    }

    private static boolean replaceable(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.canBeReplaced()
                && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS);
    }

    private static void timberToBed(ChunkAccess chunk, BlockPos start) {
        for (var pos = start; pos.getY() >= 54; pos = pos.below()) {
            var old = chunk.getBlockState(pos);
            if (!old.isAir() && !old.is(Blocks.WATER)) break;
            chunk.setBlockState(pos, Blocks.MANGROVE_LOG.defaultBlockState(), false);
        }
    }

    private static boolean owns(ChunkAccess chunk, BlockPos pos) {
        return chunk.getPos().equals(new ChunkPos(pos));
    }
}
