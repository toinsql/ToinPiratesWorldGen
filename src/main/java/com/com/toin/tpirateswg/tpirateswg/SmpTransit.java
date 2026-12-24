package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/** Same-level translation of a small connected assembly. Public routes remain disabled. */
final class SmpTransit {
    private static final TicketType<UUID> ARRIVAL = TicketType.create("tpirateswg:smp_arrival", UUID::compareTo, 3200);

    /** One short-lived ticket per crossing. Poll on later server ticks, never block on a chunk future. */
    /** Cabe um navio de uns cem blocos com folga. */
    private static final int REACH = 6;

    static final class Destination implements AutoCloseable {
        private final ServerLevel level;
        private final ChunkPos chunk;
        private final UUID ticket = UUID.randomUUID();
        private final long deadline;
        private boolean closed;

        Destination(ServerLevel level, BlockPos target, int preparationTicks) {
            if (preparationTicks < 1 || preparationTicks > 2000) throw new IllegalArgumentException("Invalid timeout");
            if (!level.getServer().isSameThread() || !level.getWorldBorder().isWithinBounds(target)
                    || level.isOutsideBuildHeight(target)) throw new IllegalArgumentException("Invalid arrival point");
            this.level = level;
            chunk = new ChunkPos(target);
            deadline = level.getGameTime() + preparationTicks;
            level.getChunkSource().addRegionTicket(ARRIVAL, chunk, REACH, ticket);
        }

        boolean ready() {
            if (closed) return false;
            for (int x = chunk.x - 3; x <= chunk.x + 3; x++) for (int z = chunk.z - 3; z <= chunk.z + 3; z++) {
                // FULL terrain can precede the entity index. A collision query would then miss occupants.
                if (level.getChunkSource().getChunkNow(x, z) == null || !level.areEntitiesLoaded(ChunkPos.asLong(x, z))
                        || !level.isPositionEntityTicking(new BlockPos(x << 4, 0, z << 4))) return false;
            }
            return true;
        }

        boolean timedOut() {
            return level.getGameTime() >= deadline;
        }

        boolean unloaded() {
            if (!closed) return false;
            for (int x = chunk.x - 1; x <= chunk.x + 1; x++) for (int z = chunk.z - 1; z <= chunk.z + 1; z++) {
                if (level.getChunkSource().getChunkNow(x, z) != null) return false;
            }
            return true;
        }

        @Override
        public void close() {
            if (!closed) level.getChunkSource().removeRegionTicket(ARRIVAL, chunk, 3, ticket);
            closed = true;
        }
    }

    static boolean tryMoveEmptyRaft(ServerSubLevel ship, int dx, int dy, int dz) {
        if (!ship.getLevel().getServer().isSameThread() || ship.isRemoved()) return false;
        return move(ship, assembly(ship), List.of(), dx, dy, dz);
    }

    private static Set<ServerSubLevel> assembly(ServerSubLevel ship) {
        var parts = new java.util.HashSet<ServerSubLevel>();
        for (var part : SubLevelHelper.getConnectedChain(ship)) {
            if (!(part instanceof ServerSubLevel serverPart) || serverPart.getLevel() != ship.getLevel()
                    || serverPart.isRemoved()) return Set.of();
            parts.add(serverPart);
        }
        return Set.copyOf(parts);
    }

    private static AABB bounds(Set<ServerSubLevel> parts) {
        AABB result = null;
        for (var part : parts) {
            var box = part.boundingBox().toMojang();
            result = result == null ? box : result.minmax(box);
        }
        return result;
    }

    // The connected-chain API does not enumerate ropes or world constraints. Never detach these on jump.
    private static boolean hasUnsupportedLink(ServerSubLevel part) {
        for (var holder : part.getPlot().getLoadedChunks()) {
            for (var block : holder.getChunk().getBlockEntities().values()) {
                var id = BuiltInRegistries.BLOCK.getKey(block.getBlockState().getBlock()).toString();
                switch (id) {
                    case "sableseas:anchor" -> {
                        var state = block.saveWithoutMetadata(part.getLevel().registryAccess());
                        // Only the detached, raised winch can travel without moving a strand or head.
                        if (!"RAISED".equals(state.getString("State")) || state.getBoolean("HeadGroundLocked")
                                || !state.contains("OwnStrand") || state.getBoolean("OwnStrand")
                                || state.contains("HasRopeAttached") || state.contains("Strand")) return true;
                    }
                    case "sableseas:anchor_head", "sableseas:anchor_head_small",
                            "sableseas:anchor_head_large", "create_high_seas:anchor", "simulated:rope_connector",
                            "simulated:rope_winch", "simulated:docking_connector", "simulated:paired_docking_connector" -> {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    enum Result { WAITING, CANCELLED, ARRIVED }

    /** Bind the crew to their current sessions, but let them walk while chunks load. */
    static final class Crossing implements AutoCloseable {
        private final ServerSubLevel ship;
        private final Set<ServerSubLevel> parts;
        private final List<ServerPlayer> crew;
        private final BlockPos offset;
        private final Destination destination;
        private Result result = Result.WAITING;

        Crossing(ServerSubLevel ship, BlockPos offset, int timeout) {
            this.ship = ship;
            this.offset = offset.immutable();
            var level = ship.getLevel();
            if (!level.getServer().isSameThread() || ship.isRemoved()) throw new IllegalStateException("Invalid departure");
            parts = assembly(ship);
            crew = parts.contains(ship) ? level.getEntitiesOfClass(ServerPlayer.class, bounds(parts).inflate(1, 3, 1))
                    .stream().filter(p -> aboard(parts, p)).toList() : List.of();
            var pos = ship.logicalPose().position();
            var target = BlockPos.containing(pos.x(), pos.y(), pos.z()).offset(offset);
            if (crew.isEmpty() || !level.getWorldBorder().isWithinBounds(target) || level.isOutsideBuildHeight(target)) {
                result = Result.CANCELLED;
                destination = null;
                return;
            }
            destination = new Destination(level, target, timeout);
        }

        boolean launchNow(ServerPlayer owner) {
            return crew.contains(owner) && crew.stream().allMatch(p ->
                    NetworkRegistry.hasChannel(p.connection, SmpHullSync.TYPE.id())) && poll() == Result.ARRIVED;
        }

        Result poll() {
            if (result != Result.WAITING) return result;
            if (ship.isRemoved() || destination.timedOut() || crew.stream().anyMatch(p -> !aboard(parts, p))) {
                refused(ship, ship.isRemoved() ? "removed" : destination.timedOut() ? "timeout" : "crew changed");
                close();
            } else if (destination.ready()) {
                try {
                    if (!parts.equals(assembly(ship))) refused(ship, "assembly changed");
                    else if (move(ship, parts, crew, offset.getX(), offset.getY(), offset.getZ()))
                        result = Result.ARRIVED;
                } finally {
                    close();
                }
            }
            return result;
        }

        @Override
        public void close() {
            if (result == Result.WAITING) result = Result.CANCELLED;
            if (destination != null) destination.close();
        }
    }

    private static boolean aboard(Set<ServerSubLevel> parts, ServerPlayer p) {
        var tracked = Sable.HELPER.getTrackingSubLevel(p);
        return tracked != null && parts.contains(tracked) && p.level() == tracked.getLevel()
                && p.isAlive() && !p.hasDisconnected()
                && p.connection != null && p.connection.getConnection().isConnected()
                && p.getServer().getPlayerList().getPlayer(p.getUUID()) == p
                && !p.isSpectator() && !p.isSleeping() && !p.isPassenger() && !p.isVehicle();
    }

    private record Rider(ServerPlayer player, Vec3 feet, Vec3 velocity) {
        Rider(ServerPlayer player) {
            this(player, player.position(), player.getDeltaMovement());
        }

        void place(Vec3 at, List<Hull> hulls) {
            if (NetworkRegistry.hasChannel(player.connection, SmpHullSync.TYPE.id())) {
                for (var hull : hulls) {
                    var pos = hull.part.logicalPose().position();
                    PacketDistributor.sendToPlayer(player,
                            new SmpHullSync(hull.part.getUniqueId(), pos.x(), pos.y(), pos.z()));
                }
            }
            player.teleportTo(at.x, at.y, at.z);
            player.setDeltaMovement(velocity);
            if (player.position().distanceToSqr(at) > 1e-8) throw new IllegalStateException("Passenger missed deck");
            // A teleport acknowledgement does not update chunk tracking until the next movement packet.
            player.serverLevel().getChunkSource().move(player);
        }
    }

    private record Hull(ServerSubLevel part, RigidBodyHandle body, Vector3d origin, Quaterniond rotation,
                        Vector3d linear, Vector3d angular) {
        Hull(ServerSubLevel part, RigidBodyHandle body) {
            this(part, body, new Vector3d(part.logicalPose().position()), new Quaterniond(part.logicalPose().orientation()),
                    body.getLinearVelocity(new Vector3d()), body.getAngularVelocity(new Vector3d()));
        }

        boolean finite() {
            return origin.isFinite() && rotation.isFinite() && linear.isFinite() && angular.isFinite();
        }

        void place(int dx, int dy, int dz) {
            placeHull(part, body, new Vector3d(origin).add(dx, dy, dz), rotation, linear, angular);
        }
    }

    private static boolean refused(ServerSubLevel ship, String reason) {
        tpirateswg.LOGGER.info("SMP refused {} at {}: {}", ship.getUniqueId(), ship.logicalPose().position(), reason);
        return false;
    }

    private static boolean move(ServerSubLevel ship, Set<ServerSubLevel> parts, List<ServerPlayer> crew,
                                int dx, int dy, int dz) {
        var level = ship.getLevel();
        if (!level.getServer().isSameThread() || ship.isRemoved()) return false;
        var container = SubLevelContainer.getContainer(level);
        if (container == null || !parts.contains(ship)) return refused(ship, "missing assembly");
        var hull = bounds(parts);
        // Navio de verdade: mesma translacao do Portal do Vulcao, sem limite de tamanho, com o destino ja carregado.
        if (hull.getXsize() > 7 || hull.getYsize() > 4 || hull.getZsize() > 7) {
            var goal = hull.move(dx, dy, dz);
            for (int x = Mth.floor(goal.minX) >> 4; x <= Mth.floor(goal.maxX) >> 4; x++) for (int z = Mth.floor(goal.minZ) >> 4; z <= Mth.floor(goal.maxZ) >> 4; z++)
                if (level.getChunkSource().getChunkNow(x, z) == null) return refused(ship, "unloaded edge");
            return translateAssembly(ship, dx, dy, dz, crew);
        }
        for (var part : parts) {
            if (container.getSubLevel(part.getUniqueId()) != part || hasUnsupportedLink(part)) return refused(ship, "part or link");
        }
        var nearby = level.getEntities(null, hull.inflate(1, 3, 1));
        if (nearby.size() != crew.size() || !nearby.containsAll(crew)) return refused(ship, "unexpected occupants");
        var occupied = hull;
        for (var player : crew) {
            if (!aboard(parts, player)) return refused(ship, "player unavailable");
            occupied = occupied.minmax(player.getBoundingBox());
        }
        var target = occupied.move(dx, dy, dz).inflate(0.25);
        if (target.minY < level.getMinBuildHeight() || target.maxY >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(target)) return refused(ship, "outside world");
        // Collision queries may inspect neighboring blocks. Refuse before querying an unloaded edge.
        for (int x = (Mth.floor(target.minX) - 2) >> 4; x <= (Mth.floor(target.maxX) + 2) >> 4; x++) {
            for (int z = (Mth.floor(target.minZ) - 2) >> 4; z <= (Mth.floor(target.maxZ) + 2) >> 4; z++) {
                if (level.getChunkSource().getChunkNow(x, z) == null) return refused(ship, "unloaded edge");
            }
        }
        if (container.queryIntersecting(new BoundingBox3d(target)).iterator().hasNext()) return refused(ship, "other ship");
        if (!level.getEntities(null, target).isEmpty()) return refused(ship, "entity at destination");
        if (!level.noCollision(target)) return refused(ship, "terrain collision");
        var hulls = new ArrayList<Hull>(parts.size());
        for (var part : parts) {
            var body = RigidBodyHandle.of(part);
            if (!body.isValid()) return refused(ship, "invalid body");
            var snapshot = new Hull(part, body);
            if (!snapshot.finite()) return refused(ship, "nonfinite physics");
            hulls.add(snapshot);
        }
        // With unchanged orientation, translating the feet by the same vector preserves deck coordinates.
        var riders = crew.stream().map(Rider::new).toList();
        int attempted = 0;
        int moved = 0;
        try {
            for (var snapshot : hulls) {
                moved++;
                snapshot.place(dx, dy, dz);
            }
            for (var rider : riders) {
                attempted++;
                rider.place(rider.feet.add(dx, dy, dz), hulls);
            }
            return true;
        } catch (RuntimeException failure) {
            while (moved > 0) {
                try {
                    hulls.get(--moved).place(0, 0, 0);
                } catch (RuntimeException recovery) {
                    failure.addSuppressed(recovery);
                }
            }
            for (int i = 0; i < attempted; i++) {
                var rider = riders.get(i);
                try {
                    rider.place(rider.feet, hulls);
                } catch (RuntimeException recovery) {
                    failure.addSuppressed(recovery);
                }
            }
            tpirateswg.LOGGER.error("SMP crossing failed for {}", ship.getUniqueId(), failure);
            if (failure.getSuppressed().length > 0) throw failure;
            return false;
        }
    }

    /**
     * Portal do Vulcão: translada o conjunto inteiro, sem limite de tamanho, para um destino geometricamente
     * idêntico. Quem está sentado num assento do navio vive no lote do Sable e acompanha o casco; quem está
     * em pé no convés recebe um teleporte relativo, mantendo velocidade e olhar. Nada é desmontado.
     */
    static boolean translateAssembly(ServerSubLevel ship, int dx, int dy, int dz) {
        return translateAssembly(ship, dx, dy, dz, List.of());
    }

    /** {@code crew}: tripulantes da viagem que o Sable pode ter deixado de rastrear por um instante. */
    static boolean translateAssembly(ServerSubLevel ship, int dx, int dy, int dz, java.util.Collection<ServerPlayer> crew) {
        var level = ship.getLevel();
        if (!level.getServer().isSameThread() || ship.isRemoved()) return false;
        var parts = assembly(ship);
        var container = SubLevelContainer.getContainer(level);
        if (container == null || !parts.contains(ship)) return refused(ship, "missing assembly");
        FbStow.stow(ship);
        for (var part : parts) if (hasUnsupportedLink(part)) return refused(ship, "anchor or rope down");
        var hull = bounds(parts);
        var aboard = new ArrayList<net.minecraft.world.entity.Entity>();
        for (var e : level.getEntities(null, hull.inflate(2, 4, 2))) {
            if (e.isPassenger()) continue; // assento no lote segue o casco; outro veiculo vai com a raiz
            var tracked = Sable.HELPER.getTrackingSubLevel(e);
            if (tracked instanceof ServerSubLevel t && parts.contains(t)) aboard.add(e);
        }
        for (var p : crew) {
            if (!aboard.contains(p) && p.isAlive() && p.level() == level && !p.isPassenger()
                    && p.position().distanceTo(hull.getCenter()) < 24) aboard.add(p);
        }
        var hulls = new ArrayList<Hull>(parts.size());
        for (var part : parts) {
            var body = RigidBodyHandle.of(part);
            if (!body.isValid()) return refused(ship, "invalid body");
            var snapshot = new Hull(part, body);
            if (!snapshot.finite()) return refused(ship, "nonfinite physics");
            hulls.add(snapshot);
        }
        for (var snapshot : hulls) snapshot.place(dx, dy, dz);
        // Tripulante no assento da viagem: quem o leva e o assento, mas a tela dele tambem precisa saber que o casco pulou.
        for (var p : crew) if (!aboard.contains(p) && p.level() == level && NetworkRegistry.hasChannel(p.connection, SmpHullSync.TYPE.id())) for (var h : hulls) {
            var pos = h.part.logicalPose().position();
            PacketDistributor.sendToPlayer(p, new SmpHullSync(h.part.getUniqueId(), pos.x(), pos.y(), pos.z()));
        }
        for (var e : aboard) {
            if (e instanceof ServerPlayer p) {
                if (NetworkRegistry.hasChannel(p.connection, SmpHullSync.TYPE.id())) {
                    for (var h : hulls) {
                        var pos = h.part.logicalPose().position();
                        PacketDistributor.sendToPlayer(p, new SmpHullSync(h.part.getUniqueId(), pos.x(), pos.y(), pos.z()));
                    }
                }
                SmpVolcanoGate.relativeTeleport(p, dx, dy, dz);
            } else {
                SmpVolcanoGate.translateEntity(e, dx, dy, dz, e.getDeltaMovement());
            }
        }
        // Jogadores sentados no lote: a posicao no mundo mudou com o casco; atualiza o rastreio de chunks.
        for (var p : level.players()) {
            if (Sable.HELPER.getVehicleSubLevel(p) instanceof ServerSubLevel v && parts.contains(v))
                p.serverLevel().getChunkSource().move(p);
        }
        return true;
    }

    private static void placeHull(ServerSubLevel ship, RigidBodyHandle body, Vector3d position,
                                  Quaterniond orientation, Vector3d linear, Vector3d angular) {
        body.teleport(position, orientation);
        // Rapier updates logicalPose immediately. Sable's next player tick must not apply the jump again.
        ship.updateLastPose();
        ship.updateBoundingBox();
        ship.forceUpdateGlobalBounds();
        var dv = new Vector3d(linear).sub(body.getLinearVelocity(new Vector3d()));
        var dw = new Vector3d(angular).sub(body.getAngularVelocity(new Vector3d()));
        if (dv.lengthSquared() + dw.lengthSquared() > 1e-12) body.addLinearAndAngularVelocity(dv, dw);
        if (ship.logicalPose().position().distanceSquared(position) > 1e-8)
            throw new IllegalStateException("Sable missed destination");
    }
}
