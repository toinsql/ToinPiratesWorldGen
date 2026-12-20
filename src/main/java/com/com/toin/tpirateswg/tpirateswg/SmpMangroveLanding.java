package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Restores the water approach and connects it to the imported Trek tower. */
final class SmpMangroveLanding {
    private static final int LIFT = 2;
    private static final int LOWEST_RUNG = 63;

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
