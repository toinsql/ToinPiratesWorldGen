package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

import java.util.Random;

import static net.minecraft.world.level.block.Blocks.*;

/**
 * Ilha da Lua (autor 21/12): esfera lunar desenhada bloco a bloco em 3D, com crateras em toda a
 * superficie (nao so no topo), mares escuros, borda clara nas crateras e uma boca limpa ao sul
 * que revela o piso iluminado do laboratorio. Substitui a coluna de terreno, que gerava listras.
 */
final class SmpMoon {
    static final int CENTER_Y = 160;
    static final int FLOOR_Y = 150;
    private static final int SHELL = 5;

    private SmpMoon() {}

    record Crater(double ux, double uy, double uz, double width, double depth) {}

    static double radius(NaturalIslands.Island island) {
        return Math.min(island.radius() * 0.62, 72.0);
    }

    static boolean isMoon(NaturalBiomeSource src, NaturalIslands.Island island) {
        if (src.chart() == null || !island.occupied()) return false;
        var def = src.chart().definition(island);
        return def != null && "lua".equals(def.shape()) && src.chart().atlas.version() == 2;
    }

    private static Crater[] craters(NaturalIslands.Island island) {
        Random r = new Random(island.salt() ^ 0x4C554E4152L);
        Crater[] out = new Crater[46];
        for (int i = 0; i < out.length; i++) {
            double y = r.nextDouble() * 2 - 1, a = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - y * y);
            double w = i < 6 ? 0.22 + r.nextDouble() * 0.12 : 0.06 + r.nextDouble() * 0.11;
            out[i] = new Crater(s * Math.cos(a), y, s * Math.sin(a), w, 0.0);
        }
        return out;
    }

    static void draw(NaturalBiomeSource src, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var island = src.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        if (!isMoon(src, island)) return;
        double R = radius(island);
        double cx = island.x() + 0.5, cz = island.z() + 0.5, cy = CENTER_Y + 0.5;
        if (Math.abs(cp.getMiddleBlockX() - cx) > R + 14 || Math.abs(cp.getMiddleBlockZ() - cz) > R + 14) return;
        Crater[] cr = craters(island);
        var pos = new BlockPos.MutableBlockPos();
        int y0 = (int) (cy - R - 8), y1 = (int) (cy + R + 8);
        for (int bx = cp.getMinBlockX(); bx <= cp.getMaxBlockX(); bx++) {
            for (int bz = cp.getMinBlockZ(); bz <= cp.getMaxBlockZ(); bz++) {
                double dx = bx + 0.5 - cx, dz = bz + 0.5 - cz;
                if (dx * dx + dz * dz > (R + 8) * (R + 8)) continue;
                for (int by = y0; by <= y1; by++) {
                    double dy = by + 0.5 - cy;
                    double r = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (r > R + 8 || r < 1) continue;
                    double ux = dx / r, uy = dy / r, uz = dz / r;
                    // Relevo da superficie: crateras (fundo rebaixado) e bordas elevadas.
                    double surface = R, inCrater = 0, rim = 0;
                    for (Crater c : cr) {
                        double dot = ux * c.ux() + uy * c.uy() + uz * c.uz();
                        if (dot < 0.80) continue;
                        double f = Math.acos(Math.min(1, dot)) / c.width();
                        if (f < 1) { surface -= R * c.width() * 0.32 * (1 - f * f); inCrater = Math.max(inCrater, 1 - f); }
                        double lip = Math.max(0, 1 - Math.abs(f - 1.0) / 0.22);
                        if (lip > 0) { surface += R * c.width() * 0.09 * lip; rim = Math.max(rim, lip); }
                    }
                    double lon = Math.atan2(uz, ux), lat = Math.asin(uy);
                    double maria = NaturalIslands.noise(island.salt() ^ 0x4D415245L, lon * 2.2, lat * 2.6);
                    surface += 0.9 * NaturalIslands.noise(island.salt() ^ 0x5355524CL, lon * 9, lat * 9);
                    double inner = surface - SHELL;
                    pos.set(bx, by, bz);
                    // Boca ao sul (+Z): elipse limpa acima do piso, mostra o laboratorio.
                    double mouthAngle = Math.acos(Math.max(-1, Math.min(1, uz)));
                    double mouthEdge = 0.62 + 0.04 * NaturalIslands.noise(island.salt() ^ 0x424F43L, lon * 6, lat * 6);
                    boolean mouth = uz > 0 && by >= FLOOR_Y && Math.hypot(ux / 1.15, (uy - 0.12) / 0.62) < Math.sin(mouthEdge);
                    if (r <= surface && r >= inner) {
                        if (mouth) continue;
                        chunk.setBlockState(pos, shellBlock(r, surface, inCrater, rim, maria, mouthAngle), false);
                    } else if (r < inner) {
                        if (by < FLOOR_Y) {
                            chunk.setBlockState(pos, by < FLOOR_Y - 6 ? DIORITE.defaultBlockState() : CALCITE.defaultBlockState(), false);
                        } else if (by == FLOOR_Y) {
                            boolean lamp = Math.floorMod(bx, 7) == 0 && Math.floorMod(bz, 7) == 0;
                            chunk.setBlockState(pos, (lamp ? SEA_LANTERN : SMOOTH_QUARTZ).defaultBlockState(), false);
                        } else if (r > inner - 1.2 && Math.floorMod(bx * 3 + by * 5 + bz * 7, 23) == 0) {
                            // Luz ciano no forro interno, como no conceito.
                            chunk.setBlockState(pos, SEA_LANTERN.defaultBlockState(), false);
                        }
                    }
                }
            }
        }
    }

    private static BlockState shellBlock(double r, double surface, double crater, double rim, double maria, double mouthAngle) {
        boolean outer = r > surface - 1.5;
        Block b;
        if (!outer) b = maria > 0.35 ? ANDESITE : DIORITE;
        else if (crater > 0.55) b = maria > 0.2 ? TUFF : ANDESITE;
        else if (crater > 0.15) b = LIGHT_GRAY_CONCRETE;
        else if (rim > 0.45) b = CALCITE;
        else if (maria > 0.42) b = ANDESITE;
        else if (maria > 0.18) b = LIGHT_GRAY_CONCRETE;
        else b = maria < -0.35 ? CALCITE : DIORITE;
        return b.defaultBlockState();
    }
}
