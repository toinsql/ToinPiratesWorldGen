package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPace;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cada cardume do ponto de pesca desenha um peixe inteiro por sombra. Sem folga, os que estao a mais de 36 blocos, debaixo d'agua, ficam de fora. */
@Mixin(EntityRenderer.class)
public abstract class HotspotReachMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$reach(Entity e, Frustum f, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (FbPace.level() > 1 && e.distanceToSqr(x, y, z) > (FbPace.level() >= FbPace.TOP ? 24 * 24 : 36 * 36) && getClass().getName().equals("br.com.toin.reelandripple.client.render.FishingHotspotRenderer")) cir.setReturnValue(false);
    }
}
