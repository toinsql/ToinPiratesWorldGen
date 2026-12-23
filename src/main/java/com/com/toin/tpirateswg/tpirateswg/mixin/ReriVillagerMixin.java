package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbMoney;
import com.com.toin.tpirateswg.tpirateswg.SmpNpcs;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Todo morador do SMP, de qualquer mod, cobra e paga em Reri. */
@Mixin(AbstractVillager.class)
abstract class ReriVillagerMixin {
    @Inject(method = "getOffers", at = @At("RETURN"))
    private void tpirateswg$currency(CallbackInfoReturnable<MerchantOffers> out) {
        if (SmpNpcs.smp(((AbstractVillager) (Object) this).level())) FbMoney.convert(out.getReturnValue());
    }
}
