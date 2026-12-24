package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbSeaMesh;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A mesma margem na escolha dos quadrados de mar. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.client.WaterRenderVisibility", remap = false)
public class SeaTileMixin {
    @ModifyVariable(method = "forCamera", at = @At("HEAD"), argsOnly = true, require = 0)
    private static Frustum tpirateswg$wide(Frustum was) { return FbSeaMesh.wide(was); }
}
