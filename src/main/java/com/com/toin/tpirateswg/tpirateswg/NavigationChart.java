package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

final class NavigationChart {
    private static final int X_LIMIT = 15000;
    private static final int Z_LIMIT = 19500;

    private NavigationChart() {}

    static JsonObject overview(ServerLevel level, NaturalChunkGenerator generator) {
        var source = generator.naturalBiomes();
        var layout = source.layout();
        int xLimit = source.chart()==null ? X_LIMIT : source.chart().atlas.extent();
        int zLimit = source.chart()==null ? Z_LIMIT : source.chart().atlas.extent();
        var result = new JsonObject();
        result.addProperty("world", level.getServer().getWorldData().getLevelName());
        result.addProperty("seed", Long.toString(level.getSeed()));
        result.addProperty("seaLevel", generator.getSeaLevel());
        result.addProperty("xLimit", xLimit);
        result.addProperty("zLimit", zLimit);
        result.add("spawn", pair(level.getSharedSpawnPos().getX(), level.getSharedSpawnPos().getZ()));
        if (generator.hasSeaBarriers()) {
            var barriers = new JsonObject();
            barriers.add("coordinates", pair(-source.barrier(), source.barrier()));
            barriers.addProperty("halfWidth", SeaBarriers.HALF_WIDTH);
            barriers.addProperty("passageHalfWidth", SeaBarriers.PASSAGE_HALF_WIDTH);
            result.add("barriers", barriers);
        }
        var islands = new JsonArray();
        int spacing = layout.cellSize();
        for (int z = Math.floorDiv(-zLimit, spacing); z <= Math.floorDiv(zLimit, spacing); z++) {
            for (int x = Math.floorDiv(-xLimit, spacing); x <= Math.floorDiv(xLimit, spacing); x++) {
                var island = layout.cell(x, z);
                if (Math.abs(island.x()) > xLimit || Math.abs(island.z()) > zLimit) continue;
                var sculpture = source.sculptureAt(island.x(), island.z());
                if (!island.occupied() && sculpture == null) continue;
                var record = new JsonObject();
                record.addProperty("cellX", x);
                record.addProperty("cellZ", z);
                record.addProperty("x", island.x());
                record.addProperty("z", island.z());
                record.addProperty("radius", (int) Math.ceil(island.radius()));
                var biome = sculpture == null ? source.islandBiome(island) : sculpture.biome();
                record.addProperty("biome", biome.unwrapKey().orElseThrow().location().toString());
                var outline = new JsonArray();
                for (int i = 0; i < 48; i++) {
                    double angle = i * Math.PI / 24;
                    double dx = Math.cos(angle);
                    double dz = Math.sin(angle);
                    int inner = 0;
                    int outer = (int) Math.ceil(island.radius()) + 150;
                    while (outer - inner > 2) {
                        int probe = (inner + outer) / 2;
                        int worldX = island.x() + (int) Math.round(dx * probe);
                        int worldZ = island.z() + (int) Math.round(dz * probe);
                        if (source.coastDistance(worldX, worldZ) >= 0) inner = probe;
                        else outer = probe;
                    }
                    outline.add(pair((int) Math.round(dx * inner), (int) Math.round(dz * inner)));
                }
                record.add("outline", outline);
                islands.add(record);
            }
        }
        result.add("islands", islands);
        return result;
    }

    static JsonObject detail(ServerLevel level, NaturalChunkGenerator generator, int cellX, int cellZ) {
        if (Math.abs((long) cellX) > 30000 || Math.abs((long) cellZ) > 30000) {
            throw new IllegalArgumentException("Célula fora da carta.");
        }
        var source = generator.naturalBiomes();
        var island = source.layout().cell(cellX, cellZ);
        var sculpture = source.sculptureAt(island.x(), island.z());
        if (!island.occupied() && sculpture == null) throw new IllegalArgumentException("Esta célula fica em mar aberto.");
        int radius = (int) Math.ceil(sculpture == null ? island.radius() + 100 : 510);
        int step = 8;
        int side = radius * 2 / step + 1;
        int left = island.x() - radius;
        int top = island.z() - radius;
        var heights = new JsonArray();
        var surfaceBiomes = new java.util.TreeSet<String>();
        var random = level.getChunkSource().randomState();
        for (int z = 0; z < side; z++) {
            for (int x = 0; x < side; x++) {
                int worldX = left + x * step;
                int worldZ = top + z * step;
                int height = generator.getBaseHeight(worldX, worldZ, Heightmap.Types.OCEAN_FLOOR_WG, level, random) - 1;
                heights.add(height);
                if (height >= generator.getSeaLevel() && (!generator.hasSeaBarriers() || !SeaBarriers.contains(worldZ,generator.naturalBiomes().barrier()))) {
                    var biome = source.getNoiseBiome(worldX >> 2, height >> 2, worldZ >> 2, random.sampler());
                    biome.unwrapKey().ifPresent(key -> surfaceBiomes.add(key.location().toString()));
                }
            }
        }
        var result = new JsonObject();
        result.addProperty("left", left);
        result.addProperty("top", top);
        result.addProperty("step", step);
        result.addProperty("side", side);
        result.add("heights", heights);
        var biomes = new JsonArray();
        surfaceBiomes.forEach(biomes::add);
        result.add("surfaceBiomes", biomes);
        return result;
    }

    private static JsonArray pair(int x, int z) {
        var pair = new JsonArray();
        pair.add(x);
        pair.add(z);
        return pair;
    }
}
