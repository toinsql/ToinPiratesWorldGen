package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbMoney;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Preco em Reri: o que conta e o valor guardado no item, nao a quantidade na pilha. */
@Mixin(MerchantOffer.class)
abstract class ReriOfferMixin {
    @Inject(method = "getCostA", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$asking(CallbackInfoReturnable<ItemStack> out) {
        var o = (MerchantOffer) (Object) this;
        if (FbMoney.priced(o.getItemCostA())) out.setReturnValue(FbMoney.asking(o));
    }

    @Inject(method = "satisfiedBy", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$paid(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> out) {
        var o = (MerchantOffer) (Object) this;
        if (!FbMoney.priced(o.getItemCostA())) return;
        var second = o.getItemCostB();
        out.setReturnValue(FbMoney.worth(a, o.getCostA()) && (second.isEmpty() ? b.isEmpty() : second.get().test(b) && b.getCount() >= second.get().count()));
    }

    @Inject(method = "take", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$take(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> out) {
        var o = (MerchantOffer) (Object) this;
        if (!FbMoney.priced(o.getItemCostA())) return;
        if (!o.satisfiedBy(a, b)) { out.setReturnValue(false); return; }
        FbMoney.spend(a, o.getCostA());
        if (!o.getCostB().isEmpty()) b.shrink(o.getCostB().getCount());
        out.setReturnValue(true);
    }
}
