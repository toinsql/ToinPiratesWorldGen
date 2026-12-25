package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbFishPilot;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** So pras gravacoes: segura o puxao enquanto o piloto da pescaria estiver ligado. */
@Pseudo
@Mixin(targets = "br.com.toin.reelandripple.client.input.FishingInputHandler", remap = false)
abstract class FishPilotMixin {
    @Inject(method = "isActionButtonHeld", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void tpirateswg$hold(Minecraft mc, CallbackInfoReturnable<Boolean> cir) { if (FbFishPilot.on) cir.setReturnValue(true); }
}
