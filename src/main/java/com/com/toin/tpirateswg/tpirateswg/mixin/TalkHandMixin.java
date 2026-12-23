package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpTalkClient;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Na cena da conversa a mao some, mesmo quando outro mod a desenha no lugar da do jogo. */
@Mixin(GameRenderer.class)
public class TalkHandMixin {
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$noHand(CallbackInfo ci) { if (SmpTalkClient.active()) ci.cancel(); }
}
