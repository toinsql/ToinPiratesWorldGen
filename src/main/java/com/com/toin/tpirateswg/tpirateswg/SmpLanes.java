package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** Route the imported paving around the occupied plots. Only the active chunk supplies ground. */
final class SmpLanes {
    private final Set<Point> plots;
    private final List<List<Point>> paths;
    private final BlockState center;
    private final boolean resort;
    private final Map<Long,Map<Point,BlockState>> paving=new HashMap<>();
    private final Map<Long,List<SmpRoutes.Site>> lamps=new HashMap<>();
    private Point streetView;
    private static final int[][] DIR={{1,0},{0,1},{-1,0},{0,-1}};

    boolean paved(Point point) {
        var tiles=paving.get(point.chunk());
        return tiles!=null && tiles.containsKey(point);
    }

    static boolean inside(SmpRoutes.Site lot,Point p) {
        int x=p.x()-lot.x()+lot.model().width()/2, z=p.z()-lot.z()+lot.model().length()/2;
        return x>=0 && z>=0 && x<lot.model().width() && z<lot.model().length();
    }

    static void reserve(SmpRoutes.Site lot,Set<Point> plots) {
        var m=lot.model();
        for(int i=0;i<m.width();i++)for(int k=0;k<m.length();k++)
            plots.add(new Point(lot.x()-m.width()/2+i,lot.z()-m.length()/2+k));
    }

    static List<Point> entrances(SmpRoutes.Site lot,Set<Point> network) {
        if(SmpLavenderDuet.STAGE.equals(lot.name()))return List.of(switch(lot.turn()) {
            case 1 -> new Point(lot.x()-9,lot.z());
            case 2 -> new Point(lot.x(),lot.z()-9);
            case 3 -> new Point(lot.x()+9,lot.z());
            default -> new Point(lot.x(),lot.z()+9);
        });
        var m=lot.model();
        if(SmpGreekExchange.NAME.equals(lot.name())) {
            var stairs=new ArrayList<Point>();
            for(int side:new int[]{0,-2,2,-4,4})stairs.add(new Point(lot.x()+side,lot.z()+18));
            return stairs;
        }
        int x=m.width()/2,z=m.length()/2;
        int dx=0,dz=1,best=Integer.MAX_VALUE;
        // A template may face inward. Follow the door axis towards the nearer exterior.
        for(var c:m.cells())if(c.state().getBlock() instanceof DoorBlock && c.y()<=2) {
            var dir=c.state().getValue(DoorBlock.FACING);
            int u=dir.getStepX(),v=dir.getStepZ();
            int edge=u!=0?Math.min(c.x(),m.width()-1-c.x()):Math.min(c.z(),m.length()-1-c.z());
            int rank=100*c.y()+edge;
            if(rank>=best)continue;
            best=rank;
            x=c.x();z=c.z();
            dx=u==0?0:x<m.width()/2?-1:1;
            dz=v==0?0:z<m.length()/2?-1:1;
        }
        if(best==Integer.MAX_VALUE) {
            // Open stalls, workshops and fields can be approached along different banks.
            var edges=new ArrayList<Point>();
            for(var d:DIR) {
                if(lot.name().equals("sakura_gate") && d[lot.turn()&1]==0)continue;
                var side=new Point(lot.x(),lot.z());
                while(inside(lot,side))side=side.move(d[0],d[1]);
                edges.add(side);
            }
            edges.sort(Comparator.comparingInt(a->SmpPathfinder.distance(a,network)));
            return edges;
        }
        var p=new Point(lot.x()+x-m.width()/2,lot.z()+z-m.length()/2);
        while(inside(lot,p))p=p.move(dx,dz);
        return List.of(p);
    }

    SmpLanes(List<SmpRoutes.Site> sites,SmpPorts.Streets style,List<List<Point>> paths,Set<Point> plots) {
        this.plots=Set.copyOf(plots);
        resort=style.counterSite().equals("fishing") && sites.stream().anyMatch(s->s.name().equals("sea_inn"));
        this.paths=List.copyOf(paths);
        var road=Objects.requireNonNull(SmpModels.coastal(style.road(),0));
        center=Arrays.stream(road.cells()).map(SmpModels.Cell::state)
                .filter(b->!b.isAir() && !b.is(Blocks.DIRT)).findFirst().orElseThrow();
        var candidates=new ArrayList<Point>();
        for(var path:paths) {
            if(path.size()<2)continue;
            // The first branch leads back to the landmark entrance. Do not
            // position a street survey inside a nearby house on dense layouts.
            if(streetView==null && !path.isEmpty()) {
                for(int k=Math.min(7,path.size()-1);k>=0;k--) {
                    var candidate=path.get(path.size()-1-k);
                    if(!plots.contains(candidate)) {
                        streetView=candidate;
                        break;
                    }
                }
            }
            for(int i=0;i<path.size();) {
                var p=path.get(i);
                var q=path.get(Math.min(i+1,path.size()-1));
                boolean east=p.z()==q.z();
                var tile=Objects.requireNonNull(SmpModels.coastal(style.road(),east?1:0));
                int span=east?tile.width():tile.length();
                int end=i;
                while(end+1<path.size() && end-i+1<span &&
                        (east?path.get(end+1).z()==p.z():path.get(end+1).x()==p.x()))end++;
                int left=Math.min(p.x(),path.get(end).x()),front=Math.min(p.z(),path.get(end).z());
                for(var c:tile.cells()) {
                    if(c.state().isAir() || (east?c.x():c.z())>end-i)continue;
                    var cell=new Point(left+c.x()-(east?0:tile.width()/2),
                            front+c.z()-(east?tile.length()/2:0));
                    if(!plots.contains(cell))paving.computeIfAbsent(cell.chunk(),k->new LinkedHashMap<>())
                            .putIfAbsent(cell,c.state());
                }
                i=end+1;
            }
            for(int i=0;i<path.size();i+=style.lampSpacing())candidates.add(path.get(i));
        }
        if(style.road().equals("mail_road"))for(var site:sites) {
            for(var edge:entrances(site,Set.of())) {
                for(var p:SmpMailCoast.threshold(site,edge))
                    paving.computeIfAbsent(p.chunk(),k->new LinkedHashMap<>()).put(p,center);
            }
        }
        for(var path:paths)for(var p:path)
            paving.computeIfAbsent(p.chunk(),k->new LinkedHashMap<>()).put(p,center);
        for(var path:paths)candidates.add(0,path.getFirst());
        var lights=new ArrayList<Point>();
        for(var p:candidates)for(int t=0;t<4;t++) {
            var a=p.move(2*DIR[t][0],2*DIR[t][1]);
            if(plots.contains(a) || paving.getOrDefault(a.chunk(),Map.of()).containsKey(a)
                    || lights.stream().anyMatch(b->a.distance(b)<(style.road().equals("mail_road")?6:8)))continue;
            var lamp=new SmpRoutes.Site(style.lamp(),a.x(),0,a.z(),t,
                    Objects.requireNonNull(SmpModels.coastal(style.lamp(),t)));
            boolean fits=true;
            for(var c:lamp.model().cells()) {
                var at=lamp.at(c);
                var b=new Point(at.getX(),at.getZ());
                if(b.chunk()!=a.chunk() || plots.contains(b)){fits=false;break;}
            }
            if(!fits)continue;
            lamps.computeIfAbsent(a.chunk(),k->new ArrayList<>()).add(lamp);
            lights.add(a);
            break;
        }
    }

    BlockPos streetView(SmpRoutes.Site landmark) {
        var p=streetView==null?paths.getFirst().getFirst():streetView;
        return new BlockPos(p.x(),landmark.y(),p.z());
    }

    private BlockPos ground(ChunkAccess chunk,Point p) {
        int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,p.x()&15,p.z()&15);
        var pos=new BlockPos(p.x(),y,p.z());
        var soil=chunk.getBlockState(pos);
        var id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(soil.getBlock());
        boolean silt=id.getNamespace().equals("regions_unexplored")
                && (id.getPath().equals("silt_grass_block") || id.getPath().equals("silt_dirt"));
        return y>=64 && (silt || resort && soil.is(Blocks.SAND) || soil.is(Blocks.GRASS_BLOCK)||soil.is(Blocks.DIRT)||soil.is(Blocks.COARSE_DIRT))
                && chunk.getBlockState(pos.above()).isAir() && chunk.getBlockState(pos.above(2)).isAir()?pos:null;
    }

    void draw(ChunkAccess chunk,boolean lightUmbrella) {
        long key=chunk.getPos().toLong();
        var cells=paving.get(key);
        var detours=new HashSet<Point>();
        if(cells!=null) {
            var fitted=new LinkedHashMap<Point,BlockPos>();
            // Shift a rejected paver to a bare verge connected to the same lane.
            // Never move flowers, clear roots or reach into the next chunk.
            for(var p:cells.keySet()) {
                var at=ground(chunk,p);
                if(at!=null)fitted.put(p,at);
            }
            // Decoration is already present. Bridge gaps with a dry, supported
            // detour in this chunk only. No cross-chunk world reads or plant removal.
            var tested=new HashMap<Point,Optional<BlockPos>>();
            java.util.function.ToIntFunction<Point> surface=p->{
                if(p.chunk()!=key || plots.contains(p))return SmpPathfinder.BLOCKED;
                var base=tested.computeIfAbsent(p,q->Optional.ofNullable(ground(chunk,q)));
                return base.isPresent()?base.get().getY():SmpPathfinder.BLOCKED;
            };
            for(var path:paths) {
                Point previous=null;
                for(var p:path) {
                    if(p.chunk()!=key) {previous=null;continue;}
                    if(!fitted.containsKey(p))continue;
                    if(previous!=null && (previous.distance(p)>1 ||
                            Math.abs(fitted.get(previous).getY()-fitted.get(p).getY())>1)) {
                        var bypass=SmpPathfinder.link(previous,Set.of(p),surface,256);
                        if(bypass.size()<=previous.distance(p)+7)for(var q:bypass) {
                            fitted.put(q,tested.get(q).orElseThrow());
                            detours.add(q);
                        }
                    }
                    previous=p;
                }
            }
            for(var entry:fitted.entrySet()) {
                var p=entry.getKey();
                var at=entry.getValue();
                boolean connected=false;
                for(var d:DIR) {
                    var q=p.move(d[0],d[1]);
                    var other=fitted.get(q);
                    if(other!=null && Math.abs(other.getY()-at.getY())<=1
                            || q.chunk()!=key && paving.getOrDefault(q.chunk(),Map.of()).containsKey(q)) {
                        connected=true;
                        break;
                    }
                }
                if(connected) {
                    var tile=detours.contains(p)?center:cells.get(p);
                    if(resort && chunk.getBlockState(at).is(Blocks.SAND))
                        tile=Blocks.SMOOTH_SANDSTONE.defaultBlockState();
                    chunk.setBlockState(at,tile,false);
                }
            }
        }
        for(var lamp:lamps.getOrDefault(key,List.of())) {
            // The bank may be covered by a wildflower or a root. Try the other
            // side of the same verge without touching the path or moving the plant.
            search:for(int radius=0;radius<=3;radius++)for(int dx=-radius;dx<=radius;dx++)
                outer:for(int dz=-radius;dz<=radius;dz++) {
                    if(Math.abs(dx)+Math.abs(dz)!=radius)continue;
                    var foot=new Point(lamp.x()+dx,lamp.z()+dz);
                    if(foot.chunk()!=key || plots.contains(foot) || detours.contains(foot) || cells!=null && cells.containsKey(foot))continue;
                    var base=ground(chunk,foot);
                    if(base==null)continue;
                    var fit=new SmpRoutes.Site(lamp.name(),foot.x(),base.getY()+1,foot.z(),lamp.turn(),lamp.model());
                    for(var c:lamp.model().cells()) {
                        if(c.state().isAir())continue;
                        var at=fit.at(c);
                        var col=new Point(at.getX(),at.getZ());
                        if(col.chunk()!=key || plots.contains(col) || detours.contains(col) || cells!=null && cells.containsKey(col) || !chunk.getBlockState(at).isAir()
                                || c.y()==0 && !chunk.getBlockState(at.below()).isSolid())continue outer;
                    }
                    fit.draw(chunk);
                    break search;
                }
            if(lightUmbrella) {
                // Fit an extra warm light at walking height beside each planned lamp.
                for(var d:DIR) {
                    var foot=new Point(lamp.x()+d[0],lamp.z()+d[1]);
                    if(foot.chunk()!=key || plots.contains(foot) || detours.contains(foot)
                            || cells!=null && cells.containsKey(foot))continue;
                    var base=ground(chunk,foot);
                    if(base!=null && SmpUmbrella.lightVerge(chunk,base))break;
                }
            }
        }
    }
}
