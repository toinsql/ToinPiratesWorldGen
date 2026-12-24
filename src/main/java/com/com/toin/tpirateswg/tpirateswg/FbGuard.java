package com.com.toin.tpirateswg.tpirateswg;

import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Guarda de vila e cidade. Protege quem mora ali e persegue quem tem conta a acertar. Quando vence, prende. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbGuard extends PathfinderMob {
    private BlockPos home;
    /** Quem ele procura agora, e ate quando lembra do rosto. */
    private java.util.UUID wanted;
    private long memory;

    public FbGuard(EntityType<? extends FbGuard> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        if (getNavigation() instanceof GroundPathNavigation nav) nav.setCanOpenDoors(true);
        for (var s : EquipmentSlot.values()) setDropChance(s, 0);
    }

    static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.ARMOR, 6).add(Attributes.MOVEMENT_SPEED, .34).add(Attributes.FOLLOW_RANGE, 36).add(Attributes.KNOCKBACK_RESISTANCE, .3);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, true));
        goalSelector.addGoal(3, new Suspect());
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, .7));
        goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .55, .006f));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8, .03f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(FbGuard.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, ServerPlayerProxy.TYPE, 5, true, false, e -> e instanceof ServerPlayer p && hunts(p)));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, e -> e instanceof Enemy && !(e instanceof Creeper) && !FbFall.guard((Mob) e)));
    }

    private static final class ServerPlayerProxy { static final Class<Player> TYPE = Player.class; }

    /** Procurado e quem o guarda ja viu cometer crime, ou quem tem cartaz alto e o rosto descoberto. */
    private boolean hunts(ServerPlayer p) {
        if (p.isCreative() || p.isSpectator() || !FbPerson.of(p).state().isEmpty()) return false;
        if (p.getUUID().equals(wanted) && level().getGameTime() < memory) return true;
        return known(p) && marine((ServerLevel) level(), blockPosition());
    }

    private boolean known(ServerPlayer p) { return !FbItems.masked(p) && !p.isCreative() && !p.isSpectator() && FbPerson.of(p).state().isEmpty() && FbBounty.hunted(p) && distanceToSqr(p) < Math.pow(FbBounty.reach(p), 2); }

    /** Bases da Marinha: so nelas o cartaz basta para prender. No resto do mar, o guarda desconfia e vai atras olhando. */
    private static final java.util.Set<String> MARINE = java.util.Set.of("ilha_real_larimar", "ilha_real_heliotropio", "porto_dos_quebra_gelos", "ilha_do_farol", "fortaleza_subaquatica", "porto_celeste");
    static boolean marine(ServerLevel level, BlockPos at) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return false;
        var def = g.naturalBiomes().chart().definition(g.naturalBiomes().layout().cellAt(at.getX(), at.getZ()));
        return def != null && MARINE.contains(def.id());
    }

    /** Segue de longe quem tem cartaz, sem tirar os olhos. Para quando a pessoa para. */
    private final class Suspect extends net.minecraft.world.entity.ai.goal.Goal {
        private ServerPlayer who;
        private int bored;
        Suspect() { setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            if (getTarget() != null || tickCount % 10 != 0 || bored-- > 0) return false;
            who = null;
            for (var p : ((ServerLevel) level()).players()) if (known(p) && hasLineOfSight(p) && (who == null || distanceToSqr(p) < distanceToSqr(who))) who = p;
            return who != null;
        }
        @Override public boolean canContinueToUse() { return getTarget() == null && who.isAlive() && known(who) && distanceToSqr(who) < 34 * 34 && (home == null || distanceToSqr(home.getCenter()) < 48 * 48); }
        @Override public void stop() { getNavigation().stop(); bored = 12; }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            getLookControl().setLookAt(who, 40, 40);
            double d = distanceTo(who);
            if (d > 8.5 && tickCount % 10 == 0) getNavigation().moveTo(who, d > 16 ? .95 : .7);
            else if (d < 6.5) getNavigation().stop();
            if (tickCount % 260 == getId() % 260 && d < 14) { FbRoles.tell(who, SAY[random.nextInt(SAY.length)]); playSound(SoundEvents.VILLAGER_NO, .4f, .7f); }
        }
    }
    private static final String[] SAY = {"Guarda: \"Conheço esse rosto de algum cartaz.\"", "Guarda: \"Estou de olho em você.\"", "Guarda: \"Aqui você ainda não fez nada. Que continue assim.\"", "Guarda: \"Mãos onde eu possa ver.\""};

    void blame(ServerPlayer p, int ticks) {
        wanted = p.getUUID();
        memory = level().getGameTime() + ticks;
        setTarget(p);
        playSound(SoundEvents.RAID_HORN.value(), .25f, 1.6f);
    }

    void settle(BlockPos at) { home = at.immutable(); restrictTo(home, 26); }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide || tickCount % 40 != 0) return;
        if (home != null && !hasRestriction()) restrictTo(home, 26);
        // Longe demais de casa, desiste.
        if (getTarget() != null && home != null && distanceToSqr(home.getCenter()) > 70 * 70) { setTarget(null); wanted = null; }
        if (getTarget() == null && getHealth() < getMaxHealth()) heal(2);
    }

    @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity e) { swing(net.minecraft.world.InteractionHand.MAIN_HAND); return super.doHurtTarget(e); }
    @Override public void aiStep() { updateSwingTime(); super.aiStep(); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (home != null) t.putLong("Casa", home.asLong()); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Casa")) settle(BlockPos.of(t.getLong("Casa"))); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PLAYER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PLAYER_DEATH; }
    @Override public boolean isAlliedTo(net.minecraft.world.entity.Entity e) { return e instanceof FbGuard || SmpNpcs.person(e) || super.isAlliedTo(e); }
    @Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource s, boolean hit) { if (hit) spawnAtLocation(FbMoney.of(60 + random.nextInt(140))); }

    // ---- Quem protege cada vila ----------------------------------------------------------

    /** Um guarda para cada cinco moradores, ate quatro por bairro. */
    @SubscribeEvent static void patrol(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 300 != 171 || p.isSpectator() || !SmpNpcs.smp(p.level())) return;
        var level = p.serverLevel();
        var people = level.getEntitiesOfClass(net.minecraft.world.entity.npc.AbstractVillager.class, p.getBoundingBox().inflate(48, 24, 48), v -> !v.isBaby() && v.onGround());
        if (people.size() < 4) return;
        mural(level, people.get(level.random.nextInt(people.size())).blockPosition());
        var guards = level.getEntitiesOfClass(FbGuard.class, p.getBoundingBox().inflate(72, 40, 72));
        if (guards.size() >= Math.min(4, 1 + people.size() / 5)) return;
        var near = people.get(level.random.nextInt(people.size()));
        // Quem morreu demora um dia para ser substituido.
        var log = SmpNpcs.Settled.get(level);
        String key = "g" + (near.getBlockX() >> 6) + "," + (near.getBlockZ() >> 6);
        long day = level.getDayTime() / 24000;
        int today = log.done.getInt(key);
        if (today / 10 == day + 1 && today % 10 >= 4) return;
        log.done.putInt(key, (int) (day + 1) * 10 + (today / 10 == day + 1 ? today % 10 + 1 : 1));
        log.setDirty();
        place(level, near.blockPosition(), new SplittableRandom(level.getGameTime()));
    }

    /** Cada vila ou bairro grande tem um mural. */
    private static void mural(ServerLevel level, BlockPos near) {
        var log = SmpNpcs.Settled.get(level);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (log.done.getInt("m" + ((near.getX() >> 6) + dx) + "," + ((near.getZ() >> 6) + dz)) >= 100) return;
        String key = "m" + (near.getX() >> 6) + "," + (near.getZ() >> 6);
        int tries = log.done.getInt(key);
        if (tries >= 12) return;
        log.done.putInt(key, FbBlocks.plant(level, near, new SplittableRandom(level.getSeed() ^ near.asLong())) ? 100 : tries + 1);
        log.setDirty();
    }

    static FbGuard place(ServerLevel level, BlockPos near, SplittableRandom rng) {
        var at = SmpNpcs.free(level, near, FbEntities.GUARD.get(), rng, 32);
        var g = at == null ? null : FbEntities.GUARD.get().create(level);
        if (g == null) return null;
        g.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, (float) rng.nextDouble(360), 0);
        g.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null);
        g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        g.settle(at);
        level.addFreshEntity(g);
        return g;
    }

    static boolean hostile(LivingEntity e) { return e instanceof Enemy; }
}
