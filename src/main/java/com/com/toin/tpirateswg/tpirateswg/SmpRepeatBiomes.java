package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.SplittableRandom;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.RandomState;

/** Scatters small optional discoveries without moving the existing coastal camps. */
final class SmpRepeatBiomes {
    static final String MARSH = "bioma_marsh";
    static final String LAVENDER = "bioma_lavender_field";
    private static final String ROSE_FIELDS = "bioma_rose_fields";

    private SmpRepeatBiomes() {}

    static boolean earlyCoastalPosts(SmpPorts district) {
        return district != null && (district.id().equals(MARSH)
                || district.id().equals(LAVENDER) || district.id().equals(ROSE_FIELDS));
    }

    static boolean hasDiscoveries(SmpPorts district) {
        return earlyCoastalPosts(district) || district != null
                && (district.id().equals(SmpWoodlandCamp.ID) || district.id().equals(SmpSavannaCamp.ID));
    }

    static boolean extra(String name) {
        return name.startsWith("bioma_");
    }

    static boolean beforeVegetation(SmpPorts district, String name) {
        return hasDiscoveries(district) && (extra(name)
                || earlyCoastalPosts(district) && district.outposts().contains(name));
    }

    static boolean guard(int kind, String name) {
        return beforeVegetation(SmpPorts.get(kind), name);
    }

    private static List<String> pool(String id) {
        return switch (id) {
            case MARSH -> List.of("bioma_marsh_lookout", "bioma_marsh_hut",
                    "bioma_marsh_ruin", "bioma_marsh_well");
            case SmpSavannaCamp.ID -> List.of("bioma_baobab_well", "bioma_baobab_horse_camp",
                    "bioma_baobab_trade", "bioma_baobab_timber");
            case SmpWoodlandCamp.ID -> List.of("bioma_woodland_hut", "bioma_woodland_remnant",
                    "bioma_woodland_shed", "bioma_woodland_spring");
            case LAVENDER -> List.of("bioma_lavender_beekeeper", "bioma_lavender_windmill",
                    "bioma_lavender_garden", "bioma_lavender_bench");
            case ROSE_FIELDS -> List.of("bioma_rose_dye_stall", "bioma_rose_garden_ruin",
                    "bioma_rose_lantern_cache", "bioma_rose_well");
            default -> List.of();
        };
    }

    static List<SmpClearings.Site> extend(NaturalChunkGenerator generator, NaturalIslands.Island island,
                                           SmpPorts district, LevelHeightAccessor level, RandomState random,
                                           List<SmpClearings.Site> camp) {
        var order = new ArrayList<>(pool(district.id()));
        long salt = island.salt() ^ 0x53414c4d4f555241L;
        Collections.shuffle(order, new Random(salt));
        var sites = new ArrayList<>(camp);
        var heights = new SmpRouteHeights(generator, level, random);
        for (String name : order) {
            var site = find(island, district, heights, sites, camp, name, salt);
            if (site != null) sites.add(site);
            if (sites.size() == camp.size() + 3) break;
        }
        if (sites.size() < camp.size() + 3)
            com.mojang.logging.LogUtils.getLogger().warn(
                    "SMP {} occurrence {} fitted {} of 3 discoveries",
                    district.id(), island.salt(), sites.size() - camp.size());
        return List.copyOf(sites);
    }

    private static SmpClearings.Site find(NaturalIslands.Island island, SmpPorts district, SmpRouteHeights heights,
                                           List<SmpClearings.Site> sites, List<SmpClearings.Site> camp,
                                           String name, long salt) {
        var rng = new SplittableRandom(salt ^ name.hashCode());
        boolean marsh = district.id().equals(MARSH);
        int extent = (int) Math.ceil(island.radius() / 16);
        double maxInland = Math.min(island.radius() * .8, marsh ? 110 : district.habitat().shore() + 96);
        int firstTurn = rng.nextInt(4);
        if (SmpModels.coastal(name, firstTurn) == null) return null;
        for (int attempt = 0; attempt < 512; attempt++) {
            var chunk = new ChunkPos((island.x() >> 4) + rng.nextInt(-extent, extent + 1),
                    (island.z() >> 4) + rng.nextInt(-extent, extent + 1));
            int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
            double inland = island.interior(x, z);
            if (inland < (marsh ? 26 : 54) || inland > maxInland || SmpSalmoura.margin(island, x, z) < 28)
                continue;
            if (!camp.isEmpty()) {
                int campDistance = camp.getFirst().chunk().getChessboardDistance(chunk);
                // Leave the proven approach, stream and clearing around the camp alone.
                if (campDistance < 6 || campDistance > 19) continue;
            }
            if (district.id().equals(ROSE_FIELDS) && originalPostChunk(island, district, chunk)) continue;
            if (sites.stream().anyMatch(site -> site.chunk().getChessboardDistance(chunk) < 4)) continue;
            int y = heights.at(x, z);
            if (y < 64 || marsh && y > 87) continue;
            for (int yaw = 0; yaw < 4; yaw++) {
                int turn = (firstTurn + yaw) & 3;
                var model = SmpModels.coastal(name, turn);
                if (levelFootprint(heights, model, x, y, z))
                    return new SmpClearings.Site(name, chunk, y, turn);
            }
        }
        return null;
    }

    // Leave the existing regional rose_dyer and rose_bed candidate chunks available.
    private static boolean originalPostChunk(NaturalIslands.Island island, SmpPorts district, ChunkPos chunk) {
        int stride = district.habitat().stride();
        long pick = Mth.getSeed(Math.floorDiv(chunk.x, stride), 0, Math.floorDiv(chunk.z, stride)) ^ island.salt();
        return Math.floorMod(chunk.x, stride) == Math.floorMod(pick, stride)
                && Math.floorMod(chunk.z, stride) == Math.floorMod(pick >> 12, stride);
    }

    private static boolean levelFootprint(SmpRouteHeights heights, SmpModels.Model model, int x, int y, int z) {
        int width = model.width(), length = model.length();
        int west = x - width / 2, north = z - length / 2;
        var columns = new BitSet(width * length);
        for (var cell : model.cells())
            if (!cell.state().isAir()) columns.set(cell.z() * width + cell.x());
        int low = y, high = y;
        for (int n = columns.nextSetBit(0); n >= 0; n = columns.nextSetBit(n + 1)) {
            int ground = heights.at(west + n % width, north + n / width);
            if (ground < 64) return false;
            low = Math.min(low, ground);
            high = Math.max(high, ground);
            if (high - low > 1) return false;
        }
        return !columns.isEmpty();
    }
}
