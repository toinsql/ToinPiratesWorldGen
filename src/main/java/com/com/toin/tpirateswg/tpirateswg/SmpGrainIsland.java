package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/** The installed mill faces +Z. Keep the shared lot and street solver in charge of access. */
final class SmpGrainIsland {
    // Deterministic seaward-cascading village framing the central sail sightline (+Z).
    // Verified zero overlaps across both mirrorings and all four outpost rotations.
    static int[] lotOffset(NaturalIslands.Island island, String name) {
        boolean flip = (island.salt() & 1L) != 0L;
        int[] base = switch (name) {
            case "grain_miller" -> new int[]{-26, 6};
            case "grain_workshop" -> new int[]{-26, 26};
            case "grain_wheat" -> new int[]{-23, 47};
            case "grain_shepherd" -> new int[]{-46, 26};
            case "grain_pen" -> new int[]{-44, 46};
            case "grain_reapers" -> new int[]{27, 8};
            case "grain_harvest" -> new int[]{27, 30};
            case "grain_orchard" -> new int[]{26, 52};
            default -> null;
        };
        if (base == null) return null;
        return new int[]{flip ? -base[0] : base[0], base[1]};
    }

    // Reject only sheer cliff walls or deep ravine drops immediately surrounding a grain lot.
    // Normal gentle seaward hillsides (1:2 slope) stay eligible so the village cascades to the quay.
    static boolean hasCliff(SmpRouteHeights heights, String name, int x, int z,
                            SmpModels.Model model, int lo, int hi, int attempt) {
        boolean farm = name.equals("grain_orchard") || name.equals("grain_harvest");
        int wallLimit = farm ? 6 : 7;
        int dropLimit = farm ? 6 : 7;
        int hx = model.width() / 2, hz = model.length() / 2;
        int worstWall = 0, worstDrop = 0;
        for (int pad : new int[]{4, 8}) {
            int allowWall = pad == 4 ? wallLimit : wallLimit + 3;
            int rx = hx + pad, rz = hz + pad;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int h = heights.at(x + dx * rx, z + dz * rz);
                    worstWall = Math.max(worstWall, h - hi - (allowWall - wallLimit));
                    if (h >= 64) worstDrop = Math.max(worstDrop, lo - h - 1);
                }
            }
        }
        if (attempt < 200) return worstWall > wallLimit || worstDrop > dropLimit;
        if (attempt < 320) return worstWall > wallLimit + 3 || worstDrop > dropLimit + 3;
        return false;
    }

    static double terracePenalty(SmpRoutes.Site mill, String name, int x, int z, int lo, int hi,
                                 SmpRouteHeights heights, SmpModels.Model model) {
        int dz = z - mill.z();
        int clampedDz = Math.max(0, dz);
        int drop = switch (name) {
            case "grain_miller", "grain_reapers" -> 2;
            case "grain_workshop", "grain_shepherd" -> Math.min(12, 4 + clampedDz / 5);
            default -> Math.min(18, 6 + clampedDz / 4);
        };
        int wanted = Math.max(66, mill.y() - drop);
        double penalty = Math.abs(hi - wanted) * 2.5;
        // Strongly keep the village on the seaward side descending toward the quay.
        if (dz < -6) penalty += (-6 - dz) * 16.0;
        if (hi < 66) penalty += (66 - hi) * 24.0;
        if (hi > mill.y() + 1) penalty += (hi - mill.y() - 1) * 10.0;
        // Mildly prefer gentler footing inside the lot without blocking seaward slopes.
        penalty += Math.max(0, hi - lo - 2) * 8.0;
        boolean farm = name.equals("grain_orchard") || name.equals("grain_harvest");
        int hx = model.width() / 2 + 4, hz = model.length() / 2 + 4;
        int rimWall = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int odz = -1; odz <= 1; odz++) {
                if (dx == 0 && odz == 0) continue;
                rimWall = Math.max(rimWall, heights.at(x + dx * hx, z + odz * hz) - hi);
            }
        }
        int softWall = farm ? 3 : 4;
        if (rimWall > softWall) penalty += (rimWall - softWall) * (farm ? 22.0 : 10.0);
        return penalty;
    }

    // Fill only straight down beneath occupied base cells (y==0) of a grain lot on a hillside.
    // Preserves all surrounding terrain, roots, water and vegetation outside the footprint.
    static void support(SmpRoutes.Site site, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var model = site.model();
        if (Math.abs(cp.getMiddleBlockX() - site.x()) > 8 + model.width() / 2
                || Math.abs(cp.getMiddleBlockZ() - site.z()) > 8 + model.length() / 2) return;
        int minX = cp.getMinBlockX(), maxX = cp.getMaxBlockX();
        int minZ = cp.getMinBlockZ(), maxZ = cp.getMaxBlockZ();
        var pos = new BlockPos.MutableBlockPos();
        BlockState stone = Blocks.COBBLESTONE.defaultBlockState();
        BlockState earth = Blocks.DIRT.defaultBlockState();
        for (var cell : model.cells()) {
            if (cell.y() != 0 || cell.state().isAir()) continue;
            int wx = site.x() - model.width() / 2 + cell.x();
            int wz = site.z() - model.length() / 2 + cell.z();
            if (wx < minX || wx > maxX || wz < minZ || wz > maxZ) continue;
            boolean soilTop = cell.state().is(Blocks.GRASS_BLOCK) || cell.state().is(Blocks.DIRT)
                    || cell.state().is(Blocks.FARMLAND);
            BlockState fill = soilTop ? earth : stone;
            for (int dy = 1; dy <= 6; dy++) {
                int wy = site.y() - dy;
                if (wy < chunk.getMinBuildHeight()) break;
                pos.set(wx, wy, wz);
                if (chunk.getBlockState(pos).isSolid()) break;
                chunk.setBlockState(pos, fill, false);
            }
        }
    }

    static int coastalTarget(NaturalIslands.Island island, int x) {
        int low=island.z(), high=low+(int)island.radius()+151;
        while(high-low>1) {
            int mid=low+(high-low)/2;
            if(island.interior(x,mid)>0)low=mid;
            else high=mid;
        }
        return low-84;
    }

    // Sample from the lower sail to the deck. Reject occlusion without clearing the hillside.
    static boolean visible(SmpRouteHeights heights, int x, int y, int z, NaturalIslands.Island island,
                           NaturalChunkGenerator gen, net.minecraft.world.level.LevelHeightAccessor level,
                           net.minecraft.world.level.levelgen.RandomState random) {
        int deck=coastalTarget(island,x)+84+44;
        if(deck-z<70 || deck-z>168)return false;
        for(int d=12;d<deck-z;d+=5) {
            double t=(d-8.0)/(deck-z-8);
            double ray=(y+11)*(1-t)+67*t;
            if(heights.at(x-(int)Math.round(5*(1-t)),z+d)>=ray-1)return false;
        }
        // Route heights clamp everything below dry land to 63, including deep water.
        return gen.getBaseHeight(x,deck,Heightmap.Types.OCEAN_FLOOR_WG,level,random)<=61;
    }

    // Extend the grain plots across open ground descending toward the quay.
    // Covered waterlogged TOP slabs stay visually hidden and hydrate both y and y-1.
    static void sow(ChunkAccess chunk, NaturalIslands.Island island, List<SmpRoutes.Site> sites) {
        if(sites.isEmpty() || !sites.getFirst().name().equals("grain_mill"))return;
        var mill=sites.getFirst();
        var cp=chunk.getPos();
        grove(chunk,island,mill,sites);
        if(Math.abs(cp.getMiddleBlockX()-mill.x())>72 || Math.abs(cp.getMiddleBlockZ()-mill.z())>86)return;
        var pos=new BlockPos.MutableBlockPos();
        int minX=cp.getMinBlockX(), maxX=cp.getMaxBlockX();
        int minZ=cp.getMinBlockZ(), maxZ=cp.getMaxBlockZ();
        var cells=new ArrayList<BlockPos>();
        for(int x=minX;x<=maxX;x++)
            for(int z=minZ;z<=maxZ;z++) {
                int dx=x-mill.x(), dz=z-mill.z();
                if(dz<8 || dz>74 || Math.abs(dx)>56 || island.interior(x,z)<14)continue;
                double bend=NaturalIslands.noise(island.salt(),x/21.,z/18.)*5;
                double edge=NaturalIslands.noise(island.salt()^0x51a7L,x/27.,z/25.)*7;
                if(Math.abs(dx-bend)<2.5 || Math.abs(dx)>50+edge || Math.floorMod(dz+(int)bend,17)<2)continue;
                if(nearLot(sites,x,z))continue;
                int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
                if(y<66 || y>mill.y()+2 || !chunk.getBlockState(pos.set(x,y+1,z)).isAir()
                        || !chunk.getBlockState(pos.setY(y+2)).isAir())continue;
                if(!soil(chunk.getBlockState(pos.setY(y))))continue;
                // Skip thin cave overhangs so wheat never drops into hollow mouths.
                if(!chunk.getBlockState(pos.setY(y-1)).isSolid())continue;
                if(touchesRoad(chunk,pos,x,y,z,minX,maxX,minZ,maxZ))continue;
                cells.add(new BlockPos(x,y,z));
            }
        if(cells.size()<5)return;
        // Vanilla FarmBlock.isNearWater checks [x-4..x+4, y..y+1, z-4..z+4],
        // so one waterlogged TOP spruce slab at wy hydrates both wy and wy-1 without blue puddles.
        cells.sort((a, b) -> Integer.compare(b.getY(), a.getY()));
        var covered=new HashSet<BlockPos>();
        BlockState hiddenWater=Blocks.SPRUCE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE,SlabType.TOP)
                .setValue(BlockStateProperties.WATERLOGGED,true);
        BlockState wetSoil=Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7);
        BlockState ripeWheat=((CropBlock)Blocks.WHEAT).getStateForAge(7);
        while(true) {
            BlockPos bestWater=null;
            int bestCount=0;
            for(var cand:cells) {
                if(covered.contains(cand))continue;
                int count=0;
                for(var other:cells) {
                    if(covered.contains(other))continue;
                    int dy=cand.getY()-other.getY();
                    if((dy==0 || dy==1) && Math.abs(other.getX()-cand.getX())<=4
                            && Math.abs(other.getZ()-cand.getZ())<=4)count++;
                }
                if(count>bestCount) {bestCount=count;bestWater=cand;}
            }
            if(bestWater==null || bestCount<5)break;
            covered.add(bestWater);
            chunk.setBlockState(bestWater,hiddenWater,false);
            if(chunk.getBlockState(bestWater.above()).isAir())
                chunk.setBlockState(bestWater.above(),Blocks.LANTERN.defaultBlockState(),false);
            for(var at:cells) {
                if(covered.contains(at))continue;
                int dy=bestWater.getY()-at.getY();
                if((dy==0 || dy==1) && Math.abs(at.getX()-bestWater.getX())<=4
                        && Math.abs(at.getZ()-bestWater.getZ())<=4) {
                    covered.add(at);
                    chunk.setBlockState(at,wetSoil,false);
                    chunk.setBlockState(at.above(),ripeWheat,false);
                }
            }
        }
    }

    private static boolean touchesRoad(ChunkAccess chunk, BlockPos.MutableBlockPos pos,
                                       int x, int y, int z, int minX, int maxX, int minZ, int maxZ) {
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++) {
            if(dx==0 && dz==0)continue;
            int u=x+dx, v=z+dz;
            if(u<minX || u>maxX || v<minZ || v>maxZ)continue;
            for(int dy=-1;dy<=1;dy++) {
                var b=chunk.getBlockState(pos.set(u,y+dy,v));
                if(b.is(Blocks.DIRT_PATH) || b.is(Blocks.POLISHED_ANDESITE))return true;
            }
        }
        return false;
    }

    private static boolean soil(BlockState state) {
        if(state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT))return true;
        var key=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.getNamespace().equals("regions_unexplored")
                && (key.getPath().equals("silt_grass_block") || key.getPath().equals("silt_dirt"));
    }

    // Fit a complete MVS crown inside this chunk. The source dirt at y=0 stays out.
    private static void grove(ChunkAccess chunk, NaturalIslands.Island island, SmpRoutes.Site mill,
                              List<SmpRoutes.Site> sites) {
        var cp=chunk.getPos();
        int cx=cp.getMiddleBlockX(),cz=cp.getMiddleBlockZ();
        int dx=cx-mill.x(),dz=cz-mill.z();
        // Keep only the narrow central sail sightline and quay stair clear; frame both
        // seaward slopes (especially the left coastal bank seen from the boat) with oaks.
        boolean front=dz>=-24;
        boolean inSightCorridor=dz>-10 && dz<68 && Math.abs(dx+5)<16;
        if(dz>108 || dz<-118 || Math.abs(dx)>136 || inSightCorridor || island.interior(cx,cz)<12)return;
        var rng=new java.util.SplittableRandom(island.salt()^cp.toLong());
        double threshold=front && dz>=16 ? .02 : front ? .14 : .44;
        if(NaturalIslands.noise(island.salt(),cx/44.,cz/44.)+rng.nextDouble()<threshold)return;
        int maxTrees=front && dz>=16 && Math.abs(dx+5)>=22 ? 2 : 1;
        var pos=new BlockPos.MutableBlockPos();
        int placed=0;
        for(int slot=0;slot<maxTrees;slot++) {
            boolean tall=rng.nextBoolean();
            search: for(int attempt=0;attempt<28;attempt++) {
                var m=SmpModels.coastal(tall && attempt<10?"grain_oak_medium":"grain_oak_small",rng.nextInt(4));
                if(m==null || m.width()>16 || m.length()>16)continue;
                int left=cp.getMinBlockX()+rng.nextInt(17-m.width());
                int north=cp.getMinBlockZ()+rng.nextInt(17-m.length());
                int x=left+m.width()/2,z=north+m.length()/2;
                if(z-mill.z()>-10 && z-mill.z()<68 && Math.abs(x-mill.x()+5)<16)continue;
                for(var site:sites)if(site.overlaps(x,z,m))continue search;
                int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
                if(y<65 || y>chunk.getMaxBuildHeight()-20)continue;
                for(var cell:m.cells()) {
                    if(cell.y()==0)continue;
                    int u=left+cell.x(),v=north+cell.z();
                    if(cell.y()==1 && !soil(chunk.getBlockState(pos.set(u,y,v))))continue search;
                    if(!chunk.getBlockState(pos.set(u,y+cell.y(),v)).isAir())continue search;
                }
                for(var cell:m.cells())if(cell.y()>0)
                    chunk.setBlockState(pos.set(left+cell.x(),y+cell.y(),north+cell.z()),cell.state(),false);
                placed++;
                break;
            }
            if(placed==0)break;
        }
    }

    static SmpRoutes.Site quay(NaturalIslands.Island island, SmpRouteHeights heights,
                               NaturalChunkGenerator gen, net.minecraft.world.level.LevelHeightAccessor level,
                               net.minecraft.world.level.levelgen.RandomState random, SmpRoutes.Site mill,
                               java.util.Set<Point> plots, java.util.Set<Point> network, List<List<Point>> paths) {
        var model=SmpModels.coastal("grain_quay",0);
        if(model==null || network.isEmpty() || mill.turn()!=0)return null;
        int attempts=0;
        // The steps fall four blocks in four metres. Prefer a 1-block max transition at the top.
        for(int pass=0;pass<2;pass++) {
            int maxLanding=pass==0?67:68;
            for(int n=0;n<55;n++) {
                int x=mill.x()+(n%2==0?1:-1)*((n+1)/2)*3;
                int coast=coastalTarget(island,x)+84;
                int lo=coast-42,hi=coast+36;
                while(hi-lo>1) {
                    int mid=lo+(hi-lo)/2;
                    if(heights.at(x,mid)>=66)lo=mid;
                    else hi=mid;
                }
                int z=lo+1;
                if(z-mill.z()<28 || z-mill.z()>148)continue;
                int landing=heights.at(x,z-1);
                if(landing<65 || landing>maxLanding)continue;
                var dock=new SmpRoutes.Site("grain_quay",x,62,z+6,0,model);
                if(plots.stream().anyMatch(p->SmpLanes.inside(dock,p)))continue;
                boolean clear=true;
                for(int d=0;d<=11 && clear;d++)for(int side=-2;side<=2;side+=2) {
                    if(heights.at(x+side,z+d)>Math.max(63,66-d)) {clear=false;break;}
                }
                if(!clear || gen.getBaseHeight(x,z+11,Heightmap.Types.OCEAN_FLOOR_WG,level,random)>61)continue;
                if(gen.getBaseHeight(x,z+13,Heightmap.Types.OCEAN_FLOOR_WG,level,random)>61)continue;
                if(++attempts>6)return null;
                var route=SmpPathfinder.link(new Point(x,z-1),network,p->{
                    if(plots.contains(p) || SmpLanes.inside(dock,p))return SmpPathfinder.BLOCKED;
                    int y=heights.at(p.x(),p.z());
                    return y>=64 && y<=245?y:SmpPathfinder.BLOCKED;
                },4200);
                if(route.isEmpty())continue;
                paths.add(route);
                network.addAll(route);
                SmpLanes.reserve(dock,plots);
                return dock;
            }
        }
        return null;
    }

    private static boolean nearLot(List<SmpRoutes.Site> sites,int x,int z) {
        for(var s:sites)if(Math.abs(x-s.x())<=s.model().width()/2+2
                && Math.abs(z-s.z())<=s.model().length()/2+2)return true;
        return false;
    }
}
