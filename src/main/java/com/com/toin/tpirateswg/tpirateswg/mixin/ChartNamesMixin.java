package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbChartNames;
import com.com.toin.tpirateswg.tpirateswg.FbChart;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nome das ilhas por cima da folha e nome das estruturas em portugues. */
@Pseudo
@Mixin(targets = "br.com.toin.piratemaps.ChartScreen", remap = false)
public class ChartNamesMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lbr/com/toin/piratemaps/ChartScreen;drawPlayer(Lnet/minecraft/client/gui/GuiGraphics;)V"), require = 0)
    private void tpirateswg$islands(GuiGraphics g, int mx, int my, float partial, CallbackInfo ci) { FbChartNames.draw((Screen) (Object) this, g); }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Ljava/lang/String;replaceFirst(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"), require = 0)
    private String tpirateswg$title(String id, String from, String to, Operation<String> old) { return FbChart.title(id, old.call(id, from, to)); }
}
