package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Map;

/** Veil 4.3.2 loses parentheses around the conditional factor in Relics 0.12.14. */
@Pseudo
@Mixin(targets = "foundry.veil.impl.client.render.shader.processor.VanillaShaderProcessor", remap = false)
public class VeilNebulaMixin {
    @ModifyVariable(method = "modify", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private static String tpirateswg$nebula(String source, Map<?, ?> data, String instance, ResourceLocation name) {
        if (name == null || !name.getNamespace().equals("relics") || !name.getPath().endsWith("astral_nebula.fsh")) return source;
        return source.replace("center * (abs(angles.y) < GridStep.y * 0.5 && parallel ? 0.38 : 0.29)",
                "center * mix(0.29, 0.38, float(parallel && abs(angles.y) < GridStep.y * 0.5))");
    }
}
