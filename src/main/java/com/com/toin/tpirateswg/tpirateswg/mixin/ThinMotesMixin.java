package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbPace;
import net.minecraft.client.particle.DripParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SuspendedParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Poeira na agua e goteiras: sem folga, entra uma em cada tres. Golpe, tiro, fumaca e sinal de luta nao mudam. */
@Mixin(ParticleEngine.class)
public abstract class ThinMotesMixin {
    @Unique private int tpirateswg$turn;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$thin(Particle p, CallbackInfo ci) {
        if (FbPace.level() > 1 && (p instanceof SuspendedParticle || p instanceof DripParticle) && ++tpirateswg$turn % 3 != 0) ci.cancel();
    }
}
