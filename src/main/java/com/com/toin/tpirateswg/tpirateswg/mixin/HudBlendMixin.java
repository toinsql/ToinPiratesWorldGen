package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbHud;
import com.mojang.blaze3d.platform.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A folha do painel precisa da transparencia certa, que as misturas do jogo nao guardam. Fora dela nada muda. */
@Mixin(value = GlStateManager.class, remap = false)
public abstract class HudBlendMixin {
    @Inject(method = "_blendFunc", at = @At("HEAD"), cancellable = true)
    private static void tpirateswg$both(int source, int target, CallbackInfo ci) { if (FbHud.blend(source, target)) ci.cancel(); }

    @Inject(method = "_blendFuncSeparate", at = @At("HEAD"), cancellable = true)
    private static void tpirateswg$each(int source, int target, int sourceAlpha, int targetAlpha, CallbackInfo ci) { if (FbHud.blend(source, target)) ci.cancel(); }
}
