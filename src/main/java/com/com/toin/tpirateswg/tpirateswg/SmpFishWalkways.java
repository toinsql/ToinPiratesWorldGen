package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Walkable decks at the open-water side of the working houses. */
final class SmpFishWalkways {
    private static final int DECK_Y = 66;
    private static final BlockState DECK = Blocks.SPRUCE_PLANKS.defaultBlockState();

    private record Walk(Map<BlockPos, BlockState> cells, Set<BlockPos> posts, Set<BlockPos> headroom) {}

    private static Walk build(List<SmpRoutes.Site> sites) {
        if (sites.size() < 2) return null;
        int zEnd = sites.stream().mapToInt(s -> s.z() + s.model().length() / 2).max().orElseThrow() + 5;
        var stairs = new java.util.ArrayList<BlockPos>();
        var reserved = new HashSet<BlockPos>();
        for (var site : sites) {
            var low = SmpFishChannel.boarding(site);
            int dx = site.turn() == 1 ? -1 : 1;
            if (site.name().startsWith("ilha_dos_peixes_cabana_")) dx = -dx;
            var entrance = low.offset(dx, 0, 0);
            stairs.add(entrance.atY(Math.clamp(low.getY(), 63, DECK_Y)));
            for (var cell : site.model().cells()) if (!cell.state().isAir()) reserved.add(site.at(cell));
        }
        int lo = stairs.stream().mapToInt(BlockPos::getX).min().orElseThrow();
        int hi = stairs.stream().mapToInt(BlockPos::getX).max().orElseThrow();
        var cells = new HashMap<BlockPos, BlockState>();
        var posts = new HashSet<BlockPos>();
        var headroom = new HashSet<BlockPos>();
        for (int x = lo; x <= hi; x++) {
            for (int z = zEnd; z <= zEnd + 1; z++) {
                var plank = new BlockPos(x, DECK_Y, z);
                cells.put(plank, DECK);
                headroom.add(plank.above());
                headroom.add(plank.above(2));
            }
            int u = x;
            if ((x - lo) % 10 == 0 && stairs.stream().noneMatch(a -> Math.abs(a.getX() - u) <= 3)) {
                var plank = new BlockPos(x, DECK_Y, zEnd + 2);
                cells.put(plank, DECK);
                cells.put(plank.above(), Blocks.SPRUCE_FENCE.defaultBlockState());
                cells.put(plank.above(2), Blocks.LANTERN.defaultBlockState());
                posts.add(plank);
            }
        }
        for (var entry : stairs) {
            for (int z = entry.getZ(); z < zEnd; z++) {
                int y = Math.min(DECK_Y, entry.getY() + Math.max(0, z - entry.getZ() - 1));
                var plank = new BlockPos(entry.getX(), y, z);
                boolean climbs = z > entry.getZ() && y < DECK_Y;
                cells.put(plank, climbs ? Blocks.SPRUCE_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, Direction.SOUTH) : DECK);
                headroom.add(plank.above());
                headroom.add(plank.above(2));
            }
        }
        // A span is optional when the source docks turn inward. Do not bury an
        // existing staircase, rail, work surface or other solid template cell.
        if (cells.keySet().stream().anyMatch(reserved::contains) || headroom.stream().anyMatch(reserved::contains))
            return null;
        headroom.removeAll(cells.keySet());
        return new Walk(cells, posts, headroom);
    }

    static boolean near(List<SmpRoutes.Site> sites, ChunkPos chunk) {
        return sites.stream().anyMatch(site -> Math.abs(site.x() - chunk.getMiddleBlockX()) <= 104
                && Math.abs(site.z() - chunk.getMiddleBlockZ()) <= 104);
    }

    static void reserve(List<SmpRoutes.Site> sites, ChunkAccess chunk) {
        if (!(chunk instanceof SmpOutpostGuard.Access guard) || !near(sites, chunk.getPos())) return;
        var walk = build(sites);
        if (walk == null) return;
        var protection = new HashMap<Long, BlockState>();
        var cp = chunk.getPos();
        for (var part : walk.cells().entrySet()) {
            if (cp.equals(new ChunkPos(part.getKey()))) protection.put(part.getKey().asLong(), part.getValue());
        }
        for (var pos : walk.headroom()) {
            if (cp.equals(new ChunkPos(pos)) && chunk.getBlockState(pos).isAir())
                protection.putIfAbsent(pos.asLong(), Blocks.AIR.defaultBlockState());
        }
        if (!protection.isEmpty()) guard.tpirateswg$protectOutpost(Map.copyOf(protection));
    }

    static boolean draw(List<SmpRoutes.Site> sites, ChunkAccess chunk) {
        if (!near(sites, chunk.getPos())) return false;
        var walk = build(sites);
        if (walk == null) return false;
        var cp = chunk.getPos();
        for (var part : walk.cells().entrySet()) {
            var pos = part.getKey();
            if (!cp.equals(new ChunkPos(pos))) continue;
            var old = chunk.getBlockState(pos);
            if (old.isAir() || old.canBeReplaced()) chunk.setBlockState(pos, part.getValue(), false);
        }
        for (var post : walk.posts()) {
            if (!cp.equals(new ChunkPos(post))) continue;
            for (var pos = post.below(); pos.getY() >= 36; pos = pos.below()) {
                var existing = chunk.getBlockState(pos);
                if (!existing.isAir() && !existing.getFluidState().is(FluidTags.WATER)) break;
                chunk.setBlockState(pos, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), false);
            }
        }
        return true;
    }
}
