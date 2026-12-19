package com.com.toin.tpirateswg.tpirateswg;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Optional field activities on Salmoura's repeated habitats. No extra spawns. */
final class SmpFieldTrips {
    private record Ride(long salt, BlockPos start, int last) {}
    private static final Map<ServerPlayer,Ride> rides=new WeakHashMap<>();

    static void visit(ServerPlayer player,NaturalIslands.Island site,SmpPorts region) {
        var pos=player.blockPosition();
        if(player.isCreative() || pos.getY()<62 || site.interior(pos.getX(),pos.getZ())<12)return;
        var level=player.serverLevel();
        var data=player.getPersistentData();
        var key="tpirateswg.trip."+region.id()+"."+Long.toHexString(site.salt());
        if(data.getBoolean(key))return;
        var hand=player.getMainHandItem();
        var nearby=player.getBoundingBox().inflate(9,5,9);
        ItemStack reward=switch(region.theme()) {
            case "clover" -> {
                if(!(player.getVehicle() instanceof AbstractHorse mount) || !mount.isTamed()) {
                    rides.remove(player);
                    yield ItemStack.EMPTY;
                }
                var ride=rides.get(player);
                if(ride==null || ride.salt!=site.salt() || player.tickCount-ride.last!=20) {
                    rides.put(player,new Ride(site.salt(),pos,player.tickCount));
                    yield ItemStack.EMPTY;
                }
                rides.put(player,new Ride(site.salt(),ride.start,player.tickCount));
                int distance=(int)Math.sqrt(ride.start.distSqr(pos));
                if(distance<96) {
                    player.displayClientMessage(Component.translatable("trip.tpirateswg.ride",distance),true);
                    yield ItemStack.EMPTY;
                }
                rides.remove(player);
                yield new ItemStack(Items.GOLDEN_CARROT,4);
            }
            case "lavender" -> {
                var flower=BuiltInRegistries.ITEM.getKey(hand.getItem()).toString();
                if(!flower.equals("biomesoplenty:lavender") && !flower.equals("biomesoplenty:tall_lavender"))
                    yield ItemStack.EMPTY;
                yield level.getEntitiesOfClass(Bee.class,nearby,b->b.hasNectar() && player.hasLineOfSight(b)).isEmpty()
                        ?ItemStack.EMPTY:new ItemStack(Items.HONEYCOMB,3);
            }
            case "rose" -> {
                var flower=BuiltInRegistries.ITEM.getKey(hand.getItem()).toString();
                var other=BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()).toString();
                boolean bouquet=(blue(flower) && red(other)) || (blue(other) && red(flower));
                yield bouquet?new ItemStack(Items.FLOWER_BANNER_PATTERN):ItemStack.EMPTY;
            }
            case "woodland" -> {
                if(!player.isShiftKeyDown() || !level.isNight() || !hand.is(Items.SWEET_BERRIES))
                    yield ItemStack.EMPTY;
                yield level.getEntitiesOfClass(Fox.class,nearby,player::hasLineOfSight).isEmpty()
                        ?ItemStack.EMPTY:new ItemStack(Items.GLOW_BERRIES,5);
            }
            case "marsh" -> {
                var hook=player.fishing;
                if(hook==null || !hook.isInWater() || hook.distanceToSqr(player)>256)
                    yield ItemStack.EMPTY;
                yield level.getEntitiesOfClass(Frog.class,hook.getBoundingBox().inflate(6),player::hasLineOfSight).isEmpty()
                        ?ItemStack.EMPTY:new ItemStack(Items.LILY_PAD,4);
            }
            case "baobab" -> {
                if(!hand.is(Items.BRUSH) || level.getEntitiesOfClass(Armadillo.class,nearby,player::hasLineOfSight).isEmpty())
                    yield ItemStack.EMPTY;
                boolean shade=false;
                for(var at:BlockPos.betweenClosed(pos.offset(-4,-1,-4),pos.offset(4,3,4))) {
                    if(level.hasChunkAt(at) && BuiltInRegistries.BLOCK.getKey(level.getBlockState(at).getBlock())
                            .toString().equals("biomeswevegone:baobab_log")) {
                        shade=true;
                        break;
                    }
                }
                yield shade?new ItemStack(Items.ARMADILLO_SCUTE,2):ItemStack.EMPTY;
            }
            default -> ItemStack.EMPTY;
        };
        if(!reward.isEmpty()) {
            data.putBoolean(key,true);
            player.sendSystemMessage(Component.translatable("trip.tpirateswg.found",reward.getHoverName(),reward.getCount()));
            if(!player.addItem(reward))player.drop(reward,false);
        } else if(player.tickCount%600==20 && !rides.containsKey(player))
            player.displayClientMessage(Component.translatable("trip.tpirateswg."+region.theme()),true);
    }

    private static boolean blue(String id) {
        return id.equals("biomeswevegone:blue_rose_bush");
    }

    private static boolean red(String id) {
        return id.equals("biomeswevegone:rose") || id.equals("biomeswevegone:osiria_rose")
                || id.equals("minecraft:rose_bush");
    }
}
