package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbChart;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Porto, doca e cativeiro entram no mapa quando sao vistos de perto. */
@Pseudo
@Mixin(targets = "br.com.toin.piratemaps.VisibleLandmarks", remap = false)
public class ChartSightMixin {
    @Inject(method = "observe", at = @At("RETURN"), cancellable = true, require = 0)
    private static void tpirateswg$own(ServerPlayer player, @Coerce Object map, int layer, CallbackInfoReturnable<Boolean> cir) { if (FbChart.sight(player, map, layer)) cir.setReturnValue(true); }
}
