package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.neoforged.fml.loading.FMLLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** As etiquetas de depuracao do Veil so servem a quem analisa o quadro com ferramenta propria, e cada uma faz o video esperar. */
@Pseudo
@Mixin(targets = {"foundry.veil.api.client.render.ext.VeilDebug$2"}, remap = false)
public class VeilQuietMixin {
    @Inject(method = {"pushDebugGroup", "popDebugGroup", "objectLabel", "debugMessageInsert"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$quiet(CallbackInfo ci) { if (FMLLoader.isProduction()) ci.cancel(); }
}
