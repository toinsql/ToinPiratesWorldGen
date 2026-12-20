package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

final class SmpCircusPavilion {
    static final String NAME = "ilha_do_circo_pavilhao";

    private SmpCircusPavilion() {}

    static boolean fits(SmpRoutes.Site site, SmpRouteHeights heights) {
        // Check the real anchors and curtain base, rather than the scenic base rectangle.
        for (var cell : site.model().cells()) {
            if (cell.y() > 1) continue;
            var point = site.at(cell);
            int natural = heights.at(point.getX(), point.getZ());
            if (natural < site.y() - 1 || natural > site.y()) return false;
        }
        var course = SmpTrials.course("circus");
        for (var gate : course.gates()) {
            int natural = heights.at(site.x() + gate.x(), site.z() + gate.z());
            if (natural < 63 || natural >= site.y() + gate.h()) return false;
        }
        return true;
    }

    static SmpRoutes.Site site(NaturalChunkGenerator generator, NaturalIslands.Island island,
                              net.minecraft.server.level.ServerLevel level) {
        for (var lot : generator.routes.plan(generator, island, level, level.getChunkSource().randomState()))
            if (lot.name().equals(NAME)) return lot;
        return null;
    }

    static void stage(SmpRoutes.Site pavilion, ChunkAccess chunk) {
        var course = SmpTrials.course("circus");
        for (int i = 0; i < course.gates().size(); i++) {
            var gate = course.gates().get(i);
            var at = new BlockPos(pavilion.x() + gate.x(), pavilion.y() + gate.h(), pavilion.z() + gate.z());
            if (!chunk.getPos().equals(new ChunkPos(at))) continue;
            if (!open(chunk, at) || !open(chunk, at.above()) || !open(chunk, at.above(2))) continue;
            for (int y = at.getY() - 1; y >= pavilion.y() && open(chunk, at.atY(y)); y--)
                chunk.setBlockState(at.atY(y), Blocks.SPRUCE_PLANKS.defaultBlockState(), false);
            chunk.setBlockState(at, SmpTrials.marker(i).defaultBlockState(), false);
        }
    }

    static void footings(SmpRoutes.Site pavilion, ChunkAccess chunk) {
        var cp = chunk.getPos();
        int u = cp.getMiddleBlockX(), v = cp.getMiddleBlockZ();
        if (Math.abs(u - pavilion.x()) > pavilion.model().width()/2 + 8
                || Math.abs(v - pavilion.z()) > pavilion.model().length()/2 + 8) return;
        for (var cell : pavilion.model().cells()) {
            if (cell.y() != 1) continue;
            var foot = pavilion.at(cell).below();
            if (!cp.equals(new ChunkPos(foot))
                    || !chunk.getBlockState(foot).isAir()
                    || !chunk.getBlockState(foot.below()).isSolid()) continue;
            chunk.setBlockState(foot, Blocks.PACKED_MUD.defaultBlockState(), false);
        }
    }

    private static boolean open(ChunkAccess chunk, BlockPos point) {
        var state = chunk.getBlockState(point);
        return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced());
    }

}
