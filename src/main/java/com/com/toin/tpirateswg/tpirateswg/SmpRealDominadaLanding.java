package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;
import java.util.zip.ZipFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.neoforged.fml.loading.FMLPaths;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;

/** Places one village pier and follows the existing grade towards the court and its outposts. */
final class SmpRealDominadaLanding {
    private static final int PIER_Y=63;
    private static final class Assets {
        static final SmpModels.Model PIER=loadPier();
    }
    private record Plan(SmpRoutes.Site pier, Map<Long,List<BlockPos>> paths, Map<Long,BlockPos> entrances) {}
    private final Map<NaturalIslands.Island,Plan> plans=new ConcurrentHashMap<>();

    private static SmpModels.Model loadPier() {
        var path=FMLPaths.CONFIGDIR.get().resolve("tpirateswg/smp-structures/ilhas/ct-overhaul-village.zip");
        try(var zip=new ZipFile(path.toFile())) {
            var entry=zip.getEntry("data/ctov/structure/village/swamp/deco/pier.nbt");
            if(entry==null)throw new IOException("Missing CTOV swamp village pier");
            try(var input=zip.getInputStream(entry)) {
                var tag=NbtIo.readCompressed(input,NbtAccounter.create(1L<<20));
                var palette=tag.getList("palette",Tag.TAG_COMPOUND);
                var cells=new ArrayList<SmpModels.Cell>();
                for(var raw:tag.getList("blocks",Tag.TAG_COMPOUND)) {
                    var block=(CompoundTag)raw;
                    var state=NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),
                            palette.getCompound(block.getInt("state")));
                    if(!state.is(Blocks.SPRUCE_LOG) && !state.is(Blocks.SPRUCE_PLANKS))continue;
                    var xyz=block.getList("pos",Tag.TAG_INT);
                    cells.add(new SmpModels.Cell(xyz.getInt(0),xyz.getInt(1),xyz.getInt(2),state));
                }
                if(cells.size()!=25)throw new IOException("Unexpected CTOV pier footprint");
                return new SmpModels.Model(5,5,cells.toArray(SmpModels.Cell[]::new));
            }
        } catch(IOException ex) {
            LogUtils.getLogger().warn("Cannot load Real Dominada landing",ex);
            return null;
        }
    }

    private static Plan plan(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpPorts district,
                             LevelHeightAccessor level, RandomState random, List<SmpClearings.Site> outposts) {
        var heights=new SmpRouteHeights(gen,level,random);
        int centerX=district.centerX(island), centerZ=district.centerZ(island);
        Set<Point> goals=new HashSet<>();
        for(int x=-12;x<=12;x+=3)goals.add(new Point(centerX+x,centerZ+25));
        ToIntFunction<Point> land=ground(island,district,heights);
        Set<Point> shoulders=shoulders(district,island,land);
        int side=(island.salt()&1L)==0 ? -1 : 1;
        int coast=centerZ+district.coastSetback();
        for(int n=0;n<=48;n++) {
            int x=centerX+side*(n%2==0 ? -n/2 : (n+1)/2);
            for(int z=coast-14;z<=coast+30;z++) {
                var start=new Point(x,z-3);
                int bank=land.applyAsInt(start);
                if(bank<PIER_Y || bank>PIER_Y+1 || !wet(gen,level,random,x,z))continue;
                var path=SmpPathfinder.link(start,goals,land,6500);
                if(path.isEmpty())continue;
                var pier=new SmpRoutes.Site("ilha_real_dominada_cais",x,PIER_Y,z,0,Assets.PIER);
                Set<Point> network=new HashSet<>(bend(path,land,island.salt()));
                for(var shoulder:shoulders) {
                    var aroundCourt=SmpPathfinder.link(shoulder,nearest(shoulder,network,6),land,8500);
                    network.addAll(bend(aroundCourt,land,island.salt()));
                }
                Map<Long,BlockPos> entrances=new HashMap<>();
                for(var outpost:outposts) {
                    if(forestOutpost(outpost.model()))continue;
                    var branch=outpostRoute(outpost,network,land);
                    if(branch.isEmpty()) {
                        LogUtils.getLogger().warn("No Real Dominada path to {} {}",outpost.model(),island.salt());
                        continue;
                    }
                    var entry=branch.getFirst();
                    entrances.put(outpost.chunk().toLong(),new BlockPos(entry.x(),land.applyAsInt(entry),entry.z()));
                    var lotChunk=outpost.chunk().toLong();
                    network.addAll(bend(branch,p->p.chunk()==lotChunk?SmpPathfinder.BLOCKED:land.applyAsInt(p),island.salt()));
                }
                var byChunk=new HashMap<Long,List<BlockPos>>();
                for(var point:network) {
                    int y=land.applyAsInt(point);
                    addPaving(byChunk,point,y);
                    // Break the kerb along the grade, with a broader entrance beside the pier.
                    boolean harbour=Math.abs(point.x()-x)<11 && Math.abs(point.z()-z)<16;
                    if(!harbour && Math.floorMod(point.x()*11+point.z()*17,7)>2)continue;
                    int edgeOffset=Math.floorMod(point.x()+point.z(),3)==0?-1:1;
                    for(var edge:List.of(point.move(edgeOffset,0),point.move(0,edgeOffset))) {
                        int ground=land.applyAsInt(edge);
                        if(ground==y)addPaving(byChunk,edge,ground);
                    }
                }
                LogUtils.getLogger().debug("Real Dominada CTOV landing at {},{} and {} path cells",x,z,network.size());
                return new Plan(pier,Map.copyOf(byChunk),Map.copyOf(entrances));
            }
        }
        LogUtils.getLogger().warn("No supported Real Dominada landing for {}",island.salt());
        return new Plan(null,Map.of(),Map.of());
    }

    private static List<Point> bend(List<Point> route,ToIntFunction<Point> ground,long salt) {
        if(route.size()<24)return route;
        var start=route.getFirst();
        var end=route.getLast();
        var midpoint=route.get(route.size()/2);
        int dx=end.x()-start.x(),dz=end.z()-start.z();
        double normal=Math.max(1,Math.hypot(dx,dz));
        int side=((salt^midpoint.chunk())&1L)==0?1:-1;
        for(int offset:new int[]{8,-8,5,-5}) {
            var waypoint=midpoint.move((int)Math.round(-dz*offset*side/normal),
                    (int)Math.round(dx*offset*side/normal));
            int elevation=ground.applyAsInt(waypoint);
            if(elevation==SmpPathfinder.BLOCKED || Math.abs(elevation-ground.applyAsInt(midpoint))>3)continue;
            var first=SmpPathfinder.link(start,Set.of(waypoint),ground,3400);
            if(first.isEmpty())continue;
            var last=SmpPathfinder.link(waypoint,Set.of(end),ground,3400);
            if(last.isEmpty() || first.size()+last.size()>route.size()+18)continue;
            var joined=new ArrayList<>(first);
            joined.addAll(last.subList(1,last.size()));
            return joined;
        }
        return route;
    }

    static boolean courtReachable(NaturalIslands.Island island,SmpPorts district,SmpRouteHeights heights,ChunkPos chunk) {
        var terrain=ground(island,district,heights);
        return !outpostRoute(null,chunk,shoulders(district,island,terrain),terrain).isEmpty();
    }

    private static ToIntFunction<Point> ground(NaturalIslands.Island island,SmpPorts district,SmpRouteHeights heights) {
        int centerX=district.centerX(island),centerZ=district.centerZ(island);
        return p->{
            if(island.interior(p.x(),p.z())<1 || district.margin(p.x()-centerX,p.z()-centerZ)<=0)
                return SmpPathfinder.BLOCKED;
            int h=heights.at(p.x(),p.z());
            return h>=PIER_Y?h:SmpPathfinder.BLOCKED;
        };
    }

    private static Set<Point> shoulders(SmpPorts district,NaturalIslands.Island island,ToIntFunction<Point> terrain) {
        int x=district.centerX(island),z=district.centerZ(island);
        var candidates=List.of(new Point(x-53,z+12),new Point(x+53,z+12),
                new Point(x-34,z+26),new Point(x+34,z+26));
        var result=new java.util.LinkedHashSet<Point>();
        for(var edge:candidates)if(terrain.applyAsInt(edge)>PIER_Y)result.add(edge);
        return result;
    }

    private static Set<Point> nearest(Point start,Set<Point> network,int limit) {
        return new HashSet<>(network.stream().sorted(java.util.Comparator.comparingInt(start::distance)
                .thenComparingInt(Point::x).thenComparingInt(Point::z)).limit(limit).toList());
    }

    private static List<Point> outpostRoute(SmpClearings.Site post,Set<Point> network,ToIntFunction<Point> land) {
        return outpostRoute(post,post.chunk(),network,land);
    }

    private static List<Point> outpostRoute(SmpClearings.Site post,ChunkPos cp,Set<Point> network,ToIntFunction<Point> land) {
        if(network.isEmpty())return List.of();
        var starts=new ArrayList<Point>();
        for(int shift:new int[]{0,-4,4}) {
            starts.add(new Point(cp.getMinBlockX()-1,cp.getMiddleBlockZ()+shift));
            starts.add(new Point(cp.getMaxBlockX()+1,cp.getMiddleBlockZ()+shift));
            starts.add(new Point(cp.getMiddleBlockX()+shift,cp.getMinBlockZ()-1));
            starts.add(new Point(cp.getMiddleBlockX()+shift,cp.getMaxBlockZ()+1));
        }
        starts.sort(java.util.Comparator.comparingInt(p->SmpPathfinder.distance(p,network)));
        ToIntFunction<Point> ground=p->p.chunk()==cp.toLong() ? SmpPathfinder.BLOCKED : land.applyAsInt(p);
        int tested=0;
        for(var start:starts) {
            if(ground.applyAsInt(start)<=PIER_Y)continue;
            if(tested++>=(post==null?3:6))break;
            var route=SmpPathfinder.link(start,nearest(start,network,8),ground,post==null?6500:20000);
            if(!route.isEmpty())return route;
        }
        return List.of();
    }

    private static void addPaving(Map<Long,List<BlockPos>> cells,Point point,int height) {
        cells.computeIfAbsent(point.chunk(),key->new ArrayList<>())
                .add(new BlockPos(point.x(),height,point.z()));
    }

    private static boolean wet(NaturalChunkGenerator gen,LevelHeightAccessor level,RandomState random,int x,int z) {
        var chunk=new ChunkPos((x-2)>>4,(z-2)>>4);
        if(!chunk.equals(new ChunkPos((x+2)>>4,(z+2)>>4)))return false;
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=3;dz++) {
            int floor=gen.getBaseHeight(x+dx,z+dz,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
            if(floor<PIER_Y-9 || floor>=PIER_Y-1)return false;
        }
        return true;
    }

    void connect(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
                 LevelHeightAccessor level,RandomState random,ChunkAccess chunk,SmpRoutes.Site lot,
                 List<SmpClearings.Site> outposts) {
        if(Assets.PIER==null)return;
        var plan=plans.computeIfAbsent(island,i->plan(gen,i,district,level,random,outposts));
        var cp=chunk.getPos();
        var outside=plan.entrances.get(cp.toLong());
        if(outside==null)return;
        var entry=new Point(Math.clamp(outside.getX(),cp.getMinBlockX(),cp.getMaxBlockX()),
                Math.clamp(outside.getZ(),cp.getMinBlockZ(),cp.getMaxBlockZ()));
        ToIntFunction<Point> surface=p->{
            if(p.chunk()!=cp.toLong() || SmpLanes.inside(lot,p))return SmpPathfinder.BLOCKED;
            int ground=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,p.x()&15,p.z()&15);
            var foot=new BlockPos(p.x(),ground,p.z());
            return canPave(chunk,foot)?ground:SmpPathfinder.BLOCKED;
        };
        if(Math.abs((long)surface.applyAsInt(entry)-outside.getY())>1)return;
        var targets=new HashSet<>(SmpLanes.entrances(lot,Set.of(entry)));
        targets.removeIf(point->Math.abs((long)surface.applyAsInt(point)-lot.y())>1);
        var spur=SmpPathfinder.link(entry,targets,surface,256);
        for(var point:spur)
            chunk.setBlockState(new BlockPos(point.x(),surface.applyAsInt(point),point.z()),
                    Blocks.STONE_BRICKS.defaultBlockState(),false);
        if(spur.isEmpty())LogUtils.getLogger().warn("No clear Real Dominada doorstep for {}",lot.name());
    }

    static boolean forestOutpost(String model) {
        return model.startsWith("dominada_");
    }

    static boolean forestSoil(net.minecraft.world.level.block.state.BlockState state) {
        var key=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getNamespace().equals("biomeswevegone")
                && Set.of("peat","mossy_stone","rocky_stone").contains(key.getPath());
    }

    private static boolean canPave(ChunkAccess chunk,BlockPos foot) {
        var old=chunk.getBlockState(foot);
        return (old.is(BlockTags.DIRT) || old.is(BlockTags.SAND) || old.is(Blocks.STONE) || forestSoil(old))
                && chunk.getBlockState(foot.above()).isAir() && chunk.getBlockState(foot.above(2)).isAir();
    }

    void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts district,
              LevelHeightAccessor level,RandomState random,ChunkAccess chunk,List<SmpClearings.Site> outposts) {
        if(Assets.PIER==null)return;
        var plan=plans.computeIfAbsent(island,i->plan(gen,i,district,level,random,outposts));
        var cp=chunk.getPos();
        for(var foot:plan.paths.getOrDefault(cp.toLong(),List.of())) {
            if(!canPave(chunk,foot))continue;
            var paving=Math.floorMod(foot.getX()*19+foot.getZ()*31,5)==0
                    ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS;
            chunk.setBlockState(foot,paving.defaultBlockState(),false);
        }
        var pier=plan.pier;
        if(pier==null || !cp.equals(new ChunkPos(pier.x()>>4,pier.z()>>4)))return;
        for(var cell:pier.model().cells()) {
            var p=pier.at(cell);
            if(!chunk.getBlockState(p).isAir() || !chunk.getBlockState(p.above()).isAir()
                    || !chunk.getBlockState(p.above(2)).isAir())return;
        }
        pier.draw(chunk);
        // Two shoreward markers read above the surf while the centre stays walkable.
        for(int side:new int[]{-2,2}) {
            var foot=new BlockPos(pier.x()+side,PIER_Y,pier.z()-2);
            if(chunk.getBlockState(foot.above()).isAir() && chunk.getBlockState(foot.above(2)).isAir()) {
                chunk.setBlockState(foot.above(),Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(),false);
                chunk.setBlockState(foot.above(2),Blocks.LANTERN.defaultBlockState(),false);
            }
            var mast=new BlockPos(pier.x()+side,PIER_Y,pier.z()+2);
            if(!chunk.getBlockState(mast.above()).isAir() || !chunk.getBlockState(mast.above(2)).isAir()
                    || !chunk.getBlockState(mast.above(3)).isAir())continue;
            for(int height=1;height<=3;height++)
                chunk.setBlockState(mast.above(height),Blocks.SPRUCE_FENCE.defaultBlockState(),false);
            for(int drop=2;drop<=3;drop++) {
                var cloth=mast.offset(-side,drop,0);
                if(chunk.getBlockState(cloth).isAir())
                    chunk.setBlockState(cloth,(drop==2?Blocks.RED_WOOL:Blocks.BLACK_WOOL).defaultBlockState(),false);
            }
        }
        for(var cell:pier.model().cells()) {
            if((cell.x()!=0 && cell.x()!=4) || (cell.z()!=0 && cell.z()!=4))continue;
            var at=pier.at(cell).below();
            for(int d=0;d<9 && chunk.getBlockState(at).is(Blocks.WATER);d++,at=at.below())
                chunk.setBlockState(at,Blocks.SPRUCE_LOG.defaultBlockState(),false);
        }
    }
}
