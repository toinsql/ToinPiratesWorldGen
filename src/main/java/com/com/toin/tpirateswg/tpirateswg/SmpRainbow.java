package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Estradas de arco-íris que ligam de verdade as ilhas do céu, e a ponte inteira da Ilha Rosquinha. */
final class SmpRainbow {
    static final double HALF = 7;

    /** bumps: {ao longo, meia largura, empurrão} de cada desvio lateral em volta de uma ilha no caminho. */
    record Road(double x0, double y0, double z0, double x1, double y1, double z1, List<double[]> bumps) {
        double length() { return Math.hypot(x1 - x0, z1 - z0); }

        /** Altura do topo: sobe das duas ilhas em curva e atravessa o céu ondulando de leve. */
        double y(double t) {
            double l = length(), up = Math.min(l / 2, 300), a = t * l, b = (1 - t) * l;
            double rise = Math.min(78, l * .16);
            double in = Math.sin(Math.min(1, a / up) * Math.PI / 2), out = Math.sin(Math.min(1, b / up) * Math.PI / 2);
            return Mth.lerp(t, y0, y1) + rise * Math.min(in, out) + 5 * Math.sin(a / 170) * Math.min(1, Math.min(a, b) / 400);
        }

        double side(double t) { double l = length(); return Math.min(120, l * .06) * Math.sin(t * Math.PI * Math.max(1, Math.round(l / 1400))) + bend(t * l); }

        double bend(double along) {
            double v = 0;
            for (var b : bumps) v += b[2] * .5 * (1 + Math.cos(Math.PI * Math.min(1, Math.abs(along - b[0]) / b[1])));
            return v;
        }

        double widest() { double v = 150; for (var b : bumps) v += Math.abs(b[2]); return v; }

        double[] at(double t, double off) {
            double l = length(), ux = (x1 - x0) / l, uz = (z1 - z0) / l, s = side(t) + off;
            return new double[]{x0 + ux * t * l - uz * s, y(t), z0 + uz * t * l + ux * s};
        }
    }

    private static final Map<SmpAtlas.Chart, List<Road>> ROADS = new ConcurrentHashMap<>();

    static void clear() { ROADS.clear(); }

    static List<Road> roads(NaturalBiomeSource src) {
        return ROADS.computeIfAbsent(src.chart(), chart -> {
            var out = new ArrayList<Road>();
            var sites = chart.sites().filter(s -> chart.atlas.realm(s.island().x()) == SmpAtlas.SKY).toList();
            var start = sites.stream().filter(s -> s.definition().id().equals("inicio_do_arco_iris")).findFirst().orElse(null);
            var end = sites.stream().filter(s -> s.definition().id().equals("final_do_arco_iris")).findFirst().orElse(null);
            if (start == null || end == null) return out;
            out.add(link(src, start.island(), end.island(), sites));
            var near = sites.stream().filter(s -> s.definition().id().equals("sky_afrodite_arco_iris"))
                    .sorted(Comparator.comparingDouble(s -> Math.hypot(s.island().x() - end.island().x(), s.island().z() - end.island().z()))).map(SmpAtlas.Site::island).toList();
            var from = end.island();
            for (var i : near) { out.add(link(src, from, i, sites)); from = i; }
            com.mojang.logging.LogUtils.getLogger().warn("SMP arco-iris {}", out);
            return List.copyOf(out);
        });
    }

    private static Road link(NaturalBiomeSource src, NaturalIslands.Island a, NaturalIslands.Island b, List<SmpAtlas.Site> sites) {
        double l = Math.hypot(b.x() - a.x(), b.z() - a.z()), ux = (b.x() - a.x()) / l, uz = (b.z() - a.z()) / l;
        var road = new Road(a.x() + ux * a.radius() * .3, top(src, a, ux, uz), a.z() + uz * a.radius() * .3, b.x() - ux * b.radius() * .3, top(src, b, -ux, -uz), b.z() - uz * b.radius() * .3, List.of());
        var bumps = new ArrayList<double[]>();
        double len = road.length();
        for (var s : sites) {
            var i = s.island();
            if (i.equals(a) || i.equals(b)) continue;
            double al = (i.x() - road.x0) * ux + (i.z() - road.z0) * uz, ac = -(i.x() - road.x0) * uz + (i.z() - road.z0) * ux;
            boolean moon = s.definition().id().equals("ilha_da_lua");
            double clear = i.radius() + (moon ? 40 : 24), cur = road.side(al / len) - ac;
            if (al < 0 || al > len || Math.abs(cur) >= clear) continue;
            // Ilhas comuns ficam sob a estrada; só desvia quando o relevo alcança a pista.
            boolean hit = moon;
            for (double d = -i.radius(); d <= i.radius() && !hit; d += 8) {
                double t = (al + d) / len;
                if (t <= 0 || t >= 1) continue;
                var p = road.at(t, 0);
                hit = SmpTerrain.column(src, (int) p[0], (int) p[2]).top() > p[1] - 6;
            }
            if (hit) bumps.add(new double[]{al, clear * 4, (cur < 0 ? -1 : 1) * (clear - Math.abs(cur))});
        }
        return bumps.isEmpty() ? road : new Road(road.x0, road.y0, road.z0, road.x1, road.y1, road.z1, List.copyOf(bumps));
    }

    private static double top(NaturalBiomeSource src, NaturalIslands.Island i, double ux, double uz) {
        return SmpTerrain.column(src, (int) (i.x() + ux * i.radius() * .3), (int) (i.z() + uz * i.radius() * .3)).top() + .9;
    }

    static void draw(NaturalBiomeSource src, ChunkAccess chunk) {
        var cp = chunk.getPos();
        double mx = cp.getMiddleBlockX(), mz = cp.getMiddleBlockZ();
        var pos = new BlockPos.MutableBlockPos();
        for (var r : roads(src)) {
            double l = r.length(), ux = (r.x1 - r.x0) / l, uz = (r.z1 - r.z0) / l;
            double along = (mx - r.x0) * ux + (mz - r.z0) * uz, across = -(mx - r.x0) * uz + (mz - r.z0) * ux;
            if (along < -14 || along > l + 14 || Math.abs(across) > r.widest()) continue;
            for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++) for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
                double a = (x + .5 - r.x0) * ux + (z + .5 - r.z0) * uz, c = -(x + .5 - r.x0) * uz + (z + .5 - r.z0) * ux, t = a / l;
                if (t < 0 || t > 1 || Math.abs(c - r.side(t)) > HALF) continue;
                int eighths = (int) Math.round(r.y(t) * 8), y = Math.floorDiv(eighths - 1, 8), h = eighths - y * 8;
                if (!chunk.getBlockState(pos.set(x, y, z)).canBeReplaced()) continue;
                chunk.setBlockState(pos, SmpBlocks.RAINBOW.get().defaultBlockState().setValue(SmpBlocks.Rainbow.HEIGHT, Math.clamp(h, 1, 8)), false);
                for (int k = 1; k < 4; k++) if (chunk.getBlockState(pos.set(x, y + k, z)).is(net.minecraft.tags.BlockTags.LEAVES)) chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
            }
        }
        var island = src.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var def = src.chart().definition(island);
        if (def == null) return;
        if (def.id().equals("ilha_rosquinha") && Math.abs(mx - island.x()) < island.radius() && Math.abs(mz - island.z()) < island.radius())
            BRIDGES.computeIfAbsent(island, i -> bridge(src, i)).draw(chunk);
        else if (def.id().endsWith("_do_arco_iris") && Math.abs(mx - island.x()) < 60 && Math.abs(mz - island.z()) < 60)
            BRIDGES.computeIfAbsent(island, i -> pot(src, i)).draw(chunk);
    }

    private static final Map<NaturalIslands.Island, SmpSculpt> BRIDGES = new ConcurrentHashMap<>();

    /** Pote de ouro no pé do arco-íris. */
    private static SmpSculpt pot(NaturalBiomeSource src, NaturalIslands.Island i) {
        var m = new SmpSculpt(i.salt(), (x, z) -> SmpTerrain.column(src, x, z).top());
        int x = i.x() - 14, z = i.z() + 16, y = m.ground.applyAsInt(x, z);
        for (int v = 0; v < 11; v++) { double r = 6 + 3 * Math.sin(Math.PI * v / 11); m.disc(x, y + v, z, v == 0 ? 0 : r - 1.6, r, SmpSculpt.mix(Blocks.POLISHED_BLACKSTONE, 70, Blocks.WAXED_CUT_COPPER, v > 8 || v == 1 ? 200 : 10)); }
        m.disc(x, y + 9, z, 0, 5.4, SmpSculpt.mix(Blocks.GOLD_BLOCK, 60, Blocks.RAW_GOLD_BLOCK, 25, Blocks.OCHRE_FROGLIGHT, 15));
        m.disc(x, y + 10, z, 0, 3, SmpSculpt.mix(Blocks.GOLD_BLOCK, 70, Blocks.RAW_GOLD_BLOCK, 30));
        m.set(x, y + 11, z, Blocks.CHEST);
        return m;
    }

    /** Ponte suspensa contínua: duas travessias que se encontram num mirante no centro do buraco. */
    private static SmpSculpt bridge(NaturalBiomeSource src, NaturalIslands.Island i) {
        var m = new SmpSculpt(i.salt(), (x, z) -> SmpTerrain.column(src, x, z).top());
        for (int axis = 0; axis < 2; axis++) {
            int[] end = new int[2], top = new int[2];
            for (int s = 0; s < 2; s++) {
                int d = 30;
                while (d < i.radius() && m.ground.applyAsInt(i.x() + (axis == 0 ? (s == 0 ? -d : d) : 0), i.z() + (axis == 1 ? (s == 0 ? -d : d) : 0)) < 120) d++;
                d += 7;
                end[s] = d;
                top[s] = m.ground.applyAsInt(i.x() + (axis == 0 ? (s == 0 ? -d : d) : 0), i.z() + (axis == 1 ? (s == 0 ? -d : d) : 0));
            }
            int mid = Math.min(top[0], top[1]) - 7;
            for (int d = -end[0]; d <= end[1]; d++) {
                int s = d < 0 ? 0 : 1, y = mid + (int) Math.round((top[s] - mid) * Mth.square(d / (double) end[s]));
                double cable = 3 + 15 * Mth.square(Math.abs(d) / (double) end[s]);
                for (int e = -3; e <= 3; e++) {
                    int x = i.x() + (axis == 0 ? d : e), z = i.z() + (axis == 0 ? e : d);
                    m.set(x, y, z, Math.abs(e) == 3 ? Blocks.STRIPPED_DARK_OAK_LOG : Math.floorMod(d, 6) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
                    for (int v = 1; v < 5; v++) if (Math.abs(e) < 3) m.set(x, y + v, z, Blocks.AIR);
                    if (Math.abs(e) != 3 || Math.abs(d) < 10) continue;
                    m.set(x, y + 1, z, Blocks.DARK_OAK_FENCE);
                    for (int v = 2; v <= cable; v++) if (Math.floorMod(d, 4) == 0 || v >= (int) cable) m.set(x, y + v, z, v >= (int) cable ? Blocks.DARK_OAK_LOG : Blocks.CHAIN);
                    if (Math.floorMod(d, 12) == 0) m.set(x, y + 2, z, Blocks.LANTERN);
                }
            }
            for (int s = 0; s < 2; s++) for (int e = -4; e <= 4; e += 8) for (int v = -4; v < 23; v++) for (int a = 0; a < 2; a++) {
                int d = (s == 0 ? -1 : 1) * (end[s] - a);
                m.set(i.x() + (axis == 0 ? d : e), top[s] + v, i.z() + (axis == 0 ? e : d), v == 22 ? Blocks.OCHRE_FROGLIGHT : Blocks.DARK_OAK_LOG);
            }
            if (axis == 1) {
                int y = mid;
                m.disc(i.x(), y, i.z(), 0, 10.5, SmpSculpt.mix(Blocks.SPRUCE_PLANKS, 70, Blocks.DARK_OAK_PLANKS, 30));
                m.disc(i.x(), y - 1, i.z(), 0, 8, SmpSculpt.solid(Blocks.DARK_OAK_LOG));
                m.disc(i.x(), y + 1, i.z(), 9.6, 10.5, (x, yy, z, d, t) -> Math.min(Math.abs(x - i.x()), Math.abs(z - i.z())) < 3 ? null : Blocks.DARK_OAK_FENCE.defaultBlockState());
                for (int v = 1; v < 6; v++) m.set(i.x(), y + v, i.z(), v == 5 ? Blocks.OCHRE_FROGLIGHT : Blocks.STRIPPED_DARK_OAK_LOG);
            }
        }
        return m;
    }
}
