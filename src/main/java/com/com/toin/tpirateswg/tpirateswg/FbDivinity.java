package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A Divindade que afundou o mundo. O corpo, as quatro asas (o grupo se divide pelos pedestais), o diluvio e o abismo. */
public final class FbDivinity extends Mob implements Enemy {
    enum Act { DESPERTAR, CORPO, ASAS, CAIDA, DILUVIO, FIM, ABISMO }
    enum Move { NADA, LANCAS, MARE, MAO, OLHAR, SUBIR, GEISER, VORTICE, INVESTIDA, GRITO, NAUFRAGIO }

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WINGS = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SINCE = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final int[][] POSTS = {{-16, -16}, {-16, 16}, {16, 16}, {16, -16}};
    private static final String[] ECHO = {"cataclysm:coralssus|minecraft:ravager", "cataclysm:ender_golem|minecraft:warden", "cataclysm:the_prowler|minecraft:vindicator", "cataclysm:ignited_revenant|minecraft:piglin_brute"};
    private static final String[] WING = {"Silêncio", "Ruína", "Ascensão", "Cinzas"};
    private static final int[] TINT = {0x7FD4FF, 0x6FD36A, 0xB48CFF, 0xFF9A4A};
    static final double REACH = 46;

    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("A Divindade"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_6);
    private BlockPos heart = BlockPos.ZERO;
    private int act, move, rest = 40, empty, storm;
    private boolean rematch;
    private final UUID[] echoes = new UUID[4];
    private final Set<UUID> fought = new HashSet<>();
    private final List<Omen> omens = new ArrayList<>();
    private final List<Wave> waves = new ArrayList<>();
    private double beam;
    private Vec3 lane = Vec3.ZERO, from = Vec3.ZERO;
    private int dashes;
    private Move last = Move.NADA;

    private static final class Wave { final Vec3 at; final double speed; final float damage; double r = 2; final Set<Integer> washed = new HashSet<>(); Wave(Vec3 at, double speed, float damage) { this.at = at; this.speed = speed; this.damage = damage; } }

    private record Omen(Vec3 at, double r, long when, float damage, int kind) {}

    public FbDivinity(EntityType<? extends FbDivinity> type, Level level) { super(type, level); setNoGravity(true); noPhysics = true; setPersistenceRequired(); noCulling = true; }

    static AttributeSupplier.Builder attributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1400).add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 80); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ACT, 0); b.define(MOVE, 0); b.define(WINGS, 0); b.define(SINCE, 0); }

    Act phase() { return Act.values()[Mth.clamp(entityData.get(ACT), 0, Act.values().length - 1)]; }
    Move doing() { return Move.values()[Mth.clamp(entityData.get(MOVE), 0, Move.values().length - 1)]; }
    /** Bits das asas abertas. */
    int wings() { return entityData.get(WINGS); }
    /** Os quatro segundos em que ela se fecha antes do abismo. */
    boolean sinking() { return phase() == Act.ABISMO && doing() == Move.NADA; }
    /** Tique do mundo em que o gesto comecou. */
    int since() { return entityData.get(SINCE); }

    private void phase(Act a) { entityData.set(ACT, a.ordinal()); act = 0; make(Move.NADA, 50); }
    private void make(Move m, int pause) { entityData.set(MOVE, m.ordinal()); entityData.set(SINCE, (int) level().getGameTime()); move = 0; rest = pause; }

    // ---- Despertar ------------------------------------------------------------------------------------------

    /** Chamada quando a quarta asa encaixa, ou de novo por quem quiser outra luta. null se comecou. */
    static String wake(ServerLevel level, BlockPos pedestal, int cx, int cz) {
        var d = Won.get(level.getServer());
        if (!level.getEntitiesOfClass(FbDivinity.class, new AABB(pedestal).inflate(90)).isEmpty()) return "Ela já está acordada.";
        long left = d.next - System.currentTimeMillis();
        if (left > 0) return "Ela dorme. Volta a acordar em " + (left / 86_400_000L > 0 ? left / 86_400_000L + " dias" : FbPowers.hours(left)) + ".";
        var boss = FbEntities.DIVINITY.get().create(level);
        if (boss == null) return "";
        boss.heart = new BlockPos(cx, pedestal.getY() - 2, cz);
        boss.rematch = d.times > 0;
        boss.moveTo(cx + .5, pedestal.getY() + 6, cz + .5, 180, 0);
        level.addFreshEntity(boss);
        for (var p : boss.crowd(110)) FbNet.send(p, "despertar", FbNet.tag("x", cx, "y", boss.heart.getY(), "z", cz));
        boss.sound(SoundEvents.WARDEN_EMERGE, .6f, 4);
        return null;
    }

    static final class Won extends net.minecraft.world.level.saveddata.SavedData {
        private static final Factory<Won> FACTORY = new Factory<>(Won::new, (t, r) -> { var w = new Won(); w.times = t.getInt("vezes"); w.next = t.getLong("proxima"); return w; });
        int times; long next;
        static Won get(net.minecraft.server.MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_divindade"); }
        @Override public CompoundTag save(CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { t.putInt("vezes", times); t.putLong("proxima", next); return t; }
    }

    // ---- Quem luta ----------------------------------------------------------------------------------------------

    private List<ServerPlayer> crowd(double r) { return ((ServerLevel) level()).getPlayers(p -> !p.isSpectator() && p.distanceToSqr(heart.getX() + .5, heart.getY(), heart.getZ() + .5) < r * r); }
    private List<ServerPlayer> fighters() { var l = new ArrayList<>(crowd(70)); l.removeIf(p -> p.isCreative() && !FbArrival.QA || !p.isAlive() || FbFall.helpless(p)); return l; }
    private void say(String s) { for (var p : crowd(110)) FbNet.send(p, "divindade_fala", FbNet.tag("t", s)); }
    private void sound(SoundEvent s, float pitch, float volume) { level().playSound(null, getX(), getY() + 5, getZ(), s, SoundSource.HOSTILE, volume, pitch); }
    private double floor() { return heart.getY(); }
    private Vec3 mid() { return new Vec3(heart.getX() + .5, heart.getY(), heart.getZ() + .5); }
    private boolean fury() { return phase() == Act.DILUVIO || abyss(); }
    private boolean abyss() { return phase() == Act.ABISMO; }
    /** Aviso na tela, fora da voz dela. */
    private void warn(String s) { for (var p : crowd(110)) FbRoles.tell(p, s); }
    private void quake(double power, Vec3 at) { for (var p : crowd(110)) { double k = power * Math.max(.25, 1 - p.position().distanceTo(at) / 60); FbNet.send(p, "tremor", FbNet.tag("f", (float) k)); } }
    private void flash(int color, float power) { FbNet.near(this, "clarao", FbNet.tag("c", color, "f", power)); }
    private float scale() { return 1.15f + .06f * Math.max(0, fought.size() - 1); }

    @Override public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (!(level() instanceof ServerLevel l)) return;
        act++; move++;
        var here = fighters();
        for (var p : here) if (fought.add(p.getUUID()) && fought.size() > 1) { float k = getHealth() / getMaxHealth(); getAttribute(Attributes.MAX_HEALTH).setBaseValue(1400 + 520 * (fought.size() - 1)); setHealth(getMaxHealth() * k); }
        for (var p : crowd(90)) bar.addPlayer(p);
        for (var p : List.copyOf(bar.getPlayers())) if (p.isRemoved() || p.distanceToSqr(this) > 110 * 110) bar.removePlayer(p);
        bar.setProgress(getHealth() / getMaxHealth());
        // Ninguem em pe por um minuto: ela volta a dormir e a luta recomeca do zero.
        empty = here.isEmpty() ? empty + 1 : 0;
        if (empty > 1200) { leave(); return; }
        omens(l);
        tide(l);
        if (tickCount % 3 == 0 && phase() != Act.DESPERTAR) l.sendParticles(ParticleTypes.FALLING_WATER, getX(), getY() + 5, getZ(), fury() ? 14 : 5, 1.6, 2.6, 1.6, 0);
        switch (phase()) {
            case DESPERTAR -> rise(l);
            case CORPO -> { drift(here, 2.2, .11); pick(l, here); if (getHealth() < getMaxHealth() * .68f) split(l); }
            case ASAS -> guard(l, here);
            case CAIDA -> { hover(.2, .16); if (act % 8 == 0) l.sendParticles(ParticleTypes.FALLING_WATER, getX(), getY() + 6, getZ(), 30, 1.5, 2, 1.5, 0); if (act > 180) { say("Basta."); sound(SoundEvents.ENDER_DRAGON_GROWL, .55f, 5); sound(SoundEvents.WARDEN_ROAR, .5f, 6); quake(2.4, position()); flash(0x5FC8FF, .5f); phase(Act.DILUVIO); make(Move.SUBIR, 0); } }
            case DILUVIO -> { drift(here, 2.6, .17); pick(l, here); if (getHealth() < getMaxHealth() * .24f && doing() == Move.NADA) sink(l); }
            case ABISMO -> {
                if (act < 80) { hover(5, .08); var c = mid().subtract(position()).multiply(.12, 0, .12); setPos(getX() + c.x, getY(), getZ() + c.z); if (act % 8 == 0) quake(.5 + act * .012, position()); if (act == 79) { sound(SoundEvents.WARDEN_SONIC_BOOM, .5f, 6); scream(1.05, 9); quake(3, position()); flash(0xFFFFFF, .7f); } }
                else { drift(here, 2.8, .24); pick(l, here); if (act % 46 == 0) for (int i = 0; i < 4 + here.size(); i++) { double a = l.random.nextDouble() * Math.PI * 2, r = 4 + l.random.nextDouble() * 30; omen(mid().add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.4, 30, 9, 2); } }
            }
            case FIM -> end(l);
        }
    }

    private void hover(double above, double speed) { double y = floor() + above + .35 * Math.sin(tickCount * .06); setPos(getX(), getY() + Mth.clamp((y - getY()) * speed, -.6, .6), getZ()); }

    /** Desliza atras do alvo mais proximo sem sair do terraco. */
    private void drift(List<ServerPlayer> here, double above, double speed) {
        hover(above, .1);
        var goal = mid();
        var near = here.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (near != null) {
            setTarget(near);
            var to = near.position().subtract(position()).multiply(1, 0, 1);
            goal = near.position().subtract(to.normalize().scale(4.5));
            face(near.position(), doing() == Move.OLHAR ? 0 : 5);
        }
        var off = goal.subtract(mid()).multiply(1, 0, 1);
        if (off.length() > 24) off = off.normalize().scale(24);
        if (doing() == Move.INVESTIDA) return;
        if (doing() == Move.OLHAR || doing() == Move.SUBIR || doing() == Move.MARE || doing() == Move.VORTICE || doing() == Move.NAUFRAGIO) off = Vec3.ZERO;
        var step = mid().add(off).subtract(position()).multiply(1, 0, 1);
        double max = doing() == Move.NADA ? speed : speed * .6;
        if (step.length() > max) step = step.normalize().scale(max);
        setPos(getX() + step.x, getY(), getZ() + step.z);
    }

    private void face(Vec3 at, float max) {
        float want = (float) Math.toDegrees(Math.atan2(at.z - getZ(), at.x - getX())) - 90;
        float y = Mth.approachDegrees(getYRot(), want, max);
        setYRot(y); setYBodyRot(y); setYHeadRot(y);
    }

    // ---- Atos ------------------------------------------------------------------------------------------------------

    /** A esfera racha de baixo para cima e cai em cacos. */
    private void rise(ServerLevel l) {
        int cy = heart.getY() + 27;
        if (act >= 60 && act < 160) {
            int y = heart.getY() + 3 + (act - 60) / 2;
            if ((act & 1) == 0) for (int x = -25; x <= 25; x++) for (int z = -25; z <= 25; z++) {
                double r = Math.sqrt(x * x + (y - cy) * (y - cy) + z * z);
                if (r > 25.3 || r < 23.3) continue;
                var at = new BlockPos(heart.getX() + x, y, heart.getZ() + z);
                var s = l.getBlockState(at);
                if (!s.is(Blocks.TINTED_GLASS) && !s.is(Blocks.POLISHED_BLACKSTONE)) continue;
                l.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                if ((x * 31 + z * 17 + y) % 9 == 0) l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, s), at.getX() + .5, at.getY() + .5, at.getZ() + .5, 6, .4, .4, .4, .1);
            }
            if (act % 5 == 0) quake(.35 + (act - 60) * .01, mid());
            if (act % 6 == 0) { sound(SoundEvents.GLASS_BREAK, .4f + l.random.nextFloat() * .3f, 4); if (act % 24 == 0) sound(SoundEvents.TRIDENT_THUNDER.value(), .6f, 4); }
        }
        // O nucleo se desfaz por ultimo: e de dentro dele que ela sai.
        if (act >= 120 && act < 180) {
            for (int y = heart.getY() + 3 + (act - 120) * 4 / 5; y < heart.getY() + 3 + (act - 119) * 4 / 5; y++) for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) {
                if (x * x + z * z > 146) continue;
                var at = new BlockPos(heart.getX() + x, y, heart.getZ() + z);
                var s = l.getBlockState(at);
                if (!s.is(Blocks.OBSIDIAN) && !s.is(Blocks.CRYING_OBSIDIAN) && !s.is(Blocks.SEA_LANTERN)) continue;
                l.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                if ((x * 31 + z * 17 + y) % 11 == 0) l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, s), at.getX() + .5, at.getY() + .5, at.getZ() + .5, 5, .4, .4, .4, .1);
            }
            if (act % 15 == 0) sound(SoundEvents.DEEPSLATE_BREAK, .5f, 5);
        }
        if (act == 30) say("Conheço esse peso. São as minhas asas.");
        if (act == 110) say("Eu fiz o mar para ter silêncio.");
        if (act == 190) say("Vão ficar lá embaixo, com os outros.");
        setPos(getX(), Mth.lerp(Math.min(1, act / 200d), floor() + 13, floor() + 2.4), getZ());
        if (act > 240) { sound(SoundEvents.WITHER_SPAWN, .7f, 5); quake(3, mid()); flash(0xBFEFFF, .6f); phase(Act.CORPO); }
    }

    private void split(ServerLevel l) {
        say("As asas ainda lembram de mim.");
        sound(SoundEvents.EVOKER_PREPARE_SUMMON, .5f, 5);
        phase(Act.ASAS);
        entityData.set(WINGS, 15);
        double k = 1 + .22 * Math.max(0, fought.size() - 2);
        for (int i = 0; i < 4; i++) {
            Mob m = null;
            for (var id : ECHO[i].split("\\|")) { var t = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)); if (t.isPresent() && t.get().spawn(l, post(i).above(), MobSpawnType.EVENT) instanceof Mob x) { m = x; break; } }
            if (m == null) { entityData.set(WINGS, wings() & ~(1 << i)); continue; }
            var hp = m.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) { hp.removeModifiers(); hp.setBaseValue(130 * k); m.setHealth((float) (130 * k)); }
            m.setCustomName(Component.literal("Eco da Asa " + (i == 0 ? "do " : i == 3 ? "das " : "da ") + WING[i]).withColor(TINT[i]));
            m.setPersistenceRequired();
            m.addTag("tpirateswg_eco");
            m.setGlowingTag(true);
            echoes[i] = m.getUUID();
        }
    }

    private BlockPos post(int i) { return post(heart, i); }
    static BlockPos post(BlockPos heart, int i) { return heart.offset(POSTS[i][0], 2, POSTS[i][1]); }

    // ---- Ensaio, no patio de testes ----------------------------------------------------------------------------------------
    private boolean trial;
    static void trial(ServerLevel level, BlockPos heart) {
        for (var old : level.getEntitiesOfClass(FbDivinity.class, new AABB(heart).inflate(120))) old.stop();
        var boss = FbEntities.DIVINITY.get().create(level);
        if (boss == null) return;
        boss.heart = heart; boss.trial = true; boss.rematch = true;
        boss.moveTo(heart.getX() + .5, heart.getY() + 13, heart.getZ() + .5, 180, 0);
        level.addFreshEntity(boss);
        for (var p : boss.crowd(110)) FbNet.send(p, "despertar", FbNet.tag("x", heart.getX(), "y", heart.getY(), "z", heart.getZ()));
        boss.sound(SoundEvents.WARDEN_EMERGE, .6f, 4);
    }
    void stop() { leave(); }
    /** So numa luta de ensaio. */
    void skip(ServerLevel l, String to) {
        if (!trial) return;
        for (var id : echoes) if (id != null && l.getEntity(id) instanceof Entity e) e.discard();
        omens.clear(); waves.clear(); FbNet.near(this, "presagio_fim", new CompoundTag());
        switch (to) {
            case "corpo" -> { setPos(getX(), floor() + 2.4, getZ()); super.setHealth(getMaxHealth()); phase(Act.CORPO); }
            case "asas" -> { super.setHealth(getMaxHealth() * .6f); split(l); }
            case "diluvio" -> { entityData.set(WINGS, 0); super.setHealth(getMaxHealth() * .45f); phase(Act.DILUVIO); }
            case "abismo" -> { entityData.set(WINGS, 0); sink(l); }
            default -> {}
        }
    }

    /** Intocavel no alto ate as quatro asas quebrarem. */
    private void guard(ServerLevel l, List<ServerPlayer> here) {
        hover(15, .05);
        var c = mid().subtract(position()).multiply(.05, 0, .05);
        setPos(getX() + c.x, getY(), getZ() + c.z);
        setYRot(getYRot() + .8f); setYBodyRot(getYRot()); setYHeadRot(getYRot());
        for (int i = 0; i < 4; i++) {
            if ((wings() & 1 << i) == 0) continue;
            var e = echoes[i] == null ? null : l.getEntity(echoes[i]);
            if (e instanceof Mob m && m.isAlive()) {
                // Longe demais do pedestal, ele volta.
                var at = post(i);
                if (m.distanceToSqr(at.getX(), at.getY(), at.getZ()) > 32 * 32) m.teleportTo(at.getX() + .5, at.getY(), at.getZ() + .5);
                if (act % 20 == 0 && (m.getTarget() == null || !m.getTarget().isAlive())) here.stream().filter(p -> p.distanceToSqr(m) < 28 * 28).min(Comparator.comparingDouble(m::distanceToSqr)).ifPresent(m::setTarget);
                continue;
            }
            if (e == null && act < 20) continue;
            entityData.set(WINGS, wings() & ~(1 << i));
            setHealth(getHealth() - getMaxHealth() * .035f);
            warn("A Asa " + (i == 0 ? "do " : i == 3 ? "das " : "da ") + WING[i] + " se partiu.");
            quake(1.8, position()); flash(TINT[i], .35f);
            sound(SoundEvents.BEACON_DEACTIVATE, .6f, 5); sound(SoundEvents.TRIDENT_THUNDER.value(), 1.1f, 4);
            l.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 6, getZ(), 120, 2, 3, 2, .35);
        }
        if (wings() == 0) { warn("Ela caiu. Batam agora!"); quake(2.6, position()); sound(SoundEvents.ENDER_DRAGON_HURT, .5f, 5); omens.clear(); FbNet.near(this, "presagio_fim", new CompoundTag()); phase(Act.CAIDA); return; }
        if (act % 110 == 60) spears(l, here, 1);
        if (act % 260 == 200) flood();
    }

    private void pick(ServerLevel l, List<ServerPlayer> here) {
        if (here.isEmpty()) return;
        var now = doing();
        if (now == Move.NADA) {
            if (--rest > 0) return;
            boolean close = getTarget() != null && getTarget().distanceToSqr(this) < 11 * 11;
            Move next;
            if (fury() && ++storm % 6 == 0) next = Move.SUBIR;
            else {
                // Nunca o mesmo golpe duas vezes seguidas: decorar uma resposta so nao salva ninguem.
                var bag = new ArrayList<>(List.of(Move.LANCAS, Move.MARE, Move.GEISER, Move.GEISER, Move.INVESTIDA, Move.GRITO));
                if (close) { bag.add(Move.MAO); bag.add(Move.MAO); bag.add(Move.MAO); }
                if (getHealth() < getMaxHealth() * .85f) bag.add(Move.VORTICE);
                if (fury()) { bag.add(Move.OLHAR); bag.add(Move.OLHAR); bag.add(Move.VORTICE); bag.add(Move.NAUFRAGIO); bag.add(Move.NAUFRAGIO); bag.add(Move.INVESTIDA); }
                bag.removeIf(m -> m == last);
                next = bag.get(l.random.nextInt(bag.size()));
            }
            last = next;
            make(next, 0);
            if (next == Move.GEISER) sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, .5f, 6);
            if (next == Move.VORTICE) { sound(SoundEvents.CONDUIT_ACTIVATE, .5f, 6); sound(SoundEvents.BREEZE_INHALE, .4f, 6); FbNet.near(this, "presagio", FbNet.tag("x", mid().x, "y", (double) heart.getY(), "z", mid().z, "r", 13f, "t", 130, "k", 4)); warn("Ela está puxando a água. Afastem-se do centro!"); }
            if (next == Move.INVESTIDA) { dashes = abyss() ? 3 : fury() ? 2 : 1; aim(here); }
            if (next == Move.GRITO) sound(SoundEvents.WARDEN_SONIC_CHARGE, .6f, 6);
            if (next == Move.NAUFRAGIO) { sound(SoundEvents.TRIDENT_THUNDER.value(), .5f, 6); wrecks(l, here); }
            if (next == Move.LANCAS) sound(SoundEvents.EVOKER_CAST_SPELL, .5f, 4);
            if (next == Move.MARE) sound(SoundEvents.ELDER_GUARDIAN_CURSE, .6f, 4);
            if (next == Move.OLHAR) { beam = getYRot() + 90; sound(SoundEvents.BEACON_POWER_SELECT, .5f, 5); }
            if (next == Move.MAO && getTarget() != null) for (int i = 0; i < 2; i++) { var at = getTarget().position().add(getTarget().getDeltaMovement().multiply(8, 0, 8)).add(i == 0 ? 0 : 3 - l.random.nextInt(7), 0, i == 0 ? 0 : 3 - l.random.nextInt(7)); omen(at, 4.4, 24 + i * 12, 13, 1); }
            if (next == Move.SUBIR) { warn("A água vai subir. Corram para os pedestais das asas!"); sound(SoundEvents.CONDUIT_ACTIVATE, .4f, 6); FbNet.near(this, "presagio_agua", FbNet.tag("x", heart.getX(), "y", heart.getY(), "z", heart.getZ())); }
            return;
        }
        int pause = abyss() ? 8 : fury() ? 18 : 34;
        switch (now) {
            case LANCAS -> { if (move == 14 || move == 34 || fury() && move == 50) spears(l, here, 1); if (move > 66) make(Move.NADA, pause); }
            case MARE -> { if (move == 22) flood(); if (fury() && move == 58) flood(); if (move > 96) make(Move.NADA, pause); }
            case MAO -> { if (move > 52) make(Move.NADA, pause); }
            case OLHAR -> { gaze(l, here); if (move > 190) make(Move.NADA, pause + 20); }
            case SUBIR -> { drown(l, here); if (move > 230) make(Move.NADA, pause + 20); }
            case GEISER -> { if (move == 10 || fury() && move == 30) line(here); if (move > (fury() ? 72 : 58)) make(Move.NADA, pause); }
            case VORTICE -> { swirl(l); if (move > 158) make(Move.NADA, pause); }
            case INVESTIDA -> dash(l, here, pause);
            case GRITO -> { if (move == 24 || move == 40 || move == 56 || fury() && move == 72) { scream(.95, 8); sound(SoundEvents.WARDEN_SONIC_BOOM, .7f + move * .004f, 5); quake(1.2, position()); } if (move > 104) make(Move.NADA, pause); }
            case NAUFRAGIO -> { if (fury() && move == 46) wrecks(l, here); if (move > 116) make(Move.NADA, pause); }
            default -> make(Move.NADA, pause);
        }
    }

    // ---- Golpes novos --------------------------------------------------------------------------------------------------

    /** Fila de jorros que corre do pe dela ate cada alvo; na furia abre em leque. */
    private void line(List<ServerPlayer> here) {
        for (var p : here.stream().limit(5).toList()) {
            var to = p.position().add(p.getDeltaMovement().multiply(6, 0, 6)).subtract(position()).multiply(1, 0, 1).normalize();
            for (int side = fury() ? -1 : 0; side <= (fury() ? 1 : 0); side++) {
                var way = to.yRot(side * .38f);
                for (int i = 0; i < 13; i++) { var at = position().add(way.scale(3 + i * 2.7)); if (at.subtract(mid()).horizontalDistance() < 40) omen(at, 2.1, 16 + i * 3, 11, 2); }
            }
        }
    }

    /** O redemoinho puxa todo mundo para baixo dela e estoura no fim. */
    private void swirl(ServerLevel l) {
        if (move < 12 || move > 132) return;
        double k = Math.min(1, move / 90d) * (fury() ? 1.18 : 1);
        for (var p : l.getEntitiesOfClass(ServerPlayer.class, new AABB(heart).inflate(REACH, 12, REACH), this::prey)) {
            var to = mid().subtract(p.position()).multiply(1, 0, 1);
            double d = to.length();
            if (d < 1 || d > 42) continue;
            var in = to.scale(1 / d);
            var pull = in.scale(.052 * k * (1.25 - d / 60)).add(new Vec3(-in.z, 0, in.x).scale(.03 * k));
            SmpPull.apply(p, pull, 1, .4);
        }
        if (move % 3 == 0) for (int i = 0; i < 5; i++) { double a = move * .19 + i * Math.PI * .4, r = 13 - (move % 40) * .28; l.sendParticles(ParticleTypes.SPLASH, mid().x + Math.cos(a) * r, heart.getY() + .4, mid().z + Math.sin(a) * r, 9, .5, .2, .5, .1); }
        if (move % 16 == 0) { sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, .5f + move * .004f, 5); quake(.25 + move * .005, mid()); }
        if (move != 130) return;
        sound(SoundEvents.GENERIC_EXPLODE.value(), .5f, 6); sound(SoundEvents.WARDEN_SONIC_BOOM, .6f, 5);
        quake(3.2, mid()); flash(0xBFEFFF, .55f);
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, mid().x, heart.getY() + 1, mid().z, 5, 5, .5, 5, 0);
        l.sendParticles(ParticleTypes.SPLASH, mid().x, heart.getY() + 1, mid().z, 500, 6, 2, 6, .5);
        for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(heart).inflate(14, 8, 14), this::prey)) {
            var out = p.position().subtract(mid()).multiply(1, 0, 1);
            if (out.length() > 13) continue;
            hurt(p, 24);
            p.push(out.normalize().x * 1.5, 1.05, out.normalize().z * 1.5); p.hurtMarked = true;
        }
    }

    /** Escolhe a linha da investida e mostra no chao. */
    private void aim(List<ServerPlayer> here) {
        if (here.isEmpty()) { make(Move.NADA, 10); return; }
        var p = here.get(random.nextInt(here.size()));
        from = position();
        lane = p.position().add(p.getDeltaMovement().multiply(10, 0, 10)).subtract(from).multiply(1, 0, 1).normalize();
        if (lane.lengthSqr() < .1) lane = Vec3.directionFromRotation(0, getYRot());
        entityData.set(SINCE, (int) level().getGameTime()); move = 0;
        face(from.add(lane.scale(10)), 180);
        sound(SoundEvents.WARDEN_AGITATED, .5f, 5);
        FbNet.near(this, "presagio_linha", FbNet.tag("x", from.x, "y", (double) heart.getY(), "z", from.z, "a", (float) Math.atan2(lane.z, lane.x), "l", 38f, "w", 3.4f, "t", fury() ? 20 : 28));
    }

    private void dash(ServerLevel l, List<ServerPlayer> here, int pause) {
        int wind = fury() ? 20 : 28, run = 10;
        if (move < wind) { setPos(getX() - lane.x * .05, getY(), getZ() - lane.z * .05); return; }
        if (move == wind) { sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), .5f, 6); sound(SoundEvents.ENDER_DRAGON_FLAP, .5f, 6); from = position(); waves.removeIf(w -> w.speed == 0); waves.add(new Wave(from, 0, 0)); }
        if (move <= wind + run) {
            var next = position().add(lane.scale(3.4));
            if (next.subtract(mid()).horizontalDistance() < 30) setPos(next.x, floor() + 1.4, next.z);
            var hit = waves.stream().filter(w -> w.speed == 0).findFirst().map(w -> w.washed).orElse(new HashSet<>());
            for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(5.4, 7, 5.4), this::prey)) {
                if (!hit.add(p.getId())) continue;
                hurt(p, 17);
                var side = new Vec3(-lane.z, 0, lane.x); if (p.position().subtract(from).dot(side) < 0) side = side.scale(-1);
                p.push(side.x * 1.4 + lane.x * .7, .7, side.z * 1.4 + lane.z * .7); p.hurtMarked = true;
            }
            l.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1, getZ(), 40, 1.6, 1, 1.6, .15);
            l.sendParticles(ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 90, 2, 1, 2, .3);
            if (move % 3 == 0) quake(1.4, position());
            return;
        }
        waves.removeIf(w -> w.speed == 0);
        if (move < wind + run + 8) return;
        if (--dashes > 0) aim(here); else make(Move.NADA, pause);
    }

    /** Anel de som rente ao chao, bem mais rapido que a mare. Cada um pede um pulo. */
    private void scream(double speed, float damage) {
        var at = position();
        waves.add(new Wave(at, speed, damage));
        FbNet.near(this, "presagio_onda", FbNet.tag("x", at.x, "y", (double) heart.getY(), "z", at.z, "v", (float) speed));
    }

    /** Cascos do fundo do mar caem do ceu. */
    private void wrecks(ServerLevel l, List<ServerPlayer> here) {
        for (var p : here.stream().limit(3).toList()) omen(p.position(), 6, 58, 24, 3);
        for (int i = 0; i < 3 + (abyss() ? 2 : 0); i++) { double a = l.random.nextDouble() * Math.PI * 2, r = 8 + l.random.nextDouble() * 22; omen(mid().add(Math.cos(a) * r, 0, Math.sin(a) * r), 6, 62 + i * 9, 24, 3); }
    }

    private void sink(ServerLevel l) {
        omens.clear(); waves.clear(); FbNet.near(this, "presagio_fim", new CompoundTag());
        say("Então desçam comigo.");
        sound(SoundEvents.WARDEN_EMERGE, .5f, 6); sound(SoundEvents.WARDEN_ROAR, .4f, 6);
        bar.setColor(BossEvent.BossBarColor.RED);
        setHealth(getMaxHealth() * .3f);
        phase(Act.ABISMO);
    }

    // ---- Golpes --------------------------------------------------------------------------------------------------------

    private void omen(Vec3 at, double r, int delay, float damage, int kind) {
        double y = heart.getY();
        // Assenta no piso de verdade.
        var hit = level().clip(new ClipContext(new Vec3(at.x, y + 6, at.z), new Vec3(at.x, y - 4, at.z), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        var on = new Vec3(at.x, hit.getType() == HitResult.Type.MISS ? y : hit.getLocation().y, at.z);
        omens.add(new Omen(on, r, level().getGameTime() + delay, damage, kind));
        FbNet.near(this, "presagio", FbNet.tag("x", on.x, "y", on.y, "z", on.z, "r", (float) r, "t", delay, "k", kind));
    }

    private void spears(ServerLevel l, List<ServerPlayer> here, int each) {
        for (var p : here) for (int i = 0; i < each; i++) omen(p.position().add(p.getDeltaMovement().multiply(12, 0, 12)), 2.6, 24, 9, 0);
        int more = 7 + Math.min(8, here.size() * 2) + (fury() ? 6 : 0);
        for (int i = 0; i < more; i++) { double a = l.random.nextDouble() * Math.PI * 2, r = 5 + l.random.nextDouble() * 32; omen(mid().add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.6, 24 + l.random.nextInt(14), 9, 0); }
    }

    private void omens(ServerLevel l) {
        long now = l.getGameTime();
        for (var o : List.copyOf(omens)) {
            if (now < o.when) continue;
            omens.remove(o);
            if (o.kind == 2) { l.sendParticles(ParticleTypes.SPLASH, o.at.x, o.at.y + 1, o.at.z, 70, .7, 2.4, .7, .6); l.sendParticles(ParticleTypes.BUBBLE_POP, o.at.x, o.at.y + 2, o.at.z, 24, .6, 2, .6, .2); l.playSound(null, BlockPos.containing(o.at), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.4f, .6f + l.random.nextFloat() * .3f); }
            else if (o.kind == 3) {
                l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), o.at.x, o.at.y + 1.5, o.at.z, 260, 3, 1.4, 3, .4);
                l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, o.at.x, o.at.y + .6, o.at.z, 34, 3, .4, 3, .06);
                l.playSound(null, BlockPos.containing(o.at), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 5, .5f); l.playSound(null, BlockPos.containing(o.at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 5, .5f);
                quake(2.2, o.at);
            }
            else if (o.kind == 0) { l.sendParticles(ParticleTypes.SPLASH, o.at.x, o.at.y + .3, o.at.z, 60, o.r * .4, .4, o.r * .4, .4); l.sendParticles(ParticleTypes.END_ROD, o.at.x, o.at.y + 1, o.at.z, 14, .3, 2, .3, .12); l.playSound(null, BlockPos.containing(o.at), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.6f, .7f); }
            else { l.sendParticles(ParticleTypes.EXPLOSION, o.at.x, o.at.y + .6, o.at.z, 5, 1.6, .2, 1.6, 0); l.sendParticles(ParticleTypes.CLOUD, o.at.x, o.at.y + .3, o.at.z, 60, 1.5, .1, 1.5, .22); l.playSound(null, BlockPos.containing(o.at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3, .6f); quake(1.3, o.at); }
            for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(o.at, o.at).inflate(o.r + 1, 4, o.r + 1), this::prey)) if (p.position().subtract(o.at).horizontalDistance() < o.r + .3) { hurt(p, o.damage); if (o.kind > 0) { p.push(0, o.kind == 2 ? .95 : .75, 0); p.hurtMarked = true; } }
        }
    }

    private boolean prey(LivingEntity e) { return e != this && e.isAlive() && !e.getTags().contains("tpirateswg_eco") && !FbFall.helpless(e); }
    private void hurt(LivingEntity e, float n) { e.hurt(damageSources().indirectMagic(this, this), n * scale()); }

    /** Onda rente ao chao que nasce nela e varre o terraco. Pular salva. */
    private void flood() {
        waves.add(new Wave(position(), .62, 10));
        quake(.9, position());
        sound(SoundEvents.GENERIC_SPLASH, .4f, 6); sound(SoundEvents.PLAYER_ATTACK_SWEEP, .4f, 4);
        FbNet.near(this, "presagio_onda", FbNet.tag("x", getX(), "y", (double) heart.getY(), "z", getZ(), "v", .62f));
    }

    private void tide(ServerLevel l) {
        waves.removeIf(w -> w.r > REACH);
        for (var w : waves) {
            if (w.speed == 0) continue;
            w.r += w.speed;
            for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(heart).inflate(REACH + 4, 8, REACH + 4), this::prey)) {
                double d = p.position().subtract(w.at).horizontalDistance();
                if (Math.abs(d - w.r) > .55 + w.speed * .5 || p.getY() > heart.getY() + 1.05 || p.getY() < heart.getY() - 3 || !w.washed.add(p.getId())) continue;
                hurt(p, w.damage);
                var out = p.position().subtract(w.at).multiply(1, 0, 1).normalize();
                p.push(out.x * 1.3, .5, out.z * 1.3); p.hurtMarked = true;
            }
        }
    }

    /** Dois raios que giram. Torres e pedestais fazem sombra. */
    private void gaze(ServerLevel l, List<ServerPlayer> here) {
        if (move < 30) return;
        beam += 2.35;
        float y = (float) beam - 90; setYRot(y); setYBodyRot(y); setYHeadRot(y);
        if (move % 4 != 0) return;
        for (var p : here) {
            var to = p.position().subtract(position()).multiply(1, 0, 1);
            double a = Math.toDegrees(Math.atan2(to.z, to.x)), off = Math.abs(Mth.wrapDegrees(a - beam)), near = Math.min(off, 180 - off);
            if (to.length() * Math.sin(Math.toRadians(near)) > 1.5 || near > 60 || to.length() > REACH) continue;
            var eye = new Vec3(getX(), p.getY() + 1.3, getZ());
            if (l.clip(new ClipContext(eye, p.position().add(0, 1.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            hurt(p, 6); p.igniteForSeconds(0);
        }
    }

    /** A agua cobre o terraco: quem nao estiver num dos quatro pedestais se afoga. */
    private void drown(ServerLevel l, List<ServerPlayer> here) {
        if (move < 100 || move % 12 != 0) return;
        for (var p : here) {
            boolean safe = false;
            for (int i = 0; i < 4; i++) { var at = post(i); safe |= Math.hypot(p.getX() - at.getX() - .5, p.getZ() - at.getZ() - .5) < 6.2; }
            if (safe || p.getY() > heart.getY() + 5) continue;
            hurt(p, 5);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
        }
    }

    // ---- Dano e fim -----------------------------------------------------------------------------------------------------------

    @Override public boolean hurt(DamageSource s, float n) {
        if (level().isClientSide) return false;
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { if (n > 1e6) { discard(); bar.removeAllPlayers(); } return false; }
        var a = phase();
        if (!(s.getEntity() instanceof LivingEntity) || a == Act.DESPERTAR || a == Act.FIM || a == Act.ABISMO && act < 80) return false;
        if (a == Act.ASAS) { if (s.getEntity() instanceof ServerPlayer p && tickCount % 40 < 10) FbRoles.tell(p, "Enquanto houver asas, nada a alcança."); level().playSound(null, blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1, .6f); return false; }
        // Um golpe so nunca decide a luta.
        if (s.getEntity() instanceof ServerPlayer p && invulnerableTime <= 10) FbNet.send(p, "golpe", FbNet.tag("f", Math.min(1, n / 20), "c", a == Act.CAIDA));
        return super.hurt(s, Math.min(n * (a == Act.CAIDA ? 1.6f : 1), a == Act.CAIDA ? 75 : 46));
    }

    @Override public void setHealth(float h) {
        if (!level().isClientSide && isAlive() && h < 1 && phase() != Act.FIM && tickCount > 1) { super.setHealth(1); say("Eu só queria parar de ouvir."); omens.clear(); waves.clear(); quake(4, position()); flash(0xFFFFFF, 1); FbNet.near(this, "presagio_fim", new CompoundTag()); sound(SoundEvents.ENDER_DRAGON_DEATH, .6f, 6); phase(Act.FIM); return; }
        super.setHealth(h);
    }

    private void end(ServerLevel l) {
        hover(6 + act * .03, .05);
        if (act % 7 == 0) { l.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 6, getZ(), 40, 1.4, 3, 1.4, .3); sound(SoundEvents.AMETHYST_BLOCK_RESONATE, .5f + act * .006f, 4); }
        if (act == 70) say("Agora é com vocês.");
        if (act < 170) return;
        l.sendParticles(ParticleTypes.FLASH, getX(), getY() + 6, getZ(), 8, 1, 2, 1, 0);
        l.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 6, getZ(), 500, 3, 4, 3, .8);
        sound(SoundEvents.TOTEM_USE, .6f, 6); sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .8f, 6);
        if (trial) { FbNet.near(this, "vitoria", new CompoundTag()); bar.removeAllPlayers(); discard(); return; }
        var won = Won.get(l.getServer());
        won.times++; won.next = System.currentTimeMillis() + 7 * 86_400_000L; won.setDirty();
        var names = new ArrayList<String>();
        for (var p : crowd(90)) {
            if (!fought.contains(p.getUUID())) continue;
            names.add(p.getGameProfile().getName());
            FbMoney.pay(p, rematch ? 60_000 : 250_000, "A Divindade");
            FbBounty.add(p, 500_000, "divindade");
            FbTheft.give(p, new ItemStack(FbItems.SHELL.get()));
            FbTheft.give(p, new ItemStack(FbItems.TEAR.get()));
            for (var path : FbPerson.Path.values()) FbHorizon.deed(p, path, "divindade/" + path, 60, path == FbPerson.Path.COMBATENTE ? "Vencemos quem afundou o mundo." : null);
        }
        if (!names.isEmpty()) {
            var p = l.getServer().getPlayerList().getPlayerByName(names.getFirst());
            if (p != null) FbCrew.mark(p, "divindade", 1);
            var list = new ListTag(); names.forEach(n -> list.add(net.minecraft.nbt.StringTag.valueOf(n)));
            FbNet.near(this, "vitoria", new CompoundTag());
            FbNet.all(l.getServer(), "nova_era", FbNet.tag("n", list, "r", rematch));
        }
        bar.removeAllPlayers();
        discard();
    }

    private void leave() {
        for (var id : echoes) if (id != null && ((ServerLevel) level()).getEntity(id) instanceof Entity e) e.discard();
        warn("Ela voltou a dormir.");
        bar.removeAllPlayers();
        discard();
    }

    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean isPersistenceRequired() { return true; }
    @Override public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance e) { return false; }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 200 * 200; }
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(14); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.AMETHYST_CLUSTER_BREAK; }
    @Override protected SoundEvent getAmbientSound() { return phase() == Act.CAIDA ? null : SoundEvents.CONDUIT_AMBIENT; }
    @Override public float getVoicePitch() { return .55f; }

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putLong("coracao", heart.asLong()); t.putInt("ato", entityData.get(ACT)); t.putInt("asas", wings()); t.putBoolean("de_novo", rematch); t.putBoolean("ensaio", trial);
        for (int i = 0; i < 4; i++) if (echoes[i] != null) t.putUUID("eco" + i, echoes[i]);
        var l = new ListTag(); fought.forEach(u -> l.add(net.minecraft.nbt.NbtUtils.createUUID(u))); t.put("lutaram", l);
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        heart = BlockPos.of(t.getLong("coracao")); entityData.set(ACT, t.getInt("ato")); entityData.set(WINGS, t.getInt("asas")); rematch = t.getBoolean("de_novo"); trial = t.getBoolean("ensaio");
        for (int i = 0; i < 4; i++) if (t.hasUUID("eco" + i)) echoes[i] = t.getUUID("eco" + i);
        for (var x : t.getList("lutaram", 11)) fought.add(net.minecraft.nbt.NbtUtils.loadUUID(x));
        super.readAdditionalSaveData(t);
    }

    /** So para o QA: pula para um ato. */
    void qa(Act a, Move m) {
        if (a == Act.ASAS && phase() != Act.ASAS) split((ServerLevel) level());
        else if (a != phase()) phase(a);
        if (m != null) { make(m, 0); if (m == Move.OLHAR) beam = getYRot() + 90; if (m == Move.SUBIR) FbNet.near(this, "presagio_agua", FbNet.tag("x", heart.getX(), "y", heart.getY(), "z", heart.getZ())); }
    }
    void qaBreak() { for (var id : echoes) if (id != null && ((ServerLevel) level()).getEntity(id) instanceof LivingEntity e) e.kill(); }
}
