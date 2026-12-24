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
    private static final class Flight { ServerSubLevel ship; Vec3 from; int age, holes; double turn; SmpTransit.Destination ahead; SmpTransit.Crossing crossing; int calm = -1; BlockPos to; List<ServerPlayer> crew; }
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
    private static void drop(Flight f) { if (f.ahead != null) f.ahead.close(); if (f.crossing != null) f.crossing.close(); }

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

    static String qa() { var out = new StringBuilder(); for (var f : FLIGHTS.values()) out.append("[idade ").append(f.age).append(" furos ").append(f.holes).append(" calma ").append(f.calm).append("]"); return out.toString(); }

    private static void flights(ServerLevel level) {
        for (var it = FLIGHTS.entrySet().iterator(); it.hasNext(); ) {
            var f = it.next().getValue();
            if (Ships.fly(level, f)) { drop(f); it.remove(); }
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
            for (var q : f.crew) { q.stopRiding(); FbNet.send(q, "tremor", FbNet.tag("f", 3f)); FbRoles.tell(q, "Segurem-se! O mar está nos cuspindo para o céu!"); }
            return true;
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

        /** true = acabou. */
        static boolean fly(ServerLevel level, Flight f) {
            if (f.ship.isRemoved()) return true;
            var pos = f.ship.logicalPose().position();
            f.age++;
            if (f.calm >= 0) {
                // No ceu a agua ainda segura o navio um pouco: da tempo de ligar os motores.
                f.calm++;
                hold(f.ship, 0, f.calm < 60 ? 0 : -.6, 0, 0, .35);
                if (f.calm % 3 == 0) FbShow.at(level, ParticleTypes.CLOUD, pos.x(), pos.y() - 3, pos.z(), 24, 7, 1, 7, .02);
                if (f.calm == 160) for (var q : f.crew) FbRoles.tell(q, "A água está acabando. Motores e balões, agora!");
                return f.calm > 260;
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
            if (f.crossing == null) {
                if (!f.ahead.ready()) return f.ahead.timedOut();
                f.crossing = new SmpTransit.Crossing(f.ship, f.to.subtract(BlockPos.containing(pos.x(), pos.y(), pos.z())), 200);
            }
            var r = f.crossing.poll();
            if (r == SmpTransit.Result.WAITING) return false;
            if (r != SmpTransit.Result.ARRIVED) { for (var q : f.crew) FbRoles.tell(q, "O pilar perdeu a força antes da hora. Tente de novo com todos de pé no convés e a âncora recolhida."); return true; }
            f.calm = 0;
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

        /** Um furo novo, da metade do casco para baixo. */
        static boolean hole(ServerLevel level, ServerSubLevel ship) {
            var plot = ship.getPlot();
            var a = plot.getChunkMin(); var b = plot.getChunkMax();
            var chunks = new ArrayList<ChunkPos>();
            for (int x = a.x; x <= b.x; x++) for (int z = a.z; z <= b.z; z++) chunks.add(new ChunkPos(x, z));
            Collections.shuffle(chunks, new java.util.Random(level.random.nextLong()));
            RandomSource r = level.random;
            for (var c : chunks) {
                var holder = plot.getChunkHolder(plot.toLocal(c));
                if (holder == null || holder.getChunk() == null) continue;
                var chunk = holder.getChunk();
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    var s = chunk.getSection(i);
                    if (s.hasOnlyAir()) continue;
                    for (int t = 0; t < 220; t++) {
                        int x = r.nextInt(16), y = r.nextInt(16), z = r.nextInt(16);
                        if (!s.getBlockState(x, y, z).blocksMotion()) continue;
                        if (puncture(level, new BlockPos(c.getMinBlockX() + x, (chunk.getSectionYFromSectionIndex(i) << 4) + y, c.getMinBlockZ() + z))) return true;
                    }
                }
            }
            return false;
        }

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
