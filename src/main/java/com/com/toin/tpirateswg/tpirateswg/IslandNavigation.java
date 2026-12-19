package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Maps navigation coordinates onto the generator installed in this world. */
record IslandNavigation(ServerLevel level, NaturalChunkGenerator generator) {
    IslandNavigation(ServerLevel level) {
        this(level, level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator natural ? natural : null);
    }

    int cellSize() {
        return generator == null ? IslandMath.CELL_SIZE : generator.naturalBiomes().layout().cellSize();
    }

    boolean available() {
        return level.dimension().equals(Level.OVERWORLD)
                && (generator != null || level.getChunkSource().getGenerator() instanceof PiratesChunkGenerator);
    }

    private SmpAtlas atlas() {
        return generator == null || generator.naturalBiomes().chart() == null
                ? null : generator.naturalBiomes().chart().atlas;
    }

    int nearestZ(LogPoseSea sea, int z) {
        var a = atlas();
        if (a == null) return sea.nearestZ(z);
        return switch (sea) {
            case SALMOURA -> Math.clamp(z, -a.barrier(), a.barrier());
            case LARIMAR -> Math.clamp(z, -a.polarStart(), -a.barrier()-1);
            case HELIOTROPIO -> Math.clamp(z, a.barrier()+1, a.polarStart());
        };
    }

    boolean belongsToSea(LogPoseSea sea, Island island) {
        return island != null && (atlas()==null || atlas().realm(island.x())==SmpAtlas.SURFACE)
                && nearestZ(sea,island.z())==island.z();
    }

    String mapId() {
        if (generator != null && generator.naturalBiomes().chart() != null) return "smp_v"+generator.naturalBiomes().chart().atlas.version();
        return generator != null && !generator.naturalBiomes().usesClassicLayout() ? "natural1000" : "classic";
    }

    Island island(int cellX, int cellZ) {
        if (generator == null) {
            var classic = IslandMath.getCachedIslandData(cellX, cellZ);
            return classic.isValid ? new Island(cellX, cellZ, classic.centerX, classic.centerZ) : null;
        }
        var source = generator.naturalBiomes();
        var island = source.layout().cell(cellX, cellZ);
        var sculpture = source.sculptureAt(island.x(), island.z());
        return island.occupied() || sculpture != null ? new Island(cellX, cellZ, island.x(), island.z()) : null;
    }

    private Island owner(int x, int z, boolean dryColumn) {
        if (generator == null) {
            int cx = Math.floorDiv(x, cellSize());
            int cz = Math.floorDiv(z, cellSize());
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    var island = IslandMath.getCachedIslandData(cx + dx, cz + dz);
                    if (island.isInsideDemarcation(x, z, dryColumn ? 8 : 0)) {
                        return new Island(cx + dx, cz + dz, island.centerX, island.centerZ);
                    }
                }
            }
            return null;
        }
        var source = generator.naturalBiomes();
        if (generator.hasSeaBarriers() && (source.chart()==null || source.chart().atlas.realm(x)==0) && SeaBarriers.contains(z,source.barrier())) return null;
        var sculpture = source.sculptureAt(x, z);
        if (sculpture != null && NaturalIslands.editable(Math.floorMod(x, NaturalIslands.CELL_SIZE),
                Math.floorMod(z, NaturalIslands.CELL_SIZE))) {
            return dryColumn || sculpture.height(x, z) >= generator.getSeaLevel()
                    ? island(sculpture.cellX(), sculpture.cellZ()) : null;
        }
        var owner = source.layout().cellAt(x, z);
        if (source.coastDistance(x, z) < (dryColumn ? -40 : 0)) return null;
        return island(owner.cellX(), owner.cellZ());
    }

    Island fieldAt(int x, double y, int z) {
        var chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
        if (chunk == null) return null;
        int ground = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x & 15, z & 15);
        int surface = Math.max(ground + 1, level.getSeaLevel());
        return y <= surface + 400 ? owner(x, z, ground >= level.getSeaLevel()) : null;
    }

    Island touchingLand(Player player) {
        if (!player.onGround() || player.isInWater() || player.isPassenger()) return null;
        var feet = player.blockPosition();
        var support = player.getOnPos();
        var chunk = level.getChunkSource().getChunkNow(support.getX() >> 4, support.getZ() >> 4);
        var feetChunk = level.getChunkSource().getChunkNow(feet.getX() >> 4, feet.getZ() >> 4);
        if (chunk == null || feetChunk == null || !chunk.getFluidState(support).isEmpty()
                || !feetChunk.getFluidState(feet).isEmpty()
                || chunk.getBlockState(support).getCollisionShape(level, support).isEmpty()) return null;
        return fieldAt(support.getX(), player.getY(), support.getZ());
    }

    Island dockedBoat(Player player) {
        if (!(player.getRootVehicle() instanceof Boat boat) || boat.getDeltaMovement().horizontalDistanceSqr() > .01) {
            return null;
        }
        var origin = boat.blockPosition();
        for (int radius = 0; radius <= 3; radius++) {
            for (int z = -radius; z <= radius; z++) {
                for (int x = -radius; x <= radius; x++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != radius) continue;
                    var shore = origin.offset(x, 0, z);
                    var chunk = level.getChunkSource().getChunkNow(shore.getX() >> 4, shore.getZ() >> 4);
                    if (chunk == null) continue;
                    int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, shore.getX() & 15, shore.getZ() & 15);
                    if (y < level.getSeaLevel() || Math.abs(y - boat.getY()) > 2) continue;
                    var ground = shore.atY(y);
                    if (!chunk.getFluidState(ground).isEmpty() || !chunk.getFluidState(ground.above()).isEmpty()) continue;
                    var island = owner(shore.getX(), shore.getZ(), true);
                    if (island != null) return island;
                }
            }
        }
        return null;
    }

    BlockPos destination(Island island) {
        var random = level.getChunkSource().randomState();
        var terrain = level.getChunkSource().getGenerator();
        for (int distance = 0; distance <= 128; distance += 32) {
            for (int dz = -distance; dz <= distance; dz += 32) {
                for (int dx = -distance; dx <= distance; dx += 32) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) continue;
                    int x = island.x + dx;
                    int z = island.z + dz;
                    if (!island.equals(owner(x, z, true))) continue;
                    int y = terrain.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                    if (y > terrain.getSeaLevel()) return new BlockPos(x, y - 1, z);
                }
            }
        }
        return null;
    }

    record Island(int cellX, int cellZ, int x, int z) {}
}
