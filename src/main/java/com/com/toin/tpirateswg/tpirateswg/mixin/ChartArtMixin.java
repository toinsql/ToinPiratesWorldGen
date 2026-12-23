package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbChart;
import java.awt.image.BufferedImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Entrega a tinta dos desenhos novos. */
@Pseudo
@Mixin(targets = "br.com.toin.piratemaps.ChartArtwork", remap = false)
public class ChartArtMixin {
    @ModifyArg(method = "sprite", at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"), index = 0, require = 0)
    private Object tpirateswg$chosen(Object name) { return FbChart.chosen((String) name); }

    @Inject(method = "loadStamp", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$art(String name, CallbackInfoReturnable<BufferedImage> cir) { if (name.startsWith("fb/")) cir.setReturnValue(FbChart.art(name)); }
}
