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

    static List<SmpClearings.Site> plan(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                        LevelHeightAccessor level,RandomState random) {
        var heights=new SmpRouteHeights(gen,level,random);
        var chosen=new ArrayList<SmpClearings.Site>();
        var rng=new SplittableRandom(island.salt());
        double bearing=rng.nextDouble(2*Math.PI);
        for(String name:List.of("coop",SECOND,"picnic")) {
            int turn=rng.nextInt(4);
            var m=model(name,turn);
            if(m==null)continue;
            double direction=bearing+(name.equals(SECOND)?Math.PI:name.equals("picnic")?Math.PI/2:0);
            SmpClearings.Site best=null;
            int rise=2;
            for(int n=0;n<160;n++) {
                double angle=direction+rng.nextDouble(-.78,.78);
                double r=island.radius()*(name.equals("picnic")?rng.nextDouble(.04,.19):rng.nextDouble(.23,.51));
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
