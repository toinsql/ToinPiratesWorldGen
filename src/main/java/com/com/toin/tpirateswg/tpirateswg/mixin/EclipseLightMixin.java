package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimateClient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eclipse de verdade: a luz do ceu cai, as nuvens apagam e as estrelas aparecem ao meio-dia. */
@Mixin(ClientLevel.class)
public class EclipseLightMixin {
    @Inject(method = "getSkyDarken(F)F", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$light(float partial, CallbackInfoReturnable<Float> cir) {
        float k = SmpClimateClient.eclipse();
        if (k > 0) cir.setReturnValue(cir.getReturnValueF() * (1 - .93f * k));
    }

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$sky(Vec3 at, float partial, CallbackInfoReturnable<Vec3> cir) { cir.setReturnValue(SmpClimateClient.sky(cir.getReturnValue(), false)); }

    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$clouds(float partial, CallbackInfoReturnable<Vec3> cir) { cir.setReturnValue(SmpClimateClient.sky(cir.getReturnValue(), true)); }

    @Inject(method = "getStarBrightness", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$stars(float partial, CallbackInfoReturnable<Float> cir) {
        float k = SmpClimateClient.eclipse();
        if (k > .4f) cir.setReturnValue(Math.max(cir.getReturnValueF(), (k - .4f) * 1.2f));
    }
}
