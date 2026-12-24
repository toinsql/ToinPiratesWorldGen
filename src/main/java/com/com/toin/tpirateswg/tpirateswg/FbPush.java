package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Empurrar com o corpo o que flutua: a jangada do comeco sai da areia no ombro. Quanto mais gente, mais anda; navio grande quase nao liga. */
final class FbPush {
    /** Massa que uma pessoa sozinha leva a passo de caminhada. */
    private static final double STRONG = 24, PACE = 1.9;
    private static final Map<UUID, Long> LAST = new HashMap<>();

    private FbPush() {}

    static void init() { if (net.neoforged.fml.ModList.get().isLoaded("sable")) FbNet.onServer("empurra", FbPush::push); }

    private static void push(ServerPlayer p, CompoundTag t) {
        var level = p.serverLevel();
        long now = level.getGameTime();
        if (now - LAST.getOrDefault(p.getUUID(), 0L) < 2 || p.isSpectator() || p.isPassenger() || !FbPerson.of(p).state().isEmpty()) return;
        var at = BlockPos.of(t.getLong("p"));
        if (!(Sable.HELPER.getContaining(level, at) instanceof ServerSubLevel ship) || ship.isRemoved() || Sable.HELPER.getTrackingSubLevel(p) == ship) return;
        var hit = Sable.HELPER.projectOutOfSubLevel(level, Vec3.atCenterOf(at));
        if (hit.distanceTo(p.position().add(0, 1, 0)) > 3.4 || level.getBlockState(at).isAir()) return;
        LAST.put(p.getUUID(), now);
        var body = RigidBodyHandle.of(ship);
        if (!body.isValid()) return;
        double mass = Math.max(1, ship.getMassTracker().getMass());
        // Dentro da agua so se usa metade da forca; na areia o pe firma.
        double force = STRONG * (p.isInWater() ? .75 : 1) * (p.isSprinting() ? 1.35 : 1);
        double pace = PACE * Math.min(1, force / mass);
        if (pace < .02) return;
        var dir = Vec3.directionFromRotation(0, p.getYRot());
        var v = body.getLinearVelocity(new Vector3d());
        double along = v.x * dir.x + v.z * dir.z;
        if (along >= pace) return;
        double add = Math.min(pace - along, pace * .35);
        // Um empurraozinho para cima vence o atrito da areia.
        body.addLinearAndAngularVelocity(new Vector3d(dir.x * add, v.y < .05 && !p.isInWater() ? .12 * Math.min(1, force / mass) : 0, dir.z * add), new Vector3d());
        if (now % 14 < 3) level.playSound(null, p.blockPosition(), p.isInWater() ? SoundEvents.BOAT_PADDLE_WATER : SoundEvents.BARREL_CLOSE, SoundSource.PLAYERS, .35f, .6f);
        p.causeFoodExhaustion(.012f);
    }
}
