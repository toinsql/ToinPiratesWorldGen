package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbMoney;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Escolher uma troca ja separa o dinheiro certo do bolso ou da bolsa. */
@Mixin(MerchantMenu.class)
abstract class ReriCounterMixin {
    @Shadow @Final private Merchant trader;
    @Shadow @Final private MerchantContainer tradeContainer;

    @Inject(method = "tryMoveItems", at = @At("HEAD"))
    private void tpirateswg$back(int index, CallbackInfo info) { FbMoney.giveBack(trader.getTradingPlayer(), tradeContainer); }

    @Inject(method = "tryMoveItems", at = @At("TAIL"))
    private void tpirateswg$pay(int index, CallbackInfo info) {
        var offers = trader.getOffers();
        if (index >= 0 && index < offers.size() && trader.getTradingPlayer() != null && FbMoney.priced(offers.get(index).getItemCostA()))
            FbMoney.counter(trader.getTradingPlayer(), tradeContainer, 0, offers.get(index).getCostA());
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void tpirateswg$keep(net.minecraft.world.entity.player.Player player, CallbackInfo info) { if (player.isAlive() && !player.level().isClientSide) FbMoney.giveBack(player, tradeContainer); }
}
