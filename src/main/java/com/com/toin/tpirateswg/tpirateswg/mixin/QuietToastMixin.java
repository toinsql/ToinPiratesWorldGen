package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbQuiet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Avisos de progresso esperam a cena ou a luta acabar. */
@Mixin(ToastComponent.class)
abstract class QuietToastMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$wait(GuiGraphics g, CallbackInfo ci) { if (FbQuiet.bar()) ci.cancel(); }
}
