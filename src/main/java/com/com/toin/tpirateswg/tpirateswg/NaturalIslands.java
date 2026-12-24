package com.com.toin.tpirateswg.tpirateswg;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

final class NaturalIslands {
    static final int CELL_SIZE = 1000;
    static final int EDIT_MARGIN = 32;
    static final int SEA_LEVEL = 63;
    static final int MIN_BUILD_Y = -64;
    static final int MAX_BUILD_Y = 319;

    private final long seed;
    private final boolean classic;
    final SmpAtlas.Chart chart;
    private final ThreadLocal<Neighborhood> lastNeighborhood = new ThreadLocal<>();
    private final ThreadLocal<ColumnOwner> lastColumn = ThreadLocal.withInitial(ColumnOwner::new);
    private final ThreadLocal<Island> lastCell = new ThreadLocal<>();
    private final LoadingCache<Long, Island> cells = CacheBuilder.newBuilder().maximumSize(512).build(
            CacheLoader.from(id -> create((int) (id >> 32), id.intValue())));

    long seed() { return seed; }

    NaturalIslands(long seed) {
        this(seed, false);
    }

    NaturalIslands(long seed, boolean classic) {
        this(seed, classic, null);
    }

    NaturalIslands(long seed, boolean classic, SmpAtlas atlas) {
        chart = atlas == null ? null : new SmpAtlas.Chart(atlas, seed);
        this.seed = seed;
        this.classic = classic;
    }

    int cellSize() {
        return classic ? IslandMath.CELL_SIZE : CELL_SIZE;
    }

    Island cellAt(int x, int z) {
        if (classic) return classicOwner(x, z);
        int cellX = Math.floorDiv(x, CELL_SIZE);
        int cellZ = Math.floorDiv(z, CELL_SIZE);
        var previous = lastCell.get();
        if (previous != null && previous.cellX == cellX && previous.cellZ == cellZ) return previous;
        var island = cell(cellX, cellZ);
        lastCell.set(island);
        return island;
    }

    private Island classicOwner(int x, int z) {
        var cached = lastColumn.get();
        int slot = (x & 31) << 5 | z & 31;
        if (cached.owner[slot] != null && cached.x[slot] == x && cached.z[slot] == z) return cached.owner[slot];
        int cellX = Math.floorDiv(x, IslandMath.CELL_SIZE);
        int cellZ = Math.floorDiv(z, IslandMath.CELL_SIZE);
        var neighborhood = lastNeighborhood.get();
        if (neighborhood == null || neighborhood.x != cellX || neighborhood.z != cellZ) {
            var nearby = new java.util.ArrayList<Island>(4);
            if (chart != null) nearby.addAll(chart.nearby(cellX,cellZ));
            else
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    var island = cell(cellX + dx, cellZ + dz);
                    if (island.occupied) nearby.add(island);
                }
            }
            neighborhood = new Neighborhood(cellX, cellZ, cell(cellX, cellZ), nearby.toArray(Island[]::new));
            lastNeighborhood.set(neighborhood);
        }
        Island owner = chart == null ? neighborhood.base : empty;
        double best = -120;
        for (var candidate : neighborhood.islands) {
            double distance = candidate.interior(x, z);
            if (distance > best) {
                best = distance;
                owner = candidate;
            }
        }
        cached.x[slot] = x;
        cached.z[slot] = z;
        cached.owner[slot] = owner;
        cached.inside[slot] = best > -120 ? best : owner.interior(x, z);
        return owner;
    }

    /** cellAt(x, z).interior(x, z), aproveitando a conta que achou o dono. */
    double interiorAt(int x, int z) {
        var owner = cellAt(x, z);
        if (!classic) return owner.interior(x, z);
        return lastColumn.get().inside[(x & 31) << 5 | z & 31];
    }

    private record Neighborhood(int x, int z, Island base, Island[] islands) {}
    private static final Island empty = new Island(0,0,0,0,2,false,0,0,1,1,0,0,0);

    /** As ultimas colunas pedidas: o relevo passa pelas 256 do chunk em cada altura. */
    private static final class ColumnOwner {
        final int[] x = new int[1024], z = new int[1024];
        final double[] inside = new double[1024];
        final Island[] owner = new Island[1024];
    }

    Island cell(int cellX, int cellZ) {
        return cells.getUnchecked(key(cellX, cellZ));
    }

    static long key(int cellX, int cellZ) {
        return ((long) cellX << 32) | (cellZ & 0xffffffffL);
    }

    int climate(int x, int z) {
        if (chart != null) return chart.regionAt(x, z);
        if (classic) {
            if (z < -13000) return 0;
            if (z < -2000) return 1;
            if (z <= 2000) return 2;
            return z <= 13000 ? 3 : 4;
        }
        double temperature = noise(seed ^ 88L, x / 2800.0, z / 2800.0);
        return Mth.clamp((int) ((temperature + 1.0) * 2.5), 0, 4);
    }

    static boolean editable(int x, int z) {
        return x >= EDIT_MARGIN && x < CELL_SIZE - EDIT_MARGIN
                && z >= EDIT_MARGIN && z < CELL_SIZE - EDIT_MARGIN;
    }

    private Island create(int cellX, int cellZ) {
        if (chart != null) {
            var site = chart.site(cellX, cellZ);
            return site == null ? empty : site.island();
        }
        long salt = mix(seed ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L));
        if (classic) {
            var island = IslandMath.getCachedIslandData(cellX, cellZ);
            return new Island(island.centerX, island.centerZ, cellX, cellZ,
                    climate(island.centerX, island.centerZ), island.isValid, salt, island.islandDiameter / 2.0,
                    1, 1, 0, 0, island.biomeSeed);
        }
        var random = new XoroshiroRandomSource(salt);
        int x = cellX * CELL_SIZE + 365 + random.nextInt(270);
        int z = cellZ * CELL_SIZE + 365 + random.nextInt(270);
        int climate = climate(x, z);
        double cluster = noise(seed ^ 18L, cellX / 3.4, cellZ / 3.4);
        boolean occupied = (cellX == 0 && cellZ == 0) || random.nextDouble() < .43 + cluster * .26;
        double radius = 172 + random.nextDouble() * 123;
        double scale = .67 + random.nextDouble() * .46;
        double angle = random.nextDouble() * Math.PI * 2;
        return new Island(x, z, cellX, cellZ, climate, occupied, salt, radius, scale,
                Math.cos(angle), Math.sin(angle), random.nextInt(Integer.MAX_VALUE), -1);
    }

    record Island(int x, int z, int cellX, int cellZ, int climate, boolean occupied, long salt, double radius,
                  double scale, double cos, double sin, int biomeIndex, double classicBiomeSeed) {
        int biomeIndex(int options) {
            return classicBiomeSeed >= 0 ? (int) (classicBiomeSeed * options) : biomeIndex % options;
        }

        double interior(int worldX, int worldZ) {
            if (!occupied) return -120;
            double dx = worldX - x;
            double dz = worldZ - z;
            if (classicBiomeSeed >= 0) {
                double reach = radius + 150;
                double squared = dx * dx + dz * dz;
                if (squared >= reach * reach) return -120;
                double distance = Math.sqrt(squared);
                if (biomeIndex < 0) return SmpTerrain.contour(biomeIndex, dx, dz, distance, radius, salt);
                double warp = 23 * noise(salt, dx / 83, dz / 83) + 9 * noise(salt ^ 47L, dx / 31, dz / 31);
                return radius - distance + warp * fade(Math.min(1, distance / radius));
            }
            if (Math.abs(dx) > 450 || Math.abs(dz) > 450) return -120;
            double u = dx * cos + dz * sin;
            double v = -dx * sin + dz * cos;
            double distance = Math.sqrt(u * u + v * v / (scale * scale));
            double warp = 53 * noise(salt, dx / 112, dz / 112)
                    + 23 * noise(salt ^ 47L, dx / 43, dz / 43)
                    + 8 * noise(salt ^ 3967L, dx / 14, dz / 14);
            int localX = Math.floorMod(worldX, CELL_SIZE);
            int localZ = Math.floorMod(worldZ, CELL_SIZE);
            int border = Math.min(Math.min(localX, CELL_SIZE - 1 - localX), Math.min(localZ, CELL_SIZE - 1 - localZ));
            return Math.min(radius - distance + warp, border - 60);
        }
    }

    static double noise(long seed, double x, double z) {
        int ix = Mth.floor(x);
        int iz = Mth.floor(z);
        double tx = fade(x - ix);
        double tz = fade(z - iz);
        return Mth.lerp(tz, Mth.lerp(tx, corner(seed, ix, iz), corner(seed, ix + 1, iz)),
                Mth.lerp(tx, corner(seed, ix, iz + 1), corner(seed, ix + 1, iz + 1)));
    }

    static double fade(double t) {
        return t * t * (3 - 2 * t);
    }

    private static double corner(long seed, int x, int z) {
        return (mix(seed ^ (x * 341873128712L) ^ (z * 132897987541L)) >>> 11) * 0x1.0p-52 - 1;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
}
