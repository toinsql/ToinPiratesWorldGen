package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPixels;
import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O Sodium le as figuras direto na memoria: a comprimida volta antes. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.util.NativeImageHelper", remap = false)
public class SodiumPixelsMixin {
    @Inject(method = "getPointerRGBA", at = @At("HEAD"))
    private static void tpirateswg$wake(NativeImage image, CallbackInfoReturnable<Long> ci) { FbPixels.touch(image); }
}
