package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpVolcanoSmokeClient;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Luz ambiente do Nether (0,1 lá; um pouco mais aqui porque a caverna é maior) debaixo do teto do Inferno. */
@Mixin(LightTexture.class)
public class HellLightMixin {
    @Inject(method = "getBrightness", at = @At("RETURN"), cancellable = true)
    private static void tpirateswg$ambient(DimensionType type, int light, CallbackInfoReturnable<Float> cir) {
        if (SmpVolcanoSmokeClient.inHell()) cir.setReturnValue(.18f + .82f * cir.getReturnValue());
    }
}
