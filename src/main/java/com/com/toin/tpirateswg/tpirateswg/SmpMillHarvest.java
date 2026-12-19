package com.com.toin.tpirateswg.tpirateswg;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;

/** Observes the actual Create inventories without a compile-time Create dependency. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpMillHarvest {
    private static final String PREFIX = "tpirateswg.mill.";
    private record Watch(String key, BlockPos pos, Object mill, int wheat, int flour, int credited) {}
    private static final Map<ServerPlayer, Watch> watches = new WeakHashMap<>();

    private static net.minecraft.nbt.CompoundTag progress(ServerPlayer player) {
        var root=player.getPersistentData();
        String id=net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG;
        if (!root.contains(id)) root.put(id,new net.minecraft.nbt.CompoundTag());
        return root.getCompound(id);
    }

    private static String key(ServerPlayer player, BlockPos pos) {
        if (player.isCreative() || player.isSpectator()
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return null;
        var source = generator.naturalBiomes();
        if (source.chart() == null || source.chart().atlas.version()!=2) return null;
        var island = source.layout().cellAt(pos.getX(), pos.getZ());
        if (!island.occupied() || !source.chart().definition(island).id().equals("ilha_dos_moinhos")
                || island.interior(pos.getX(), pos.getZ()) < 0) return null;
        return PREFIX + Long.toHexString(island.salt());
    }
    private static String block(ServerPlayer p, BlockPos pos) {
        return BuiltInRegistries.BLOCK.getKey(p.serverLevel().getBlockState(pos).getBlock()).toString();
    }
    private static boolean workshop(ServerPlayer p, BlockPos pos) {
        if (!block(p, pos).equals("create:millstone") || !block(p, pos.below()).equals("create:gearbox")) return false;
        for (var d : Direction.Plane.HORIZONTAL) {
            var next = pos.relative(d);
            if (p.serverLevel().hasChunkAt(next) && block(p, next).equals("create:hand_crank") && block(p, next.below()).equals("create:gearbox")) return true;
        }
        return false;
    }
    private static boolean service(ServerPlayer p, BlockPos pos) {
        if (!p.serverLevel().getBlockState(pos).is(Blocks.COMPOSTER)) return false;
        int farm = 0; boolean water = false;
        for (var d : Direction.Plane.HORIZONTAL) {
            var n = pos.relative(d);
            if(!p.serverLevel().hasChunkAt(n)) return false;
            if (p.serverLevel().getBlockState(n).is(Blocks.FARMLAND) || p.serverLevel().getBlockState(n.below()).is(Blocks.FARMLAND)) farm++;
            if (p.serverLevel().getFluidState(n).is(net.minecraft.tags.FluidTags.WATER) || p.serverLevel().getFluidState(n.below()).is(net.minecraft.tags.FluidTags.WATER)) water = true;
        }
        return farm >= 2 && water;
    }
    private static int count(IItemHandler inv, String id) {
        int n = 0;
        for (int i = 0; i < inv.getSlots(); i++) {
            var stack = inv.getStackInSlot(i);
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(id)) n += stack.getCount();
        }
        return n;
    }
    private static IItemHandler inventory(Object mill, String name) throws ReflectiveOperationException {
        return (IItemHandler) mill.getClass().getField(name).get(mill);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = false)
    static void harvest(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !event.getState().is(Blocks.WHEAT)
                || !(event.getState().getBlock() instanceof CropBlock crop) || !crop.isMaxAge(event.getState())) return;
        var key = key(player, event.getPos());
        if (key == null || progress(player).getBoolean(key + ".done")) return;
        progress(player).putBoolean(key + ".harvest", true);
        player.displayClientMessage(Component.translatable("mill.tpirateswg.harvest"), true);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = false)
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND) return;
        var pos = event.getPos(); var key = key(player, pos);
        if (key == null || progress(player).getBoolean(key + ".done") || !progress(player).getBoolean(key + ".harvest")) return;
        if (workshop(player, pos)) {
            var mill = player.serverLevel().getBlockEntity(pos);
            if (mill == null || !mill.getClass().getName().equals("com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity")) return;
            try {
                var current=watches.get(player);
                if (watches.entrySet().stream().anyMatch(e->e.getKey()!=player && e.getValue().mill()==mill)) {
                    event.setCancellationResult(InteractionResult.FAIL);
                    event.setCanceled(true);
                    player.displayClientMessage(Component.translatable("mill.tpirateswg.busy"),true);
                    return;
                }
                if(progress(player).getInt(key+".flour")>=4)return;
                if(event.getItemStack().is(Items.WHEAT)) {
                    var input=inventory(mill,"inputInv");
                    var output=inventory(mill,"outputInv");
                    int amount=Math.min(event.getItemStack().getCount(),8);
                    var rest=input.insertItem(0,event.getItemStack().copyWithCount(amount),false);
                    int added=amount-rest.getCount();
                    if(added>0) {
                        event.getItemStack().shrink(added);
                        mill.setChanged();
                        int credit=current!=null && current.mill()==mill?current.credited():0;
                        watches.put(player,new Watch(key,pos.immutable(),mill,count(input,"minecraft:wheat"),
                                count(output,"create:wheat_flour"),credit));
                        player.displayClientMessage(Component.translatable("mill.tpirateswg.mill"),true);
                    }
                    event.setCancellationResult(InteractionResult.SUCCESS);
                    event.setCanceled(true);
                    return;
                }
                if (current!=null && current.mill()==mill && current.key().equals(key)) {
                    if (event.getItemStack().isEmpty() && current.credited()>0) {
                        var output=inventory(mill,"outputInv");
                        int remaining=Math.min(current.credited(),4-progress(player).getInt(key+".flour"));
                        int taken=0;
                        for(int slot=0;slot<output.getSlots() && taken<remaining;slot++) {
                            var flour=output.getStackInSlot(slot);
                            if(!BuiltInRegistries.ITEM.getKey(flour.getItem()).toString().equals("create:wheat_flour")) continue;
                            var extracted=output.extractItem(slot,remaining-taken,false);
                            taken+=extracted.getCount();
                            if(!player.addItem(extracted)) player.drop(extracted,false);
                        }
                        if(taken>0) {
                            var data=progress(player);
                            data.putInt(key+".flour",data.getInt(key+".flour")+taken);
                            mill.setChanged();
                            watches.put(player,new Watch(key,current.pos(),mill,current.wheat(),
                                    count(output,"create:wheat_flour"),current.credited()-taken));
                            event.setCancellationResult(InteractionResult.SUCCESS);
                            event.setCanceled(true);
                            player.displayClientMessage(Component.translatable("mill.tpirateswg.collected",data.getInt(key+".flour")),true);
                        }
                    }
                    return;
                }
                watches.put(player,new Watch(key,pos.immutable(),mill,count(inventory(mill,"inputInv"),"minecraft:wheat"),
                        count(inventory(mill,"outputInv"),"create:wheat_flour"),0));
                player.displayClientMessage(Component.translatable("mill.tpirateswg.mill"), true);
            } catch (ReflectiveOperationException | ClassCastException ignored) { watches.remove(player); }
            return;
        }
        if (!service(player, pos)) return;
        var data = progress(player);
        var stack = event.getItemStack();
        if (data.getInt(key + ".flour") < 4 || !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("create:wheat_flour") || stack.getCount() < 4) {
            player.displayClientMessage(Component.translatable("mill.tpirateswg.delivery"), true); return;
        }
        stack.shrink(4); data.putBoolean(key + ".done", true); watches.remove(player);
        var reward = new ItemStack(Items.EMERALD, 2);
        if (!player.addItem(reward)) player.drop(reward, false);
        player.sendSystemMessage(Component.translatable("mill.tpirateswg.reward"));
        event.setCancellationResult(InteractionResult.SUCCESS); event.setCanceled(true);
    }
    @SubscribeEvent
    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) watches.remove(player);
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var w = watches.get(player); if (w == null) return;
        if (!player.isAlive() || player.distanceToSqr(w.pos().getX()+.5, w.pos().getY()+.5, w.pos().getZ()+.5) > 64
                || !w.key().equals(key(player, w.pos())) || !player.serverLevel().hasChunkAt(w.pos())
                || player.serverLevel().getBlockEntity(w.pos()) != w.mill() || !workshop(player, w.pos())) { watches.remove(player); return; }
        try {
            int wheat = count(inventory(w.mill(), "inputInv"), "minecraft:wheat");
            int flour = count(inventory(w.mill(), "outputInv"), "create:wheat_flour");
            float speed = ((Number)w.mill().getClass().getMethod("getSpeed").invoke(w.mill())).floatValue();
            // Create 6.0.10 rolls one guaranteed flour and a bonus pair per wheat.
            int produced = speed != 0 && wheat < w.wheat() && flour > w.flour()
                    ? Math.min(3 * (w.wheat() - wheat), flour - w.flour()) : 0;
            int credited = w.credited() + produced;
            int removed = Math.min(credited, Math.max(0, w.flour()-flour));
            // Hoppers and other players never earn the observer a collection credit.
            watches.put(player, new Watch(w.key(), w.pos(), w.mill(), wheat, flour, credited-removed));
        } catch (ReflectiveOperationException | ClassCastException ex) { watches.remove(player); }
    }
}
