package com.com.toin.tpirateswg.tpirateswg;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** O corpo de quem gastou a ultima vida. Fica onde caiu e pode ser levado nos bracos. */
public final class FbBody extends LivingEntity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(FbBody.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(FbBody.class, EntityDataSerializers.STRING);
    private long marked;

    public FbBody(EntityType<? extends FbBody> type, Level level) { super(type, level); }

    static AttributeSupplier.Builder attributes() { return LivingEntity.createLivingAttributes(); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(OWNER, Optional.empty()); b.define(NAME, ""); }
    UUID owner() { return entityData.get(OWNER).orElse(null); }
    String ownerName() { return entityData.get(NAME); }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (owner() != null) t.putUUID("Dono", owner()); t.putString("Nome", ownerName()); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.hasUUID("Dono")) entityData.set(OWNER, Optional.of(t.getUUID("Dono"))); entityData.set(NAME, t.getString("Nome")); }

    @Override public Iterable<ItemStack> getArmorSlots() { return java.util.List.of(); }
    @Override public ItemStack getItemBySlot(EquipmentSlot slot) { return ItemStack.EMPTY; }
    @Override public void setItemSlot(EquipmentSlot slot, ItemStack stack) { }
    @Override public HumanoidArm getMainArm() { return HumanoidArm.RIGHT; }
    @Override public boolean isInvulnerableTo(DamageSource s) { return !s.isCreativePlayer(); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(net.minecraft.world.entity.Entity e) { }
    @Override public boolean isAffectedByPotions() { return false; }
    @Override public Component getName() { return Component.literal(ownerName()); }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || owner() == null) return;
        // Boia em vez de afundar.
        if (isInWater()) setDeltaMovement(getDeltaMovement().multiply(.9, .8, .9).add(0, .035, 0));
        if (tickCount % 30 == 0) level.sendParticles(ParticleTypes.SOUL, getX(), getY() + .4, getZ(), 1, .4, .1, .4, .01);
        if (tickCount % 40 == 0) {
            var log = Souls.get(level);
            var s = log.data.getCompound(owner().toString());
            // Um corpo so por fantasma, e ele some quando a pessoa ja voltou.
            if (s.isEmpty() || !s.getUUID("corpo").equals(getUUID())) { discard(); return; }
            s.putLong("pos", blockPosition().asLong());
            s.putString("dim", level.dimension().location().toString());
            log.setDirty();
        }
    }

    // ---- Registro dos corpos --------------------------------------------------------

    static final class Souls extends net.minecraft.world.level.saveddata.SavedData {
        private static final Factory<Souls> FACTORY = new Factory<>(Souls::new, (t, r) -> { var s = new Souls(); s.data.merge(t); return s; });
        final CompoundTag data = new CompoundTag();
        static Souls get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_almas"); }
        @Override public CompoundTag save(CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { return t.merge(data); }
    }

    private static CompoundTag soul(ServerPlayer p) { return Souls.get(p.serverLevel()).data.getCompound(p.getUUID().toString()); }

    static void leave(ServerPlayer p) {
        var level = p.serverLevel();
        var body = FbEntities.BODY.get().create(level);
        if (body == null) return;
        double y = Math.max(p.getY(), level.getMinBuildHeight() + 2);
        body.moveTo(p.getX(), y, p.getZ(), p.getYRot(), 0);
        body.setYBodyRot(p.getYRot());
        body.entityData.set(OWNER, Optional.of(p.getUUID()));
        body.entityData.set(NAME, p.getGameProfile().getName());
        level.addFreshEntity(body);
        var log = Souls.get(level);
        log.data.put(p.getUUID().toString(), FbNet.tag("corpo", body.getUUID(), "pos", body.blockPosition().asLong(), "dim", level.dimension().location().toString()));
        log.setDirty();
    }

    private static ServerLevel dim(ServerPlayer p, CompoundTag s) {
        var level = p.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(s.getString("dim"))));
        return level == null ? p.server.overworld() : level;
    }

    /** O fantasma acorda ao lado do proprio corpo. */
    static void follow(ServerPlayer p) {
        var s = soul(p);
        if (s.isEmpty()) return;
        var at = BlockPos.of(s.getLong("pos"));
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.teleportTo(dim(p, s), at.getX() + .5, at.getY() + 2, at.getZ() + .5, p.getYRot(), 20);
    }

    static void leash(ServerPlayer p) {
        var s = soul(p);
        if (s.isEmpty()) return;
        var at = BlockPos.of(s.getLong("pos"));
        double d = Math.sqrt(at.distToCenterSqr(p.position()));
        if (dim(p, s) != p.level() || d > 60) follow(p);
        else if (d > 32) { var pull = at.getCenter().subtract(p.position()).normalize().scale(.9); p.setDeltaMovement(pull); p.hurtMarked = true; }
    }

    /** Levanta no lugar do corpo. */
    static void return_(ServerPlayer p) {
        var s = soul(p);
        if (s.isEmpty()) return;
        var at = BlockPos.of(s.getLong("pos"));
        var level = dim(p, s);
        var body = level.getEntity(s.getUUID("corpo"));
        if (body != null) { p.teleportTo(level, body.getX(), body.getY(), body.getZ(), body.getYRot(), 0); FbFall.free(body); body.discard(); }
        else p.teleportTo(level, at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
        var log = Souls.get(level);
        log.data.remove(p.getUUID().toString());
        log.setDirty();
    }

    static void recall(ServerPlayer who, FbBody body) {
        var ghost = who.server.getPlayerList().getPlayer(body.owner());
        if (ghost == null) { FbRoles.tell(who, body.ownerName() + " precisa estar no mar com vocês."); return; }
        if (!who.isCreative()) who.getMainHandItem().shrink(1);
        FbFall.alive(ghost, 3);
        FbHorizon.deed(who, FbPerson.Path.CACADOR, "alma/" + body.owner(), 40, "Trouxe " + body.ownerName() + " de volta do outro lado.");
        for (var q : who.server.getPlayerList().getPlayers()) FbNet.send(q, "aviso", FbNet.tag("t", ghost.getGameProfile().getName() + " voltou dos mortos."));
    }
}
