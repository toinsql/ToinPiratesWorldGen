package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbWarm;
import net.minecraft.server.Bootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Primeiro passo do jogo depois do carregador: daqui em diante as classes da abertura podem vir antes de serem pedidas. */
@Mixin(Bootstrap.class)
public abstract class HeadStartMixin {
    @Inject(method = "bootStrap", at = @At("HEAD"))
    private static void tpirateswg$head(CallbackInfo ci) { FbWarm.early(); }
}
