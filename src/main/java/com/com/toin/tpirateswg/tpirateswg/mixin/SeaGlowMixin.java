package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimateClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mare de luz: a espuma do Sable Seas acende em azul-esverdeado na noite certa. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.client.OceanFoamRenderType", remap = false)
public class SeaGlowMixin {
    @Shadow private static ShaderInstance foamShader;

    @Inject(method = "updateUniforms(FDDD)V", at = @At("TAIL"), require = 0)
    private static void tpirateswg$glow(float time, double x, double y, double z, CallbackInfo ci) {
        float k = SmpClimateClient.glow();
        if (k < .01f || foamShader == null) return;
        foamShader.safeGetUniform("FoamBrightness").set(1 + 4.4f * k);
        foamShader.safeGetUniform("FoamParams").set(1 + .9f * k, 1f, 2.25f, 1f);
        RenderSystem.setShaderColor(1 - .82f * k, 1 - .06f * k, 1 - .36f * k, 1);
    }
}
