package com.com.toin.tpirateswg.tpirateswg;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;

final class SmpLighthouseTower {
    static final String NAME = "ilha_do_farol_torre";
    private static final int SUPPORT = 4;
    private static final int TURN = 3;
    private static final Map<NaturalChunkGenerator,
            ConcurrentHashMap<NaturalIslands.Island, Optional<SmpRoutes.Site>>> PLANS =
            java.util.Collections.synchronizedMap(new WeakHashMap<>());

    static boolean available() {
        return SmpModels.coastal(NAME, TURN) != null;
    }

    static SmpRoutes.Site plan(NaturalChunkGenerator gen, NaturalIslands.Island island,
                               LevelHeightAccessor level, RandomState random) {
        return PLANS.computeIfAbsent(gen, ignored -> new ConcurrentHashMap<>()).computeIfAbsent(island,
                i -> Optional.ofNullable(find(gen, i, level, random))).orElse(null);
    }

    private static SmpRoutes.Site find(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                       LevelHeightAccessor level, RandomState random) {
        var model = SmpModels.coastal(NAME, TURN);
        if (model == null) return null;
        var port = SmpPorts.get(island.biomeIndex());
        var terrain = new SmpRouteHeights(gen, level, random);
        int cx = port.centerX(island), cz = port.centerZ(island);
        SmpRoutes.Site best = null;
        double bestCost = Double.POSITIVE_INFINITY;
        var rng = new java.util.SplittableRandom(island.salt() ^ NAME.hashCode());
        for (int n = 0; n < 660; n++) {
            int x = cx + rng.nextInt(-94, 95);
            int z = cz + rng.nextInt(-38, 82);
            double depth = island.interior(x, z);
            if (depth < 14 || depth > 145) continue;
            int low = 320, high = -64;
            for (int dx : new int[]{-5, 0, 5}) for (int dz : new int[]{-4, 0, 4}) {
                int y = terrain.at(x + dx, z + dz);
                low = Math.min(low, y);
                high = Math.max(high, y);
            }
            if (low < 65 || high - low > SUPPORT || high > 150) continue;
            if (Math.abs(terrain.at(x, z + 5) - high) > 1) continue;
            double cost = view(terrain, x, high, z) + Math.abs(depth - 35) + 4 * (high - low)
                    + Math.hypot(x - cx, z - cz) * .23;
            if (cost >= bestCost) continue;
            boolean fits = true;
            for (var cell : model.cells()) {
                if (cell.y() != 0) continue;
                int u = x - model.width() / 2 + cell.x(), v = z - model.length() / 2 + cell.z();
                int floor = terrain.at(u, v);
                if (floor < high - SUPPORT || floor > high
                        || !gen.naturalBiomes().layout().cellAt((u & ~15) + 8, (v & ~15) + 8).equals(island)) {
                    fits = false;
                    break;
                }
            }
            if (!fits) continue;
            best = new SmpRoutes.Site(NAME, x, high, z, TURN, model);
            bestCost = cost;
        }
        if (best == null) com.mojang.logging.LogUtils.getLogger().warn("SMP no coastal lighthouse fit {}",island.salt());
        if (best != null && !System.getProperty("tpirateswg.islandsQa", "").isBlank())
            com.mojang.logging.LogUtils.getLogger().warn("SMP coastal lighthouse {} {} {}",
                    best.x(), best.y(), best.z());
        return best;
    }

    private static double view(SmpRouteHeights terrain, int x, int y, int z) {
        int sea = 140;
        for (int d = 16; d <= 142; d += 4) {
            if (terrain.at(x, z + d) <= 63 && terrain.at(x, z + d + 12) <= 63) {
                sea = d + 12;
                break;
            }
        }
        double obstruction = 0;
        for (int d = 10; d < sea; d += 4) {
            double sight = y + 21 + (65. - y - 21) * d / sea;
            int land = terrain.at(x, z + d);
            obstruction = Math.max(obstruction, land + (land >= 68 ? 8 : 0) - sight);
        }
        return 9 * obstruction + .28 * sea;
    }

    static void draw(SmpRoutes.Site site, ChunkAccess chunk) {
        if (site == null) return;
        var cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX()-site.x()) > 14 || Math.abs(cp.getMiddleBlockZ()-site.z()) > 13) return;
        for (var cell : site.model().cells()) {
            if (cell.y() != 0) continue;
            var base = site.at(cell);
            if (!cp.equals(new ChunkPos(base))) continue;
            for (int depth = 1; depth <= SUPPORT; depth++) {
                var foot = base.below(depth);
                var ground = chunk.getBlockState(foot);
                if (ground.isFaceSturdy(chunk, foot, Direction.UP)) {
                    for (int step = 1; step < depth; step++)
                        chunk.setBlockState(base.below(step), Blocks.TUFF_BRICKS.defaultBlockState(), false);
                    break;
                }
                if (!ground.isAir()) break;
            }
        }
        site.draw(chunk);
        if (chunk instanceof SmpOutpostGuard.Access guard) {
            var states = new java.util.HashMap<Long, net.minecraft.world.level.block.state.BlockState>();
            for (var cell : site.model().cells()) {
                var pos = site.at(cell);
                if (cp.equals(new ChunkPos(pos))) states.put(pos.asLong(), cell.state());
            }
            if (!states.isEmpty()) guard.tpirateswg$protectOutpost(Map.copyOf(states));
        }
    }

    static BlockPos part(ServerLevel level, NaturalIslands.Island island, Block type) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)
                || gen.naturalBiomes().chart() == null || gen.naturalBiomes().chart().atlas.version() != 2 || !available()) return null;
        var site = plan(gen, island, level, level.getChunkSource().randomState());
        if (site == null) return null;
        if (type == Blocks.GLOWSTONE) return new BlockPos(site.x(), site.y() + 21, site.z());
        for (var cell : site.model().cells()) if (cell.state().is(type)) return site.at(cell);
        return null;
    }
}
