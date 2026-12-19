package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Quadrants clockwise from NW. All support and air checks stay in the active chunk. */
final class SmpPastureNest extends Block {
    private static final IntegerProperty PART=IntegerProperty.create("part",0,11);
    static final DeferredRegister.Blocks REGISTER=DeferredRegister.createBlocks(tpirateswg.MODID);
    private static final java.util.function.Supplier<SmpPastureNest> NEST=REGISTER.register("ilha_do_ovo_ninho",SmpPastureNest::new);

    private SmpPastureNest() {
        super(Properties.ofFullCopy(Blocks.HAY_BLOCK).noOcclusion());
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(PART);
    }

    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context) {
        int part=state.getValue(PART);
        if(part<4)return box(0,0,0,16,12,16);
        int q=part%4;
        boolean east=q==1 || q==2, south=q>=2;
        if(part>=8)return box(0,0,0,16,12,16);
        return box(east?10:2,0,south?10:2,east?14:6,16,south?14:6);
    }

    private static boolean place(ChunkAccess chunk,BlockPos start,boolean grass) {
        for(int x=0;x<2;x++)for(int z=0;z<2;z++)
            for(int y=0;y<3;y++)
                {
                    var b=chunk.getBlockState(start.offset(x,y,z));
                    if(b.isAir())continue;
                    var path=BuiltInRegistries.BLOCK.getKey(b.getBlock()).toString();
                    if(!grass || y==2 || !(b.is(Blocks.SHORT_GRASS) || b.is(Blocks.TALL_GRASS)
                            || path.equals("regions_unexplored:grass_sprouts")
                            || path.equals("biomesoplenty:barley")))return false;
                }
        for(int q=0;q<4;q++)for(int y=0;y<3;y++)
            chunk.setBlockState(start.offset(q==1 || q==2?1:0,y,q>=2?1:0),
                    NEST.get().defaultBlockState().setValue(PART,4*y+q),false);
        return true;
    }

    static void pasture(ChunkAccess chunk,long salt) {
        var cp=chunk.getPos();
        int offset=Math.floorMod(salt^cp.toLong(),225);
        for(int pass=0;pass<2;pass++)for(int n=0;n<225;n++) {
            int t=(offset+n*41)%225;
            int x=cp.getMinBlockX()+t%15,z=cp.getMinBlockZ()+t/15;
            int h=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z);
            if(pass==1)while(h>64 && !chunk.getBlockState(new BlockPos(x,h,z)).is(Blocks.GRASS_BLOCK)
                    && h>chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-2)h--;
            if(h<64 || h+3>=chunk.getMaxBuildHeight())continue;
            var ground=new BlockPos(x,h,z);
            if(chunk.getBlockState(ground).is(Blocks.GRASS_BLOCK)
                    && chunk.getBlockState(ground.east()).is(Blocks.GRASS_BLOCK)
                    && chunk.getBlockState(ground.south()).is(Blocks.GRASS_BLOCK)
                    && chunk.getBlockState(ground.south().east()).is(Blocks.GRASS_BLOCK)
                    && place(chunk,ground.above(),pass==1))return;
        }
    }
}
