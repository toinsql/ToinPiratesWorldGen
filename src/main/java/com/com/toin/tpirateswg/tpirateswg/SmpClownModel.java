package com.com.toin.tpirateswg.tpirateswg;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.state.BlockState;

/** Occupied cells and anchors compiled by tools/ilha_dos_palhacos.py. */
final class SmpClownModel {
    record Cell(BlockPos point,BlockState state) {}
    record Model(List<Cell> cells,List<BlockPos> gates,BlockPos counter,BlockPos cache) {}

    private static final class Asset {
        static final Model MODEL=load();
    }

    static Model get() {return Asset.MODEL;}

    private static Model load() {
        var asset=SmpClownModel.class.getResourceAsStream("/data/tpirateswg/structure/ilha_dos_palhacos_pista.bin.gz");
        if(asset==null)throw new IllegalStateException("Missing Palhaços arena resource");
        try(var input=new DataInputStream(new GZIPInputStream(asset))) {
            if(input.readInt()!=0x50434c4e || input.readUnsignedShort()!=75
                    || input.readUnsignedShort()!=32 || input.readUnsignedShort()!=78)
                throw new IOException("Unexpected Palhaços dimensions");
            int size=input.readUnsignedShort();
            if(size<1 || size>256)throw new IOException("Unexpected Palhaços palette");
            var palette=new BlockState[size];
            for(int n=0;n<size;n++)palette[n]=state(input.readUTF());
            int entries=input.readInt();
            if(entries<1 || entries>75*32*78)throw new IOException("Unexpected Palhaços voxel count");
            var cells=new ArrayList<Cell>(entries);
            for(int n=0;n<entries;n++)cells.add(new Cell(readPoint(input),palette[input.readUnsignedByte()]));
            int count=input.readUnsignedByte();
            if(count!=7)throw new IOException("Unexpected Palhaços gates");
            var gates=new ArrayList<BlockPos>(count);
            for(int n=0;n<count;n++)gates.add(readPoint(input));
            var counter=readPoint(input);
            var cache=readPoint(input);
            if(input.read()!=-1)throw new IOException("Unexpected data after Palhaços anchors");
            return new Model(List.copyOf(cells),List.copyOf(gates),counter,cache);
        } catch(IOException ex) {
            throw new IllegalStateException("Cannot load Palhaços arena",ex);
        }
    }

    private static BlockPos readPoint(DataInputStream input) throws IOException {
        return new BlockPos(input.readByte(),input.readByte(),input.readByte());
    }

    private static BlockState state(String encoded) throws IOException {
        var segments=encoded.split(";",2);
        var tag=new CompoundTag();
        tag.putString("Name","minecraft:"+segments[0]);
        if(segments.length==2) {
            var properties=new CompoundTag();
            for(var pair:segments[1].split(",")) {
                var value=pair.split("=",2);
                properties.putString(value[0],value[1]);
            }
            tag.put("Properties",properties);
        }
        var state=NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),tag);
        if(state.isAir())throw new IOException("Unknown Palhaços state "+encoded);
        return state;
    }
}
