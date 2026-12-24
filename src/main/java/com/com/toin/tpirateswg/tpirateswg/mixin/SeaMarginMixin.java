package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbSeaMesh;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Margem de poucos graus na malha guardada, para a camera poder girar antes da proxima. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.client.OceanVisibility", remap = false)
public class SeaMarginMixin {
    @ModifyVariable(method = "prepare", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private Matrix4f tpirateswg$wide(Matrix4f projection) { return FbSeaMesh.wide(projection); }
}
