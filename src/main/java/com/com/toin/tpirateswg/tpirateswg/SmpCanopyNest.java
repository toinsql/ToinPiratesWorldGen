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

    static void canopy(ChunkAccess chunk,NaturalIslands.Island island,SmpRoutes.Site orchard) {
        var cp=chunk.getPos();
        int fromOrchard=orchard==null?128:Math.abs(cp.getMiddleBlockX()-orchard.x())+
                Math.abs(cp.getMiddleBlockZ()-orchard.z());
        if(fromOrchard<12)return;
        int rarity=fromOrchard<=72?7:42;
        if(new java.util.SplittableRandom(cp.toLong()^island.salt()).nextInt(rarity)!=0)return;
        for(int x=cp.getMinBlockX()+1;x+2<=cp.getMaxBlockX();x++)
            for(int z=cp.getMinBlockZ()+1;z+2<=cp.getMaxBlockZ();z++) {
                int top=68;
                for(int u=0;u<2;u++)for(int v=0;v<2;v++)
                    top=Math.max(top,chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x+u,z+v));
                for(int y=Math.min(top,chunk.getMaxBuildHeight()-3);y>=Math.max(68,top-14);y--) {
                    var base=new BlockPos(x,y,z);
                    if(!supported(chunk,base) || !visible(chunk,base.above()) || !inCrown(chunk,base))continue;
                    if(place(chunk,base.above())) {
                        if(!System.getProperty("tpirateswg.islandsQa","").isBlank())
                            com.mojang.logging.LogUtils.getLogger().info("SMP canopy nest ilha_dos_papagaios {}",base.above());
                        return;
                    }
                }
            }
    }

    private static boolean supported(ChunkAccess chunk,BlockPos base) {
        for(int x=0;x<2;x++)for(int z=0;z<2;z++) {
            var foot=base.offset(x,0,z);
            if(!wood(chunk.getBlockState(foot)))continue;
            // At least one log is directly under the basket and continues into
            // the branch. Its other end can lie beyond the basket's footprint.
            for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL)
                if(wood(chunk.getBlockState(foot.relative(side))))return true;
        }
        return false;
    }

    private static boolean inCrown(ChunkAccess chunk,BlockPos base) {
        int ceiling=Math.min(5,chunk.getMaxBuildHeight()-1-base.getY());
        for(var p:BlockPos.betweenClosed(base.offset(-1,0,-1),base.offset(2,ceiling,2))) {
            var block=chunk.getBlockState(p).getBlock();
            if(BuiltInRegistries.BLOCK.getKey(block).getPath().equals("jacaranda_leaves"))return true;
        }
        return false;
    }

    private static boolean visible(ChunkAccess chunk,BlockPos floor) {
        // The front corner is open to the west and south; at least one front must have a clear view.
        return open(chunk,floor.west().south()) || open(chunk,floor.south(2));
    }

    private static boolean open(ChunkAccess chunk,BlockPos p) {
        return chunk.getBlockState(p).isAir() && chunk.getBlockState(p.above()).isAir();
    }
}
