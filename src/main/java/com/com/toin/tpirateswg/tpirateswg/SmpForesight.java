package com.com.toin.tpirateswg.tpirateswg;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * As ilhas se arrumam antes de alguem chegar. Decidir onde ficam vila, cais e caminhos acontece no primeiro chunk gerado da ilha; se
 * ele so nasce quando a pessoa ja esta la, todos os chunks em volta esperam juntos. Aqui um unico chunk do centro nasce de longe, uma
 * ilha por vez, e quando o navio encosta a conta ja esta feita.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpForesight {
    private static final TicketType<ChunkPos> SOON = TicketType.create("tpirateswg_vista", Comparator.comparingLong(ChunkPos::toLong), 100);
    private static final TicketType<ChunkPos> TRIP = TicketType.create("tpirateswg_viagem", Comparator.comparingLong(ChunkPos::toLong), 100);
    private static final double FAR = 2600;

    private record Trip(ServerPlayer p, ServerLevel l, ChunkPos at, int radius, long born, Runnable then) {}
    private static final List<Trip> TRIPS = new ArrayList<>();
    private static final LongOpenHashSet DONE = new LongOpenHashSet();
    private static ChunkPos now;
    private static long since;

    private SmpForesight() {}

    /** Leva a pessoa so depois que o destino existe. O servidor continua andando para os outros enquanto isso. */
    static void travel(ServerPlayer p, ServerLevel l, int x, int z, Runnable then) {
        TRIPS.removeIf(t -> t.p == p);
        var t = new Trip(p, l, new ChunkPos(x >> 4, z >> 4), 1, l.getGameTime(), then);
        if (there(t)) { then.run(); return; }
        l.getChunkSource().addRegionTicket(TRIP, t.at, 3, t.at);
        p.displayClientMessage(net.minecraft.network.chat.Component.literal("Preparando a ilha..."), true);
        TRIPS.add(t);
    }

    private static boolean there(Trip t) {
        for (int x = -t.radius; x <= t.radius; x++) for (int z = -t.radius; z <= t.radius; z++) if (t.l.getChunkSource().getChunkNow(t.at.x + x, t.at.z + z) == null) return false;
        return true;
    }

    @SubscribeEvent static void tick(ServerTickEvent.Post e) {
        int clock = e.getServer().getTickCount();
        if (!TRIPS.isEmpty() && clock % 5 == 0) for (var t : List.copyOf(TRIPS)) {
            if (t.p.hasDisconnected()) { TRIPS.remove(t); continue; }
            if (there(t)) { TRIPS.remove(t); t.then.run(); continue; }
            t.l.getChunkSource().addRegionTicket(TRIP, t.at, 3, t.at);
            if (clock % 20 == 0) t.p.displayClientMessage(net.minecraft.network.chat.Component.literal("Preparando a ilha" + ".".repeat(1 + clock / 20 % 3)), true);
        }
        if (clock % 40 != 17) return;
        var l = e.getServer().overworld();
        if (!(l.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen) || gen.naturalBiomes().chart() == null) return;
        if (now != null) {
            if (l.getChunkSource().getChunkNow(now.x, now.z) == null && l.getGameTime() - since < 6000) { l.getChunkSource().addRegionTicket(SOON, now, 0, now); return; }
            now = null;
        }
        // Servidor apertado cuida primeiro de quem esta jogando.
        if (e.getServer().getAverageTickTimeNanos() > 45_000_000L) return;
        ChunkPos best = null;
        double near = FAR * FAR;
        for (var p : l.players()) for (var s : (Iterable<SmpAtlas.Site>) gen.naturalBiomes().chart().sites()::iterator) {
            var at = new ChunkPos(s.island().x() >> 4, s.island().z() >> 4);
            if (DONE.contains(at.toLong())) continue;
            double dx = s.island().x() - p.getX(), dz = s.island().z() - p.getZ(), d = dx * dx + dz * dz;
            if (d < near) { near = d; best = at; }
        }
        if (best == null) return;
        DONE.add(best.toLong());
        now = best;
        since = l.getGameTime();
        l.getChunkSource().addRegionTicket(SOON, now, 0, now);
    }

    @SubscribeEvent static void stop(ServerStoppedEvent e) { TRIPS.clear(); DONE.clear(); now = null; }
}
