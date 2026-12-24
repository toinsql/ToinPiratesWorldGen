package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Quem acabou de chegar num lugar cujo chao ainda nao nasceu fica parado ate ele nascer, em vez de o servidor inteiro
 * esperar por esse chao. Quem manda no movimento da pessoa e o computador dela, entao nada muda para ela.
 */
@Mixin(LivingEntity.class)
public abstract class ArrivalWaitMixin {
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$ground(Vec3 way, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer p && p.serverLevel().getChunkSource().getChunkNow(p.getBlockX() >> 4, p.getBlockZ() >> 4) == null) ci.cancel();
    }
}
