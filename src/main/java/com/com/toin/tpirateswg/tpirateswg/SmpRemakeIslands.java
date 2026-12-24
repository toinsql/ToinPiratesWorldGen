package com.com.toin.tpirateswg.tpirateswg;

import java.util.Map;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

import static com.com.toin.tpirateswg.tpirateswg.SmpRemake.fade;
import static com.com.toin.tpirateswg.tpirateswg.SmpSculpt.*;

/** Ilhas de natureza gigante do remake: relevo, árvores colossais, fósseis, agulhas, teias, cactos e far lands. */
final class SmpRemakeIslands {
    private static final BlockState FALL = Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, 8);
    private static final Paint ROCK = mix(Blocks.STONE, 46, Blocks.ANDESITE, 22, Blocks.COBBLESTONE, 12, Blocks.TUFF, 14, Blocks.MOSSY_COBBLESTONE, 6);
    private static final Paint BONE = mix(Blocks.BONE_BLOCK, 82, Blocks.CALCITE, 14, Blocks.DIORITE, 4);

    static void register(Map<String, SmpRemake.Rework> all) {
        all.put("little_garden", new SmpRemake.Rework().relief(SmpRemakeIslands::garden, soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE)).build(SmpRemakeIslands::gardenBuild).bare((dx, dz) -> NaturalIslands.noise(31L, dx / 150, dz / 150) > .04));
        all.put("montanhas_de_gelo", new SmpRemake.Rework().relief(SmpRemakeIslands::icePeaks, SmpRemakeIslands::iceSkin));
        all.put("ilha_da_escalada", new SmpRemake.Rework().relief(SmpRemakeIslands::climb, SmpRemakeIslands::climbSkin).build(SmpRemakeIslands::climbBuild).alone());
        all.put("ilha_da_cachoeira", new SmpRemake.Rework().relief(SmpRemakeIslands::falls, soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE)).build(SmpRemakeIslands::fallsBuild).bare((dx, dz) -> dz > -34 && dz < 260 && Math.abs(dx) < 76 + Math.max(0, dz) * .35));
        all.put("ilha_do_redemoinho_de_areia", new SmpRemake.Rework().relief(SmpRemakeIslands::sandHole, SmpRemakeIslands::sandSkin).dry(175).build(SmpRemakeIslands::sandHall));
        all.put("ilha_dos_redemoinhos", new SmpRemake.Rework().relief(SmpRemakeIslands::whirlRing, soil(Blocks.STONE, Blocks.STONE, Blocks.STONE)).build(SmpRemakeIslands::whirlBuild).alone());
        all.put("cactos_finados", new SmpRemake.Rework().relief(SmpRemakeIslands::cactusLand, SmpRemakeIslands::cactusSkin).build(SmpRemakeTowns::whiskyPeak));
        all.put("ilha_elefante", new SmpRemake.Rework().build(SmpRemakeIslands::elephant).finish((s, c) -> turf(c, 88, 74, 1)).alone());
        all.put("ilha_da_mao", new SmpRemake.Rework().relief(SmpRemakeIslands::palm, soil(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.STONE)).build(SmpRemakeIslands::hand).finish((s, c) -> turf(c, 100, 60, 2)));
        all.put("ilha_da_arvore_da_vida", new SmpRemake.Rework().build(SmpRemakeIslands::lifeTree).finish((s, c) -> dapple(c)).alone());
        all.put("ilha_da_arvore_gigante", new SmpRemake.Rework().build(SmpRemakeIslands::giantTree).finish((s, c) -> dapple(c)));
        all.put("massive_garden", new SmpRemake.Rework().build((m, s) -> m.scatter(92, 120, (t, x, z, r) -> massive(t, s, x, z, r))).finish((s, c) -> dapple(c)));
        all.put("ilha_das_flores_gigantes", new SmpRemake.Rework().build((m, s) -> m.scatter(30, 26, (t, x, z, r) -> flower(t, s, x, z, r))));
        all.put("ilha_das_aranhas", new SmpRemake.Rework().build(SmpRemakeIslands::spiders).green(1));
        all.put("ilha_dos_insetos", new SmpRemake.Rework().build((m, s) -> m.scatter(58, 40, (t, x, z, r) -> termites(t, s, x, z, r))));
        all.put("selva_exotica", new SmpRemake.Rework().build(SmpRemakeIslands::exotic).soft().green(3));
        all.put("ilha_das_agulhas_magneticas", new SmpRemake.Rework().build((m, s) -> m.scatter(62, 60, (t, x, z, r) -> needle(t, s, x, z, r))));
        all.put("ilha_do_velho_oeste", new SmpRemake.Rework().build((m, s) -> m.scatter(48, 44, (t, x, z, r) -> spike(t, s, x, z, r))));
        all.put("cemiterio_das_baleias", new SmpRemake.Rework().build((m, s) -> m.scatter(150, 95, (t, x, z, r) -> whaleAt(t, s, x, z, r, false))));
        all.put("ilha_dos_fosseis_subaquaticos", new SmpRemake.Rework().build(SmpRemakeIslands::seaFossils));
        all.put("fortaleza_subaquatica", new SmpRemake.Rework());
        all.put("ilha_de_cabeca_para_baixo", new SmpRemake.Rework().volume(SmpRemakeIslands::inverted).build(SmpRemakeIslands::invertedBuild).finish((s, c) -> underlit(c)).alone());
        all.put("far_islands", new SmpRemake.Rework().volume(SmpFarLands::fill).build(SmpFarLands::build).alone());
        all.put("bioma_mojave_desert", new SmpRemake.Rework().relief(SmpRemakeIslands::redDunes, SmpRemakeIslands::redDuneSkin));
        all.put("ilha_de_poseidon", new SmpRemake.Rework().build(SmpRemakeIslands::trident));
        all.put("jaya", new SmpRemake.Rework().build(SmpRemakeIslands::skullRock));
        all.put("ilha_de_fogo", new SmpRemake.Rework().finish(SmpRemakeIslands::burn));
        all.put("ilha_dos_olhos", new SmpRemake.Rework().build((m, s) -> m.scatter(90, 40, (t, x, z, r) -> eyeStalk(t, s, x, z, r))));
    }

    static SmpRemake.Skin soil(Block top, Block under, Block cliff) {
        return (s, x, y, z, h, slope) -> {
            if (h < 62) return y > h - 4 ? (h > 54 ? Blocks.SAND : Blocks.GRAVEL).defaultBlockState() : null;
            if (slope > 3) return ROCK.at(x, y, z, 0, 0);
            if (h <= 64) return y > h - 4 ? Blocks.SAND.defaultBlockState() : null;
            return y == h ? top.defaultBlockState() : y > h - 4 ? under.defaultBlockState() : null;
        };
    }

    /** Grama nas partes quase planas do alto das esculturas, para o bioma plantar árvores nelas. */
    private static void turf(ChunkAccess chunk, int minY, int chance, int maxSlope) {
        var cp = chunk.getPos();
        var p = new BlockPos.MutableBlockPos();
        var h = new int[256];
        for (int i = 0; i < 256; i++) h[i] = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cp.getBlockX(i >> 4), cp.getBlockZ(i & 15));
        for (int i = 0; i < 256; i++) {
            if (h[i] < minY) continue;
            int u = i >> 4, v = i & 15, x = cp.getBlockX(u), z = cp.getBlockZ(v);
            if (Math.abs(h[i] - h[Math.min(15, u + 1) << 4 | v]) > maxSlope || Math.abs(h[i] - h[u << 4 | Math.min(15, v + 1)]) > maxSlope) continue;
            if (NaturalIslands.noise(77L, x / 19., z / 19.) * 50 + 50 > chance + 12) continue;
            var b = chunk.getBlockState(p.set(x, h[i], z));
            if (!b.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) && !b.is(Blocks.COBBLESTONE) && !b.is(Blocks.MOSSY_COBBLESTONE) && !b.is(Blocks.MOSS_BLOCK)) continue;
            chunk.setBlockState(p, Blocks.GRASS_BLOCK.defaultBlockState(), false);
            for (int k = 1; k < 3; k++) chunk.setBlockState(p.set(x, h[i] - k, z), Blocks.DIRT.defaultBlockState(), false);
        }
    }

    /** Claridade filtrada sob copas colossais: luz invisível em grade, só onde há teto de folhas acima. */
    static void dapple(ChunkAccess chunk) {
        var cp = chunk.getPos();
        var p = new BlockPos.MutableBlockPos();
        var light = Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 14);
        for (int i = 0; i < 4; i++) {
            int x = cp.getBlockX(4 + (i & 1) * 8), z = cp.getBlockZ(4 + (i >> 1) * 8), top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            for (int y = 67; y < top - 2; y += 9) if (chunk.getBlockState(p.set(x, y, z)).isAir()) chunk.setBlockState(p, light, false);
        }
    }

    /** O chão pendurado fica na sombra de si mesmo: luz invisível logo abaixo dele. */
    static void underlit(ChunkAccess chunk) {
        var cp = chunk.getPos();
        var p = new BlockPos.MutableBlockPos();
        var light = Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 15);
        for (int i = 0; i < 4; i++) {
            int x = cp.getBlockX(4 + (i & 1) * 8), z = cp.getBlockZ(4 + (i >> 1) * 8), y = 80, top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            while (y < top && chunk.getBlockState(p.set(x, y, z)).isAir()) y++;
            if (y >= top) continue;
            for (int d : new int[]{3, 13, 23}) if (y - d > 66) chunk.setBlockState(p.set(x, y - d, z), light, false);
        }
    }

    private static boolean land(SmpRemake.Site s, int x, int z, double inland) { return s.island().interior(x, z) > inland; }

    // ------------------------------------------------------------------ árvores

    /** Pontos do tronco e de cada galho {x, y, z, raio}. Consome o sorteio na ordem de sempre: arvores ja geradas nao mudam. */
    static java.util.List<double[][]> treeShape(double x, double y, double z, double h, double r, double crown, int limbs, double droop, SplittableRandom g) {
        return tree(null, x, y, z, h, r, crown, limbs, droop, null, null, g);
    }

    static java.util.List<double[][]> tree(SmpSculpt m, double x, double y, double z, double h, double r, double crown, int limbs, double droop,
                     Paint bark, Paint leaf, SplittableRandom g) {
        double bend = r * 1.2, ba = g.nextDouble(Math.TAU);
        double tx = x + bend * Math.cos(ba), tz = z + bend * Math.sin(ba);
        var shape = new java.util.ArrayList<double[][]>();
        shape.add(new double[][]{{x, y - 8, z, r * 1.75}, {x, y + h * .1, z, r * 1.2}, {(x + tx) / 2, y + h * .5, (z + tz) / 2, r * .86}, {tx, y + h * .86, tz, r * .5}});
        if (m != null) m.path(.08, bark, shape.getFirst());
        int roots = 6 + g.nextInt(4);
        for (int i = 0; i < roots; i++) {
            double a = Math.TAU * i / roots + g.nextDouble(-.25, .25), l = r * g.nextDouble(2.7, 4.2);
            if (m != null) m.path(.12, bark, new double[]{x + r * .7 * Math.cos(a), y + h * .1, z + r * .7 * Math.sin(a), r * .5},
                    new double[]{x + l * .55 * Math.cos(a), y + r * .5, z + l * .55 * Math.sin(a), r * .36},
                    new double[]{x + l * Math.cos(a + .2), y - r * .5, z + l * Math.sin(a + .2), r * .2});
        }
        for (int i = 0; i < limbs; i++) {
            double a = i * 2.39996 + g.nextDouble(-.3, .3), t = .5 + .36 * i / Math.max(1, limbs - 1);
            double reach = crown * g.nextDouble(.52, .92) * (1.12 - .42 * i / limbs);
            double sx = x + (tx - x) * t, sz = z + (tz - z) * t, sy = y + h * t;
            double ex = sx + reach * Math.cos(a), ez = sz + reach * Math.sin(a), ey = sy + h * g.nextDouble(.12, .24) - droop * reach;
            shape.add(new double[][]{{sx, sy, sz, r * .42}, {sx + reach * .5 * Math.cos(a + .12), sy + h * .07, sz + reach * .5 * Math.sin(a + .12), r * .28}, {ex, ey, ez, Math.max(1, r * .13)}});
            double c = crown * g.nextDouble(.3, .42);
            if (m == null) continue;
            m.path(.08, bark, shape.getLast());
            m.canopy(ex, ey + c * .18, ez, c, c * .5, c, leaf);
            m.canopy(sx + reach * .55 * Math.cos(a), ey + c * .34, sz + reach * .55 * Math.sin(a), c * .9, c * .46, c * .9, leaf);
        }
        if (m != null) m.canopy(tx, y + h, tz, crown * .56, crown * .3, crown * .56, leaf);
        return shape;
    }

    private static void lifeTree(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        int gy = Math.max(68, m.ground.applyAsInt(s.x(), s.z()));
        var bark = mix(Blocks.SPRUCE_WOOD, 50, Blocks.DARK_OAK_WOOD, 26, Blocks.OAK_WOOD, 20, Blocks.MOSS_BLOCK, 4);
        var leaf = leaves(leaf(Blocks.OAK_LEAVES), leaf(Blocks.JUNGLE_LEAVES));
        var shape = tree(m, s.x(), gy, s.z(), SmpLifeTower.TALL, SmpLifeTower.WIDE, SmpLifeTower.CROWN, 21, .02, bark, leaf, g);
        // Raízes em arco que mergulham no mar, como na referência.
        for (int i = 0; i < 13; i++) {
            double a = Math.TAU * i / 13 + g.nextDouble(-.12, .12), c = Math.cos(a), k = Math.sin(a), e = g.nextDouble(.9, 1.2);
            m.path(.1, bark, new double[]{s.x() + 40 * c, gy + 34, s.z() + 40 * k, 15}, new double[]{s.x() + 112 * c * e, gy + 30, s.z() + 112 * k * e, 11},
                    new double[]{s.x() + 186 * c * e, gy + 6, s.z() + 186 * k * e, 9}, new double[]{s.x() + 238 * c * e, 34, s.z() + 238 * k * e, 7});
        }
        // Lanternas penduradas na copa.
        var glow = Blocks.SHROOMLIGHT.defaultBlockState();
        for (int i = 0; i < 64; i++) {
            double a = i * 2.39996, d = 70 + 25.0 * Math.sqrt(i * 1.2);
            int x = s.x() + (int) (d * Math.cos(a)), z = s.z() + (int) (d * Math.sin(a)), top = gy + 196 + g.nextInt(30), len = 26 + g.nextInt(34);
            for (int y = top; y > top - len; y--) m.set(x, y, z, Blocks.CHAIN);
            m.ball(x + .5, top - len - 2, z + .5, 3.4, 3.4, 3.4, 0, (u, v, w, dd, t) -> roll(u, v, w) < 70 ? glow : Blocks.OCHRE_FROGLIGHT.defaultBlockState());
        }
        // Salão dentro do tronco, com portal ao sul.
        m.ball(s.x(), gy + 9, s.z(), 27, 24, 27, 0, AIR);
        m.disc(s.x(), gy, s.z(), 0, 27, mix(Blocks.MOSS_BLOCK, 30, Blocks.SPRUCE_PLANKS, 40, Blocks.STRIPPED_SPRUCE_WOOD, 30));
        for (int z = 20; z <= 86; z++) for (int x = -5; x <= 5; x++) {
            int floor = z < 60 ? gy : gy - Math.max(0, (z - 60) / 2);
            for (int y = 1; y <= 12; y++) if (Math.hypot(x, Math.max(0, y - 6)) < 6) m.set(s.x() + x, floor + y, s.z() + z, Blocks.AIR);
            m.set(s.x() + x, floor, s.z() + z, Math.abs(x) == 5 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_QUARTZ);
        }
        for (int a = 0; a < 8; a++) {
            int x = s.x() + (int) Math.round(18 * Math.cos(a * Math.PI / 4)), z = s.z() + (int) Math.round(18 * Math.sin(a * Math.PI / 4));
            if (a == 2) continue;
            for (int y = 1; y < 8; y++) m.set(x, gy + y, z, Blocks.QUARTZ_PILLAR);
            m.set(x, gy + 8, z, Blocks.OCHRE_FROGLIGHT);
        }
        m.disc(s.x(), gy + 1, s.z(), 0, 4, solid(Blocks.SMOOTH_QUARTZ));
        m.disc(s.x(), gy + 2, s.z(), 0, 2, solid(Blocks.GOLD_BLOCK));
        m.set(s.x(), gy + 3, s.z(), Blocks.ENCHANTING_TABLE);
        m.loot = "minecraft:chests/ancient_city";
        for (int d : new int[]{-12, 12}) { m.set(s.x() + d, gy + 1, s.z() - 8, Blocks.CHEST); m.set(s.x() + d, gy + 1, s.z() - 6, Blocks.BARREL); }
        SmpLifeTower.build(m, s, gy, shape, g);
    }

    private static void giantTree(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        int gy = m.ground.applyAsInt(s.x(), s.z());
        for (int a = 0; a < 8; a++) gy = Math.min(gy, m.ground.applyAsInt(s.x() + (int) (34 * Math.cos(a * .785)), s.z() + (int) (34 * Math.sin(a * .785))));
        gy = Math.clamp(gy, 66, 130);
        var bark = mix(Blocks.SPRUCE_WOOD, 60, Blocks.OAK_WOOD, 26, Blocks.DARK_OAK_WOOD, 14);
        int h = Math.min(300, 455 - gy - 70);
        tree(m, s.x(), gy, s.z(), h, 38, 230, 19, 0, bark, leaves(leaf(Blocks.OAK_LEAVES), leaf(Blocks.SPRUCE_LEAVES)), g);
        // Rampa em espiral com plataformas e casas, do chão até a copa.
        double rise = h * .62;
        int steps = (int) (rise * 9);
        int houses = 0;
        for (int i = 0; i < steps; i++) {
            double t = i / (double) steps, a = i * .0195, y = gy + 2 + rise * t;
            double trunk = 38 * (1.32 - .62 * t) + (t < .12 ? (0.12 - t) * 190 : 0);
            for (double d = trunk - 5; d <= trunk + 7; d += .5) {
                int x = Mth.floor(s.x() + d * Math.cos(a)), z = Mth.floor(s.z() + d * Math.sin(a)), yy = (int) y;
                m.set(x, yy, z, d > trunk + 6 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_PLANKS);
                for (int k = 1; k < 5; k++) if (m.get(x, yy + k, z) == null || k < 3) m.set(x, yy + k, z, Blocks.AIR);
                if (d > trunk + 6.4) { m.set(x, yy + 1, z, Blocks.SPRUCE_FENCE); if (i % 60 == 0) m.set(x, yy + 2, z, Blocks.LANTERN); }
            }
            if (i % (steps / 13) == steps / 26 && houses < 13) {
                double d = trunk + 16;
                int x = Mth.floor(s.x() + d * Math.cos(a)), z = Mth.floor(s.z() + d * Math.sin(a)), yy = (int) y;
                m.disc(x, yy, z, 0, 12, solid(Blocks.SPRUCE_PLANKS));
                m.disc(x, yy - 1, z, 9, 12, solid(Blocks.STRIPPED_SPRUCE_LOG));
                m.disc(x, yy + 1, z, 11.2, 12, solid(Blocks.SPRUCE_FENCE));
                for (int q = 0; q < 6; q++) m.line(x + 9 * Math.cos(q * 1.047), yy - 1, z + 9 * Math.sin(q * 1.047), s.x() + (trunk - 4) * Math.cos(a), yy - 17, s.z() + (trunk - 4) * Math.sin(a), Blocks.SPRUCE_LOG.defaultBlockState());
                SmpRemakeTowns.house(m, x, yy, z, 9, 9, 5, Math.floorMod((int) Math.round(a / (Math.PI / 2)) + 1, 4), SmpRemakeTowns.WOOD, g);
                houses++;
            }
        }
        // Mirante no alto e balanços presos nos galhos.
        for (int i = 0; i < 10; i++) {
            double a = i * 2.39996 + .5, d = 80 + 9 * i;
            int x = s.x() + (int) (d * Math.cos(a)), z = s.z() + (int) (d * Math.sin(a)), y = gy + (int) (h * .42) + g.nextInt(24);
            m.disc(x, y, z, 0, 5, solid(Blocks.SPRUCE_PLANKS));
            m.disc(x, y + 1, z, 4.3, 5, solid(Blocks.SPRUCE_FENCE));
            for (int q = 0; q < 4; q++) for (int k = 1; k < h * .3; k++) m.set(x + (q < 2 ? -4 : 4), y + k, z + (q % 2 == 0 ? -2 : 2), Blocks.CHAIN);
            m.set(x, y + 1, z, Blocks.LANTERN);
            if (i % 3 == 0) m.set(x + 1, y + 1, z, Blocks.CHEST);
        }
    }

    private static void massive(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g) {
        if (!land(s, x, z, 34)) return;
        int y = m.ground.applyAsInt(x, z);
        if (y < 64) return;
        int kind = g.nextInt(10);
        if (kind < 6) {
            var leaf = g.nextInt(3) == 0 ? leaves(leaf(Blocks.JUNGLE_LEAVES), leaf(Blocks.OAK_LEAVES)) : leaves(leaf(Blocks.DARK_OAK_LEAVES), leaf(Blocks.OAK_LEAVES));
            double h = g.nextDouble(105, 190);
            tree(m, x, y, z, h, h * .075, h * .42, 9, 0, mix(Blocks.OAK_WOOD, 52, Blocks.DARK_OAK_WOOD, 34, Blocks.MOSS_BLOCK, 14), leaf, g);
        } else if (kind < 8) mushroom(m, x, y, z, g.nextDouble(38, 70), g);
        else if (kind == 8) flowerAt(m, x, y, z, g.nextDouble(44, 66), 2.6, g);
        else for (int i = 0; i < 9; i++) {
            double a = Math.TAU * i / 9 + g.nextDouble(.3), l = g.nextDouble(30, 46);
            m.path(0, mix(Blocks.MOSS_BLOCK, 70, Blocks.LIME_TERRACOTTA, 10, Blocks.GREEN_TERRACOTTA, 20), new double[]{x, y - 2, z, 2.4}, new double[]{x + l * .4 * Math.cos(a), y + l * .95, z + l * .4 * Math.sin(a), 3},
                    new double[]{x + l * .85 * Math.cos(a), y + l * .9, z + l * .85 * Math.sin(a), 2}, new double[]{x + l * 1.1 * Math.cos(a), y + l * .5, z + l * 1.1 * Math.sin(a), .8});
        }
        for (int i = 0; i < 7; i++) {
            int u = x + g.nextInt(-44, 45), w = z + g.nextInt(-44, 45);
            if (!land(s, u, w, 16)) continue;
            int gy = m.ground.applyAsInt(u, w);
            if (gy < 64) continue;
            double h = g.nextDouble(11, 24), a = g.nextDouble(Math.TAU);
            for (int k = 0; k < 4; k++) {
                double b = a + k * 1.57;
                m.path(0, mix(Blocks.MOSS_BLOCK, 60, Blocks.GREEN_TERRACOTTA, 20, Blocks.LIME_CONCRETE_POWDER, 0, Blocks.GREEN_WOOL, 20), new double[]{u, gy - 1, w, 1.3}, new double[]{u + h * .16 * Math.cos(b), gy + h * .6, w + h * .16 * Math.sin(b), 1.1},
                        new double[]{u + h * .5 * Math.cos(b), gy + h, w + h * .5 * Math.sin(b), .6});
            }
        }
    }

    private static void mushroom(SmpSculpt m, int x, int y, int z, double h, SplittableRandom g) {
        var cap = g.nextBoolean() ? mix(Blocks.RED_MUSHROOM_BLOCK, 86, Blocks.WHITE_WOOL, 14) : mix(Blocks.BROWN_MUSHROOM_BLOCK, 80, Blocks.MOSS_BLOCK, 20);
        double r = h * .5;
        m.path(.05, solid(Blocks.MUSHROOM_STEM), new double[]{x, y - 3, z, h * .11}, new double[]{x + h * .06, y + h * .5, z, h * .075}, new double[]{x, y + h * .9, z, h * .08});
        m.ball(x, y + h * .84, z, r, h * .34, r, .04, (u, v, w, d, t) -> v < y + h * .84 ? null : d > .2 ? (d > .24 ? null : Blocks.MUSHROOM_STEM.defaultBlockState()) : cap.at(u >> 2, v >> 2, w >> 2, d, t));
    }

    private static final Block[][] PETALS = {{Blocks.PINK_WOOL, Blocks.PINK_CONCRETE}, {Blocks.RED_WOOL, Blocks.RED_CONCRETE}, {Blocks.YELLOW_WOOL, Blocks.YELLOW_CONCRETE},
            {Blocks.PURPLE_WOOL, Blocks.PURPLE_CONCRETE}, {Blocks.MAGENTA_WOOL, Blocks.PINK_WOOL}, {Blocks.ORANGE_WOOL, Blocks.ORANGE_CONCRETE}, {Blocks.WHITE_WOOL, Blocks.WHITE_CONCRETE}, {Blocks.LIGHT_BLUE_WOOL, Blocks.BLUE_WOOL}};

    private static void flower(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g) {
        if (!land(s, x, z, 14)) return;
        int y = m.ground.applyAsInt(x, z);
        if (y >= 63) flowerAt(m, x, y, z, g.nextDouble(17, 40), 1.25, g);
    }

    private static void flowerAt(SmpSculpt m, int x, int y, int z, double h, double stem, SplittableRandom g) {
        var pal = PETALS[g.nextInt(PETALS.length)];
        var petal = mix(pal[0], 70, pal[1], 30);
        var green = mix(Blocks.GREEN_WOOL, 40, Blocks.LIME_TERRACOTTA, 20, Blocks.GREEN_CONCRETE, 40);
        double a0 = g.nextDouble(Math.TAU), lean = h * .12, tx = x + lean * Math.cos(a0), tz = z + lean * Math.sin(a0), ty = y + h;
        m.path(0, green, new double[]{x, y - 2, z, stem * 1.25}, new double[]{x + lean * .2, y + h * .5, z, stem}, new double[]{tx, ty, tz, stem});
        for (int i = 0; i < 3; i++) {
            double a = a0 + i * 2.1, l = h * .24;
            m.path(0, green, new double[]{x, y + h * (.2 + .15 * i), z, .9}, new double[]{x + l * .6 * Math.cos(a), y + h * (.3 + .15 * i), z + l * .6 * Math.sin(a), 1.8 * stem / 1.25},
                    new double[]{x + l * 1.2 * Math.cos(a), y + h * (.22 + .15 * i), z + l * 1.2 * Math.sin(a), .7});
        }
        double p = h * .21;
        int n = 5 + g.nextInt(3), form = g.nextInt(3);
        for (int i = 0; i < n; i++) {
            double a = a0 + Math.TAU * i / n, c = Math.cos(a), k = Math.sin(a);
            if (form == 0) m.path(0, petal, new double[]{tx, ty, tz, 1.2}, new double[]{tx + p * .7 * c, ty + p * .35, tz + p * .7 * k, p * .33}, new double[]{tx + p * 1.3 * c, ty + p * .75, tz + p * 1.3 * k, p * .22});
            else if (form == 1) m.path(0, petal, new double[]{tx, ty, tz, 1.4}, new double[]{tx + p * .62 * c, ty + p * .7, tz + p * .62 * k, p * .36}, new double[]{tx + p * .6 * c, ty + p * 1.5, tz + p * .6 * k, p * .2});
            else m.ball(tx + p * .85 * c, ty + p * .1, tz + p * .85 * k, p * .44, p * .2, p * .44, 0, petal);
        }
        m.ball(tx, ty + p * .3, tz, p * .36, p * .28, p * .36, 0, mix(Blocks.YELLOW_WOOL, 50, Blocks.ORANGE_WOOL, 25, Blocks.OCHRE_FROGLIGHT, 25));
    }

    // ------------------------------------------------------------------ aranhas, insetos, agulhas, espinhos, olhos

    /** Três andares de selva: gigantes com raízes e cipós, árvores médias e moitas que fecham o chão. */
    private static void exotic(SmpSculpt m, SmpRemake.Site s) {
        var bark = mix(Blocks.JUNGLE_WOOD, 66, Blocks.MANGROVE_WOOD, 20, Blocks.MOSS_BLOCK, 14);
        var high = leaves(leaf(Blocks.JUNGLE_LEAVES), leaf(Blocks.MANGROVE_LEAVES));
        var low = leaves(leaf(Blocks.JUNGLE_LEAVES), leaf(Blocks.FLOWERING_AZALEA_LEAVES));
        var bloom = new Block[]{Blocks.MAGENTA_WOOL, Blocks.ORANGE_WOOL, Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL};
        m.scatter(34, 34, (t, x, z, g) -> {
            int y = land(s, x, z, 14) ? t.ground.applyAsInt(x, z) : 0;
            if (y < 64) return;
            double h = g.nextDouble(34, 58);
            tree(t, x, y, z, h, h * .062, h * .4, 7, .12, bark, high, g);
            for (int i = 0; i < 9; i++) {
                double a = g.nextDouble(Math.TAU), d = h * g.nextDouble(.12, .42);
                int u = x + (int) (d * Math.cos(a)), w = z + (int) (d * Math.sin(a)), top = y + (int) (h * .72), len = 6 + g.nextInt(18);
                for (int v = 0; v < len; v++) t.set(u, top - v, w, v == len - 1 ? Blocks.SHROOMLIGHT : Blocks.JUNGLE_LEAVES);
            }
        });
        m.scatter(13, 14, (t, x, z, g) -> {
            int y = land(s, x, z, 9) ? t.ground.applyAsInt(x, z) : 0;
            if (y < 64) return;
            int kind = g.nextInt(100);
            if (kind < 45) tree(t, x, y, z, g.nextDouble(11, 19), .9, g.nextDouble(5, 7.5), 4, .1, bark, high, g);
            else if (kind < 90) { double q = g.nextDouble(2.4, 4.6); t.canopy(x, y + q * .5, z, q * 1.2, q * .8, q * 1.2, low); }
            else {
                // Flor carnuda exótica.
                int h = 5 + g.nextInt(6);
                var petal = solid(bloom[g.nextInt(bloom.length)]);
                for (int v = 1; v <= h; v++) t.set(x, y + v, z, Blocks.MANGROVE_ROOTS);
                for (int i = 0; i < 6; i++) { double a = i * Math.TAU / 6; t.path(0, petal, new double[]{x, y + h, z, 1}, new double[]{x + 4 * Math.cos(a), y + h + 2, z + 4 * Math.sin(a), 1.3}); }
                t.ball(x, y + h + 1, z, 1.6, 1.6, 1.6, 0, solid(Blocks.PEARLESCENT_FROGLIGHT));
            }
        });
    }

    /** Mesas de terracota que furam o mar de dunas. */
    private static double redMesa(SmpRemake.Site s, double x, double z) { return fade((s.n(x, z, 120, 41) - .34) / .07); }

    /** Dunas alongadas pelo vento: subida suave de um lado, crista e queda curta do outro. */
    private static double redDunes(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        if (inland < 2) return Double.NaN;
        double wind = (dx * .82 + dz * .57) / 62 + 1.5 * s.n(x, z, 170, 42) + .35 * s.n(x, z, 46, 43), t = wind - Math.floor(wind);
        double crest = t < .72 ? Math.pow(t / .72, 1.5) : 1 - fade((t - .72) / .28);
        double h = 66 + 4 * s.n(x, z, 210, 44) + 4 + (13 + 9 * s.n(x, z, 130, 45)) * crest;
        double mesa = redMesa(s, x, z);
        h += mesa * (24 + 9 * s.n(x, z, 90, 46) - .6 * (h - 70));
        return lerpLand(nat, h, inland, 70);
    }

    private static BlockState redDuneSkin(SmpRemake.Site s, int x, int y, int z, int h, int slope) {
        boolean mesa = redMesa(s, x, z) > .12;
        if (h < 62) return y > h - 4 ? Blocks.RED_SAND.defaultBlockState() : null;
        if (!mesa) return y > h - 5 ? Blocks.RED_SAND.defaultBlockState() : y > h - 9 ? Blocks.RED_SANDSTONE.defaultBlockState() : null;
        if (y == h && slope < 2 && s.n(x, z, 22, 47) > -.1) return Blocks.RED_SAND.defaultBlockState();
        if (y < h - 34) return null;
        int band = Math.floorMod(y + (int) (2.5 * s.n(x, z, 70, 48)), 15);
        return (band < 4 ? Blocks.TERRACOTTA : band < 7 ? Blocks.ORANGE_TERRACOTTA : band < 10 ? Blocks.RED_TERRACOTTA : band < 11 ? Blocks.WHITE_TERRACOTTA
                : band < 13 ? Blocks.BROWN_TERRACOTTA : Blocks.YELLOW_TERRACOTTA).defaultBlockState();
    }

    private static void spiders(SmpSculpt m, SmpRemake.Site s) {
        m.scatter(74, 62, (t, x, z, g) -> {
            if (!land(s, x, z, 30)) return;
            int y = t.ground.applyAsInt(x, z);
            if (y < 63) return;
            var bark = mix(Blocks.DARK_OAK_WOOD, 74, Blocks.SPRUCE_WOOD, 26);
            double a = g.nextDouble(Math.TAU), half = g.nextDouble(17, 27), h = g.nextDouble(42, 66), c = Math.cos(a), k = Math.sin(a);
            for (int e = -1; e <= 1; e += 2) {
                int u = x + (int) (e * half * c), w = z + (int) (e * half * k), gy = t.ground.applyAsInt(u, w);
                tree(t, u, gy, w, h, 3.4, h * .36, 6, .15, bark, leaves(leaf(Blocks.DARK_OAK_LEAVES), leaf(Blocks.SPRUCE_LEAVES)), g);
            }
            web(t, x, y + h * .42, z, c, k, half - 1, h * .36, g);
            // Casulos pendurados.
            for (int i = 0; i < 3; i++) {
                double f = g.nextDouble(-.8, .8) * half;
                double by = y + h * g.nextDouble(.18, .4);
                t.ball(x + f * c - 5 * k, by, z + f * k + 5 * c, 2, 3.4, 2, .1, mix(Blocks.WHITE_WOOL, 60, Blocks.COBWEB, 40));
                for (int v = (int) by + 3; v < y + h * .62; v++) t.set((int) (x + f * c - 5 * k), v, (int) (z + f * k + 5 * c), Blocks.COBWEB);
            }
        });
        // Tocas com a boca fechada por teia, como na referência.
        m.scatter(210, 60, (t, x, z, g) -> {
            if (!land(s, x, z, 70)) return;
            int y = t.ground.applyAsInt(x, z);
            if (y < 64) return;
            var rock = mix(Blocks.STONE, 40, Blocks.COBBLED_DEEPSLATE, 22, Blocks.MOSSY_COBBLESTONE, 22, Blocks.MOSS_BLOCK, 16);
            t.ball(x, y + 4, z, 40, 28, 32, .2, rock);
            for (int e : new int[]{-17, 17}) {
                t.ball(x + e, y + 8, z + 16, 9, 9, 22, .08, (u, v, w, d, q) -> w > z + 27 && d < .2 && roll(u, v, w) < 80 ? Blocks.COBWEB.defaultBlockState() : v <= y ? Blocks.COARSE_DIRT.defaultBlockState() : roll(u, v, w) < 5 ? Blocks.COBWEB.defaultBlockState() : Blocks.AIR.defaultBlockState());
                t.set(x + e, y + 1, z + 4, Blocks.CHEST);
                t.set(x + e + 2, y + 2, z + 2, Blocks.SHROOMLIGHT);
                t.mob(x + e, y + 2, z + 8, e < 0 ? "minecraft:cave_spider" : "minecraft:spider", null, e < 0 ? 80 : 150, e < 0 ? 9 : 14, e < 0 ? 4 : 4.5, "tpirateswg_aranha_gigante");
            }
            t.mob(x, y + 2, z + 40, "minecraft:spider", "Rainha das Aranhas", 320, 20, 7, "tpirateswg_aranha_gigante");
        });
    }

    /** Teia orbicular no plano vertical que passa por (c,k). */
    private static void web(SmpSculpt m, double x, double y, double z, double c, double k, double rx, double ry, SplittableRandom g) {
        var web = Blocks.COBWEB.defaultBlockState();
        int spokes = 14;
        for (int i = 0; i < spokes; i++) {
            double a = Math.TAU * i / spokes, u = rx * Math.cos(a), v = ry * Math.sin(a);
            m.line(x, y, z, x + u * c, y + v, z + u * k, web);
            for (int ring = 1; ring <= 5; ring++) {
                double f = ring / 5.0, b = a + Math.TAU / spokes, sag = .93;
                double u0 = rx * f * Math.cos(a), v0 = ry * f * Math.sin(a), u1 = rx * f * Math.cos(b), v1 = ry * f * Math.sin(b), um = (u0 + u1) / 2 * sag, vm = (v0 + v1) / 2 * sag;
                m.line(x + u0 * c, y + v0, z + u0 * k, x + um * c, y + vm, z + um * k, web);
                m.line(x + um * c, y + vm, z + um * k, x + u1 * c, y + v1, z + u1 * k, web);
            }
        }
    }

    private static void termites(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g) {
        if (!land(s, x, z, 14)) return;
        int y = m.ground.applyAsInt(x, z);
        if (y < 61) return;
        if (g.nextInt(10) < 7) {
            var clay = mix(Blocks.TERRACOTTA, 30, Blocks.GRANITE, 26, Blocks.BROWN_TERRACOTTA, 22, Blocks.PACKED_MUD, 22);
            int n = 4 + g.nextInt(5);
            for (int i = 0; i < n; i++) {
                double a = g.nextDouble(Math.TAU), d = i == 0 ? 0 : g.nextDouble(5, 15), h = i == 0 ? g.nextDouble(34, 62) : g.nextDouble(12, 34);
                double bx = x + d * Math.cos(a), bz = z + d * Math.sin(a), gy = m.ground.applyAsInt((int) bx, (int) bz);
                m.path(.2, clay, new double[]{bx, gy - 4, bz, h * .19}, new double[]{bx + h * .02, gy + h * .45, bz, h * .105}, new double[]{bx + h * .05, gy + h, bz + h * .03, .7});
            }
        } else {
            double r = g.nextDouble(9, 17);
            var shell = mix(Blocks.HONEYCOMB_BLOCK, 74, Blocks.BEE_NEST, 6, Blocks.SHROOMLIGHT, 6, Blocks.ORANGE_TERRACOTTA, 14);
            m.ball(x, y + r * .7, z, r, r * .95, r, .06, (u, v, w, d, t) -> d < .2 ? shell.at(u, v, w, d, t) : v < y + r * .4 ? Blocks.HONEY_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState());
            m.tube(x, y + r * .7, z, x + r * 1.1, y + r * .5, z, 2.6, 2.6, 0, AIR);
        }
    }

    private static void needle(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g) {
        if (!land(s, x, z, 8)) return;
        int y = m.ground.applyAsInt(x, z);
        if (y < 60) return;
        var galena = st("alexscaves:galena", Blocks.DEEPSLATE);
        var packed = st("alexscaves:packed_galena", Blocks.COBBLED_DEEPSLATE);
        var red = st("alexscaves:energized_galena_scarlet", Blocks.REDSTONE_ORE);
        var blue = st("alexscaves:energized_galena_azure", Blocks.LAPIS_ORE);
        int count = 1 + g.nextInt(3);
        for (int i = 0; i < count; i++) {
            double h = i == 0 ? g.nextDouble(55, 128) : g.nextDouble(22, 55), a = g.nextDouble(Math.TAU), l = h * g.nextDouble(.1, .3);
            double bx = x + (i == 0 ? 0 : g.nextDouble(-15, 15)), bz = z + (i == 0 ? 0 : g.nextDouble(-15, 15)), gy = m.ground.applyAsInt((int) bx, (int) bz);
            var tip = g.nextBoolean() ? red : blue;
            m.tube(bx, gy - 6, bz, bx + l * Math.cos(a), gy + h, bz + l * Math.sin(a), h * .095, .7, .1, (u, v, w, d, t) -> {
                int r = roll(u, v, w);
                if (t > .93) return tip;
                double band = Mth.frac(t * 5.3);
                if (t > .15 && band < .07) return (r < 60 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_COPPER_BLOCK).defaultBlockState();
                return r < 5 ? Blocks.RAW_IRON_BLOCK.defaultBlockState() : r < 8 ? Blocks.IRON_BLOCK.defaultBlockState() : r < 58 ? galena : r < 82 ? packed : Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            });
        }
    }

    private static void spike(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g) {
        if (!land(s, x, z, 10) || g.nextInt(10) < 2) return;
        int y = m.ground.applyAsInt(x, z);
        if (y < 62) return;
        double h = g.nextDouble(17, 52), a = g.nextDouble(Math.TAU), l = h * g.nextDouble(.25, .6);
        m.path(.07, (u, v, w, d, t) -> {
            int band = Math.floorMod(v + (int) (2 * NaturalIslands.noise(s.salt(), u / 9., w / 9.)), 17);
            return (band < 5 ? Blocks.RED_TERRACOTTA : band < 9 ? Blocks.TERRACOTTA : band < 11 ? Blocks.ORANGE_TERRACOTTA : band < 12 ? Blocks.WHITE_TERRACOTTA : band < 15 ? Blocks.RED_SANDSTONE : Blocks.BROWN_TERRACOTTA).defaultBlockState();
        }, new double[]{x, y - 5, z, h * .17}, new double[]{x + l * .28 * Math.cos(a), y + h * .5, z + l * .28 * Math.sin(a), h * .115}, new double[]{x + l * Math.cos(a), y + h, z + l * Math.sin(a), .7});
    }

    private static void eyeStalk(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g) {
        if (!land(s, x, z, 30)) return;
        int y = m.ground.applyAsInt(x, z);
        if (y < 63) return;
        double h = g.nextDouble(26, 46);
        tree(m, x, y, z, h, h * .1, h * .55, 7, .1, mix(Blocks.MANGROVE_WOOD, 60, Blocks.DARK_OAK_WOOD, 40),
                (u, v, w, d, t) -> d > .4 || roll(u, v, w) < 12 ? null : roll(u >> 2, v >> 2, w >> 2) < 70 ? Blocks.NETHER_WART_BLOCK.defaultBlockState() : Blocks.RED_WOOL.defaultBlockState(), g);
    }

    // ------------------------------------------------------------------ fósseis

    static void whaleAt(SmpSculpt m, SmpRemake.Site s, int x, int z, SplittableRandom g, boolean sea) {
        if (!sea && !land(s, x, z, -6)) return;
        double len = g.nextDouble(62, 128), a = g.nextDouble(Math.TAU);
        int y = m.ground.applyAsInt(x, z);
        for (int e = -1; e <= 1; e += 2) y = Math.max(y, m.ground.applyAsInt(x + (int) (e * len * .3 * Math.cos(a)), z + (int) (e * len * .3 * Math.sin(a))));
        whale(m, x, y - 1, z, len, a, g);
    }

    static void whale(SmpSculpt m, double x, double y, double z, double len, double a, SplittableRandom g) {
        double c = Math.cos(a), k = Math.sin(a), rib = len * .17, up = rib * 1.12;
        int n = 24;
        var spine = new double[n + 1][];
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n, u = (t - .42) * len, curl = len * .07 * Math.sin(t * 5);
            spine[i] = new double[]{x + u * c - curl * k, y + up * Math.sin(Math.min(1, (1 - t) * 1.35 + .1) * Math.PI * .5), z + u * k + curl * c, Math.max(.8, len * .02 * (1.15 - t))};
        }
        m.path(0, BONE, spine);
        for (int i = 1; i < n; i++) m.tube(spine[i][0], spine[i][1], spine[i][2], spine[i][0], spine[i][1] + len * .035 * (1.1 - i / (double) n), spine[i][2], 1.1, .7, 0, BONE);
        for (int i = 2; i <= 13; i++) {
            double w = rib * Math.sin(Math.PI * (i - .3) / 14.5) * 1.1;
            for (int e = -1; e <= 1; e += 2) {
                var p = spine[i];
                m.path(0, BONE, new double[]{p[0], p[1], p[2], 1.25}, new double[]{p[0] - e * w * k, p[1] - up * .16, p[2] + e * w * c, 1.2},
                        new double[]{p[0] - e * w * 1.12 * k, p[1] - up * .66, p[2] + e * w * 1.12 * c, 1.05}, new double[]{p[0] - e * w * .72 * k, p[1] - up * 1.06, p[2] + e * w * .72 * c, .8});
            }
        }
        // Crânio comprido com mandíbulas, na ponta mais larga.
        var h = spine[0];
        double sl = len * .27;
        for (int e = -1; e <= 1; e += 2) {
            m.path(0, BONE, new double[]{h[0] - e * rib * .5 * k, h[1] - up * .1, h[2] + e * rib * .5 * c, rib * .2}, new double[]{h[0] - sl * .5 * c - e * rib * .48 * k, h[1] + up * .02, h[2] - sl * .5 * k + e * rib * .48 * c, rib * .15},
                    new double[]{h[0] - sl * c, h[1] - up * .25, h[2] - sl * k, rib * .09});
            m.path(0, BONE, new double[]{h[0] - e * rib * .62 * k, h[1] - up * .5, h[2] + e * rib * .62 * c, rib * .13}, new double[]{h[0] - sl * .55 * c - e * rib * .6 * k, h[1] - up * .82, h[2] - sl * .55 * k + e * rib * .6 * c, rib * .12},
                    new double[]{h[0] - sl * .98 * c, h[1] - up * .72, h[2] - sl * .98 * k, rib * .08});
        }
        m.ball(h[0] - sl * .08 * c, h[1], h[2] - sl * .08 * k, rib * .55, rib * .42, rib * .55, .05, (u, v, w, d, t) -> d > .32 ? Blocks.AIR.defaultBlockState() : BONE.at(u, v, w, d, t));
        for (int e = -1; e <= 1; e += 2) {
            m.ball(h[0] - sl * .16 * c - e * rib * .46 * k, h[1] + rib * .05, h[2] - sl * .16 * k + e * rib * .46 * c, rib * .17, rib * .16, rib * .17, 0, AIR);
            var f = spine[4];
            m.path(0, BONE, new double[]{f[0] - e * rib * .9 * k, f[1] - up * .7, f[2] + e * rib * .9 * c, 1.7}, new double[]{f[0] + len * .08 * c - e * rib * 1.7 * k, f[1] - up * .95, f[2] + len * .08 * k + e * rib * 1.7 * c, 1.4},
                    new double[]{f[0] + len * .18 * c - e * rib * 2 * k, f[1] - up, f[2] + len * .18 * k + e * rib * 2 * c, .8});
        }
    }

    private static void seaFossils(SmpSculpt m, SmpRemake.Site s) {
        m.scatter(96, 90, (t, x, z, g) -> {
            if (Math.hypot(x - s.x(), z - s.z()) > 300) return;
            int kind = g.nextInt(5), y = t.ground.applyAsInt(x, z);
            if (kind < 3) whaleAt(t, s, x, z, g, true);
            else if (kind == 3) { // amonite
                double r = g.nextDouble(9, 15), a = g.nextDouble(Math.TAU);
                var shell = mix(Blocks.CALCITE, 40, Blocks.BONE_BLOCK, 30, Blocks.DRIPSTONE_BLOCK, 30);
                for (int i = 0; i < 70; i++) {
                    double f = i / 70., q = f * 14, d = r * f;
                    t.ball(x + d * Math.cos(q) * Math.cos(a), y + r * .8 + d * Math.sin(q), z + d * Math.cos(q) * Math.sin(a), 1 + 3.4 * f, 1 + 3.4 * f, 1 + 3.4 * f, 0, shell);
                }
            } else { // garras e dentes de um monstro marinho
                for (int i = 0; i < 9; i++) {
                    double a = i * .7, d = 8 + i * 1.6, h = 16 - i;
                    t.path(0, BONE, new double[]{x + d * Math.cos(a), y - 2, z + d * Math.sin(a), 2.6}, new double[]{x + d * .9 * Math.cos(a), y + h * .6, z + d * .9 * Math.sin(a), 1.8}, new double[]{x + d * .4 * Math.cos(a), y + h, z + d * .4 * Math.sin(a), .7});
                }
            }
            for (int i = 0; i < 4; i++) t.set(x + g.nextInt(-20, 21), y + 1, z + g.nextInt(-20, 21), Blocks.SEA_LANTERN);
            if (g.nextInt(3) == 0) t.set(x + 3, y + 1, z + 3, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        });
    }

    // ------------------------------------------------------------------ relevos

    private static double lerpLand(double nat, double mine, double inland, double width) {
        return nat + (mine - nat) * fade((inland - 2) / width);
    }

    static double gardenMountain(SmpRemake.Site s, double x, double z) { return fade((s.n(x, z, 190, 3) - .08) / .34); }

    private static double garden(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        if (inland < 2) return Double.NaN;
        double h = 67 + 2.5 * s.n(x, z, 60, 1) + 1.5 * s.n(x, z, 17, 2), mt = gardenMountain(s, x, z);
        double ridge = 1 - Math.abs(s.n(x, z, 95, 4));
        h += mt * (46 + 96 * ridge * ridge + 10 * s.n(x, z, 24, 5)) * fade(inland / 130);
        double r = s.r();
        for (double[] v : new double[][]{{-.34 * r, -.3 * r, 205, 190}, {.2 * r, -.44 * r, 170, 160}}) {
            double d = Math.hypot(dx - v[0], dz - v[1]);
            if (d < v[3]) h = Math.max(h, 66 + (v[2] - 66) * Math.pow(1 - d / v[3], 1.35) * 1.18 - Math.max(0, 1 - d / 26) * 60);
        }
        return lerpLand(nat, h, inland, 60);
    }

    private static void gardenBuild(SmpSculpt m, SmpRemake.Site s) {
        double r = s.r(), ax = s.x() - .34 * r, az = s.z() - .3 * r, bx = s.x() + .2 * r, bz = s.z() - .44 * r;
        // Cavernas gigantes que atravessam os vulcões e as serras.
        m.path(.22, AIR, new double[]{ax - 215, 74, az + 40, 17}, new double[]{ax - 60, 84, az + 20, 26}, new double[]{ax + 130, 80, az - 30, 20}, new double[]{(ax + bx) / 2, 62, (az + bz) / 2, 15}, new double[]{bx - 40, 82, bz + 10, 25}, new double[]{bx + 180, 74, bz + 50, 17});
        m.path(.22, AIR, new double[]{ax + 20, 84, az + 200, 18}, new double[]{ax, 78, az + 70, 22}, new double[]{ax - 10, 30, az - 60, 24}, new double[]{bx, 18, bz, 28}, new double[]{bx + 10, 74, bz + 175, 18});
        for (double[] v : new double[][]{{ax, az, 205}, {bx, bz, 170}}) {
            int top = m.ground.applyAsInt((int) v[0], (int) v[1]);
            m.ball(v[0], top + 1, v[1], 20, 5, 20, .05, (x, y, z, d, t) -> y > top + 1 ? null : Blocks.LAVA.defaultBlockState());
        }
        m.scatter(175, 100, (t, x, z, g) -> { if (land(s, x, z, 60) && gardenMountain(s, x, z) < .2) whaleAt(t, s, x, z, g, false); });
        m.scatter(120, 60, (t, x, z, g) -> {
            if (!land(s, x, z, 40) || gardenMountain(s, x, z) > .3) return;
            int y = t.ground.applyAsInt(x, z);
            double h = g.nextDouble(34, 58);
            tree(t, x, y, z, h, 2.6, h * .4, 7, .5, mix(Blocks.JUNGLE_WOOD, 100), leaves(leaf(Blocks.JUNGLE_LEAVES), leaf(Blocks.JUNGLE_LEAVES)), g);
        });
    }

    private static double icePeaks(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        if (inland < 2) return Double.NaN;
        double h = 68 + 6 * s.n(x, z, 50, 1), best = 0, r = s.r();
        var g = new SplittableRandom(s.salt() ^ 0x1CEL);
        for (int i = 0; i < 13; i++) {
            double a = i * 2.39996 + g.nextDouble(.5), d = i == 0 ? 0 : r * g.nextDouble(.2, .7), top = i == 0 ? 330 : g.nextDouble(150, 270), w = top * g.nextDouble(.86, 1.12);
            double q = Math.hypot(dx - d * Math.cos(a), dz - d * Math.sin(a)) / w;
            if (q < 1) best = Math.max(best, top * Math.pow(1 - q, 1.3));
        }
        double ridge = 1 - Math.abs(s.n(x, z, 58, 3)), fine = 1 - Math.abs(s.n(x, z, 21, 4));
        h += best * (.78 + .26 * ridge) + Math.min(best, 60) / 60 * 17 * fine;
        return Math.min(425, lerpLand(nat, h, inland, 80));
    }

    private static BlockState iceSkin(SmpRemake.Site s, int x, int y, int z, int top, int slope) {
        if (top < 63) return y > top - 3 ? Blocks.GRAVEL.defaultBlockState() : null;
        double n = NaturalIslands.noise(s.salt() ^ 5L, x / 15. + y / 31., z / 15.);
        if (slope >= 3) return (n > .42 ? Blocks.BLUE_ICE : n > .16 ? Blocks.PACKED_ICE : n < -.5 ? Blocks.TUFF : roll(x, y, z) < 25 ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState();
        return y > top - 3 ? Blocks.SNOW_BLOCK.defaultBlockState() : y > top - 6 ? Blocks.PACKED_ICE.defaultBlockState() : null;
    }

    // ------------------------------------------------------------------ escalada

    static final int SUMMIT = 452;

    /** Montanha única de 400 blocos; uma trilha em espiral de verdade sobe até o cume. */
    private static double climb(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        double d = Math.hypot(dx, dz);
        if (d > 560 || inland < -30) return Double.NaN;
        double a = Math.atan2(dz, dx), q = Math.clamp(1 - (d - 20) / 440, 0, 1);
        if (d < 21) return SUMMIT;
        double rock = 1 + .1 * NaturalIslands.noise(s.salt(), a * 5, 1) * q * (1 - q) * 4;
        double h0 = 66 + (SUMMIT - 66) * Math.min(1, Math.pow(q, 1.75) * rock) + 5 * s.n(x, z, 22, 2) * fade((d - 30) / 60) * fade(q * 9);
        double turn = 46, phase = Mth.positiveModulo(h0 + turn * a / Math.TAU, turn), flat = 17;
        double h = h0 - phase + (phase < flat ? 0 : (phase - flat) * turn / (turn - flat));
        h = 66 + (h - 66) * fade((h0 - 70) / 24) + (h0 - 66) * (1 - fade((h0 - 70) / 24));
        return inland < 40 ? nat + (h - nat) * fade((inland + 25) / 65) : Math.min(SUMMIT, h);
    }

    private static BlockState climbSkin(SmpRemake.Site s, int x, int y, int z, int top, int slope) {
        if (top < 63) return y > top - 3 ? Blocks.GRAVEL.defaultBlockState() : null;
        double n = NaturalIslands.noise(s.salt() ^ 5L, x / 9., z / 9. + y / 70.);
        if (slope >= 3) return (n > .45 ? Blocks.BLUE_ICE : n > .2 ? Blocks.PACKED_ICE : n < -.4 ? Blocks.DEEPSLATE : roll(x, y, z) < 30 ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState();
        return y > top - 3 ? (roll(x, 0, z) < 5 && top > 160 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK).defaultBlockState() : null;
    }

    private static void climbBuild(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        m.loot = "minecraft:chests/ancient_city";
        // Acampamentos aquecidos na trilha, um por volta da espiral.
        for (double a = .3; a < 6.2; a += 1.55) for (int d = 60; d < 430; d++) {
            int x = s.x() + (int) (d * Math.cos(a)), z = s.z() + (int) (d * Math.sin(a)), h = m.ground.applyAsInt(x, z);
            boolean flat = true;
            for (int k = 0; k < 8 && flat; k++) flat = Math.abs(m.ground.applyAsInt(x + (int) Math.round(3.4 * Math.cos(k * .785)), z + (int) Math.round(3.4 * Math.sin(k * .785))) - h) <= 1;
            if (!flat || h < 82 || h > 440) continue;
            m.set(x, h + 1, z, Blocks.CAMPFIRE);
            for (int k = 0; k < 8; k++) {
                int u = x + (int) Math.round(3 * Math.cos(k * .785)), w = z + (int) Math.round(3 * Math.sin(k * .785));
                m.set(u, h, w, Blocks.STRIPPED_SPRUCE_WOOD);
                if (k % 2 == 0) { m.set(u, h + 1, w, Blocks.SPRUCE_FENCE); m.set(u, h + 2, w, k == 0 ? Blocks.LANTERN : Blocks.RED_WOOL); }
            }
            if (g.nextInt(3) == 0) m.set(x + 2, h + 1, z, Blocks.BARREL);
            if (h > 200) m.mob(x + 2, h + 1, z + 2, h > 330 ? "luminousworld:yeti|minecraft:polar_bear" : "alexsmobs:froststalker|minecraft:stray", null, h > 330 ? 120 : 0, 0, h > 330 ? 1.5 : 0, null);
            d += 34;
        }
        // Agulhas de rocha em volta do maciço, com pontes de corda entre elas.
        for (int i = 0; i < 16; i++) {
            double a = i * Math.TAU / 16 + g.nextDouble(-.1, .1), d = g.nextDouble(330, 455), h = g.nextDouble(70, 170);
            double x = s.x() + d * Math.cos(a), z = s.z() + d * Math.sin(a), y = m.ground.applyAsInt((int) x, (int) z);
            m.path(.14, (u, v, w, q, t) -> climbSkin(s, u, v, w, v + 9, t > .97 ? 0 : 9), new double[]{x, y - 8, z, h * .2}, new double[]{x + 4, y + h * .5, z, h * .12}, new double[]{x + 6, y + h, z + 3, 2});
        }
        SmpRemakeTowns.summit(m, s.x(), SUMMIT, s.z());
    }

    // ------------------------------------------------------------------ cachoeira

    private static double falls(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        double d = Math.hypot(dx, dz);
        boolean channel = Math.abs(dx + 9 * Math.sin(dz / 60)) < 27 + 5 * s.n(x, z, 18, 6) && dz > 0;
        if (inland < 2 && !channel) return Double.NaN;
        double mesa = fade((132 + 13 * s.n(x, z, 34, 1) * fade((Math.abs(dx) - 26) / 20) - Math.hypot(dx * .72, dz + 170)) / 7);
        double h = 68 + 5 * s.n(x, z, 55, 2) + 3 * s.n(x, z, 19, 3);
        double out = lerpLand(nat, h, inland, 60);
        out = h + (out - h) * fade((d - 260) / 160);
        if (d < 62 + 5 * s.n(x, z, 15, 5)) out = 46 + 4 * s.n(x, z, 13, 7);
        else if (channel && inland < 9999) out = Math.min(out, 50);
        else if (d < 84) out = Math.min(out, 64 + (d - 60) * .25);
        double high = 176 + 7 * s.n(x, z, 40, 4) + 4 * s.n(x, z, 12, 8);
        if (Math.abs(dx) < 24 + 4 * s.n(x, z, 21, 9) && dz < -30) high = 170;
        double terrace = fade((178 + 10 * s.n(x, z, 28, 10) - Math.hypot(dx * .72, dz + 190)) / 9) * (Math.abs(dx) > 62 ? 1 : 0);
        out += (112 + 6 * s.n(x, z, 30, 11) - out) * terrace;
        return out + (high - out) * mesa;
    }

    static final int FALL_TOP = 172;

    private static void fallsBuild(SmpSculpt m, SmpRemake.Site s) {
        // Rio no alto e a queda larga que despenca de 170 até o lago.
        for (int dx = -21; dx <= 21; dx++) {
            int edge = Integer.MIN_VALUE;
            for (int dz = -300; dz < 10; dz++) if (m.ground.applyAsInt(s.x() + dx, s.z() + dz) > 150) edge = dz;
            if (edge == Integer.MIN_VALUE) continue;
            for (int dz = edge; dz > edge - 170; dz--) {
                int g = m.ground.applyAsInt(s.x() + dx, s.z() + dz);
                if (g < 160 || g > 171 || Math.abs(dx) > 20) continue;
                for (int y = g + 1; y <= 171; y++) m.set(s.x() + dx, y, s.z() + dz, Blocks.WATER);
            }
            if (Math.abs(dx) > 19) continue;
            int thick = Math.abs(dx) < 15 ? 3 : 2;
            for (int k = 1; k <= thick; k++) for (int y = 171 - (k - 1) * (k - 1); y >= 63; y--) m.set(s.x() + dx, y, s.z() + edge + k + (171 - y) / 60, FALL);
        }
        for (int e : new int[]{-74, -52, 50, 71, 88}) for (int w = 0; w < 5; w++) {
            int edge = Integer.MIN_VALUE, floor = 0;
            for (int dz = -300; dz < 40; dz++) { int g = m.ground.applyAsInt(s.x() + e + w, s.z() + dz); if (g > 150) edge = dz; }
            if (edge == Integer.MIN_VALUE) continue;
            floor = m.ground.applyAsInt(s.x() + e + w, s.z() + edge + 3);
            for (int y = 172; y > Math.max(62, floor); y--) { m.set(s.x() + e + w, y, s.z() + edge + 1, FALL); m.set(s.x() + e + w, y, s.z() + edge + 2, FALL); }
        }
        var g = new SplittableRandom(s.salt());
        for (int i = 0; i < 30; i++) {
            double a = g.nextDouble(Math.PI, Math.TAU), r = g.nextDouble(44, 62);
            m.ball(s.x() + r * Math.cos(a), 62, s.z() + r * Math.sin(a), g.nextDouble(4, 9), g.nextDouble(4, 9), g.nextDouble(4, 9), .25, ROCK);
        }
        // Base do redemoinho luminoso que leva ao Céu.
        int cx = s.x() + 46, cz = s.z() + 22;
        m.disc(cx, 62, cz, 0, 13, mix(Blocks.PRISMARINE_BRICKS, 60, Blocks.DARK_PRISMARINE, 28, Blocks.SEA_LANTERN, 12));
        m.disc(cx, 63, cz, 11.4, 13, mix(Blocks.PRISMARINE_BRICKS, 85, Blocks.SEA_LANTERN, 15));
        for (int y = 40; y < 62; y++) m.disc(cx, y, cz, 9, 11, solid(Blocks.PRISMARINE_BRICKS));
        for (int i = 0; i < 26; i++) m.set(cx - 13 - i, 62, cz + (i % 2), Blocks.SPRUCE_PLANKS);
    }

    // ------------------------------------------------------------------ redemoinho de areia

    private static double sandHole(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        if (inland < 2) return Double.NaN;
        double d = Math.hypot(dx, dz), a = Math.atan2(dz, dx);
        double h = 67 + 2.2 * s.n(x, z, 70, 1) + 1.6 * Math.sin((x + 14 * s.n(x, z, 50, 2)) / 13.);
        double rim = fade((210 - inland) / 90) * fade((s.n(x, z, 62, 3) - .22) / .16);
        h += rim * (20 + 26 * (1 - Math.abs(s.n(x, z, 22, 4))));
        if (d < 170) {
            double q = 1 - d / 170;
            h = h * (1 - fade(q * 5)) + fade(q * 5) * (66 - 92 * Math.pow(q, 1.25) + 2.4 * Math.sin(3 * a + d / 7.5) * fade(d / 40));
        }
        if (d < 9) h = -40;
        return lerpLand(nat, h, inland, 46);
    }

    private static BlockState sandSkin(SmpRemake.Site s, int x, int y, int z, int top, int slope) {
        double d = Math.hypot(x - s.x(), z - s.z());
        if (d < 172) {
            double a = Math.atan2(z - s.z(), x - s.x());
            if (d < 11) return Blocks.CUT_SANDSTONE.defaultBlockState();
            return (Math.sin(3 * a + d / 7.5) > .55 ? Blocks.SMOOTH_SANDSTONE : y == top ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState();
        }
        if (slope > 2) return (Math.floorMod(y, 9) < 2 ? Blocks.CUT_SANDSTONE : Math.floorMod(y, 9) < 4 ? Blocks.ORANGE_TERRACOTTA : Blocks.SANDSTONE).defaultBlockState();
        return y > top - 4 ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
    }

    static final int SAND_HALL = -46;
    /** Coluna de bolhas que sobe: leva depressa e deixa respirar. */
    private static final BlockState LIFT = Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(net.minecraft.world.level.block.BubbleColumnBlock.DRAG_DOWN, false);

    /** Templo soterrado sob o vórtice: quem sobrevive à queda cai num lago raso e encontra o tesouro. */
    private static void sandHall(SmpSculpt m, SmpRemake.Site s) {
        int x = s.x(), z = s.z(), f = SAND_HALL;
        m.loot = "minecraft:chests/desert_pyramid";
        m.box(x - 40, f - 3, z - 40, x + 40, f + 22, z + 40, mix(Blocks.SANDSTONE, 50, Blocks.CUT_SANDSTONE, 30, Blocks.SMOOTH_SANDSTONE, 20));
        m.box(x - 37, f, z - 37, x + 37, f + 19, z + 37, Blocks.AIR);
        for (int y = f + 19; y < f + 34; y++) { m.disc(x, y, z, 0, 8.4, AIR); }
        for (int u = -30; u <= 30; u += 12) for (int w = -30; w <= 30; w += 12) {
            if (Math.abs(u) < 12 && Math.abs(w) < 12) continue;
            m.box(x + u - 1, f, z + w - 1, x + u + 1, f + 19, z + w + 1, mix(Blocks.CHISELED_SANDSTONE, 20, Blocks.CUT_SANDSTONE, 80));
            m.set(x + u, f + 9, z + w + 2, Blocks.OCHRE_FROGLIGHT);
            m.set(x + u, f + 9, z + w - 2, Blocks.OCHRE_FROGLIGHT);
        }
        m.disc(x, f - 1, z, 0, 9, solid(Blocks.WATER));
        m.disc(x, f - 2, z, 0, 9, solid(Blocks.WATER));
        m.disc(x, f - 1, z, 9, 10.5, solid(Blocks.GOLD_BLOCK));
        // Altar com sarcófagos e cofres.
        m.box(x - 14, f, z - 36, x + 14, f + 1, z - 24, Blocks.CUT_SANDSTONE);
        m.box(x - 9, f + 2, z - 36, x + 9, f + 3, z - 28, Blocks.CHISELED_SANDSTONE);
        m.ball(x + .5, f + 11, z - 33, 5, 5, 3, 0, mix(Blocks.GOLD_BLOCK, 90, Blocks.OCHRE_FROGLIGHT, 10));
        for (int e = -8; e <= 8; e += 4) m.set(x + e, f + 4, z - 30, Blocks.CHEST);
        for (int e = -1; e <= 1; e += 2) {
            m.mob(x + e * 10, f + 2, z - 20, "cataclysm:kobolediator|minecraft:husk", "Guardião do Vórtice", 260, 18, 0, "tpirateswg_vortice");
            for (int i = 0; i < 4; i++) m.mob(x + e * (16 + i * 4), f + 1, z + 6 - i * 6, "cataclysm:koboleton|minecraft:husk", null, 60, 9, 0, null);
        }
        // Saída: elevador de água até a borda da ilha.
        for (int y = f; y < 72; y++) { m.disc(x + 210, y, z, 0, 3.5, solid(Blocks.CUT_SANDSTONE)); }
        for (int y = f; y < 72; y++) m.disc(x + 210, y, z, 0, 1.5, (u, v, w, q, t) -> LIFT);
        m.disc(x + 210, f - 1, z, 0, 1.5, solid(Blocks.SOUL_SAND));
        for (int u = 37; u <= 210; u++) for (int w = -2; w <= 2; w++) for (int y = -1; y <= 4; y++) {
            boolean in = Math.abs(w) < 2 && y >= 0 && y < 4;
            if (u > 208 && !in) continue;
            m.set(x + u, f + y, z + w, u > 208 ? LIFT : (in ? Blocks.AIR : u % 14 == 0 && y == 4 ? Blocks.OCHRE_FROGLIGHT : Blocks.CUT_SANDSTONE).defaultBlockState());
        }
        for (int u = 206; u <= 208; u++) for (int w = -1; w <= 1; w++) m.set(x + u, f, z + w, Blocks.SMOOTH_SANDSTONE);
    }

    // ------------------------------------------------------------------ anel dos redemoinhos

    private static double whirlRing(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        double d = Math.hypot(dx, dz);
        if (d > 330) return Double.NaN;
        if (inland > -4) {
            double crest = 1 - Math.abs(s.n(x, z, 38, 1)), spire = Math.max(0, s.n(x, z, 24, 2) - .3);
            return 62 + Math.min(inland + 4, 46) * (.4 + .75 * crest) + spire * 62 * fade(inland / 30);
        }
        double deep = d < 210 ? 8 + 10 * fade((d - 40) / 110) : 34;
        double v = deep + (58 - deep) * fade(1 + (inland + 4) / 34);
        return d > 260 ? v + (nat - v) * fade((d - 285) / 45) : v;
    }

    private static void whirlBuild(SmpSculpt m, SmpRemake.Site s) {
        var g = new SplittableRandom(s.salt());
        // Pontas de rocha e destroços presos no anel, como na referência.
        for (int i = 0; i < 22; i++) {
            double a = i * Math.TAU / 22 + g.nextDouble(-.1, .1);
            if (Math.abs(a - Math.PI / 2) < .3) continue;
            double r = g.nextDouble(168, 292), h = g.nextDouble(16, 48);
            m.path(.2, ROCK, new double[]{s.x() + r * Math.cos(a), 30, s.z() + r * Math.sin(a), h * .5}, new double[]{s.x() + r * .97 * Math.cos(a), 66, s.z() + r * .97 * Math.sin(a), h * .3}, new double[]{s.x() + r * .9 * Math.cos(a + .05), 66 + h, s.z() + r * .9 * Math.sin(a + .05), 1.2});
        }
        for (int i = 0; i < 5; i++) {
            double a = .3 + i * 1.3, r = 150;
            int x = s.x() + (int) (r * Math.cos(a)), z = s.z() + (int) (r * Math.sin(a));
            m.tube(x, 58, z, x + 3, 84, z + 4, 1.4, .8, 0, solid(Blocks.SPRUCE_LOG));
            m.ball(x, 60, z, 11, 4, 5, .15, (u, v, w, d, t) -> d > .25 ? null : roll(u, v, w) < 78 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : null);
        }
        // Funil escavado na água: o mar desce em degraus até o portal.
        for (int y = 18; y <= 62; y++) m.disc(s.x(), y, s.z(), 0, whirlRadius(y), AIR);
        // Fundo do vórtice: portal luminoso.
        m.disc(s.x(), 9, s.z(), 0, 24, mix(Blocks.DARK_PRISMARINE, 60, Blocks.SEA_LANTERN, 14, Blocks.PRISMARINE_BRICKS, 26));
        // Cais com mergulhadores: baús trazem o capacete.
        SmpRemakeTowns.diveCamp(m, s, g);
    }

    static double whirlRadius(double y) { return 9 + 62 * Math.pow(Math.clamp((y - 18) / 44, 0, 1), 1.9); }

    // ------------------------------------------------------------------ cactos

    private static double cactusLand(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        double river = Math.abs(dx - river(s, dz));
        boolean mouth = dz > -.45 * s.r();
        if (inland < 2 && !(mouth && river < 30 && dz > 0)) return Double.NaN;
        double h = 69 + 3 * s.n(x, z, 70, 1) + 9 * fade((s.n(x, z, 110, 2) - .1) / .4) + 1.2 * s.n(x, z, 14, 3);
        double out = lerpLand(nat, h, inland, 70);
        if (mouth) {
            double w = 24 + 6 * s.n(x, z, 40, 4) + 16 * fade(dz / s.r());
            if (river < w) out = Math.min(out, 52 + 9 * fade(river / w));
            else if (river < w + 90) out = Math.min(out, 65 + fade((river - w - 46) / 44) * 30);
        }
        return out;
    }

    static double river(SmpRemake.Site s, double dz) { return 34 * Math.sin(dz / 130) + 14 * Math.sin(dz / 47); }

    private static BlockState cactusSkin(SmpRemake.Site s, int x, int y, int z, int top, int slope) {
        if (slope > 2) return (Math.floorMod(y, 11) < 4 ? Blocks.TERRACOTTA : Math.floorMod(y, 11) < 7 ? Blocks.ORANGE_TERRACOTTA : Blocks.SANDSTONE).defaultBlockState();
        if (top > 64 && s.n(x, z, 23, 8) > .45 && y == top) return Blocks.COARSE_DIRT.defaultBlockState();
        return y > top - 4 ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
    }

    /** Cacto-montanha de Whisky Peak: corpo nervurado, braços de bolas e lápides em cruz presas à casca, viradas para fora. */
    static void cactus(SmpSculpt m, double x, double y, double z, double r, double h, SplittableRandom g) {
        Paint skin = (u, v, w, d, t) -> {
            double rib = Math.cos(18 * Math.atan2(w + .5 - z, u + .5 - x));
            int q = roll(u, v, w);
            return (rib > .55 ? (q < 50 ? Blocks.LIME_TERRACOTTA : Blocks.GREEN_CONCRETE_POWDER) : rib > -.3 ? (q < 60 ? Blocks.GREEN_TERRACOTTA : Blocks.GREEN_WOOL) : Blocks.GREEN_TERRACOTTA).defaultBlockState();
        };
        m.ribbed(x, y + h * .42, z, r, h * .58, 18, solidSand(skin, y + h * .42, h));
        tombs(m, x, y + h * .42, z, r, h * .58, y + 7, (int) (r * h / 34), g);
        int arms = 2 + g.nextInt(3);
        for (int i = 0; i < arms; i++) {
            double a = Math.TAU * i / arms + g.nextDouble(.7), b = r * g.nextDouble(.34, .46);
            double px = x + r * .8 * Math.cos(a), py = y + h * g.nextDouble(.42, .62), pz = z + r * .8 * Math.sin(a);
            for (int k = 0; k < 4 + g.nextInt(2); k++) {
                Paint arm = skin;
                m.ball(px, py, pz, b, b * 1.06, b, 0, arm);
                tombs(m, px, py, pz, b, b * 1.06, y + 7, (int) (b * 1.1), g);
                px += Math.cos(a) * b * (k == 0 ? 1.15 : .35);
                pz += Math.sin(a) * b * (k == 0 ? 1.15 : .35);
                py += b * (k == 0 ? .5 : 1.32);
                b *= .87;
            }
        }
    }

    private static Paint solidSand(Paint skin, double mid, double h) { return (x, y, z, d, t) -> d > .16 ? Blocks.SANDSTONE.defaultBlockState() : skin.at(x, y, z, d, t); }

    /** Cruzes de pedra: em pé no topo, deitadas nas laterais, sempre com a base na casca. */
    private static void tombs(SmpSculpt m, double x, double y, double z, double r, double ry, double minY, int count, SplittableRandom g) {
        var stone = new BlockState[]{Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.POLISHED_ANDESITE.defaultBlockState(), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState()};
        for (int i = 0; i < count; i++) {
            double a = i * 2.39996, v = 1 - 1.75 * (i + .5) / count, f = Math.sqrt(Math.max(0, 1 - v * v));
            double nx = f * Math.cos(a) / r, ny = v / ry, nz = f * Math.sin(a) / r, l = Math.sqrt(nx * nx + ny * ny + nz * nz);
            nx /= l; ny /= l; nz /= l;
            double sx = x + r * f * Math.cos(a), sy = y + ry * v, sz = z + r * f * Math.sin(a);
            if (sy < minY) continue;
            // Eixo dominante: a haste sai reta da casca; os braços ficam no plano da casca.
            int ax = Math.abs(ny) >= Math.max(Math.abs(nx), Math.abs(nz)) ? 1 : Math.abs(nx) >= Math.abs(nz) ? 0 : 2;
            int sg = (ax == 0 ? nx : ax == 1 ? ny : nz) > 0 ? 1 : -1;
            var b = stone[g.nextInt(3)];
            int len = 5 + g.nextInt(2), arm = len - 2;
            for (int k = -2; k < len; k++) cross(m, sx, sy, sz, ax, sg * k, 0, b);
            for (int e : new int[]{-1, 1}) cross(m, sx, sy, sz, ax, sg * arm, e, b);
        }
    }

    private static void cross(SmpSculpt m, double x, double y, double z, int axis, int out, int side, BlockState b) {
        int u = Mth.floor(x), v = Mth.floor(y), w = Mth.floor(z);
        if (axis == 0) m.set(u + out, v, w + side, b);
        else if (axis == 1) m.set(u + side, v + out, w, b);
        else m.set(u + side, v, w + out, b);
    }

    // ------------------------------------------------------------------ elefante, mão, caveira, tridente

    private static void elephant(SmpSculpt m, SmpRemake.Site s) {
        double x = s.x(), z = s.z() - 20;
        Paint hide = (u, v, w, d, t) -> {
            double n = NaturalIslands.noise(s.salt(), u / 17., w / 17. + v / 23.);
            int q = roll(u, v, w);
            if (n > .55) return Blocks.MOSS_BLOCK.defaultBlockState();
            if (Math.floorMod(v + (int) (3 * n), 23) == 0 && q < 70) return Blocks.COBBLESTONE.defaultBlockState();
            return (q < 58 ? Blocks.STONE : q < 82 ? Blocks.ANDESITE : q < 94 ? Blocks.TUFF : Blocks.COBBLESTONE).defaultBlockState();
        };
        Paint tusk = mix(Blocks.CALCITE, 55, Blocks.SMOOTH_QUARTZ, 45);
        m.ball(x, 104, z - 44, 84, 80, 122, .04, hide);
        m.ball(x, 92, z - 118, 82, 68, 62, .04, hide);
        m.ball(x, 112, z + 40, 76, 70, 62, .04, hide);
        for (int e = -1; e <= 1; e += 2) {
            m.ball(x + e * 76, 72, z - 92, 36, 38, 58, .05, hide);
            m.path(.04, hide, new double[]{x + e * 52, 86, z + 58, 31}, new double[]{x + e * 60, 66, z + 104, 26}, new double[]{x + e * 62, 60, z + 168, 23});
            for (int k = -1; k <= 1; k++) {
                m.ball(x + e * 62 + k * 13, 56, z + 189, 7, 8, 7, 0, tusk);
                m.ball(x + e * 92 + k * 10, 48, z - 36, 7, 8, 7, 0, tusk);
            }
        }
        // Pescoço e cabeça erguidos, testa dupla.
        m.path(.04, hide, new double[]{x, 128, z + 50, 62}, new double[]{x, 154, z + 104, 54}, new double[]{x, 164, z + 128, 50});
        m.ball(x, 168, z + 140, 50, 54, 46, .03, hide);
        for (int e = -1; e <= 1; e += 2) {
            m.ball(x + e * 18, 210, z + 134, 25, 22, 25, .03, hide);
            // Orelhas: leque largo e fino, puxado para trás.
            for (int k = 0; k < 7; k++) {
                double q = -1.15 + k * .37;
                m.ball(x + e * (54 + 38 * Math.cos(q)), 170 + 42 * Math.sin(q), z + 116 - 5 * k, 27, 25, 7, .02, hide);
            }
            m.ball(x + e * 72, 164, z + 107, 33, 38, 6, 0, mix(Blocks.TUFF, 60, Blocks.GRANITE, 40));
            m.ball(x + e * 43, 180, z + 168, 9, 9, 9, 0, solid(Blocks.POLISHED_BLACKSTONE));
            m.ball(x + e * 46, 181, z + 173, 5, 5, 5, 0, solid(Blocks.OCHRE_FROGLIGHT));
            m.ball(x + e * 47, 181, z + 176, 2.4, 3.4, 2.4, 0, solid(Blocks.OBSIDIAN));
            m.path(0, tusk, new double[]{x + e * 27, 142, z + 168, 10}, new double[]{x + e * 40, 116, z + 200, 9}, new double[]{x + e * 42, 100, z + 238, 7}, new double[]{x + e * 32, 108, z + 272, 4}, new double[]{x + e * 24, 124, z + 288, 1.6});
        }
        // Tromba anelada que toca o mar e volta para cima.
        Paint ring = (u, v, w, d, t) -> Math.floorMod(v + w / 2, 7) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : hide.at(u, v, w, d, t);
        m.path(.02, ring, new double[]{x, 162, z + 166, 27}, new double[]{x, 132, z + 198, 23}, new double[]{x + 2, 96, z + 214, 19}, new double[]{x + 8, 66, z + 232, 16}, new double[]{x + 26, 56, z + 254, 13}, new double[]{x + 50, 66, z + 264, 11}, new double[]{x + 60, 86, z + 256, 9});
        m.path(.03, hide, new double[]{x, 120, z - 168, 10}, new double[]{x + 26, 88, z - 196, 7}, new double[]{x + 58, 68, z - 190, 5});
        m.ball(x + 62, 66, z - 188, 9, 11, 9, .2, mix(Blocks.COBBLED_DEEPSLATE, 100));
        // Escadaria pela cauda até o dorso e um santuário entre as orelhas.
        SmpRemakeTowns.elephantShrine(m, s.x(), 183, (int) z - 44);
        double[] prev = null;
        for (int i = 0; i <= 200; i++) {
            double t = i / 200., a = -1.6 - t * 1.35, rx = 90 * (1 - .5 * t), px = x + rx * Math.cos(a), pz = z - 44 + 128 * (1 - .45 * t) * Math.sin(a);
            double q = 1 - Mth.square((px - x) / 84) - Mth.square((pz - z + 44) / 122);
            double py = Math.max(66, 104 + 80 * Math.sqrt(Math.max(0, q)));
            if (prev != null) for (int w = -2; w <= 2; w++) m.line(prev[0] + w, prev[1], prev[2], px + w, py, pz, Blocks.STONE_BRICKS.defaultBlockState());
            prev = new double[]{px, py, pz};
        }
    }

    private static double handScale(SmpRemake.Site s) { return Math.min(s.r(), 430); }

    private static double palm(SmpRemake.Site s, int x, int z, double dx, double dz, double inland, double nat) {
        if (inland < 2) return Double.NaN;
        double r = handScale(s), d = Math.hypot(dx * 1.05, dz - r * .24) / (r * .44);
        double h = 70 + 3 * s.n(x, z, 30, 1) + (d < 1.15 ? 30 * d * d * fade(inland / 40) + 13 * fade((s.n(x, z, 48, 2) - .1) / .5) * d : 12);
        return lerpLand(nat, h, inland, 22);
    }

    private static void hand(SmpSculpt m, SmpRemake.Site s) {
        double r = handScale(s), x = s.x(), z = s.z();
        Paint rock = (u, v, w, d, t) -> {
            double n = NaturalIslands.noise(s.salt() ^ 9L, u / 11., w / 11. + v / 17.);
            return n > .46 ? Blocks.MOSS_BLOCK.defaultBlockState() : ROCK.at(u, v, w, d, t);
        };
        // {base x, base z, ponta x, ponta z, altura, raio}: polegar, indicador, médio, anelar, mínimo.
        double[][] f = {{-.42, .12, -.66, -.12, 168, .078}, {-.27, -.1, -.33, -.62, 236, .066}, {0, -.14, 0, -.74, 262, .07}, {.26, -.1, .31, -.64, 240, .065}, {.42, .02, .56, -.42, 196, .054}};
        for (int i = 0; i < 5; i++) {
            var p = f[i];
            double bx = x + p[0] * r, bz = z + p[1] * r, tx = x + p[2] * r, tz = z + p[3] * r, w = p[5] * r, h = p[4];
            m.path(.07, rock, new double[]{bx, 52, bz, w * 1.3}, new double[]{bx + (tx - bx) * .3, 62 + (h - 62) * .36, bz + (tz - bz) * .36, w * 1.08},
                    new double[]{bx + (tx - bx) * .72, 62 + (h - 62) * .74, bz + (tz - bz) * .74, w * .98}, new double[]{tx, h, tz, w * .8});
            m.ball(tx, h, tz, w * .84, w * .9, w * .84, .05, rock);
            // Juntas marcadas e unha clara, para ler como dedo.
            for (double t : new double[]{.36, .74}) m.ball(bx + (tx - bx) * (t - .03), 62 + (h - 62) * t, bz + (tz - bz) * t, w * 1.17, w * .5, w * 1.17, .06, rock);
            m.ball(tx + (p[2] - p[0]) * w * .8, h + w * .12, tz - w * .66, w * .5, w * .62, w * .34, 0, mix(Blocks.CALCITE, 60, Blocks.DIORITE, 40));
            // Fio de água caindo da ponta.
            if (i != 2) for (int e = 0; e < 3; e++) for (int y = (int) (h - w * .3); y >= 63; y--) m.set((int) (tx + e), y, (int) (tz + w * .86), FALL);
        }
        var g = new SplittableRandom(s.salt());
        for (int i = 0; i < 14; i++) {
            double a = g.nextDouble(.25, Math.PI - .25), d = r * g.nextDouble(.74, .95), h = g.nextDouble(8, 26);
            m.path(.2, ROCK, new double[]{x + d * Math.cos(a), 32, z + d * Math.sin(a), h * .6}, new double[]{x + d * Math.cos(a) + 2, 62 + h, z + d * Math.sin(a), 1.4});
        }
        // Bosques nas linhas da palma, com clareiras entre eles.
        var bark = mix(Blocks.OAK_WOOD, 70, Blocks.DARK_OAK_WOOD, 30);
        var leaf = leaves(leaf(Blocks.OAK_LEAVES), leaf(Blocks.JUNGLE_LEAVES));
        for (int i = 0; i < 220; i++) {
            double a = g.nextDouble(Math.TAU), d = r * .4 * Math.sqrt(g.nextDouble()), u = x + d * Math.cos(a), v = z + r * .24 + d * Math.sin(a), h = g.nextDouble(14, 30);
            int y = m.ground.applyAsInt((int) u, (int) v);
            if (y < 66 || d < 40 || NaturalIslands.noise(s.salt() ^ 5L, u / 46, v / 46) < .12) continue;
            tree(m, u, y, v, h, h * .07, h * .42, 5, 0, bark, leaf, g);
        }
    }

    private static void skullRock(SmpSculpt m, SmpRemake.Site s) {
        double r = 46, x = s.x(), z = s.z() - s.r() * .52;
        int y = Math.max(66, m.ground.applyAsInt((int) x, (int) z));
        double cy = y + 52;
        m.ball(x, cy + 6, z, r, r * .95, r * 1.05, .04, ROCK);
        m.ball(x, cy - 26, z + 16, r * .72, r * .62, r * .74, .04, ROCK);
        for (int e = -1; e <= 1; e += 2) {
            m.ball(x + e * 17, cy + 2, z + 42, 11.5, 12, 15, .06, AIR);
            m.ball(x + e * 17, cy + 1, z + 31, 3, 3, 3, 0, solid(Blocks.SHROOMLIGHT));
            m.ball(x + e * 40, cy - 14, z + 22, 9, 13, 14, .1, AIR);
        }
        m.path(0, AIR, new double[]{x, cy - 10, z + 50, 4}, new double[]{x, cy - 20, z + 50, 7});
        m.ball(x, cy - 46, z + 40, 24, 9, 24, .05, AIR);
        for (int i = -4; i <= 4; i++) m.path(0, mix(Blocks.CALCITE, 80, Blocks.DIORITE, 20), new double[]{x + i * 5, cy - 34, z + 46 - Math.abs(i) * 1.6, 2.1}, new double[]{x + i * 5, cy - 43, z + 46 - Math.abs(i) * 1.6, 1.6});
        m.ball(x, cy - 40, z + 8, 22, 12, 22, .1, AIR);
        m.set((int) x, m.ground.applyAsInt((int) x, (int) z) + 1, (int) z, Blocks.CHEST);
    }

    /** Tridente colossal fincado no mar, com colunata, estátua de ondas e cascatas. */
    private static void trident(SmpSculpt m, SmpRemake.Site s) {
        int x = s.x(), z = s.z();
        while (s.island().interior(x, z) > -34) z++;
        z += 26;
        Paint metal = (u, v, w, d, t) -> { int q = roll(u, v, w); return (q < 8 ? Blocks.SEA_LANTERN : q < 60 ? Blocks.PRISMARINE_BRICKS : q < 84 ? Blocks.DARK_PRISMARINE : Blocks.PRISMARINE).defaultBlockState(); };
        Paint gold = mix(Blocks.GOLD_BLOCK, 70, Blocks.RAW_GOLD_BLOCK, 20, Blocks.OCHRE_FROGLIGHT, 10);
        double cx = x + .5, cz = z + .5;
        m.path(.22, ROCK, new double[]{cx, 26, cz, 44}, new double[]{cx, 56, cz, 32}, new double[]{cx, 76, cz, 17});
        m.tube(cx, 60, cz, cx, 196, cz, 7.5, 6, 0, metal);
        for (int y : new int[]{88, 108, 128, 148, 168}) m.tube(cx, y, cz, cx, y + 4, cz, 9, 9, 0, gold);
        m.ball(cx, 196, cz, 15, 12, 12, 0, gold);
        m.ball(cx, 196, cz + 9, 6, 6, 6, 0, solid(Blocks.SEA_LANTERN));
        m.path(0, metal, new double[]{cx - 38, 214, cz, 7}, new double[]{cx - 24, 197, cz, 8}, new double[]{cx, 194, cz, 9}, new double[]{cx + 24, 197, cz, 8}, new double[]{cx + 38, 214, cz, 7});
        double[][] prongs = {{0, 290}, {-40, 268}, {40, 268}};
        for (var p : prongs) {
            m.path(0, metal, new double[]{cx + p[0] * .96, 204, cz, 7}, new double[]{cx + p[0], 236, cz, 6}, new double[]{cx + p[0], p[1] - 22, cz, 5});
            m.tube(cx + p[0], p[1] - 24, cz, cx + p[0], p[1] + 8, cz, 9, .6, 0, gold);
            for (int e = -1; e <= 1; e += 2) m.tube(cx + p[0], p[1] - 22, cz, cx + p[0] + e * 15, p[1] - 38, cz, 3.6, .7, 0, gold);
        }
        for (int i = 0; i < 6; i++) {
            double a = i * Math.TAU / 6 + .3;
            int u = (int) (cx + 19 * Math.cos(a)), w = (int) (cz + 19 * Math.sin(a));
            for (int y = 74; y > 62; y--) for (int e = 0; e < 3; e++) m.set(u + e, y, w, FALL);
        }
        // Avenida de colunas do templo até o tridente e círculo de colunas quebradas no mar.
        for (int i = 0; i < 15; i++) {
            int w = z - 40 - i * 11;
            for (int e = -1; e <= 1; e += 2) column(m, x + e * 13, w, i % 4 == 2 ? 14 : 26, metal);
            for (int u = -6; u <= 6; u++) for (int k = 0; k < 11; k++) {
                int gy = m.ground.applyAsInt(x + u, w + k);
                if (gy < 66) m.set(x + u, 66, w + k, Math.abs(u) == 6 ? Blocks.DARK_PRISMARINE : roll(u, 1, w + k) < 12 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE_BRICKS);
            }
        }
        for (int i = 0; i < 18; i++) {
            double a = i * Math.TAU / 18;
            column(m, (int) (cx + 74 * Math.cos(a)), (int) (cz + 74 * Math.sin(a)), 8 + (i * 7) % 24, metal);
        }
        m.loot = "minecraft:chests/buried_treasure";
        m.set(x + 9, 78, z, Blocks.CHEST);
        m.mob(x, 80, z + 12, "cataclysm:deepling_warlock|minecraft:elder_guardian", "Sacerdote de Poseidon", 220, 14, 0, null);
        for (int i = 0; i < 6; i++) m.mob(x + (i % 3 - 1) * 8, 68, z - 52 - i * 16, "cataclysm:deepling_brute|minecraft:drowned", null, 90, 10, 0, null);
    }

    private static void column(SmpSculpt m, int x, int z, int h, Paint p) {
        int g = Math.min(66, m.ground.applyAsInt(x, z));
        for (int y = g; y < 66 + h; y++) for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) {
            boolean cap = y < 69 && y > 64 || y > 63 + h;
            if (cap ? Math.abs(a) + Math.abs(b) > 3 : a * a + b * b > 3) continue;
            m.set(x + a, y, z + b, cap ? Blocks.PRISMARINE_BRICKS.defaultBlockState() : Blocks.QUARTZ_PILLAR.defaultBlockState());
        }
    }

    // ------------------------------------------------------------------ fogo

    static double burning(long salt, double x, double z) { return NaturalIslands.noise(salt ^ 0xF060L, x / 74, z / 74) + .25 * NaturalIslands.noise(salt ^ 0xF061L, x / 17, z / 17); }

    private static void burn(SmpRemake.Site s, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var p = new BlockPos.MutableBlockPos();
        for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++) for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
            int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            if (y < 63 || s.island().interior(x, z) < 4) continue;
            var top = chunk.getBlockState(p.set(x, y, z));
            if (!top.getFluidState().isEmpty() || top.isAir()) continue;
            double b = burning(s.salt(), x, z);
            if (b < -.12) continue;
            int q = roll(x, y, z);
            if (b > .34) {
                chunk.setBlockState(p, (q < 62 ? Blocks.NETHERRACK : q < 78 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE).defaultBlockState(), false);
                if (q < 44) chunk.setBlockState(p.set(x, y + 1, z), Blocks.FIRE.defaultBlockState(), false);
            } else chunk.setBlockState(p, SmpBlocks.BURNT_GRASS.get().defaultBlockState(), false);
        }
    }

    // ------------------------------------------------------------------ de cabeça para baixo

    static final int INVERTED_TOP = 236;

    /** Fundo da ilha invertida: onde ficariam os picos, agora apontando para o mar. */
    static double invertedBottom(SmpRemake.Site s, double x, double z) {
        double dx = x - s.x(), dz = z - s.z(), d = Math.hypot(dx, dz);
        double edge = 300 + 34 * s.n(x, z, 90, 1) + 9 * s.n(x, z, 24, 2) - d;
        if (edge < 0) return Double.NaN;
        double low = INVERTED_TOP - 8 - 14 * fade(edge / 40) - 6 * s.n(x, z, 34, 3);
        var g = new SplittableRandom(s.salt() ^ 0x1234L);
        double hang = 0;
        for (int i = 0; i < 9; i++) {
            double a = i * 2.39996, r = i == 0 ? 0 : 60 + 24 * i + g.nextDouble(20), h = i == 0 ? 138 : g.nextDouble(60, 122), w = h * g.nextDouble(.62, .86);
            double q = Math.hypot(dx - r * Math.cos(a), dz - r * Math.sin(a)) / w;
            if (q < 1) hang = Math.max(hang, h * Math.pow(1 - q, 1.25));
        }
        return low - hang * (.85 + .2 * (1 - Math.abs(s.n(x, z, 26, 4)))) * fade(edge / 50);
    }

    private static void inverted(SmpRemake.Site s, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var p = new BlockPos.MutableBlockPos();
        for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++) for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
            double b = invertedBottom(s, x, z);
            if (Double.isNaN(b)) continue;
            int low = (int) Math.round(b), top = INVERTED_TOP + (int) (5 * s.n(x, z, 40, 5) + 7 * Math.max(0, s.n(x, z, 13, 6)));
            double slope = Math.abs(invertedBottomSafe(s, x + 1, z, b) - b);
            boolean beach = low > INVERTED_TOP - 21;
            for (int y = low; y <= top; y++) {
                BlockState st;
                if (y == low) st = (beach ? Blocks.SANDSTONE : slope > 2.4 ? Blocks.STONE : Blocks.MOSS_BLOCK).defaultBlockState();
                else if (y < low + 4) st = (beach ? Blocks.SANDSTONE : slope > 2.4 ? Blocks.STONE : Blocks.ROOTED_DIRT).defaultBlockState();
                else if (y > top - 2) st = (roll(x, y, z) < 40 ? Blocks.TUFF : roll(x, y, z) < 60 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();
                else st = roll(x, y, z) < 2 ? Blocks.IRON_ORE.defaultBlockState() : roll(x, y, z) < 3 ? Blocks.GOLD_ORE.defaultBlockState() : Blocks.STONE.defaultBlockState();
                chunk.setBlockState(p.set(x, y, z), st, false);
            }
        }
    }

    private static double invertedBottomSafe(SmpRemake.Site s, double x, double z, double other) {
        double b = invertedBottom(s, x, z);
        return Double.isNaN(b) ? other : b;
    }

    private static void invertedBuild(SmpSculpt m, SmpRemake.Site s) {
        // Árvores de copa para baixo.
        m.scatter(15, 9, (t, x, z, g) -> {
            double b = invertedBottom(s, x, z);
            if (Double.isNaN(b) || b > INVERTED_TOP - 22 || Math.abs(invertedBottomSafe(s, x + 2, z, b) - b) > 4) return;
            double h = g.nextDouble(7, 13);
            t.tube(x + .5, b, z + .5, x + .5, b - h, z + .5, .8, .7, 0, solid(g.nextInt(3) == 0 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG));
            var leaf = leaf(g.nextInt(3) == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
            t.canopy(x + .5, b - h, z + .5, 4.4, 3.8, 4.4, (u, v, w, d, q) -> roll(u, v, w) < 6 ? null : leaf);
        });
        var g = new SplittableRandom(s.salt());
        int built = 0;
        for (int i = 0; i < 90 && built < 16; i++) {
            double a = i * 2.39996, d = 40 + 2.7 * i;
            int x = s.x() + (int) (d * Math.cos(a)), z = s.z() + (int) (d * Math.sin(a));
            double b = invertedBottom(s, x, z), low = b;
            if (Double.isNaN(b)) continue;
            boolean ok = true;
            for (int k = 0; k < 4 && ok; k++) { double q = invertedBottom(s, x + (k < 2 ? 5 : -5), z + (k % 2 == 0 ? 5 : -5)); ok = !Double.isNaN(q) && Math.abs(q - b) < 7; low = Math.min(low, q); }
            if (!ok) continue;
            upsideHouse(m, x, (int) low - 1, z, 4 + g.nextInt(2), 4, g);
            built++;
        }
        // Cascatas-elevador que ligam o mar ao topo e um farol em cada uma.
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2 + .6;
            int x = s.x() + (int) (150 * Math.cos(a)), z = s.z() + (int) (150 * Math.sin(a));
            for (int y = 36; y <= INVERTED_TOP + 14; y++) for (int u = -2; u <= 2; u++) for (int w = -2; w <= 2; w++) {
                boolean shell = Math.max(Math.abs(u), Math.abs(w)) == 2;
                if (!shell) m.set(x + u, y, z + w, Blocks.WATER);
                else if (y > 62 || Math.abs(u) == Math.abs(w)) m.set(x + u, y, z + w, Math.abs(u) == Math.abs(w) ? (y % 12 == 0 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE_BRICKS) : y > 62 && y < 66 || y > INVERTED_TOP + 10 ? Blocks.WATER : Blocks.LIGHT_BLUE_STAINED_GLASS);
            }
            for (int u = -1; u <= 1; u++) for (int w = -1; w <= 1; w++) m.set(x + u, 35, z + w, Blocks.SOUL_SAND);
        }
        m.loot = "minecraft:chests/end_city_treasure";
        int cy = INVERTED_TOP + 9;
        m.disc(s.x(), cy, s.z(), 0, 14, mix(Blocks.POLISHED_DEEPSLATE, 60, Blocks.DEEPSLATE_TILES, 40));
        for (int y = cy - 14; y < cy; y++) m.disc(s.x(), y, s.z(), 10, 13, solid(Blocks.DEEPSLATE_BRICKS));
        upsideHouse(m, s.x(), cy + 11, s.z(), 6, 6, g);
        m.set(s.x() + 9, cy + 1, s.z(), Blocks.CHEST);
        m.set(s.x() - 9, cy + 1, s.z(), Blocks.CHEST);
    }

    /** Casa inteira invertida: o piso encosta no "chão" (em cima) e o telhado aponta para o mar. */
    private static void upsideHouse(SmpSculpt m, int x, int y, int z, int r, int h, SplittableRandom g) {
        for (int k = 0; k < 7; k++) m.box(x - r, y + 1 + k, z - r, x + r, y + 1 + k, z + r, k < 6 ? Blocks.COBBLESTONE : Blocks.STONE);
        for (int k = 0; k <= h; k++) for (int u = -r; u <= r; u++) for (int w = -r; w <= r; w++) {
            boolean ex = Math.abs(u) == r, ez = Math.abs(w) == r;
            Block b = ex && ez ? Blocks.OAK_LOG : ex || ez ? (k == 2 && Math.abs(u) + Math.abs(w) < r * 2 - 1 && (u + w & 1) == 0 ? Blocks.GLASS : u == 0 && w == r && k < 3 ? Blocks.AIR : Blocks.WHITE_TERRACOTTA) : k == 0 ? Blocks.OAK_PLANKS : Blocks.AIR;
            m.set(x + u, y - k, z + w, b);
        }
        for (int k = 0; k <= r + 1; k++) for (int u = -r - 1 + k; u <= r + 1 - k; u++) for (int w = -r - 1; w <= r + 1; w++)
            if (Math.abs(u) == r + 1 - k || k == 0 || Math.abs(w) == r) m.set(x + u, y - h - 1 - k, z + w, Math.abs(w) == r + 1 || Math.abs(u) == r + 1 - k ? Blocks.DARK_OAK_PLANKS : Blocks.WHITE_TERRACOTTA);
        m.set(x + r - 1, y - 1, z, Blocks.CRAFTING_TABLE);
        m.set(x - r + 1, y - 1, z + 1, Blocks.BARREL);
        m.set(x, y - h, z, Blocks.OCHRE_FROGLIGHT);
    }
}
