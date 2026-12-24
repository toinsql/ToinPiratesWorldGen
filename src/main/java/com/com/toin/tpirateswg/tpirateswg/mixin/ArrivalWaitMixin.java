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
        if (!((Object) this instanceof ServerPlayer p)) return;
        var chunks = p.serverLevel().getChunkSource();
        for (int x = p.getBlockX() - 2 >> 4; x <= p.getBlockX() + 2 >> 4; x++) for (int z = p.getBlockZ() - 2 >> 4; z <= p.getBlockZ() + 2 >> 4; z++)
            if (chunks.getChunkNow(x, z) == null) { ci.cancel(); return; }
    }
}
