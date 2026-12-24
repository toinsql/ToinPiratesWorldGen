package com.com.toin.tpirateswg.tpirateswg;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** As coisas que a Divindade poe em campo e que o grupo precisa quebrar: selo do escudo, corrente do dragao, bolha e estrela caindo. */
public final class FbSeal extends Entity {
    enum Kind { ESCUDO, CORRENTE, BOLHA, ESTRELA }
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(FbSeal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LIFE = SynchedEntityData.defineId(FbSeal.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> BOSS = SynchedEntityData.defineId(FbSeal.class, EntityDataSerializers.INT);
    /** Corrente apagada, esperando o par: quebra de vez se o par cair a tempo. */
    private static final EntityDataAccessor<Boolean> DIM = SynchedEntityData.defineId(FbSeal.class, EntityDataSerializers.BOOLEAN);

    float max = 40;
    int number, back;
    UUID held;
    private int hit;
    Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
    int fall;

    public FbSeal(EntityType<? extends FbSeal> type, Level level) { super(type, level); noPhysics = true; }

    static FbSeal spawn(FbDivinity boss, Kind kind, Vec3 at, float life) {
        var s = FbEntities.SEAL.get().create(boss.level());
        if (s == null) return null;
        s.entityData.set(KIND, kind.ordinal()); s.entityData.set(LIFE, 1f); s.entityData.set(BOSS, boss.getId());
        s.max = life;
        s.refreshDimensions();
        s.setPos(at);
        boss.level().addFreshEntity(s);
        return s;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KIND, 0); b.define(LIFE, 1f); b.define(BOSS, 0); b.define(DIM, false); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> k) { super.onSyncedDataUpdated(k); if (KIND.equals(k)) refreshDimensions(); }
    Kind kind() { return Kind.values()[Math.clamp(entityData.get(KIND), 0, Kind.values().length - 1)]; }
    float life() { return entityData.get(LIFE); }
    boolean dim() { return entityData.get(DIM); }
    FbDivinity boss() { return level().getEntity(entityData.get(BOSS)) instanceof FbDivinity d ? d : null; }

    @Override public EntityDimensions getDimensions(Pose pose) {
        return switch (kind()) { case ESCUDO -> EntityDimensions.scalable(2.4f, 3.4f); case CORRENTE -> EntityDimensions.scalable(2.6f, 3.6f); case BOLHA -> EntityDimensions.scalable(3, 3); case ESTRELA -> EntityDimensions.scalable(13, 13); };
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel l)) return;
        var b = boss();
        if (b == null || !b.isAlive() || b.scene()) { discard(); return; }
        if (back > 0 && --back == 0) { entityData.set(DIM, false); entityData.set(LIFE, 1f); l.playSound(null, blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 3, .7f); }
        switch (kind()) {
            case BOLHA -> {
                var p = held == null ? null : l.getPlayerByUUID(held);
                if (!(p instanceof ServerPlayer q) || !q.isAlive() || FbFall.helpless(q) || tickCount > 260) { discard(); return; }
                double y = Math.min(getY() + .05, from.y + 2.2);
                setPos(from.x, y, from.z);
                if (q.distanceToSqr(getX(), getY() + .6, getZ()) > .4) q.teleportTo(getX(), getY() + .6, getZ());
                q.setDeltaMovement(Vec3.ZERO); q.fallDistance = 0;
                if (tickCount % 20 == 0) { q.invulnerableTime = 0; q.hurt(damageSources().drown(), 2.5f); }
            }
            case ESTRELA -> {
                double k = Math.min(1, tickCount / (double) Math.max(1, fall));
                setPos(from.lerp(to, k * k));
                if (tickCount % 3 == 0) l.sendParticles(ParticleTypes.FLAME, getX(), getY() + 10, getZ(), 24, 3, 3, 3, .05);
                if (k >= 1) { b.crushed(this); discard(); }
            }
            default -> {}
        }
    }

    @Override public boolean isPickable() { return !dim(); }
    @Override public boolean hurt(DamageSource s, float n) {
        if (level().isClientSide || dim() || isRemoved() || !(s.getEntity() instanceof LivingEntity by) || by instanceof FbDivinity || by.getTags().contains(FbDivinity.MINION)) return false;
        // Varios batendo juntos rendem mais que um so batendo depressa.
        if (tickCount - hit < 2 && !(by instanceof ServerPlayer)) return false;
        hit = tickCount;
        entityData.set(LIFE, life() - Math.min(n, 30) / max);
        level().playSound(null, getX(), getY() + 1, getZ(), kind() == Kind.BOLHA ? SoundEvents.BUBBLE_COLUMN_BUBBLE_POP : SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 2, .7f + .6f * (1 - life()));
        ((ServerLevel) level()).sendParticles(ParticleTypes.END_ROD, getX(), getY() + getBbHeight() * .5, getZ(), 6, getBbWidth() * .3, getBbHeight() * .3, getBbWidth() * .3, .05);
        if (by instanceof ServerPlayer p) FbNet.send(p, "golpe", FbNet.tag("f", Math.min(1, n / 20), "c", true));
        if (life() > 0) return true;
        var b = boss();
        if (b == null) { discard(); return true; }
        b.broken(this);
        return true;
    }
    /** Fica apagada por um tempo; se ninguem quebrar o par, ela volta. */
    void wait(int ticks) { entityData.set(DIM, true); back = ticks; }

    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 220 * 220; }
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(40); }
}
