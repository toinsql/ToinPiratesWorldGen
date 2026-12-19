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
final class SmpCanopyNest extends Block {
    private static final IntegerProperty PART=IntegerProperty.create("part",0,7);
    static final DeferredRegister.Blocks REGISTER=DeferredRegister.createBlocks(tpirateswg.MODID);
    private static final java.util.function.Supplier<SmpCanopyNest> NEST=REGISTER.register("ilha_dos_papagaios_ninho",SmpCanopyNest::new);

    private SmpCanopyNest() {
        super(Properties.ofFullCopy(Blocks.SPRUCE_PLANKS).noOcclusion());
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(PART);
    }

    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context) {
        int part=state.getValue(PART);
        if(part<4)return box(0,0,0,16,12,16);
        int q=part%4;
        boolean east=q==1 || q==2, south=q>=2;
        if(q==3)return box(13,0,0,16,3,3);
        var side=box(0,0,0,16,15,3);
        var edge=box(13,0,0,16,15,16);
        return q==1?net.minecraft.world.phys.shapes.Shapes.or(side,edge):q==0?side:edge;
    }

    private static boolean place(ChunkAccess chunk,BlockPos start) {
        for(int x=0;x<2;x++)for(int z=0;z<2;z++)
            for(int y=0;y<2;y++)
                if(!chunk.getBlockState(start.offset(x,y,z)).isAir())return false;
        for(int q=0;q<4;q++)for(int y=0;y<2;y++)
            chunk.setBlockState(start.offset(q==1 || q==2?1:0,y,q>=2?1:0),
                    NEST.get().defaultBlockState().setValue(PART,4*y+q),false);
        return true;
    }

    private static boolean wood(BlockState state) {
        var path=BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.equals("jacaranda_log") || path.equals("jacaranda_wood");
    }

    static void canopy(ChunkAccess chunk,long salt) {
        var cp=chunk.getPos();
        if(new java.util.SplittableRandom(cp.toLong()^salt).nextInt(7)!=0)return;
        for(int x=cp.getMinBlockX()+1;x<cp.getMaxBlockX()-1;x++)
            for(int z=cp.getMinBlockZ()+1;z<cp.getMaxBlockZ()-1;z++) {
                int top=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z);
                for(int y=Math.min(top-1,chunk.getMaxBuildHeight()-3);y>=Math.max(68,top-14);y--) {
                    var p=new BlockPos(x,y,z);
                    if(!wood(chunk.getBlockState(p)))continue;
                    if(!wood(chunk.getBlockState(p.east())) && !wood(chunk.getBlockState(p.south()))
                            && !wood(chunk.getBlockState(p.west())) && !wood(chunk.getBlockState(p.north())))continue;
                    for(int dx=-1;dx<=0;dx++)for(int dz=-1;dz<=0;dz++) {
                        var base=p.offset(dx,0,dz);
                        boolean leaves=false;
                        for(var q:BlockPos.betweenClosed(base.above(),base.offset(1,Math.min(6,chunk.getMaxBuildHeight()-1-y),1)))
                            if(BuiltInRegistries.BLOCK.getKey(chunk.getBlockState(q).getBlock())
                                    .getPath().endsWith("jacaranda_leaves")) { leaves=true; break; }
                        if(leaves && place(chunk,base.above()))return;
                    }
                }
            }
    }
}
