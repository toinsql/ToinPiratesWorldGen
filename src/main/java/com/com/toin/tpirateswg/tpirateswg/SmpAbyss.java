package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

import static com.com.toin.tpirateswg.tpirateswg.SmpSculpt.*;

/**
 * Reino dos Homens-Peixe: a ilha de verdade da Ilha dos Redemoinhos. Uma caverna gigante cheia d'água no mesmo Overworld,
 * longe de qualquer rota. Entra-se pelo vórtice e sai-se pelas colunas de bolhas.
 */
final class SmpAbyss {
    static final int X = 8, Z = 62008, R = 400, CEILING = 44;
    static final BlockPos ARRIVAL = new BlockPos(X, 8, Z + 250);
    static final List<ResourceLocation> SPECIES = Stream.of("minecraft:tropical_fish", "minecraft:pufferfish", "minecraft:dolphin", "minecraft:turtle",
            "hybrid_aquatic:clownfish", "hybrid_aquatic:surgeonfish", "hybrid_aquatic:lionfish", "hybrid_aquatic:seahorse", "hybrid_aquatic:moon_jellyfish", "hybrid_aquatic:manta_ray",
            "hybrid_aquatic:whale_shark", "hybrid_aquatic:hammerhead_shark", "hybrid_aquatic:octopus", "hybrid_aquatic:cuttlefish", "hybrid_aquatic:parrotfish", "hybrid_aquatic:stingray",
            "alexscaves:lanternfish", "alexscaves:sea_pig", "alexscaves:tripodfish").map(ResourceLocation::parse).toList();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState(), SLATE = Blocks.DEEPSLATE.defaultBlockState();
    private static final ConcurrentHashMap<Long, SmpSculpt> CITY = new ConcurrentHashMap<>();

    static boolean inside(SmpAtlas.Chart chart, int x, int z) {
        if (chart == null || chart.atlas.version() != 2) return false;
        return Math.hypot((x & ~15) + 8 - X, (z & ~15) + 8 - Z) < R + 48;
    }

    static int floor(SmpAtlas.Chart c, int x, int z) {
        double d = Math.hypot(x - X, z - Z);
        double h = -40 + 5 * NaturalIslands.noise(771, x / 60., z / 60.) + 2 * NaturalIslands.noise(772, x / 17., z / 17.);
        h += 11 * SmpRemake.fade((150 - d) / 70);
        h += 26 * SmpRemake.fade((NaturalIslands.noise(773, x / 54., z / 54.) - .3) / .3) * SmpRemake.fade((d - 170) / 50);
        return (int) Math.min(CEILING + 8, h + 110 * Math.pow(Math.max(0, (d - R + 90) / 90), 2));
    }

    static int ceiling(int x, int z) {
        double drop = Math.max(0, NaturalIslands.noise(774, x / 13., z / 13.) - .35) * 26;
        return (int) (CEILING - 5 + 4 * NaturalIslands.noise(775, x / 45., z / 45.) - drop);
    }

    private static BlockState at(SmpAtlas.Chart c, int x, int y, int z, int floor, int ceil, int min) {
        if (y == min) return Blocks.BEDROCK.defaultBlockState();
        if (y > CEILING + 9) return y < 63 ? WATER : Blocks.AIR.defaultBlockState();
        if (y > floor && y < ceil) return WATER;
        if (y == floor && y < ceil) {
            double n = NaturalIslands.noise(776, x / 21., z / 21.);
            return (n > .45 ? Blocks.TUBE_CORAL_BLOCK : n > .3 ? Blocks.FIRE_CORAL_BLOCK : n < -.5 ? Blocks.BRAIN_CORAL_BLOCK : n < -.36 ? Blocks.GRAVEL : roll(x, y, z) < 2 ? Blocks.SEA_LANTERN : Blocks.SAND).defaultBlockState();
        }
        if (y >= ceil && y < ceil + 2 && NaturalIslands.noise(777, x / 9., z / 9.) > .55) return Blocks.SEA_LANTERN.defaultBlockState();
        return y > floor - 4 && y < ceil ? Blocks.SANDSTONE.defaultBlockState() : roll(x, y, z) < 12 ? Blocks.PRISMARINE.defaultBlockState() : y < 0 ? SLATE : STONE;
    }

    static NoiseColumn column(SmpAtlas.Chart c, int x, int z, LevelHeightAccessor level) {
        var out = new BlockState[level.getHeight()];
        int f = floor(c, x, z), k = ceiling(x, z), min = level.getMinBuildHeight();
        for (int i = 0; i < out.length; i++) out[i] = at(c, x, min + i, z, f, k, min);
        return new NoiseColumn(min, out);
    }

    static void fill(NaturalBiomeSource src, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        int min = chunk.getMinBuildHeight();
        for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++) for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
            int f = floor(src.chart(), x, z), k = ceiling(x, z);
            for (int y = min; y < 63; y++) chunk.setBlockState(pos.set(x, y, z), at(src.chart(), x, y, z, f, k, min), false);
        }
        Heightmap.primeHeightmaps(chunk, java.util.EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
        city(src.chart()).draw(chunk);
    }

    static BlockPos exit(int i) {
        double a = i * Math.TAU / 6 + .5;
        return new BlockPos(X + (int) (205 * Math.cos(a)), 0, Z + (int) (205 * Math.sin(a)));
    }

    private static SmpSculpt city(SmpAtlas.Chart c) {
        return CITY.computeIfAbsent(1L, k -> {
            var m = new SmpSculpt(0xF15EL, (x, z) -> floor(c, x, z));
            build(m);
            return m;
        });
    }

    private static void build(SmpSculpt m) {
        var g = new SplittableRandom(4242);
        Paint gold = mix(Blocks.GOLD_BLOCK, 80, Blocks.RAW_GOLD_BLOCK, 20), wall = mix(Blocks.PRISMARINE_BRICKS, 62, Blocks.PRISMARINE, 26, Blocks.SEA_LANTERN, 12);
        int y = -28;
        // Palácio Ryugu: três pavimentos circulares com telhados de coral em aba.
        for (int k = 0; k < 4; k++) {
            int r = 34 - k * 8, h = y + 2 + k * 13;
            m.disc(X, h, Z, 0, r + 4, mix(Blocks.DARK_PRISMARINE, 70, Blocks.PRISMARINE_BRICKS, 30));
            for (int v = 1; v < 9; v++) { int vv = v; m.disc(X, h + v, Z, r - 1.6, r, (a, b, c, d, t) -> { double q = Math.atan2(c - Z, a - X) * 8 / Math.PI; return Math.abs(q - Math.rint(q)) > .3 && vv > 1 && vv < 7 ? Blocks.WATER.defaultBlockState() : wall.at(a, b, c, d, t); }); }
            for (int v = 0; v < 4; v++) m.disc(X, h + 9 + v, Z, Math.max(0, r - 6 - v), r + 7 - v * 2.2 + (v == 0 ? 1 : 0), v == 0 ? gold : mix(Blocks.FIRE_CORAL_BLOCK, 60, Blocks.BUBBLE_CORAL_BLOCK, 40));
            for (int i = 0; i < 12; i++) { double a = i * Math.TAU / 12; m.set(X + (int) ((r + 7) * Math.cos(a)), h + 10, Z + (int) ((r + 7) * Math.sin(a)), Blocks.SEA_LANTERN); }
        }
        m.path(0, gold, new double[]{X, y + 50, Z, 3}, new double[]{X, y + 62, Z, 1}, new double[]{X, y + 68, Z, .6});
        m.loot = "minecraft:chests/buried_treasure";
        for (int i = -1; i <= 1; i++) m.set(X + i * 3, y + 3, Z - 20, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        for (int z = 30; z < 240; z++) for (int e = -5; e <= 5; e++) { int f = m.ground.applyAsInt(X + e, Z + z); m.set(X + e, f, Z + z, Math.abs(e) == 5 ? Blocks.DARK_PRISMARINE : roll(e, 0, z) < 6 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE_BRICKS); if (Math.abs(e) == 5 && z % 18 == 0) { for (int v = 1; v < 10; v++) m.set(X + e, f + v, Z + z, Blocks.QUARTZ_PILLAR); m.set(X + e, f + 10, Z + z, Blocks.SEA_LANTERN); } }
        // Portão de concha.
        for (int i = 0; i < 60; i++) { double a = i * Math.PI / 59; m.ball(X + 22 * Math.cos(a), m.ground.applyAsInt(X, Z + 150) + 26 * Math.sin(a), Z + 150, 3, 3, 3, 0, i % 6 == 0 ? solid(Blocks.PEARLESCENT_FROGLIGHT) : mix(Blocks.BRAIN_CORAL_BLOCK, 60, Blocks.PINK_CONCRETE, 40)); }
        // Casas-concha dos homens-peixe: domos abertos, cada uma com cor, altura e uso próprios.
        Block[] coral = {Blocks.TUBE_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK, Blocks.FIRE_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK};
        Block[] use = {Blocks.SMITHING_TABLE, Blocks.LOOM, Blocks.CARTOGRAPHY_TABLE, Blocks.STONECUTTER, Blocks.LODESTONE, Blocks.BOOKSHELF};
        for (int i = 0; i < 46; i++) {
            double a = i * 2.39996, d = 68 + 15 * Math.sqrt(i * 2.2);
            int x = X + (int) (d * Math.cos(a)), z = Z + (int) (d * Math.sin(a));
            if (Math.abs(x - X) < 16 && z > Z) continue;
            int f = m.ground.applyAsInt(x, z);
            double r = g.nextDouble(6, 10.5), h = r * g.nextDouble(.9, 1.7);
            var skin = coral[i % 5];
            double door = Math.atan2(Z - z, X - x);
            m.ball(x, f + 1, z, r, h, r, .05, (u, v, w, q, t) -> v <= f ? (v == f ? Blocks.DARK_PRISMARINE.defaultBlockState() : null) : q > .24 ? WATER
                    : v < f + 5 && Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(w - z, u - x) - door))) < 24 ? WATER
                    : (roll(u, v, w) < 5 ? Blocks.SEA_LANTERN : Math.floorMod(v - f, 5) == 0 ? Blocks.SMOOTH_QUARTZ : skin).defaultBlockState());
            m.set(x, f + 1, z, use[i % 6]);
            if (i % 4 == 0) m.set(x + 1, f + 1, z + 1, Blocks.BARREL);
            m.set(x - 1, f + 1, z, Blocks.SEA_LANTERN);
            String who = i % 6 == 0 ? "alexscaves:deep_one_knight" : i % 6 == 3 ? "alexscaves:deep_one_mage" : "alexscaves:deep_one";
            m.mob(x + (int) (Math.cos(door) * (r + 3)), f + 2, z + (int) (Math.sin(door) * (r + 3)), who + "|minecraft:dolphin", i % 6 == 0 ? "Guarda Tritão" : i % 6 == 3 ? "Sábio das Marés" : "Homem-Peixe", 0, 0, 0, null);
        }
        // Grandes nadadores.
        String[] big = {"hybrid_aquatic:whale_shark", "hybrid_aquatic:manta_ray", "hybrid_aquatic:orca", "hybrid_aquatic:hammerhead_shark", "hybrid_aquatic:manatee", "hybrid_aquatic:giant_squid", "hybrid_aquatic:oarfish", "hybrid_aquatic:ocean_sunfish"};
        for (int i = 0; i < 32; i++) { double a = i * 2.39996 + 1, d = 60 + i * 7.5; m.mob(X + (int) (d * Math.cos(a)), 2 + i % 4 * 6, Z + (int) (d * Math.sin(a)), big[i % 8] + "|minecraft:dolphin", null, 0, 0, 0, null); }
        // Corais-árvore e algas gigantes.
        m.scatter(26, 22, (t, x, z, r) -> {
            double d = Math.hypot(x - X, z - Z);
            if (d > R - 70 || d < 52 || Math.abs(x - X) < 13 && z > Z) return;
            int f = t.ground.applyAsInt(x, z);
            var c = coral[r.nextInt(5)];
            if (r.nextInt(3) == 0) {
                double h = r.nextDouble(24, 56), s = r.nextDouble(6);
                for (int v = 0; v < h; v++) { int u = (int) Math.round(x + 2.5 * Math.sin(v / 6. + s)), w = (int) Math.round(z + 2.5 * Math.cos(v / 7. + s)); if (f + v > CEILING - 12) break; t.set(u, f + v, w, Blocks.DRIED_KELP_BLOCK); if (v % 3 == 0) for (int e = 1; e < 4; e++) t.set(u + (v % 2 == 0 ? e : -e), f + v + e / 2, w, Blocks.MOSS_BLOCK); }
            } else for (int i = 0; i < 6; i++) {
                double a = i * 1.05 + r.nextDouble(.6), h = r.nextDouble(9, 20), l = h * .55;
                t.path(.1, mix(c, 92, Blocks.SEA_LANTERN, 8), new double[]{x, f - 1, z, 1.9}, new double[]{x + l * .35 * Math.cos(a), f + h * .55, z + l * .35 * Math.sin(a), 1.4}, new double[]{x + l * Math.cos(a), f + h, z + l * Math.sin(a), 1});
            }
        });
        // Saídas: colunas de bolhas dentro de um anel de pedra-do-mar.
        for (int i = 0; i < 6; i++) {
            var e = exit(i);
            int f = m.ground.applyAsInt(e.getX(), e.getZ());
            m.disc(e.getX(), f, e.getZ(), 0, 4.4, solid(Blocks.SOUL_SAND));
            m.disc(e.getX(), f + 1, e.getZ(), 4.5, 6.4, wall);
            for (int v = f + 1; v < ceiling(e.getX(), e.getZ()); v++) m.disc(e.getX(), v, e.getZ(), 0, 4.4, (a, b, c, d, t) -> Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BlockStateProperties.DRAG, false));
            for (int q = 0; q < 6; q++) { double a = q * Math.TAU / 6; for (int v = 2; v < 14; v++) m.set(e.getX() + (int) Math.round(6 * Math.cos(a)), f + v, e.getZ() + (int) Math.round(6 * Math.sin(a)), v == 13 ? Blocks.SEA_LANTERN : Blocks.QUARTZ_PILLAR); }
        }
    }

    static void populate(ServerLevel level, ChunkPos cp) {
        var m = CITY.get(1L);
        if (m == null) return;
        var list = new ArrayList<SmpSculpt.Mob>();
        m.collectMobs(cp, list);
        SmpRemake.spawn(level, cp, list);
    }
}
