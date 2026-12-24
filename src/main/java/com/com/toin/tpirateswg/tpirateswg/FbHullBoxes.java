package com.com.toin.tpirateswg.tpirateswg;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.List;

/**
 * As caixas do casco que o Sable Seas desconta da malha do mar, separadas por quadrados de dois blocos. Cada pedaco de agua olha so as
 * que podem tocar nele, na mesma ordem da lista inteira: o recorte sai igual.
 */
public final class FbHullBoxes {
    private static final double CELL = 2, REACH = 2;
    private static final Index[] KEPT = new Index[16];
    private static int next;
    private static MethodHandle[] read;

    private record Index(List<?> all, double x, double z, int wide, int deep, List<?>[] cells) {}

    private FbHullBoxes() {}

    /** So a linha de desenho chama. */
    public static List<?> near(List<?> all, double x0, double z0, double x1, double z1) {
        if (all.size() < 8 || !(x1 - x0 <= REACH) || !(z1 - z0 <= REACH)) return all;
        var index = index(all);
        if (index == null) return all;
        double cx = Math.floor((x0 - index.x) / CELL), cz = Math.floor((z0 - index.z) / CELL);
        if (cx < 0 || cz < 0 || cx >= index.wide || cz >= index.deep) return List.of();
        return index.cells[(int) cx * index.deep + (int) cz];
    }

    private static Index index(List<?> all) {
        for (var k : KEPT) if (k != null && k.all == all) return k;
        var made = build(all);
        if (made != null) { KEPT[next] = made; next = (next + 1) % KEPT.length; }
        return made;
    }

    private static Index build(List<?> all) {
        try {
            if (read == null) {
                var type = all.getFirst().getClass(); var names = new String[]{"minX", "minZ", "maxX", "maxZ"}; var found = new MethodHandle[4];
                for (int i = 0; i < 4; i++) found[i] = MethodHandles.publicLookup().findVirtual(type, names[i], MethodType.methodType(double.class)).asType(MethodType.methodType(double.class, Object.class));
                read = found;
            }
            int n = all.size();
            var edge = new double[n][4];
            double x0 = Double.POSITIVE_INFINITY, z0 = x0, x1 = Double.NEGATIVE_INFINITY, z1 = x1;
            for (int i = 0; i < n; i++) {
                Object box = all.get(i);
                for (int k = 0; k < 4; k++) edge[i][k] = (double) read[k].invokeExact(box);
                x0 = Math.min(x0, edge[i][0]); z0 = Math.min(z0, edge[i][1]); x1 = Math.max(x1, edge[i][2]); z1 = Math.max(z1, edge[i][3]);
            }
            x0 -= REACH; z0 -= REACH;
            int wide = (int) Math.ceil((x1 - x0) / CELL) + 1, deep = (int) Math.ceil((z1 - z0) / CELL) + 1;
            if ((long) wide * deep > 1 << 16) return null;
            var cells = new List<?>[wide * deep];
            for (int x = 0; x < wide; x++) for (int z = 0; z < deep; z++) {
                double ax = x0 + x * CELL - 1e-6, az = z0 + z * CELL - 1e-6, bx = ax + CELL + REACH + 2e-6, bz = az + CELL + REACH + 2e-6;
                var in = new ArrayList<Object>();
                for (int i = 0; i < n; i++) if (edge[i][0] <= bx && edge[i][2] >= ax && edge[i][1] <= bz && edge[i][3] >= az) in.add(all.get(i));
                in.trimToSize();
                cells[x * deep + z] = in;
            }
            return new Index(all, x0, z0, wide, deep, cells);
        } catch (Throwable t) { return null; }
    }
}
