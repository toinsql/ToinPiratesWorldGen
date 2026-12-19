package com.com.toin.tpirateswg.tpirateswg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Bounded pedestrian survey of decorated lots. Never retain a chunk or query a neighbour. */
final class SmpSiteGameTest {
    private final List<SmpTown.Site> sites;
    private final List<BlockPos> entrances;
    private final Map<BlockPos,Double> floors = new HashMap<>();
    private final Map<BlockPos,Direction> doors = new HashMap<>();

    private final SmpTown town;
    private final Map<SmpModels.Model,Envelope> envelopes=new java.util.IdentityHashMap<>();
    private final Map<SmpTown.Site,int[]> counts=new java.util.IdentityHashMap<>();
    private final List<String> conflicts=new ArrayList<>();

    // Templates omit air. Scan gaps up to the roof on every decorated column,
    // accounting for the castle cellar, the submerged port and the tide line.
    private static final class Envelope {
        final BlockState[][] columns;
        Envelope(SmpModels.Model model) {
            columns=new BlockState[model.width()*model.length()][];
            int[] heights=new int[columns.length];
            for(var c:model.cells()) {
                int i=c.x()+model.width()*c.z();
                heights[i]=Math.max(heights[i],c.y()+1);
            }
            for(int i=0;i<columns.length;i++) columns[i]=new BlockState[heights[i]];
            for(var c:model.cells()) columns[c.x()+model.width()*c.z()][c.y()]=c.state();
        }
    }

    private void checkColumn(ChunkAccess chunk,SmpTown.Site site,int x,int z) {
        var p=site.building();
        int u=x-p.x,v=z-p.z;
        if(u<0 || v<0 || u>=p.model.width() || v>=p.model.length()) return;
        var column=envelopes.computeIfAbsent(p.model,Envelope::new).columns[u+v*p.model.width()];
        int[] totals=counts.computeIfAbsent(site,k->new int[3]);
        int floor=Math.max(62,town.floor(x,z));
        var pos=new BlockPos.MutableBlockPos();
        for(int h=0;h<column.length;h++) {
            var expected=column[h];
            if(expected==null && p.y+h<=floor) continue;
            var actual=chunk.getBlockState(pos.set(x,p.y+h,z));
            totals[expected==null?0:1]++;
            if(expected==null ? actual.isAir() : actual.equals(expected)) continue;
            totals[2]++;
            if(conflicts.size()<100) conflicts.add(site.name()+" "+pos+" expected "+expected+" got "+actual);
        }
    }

    SmpSiteGameTest(SmpTown town) {
        this.town=town;
        sites = town.sites();
        entrances = town.entrances();
    }

    private static boolean operable(BlockState state) {
        return state.is(BlockTags.WOODEN_DOORS) || state.is(BlockTags.FENCE_GATES);
    }

    void inspect(ChunkAccess chunk) {
        var cp = chunk.getPos();
        for (var site : sites) {
            var p = site.building();
            var entry = entrances.get(site.entrance());
            int x0 = Math.max(cp.getMinBlockX(),Math.min(entry.getX(),p.x));
            int z0 = Math.max(cp.getMinBlockZ(),Math.min(entry.getZ(),p.z));
            int x1 = Math.min(cp.getMaxBlockX(),Math.max(entry.getX(),p.x+p.model.width()-1));
            int z1 = Math.min(cp.getMaxBlockZ(),Math.max(entry.getZ(),p.z+p.model.length()-1));
            for (int z=z0; z<=z1; z++) for (int x=x0; x<=x1; x++) {
                checkColumn(chunk,site,x,z);
                int base = entry.getY();
                double ceiling = base+10;
                for (int y=base+9; y>=base-2; y--) {
                    var at = new BlockPos(x,y,z);
                    var state = chunk.getBlockState(at);
                    if (state.isAir()) continue;
                    if (operable(state)) {
                        if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER)
                            doors.put(at.below(),state.getValue(DoorBlock.FACING));
                        continue;
                    }
                    if (!state.getFluidState().isEmpty()) {
                        ceiling=y;
                        continue;
                    }
                    var shape = state.getCollisionShape(chunk,at);
                    if (shape.isEmpty()) continue;
                    double top = y+shape.max(Direction.Axis.Y);
                    if (ceiling-top>=1.8 && top<=y+1 && !state.is(BlockTags.FENCES) && !state.is(BlockTags.WALLS)
                            && !state.is(BlockTags.LEAVES) && shape.bounds().intersects(.2,0,.2,.8,1,.8))
                        floors.put(at,top);
                    ceiling=y+shape.min(Direction.Axis.Y);
                }
            }
        }
    }

    private boolean inside(SmpModels.Placement p, BlockPos at) {
        return at.getX()>=p.x && at.getX()<p.x+p.model.width()
                && at.getZ()>=p.z && at.getZ()<p.z+p.model.length();
    }

    private boolean reachableSide(BlockPos at, Direction face, Map<BlockPos,Integer> visited) {
        // A carpet after the threshold occupies the next block but raises the feet only 1/16.
        var next=at.relative(face);
        for (int dy=-2;dy<=2;dy++) {
            var side=next.offset(0,dy,0);
            if (visited.containsKey(side) && Math.abs(floors.get(at)-floors.get(side))<=1.2) return true;
        }
        return false;
    }

    private static boolean near(BlockPos a, int x, int z) {
        return Math.abs(a.getX()-x)+Math.abs(a.getZ()-z)<=2;
    }

    private boolean target(SmpTown.Site site, BlockPos at, Map<BlockPos,Integer> visited) {
        var p = site.building();
        return switch(site.name()) {
            case "fort" -> near(at,24,-40);
            case "port" -> near(at,-198,29);
            case "castle" -> near(at,-112,-41);
            case "fountain_01", "meeting_point_2", "market", "center" ->
                    near(at,p.x+p.model.width()/2,p.z+p.model.length()/2);
            default -> {
                var face=doors.get(at);
                yield face!=null && reachableSide(at,face,visited) && reachableSide(at,face.getOpposite(),visited);
            }
        };
    }

    private String survey(SmpTown.Site site, BlockPos entry) {
        var pending = new ArrayDeque<BlockPos>();
        var visited = new java.util.LinkedHashMap<BlockPos,Integer>();
        if (!floors.containsKey(entry)) return null;
        pending.add(entry);
        visited.put(entry,0);
        while (!pending.isEmpty()) {
            var at = pending.remove();
            for (var face : Direction.Plane.HORIZONTAL) {
                var next=at.relative(face);
                if (!inside(site.building(),next)) continue;
                for (int dy=-2;dy<=2;dy++) {
                    var dest=next.offset(0,dy,0);
                    var y=floors.get(dest);
                    if (y==null || Math.abs(y-floors.get(at))>1.2 || visited.containsKey(dest)) continue;
                    if (doors.containsKey(dest) && doors.get(dest).getAxis()!=face.getAxis()
                            || doors.containsKey(at) && doors.get(at).getAxis()!=face.getAxis()) continue;
                    visited.put(dest,visited.get(at)+1);
                    pending.add(dest);
                }
            }
        }
        for (var at:visited.keySet()) if (target(site,at,visited))
            return at.getX()+","+at.getY()+","+at.getZ()+","+visited.get(at);
        System.out.println("SMP inaccessible "+site.name()+" at "+entry+" reached="+visited.size()+" doors="
                +doors.keySet().stream().filter(pos->inside(site.building(),pos)).toList());
        return null;
    }

    void verify(GameTestHelper test, long seed) throws IOException {
        var audit=new ArrayList<String>();
        audit.add("model,x,z,air,blocks,conflicts");
        int gaps=0,blocks=0,errors=0;
        for(var site:sites) {
            var c=counts.get(site);
            var p=site.building();
            gaps+=c[0]; blocks+=c[1]; errors+=c[2];
            audit.add(site.name()+","+p.x+","+p.z+","+c[0]+","+c[1]+","+c[2]);
        }
        Files.write(Path.of("smp-reino-interiores-"+seed+".csv"),audit);
        Files.write(Path.of("smp-reino-conflitos-"+seed+".txt"),conflicts);
        System.out.println("SMP interiors seed="+seed+" sites="+counts.size()+" air="+gaps+" blocks="+blocks+" conflicts="+errors);
        test.assertTrue(errors==0 && gaps>0 && counts.size()==sites.size(),"Interior conflicts "+conflicts.stream().limit(2).toList());
        var rows=new ArrayList<String>();
        rows.add("model,gateX,gateY,gateZ,targetX,targetY,targetZ,steps");
        int failures=0;
        for (var site:sites) {
            var gate=entrances.get(site.entrance());
            String end=survey(site,gate);
            if (end==null) failures++;
            rows.add(site.name()+","+gate.getX()+","+gate.getY()+","+gate.getZ()+","+(end==null?",,,":end));
        }
        Files.write(Path.of("smp-reino-lotes-"+seed+".csv"),rows);
        System.out.println("SMP kingdom pedestrian survey "+(sites.size()-failures)+"/"+sites.size());
        test.assertTrue(sites.size()==entrances.size() && !sites.isEmpty() && failures==0,"Inaccessible lots "+failures);
    }
}
