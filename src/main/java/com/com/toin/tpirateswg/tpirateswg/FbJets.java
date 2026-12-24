package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3d;

/** Os Pilares do Ceu: num trecho aberto do Larimar o fundo do mar explode em colunas de agua que atiram o navio para as nuvens, a troco de furos no casco. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbJets {
    /** Quieto, avisando com bolhas, jorrando. */
    static final int QUIET = 440, WARN = 100, BLAST = 180, CYCLE = QUIET + WARN + BLAST, TOP = 268, WIDE = 11;
    private static final int COUNT = 6;
    static final int[][] SPREAD = {{0, 0}, {95, 40}, {-70, 85}, {-105, -45}, {25, -110}, {120, -75}};

    private static BlockPos spot;
    private static SmpAtlas.Chart known;
    private static final class Flight { ServerSubLevel ship; Vec3 from; int age, holes; double turn; SmpTransit.Destination ahead; int calm = -1, mode, still; double last; BlockPos to; List<ServerPlayer> crew; int hush, fog = -1, back; long step; boolean out; final Map<UUID, Vec3> seat = new HashMap<>(); final Map<UUID, net.minecraft.world.entity.decoration.ArmorStand> pins = new HashMap<>(); }
    private static final Map<UUID, Flight> FLIGHTS = new HashMap<>();

    private FbJets() {}

    static int phase(int i, long now) { return (int) Math.floorMod(now + i * 131L, CYCLE); }

    /** O vao de mar do Larimar mais largo perto da Ilha da Cachoeira, longe de qualquer praia. */
    static BlockPos spot(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return null;
        var chart = g.naturalBiomes().chart();
        if (chart == null || chart.atlas.version() != 2) return null;
        if (chart == known) return spot;
        known = chart;
        double best = -1e9;
        var land = chart.sites().map(s -> s.island()).filter(i -> chart.atlas.realm(i.x()) == SmpAtlas.SURFACE).toList();
        int e = chart.atlas.extent();
        for (int x = -e; x <= e; x += 250) for (int z = -e; z <= e; z += 250) {
            if (chart.atlas.region(x, z) != 1 || chart.atlas.region(x + 300, z) != 1 || chart.atlas.region(x - 300, z) != 1 || chart.atlas.region(x, z + 300) != 1 || chart.atlas.region(x, z - 300) != 1) continue;
            double free = 1e9;
            for (var i : land) free = Math.min(free, Math.hypot(i.x() - x, i.z() - z) - i.radius());
            double score = Math.min(free, 700) * 20 - Math.hypot(x - chart.waterfallX, z - chart.waterfallZ);
            if (free > 260 && score > best) { best = score; spot = new BlockPos(x, 63, z); }
        }
        com.mojang.logging.LogUtils.getLogger().info("Pilares do Ceu em {}", spot);
        return spot;
    }

    static List<BlockPos> jets(BlockPos s) {
        var out = new ArrayList<BlockPos>();
        for (int i = 0; i < COUNT; i++) out.add(s.offset(SPREAD[i][0], 0, SPREAD[i][1]));
        return out;
    }

    private static void tell(ServerPlayer p) {
        var s = spot(p.server.overworld());
        if (s != null) FbNet.send(p, "pilares", FbNet.tag("x", s.getX(), "z", s.getZ()));
    }
    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) tell(p); }
    @SubscribeEvent static void stop(ServerStoppedEvent e) { FLIGHTS.values().forEach(FbJets::drop); FLIGHTS.clear(); known = null; spot = null; }
    private static void drop(Flight f) { if (f.ahead != null) f.ahead.close(); }

    @SubscribeEvent static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (!FLIGHTS.isEmpty()) flights(level);
        long now = level.getGameTime();
        if (now % 2 != 0 || level.players().isEmpty()) return;
        var s = spot(level);
        if (s == null) return;
        List<ServerPlayer> near = null;
        for (var p : level.players()) if (Math.abs(p.getX() - s.getX()) < 420 && Math.abs(p.getZ() - s.getZ()) < 420) { if (near == null) near = new ArrayList<>(); near.add(p); }
        if (near == null) return;
        var jets = jets(s);
        for (int i = 0; i < COUNT; i++) {
            var at = jets.get(i);
            int t = phase(i, now);
            if (t < QUIET) continue;
            if (t < QUIET + WARN) {
                if ((t - QUIET) % 20 < 2) level.playSound(null, at, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.WEATHER, 6, .5f + (t - QUIET) / 160f);
                if ((t - QUIET) % 6 < 2) FbShow.at(level, ParticleTypes.BUBBLE_POP, at.getX() + .5, 63.2, at.getZ() + .5, 40, WIDE * .5, .1, WIDE * .5, .05);
                continue;
            }
            int b = t - QUIET - WARN;
            if (b < 2) {
                level.playSound(null, at, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.WEATHER, 12, .5f);
                level.playSound(null, at, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.WEATHER, 9, .6f);
                for (var p : near) FbNet.send(p, "tremor", FbNet.tag("f", (float) Math.max(.2, 2.6 - p.position().distanceTo(at.getCenter()) / 60)));
            }
            if (b % 20 < 2) level.playSound(null, at, SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, 5, .6f);
            if (b > BLAST - 40) continue;
            for (var p : near) {
                double d = Math.hypot(p.getX() - at.getX() - .5, p.getZ() - at.getZ() - .5);
                if (aboard(p.getUUID())) continue;
                if (d > WIDE + 6 || p.getY() > TOP || p.isSpectator() || p.getAbilities().flying) continue;
                if (ModList.get().isLoaded("sable") && Ships.launch(level, p, at)) continue;
                if (d > WIDE) continue;
                // Sem navio a coluna so cospe a pessoa de volta para o mar: o ceu nao deixa ninguem subir a nado.
                var out = new Vec3(p.getX() - at.getX() - .5, 0, p.getZ() - at.getZ() - .5).normalize();
                p.setDeltaMovement(out.x * 1.1, 1.5, out.z * 1.1);
                p.hurtMarked = true;
                p.fallDistance = 0;
                p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, false));
                if (now % 40 < 2) FbRoles.tell(p, "O pilar cuspiu você. Só um navio aguenta a subida.");
            }
        }
    }

    /** Travessia livre de navio: 1 sobe para o ceu por conta propria, 2 cai das nuvens de volta ao mar. */
    static boolean cross(ServerLevel level, ServerPlayer p, BlockPos to, boolean down) { return ModList.get().isLoaded("sable") && Ships.cross(level, p, to, down); }

    /** A pessoa esta presa ao conves, no meio da travessia. */
    static boolean aboard(UUID who) { for (var f : FLIGHTS.values()) if (f.pins.containsKey(who)) return true; return false; }

    private static boolean loose;
    /** Agachar no meio do ceu nao joga ninguem do navio. */
    @SubscribeEvent static void rise(net.neoforged.neoforge.event.entity.EntityMountEvent e) {
        if (!e.isDismounting() || loose || e.getLevel().isClientSide || !(e.getEntityMounting() instanceof ServerPlayer p) || !p.isAlive() || p.hasDisconnected()) return;
        for (var f : FLIGHTS.values()) if (f.pins.get(p.getUUID()) == e.getEntityBeingMounted() && !e.getEntityBeingMounted().isRemoved()) { e.setCanceled(true); return; }
    }

    static boolean flying(Object ship) { for (var f : FLIGHTS.values()) if (FbShips.Hull.parts(f.ship).contains(ship)) return true; return false; }
    @SubscribeEvent static void stopping(net.neoforged.neoforge.event.server.ServerStoppingEvent e) { if (ModList.get().isLoaded("sable")) { FLIGHTS.values().forEach(Ships::release); FbStow.tick(e.getServer().overworld(), true); } }

    static String qa() { var out = new StringBuilder(); for (var f : FLIGHTS.values()) out.append("[idade ").append(f.age).append(" furos ").append(f.holes).append(" calma ").append(f.calm).append("]"); return out.toString(); }

    private static void flights(ServerLevel level) {
        for (var it = FLIGHTS.entrySet().iterator(); it.hasNext(); ) {
            var f = it.next().getValue();
            if (Ships.fly(level, f)) { Ships.release(f); drop(f); it.remove(); }
        }
    }

    /** Separado para so carregar com o Sable. */
    private static final class Ships {
        static boolean launch(ServerLevel level, ServerPlayer p, BlockPos at) {
            if (!(Sable.HELPER.getTrackingOrVehicleSubLevel(p) instanceof ServerSubLevel ship)) return false;
            var parts = FbShips.Hull.parts(ship);
            for (var part : parts) if (FLIGHTS.containsKey(part.getUniqueId())) return true;
            if (FbShips.Hull.docked(ship)) return true;
            var chart = known;
            // Aberto, ao largo do Porto Celeste, na direcao com menos ilhas.
            var to = arrival(chart);
            var f = new Flight();
            f.ship = ship;
            f.to = to;
            var pos = ship.logicalPose().position();
            f.from = new Vec3(pos.x(), pos.y(), pos.z());
            f.turn = level.random.nextBoolean() ? .25 : -.25;
            f.holes = 0;
            f.crew = new ArrayList<>();
            for (var q : level.players()) if (Sable.HELPER.getTrackingOrVehicleSubLevel(q) instanceof ServerSubLevel s && parts.contains(s)) f.crew.add(q);
            try { f.ahead = new SmpTransit.Destination(level, to, 900); } catch (IllegalArgumentException e) { return true; }
            FLIGHTS.put(ship.getUniqueId(), f);
            if (FbStow.stow(ship) > 0) for (var q : f.crew) FbRoles.tell(q, "A âncora saltou do fundo e veio parar no convés!");
            for (var q : f.crew) q.stopRiding();
            board(f);
            for (var q : f.crew) { FbNet.send(q, "tremor", FbNet.tag("f", 3f)); FbRoles.tell(q, "Segurem-se! O mar está nos cuspindo para o céu!"); }
            return true;
        }

        static boolean cross(ServerLevel level, ServerPlayer p, BlockPos to, boolean down) {
            if (!(Sable.HELPER.getTrackingOrVehicleSubLevel(p) instanceof ServerSubLevel ship)) return false;
            var parts = FbShips.Hull.parts(ship);
            for (var part : parts) if (FLIGHTS.containsKey(part.getUniqueId())) return true;
            var f = new Flight();
            f.mode = down ? 2 : 1;
            f.ship = ship;
            f.to = down ? open(to) : to;
            var pos = ship.logicalPose().position();
            f.from = new Vec3(pos.x(), pos.y(), pos.z());
            f.crew = new ArrayList<>();
            for (var q : level.players()) if (Sable.HELPER.getTrackingOrVehicleSubLevel(q) instanceof ServerSubLevel s && parts.contains(s)) f.crew.add(q);
            try { f.ahead = new SmpTransit.Destination(level, f.to, 900); } catch (IllegalArgumentException e) { return false; }
            FLIGHTS.put(ship.getUniqueId(), f);
            FbStow.stow(ship);
            board(f);
            for (var q : f.crew) FbRoles.tell(q, down ? "O mar de nuvens segura o casco por um instante." : "O navio rompe a última camada de nuvens.");
            return true;
        }

        /** Mar aberto mais perto: navio que volta do ceu nao pousa em ilha. */
        private static BlockPos open(BlockPos to) {
            var isles = known.sites().map(s -> s.island()).filter(i -> known.atlas.realm(i.x()) == SmpAtlas.SURFACE).toList();
            for (int d = 0; d <= 3000; d += 120) for (int a = 0; a < 16; a++) {
                int x = to.getX() + (int) (d * Math.cos(a * Math.PI / 8)), z = to.getZ() + (int) (d * Math.sin(a * Math.PI / 8));
                boolean free = Math.hypot(x, z) > 1100;
                for (var i : isles) if (Math.hypot(i.x() - x, i.z() - z) < i.radius() + 140) { free = false; break; }
                if (free) return new BlockPos(x, to.getY(), z);
                if (d == 0) break;
            }
            return to;
        }

        private static void hold(ServerSubLevel ship, double vx, double vy, double vz, double spin, double grip) {
            for (var part : FbShips.Hull.parts(ship)) {
                var b = RigidBodyHandle.of(part);
                if (!b.isValid()) continue;
                var v = b.getLinearVelocity(new Vector3d());
                var w = b.getAngularVelocity(new Vector3d());
                var up = part.logicalPose().orientation().transform(new Vector3d(0, 1, 0));
                var fix = part == ship ? new Vector3d(up).cross(0, 1, 0).mul(.8) : new Vector3d();
                b.addLinearAndAngularVelocity(new Vector3d((vx - v.x) * grip, (vy - v.y) * grip, (vz - v.z) * grip), new Vector3d((fix.x - w.x) * grip, (spin - w.y) * grip, (fix.z - w.z) * grip));
            }
        }

        /**
         * Quem viaja vai preso num assento invisivel, no lugar do conves em que estava, como na descida do vulcao: navio girando e pulando
         * de mar em mar nao deixa ninguem para tras. Solta quando o navio assenta.
         */
        private static void board(Flight f) {
            var pose = f.ship.logicalPose();
            for (var q : f.crew) f.seat.put(q.getUUID(), pose.transformPositionInverse(q.position()));
        }

        private static void seats(ServerLevel level, Flight f) {
            var pose = f.ship.logicalPose();
            for (var q : f.crew) {
                var local = f.seat.get(q.getUUID());
                if (local == null || q.hasDisconnected() || !q.isAlive() || q.level() != level || q.isSpectator()) continue;
                var at = pose.transformPosition(local).add(0, .6, 0);
                q.fallDistance = 0;
                if (q.tickCount % 5 == 0 && (f.hush++ < 8 || f.calm >= 0 && f.calm < 30)) q.displayClientMessage(net.minecraft.network.chat.Component.empty(), true); // apaga o "Shift para descer"
                var seat = f.pins.get(q.getUUID());
                if (seat == null || seat.isRemoved()) {
                    seat = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(level);
                    if (seat == null) continue;
                    var tag = new net.minecraft.nbt.CompoundTag();
                    for (var k : new String[]{"Marker", "Invisible", "NoGravity", "Invulnerable"}) tag.putBoolean(k, true);
                    seat.readAdditionalSaveData(tag);
                    seat.setNoGravity(true);
                    seat.setInvulnerable(true);
                    seat.setInvisible(true);
                    seat.addTag("tpirateswg_volcano_seat");
                    seat.moveTo(at.x, at.y, at.z, q.getYRot(), 0);
                    level.addFreshEntity(seat);
                    f.pins.put(q.getUUID(), seat);
                    q.startRiding(seat, true);
                } else if (seat.position().distanceToSqr(at) > 256) {
                    loose = true;
                    q.stopRiding();
                    loose = false;
                    seat.teleportTo(at.x, at.y, at.z);
                    q.teleportTo(level, at.x, at.y, at.z, q.getYRot(), q.getXRot());
                    q.startRiding(seat, true);
                    f.hush = 0;
                } else {
                    seat.setPos(at.x, at.y, at.z);
                    if (q.getVehicle() != seat) q.startRiding(seat, true);
                }
            }
        }

        static void release(Flight f) {
            if (f.fog >= 0) { f.fog = -1; for (var q : f.crew) if (!q.hasDisconnected()) FbNet.send(q, "travessia", FbNet.tag("f", 0f)); }
            if (f.pins.isEmpty()) return;
            var pose = f.ship.logicalPose();
            for (var q : f.crew) {
                var seat = f.pins.remove(q.getUUID());
                if (seat == null) continue;
                boolean on = q.getVehicle() == seat;
                if (on) { loose = true; q.stopRiding(); loose = false; }
                seat.discard();
                if (!on || f.ship.isRemoved()) continue;
                var at = pose.transformPosition(f.seat.get(q.getUUID()));
                q.fallDistance = 0;
                q.teleportTo(at.x, at.y + .1, at.z);
                q.setDeltaMovement(Vec3.ZERO);
                q.hurtMarked = true;
            }
            f.pins.values().forEach(net.minecraft.world.entity.Entity::discard);
            f.pins.clear();
        }

        /** Quem atravessou o conves logo depois de solto volta para o lugar em que estava. Tres vezes no maximo: quem quer pular, pula. */
        private static void catchFallen(ServerLevel level, Flight f) {
            if (f.mode == 2 || f.back >= 3 || f.age % 5 != 0) return;
            var parts = FbShips.Hull.parts(f.ship);
            for (var q : f.crew) {
                var local = f.seat.get(q.getUUID());
                if (local == null || q.hasDisconnected() || !q.isAlive() || q.level() != level || q.isSpectator() || q.isPassenger() || q.getAbilities().flying || q.isFallFlying()) continue;
                if (Sable.HELPER.getTrackingOrVehicleSubLevel(q) instanceof ServerSubLevel s && parts.contains(s)) continue;
                var at = f.ship.logicalPose().transformPosition(local);
                if (q.getY() > at.y - 4 || Math.hypot(q.getX() - at.x, q.getZ() - at.z) > 48) continue;
                f.back++;
                q.fallDistance = 0;
                q.teleportTo(at.x, at.y + .2, at.z);
                q.setDeltaMovement(Vec3.ZERO);
                q.hurtMarked = true;
                tpirateswg.LOGGER.info("[floodborn] {} atravessou o conves e voltou ao lugar", q.getGameProfile().getName());
            }
        }

        /** Fecha a nuvem em volta da tripulacao antes do salto. true = ainda fechando. */
        private static boolean cover(Flight f) {
            if (f.fog < 0) { f.fog = 0; for (var q : f.crew) FbNet.send(q, "travessia", FbNet.tag("f", 1f)); }
            return ++f.fog < 14;
        }

        /** true = acabou. */
        static boolean fly(ServerLevel level, Flight f) {
            if (f.ship.isRemoved()) return true;
            var pos = f.ship.logicalPose().position();
            f.age++;
            if (f.calm >= 0) {
                // Depois de uma parada o servidor corre os tiques atrasados de uma vez. A chegada segue o relogio, para dar tempo de o conves aparecer na tela de cada um.
                long now = System.nanoTime();
                if (now - f.step < 40_000_000L) { if (!f.out) seats(level, f); hold(f.ship, 0, 0, 0, 0, .3); return false; }
                f.step = now;
            }
            boolean free = f.out || (f.mode == 2 ? f.calm >= 0 && pos.y() - level.getSeaLevel() < 5 : f.calm >= 60 && (f.calm >= 200 || SmpVolcanoRide.crewHasTerrain(f.crew)));
            if (!free) seats(level, f); else if (!f.out) { f.out = true; release(f); } else catchFallen(level, f);
            // A nuvem so abre quando o outro mar ja esta na tela de todos.
            if (f.calm >= 0 && f.fog >= 0 && (f.calm > 25 && SmpVolcanoRide.crewHasTerrain(f.crew) || f.calm > 110)) { f.fog = -1; for (var q : f.crew) FbNet.send(q, "travessia", FbNet.tag("f", 0f)); }
            if (f.mode > 0 && f.calm < 0) {
                hold(f.ship, 0, f.mode == 2 && pos.y() < 2 ? 1.5 : 0, 0, 0, .4);
                if (f.age % 3 == 0) FbShow.at(level, ParticleTypes.CLOUD, pos.x(), pos.y() - 2, pos.z(), 30, 8, 1, 8, .02);
                if (!f.ahead.ready()) return f.ahead.timedOut();
                if (cover(f)) return false;
                var step = f.to.subtract(BlockPos.containing(pos.x(), pos.y(), pos.z()));
                f.crew.removeIf(q -> q.hasDisconnected() || !q.isAlive() || q.level() != level);
                if (!SmpTransit.translateAssembly(f.ship, step.getX(), step.getY(), step.getZ(), f.crew)) return true;
                f.calm = 0;
                for (var q : f.crew) FbRoles.tell(q, f.mode == 2 ? "O mar lá embaixo! As nuvens descem o navio devagar." : "Chegamos aos mares do céu!");
                return false;
            }
            if (f.mode == 1) { hold(f.ship, 0, 0, 0, 0, .3); return ++f.calm > 100 && f.out; }
            if (f.mode == 2) {
                double y = pos.y() - level.getSeaLevel();
                hold(f.ship, 0, y > 50 ? -11 : y > 14 ? -4 : -1.2, 0, 0, .3);
                f.still = Math.abs(pos.y() - f.last) < .01 ? f.still + 1 : 0;
                f.last = pos.y();
                if (f.calm % 3 == 0 && y > 20) FbShow.at(level, ParticleTypes.CLOUD, pos.x(), pos.y() - 3, pos.z(), 18, 7, 1, 7, .02);
                return ++f.calm > 900 || y < 1 || f.still > 20;
            }
            if (f.calm >= 0) {
                // No ceu a agua ainda segura o navio um pouco: da tempo de ligar os motores.
                f.calm++;
                hold(f.ship, 0, f.calm < 60 ? 0 : -.6, 0, 0, .35);
                if (f.calm % 3 == 0) FbShow.at(level, ParticleTypes.CLOUD, pos.x(), pos.y() - 3, pos.z(), 24, 7, 1, 7, .02);
                if (f.calm == 160) for (var q : f.crew) FbRoles.tell(q, "A água está acabando. Motores e balões, agora!");
                return f.calm > 260 && f.out;
            }
            double rise = Math.min(34, 4 + f.age * .7), left = TOP - pos.y();
            if (left < 60) rise = Math.max(3, rise * left / 60);
            hold(f.ship, (f.from.x - pos.x()) * .2, rise, (f.from.z - pos.z()) * .2, f.turn, .3);
            if (f.age % 2 == 0) FbShow.at(level, ParticleTypes.SPLASH, pos.x(), pos.y() - 2, pos.z(), 60, 6, 2, 6, .5);
            if (f.age % 9 == 0 && f.age > 12) {
                if (hole(level, f.ship)) f.holes++;
                for (var q : f.crew) FbNet.send(q, "tremor", FbNet.tag("f", 1.1f));
            }
            if (f.age > 1200) return true;
            if (left > 25 && f.age < 500) return false;
            if (!f.ahead.ready()) {
                if (!f.ahead.timedOut()) return false;
                for (var q : f.crew) FbRoles.tell(q, "O pilar perdeu a força antes da hora. Tente de novo.");
                return true;
            }
            if (cover(f)) return false;
            var step = f.to.subtract(BlockPos.containing(pos.x(), pos.y(), pos.z()));
            f.crew.removeIf(q -> q.hasDisconnected() || !q.isAlive() || q.level() != level);
            if (!SmpTransit.translateAssembly(f.ship, step.getX(), step.getY(), step.getZ(), f.crew)) {
                for (var q : f.crew) FbRoles.tell(q, "O pilar não conseguiu levar o navio. Recolha a âncora, solte as cordas e tente de novo.");
                return true;
            }
            f.calm = 0;
            tpirateswg.LOGGER.info("[floodborn] pilar levou o navio a {} com {} pessoas e {} furos", f.to.toShortString(), f.crew.size(), f.holes);
            for (var q : f.crew) {
                FbHorizon.deed(q, FbPerson.Path.NAVEGADOR, "pilar_do_ceu", 40, "Um pilar de água do Larimar cuspiu nosso navio para dentro das nuvens.");
                FbNet.send(q, "tremor", FbNet.tag("f", 2f));
                q.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, .7f, 1);
                FbRoles.tell(q, f.holes == 0 ? "Chegamos aos mares do céu!" : "Chegamos aos mares do céu, com " + f.holes + " furos no casco. Remendem antes de descer!");
            }
            return false;
        }

        static BlockPos arrival(SmpAtlas.Chart chart) {
            BlockPos best = null;
            double top = -1;
            var sky = chart.sites().map(s -> s.island()).filter(i -> chart.atlas.realm(i.x()) == SmpAtlas.SKY).toList();
            for (int a = 0; a < 24; a++) for (int d = 260; d <= 620; d += 90) {
                int x = chart.portoCelesteX + (int) (d * Math.cos(a * Math.PI / 12)), z = chart.portoCelesteZ + (int) (d * Math.sin(a * Math.PI / 12));
                double free = 400;
                for (var i : sky) free = Math.min(free, Math.hypot(i.x() - x, i.z() - z) - i.radius());
                if (free - d * .1 > top) { top = free - d * .1; best = new BlockPos(x, 205, z); }
            }
            return best;
        }

        /** Um furo novo, da metade do vao seco para baixo: sai de dentro do casco ate achar a parede. */
        static boolean hole(ServerLevel level, ServerSubLevel ship) {
            for (var part : FbShips.Hull.parts(ship)) {
                try {
                    var map = Class.forName("com.toin.piratesableseas.hull.HullInteriorManager").getMethod("getOrComputeFloodInterior", net.minecraft.world.level.Level.class, Object.class, long.class).invoke(null, level, part, level.getGameTime());
                    if (map == null) continue;
                    if (inside == null) { inside = map.getClass().getMethod("isInterior", int.class, int.class, int.class); int i = 0; for (String n : new String[]{"minX", "minY", "minZ", "maxX", "maxY", "maxZ"}) SPAN[i++] = map.getClass().getMethod(n); }
                    int[] v = new int[6];
                    for (int i = 0; i < 6; i++) v[i] = (Integer) SPAN[i].invoke(map);
                    RandomSource r = level.random;
                    int tall = Math.max(1, (v[4] - v[1]) / 2 + 1);
                    for (int t = 0; t < 900; t++) {
                        int x = v[0] + r.nextInt(v[3] - v[0] + 1), y = v[1] + r.nextInt(tall), z = v[2] + r.nextInt(v[5] - v[2] + 1);
                        if (!(Boolean) inside.invoke(map, x, y, z)) continue;
                        var d = net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(r);
                        for (int k = 0; k < 40 && (Boolean) inside.invoke(map, x, y, z); k++) { x += d.getStepX(); z += d.getStepZ(); }
                        if (puncture(level, new BlockPos(x, y, z))) return true;
                    }
                } catch (ReflectiveOperationException e) { return false; }
            }
            return false;
        }

        private static java.lang.reflect.Method inside;
        private static final java.lang.reflect.Method[] SPAN = new java.lang.reflect.Method[6];
        private static java.lang.reflect.Method pierce;
        private static boolean none;
        private static boolean puncture(ServerLevel level, BlockPos at) {
            if (none) return false;
            try {
                if (pierce == null) pierce = Class.forName("com.toin.piratesableseas.hull.HullDamageManager").getMethod("puncture", ServerLevel.class, BlockPos.class, net.minecraft.core.Direction.class, boolean.class);
                return (Boolean) pierce.invoke(null, level, at, null, false);
            } catch (ReflectiveOperationException | RuntimeException e) { none = true; com.mojang.logging.LogUtils.getLogger().warn("Sem furos no casco: {}", e.toString()); return false; }
        }
    }
}
