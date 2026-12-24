package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;

/** Efeito que conta alguma coisa (golpe, pedido, segredo): aparece mesmo com as particulas do jogo no minimo e alem de 32 blocos. */
final class FbShow {
    private FbShow() {}
    static int at(ServerLevel l, ParticleOptions what, double x, double y, double z, int n, double dx, double dy, double dz, double speed) {
        ClientboundLevelParticlesPacket packet = null;
        int seen = 0;
        for (var p : l.players()) {
            if (p.distanceToSqr(x, y, z) > 96 * 96) continue;
            if (packet == null) packet = new ClientboundLevelParticlesPacket(what, true, x, y, z, (float) dx, (float) dy, (float) dz, (float) speed, n);
            p.connection.send(packet); seen++;
        }
        return seen;
    }
}
