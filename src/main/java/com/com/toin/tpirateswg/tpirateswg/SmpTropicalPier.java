package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.io.IOException;
import java.util.ArrayList;
import java.util.function.ToIntBiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.fml.loading.FMLPaths;

/** Private CTOV village quay and sailboat, fitted to the last dry step of the resort trail. */
final class SmpTropicalPier {
    record Landing(SmpRoutes.Site pier,SmpRoutes.Site boat) {}

    private static final class Assets {
        static final SmpModels.Model[] MODELS=load();
    }

    private static SmpModels.Model[] load() {
        var path=FMLPaths.CONFIGDIR.get().resolve("tpirateswg/smp-structures/ilha_tropical_cais.nbt");
        try {
            var root=NbtIo.readCompressed(path,NbtAccounter.create(1<<20));
            return new SmpModels.Model[]{decode(root.getCompound("pier")),decode(root.getCompound("boat"))};
        } catch(IOException | IllegalArgumentException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Cannot load private Tropical quay",e);
            return new SmpModels.Model[0];
        }
    }

    private static SmpModels.Model decode(CompoundTag model) {
        var dimensions=model.getList("size",Tag.TAG_INT);
        var palette=model.getList("palette",Tag.TAG_COMPOUND);
        var cells=new ArrayList<SmpModels.Cell>();
        for(var entry:model.getList("blocks",Tag.TAG_COMPOUND)) {
            var block=(CompoundTag)entry;
            var state=NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),palette.getCompound(block.getInt("state")));
            if(state.hasBlockEntity())throw new IllegalArgumentException("Unexpected Tropical quay block entity");
            var at=block.getList("pos",Tag.TAG_INT);
            if(!state.isAir())cells.add(new SmpModels.Cell(at.getInt(0),at.getInt(1),at.getInt(2),state));
        }
        if(cells.isEmpty())throw new IllegalArgumentException("Empty Tropical quay");
        return new SmpModels.Model(dimensions.getInt(0),dimensions.getInt(2),cells.toArray(SmpModels.Cell[]::new));
    }

    static Landing fit(Point bank,SmpRouteHeights heights,ToIntBiFunction<Integer,Integer> bed) {
        var pier=fitQuay("ilha_tropical_trapiche",bank,heights,bed);
        if(pier==null)return null;
        for(int side:new int[]{1,-1}) {
            var boat=new SmpRoutes.Site("ilha_tropical_barco",bank.x()+side*7,62,bank.z()+7,0,Assets.MODELS[1]);
            if(onWater(boat,heights,bed,50))return new Landing(pier,boat);
        }
        return null;
    }

    static SmpRoutes.Site fitQuay(String name,Point bank,SmpRouteHeights heights,
                                  ToIntBiFunction<Integer,Integer> bed) {
        if(Assets.MODELS.length!=2 || heights.at(bank.x(),bank.z())>64)return null;
        var pier=new SmpRoutes.Site(name,bank.x(),62,bank.z()+3,0,Assets.MODELS[0]);
        return onWater(pier,heights,bed,57)?pier:null;
    }

    private static boolean onWater(SmpRoutes.Site piece,SmpRouteHeights heights,
                                   ToIntBiFunction<Integer,Integer> bed,int minimumBed) {
        for(var cell:piece.model().cells()) {
            var at=piece.at(cell);
            int top=heights.at(at.getX(),at.getZ());
            int bottom=bed.applyAsInt(at.getX(),at.getZ());
            if(top>63 || bottom<minimumBed || bottom>=at.getY())return false;
        }
        return true;
    }

    static void draw(Landing landing,ChunkAccess chunk) {
        if(landing==null)return;
        drawQuay(landing.pier(),chunk);
        landing.boat().draw(chunk);
    }

    static void drawQuay(SmpRoutes.Site pier,ChunkAccess chunk) {
        if(pier==null)return;
        pier.draw(chunk);
        var cp=chunk.getPos();
        for(var cell:pier.model().cells()) {
            if(cell.y()!=0 || !cell.state().is(Blocks.SPRUCE_LOG))continue;
            var at=pier.at(cell);
            if((at.getX()>>4)!=cp.x || (at.getZ()>>4)!=cp.z)continue;
            for(BlockPos foot=at.below();foot.getY()>=57;foot=foot.below()) {
                if(!chunk.getBlockState(foot).is(Blocks.WATER))break;
                chunk.setBlockState(foot,cell.state(),false);
            }
        }
    }
}
