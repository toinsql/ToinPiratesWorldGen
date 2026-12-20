package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.chunk.ChunkAccess;

import static net.minecraft.world.level.block.Blocks.*;

/** Deterministic local features. Each invocation writes only the active 16x16 footprint. */
final class SmpLandmarks {
    private final ChunkAccess chunk;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private final int left, north;

    private SmpLandmarks(ChunkAccess chunk, NaturalIslands.Island island) {
        this.chunk=chunk;
        left=chunk.getPos().getMinBlockX()-island.x();
        north=chunk.getPos().getMinBlockZ()-island.z();
    }

    static void decorate(NaturalBiomeSource src,ChunkAccess chunk) {
        var island=src.layout().cellAt(chunk.getPos().getMiddleBlockX(),chunk.getPos().getMiddleBlockZ());
        var feature=new SmpLandmarks(chunk,island);
        var district=SmpPorts.get(island.biomeIndex());
        var stand=district!=null && district.market()!=null ? null : SmpMarket.localCounter(island);
        if(stand!=null && chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(stand)))
            chunk.setBlockState(stand,FLETCHING_TABLE.defaultBlockState(),false);
        if(SmpPorts.get(island.biomeIndex())!=null) {
            if(src.chart().atlas.version()==2 && district.id().equals("ilha_do_farol")
                    && SmpLighthouseTower.available())return;
            boolean naturalCove=src.chart().atlas.version()==2 && district.id().equals("ilha_pirata");
            SmpSalmoura.decorate(chunk,island,naturalCove);
            if(stand!=null && chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(stand)))
                chunk.setBlockState(stand,FLETCHING_TABLE.defaultBlockState(),false);
            return;
        }
        switch (island.biomeIndex()) {
            case SmpTerrain.TINY -> feature.put(0,63,0,GRASS_BLOCK);
            case SmpTerrain.BEACH -> SmpBeach.decorate(src, chunk, island);
            case SmpTerrain.FIELDS -> SmpFields.decorate(chunk, island);
            case SmpTerrain.ARCHERY, SmpTerrain.GUITAR, SmpTerrain.ROSES, SmpTerrain.MEADOW, SmpTerrain.EGG, SmpTerrain.RESORT, SmpTerrain.BIRDS, SmpTerrain.BAMBOO,
                    SmpTerrain.MAPLES, SmpTerrain.MUSIC, SmpTerrain.CHEESE, SmpTerrain.COCONUT ->
                    SmpSalmoura.decorate(chunk,island);
            case SmpTerrain.HUB -> src.chart().town().decorate(chunk);
            case SmpTerrain.TREE -> feature.tree();
        }
    }

    private void put(int x,int y,int z,Block block) {
        if (x<left || x>=left+16 || z<north || z>=north+16) return;
        var state=block.defaultBlockState();
        if (block instanceof LeavesBlock) state=state.setValue(LeavesBlock.PERSISTENT,true);
        chunk.setBlockState(pos.set(chunk.getPos().getBlockX(x-left),y,chunk.getPos().getBlockZ(z-north)),state,false);
    }

    private void tree() {
        for(int x=left;x<left+16;x++) for(int z=north;z<north+16;z++) {
            double r=Math.hypot(x,z), angle=Math.atan2(z,x);
            if (r>108) continue;
            double n=NaturalIslands.noise(283,x/11.,z/11.);
            for (int y=75;y<199;y++) {
                double width=15+Math.max(0,99-y)*.75+Math.max(0,y-163)*.7+3*Math.cos(8*angle)+2*n;
                if (r<width && r>10 && !(Math.abs(x)<4 && z>0 && y<86)) put(x,y,z,DARK_OAK_LOG);
            }
            if (r<10 && r>7 && Math.abs(x)>2 && Math.abs(z)>2)
                put(x,76+(int)((angle+Math.PI)*2),z,SHROOMLIGHT);
            double lobe=90+10*Math.cos(9*angle)+7*n;
            if (r>lobe) continue;
            int low=(int)(182+r*.26+7*n);
            int high=(int)(205+42*Math.sqrt(1-r*r/(lobe*lobe))+6*n);
            for (int y=low;y<=high;y++) put(x,y,z,y<low+4 && r<65?DARK_OAK_LOG:AZALEA_LEAVES);
            for(int i=0;i<12;i++) {
                double a=i*Math.PI/6;
                double d=Math.hypot(x-Math.round(65*Math.cos(a)),z-Math.round(65*Math.sin(a)));
                if (d>7) continue;
                int mid=151+13*(i%3);
                if (d<1.5) for(int y=mid;y<=low;y++) put(x,y,z,OAK_LOG);
                int dy=(int)Math.sqrt(49-d*d);
                for(int y=mid-dy;y<=mid+dy;y++)
                    put(x,y,z,d<4?SHROOMLIGHT:i%2==0?ORANGE_STAINED_GLASS:RED_STAINED_GLASS);
            }
        }
    }

}
