package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O vento do mar e informacao de navegacao, nao enfeite: aparece mesmo com as particulas do jogo no minimo. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.navigation.WindTrails", remap = false)
abstract class WindAlwaysMixin {
    @Inject(method = "hidden", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$always(Minecraft mc, CallbackInfoReturnable<Boolean> out) {
        out.setReturnValue(mc.player == null || mc.player.isEyeInFluid(FluidTags.WATER));
    }
}
