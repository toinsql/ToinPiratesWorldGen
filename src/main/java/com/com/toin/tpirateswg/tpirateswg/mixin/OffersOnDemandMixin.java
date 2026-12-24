package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Guardar um aldeao montava as trocas dele so para gravar, e a troca de mapa procura uma estrutura no mundo inteiro: 2 s de servidor
 * parado cada vez que um cartografo saia de perto. Quem nunca foi atendido fica sem trocas gravadas e elas nascem na primeira conversa.
 */
@Mixin(AbstractVillager.class)
public abstract class OffersOnDemandMixin {
    @Shadow protected MerchantOffers offers;

    @WrapOperation(method = "addAdditionalSaveData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/AbstractVillager;getOffers()Lnet/minecraft/world/item/trading/MerchantOffers;"))
    private MerchantOffers tpirateswg$onlyMade(AbstractVillager self, Operation<MerchantOffers> get) {
        return offers == null ? new MerchantOffers() : get.call(self);
    }
}
