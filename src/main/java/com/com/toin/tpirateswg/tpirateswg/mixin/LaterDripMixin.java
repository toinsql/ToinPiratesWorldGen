package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPace;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sorteio dos efeitos dos blocos em volta (goteira, tocha, som de agua): sem folga, fica para o quadro seguinte, que nao tem tique; sem folga nenhuma, acontece um tique sim e outro nao. */
@Mixin(Minecraft.class)
public abstract class LaterDripMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;animateTick(III)V"))
    private void tpirateswg$later(ClientLevel level, int x, int y, int z, Operation<Void> original) { if (FbPace.spare()) FbPace.later(level, () -> original.call(level, x, y, z)); }
}
