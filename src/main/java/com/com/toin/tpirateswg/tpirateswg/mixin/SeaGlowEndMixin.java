package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimateClient;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Devolve a cor do desenho logo depois da espuma. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.client.WaveImpactRenderer", remap = false)
public class SeaGlowEndMixin {
    @Inject(method = "flushImpact", at = @At("HEAD"), require = 0)
    private static void tpirateswg$plain(CallbackInfo ci) {
        if (SmpClimateClient.glow() >= .01f) RenderSystem.setShaderColor(1, 1, 1, 1);
    }
}
