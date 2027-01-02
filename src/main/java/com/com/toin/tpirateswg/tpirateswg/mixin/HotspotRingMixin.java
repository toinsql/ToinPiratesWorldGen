package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbRelief;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Cada anel do ponto de pesca e desenhado ponto a ponto, de 28 a 68. Sem folga, um terco deles ainda marca o lugar. */
@Pseudo @Mixin(targets = "br.com.toin.reelandripple.client.world.WaterWorldEffectsRenderer", remap = false)
public abstract class HotspotRingMixin {
    @ModifyConstant(method = "drawVanillaPixelRippleRing", constant = @Constant(intValue = 28), require = 0)
    private static int tpirateswg$least(int n) { return FbRelief.bare() ? 10 : n; }
    @ModifyConstant(method = "drawVanillaPixelRippleRing", constant = @Constant(intValue = 68), require = 0)
    private static int tpirateswg$most(int n) { return FbRelief.bare() ? 22 : n; }
}
