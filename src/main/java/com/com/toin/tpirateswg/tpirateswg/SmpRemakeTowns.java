package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.com.toin.tpirateswg.tpirateswg.SmpRemake.fade;
import static com.com.toin.tpirateswg.tpirateswg.SmpSculpt.*;

/** Povoações e construções colossais do remake: casas sempre diferentes, cidade de ouro, fonte, parque e vila pirata. */
final class SmpRemakeTowns {
    record Style(Block[] walls, Block frame, Block[] roofs, Block floor, Block base, Block window, Block door, Block fence, Block light) {}

    static final Style WOOD = new Style(new Block[]{Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD}, Blocks.SPRUCE_LOG,
            new Block[]{Blocks.DARK_OAK_STAIRS, Blocks.SPRUCE_STAIRS, Blocks.MANGROVE_STAIRS}, Blocks.SPRUCE_PLANKS, Blocks.COBBLESTONE, Blocks.GLASS_PANE, Blocks.SPRUCE_DOOR, Blocks.SPRUCE_FENCE, Blocks.LANTERN);
    static final Style WHISKY = new Style(new Block[]{Blocks.WHITE_TERRACOTTA, Blocks.SMOOTH_SANDSTONE, Blocks.BIRCH_PLANKS, Blocks.CALCITE, Blocks.YELLOW_TERRACOTTA}, Blocks.DARK_OAK_LOG,
            new Block[]{Blocks.BRICK_STAIRS, Blocks.DARK_OAK_STAIRS, Blocks.MANGROVE_STAIRS, Blocks.ACACIA_STAIRS}, Blocks.OAK_PLANKS, Blocks.CUT_SANDSTONE, Blocks.GLASS_PANE, Blocks.DARK_OAK_DOOR, Blocks.DARK_OAK_FENCE, Blocks.LANTERN);
    static final Style PIRATE = new Style(new Block[]{Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_DARK_OAK_WOOD, Blocks.OAK_PLANKS}, Blocks.DARK_OAK_LOG,
            new Block[]{Blocks.CRIMSON_STAIRS, Blocks.DARK_OAK_STAIRS, Blocks.MANGROVE_STAIRS, Blocks.SPRUCE_STAIRS}, Blocks.SPRUCE_PLANKS, Blocks.COBBLESTONE, Blocks.RED_STAINED_GLASS_PANE, Blocks.DARK_OAK_DOOR, Blocks.DARK_OAK_FENCE, Blocks.LANTERN);
    private static final Paint GOLD = mix(Blocks.GOLD_BLOCK, 76, Blocks.RAW_GOLD_BLOCK, 24);

    static void register(Map<String, SmpRemake.Rework> all) {
        all.put("cidade_de_ouro", new SmpRemake.Rework().relief(SmpRemakeTowns::goldLand, SmpRemakeTowns::goldSkin).build(SmpRemakeTowns::goldCity).alone());
        all.put("ilha_da_fonte", new SmpRemake.Rework().relief((s, x, z, dx, dz, inland, nat) -> plaza(dx, dz, nat, 104, 72), SmpRemakeIslands.soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE)).build(SmpRemakeTowns::fountain));
        all.put("ilha_do_parque", new SmpRemake.Rework().relief((s, x, z, dx, dz, inland, nat) -> plaza(dx, dz, nat, 178, 70), SmpRemakeIslands.soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE)).build(SmpRemakeTowns::park).bare((dx, dz) -> Math.hypot(dx, dz) < 172));
        all.put("ilha_pirata", new SmpRemake.Rework().relief(SmpRemakeTowns::pirateLand, SmpRemakeIslands.soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE)).build(SmpRemakeTowns::pirateTown));
    }

    /** Planalto circular suave no meio da ilha; o resto fica como a ilha nasceu. */
    private static double plaza(double dx, double dz, double nat, double r, double level) {
        double d = Math.hypot(dx, dz);
        if (d > r + 60) return Double.NaN;
        return level + (nat - level) * fade((d - r) / 60);
    }

    // ------------------------------------------------------------------ casa genérica, sempre diferente

    /** Põe um bloco no sistema da casa: porta voltada para +z quando facing = 0 (1 = oeste, 2 = norte, 3 = leste). */
    private record Lot(SmpSculpt m, int x, int y, int z, int f) {
        void put(int u, int v, int w, BlockState s) {
            var r = Rotation.values()[f];
            int a = f == 0 ? u : f == 1 ? -w : f == 2 ? -u : w, b = f == 0 ? w : f == 1 ? u : f == 2 ? -w : -u;
            m.set(x + a, y + v, z + b, s.rotate(r));
        }
        void put(int u, int v, int w, Block b) { put(u, v, w, b.defaultBlockState()); }
    }

    static void house(SmpSculpt m, int x, int y, int z, int w, int l, int h, int facing, Style s, SplittableRandom g) {
        var lot = new Lot(m, x, y, z, facing);
        int a = w / 2, b = l / 2, storeys = h >= 9 ? 2 : 1, wallH = storeys * 4 + g.nextInt(2);
        var wall = s.walls[g.nextInt(s.walls.length)];
        var upper = g.nextInt(3) == 0 ? s.walls[g.nextInt(s.walls.length)] : wall;
        var roof = s.roofs[g.nextInt(s.roofs.length)];
        int style = g.nextInt(4);
        boolean porch = g.nextBoolean();
        for (int u = -a - 1; u <= a + 1; u++) for (int k = -b - 1; k <= b + (porch ? 3 : 1); k++) for (int v = 1; v <= wallH + 3; v++) lot.put(u, v, k, Blocks.AIR);
        for (int u = -a; u <= a; u++) for (int k = -b; k <= b; k++) {
            boolean eu = Math.abs(u) == a, ek = Math.abs(k) == b;
            lot.put(u, 0, k, s.floor);
            int wx = facing == 0 ? u : facing == 1 ? -k : facing == 2 ? -u : k, wz = facing == 0 ? k : facing == 1 ? u : facing == 2 ? -k : -u;
            int gy = m.ground.applyAsInt(x + wx, z + wz);
            if (gy < y && y - gy < 12) for (int v = y - 1; v > gy - 1; v--) if (eu || ek || y - v < 2) m.set(x + wx, v, z + wz, s.base);
            for (int v = 1; v <= wallH; v++) {
                if (!eu && !ek) {
                    if (storeys == 2 && v == 4 && !(u == a - 1 && k < 0)) lot.put(u, v, k, s.floor);
                    continue;
                }
                int q = Math.floorMod(v - 1, 4);
                boolean win = (q == 1 || q == 2 && style != 1) && !(eu && ek) && Math.floorMod(eu ? k : u, 3) == (style == 2 ? 1 : 0) && !(k == b && Math.abs(u) < 2 && v < 4);
                lot.put(u, v, k, eu && ek || v == wallH && style != 3 ? s.frame.defaultBlockState() : win ? pane(s.window, eu) : (v <= 4 ? v == 1 && style == 0 ? s.base : wall : upper).defaultBlockState());
            }
        }
        lot.put(0, 1, b, s.door.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH));
        lot.put(0, 2, b, s.door.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        // Telhado: duas águas em um dos eixos, com beiral; às vezes mais íngreme.
        boolean across = g.nextBoolean();
        int span = across ? b + 1 : a + 1, run = across ? a + 1 : b + 1, top = wallH + 1;
        for (int k = 0; k <= span; k++) for (int u = -run; u <= run; u++) for (int e = -1; e <= 1; e += 2) {
            int off = e * (span - k);
            var st = k == span ? slab(roof) : roof.defaultBlockState().setValue(StairBlock.FACING, across ? (e < 0 ? Direction.SOUTH : Direction.NORTH) : e < 0 ? Direction.EAST : Direction.WEST);
            lot.put(across ? u : off, top + k, across ? off : u, st);
            if (k > 0 && Math.abs(u) == run - 1) for (int v = 0; v < k; v++) lot.put(across ? u : off, top + v, across ? off : u, upper);
        }
        if (g.nextBoolean()) for (int v = 1; v < top + span + 2; v++) lot.put(a - 1, v, -b + 1, v < 3 ? Blocks.BRICKS : Blocks.BRICK_WALL);
        if (porch) {
            for (int u = -a; u <= a; u++) for (int k = b + 1; k <= b + 3; k++) {
                lot.put(u, 0, k, s.floor);
                lot.put(u, 4, k, Blocks.SPRUCE_SLAB);
                if (Math.abs(u) == a && k == b + 3) for (int v = 1; v < 4; v++) lot.put(u, v, k, s.fence);
            }
            lot.put(-a + 1, 1, b + 1, Blocks.BARREL);
        }
        lot.put(1, 3, b + 1, s.light == Blocks.LANTERN ? Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, porch) : s.light.defaultBlockState());
        if (!porch) lot.put(1, 4, b + 1, s.floor);
        // Interior: cama, trabalho e guarda-volumes, com luz.
        bed(lot, -a + 1, 1, -b + 1, g);
        Block[] work = {Blocks.CRAFTING_TABLE, Blocks.SMOKER, Blocks.CARTOGRAPHY_TABLE, Blocks.LOOM, Blocks.BREWING_STAND, Blocks.FLETCHING_TABLE, Blocks.STONECUTTER, Blocks.GRINDSTONE, Blocks.BOOKSHELF};
        lot.put(a - 1, 1, 0, work[g.nextInt(work.length)]);
        lot.put(a - 1, 1, 1, work[g.nextInt(work.length)]);
        lot.put(-a + 1, 1, b - 1, g.nextInt(3) == 0 ? Blocks.CHEST : Blocks.BARREL);
        lot.put(0, storeys == 2 ? 3 : wallH, 0, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        if (storeys == 1) for (int u = -a; u <= a; u++) lot.put(u, wallH + 1 - (wallH > 4 ? 0 : 0), 0, s.frame);
        else {
            for (int v = 1; v <= 4; v++) lot.put(a - 1, v, -1 - v % 2 * 0, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
            bed(lot, 0, 5, -b + 1, g);
            lot.put(-a + 1, 5, b - 1, Blocks.LANTERN);
        }
    }

    private static BlockState pane(Block b, boolean side) {
        var s = b.defaultBlockState();
        if (!s.hasProperty(BlockStateProperties.NORTH)) return s;
        return side ? s.setValue(BlockStateProperties.NORTH, true).setValue(BlockStateProperties.SOUTH, true) : s.setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true);
    }

    private static BlockState slab(Block stairs) {
        var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(stairs).toString().replace("_stairs", "_slab");
        return st(id, Blocks.SPRUCE_SLAB);
    }

    private static void bed(Lot lot, int u, int v, int w, SplittableRandom g) {
        Block[] beds = {Blocks.RED_BED, Blocks.WHITE_BED, Blocks.BLUE_BED, Blocks.GREEN_BED, Blocks.YELLOW_BED, Blocks.BROWN_BED};
        var b = beds[g.nextInt(beds.length)].defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        lot.put(u, v, w, b.setValue(BedBlock.PART, BedPart.HEAD));
        lot.put(u, v, w + 1, b.setValue(BedBlock.PART, BedPart.FOOT));
    }

    /** Caminho que acompanha o relevo; vira ponte de madeira sobre a água. */
    static void road(SmpSculpt m, double x0, double z0, double x1, double z1, int half, Paint p) {
        double l = Math.hypot(x1 - x0, z1 - z0);
        for (double t = 0; t <= l; t += .5) for (int e = -half; e <= half; e++) {
            double wob = 2.2 * Math.sin(t / 11);
            int x = Mth.floor(x0 + (x1 - x0) * t / l - (z1 - z0) / l * (e + wob)), z = Mth.floor(z0 + (z1 - z0) * t / l + (x1 - x0) / l * (e + wob)), y = m.ground.applyAsInt(x, z);
            if (m.get(x, y, z) != null || m.get(x, y + 1, z) != null) continue;
            if (y < 63) m.set(x, 64, z, Blocks.SPRUCE_PLANKS);
            else { var s = p.at(x, y, z, 0, 0); if (s != null) m.set(x, y, z, s); }
        }
    }

    static void lamp(SmpSculpt m, int x, int z, Block post, Block light) {
        int y = m.ground.applyAsInt(x, z);
        if (y < 63 || m.get(x, y + 1, z) != null) return;
        for (int v = 1; v < 4; v++) m.set(x, y + v, z, post);
        m.set(x, y + 4, z, light);
    }

    static void pier(SmpSculpt m, int x, int z, int dx, int dz, int length) {
        for (int i = 0; i < length; i++) for (int e = -2; e <= 2; e++) {
            int u = x + dx * i + dz * e, w = z + dz * i + dx * e;
            m.set(u, 64, w, i % 9 == 4 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            for (int v = 65; v < 69; v++) if (m.get(u, v, w) == null) m.set(u, v, w, Blocks.AIR);
            if (Math.abs(e) == 2 && i % 7 == 3) {
                for (int v = 66; v > Math.max(30, m.ground.applyAsInt(u, w)); v--) m.set(u, v, w, Blocks.DARK_OAK_LOG);
                if (i % 14 == 3) m.set(u, 67, w, Blocks.LANTERN);
            }
        }
    }

    // ------------------------------------------------------------------ Whisky Peak

    static void whiskyPeak(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt() ^ 0x57L);
        var taken = new ArrayList<double[]>();
        // Vila nas duas margens do rio, perto da foz.
        int homes = 0;
        for (int row = 0; row < 3; row++) for (int i = 0; i < 9; i++) for (int e = -1; e <= 1; e += 2) {
            double dz = .1 * s.r() + i * 27 + g.nextInt(-4, 5), off = 44 + 16 * fade(dz / s.r()) + row * 24 + g.nextInt(-2, 3);
            int x = s.x() + (int) (SmpRemakeIslands.river(s, dz) + e * off), z = s.z() + (int) dz, y = m.ground.applyAsInt(x, z);
            if (y < 64 || s.island().interior(x, z) < 16 || g.nextInt(9) == 0) continue;
            int w = 7 + 2 * g.nextInt(3), l = 7 + 2 * g.nextInt(3);
            house(m, x, y, z, w, l, g.nextInt(5) < 2 ? 10 : 5, e < 0 ? 3 : 1, WHISKY, g);
            taken.add(new double[]{x, z, 14});
            if (++homes % 3 == 0) m.mob(x + (e < 0 ? 9 : -9), y + 1, z, "minecraft:villager", null, 0, 0, 0, null);
            if (row == 0 && i % 2 == 0) lamp(m, x + (e < 0 ? 8 : -8), z + 7, Blocks.DARK_OAK_FENCE, Blocks.LANTERN);
        }
        for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 9; i++) {
            double z0 = .08 * s.r() + i * 27, z1 = z0 + 27, o0 = 32 + 16 * fade(z0 / s.r()), o1 = 32 + 16 * fade(z1 / s.r());
            road(m, s.x() + SmpRemakeIslands.river(s, z0) + e * o0, s.z() + z0, s.x() + SmpRemakeIslands.river(s, z1) + e * o1, s.z() + z1, 2, mix(Blocks.PACKED_MUD, 40, Blocks.DIRT_PATH, 0, Blocks.COARSE_DIRT, 35, Blocks.SMOOTH_SANDSTONE, 25));
        }
        // Ponte em arco e cais.
        for (int k = 0; k < 2; k++) {
            double dz = .1 * s.r() + 40 + k * 120;
            int cx = s.x() + (int) SmpRemakeIslands.river(s, dz), z = s.z() + (int) dz;
            for (int u = -46; u <= 46; u++) for (int w = -2; w <= 2; w++) {
                int y = 66 + (int) Math.round(7 * Math.cos(u / 46. * Math.PI / 2));
                m.set(cx + u, y, z + w, Blocks.SPRUCE_PLANKS);
                if (Math.abs(w) == 2) { m.set(cx + u, y + 1, z + w, Blocks.DARK_OAK_FENCE); if (u % 15 == 0) m.set(cx + u, y + 2, z + w, Blocks.LANTERN); }
                if (Math.abs(u) == 26) for (int v = y - 1; v > 48; v--) m.set(cx + u, v, z + w, Blocks.STONE_BRICKS);
            }
        }
        double pz = .1 * s.r() + 190;
        int px = s.x() + (int) (SmpRemakeIslands.river(s, pz) + 38);
        pier(m, px, s.z() + (int) pz, -1, 0, 26);
        m.model(null, "longship", 0, px - 26, 62, s.z() + (int) pz + 24, false);
        // Cactos-montanha espalhados; os maiores fecham o fundo do vale.
        int made = 0;
        for (int i = 0; i < 420 && made < 30; i++) {
            double a = i * 2.39996, d = s.r() * .94 * Math.sqrt((i + 3) / 420.), dx = d * Math.cos(a), dz = d * Math.sin(a);
            double h = made < 7 ? g.nextDouble(105, 150) : g.nextDouble(48, 98), r = h * g.nextDouble(.36, .47);
            if (Math.abs(dx - SmpRemakeIslands.river(s, dz)) < r + 44 + (dz > 0 && dz < .1 * s.r() + 260 ? 58 : 0) && dz > -.5 * s.r()) continue;
            double x = s.x() + dx, z = s.z() + dz;
            if (s.island().interior((int) x, (int) z) < r * .7) continue;
            boolean free = true;
            for (var t : taken) free &= Math.hypot(t[0] - x, t[1] - z) > t[2] + r + 6;
            if (!free) continue;
            taken.add(new double[]{x, z, r * 1.25});
            SmpRemakeIslands.cactus(m, x, m.ground.applyAsInt((int) x, (int) z) - 3, z, r, h, g);
            made++;
        }
    }

    // ------------------------------------------------------------------ cidade de ouro

    private static final double WALL = 330;

    private static double terrace(double d) { return d > 236 ? 74 : d > 150 ? 92 : d > 76 ? 110 : 130; }

    private static double goldLand(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        double d = Math.hypot(dx, dz);
        if (d > WALL + 110) return Double.NaN;
        double h = terrace(d);
        // Quatro avenidas em rampa cortam os degraus.
        if (Math.min(Math.abs(dx), Math.abs(dz)) <= 7 && d < 262) {
            double[][] ramp = {{262, 74}, {222, 92}, {176, 92}, {136, 110}, {102, 110}, {62, 130}, {0, 130}};
            for (int i = 0; i + 1 < ramp.length; i++) if (d <= ramp[i][0] && d >= ramp[i + 1][0])
                h = ramp[i + 1][1] + (ramp[i][1] - ramp[i + 1][1]) * (d - ramp[i + 1][0]) / (ramp[i][0] - ramp[i + 1][0]);
        }
        return h + (nat - h) * fade((d - WALL - 14) / 96);
    }

    private static BlockState goldSkin(SmpRemake.Site s, int x, int y, int z, int top, int slope) {
        double dx = x - s.x(), dz = z - s.z(), d = Math.hypot(dx, dz);
        if (d > WALL + 14) return SmpRemakeIslands.soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE).at(s, x, y, z, top, slope);
        boolean avenue = Math.min(Math.abs(dx), Math.abs(dz)) <= 7;
        if (avenue) return (Math.min(Math.abs(dx), Math.abs(dz)) > 6 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK).defaultBlockState();
        if (slope > 2) return (Math.floorMod(y, 6) == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK).defaultBlockState();
        if (NaturalIslands.noise(s.salt(), x / 19., z / 19.) > .5) return y == top ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
        return y > top - 2 ? (Math.floorMod(x + z, 7) == 0 || Math.floorMod(x - z, 7) == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK).defaultBlockState() : Blocks.SMOOTH_SANDSTONE.defaultBlockState();
    }

    private static void goldCity(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        int cx = s.x(), cz = s.z();
        m.loot = "minecraft:chests/bastion_treasure";
        // Muralha com torres e quatro portões monumentais.
        for (int a = 0; a < 2400; a++) {
            double q = a * Math.TAU / 2400;
            for (double r = WALL; r < WALL + 7; r += .7) {
                int x = Mth.floor(cx + r * Math.cos(q)), z = Mth.floor(cz + r * Math.sin(q));
                if (Math.min(Math.abs(x - cx), Math.abs(z - cz)) < 10) continue;
                boolean rim = r < WALL + 1 || r > WALL + 6;
                int h = 96 + (rim && (a / 5) % 2 == 0 ? 2 : rim ? 1 : -1);
                if (m.get(x, 80, z) != null) continue;
                for (int y = 66; y <= h; y++) m.set(x, y, z, y % 8 == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK);
            }
        }
        for (int i = 0; i < 16; i++) {
            double q = (i + .5) * Math.TAU / 16;
            goldTower(m, (int) (cx + (WALL + 3) * Math.cos(q)), 66, (int) (cz + (WALL + 3) * Math.sin(q)), 9, 44 + g.nextInt(14));
        }
        for (int k = 0; k < 4; k++) {
            int ux = k == 0 ? 1 : k == 2 ? -1 : 0, uz = k == 1 ? 1 : k == 3 ? -1 : 0, gx = cx + ux * 333, gz = cz + uz * 333;
            for (int e = -1; e <= 1; e += 2) goldTower(m, gx + uz * e * 19, 66, gz + ux * e * 19, 10, 62);
            for (int e = -11; e <= 11; e++) for (int t = -4; t <= 4; t++) for (int y = 75; y <= 116; y++) {
                boolean open = Math.hypot(e, Math.max(0, y - 94)) < 9;
                m.set(gx + uz * e + ux * t, y, gz + ux * e + uz * t, open ? Blocks.AIR.defaultBlockState() : y > 104 && Math.hypot(e, y - 109) < 4 ? Blocks.OCHRE_FROGLIGHT.defaultBlockState() : GOLD.at(gx + e, y, gz + t, 0, 0));
            }
            for (int i = 0; i < 4; i++) m.mob(gx - ux * 12 + uz * (i * 4 - 6), 75, gz - uz * 12 + ux * (i * 4 - 6), "minecraft:vindicator", "Guarda Dourado", 160, 17, 1.15, "tpirateswg_guarda_ouro");
            m.mob(gx - ux * 20, 75, gz - uz * 20, "cataclysm:kobolediator|minecraft:ravager", "Colosso do Portão", 320, 22, 1.2, "tpirateswg_guarda_ouro");
            // Estátuas ao longo da avenida e guardas de elite nas rampas.
            for (int d = 110; d < 325; d += 27) for (int e = -1; e <= 1; e += 2) {
                int x = cx + ux * d + uz * e * 12, z = cz + uz * d + ux * e * 12, y = m.ground.applyAsInt(x, z);
                statue(m, x, y, z, 9 + d / 60);
            }
            for (int d : new int[]{250, 164, 90}) for (int e = -1; e <= 1; e += 2) {
                int x = cx + ux * d + uz * e * 5, z = cz + uz * d + ux * e * 5;
                m.mob(x, m.ground.applyAsInt(x, z) + 1, z, "minecraft:vindicator", "Guarda Dourado", 200, 19, 1.2, "tpirateswg_guarda_ouro");
            }
        }
        // Bairros nos três degraus: casas, cúpulas, zigurates e jardins, nenhum igual ao outro.
        for (double[] ring : new double[][]{{306, 25}, {272, 25}, {208, 25}, {176, 23}, {130, 23}, {100, 21}}) {
            int n = (int) (ring[0] * Math.TAU / ring[1]);
            for (int i = 0; i < n; i++) {
                double q = (i + .5) * Math.TAU / n;
                int x = cx + (int) (ring[0] * Math.cos(q)), z = cz + (int) (ring[0] * Math.sin(q));
                if (Math.min(Math.abs(x - cx), Math.abs(z - cz)) < 24) continue;
                int y = (int) terrace(Math.hypot(x - cx, z - cz)), f = Math.floorMod((int) Math.round(q / (Math.PI / 2)) + 1, 4);
                int kind = g.nextInt(12);
                if (kind < 7) goldHouse(m, x, y, z, 7 + 2 * g.nextInt(3), 7 + 2 * g.nextInt(3), 5 + 4 * g.nextInt(3), f, g);
                else if (kind < 9) goldDome(m, x, y, z, 6 + g.nextInt(3), g);
                else if (kind == 9) goldTower(m, x, y, z, 5, 24 + g.nextInt(16));
                else if (kind == 10) { m.disc(x, y + 1, z, 5, 6.5, GOLD); m.disc(x, y + 1, z, 0, 5, solid(Blocks.WATER)); for (int v = 1; v < 7; v++) m.set(x, y + v, z, Blocks.GOLD_BLOCK); m.set(x, y + 7, z, Blocks.OCHRE_FROGLIGHT); }
                else tree(m, x, y, z, g);
            }
        }
        // Templo do Sino: zigurate, salão do tesouro e o grande sino no topo.
        int by = 130;
        for (int k = 0; k < 9; k++) {
            int r = 50 - k * 4;
            m.box(cx - r, by + 1 + k * 5, cz - r, cx + r, by + 5 + k * 5, cz + r, (x, y, z, d, t) -> Math.max(Math.abs(x - cx), Math.abs(z - cz)) < r - 3 && y < by + 5 + 40 ? (d > 1 ? null : Blocks.CUT_SANDSTONE.defaultBlockState()) : Math.floorMod(y - by, 5) == 0 ? Blocks.RAW_GOLD_BLOCK.defaultBlockState() : Blocks.GOLD_BLOCK.defaultBlockState());
        }
        for (int f = 0; f < 4; f++) for (int i = 0; i <= 45; i++) for (int e = -6; e <= 6; e++) {
            int d = 56 - i + (i > 44 ? 0 : 0), u = f == 0 ? e : f == 1 ? -d : f == 2 ? e : d, w = f == 0 ? d : f == 1 ? e : f == 2 ? -d : e;
            for (int v = 1; v <= i; v++) if (d > 14) m.set(cx + u, by + v, cz + w, Math.abs(e) == 6 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK);
            for (int v = 1; v < 7; v++) if (d > 14) m.set(cx + u, by + i + v, cz + w, Math.abs(e) == 6 && v == 1 ? Blocks.GOLD_BLOCK : Blocks.AIR);
        }
        m.box(cx - 24, by + 2, cz - 24, cx + 24, by + 16, cz + 24, Blocks.AIR);
        m.box(cx - 24, by + 1, cz - 24, cx + 24, by + 1, cz + 24, GOLD);
        for (int u = -18; u <= 18; u += 12) for (int w = -18; w <= 18; w += 12) { m.box(cx + u, by + 2, cz + w, cx + u + 1, by + 16, cz + w + 1, GOLD); m.set(cx + u, by + 9, cz + w - 1, Blocks.OCHRE_FROGLIGHT); m.set(cx + u, by + 9, cz + w + 2, Blocks.OCHRE_FROGLIGHT); }
        for (int d = 24; d <= 58; d++) for (int e = -3; e <= 3; e++) for (int v = 1; v < 8; v++) m.set(cx + e, by + v + (v == 1 ? 0 : 0), cz + d, v == 1 ? Blocks.GOLD_BLOCK : Blocks.AIR);
        for (int i = 0; i < 12; i++) m.set(cx - 22 + i * 4, by + 2, cz - 22, Blocks.CHEST);
        m.mob(cx, by + 2, cz - 8, "cataclysm:wadjet|minecraft:ravager", "Sentinela do Tesouro", 420, 22, 1.2, "tpirateswg_guarda_ouro");
        for (int i = 0; i < 6; i++) m.mob(cx + (i % 3 - 1) * 9, by + 2, cz + 4 + i / 3 * 6, "minecraft:vindicator", "Guarda Dourado", 200, 20, 1.2, "tpirateswg_guarda_ouro");
        int ty = by + 45;
        for (int e = -1; e <= 1; e += 2) for (int q = -1; q <= 1; q += 2) m.box(cx + e * 11, ty + 1, cz + q * 11, cx + e * 14, ty + 34, cz + q * 14, GOLD);
        for (int k = 0; k < 8; k++) m.box(cx - 16 + k * 2, ty + 35 + k, cz - 16 + k * 2, cx + 16 - k * 2, ty + 35 + k, cz + 16 - k * 2, GOLD);
        double yb = ty + 21;
        m.path(0, GOLD, new double[]{cx + .5, ty + 34, cz + .5, 1.5}, new double[]{cx + .5, yb + 8, cz + .5, 1.5});
        for (int y = 0; y < 17; y++) { double r = y > 13 ? 7 - (y - 13) * 1.6 : 7 + Math.pow((13 - y) / 13., 3) * 3.4; m.disc(cx, (int) yb - 8 + y, cz, y > 14 ? 0 : r - 1.7, r, y == 2 ? solid(Blocks.OCHRE_FROGLIGHT) : GOLD); }
        m.ball(cx + .5, yb - 9, cz + .5, 2.4, 2.4, 2.4, 0, solid(Blocks.RAW_GOLD_BLOCK));
        for (int i = 0; i < 4; i++) m.mob(cx + (i < 2 ? -9 : 9), ty + 1, cz + (i % 2 == 0 ? -9 : 9), "cataclysm:kobolediator|minecraft:vindicator", "Guardião do Sino", 300, 22, 1, "tpirateswg_guarda_ouro");
    }

    private static void tree(SmpSculpt m, int x, int y, int z, SplittableRandom g) {
        double h = g.nextDouble(9, 16);
        m.tube(x, y, z, x, y + h, z, 1, .8, 0, GOLD);
        m.canopy(x, y + h, z, 5, 4, 5, (u, v, w, d, t) -> d > .5 || roll(u, v, w) < 14 ? null : roll(u, v, w) < 40 ? Blocks.RAW_GOLD_BLOCK.defaultBlockState() : leaf(Blocks.OAK_LEAVES));
    }

    private static void statue(SmpSculpt m, int x, int y, int z, int h) {
        m.box(x - 2, y + 1, z - 2, x + 2, y + 3, z + 2, GOLD);
        m.tube(x + .5, y + 3, z + .5, x + .5, y + 3 + h * .7, z + .5, 2, 1.4, 0, GOLD);
        m.ball(x + .5, y + 4 + h * .85, z + .5, 1.8, 2, 1.8, 0, GOLD);
        for (int v = 4; v < h + 6; v++) m.set(x + 2, y + v, z, Blocks.GOLD_BLOCK);
        m.set(x + 2, y + h + 6, z, Blocks.OCHRE_FROGLIGHT);
    }

    private static void goldTower(SmpSculpt m, int x, int y, int z, int r, int h) {
        for (int v = 0; v <= h; v++) {
            double q = v > h - 5 ? r + 1.5 : r;
            int vv = v;
            m.disc(x, y + v, z, v % 12 == 0 && v > 0 || v == h ? 0 : q - 1.6, q, (a, b, c, d, t) -> vv > 6 && vv % 12 > 5 && vv % 12 < 9 && (a == x || c == z) ? Blocks.YELLOW_STAINED_GLASS.defaultBlockState() : GOLD.at(a, b, c, d, t));
        }
        for (int v = 1; v < h; v++) m.set(x, y + v, z, v % 12 == 11 ? Blocks.OCHRE_FROGLIGHT : v % 12 == 0 ? Blocks.GOLD_BLOCK : Blocks.AIR);
        for (int v = 0; v < r * 2.4; v++) m.disc(x, y + h + 1 + v, z, 0, (r + 1.5) * (1 - v / (r * 2.4)), GOLD);
        for (int v = 1; v < 5; v++) for (int e = -1; e <= 1; e++) for (int k = r - 2; k <= r + 1; k++) m.set(x + e, y + v, z + k, Blocks.AIR);
    }

    private static void goldDome(SmpSculpt m, int x, int y, int z, int r, SplittableRandom g) {
        for (int v = 1; v <= 5; v++) { int vv = v; m.disc(x, y + v, z, r - 1.2, r, (a, b, c, d, t) -> c > z && Math.abs(a - x) < 2 && vv < 4 ? Blocks.AIR.defaultBlockState() : vv == 3 && (a + c & 3) == 0 ? Blocks.YELLOW_STAINED_GLASS.defaultBlockState() : GOLD.at(a, b, c, d, t)); }
        for (int v = 0; v <= r; v++) { double q = Math.sqrt(r * r - v * v) + .4; m.disc(x, y + 6 + v, z, Math.max(0, q - 1.6), q, GOLD); }
        for (int v = 0; v < 5; v++) m.set(x, y + 6 + r + v, z, v == 4 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK);
        m.set(x, y + 1, z - r + 2, g.nextInt(3) == 0 ? Blocks.CHEST : Blocks.BARREL);
        m.set(x, y + 5 + r, z, Blocks.OCHRE_FROGLIGHT);
    }

    private static void goldHouse(SmpSculpt m, int x, int y, int z, int w, int l, int h, int f, SplittableRandom g) {
        var lot = new Lot(m, x, y, z, f);
        int a = w / 2, b = l / 2, shape = g.nextInt(3);
        for (int u = -a; u <= a; u++) for (int k = -b; k <= b; k++) for (int v = 1; v <= h; v++) {
            boolean eu = Math.abs(u) == a, ek = Math.abs(k) == b;
            int q = Math.floorMod(v, 4);
            boolean floor = q == 0 && v < h && !(u == a - 1 && k == 0);
            lot.put(u, v, k, eu && ek || v == h ? Blocks.RAW_GOLD_BLOCK : eu || ek ? (u == 0 && k == b && v < 4 ? Blocks.AIR : q == 2 && Math.floorMod(eu ? k : u, 2) == 0 ? Blocks.YELLOW_STAINED_GLASS : Blocks.GOLD_BLOCK) : floor ? Blocks.GOLD_BLOCK : Blocks.AIR);
            if (u == a - 1 && k == 0 && v < h) lot.put(u, v, k, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        }
        if (shape == 0) for (int k = 1; k <= Math.min(a, b) + 1; k++) for (int u = -a - 1 + k; u <= a + 1 - k; u++) for (int q = -b - 1 + k; q <= b + 1 - k; q++) lot.put(u, h + k, q, GOLD.at(u, k, q, 0, 0));
        else if (shape == 1) for (int k = 0; k <= a + 1; k++) for (int q = -b - 1; q <= b + 1; q++) for (int e = -1; e <= 1; e += 2) { lot.put(e * (a + 1 - k), h + k, q, Blocks.RAW_GOLD_BLOCK); if (Math.abs(q) == b) for (int v = 0; v < k; v++) lot.put(e * (a + 1 - k), h + v, q, Blocks.GOLD_BLOCK); }
        else for (int u = -a; u <= a; u++) for (int q = -b; q <= b; q++) if ((Math.abs(u) == a || Math.abs(q) == b) && (u + q & 1) == 0) lot.put(u, h + 1, q, Blocks.GOLD_BLOCK);
        lot.put(0, 3, 0, Blocks.AIR);
        for (int v = 3; v < h; v += 4) lot.put(-a + 1, v, -b + 1, Blocks.OCHRE_FROGLIGHT);
        bed(lot, -a + 1, 1, -b + 1, g);
        lot.put(-a + 1, 1, b - 1, g.nextInt(4) == 0 ? Blocks.CHEST : Blocks.BARREL);
        for (int e = -1; e <= 1; e += 2) lot.put(e, 4, b + 1, Blocks.OCHRE_FROGLIGHT);
    }

    // ------------------------------------------------------------------ fonte monumental

    private static void fountain(SmpSculpt m, SmpRemake.Site s) {
        int x = s.x(), z = s.z(), y = 72;
        Paint marble = mix(Blocks.SMOOTH_QUARTZ, 60, Blocks.QUARTZ_BRICKS, 26, Blocks.CALCITE, 14);
        var fall = Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, 8);
        // Praça em mosaico radial, com alamedas, bancos, canteiros e postes.
        m.disc(x, y, z, 0, 96, (a, b, c, d, t) -> {
            double r = Math.hypot(a - x, c - z), q = Math.atan2(c - z, a - x);
            if (Math.abs(r - 60) < 1.5 || Math.abs(r - 94) < 2) return Blocks.DARK_PRISMARINE.defaultBlockState();
            return (Math.sin(q * 16 + r / 6) > .82 ? Blocks.POLISHED_DIORITE : Math.sin(r / 3.4) > .9 ? Blocks.SMOOTH_QUARTZ : roll(a, 0, c) < 50 ? Blocks.STONE_BRICKS : Blocks.POLISHED_ANDESITE).defaultBlockState();
        });
        for (int v = 1; v < 20; v++) m.disc(x, y + v, z, 0, 97, AIR);
        // Taças: raio, altura do espelho d'água.
        int[][] bowls = {{46, 5}, {30, 29}, {19, 48}, {10, 63}};
        for (int i = 0; i < 4; i++) {
            int r = bowls[i][0], h = y + bowls[i][1];
            if (i == 0) { for (int v = 1; v < 5; v++) m.disc(x, y + v, z, 0, r + (v < 3 ? 3 : 1), marble); }
            else for (int k = 0; k < r * .45; k++) m.disc(x, h - 1 - k, z, 0, r * Math.sqrt(1 - Mth.square(k / (r * .47))), marble);
            m.disc(x, h, z, 0, r - 1.5, solid(Blocks.WATER));
            if (i == 0) m.disc(x, h - 1, z, 0, r - 1.5, solid(Blocks.WATER));
            m.disc(x, h, z, r - 1.5, r + .6, (a, b, c, d, t) -> Math.sin(Math.atan2(c - z, a - x) * 24) > .3 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.SMOOTH_QUARTZ.defaultBlockState());
            if (i > 0) {
                int low = y + bowls[i - 1][1], jets = 8 + 4 * (3 - i);
                for (int v = h; v > low; v--) for (int a = 0; a < 720; a++) {
                    double q = a * Math.TAU / 720;
                    if (Math.cos(q * jets) < -.35) continue;
                    double rr = r + 1.6 + (h - v) * .05;
                    m.set(Mth.floor(x + .5 + rr * Math.cos(q)), v, Mth.floor(z + .5 + rr * Math.sin(q)), fall);
                }
                // Fuste esculpido entre as taças.
                double sr = new double[]{0, 13, 8, 5}[i];
                for (int v = low - 1; v < h - r * .3; v++) { double t = (v - low) / (double) (h - low), q = sr * (1 + .35 * Math.cos(t * Math.PI * 3)); int vv = v; m.disc(x, v, z, 0, q, (a, b, c, d, u) -> vv % 9 == 0 ? Blocks.GOLD_BLOCK.defaultBlockState() : Math.sin(Math.atan2(c - z, a - x) * 12) > .5 ? Blocks.QUARTZ_PILLAR.defaultBlockState() : marble.at(a, b, c, d, u)); }
            }
        }
        // Figura no topo: uma sereia estilizada que ergue uma concha de luz.
        double t0 = y + 63;
        m.path(0, marble, new double[]{x, t0, z, 4}, new double[]{x + 2, t0 + 7, z, 3.4}, new double[]{x, t0 + 13, z, 3.6}, new double[]{x, t0 + 17, z, 2});
        m.ball(x, t0 + 20, z, 2.8, 3, 2.8, 0, marble);
        for (int e = -1; e <= 1; e += 2) m.path(0, marble, new double[]{x + e * 3, t0 + 15, z, 1.4}, new double[]{x + e * 7, t0 + 20, z, 1.2}, new double[]{x + e * 3, t0 + 27, z, 1.1});
        m.ball(x, t0 + 29, z, 4, 3, 4, 0, mix(Blocks.SEA_LANTERN, 60, Blocks.GOLD_BLOCK, 40));
        for (int i = 0; i < 12; i++) {
            double q = i * Math.TAU / 12;
            int u = x + (int) Math.round(39 * Math.cos(q)), w = z + (int) Math.round(39 * Math.sin(q));
            m.disc(u, y + 5, w, 0, 2.5, marble);
            for (int v = 6; v < 21; v++) m.set(u, y + v, w, Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, 8));
            m.set(u, y + 5, w, Blocks.SEA_LANTERN);
        }
        for (int i = 0; i < 24; i++) {
            double q = (i + .5) * Math.TAU / 24;
            int u = x + (int) Math.round(82 * Math.cos(q)), w = z + (int) Math.round(82 * Math.sin(q));
            if (i % 2 == 0) {
                m.disc(u, y + 1, w, 0, 4, solid(Blocks.SMOOTH_QUARTZ));
                m.disc(u, y + 1, w, 0, 3, solid(Blocks.GRASS_BLOCK));
                m.tube(u, y + 1, w, u, y + 8, w, .8, .8, 0, solid(Blocks.CHERRY_LOG));
                m.canopy(u, y + 10, w, 5, 3.6, 5, leaves(leaf(Blocks.CHERRY_LEAVES), leaf(Blocks.CHERRY_LEAVES)));
            } else {
                for (int v = 1; v < 7; v++) m.set(u, y + v, w, Blocks.QUARTZ_PILLAR);
                m.set(u, y + 7, w, Blocks.SEA_LANTERN);
                m.set(u, y + 8, w, Blocks.GOLD_BLOCK);
            }
        }
    }

    // ------------------------------------------------------------------ parque de diversões

    private static final Block[] CANDY = {Blocks.RED_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.LIME_CONCRETE, Blocks.MAGENTA_CONCRETE, Blocks.ORANGE_CONCRETE, Blocks.PURPLE_CONCRETE, Blocks.PINK_CONCRETE};

    private static void park(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        int x = s.x(), z = s.z(), y = 70;
        for (int v = 1; v < 12; v++) m.disc(x, y + v, z, 0, 172, AIR);
        Paint walk = mix(Blocks.STONE_BRICKS, 30, Blocks.POLISHED_ANDESITE, 34, Blocks.SMOOTH_STONE, 36);
        m.disc(x, y, z, 0, 34, walk);
        m.disc(x, y, z, 88, 96, walk);
        for (int i = 0; i < 8; i++) { double q = i * Math.PI / 4; for (int d = 30; d < 170; d++) for (int e = -4; e <= 4; e++) if (d < 92 || i == 2) m.set(Mth.floor(x + d * Math.cos(q) - e * Math.sin(q)), y, Mth.floor(z + d * Math.sin(q) + e * Math.cos(q)), walk.at(d, e, i, 0, 0)); }
        carousel(m, x, y, z);
        ferris(m, x, y, z - 126, 46);
        coaster(m, x + 92, y, z - 8);
        dropTower(m, x - 118, y, z - 66);
        bigTop(m, x - 112, y, z + 38, 34);
        pirateSwing(m, x - 56, y, z - 60);
        teacups(m, x + 48, y, z + 62);
        haunted(m, x - 40, y, z + 118, g);
        // Entrada com castelo, arco e letreiro de luzes.
        for (int e = -1; e <= 1; e += 2) {
            int u = x + e * 17;
            for (int v = 1; v < 27; v++) { int vv = v; m.disc(u, y + v, z + 164, 5, 7, (a, b, c, d, t) -> (vv % 6 < 3 ? Blocks.WHITE_CONCRETE : Blocks.PINK_CONCRETE).defaultBlockState()); }
            for (int v = 0; v < 18; v++) m.disc(u, y + 27 + v, z + 164, 0, 9 * (1 - v / 18.), (a, b, c, d, t) -> (Math.floorMod((int) (Math.atan2(c - z - 164, a - u) * 6 / Math.PI + 12), 2) == 0 ? Blocks.PURPLE_CONCRETE : Blocks.YELLOW_CONCRETE).defaultBlockState());
        }
        for (int e = -11; e <= 11; e++) for (int v = 1; v < 26; v++) for (int t = -2; t <= 2; t++) if (Math.hypot(e, v - 9) >= 10 && v > 9) m.set(x + e, y + v, z + 164 + t, Math.hypot(e, v - 9) < 11.4 ? Blocks.OCHRE_FROGLIGHT : v > 21 ? Blocks.MAGENTA_CONCRETE : Blocks.WHITE_CONCRETE);
        // Barracas do passeio: cada toldo com cor e serviço próprios.
        Block[] work = {Blocks.SMOKER, Blocks.CAKE, Blocks.TARGET, Blocks.JUKEBOX, Blocks.CAULDRON, Blocks.LOOM, Blocks.NOTE_BLOCK, Blocks.CRAFTING_TABLE};
        for (int i = 0; i < 24; i++) {
            double q = (i + .5) * Math.TAU / 24;
            int u = x + (int) (80 * Math.cos(q)), w = z + (int) (80 * Math.sin(q));
            if (blocked(m, u, y, w, 5)) continue;
            stall(m, u, y, w, CANDY[i % 8], work[i % 8], i);
            if (i % 3 == 0) m.mob(u, y + 1, w + 4, "minecraft:villager", null, 0, 0, 0, null);
        }
        for (int i = 0; i < 32; i++) {
            double q = i * Math.TAU / 32;
            int u = x + (int) (97 * Math.cos(q)), w = z + (int) (97 * Math.sin(q));
            if (blocked(m, u, y, w, 1)) continue;
            for (int v = 1; v < 7; v++) m.set(u, y + v, w, Blocks.POLISHED_BLACKSTONE_WALL);
            m.ball(u + .5, y + 8, w + .5, 1.3, 1.3, 1.3, 0, solid(i % 2 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.PEARLESCENT_FROGLIGHT));
        }
    }

    private static boolean blocked(SmpSculpt m, int x, int y, int z, int r) {
        for (int a = -r; a <= r; a += Math.max(1, r)) for (int b = -r; b <= r; b += Math.max(1, r)) for (int v = 2; v < 6; v++) { var q = m.get(x + a, y + v, z + b); if (q != null && !q.isAir()) return true; }
        return false;
    }

    private static void stall(SmpSculpt m, int x, int y, int z, Block c, Block work, int i) {
        for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) {
            m.set(x + a, y, z + b, Blocks.SPRUCE_PLANKS);
            int rise = i % 2 == 0 ? 0 : 3 - Math.max(Math.abs(a), Math.abs(b));
            m.set(x + a, y + 5 + rise, z + b, (a + 3) / 2 % 2 == 0 ? c : Blocks.WHITE_WOOL);
            if (Math.abs(a) == 3 && Math.abs(b) == 3) for (int v = 1; v < 5; v++) m.set(x + a, y + v, z + b, Blocks.SPRUCE_FENCE);
            else if (Math.abs(b) == 2 && Math.abs(a) < 3) m.set(x + a, y + 1, z + b, Blocks.STRIPPED_SPRUCE_LOG);
        }
        m.set(x, y + 1, z, work);
        m.set(x + 1, y + 1, z, Blocks.BARREL);
        m.set(x, y + 4, z, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
    }

    private static void carousel(SmpSculpt m, int x, int y, int z) {
        m.disc(x, y + 1, z, 0, 17, mix(Blocks.RED_CONCRETE, 1));
        m.disc(x, y + 1, z, 0, 16, (a, b, c, d, t) -> (Math.floorMod((int) (Math.atan2(c - z, a - x) * 8 / Math.PI + 16), 2) == 0 ? Blocks.WHITE_CONCRETE : Blocks.PINK_CONCRETE).defaultBlockState());
        for (int v = 2; v < 14; v++) m.disc(x, y + v, z, 0, 3.5, v % 4 == 0 ? solid(Blocks.GOLD_BLOCK) : solid(Blocks.QUARTZ_BLOCK));
        for (int v = 0; v < 10; v++) { double r = 18 * (1 - v / 10.); m.disc(x, y + 13 + v, z, Math.max(0, r - 2.4), r, (a, b, c, d, t) -> (Math.floorMod((int) (Math.atan2(c - z, a - x) * 8 / Math.PI + 16), 2) == 0 ? Blocks.RED_CONCRETE : Blocks.YELLOW_CONCRETE).defaultBlockState()); }
        m.disc(x, y + 12, z, 16.5, 18, mix(Blocks.OCHRE_FROGLIGHT, 50, Blocks.GOLD_BLOCK, 50));
        m.ball(x, y + 25, z, 2, 2, 2, 0, solid(Blocks.GOLD_BLOCK));
        for (int i = 0; i < 12; i++) {
            double q = i * Math.TAU / 12, r = i % 2 == 0 ? 13 : 8.5, c = Math.cos(q), k = Math.sin(q);
            int hx = Mth.floor(x + .5 + r * c), hz = Mth.floor(z + .5 + r * k), hy = y + 3 + i % 3;
            for (int v = 2; v < 14; v++) m.set(hx, y + v, hz, v % 2 == 0 ? Blocks.GOLD_BLOCK : Blocks.CHAIN);
            var coat = CANDY[i % 8];
            for (int e = -1; e <= 2; e++) { int u = Mth.floor(hx + .5 - e * k), w = Mth.floor(hz + .5 + e * c); m.set(u, hy + 1, w, e == 0 ? Blocks.GOLD_BLOCK : coat); if (e == -1 || e == 1) m.set(u, hy, w, Blocks.WHITE_CONCRETE); if (e == 2) { m.set(u, hy + 2, w, coat); m.set(u, hy + 3, w, Blocks.WHITE_CONCRETE); } }
        }
    }

    private static void ferris(SmpSculpt m, int x, int y, int z, int r) {
        double cy = y + r + 9;
        for (int face = -1; face <= 1; face += 2) {
            double fz = z + face * 5 + .5;
            for (int i = 0; i < 360; i++) {
                double q = i * Math.PI / 180;
                m.set(Mth.floor(x + r * Math.cos(q)), Mth.floor(cy + r * Math.sin(q)), Mth.floor(fz), i % 9 == 0 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.WHITE_CONCRETE);
                m.set(Mth.floor(x + (r - 7) * Math.cos(q)), Mth.floor(cy + (r - 7) * Math.sin(q)), Mth.floor(fz), Blocks.RED_CONCRETE);
            }
            for (int i = 0; i < 16; i++) { double q = i * Math.PI / 8; m.line(x, cy, fz, x + r * Math.cos(q), cy + r * Math.sin(q), fz, (i % 2 == 0 ? Blocks.WHITE_CONCRETE : Blocks.LIGHT_BLUE_CONCRETE).defaultBlockState()); }
            for (int e = -1; e <= 1; e += 2) m.tube(x + e * r * .55, y, z + face * 11, x, cy, z + face * 7, 1.7, 1.4, 0, solid(Blocks.IRON_BLOCK));
        }
        m.tube(x, cy, z - 8, x, cy, z + 8, 3.6, 3.6, 0, solid(Blocks.GOLD_BLOCK));
        for (int i = 0; i < 16; i++) {
            double q = i * Math.PI / 8 + Math.PI / 16;
            int gx = Mth.floor(x + r * Math.cos(q)), gy = Mth.floor(cy + r * Math.sin(q)) - 5;
            for (int k = -5; k <= 5; k++) m.set(gx, gy + 5, z + k, Blocks.IRON_BLOCK);
            for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int v = 0; v < 5; v++) {
                boolean corner = Math.abs(a) == 2 && Math.abs(b) == 2, edge = Math.abs(a) == 2 || Math.abs(b) == 2;
                m.set(gx + a, gy + v, z + b, v == 0 || v == 4 ? CANDY[i % 8] : corner ? Blocks.IRON_BLOCK : edge ? v == 1 ? CANDY[i % 8] : Blocks.AIR : Blocks.AIR);
            }
        }
        m.box(x - 12, y + 1, z - 6, x + 12, y + 1, z + 9, Blocks.SMOOTH_QUARTZ);
    }

    /** Montanha-russa que funciona: trilhos elétricos num circuito fechado de treliça de madeira. */
    private static void coaster(SmpSculpt m, int cx, int y, int cz) {
        var way = new ArrayList<int[]>();
        int[][] corners = {{-20, 70}, {60, 70}, {60, -70}, {34, -70}, {34, 44}, {8, 44}, {8, -70}, {-20, -70}, {-20, 70}};
        for (int i = 0; i + 1 < corners.length; i++) {
            int dx = Integer.signum(corners[i + 1][0] - corners[i][0]), dz = Integer.signum(corners[i + 1][1] - corners[i][1]);
            for (int a = corners[i][0], b = corners[i][1]; a != corners[i + 1][0] || b != corners[i + 1][1]; a += dx, b += dz) way.add(new int[]{a, b, 0});
        }
        int n = way.size();
        // Perfil: estação plana, subida longa e morros cada vez menores. Curvas sempre niveladas.
        for (int i = 0; i < n; i++) {
            double t = i / (double) n, h = t < .06 ? 0 : t < .22 ? (t - .06) / .16 * 34 : 34 * Math.pow(1 - (t - .22) / .78, .8) * (.62 + .38 * Math.cos((t - .22) / .78 * Math.PI * 11));
            way.get(i)[2] = (int) Math.round(Math.max(0, h));
        }
        for (int pass = 0; pass < 60; pass++) for (int i = 0; i < n; i++) {
            var p = way.get(i); var q = way.get((i + 1) % n); var o = way.get((i + n - 1) % n);
            boolean bend = q[0] - p[0] != p[0] - o[0] || q[1] - p[1] != p[1] - o[1];
            if (bend) { int k = Math.min(p[2], Math.min(q[2], o[2])); p[2] = q[2] = o[2] = k; }
            if (q[2] > p[2] + 1) q[2] = p[2] + 1;
            if (p[2] > q[2] + 1) p[2] = q[2] + 1;
            if (p[2] < o[2] && p[2] < q[2] && o[2] == q[2]) o[2] = q[2] = p[2];
            if (p[2] > o[2] && p[2] > q[2]) p[2] = Math.max(o[2], q[2]);
        }
        for (int i = 0; i < n; i++) {
            var o = way.get((i + n - 1) % n); var p = way.get(i); var q = way.get((i + 1) % n);
            int x = cx + p[0], z = cz + p[1], h = y + 4 + p[2];
            boolean ew = q[0] != p[0] && o[0] != p[0], ns = q[1] != p[1] && o[1] != p[1];
            RailShape shape;
            if (ew || ns) {
                var up = q[2] > p[2] ? q : o[2] > p[2] ? o : null;
                shape = up == null ? ew ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH : ew ? up[0] > p[0] ? RailShape.ASCENDING_EAST : RailShape.ASCENDING_WEST : up[1] > p[1] ? RailShape.ASCENDING_SOUTH : RailShape.ASCENDING_NORTH;
                m.set(x, h + 1, z, Blocks.POWERED_RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT, shape).setValue(BlockStateProperties.POWERED, true));
            } else {
                boolean east = q[0] > p[0] || o[0] > p[0], south = q[1] > p[1] || o[1] > p[1];
                shape = south ? east ? RailShape.SOUTH_EAST : RailShape.SOUTH_WEST : east ? RailShape.NORTH_EAST : RailShape.NORTH_WEST;
                m.set(x, h + 1, z, Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE, shape));
            }
            m.set(x, h, z, Blocks.REDSTONE_BLOCK);
            boolean along = q[1] != p[1];
            for (int e = -1; e <= 1; e += 2) m.set(x + (along ? e : 0), h, z + (along ? 0 : e), Blocks.RED_CONCRETE);
            if (i % 5 == 0) for (int e = -1; e <= 1; e += 2) for (int v = h - 1; v > y; v--) m.set(x + (along ? e * 2 : 0), v, z + (along ? 0 : e * 2), Blocks.STRIPPED_SPRUCE_LOG);
            else for (int e = -1; e <= 1; e += 2) for (int v = h - 1; v > y; v -= 5) m.set(x + (along ? e * 2 : 0), v, z + (along ? 0 : e * 2), Blocks.SPRUCE_FENCE);
        }
        // Estação com carrinhos e escada.
        int sx = cx - 14, sz = cz + 70;
        m.box(sx - 6, y + 4, sz + 1, sx + 12, y + 4, sz + 6, Blocks.SPRUCE_PLANKS);
        for (int i = 0; i < 5; i++) m.box(sx, y + i, sz + 11 - i, sx + 3, y + i, sz + 11 - i, Blocks.SPRUCE_PLANKS);
        for (int u = -6; u <= 12; u += 6) for (int v = 5; v < 11; v++) m.set(sx + u, y + v, sz + 6, Blocks.STRIPPED_DARK_OAK_LOG);
        for (int u = -7; u <= 13; u++) for (int w = -3; w <= 7; w++) m.set(sx + u, y + 11, sz + w, (u & 2) == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL);
        for (int i = 0; i < 3; i++) m.mob(sx + i * 2, y + 5, sz, "minecraft:minecart", null, 0, 0, 0, null);
        m.set(sx - 5, y + 5, sz + 5, Blocks.BARREL);
    }

    private static void dropTower(SmpSculpt m, int x, int y, int z) {
        for (int v = 1; v < 74; v++) for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.abs(a) == 2 && Math.abs(b) == 2 || v % 6 == 0 && (Math.abs(a) == 2 || Math.abs(b) == 2)) m.set(x + a, y + v, z + b, v / 6 % 2 == 0 ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE);
        // Elevador de água no miolo e plataforma com bacia de queda livre em volta.
        for (int v = 1; v < 66; v++) { m.set(x, y + v, z, Blocks.WATER); for (int[] e : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (v > 3) m.set(x + e[0], y + v, z + e[1], Blocks.LIGHT_BLUE_STAINED_GLASS); }
        m.set(x, y, z, Blocks.SOUL_SAND);
        m.disc(x, y + 65, z, 1.5, 6, solid(Blocks.YELLOW_CONCRETE));
        m.disc(x, y + 1, z, 5, 11, solid(Blocks.WATER));
        m.disc(x, y, z, 5, 11, solid(Blocks.SMOOTH_QUARTZ));
        m.disc(x, y + 1, z, 11, 12.4, solid(Blocks.LIGHT_BLUE_CONCRETE));
        for (int k = 4; k < 14; k++) for (int e = -1; e <= 1; e++) m.set(x + e, y + 1, z + k, Blocks.SMOOTH_QUARTZ);
        m.ball(x + .5, y + 77, z + .5, 4, 4, 4, 0, mix(Blocks.OCHRE_FROGLIGHT, 60, Blocks.RED_CONCRETE, 40));
    }

    private static void bigTop(SmpSculpt m, int x, int y, int z, int r) {
        Paint stripe = (a, b, c, d, t) -> (Math.floorMod((int) (Math.atan2(c - z, a - x) * 12 / Math.PI + 24), 2) == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL).defaultBlockState();
        for (int v = 1; v < 12; v++) { int vv = v; m.disc(x, y + v, z, r - 1.2, r, (a, b, c, d, t) -> a > x && Math.abs(c - z) < 5 && vv < 8 ? Blocks.AIR.defaultBlockState() : stripe.at(a, b, c, d, t)); }
        for (int v = 0; v < 26; v++) { double q = (r + 2) * Math.pow(1 - v / 26., 1.3); m.disc(x, y + 12 + v, z, Math.max(0, q - 2.6), q, stripe); }
        m.disc(x, y, z, 0, r, mix(Blocks.SMOOTH_SANDSTONE, 50, Blocks.SAND, 50));
        m.disc(x, y + 1, z, 11, 12.3, solid(Blocks.RED_CONCRETE));
        for (int i = 0; i < 4; i++) { double q = i * Math.PI / 2 + .78; m.tube(x + 16 * Math.cos(q), y, z + 16 * Math.sin(q), x + 12 * Math.cos(q), y + 24, z + 12 * Math.sin(q), .9, .9, 0, solid(Blocks.STRIPPED_SPRUCE_LOG)); }
        for (int k = 0; k < 4; k++) { int kk = k; m.disc(x, y + 1 + k, z, 20 + k * 3, r - 1.5, (a, b, c, d, t) -> a > x && Math.abs(c - z) < 6 ? null : (kk % 2 == 0 ? Blocks.OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState()); }
        for (int i = 0; i < 8; i++) { double q = i * Math.PI / 4; m.set(x + (int) (14 * Math.cos(q)), y + 13, z + (int) (14 * Math.sin(q)), Blocks.OCHRE_FROGLIGHT); }
        for (int v = 0; v < 9; v++) m.set(x, y + 38 + v, z, Blocks.SPRUCE_FENCE);
        for (int a = 1; a < 6; a++) for (int b = 0; b < 3; b++) m.set(x + a, y + 44 + b, z, Blocks.RED_WOOL);
        m.set(x, y + 1, z, Blocks.JUKEBOX);
    }

    private static void pirateSwing(SmpSculpt m, int x, int y, int z) {
        for (int f = -1; f <= 1; f += 2) for (int e = -1; e <= 1; e += 2) m.tube(x + e * 14, y, z + f * 8, x, y + 30, z + f * 7, 1.2, 1.2, 0, solid(Blocks.PURPLE_CONCRETE));
        m.tube(x, y + 30, z - 8, x, y + 30, z + 8, 1.6, 1.6, 0, solid(Blocks.GOLD_BLOCK));
        for (int u = -12; u <= 12; u++) for (int w = -4; w <= 4; w++) {
            double lift = u * u / 24.;
            int half = 4 - Math.max(0, Math.abs(u) - 8);
            if (Math.abs(w) > half) continue;
            int hy = y + 5 + (int) lift;
            m.set(x + u, hy, z + w, Blocks.DARK_OAK_PLANKS);
            if (Math.abs(w) == half) { m.set(x + u, hy + 1, z + w, Blocks.RED_CONCRETE); m.set(x + u, hy + 2, z + w, Blocks.GOLD_BLOCK); }
            else if (u % 3 == 0) m.set(x + u, hy + 1, z + w, Blocks.SPRUCE_STAIRS);
        }
        for (int f = -1; f <= 1; f += 2) for (int e = -1; e <= 1; e += 2) m.line(x, y + 30, z + f * 5, x + e * 9, y + 9, z + f * 4, Blocks.IRON_BLOCK.defaultBlockState());
        for (int f = -3; f <= 3; f++) for (int u = -16; u <= 16; u++) if (Math.abs(f) == 3 || Math.abs(u) == 16) m.set(x + u, y + 1, z + f * 4, Blocks.IRON_BARS);
    }

    private static void teacups(SmpSculpt m, int x, int y, int z) {
        m.disc(x, y + 1, z, 0, 19, (a, b, c, d, t) -> (Math.floorMod((int) (Math.hypot(a - x, c - z) / 2 + Math.atan2(c - z, a - x) * 3), 2) == 0 ? Blocks.CYAN_CONCRETE : Blocks.WHITE_CONCRETE).defaultBlockState());
        for (int i = 0; i < 7; i++) {
            double q = i * Math.TAU / 6, r = i == 6 ? 0 : 13;
            int u = x + (int) (r * Math.cos(q)), w = z + (int) (r * Math.sin(q));
            var c = solid(CANDY[i]);
            m.disc(u, y + 2, w, 0, 4.4, solid(Blocks.WHITE_CONCRETE));
            for (int v = 3; v < 6; v++) m.disc(u, y + v, w, 2.3, 3.6, v == 4 ? solid(Blocks.WHITE_CONCRETE) : c);
            m.set(u, y + 3, w, Blocks.GOLD_BLOCK);
            m.set(u + 4, y + 4, w, CANDY[i]);
            for (int v = 3; v < 5; v++) m.set(u, y + v, w + 3, Blocks.AIR);
        }
    }

    private static void haunted(SmpSculpt m, int x, int y, int z, SplittableRandom g) {
        var style = new Style(new Block[]{Blocks.DEEPSLATE_BRICKS, Blocks.BLACKSTONE, Blocks.WARPED_PLANKS}, Blocks.DARK_OAK_LOG, new Block[]{Blocks.WARPED_STAIRS, Blocks.DEEPSLATE_TILE_STAIRS}, Blocks.DARK_OAK_PLANKS, Blocks.POLISHED_BLACKSTONE, Blocks.PURPLE_STAINED_GLASS_PANE, Blocks.WARPED_DOOR, Blocks.WARPED_FENCE, Blocks.SOUL_LANTERN);
        house(m, x, y, z, 21, 15, 10, 2, style, g);
        house(m, x + 15, y, z + 2, 9, 9, 10, 2, style, g);
        for (int v = 1; v < 26; v++) m.box(x - 13, y + v, z - 4, x - 7, y + v, z + 2, (a, b, c, d, t) -> a == x - 13 || a == x - 7 || c == z - 4 || c == z + 2 ? (b % 7 == 4 && (a == x - 10 || c == z - 1) ? Blocks.PURPLE_STAINED_GLASS : Blocks.DEEPSLATE_BRICKS).defaultBlockState() : Blocks.AIR.defaultBlockState());
        for (int k = 0; k < 9; k++) m.box(x - 14 + k / 2, y + 26 + k, z - 5 + k / 2, x - 6 - k / 2, y + 26 + k, z + 3 - k / 2, Blocks.WARPED_PLANKS);
        for (int i = 0; i < 9; i++) m.set(x - 9 + i * 2, y + 1, z - 13, i % 2 == 0 ? Blocks.JACK_O_LANTERN : Blocks.COBWEB);
    }

    // ------------------------------------------------------------------ vila pirata

    private static double pirateLand(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        if (inland < 1) return Double.NaN;
        double r = s.r(), cove = Math.hypot(dx * .9, dz - r * .82) - r * .42;
        if (cove > 210 || inland > cove + 40 && cove > 200) return Double.NaN;
        // Degraus em volta da enseada, com falésia por trás, como na referência.
        double n = 5 * s.n(x, z, 40, 1), c = cove + n;
        double h = c < 9 ? 64 + c * .1 : c < 40 ? 66 : c < 47 ? 66 + (c - 40) * 1.3 : c < 80 ? 75 : c < 88 ? 75 + (c - 80) * 1.4 : c < 124 ? 86 : 86 + 26 * fade((c - 124) / 22);
        // Rampas largas para subir a pé.
        double a = Math.atan2(dx, -(dz - r * .82));
        for (double q : new double[]{-.62, 0, .62}) { double off = Math.abs(a - q) * (r * .42 + cove); if (off < 7) h = 65 + Math.clamp((c - 26) / 78, 0, 1) * 21 + 26 * fade((c - 124) / 44); }
        return h + (nat - h) * fade((cove - 140) / 60);
    }

    private static void pirateTown(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        double r = s.r(), bx = s.x(), bz = s.z() + r * .82, cr = r * .42;
        String[] named = {"pirata_porto_taberna", "pirata_porto_armaria", "pirata_porto_cartas", "pirata_porto_oficina", "pirata_porto_longhouse", "pirata_porto_moradia", "pirata_porto_alojamento"};
        double[][] rows = {{24, 24}, {63, 21}, {106, 22}};
        var roads = mix(Blocks.COARSE_DIRT, 30, Blocks.PACKED_MUD, 30, Blocks.GRAVEL, 25, Blocks.SPRUCE_PLANKS, 15);
        int placed = 0;
        for (var row : rows) {
            double d = cr + row[0];
            int n = (int) (d * 2.5 / row[1]);
            for (int i = 0; i <= n; i++) {
                double a = -1.25 + 2.5 * i / n + g.nextDouble(-.02, .02);
                double k = d / Math.sqrt(Mth.square(.9 * Math.sin(a)) + Mth.square(Math.cos(a)));
                int x = (int) (bx + k * Math.sin(a)), z = (int) (bz - k * Math.cos(a)), y = m.ground.applyAsInt(x, z);
                if (y < 64 || s.island().interior(x, z) < 6) continue;
                boolean ramp = false;
                for (double q : new double[]{-.62, 0, .62}) ramp |= Math.abs(a - q) * d < 17;
                if (ramp) continue;
                int facing = Math.abs(a) < .8 ? 0 : a < 0 ? 3 : 1;
                boolean ready = row[0] > 100 && placed < named.length && i % 3 == 1;
                if (ready) m.model(null, named[placed++], facing, x, y, z, true);
                else house(m, x, y, z, 7 + 2 * g.nextInt(3), 7 + 2 * g.nextInt(3), g.nextInt(3) > 0 ? 10 : 5, facing, PIRATE, g);
                if (g.nextInt(3) == 0) m.mob((int) (x - 9 * Math.sin(a)), y + 1, (int) (z + 9 * Math.cos(a)), "minecraft:villager", null, 0, 0, 0, null);
            }
            for (int i = 0; i < 44; i++) {
                double a0 = -1.25 + 2.5 * i / 44, a1 = a0 + 2.5 / 44, k = d - 12;
                road(m, bx + k / .95 * Math.sin(a0), bz - k * Math.cos(a0), bx + k / .95 * Math.sin(a1), bz - k * Math.cos(a1), 2, roads);
                if (i % 4 == 0) lamp(m, (int) (bx + (k - 3) / .95 * Math.sin(a0)), (int) (bz - (k - 3) * Math.cos(a0)), Blocks.DARK_OAK_FENCE, Blocks.LANTERN);
            }
        }
        // Cais, mercado de toldos vermelhos sobre palafitas e o grande navio.
        pier(m, (int) bx, (int) (bz - cr - 6), 0, 1, 96);
        for (int e = -1; e <= 1; e += 2) {
            pier(m, (int) bx, (int) (bz - cr + 38), e, 0, 46);
            for (int i = 0; i < 4; i++) {
                int x = (int) bx + e * (14 + i * 11), z = (int) (bz - cr + 31);
                stall(m, x, 64, z, i % 2 == 0 ? Blocks.RED_WOOL : Blocks.BLACK_WOOL, new Block[]{Blocks.SMOKER, Blocks.BARREL, Blocks.ANVIL, Blocks.CARTOGRAPHY_TABLE}[i], i);
                for (int a = -3; a <= 3; a += 6) for (int b = -3; b <= 3; b += 6) for (int v = 63; v > Math.max(35, m.ground.applyAsInt(x + a, z + b)); v--) m.set(x + a, v, z + b, Blocks.DARK_OAK_LOG);
            }
        }
        galleon(m, (int) bx + 24, 63, (int) (bz - cr + 84));
        m.model(null, "longship", 0, (int) bx - 27, 62, (int) (bz - cr + 80), false);
        // Mastros com bandeira de caveira nas pontas da enseada e fogueira central.
        for (int e = -1; e <= 1; e++) {
            double a = e * 1.0;
            int x = (int) (bx + (cr + 47) / .95 * Math.sin(a)), z = (int) (bz - (cr + 47) * Math.cos(a)), y = m.ground.applyAsInt(x, z);
            for (int v = 0; v < 38; v++) m.set(x, y + v, z, Blocks.DARK_OAK_LOG);
            flag(m, x, y + 24, z);
        }
    }

    private static final String[] JOLLY = {"...............", "....#######....", "...#########...", "...##..#..##...", "...##..#..##...", "...####.####...", "....#######....", ".#...#.#.#...#.", "..##.......##..", "....###.###....", "..##.......##..", ".#...........#."};

    private static void flag(SmpSculpt m, int x, int y, int z) {
        for (int v = 0; v < 12; v++) for (int u = 0; u < 15; u++) m.set(x + 1 + u, y + v, z + (int) Math.round(Math.sin(u / 2.6)), JOLLY[11 - v].charAt(u) == '#' ? Blocks.WHITE_WOOL : Blocks.BLACK_WOOL);
    }

    /** Galeão pirata: casco curvo, três mastros, velas negras, castelo de popa e camarote. */
    private static void galleon(SmpSculpt m, int x, int y, int z) {
        int half = 34;
        for (int k = -half; k <= half + 8; k++) {
            double t = k / (double) half, beam = 9.5 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, t), 2.6))) * (t < -.7 ? 1 - (-t - .7) * .7 : 1);
            if (k > half) beam = 0;
            int deck = 6 + (t < -.45 ? 7 : t > .6 ? 4 : 0);
            for (int v = -5; v <= deck; v++) {
                double w = beam * Math.min(1, .35 + .65 * Math.sqrt((v + 6) / 11.));
                for (int u = -(int) w; u <= (int) w; u++) {
                    boolean shell = Math.abs(u) >= (int) w - (v < -3 ? 9 : 0) || v == -5 || k == -half;
                    Block b = v == deck ? Blocks.SPRUCE_PLANKS : shell ? v == 3 || v == deck - 1 ? Blocks.STRIPPED_SPRUCE_LOG : v < 0 ? Blocks.DARK_OAK_WOOD : (v == 1 && k % 6 == 0 ? Blocks.AIR : Blocks.DARK_OAK_PLANKS) : Blocks.AIR;
                    m.set(x + u, y + v, z + k, b);
                }
                if (v == deck && (int) w > 0) for (int e = -1; e <= 1; e += 2) m.set(x + e * (int) w, y + v + 1, z + k, Blocks.DARK_OAK_FENCE);
            }
        }
        m.path(0, solid(Blocks.STRIPPED_DARK_OAK_LOG), new double[]{x, y + 10, z + half - 2, 1.2}, new double[]{x, y + 18, z + half + 20, .7});
        for (int[] p : new int[][]{{-20, 40}, {2, 54}, {21, 42}}) {
            for (int v = 5; v < p[1]; v++) m.set(x, y + v, z + p[0], Blocks.STRIPPED_SPRUCE_LOG);
            for (int s = 0; s < 2; s++) {
                int base = 14 + s * (p[1] - 14) / 2, h = (p[1] - 18) / 2, wide = s == 0 ? 14 : 10;
                for (int u = -wide; u <= wide; u++) { m.set(x + u, y + base + h, z + p[0], Blocks.SPRUCE_LOG); for (int v = 0; v < h; v++) m.set(x + u, y + base + v, z + p[0] + 1 + (int) Math.round(3 * Math.sin(Math.PI * v / h) * (1 - Mth.square(u / (wide + 3.)))), s == 0 && p[0] == 2 && v < 12 && Math.abs(u) < 8 && JOLLY[11 - v].charAt(u + 7) == '#' ? Blocks.WHITE_WOOL : Math.abs(u) == wide ? Blocks.RED_WOOL : Blocks.BLACK_WOOL); }
            }
        }
        flag(m, x, y + 54, z + 2);
        for (int e = -1; e <= 1; e += 2) m.set(x + e * 6, y + 14, z - half + 2, Blocks.LANTERN);
        m.loot = "minecraft:chests/shipwreck_treasure";
        for (int i = 0; i < 3; i++) m.set(x - 3 + i * 3, y - 2, z - 20, Blocks.CHEST);
        m.box(x - 2, y + 3, z - 14, x + 2, y + 6, z - 12, Blocks.AIR);
        for (int i = 0; i < 9; i++) m.box(x - 1, y + 6 - i, z - 9 - i, x + 1, y + 6 - i, z - 9 - i, Blocks.SPRUCE_PLANKS);
        for (int i = 0; i < 7; i++) for (int e = -1; e <= 1; e += 2) m.box(x + e * 5, y + 7 + i, z - 8 - i, x + e * 7, y + 7 + i, z - 8 - i, Blocks.SPRUCE_PLANKS);
    }

    // ------------------------------------------------------------------ santuários e acampamento

    /** Santuário dourado no cume da escalada. */
    static void summit(SmpSculpt m, int x, int y, int z) {
        m.loot = "minecraft:chests/end_city_treasure";
        m.disc(x, y, z, 0, 20, mix(Blocks.POLISHED_DIORITE, 40, Blocks.SMOOTH_QUARTZ, 45, Blocks.PACKED_ICE, 15));
        m.disc(x, y + 1, z, 0, 12, solid(Blocks.SMOOTH_QUARTZ));
        for (int i = 0; i < 12; i++) {
            double q = (i + .5) * Math.TAU / 12;
            int u = x + (int) Math.round(10.5 * Math.cos(q)), w = z + (int) Math.round(10.5 * Math.sin(q));
            for (int v = 2; v < 11; v++) m.set(u, y + v, w, v == 2 || v == 10 ? Blocks.GOLD_BLOCK : Blocks.QUARTZ_PILLAR);
        }
        for (int v = 0; v < 11; v++) { double q = 13 * Math.cos(v / 11. * Math.PI / 2); m.disc(x, y + 11 + v, z, v == 0 ? 9 : Math.max(0, q - 2.3), q, mix(Blocks.GOLD_BLOCK, 90, Blocks.OCHRE_FROGLIGHT, 10)); }
        for (int v = 22; v < 26; v++) m.set(x, y + v, z, v == 25 ? Blocks.SEA_LANTERN : Blocks.GOLD_BLOCK);
        m.disc(x, y + 2, z, 0, 3, solid(Blocks.GOLD_BLOCK));
        m.set(x, y + 3, z, Blocks.BEACON);
        m.set(x + 1, y + 3, z, Blocks.CHEST);
        m.set(x - 1, y + 3, z, Blocks.CHEST);
        m.set(x, y + 3, z + 1, Blocks.ENCHANTING_TABLE);
        m.mob(x, y + 2, z + 6, "luminousworld:yeti|minecraft:polar_bear", "Senhor do Cume", 260, 18, 2.2, null);
    }

    static void elephantShrine(SmpSculpt m, int x, int y, int z) {
        m.disc(x, y, z, 0, 15, mix(Blocks.MOSSY_STONE_BRICKS, 40, Blocks.STONE_BRICKS, 60));
        for (int i = 0; i < 8; i++) {
            double q = (i + .5) * Math.PI / 4;
            int u = x + (int) Math.round(11 * Math.cos(q)), w = z + (int) Math.round(11 * Math.sin(q));
            m.box(u - 1, y + 1, w - 1, u, y + 12, w, mix(Blocks.STONE_BRICKS, 60, Blocks.CRACKED_STONE_BRICKS, 20, Blocks.MOSSY_STONE_BRICKS, 20));
        }
        for (int k = 0; k < 7; k++) m.disc(x, y + 13 + k, z, k == 0 ? 7 : Math.max(0, 12 - k * 2), 14 - k * 2, k % 2 == 0 ? solid(Blocks.STONE_BRICKS) : solid(Blocks.GOLD_BLOCK));
        m.set(x, y + 1, z, Blocks.GOLD_BLOCK);
        m.set(x, y + 2, z, Blocks.OCHRE_FROGLIGHT);
        m.set(x + 2, y + 1, z, Blocks.CHEST);
    }

    static void diveCamp(SmpSculpt m, SmpRemake.Site s, SplittableRandom g) {
        // Um cais do lado de fora do anel; o baú sempre traz o capacete de mergulho.
        int x = s.x() + 40, z = s.z() + 262;
        while (z > s.z() + 170 && m.ground.applyAsInt(x, z) < 64) z--;
        pier(m, x, z - 4, 0, 1, 40);
        int y = m.ground.applyAsInt(x, z - 14);
        house(m, x + 9, 65, z + 8, 9, 9, 5, 1, WOOD, g);
        for (int a = 5; a < 14; a += 4) for (int b = 4; b < 13; b += 4) for (int v = 64; v > Math.max(30, m.ground.applyAsInt(x + a, z + b)); v--) m.set(x + a, v, z + b, Blocks.SPRUCE_LOG);
        m.loot = "tpirateswg:chests/mergulho";
        for (int i = 0; i < 2; i++) m.set(x - 1 + i * 2, 65, z + 20, Blocks.CHEST);
        m.mob(x, 65, z + 14, "minecraft:villager", "Mergulhador", 0, 0, 0, null);
        lamp(m, x, z - 14, Blocks.SPRUCE_FENCE, Blocks.LANTERN);
    }
}
