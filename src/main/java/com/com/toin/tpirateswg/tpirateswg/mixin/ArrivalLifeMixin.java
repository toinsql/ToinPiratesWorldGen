package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Par de ArrivalTickMixin: a outra metade do tique da pessoa, que vem da conexao. */
@Mixin(ServerPlayer.class)
public abstract class ArrivalLifeMixin {
    @Inject(method = "doTick", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$ground(CallbackInfo ci) {
        var p = (ServerPlayer) (Object) this;
        if (p.serverLevel().getChunkSource().getChunkNow(p.getBlockX() >> 4, p.getBlockZ() >> 4) == null) ci.cancel();
    }
}
