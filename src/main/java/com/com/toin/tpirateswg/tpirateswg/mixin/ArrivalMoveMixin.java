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
        com.com.toin.tpirateswg.tpirateswg.SmpChunkWait.forget(player);
        var chunks = player.serverLevel().getChunkSource();
        int cx = player.getBlockX() >> 4, cz = player.getBlockZ() >> 4;
        if (chunks.getChunkNow(cx, cz) != null) {
            // O ServerCore recusa o passo enquanto o vizinho nao estiver pronto. Sem pedir os vizinhos aqui, a recusa duraria para sempre e a pessoa ficaria num mar vazio.
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (chunks.getChunkNow(cx + x, cz + z) == null) { chunks.move(player); return; }
            return;
        }
        // E este pacote que faz o jogo pedir os chunks do lugar novo: sem isto a pessoa esperaria para sempre.
        chunks.move(player);
        ci.cancel();
    }

    /**
     * Depois de um salto entre mares, o ultimo passo mandado do lugar antigo pode chegar atrasado. O Sable desliga o limite de velocidade
     * em cima de navio, e o jogo procuraria parede por 114 mil blocos de caminho: servidor parado para sempre. Vale a posicao do servidor.
     */
    @Inject(method = "handleMovePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isPassenger()Z", ordinal = 0), cancellable = true)
    private void tpirateswg$leap(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        double dx = packet.getX(player.getX()) - player.getX(), dz = packet.getZ(player.getZ()) - player.getZ();
        if (dx * dx + dz * dz < 200 * 200) return;
        com.mojang.logging.LogUtils.getLogger().info("[floodborn] passo de {} blocos ignorado", (int) Math.sqrt(dx * dx + dz * dz));
        ((ServerGamePacketListenerImpl) (Object) this).teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        ci.cancel();
    }
}
