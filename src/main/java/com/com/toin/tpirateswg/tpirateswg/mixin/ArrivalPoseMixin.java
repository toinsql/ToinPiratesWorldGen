package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Para saber se a pessoa cabe em pe, o servidor olha os blocos em volta e esperava por chunk que ainda esta nascendo (9,6 s medidos). Ate ele chegar, vale a postura de antes. */
@Mixin(Player.class)
public abstract class ArrivalPoseMixin {
    @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$ground(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer p)) return;
        var chunks = p.serverLevel().getChunkSource();
        for (int x = p.getBlockX() - 2 >> 4; x <= p.getBlockX() + 2 >> 4; x++) for (int z = p.getBlockZ() - 2 >> 4; z <= p.getBlockZ() + 2 >> 4; z++)
            if (chunks.getChunkNow(x, z) == null) { ci.cancel(); return; }
    }
}
