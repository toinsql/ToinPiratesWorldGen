package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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

    private static Block optionalBlock(String id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(fallback);
    }

    private void tree() {
        Block obeseApple = optionalBlock("obese_crops:obese_apple", RED_STAINED_GLASS);
        Block obeseGoldenApple = optionalBlock("obese_crops:obese_golden_apple", GOLD_BLOCK);
        Block obeseCocoa = optionalBlock("obese_crops:obese_cocoa", ORANGE_STAINED_GLASS);
        Block appleFoliage = optionalBlock("obese_crops:obese_apple_foliage", AZALEA_LEAVES);
        Block goldenFoliage = optionalBlock("obese_crops:obese_golden_apple_foliage", FLOWERING_AZALEA_LEAVES);
        Block floweringLeaves = optionalBlock("obese_crops:flowering_oak_leaves_with_flowers", FLOWERING_AZALEA_LEAVES);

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
            for (int y=low;y<=high;y++) {
                Block canopy = y < low + 4 && r < 65 ? DARK_OAK_LOG
                        : ((x + z + y) % 9 == 0 ? floweringLeaves : AZALEA_LEAVES);
                put(x,y,z,canopy);
            }
            // Hang giant Obese Crops fruits directly from branches under the colossal canopy.
            if (r >= 24 && r <= lobe - 6 && Math.floorMod(x, 7) == 0 && Math.floorMod(z, 7) == 0) {
                int h = Math.abs(x * 31 + z * 17);
                int drop = 4 + (h % 9);
                int fruitY = low - drop;
                for (int y = fruitY + 2; y <= low; y++) put(x, y, z, OAK_FENCE);
                boolean golden = (h % 5) == 0;
                boolean cocoa = (h % 5) == 3;
                put(x, fruitY + 1, z, golden ? goldenFoliage : appleFoliage);
                put(x, fruitY, z, golden ? obeseGoldenApple : (cocoa ? obeseCocoa : obeseApple));
            }
            // Twelve monumental glowing fruit-lantern clusters ringed beneath the outer crown.
            for(int i=0;i<12;i++) {
                double a=i*Math.PI/6;
                int cx=(int)Math.round(65*Math.cos(a)), cz=(int)Math.round(65*Math.sin(a));
                double d=Math.hypot(x-cx,z-cz);
                if (d>5) continue;
                int mid=158+10*(i%3);
                if (d<1.2) for(int y=mid+2;y<=low;y++) put(x,y,z,DARK_OAK_LOG);
                if (x == cx && z == cz) {
                    put(x, mid + 1, z, i % 3 == 0 ? goldenFoliage : appleFoliage);
                    put(x, mid, z, i % 3 == 0 ? obeseGoldenApple : obeseApple);
                    put(x, mid - 1, z, SHROOMLIGHT);
                } else if (d <= 2.2) {
                    put(x, mid, z, i % 2 == 0 ? obeseGoldenApple : obeseApple);
                    put(x, mid + 1, z, i % 2 == 0 ? goldenFoliage : appleFoliage);
                }
            }
        }
    }

}
