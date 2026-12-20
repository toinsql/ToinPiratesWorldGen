package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Dedicated placement and foundation rules for ilha_dos_estaleiros_abandonados.
 * Keeps the surrounding natural biome intact while ensuring the drydock sits
 * solidly into the cove bed, frames its open mouth with weathered mooring piers,
 * and lands saw, garden_ruin and wood_camp on verified flat natural clearings
 * before vegetation runs with clear entry sightlines.
 */
final class SmpShipyardSite {
    static final String ID = "ilha_dos_estaleiros_abandonados";
    private static final int MIN_Z = 3;
    private static final int MAX_Z = 39;
    private static final int PIER_END_Z = 44;

    private SmpShipyardSite() {}

    static boolean isShipyard(SmpPorts district) {
        return district != null && district.id().equals(ID);
    }

    static boolean beforeVegetation(SmpPorts district, String model) {
        return isShipyard(district) && isPost(model);
    }

    static boolean appliesGuard(int kind, String name) {
        return kind == SmpPorts.kind(ID) && isPost(name);
    }

    private static boolean isPost(String model) {
        return model.equals("saw") || model.equals("wood_camp") || model.equals("garden_ruin");
    }

    static boolean isMeadowSoil(BlockState soil) {
        return soil.is(BlockTags.DIRT) || soil.is(BlockTags.BASE_STONE_OVERWORLD);
    }

    /**
     * Plans one verified flat natural chunk per outpost using full-footprint
     * column sampling, avoiding the sea-approach corridor in front of the
     * open drydock mouth.
     */
    static List<SmpClearings.Site> planClearings(NaturalChunkGenerator generator,
                                                 NaturalIslands.Island island,
                                                 SmpPorts district,
                                                 LevelHeightAccessor level,
                                                 RandomState random) {
        var heights = new SmpRouteHeights(generator, level, random);
        int dockX = district.centerX(island);
        int dockZ = district.centerZ(island);
        int cx = dockX >> 4;
        int cz = dockZ >> 4;
        var result = new ArrayList<SmpClearings.Site>();

        for (String name : district.outposts()) {
            var rng = new SplittableRandom(island.salt() ^ name.hashCode() ^ 0x53484950L);
            SmpClearings.Site best = null;
            double bestCost = Double.POSITIVE_INFINITY;

            // Pass 1: cove-flank ring close enough to read from the drydock and sea.
            for (int n = 0; n < 640; n++) {
                int ox = rng.nextInt(-10, 11);
                int oz = rng.nextInt(-11, 4);
                var candidate = evaluateChunk(island, district, heights, name, cx + ox, cz + oz, ox, oz, dockX, dockZ, result, rng);
                if (candidate != null && candidate.cost < bestCost) {
                    bestCost = candidate.cost;
                    best = candidate.site;
                }
            }

            // Pass 2: wider deterministic scan around the cove if random sampling missed a flat pocket.
            if (best == null) {
                for (int oz = -14; oz <= 4; oz++) {
                    for (int ox = -14; ox <= 14; ox++) {
                        var candidate = evaluateChunk(island, district, heights, name, cx + ox, cz + oz, ox, oz, dockX, dockZ, result, rng);
                        if (candidate != null && candidate.cost < bestCost) {
                            bestCost = candidate.cost;
                            best = candidate.site;
                        }
                    }
                }
            }

            if (best == null) {
                LogUtils.getLogger().error("SMP missing clearing {} {}", district.id(), name);
            } else {
                result.add(best);
            }
        }
        return List.copyOf(result);
    }

    private record Scored(SmpClearings.Site site, double cost) {}

    private static Scored evaluateChunk(NaturalIslands.Island island,
                                        SmpPorts district,
                                        SmpRouteHeights heights,
                                        String name,
                                        int chunkX,
                                        int chunkZ,
                                        int ox,
                                        int oz,
                                        int dockX,
                                        int dockZ,
                                        List<SmpClearings.Site> chosen,
                                        SplittableRandom rng) {
        // Keep the open sea approach straight south of the drydock mouth unobstructed.
        if (Math.abs(ox) <= 1 && oz > 0) return null;
        var cp = new ChunkPos(chunkX, chunkZ);
        if (chosen.stream().anyMatch(s -> s.chunk().getChessboardDistance(cp) < 2)) return null;

        int midX = cp.getMiddleBlockX();
        int midZ = cp.getMiddleBlockZ();
        double inland = island.interior(midX, midZ);
        if (inland < 24 || inland > island.radius() * 0.8 || SmpSalmoura.margin(island, midX, midZ) < 18) return null;

        int baseTurn = rng.nextInt(4);
        int bestRise = Integer.MAX_VALUE;
        int bestFloor = 0;
        int bestTurn = baseTurn;
        boolean found = false;

        for (int t = 0; t < 4; t++) {
            int turn = (baseTurn + t) & 3;
            var model = SmpModels.coastal(name, turn);
            if (model == null || model.width() > 14 || model.length() > 14) continue;
            var columns = occupiedColumns(model);
            if (columns.isEmpty()) continue;

            // Mirror SmpSalmoura.placeClearing's offset search (rim = 1 inside chunk).
            for (int r = 0; r <= 3; r++) {
                boolean matched = false;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                        int x = midX + dx;
                        int z = midZ + dz;
                        int left = x - model.width() / 2;
                        int north = z - model.length() / 2;
                        if (left < cp.getMinBlockX() + 1 || north < cp.getMinBlockZ() + 1
                                || left + model.width() + 1 > cp.getMaxBlockX() + 1
                                || north + model.length() + 1 > cp.getMaxBlockZ() + 1) continue;

                        int lo = 320;
                        int hi = -64;
                        for (int bit = columns.nextSetBit(0); bit >= 0; bit = columns.nextSetBit(bit + 1)) {
                            int y = heights.at(left + bit % model.width(), north + bit / model.width());
                            lo = Math.min(lo, y);
                            hi = Math.max(hi, y);
                            if (lo < 64 || hi - lo > 1) break;
                        }
                        if (lo < 64 || hi - lo > 1) continue;

                        int rise = hi - lo;
                        if (rise < bestRise) {
                            bestRise = rise;
                            bestFloor = hi;
                            bestTurn = turn;
                            found = true;
                            matched = true;
                            break;
                        }
                    }
                    if (matched) break;
                }
                if (bestRise == 0) break;
            }
            if (bestRise == 0) break;
        }
        if (!found) return null;

        double dist = Math.hypot(midX - dockX, midZ - dockZ);
        double cost = Math.abs(dist - 62.0) + 12.0 * bestRise + 2.5 * Math.abs(bestFloor - 78)
                + (oz > 0 ? 18.0 : 0.0) + rng.nextDouble(4.0);
        return new Scored(new SmpClearings.Site(name, cp, bestFloor, bestTurn), cost);
    }

    private static BitSet occupiedColumns(SmpModels.Model model) {
        var columns = new BitSet(model.width() * model.length());
        for (var cell : model.cells()) {
            if (!cell.state().isAir()) columns.set(cell.z() * model.width() + cell.x());
        }
        return columns;
    }

    /**
     * Protects a narrow air-only entry pocket along the south/east approach
     * face of saw and wood_camp plus vertical smoke clearance above wood_camp's
     * campfire. Never modifies ground/terrain or cuts surrounding canopy.
     */
    static void protectOutpostApproach(ChunkAccess chunk,
                                       int kind,
                                       String name,
                                       SmpModels.Placement placed,
                                       Map<Long, BlockState> cells) {
        if (kind != SmpPorts.kind(ID) || (!name.equals("saw") && !name.equals("wood_camp"))) return;
        var cp = chunk.getPos();
        var model = placed.model;
        int minX = cp.getMinBlockX();
        int maxX = cp.getMaxBlockX();
        int minZ = cp.getMinBlockZ();
        int maxZ = cp.getMaxBlockZ();
        var air = Blocks.AIR.defaultBlockState();
        var pos = new BlockPos.MutableBlockPos();

        // Keep campfire smoke column open in wood_camp.
        if (name.equals("wood_camp")) {
            for (var cell : model.cells()) {
                if (!cell.state().is(Blocks.CAMPFIRE)) continue;
                int fx = placed.x + cell.x();
                int fz = placed.z + cell.z();
                for (int dy = 1; dy <= 5; dy++) {
                    pos.set(fx, placed.y + cell.y() + dy, fz);
                    if (pos.getX() < minX || pos.getX() > maxX || pos.getZ() < minZ || pos.getZ() > maxZ) continue;
                    if (chunk.getBlockState(pos).isAir()) cells.putIfAbsent(pos.asLong(), air);
                }
            }
        }

        // Narrow front entry vestibule on the south (+Z) and east (+X) faces,
        // clamped inside this chunk so no wisteria trunk blocks the facade/door.
        int startX = placed.x + Math.max(1, model.width() / 2 - 1);
        int endX = Math.min(placed.x + model.width() - 1, startX + 3);
        int southZ = placed.z + model.length();
        for (int z = southZ; z <= Math.min(maxZ, southZ + 3); z++) {
            for (int x = Math.max(minX, startX); x <= Math.min(maxX, endX); x++) {
                for (int dy = 1; dy <= 5; dy++) {
                    pos.set(x, placed.y + dy, z);
                    if (chunk.getBlockState(pos).isAir()) cells.putIfAbsent(pos.asLong(), air);
                }
            }
        }
        int eastX = placed.x + model.width();
        int startZ = placed.z + Math.max(1, model.length() / 2 - 1);
        int endZ = Math.min(placed.z + model.length() - 1, startZ + 3);
        for (int x = eastX; x <= Math.min(maxX, eastX + 2); x++) {
            for (int z = Math.max(minZ, startZ); z <= Math.min(maxZ, endZ); z++) {
                for (int dy = 1; dy <= 5; dy++) {
                    pos.set(x, placed.y + dy, z);
                    if (chunk.getBlockState(pos).isAir()) cells.putIfAbsent(pos.asLong(), air);
                }
            }
        }
    }

    /**
     * Extends weathered masonry strictly underneath the drydock's own perimeter
     * walls and sea-mouth apron so it seats cleanly into the cove water and
     * shoreline (replacing up to two blocks of loose surface dirt/sand directly
     * under the stone wall itself) without touching any surrounding column.
     */
    static void extendFoundation(ChunkAccess chunk, NaturalIslands.Island island, SmpPorts district) {
        if (!isShipyard(district)) return;
        var cp = chunk.getPos();
        int centerX = district.centerX(island);
        int centerZ = district.centerZ(island);
        int floor = district.floor();
        int minY = Math.max(chunk.getMinBuildHeight(), Math.min(52, floor - 12));
        var pos = new BlockPos.MutableBlockPos();

        for (int worldX = cp.getMinBlockX(); worldX <= cp.getMaxBlockX(); worldX++) {
            int dx = worldX - centerX;
            if (Math.abs(dx) > 14) continue;
            for (int worldZ = cp.getMinBlockZ(); worldZ <= cp.getMaxBlockZ(); worldZ++) {
                int dz = worldZ - centerZ;
                if (dz < MIN_Z || dz > MAX_Z) continue;
                boolean perimeter = Math.abs(dx) >= 13 || dz == MIN_Z || dz == MAX_Z;
                if (!perimeter) continue;
                int softReplaced = 0;
                for (int y = floor - 1; y >= minY; y--) {
                    pos.set(worldX, y, worldZ);
                    var existing = chunk.getBlockState(pos);
                    boolean fluidOrAir = existing.isAir() || !existing.getFluidState().isEmpty();
                    boolean softShore = softReplaced < 2
                            && (existing.is(BlockTags.DIRT) || existing.is(BlockTags.SAND));
                    if (!fluidOrAir && !softShore && existing.isSolid()) break;
                    if (softShore) softReplaced++;
                    int roll = Math.floorMod(Mth.getSeed(worldX, y, worldZ), 10);
                    BlockState masonry = roll < 4 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                            : roll < 6 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                            : Blocks.STONE_BRICKS.defaultBlockState();
                    chunk.setBlockState(pos, masonry, false);
                }
            }
        }
    }

    /**
     * Adds two short weathered wooden mooring pier fingers extending five
     * blocks south of the side stone mole walls (x = +-13..+-14, z = 40..44),
     * leaving the entire 25-block mouth (x = -12..12) wide open to the cove.
     * Writes strictly inside the active chunk.
     */
    static void drawMooringPiers(ChunkAccess chunk, NaturalIslands.Island island, SmpPorts district) {
        if (!isShipyard(district)) return;
        var cp = chunk.getPos();
        int centerX = district.centerX(island);
        int centerZ = district.centerZ(island);
        if (cp.getMaxBlockX() < centerX - 14 || cp.getMinBlockX() > centerX + 14
                || cp.getMaxBlockZ() < centerZ + MAX_Z + 1 || cp.getMinBlockZ() > centerZ + PIER_END_Z) return;

        int floor = district.floor();
        int minY = Math.max(chunk.getMinBuildHeight(), Math.min(52, floor - 12));
        var pos = new BlockPos.MutableBlockPos();
        var log = Blocks.DARK_OAK_LOG.defaultBlockState();
        var planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
        var fence = Blocks.SPRUCE_FENCE.defaultBlockState();
        var lantern = Blocks.LANTERN.defaultBlockState();
        var barrel = Blocks.BARREL.defaultBlockState();

        for (int side : new int[]{-1, 1}) {
            for (int dz = MAX_Z + 1; dz <= PIER_END_Z; dz++) {
                int worldZ = centerZ + dz;
                if (worldZ < cp.getMinBlockZ() || worldZ > cp.getMaxBlockZ()) continue;
                for (int absX = 13; absX <= 14; absX++) {
                    int worldX = centerX + side * absX;
                    if (worldX < cp.getMinBlockX() || worldX > cp.getMaxBlockX()) continue;
                    boolean piling = (dz == MAX_Z + 2 || dz == PIER_END_Z) && absX == 14
                            || dz == PIER_END_Z && absX == 13;
                    pos.set(worldX, floor, worldZ);
                    chunk.setBlockState(pos, piling ? log : planks, false);
                    if (piling) {
                        for (int y = floor - 1; y >= minY; y--) {
                            pos.set(worldX, y, worldZ);
                            var existing = chunk.getBlockState(pos);
                            if (!existing.isAir() && existing.getFluidState().isEmpty() && existing.isSolid()) break;
                            chunk.setBlockState(pos, log, false);
                        }
                    }
                    if (dz == PIER_END_Z && absX == 13) {
                        chunk.setBlockState(pos.set(worldX, floor + 1, worldZ), fence, false);
                        chunk.setBlockState(pos.set(worldX, floor + 2, worldZ), lantern, false);
                    } else if (dz == MAX_Z + 2 && absX == 14) {
                        chunk.setBlockState(pos.set(worldX, floor + 1, worldZ), fence, false);
                    } else if (dz == MAX_Z + 1 && absX == 14 && side == 1) {
                        chunk.setBlockState(pos.set(worldX, floor + 1, worldZ), barrel, false);
                    } else if (dz == MAX_Z + 3 && absX == 14 && side == -1) {
                        chunk.setBlockState(pos.set(worldX, floor + 1, worldZ), barrel, false);
                    }
                }
            }
        }
    }
}
