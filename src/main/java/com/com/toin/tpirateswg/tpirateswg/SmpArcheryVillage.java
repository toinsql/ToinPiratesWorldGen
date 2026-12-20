package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

final class SmpArcheryVillage {
    private record Job(int x, int height, int z, Block station, VillagerProfession profession) {}
    private static final List<Job> JOBS = List.of(
            new Job(-3, 1, -16, Blocks.FLETCHING_TABLE, VillagerProfession.FLETCHER),
            new Job(-42, 6, -18, Blocks.LECTERN, VillagerProfession.LIBRARIAN),
            new Job(17, 1, 12, Blocks.CARTOGRAPHY_TABLE, VillagerProfession.CARTOGRAPHER));

    private final Map<NaturalIslands.Island, Map<Long, List<Point>>> paths = new ConcurrentHashMap<>();

    static BlockPos counter(NaturalIslands.Island island) {
        return station(island, JOBS.getFirst());
    }

    private static BlockPos station(NaturalIslands.Island island, Job job) {
        var floor = SmpSalmoura.floor(SmpTerrain.ARCHERY, job.x(), job.z());
        return new BlockPos(island.x() + job.x(), floor + job.height(), island.z() + job.z());
    }

    static void residents(ServerLevel level, ChunkPos owner, NaturalIslands.Island island) {
        for (var job : JOBS) {
            var workstation = station(island, job);
            if (!owner.equals(new ChunkPos(workstation))) continue;
            var server = level.getServer();
            server.tell(new TickTask(server.getTickCount(), () -> {
                var chunk = level.getChunkSource().getChunkNow(owner.x, owner.z);
                if (chunk == null || !chunk.getBlockState(workstation).is(job.station())) return;
                for (int distance = 1; distance <= 2; distance++) {
                    for (int dx = -distance; dx <= distance; dx++) {
                        for (int dz = -distance; dz <= distance; dz++) {
                            if (Math.abs(dx) + Math.abs(dz) != distance) continue;
                            if (placeResident(level, chunk, workstation.offset(dx, 0, dz), job)) return;
                        }
                    }
                }
                com.mojang.logging.LogUtils.getLogger().warn(
                        "SMP no clear room for {} at {}", job.profession(), workstation);
            }));
        }
    }

    private static boolean placeResident(ServerLevel level, ChunkAccess chunk, BlockPos feet, Job job) {
        if (!chunk.getPos().equals(new ChunkPos(feet))
                || !chunk.getBlockState(feet).isAir() || !chunk.getBlockState(feet.above()).isAir()
                || !chunk.getBlockState(feet.below()).isFaceSturdy(chunk, feet.below(), Direction.UP)) return false;
        var box = EntityType.VILLAGER.getDimensions().makeBoundingBox(
                feet.getX() + .5, feet.getY(), feet.getZ() + .5);
        if (!level.noCollision(box) || !level.getEntities(null, box).isEmpty()) return false;
        var resident = EntityType.VILLAGER.spawn(level, feet, MobSpawnType.STRUCTURE);
        if (resident == null) return false;
        resident.setVillagerData(resident.getVillagerData().setProfession(job.profession()));
        resident.addTag("tpirateswg_ilha_das_mulheres_resident");
        resident.setPersistenceRequired();
        return true;
    }

    void markApproach(NaturalChunkGenerator generator, NaturalIslands.Island island,
                      LevelHeightAccessor level, RandomState random, ChunkAccess chunk) {
        if (chunk.getPos().getMiddleBlockX() < island.x() + 30) return;
        var plan = paths.computeIfAbsent(island, site -> plan(generator, site, level, random));
        for (var point : plan.getOrDefault(chunk.getPos().toLong(), List.of())) {
            int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, point.x() & 15, point.z() & 15);
            var ground = new BlockPos(point.x(), y, point.z());
            if (y < 63 || !chunk.getBlockState(ground).is(Blocks.GRASS_BLOCK)
                    || !open(chunk, ground.above()) || !open(chunk, ground.above(2))) continue;
            chunk.setBlockState(ground, Blocks.DIRT_PATH.defaultBlockState(), false);
        }
    }

    private static boolean open(ChunkAccess chunk, BlockPos pos) {
        var state = chunk.getBlockState(pos);
        return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced()
                || state.is(BlockTags.FLOWERS));
    }

    private static Map<Long, List<Point>> plan(NaturalChunkGenerator generator, NaturalIslands.Island island,
                                               LevelHeightAccessor level, RandomState random) {
        var heights = new SmpRouteHeights(generator, level, random);
        int roadX = island.x() + 43;
        var road = new Point(roadX, island.z() + SmpSalmoura.street(SmpTerrain.ARCHERY, 43));
        ToIntFunction<Point> surface = point -> {
            if (point.x() < roadX || island.interior(point.x(), point.z()) <= 0) return SmpPathfinder.BLOCKED;
            int height = heights.at(point.x(), point.z());
            return height >= 63 ? height : SmpPathfinder.BLOCKED;
        };
        int order = (island.salt() & 1) == 0 ? 1 : -1;
        for (int offset : new int[]{0, order * 12, -order * 12, order * 26, -order * 26}) {
            var coast = shore(island, heights, offset);
            if (coast == null) continue;
            var link = SmpPathfinder.link(coast, Set.of(road), surface, 16000);
            if (link.isEmpty()) continue;
            Map<Long, List<Point>> result = new HashMap<>();
            for (var point : link) result.computeIfAbsent(point.chunk(), key -> new ArrayList<>()).add(point);
            return result;
        }
        com.mojang.logging.LogUtils.getLogger().warn("SMP no walkable eastern shore approach ilha_das_mulheres {}",
                island.salt());
        return Map.of();
    }

    private static Point shore(NaturalIslands.Island island, SmpRouteHeights heights, int offset) {
        double angle = Math.toRadians(offset);
        for (int d = (int)(island.radius() + 120); d > 56; d -= 2) {
            int x = island.x() + (int)Math.round(d * Math.cos(angle));
            int z = island.z() + (int)Math.round(d * Math.sin(angle));
            if (island.interior(x, z) <= 0) continue;
            int dry = heights.at(x, z);
            if (dry < 63 || dry > 65 || heights.at(x + 4, z) >= 63) continue;
            return new Point(x, z);
        }
        return null;
    }
}
