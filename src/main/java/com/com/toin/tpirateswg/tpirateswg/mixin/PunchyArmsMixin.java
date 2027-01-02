package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Com os bracos simples o Punchy responde como se a pessoa o tivesse desligado na tela dele: quem desenha e o jogo. A escolha gravada por ele nao muda. */
@Pseudo @Mixin(targets = "punchy.config.PunchyConfig", remap = false)
public abstract class PunchyArmsMixin {
    @Inject(method = "isModEnabled", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$simple(CallbackInfoReturnable<Boolean> c) { if (!FbGraphics.on(FbGraphics.Opt.BRACOS)) c.setReturnValue(false); }
}
