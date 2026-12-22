package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpVolcanoSmokeClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O Inferno e a descida ficam no Overworld: sem isto o céu, o sol e a lua apareceriam atrás da névoa. */
@Mixin(LevelRenderer.class)
public class HellSkyMixin {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$noSky(Matrix4f frustum, Matrix4f projection, float partialTick, Camera camera, boolean foggy,
                                  Runnable skyFog, CallbackInfo ci) {
        if (SmpVolcanoSmokeClient.noSky()) {
            skyFog.run();
            ci.cancel();
        }
    }
}
