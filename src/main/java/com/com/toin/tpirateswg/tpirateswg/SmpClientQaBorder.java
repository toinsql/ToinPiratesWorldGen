package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.PistonEvent;

/** Fixtures suspended over the east sea, in the throwaway client world only. */
final class SmpClientQaBorder {
    private static SmpTransit.Destination ticket;
    private static boolean complete;

    static boolean poll(ServerLevel level) {
        if (complete) return true;
        var base = new BlockPos(390,180,0);
        if (!level.getServer().getWorldPath(LevelResource.ROOT).normalize().getFileName().toString().equals("qa-smp-naval"))
            throw new IllegalStateException("Expected isolated client world");
        if (ticket == null) ticket = new SmpTransit.Destination(level,base,1200);
        if (!ticket.timedOut() && !ticket.ready()) return false;
        try (var ignored=ticket) {
            if (ticket.timedOut()) throw new IllegalStateException("Pier fixture timeout");
            for (var pos:BlockPos.betweenClosed(base.offset(-1,-1,-4),base.offset(10,3,4)))
                if (!level.isEmptyBlock(pos)) throw new IllegalStateException("Occupied fixture "+pos);
            try {
                for (int offset : new int[]{0,6}) {
                    var end=base.east(offset);
                    boolean protectedSide=offset==0;
                    var row=end.north(3);
                    for (int i=1;i<=3;i++) level.setBlock(row.east(i),Blocks.STONE.defaultBlockState(),2);
                    checkMove(level,row.east(4),PistonEvent.PistonMoveType.EXTEND,protectedSide);
                    level.setBlock(row,Blocks.STONE.defaultBlockState(),2);
                    level.setBlock(row.east(),Blocks.AIR.defaultBlockState(),2);
                    checkMove(level,row.east(2),PistonEvent.PistonMoveType.RETRACT,protectedSide);
                    flow(level,end,protectedSide,Fluids.WATER);
                    flow(level,end,protectedSide,Fluids.LAVA);
                    level.setBlock(end.east(),Blocks.AIR.defaultBlockState(),2);
                    level.setBlock(end,Blocks.AIR.defaultBlockState(),2);
                    fire(level,end.south(3),protectedSide);
                    createBreaker(level,end.above(2),protectedSide);
                    interactions(level,end.above(2),protectedSide);
                }
                tpirateswg.LOGGER.warn("SMP border passed push pull flow fire and outside controls");
                tpirateswg.LOGGER.warn("SMP border passed lava, placement, axe, ignition, buckets, explosion and ordinary table controls");
                tpirateswg.LOGGER.warn("SMP Create breaker protected inside and broke outside");
                complete=true;
            } finally {
                for (var pos:BlockPos.betweenClosed(base.offset(-1,-1,-4),base.offset(10,3,4)))
                    if (!level.isEmptyBlock(pos)) level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
            }
        }
        return true;
    }

    private static void createBreaker(ServerLevel level, BlockPos pos, boolean protectedSide) {
        level.setBlock(pos,Blocks.STONE.defaultBlockState(),2);
        try {
            // Use the same overload as Create's drill without linking the optional mod in light QA.
            var helper=Class.forName("com.simibubi.create.foundation.utility.BlockHelper");
            var destroy=helper.getMethod("destroyBlock",Level.class,BlockPos.class,float.class,java.util.function.Consumer.class);
            var drops=new java.util.ArrayList<ItemStack>();
            destroy.invoke(null,level,pos,1f,(java.util.function.Consumer<ItemStack>) drops::add);
            if (protectedSide ? !level.getBlockState(pos).is(Blocks.STONE) || !drops.isEmpty() : !level.isEmptyBlock(pos))
                throw new IllegalStateException("Create breaker rule "+pos);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Create breaker",e);
        }
    }

    private static void checkMove(ServerLevel level, BlockPos pos, PistonEvent.PistonMoveType type, boolean expected) {
        var state=(type.isExtend?Blocks.PISTON:Blocks.STICKY_PISTON).defaultBlockState()
                .setValue(PistonBaseBlock.FACING,Direction.WEST).setValue(PistonBaseBlock.EXTENDED,!type.isExtend);
        level.setBlock(pos,state,2);
        var event=new PistonEvent.Pre(level,pos,Direction.WEST,type);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()!=expected)
            throw new IllegalStateException("Bad "+type+" at "+pos);
    }

    private static void flow(ServerLevel level, BlockPos end, boolean expected, FlowingFluid fluid) {
        var source=end.east();
        level.setBlock(end,Blocks.AIR.defaultBlockState(),2);
        for (var dir:new Direction[]{Direction.EAST,Direction.SOUTH,Direction.NORTH,Direction.DOWN})
            level.setBlock(source.relative(dir),Blocks.GLASS.defaultBlockState(),2);
        level.setBlock(end.below(),Blocks.GLASS.defaultBlockState(),2);
        level.setBlock(source,fluid.defaultFluidState().createLegacyBlock(),2);
        fluid.tick(level,source,level.getFluidState(source));
        if (level.getFluidState(end).isEmpty()!=expected) throw new IllegalStateException("Flow rule "+fluid+" "+end);
    }

    private static void interactions(ServerLevel level, BlockPos pos, boolean protectedSide) {
        var visitor=net.neoforged.neoforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(new java.util.UUID(2235,43),"PierVisitor"));
        visitor.setPos(pos.getX()+.5,pos.getY()+1,pos.getZ()+2.5);
        var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos.above()),Direction.UP,pos,false);
        var hand=InteractionHand.MAIN_HAND;
        level.setBlock(pos,Blocks.FLETCHING_TABLE.defaultBlockState(),2);
        visitor.setItemInHand(hand,ItemStack.EMPTY);
        visitor.gameMode.useItemOn(visitor,level,ItemStack.EMPTY,hand,hit);
        if (visitor.containerMenu!=visitor.inventoryMenu) throw new IllegalStateException("Unrelated market table "+pos);
        for (var item : new net.minecraft.world.item.Item[]{Items.COBBLESTONE,Items.IRON_AXE,Items.FLINT_AND_STEEL}) {
            level.setBlock(pos,Blocks.OAK_LOG.defaultBlockState(),2);
            level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
            var tool=new ItemStack(item);
            visitor.setItemInHand(hand,tool);
            visitor.gameMode.useItemOn(visitor,level,tool,hand,hit);
            boolean changed=item==Items.IRON_AXE ? level.getBlockState(pos).is(Blocks.STRIPPED_OAK_LOG)
                    : level.getBlockState(pos.above()).is(item==Items.COBBLESTONE?Blocks.COBBLESTONE:Blocks.FIRE);
            if (changed==protectedSide) throw new IllegalStateException("Bad interaction "+item+" at "+pos);
        }
        level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
        visitor.moveTo(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,0,90);
        for (var bucket : new net.minecraft.world.item.Item[]{Items.WATER_BUCKET,Items.BUCKET}) {
            boolean fill=bucket==Items.BUCKET;
            if (fill) level.setBlock(pos.above(),Blocks.WATER.defaultBlockState(),2);
            var tool=new ItemStack(bucket);
            visitor.setItemInHand(hand,tool);
            visitor.gameMode.useItem(visitor,level,tool,hand);
            boolean water=level.getFluidState(pos.above()).is(Fluids.WATER);
            if (water!=(fill==protectedSide)) throw new IllegalStateException("Bucket rule "+bucket+" "+pos);
        }
        visitor.setItemInHand(hand,ItemStack.EMPTY);
        level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
        level.setBlock(pos,Blocks.GLASS.defaultBlockState(),2);
        level.explode(null,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,1,Level.ExplosionInteraction.TNT);
        if (level.getBlockState(pos).is(Blocks.GLASS)!=protectedSide) throw new IllegalStateException("Blast rule "+pos);
    }

    private static void fire(ServerLevel level, BlockPos fuel, boolean expected) {
        var source=fuel.east();
        level.setBlock(fuel,Blocks.OAK_PLANKS.defaultBlockState(),2);
        level.setBlock(source.below(),Blocks.NETHERRACK.defaultBlockState(),2);
        level.setBlock(source,Blocks.FIRE.defaultBlockState(),2);
        var random=RandomSource.create(2235);
        for (int n=0;n<1000 && level.getBlockState(fuel).is(Blocks.OAK_PLANKS);n++)
            Blocks.FIRE.defaultBlockState().tick(level,source,random);
        if (level.getBlockState(fuel).is(Blocks.OAK_PLANKS)!=expected)
            throw new IllegalStateException("Burn rule "+fuel);
    }
}
