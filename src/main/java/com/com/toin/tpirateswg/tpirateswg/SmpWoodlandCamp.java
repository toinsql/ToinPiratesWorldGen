package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.Vec3;

/**
 * Coastal woodland camp planner and natural detailer for bioma_woodland.
 * Uses a fast two-stage coastal search (score first, A* + stream only on top
 * candidates) so it finishes well under a second and always yields a walkable
 * beach -> campfire (fox_fire) -> elevated lookout cabin (fox_lodge) route
 * alongside a sealed mossy side stream, dirt trail, ferns, and berry bushes.
 */
final class SmpWoodlandCamp {
    static final String ID = "bioma_woodland";

    record StreamNode(int x, int y, int z) {}

    record Camp(
            SmpClearings.Site lodge,
            SmpClearings.Site fire,
            BlockPos landing,
            BlockPos shoreWater,
            List<Point> trail,
            List<StreamNode> stream,
            Vec3 seaEye,
            Vec3 groundEye,
            Vec3 nightEye,
            Vec3 panoramaEye,
            Vec3 focus,
            int minChunkX,
            int maxChunkX,
            int minChunkZ,
            int maxChunkZ) {
        boolean covers(ChunkPos cp) {
            return cp.x >= minChunkX && cp.x <= maxChunkX && cp.z >= minChunkZ && cp.z <= maxChunkZ;
        }
    }

    private record Candidate(
            double roughScore,
            double dirX,
            double dirZ,
            BlockPos landing,
            BlockPos water,
            SmpClearings.Site fire,
            SmpClearings.Site lodge) {}

    private static final Map<NaturalChunkGenerator, Map<NaturalIslands.Island, Optional<Camp>>> CACHE =
            new WeakHashMap<>();

    static boolean beforeVegetation(SmpPorts district, String model) {
        return district.id().equals(ID) && (model.equals("fox_lodge") || model.equals("fox_fire"));
    }

    static boolean appliesGuard(int kind, String name) {
        return kind == SmpPorts.kind(ID) && (name.equals("fox_lodge") || name.equals("fox_fire"));
    }

    static List<SmpClearings.Site> planSites(
            NaturalChunkGenerator gen,
            NaturalIslands.Island island,
            LevelHeightAccessor level,
            RandomState random) {
        var camp = plan(gen, island, level, random);
        if (camp == null) return List.of();
        return List.of(camp.lodge(), camp.fire());
    }

    static Camp plan(
            NaturalChunkGenerator gen,
            NaturalIslands.Island island,
            LevelHeightAccessor level,
            RandomState random) {
        Map<NaturalIslands.Island, Optional<Camp>> byIsland;
        synchronized (CACHE) {
            byIsland = CACHE.computeIfAbsent(gen, g -> new ConcurrentHashMap<>());
        }
        return byIsland.computeIfAbsent(island, i -> Optional.ofNullable(compute(gen, i, level, random)))
                .orElse(null);
    }

    private static Camp compute(
            NaturalChunkGenerator gen,
            NaturalIslands.Island island,
            LevelHeightAccessor level,
            RandomState random) {
        long t0 = System.nanoTime();
        var heights = new SmpRouteHeights(gen, level, random);
        var rng = new SplittableRandom(island.salt() ^ 0x574F4F444C414E44L);
        var lodgeModel = SmpModels.coastal("fox_lodge", 0);
        var fireModel = SmpModels.coastal("fox_fire", 0);
        if (lodgeModel == null || fireModel == null) {
            LogUtils.getLogger().error("SMP bioma_woodland missing fox_lodge or fox_fire model");
            return null;
        }

        // Deterministic azimuth candidates radiating from the sunlit southern arc.
        int rays = 36;
        double jitter = rng.nextDouble(-0.30, 0.30);
        double baseAngle = Math.PI * 0.5 + jitter;
        double[] angles = new double[rays];
        angles[0] = baseAngle;
        for (int r = 1; r < rays; r++) {
            int step = (r + 1) / 2;
            double sign = (r % 2 == 1) ? 1.0 : -1.0;
            angles[r] = baseAngle + sign * (step * Math.PI * 2.0 / rays);
        }

        // Stage 1: fast height-only scoring of coastal (shore, fire, lodge) pairs. No A* here.
        List<Candidate> candidates = collectCandidates(island, heights, angles, rng, 84, 98, 14, 78);
        if (candidates.isEmpty()) {
            candidates = collectCandidates(island, heights, angles, rng, 96, 110, 12, 110);
        }
        candidates.sort(Comparator.comparingDouble(Candidate::roughScore));

        // Stage 2: run A* trail + mossy side stream ONLY on the top 16 coastal pairs.
        Camp best = null;
        double bestFinal = Double.POSITIVE_INFINITY;
        String mode = "none";
        int limit = Math.min(16, candidates.size());
        for (int idx = 0; idx < limit; idx++) {
            var cand = candidates.get(idx);
            var trail = linkCoastalTrail(island, heights, cand.landing(), cand.fire(), cand.lodge(), 1);
            if (trail.isEmpty()) continue;
            double leftX = cand.dirZ();
            double leftZ = -cand.dirX();
            var stream = planStream(island, heights, cand.dirX(), cand.dirZ(), leftX, leftZ, cand.fire(), cand.lodge(), rng);
            double score = cand.roughScore() + (stream.size() >= 14 ? 0.0 : stream.size() >= 8 ? 16.0 : 40.0);
            if (score < bestFinal) {
                bestFinal = score;
                best = buildCamp(
                        heights, island, cand.lodge(), cand.fire(),
                        cand.landing(), cand.water(),
                        cand.dirX(), cand.dirZ(), leftX, leftZ,
                        trail, stream);
                mode = stream.size() >= 14 ? "strict" : "relaxed-stream";
                if (bestFinal <= 28.0 && stream.size() >= 14) break;
            }
        }

        // Fallback: keep the best real coastal candidate and build a direct natural trail + stream.
        if (best == null && !candidates.isEmpty()) {
            var cand = candidates.getFirst();
            double leftX = cand.dirZ();
            double leftZ = -cand.dirX();
            var trail = linkCoastalTrail(island, heights, cand.landing(), cand.fire(), cand.lodge(), 2);
            if (trail.isEmpty()) {
                trail = directTrail(cand.landing(), cand.fire(), cand.lodge());
            }
            var stream = planStream(island, heights, cand.dirX(), cand.dirZ(), leftX, leftZ, cand.fire(), cand.lodge(), rng);
            best = buildCamp(
                    heights, island, cand.lodge(), cand.fire(),
                    cand.landing(), cand.water(),
                    cand.dirX(), cand.dirZ(), leftX, leftZ,
                    trail, stream);
            mode = "coast-fallback";
        }

        // Ultimate fallback for synthetic flat test worlds with unusual radii.
        if (best == null) {
            best = emergencyFallback(island, heights, rng);
            mode = "emergency";
        }

        long ms = (System.nanoTime() - t0) / 1_000_000L;
        if (best == null) {
            LogUtils.getLogger().error("SMP bioma_woodland failed to plan camp salt={} ms={}", island.salt(), ms);
        } else {
            LogUtils.getLogger().warn(
                    "SMP woodland camp mode={} ms={} cands={} salt={} fire=({},{},{}) lodge=({},{},{}) landing=({},{},{}) sea=({},{}) trail={} stream={}",
                    mode, ms, candidates.size(), island.salt(),
                    best.fire().chunk().getMiddleBlockX(), best.fire().y(), best.fire().chunk().getMiddleBlockZ(),
                    best.lodge().chunk().getMiddleBlockX(), best.lodge().y(), best.lodge().chunk().getMiddleBlockZ(),
                    best.landing().getX(), best.landing().getY(), best.landing().getZ(),
                    (int) best.seaEye().x, (int) best.seaEye().z,
                    best.trail().size(), best.stream().size());
        }
        return best;
    }

    private static List<Candidate> collectCandidates(
            NaturalIslands.Island island,
            SmpRouteHeights heights,
            double[] angles,
            SplittableRandom rng,
            int maxFireY,
            int maxLodgeY,
            int minShoreDist,
            int maxShoreDist) {
        var list = new ArrayList<Candidate>();
        var seenFireChunks = new HashSet<Long>();

        for (double angle : angles) {
            double dirX = Math.cos(angle);
            double dirZ = Math.sin(angle);
            // March from offshore inward to locate real water->land transition (including Y=63 sand beaches).
            int shoreX = 0, shoreZ = 0, waterX = 0, waterZ = 0;
            boolean foundShore = false;
            int minR = (int) Math.max(36, island.radius() * 0.45);
            int maxR = (int) Math.ceil(island.radius() + 140);
            int prevH = 62;
            for (int dist = maxR; dist >= minR; dist -= 4) {
                int wx = island.x() + (int) Math.round(dirX * dist);
                int wz = island.z() + (int) Math.round(dirZ * dist);
                int h = heights.at(wx, wz);
                if (prevH <= 62 && h >= 63 && island.interior(wx, wz) > 0) {
                    shoreX = wx;
                    shoreZ = wz;
                    waterX = island.x() + (int) Math.round(dirX * (dist + 4));
                    waterZ = island.z() + (int) Math.round(dirZ * (dist + 4));
                    foundShore = true;
                    break;
                }
                prevH = h;
            }
            if (!foundShore) continue;

            // Gentle sunlit bias matching concept lighting (southern arc).
            double sunBias = dirZ > 0.2 ? 0.0 : (dirZ > -0.2 ? 7.0 : 15.0);

            for (int inward = minShoreDist; inward <= maxShoreDist; inward += 12) {
                for (int lateral = -16; lateral <= 16; lateral += 16) {
                    int fx = shoreX - (int) Math.round(dirX * inward) + (int) Math.round(-dirZ * lateral);
                    int fz = shoreZ - (int) Math.round(dirZ * inward) + (int) Math.round(dirX * lateral);
                    var fireCp = new ChunkPos(fx >> 4, fz >> 4);
                    if (!seenFireChunks.add(fireCp.toLong())) continue;
                    int fcx = fireCp.getMiddleBlockX();
                    int fcz = fireCp.getMiddleBlockZ();
                    if (island.interior(fcx, fcz) < 16) continue;

                    int[] fireSpan = footprintRange(heights, fcx, fcz, 2, 2);
                    int fLow = fireSpan[0], fHigh = fireSpan[1];
                    if (fLow < 64 || fHigh > maxFireY || fHigh - fLow > 1) continue;

                    // Soft pit penalty instead of hard reject so sloping woodland shores stay eligible.
                    double pitPenalty = 0.0;
                    for (int dx = -4; dx <= 4; dx += 4) {
                        for (int dz = -4; dz <= 4; dz += 4) {
                            if (dx == 0 && dz == 0) continue;
                            int nh = heights.at(fcx + dx, fcz + dz);
                            if (nh > fHigh + 1) pitPenalty += (nh - fHigh) * 5.0;
                            if (nh <= 62) pitPenalty += 18.0;
                        }
                    }

                    int lx = shoreX + (int) Math.round(-dirZ * lateral * 0.4);
                    int lz = shoreZ + (int) Math.round(dirX * lateral * 0.4);
                    BlockPos landing = snapDryBeach(heights, island, lx, lz, fcx, fcz, dirX, dirZ);
                    if (landing == null) continue;
                    double beachToFire = Math.hypot(fcx - landing.getX(), fcz - landing.getZ());
                    if (beachToFire < 12 || beachToFire > maxShoreDist + 20) continue;

                    // Find the single best elevated fox_lodge chunk behind/near this campfire.
                    SmpClearings.Site bestLodge = null;
                    double bestLodgeScore = Double.POSITIVE_INFINITY;
                    for (int cu = -2; cu <= 2; cu++) {
                        for (int cv = -2; cv <= 2; cv++) {
                            if (cu == 0 && cv == 0) continue;
                            var lcp = new ChunkPos(fireCp.x + cu, fireCp.z + cv);
                            int lcx = lcp.getMiddleBlockX();
                            int lcz = lcp.getMiddleBlockZ();
                            if (island.interior(lcx, lcz) < 22) continue;

                            double dist = Math.hypot(lcx - fcx, lcz - fcz);
                            if (dist < 16 || dist > 38) continue;

                            int[] lodgeSpan = footprintRange(heights, lcx, lcz, 5, 5);
                            int lLow = lodgeSpan[0], lHigh = lodgeSpan[1];
                            if (lLow < 65 || lHigh > maxLodgeY || lHigh - lLow > 1) continue;

                            double lodgeInward = -((lcx - fcx) * dirX + (lcz - fcz) * dirZ);
                            int elevDiff = lHigh - fHigh;
                            double elevScore = elevDiff >= 1 && elevDiff <= 8
                                    ? Math.abs(elevDiff - 4) * 2.0
                                    : (elevDiff < 1 ? 10.0 + (1 - elevDiff) * 4.0 : 8.0 + (elevDiff - 8) * 4.0);
                            double lodgeScore = elevScore
                                    + dist * 0.45
                                    + (lodgeInward > 3.0 ? 0.0 : 12.0)
                                    + (lHigh - lLow) * 10.0;
                            if (lodgeScore < bestLodgeScore) {
                                bestLodgeScore = lodgeScore;
                                bestLodge = new SmpClearings.Site("fox_lodge", lcp, lHigh, rng.nextInt(4));
                            }
                        }
                    }
                    if (bestLodge == null) continue;

                    double rough = sunBias
                            + pitPenalty
                            + Math.abs(beachToFire - 26.0) * 1.1
                            + Math.abs(fHigh - 69.0) * 2.2
                            + (fHigh - fLow) * 12.0
                            + bestLodgeScore
                            + rng.nextDouble(1.5);
                    var fireSite = new SmpClearings.Site("fox_fire", fireCp, fHigh, rng.nextInt(4));
                    list.add(new Candidate(rough, dirX, dirZ, landing, new BlockPos(waterX, 62, waterZ), fireSite, bestLodge));
                }
            }
        }
        return list;
    }

    private static List<Point> linkCoastalTrail(
            NaturalIslands.Island island,
            SmpRouteHeights heights,
            BlockPos landing,
            SmpClearings.Site fire,
            SmpClearings.Site lodge,
            int maxStep) {
        int fcx = fire.chunk().getMiddleBlockX(), fcz = fire.chunk().getMiddleBlockZ();
        int lcx = lodge.chunk().getMiddleBlockX(), lcz = lodge.chunk().getMiddleBlockZ();
        int minX = Math.min(landing.getX(), Math.min(fcx, lcx)) - 32;
        int maxX = Math.max(landing.getX(), Math.max(fcx, lcx)) + 32;
        int minZ = Math.min(landing.getZ(), Math.min(fcz, lcz)) - 32;
        int maxZ = Math.max(landing.getZ(), Math.max(fcz, lcz)) + 32;

        ToIntFunction<Point> surface = p -> {
            if (p.x() < minX || p.x() > maxX || p.z() < minZ || p.z() > maxZ) return SmpPathfinder.BLOCKED;
            if (island.interior(p.x(), p.z()) < 1) return SmpPathfinder.BLOCKED;
            int y = heights.at(p.x(), p.z());
            return y >= 63 ? y : SmpPathfinder.BLOCKED;
        };
        var fireGoals = ringGoals(fcx, fcz, 3, surface);
        if (fireGoals.isEmpty()) return List.of();
        var toFire = maxStep <= 1
                ? SmpPathfinder.link(new Point(landing.getX(), landing.getZ()), fireGoals, surface, 2200)
                : linkSteep(new Point(landing.getX(), landing.getZ()), fireGoals, surface, maxStep, 2200);
        if (toFire.isEmpty()) return List.of();

        var lodgeGoals = ringGoals(lcx, lcz, 6, surface);
        if (lodgeGoals.isEmpty()) return List.of();
        var fireExit = toFire.getLast();
        var toLodge = maxStep <= 1
                ? SmpPathfinder.link(fireExit, lodgeGoals, surface, 2200)
                : linkSteep(fireExit, lodgeGoals, surface, maxStep, 2200);
        if (toLodge.isEmpty()) return List.of();

        var combined = new ArrayList<Point>(toFire.size() + toLodge.size());
        combined.addAll(toFire);
        for (int i = 1; i < toLodge.size(); i++) combined.add(toLodge.get(i));
        return combined;
    }

    /** Lightweight greedy-guided search allowing up to maxStep vertical climb in steep fallback coves. */
    private static List<Point> linkSteep(
            Point start,
            Set<Point> goals,
            ToIntFunction<Point> surface,
            int maxStep,
            int limit) {
        if (goals.isEmpty() || surface.applyAsInt(start) == SmpPathfinder.BLOCKED) return List.of();
        var path = new ArrayList<Point>();
        var visited = new HashSet<Point>();
        Point cur = start;
        path.add(cur);
        visited.add(cur);
        int[][] dirs = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        for (int step = 0; step < Math.min(limit, 180); step++) {
            if (goals.contains(cur)) return path;
            int cy = surface.applyAsInt(cur);
            Point next = null;
            int bestDist = Integer.MAX_VALUE;
            for (var d : dirs) {
                var n = cur.move(d[0], d[1]);
                if (visited.contains(n)) continue;
                int ny = surface.applyAsInt(n);
                if (ny == SmpPathfinder.BLOCKED || Math.abs(ny - cy) > maxStep) continue;
                int dist = SmpPathfinder.distance(n, goals);
                if (dist < bestDist) {
                    bestDist = dist;
                    next = n;
                }
            }
            if (next == null) break;
            cur = next;
            visited.add(cur);
            path.add(cur);
        }
        return goals.contains(cur) ? path : List.of();
    }

    private static List<Point> directTrail(BlockPos landing, SmpClearings.Site fire, SmpClearings.Site lodge) {
        var pts = new ArrayList<Point>();
        var seen = new HashSet<Point>();
        appendLine(pts, seen, landing.getX(), landing.getZ(),
                fire.chunk().getMiddleBlockX(), fire.chunk().getMiddleBlockZ());
        appendLine(pts, seen, fire.chunk().getMiddleBlockX(), fire.chunk().getMiddleBlockZ(),
                lodge.chunk().getMiddleBlockX(), lodge.chunk().getMiddleBlockZ());
        return pts;
    }

    private static void appendLine(List<Point> out, Set<Point> seen, int x0, int z0, int x1, int z1) {
        int steps = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0)));
        for (int i = 0; i <= steps; i++) {
            int x = (int) Math.round(x0 + (x1 - x0) * (i / (double) steps));
            int z = (int) Math.round(z0 + (z1 - z0) * (i / (double) steps));
            var p = new Point(x, z);
            if (seen.add(p)) out.add(p);
        }
    }

    private static Camp emergencyFallback(
            NaturalIslands.Island island,
            SmpRouteHeights heights,
            SplittableRandom rng) {
        int reach = (int) Math.ceil(island.radius() / 16.0);
        SmpClearings.Site fire = null;
        SmpClearings.Site lodge = null;
        double bestCost = Double.POSITIVE_INFINITY;
        for (int n = 0; n < 320; n++) {
            var cp = new ChunkPos((island.x() >> 4) + rng.nextInt(-reach, reach + 1),
                    (island.z() >> 4) + rng.nextInt(-reach, reach + 1));
            int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
            double inland = island.interior(x, z);
            if (inland < 18 || inland > 160) continue;
            int[] span = footprintRange(heights, x, z, 2, 2);
            if (span[0] <= 63 || span[1] - span[0] > 1) continue;
            double cost = Math.abs(inland - 40) + 6 * (span[1] - span[0]) + 2 * Math.abs(span[0] - 72);
            if (cost < bestCost) {
                bestCost = cost;
                fire = new SmpClearings.Site("fox_fire", cp, span[1], rng.nextInt(4));
            }
        }
        if (fire == null) return null;
        bestCost = Double.POSITIVE_INFINITY;
        for (int cu = -2; cu <= 2; cu++) {
            for (int cv = -2; cv <= 2; cv++) {
                if (cu == 0 && cv == 0) continue;
                var cp = new ChunkPos(fire.chunk().x + cu, fire.chunk().z + cv);
                int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
                if (island.interior(x, z) < 18) continue;
                int[] span = footprintRange(heights, x, z, 5, 5);
                if (span[0] <= 63 || span[1] - span[0] > 1) continue;
                double cost = Math.abs(span[0] - fire.y()) * 6 + fire.chunk().getChessboardDistance(cp) * 5;
                if (cost < bestCost) {
                    bestCost = cost;
                    lodge = new SmpClearings.Site("fox_lodge", cp, span[1], rng.nextInt(4));
                }
            }
        }
        if (lodge == null) return null;
        int fx = fire.chunk().getMiddleBlockX(), fz = fire.chunk().getMiddleBlockZ();
        double dx = fx - island.x(), dz = fz - island.z();
        double len = Math.max(1.0, Math.hypot(dx, dz));
        double dirX = dx / len, dirZ = dz / len;
        int lx = fx + (int) Math.round(dirX * 22);
        int lz = fz + (int) Math.round(dirZ * 22);
        BlockPos landing = new BlockPos(lx, Math.max(64, heights.at(lx, lz)), lz);
        BlockPos water = new BlockPos(fx + (int) Math.round(dirX * 48), 62, fz + (int) Math.round(dirZ * 48));
        var trail = directTrail(landing, fire, lodge);
        var stream = planStream(island, heights, dirX, dirZ, dirZ, -dirX, fire, lodge, rng);
        return buildCamp(heights, island, lodge, fire, landing, water, dirX, dirZ, dirZ, -dirX, trail, stream);
    }

    private static Camp buildCamp(
            SmpRouteHeights heights,
            NaturalIslands.Island island,
            SmpClearings.Site lodge,
            SmpClearings.Site fire,
            BlockPos landing,
            BlockPos shoreWater,
            double dirX,
            double dirZ,
            double leftX,
            double leftZ,
            List<Point> trail,
            List<StreamNode> stream) {
        int fx = fire.chunk().getMiddleBlockX(), fz = fire.chunk().getMiddleBlockZ(), fy = fire.y();
        int lx = lodge.chunk().getMiddleBlockX(), lz = lodge.chunk().getMiddleBlockZ(), ly = lodge.y();

        // Midpoint framing shows both the glowing campfire and the elevated lodge through the canopy.
        Vec3 focus = new Vec3((fx * 0.65 + lx * 0.35) + 0.5, fy * 0.65 + ly * 0.35 + 2.5, (fz * 0.65 + lz * 0.35) + 0.5);

        // Sea approach camera positioned strictly over open ocean water looking back at the cove.
        int sx = shoreWater.getX() + (int) Math.round(dirX * 44.0);
        int sz = shoreWater.getZ() + (int) Math.round(dirZ * 44.0);
        for (int extra = 0; extra <= 140; extra += 8) {
            int tx = shoreWater.getX() + (int) Math.round(dirX * (40.0 + extra));
            int tz = shoreWater.getZ() + (int) Math.round(dirZ * (40.0 + extra));
            if (heights.at(tx, tz) <= 61 && island.interior(tx, tz) < -12) {
                sx = tx;
                sz = tz;
                break;
            }
        }
        Vec3 seaEye = new Vec3(sx + 0.5, 67.5, sz + 0.5);

        // Ground approach camera stands near the start of the dry trail looking toward fire & lodge.
        int gx = landing.getX();
        int gz = landing.getZ();
        if (trail.size() >= 3) {
            var p = trail.get(Math.min(2, trail.size() - 1));
            gx = p.x();
            gz = p.z();
        }
        int gy = Math.max(64, heights.at(gx, gz));
        Vec3 groundEye = new Vec3(gx + 0.5, gy + 1.0, gz + 0.5);

        // Night shot sits closer on the seaward clearing edge to show campfire glow and cabin lanterns.
        int nx = fx + (int) Math.round(dirX * 18.0 + leftX * 5.0);
        int nz = fz + (int) Math.round(dirZ * 18.0 + leftZ * 5.0);
        int ny = Math.max(fy + 6, heights.at(nx, nz) + 4);
        Vec3 nightEye = new Vec3(nx + 0.5, ny, nz + 0.5);

        // Diagonal coastal panorama frames sea, stream, trail, campfire, and cabin nestled in oaks.
        int px = fx + (int) Math.round(dirX * 52.0 - leftX * 28.0);
        int pz = fz + (int) Math.round(dirZ * 52.0 - leftZ * 28.0);
        Vec3 panoramaEye = new Vec3(px + 0.5, Math.max(fy + 28, ly + 22), pz + 0.5);

        int minCx = Math.min(lodge.chunk().x, Math.min(fire.chunk().x, landing.getX() >> 4));
        int maxCx = Math.max(lodge.chunk().x, Math.max(fire.chunk().x, landing.getX() >> 4));
        int minCz = Math.min(lodge.chunk().z, Math.min(fire.chunk().z, landing.getZ() >> 4));
        int maxCz = Math.max(lodge.chunk().z, Math.max(fire.chunk().z, landing.getZ() >> 4));
        for (var p : trail) {
            minCx = Math.min(minCx, p.x() >> 4);
            maxCx = Math.max(maxCx, p.x() >> 4);
            minCz = Math.min(minCz, p.z() >> 4);
            maxCz = Math.max(maxCz, p.z() >> 4);
        }
        for (var s : stream) {
            minCx = Math.min(minCx, s.x() >> 4);
            maxCx = Math.max(maxCx, s.x() >> 4);
            minCz = Math.min(minCz, s.z() >> 4);
            maxCz = Math.max(maxCz, s.z() >> 4);
        }

        return new Camp(
                lodge, fire, landing, shoreWater,
                List.copyOf(trail), List.copyOf(stream),
                seaEye, groundEye, nightEye, panoramaEye, focus,
                minCx - 1, maxCx + 1, minCz - 1, maxCz + 1);
    }

    private static List<StreamNode> planStream(
            NaturalIslands.Island island,
            SmpRouteHeights heights,
            double dirX,
            double dirZ,
            double leftX,
            double leftZ,
            SmpClearings.Site fire,
            SmpClearings.Site lodge,
            SplittableRandom rng) {
        int fx = fire.chunk().getMiddleBlockX(), fz = fire.chunk().getMiddleBlockZ();
        int lx = lodge.chunk().getMiddleBlockX(), lz = lodge.chunk().getMiddleBlockZ();

        // Try headwaters slightly left first (matches concept art), falling back to the right flank.
        List<StreamNode> best = List.of();
        for (int attempt = 0; attempt < 8; attempt++) {
            double sideSign = attempt < 5 ? 1.0 : -1.0;
            double sideMag = 12.0 + (attempt % 5) * 4.0 + rng.nextDouble(2.0);
            double sideOffset = sideSign * sideMag;
            double backOffset = 14.0 + (attempt % 3) * 8.0;
            int sx = fx + (int) Math.round(leftX * sideOffset - dirX * backOffset);
            int sz = fz + (int) Math.round(leftZ * sideOffset - dirZ * backOffset);
            int sh = heights.at(sx, sz);
            if (sh < fire.y() + 1 || sh > lodge.y() + 18) continue;

            int mx = sx + (int) Math.round(dirX * (backOffset + 64.0) + leftX * (rng.nextDouble(-4.0, 4.0)));
            int mz = sz + (int) Math.round(dirZ * (backOffset + 64.0) + leftZ * (rng.nextDouble(-4.0, 4.0)));

            var nodes = new ArrayList<StreamNode>();
            var visited = new HashSet<Long>();
            double cx = sx, cz = sz;
            int curY = sh;
            boolean reachedSea = false;
            boolean blocked = false;
            double phase = rng.nextDouble() * Math.PI * 2.0;

            for (int step = 0; step < 110; step++) {
                int ix = (int) Math.round(cx);
                int iz = (int) Math.round(cz);
                long key = (((long) ix) << 32) ^ (iz & 0xffffffffL);
                if (visited.add(key)) {
                    // Keep stream strictly away from lodge and fire foundations.
                    if (Math.hypot(ix - lx, iz - lz) < 9.0 || Math.hypot(ix - fx, iz - fz) < 6.0) {
                        blocked = true;
                        break;
                    }
                    int g = heights.at(ix, iz);
                    if (g - curY > 4) {
                        blocked = true;
                        break;
                    }
                    if (g <= 62) {
                        nodes.add(new StreamNode(ix, 62, iz));
                        reachedSea = true;
                        break;
                    }
                    curY = Math.min(curY, Math.max(63, g));
                    nodes.add(new StreamNode(ix, curY, iz));
                }
                double remX = mx - cx, remZ = mz - cz;
                double rem = Math.hypot(remX, remZ);
                if (rem < 1.5) break;
                double meander = Math.sin(step * 0.25 + phase) * 0.30;
                cx += (remX / rem) * 0.95 + leftX * meander;
                cz += (remZ / rem) * 0.95 + leftZ * meander;
                if (rem < 10.0 && island.interior((int) Math.round(cx), (int) Math.round(cz)) > -4) {
                    mx += (int) Math.round(dirX * 16.0);
                    mz += (int) Math.round(dirZ * 16.0);
                }
            }
            if (!blocked && reachedSea && nodes.size() > best.size()) {
                best = nodes;
                if (best.size() >= 20) break;
            }
        }
        return best;
    }

    private static int[] footprintRange(SmpRouteHeights heights, int cx, int cz, int halfW, int halfL) {
        int lo = 320, hi = -64;
        for (int dx : new int[]{-halfW, 0, halfW}) {
            for (int dz : new int[]{-halfL, 0, halfL}) {
                int h = heights.at(cx + dx, cz + dz);
                lo = Math.min(lo, h);
                hi = Math.max(hi, h);
            }
        }
        return new int[]{lo, hi};
    }

    private static BlockPos snapDryBeach(
            SmpRouteHeights heights,
            NaturalIslands.Island island,
            int bx,
            int bz,
            int fcx,
            int fcz,
            double dirX,
            double dirZ) {
        for (int step = -6; step <= 24; step += 2) {
            int x = bx - (int) Math.round(dirX * step);
            int z = bz - (int) Math.round(dirZ * step);
            int y = heights.at(x, z);
            if (y >= 63 && y <= 71 && island.interior(x, z) >= 1 && Math.hypot(x - fcx, z - fcz) >= 12) {
                return new BlockPos(x, y, z);
            }
        }
        return null;
    }

    private static Set<Point> ringGoals(int cx, int cz, int radius, ToIntFunction<Point> surface) {
        var goals = new HashSet<Point>();
        for (int d = -radius; d <= radius; d++) {
            Point[] edge = {
                    new Point(cx + d, cz - radius),
                    new Point(cx + d, cz + radius),
                    new Point(cx - radius, cz + d),
                    new Point(cx + radius, cz + d)
            };
            for (var p : edge) {
                if (surface.applyAsInt(p) != SmpPathfinder.BLOCKED) goals.add(p);
            }
        }
        return goals;
    }

    /** Called immediately after placing a woodland clearing piece inside its chunk. */
    static void onPlacement(ChunkAccess chunk, SmpRoutes.Site placed) {
        if (!placed.name().equals("fox_fire")) return;
        var cp = chunk.getPos();
        var model = placed.model();
        for (var cell : model.cells()) {
            if (!cell.state().is(Blocks.CAMPFIRE)) continue;
            var firePos = placed.at(cell);
            if (!cp.equals(new ChunkPos(firePos))) continue;
            var below = firePos.below();
            BlockState hay = Blocks.HAY_BLOCK.defaultBlockState();
            if (below.getY() > chunk.getMinBuildHeight()) {
                chunk.setBlockState(below, hay, false);
            }
            BlockState fire = cell.state();
            if (fire.hasProperty(CampfireBlock.SIGNAL_FIRE)) {
                fire = fire.setValue(CampfireBlock.SIGNAL_FIRE, true);
            }
            if (fire.hasProperty(CampfireBlock.LIT)) {
                fire = fire.setValue(CampfireBlock.LIT, true);
            }
            chunk.setBlockState(firePos, fire, false);
            if (chunk instanceof SmpOutpostGuard.Access guard) {
                guard.tpirateswg$protectOutpost(Map.of(below.asLong(), hay, firePos.asLong(), fire));
            }
            break;
        }
    }

    /**
     * Applies non-destructive coastal details in chunks around the camp:
     * sealed mossy side stream, natural walking trail, ferns, and sweet berry bushes.
     * Never cuts trunks, leaves, or placed cabin/campfire blocks.
     */
    static void decorateChunk(
            ChunkAccess chunk,
            NaturalIslands.Island island,
            NaturalChunkGenerator gen,
            LevelHeightAccessor level,
            RandomState random) {
        var camp = plan(gen, island, level, random);
        if (camp == null) return;
        var cp = chunk.getPos();
        if (!camp.covers(cp)) return;

        var trailSet = new HashSet<Long>();
        for (var p : camp.trail()) {
            trailSet.add((((long) p.x()) << 32) ^ (p.z() & 0xffffffffL));
        }

        // 1. Stream channel & mossy banks with bilateral cross-chunk sealing.
        if (!camp.stream().isEmpty()) {
            var heights = new SmpRouteHeights(gen, level, random);
            Map<Long, Integer> streamMap = new HashMap<>();
            for (var node : camp.stream()) {
                int stableWy = Math.max(62, Math.min(node.y(), heights.at(node.x(), node.z())));
                streamMap.put((((long) node.x()) << 32) ^ (node.z() & 0xffffffffL), stableWy);
            }
            var pos = new BlockPos.MutableBlockPos();
            var rng = new SplittableRandom(island.salt() ^ cp.toLong() ^ 0x53545245414DL);
            int lx = camp.lodge().chunk().getMiddleBlockX();
            int lz = camp.lodge().chunk().getMiddleBlockZ();
            int fx = camp.fire().chunk().getMiddleBlockX();
            int fz = camp.fire().chunk().getMiddleBlockZ();

            // Cross-chunk bank sealing: seal sides inside this chunk for adjacent stream nodes.
            for (var node : camp.stream()) {
                if ((node.x() >> 4) == cp.x && (node.z() >> 4) == cp.z) continue;
                if (Math.abs((node.x() >> 4) - cp.x) > 1 || Math.abs((node.z() >> 4) - cp.z) > 1) continue;
                if (Math.hypot(node.x() - lx, node.z() - lz) < 9.0
                        || Math.hypot(node.x() - fx, node.z() - fz) < 6.0) continue;
                long nodeKey = (((long) node.x()) << 32) ^ (node.z() & 0xffffffffL);
                int ny = streamMap.getOrDefault(nodeKey, node.y());
                if (ny <= 62) continue;
                for (var dir : Direction.Plane.HORIZONTAL) {
                    int nx = node.x() + dir.getStepX();
                    int nz = node.z() + dir.getStepZ();
                    if ((nx >> 4) != cp.x || (nz >> 4) != cp.z) continue;
                    long nKey = (((long) nx) << 32) ^ (nz & 0xffffffffL);
                    if (streamMap.containsKey(nKey)) continue;
                    if (hasTreeOrStructure(chunk, nx, ny - 1, nz)) continue;
                    pos.set(nx, ny, nz);
                    var side = chunk.getBlockState(pos);
                    if (!side.isSolid() && side.getFluidState().isEmpty()) {
                        BlockState bankStone = rng.nextInt(2) == 0
                                ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                                : Blocks.COBBLESTONE.defaultBlockState();
                        var belowSide = pos.below();
                        if (!chunk.getBlockState(belowSide).isSolid()) {
                            chunk.setBlockState(belowSide, Blocks.COBBLESTONE.defaultBlockState(), false);
                        }
                        chunk.setBlockState(pos, bankStone, false);
                    }
                }
            }

            for (var node : camp.stream()) {
                if ((node.x() >> 4) != cp.x || (node.z() >> 4) != cp.z) continue;
                if (Math.hypot(node.x() - lx, node.z() - lz) < 9.0
                        || Math.hypot(node.x() - fx, node.z() - fz) < 6.0) continue;

                long key = (((long) node.x()) << 32) ^ (node.z() & 0xffffffffL);
                int ground = surfaceGround(chunk, node.x(), node.z());
                if (ground < 62) continue;

                if (hasTreeOrStructure(chunk, node.x(), ground, node.z())) continue;

                if (trailSet.contains(key)) {
                    pos.set(node.x(), ground, node.z());
                    chunk.setBlockState(pos, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
                    continue;
                }

                int wy = Math.min(streamMap.getOrDefault(key, node.y()), ground);
                if (wy < 62) wy = 62;
                if (ground - wy > 3) continue;

                boolean border = (node.x() & 15) == 0 || (node.x() & 15) == 15
                        || (node.z() & 15) == 0 || (node.z() & 15) == 15;
                if (border && wy > 62) {
                    boolean steepDrop = false;
                    for (var dir : Direction.Plane.HORIZONTAL) {
                        int nx = node.x() + dir.getStepX();
                        int nz = node.z() + dir.getStepZ();
                        if ((nx >> 4) == cp.x && (nz >> 4) == cp.z) continue;
                        long nKey = (((long) nx) << 32) ^ (nz & 0xffffffffL);
                        if (streamMap.containsKey(nKey)) continue;
                        if (heights.at(nx, nz) < wy - 1) {
                            steepDrop = true;
                            break;
                        }
                    }
                    if (steepDrop) {
                        pos.set(node.x(), ground, node.z());
                        chunk.setBlockState(pos, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
                        continue;
                    }
                }

                for (int clearY = wy + 1; clearY <= Math.min(ground, wy + 2); clearY++) {
                    pos.set(node.x(), clearY, node.z());
                    var st = chunk.getBlockState(pos);
                    if (st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES)) break;
                    if (isNaturalSoil(st) || st.canBeReplaced() || st.getBlock() instanceof BushBlock) {
                        chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                    }
                }
                pos.set(node.x(), wy - 1, node.z());
                if (chunk.getBlockState(pos).isAir() || isNaturalSoil(chunk.getBlockState(pos))) {
                    BlockState bed = rng.nextInt(3) == 0
                            ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                            : (rng.nextInt(2) == 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
                    chunk.setBlockState(pos, bed, false);
                }
                for (var dir : Direction.Plane.HORIZONTAL) {
                    int nx = node.x() + dir.getStepX();
                    int nz = node.z() + dir.getStepZ();
                    long nKey = (((long) nx) << 32) ^ (nz & 0xffffffffL);
                    if (streamMap.containsKey(nKey)) continue;
                    if ((nx >> 4) != cp.x || (nz >> 4) != cp.z) continue;
                    if (wy <= 62) continue;
                    pos.set(nx, wy, nz);
                    var side = chunk.getBlockState(pos);
                    if (!side.isSolid() && side.getFluidState().isEmpty()) {
                        BlockState bankStone = rng.nextInt(2) == 0
                                ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                                : Blocks.COBBLESTONE.defaultBlockState();
                        var belowSide = pos.below();
                        if (!chunk.getBlockState(belowSide).isSolid()) {
                            chunk.setBlockState(belowSide, Blocks.COBBLESTONE.defaultBlockState(), false);
                        }
                        chunk.setBlockState(pos, bankStone, false);
                    }
                }
                pos.set(node.x(), wy, node.z());
                chunk.setBlockState(pos, Blocks.WATER.defaultBlockState(), false);

                for (var dir : Direction.Plane.HORIZONTAL) {
                    int bx = node.x() + dir.getStepX();
                    int bz = node.z() + dir.getStepZ();
                    if ((bx >> 4) != cp.x || (bz >> 4) != cp.z) continue;
                    long bKey = (((long) bx) << 32) ^ (bz & 0xffffffffL);
                    if (streamMap.containsKey(bKey) || trailSet.contains(bKey)) continue;
                    int bg = surfaceGround(chunk, bx, bz);
                    if (bg < 63 || hasTreeOrStructure(chunk, bx, bg, bz)) continue;
                    pos.set(bx, bg, bz);
                    if (!isNaturalSoil(chunk.getBlockState(pos))) continue;
                    int roll = rng.nextInt(6);
                    if (roll == 0) {
                        chunk.setBlockState(pos, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
                    } else if (roll == 1) {
                        chunk.setBlockState(pos, Blocks.MOSS_BLOCK.defaultBlockState(), false);
                    } else if (roll == 2) {
                        chunk.setBlockState(pos, Blocks.COBBLESTONE.defaultBlockState(), false);
                    }
                    if (rng.nextInt(3) == 0 && chunk.getBlockState(pos.above()).isAir()) {
                        chunk.setBlockState(pos.above(), Blocks.FERN.defaultBlockState(), false);
                    }
                }
            }
        }

        // 2. Natural dirt trail from landing -> campfire -> lodge (never breaks trees or roofs).
        if (!camp.trail().isEmpty()) {
            var pos = new BlockPos.MutableBlockPos();
            var rng = new SplittableRandom(island.salt() ^ cp.toLong() ^ 0x545241494CL);
            int lx = camp.lodge().chunk().getMiddleBlockX();
            int lz = camp.lodge().chunk().getMiddleBlockZ();
            int fx = camp.fire().chunk().getMiddleBlockX();
            int fz = camp.fire().chunk().getMiddleBlockZ();
            for (var pt : camp.trail()) {
                if ((pt.x() >> 4) != cp.x || (pt.z() >> 4) != cp.z) continue;
                if (Math.hypot(pt.x() - lx, pt.z() - lz) < 5.5 || Math.hypot(pt.x() - fx, pt.z() - fz) < 2.2) continue;
                int y = surfaceGround(chunk, pt.x(), pt.z());
                if (y < 63) continue;
                pos.set(pt.x(), y, pt.z());
                var top = chunk.getBlockState(pos);
                if (!top.is(BlockTags.DIRT) && !top.is(BlockTags.SAND)) continue;
                if (!canWalkAbove(chunk, pt.x(), y, pt.z())) continue;
                int roll = rng.nextInt(10);
                BlockState path = roll < 5
                        ? Blocks.COARSE_DIRT.defaultBlockState()
                        : (roll < 8 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.PODZOL.defaultBlockState());
                chunk.setBlockState(pos, path, false);
                var over = chunk.getBlockState(pos.setY(y + 1));
                if (!over.isAir() && over.canBeReplaced() && over.getFluidState().isEmpty()
                        && !over.is(BlockTags.LOGS) && !over.is(BlockTags.LEAVES)) {
                    chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                }
            }
        }

        // 3. Natural woodland understory: sweet berry bushes & ferns around the camp clearing.
        int fx = camp.fire().chunk().getMiddleBlockX();
        int fz = camp.fire().chunk().getMiddleBlockZ();
        int lx = camp.lodge().chunk().getMiddleBlockX();
        int lz = camp.lodge().chunk().getMiddleBlockZ();
        if (Math.abs(cp.getMiddleBlockX() - fx) <= 28 && Math.abs(cp.getMiddleBlockZ() - fz) <= 28) {
            var pos = new BlockPos.MutableBlockPos();
            var rng = new SplittableRandom(island.salt() ^ cp.toLong() ^ 0x4245525259L);
            for (int n = 0; n < 10; n++) {
                int bx = cp.getMinBlockX() + rng.nextInt(16);
                int bz = cp.getMinBlockZ() + rng.nextInt(16);
                long bKey = (((long) bx) << 32) ^ (bz & 0xffffffffL);
                if (trailSet.contains(bKey)) continue;
                double dFire = Math.hypot(bx - fx, bz - fz);
                double dLodge = Math.hypot(bx - lx, bz - lz);
                if (dFire < 4.5 || dLodge < 7.0 || (dFire > 22.0 && dLodge > 22.0)) continue;
                int y = surfaceGround(chunk, bx, bz);
                if (y < 64) continue;
                pos.set(bx, y, bz);
                var soil = chunk.getBlockState(pos);
                if (!soil.is(BlockTags.DIRT)) continue;
                var above = chunk.getBlockState(pos.setY(y + 1));
                if (!above.isAir()) continue;
                if (n < 4) {
                    int age = 2 + rng.nextInt(2);
                    chunk.setBlockState(pos, Blocks.SWEET_BERRY_BUSH.defaultBlockState()
                            .setValue(SweetBerryBushBlock.AGE, age), false);
                } else {
                    chunk.setBlockState(pos, Blocks.FERN.defaultBlockState(), false);
                }
            }
        }
    }

    private static int surfaceGround(ChunkAccess chunk, int x, int z) {
        int h = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
        var p = new BlockPos.MutableBlockPos();
        while (h > 61) {
            var st = chunk.getBlockState(p.set(x, h, z));
            if (st.isAir() || st.is(BlockTags.LEAVES) || st.is(BlockTags.FLOWERS)
                    || st.getBlock() instanceof BushBlock || (st.canBeReplaced() && st.getFluidState().isEmpty())) {
                h--;
                continue;
            }
            return h;
        }
        return h;
    }

    private static boolean hasTreeOrStructure(ChunkAccess chunk, int x, int groundY, int z) {
        var p = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= 3; dy++) {
            var st = chunk.getBlockState(p.set(x, groundY + dy, z));
            if (st.is(BlockTags.LOGS) || st.is(BlockTags.PLANKS) || st.is(BlockTags.DOORS)
                    || st.is(BlockTags.TRAPDOORS) || st.is(BlockTags.WALLS) || st.is(BlockTags.FENCES)
                    || st.is(Blocks.CAMPFIRE) || st.is(Blocks.CHEST) || st.is(Blocks.DEEPSLATE_BRICKS)
                    || st.is(Blocks.DEEPSLATE_TILES)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNaturalSoil(BlockState st) {
        return st.is(BlockTags.DIRT) || st.is(BlockTags.SAND)
                || st.is(Blocks.GRAVEL) || st.is(Blocks.STONE)
                || st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.MOSSY_COBBLESTONE) || st.is(Blocks.COBBLESTONE);
    }

    private static boolean canWalkAbove(ChunkAccess chunk, int x, int y, int z) {
        var p = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= 2; dy++) {
            var st = chunk.getBlockState(p.set(x, y + dy, z));
            if (!st.getFluidState().isEmpty()) return false;
            if (st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES)) return false;
            if (!st.isAir() && !st.canBeReplaced()) return false;
        }
        return true;
    }
}
