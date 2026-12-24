package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/**
 * Descida em trilho pela Garganta do Vulcão. Quem entra no lago de lava pelo canal é conduzido pelo túnel,
 * para dentro da fumaça; ali o conjunto inteiro é transladado para a agulha do Inferno e fica parado na
 * fumaça até o cliente de cada tripulante ter o terreno ao redor. Depois sai pela face da agulha e desce a
 * calha direto para o Rio de Lava reto até o Núcleo. A volta é o mesmo trajeto ao contrário, entrando na calha pelo rio.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpVolcanoRide {
    private static final TicketType<UUID> RIDE = TicketType.create("tpirateswg:volcano_ride", UUID::compareTo); // sem prazo: com 200 ticks expirava antes do salto e o Sable descarregava o navio
    private static final double FOG_BEFORE = 170, FOG_AFTER = 60;
    private static final Map<UUID, Ride> RIDES = new HashMap<>();
    private static final Map<UUID, Vec3> LAST = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    private SmpVolcanoRide() {}

    // ------------------------------------------------------------------ quem viaja

    interface Carrier {
        UUID key();
        Vec3 position();
        boolean valid();
        List<ServerPlayer> crew();
        /** Passo pequeno: o Sable leva quem está em pé no convés. */
        void step(Vec3 to, Vec3 velocity);
        /** Salto da troca de reino, sem desmontar ninguém. */
        boolean jump(BlockPos shift, List<ServerPlayer> crew);
        void release(Vec3 velocity);
    }

    static final class ShipCarrier implements Carrier {
        final ServerSubLevel ship;
        final Quaterniond orientation;
        final Quaterniond tilt = new Quaterniond();
        ShipCarrier(ServerSubLevel ship) {
            this.ship = ship;
            orientation = new Quaterniond(ship.logicalPose().orientation());
        }
        /** Inclina o casco na direção da rampa, suavemente. */
        private Quaterniond pose(Vec3 velocity) {
            var target = new Quaterniond();
            double h = Math.hypot(velocity.x, velocity.z);
            if (h > 1e-3 && velocity.length() > 1e-3) {
                var flat = new Vector3d(velocity.x / h, 0, velocity.z / h);
                var along = new Vector3d(velocity.x, velocity.y, velocity.z).normalize();
                target.rotationTo(flat, along);
            }
            tilt.slerp(target, .12);
            return new Quaterniond(tilt).mul(orientation);
        }
        public UUID key() { return ship.getUniqueId(); }
        public Vec3 position() { var p = ship.logicalPose().position(); return new Vec3(p.x(), p.y(), p.z()); }
        public boolean valid() { return !ship.isRemoved(); }
        public List<ServerPlayer> crew() {
            var parts = parts();
            var list = new ArrayList<ServerPlayer>();
            for (var p : ship.getLevel().players()) {
                var t = Sable.HELPER.getTrackingOrVehicleSubLevel(p);
                if (t instanceof ServerSubLevel s && parts.contains(s)) list.add(p);
            }
            return list;
        }
        private Set<ServerSubLevel> parts() {
            var set = new HashSet<ServerSubLevel>();
            for (var part : SubLevelHelper.getConnectedChain(ship)) if (part instanceof ServerSubLevel s) set.add(s);
            set.add(ship);
            return set;
        }
        public void step(Vec3 to, Vec3 velocity) {
            Vec3 d = to.subtract(position());
            var lin = new Vector3d(velocity.x, velocity.y, velocity.z);
            var shipPose = pose(velocity);
            for (var part : parts()) {
                var body = RigidBodyHandle.of(part);
                if (!body.isValid()) continue;
                var p = part.logicalPose().position();
                var o = part == ship ? shipPose : new Quaterniond(part.logicalPose().orientation());
                body.teleport(new Vector3d(p.x() + d.x, p.y() + d.y, p.z() + d.z), o);
                part.updateBoundingBox();
                part.forceUpdateGlobalBounds();
                var dv = new Vector3d(lin).sub(body.getLinearVelocity(new Vector3d()));
                var dw = new Vector3d(body.getAngularVelocity(new Vector3d())).negate();
                body.addLinearAndAngularVelocity(dv, dw);
            }
        }
        public boolean jump(BlockPos s, List<ServerPlayer> crew) { return SmpTransit.translateAssembly(ship, s.getX(), s.getY(), s.getZ(), crew); }
        public void release(Vec3 velocity) { tilt.identity(); step(position(), velocity); }
    }

    static final class EntityCarrier implements Carrier {
        final Entity root;
        final boolean wasInvulnerable;
        EntityCarrier(Entity root) { this.root = root; wasInvulnerable = root.isInvulnerable(); }
        public UUID key() { return root.getUUID(); }
        public Vec3 position() { return root.position(); }
        public boolean valid() { return root.isAlive() && !root.isRemoved(); }
        public List<ServerPlayer> crew() {
            var list = new ArrayList<ServerPlayer>();
            if (root instanceof ServerPlayer p) list.add(p);
            for (var e : root.getIndirectPassengers()) if (e instanceof ServerPlayer p) list.add(p);
            return list;
        }
        /** Quem move o barco, a montaria ou o corpo é o cliente. */
        private ServerPlayer driver() {
            if (root instanceof ServerPlayer p) return p;
            return root.getControllingPassenger() instanceof ServerPlayer p ? p : null;
        }
        /** Sem imunidade: so evita dano de queda falso por ser movido pelo trilho. */
        private void protect() {
            // Sem fisica no servidor durante o trilho: o servidor aceita a posicao que o cliente que dirige
            // relata, em vez de recalcular colisao e devolver o barco (os avisos 'moved wrongly').
            root.noPhysics = true;
            root.fallDistance = 0;
            for (var e : root.getIndirectPassengers()) e.fallDistance = 0;
        }
        public void step(Vec3 to, Vec3 velocity) {
            protect();
            Vec3 v = velocity.scale(1 / 20.0);
            var d = driver();
            if (d != null && NetworkRegistry.hasChannel(d.connection, SmpVolcanoPath.TYPE.id())) {
                PacketDistributor.sendToPlayer(d, new SmpVolcanoPath(true, to.x, to.y, to.z, v.x, v.y, v.z));
                // O servidor recebe a posição do próprio cliente. Mover o barco aqui também fazia o servidor
                // somar o passo duas vezes e recusar cada pacote ('moved wrongly', milhões de avisos).
                return;
            }
            Vec3 delta = to.subtract(root.position());
            SmpVolcanoGate.translateEntity(root, delta.x, delta.y, delta.z, v);
        }
        public boolean jump(BlockPos s, List<ServerPlayer> crew) {
            protect();
            boolean ok;
            if (root instanceof ServerPlayer) {
                ok = SmpVolcanoGate.translateEntity(root, s.getX(), s.getY(), s.getZ(), Vec3.ZERO);
            } else {
                // Como o /tp do jogo com veículo: no mesmo tick move o veículo, leva cada jogador e o
                // recoloca no mesmo assento. Na fumaça, o cliente não chega a desenhar um tick fora do barco.
                var riders = new ArrayList<Entity>(root.getPassengers());
                var level = (ServerLevel) root.level();
                root.ejectPassengers();
                root.teleportTo(root.getX() + s.getX(), root.getY() + s.getY(), root.getZ() + s.getZ());
                for (var rider : riders) {
                    if (rider instanceof ServerPlayer p) {
                        p.teleportTo(level, p.getX() + s.getX(), p.getY() + s.getY(), p.getZ() + s.getZ(), p.getYRot(), p.getXRot());
                    } else {
                        rider.teleportTo(rider.getX() + s.getX(), rider.getY() + s.getY(), rider.getZ() + s.getZ());
                    }
                    rider.startRiding(root, true);
                    rider.fallDistance = 0;
                }
                ok = true;
            }
            var d = driver();
            // O cliente que dirige recebe a nova posicao antes de relatar a antiga de novo.
            if (d != null && NetworkRegistry.hasChannel(d.connection, SmpVolcanoPath.TYPE.id()))
                PacketDistributor.sendToPlayer(d, new SmpVolcanoPath(true, root.getX(), root.getY(), root.getZ(), 0, 0, 0));
            return ok;
        }
        public void release(Vec3 velocity) {
            Vec3 v = velocity.scale(1 / 20.0);
            var d = driver();
            if (d != null && NetworkRegistry.hasChannel(d.connection, SmpVolcanoPath.TYPE.id()))
                PacketDistributor.sendToPlayer(d, new SmpVolcanoPath(false, root.getX(), root.getY(), root.getZ(), v.x, v.y, v.z));
            root.noPhysics = false;
            root.setDeltaMovement(v);
            root.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ trajeto

    static final class Ride {
        final Carrier carrier;
        final List<Vec3> points;
        final double[] at;
        final int jumpIndex;
        final BlockPos shift;
        double s, speed = 6;
        int hold = -1;
        float fog = -1, shake = -1;
        final List<ServerPlayer> crew = new ArrayList<>();
        int lonely;
        /** Tripulantes em pé no navio, presos ao convés no cliente logo depois do salto. */
        final Map<ServerPlayer, Vec3> pins = new HashMap<>();
        final Map<ServerPlayer, net.minecraft.world.entity.decoration.ArmorStand> seats = new HashMap<>();
        boolean unpin;
        int waited;
        /** Relogio de verdade: com o servidor lento a viagem anda o mesmo tanto por segundo e nenhuma espera se estica. */
        long clock = System.nanoTime(), stopped, blocked;
        double dt = .05;
        int astray;
        /** Chunks presos agora: em volta do veículo, à frente dele, no salto e na chegada. */
        final java.util.Set<ChunkPos> held = new java.util.HashSet<>();

        /** Tripulação fixada no início; só conta quem segue vivo, conectado e perto do veículo. */
        List<ServerPlayer> crew() {
            Vec3 at = carrier.position();
            var live = new ArrayList<ServerPlayer>();
            for (var p : crew)
                if (p.isAlive() && !p.hasDisconnected() && p.position().distanceTo(at) < 24) live.add(p);
            return live;
        }

        Ride(Carrier carrier, List<Vec3> points, int jumpIndex, BlockPos shift) {
            this.carrier = carrier;
            this.points = points;
            this.jumpIndex = jumpIndex;
            this.shift = shift;
            at = new double[points.size()];
            for (int i = 1; i < points.size(); i++) at[i] = at[i - 1] + points.get(i).distanceTo(points.get(i - 1));
        }

        double jumpAt() { return at[jumpIndex]; }
        double total() { return at[at.length - 1]; }

        Vec3 point(double s) {
            for (int i = 1; i < points.size(); i++) {
                if (i == jumpIndex + 1) continue; // o salto não é percorrido
                if (s <= at[i] || i == points.size() - 1) {
                    double t = at[i] == at[i - 1] ? 1 : Math.clamp((s - at[i - 1]) / (at[i] - at[i - 1]), 0, 1);
                    return points.get(i - 1).lerp(points.get(i), t);
                }
            }
            return points.getLast();
        }

        Vec3 tangent(double s) {
            Vec3 a = point(Math.max(0, s - .5)), b = point(Math.min(total(), s + .5));
            Vec3 d = b.subtract(a);
            return d.lengthSqr() < 1e-6 || d.length() > 4 ? Vec3.ZERO : d.normalize();
        }

        /** Distância percorrida até o salto (negativa antes, positiva depois). */
        double fromJump(double s) {
            return s <= at[jumpIndex] ? s - at[jumpIndex] : s - at[jumpIndex + 1];
        }

        double targetSpeed(double s) {
            double fromJump = fromJump(s);
            if (fromJump > -FOG_BEFORE && fromJump < FOG_AFTER) return 9;
            if (s < at[1]) return 9;
            if (s > at[at.length - 2]) return 10;
            return fromJump > 0 == hellward() ? 24 : 19;
        }

        /** Rumo ao Inferno: depois do salto o trilho fica no X do Inferno. */
        boolean hellward() { return shift.getX() < 0; }

        private static double ramp(double v, double a, double b, double from, double to) {
            double t = Math.clamp((v - a) / (b - a), 0, 1);
            return from + (to - from) * t * t * (3 - 2 * t);
        }

        float fog(double s) {
            if (hold >= 0) return 1;
            // Autor 22/12: fumaca densa desde o embarque; fecha antes do salto e rareia ja dentro do Inferno.
            double d = fromJump(s);
            if (hellward()) {
                if (d < 0) return (float) (Math.min(1, s / 40) * ramp(d, -300, -45, .34, 1));
                // A cortina abre logo: um minuto inteiro sem ver nada parecia que o jogo tinha travado.
                return (float) (d < 80 ? ramp(d, 12, 80, 1, .3) : ramp(d, 80, 190, .3, 0));
            }
            if (d < 0) return (float) (d > -140 ? ramp(d, -140, -25, .42, 1) : ramp(d, -430, -140, 0, .42));
            double left = total() - s;
            return (float) (Math.min(1, left / 40) * ramp(d, 45, 300, 1, .34));
        }
    }

    static Ride forward(SmpAtlas.Chart c, Carrier carrier) {
        // Os pontos depois do salto estão no Inferno; o salto liga a2 a b0 (mesma distância percorrida).
        Vec3 a2 = SmpVolcanoGate.a2(c), b0 = SmpVolcanoGate.b0(c);
        var pts = List.of(carrier.position(), SmpVolcanoGate.a1(c), a2, b0, SmpVolcanoGate.b1(c),
                SmpVolcanoGate.b2(c), SmpVolcanoGate.b3(c));
        return new Ride(carrier, pts, 2, SmpVolcanoGate.shift(c));
    }

    static Ride back(SmpAtlas.Chart c, Carrier carrier) {
        BlockPos s = SmpVolcanoGate.shift(c);
        var pts = List.of(carrier.position(), SmpVolcanoGate.b2(c), SmpVolcanoGate.b1(c), SmpVolcanoGate.b0(c),
                SmpVolcanoGate.a2(c), SmpVolcanoGate.a1(c), SmpVolcanoGate.a0(c).add(0, 0, 18));
        return new Ride(carrier, pts, 3, new BlockPos(-s.getX(), -s.getY(), -s.getZ()));
    }

    // ------------------------------------------------------------------ laço do servidor

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel level = event.getServer().getLevel(Level.OVERWORLD);
        if (level == null || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        var chart = gen.naturalBiomes().chart();
        if (chart == null || chart.atlas.version() != 2) return;
        long now = level.getGameTime();

        // 1. Novas descidas
        Set<UUID> seen = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            Carrier carrier = carrier(player);
            if (carrier == null || !seen.add(carrier.key()) || RIDES.containsKey(carrier.key())) continue;
            Vec3 p = carrier.position();
            Vec3 last = LAST.put(carrier.key(), p);
            if (last == null || COOLDOWN.getOrDefault(carrier.key(), 0L) > now) continue;
            boolean hell = chart.atlas.realm((int) Math.floor(p.x)) == SmpAtlas.HELL;
            if (!hell && Math.abs(p.x - chart.volcanoX) <= SmpVolcanoGate.CHANNEL + 2 && p.y > 56 && p.y < 72
                    && p.z <= chart.volcanoZ + SmpVolcanoGate.PIT + 10 && p.z >= chart.volcanoZ + SmpVolcanoGate.PIT + 2
                    && p.z < last.z) {
                start(level, forward(chart, carrier));
            } else if (hell && Math.abs(p.x - chart.hellEntryX) <= SmpVolcanoGate.TUBE + 1 && p.y > 40 && p.y < 74
                    && p.z >= SmpVolcanoGate.b2(chart).z - 16 && p.z <= SmpVolcanoGate.b2(chart).z - 4 && p.z > last.z) {
                start(level, back(chart, carrier));
            }
        }
        if (now % 200 == 0) LAST.keySet().retainAll(seen);

        // 2. Descidas em curso
        var more = new ArrayList<Ride>();
        for (var it = RIDES.values().iterator(); it.hasNext(); ) {
            Ride ride = it.next();
            boolean broke = !ride.carrier.valid() && ride.carrier instanceof EntityCarrier e && !(e.root instanceof ServerPlayer);
            if (!advance(level, ride)) {
                if (broke) afoot(ride, more);
                if (ride.s < ride.total()) { ride.carrier.release(Vec3.ZERO); ride.unpin = true; pin(ride); }
                it.remove();
                COOLDOWN.put(ride.carrier.key(), now + 60);
                for (var held : ride.held) level.getChunkSource().removeRegionTicket(RIDE, held, 3, ride.carrier.key());
                ride.held.clear();
                for (var p : ride.crew) if (more.stream().noneMatch(r -> r.crew.contains(p))) smoke(p, 0, 0);
            }
        }
        for (var ride : more) { RIDES.put(ride.carrier.key(), ride); hold(level, ride); tpirateswg.LOGGER.warn("SMP volcano ride goes on without the boat {}", ride.carrier.key()); }
    }

    /** O barco quebrou no caminho: quem estava nele termina a descida em vez de ficar preso no meio do túnel. */
    private static void afoot(Ride ride, List<Ride> more) {
        for (var p : ride.crew()) {
            var next = new Ride(new EntityCarrier(p), ride.points, ride.jumpIndex, ride.shift);
            next.s = ride.s; next.speed = ride.speed; next.hold = ride.hold; next.stopped = ride.stopped;
            next.crew.add(p);
            more.add(next);
        }
    }

    private static Carrier carrier(ServerPlayer player) {
        // Quem vai no assento invisível de um navio em viagem já está sendo levado por essa viagem.
        if (player.getVehicle() != null && player.getVehicle().getTags().contains("tpirateswg_volcano_seat")) return null;
        if (ModList.get().isLoaded("sable")) {
            try {
                if (Sable.HELPER.getTrackingOrVehicleSubLevel(player) instanceof ServerSubLevel ship) return new ShipCarrier(ship);
            } catch (Throwable ignored) {
            }
        }
        return new EntityCarrier(player.getRootVehicle());
    }

    private static void start(ServerLevel level, Ride ride) {
        ride.crew.addAll(ride.carrier.crew());
        if (ride.carrier instanceof ShipCarrier) {
            // Tripulante em pé fica preso ao convés no próprio cliente a viagem toda: na subida, na troca e
            // enquanto o navio ainda não apareceu do outro lado, o Sable sozinho deixava o jogador para trás.
            for (var p : ride.crew) if (!p.isPassenger()) ride.pins.put(p, p.position().subtract(ride.carrier.position()));
        }
        RIDES.put(ride.carrier.key(), ride);
        hold(level, ride);
        tpirateswg.LOGGER.warn("SMP volcano ride start {} {} m", ride.carrier.key(), (int) ride.total());
    }

    /**
     * Prende os chunks do trecho. Só o destino preso não bastava: no meio do túnel o navio dependia da visão do
     * jogador, que logo depois do salto ainda está carregando, e o Sable descarregava o navio.
     */
    private static void hold(ServerLevel level, Ride ride) {
        var want = new java.util.HashSet<ChunkPos>();
        // A cada 2 chunks: o nível que mantém navio e entidades vivos só alcança 1 chunk em volta de cada reserva.
        for (double ahead = 0; ahead <= 128; ahead += 32)
            want.add(new ChunkPos(BlockPos.containing(ride.point(Math.min(ride.total(), ride.s + ahead)))));
        want.add(new ChunkPos(BlockPos.containing(ride.points.getLast())));
        if (ride.s <= ride.jumpAt()) for (double after = 0; after <= 128; after += 32)
            want.add(new ChunkPos(BlockPos.containing(ride.point(ride.at[ride.jumpIndex + 1] + .01 + after))));
        for (var cp : want) if (ride.held.add(cp)) level.getChunkSource().addRegionTicket(RIDE, cp, 3, ride.carrier.key());
        ride.held.removeIf(cp -> {
            if (want.contains(cp)) return false;
            level.getChunkSource().removeRegionTicket(RIDE, cp, 3, ride.carrier.key());
            return true;
        });
    }

    /** Terreno pronto sob o próximo trecho? */
    private static boolean loadedAhead(ServerLevel level, Ride ride) {
        for (double ahead = 8; ahead <= 40; ahead += 16) {
            var at = BlockPos.containing(ride.point(Math.min(ride.total(), ride.s + ahead)));
            if (level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) == null) return false;
        }
        return true;
    }

    /** @return false quando a descida terminou ou foi abandonada. */
    private static boolean advance(ServerLevel level, Ride ride) {
        Carrier c = ride.carrier;
        if (!c.valid()) { tpirateswg.LOGGER.warn("SMP volcano ride vehicle gone {}", c.key()); return false; }
        var crew = ride.crew();
        if (crew.isEmpty()) {
            if (++ride.lonely > 40) { tpirateswg.LOGGER.warn("SMP volcano ride lost its crew {}", c.key()); return false; }
        } else ride.lonely = 0;
        for (var p : crew) p.fallDistance = 0;
        long nano = System.nanoTime();
        ride.dt = Math.clamp((nano - ride.clock) / 1e9, .05, .3);
        ride.clock = nano;
        // Mudou de modo ou foi levado para outro lugar no meio da descida: a viagem acaba ali, sem puxar de volta.
        if (c instanceof EntityCarrier e && (e.root.isSpectator() || e.position().distanceTo(ride.point(ride.s)) > 60 && ++ride.astray > 30)) { tpirateswg.LOGGER.warn("SMP volcano ride left behind {}", c.key()); return false; }
        if (c.position().distanceTo(ride.point(ride.s)) <= 60) ride.astray = 0;
        pin(ride);
        if (level.getGameTime() % 10 == 0) hold(level, ride);
        if (ride.hold >= 0) {
            // Parado na fumaça até cada cliente ter recebido os chunks em volta.
            if (ride.hold++ == 0) ride.stopped = nano;
            c.step(ride.point(ride.s), Vec3.ZERO);
            if (ride.hold < 10 || (nano - ride.stopped < 10_000_000_000L && !(crewHasTerrain(crew) && loadedAhead(level, ride)))) return true;
            tpirateswg.LOGGER.warn("SMP volcano ride terrain ready after {} ticks", ride.hold);
            ride.hold = -1;
            ride.speed = 4;
        }
        boolean late = false;
        if (loadedAhead(level, ride)) ride.waited = 0;
        else if (ride.waited++ == 0) ride.blocked = nano;
        else if ((late = nano - ride.blocked > 8_000_000_000L) && ride.waited % 100 == 0) tpirateswg.LOGGER.warn("SMP volcano ride terrain still missing near {}, going on", ride.point(ride.s));
        if (ride.waited > 0 && !late) { // freia e espera o terreno em vez de entrar no vazio
            ride.speed = Math.max(0, ride.speed - .8);
            if (ride.speed < .5) {
                c.step(ride.point(ride.s), Vec3.ZERO);
                sendFog(ride);
                return true;
            }
        }
        double next = ride.s + ride.speed * ride.dt;
        if (ride.s < ride.jumpAt() && next >= ride.jumpAt()) {
            Vec3 there = ride.point(ride.jumpAt());
            c.step(there, Vec3.ZERO);
            if (!c.jump(ride.shift, crew)) {
                tpirateswg.LOGGER.warn("SMP volcano ride refused jump {}", c.key());
                return false;
            }
            ride.s = ride.at[ride.jumpIndex + 1];
            ride.hold = 0;
            sendFog(ride);
            return true;
        }
        ride.s = Math.min(next, ride.total());
        double want = ride.targetSpeed(ride.s);
        ride.speed += Math.clamp(want - ride.speed, -.6, .4);
        Vec3 velocity = ride.tangent(ride.s).scale(ride.speed);
        c.step(ride.point(ride.s), velocity);
        sendFog(ride);
        if (ride.s >= ride.total()) {
            pin(ride); // solta o tripulante com a velocidade do navio
            Vec3 dir = ride.tangent(ride.total() - 1);
            c.release(new Vec3(dir.x, 0, dir.z).scale(6));
            tpirateswg.LOGGER.warn("SMP volcano ride arrived {} at {}", c.key(), c.position());
            return false;
        }
        return true;
    }

    /**
     * Cada tripulante em pé no navio vai sentado num assento invisível que o servidor leva junto ao convés,
     * como um carrinho de mina: o cliente só interpola, sem depender do Sable carregar quem está em pé
     * (QA18/QA19: na subida da volta o jogador ficava para trás).
     */
    private static void pin(Ride ride) {
        if (ride.pins.isEmpty()) return;
        boolean done = ride.unpin || ride.s >= ride.total() || !ride.carrier.valid();
        Vec3 v = ride.tangent(Math.min(ride.s, ride.total() - 1)).scale(ride.speed / 20.0);
        if (done) {
            for (var e : ride.seats.entrySet()) {
                var p = e.getKey();
                if (p.getVehicle() == e.getValue()) p.stopRiding();
                e.getValue().discard();
                p.fallDistance = 0;
                if (ride.carrier.valid()) { p.setDeltaMovement(v.x, 0, v.z); p.hurtMarked = true; }
            }
            ride.seats.clear();
            ride.pins.clear();
            return;
        }
        Vec3 ship = ride.carrier.position();
        var level = (ServerLevel) ride.crew.getFirst().level();
        for (var it = ride.pins.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            var p = e.getKey();
            Vec3 at = ship.add(e.getValue()).add(0, SEAT_LIFT, 0);
            var seat = ride.seats.get(p);
            if (seat == null) {
                seat = EntityType.ARMOR_STAND.create(level);
                if (seat == null) { it.remove(); continue; }
                var tag = new net.minecraft.nbt.CompoundTag();
                tag.putBoolean("Marker", true);
                tag.putBoolean("Invisible", true);
                tag.putBoolean("NoGravity", true);
                tag.putBoolean("Invulnerable", true);
                seat.readAdditionalSaveData(tag);
                seat.setNoGravity(true);
                seat.setInvulnerable(true);
                seat.setInvisible(true);
                seat.addTag("tpirateswg_volcano_seat");
                seat.moveTo(at.x, at.y, at.z, p.getYRot(), 0);
                level.addFreshEntity(seat);
                p.startRiding(seat, true);
                ride.seats.put(p, seat);
                continue;
            }
            if (p.getVehicle() != seat) { // levantou de propósito: segue a pé
                seat.discard();
                ride.seats.remove(p);
                it.remove();
                continue;
            }
            p.fallDistance = 0;
            if (seat.position().distanceToSqr(at) > 256) { // salto da Garganta: leva assento e tripulante juntos
                p.stopRiding();
                seat.teleportTo(at.x, at.y, at.z);
                p.teleportTo(level, at.x, at.y, at.z, p.getYRot(), p.getXRot());
                p.startRiding(seat, true);
            } else {
                seat.setPos(at.x, at.y, at.z);
            }
        }
    }

    /** Altura do jogador sentado: o assento sobe o que o corpo desce ao sentar. */
    private static final double SEAT_LIFT = .6;

    /** Para o QA: o jogador vai sentado no assento do navio em viagem. */
    public static boolean pinned(ServerPlayer p) {
        for (var ride : RIDES.values()) {
            var seat = ride.seats.get(p);
            if (seat != null && p.getVehicle() == seat) return true;
        }
        return false;
    }

    private static boolean crewHasTerrain(List<ServerPlayer> crew) {
        for (var p : crew) {
            var view = p.getChunkTrackingView();
            int cx = p.getBlockX() >> 4, cz = p.getBlockZ() >> 4;
            for (int x = cx - 2; x <= cx + 2; x++) for (int z = cz - 2; z <= cz + 2; z++) {
                if (!view.contains(x, z) || p.connection.chunkSender.isPending(ChunkPos.asLong(x, z))) return false;
            }
        }
        return true;
    }

    private static void sendFog(Ride ride) {
        float f = ride.fog(ride.s);
        // Tremor: forte na fumaça, médio nas rampas, leve no lago e na doca.
        Vec3 t = ride.tangent(ride.s);
        float slope = (float) Math.min(1, Math.abs(t.y) * 3);
        float shake = ride.hold >= 0 ? .7f : Math.max(f, .25f + .45f * slope * (float) (ride.speed / 16));
        if (Math.abs(f - ride.fog) < .02f && Math.abs(shake - ride.shake) < .04f && f != 0 && f != 1) return;
        ride.fog = f;
        ride.shake = shake;
        for (var p : ride.crew()) smoke(p, f, shake);
    }

    static void smoke(ServerPlayer p, float strength, float shake) {
        if (NetworkRegistry.hasChannel(p.connection, SmpVolcanoSmoke.TYPE.id()))
            PacketDistributor.sendToPlayer(p, new SmpVolcanoSmoke(strength, shake));
    }

    static boolean riding(UUID key) {
        return RIDES.containsKey(key);
    }
}
