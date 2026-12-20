package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

final class SmpCircusPavilion {
    static final String NAME = "ilha_do_circo_pavilhao";

    private SmpCircusPavilion() {}

    static final int MAX_SUPPORT = 5;
    private static final int[][] SIDES = {{-1,0},{1,0},{0,-1},{0,1}};
    private record Entry(Point outside, List<Point> inside) {}
    private record Layout(Map<Point,Integer> bottom, List<Entry> entries, List<Point> stageWalk) {}
    private static final Map<SmpModels.Model,Layout> LAYOUTS = new ConcurrentHashMap<>();

    private static Layout layout(SmpModels.Model model) {
        return LAYOUTS.computeIfAbsent(model, key -> {
            var bottom = new HashMap<Point,Integer>();
            var obstacles = new java.util.HashSet<Point>();
            int w = key.width(), l = key.length();
            for (var cell : key.cells()) {
                if (cell.state().isAir()) continue;
                var point = new Point(cell.x()-w/2,cell.z()-l/2);
                bottom.merge(point,cell.y(),Math::min);
                if (cell.y() <= 2) obstacles.add(point);
            }
            var center = new Point(0,0);
            var known = new HashMap<Point,Point>();
            var queue = new ArrayDeque<Point>();
            queue.add(center);
            known.put(center,center);
            while (!queue.isEmpty()) {
                var point = queue.remove();
                for (var dir : SIDES) {
                    var next = point.move(dir[0],dir[1]);
                    if (Math.abs(next.x()) > w/2 || Math.abs(next.z()) > l/2
                            || obstacles.contains(next) || known.containsKey(next)) continue;
                    known.put(next,point);
                    queue.add(next);
                }
            }
            var entries = new ArrayList<Entry>();
            for (var dir : SIDES) {
                var edge = known.keySet().stream().filter(point -> dir[0] == 0
                        ? point.z() == dir[1]*l/2 : point.x() == dir[0]*w/2)
                        .min(Comparator.comparingInt((Point point) -> point.distance(center))
                                .thenComparingInt(Point::x).thenComparingInt(Point::z)).orElse(null);
                if (edge == null) continue;
                var lane = new ArrayList<Point>();
                for (var point = edge; !point.equals(center); point = known.get(point)) lane.add(point);
                lane.add(center);
                entries.add(new Entry(edge.move(dir[0],dir[1]),List.copyOf(lane)));
            }
            var stage = new ArrayList<Point>();
            var firstGate = new Point(6,0);
            if (known.containsKey(firstGate)) {
                for (var point = firstGate; !point.equals(center); point=known.get(point)) stage.add(point);
                stage.add(center);
            }
            return new Layout(Map.copyOf(bottom),List.copyOf(entries),List.copyOf(stage));
        });
    }

    static int floor(SmpModels.Model model, int x, int initial, int z, SmpRouteHeights heights) {
        var geometry = layout(model);
        int floor = initial;
        int supportLimit = Integer.MAX_VALUE;
        for (var column : geometry.bottom().entrySet()) {
            var point = column.getKey();
            int ground = heights.at(x+point.x(),z+point.z());
            if (ground < 64) return Integer.MIN_VALUE;
            int first = column.getValue();
            floor = Math.max(floor,ground-first+1);
            if (first == 1) supportLimit = Math.min(supportLimit,ground+MAX_SUPPORT);
        }
        if (floor > supportLimit || geometry.stageWalk().isEmpty()) return Integer.MIN_VALUE;
        for (var point : geometry.stageWalk()) {
            int ground = heights.at(x+point.x(),z+point.z());
            if (ground < floor-MAX_SUPPORT || ground > floor) return Integer.MIN_VALUE;
        }
        var site = new SmpRoutes.Site(NAME,x,floor,z,0,model);
        if (entries(site,heights,Set.of()).size() < 2) return Integer.MIN_VALUE;
        for (var gate : SmpTrials.course("circus").gates()) {
            int ground = heights.at(x+gate.x(),z+gate.z());
            if (ground < floor-MAX_SUPPORT || ground >= floor+gate.h()) return Integer.MIN_VALUE;
        }
        return floor;
    }

    static Point frontage(Point entrance,SmpRoutes.Site pavilion,int index) {
        int side=entrance.z()>=pavilion.z()?1:-1;
        int flank=index==1?-20:index==2?20:0;
        return entrance.move(flank,side*(index==3?22:12));
    }

    static Point seaView(SmpRoutes.Site site,NaturalIslands.Island island,
                         SmpRouteHeights heights,ToIntFunction<Point> seabed) {
        double best=Double.POSITIVE_INFINITY;
        Point result=null;
        for (int offset : new int[]{0,-30,30,-60,60}) {
            int x=site.x()+offset, z=SmpGrainIsland.coastalTarget(island,x)+84+35;
            int run=z-site.z();
            if (run<55 || run>225) continue;
            double clearance=Double.POSITIVE_INFINITY;
            for (int step=site.model().length()/2+3;step<run;step+=4) {
                double t=(double)step/run;
                double ray=(site.y()+20)*(1-t)+66*t;
                int ridge=heights.at(site.x()+(int)Math.round(offset*t),site.z()+step);
                clearance=Math.min(clearance,ray-ridge);
            }
            if (clearance<2.5 || seabed.applyAsInt(new Point(x,z))>61) continue;
            double cost=Math.abs(offset)*.35+run*.12-clearance;
            if (cost<best) {
                result=new Point(x,z);
                best=cost;
            }
        }
        return result;
    }

    static List<Point> landing(Point entrance,Point sea,ToIntFunction<Point> surface,
                               ToIntFunction<Point> seabed) {
        for (int dx : new int[]{0,-12,12,-24,24,-36,36}) {
            int x=sea.x()+dx;
            for (int z=sea.z()-16;z>entrance.z()+8 && z>=sea.z()-112;z--) {
                var point=new Point(x,z);
                int y=surface.applyAsInt(point);
                if (y<64 || y>65 || seabed.applyAsInt(point.move(0,3))>61) continue;
                var route=SmpPathfinder.link(point,Set.of(entrance),surface,5200);
                if (!route.isEmpty()) return route;
                break;
            }
        }
        return List.of();
    }

    static void lightEntry(Point entry,ChunkAccess chunk) {
        if (entry==null) return;
        for (int dx : new int[]{-2,2}) {
            var point=entry.move(dx,0);
            if (point.chunk()!=chunk.getPos().toLong()) continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,
                    point.x()&15,point.z()&15);
            var pos=new BlockPos(point.x(),y+1,point.z());
            if (!chunk.getBlockState(pos.below()).isSolid() || !open(chunk,pos) || !open(chunk,pos.above())) continue;
            chunk.setBlockState(pos,Blocks.DARK_OAK_FENCE.defaultBlockState(),false);
            chunk.setBlockState(pos.above(),Blocks.LANTERN.defaultBlockState(),false);
        }
    }

    static List<Point> entries(SmpRoutes.Site site, SmpRouteHeights heights, Set<Point> network) {
        return layout(site.model()).entries().stream().filter(entry -> compatible(site,entry,heights))
                .map(entry -> entry.outside().move(site.x(),site.z()))
                .sorted(Comparator.comparingInt(point -> SmpPathfinder.distance(point,network))).toList();
    }

    private static boolean compatible(SmpRoutes.Site site, Entry entry, SmpRouteHeights heights) {
        var edge = entry.outside();
        int y = heights.at(site.x()+edge.x(),site.z()+edge.z());
        if (y < 64 || Math.abs(y-site.y()) > 1) return false;
        for (var point : entry.inside()) {
            int ground = heights.at(site.x()+point.x(),site.z()+point.z());
            if (ground < site.y()-MAX_SUPPORT || ground > site.y()) return false;
        }
        return true;
    }

    static List<List<Point>> paths(SmpRoutes.Site site, SmpRouteHeights heights) {
        var geometry = layout(site.model());
        var walks = new ArrayList<List<Point>>();
        walks.add(geometry.stageWalk());
        for (var entry : geometry.entries()) if (compatible(site,entry,heights)) walks.add(entry.inside());
        return List.copyOf(walks);
    }

    static void access(SmpRoutes.Site site, ChunkAccess chunk, List<List<Point>> walks) {
        var cp = chunk.getPos();
        if (!near(site,cp)) return;
        for (var walk : walks) {
            for (var point : walk) {
                var floor = new BlockPos(site.x()+point.x(),site.y(),site.z()+point.z());
                if (cp.equals(new ChunkPos(floor)) && open(chunk,floor.above()) && open(chunk,floor.above(2)))
                    support(chunk,floor,Blocks.SPRUCE_PLANKS);
            }
        }
    }

    static SmpRoutes.Site site(NaturalChunkGenerator generator, NaturalIslands.Island island,
                              net.minecraft.server.level.ServerLevel level) {
        for (var lot : generator.routes.plan(generator, island, level, level.getChunkSource().randomState()))
            if (lot.name().equals(NAME)) return lot;
        return null;
    }

    static void protectRoutes(SmpRoutes.Site site,ChunkAccess chunk,List<List<Point>> walks) {
        if (!near(site,chunk.getPos())) return;
        var cells=new HashMap<Long,net.minecraft.world.level.block.state.BlockState>();
        for (var walk:walks) for (var point:walk) {
            var floor=new BlockPos(site.x()+point.x(),site.y(),site.z()+point.z());
            if (!chunk.getPos().equals(new ChunkPos(floor))) continue;
            var state=chunk.getBlockState(floor);
            if (state.is(Blocks.SPRUCE_PLANKS)) cells.put(floor.asLong(),state);
            SmpFlashDiscoveries.reserveAir(chunk,cells,floor.above());
            SmpFlashDiscoveries.reserveAir(chunk,cells,floor.above(2));
        }
        var gates=SmpTrials.course("circus").gates();
        for (int n=0;n<gates.size();n++) {
            var gate=gates.get(n);
            var pos=new BlockPos(site.x()+gate.x(),site.y()+gate.h(),site.z()+gate.z());
            if (!chunk.getPos().equals(new ChunkPos(pos)) || !chunk.getBlockState(pos).is(SmpTrials.marker(n))) continue;
            for (var step=pos;step.getY()>=site.y();step=step.below()) {
                var state=chunk.getBlockState(step);
                if (state.is(Blocks.SPRUCE_PLANKS) || state.is(SmpTrials.marker(n))) cells.put(step.asLong(),state);
            }
            SmpFlashDiscoveries.reserveAir(chunk,cells,pos.above());
            SmpFlashDiscoveries.reserveAir(chunk,cells,pos.above(2));
        }
        SmpFlashDiscoveries.protect(chunk,cells);
    }

    static void stage(SmpRoutes.Site pavilion, ChunkAccess chunk) {
        var course = SmpTrials.course("circus");
        for (int i = 0; i < course.gates().size(); i++) {
            var gate = course.gates().get(i);
            var at = new BlockPos(pavilion.x() + gate.x(), pavilion.y() + gate.h(), pavilion.z() + gate.z());
            if (!chunk.getPos().equals(new ChunkPos(at))) continue;
            if (!open(chunk, at) || !open(chunk, at.above()) || !open(chunk, at.above(2))) continue;
            if (!support(chunk,at.atY(pavilion.y()),Blocks.SPRUCE_PLANKS)) continue;
            for (int y = at.getY() - 1; y >= pavilion.y() && open(chunk, at.atY(y)); y--)
                chunk.setBlockState(at.atY(y), Blocks.SPRUCE_PLANKS.defaultBlockState(), false);
            chunk.setBlockState(at, SmpTrials.marker(i).defaultBlockState(), false);
        }
    }

    static void footings(SmpRoutes.Site pavilion, ChunkAccess chunk) {
        var cp = chunk.getPos();
        if (!near(pavilion,cp)) return;
        for (var cell : pavilion.model().cells()) {
            if (cell.y() != 1) continue;
            var foot = pavilion.at(cell).below();
            if (cp.equals(new ChunkPos(foot))) support(chunk,foot,Blocks.PACKED_MUD);
        }
    }

    private static boolean near(SmpRoutes.Site site, ChunkPos cp) {
        return Math.abs(cp.getMiddleBlockX() - site.x()) <= site.model().width()/2 + 8
                && Math.abs(cp.getMiddleBlockZ() - site.z()) <= site.model().length()/2 + 8;
    }

    private static boolean support(ChunkAccess chunk, BlockPos top, net.minecraft.world.level.block.Block block) {
        var ground = top;
        while (top.getY()-ground.getY() < MAX_SUPPORT && open(chunk,ground)) ground=ground.below();
        if (!chunk.getBlockState(ground).isSolid()) return false;
        for (var at=ground.above(); at.getY()<=top.getY(); at=at.above())
            chunk.setBlockState(at,block.defaultBlockState(),false);
        return true;
    }

    private static boolean open(ChunkAccess chunk, BlockPos point) {
        var state = chunk.getBlockState(point);
        return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced());
    }

}
