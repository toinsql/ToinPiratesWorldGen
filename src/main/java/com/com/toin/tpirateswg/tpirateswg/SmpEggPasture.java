package com.com.toin.tpirateswg.tpirateswg;

import java.io.IOException;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.RandomState;
import net.neoforged.fml.loading.FMLPaths;

/** The two pens use different CTOV designs. The picnic belongs between their meadows. */
final class SmpEggPasture {
    static final String SECOND="ilha_do_ovo_alpine";
    private static final class Alpine {
        static final List<SmpModels.Model> ROTATIONS=read();
    }

    private static List<SmpModels.Model> read() {
        var path=FMLPaths.CONFIGDIR.get().resolve("tpirateswg/smp-structures/ilhas/ct-overhaul-village.zip");
        try(var zip=new ZipFile(path.toFile())) {
            var member=zip.getEntry("data/ctov/structure/village/mountain_alpine/jobsite/chicken_coop.nbt");
            if(member==null)throw new IOException("Missing mountain_alpine coop");
            try(var in=zip.getInputStream(member)) {
                var data=NbtIo.readCompressed(in,NbtAccounter.create(2L<<20));
                var palette=data.getList("palette",Tag.TAG_COMPOUND);
                var cells=new ArrayList<SmpModels.Cell>();
                for(var entry:data.getList("blocks",Tag.TAG_COMPOUND)) {
                    var b=(CompoundTag)entry;
                    var raw=palette.getCompound(b.getInt("state"));
                    var xyz=b.getList("pos",Tag.TAG_INT);
                    if(raw.getString("Name").equals("minecraft:air"))continue;
                    var state=switch(raw.getString("Name")) {
                        case "incubation:hay_nest" -> Blocks.HAY_BLOCK.defaultBlockState();
                        case "minecraft:jigsaw" -> xyz.getInt(1)==0
                                ? Blocks.GRASS_BLOCK.defaultBlockState():Blocks.DARK_OAK_FENCE_GATE.defaultBlockState();
                        default -> NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),raw);
                    };
                    if(state.isAir() || state.hasBlockEntity())throw new IOException("Invalid coop state "+state);
                    cells.add(new SmpModels.Cell(xyz.getInt(0),xyz.getInt(1),xyz.getInt(2),state));
                }
                if(cells.size()!=244)throw new IOException("Changed coop layout");
                var a=new SmpModels.Model(10,10,cells.toArray(SmpModels.Cell[]::new));
                var b=a.clockwise();
                var c=b.clockwise();
                return List.of(a,b,c,c.clockwise());
            }
        } catch(IOException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Missing private CTOV pasture",ex);
            return List.of();
        }
    }

    static SmpModels.Model model(String name,int turn) {
        if(!SECOND.equals(name))return SmpModels.coastal(name,turn);
        return Alpine.ROTATIONS.isEmpty()?null:Alpine.ROTATIONS.get(turn);
    }

    private static double meadow(NaturalIslands.Island island,int x,int z) {
        return NaturalIslands.noise(island.salt()^227L,x/85.,z/85.)
                +.36*NaturalIslands.noise(island.salt()^511L,x/31.,z/31.);
    }

    static boolean green(NaturalIslands.Island island,int x,int z) {
        return meadow(island,x,z)<.22;
    }

    static void grove(net.minecraft.world.level.WorldGenLevel level,NaturalChunkGenerator gen,
                      net.minecraft.world.level.chunk.ChunkAccess chunk,NaturalIslands.Island island) {
        var cp=chunk.getPos();
        int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
        if(island.interior(x,z)<32 || meadow(island,x,z)>-.16)return;
        var random=new net.minecraft.world.level.levelgen.XoroshiroRandomSource(island.salt()^cp.toLong());
        var trees=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE);
        for(int n=0;n<3;n++) {
            int u=x-4+random.nextInt(8),v=z-4+random.nextInt(8);
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,u,v);
            int a=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,u+2,v);
            int b=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,u,v+2);
            if(Math.abs(a-y)>2 || Math.abs(b-y)>2)continue;
            var soil=new net.minecraft.core.BlockPos(u,y,v);
            if(y<64 || !chunk.getBlockState(soil).is(Blocks.GRASS_BLOCK))continue;
            var key=random.nextInt(4)==0?net.minecraft.data.worldgen.features.TreeFeatures.BIRCH
                    :net.minecraft.data.worldgen.features.TreeFeatures.OAK;
            trees.getHolderOrThrow(key).value().place(level,gen,random,soil.above());
        }
    }

    static void illuminate(net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var cp=chunk.getPos();
        int lit=0;
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX() && lit<3;x++)
            for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ() && lit<3;z++) {
                int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z);
                var p=new net.minecraft.core.BlockPos(x,y,z);
                var b=chunk.getBlockState(p);
                if(!(b.is(Blocks.OAK_FENCE) || b.is(Blocks.DARK_OAK_FENCE)))continue;
                if(!chunk.getBlockState(p.above()).isAir())continue;
                int links=0;
                for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    var next=p.relative(dir);
                    if(cp.equals(new ChunkPos(next)) && chunk.getBlockState(next).is(b.getBlock()))links++;
                }
                if(links==1 || links==2 && b.getValue(net.minecraft.world.level.block.FenceBlock.NORTH)
                        !=b.getValue(net.minecraft.world.level.block.FenceBlock.SOUTH)) {
                    chunk.setBlockState(p.above(),Blocks.LANTERN.defaultBlockState(),false);
                    lit++;
                }
            }
        lightEaves(chunk);
    }

    private static void lightEaves(net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var cp=chunk.getPos();
        var selected=new ArrayList<net.minecraft.core.BlockPos>();
        for(int x=cp.getMinBlockX()+1;x<cp.getMaxBlockX() && selected.size()<2;x++)
            for(int z=cp.getMinBlockZ()+1;z<cp.getMaxBlockZ() && selected.size()<2;z++) {
                int top=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z);
                for(int y=top;y>=top-5;y--) {
                    var beam=new net.minecraft.core.BlockPos(x,y,z);
                    var state=chunk.getBlockState(beam);
                    if(!(state.is(Blocks.SPRUCE_STAIRS) || state.is(Blocks.SPRUCE_SLAB)
                            || state.is(Blocks.DARK_OAK_SLAB) || state.is(Blocks.SPRUCE_PLANKS)))continue;
                    if(!state.isFaceSturdy(chunk,beam,net.minecraft.core.Direction.DOWN,
                            net.minecraft.world.level.block.SupportType.CENTER)
                            || !chunk.getBlockState(beam.below()).isAir()
                            || !chunk.getBlockState(beam.below(2)).isAir()
                            || !chunk.getBlockState(beam.below(3)).isAir()
                            || selected.stream().anyMatch(other->beam.distManhattan(other)<5))continue;
                    chunk.setBlockState(beam.below(),Blocks.LANTERN.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true),false);
                    selected.add(beam);
                    break;
                }
            }
    }

    static double meadowApproach(NaturalIslands.Island island,SmpRouteHeights terrain) {
        double best=Double.POSITIVE_INFINITY;
        double selected=0;
        double phase=new SplittableRandom(island.salt()).nextDouble(Math.PI*2);
        for(int n=0;n<72;n++) {
            double angle=phase+2*Math.PI*n/72;
            double dx=Math.cos(angle),dz=Math.sin(angle);
            int near=16,far=(int)island.radius()+100;
            while(far-near>1) {
                int r=(near+far)/2;
                if(island.interior(island.x()+(int)(dx*r),island.z()+(int)(dz*r))>4)near=r;
                else far=r;
            }
            int x=island.x()+(int)(dx*near),z=island.z()+(int)(dz*near);
            if(terrain.at(x+(int)(dx*12),z+(int)(dz*12))>63)continue;
            double cost=0;
            int last=63;
            for(int step=0;step<=44;step+=4) {
                int y=terrain.at(x-(int)(dx*step),z-(int)(dz*step));
                cost+=Math.max(0,Math.abs(y-last)-2)*4+Math.max(0,y-78);
                last=y;
            }
            if(cost<best) {
                best=cost;
                selected=angle;
            }
        }
        return selected;
    }

    static List<SmpClearings.Site> plan(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                        LevelHeightAccessor level,RandomState random) {
        var heights=new SmpRouteHeights(gen,level,random);
        var chosen=new ArrayList<SmpClearings.Site>();
        var rng=new SplittableRandom(island.salt());
        double bearing=meadowApproach(island,heights);
        for(String name:List.of("coop",SECOND,"picnic")) {
            int turn=rng.nextInt(4);
            var m=model(name,turn);
            if(m==null)continue;
            double direction=bearing+(name.equals(SECOND)?Math.PI:name.equals("picnic")?Math.PI/2:0);
            SmpClearings.Site best=null;
            int rise=2;
            for(int n=0;n<160;n++) {
                double angle=direction+rng.nextDouble(-.78,.78);
                double r=island.radius()*(name.equals("picnic")?rng.nextDouble(.04,.19)
                        :name.equals("coop")?rng.nextDouble(.58,.79):rng.nextDouble(.23,.51));
                int x=island.x()+(int)(r*Math.cos(angle)),z=island.z()+(int)(r*Math.sin(angle));
                var cp=new ChunkPos(x>>4,z>>4);
                if(island.interior(x,z)<32 || chosen.stream().anyMatch(s->s.chunk().getChessboardDistance(cp)<4))continue;
                int low=320, high=-64;
                for(int dx:new int[]{-m.width()/2,0,(m.width()-1)/2})
                    for(int dz:new int[]{-m.length()/2,0,(m.length()-1)/2}) {
                        int h=heights.at(cp.getMiddleBlockX()+dx,cp.getMiddleBlockZ()+dz);
                        low=Math.min(low,h);
                        high=Math.max(high,h);
                    }
                if(low<64 || high-low>=rise)continue;
                best=new SmpClearings.Site(name,cp,high,turn);
                rise=high-low;
                if(rise==0)break;
            }
            if(best!=null)chosen.add(best);
            else com.mojang.logging.LogUtils.getLogger().error("No egg meadow for {}",name);
        }
        return List.copyOf(chosen);
    }
}
