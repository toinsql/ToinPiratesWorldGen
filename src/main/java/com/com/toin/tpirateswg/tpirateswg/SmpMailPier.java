package com.com.toin.tpirateswg.tpirateswg;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

/** The roof covers the sorting barrels. Original shore planks at x=0, water stairs at x=19. */
final class SmpMailPier {
    private static final SmpModels.Model PIER=load();

    private static SmpModels.Model load() {
        var path=FMLPaths.CONFIGDIR.get().resolve("tpirateswg/smp-structures/ilha_dos_correios_cais.nbt");
        if(!Files.isRegularFile(path)) {
            var mod=ModList.get().getModFileById("dungeons_arise");
            if(mod==null) {
                com.mojang.logging.LogUtils.getLogger().warn("Missing postal quay palette {}",path);
                return null;
            }
            path=mod.getFile().findResource("data","dungeons_arise","structure","fishing_hut","fishing_hut_main.nbt");
        }
        try {
            var tag=NbtIo.readCompressed(path,NbtAccounter.create(4L<<20));
            var palette=tag.getList("palette",Tag.TAG_COMPOUND);
            var cells=new ArrayList<SmpModels.Cell>();
            for(var entry:tag.getList("blocks",Tag.TAG_COMPOUND)) {
                var b=(CompoundTag)entry;
                var raw=palette.getCompound(b.getInt("state"));
                String name=raw.getString("Name");
                // Ignore the monster pool, all template air, inventories and source loot tables.
                if(name.equals("minecraft:jigsaw") || name.equals("minecraft:air"))continue;
                var state=NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),raw);
                if(state.isAir() || state.hasBlockEntity() && !state.is(Blocks.FURNACE)
                        && !state.is(Blocks.BARREL) && !state.is(Blocks.CAMPFIRE)
                        && !state.is(Blocks.POTTED_POPPY))throw new IOException("Unexpected block "+name);
                var xyz=b.getList("pos",Tag.TAG_INT);
                cells.add(new SmpModels.Cell(xyz.getInt(0),xyz.getInt(1),xyz.getInt(2),state));
            }
            if(cells.size()!=1056)throw new IOException("Changed quay model");
            return new SmpModels.Model(21,17,cells.toArray(SmpModels.Cell[]::new)).clockwise();
        } catch(IOException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Cannot read postal quay",ex);
            return null;
        }
    }

    static SmpRoutes.Site fit(SmpPathfinder.Point start,SmpRouteHeights heights,
                              java.util.function.ToIntBiFunction<Integer,Integer> seabed) {
        if(PIER==null)return null;
        int x=start.x(), z=start.z();
        // The bank shares the level of the two shore planks. Either is usable from the path.
        int bank=heights.at(x-1,z);
        if(bank>66)return null;
        int left=x+2-PIER.width()/2, north=z+1;
        int[] floor=new int[PIER.width()*PIER.length()];
        java.util.Arrays.fill(floor,Integer.MIN_VALUE);
        for(var cell:PIER.cells()) {
            int i=cell.z()*PIER.width()+cell.x();
            if(floor[i]==Integer.MIN_VALUE) {
                int y=heights.at(left+cell.x(),north+cell.z());
                floor[i]=y>63?y:seabed.applyAsInt(left+cell.x(),north+cell.z());
            }
            // Reject ground above the first occupied layer instead of importing a buried deck.
            if(floor[i]>=62+cell.y()+1)return null;
        }
        if(seabed.applyAsInt(x,z+22)>61 && seabed.applyAsInt(x-1,z+22)>61)return null;
        return new SmpRoutes.Site("ilha_dos_correios_cais",x+2,62,z+11,1,PIER);
    }

    static void draw(SmpRoutes.Site pier,ChunkAccess chunk) {
        if(pier==null)return;
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-pier.x())>16 || Math.abs(cp.getMiddleBlockZ()-pier.z())>18)return;
        var visible=new ArrayList<SmpModels.Cell>();
        for(var cell:PIER.cells()) {
            var state=cell.state();
            var wet=net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
            if(state.hasProperty(wet))state=state.setValue(wet,pier.y()+cell.y()<63);
            visible.add(new SmpModels.Cell(cell.x(),cell.y(),cell.z(),state));
        }
        var fitted=new SmpModels.Model(PIER.width(),PIER.length(),visible.toArray(SmpModels.Cell[]::new));
        new SmpRoutes.Site(pier.name(),pier.x(),pier.y(),pier.z(),pier.turn(),fitted).draw(chunk);
        for(var cell:PIER.cells()) {
            if(cell.y()!=0 || !cell.state().is(Blocks.SPRUCE_LOG))continue;
            var foot=pier.at(cell);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(foot)))continue;
            for(BlockPos p=foot.below();p.getY()>chunk.getMinBuildHeight();p=p.below()) {
                if(!chunk.getBlockState(p).is(Blocks.WATER))break;
                chunk.setBlockState(p,cell.state(),false);
            }
        }
    }
}
