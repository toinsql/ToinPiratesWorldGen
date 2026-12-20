package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;

/** Terrain probes only. No chunk reads or changes to the island's contour. */
final class SmpMailCoast {
    private SmpMailCoast() {}

    // The pathfinder stops at the bounding box. Trace the remaining run to the real threshold.
    static List<Point> threshold(SmpRoutes.Site site, Point edge) {
        var path=new java.util.ArrayList<Point>();
        int closest=Integer.MAX_VALUE;
        for(var c:site.model().cells()) {
            if(c.y()>2 || !(c.state().getBlock() instanceof net.minecraft.world.level.block.DoorBlock)
                    || c.state().getValue(net.minecraft.world.level.block.DoorBlock.HALF)
                        !=net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)continue;
            var at=site.at(c);
            int dx=at.getX()-edge.x(),dz=at.getZ()-edge.z();
            int steps=Math.abs(dx)+Math.abs(dz);
            if(dx!=0 && dz!=0 || steps>=closest)continue;
            var axis=c.state().getValue(net.minecraft.world.level.block.DoorBlock.FACING);
            if(dx!=0 && axis.getStepX()==0 || dz!=0 && axis.getStepZ()==0)continue;
            closest=steps;
            path.clear();
            for(int k=1;k<steps;k++)path.add(edge.move(k*Integer.signum(dx),k*Integer.signum(dz)));
        }
        return path;
    }

    private static boolean walkable(SmpRoutes.Site site,Point access,SmpRouteHeights heights) {
        int last=heights.at(access.x(),access.z());
        for(var p:threshold(site,access)) {
            int y=heights.at(p.x(),p.z());
            if(y<64 || Math.abs(y-last)>1)return false;
            last=y;
        }
        return Math.abs(last-site.y())<=1;
    }

    static double penalty(SmpRoutes.Site site, Point access, SmpRouteHeights heights,
                          SmpRoutes.Site tower, int coastZ) {
        if(!walkable(site,access,heights))return Double.POSITIVE_INFINITY;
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
        double setback=Math.max(0,tower.z()-site.z()-6)*.8;
        double frontage=Math.max(0,Math.abs(site.x()-tower.x())-30)*1.4;
        return setback+frontage+(site.z() > tower.z() && clearance < 6 && !site.name().equals("mail_cart")
                ? (6 - clearance) * 4 : 0);
    }

    static Point frontage(List<Point> landing, SmpRoutes.Site tower, String name, int index) {
        // The uphill end of the landing is at the tower. Put the parcel
        // functions along successive sections of the slope towards the quay.
        int span=landing.size()-1;
        int distance=switch(name) {
            case "mail_sorters","mail_cart" -> Math.max(22,span*3/5);
            case "mail_rider","mail_stable" -> Math.max(17,span*2/5);
            case "mail_archive","mail_quills" -> Math.max(11,span/4);
            default -> Math.max(8,span/6);
        };
        int n=Math.max(0,landing.size()-1-distance);
        var point=landing.get(n);
        var higher=landing.get(Math.min(landing.size()-1,n+4));
        int dx=Integer.signum(higher.x()-point.x());
        int dz=Integer.signum(higher.z()-point.z());
        if(dx==0 && dz==0)dz=-1;
        int side=index%2==0?1:-1;
        int offset=(Math.abs(point.z()-tower.z())<9?18:13)*side;
        return point.move(-dz*offset,dx*offset);
    }

    private static final int[] COAST = {16,-16,8,-8,24,-24,0,32,-32,12,-12,20,-20,28,-28,36,-36,48,-48,56,-56,64,-64,80,-80};

    static List<Point> landing(SmpRoutes.Site tower, int coastZ, Set<Point> street,
                               ToIntFunction<Point> surface, SmpRouteHeights heights,
                               java.util.function.Predicate<Point> acceptsPier) {
        return landing(tower,coastZ,street,surface,heights,acceptsPier,COAST,4000);
    }

    static List<Point> landing(SmpRoutes.Site tower,int coastZ,Set<Point> street,
                               ToIntFunction<Point> surface,SmpRouteHeights heights,
                               java.util.function.Predicate<Point> acceptsPier,int[] offsets,int limit) {
        // The route solver requires dry ground. Start at the last walkable bank,
        // never extend paving across water or force a slope with a retaining wall.
        List<Point> fallback=List.of();
        for (int offset : offsets) {
            int x = tower.x() + offset;
            for (int z = coastZ + 72; z > tower.z() + 12; z--) {
                var start = new Point(x, z);
                int bank=surface.applyAsInt(start);
                if(bank<63 || bank>65 || heights.at(x,z+1)>65)continue;
                var path = SmpPathfinder.link(start, street, surface, limit);
                if (!path.isEmpty()) {
                    if(acceptsPier.test(start))return path;
                    if(fallback.isEmpty())fallback=path;
                }
            }
        }
        return fallback;
    }
}
