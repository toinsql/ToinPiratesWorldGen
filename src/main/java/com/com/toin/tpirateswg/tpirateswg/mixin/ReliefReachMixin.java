package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbRelief;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Ultimo degrau do minimo de 30 quadros: o terreno desenhado encurta e a vista ao longe cobre o resto. A opcao da pessoa fica como esta. */
@Mixin(Options.class)
public abstract class ReliefReachMixin {
    @ModifyReturnValue(method = "getEffectiveRenderDistance", at = @At("RETURN"))
    private int tpirateswg$shorter(int far) { return FbRelief.far(far); }
}
