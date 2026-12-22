package com.com.toin.tpirateswg.tpirateswg;

import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

import static com.com.toin.tpirateswg.tpirateswg.SmpSculpt.*;

/**
 * Far Islands: ruído 3D esticado num eixo só, como as Far Lands de verdade. Lajes empilhadas até o alto, túneis que
 * atravessam tudo, biomas trocados a cada poucos passos, blocos errados e placas que jogam o jogador para outro pedaço.
 */
final class SmpFarLands {
    static final int R = 560, PADS = 12, ARENA_Y = 292;
    private static final Block[][] BIOMES = {
            {Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE}, {Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE}, {Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE}, {Blocks.SAND, Blocks.SANDSTONE, Blocks.SANDSTONE},
            {Blocks.RED_SAND, Blocks.ORANGE_TERRACOTTA, Blocks.TERRACOTTA}, {Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.STONE}, {Blocks.MYCELIUM, Blocks.DIRT, Blocks.STONE},
            {Blocks.CRIMSON_NYLIUM, Blocks.NETHERRACK, Blocks.NETHERRACK}, {Blocks.END_STONE, Blocks.END_STONE, Blocks.END_STONE}, {Blocks.MOSS_BLOCK, Blocks.ROOTED_DIRT, Blocks.DEEPSLATE},
            {Blocks.PODZOL, Blocks.COARSE_DIRT, Blocks.STONE}, {Blocks.SCULK, Blocks.DEEPSLATE, Blocks.DEEPSLATE}, {Blocks.WARPED_NYLIUM, Blocks.NETHERRACK, Blocks.BLACKSTONE}};
    private static final Block[] WRONG = {Blocks.OAK_PLANKS, Blocks.BRICKS, Blocks.GLASS, Blocks.BOOKSHELF, Blocks.PUMPKIN, Blocks.MELON, Blocks.SPONGE, Blocks.TNT, Blocks.CRAFTING_TABLE, Blocks.DIAMOND_ORE,
            Blocks.MAGENTA_GLAZED_TERRACOTTA, Blocks.LAPIS_BLOCK, Blocks.IRON_BLOCK, Blocks.PINK_WOOL, Blocks.GLOWSTONE, Blocks.HAY_BLOCK, Blocks.PURPUR_BLOCK, Blocks.SLIME_BLOCK};

    private static double n(long salt, int k, double a, double b) { return NaturalIslands.noise(salt ^ (k * 6151L), a, b); }

    /** Densidade positiva = sólido. O eixo x quase não muda: é isso que cria os túneis compridos. */
    private static double density(SmpRemake.Site s, double x, double y, double z) {
        double dx = x - s.x(), dz = z - s.z(), d = Math.hypot(dx, dz);
        long k = s.salt();
        double slab = n(k, 1, z / 38, y / 21) + .55 * n(k, 2, z / 17 + 40, y / 12) + .42 * n(k, 3, x / 150, y / 26) + .3 * n(k, 4, x / 58, z / 90);
        double wall = R - 26 + 30 * n(k, 5, dz / 64, dx / 64) - d;
        double low = Math.clamp((92 - y) / 46, 0, 1) * .95, high = Math.clamp((y - 214) / 90, 0, 1.6);
        // Canto do fim: um maciço que chega até a arena.
        double end = 1 - Math.hypot(dx - 400, dz) / 74;
        double tower = end > 0 && y < ARENA_Y ? .35 * end : 0;
        return slab + low - high + tower + Math.min(0, wall / 34) - .02;
    }

    static void fill(SmpRemake.Site s, ChunkAccess chunk) {
        var cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        if (Math.hypot(cp.getMiddleBlockX() - s.x(), cp.getMiddleBlockZ() - s.z()) > R + 50) return;
        int cy = 45, y0 = 20, step = 6;
        var g = new double[5][5][cy + 1];
        for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) for (int k = 0; k <= cy; k++) g[i][j][k] = density(s, x0 + i * 4, y0 + k * step, z0 + j * 4);
        var p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 16; i++) for (int j = 0; j < 16; j++) {
            int x = x0 + i, z = z0 + j, depth = 0;
            for (int y = y0 + cy * step - 1; y >= y0; y--) {
                int a = i >> 2, b = j >> 2, c = (y - y0) / step;
                double u = (i & 3) / 4., w = (j & 3) / 4., t = (y - y0) % step / (double) step;
                double v = Mth.lerp3(u, w, t, g[a][b][c], g[a + 1][b][c], g[a][b + 1][c], g[a + 1][b + 1][c], g[a][b][c + 1], g[a + 1][b][c + 1], g[a][b + 1][c + 1], g[a + 1][b + 1][c + 1]);
                // Cubos inteiros deslocados: pedaços de chunk "errados".
                long cube = Mth.getSeed(x >> 4, y >> 4, z >> 4) ^ s.salt();
                int roll = (int) Math.floorMod(cube >> 14, 100L);
                boolean solid = roll < 2 && y > 80 && y < 250 && Math.hypot(x - s.x(), z - s.z()) < R - 40 || roll != 99 && v > 0;
                if (!solid) { depth = 0; continue; }
                chunk.setBlockState(p.set(x, y, z), block(s, x, y, z, depth++), false);
            }
        }
    }

    private static BlockState block(SmpRemake.Site s, int x, int y, int z, int depth) {
        // Palheta por célula com divisas retas, como erro de geração.
        long cell = Mth.getSeed(Math.floorDiv(x, 40), Math.floorDiv(y, 29), Math.floorDiv(z, 33)) ^ s.salt() * 31;
        var b = BIOMES[(int) Math.floorMod(cell >> 12, (long) BIOMES.length)];
        int q = roll(x, y, z);
        long patch = Mth.getSeed(x >> 2, y >> 2, z >> 2);
        if (Math.floorMod(patch >> 15, 260L) == 0) return WRONG[(int) Math.floorMod(patch >> 23, (long) WRONG.length)].defaultBlockState();
        if (depth == 0) return b[0].defaultBlockState();
        if (depth < 4) return b[1].defaultBlockState();
        if (q == 0) return Blocks.IRON_ORE.defaultBlockState();
        if (q == 1) return Blocks.COAL_ORE.defaultBlockState();
        return b[2].defaultBlockState();
    }

    /** Placas de teletransporte: cada uma fica mais perto do fim e mais alta; a última leva à arena. */
    static BlockPos pad(NaturalIslands.Island i, int n) {
        var g = new SplittableRandom(i.salt() ^ (n * 99991L));
        double t = n / (double) (PADS - 1);
        int x = i.x() - 470 + (int) (t * 760) + g.nextInt(-24, 25), z = i.z() + (int) ((n % 2 == 0 ? 1 : -1) * (60 + g.nextInt(150)) * (1 - .4 * t));
        return new BlockPos(x, 74 + (int) (t * 150) + g.nextInt(-8, 9), z);
    }

    /** Onde se cai depois da placa n: longe da próxima, para obrigar a andar pela ilha. */
    static BlockPos landing(NaturalIslands.Island i, int n) {
        if (n >= PADS - 1) return new BlockPos(i.x() + 400, ARENA_Y + 1, i.z() + 30);
        var next = pad(i, n + 1);
        var g = new SplittableRandom(i.salt() ^ (n * 7717L));
        return next.offset(-46 - g.nextInt(20), 0, g.nextInt(-34, 35));
    }

    static void build(SmpSculpt m, SmpRemake.Site s) {
        var i = s.island();
        for (int n = 0; n < PADS; n++) {
            var p = pad(i, n);
            var l = landing(i, n);
            platform(m, p, n);
            if (n < PADS - 1) {
                var t = pad(i, n + 1);
                var g = new SplittableRandom(s.salt() ^ n);
                // Trilha quebrada entre a queda e a próxima placa: blocos que flutuam em degraus.
                for (int e = -4; e <= 4; e++) for (int k = -4; k <= 4; k++) for (int v = 0; v < 6; v++) m.set(l.getX() + e, l.getY() + v, l.getZ() + k, v == 0 ? (Math.floorMod(e + k, 2) == 0 ? Blocks.GRASS_BLOCK : Blocks.MAGENTA_CONCRETE) : Blocks.AIR);
                int hops = 9;
                for (int h = 1; h < hops; h++) {
                    double f = h / (double) hops;
                    int x = (int) Mth.lerp(f, l.getX(), t.getX()), z = (int) Mth.lerp(f, l.getZ(), t.getZ()) + g.nextInt(-1, 2), y = l.getY() + (h % 3 == 1 ? 1 : 0);
                    var pal = BIOMES[g.nextInt(BIOMES.length)];
                    for (int e = -2; e <= 2; e++) for (int k = -2; k <= 2; k++) {
                        m.set(x + e, y, z + k, pal[0]);
                        m.set(x + e, y - 1, z + k, pal[2]);
                        for (int v = 1; v < 5; v++) m.set(x + e, y + v, z + k, Blocks.AIR);
                    }
                }
            }
        }
        // Chegada: praia impossível com um cais que entra na laje.
        var first = pad(i, 0);
        for (int x = i.x() - R - 40; x <= first.getX(); x++) for (int e = -3; e <= 3; e++) {
            double f = Math.clamp((x - (i.x() - R + 20.)) / (first.getX() - 6 - (i.x() - R + 20.)), 0, 1);
            int y = (int) Mth.lerp(f, 63, first.getY()), z = (int) Mth.lerp(f, i.z(), first.getZ());
            m.set(x, y, z + e, BIOMES[Math.floorMod(x / 5, BIOMES.length)][0]);
            for (int v = 1; v < 6; v++) m.set(x, y + v, z + e, Blocks.AIR);
        }
        // Arena do fim.
        int ax = i.x() + 400, az = i.z();
        for (int v = 1; v < 40; v++) m.disc(ax, ARENA_Y + v, az, 0, 40, AIR);
        for (int v = 0; v < 26; v++) m.disc(ax, ARENA_Y - v, az, 0, 38 - v * v * .05, (x, y, z, d, t) -> y == ARENA_Y ? (Math.floorMod((x >> 2) + (z >> 2), 2) == 0 ? Blocks.MAGENTA_CONCRETE : Blocks.BLACK_CONCRETE).defaultBlockState() : BIOMES[Math.floorMod((x >> 3) + (z >> 3) * 5 + y / 5, BIOMES.length)][2].defaultBlockState());
        for (int k = 0; k < 10; k++) {
            double a = k * Math.TAU / 10;
            int x = ax + (int) (33 * Math.cos(a)), z = az + (int) (33 * Math.sin(a)), h = 12 + k * 5 % 17;
            for (int v = 0; v < h; v++) for (int e = 0; e < 3; e++) for (int f = 0; f < 3; f++) m.set(x + e + (v / 5 % 2 == 0 ? 0 : 2), ARENA_Y + 1 + v + v / 6, z + f, v % 5 == 4 ? Blocks.PEARLESCENT_FROGLIGHT : WRONG[(k + v / 5) % WRONG.length] == Blocks.TNT ? Blocks.BEDROCK : BIOMES[(k + v / 5) % BIOMES.length][2]);
        }
        m.mob(ax, ARENA_Y + 1, az - 12, "cataclysm:ender_guardian|minecraft:warden", "§5§kaa§r §dGuardião da Asa da Ruína §5§kaa", 420, 16, 0, SmpAngelPieces.TAG_BOSS_RUINA);
        m.loot = "minecraft:chests/end_city_treasure";
        for (int e = -2; e <= 2; e += 2) m.set(ax + e, ARENA_Y + 1, az - 26, Blocks.CHEST);
    }

    private static void platform(SmpSculpt m, BlockPos p, int n) {
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = 0; y < 8; y++) {
            int r = Math.max(Math.abs(x), Math.abs(z));
            BlockState b = y > 0 ? Blocks.AIR.defaultBlockState() : (r <= 1 ? Blocks.CRYING_OBSIDIAN : r == 2 ? Blocks.PEARLESCENT_FROGLIGHT : Math.floorMod(x + z + n, 3) == 0 ? Blocks.MAGENTA_GLAZED_TERRACOTTA : Blocks.PURPUR_BLOCK).defaultBlockState();
            m.set(p.getX() + x, p.getY() + y, p.getZ() + z, b);
        }
        for (int e = -1; e <= 1; e += 2) for (int k = -1; k <= 1; k += 2) for (int v = 1; v < 5; v++) m.set(p.getX() + e * 5, p.getY() + v, p.getZ() + k * 5, v == 4 ? Blocks.SEA_LANTERN : Blocks.PURPUR_PILLAR);
    }
}
