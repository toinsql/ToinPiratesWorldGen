package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Passo dado antes de o chao existir no servidor: ignorado, como o jogo ja faz enquanto espera a confirmacao de um teleporte. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ArrivalMoveMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleMovePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V", shift = At.Shift.AFTER), cancellable = true)
    private void tpirateswg$ground(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        if (player.serverLevel().getChunkSource().getChunkNow(player.getBlockX() >> 4, player.getBlockZ() >> 4) != null) return;
        // E este pacote que faz o jogo pedir os chunks do lugar novo: sem isto a pessoa esperaria para sempre.
        player.serverLevel().getChunkSource().move(player);
        ci.cancel();
    }
}
