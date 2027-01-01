package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Varios mods leem o bloco sob a pessoa a cada tique. Enquanto o chao do lugar novo nao existe, ela espera sem fazer o servidor esperar junto. */
@Mixin(ServerLevel.class)
public abstract class ArrivalTickMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$ground(Entity entity, CallbackInfo ci) {
        if (entity instanceof ServerPlayer q) com.com.toin.tpirateswg.tpirateswg.SmpChunkWait.forget(q);
        if (entity instanceof ServerPlayer p && p.serverLevel().getChunkSource().getChunkNow(p.getBlockX() >> 4, p.getBlockZ() >> 4) == null) {
            p.serverLevel().getChunkSource().move(p);
            ci.cancel();
        }
    }
}
