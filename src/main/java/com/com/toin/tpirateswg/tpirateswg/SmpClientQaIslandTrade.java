package com.com.toin.tpirateswg.tpirateswg;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** After the final photograph of a single disposable island, exercise both offers over the network. */
final class SmpClientQaIslandTrade {
    private static CompletableFuture<BlockPos> target;
    private static CompletableFuture<Boolean> result;
    private static int step, ticks, wait;

    static boolean tick(Minecraft mc, IntegratedServer server, String name, String world) {
        var player=mc.player;
        var id=player.getUUID();
        boolean arena=name.equals("ilha_do_coliseu");
        if(arena && step==8)return SmpClientQaLap.tick(mc,server,world,target.join());
        if (++ticks>800) throw new IllegalStateException("Trade timeout "+name+" step "+step+" hit "+mc.hitResult);
        if (wait-->0) return false;
        if (target==null) {
            mc.options.hideGui=false;
            target=server.submit(()->{
                var level=server.overworld();
                var source=((NaturalChunkGenerator)level.getChunkSource().getGenerator()).naturalBiomes();
                var island=source.chart().sites().filter(s->s.definition().id().equals(name)).findFirst().orElseThrow().island();
                var pos=SmpMarket.localCounter(island);
                var buyer=server.getPlayerList().getPlayer(id);
                var inv=buyer.getInventory();
                var offers=SmpMarket.localOffers(island.biomeIndex());
                for(int n=0;n<2;n++) {
                    var cost=offers.get(n).getCostA();
                    if(!inv.getItem(9+n).isEmpty() || inv.countItem(cost.getItem())!=0
                            || inv.countItem(offers.get(n).getResult().getItem())!=0)
                        throw new IllegalStateException("Unexpected starting inventory");
                    inv.setItem(9+n,cost.copy());
                }
                // This is a menu test, not a combat trial. Use a normal invisibility
                // effect on the unarmoured QA buyer. The garrison remains fully active.
                if (name.equals("ilha_real_dominada")) {
                    buyer.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.INVISIBILITY, 900, 0));
                    System.out.println("SMP QA trade setup: unarmoured invisible buyer");
                }
                level.setDayTime(6000);
                buyer.teleportTo(level,pos.getX()+.5,pos.getY()-(arena?1:0)+.05,
                        pos.getZ()+.5+(arena || name.equals("ilha_real_dominada")?2:-2),arena?180:0,0);
                buyer.setGameMode(GameType.SURVIVAL);
                return pos;
            });
            return false;
        }
        if(!target.isDone()) return false;
        var pos=target.join();
        if(step==0) {
            if(!player.onGround() || !player.blockPosition().closerThan(pos,4))return false;
            // Quick-move fills the hotbar from slot 8 down. Keep the hand free after both sales.
            player.getInventory().selected=6;
            player.lookAt(Anchor.EYES,Vec3.atCenterOf(pos));
            wait=70;
        } else if(step==1) {
            if(!(mc.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(pos))
                throw new IllegalStateException("Unreachable stall "+pos+" hit "+mc.hitResult);
            mc.gameMode.useItemOn(player,InteractionHand.MAIN_HAND,hit);
        } else if(step<=5) {
            if(!(player.containerMenu instanceof MerchantMenu menu) || menu.getOffers().size()!=2)return false;
            int n=(step-2)/2;
            if(step%2==0) {
                menu.setSelectionHint(n);
                menu.tryMoveItems(n);
                player.connection.send(new ServerboundSelectTradePacket(n));
            } else {
                if(!menu.getSlot(2).getItem().is(menu.getOffers().get(n).getResult().getItem()))return false;
                mc.gameMode.handleInventoryMouseClick(menu.containerId,2,0,ClickType.QUICK_MOVE,player);
            }
            wait=10;
        } else if(step==6) {
            result=server.submit(()->{
                var buyer=server.getPlayerList().getPlayer(id);
                if(!(buyer.containerMenu instanceof MerchantMenu menu)
                        || buyer.gameMode.getGameModeForPlayer()!=GameType.SURVIVAL)return false;
                for(var offer:menu.getOffers()) {
                    var reward=offer.getResult();
                    if(offer.getUses()!=1 || buyer.getInventory().countItem(offer.getCostA().getItem())!=0
                            || buyer.getInventory().countItem(reward.getItem())!=reward.getCount())return false;
                }
                return menu.getOffers().size()==2 && !menu.getSlot(0).hasItem() && menu.getCarried().isEmpty();
            });
        } else if(step==7) {
            if(!result.isDone())return false;
            if(!result.join())throw new IllegalStateException("Trade inventory mismatch "+name);
            player.closeContainer();
            System.out.println("SMP survival trades passed "+name+" at "+pos);
            if(arena) {
                step++;
                return false;
            }
            if(name.equals("ilha_real_dominada"))return true;
            mc.options.keyShift.setDown(true);
            wait=12;
        } else if(step==8) {
            if(!player.isShiftKeyDown())return false;
            player.lookAt(Anchor.EYES,Vec3.atCenterOf(pos));
            wait=5;
        } else if(step==9) {
            if(!player.getMainHandItem().isEmpty())throw new IllegalStateException("Expected empty hand for crafting");
            if(!(mc.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(pos))
                throw new IllegalStateException("Cannot aim at kitchen while crouching");
            mc.gameMode.useItemOn(player,InteractionHand.MAIN_HAND,hit);
        } else if(step==10) {
            if(!(player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu))return false;
            result=server.submit(()->{
                var buyer=server.getPlayerList().getPlayer(id);
                return buyer.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu
                        && buyer.getMainHandItem().isEmpty()
                        && buyer.getInventory().countItem(net.minecraft.world.item.Items.CAKE)==1
                        && buyer.getInventory().countItem(net.minecraft.world.item.Items.MUSHROOM_STEW)==1
                        && server.overworld().isEmptyBlock(pos.north());
            });
        } else {
            if(!result.isDone())return false;
            if(!result.join())throw new IllegalStateException("Kitchen menu or inventory mismatch");
            mc.options.keyShift.setDown(false);
            player.closeContainer();
            System.out.println("SMP kitchen crafting passed");
            return true;
        }
        step++;
        return false;
    }
}
