package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpNpcRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Aldeao do SMP aparece como gente. */
@Mixin(EntityRenderDispatcher.class)
public class NpcRenderMixin {
    @Inject(method = "getRenderer", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$person(Entity entity, CallbackInfoReturnable<EntityRenderer<?>> cir) {
        var ours = SmpNpcRenderer.of(entity);
        if (ours != null) cir.setReturnValue(ours);
    }
}
