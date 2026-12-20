package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Two different working houses face each other across a navigable bayou. */
final class SmpFishChannel {
    private SmpFishChannel() {}

    static List<SmpRoutes.Site> plan(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                     LevelHeightAccessor level, RandomState random, SmpPorts port) {
        int cx = port.centerX(island), cz = port.centerZ(island);
        var rng = new SplittableRandom(island.salt() ^ 0x46495348L);
        int sign = rng.nextBoolean() ? 1 : -1;
        var wetFloor=new java.util.HashMap<BlockPos,Integer>();
        java.util.function.ToIntFunction<BlockPos> bottom=p->wetFloor.computeIfAbsent(p,
                at->gen.getBaseHeight(at.getX(),at.getZ(),Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
        var sites = new ArrayList<SmpRoutes.Site>();
        for (String name : List.of(port.landmark(), port.outposts().getFirst())) {
            boolean smokehouse = name.equals(port.landmark());
            // Original ladders face south. Rotate each landing toward the channel.
            int turn = sign == 1 ? 1 : 3;
            var model = SmpModels.coastal(name, turn);
            if (model == null) {
                com.mojang.logging.LogUtils.getLogger().error("Missing private fish palette {}", name);
                return List.of();
            }
            SmpRoutes.Site chosen=null;
            for (int n = 0; n < 72; n++) {
                int x = cx + sign * (model.width()/2 + rng.nextInt(6, 13));
                int z = cz + port.coastSetback() + model.length()/2 + 14 + rng.nextInt(1, 9) + n;
                if (!ownsChunks(gen,island,x,z,model)) continue;
                if (!afloat(gen,level,random,x,z,model)) continue;
                // The lowest rung lands at Y62 or Y63. Never import the source seabed.
                int base=smokehouse?58:62;
                var site=new SmpRoutes.Site(name,x,base,z,turn,model);
                var access=rung(site);
                var outward=sign>0?net.minecraft.core.Direction.WEST:net.minecraft.core.Direction.EAST;
                // Accept a viable mooring even if the noise-only scan disagrees with the
                // native tidal surface. Keep the first fit as an alternative for this house.
                if(chosen==null)chosen=site;
                if(approachable(bottom,access,outward)) {
                    chosen=site;
                    break;
                }
            }
            if(chosen!=null)sites.add(new SmpRoutes.Site(name,chosen.x(),chosen.y(),chosen.z(),turn,wet(model,chosen.y())));
            sign = -sign;
        }
        if (sites.size() != 2) {
            com.mojang.logging.LogUtils.getLogger().error("Incomplete fish channel {}", island.salt());
            return List.of();
        }
        appendCabins(gen,island,level,random,cx,cz,port,bottom,rng,sites);
        return List.copyOf(sites);
    }

    private static void appendCabins(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                     LevelHeightAccessor level,RandomState random,int cx,int cz,SmpPorts port,
                                     java.util.function.ToIntFunction<BlockPos> bottom,SplittableRandom rng,
                                     List<SmpRoutes.Site> sites) {
        int side=rng.nextBoolean()?1:-1;
        for(String name:port.outposts().subList(1,port.outposts().size())) {
            int turn=side>0?3:1;
            var model=SmpModels.coastal(name,turn);
            if(model==null) {
                com.mojang.logging.LogUtils.getLogger().error("Missing private fish cabin {}",name);
                continue;
            }
            var face=side>0?net.minecraft.core.Direction.WEST:net.minecraft.core.Direction.EAST;
            var stair=java.util.Arrays.stream(model.cells()).filter(c->c.y()==0 && c.state().is(Blocks.SPRUCE_STAIRS))
                    .min(java.util.Comparator.comparingInt(c->-face.getStepX()*c.x())).orElse(null);
            if(stair==null)continue;
            boolean added=false;
            for(int attempt=0;attempt<84;attempt++) {
                int x=cx+side*rng.nextInt(38,78);
                int z=cz+port.coastSetback()+rng.nextInt(25,53)+attempt/4;
                if(sites.stream().anyMatch(s->s.overlaps(x,z,model))
                        || !ownsChunks(gen,island,x,z,model)
                        || !afloat(gen,level,random,x,z,model))continue;
                var site=new SmpRoutes.Site(name,x,62,z,turn,model);
                if(!approachable(bottom,site.at(stair),face))continue;
                sites.add(new SmpRoutes.Site(name,x,62,z,turn,wet(model,62)));
                added=true;
                break;
            }
            if(!added)com.mojang.logging.LogUtils.getLogger().error("No wet approach for {}",name);
            side=-side;
        }
    }

    private static SmpModels.Model wet(SmpModels.Model model,int base) {
        var cells=java.util.Arrays.stream(model.cells()).map(c->{
            var state=c.state();
            if(state.hasProperty(BlockStateProperties.WATERLOGGED) && base+c.y()<63)
                state=state.setValue(BlockStateProperties.WATERLOGGED,true);
            return new SmpModels.Cell(c.x(),c.y(),c.z(),state);
        }).toArray(SmpModels.Cell[]::new);
        return new SmpModels.Model(model.width(),model.length(),cells);
    }

    private static boolean approachable(java.util.function.ToIntFunction<BlockPos> bottom,BlockPos rung,net.minecraft.core.Direction face) {
        for(int distance=1;distance<=5;distance++) {
            var p=rung.relative(face,distance);
            if(bottom.applyAsInt(p)>61)return false;
        }
        // The turning area opens towards the sea. Keep three columns of water
        // through the final approach, with room for a boat to reach the ladder.
        var corner=rung.relative(face,5);
        for(int run=1;run<=12;run++) {
            for(int side=-1;side<=1;side++) {
                if(bottom.applyAsInt(corner.offset(side,0,run))>60)return false;
            }
        }
        return true;
    }

    private static boolean ownsChunks(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                      int x, int z, SmpModels.Model model) {
        int left = x-model.width()/2, back = z-model.length()/2;
        for (int u = left >> 4; u <= (left+model.width()-1) >> 4; u++)
            for (int v = back >> 4; v <= (back+model.length()-1) >> 4; v++)
                if (!gen.naturalBiomes().layout().cellAt(u*16+8,v*16+8).equals(island)) return false;
        return true;
    }

    private static boolean afloat(NaturalChunkGenerator gen, LevelHeightAccessor level, RandomState random,
                                  int x, int z, SmpModels.Model model) {
        for (int u : new int[]{0, -model.width()/2, (model.width()-1)/2})
            for (int v : new int[]{-model.length()/2, 0, (model.length()-1)/2}) {
                int floor = gen.getBaseHeight(x+u,z+v,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
                if (floor > 60 || floor < 36) return false;
            }
        return true;
    }

    static void support(SmpRoutes.Site lot, ChunkAccess chunk) {
        var cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX()-lot.x()) > 8 + lot.model().width()/2 ||
                Math.abs(cp.getMiddleBlockZ()-lot.z()) > 8 + lot.model().length()/2) return;
        light(lot,chunk);
        for (var cell : lot.model().cells()) {
            if (cell.y() > 2) continue;
            var state = cell.state();
            boolean timber = state.is(Blocks.DARK_OAK_LOG) || state.is(Blocks.OAK_WOOD);
            timber|=cell.y()==0 && state.is(Blocks.SPRUCE_LOG);
            if (!timber && !state.is(Blocks.DEEPSLATE_BRICK_WALL)) continue;
            var foot = lot.at(cell);
            if (!cp.equals(new net.minecraft.world.level.ChunkPos(foot))) continue;
            if (state.hasProperty(BlockStateProperties.WATERLOGGED))
                state = state.setValue(BlockStateProperties.WATERLOGGED,true);
            for (BlockPos p = foot.below(); p.getY() >= 36; p = p.below()) {
                var old = chunk.getBlockState(p);
                if (!old.is(Blocks.WATER) && !(p.getY() > 62 && old.isAir())) break;
                if (p.getY() > 62 && state.hasProperty(BlockStateProperties.WATERLOGGED))
                    chunk.setBlockState(p,cell.state(),false);
                else chunk.setBlockState(p,state,false);
            }
        }
    }

    private static void light(SmpRoutes.Site site,ChunkAccess chunk) {
        var edge=boarding(site);
        var occupied=new java.util.HashSet<BlockPos>();
        var timber=new ArrayList<BlockPos>();
        for(var cell:site.model().cells()) {
            if(cell.state().isAir())continue;
            var pos=site.at(cell);
            occupied.add(pos);
            if(cell.state().is(net.minecraft.tags.BlockTags.LOGS)
                    || cell.state().is(net.minecraft.tags.BlockTags.PLANKS))timber.add(pos);
        }
        var order=java.util.Comparator.comparingInt((BlockPos p)->p.distManhattan(edge))
                .thenComparingInt(BlockPos::getY).thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ);
        for(int side:new int[]{-1,1}) {
            var beam=timber.stream().filter(p->p.getY()>=67 && (p.getZ()-edge.getZ())*side>0
                    && p.distManhattan(edge)<=22 && !occupied.contains(p.below())
                    && !occupied.contains(p.below(2)) && !occupied.contains(p.below(3))).min(order).orElse(null);
            boolean hanging=beam!=null;
            if(!hanging) {
                beam=timber.stream().filter(p->p.getY()>=64 && (p.getZ()-edge.getZ())*side>0
                        && p.distManhattan(edge)<=16 && !occupied.contains(p.above())
                        && !occupied.contains(p.above(2))).min(order).orElse(null);
            }
            if(beam==null || !chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(beam)))continue;
            var lamp=hanging?beam.below():beam.above();
            var facing=hanging?net.minecraft.core.Direction.DOWN:net.minecraft.core.Direction.UP;
            if(chunk.getBlockState(beam).isFaceSturdy(chunk,beam,facing) && chunk.getBlockState(lamp).isAir()) {
                chunk.setBlockState(lamp,Blocks.LANTERN.defaultBlockState()
                        .setValue(BlockStateProperties.HANGING,hanging),false);
            }
        }
    }

    static BlockPos boarding(SmpRoutes.Site site) {
        if(!site.name().startsWith("ilha_dos_peixes_cabana_"))return rung(site);
        return java.util.Arrays.stream(site.model().cells())
                .filter(c->c.y()==0 && c.state().is(Blocks.SPRUCE_STAIRS))
                .map(site::at).min(java.util.Comparator.comparingInt(p->site.turn()==3?p.getX():-p.getX()))
                .orElseThrow();
    }

    private static BlockPos rung(SmpRoutes.Site site) {
        return java.util.Arrays.stream(site.model().cells()).filter(c->c.state().is(Blocks.LADDER))
                .map(site::at).min(java.util.Comparator.<BlockPos>comparingInt(BlockPos::getY)
                        .thenComparingInt(BlockPos::getZ)).orElseThrow();
    }

    // The lamps mark the inland edge of the boat lane on the open-water side.
    static void mark(List<SmpRoutes.Site> sites,ChunkAccess chunk) {
        if(sites.size()<2 || SmpFishWalkways.draw(sites,chunk))return;
        if(sites.stream().allMatch(s->Math.abs(s.x()-chunk.getPos().getMiddleBlockX())>96
                || Math.abs(s.z()-chunk.getPos().getMiddleBlockZ())>96))return;
        var a=rung(sites.getFirst());
        var b=rung(sites.get(1));
        int left=Math.min(a.getX(),b.getX())+2,right=Math.max(a.getX(),b.getX())-2;
        int z=Math.max(a.getZ(),b.getZ())+7;
        int spans=Math.max(1,(right-left+7)/8);
        for(int i=0;i<=spans;i++) {
            int target=left+(right-left)*i/spans;
            if((target>>4)!=chunk.getPos().x || (z>>4)!=chunk.getPos().z)continue;
            for(int shift:new int[]{0,-1,1,-2,2}) {
                int x=target+shift;
                var p=new BlockPos(x,63,z);
                if(!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(p))
                        || !chunk.getBlockState(p).isAir() || !chunk.getBlockState(p.above()).isAir())continue;
                int y=62;
                while(y>=36 && chunk.getBlockState(new BlockPos(x,y,z)).is(Blocks.WATER))y--;
                if(y==62 || y<36 || !chunk.getBlockState(new BlockPos(x,y,z)).isFaceSturdy(chunk,
                        new BlockPos(x,y,z),net.minecraft.core.Direction.UP))continue;
                for(int h=y+1;h<=63;h++)
                    chunk.setBlockState(new BlockPos(x,h,z),Blocks.DARK_OAK_LOG.defaultBlockState(),false);
                chunk.setBlockState(p.above(),Blocks.LANTERN.defaultBlockState(),false);
                break;
            }
        }
    }

    static BlockPos landing(SmpRoutes.Site site) {
        var a=rung(site);
        return new BlockPos(a.getX()+Integer.signum(a.getX()-site.x())*5,63,a.getZ()+12);
    }
}
