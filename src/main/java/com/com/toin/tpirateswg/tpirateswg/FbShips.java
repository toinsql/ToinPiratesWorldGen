package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.SubLevelHelper;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/** Navios de fisica: quem esta em cima, quem esta no leme, qual esta na mira e a doca seca do carpinteiro. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbShips {
    private static final boolean SABLE = ModList.get().isLoaded("sable");
    private static final double[] PLAIN = {1, 1};
    /** Navio -> {velocidade, curva}, renovado enquanto o timoneiro segura o leme. */
    private static final Map<UUID, double[]> DRIVE = new HashMap<>();
    private static final Map<UUID, Long> DRIVE_UNTIL = new HashMap<>();
    private static final Map<UUID, Dock> DOCKS = new HashMap<>();
    private static final class Dock { UUID owner; Vec3 at; Quaterniond turn; double lift; boolean down; }

    private FbShips() {}

    /** Navio em que a pessoa esta, ou null. */
    /** Posicao no mundo de quem esta em cima de um navio. */
    static Vec3 world(net.minecraft.world.entity.Entity e) {
        var s = SABLE ? Sable.HELPER.getContaining(e.level(), e.blockPosition()) : null;
        if (s == null) return e.position();
        var v = s.logicalPose().transformPosition(new Vector3d(e.getX(), e.getY(), e.getZ()));
        return new Vec3(v.x, v.y, v.z);
    }

    static Object on(ServerPlayer p) { return SABLE ? Hull.of(p) : null; }

    /** Posicao no convés, para pegadas e passos andarem com o navio. */
    static Vec3 local(ServerPlayer p) { return SABLE ? Hull.local(p) : p.position(); }

    static double[] drive(ServerLevel level, BlockPos pos) { return SABLE && !DRIVE.isEmpty() ? Hull.drive(level, pos) : PLAIN; }

    /** Chamado enquanto Mao no Leme esta ativa. */
    static void helm(ServerPlayer p) { if (SABLE) Hull.calm(p); }

    static String dock(ServerPlayer p) { return SABLE ? Hull.dock(p) : "Nenhum navio à vista."; }

    @SubscribeEvent static void pilot(PlayerTickEvent.Post event) {
        if (SABLE && event.getEntity() instanceof ServerPlayer p && p.tickCount % 5 == 0) Hull.pilot(p);
    }

    @SubscribeEvent static void docks(LevelTickEvent.Post event) {
        if (SABLE && !DOCKS.isEmpty() && event.getLevel() instanceof ServerLevel level) Hull.docks(level);
    }

    /** Separado para so carregar as classes do Sable quando ele existe. */
    static final class Hull {
        static ServerSubLevel of(ServerPlayer p) { return Sable.HELPER.getTrackingOrVehicleSubLevel(p) instanceof ServerSubLevel s ? s : null; }

        static Vec3 local(ServerPlayer p) {
            var ship = of(p);
            if (ship == null) return p.position();
            var v = ship.logicalPose().transformPositionInverse(new Vector3d(p.getX(), p.getY(), p.getZ()));
            return new Vec3(v.x, v.y, v.z);
        }

        static Set<ServerSubLevel> parts(ServerSubLevel ship) {
            var set = new HashSet<ServerSubLevel>();
            for (var part : SubLevelHelper.getConnectedChain(ship)) if (part instanceof ServerSubLevel s) set.add(s);
            set.add(ship);
            return set;
        }

        static double[] drive(ServerLevel level, BlockPos pos) {
            var ship = Sable.HELPER.getContaining(level, pos);
            if (!(ship instanceof ServerSubLevel s)) return PLAIN;
            var until = DRIVE_UNTIL.get(s.getUniqueId());
            return until == null || until < level.getGameTime() ? PLAIN : DRIVE.get(s.getUniqueId());
        }

        private static java.lang.reflect.Field stations;
        private static boolean missing;

        /** Esta segurando o timao? O mod de navegacao guarda isso num mapa interno. */
        static boolean steering(ServerPlayer p) {
            if (missing) return false;
            try {
                if (stations == null) { stations = Class.forName("com.toin.piratesableseas.navigation.DeckWheel$Drive").getDeclaredField("STATIONS"); stations.setAccessible(true); }
                return ((Map<?, ?>) stations.get(null)).containsKey(p);
            } catch (ReflectiveOperationException | RuntimeException e) { missing = true; return false; }
        }

        static void pilot(ServerPlayer p) {
            var ship = of(p);
            if (ship == null || !steering(p)) return;
            int bond = FbTrust.level(ship.getUniqueId(), p.level().getGameTime());
            boolean helm = FbPerson.is(p, Role.TIMONEIRO), divine = FbRelics.divine(p.serverLevel(), ship.getUniqueId());
            if (!helm && !divine && bond == 0) return;
            boolean hands = FbRoles.active(p, FbRoles.Active.TIMONEIRO);
            double more = (divine ? 1.6 : 1) * (FbKings.king(p, Role.TIMONEIRO) ? 1.7 : 1), base = hands ? 1.6 : helm ? 1.2 : 1, turn = hands ? 2.4 : helm ? 1.15 : 1;
            for (var part : parts(ship)) {
                DRIVE.put(part.getUniqueId(), new double[]{base * more * (1 + .08 * bond), turn * Math.sqrt(more) * (1 + .07 * bond)});
                DRIVE_UNTIL.put(part.getUniqueId(), p.level().getGameTime() + 12);
            }
        }

        /** Ondas mansas: segura o balanco sem travar o rumo. */
        static void calm(ServerPlayer p) {
            var ship = of(p);
            if (ship == null) return;
            var body = RigidBodyHandle.of(ship);
            if (!body.isValid()) return;
            var w = new Vector3d(body.getAngularVelocity(new Vector3d()));
            var up = ship.logicalPose().orientation().transform(new Vector3d(0, 1, 0));
            // Torque que endireita o mastro.
            var fix = new Vector3d(up).cross(0, 1, 0).mul(.25);
            body.addLinearAndAngularVelocity(new Vector3d(), new Vector3d(-w.x * .35 + fix.x, 0, -w.z * .35 + fix.z));
        }

        /** Navio inteiro mais proximo da mira. */
        static ServerSubLevel looked(ServerPlayer p, double range, boolean own) {
            var container = SubLevelContainer.getContainer(p.serverLevel());
            if (container == null) return null;
            var from = p.getEyePosition();
            var to = from.add(p.getLookAngle().scale(range));
            var mine = of(p);
            var skip = mine == null || own ? Set.<ServerSubLevel>of() : parts(mine);
            ServerSubLevel best = null;
            double near = range * range;
            for (var s : container.getAllSubLevels()) {
                if (!(s instanceof ServerSubLevel ship) || ship.isRemoved() || skip.contains(ship)) continue;
                var box = box(ship).inflate(own ? 0 : 2);
                var hit = box.contains(from) ? java.util.Optional.of(from) : box.clip(from, to);
                if (hit.isPresent() && hit.get().distanceToSqr(from) < near) { near = hit.get().distanceToSqr(from); best = ship; }
            }
            return best;
        }

        static AABB box(ServerSubLevel s) { var b = s.boundingBox(); return new AABB(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()); }

        static Vec3 center(ServerSubLevel s) { return box(s).getCenter(); }

        // ---- Doca seca ------------------------------------------------------------------

        static String dock(ServerPlayer p) {
            var ship = looked(p, 24, true);
            if (ship == null) return "Olhe para um navio a até 24 blocos.";
            for (var part : parts(ship)) if (DOCKS.containsKey(part.getUniqueId())) {
                DOCKS.get(part.getUniqueId()).down = true;
                p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.CHAIN_FALL, SoundSource.PLAYERS, 1.5f, .6f);
                return null;
            }
            String fail = raise(ship, p.getUUID(), 0);
            if (fail != null) return fail;
            FbHorizon.deed(p, FbPerson.Path.ARTIFICE, "doca", 10, "Ergui um navio inteiro para trabalhar no casco.");
            return null;
        }

        /** Ergue reto e parado. extra = blocos acima do necessario para tirar o casco da agua. */
        static String raise(ServerSubLevel ship, UUID owner, double extra) {
            var level = (ServerLevel) ship.getLevel();
            var parts = parts(ship);
            for (var q : level.players()) if (of(q) != null && parts.contains(of(q))) return "Todos precisam sair do navio antes.";
            var box = box(ship);
            for (var part : parts) box = box.minmax(box(part));
            if (box.getXsize() > 110 || box.getZsize() > 110) return "Esse navio é grande demais para erguer sozinho.";
            var d = new Dock();
            d.owner = owner;
            var at = ship.logicalPose().position();
            double lift = Math.max(3, level.getSeaLevel() + 3 - box.minY) + extra;
            d.at = new Vec3(at.x(), at.y(), at.z());
            d.lift = lift;
            // Reto, mantendo so o rumo.
            var fwd = ship.logicalPose().orientation().transform(new Vector3d(0, 0, 1));
            d.turn = new Quaterniond().rotationY(Math.atan2(fwd.x, fwd.z));
            DOCKS.put(ship.getUniqueId(), d);
            level.playSound(null, BlockPos.containing(d.at), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 2, .5f);
            return null;
        }

        static boolean docked(ServerSubLevel ship) { return DOCKS.containsKey(ship.getUniqueId()); }
        static void lower(ServerSubLevel ship) { var d = DOCKS.get(ship.getUniqueId()); if (d != null) d.down = true; }

        static void docks(ServerLevel level) {
            var container = SubLevelContainer.getContainer(level);
            if (container == null) return;
            for (var s : container.getAllSubLevels()) {
                if (!(s instanceof ServerSubLevel ship)) continue;
                var d = DOCKS.get(ship.getUniqueId());
                if (d == null) continue;
                if (ship.isRemoved()) { DOCKS.remove(ship.getUniqueId()); continue; }
                var body = RigidBodyHandle.of(ship);
                if (!body.isValid()) continue;
                var pos = ship.logicalPose().position();
                double goal = d.down ? d.at.y : d.at.y + d.lift, y = pos.y() + Mth.clamp(goal - pos.y(), -.12, .09);
                var turn = new Quaterniond(ship.logicalPose().orientation()).slerp(d.turn, .06);
                var move = new Vector3d(d.at.x - pos.x(), y - pos.y(), d.at.z - pos.z());
                for (var part : parts(ship)) {
                    var b = RigidBodyHandle.of(part);
                    if (!b.isValid()) continue;
                    var at = part.logicalPose().position();
                    b.teleport(new Vector3d(at.x() + move.x, at.y() + move.y, at.z() + move.z), part == ship ? turn : new Quaterniond(part.logicalPose().orientation()));
                    part.updateBoundingBox();
                    part.forceUpdateGlobalBounds();
                    b.addLinearAndAngularVelocity(new Vector3d(b.getLinearVelocity(new Vector3d())).negate(), new Vector3d(b.getAngularVelocity(new Vector3d())).negate());
                }
                if (d.down && Math.abs(goal - y) < .05) DOCKS.remove(ship.getUniqueId());
                else if (level.getGameTime() % 10 == 0) {
                    var box = box(ship);
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, box.getCenter().x, box.minY, box.getCenter().z, 6, box.getXsize() / 3, .1, box.getZsize() / 3, 0);
                }
            }
        }
    }
}
