package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O ModernFix guarda uma copia so de cada atributo de bicho igual. Com o Puffish Attributes cada comparacao virou uma busca no registro, e a economia
 * de memoria, pequena, custava de dois a tres segundos da abertura. Os atributos sao os mesmos; so deixam de ser divididos.
 */
@Pseudo @Mixin(targets = "org.embeddedt.modernfix.entity.AttributeInstanceTemplates", remap = false)
public class PlainAttributeMixin {
    @Inject(method = "intern", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$asIs(AttributeInstance a, CallbackInfoReturnable<AttributeInstance> ci) { ci.setReturnValue(a); }
}
