package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbTune;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quem esta longe de todo jogador pensa e anda menos vezes. */
@Mixin(ServerLevel.class)
public class FarRestMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$rest(Entity e, CallbackInfo ci) { if (FbTune.rest((ServerLevel) (Object) this, e)) { e.setOldPosAndRot(); ci.cancel(); } }
}
