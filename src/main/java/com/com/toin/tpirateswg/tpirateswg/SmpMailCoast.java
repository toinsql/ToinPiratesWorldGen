package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;

/** Terrain probes only. No chunk reads or changes to the island's contour. */
final class SmpMailCoast {
    private SmpMailCoast() {}

    static double penalty(SmpRoutes.Site site, Point access, SmpRouteHeights heights,
                          SmpRoutes.Site tower, int coastZ) {
        if (tower == null) {
            // Prefer the public door on the seaward side and a clear view of the globe.
            int run = Math.max(1, coastZ + 24 - site.z());
            double cost = access.z() > site.z() ? 0 : 28;
            double obstruction = 0;
            for (int d = 12; d < run; d += 5) {
                double sight = 65 + (site.y() + 44 - 65) * (1.0 - (double)d / run);
                obstruction = Math.max(obstruction, heights.at(site.x(), site.z() + d) - sight);
            }
            return cost + 4 * obstruction + 1.5 * Math.abs(coastZ - site.z() - 56);
        }
        // Keep tall roofs to the sides of the approach. The open cart can face the landing.
        int clearance = Math.abs(site.x() - tower.x()) - site.model().width() / 2;
        return site.z() > tower.z() && clearance < 6 && !site.name().equals("mail_cart")
                ? (6 - clearance) * 4 : 0;
    }

    static List<Point> landing(SmpRoutes.Site tower, int coastZ, Set<Point> street,
                               ToIntFunction<Point> surface, SmpRouteHeights heights,
                               java.util.function.Predicate<Point> acceptsPier) {
        // The route solver requires dry ground. Start at the last walkable bank,
        // never extend paving across water or force a slope with a retaining wall.
        List<Point> fallback=List.of();
        for (int offset : new int[]{16, -16, 8, -8, 24, -24, 0, 32, -32}) {
            int x = tower.x() + offset;
            for (int z = coastZ + 12; z > tower.z() + 12; z--) {
                var start = new Point(x, z);
                if (surface.applyAsInt(start) != 64 || heights.at(x, z + 1) > 63) continue;
                var path = SmpPathfinder.link(start, street, surface, 4000);
                if (!path.isEmpty()) {
                    if(acceptsPier.test(start))return path;
                    if(fallback.isEmpty())fallback=path;
                }
                break;
            }
        }
        return fallback;
    }
}
