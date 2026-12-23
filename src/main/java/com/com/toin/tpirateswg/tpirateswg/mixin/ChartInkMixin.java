package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbChart;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Cada estrutura com o seu desenho, em vez de um forte para tudo. */
@Pseudo
@Mixin(targets = "br.com.toin.piratemaps.ChartInk", remap = false)
public class ChartInkMixin {
    @ModifyArg(method = "landmark", at = @At(value = "INVOKE", target = "Lbr/com/toin/piratemaps/ChartInk$Canvas;sprite(Ljava/lang/String;II)V", ordinal = 1), index = 0, require = 0)
    private static String tpirateswg$icon(String name, @Local(argsOnly = true) String type) { return FbChart.choose(type, name); }
}
