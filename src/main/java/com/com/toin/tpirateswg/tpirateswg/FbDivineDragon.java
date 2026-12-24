package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

/** O Dragao do End na terceira fase: acorrentado, voa por ela; solto, voa contra ela. So o servidor usa esta classe; quem ve recebe o dragao de sempre. */
final class FbDivineDragon extends EnderDragon {
    private final FbDivinity boss;
    boolean free;
    /** Rasante em curso: de onde, para onde e quantos tiques. */
    private Vec3 a, b;
    private int run, length, wait = 170;
    private double angle;

    FbDivineDragon(ServerLevel level, FbDivinity boss) { super(EntityType.ENDER_DRAGON, level); this.boss = boss; noPhysics = true; setPersistenceRequired(); setInvulnerable(true); addTag(FbDivinity.MINION); }

    boolean diving() { return a != null; }

    /** Marca a linha no chao e desce por ela 2 segundos depois. */
    void dive(Vec3 through, double heading, int warn) {
        var way = new Vec3(Math.cos(heading), 0, Math.sin(heading));
        a = through.subtract(way.scale(74)).add(0, 9, 0); b = through.add(way.scale(74)).add(0, 12, 0);
        length = 46; run = -warn;
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 8, free ? 1.1f : .8f);
    }

    @Override public void aiStep() {
        if (boss.isRemoved() || boss.level() != level()) { discard(); return; }
        var c = boss.mid();
        Vec3 want;
        if (a == null) {
            angle += .021;
            want = c.add(Math.cos(angle) * 52, 24 + 5 * Math.sin(angle * 2.3), Math.sin(angle) * 52);
            if (!boss.scene() && --wait < 0) { wait = boss.dive(this); }
        } else {
            run++;
            if (run <= 0) want = a;
            else {
                double k = run / (double) length;
                want = a.lerp(b, k).subtract(0, 5.5 * Math.sin(Math.PI * k), 0);
                boss.breath(this, k);
                if (run >= length) a = null;
            }
        }
        var step = want.subtract(position());
        double max = a == null ? 1.5 : run <= 0 ? 3.6 : 4;
        if (step.length() > max) step = step.normalize().scale(max);
        setPos(position().add(step)); setDeltaMovement(step.scale(.5));
        if (step.horizontalDistanceSqr() > 1e-3) { float y = (float) Math.toDegrees(Math.atan2(step.z, step.x)) - 90 + 180; setYRot(Mth.approachDegrees(getYRot(), y, a == null ? 5 : 16)); yBodyRot = getYRot(); }
        if (tickCount % 14 == 0) level().playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4, .9f);
        if (!free && tickCount % 4 == 0) ((ServerLevel) level()).sendParticles(ParticleTypes.PORTAL, getX(), getY() + 2, getZ(), 12, 3, 1.5, 3, .3);
    }

    @Override public boolean hurt(EnderDragonPart part, DamageSource s, float n) { return false; }
    @Override public boolean hurt(DamageSource s, float n) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public void checkDespawn() {}
}
