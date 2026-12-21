package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Portal do Vulcão sem tela de carregamento.
 *
 * <p>A cratera do Vulcão é um poço aberto até o mar, com um canal ao sul. Na entrada do Inferno existe
 * um gêmeo bloco a bloco do mesmo poço, deslocado exatamente {@code (hellEntryX - volcanoX, 0, 0)} e com
 * o canal ao norte, rumo ao Núcleo. Quem cruza o plano central do poço indo para o norte é transladado por
 * esse vetor (e volta indo para o sul pelo gêmeo). Como a geometria em volta é idêntica, a troca não se vê:
 * velocidade, rotação, assento e postura ficam como estavam. Navios Sable são transladados inteiros; quem
 * está sentado num assento do navio vive no espaço do lote e acompanha o casco sem ser tocado.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpVolcanoGate {
    /** Raio do poço aberto (água ao nível do mar). */
    static final int PIT = 44;
    /** Meia-largura do canal navegável. */
    static final int CHANNEL = 14;
    /** Alcova cega do lado oposto ao canal, para os dois poços serem idênticos vistos do centro. */
    static final int ALCOVE = 72;
    static final int FLOOR = 46;
    private static final int PRELOAD = 520;
    private static final TicketType<ChunkPos> TWIN = TicketType.create("tpirateswg:volcano_twin", (a, b) -> Long.compare(a.toLong(), b.toLong()));

    private static final Map<UUID, Double> LAST_Z = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();
    private static final Set<ChunkPos> TICKETS = new HashSet<>();

    private SmpVolcanoGate() {}

    // ------------------------------------------------------------------ geometria compartilhada

    /** Coluna do Vulcão em coordenadas relativas ao centro. {@code hellTwin} escolhe o lado do canal. */
    static SmpTerrain.Column column(int lx, int lz, int radius, long salt, boolean hellTwin) {
        double d = Math.hypot(lx, lz);
        double r = d / radius;
        double n = NaturalIslands.noise(salt, lx / 37.0, lz / 37.0);
        int h = r < 1 ? (int) (63 + 118 * Math.min((1 - r) / .76, .48 + 2.2 * r) + n * 5) : 40;
        Block face = r < .22 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE;
        if (open(lx, lz, radius, hellTwin)) {
            // Paredes do poço e do canal descem a prumo até o fundo; o fundo fica sob a água.
            return new SmpTerrain.Column(-64, FLOOR + (int) Math.round(n * 2), Blocks.BASALT, Blocks.BASALT, Blocks.WATER, false);
        }
        return new SmpTerrain.Column(-64, h, Blocks.BASALT, face, Blocks.WATER, false);
    }

    static boolean open(int lx, int lz, int radius, boolean hellTwin) {
        if (lx * lx + lz * lz <= PIT * PIT) return true;
        if (Math.abs(lx) > CHANNEL) return false;
        int reach = radius + 40;
        // Superfície: canal ao sul (+Z), alcova ao norte. Inferno: canal ao norte (-Z), alcova ao sul.
        return hellTwin ? (lz <= 0 && lz >= -reach) || (lz >= 0 && lz <= ALCOVE)
                        : (lz >= 0 && lz <= reach) || (lz <= 0 && lz >= -ALCOVE);
    }

    static int twinRadius(SmpAtlas.Chart chart) {
        return (int) (chart.volcanoRadius * 1.05) + 48;
    }

    static boolean inHellTwin(SmpAtlas.Chart chart, int x, int z) {
        int r = twinRadius(chart);
        int dx = x - chart.hellEntryX, dz = z - chart.hellEntryZ;
        return dx * dx + (long) dz * dz <= (long) r * r || open(dx, dz, chart.volcanoRadius, true);
    }

    static long salt(SmpAtlas.Chart chart) {
        return chart.volcanoX * 341873128712L ^ chart.volcanoZ * 132897987541L ^ 0x564F4CL;
    }

    // ------------------------------------------------------------------ travessia

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel level = event.getServer().getLevel(Level.OVERWORLD);
        if (level == null || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        var chart = gen.naturalBiomes().chart();
        if (chart == null || chart.atlas.version() != 2) return;
        long now = level.getGameTime();
        int dx = chart.hellEntryX - chart.volcanoX, dz = chart.hellEntryZ - chart.volcanoZ;

        Set<ChunkPos> wanted = new HashSet<>();
        Set<UUID> handledShips = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            boolean hell = chart.atlas.realm((int) Math.floor(player.getX())) == SmpAtlas.HELL;
            double cx = hell ? chart.hellEntryX : chart.volcanoX, cz = hell ? chart.hellEntryZ : chart.volcanoZ;
            double near = Math.hypot(player.getX() - cx, player.getZ() - cz);
            if (near > PRELOAD) continue;
            // O outro lado precisa estar carregado antes de a proa chegar ao plano.
            wanted.add(new ChunkPos(((int) Math.floor(hell ? chart.volcanoX : chart.hellEntryX)) >> 4,
                    ((int) Math.floor(hell ? chart.volcanoZ : chart.hellEntryZ)) >> 4));

            ServerSubLevel ship = sableShip(player);
            Entity mover = ship != null ? null : player.getRootVehicle();
            UUID key = ship != null ? ship.getUniqueId() : mover.getUUID();
            if (ship != null && !handledShips.add(key)) continue;
            double x = ship != null ? ship.logicalPose().position().x() : mover.getX();
            double y = ship != null ? ship.logicalPose().position().y() : mover.getY();
            double z = ship != null ? ship.logicalPose().position().z() : mover.getZ();
            Double last = LAST_Z.put(key, z);
            if (last == null || COOLDOWN.getOrDefault(key, 0L) > now) continue;
            if (Math.abs(x - cx) > PIT || y < 40 || y > 150) continue;
            // Superfície: atravessa indo para o norte (-Z). Inferno: volta indo para o sul (+Z).
            boolean crossed = hell ? last < cz && z >= cz : last > cz && z <= cz;
            if (!crossed) continue;
            int sx = hell ? -dx : dx, sz = hell ? -dz : dz;
            if (!destinationLoaded(level, x + sx, z + sz)) continue;
            boolean ok = ship != null ? SmpTransit.translateAssembly(ship, sx, 0, sz) : translateEntity(mover, sx, sz);
            if (ok) {
                COOLDOWN.put(key, now + 40L);
                LAST_Z.put(key, z + sz);
                tpirateswg.LOGGER.info("SMP volcano gate {} {} -> {}", ship != null ? "ship" : mover.getType(), key,
                        hell ? "surface" : "hell");
            }
        }
        // Mantém o gêmeo carregado só enquanto alguém está perto de um dos lados.
        for (var it = TICKETS.iterator(); it.hasNext(); ) {
            var pos = it.next();
            if (!wanted.contains(pos)) {
                level.getChunkSource().removeRegionTicket(TWIN, pos, 4, pos);
                it.remove();
            }
        }
        for (var pos : wanted) if (TICKETS.add(pos)) level.getChunkSource().addRegionTicket(TWIN, pos, 4, pos);
        if ((now % 1200L) == 0L) LAST_Z.keySet().removeIf(k -> !COOLDOWN.containsKey(k) && LAST_Z.size() > 256);
    }

    private static boolean destinationLoaded(ServerLevel level, double x, double z) {
        int cx = ((int) Math.floor(x)) >> 4, cz = ((int) Math.floor(z)) >> 4;
        for (int i = cx - 2; i <= cx + 2; i++) for (int j = cz - 2; j <= cz + 2; j++) {
            if (level.getChunkSource().getChunkNow(i, j) == null || !level.areEntitiesLoaded(ChunkPos.asLong(i, j))) return false;
        }
        return true;
    }

    private static ServerSubLevel sableShip(ServerPlayer player) {
        if (!ModList.get().isLoaded("sable")) return null;
        try {
            return Sable.HELPER.getTrackingOrVehicleSubLevel(player) instanceof ServerSubLevel s ? s : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Barco, cavalo ou jogador a pé: translada a raiz com os passageiros, sem desmontar ninguém. */
    static boolean translateEntity(Entity root, int dx, int dz) {
        var riders = root.getIndirectPassengers();
        var velocity = root.getDeltaMovement();
        if (root instanceof ServerPlayer player) {
            relativeTeleport(player, dx, dz);
        } else {
            root.teleportTo(root.getX() + dx, root.getY(), root.getZ() + dz);
            root.setDeltaMovement(velocity);
            root.hurtMarked = true;
            // Barco ou montaria guiados pelo cliente: o cliente só aceita a nova posição por este pacote.
            if (root.getControllingPassenger() instanceof ServerPlayer driver)
                driver.connection.send(new net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket(root));
        }
        for (Entity rider : riders) {
            if (rider instanceof ServerPlayer p) p.serverLevel().getChunkSource().move(p);
        }
        return true;
    }

    /** Teleporte relativo em todos os eixos: o cliente soma o deslocamento e mantém velocidade e olhar. */
    static void relativeTeleport(ServerPlayer player, double dx, double dz) {
        player.fallDistance = 0;
        player.connection.teleport(player.getX() + dx, player.getY(), player.getZ() + dz,
                player.getYRot(), player.getXRot(), EnumSet.allOf(RelativeMovement.class));
        player.serverLevel().getChunkSource().move(player);
    }
}
