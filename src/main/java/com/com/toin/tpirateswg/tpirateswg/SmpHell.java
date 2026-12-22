package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Relevo 3D do Inferno (atlas v2), no formato do Nether: mar de lava, chão com cavernas, colunas e arcos, teto
 * fechado por bedrock. Divisas dos anéis são fossos circulares de lava; uma muralha fecha a borda externa.
 *
 * <p>{@link SmpTerrain#column} continua dando o perfil 2D (rio, Núcleo, agulha, calha e a altura média de cada anel).
 * Aqui esse perfil vira densidade 3D, amostrada numa malha de 4 blocos alinhada ao mundo.
 */
final class SmpHell {
    /** Diferença entre o mar de lava daqui (Y 62) e o do Nether (Y 31): estruturas de altura fixa sobem isto. */
    static final int NETHER_SHIFT = 31;
    static final int CEILING = 152;
    static final int ROOF_TOP = 196;
    /** Meia-largura do fosso de lava entre dois anéis. */
    static final int MOAT = 40;
    private static final int STEP = 4;
    private static final Block AIR = Blocks.AIR, LAVA = Blocks.LAVA;

    private SmpHell() {}

    // ------------------------------------------------------------------ ruído

    private record Noises(NormalNoise shape, NormalNoise caveA, NormalNoise caveB) {}
    private static final Map<Long, Noises> NOISES = new ConcurrentHashMap<>();

    private static Noises noises(SmpAtlas.Chart c) {
        long salt = c.hellEntryX * 341873128712L ^ c.hellEntryZ * 132897987541L;
        return NOISES.computeIfAbsent(salt, s -> new Noises(
                NormalNoise.create(new XoroshiroRandomSource(s ^ 0x48454C31L), -6, 1, 1, .5),
                NormalNoise.create(new XoroshiroRandomSource(s ^ 0x48454C32L), -6, 1, .5),
                NormalNoise.create(new XoroshiroRandomSource(s ^ 0x48454C33L), -6, 1, .5)));
    }

    // ------------------------------------------------------------------ perfil por coluna

    /** {@code wild}: quanto o ruído 3D mexe na coluna (0 no rio, na calha e na arena). */
    record Profile(SmpTerrain.Column col, double wild, double ceiling, int roofTop) {
        boolean open() { return roofTop < 0; }
    }

    static boolean active(NaturalBiomeSource src, int x) {
        var chart = src.chart();
        return chart != null && chart.atlas.version() == 2 && chart.atlas.realm(x) == SmpAtlas.HELL;
    }

    static double fromCore(SmpAtlas.Chart c, double x, double z) {
        return Math.hypot(x - c.hellCoreX, z - c.hellCoreZ);
    }

    /** Distância até a divisa de anéis mais próxima (1.000, 2.000, 3.000 e 4.000 blocos do Núcleo). */
    static double fromDivide(double dist) {
        double k = Math.clamp(Math.rint(dist / SmpAtlas.HELL_RING), 1, 4);
        return Math.abs(dist - k * SmpAtlas.HELL_RING);
    }

    static Profile profile(NaturalBiomeSource src, int x, int z) {
        var c = src.chart();
        var col = SmpTerrain.column(src, x, z);
        double dist = fromCore(c, x, z);
        if (dist > SmpAtlas.HELL_RADIUS + 170) return new Profile(col, 0, 0, -1);

        long salt = SmpVolcanoGate.salt(c);
        double macro = NaturalIslands.noise(salt ^ 0x524F4FL, x / 170.0, z / 170.0);
        double detail = NaturalIslands.noise(salt ^ 0x46L, x / 41.0, z / 41.0);
        double ceiling = CEILING + 11 * macro + 5 * detail;
        double wild = 1;

        // Rio de Lava: canal e margens desobstruídos; o teto continua por cima.
        if (z >= c.hellCoreZ + 165 && z <= SmpVolcanoGate.riverStartZ(c) + 40)
            wild = Math.min(wild, (Math.abs(x - c.hellCoreX) - SmpAtlas.HELL_RIVER_HALF_WIDTH - 60) / 70.0);
        // Núcleo: salão alto e limpo em volta da arena.
        if (dist < 620) {
            ceiling += 62 * NaturalIslands.fade(Math.clamp((560 - dist) / 260, 0, 1));
            wild = Math.min(wild, (dist - 330) / 170);
        }
        // Fossos entre os anéis: lava aberta de margem a margem.
        wild = Math.min(wild, (fromDivide(dist) - MOAT - 14) / 60);
        // Muralha externa.
        wild = Math.min(wild, 1 - .6 * Math.clamp((dist - SmpAtlas.HELL_RADIUS) / 60, 0, 1));

        // Garganta: a calha desce dentro de uma caverna alta, sempre sob rocha, até furar o teto do anel.
        double dx = x - c.hellEntryX;
        var top = SmpVolcanoGate.b1(c);
        var foot = SmpVolcanoGate.b2(c);
        if (Math.abs(dx) < 90 && z >= foot.z - 40 && z <= top.z + 60) {
            double over = z > top.z ? (z - top.z) / 60 : 0;
            double side = dx * (1 + .16 * detail);
            double dome = 1 - side * side / (78.0 * 78) - over * over;
            if (dome > 0) ceiling = Math.max(ceiling, SmpVolcanoGate.chuteY(c, z) + 42 * Math.sqrt(dome) + 2 * detail);
            wild = Math.min(wild, (Math.abs(dx) - 40) / 40);
        }
        int roof = (int) Math.min(312, Math.max(ROOF_TOP, Math.max(ceiling + 20, col.top() + 4)));
        return new Profile(col, Math.clamp(wild, 0, 1), Math.min(ceiling, 288), roof);
    }

    // ------------------------------------------------------------------ densidade

    /** Malha de ruído cobrindo um retângulo; interpolada em blocos, igual em chunks vizinhos. */
    private static final class Field {
        final int x0, z0, nx, nz, y0, ny;
        final float[] shape, tunnel;

        Field(Noises n, int minX, int minZ, int maxX, int maxZ, int minY, int maxY) {
            x0 = Math.floorDiv(minX, STEP);
            z0 = Math.floorDiv(minZ, STEP);
            y0 = Math.floorDiv(minY, STEP);
            nx = Math.floorDiv(maxX, STEP) - x0 + 2;
            nz = Math.floorDiv(maxZ, STEP) - z0 + 2;
            ny = Math.floorDiv(maxY, STEP) - y0 + 2;
            shape = new float[nx * nz * ny];
            tunnel = new float[nx * nz * ny];
            int i = 0;
            for (int a = 0; a < nx; a++) for (int b = 0; b < nz; b++) for (int k = 0; k < ny; k++, i++) {
                double x = (x0 + a) * STEP, y = (y0 + k) * STEP, z = (z0 + b) * STEP;
                shape[i] = (float) n.shape.getValue(x, y * 1.7, z);
                tunnel[i] = (float) Math.max(Math.abs(n.caveA.getValue(x, y * 1.5, z)), Math.abs(n.caveB.getValue(x, y * 1.5, z)));
            }
        }

        double at(float[] f, int x, int y, int z) {
            int a = Math.floorDiv(x, STEP) - x0, b = Math.floorDiv(z, STEP) - z0, k = Math.floorDiv(y, STEP) - y0;
            double u = Math.floorMod(x, STEP) / (double) STEP, v = Math.floorMod(z, STEP) / (double) STEP, w = Math.floorMod(y, STEP) / (double) STEP;
            int p = (a * nz + b) * ny + k, dz = ny, dx = nz * ny;
            double lo = lerp(lerp(f[p], f[p + dx], u), lerp(f[p + dz], f[p + dz + dx], u), v);
            double hi = lerp(lerp(f[p + 1], f[p + 1 + dx], u), lerp(f[p + 1 + dz], f[p + 1 + dz + dx], u), v);
            return lo + (hi - lo) * w;
        }

        private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    }

    /** Uma peça de estrutura que pede chão sob ela e vão livre onde fica (beard do Minecraft). */
    private record Pad(BoundingBox box, int ground, boolean bury) {
        double at(int x, int y, int z) {
            int dx = Math.max(0, Math.max(box.minX() - x, x - box.maxX()));
            int dz = Math.max(0, Math.max(box.minZ() - z, z - box.maxZ()));
            double h = Math.sqrt(dx * dx + dz * dz);
            if (h >= 11) return 0;
            double near = 1 - h / 11;
            if (bury) {
                int dy = Math.max(0, Math.max(box.minY() - y, y - box.maxY()));
                double d = Math.sqrt(h * h + dy * dy);
                return d < 7 ? 2.2 * (1 - d / 7) : 0;
            }
            if (y < ground) return y >= ground - 14 ? 2.6 * near * (1 - (ground - 1 - y) / 16.0) : 0;
            return y <= box.maxY() + 3 ? -3.2 * near * near : 0;
        }
    }

    private static List<Pad> pads(NaturalBiomeSource src, SmpSkyHell models, StructureManager structures, ChunkAccess chunk) {
        var list = new ArrayList<Pad>();
        if (fromCore(src.chart(), chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ()) > SmpAtlas.HELL_RING)
            for (var p : models.hellNear(src, chunk.getPos())) list.add(new Pad(SmpSkyHell.box(p), p.site().y(), false));
        for (var start : structures.startsForStructure(chunk.getPos(), s -> s.terrainAdaptation() != TerrainAdjustment.NONE)) {
            var kind = start.getStructure().terrainAdaptation();
            for (var piece : start.getPieces()) {
                if (!piece.isCloseToChunk(chunk.getPos(), 12)) continue;
                int delta = piece instanceof PoolElementStructurePiece pool ? pool.getGroundLevelDelta() : 0;
                list.add(new Pad(piece.getBoundingBox(), piece.getBoundingBox().minY() + delta,
                        kind == TerrainAdjustment.BURY || kind == TerrainAdjustment.ENCAPSULATE));
            }
        }
        return list;
    }

    private static boolean solid(Profile p, Field f, List<Pad> pads, int x, int y, int z) {
        var col = p.col;
        if (y <= -60) return true;
        if (y >= p.roofTop - 5) return true;
        double noise = f.at(f.shape, x, y, z);
        double floor;
        if (p.wild <= 0) {
            floor = y <= col.top() ? 2 : -1;
        } else {
            floor = Math.clamp((col.top() + .5 - y) / 15.0, -.74, .8) + 2.5 * p.wild * noise;
            // Margem selada: nenhuma caverna abre para o mar de lava pelo lado.
            if (y >= 28 && y <= (col.top() >= 63 ? 65 : col.top())) floor += 1.6 * Math.min(1, (y - 28) / 10.0) * Math.clamp((86 - col.top()) / 14.0, 0, 1) ;
            if (y > -50 && (y < 34 || y > 66 || col.top() > 84) && floor < 2.2 && f.at(f.tunnel, x, y, z) < .085 * p.wild * (y < 34 ? Math.min(1, (36 - y) / 8.0) : 1)) floor = -1;
        }
        double roof = Math.clamp((y - p.ceiling) / 13.0, -.74, 1.0) + 1.9 * Math.max(.3, p.wild) * noise;
        if (y < 104) roof = -1;
        if (y > p.roofTop - 12) roof += 1;
        double d = Math.max(floor, roof);
        for (var pad : pads) d += pad.at(x, y, z);
        return d > 0;
    }

    /** Coluna pronta, de {@code minY} para cima. */
    private static Block[] build(Profile p, Field f, List<Pad> pads, int x, int z, int minY, int height) {
        var out = new Block[height];
        var col = p.col;
        if (p.open()) {
            for (int i = 0; i < height; i++) out[i] = col.state(minY + i);
            return out;
        }
        int depth = 99;
        boolean seen = false;
        for (int i = height - 1; i >= 0; i--) {
            int y = minY + i;
            if (y > p.roofTop) { out[i] = AIR; continue; }
            if (y == -64 || y >= p.roofTop - 1 || y > p.roofTop - 5 && (Math.floorMod(x * 7349 ^ z * 9151 ^ y * 337, 5) > p.roofTop - 1 - y)) {
                out[i] = Blocks.BEDROCK;
                seen = false;
                continue;
            }
            if (p.wild <= 0 && y <= col.top()) { // rio, calha, arena e quedas de lava: exatamente o perfil 2D
                out[i] = col.state(y);
                continue;
            }
            if (!solid(p, f, pads, x, y, z)) {
                seen = true;
                depth = 0;
                out[i] = y < 63 && (col.top() < 63 && y >= 34 || y < -44) ? LAVA : AIR;
                continue;
            }
            // Chão visível: a face e o subsolo do bioma; teto e miolo: a rocha do anel.
            Block face = null;
            if (seen && y >= 62 && y < p.ceiling + 6) {
                if (depth == 0) face = col.surface();
                else if (depth <= 3 && col.lining() != null) face = col.lining();
            }
            depth++;
            out[i] = face != null && face != LAVA ? face : col.core() == LAVA ? Blocks.BASALT : col.core();
        }
        return out;
    }

    // ------------------------------------------------------------------ geração e consultas

    static void fill(NaturalBiomeSource src, SmpSkyHell models, StructureManager structures, ChunkAccess chunk) {
        var cp = chunk.getPos();
        int minY = chunk.getMinBuildHeight(), height = chunk.getHeight();
        var pads = pads(src, models, structures, chunk);
        var field = new Field(noises(src.chart()), cp.getMinBlockX(), cp.getMinBlockZ(), cp.getMaxBlockX(), cp.getMaxBlockZ(), minY, 315);
        var pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 16; i++) for (int k = 0; k < 16; k++) {
            int x = cp.getBlockX(i), z = cp.getBlockZ(k);
            var states = build(profile(src, x, z), field, pads, x, z, minY, height);
            for (int y = 0; y < height; y++)
                if (states[y] != AIR) chunk.setBlockState(pos.set(x, minY + y, z), states[y].defaultBlockState(), false);
        }
        Heightmap.primeHeightmaps(chunk, java.util.EnumSet.of(
                Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG,
                Heightmap.Types.WORLD_SURFACE, Heightmap.Types.OCEAN_FLOOR,
                Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES));
    }

    static Block[] blocks(NaturalBiomeSource src, int x, int z, int minY, int height) {
        return build(profile(src, x, z), new Field(noises(src.chart()), x, z, x, z, minY, 315), List.of(), x, z, minY, height);
    }

    static NoiseColumn column(NaturalBiomeSource src, int x, int z, LevelHeightAccessor level) {
        var blocks = blocks(src, x, z, level.getMinBuildHeight(), level.getHeight());
        var states = new BlockState[blocks.length];
        for (int i = 0; i < states.length; i++) states[i] = blocks[i].defaultBlockState();
        return new NoiseColumn(level.getMinBuildHeight(), states);
    }

    /** Y do bloco de chão onde se anda (sob o teto), o mais perto possível da altura média do anel. */
    static int floor(NaturalBiomeSource src, int x, int z) {
        int minY = -64, average = SmpTerrain.column(src, x, z).top();
        var b = blocks(src, x, z, minY, 384);
        int best = Math.min(average, 62);
        double cost = 1e9;
        for (int y = 40; y < CEILING - 8; y++) {
            if (b[y - minY] == AIR || b[y - minY] == LAVA) continue;
            boolean clear = true;
            for (int k = 1; k <= 7 && clear; k++) clear = b[y + k - minY] == AIR;
            if (clear && Math.abs(y - average) < cost) { cost = Math.abs(y - average); best = y; }
        }
        return best;
    }

    /** Câmera de QA para uma estrutura: o ponto ao redor com mais vão livre até ela. {x,y,z, alvo x,y,z}. */
    static double[] facing(NaturalBiomeSource src, BoundingBox box) {
        var c = box.getCenter();
        double reach = Math.max(box.getXSpan(), box.getZSpan()) * .5, bestScore = -1;
        double[] best = null;
        for (int a = 0; a < 24; a++) for (double up = 6; up <= 46; up += 10) for (double out = 24; out <= 60; out += 18) {
            double ux = Math.cos(a * Math.PI / 12), uz = Math.sin(a * Math.PI / 12), d = reach + out;
            double y = c.getY() + up, free = 0;
            for (double t = d; t >= 0; t -= 4) {
                double ly = c.getY() + up * t / d;
                if (blocks(src, (int) (c.getX() + ux * t), (int) (c.getZ() + uz * t), -64, 384)[(int) ly + 64] != AIR) break;
                free += 4;
            }
            double score = free / d - out / 400 - Math.abs(up - 26) / 200;
            if (score > bestScore) { bestScore = score; best = new double[]{c.getX() + ux * d, y, c.getZ() + uz * d, c.getX(), c.getY(), c.getZ()}; }
        }
        return best;
    }

    /** Câmera de QA: num raio de 90 blocos, o ponto e o rumo com a vista livre mais longa. {x,y,z, alvo x,y,z}. */
    static double[] vista(NaturalBiomeSource src, int x, int z, int eye) {
        double[] best = {x + .5, 90, z + .5, x + 60.5, 80, z + .5};
        int far = -1;
        for (int px = x - 90; px <= x + 90; px += 45) for (int pz = z - 90; pz <= z + 90; pz += 45) {
            int y = floor(src, px, pz) + 1;
            if (y < 64 || blocks(src, px, pz, -64, 384)[y + eye + 65] != AIR) continue;
            for (int a = 0; a < 12; a++) {
                double ux = Math.cos(a * Math.PI / 6), uz = Math.sin(a * Math.PI / 6);
                int d = 0;
                for (; d < 144; d += 8) {
                    int at = (int) Math.round(y + eye - d * .06);
                    if (blocks(src, (int) (px + ux * (d + 8)), (int) (pz + uz * (d + 8)), -64, 384)[at + 64] != AIR) break;
                }
                if (d > far) { far = d; best = new double[]{px + .5, y + eye, pz + .5, px + ux * 100, y + eye - 12, pz + uz * 100}; }
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ acabamento

    /** Pedra luminosa e vinhas no teto: as features do Nether sorteiam em 128 blocos; aqui o mundo tem 384. */
    static void ceiling(NaturalBiomeSource src, WorldGenLevel level, NaturalChunkGenerator gen, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var c = src.chart();
        double dist = fromCore(c, cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        if (dist > SmpAtlas.HELL_RADIUS + 60) return;
        var random = new XoroshiroRandomSource(SmpVolcanoGate.salt(c) ^ cp.toLong() * 0x9E3779B97F4A7C15L);
        int region = c.regionAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < 5; n++) {
            pos.set(cp.getMinBlockX() + random.nextInt(16), 0, cp.getMinBlockZ() + random.nextInt(16));
            int y = 90 + random.nextInt(60);
            while (y < 290 && level.getBlockState(pos.setY(y)).isAir()) y++;
            if (y >= 290 || !level.getBlockState(pos.setY(y)).isSolid()) continue;
            var under = new BlockPos(pos.getX(), y - 1, pos.getZ());
            if (!level.getBlockState(under).isAir() || n > 3 && random.nextInt(3) > 0) continue;
            Feature<NoneFeatureConfiguration> what = region == 8 && n < 3 ? Feature.WEEPING_VINES : Feature.GLOWSTONE_BLOB;
            if (what == Feature.GLOWSTONE_BLOB) glow(level, chunk, under, random);
            else what.place(NoneFeatureConfiguration.INSTANCE, level, gen, random, under);
        }
    }

    /** Cacho de pedra luminosa pendurado, em qualquer rocha (a feature do Nether só aceita três blocos de teto). */
    private static void glow(WorldGenLevel level, ChunkAccess chunk, BlockPos root, XoroshiroRandomSource random) {
        var glow = Blocks.GLOWSTONE.defaultBlockState();
        level.setBlock(root, glow, 2);
        for (int i = 90 + random.nextInt(330); i > 0; i--) {
            var at = root.offset(random.nextInt(7) - random.nextInt(7), -random.nextInt(10), random.nextInt(7) - random.nextInt(7));
            if (!level.isEmptyBlock(at)) continue;
            int touching = 0;
            for (var dir : net.minecraft.core.Direction.values())
                if (level.getBlockState(at.relative(dir)).is(Blocks.GLOWSTONE) && ++touching > 1) break;
            if (touching == 1) level.setBlock(at, glow, 2);
        }
    }
}
