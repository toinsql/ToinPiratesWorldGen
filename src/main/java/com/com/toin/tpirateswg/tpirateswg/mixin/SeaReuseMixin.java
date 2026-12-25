package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPace;
import com.com.toin.tpirateswg.tpirateswg.FbSeaMesh;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sem folga, a malha do mar serve a mais de um quadro. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.client.OceanRenderer", remap = false)
public class SeaReuseMixin {
    @Inject(method = "renderOcean", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$again(RenderLevelStageEvent e, CallbackInfo ci) { if (FbSeaMesh.replay(e)) ci.cancel(); }

    @Inject(method = "renderOcean", at = @At("RETURN"), require = 0)
    private static void tpirateswg$done(RenderLevelStageEvent e, CallbackInfo ci) { FbSeaMesh.done(); }

    @WrapOperation(method = "renderOcean", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch(Lnet/minecraft/client/renderer/RenderType;)V"))
    private static void tpirateswg$keep(MultiBufferSource.BufferSource from, RenderType type, Operation<Void> original) { if (!FbSeaMesh.keep(from, type)) original.call(from, type); }

    /** Quadro que vai repetir nao precisa adiantar a conta das ondas. */
    @Inject(method = "prepareFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getInstance()Lnet/minecraft/client/Minecraft;"), cancellable = true, require = 0)
    private static void tpirateswg$rest(CallbackInfo ci) { if (FbPace.reuse()) ci.cancel(); }
}
