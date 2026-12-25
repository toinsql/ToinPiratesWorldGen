package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPixels;
import com.mojang.blaze3d.platform.NativeImage;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Figura que pode ficar comprimida na memoria e voltar ao ser lida. Ver FbPixels. */
@Mixin(NativeImage.class)
public abstract class PackedImageMixin implements FbPixels.Image {
    @Shadow private long pixels;
    @Shadow @Final private long size;
    @Shadow @Final @Mutable private boolean useStbFree;
    @Unique private volatile FbPixels.Packed tpirateswg$packed;
    @Unique private volatile boolean tpirateswg$waiting;

    @Override public FbPixels.Packed tpirateswg$packed() { return tpirateswg$packed; }
    @Override public boolean tpirateswg$waiting() { return tpirateswg$waiting; }
    @Override public void tpirateswg$wait(boolean yes) { tpirateswg$waiting = yes; }
    @Override public long tpirateswg$at() { return pixels; }
    @Override public long tpirateswg$size() { return size; }
    @Override public void tpirateswg$back(long at) { useStbFree = false; pixels = at; tpirateswg$packed = null; }
    @Override public void tpirateswg$drop(FbPixels.Packed to) {
        long at = pixels;
        tpirateswg$packed = to; pixels = 0;
        if (useStbFree) STBImage.nstbi_image_free(at); else MemoryUtil.nmemFree(at);
    }

    @Inject(method = "checkAllocated", at = @At("HEAD"))
    private void tpirateswg$wake(CallbackInfo ci) { if (pixels == 0 || tpirateswg$waiting) FbPixels.touch((NativeImage) (Object) this); }

    @Inject(method = {"getRedOrLuminance", "getGreenOrLuminance", "getBlueOrLuminance", "getLuminanceOrAlpha"}, at = @At("HEAD"))
    private void tpirateswg$wakeOne(int x, int y, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Byte> ci) { if (pixels == 0 || tpirateswg$waiting) FbPixels.touch((NativeImage) (Object) this); }

    @Inject(method = "close", at = @At("HEAD"))
    private void tpirateswg$gone(CallbackInfo ci) { if (tpirateswg$waiting) FbPixels.closing((NativeImage) (Object) this); tpirateswg$packed = null; }
}
