package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbClouds;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Troca as nuvens do jogo pelas nossas no mundo do SMP. */
@Mixin(value = LevelRenderer.class, priority = 400)
public class CloudsMixin {
    @Shadow private ClientLevel level;

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$clouds(PoseStack stack, Matrix4f view, Matrix4f projection, float partial, double x, double y, double z, CallbackInfo ci) {
        if (level != null && FbClouds.render(level, view, projection, partial, x, y, z)) ci.cancel();
    }
}
