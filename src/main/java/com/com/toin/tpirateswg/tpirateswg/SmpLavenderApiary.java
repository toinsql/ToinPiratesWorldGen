package com.com.toin.tpirateswg.tpirateswg;

import static net.minecraft.world.level.block.Blocks.BEEHIVE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

final class SmpLavenderApiary {
    private SmpLavenderApiary() {}

    static boolean hasAccess(ChunkAccess chunk, SmpModels.Placement placement,
                                           SmpModels.Model model) {
        for (var cell : model.cells()) {
            if (!cell.state().is(BEEHIVE)) continue;
            var hive = new BlockPos(placement.x + cell.x(), placement.y + cell.y(), placement.z + cell.z());
            var facing = cell.state().getValue(net.minecraft.world.level.block.BeehiveBlock.FACING);
            var exit = hive.relative(facing);
            var approach = hive.relative(facing, 2);
            if (!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(exit))
                    || !chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(approach))) return false;
            for (var open : java.util.List.of(exit, approach, approach.below())) {
                var state = apiaryResultingState(chunk, placement, model, open);
                if (!state.getFluidState().isEmpty() || (!state.isAir() && !state.canBeReplaced())) return false;
            }
            return apiaryResultingState(chunk, placement, model, approach.below(2)).isSolid();
        }
        return false;
    }

    private static BlockState apiaryResultingState(ChunkAccess chunk, SmpModels.Placement placement,
                                                   SmpModels.Model model, BlockPos pos) {
        for (var cell : model.cells()) {
            if (placement.x + cell.x() == pos.getX() && placement.y + cell.y() == pos.getY()
                    && placement.z + cell.z() == pos.getZ() && !cell.state().isAir()) return cell.state();
        }
        return chunk.getBlockState(pos);
    }
}
