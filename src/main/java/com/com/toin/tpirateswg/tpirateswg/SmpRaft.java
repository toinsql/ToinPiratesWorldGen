package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelAssemblyHelper;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.phys.AABB;

// Loaded only when Sable is present. Run after login on the logical server, never during worldgen.
final class SmpRaft {
    static boolean aboard(ServerPlayer player) {
        return Sable.HELPER.getTrackingSubLevel(player) != null;
    }

    static void deliver(ServerPlayer player, SmpArrival state, IntFunction<BlockPos> berth) {
        if (state.pendingSlot(player.getUUID()) == null) return;
        var oar = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create_high_seas:oar_of_boat"));
        if (oar.isEmpty()) return;
        for (int attempt = 0; attempt < SmpArrival.BERTH_COUNT; attempt++) {
            var ship = assemble(player.serverLevel(), berth.apply(attempt), Blocks.SAND);
            if (ship == null) continue;
            // Claim before any inventory or naming callbacks can run.
            state.recordRaft(player.getUUID(), ship.getUniqueId());
            ship.setName("Jangada de " + player.getScoreboardName());
            var stack = new ItemStack(oar.get());
            if (!player.addItem(stack)) player.drop(stack, false);
            player.sendSystemMessage(Component.translatable("message.tpirateswg.raft.launch"));
            return;
        }
    }

    static void tryLaunch(ServerPlayer player, SmpArrival state, int slot) {
        var id = player.getUUID();
        if (!Integer.valueOf(slot).equals(state.launchSlot(id)) || !player.isShiftKeyDown()) return;
        var ship = Sable.HELPER.getTrackingSubLevel(player);
        if (!(ship instanceof ServerSubLevel raft) || raft.isRemoved() || !raft.getUniqueId().equals(state.raft(id))) return;
        var oar = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create_high_seas:oar_of_boat"));
        if (oar.isEmpty() || !player.isHolding(oar.get())) return;
        var pos = raft.logicalPose().position();
        var origin = BlockPos.containing(pos.x(), pos.y(), pos.z());
        for (int i = 0; i < SmpArrival.BERTH_COUNT; i++) {
            var target = SmpArrival.launchPoint(slot, i);
            if (!openWater(player.serverLevel(), target)) continue;
            try (var crossing = new SmpTransit.Crossing(raft, target.subtract(origin), 40)) {
                // Only launch when already loaded. No delayed jump after the owner steps off.
                if (crossing.launchNow(player)) {
                    state.launched(id);
                    var bearing = switch (slot % 4) {
                        case 0 -> "west";
                        case 1 -> "north";
                        case 2 -> "east";
                        default -> "south";
                    };
                    player.displayClientMessage(Component.translatable("message.tpirateswg.raft.launched"), true);
                    player.sendSystemMessage(Component.translatable("message.tpirateswg.raft.row",
                            Component.keybind("key.use"), Component.translatable("message.tpirateswg.bearing." + bearing)));
                    return;
                }
            }
        }
        player.displayClientMessage(Component.translatable("message.tpirateswg.raft.blocked"), true);
    }

    private static boolean openWater(ServerLevel level, BlockPos target) {
        for (var p : BlockPos.betweenClosed(target.offset(-2,-2,-3), target.offset(2,-1,3))) {
            if (level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) == null
                    || !level.getBlockState(p).is(Blocks.WATER)) return false;
        }
        return true;
    }

    static ServerSubLevel assemble(ServerLevel level, BlockPos center) {
        return assemble(level, center, Blocks.WATER);
    }

    private static ServerSubLevel assemble(ServerLevel level, BlockPos center, net.minecraft.world.level.block.Block support) {
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return null;
        var clearance = new AABB(center).inflate(1, 1, 2).expandTowards(0, 1, 0);
        if (container.queryIntersecting(new BoundingBox3d(clearance)).iterator().hasNext()
                || !level.getEntities(null, clearance).isEmpty()) return null;
        var deck = new ArrayList<BlockPos>(15);
        for (int x = -1; x <= 1; x++) for (int z = -2; z <= 2; z++) {
            var pos = center.offset(x, 0, z);
            if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null
                    || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above()) || !level.isEmptyBlock(pos.above(2))
                    || !level.getBlockState(pos.below()).is(support)) return null;
            deck.add(pos);
        }
        var log = Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        // The wrecked mast stays clear of the central boarding square. No sail.
        int hullSize = deck.size();
        if (support == Blocks.SAND) {
            deck.add(center.offset(0,1,2));
            deck.add(center.offset(0,2,2));
            deck.add(center.offset(-1,1,-2));
            deck.add(center.offset(1,1,-2));
        }
        int placed = 0;
        try {
            for (var pos : deck) {
                var state = placed < hullSize ? log : placed < hullSize + 2 ?
                        Blocks.JUNGLE_FENCE.defaultBlockState() : Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
                if (!level.setBlock(pos, state, 2)) return null;
                placed++;
            }
            return SubLevelAssemblyHelper.assembleBlocks(level, center, deck, BoundingBox3i.from(deck));
        } finally {
            for (int i = 0; i < placed; i++) {
                var pos = deck.get(i);
                var block = i < hullSize ? Blocks.STRIPPED_JUNGLE_LOG : i < hullSize + 2 ?
                        Blocks.JUNGLE_FENCE : Blocks.SPRUCE_TRAPDOOR;
                if (level.getBlockState(pos).is(block)) level.removeBlock(pos, false);
            }
        }
    }
}
