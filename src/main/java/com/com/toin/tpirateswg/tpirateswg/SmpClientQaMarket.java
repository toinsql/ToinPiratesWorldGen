package com.com.toin.tpirateswg.tpirateswg;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Disposable integrated server only. Send normal client interactions, then verify server inventory. */
final class SmpClientQaMarket {
    private static CompletableFuture<BlockPos> target;
    private static CompletableFuture<Boolean> verified;
    private static int step, ticks, delay;
    private static boolean saving, done;

    private static void photo(Minecraft mc, String name) {
        saving = true;
        Screenshot.grab(mc.gameDirectory, "mercado-" + name + ".png", mc.getMainRenderTarget(),
                ignored -> mc.execute(() -> saving = false));
    }

    static void tick(Minecraft mc, IntegratedServer server) {
        if (saving || done || delay-- > 0) return;
        var player = mc.player;
        var id = player.getUUID();
        try {
            if (++ticks > 1200) throw new IllegalStateException("Market timeout at step " + step + " " + player.position());
            if (target == null) {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.options.hideGui = false;
                target = server.submit(() -> {
                    var level = server.overworld();
                    var source = ((NaturalChunkGenerator)level.getChunkSource().getGenerator()).naturalBiomes();
                    var pos = source.chart().town().sites().stream().map(SmpMarket::counter)
                            .filter(java.util.Objects::nonNull).findFirst().orElseThrow();
                    var buyer = server.getPlayerList().getPlayer(id);
                    if (buyer.gameMode.getGameModeForPlayer() != GameType.SURVIVAL
                            || !buyer.getInventory().getItem(9).isEmpty()) throw new IllegalStateException("Unexpected buyer");
                    buyer.getInventory().setItem(9, new ItemStack(Items.COD, 11));
                    buyer.teleportTo(level, pos.getX()+.5, pos.getY()+1.1, pos.getZ()-1.5, 0, 40);
                    System.out.println("SMP market fixture 11 cod at " + pos);
                    return pos;
                });
                return;
            }
            if (!target.isDone()) return;
            var pos = target.join();
            if (step == 0) {
                if (!player.onGround() || !player.blockPosition().closerThan(pos, 4)
                        || !mc.level.getBlockState(pos).is(Blocks.FLETCHING_TABLE)) return;
                player.getInventory().selected = 7;
                player.lookAt(Anchor.EYES, Vec3.atBottomCenterOf(pos.above()));
                delay = 80;
            } else if (step == 1) {
                photo(mc, "banca");
            } else if (step == 2) {
                if (!(mc.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(pos))
                    throw new IllegalStateException("Counter obstructed " + mc.hitResult);
                mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
            } else if (step <= 7) {
                if (!(player.containerMenu instanceof MerchantMenu menu) || menu.getOffers().size() != 5) return;
                if (step == 3) {
                    menu.setSelectionHint(0);
                    menu.tryMoveItems(0);
                    player.connection.send(new ServerboundSelectTradePacket(0));
                } else if (step == 4) {
                    if (menu.getSlot(0).getItem().getCount() != 11 || !menu.getSlot(2).getItem().is(Items.BREAD)) return;
                    photo(mc, "ofertas");
                } else if (step == 5) {
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, 2, 0, ClickType.PICKUP, player);
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, 4, 0, ClickType.PICKUP, player);
                } else if (step == 6) {
                    if (menu.getSlot(0).getItem().getCount() != 7) return;
                    mc.gameMode.handleInventoryMouseClick(menu.containerId, 2, 0, ClickType.QUICK_MOVE, player);
                } else {
                    if (menu.getSlot(0).getItem().getCount() != 3 || menu.getSlot(2).hasItem()) return;
                    photo(mc, "saldo");
                }
            } else if (step == 8) {
                verified = server.submit(() -> {
                    var buyer = server.getPlayerList().getPlayer(id);
                    if (!(buyer.containerMenu instanceof MerchantMenu menu) || menu.getSlot(2).hasItem()
                            || menu.getOffers().getFirst().getUses() != 2 || menu.getSlot(0).getItem().getCount() != 3)
                        return false;
                    buyer.teleportTo(server.overworld(), pos.getX()+.5, pos.getY()+1.1, pos.getZ()-8.5, 0, 0);
                    return !menu.stillValid(buyer);
                });
            } else if (step == 9) {
                if (!verified.isDone() || player.containerMenu instanceof MerchantMenu) return;
                if (!verified.join()) throw new IllegalStateException("Server trade or distance mismatch");
                verified = server.submit(() -> {
                    var buyer = server.getPlayerList().getPlayer(id);
                    var inv = buyer.getInventory();
                    return buyer.containerMenu == buyer.inventoryMenu && inv.countItem(Items.COD) == 3
                            && inv.countItem(Items.BREAD) == 6 && buyer.inventoryMenu.getCarried().isEmpty();
                });
            } else {
                if (!verified.isDone()) return;
                if (!verified.join()) throw new IllegalStateException("Server inventory mismatch");
                System.out.println("SMP market completed in survival: 5 offers, click + shift, 6 bread, 3 cod returned on departure");
                done = true;
                mc.stop();
            }
            System.out.println("SMP market step " + step++);
            delay = Math.max(12, delay);
        } catch (RuntimeException error) {
            tpirateswg.LOGGER.error("SMP market failed", error);
            done = true;
            mc.stop();
        }
    }
}
