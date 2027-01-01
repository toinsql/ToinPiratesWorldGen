package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No computador da pessoa o jogo responde que todo chunk existe, entao ela caia pelo chao que ainda nao chegou. Antes o servidor parava
 * ate o chao nascer e isso nao se via; como ele nao para mais, quem espera parada e ela.
 */
@Mixin(Player.class)
public abstract class ArrivalFallMixin {
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$wait(Vec3 way, CallbackInfo ci) {
        if (!((Object) this instanceof LocalPlayer p) || p.isSpectator()) return;
        if (p.level().getChunkSource().getChunk(p.getBlockX() >> 4, p.getBlockZ() >> 4, ChunkStatus.FULL, false) != null) return;
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        ci.cancel();
    }
}
