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
        if(part>=8) {
            var roof=net.minecraft.world.phys.shapes.Shapes.empty();
            for(int inset=0;inset<16;inset+=4) {
                double left=east?0:inset, right=east?16-inset:16;
                double front=south?0:inset, back=south?16-inset:16;
                roof=net.minecraft.world.phys.shapes.Shapes.or(roof,
                        box(left,inset,front,right,inset+4,back));
            }
            return roof;
        }
        return box(east?10:2,0,south?10:2,east?14:6,16,south?14:6);
    }

    private static boolean canOccupy(BlockState state, boolean allowGrass) {
        if(state.isAir())return true;
        if(!allowGrass)return false;
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)
                || id.equals("regions_unexplored:grass_sprouts") || id.equals("biomesoplenty:barley");
    }

    private static boolean place(ChunkAccess chunk,BlockPos start,boolean grass) {
        for(int x=0;x<2;x++)for(int z=0;z<2;z++)
            for(int y=0;y<3;y++)
                if(!canOccupy(chunk.getBlockState(start.offset(x,y,z)),grass && y<2))return false;
        for(int q=0;q<4;q++)for(int y=0;y<3;y++)
            chunk.setBlockState(start.offset(q==1 || q==2?1:0,y,q>=2?1:0),
                    NEST.get().defaultBlockState().setValue(PART,4*y+q),false);
        if(!System.getProperty("tpirateswg.islandsQa","").isBlank())
            com.mojang.logging.LogUtils.getLogger().info("SMP pasture nest ilha_do_ovo {}",start);
        return true;
    }

    static void pasture(ChunkAccess chunk,long salt,int towardCoop) {
        var cp=chunk.getPos();
        int offset=Math.floorMod(salt^cp.toLong(),225);
        for(int pass=0;pass<3;pass++)for(int n=0;n<225;n++) {
            int t=(offset+n*41)%225;
            int x=cp.getMinBlockX()+t%15,z=cp.getMinBlockZ()+t/15;
            int h=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z);
            int limit=Math.max(64,h-2);
            if(pass==2)while(h>limit && canOccupy(chunk.getBlockState(new BlockPos(x,h,z)),true))h--;
            if(h<64 || h+3>=chunk.getMaxBuildHeight())continue;
            var ground=new BlockPos(x,h,z);
            if(chunk.getBlockState(ground).is(Blocks.GRASS_BLOCK)
                    && chunk.getBlockState(ground.east()).is(Blocks.GRASS_BLOCK)
                    && chunk.getBlockState(ground.south()).is(Blocks.GRASS_BLOCK)
                    && chunk.getBlockState(ground.south().east()).is(Blocks.GRASS_BLOCK)
                    && (pass==0 ? meadowAccess(chunk,ground,towardCoop) : reachable(chunk,ground))
                    && place(chunk,ground.above(),pass==2)) {
                lamp(chunk,ground,towardCoop);
                return;
            }
        }
        com.mojang.logging.LogUtils.getLogger().warn("SMP missing pasture nest ilha_do_ovo {}",cp);
    }

    private static boolean meadowAccess(ChunkAccess chunk,BlockPos ground,int towardCoop) {
        var cp=chunk.getPos();
        for(int side=0;side<=1;side++) {
            int startZ=towardCoop>0?1:0;
            int lastY=ground.getY();
            boolean clear=true;
            for(int step=1;step<=4;step++) {
                var point=ground.offset(side,0,startZ+towardCoop*step);
                if(!cp.equals(new net.minecraft.world.level.ChunkPos(point))) {
                    clear=step>1;
                    break;
                }
                int y=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,point.getX(),point.getZ());
                var floor=point.atY(y);
                if(Math.abs(y-lastY)>1 || !chunk.getBlockState(floor).is(Blocks.GRASS_BLOCK)
                        || !chunk.getBlockState(floor.above()).isAir()) {
                    clear=false;
                    break;
                }
                lastY=y;
            }
            if(clear)return true;
        }
        return false;
    }

    private static void lamp(ChunkAccess chunk,BlockPos ground,int towardCoop) {
        var cp=chunk.getPos();
        int end=towardCoop>0?1:0;
        for(int side:new int[]{-2,3,-1,2}) {
            var base=ground.offset(side,0,end);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(base)))continue;
            if(!chunk.getBlockState(base).is(Blocks.GRASS_BLOCK) || !chunk.getBlockState(base.above()).isAir()
                    || !chunk.getBlockState(base.above(2)).isAir() || !chunk.getBlockState(base.above(3)).isAir())continue;
            chunk.setBlockState(base.above(),Blocks.SPRUCE_FENCE.defaultBlockState(),false);
            chunk.setBlockState(base.above(2),Blocks.LANTERN.defaultBlockState(),false);
            return;
        }
    }

    private static boolean reachable(ChunkAccess chunk,BlockPos ground) {
        for(int x=-1;x<=2;x++)for(int z=-1;z<=2;z++) {
            if((x==-1 || x==2)==(z==-1 || z==2))continue;
            var edge=ground.offset(x,0,z);
            if(!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(edge)))continue;
            for(int step=-1;step<=1;step++) {
                var floor=edge.offset(0,step,0);
                if(chunk.getBlockState(floor).is(Blocks.GRASS_BLOCK)
                        && canOccupy(chunk.getBlockState(floor.above()),true)
                        && canOccupy(chunk.getBlockState(floor.above(2)),true))return true;
            }
        }
        return false;
    }
}
