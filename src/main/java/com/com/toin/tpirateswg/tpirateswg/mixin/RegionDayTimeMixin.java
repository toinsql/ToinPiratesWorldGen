package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpRemakeClient;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Céu local: ilhas sempre de noite, sempre de dia ou com o tempo doido. Só muda o que o jogador vê. */
@Mixin(ClientLevel.ClientLevelData.class)
public class RegionDayTimeMixin {
    @Inject(method = "getDayTime", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$local(CallbackInfoReturnable<Long> cir) {
        cir.setReturnValue(com.com.toin.tpirateswg.tpirateswg.FbJuice.sky(SmpRemakeClient.dayTime(cir.getReturnValue())));
    }
}
