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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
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

/**
 * A Divindade que afundou o mundo, em quatro fases. Na prisao dela: o corpo e as asas (o grupo se divide pelos pedestais), depois o diluvio.
 * Com o Zenith instalado, esta classe so faz a abertura (a esfera que racha): a luta e a Ismare dele, conduzida por FbDeluge.
 * No End, com o Dragao acorrentado a ela ate o grupo quebrar as correntes. Entre as estrelas, gigantesca, com o corpo desenhado longe e so a mao ou o coracao ao alcance.
 */
public final class FbDivinity extends Mob implements Enemy {
    enum Act { DESPERTAR, CORPO, ASAS, CAIDA, DILUVIO, FIM, ABISMO, QUEDA, RASGO, FENDA, DRAGAO, CORRENTES, LIVRE, SUBIDA, NOITE, ESPACO, JUNTOS }
    enum Move { NADA, LANCAS, MARE, MAO, OLHAR, SUBIR, GEISER, VORTICE, INVESTIDA, GRITO, NAUFRAGIO, MERGULHO, SUMIR, PESO, BOLHA, ERUPCAO, FENDAS, PALMA, VARRER, RAIO, ESTRELAS, JULGAMENTO, ESTRELA, TONTA }
    static final int INTRO = 130;
    static final String MINION = "tpirateswg_eco_menor";

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WINGS = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SINCE = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    /** Centro do palco em que ela esta, para quem desenha. */
    private static final EntityDataAccessor<BlockPos> HOME = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.BLOCK_POS);
    /** 0 corpo; 1 longe, gigante; 2 mao no chao; 3 coracao exposto. */
    private static final EntityDataAccessor<Integer> FORM = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(FbDivinity.class, EntityDataSerializers.BOOLEAN);
    private static final int[][] POSTS = {{-16, -16}, {-16, 16}, {16, 16}, {16, -16}};
    private static final String[] ECHO = {"cataclysm:coralssus|minecraft:ravager", "cataclysm:ender_golem|minecraft:warden", "cataclysm:the_prowler|minecraft:vindicator", "cataclysm:ignited_revenant|minecraft:piglin_brute"};
    private static final String[] WING = {"Silêncio", "Ruína", "Ascensão", "Cinzas"};
    private static final int[] TINT = {0x7FD4FF, 0x6FD36A, 0xB48CFF, 0xFF9A4A};
    static final double REACH = 46;
    private static final String[] HORDE = {"", "cataclysm:deepling|minecraft:drowned;minecraft:drowned", "cataclysm:deepling_brute|minecraft:drowned;cataclysm:deepling_angler|minecraft:drowned;cataclysm:deepling|minecraft:drowned",
            "cataclysm:endermaptera|minecraft:endermite;minecraft:enderman", "minecraft:phantom;cataclysm:endermaptera|minecraft:vex"};

    private BlockPos heart = BlockPos.ZERO, arena = BlockPos.ZERO;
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
    private int horde = 300, shields, open, stars, given;
    private Vec3 grip = Vec3.ZERO, flow = Vec3.ZERO;
    private boolean broke;
    private FbDivineDragon dragon;
    private final List<FbSeal> chains = new ArrayList<>();
    private final List<Pool> pools = new ArrayList<>();
    private final List<Strip> strips = new ArrayList<>();
    private final List<Vec3> safe = new ArrayList<>();
    private final Set<UUID> struck = new HashSet<>(), burnt = new HashSet<>();

    /** Fenda que continua no chao; raio que cai numa faixa. */
    private record Pool(Vec3 at, double r, long until, float damage) {}
    private record Strip(Vec3 at, Vec3 way, double length, double wide, long when, float damage) {}

    private static final class Wave { final Vec3 at; final double speed; final float damage; double r = 2; final Set<Integer> washed = new HashSet<>(); Wave(Vec3 at, double speed, float damage) { this.at = at; this.speed = speed; this.damage = damage; } }

    private record Omen(Vec3 at, double r, long when, float damage, int kind) {}

    public FbDivinity(EntityType<? extends FbDivinity> type, Level level) { super(type, level); setNoGravity(true); noPhysics = true; setPersistenceRequired(); noCulling = true; }

    static AttributeSupplier.Builder attributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1000).add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 80); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ACT, 0); b.define(MOVE, 0); b.define(WINGS, 0); b.define(SINCE, 0); b.define(HOME, BlockPos.ZERO); b.define(FORM, 0); b.define(SHIELD, false); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> k) { super.onSyncedDataUpdated(k); if (FORM.equals(k)) refreshDimensions(); }
    @Override protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return switch (form()) { case 1 -> net.minecraft.world.entity.EntityDimensions.scalable(16, 26); case 2 -> net.minecraft.world.entity.EntityDimensions.scalable(9, 5); case 3 -> net.minecraft.world.entity.EntityDimensions.scalable(3.6f, 3.8f); default -> super.getDefaultDimensions(pose); };
    }
    int form() { return entityData.get(FORM); }
    private void form(int f) { if (form() != f) { entityData.set(FORM, f); refreshDimensions(); } }
    BlockPos home() { return entityData.get(HOME); }
    boolean shielded() { return entityData.get(SHIELD); }
    /** De 1 a 4. */
    int stage() { return stage(phase()); }
    static int stage(Act a) { return switch (a) { case DESPERTAR, CORPO, ASAS, CAIDA, QUEDA -> 1; case DILUVIO, ABISMO, RASGO -> 2; case FENDA, DRAGAO, CORRENTES, LIVRE, SUBIDA -> 3; default -> 4; }; }
    static boolean scene(Act a) { return switch (a) { case DESPERTAR, QUEDA, RASGO, FENDA, SUBIDA, NOITE, FIM -> true; default -> false; }; }
    boolean scene() { return scene(phase()); }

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
        if (!level.getEntitiesOfClass(FbDivinity.class, new AABB(pedestal).inflate(90)).isEmpty() || FbZenith.busy(level, pedestal)) return "Ela já está acordada.";
        long left = d.next - System.currentTimeMillis();
        if (left > 0) return "Ela dorme. Volta a acordar em " + (left / 86_400_000L > 0 ? left / 86_400_000L + " dias" : FbPowers.hours(left)) + ".";
        var boss = FbEntities.DIVINITY.get().create(level);
        if (boss == null) return "";
        boss.place(new BlockPos(cx, pedestal.getY() - 2, cz)); boss.arena = boss.heart;
        boss.rematch = d.times > 0;
        boss.moveTo(cx + .5, pedestal.getY() + 6, cz + .5, 180, 0);
        level.addFreshEntity(boss);
        boss.film("despertar");
        boss.sound(SoundEvents.WARDEN_EMERGE, .6f, 4);
        return null;
    }

    // ---- O que a luta do Zenith precisa saber ---------------------------------------------------------------------------------

    boolean rehearsal() { return trial; }
    boolean again() { return rematch; }
    Set<UUID> fought() { return fought; }
    /** So o palco da abertura: sem corpo, sem voz e sem golpes. */
    boolean stageOnly() { return FbZenith.ON; }
    private boolean opened;
    private void enter() { if (opened) return; opened = true; FbZenith.open(this); }
    /** Vencida, ela dorme sete dias. */
    static void sleep(net.minecraft.server.MinecraftServer s) { var won = Won.get(s); won.times++; won.next = System.currentTimeMillis() + 7 * 86_400_000L; won.setDirty(); }

    private void place(BlockPos at) { heart = at; entityData.set(HOME, at); }
    /** Manda a cena para todos: de onde se filma e quem aparece. */
    private void film(String id) {
        var l = new ListTag();
        for (var p : crowd(130)) { var me = FbPerson.of(p); var t = FbNet.tag("id", p.getUUID(), "n", p.getGameProfile().getName(), "f", me.role(0) == null ? "" : me.role(0).label, "x", p.getX(), "y", p.getY(), "z", p.getZ()); l.add(t); }
        cast("cena", FbNet.tag("id", id, "x", heart.getX(), "y", heart.getY(), "z", heart.getZ(), "q", l, "d", stageOnly() ? INTRO + FbZenith.OPEN_END - 4 : 0, "n", stageOnly() ? INTRO + FbZenith.ENTER + 121 : 0));
    }

    static final class Won extends net.minecraft.world.level.saveddata.SavedData {
        private static final Factory<Won> FACTORY = new Factory<>(Won::new, (t, r) -> { var w = new Won(); w.times = t.getInt("vezes"); w.next = t.getLong("proxima"); return w; });
        int times; long next;
        static Won get(net.minecraft.server.MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_divindade"); }
        @Override public CompoundTag save(CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { t.putInt("vezes", times); t.putLong("proxima", next); return t; }
    }

    // ---- Quem luta ----------------------------------------------------------------------------------------------

    private List<ServerPlayer> crowd(double r) { return ((ServerLevel) level()).getPlayers(p -> !p.isSpectator() && p.distanceToSqr(heart.getX() + .5, heart.getY(), heart.getZ() + .5) < r * r); }
    private void cast(String id, CompoundTag t) { for (var p : crowd(130)) FbNet.send(p, id, t); }
    /** Linha de acontecimento sob a barra dela, com relogio. Vazio apaga. */
    private void event(String s, int ticks) { cast("div_evento", FbNet.tag("t", s, "n", ticks)); }
    private List<ServerPlayer> fighters() { var l = new ArrayList<>(crowd(80)); l.removeIf(p -> p.isCreative() && !FbArrival.QA || !p.isAlive() || FbFall.helpless(p)); return l; }
    private void say(String s) { if (!stageOnly()) for (var p : crowd(110)) FbNet.send(p, "divindade_fala", FbNet.tag("t", s)); }
    private void sound(SoundEvent s, float pitch, float volume) { level().playSound(null, getX(), getY() + 5, getZ(), s, SoundSource.HOSTILE, volume, pitch); }
    private double floor() { return heart.getY(); }
    Vec3 mid() { return new Vec3(heart.getX() + .5, heart.getY(), heart.getZ() + .5); }
    private boolean fury() { return stage() >= 2; }
    private boolean abyss() { return phase() == Act.ABISMO || stage() > 2 && getHealth() < getMaxHealth() * .35f; }
    /** Quanto cada golpe do grupo vale: mais gente e fases mais altas pedem mais. */
    private float tough() { return (1 + .55f * Math.max(0, fought.size() - 1)) * new float[]{1, 1.1f, 1.25f, 1.35f, 1.5f}[stage()]; }
    /** Aviso na tela, fora da voz dela. */
    private void warn(String s) { for (var p : crowd(110)) FbRoles.tell(p, s); }
    private void quake(double power, Vec3 at) { for (var p : crowd(110)) { double k = power * Math.max(.25, 1 - p.position().distanceTo(at) / 60); FbNet.send(p, "tremor", FbNet.tag("f", (float) k)); } }
    private void flash(int color, float power) { cast("clarao", FbNet.tag("c", color, "f", power)); }
    private float scale() { return 1.15f + .06f * Math.max(0, fought.size() - 1); }

    @Override public void tick() {
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (!(level() instanceof ServerLevel l)) return;
        act++; move++;
        // Luta antiga guardada no meio, de antes do Zenith: acaba em paz e o grupo volta para a arena.
        if (stageOnly() && phase() != Act.DESPERTAR) { leave(); return; }
        var here = fighters();
        for (var p : here) fought.add(p.getUUID());
        if (stage() > 2 && tickCount % 100 == 1) FbDivineStage.prepare(l.getServer(), heart);
        // O lugar da volta fica pronto desde a ultima fase: no fim ninguem espera terreno.
        if (stage() > 3 && tickCount % 200 == 1) FbDivineStage.wake(l.getServer(), arena);
        if (stage() == 3 && (dragon == null || dragon.isRemoved()) && phase() != Act.SUBIDA) fly(l);
        // Ninguem em pe por um tempo: ela volta a dormir e a luta recomeca do zero.
        empty = here.isEmpty() ? empty + 1 : 0;
        if (empty > (stage() > 2 ? 240 : 1200)) { leave(); return; }
        if (scene()) { if (act % 5 == 1) FbDivineStage.spare(crowd(130)); play(l); return; }
        omens(l); tide(l); ground(l);
        if (tickCount % 3 == 0 && form() == 0) FbShow.at(l, ParticleTypes.FALLING_WATER, getX(), getY() + 5, getZ(), fury() ? 14 : 5, 1.6, 2.6, 1.6, 0);
        if (--horde < 0 && phase() != Act.CAIDA && phase() != Act.JUNTOS && !here.isEmpty()) call(l, here);
        float life = getHealth() / getMaxHealth();
        switch (phase()) {
            case CORPO -> { drift(here, 2.2, .3); pick(l, here); if (given == 0 && life < .55f) split(l); }
            case ASAS -> guard(l, here);
            case CAIDA -> { hover(.2, .16); if (act % 8 == 0) FbShow.at(l, ParticleTypes.FALLING_WATER, getX(), getY() + 6, getZ(), 30, 1.5, 2, 1.5, 0); if (act > 190) { say("Basta."); sound(SoundEvents.ENDER_DRAGON_GROWL, .55f, 5); quake(2.4, position()); lift(position(), 12, 1.2); phase(Act.CORPO); } }
            case DILUVIO -> {
                drift(here, 2.6, .42); pick(l, here);
                if (!broke && life < .7f && doing() == Move.NADA) shield(l, here);
                if (shields > 0 && tickCount > stars) { for (var s : chains) s.discard(); chains.clear(); shields = 0; entityData.set(SHIELD, false); event("", 0); warn("Tarde demais. Ela bebeu os selos!"); setHealth(Math.min(getMaxHealth(), getHealth() + getMaxHealth() * .1f)); flood(); scream(1, 10); quake(3, position()); }
                if (life < .36f && shields == 0) sink(l);
            }
            case ABISMO -> {
                if (act < 80) { hover(5, .08); center(.12); if (act % 8 == 0) quake(.5 + act * .012, position()); if (act == 79) { sound(SoundEvents.WARDEN_SONIC_BOOM, .5f, 6); scream(1.05, 9); quake(3, position()); lift(position(), 20, 1.6); flash(0xFFFFFF, .7f); } }
                else { drift(here, 2.8, .55); pick(l, here); if (act % 46 == 0) for (int i = 0; i < 4 + here.size(); i++) omen(some(30), 2.4, 30, 9, 2); }
            }
            case DRAGAO -> { drift(here, 2.6, .5); pick(l, here); if (life < .58f && doing() == Move.NADA) chain(l); }
            case CORRENTES -> bound(l, here);
            case LIVRE -> { drift(here, 2.6, .58); pick(l, here); }
            case ESPACO -> space(l, here);
            case JUNTOS -> together(l, here);
            default -> {}
        }
    }

    private void center(double k) { var c = mid().subtract(position()).multiply(k, 0, k); setPos(getX() + c.x, getY(), getZ() + c.z); }
    private Vec3 some(double far) { double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * Math.min(far, FbDivineStage.radius(heart) - 3); return mid().add(Math.cos(a) * r, 0, Math.sin(a) * r); }
    private Vec3 keep(Vec3 at, double far) { var o = at.subtract(mid()).multiply(1, 0, 1); double m = Math.min(far, FbDivineStage.radius(heart) - 3); if (o.length() > m) o = o.normalize().scale(m); return mid().add(o); }
    /** Arranca pedacos do chao, so no desenho. */
    private void lift(Vec3 at, double r, double power) { cast("div_blocos", FbNet.tag("x", at.x, "y", floor(), "z", at.z, "r", (float) r, "p", (float) power)); }

    // ---- Cenas entre as fases ------------------------------------------------------------------------------------------

    private void play(ServerLevel l) {
        switch (phase()) {
            case DESPERTAR -> rise(l);
            case QUEDA -> {
                hover(9, .07); center(.1);
                if (act == 14) say("Vocês feriram o mar. Agora bebam.");
                if (act > 20 && act % 9 == 0) quake(.5 + act * .012, position());
                if (act == 62) { sound(SoundEvents.TRIDENT_THUNDER.value(), .5f, 8); sound(SoundEvents.WARDEN_ROAR, .5f, 7); flash(0x5FC8FF, .8f); quake(3.2, position()); lift(mid(), 24, 1.8); }
                if (act > 96) { fill(); FbDivineStage.prepare(l.getServer(), FbDivineStage.END); phase(Act.DILUVIO); }
            }
            case RASGO -> {
                hover(12, .05); center(.1);
                if (act == 12) say("Este mundo é pequeno demais para mim.");
                if (act == 60) { sound(SoundEvents.END_PORTAL_SPAWN, .6f, 8); sound(SoundEvents.WARDEN_SONIC_BOOM, .4f, 7); quake(2.6, position()); lift(mid(), 40, 2.4); flash(0xB45CFF, .6f); }
                if (act > 64) { if (act % 10 == 0) quake(1.2, position()); for (var p : crowd(80)) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 12, 2, false, false)); }
                if (act > 124 && (FbDivineStage.ready(FbDivineStage.END) || act > 900)) cross(l, FbDivineStage.END, Act.FENDA, "fenda");
            }
            case FENDA -> {
                if (act == 1) { film("fenda"); setPos(mid().x, floor() + 26, mid().z); }
                if (act == 24 && dragon != null) dragon.dive(mid(), .6, 14);
                if (act == 74) say("Aqui, até o dragão se ajoelha.");
                setPos(mid().x, Mth.lerp(smooth((act - 84) / 50f), floor() + 26, floor() + 2.6), mid().z);
                if (act == 134) { quake(3, position()); lift(mid(), 18, 1.8); sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, .5f, 8); flash(0xB45CFF, .5f); }
                if (act > 172) { fill(); phase(Act.DRAGAO); }
            }
            case SUBIDA -> {
                hover(18, .05); center(.1);
                if (act == 10) say("Não. Vocês deviam ter ficado no fundo!");
                if (act == 40) { sound(SoundEvents.ENDER_DRAGON_GROWL, 1.1f, 8); if (dragon != null) dragon.dive(mid(), 2.4, 10); }
                if (act == 84) { flash(0xFFFFFF, .7f); sound(SoundEvents.TOTEM_USE, .5f, 6); quake(2.4, position()); }
                if (act > 84) for (var p : crowd(80)) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 12, 6, false, false));
                if (act > 126 && (FbDivineStage.ready(FbDivineStage.SPACE) || act > 900)) cross(l, FbDivineStage.SPACE, Act.NOITE, "noite");
            }
            case NOITE -> {
                form(1); setPos(chest());
                if (act == 1) film("noite");
                if (act == 80) say("Olhem para mim. Eu sou o silêncio entre as estrelas.");
                if (act == 124) { sound(SoundEvents.WARDEN_ROAR, .35f, 14); quake(3.4, mid()); flash(0x9FD8FF, .6f); }
                if (act > 196) { fill(); phase(Act.ESPACO); rest = 20; }
            }
            case FIM -> end(l);
            default -> {}
        }
    }
    static float smooth(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    private Vec3 chest() { return mid().add(0, 14, -66); }
    private void fill() { super.setHealth(getMaxHealth()); given = 0; broke = false; stars = 0; rest = 30; }
    private void clear() { omens.clear(); waves.clear(); pools.clear(); strips.clear(); safe.clear(); for (var s : chains) s.discard(); chains.clear(); shields = 0; entityData.set(SHIELD, false); cast("presagio_fim", new CompoundTag()); event("", 0); }

    /** Leva o grupo e ela mesma para outro palco. */
    private void cross(ServerLevel l, BlockPos stage, Act next, String id) {
        var to = l.getServer().getLevel(Level.END);
        var n = to == null ? null : FbEntities.DIVINITY.get().create(to);
        if (n == null) { phase(Act.JUNTOS); return; }
        clear(); sweep();
        var all = crowd(130);
        n.place(stage); n.arena = arena; n.trial = trial; n.rematch = rematch; n.fought.addAll(fought);
        n.moveTo(stage.getX() + .5, stage.getY() + 26, stage.getZ() + .5, 180, 0);
        n.entityData.set(ACT, next.ordinal()); n.entityData.set(SINCE, (int) to.getGameTime());
        if (next == Act.NOITE) { n.form(1); n.setPos(n.chest()); }
        for (var p : all) FbNet.send(p, "div_escuro", new CompoundTag());
        to.addFreshEntity(n);
        int i = 0; for (var p : all) FbDivineStage.send(p, stage, arena, i++, all.size());
        if (dragon != null) dragon.discard();
        discard();
    }

    private void fly(ServerLevel l) {
        dragon = new FbDivineDragon(l, this);
        dragon.free = phase() == Act.LIVRE;
        dragon.moveTo(mid().x + 90, floor() + 30, mid().z, 90, 0);
        l.addFreshEntity(dragon);
    }

    /** Apaga quem ela chamou. */
    private void sweep() { for (var e : level().getEntitiesOfClass(Mob.class, new AABB(heart).inflate(140), e -> e.getTags().contains(MINION) || e.getTags().contains("tpirateswg_eco"))) e.discard(); }

    private void call(ServerLevel l, List<ServerPlayer> here) {
        horde = stage() == 1 ? 420 : stage() == 4 ? 380 : 320;
        int have = l.getEntitiesOfClass(Mob.class, new AABB(heart).inflate(70), e -> e.getTags().contains(MINION) && !(e instanceof FbDivineDragon)).size(), want = Math.min(2 + here.size(), 3 + 2 * here.size() - have);
        if (want <= 0 || phase() == Act.ASAS) return;
        var kinds = HORDE[stage()].split(";");
        sound(SoundEvents.EVOKER_PREPARE_SUMMON, .5f, 5);
        for (int i = 0; i < want; i++) {
            var at = some(24);
            var e = SmpRemake.summon(l, new SmpSculpt.Mob(BlockPos.containing(at.x, floor() + (stage() == 4 ? 4 : 0), at.z), kinds[random.nextInt(kinds.length)], null, 22 + 6 * stage(), 3 + stage(), 1, MINION));
            if (e instanceof Mob m) { m.setTarget(here.get(random.nextInt(here.size()))); FbShow.at(l, ParticleTypes.SOUL_FIRE_FLAME, at.x, floor() + 1, at.z, 40, .4, 1, .4, .06); }
        }
    }

    private void hover(double above, double speed) { double y = floor() + above + .35 * Math.sin(tickCount * .06); setPos(getX(), getY() + Mth.clamp((y - getY()) * speed, -.6, .6), getZ()); }

    /** Persegue em curva: passa pelo lado do alvo em vez de parar na frente dele. */
    private void drift(List<ServerPlayer> here, double above, double speed) {
        if (doing() == Move.MERGULHO || doing() == Move.SUMIR) return;
        if (doing() == Move.TONTA) { hover(.4, .2); return; }
        hover(above, .14);
        var goal = mid();
        var near = here.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (near != null) {
            setTarget(near);
            var to = near.position().subtract(position()).multiply(1, 0, 1);
            var way = to.lengthSqr() < .01 ? new Vec3(1, 0, 0) : to.normalize();
            goal = near.position().subtract(way.yRot(.9f * Mth.sin(tickCount * .021f)).scale(5));
            face(near.position(), doing() == Move.OLHAR ? 0 : 9);
        }
        if (doing() == Move.INVESTIDA) return;
        if (doing() == Move.OLHAR || doing() == Move.SUBIR || doing() == Move.MARE || doing() == Move.VORTICE || doing() == Move.NAUFRAGIO || doing() == Move.ERUPCAO) goal = mid();
        var step = keep(goal, 26).subtract(position()).multiply(1, 0, 1);
        double max = doing() == Move.NADA ? speed : speed * .6;
        if (step.length() > max) step = step.normalize().scale(max);
        flow = flow.lerp(step, .22);
        setPos(getX() + flow.x, getY(), getZ() + flow.z);
    }

    private void face(Vec3 at, float max) {
        float want = (float) Math.toDegrees(Math.atan2(at.z - getZ(), at.x - getX())) - 90;
        float y = Mth.approachDegrees(getYRot(), want, max);
        setYRot(y); setYBodyRot(y); setYHeadRot(y);
    }

    // ---- Atos ------------------------------------------------------------------------------------------------------

    /** A esfera racha de baixo para cima e cai em cacos. */
    private void rise(ServerLevel l) {
        int act = this.act - INTRO;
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
                if ((x * 31 + z * 17 + y) % 9 == 0) FbShow.at(l, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, s), at.getX() + .5, at.getY() + .5, at.getZ() + .5, 6, .4, .4, .4, .1);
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
                if ((x * 31 + z * 17 + y) % 11 == 0) FbShow.at(l, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, s), at.getX() + .5, at.getY() + .5, at.getZ() + .5, 5, .4, .4, .4, .1);
            }
            if (act % 15 == 0) sound(SoundEvents.DEEPSLATE_BREAK, .5f, 5);
        }
        if (act == 30) say("Conheço esse peso. São as minhas asas.");
        if (act == 110) say("Eu fiz o mar para ter silêncio.");
        if (act == 190) say("Vão ficar lá embaixo, com os outros.");
        if (stageOnly()) { if (act >= FbZenith.ENTER) enter(); if (act >= FbZenith.OPEN_END) discard(); return; }
        setPos(getX(), Mth.lerp(Math.min(1, act / 200d), floor() + 13, floor() + 2.4), getZ());
        if (act > 240) { sound(SoundEvents.WITHER_SPAWN, .7f, 5); quake(3, mid()); flash(0xBFEFFF, .6f); given = 0; phase(Act.CORPO); }
    }

    private void split(ServerLevel l) {
        given = 1; clear();
        say("As asas ainda lembram de mim.");
        sound(SoundEvents.EVOKER_PREPARE_SUMMON, .5f, 5);
        phase(Act.ASAS);
        event("Dividam-se: um Eco em cada pedestal", 0);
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
        if (FbZenith.trying(level.getServer())) FbZenith.stop(level.getServer());
        for (var old : level.getEntitiesOfClass(FbDivinity.class, new AABB(heart).inflate(120))) old.stop();
        var boss = FbEntities.DIVINITY.get().create(level);
        if (boss == null) return;
        boss.place(heart); boss.arena = heart; boss.trial = true; boss.rematch = true;
        boss.moveTo(heart.getX() + .5, heart.getY() + 13, heart.getZ() + .5, 180, 0);
        level.addFreshEntity(boss);
        boss.film("despertar");
        boss.sound(SoundEvents.WARDEN_EMERGE, .6f, 4);
    }
    void stop() { leave(); }
    /** So numa luta de ensaio. */
    void skip(ServerLevel l, String to) {
        if (!trial) return;
        for (var id : echoes) if (id != null && l.getEntity(id) instanceof Entity e) e.discard();
        clear(); entityData.set(WINGS, 0); cast("div_corta", new CompoundTag());
        if (stageOnly()) { enter(); discard(); return; }
        switch (to) {
            case "corpo" -> { setPos(getX(), floor() + 2.4, getZ()); fill(); phase(Act.CORPO); }
            case "asas" -> { super.setHealth(getMaxHealth() * .55f); split(l); }
            case "queda" -> { phase(Act.QUEDA); film("queda"); }
            case "diluvio" -> { fill(); phase(Act.DILUVIO); }
            case "abismo" -> sink(l);
            case "fim_do_mundo" -> { FbDivineStage.prepare(l.getServer(), FbDivineStage.END); phase(Act.RASGO); film("rasgo"); }
            case "correntes" -> { if (stage() == 3) { super.setHealth(getMaxHealth() * .57f); chain(l); } }
            case "livre" -> { if (stage() == 3) loose(l); }
            case "espaco" -> { FbDivineStage.prepare(l.getServer(), FbDivineStage.SPACE); phase(Act.SUBIDA); film("subida"); }
            case "estrela" -> { if (stage() == 4) { stars = 0; super.setHealth(getMaxHealth() * .77f); } }
            case "juntos" -> { if (stage() == 4) finale(); }
            case "vence" -> { if (stage() == 4) { clear(); phase(Act.FIM); film("fim"); } }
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
            setHealth(getHealth() - getMaxHealth() * .03f);
            event("Ecos das asas: " + Integer.bitCount(wings()) + " de 4", 0);
            warn("A Asa " + (i == 0 ? "do " : i == 3 ? "das " : "da ") + WING[i] + " se partiu.");
            quake(1.8, position()); flash(TINT[i], .35f);
            sound(SoundEvents.BEACON_DEACTIVATE, .6f, 5); sound(SoundEvents.TRIDENT_THUNDER.value(), 1.1f, 4);
            FbShow.at(l, ParticleTypes.END_ROD, getX(), getY() + 6, getZ(), 120, 2, 3, 2, .35);
        }
        if (wings() == 0) { warn("Ela caiu. Batam agora!"); quake(2.6, position()); sound(SoundEvents.ENDER_DRAGON_HURT, .5f, 5); omens.clear(); cast("presagio_fim", new CompoundTag()); event("", 0); phase(Act.CAIDA); return; }
        if (act % 110 == 60) spears(l, here, 1);
        if (act % 260 == 200) flood();
    }

    private void pick(ServerLevel l, List<ServerPlayer> here) {
        if (here.isEmpty()) return;
        if (doing() == Move.NADA) { if (--rest <= 0) start(l, here, choose(here)); return; }
        go(l, here);
    }

    /** Ensaio: o proximo golpe escolhido a dedo. */
    private Move wish;
    void wish(String m) { if (trial) { wish = Move.valueOf(m); make(Move.NADA, 2); } }
    private Move choose(List<ServerPlayer> here) {
        if (wish != null) { var m = wish; wish = null; return m; }
        boolean close = getTarget() != null && getTarget().distanceToSqr(this) < 11 * 11, team = here.size() > 1;
        if (stage() == 2 && ++storm % 7 == 0) return Move.SUBIR;
        // Nunca o mesmo golpe duas vezes seguidas: decorar uma resposta so nao salva ninguem.
        var bag = new ArrayList<Move>();
        switch (stage()) {
            case 1 -> { bag.addAll(List.of(Move.LANCAS, Move.MARE, Move.GEISER, Move.INVESTIDA, Move.GRITO, Move.MERGULHO, Move.MERGULHO, Move.ERUPCAO)); if (given > 0) bag.addAll(List.of(Move.VORTICE, Move.SUMIR)); }
            case 2 -> bag.addAll(List.of(Move.LANCAS, Move.MARE, Move.GEISER, Move.INVESTIDA, Move.INVESTIDA, Move.GRITO, Move.MERGULHO, Move.MERGULHO, Move.ERUPCAO, Move.VORTICE, Move.SUMIR, Move.SUMIR, Move.OLHAR, Move.NAUFRAGIO));
            default -> bag.addAll(List.of(Move.LANCAS, Move.FENDAS, Move.FENDAS, Move.INVESTIDA, Move.GRITO, Move.MERGULHO, Move.MERGULHO, Move.ERUPCAO, Move.SUMIR, Move.SUMIR, Move.SUMIR, Move.GEISER));
        }
        if (close) { bag.add(Move.MAO); bag.add(Move.MAO); }
        if (team || stage() > 1) bag.add(Move.PESO);
        if (team) { bag.add(Move.PESO); bag.add(Move.BOLHA); bag.add(Move.BOLHA); }
        bag.removeIf(m -> m == last);
        return bag.get(random.nextInt(bag.size()));
    }

    private void start(ServerLevel l, List<ServerPlayer> here, Move next) {
        last = next;
        make(next, 0);
        switch (next) {
            case GEISER -> sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, .5f, 6);
            case VORTICE -> { sound(SoundEvents.CONDUIT_ACTIVATE, .5f, 6); sound(SoundEvents.BREEZE_INHALE, .4f, 6); cast("presagio", FbNet.tag("x", mid().x, "y", (double) heart.getY(), "z", mid().z, "r", 13f, "t", 130, "k", 4)); warn("Ela está puxando a água. Afastem-se do centro!"); }
            case INVESTIDA -> { dashes = abyss() ? 4 : fury() ? 3 : 2; aim(here); }
            case GRITO -> sound(SoundEvents.WARDEN_SONIC_CHARGE, .6f, 6);
            case NAUFRAGIO -> { sound(SoundEvents.TRIDENT_THUNDER.value(), .5f, 6); wrecks(l, here); }
            case LANCAS -> sound(SoundEvents.EVOKER_CAST_SPELL, .5f, 4);
            case MARE -> sound(SoundEvents.ELDER_GUARDIAN_CURSE, .6f, 4);
            case OLHAR -> { beam = getYRot() + 90; sound(SoundEvents.BEACON_POWER_SELECT, .5f, 5); }
            case MAO -> { if (getTarget() != null) for (int i = 0; i < (fury() ? 3 : 2); i++) { var at = getTarget().position().add(getTarget().getDeltaMovement().multiply(8, 0, 8)).add(i == 0 ? 0 : 3 - random.nextInt(7), 0, i == 0 ? 0 : 3 - random.nextInt(7)); omen(at, 4.4, (fury() ? 16 : 20) + i * 9, 13, 1); } }
            case SUBIR -> { warn("A água vai subir. Corram para os pedestais das asas!"); sound(SoundEvents.CONDUIT_ACTIVATE, .4f, 6); cast("presagio_agua", FbNet.tag("x", heart.getX(), "y", heart.getY(), "z", heart.getZ())); }
            case MERGULHO -> { dashes = abyss() ? 3 : fury() ? 2 : 1; sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), .5f, 5); }
            case SUMIR -> { dashes = abyss() ? 4 : fury() ? 3 : 2; sound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, .6f, 5); }
            case ERUPCAO -> { sound(SoundEvents.WARDEN_EMERGE, .8f, 6); rings(); }
            case FENDAS -> { sound(SoundEvents.END_PORTAL_FRAME_FILL, .5f, 6); for (int i = 0; i < 4 + here.size(); i++) omen(i < here.size() ? here.get(i).position() : some(30), 3.8, 26 + i * 4, 9, 7); }
            case PESO -> {
                var p = here.get(random.nextInt(here.size()));
                boolean team = here.size() > 1;
                omen(p.position(), 4.6, 70, team ? 14 + 13 * here.size() : 17, 6);
                warn(team ? "O peso do mundo cai sobre " + p.getGameProfile().getName() + ". Todos no círculo dourado, juntos!" : "O peso do mundo está caindo. Defenda-se ou corra!");
                sound(SoundEvents.BELL_RESONATE, .5f, 6);
            }
            case BOLHA -> {
                var far = here.stream().filter(p -> p != getTarget()).toList();
                var p = far.isEmpty() ? here.get(0) : far.get(random.nextInt(far.size()));
                var s = FbSeal.spawn(this, FbSeal.Kind.BOLHA, p.position().add(0, -.4, 0), 24 + 10 * here.size());
                if (s != null) { s.held = p.getUUID(); s.from = p.position().add(0, -.4, 0); }
                warn(p.getGameProfile().getName() + " está preso numa bolha. Estourem!");
                sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, .5f, 6);
            }
            default -> {}
        }
    }

    private void go(ServerLevel l, List<ServerPlayer> here) {
        int pause = abyss() ? 5 : fury() ? 12 : 20;
        switch (doing()) {
            case LANCAS -> { if (move == 10 || move == 26 || fury() && move == 40) spears(l, here, 1); if (move > 52) make(Move.NADA, pause); }
            case MARE -> { if (move == 18) flood(); if (fury() && move == 40) flood(); if (move > 74) make(Move.NADA, pause); }
            case MAO -> { if (move > (fury() ? 46 : 42)) make(Move.NADA, pause); }
            case OLHAR -> { gaze(l, here); if (move > 190) make(Move.NADA, pause + 12); }
            case SUBIR -> { drown(l, here); if (move > 230) make(Move.NADA, pause + 12); }
            case GEISER -> { if (move == 8 || move == 24 || fury() && move == 38) line(here); if (move > (fury() ? 62 : 50)) make(Move.NADA, pause); }
            case VORTICE -> { swirl(l); if (move == 60 || move == 100) spears(l, here, 0); if (move > 150) make(Move.NADA, pause); }
            case INVESTIDA -> dash(l, here, pause);
            case GRITO -> { if (move == 20 || move == 33 || move == 46 || fury() && move == 59) { scream(1.02, 8); lift(position(), 9, .9); sound(SoundEvents.WARDEN_SONIC_BOOM, .7f + move * .004f, 5); quake(1.2, position()); } if (move > 84) make(Move.NADA, pause); }
            case NAUFRAGIO -> { if (move == 40) wrecks(l, here); if (move > 104) make(Move.NADA, pause); }
            case MERGULHO -> plunge(here, pause);
            case SUMIR -> vanish(l, here, pause);
            case ERUPCAO -> { if (move > 66) make(Move.NADA, pause); }
            case FENDAS -> { if (move > 44) make(Move.NADA, pause); }
            case PESO -> { if (move == 30) spears(l, List.of(), 0); if (move > 80) make(Move.NADA, pause); }
            case BOLHA -> { if (move == 20) line(here); if (move > 44) make(Move.NADA, pause); }
            case TONTA -> { if (move % 10 == 0) FbShow.at(l, ParticleTypes.ENCHANTED_HIT, getX(), getY() + 12, getZ(), 30, 1.6, .6, 1.6, .2); if (move > 100) { sound(SoundEvents.ENDER_DRAGON_GROWL, .6f, 5); make(Move.NADA, pause); } }
            default -> make(Move.NADA, pause);
        }
    }

    /** Aneis que abrem o chao de dentro para fora. O anel que ja estourou e o lugar seguro. */
    private void rings() {
        double far = FbDivineStage.radius(heart) - 6;
        for (int ring = 0; 4 + ring * 5.4 < far && ring < 6; ring++) {
            double r = 4 + ring * 5.4; int n = 4 + ring * 6;
            for (int i = 0; i < n; i++) { double a = i * 2 * Math.PI / n + ring * .3; var at = position().add(Math.cos(a) * r, 0, Math.sin(a) * r); if (at.subtract(mid()).horizontalDistance() < far + 4) omen(at, 3, 20 + ring * 9, 12, 10); }
        }
    }

    /** Sobe num salto, some no alto e cai em cima de alguem levantando o chao. */
    private void plunge(List<ServerPlayer> here, int pause) {
        int up = fury() ? 13 : 17;
        if (move < up) { setPos(getX(), getY() + 1.5, getZ()); if (move == 1) lift(position(), 6, .8); return; }
        if (move == up) {
            var p = here.get(random.nextInt(here.size()));
            grip = keep(p.position().add(p.getDeltaMovement().multiply(10, 0, 10)), 38);
            omen(grip, 7.5, 20, 19, 5);
            setPos(grip.x, floor() + 24, grip.z);
            sound(SoundEvents.WARDEN_AGITATED, .4f, 6);
            return;
        }
        if (move < up + 16) return;
        if (move <= up + 20) { setPos(grip.x, Mth.lerp((move - up - 16) / 4d, floor() + 24, floor() + 1.6), grip.z); return; }
        if (move == up + 21) scream(.9, 7);
        if (move < up + 30) return;
        if (--dashes > 0) make(Move.MERGULHO, 0); else make(Move.NADA, pause + 8);
    }

    /** Desfaz-se em agua e volta nas costas de alguem. */
    private void vanish(ServerLevel l, List<ServerPlayer> here, int pause) {
        if (move == 5) { FbShow.at(l, ParticleTypes.SPLASH, getX(), getY() + 6, getZ(), 400, 1.6, 5, 1.6, .5); FbShow.at(l, ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 6, getZ(), 80, 1.4, 4, 1.4, .08); sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, .5f, 5); }
        if (move == 8) {
            var p = here.get(random.nextInt(here.size()));
            setTarget(p);
            var back = Vec3.directionFromRotation(0, p.getYRot()).scale(-4.5);
            var at = keep(p.position().add(back), 40);
            setPos(at.x, floor() + 1.6, at.z);
            face(p.position(), 360);
            FbShow.at(l, ParticleTypes.SPLASH, getX(), getY() + 6, getZ(), 400, 1.6, 5, 1.6, .5);
            sound(SoundEvents.WARDEN_ATTACK_IMPACT, .5f, 5);
            var way = Vec3.directionFromRotation(0, getYRot());
            for (int i = 0; i < 5; i++) omen(position().add(way.yRot((i - 2) * .5f).scale(6.5)), 3.2, 13, 15, 1);
        }
        if (move < 30) return;
        if (--dashes > 0) make(Move.SUMIR, 0); else make(Move.NADA, pause);
    }

    // ---- Selos do escudo, na segunda fase --------------------------------------------------------------------------------

    private void shield(ServerLevel l, List<ServerPlayer> here) {
        broke = true;
        shields = 3 + here.size() / 2;
        entityData.set(SHIELD, true);
        double turn = random.nextDouble() * 6;
        for (int i = 0; i < shields; i++) { double a = turn + i * 2 * Math.PI / shields; var s = FbSeal.spawn(this, FbSeal.Kind.ESCUDO, mid().add(Math.cos(a) * 24, 1.2, Math.sin(a) * 24), 46 + 22 * here.size()); if (s != null) chains.add(s); }
        open = 0;
        say("Nem a dor de vocês me alcança.");
        warn("Um escudo a protege. Quebrem os selos antes que ela junte o mar!");
        event("Selos do escudo: 0 de " + shields, 32 * 20);
        sound(SoundEvents.BEACON_ACTIVATE, .5f, 7); quake(1.8, position());
        stars = tickCount + 32 * 20;
    }

    void broken(FbSeal s) {
        var l = (ServerLevel) level();
        int left;
        FbShow.at(l, ParticleTypes.FLASH, s.getX(), s.getY() + s.getBbHeight() / 2, s.getZ(), 2, .2, .2, .2, 0);
        lift(s.position(), 6, 1.2);
        switch (s.kind()) {
            case BOLHA -> { s.discard(); sound(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, .5f, 3); }
            case ESCUDO -> {
                s.discard(); chains.remove(s); shields--;
                sound(SoundEvents.GLASS_BREAK, .5f, 5); quake(1.3, position());
                left = shields;
                if (left > 0) { event("Selos que faltam: " + left, Math.max(20, stars - tickCount)); return; }
                entityData.set(SHIELD, false); event("", 0);
                warn("O escudo caiu. Batam agora!"); flash(0x9FE8FF, .6f); sound(SoundEvents.BEACON_DEACTIVATE, .5f, 7); omens.clear(); cast("presagio_fim", new CompoundTag());
                make(Move.TONTA, 0);
            }
            case CORRENTE -> {
                var pair = chains.stream().filter(o -> o != s && o.number / 2 == s.number / 2 && !o.isRemoved()).findFirst().orElse(null);
                sound(SoundEvents.CHAIN_BREAK, .5f, 6); quake(1.4, s.position());
                if (fighters().size() > 1 && pair != null && !pair.dim()) { s.wait(200); warn("A corrente cedeu, mas vai se refazer. Quebrem o par dela em 10 segundos!"); return; }
                s.discard(); chains.remove(s);
                if (pair != null && pair.dim()) { pair.discard(); chains.remove(pair); }
                left = chains.size();
                if (left > 0) { event("Correntes que faltam: " + left, 0); return; }
                loose(l);
            }
            case ESTRELA -> {
                s.discard(); event("", 0); open = 150; form(3); setPos(mid().add(0, 1.4, -6));
                setHealth(Math.max(2, getHealth() - getMaxHealth() * .06f));
                warn("A estrela se partiu. O coração dela está aberto!"); flash(0xFFF0C0, .8f); quake(3.4, mid()); sound(SoundEvents.GENERIC_EXPLODE.value(), .5f, 9);
                omens.clear(); strips.clear(); cast("presagio_fim", new CompoundTag());
                make(Move.TONTA, 0);
            }
        }
    }

    /** A estrela chegou inteira. */
    void crushed(FbSeal s) {
        event("", 0); flash(0xFFB060, .9f); quake(3.4, mid()); lift(mid(), 24, 2); sound(SoundEvents.GENERIC_EXPLODE.value(), .4f, 10);
        for (var p : level().getEntitiesOfClass(LivingEntity.class, new AABB(heart).inflate(40, 30, 40), this::prey)) { hurt(p, 17); p.push(0, 1.1, 0); p.hurtMarked = true; }
        make(Move.NADA, 40);
    }

    // ---- O Dragao -------------------------------------------------------------------------------------------------------------

    private void chain(ServerLevel l) {
        phase(Act.CORRENTES);
        omens.clear(); waves.clear(); cast("presagio_fim", new CompoundTag());
        entityData.set(SHIELD, true);
        int n = Math.max(1, fighters().size());
        for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + i * Math.PI / 2; var s = FbSeal.spawn(this, FbSeal.Kind.CORRENTE, mid().add(Math.cos(a) * 21, 1, Math.sin(a) * 21), 50 + 24 * n); if (s != null) { s.number = i; chains.add(s); } }
        say("Ele me serve. Tudo que morre me serve.");
        warn(n > 1 ? "Libertem o Dragão! As correntes caem em pares: dividam-se." : "Quebre as correntes e liberte o Dragão!");
        event("Correntes que faltam: 4", 0);
        sound(SoundEvents.CHAIN_PLACE, .4f, 8);
    }

    private void bound(ServerLevel l, List<ServerPlayer> here) {
        hover(17, .06); center(.05);
        setYRot(getYRot() + 1.2f); setYBodyRot(getYRot()); setYHeadRot(getYRot());
        if (chains.isEmpty()) { loose(l); return; }
        if (act % 80 == 50) spears(l, here, 1);
        if (act % 170 == 120) line(here);
        if (act % 230 == 200) flood();
    }

    private void loose(ServerLevel l) {
        for (var s : chains) s.discard(); chains.clear();
        entityData.set(SHIELD, false); event("", 0);
        phase(Act.LIVRE);
        if (dragon != null) { dragon.free = true; FbShow.at(l, ParticleTypes.EXPLOSION_EMITTER, dragon.getX(), dragon.getY(), dragon.getZ(), 6, 4, 2, 4, 0); }
        sound(SoundEvents.ENDER_DRAGON_GROWL, 1.2f, 10); sound(SoundEvents.CHAIN_BREAK, .4f, 8); quake(3, position()); flash(0xD8A0FF, .6f);
        warn("O Dragão está livre, e está do lado de vocês!");
        setPos(getX(), floor() + 3, getZ());
        make(Move.TONTA, 0);
    }

    /** Proximo rasante. Devolve a espera ate o seguinte. */
    int dive(FbDivineDragon d) {
        var here = fighters();
        if (here.isEmpty()) return 60;
        burnt.clear(); given = 0;
        var at = d.free ? position() : here.get(random.nextInt(here.size())).position();
        double a = random.nextDouble() * Math.PI * 2;
        d.dive(new Vec3(at.x, floor(), at.z), a, 40);
        cast("presagio_linha", FbNet.tag("x", at.x - Math.cos(a) * 60, "y", floor(), "z", at.z - Math.sin(a) * 60, "a", (float) a, "l", 120f, "w", 5f, "t", 56, "k", d.free ? 1 : 0));
        if (d.free) warn("O Dragão vai passar. Saiam da frente dela!");
        return d.free ? 230 : 190;
    }

    /** Cada tique do rasante. */
    void breath(FbDivineDragon d, double k) {
        if (scene() || !(level() instanceof ServerLevel l)) return;
        FbShow.at(l, ParticleTypes.DRAGON_BREATH, d.getX(), d.getY() - 1.5, d.getZ(), 60, 2.4, 1.6, 2.4, .08);
        if (d.free) {
            if (given == 0 && d.position().subtract(position()).horizontalDistance() < 9) {
                given = 1;
                setHealth(Math.max(2, getHealth() - getMaxHealth() * .05f));
                sound(SoundEvents.ENDER_DRAGON_HURT, .6f, 7); quake(2.6, position()); lift(position(), 11, 1.6); flash(0xD8A0FF, .35f);
                if (doing() != Move.TONTA) make(Move.TONTA, 0);
                for (var p : fighters()) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 100, 1));
            }
            return;
        }
        for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(d.position(), d.position()).inflate(6, 12, 6), this::prey)) if (burnt.add(p.getUUID())) { hurt(p, 13); p.push(0, .7, 0); p.hurtMarked = true; }
        var under = new Vec3(d.getX(), floor(), d.getZ());
        if (tickCount % 3 == 0 && under.subtract(mid()).horizontalDistance() < FbDivineStage.radius(heart) - 2) { pools.add(new Pool(under, 3, l.getGameTime() + 90, 4)); cast("presagio", FbNet.tag("x", under.x, "y", under.y, "z", under.z, "r", 3f, "t", 1, "k", 7, "d", 90)); lift(under, 4, .8); }
    }

    // ---- Entre as estrelas ------------------------------------------------------------------------------------------------------

    private void space(ServerLevel l, List<ServerPlayer> here) {
        if (here.isEmpty()) return;
        float life = getHealth() / getMaxHealth();
        if (open > 0) { hover(1.4, .2); if (--open == 0) { form(1); setPos(chest()); say("Isso... não... é... seu!"); make(Move.NADA, 26); } else { if (open % 6 == 0) FbShow.at(l, ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 12, 1, 1, 1, .1); return; } }
        if (doing() == Move.NADA) {
            form(1); setPos(chest()); face(mid(), 360);
            if (--rest > 0) return;
            if (stars < 3 && life < new float[]{.8f, .55f, .28f}[stars]) { stars++; make(Move.ESTRELA, 0); star(l, here); return; }
            boolean team = here.size() > 1;
            var bag = new ArrayList<>(List.of(Move.PALMA, Move.PALMA, Move.PALMA, Move.PALMA, Move.VARRER, Move.VARRER, Move.RAIO, Move.ESTRELAS, Move.JULGAMENTO));
            if (team) bag.add(Move.PESO);
            bag.removeIf(m -> m == last);
            var next = wish != null ? wish : bag.get(random.nextInt(bag.size()));
            wish = null;
            if (next == Move.PESO) { start(l, here, next); return; }
            last = next; make(next, 0); dashes = next == Move.PALMA ? (abyss() ? 3 : 2) : next == Move.VARRER ? 2 : 1;
        }
        int pause = abyss() ? 8 : 18;
        switch (doing()) {
            case PALMA -> {
                int hang = abyss() ? 22 : 30, stay = abyss() ? 52 : 74;
                if (move == 1) { grip = keep(here.get(random.nextInt(here.size())).position(), 17); omen(grip, 8.6, hang, 22, 5); sound(SoundEvents.WARDEN_AGITATED, .35f, 9); form(1); setPos(grip.x, floor() + 60, grip.z); setYRot(dashes % 2 == 0 ? 0 : 180); }
                if (move > hang - 9 && move <= hang) setPos(grip.x, Mth.lerp((move - hang + 9) / 9d, floor() + 60, floor() + .1), grip.z);
                if (move == hang) { form(2); scream(.72, 8); }
                if (move > hang + stay) { if (--dashes > 0) { make(Move.PALMA, 0); } else make(Move.NADA, pause); }
            }
            case VARRER -> {
                int hang = abyss() ? 26 : 34;
                double side = dashes % 2 == 0 ? 1 : -1, z = side * 9;
                if (move == 1) { struck.clear(); form(1); setPos(mid().x - 44 * side, floor() + 30, mid().z + z); cast("presagio_linha", FbNet.tag("x", mid().x - 34 * side, "y", floor(), "z", mid().z + z, "a", side > 0 ? 0f : (float) Math.PI, "l", 68f, "w", 9.5f, "t", hang, "k", 0)); sound(SoundEvents.WARDEN_AGITATED, .4f, 9); }
                if (move >= hang && move <= hang + 16) {
                    form(2); double k = (move - hang) / 16d; setPos(mid().x + side * Mth.lerp(k, -36, 36), floor() + .1, mid().z + z);
                    lift(position(), 8, 1); quake(1.4, position());
                    for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(6, 3.4, 9.6), this::prey)) if (p.getY() < floor() + 3 && struck.add(p.getUUID())) { hurt(p, 18); p.push(side * 1.3, 1, 0); p.hurtMarked = true; }
                    if (move == hang) sound(SoundEvents.PLAYER_ATTACK_SWEEP, .3f, 9);
                }
                if (move > hang + 22) { if (--dashes > 0) make(Move.VARRER, 0); else make(Move.NADA, pause); }
            }
            case RAIO -> {
                form(1); setPos(chest());
                if (move % 13 == 3 && move < (abyss() ? 80 : 56)) for (var p : here.stream().limit(3).toList()) {
                    var from = mid().add((random.nextDouble() - .5) * 40, 0, -34);
                    var way = p.position().add(p.getDeltaMovement().multiply(8, 0, 8)).subtract(from).multiply(1, 0, 1).normalize();
                    strips.add(new Strip(from, way, 70, 2.6, l.getGameTime() + 24, 15));
                    cast("presagio_linha", FbNet.tag("x", from.x, "y", floor(), "z", from.z, "a", (float) Math.atan2(way.z, way.x), "l", 70f, "w", 2.6f, "t", 24, "k", 2));
                }
                if (move == 2) sound(SoundEvents.BEACON_POWER_SELECT, .4f, 9);
                if (move > (abyss() ? 112 : 88)) make(Move.NADA, pause);
            }
            case ESTRELAS -> {
                form(1); setPos(chest());
                if (move < 74 && move % 4 == 0) { omen(move % 12 == 0 ? here.get(random.nextInt(here.size())).position() : some(26), 3.2, 30, 11, 9); if (abyss()) omen(some(26), 3.2, 30, 11, 9); }
                if (move > 112) make(Move.NADA, pause);
            }
            case JULGAMENTO -> {
                form(1); setPos(chest());
                if (move == 1) {
                    safe.clear();
                    int n = Math.min(3, here.size());
                    for (int i = 0; i < n; i++) { double a = random.nextDouble() * 2 + i * 2 * Math.PI / n; var at = mid().add(Math.cos(a) * 15, 0, Math.sin(a) * 15); safe.add(at); cast("presagio", FbNet.tag("x", at.x, "y", floor(), "z", at.z, "r", 3.6f, "t", 110, "k", 8)); }
                    say("De joelhos.");
                    warn(n > 1 ? "Ela vai julgar todos. Pelo menos uma pessoa em cada círculo azul!" : "Ela vai julgar você. Entre no círculo azul!");
                    event(n > 1 ? "Ocupem os " + n + " círculos" : "Entre no círculo", 110);
                    sound(SoundEvents.BELL_RESONATE, .4f, 9);
                }
                if (move == 110) judge(here);
                if (move > 130) make(Move.NADA, pause);
            }
            case ESTRELA -> { if (move > 20 && l.getEntitiesOfClass(FbSeal.class, new AABB(heart).inflate(120), s -> s.kind() == FbSeal.Kind.ESTRELA).isEmpty() && open == 0) make(Move.NADA, pause); else if (move % 60 == 30) for (int i = 0; i < 3; i++) omen(some(24), 3.2, 30, 9, 9); }
            case PESO -> { if (move == 30 || move == 50) omen(some(24), 3.2, 30, 9, 9); if (move > 80) make(Move.NADA, pause); }
            case TONTA -> { if (open == 0) make(Move.NADA, pause); }
            default -> make(Move.NADA, pause);
        }
    }

    private void judge(List<ServerPlayer> here) {
        event("", 0);
        int missing = 0;
        for (var c : safe) if (here.stream().noneMatch(p -> p.position().subtract(c).horizontalDistance() < 3.9)) missing++;
        flash(missing == 0 ? 0x9FE8FF : 0xFF5A3A, .7f); quake(2.8, mid()); sound(SoundEvents.WARDEN_SONIC_BOOM, .4f, 9);
        for (var p : here) { boolean in = safe.stream().anyMatch(c -> p.position().subtract(c).horizontalDistance() < 3.9); float n = (in ? 0 : 24) + missing * 8; if (n > 0) hurt(p, n); }
        safe.clear();
        if (missing > 0) return;
        warn("O julgamento falhou. O coração dela vacilou!");
        open = 70; form(3); setPos(mid().add(0, 1.4, -6)); make(Move.TONTA, 0);
    }

    /** Uma estrela inteira cai em cima do rochedo. Quebra-la abre o coracao dela. */
    private void star(ServerLevel l, List<ServerPlayer> here) {
        var s = FbSeal.spawn(this, FbSeal.Kind.ESTRELA, mid().add(-20, 70, -50), 90 + 80 * here.size());
        if (s == null) { make(Move.NADA, 20); return; }
        s.from = mid().add(-10, 44, -26); s.to = mid().add(0, 1, 0); s.fall = 17 * 20;
        s.setPos(s.from);
        say("Eu acendi as estrelas. Posso apagar vocês com uma.");
        warn("Quebrem a estrela antes que ela caia! Ela chega ao alcance no fim da queda.");
        event("A estrela está caindo", s.fall);
        sound(SoundEvents.END_PORTAL_SPAWN, .5f, 9); quake(2, mid());
    }

    private void finale() {
        clear(); sweep(); struck.clear();
        super.setHealth(1);
        phase(Act.JUNTOS); form(3); setPos(mid().add(0, 1.6, 0));
        say("Eu só queria parar de ouvir.");
        warn(fighters().size() > 1 ? "É agora! Cada um de vocês precisa acertar o coração." : "É agora! Acerte o coração!");
        event("Todos juntos: 0 de " + fighters().size(), 280);
        sound(SoundEvents.WARDEN_HEARTBEAT, .5f, 9); flash(0xFFFFFF, .9f); quake(3, mid());
    }

    /** Um golpe de cada pessoa em pe, ou ela se refaz. */
    private void together(ServerLevel l, List<ServerPlayer> here) {
        hover(1.6, .2);
        if (act % 12 == 0) { sound(SoundEvents.WARDEN_HEARTBEAT, .6f + act * .002f, 9); quake(.5, position()); FbShow.at(l, ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 24, 1, 1, 1, .2); }
        if (!here.isEmpty() && here.stream().allMatch(p -> struck.contains(p.getUUID()))) { event("", 0); phase(Act.FIM); film("fim"); quake(4, position()); flash(0xFFFFFF, 1); sound(SoundEvents.ENDER_DRAGON_DEATH, .6f, 10); return; }
        if (act < 280) return;
        event("", 0);
        warn("Faltou gente. Ela se refez!");
        super.setHealth(getMaxHealth() * .14f);
        form(1); setPos(chest()); phase(Act.ESPACO); stars = 3;
    }

    // ---- Golpes novos --------------------------------------------------------------------------------------------------

    /** Fila de jorros que corre do pe dela ate cada alvo; na furia abre em leque. */
    private void line(List<ServerPlayer> here) {
        for (var p : here.stream().limit(5).toList()) {
            var to = p.position().add(p.getDeltaMovement().multiply(6, 0, 6)).subtract(position()).multiply(1, 0, 1).normalize();
            for (int side = fury() ? -1 : 0; side <= (fury() ? 1 : 0); side++) {
                var way = to.yRot(side * .38f);
                for (int i = 0; i < 13; i++) { var at = position().add(way.scale(3 + i * 2.7)); if (at.subtract(mid()).horizontalDistance() < FbDivineStage.radius(heart) - 2) omen(at, 2.1, 13 + i * 2, 11, 2); }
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
        if (move % 3 == 0) for (int i = 0; i < 5; i++) { double a = move * .19 + i * Math.PI * .4, r = 13 - (move % 40) * .28; FbShow.at(l, ParticleTypes.SPLASH, mid().x + Math.cos(a) * r, heart.getY() + .4, mid().z + Math.sin(a) * r, 9, .5, .2, .5, .1); }
        if (move % 16 == 0) { sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, .5f + move * .004f, 5); quake(.25 + move * .005, mid()); }
        if (move != 130) return;
        sound(SoundEvents.GENERIC_EXPLODE.value(), .5f, 6); sound(SoundEvents.WARDEN_SONIC_BOOM, .6f, 5);
        quake(3.2, mid()); flash(0xBFEFFF, .55f);
        FbShow.at(l, ParticleTypes.EXPLOSION_EMITTER, mid().x, heart.getY() + 1, mid().z, 5, 5, .5, 5, 0);
        FbShow.at(l, ParticleTypes.SPLASH, mid().x, heart.getY() + 1, mid().z, 500, 6, 2, 6, .5);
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
        cast("presagio_linha", FbNet.tag("x", from.x, "y", (double) heart.getY(), "z", from.z, "a", (float) Math.atan2(lane.z, lane.x), "l", 38f, "w", 3.4f, "t", fury() ? 17 : 22, "k", 0));
    }

    private void dash(ServerLevel l, List<ServerPlayer> here, int pause) {
        int wind = fury() ? 17 : 22, run = 10;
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
            FbShow.at(l, ParticleTypes.CLOUD, getX(), getY() + 1, getZ(), 40, 1.6, 1, 1.6, .15); if (move % 2 == 0) lift(position(), 5, 1);
            FbShow.at(l, ParticleTypes.SPLASH, getX(), getY() + 1, getZ(), 90, 2, 1, 2, .3);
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
        cast("presagio_onda", FbNet.tag("x", at.x, "y", (double) heart.getY(), "z", at.z, "v", (float) speed));
    }

    /** Cascos do fundo do mar caem do ceu. */
    private void wrecks(ServerLevel l, List<ServerPlayer> here) {
        for (var p : here.stream().limit(3).toList()) omen(p.position(), 6, 58, 24, 3);
        for (int i = 0; i < 3 + (abyss() ? 2 : 0); i++) { double a = l.random.nextDouble() * Math.PI * 2, r = 8 + l.random.nextDouble() * 22; omen(mid().add(Math.cos(a) * r, 0, Math.sin(a) * r), 6, 62 + i * 9, 24, 3); }
    }

    private void sink(ServerLevel l) {
        clear();
        say("Então desçam comigo.");
        sound(SoundEvents.WARDEN_EMERGE, .5f, 6); sound(SoundEvents.WARDEN_ROAR, .4f, 6);
        shields = 0; entityData.set(SHIELD, false);
        phase(Act.ABISMO);
    }

    // ---- Golpes --------------------------------------------------------------------------------------------------------

    private void omen(Vec3 at, double r, int delay, float damage, int kind) {
        double y = heart.getY();
        // Assenta no piso de verdade.
        var hit = level().clip(new ClipContext(new Vec3(at.x, y + 6, at.z), new Vec3(at.x, y - 4, at.z), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        var on = new Vec3(at.x, hit.getType() == HitResult.Type.MISS ? y : hit.getLocation().y, at.z);
        omens.add(new Omen(on, r, level().getGameTime() + delay, damage, kind));
        cast("presagio", FbNet.tag("x", on.x, "y", on.y, "z", on.z, "r", (float) r, "t", delay, "k", kind));
    }

    private void spears(ServerLevel l, List<ServerPlayer> here, int each) {
        for (var p : here) for (int i = 0; i < each; i++) omen(p.position().add(p.getDeltaMovement().multiply(12, 0, 12)), 2.6, 24, 9, 0);
        int more = 7 + Math.min(8, here.size() * 2) + (fury() ? 6 : 0);
        for (int i = 0; i < more; i++) { double a = l.random.nextDouble() * Math.PI * 2, r = 5 + l.random.nextDouble() * 32; omen(mid().add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.6, 24 + l.random.nextInt(14), 9, 0); }
    }

    private void ground(ServerLevel l) {
        long now = l.getGameTime();
        pools.removeIf(q -> now > q.until);
        if (tickCount % 10 == 0) for (var q : pools) {
            FbShow.at(l, ParticleTypes.REVERSE_PORTAL, q.at.x, q.at.y + .3, q.at.z, 16, q.r * .4, .2, q.r * .4, .04);
            for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(q.at, q.at).inflate(q.r, 2, q.r), this::prey)) if (p.position().subtract(q.at).horizontalDistance() < q.r) hurt(p, q.damage);
        }
        for (var s : List.copyOf(strips)) {
            if (now < s.when) continue;
            strips.remove(s);
            quake(1.6, s.at.add(s.way.scale(30))); sound(SoundEvents.TRIDENT_THUNDER.value(), 1.3f, 7);
            lift(s.at.add(s.way.scale(30)), 7, 1.2);
            for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(heart).inflate(REACH, 16, REACH), this::prey)) {
                var d = p.position().subtract(s.at); double along = d.x * s.way.x + d.z * s.way.z, off = Math.abs(d.x * s.way.z - d.z * s.way.x);
                if (along > 0 && along < s.length && off < s.wide + .2) { hurt(p, s.damage); p.push(0, .6, 0); p.hurtMarked = true; }
            }
        }
    }

    private void omens(ServerLevel l) {
        long now = l.getGameTime();
        for (var o : List.copyOf(omens)) {
            if (now < o.when) continue;
            omens.remove(o);
            if (o.kind == 6) { weight(l, o); continue; }
            if (o.kind == 7) { pools.add(new Pool(o.at, o.r, now + 220, 4)); cast("presagio", FbNet.tag("x", o.at.x, "y", o.at.y, "z", o.at.z, "r", (float) o.r, "t", 1, "k", 7, "d", 220)); l.playSound(null, BlockPos.containing(o.at), SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.HOSTILE, 3, .6f); }
            if (o.kind == 1 || o.kind == 3 || o.kind == 5 || o.kind == 9 || o.kind == 10 && random.nextInt(3) == 0) lift(o.at, o.r, o.kind == 5 ? 2 : 1.1);
            if (o.kind == 2) { FbShow.at(l, ParticleTypes.SPLASH, o.at.x, o.at.y + 1, o.at.z, 70, .7, 2.4, .7, .6); FbShow.at(l, ParticleTypes.BUBBLE_POP, o.at.x, o.at.y + 2, o.at.z, 24, .6, 2, .6, .2); l.playSound(null, BlockPos.containing(o.at), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.4f, .6f + l.random.nextFloat() * .3f); }
            else if (o.kind == 3) {
                FbShow.at(l, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), o.at.x, o.at.y + 1.5, o.at.z, 260, 3, 1.4, 3, .4);
                FbShow.at(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, o.at.x, o.at.y + .6, o.at.z, 34, 3, .4, 3, .06);
                l.playSound(null, BlockPos.containing(o.at), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 5, .5f); l.playSound(null, BlockPos.containing(o.at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 5, .5f);
                quake(2.2, o.at);
            }
            else if (o.kind == 5) { FbShow.at(l, ParticleTypes.EXPLOSION_EMITTER, o.at.x, o.at.y + 1, o.at.z, 4, 3, .4, 3, 0); FbShow.at(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, o.at.x, o.at.y + .4, o.at.z, 60, o.r * .5, .3, o.r * .5, .08); l.playSound(null, BlockPos.containing(o.at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 7, .4f); l.playSound(null, BlockPos.containing(o.at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 5, .5f); quake(3, o.at); }
            else if (o.kind == 9) { FbShow.at(l, ParticleTypes.EXPLOSION, o.at.x, o.at.y + .6, o.at.z, 6, 1.2, .3, 1.2, 0); FbShow.at(l, ParticleTypes.END_ROD, o.at.x, o.at.y + .6, o.at.z, 40, .6, .4, .6, .3); l.playSound(null, BlockPos.containing(o.at), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 4, .5f); quake(.8, o.at); }
            else if (o.kind == 0) { FbShow.at(l, ParticleTypes.SPLASH, o.at.x, o.at.y + .3, o.at.z, 60, o.r * .4, .4, o.r * .4, .4); FbShow.at(l, ParticleTypes.END_ROD, o.at.x, o.at.y + 1, o.at.z, 14, .3, 2, .3, .12); l.playSound(null, BlockPos.containing(o.at), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.HOSTILE, 1.6f, .7f); }
            else { FbShow.at(l, ParticleTypes.EXPLOSION, o.at.x, o.at.y + .6, o.at.z, 5, 1.6, .2, 1.6, 0); FbShow.at(l, ParticleTypes.CLOUD, o.at.x, o.at.y + .3, o.at.z, 60, 1.5, .1, 1.5, .22); l.playSound(null, BlockPos.containing(o.at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3, .6f); quake(1.3, o.at); }
            for (var p : l.getEntitiesOfClass(LivingEntity.class, new AABB(o.at, o.at).inflate(o.r + 1, 4, o.r + 1), this::prey)) if (p.position().subtract(o.at).horizontalDistance() < o.r + .3) { hurt(p, o.damage); if (o.kind > 0) { p.push(0, o.kind == 5 ? 1.15 : o.kind == 2 ? .95 : .75, 0); p.hurtMarked = true; } }
        }
    }

    /** O peso se divide por quem estiver embaixo. Ninguem embaixo: cai sobre todos. */
    private void weight(ServerLevel l, Omen o) {
        var here = fighters();
        var in = here.stream().filter(p -> p.position().subtract(o.at).horizontalDistance() < o.r + .4).toList();
        FbShow.at(l, ParticleTypes.EXPLOSION_EMITTER, o.at.x, o.at.y + 1, o.at.z, 3, 2, .3, 2, 0);
        l.playSound(null, BlockPos.containing(o.at), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 7, .5f);
        quake(2.6, o.at); lift(o.at, 8, 1.7);
        if (in.isEmpty() && here.size() > 1) { warn("Ninguém segurou o peso."); for (var p : here) hurt(p, 15); }
        for (var p : in) hurt(p, o.damage / in.size());
    }

    private boolean prey(LivingEntity e) { return e != this && e.isAlive() && !(e instanceof FbDivineDragon) && !e.getTags().contains(MINION) && !e.getTags().contains("tpirateswg_eco") && !FbFall.helpless(e); }
    private void hurt(LivingEntity e, float n) { e.hurt(damageSources().indirectMagic(this, this), n * scale()); }

    /** Onda rente ao chao que nasce nela e varre o terraco. Pular salva. */
    private void flood() {
        waves.add(new Wave(position(), .62, 10));
        quake(.9, position());
        sound(SoundEvents.GENERIC_SPLASH, .4f, 6); sound(SoundEvents.PLAYER_ATTACK_SWEEP, .4f, 4);
        cast("presagio_onda", FbNet.tag("x", getX(), "y", (double) heart.getY(), "z", getZ(), "v", .62f));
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
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) { if (n > 1e6) discard(); return false; }
        var a = phase();
        if (!(s.getEntity() instanceof LivingEntity by) || by == this || by instanceof FbDivineDragon || by.getTags().contains(MINION) || scene(a) || a == Act.ABISMO && act < 80) return false;
        var p = by instanceof ServerPlayer q ? q : null;
        if (a == Act.JUNTOS) {
            if (p == null || !struck.add(p.getUUID())) return false;
            int all = fighters().size(); long ok = fighters().stream().filter(x -> struck.contains(x.getUUID())).count();
            event("Todos juntos: " + ok + " de " + all, Math.max(1, 280 - act));
            sound(SoundEvents.TOTEM_USE, .8f + ok * .1f, 5); quake(2, position()); flash(0xFFF0C0, .35f);
            FbNet.send(p, "golpe", FbNet.tag("f", 1f, "c", true));
            return true;
        }
        if (a == Act.ASAS || shielded()) {
            if (p != null && tickCount % 40 < 10) FbRoles.tell(p, a == Act.ASAS ? "Enquanto houver asas, nada a alcança." : a == Act.CORRENTES ? "O Dragão a protege. Quebrem as correntes." : "O escudo segura tudo. Quebrem os selos.");
            level().playSound(null, blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1, .6f); return false;
        }
        boolean weak = a == Act.CAIDA || doing() == Move.TONTA || form() == 3;
        if (p != null && invulnerableTime <= 10) FbNet.send(p, "golpe", FbNet.tag("f", Math.min(1, n / 20), "c", weak));
        // Um golpe so nunca decide a luta.
        float k = weak ? 1.6f : form() == 1 ? .3f : 1;
        float hit = Math.min(n * k, weak ? 90 : 55) / tough();
        // Cada acontecimento tem a sua vez: dano demais de uma vez nao pula nenhum.
        float gate = switch (a) { case CORPO -> given == 0 ? .54f : 0; case DILUVIO -> !broke ? .69f : .35f; case DRAGAO -> .57f; case ESPACO -> stars < 3 ? new float[]{.79f, .54f, .27f}[stars] : 0; default -> 0; };
        if (gate > 0) hit = Math.max(0, Math.min(hit, getHealth() - gate * getMaxHealth()));
        return super.hurt(s, hit);
    }

    @Override public void setHealth(float h) {
        if (level().isClientSide || !isAlive() || h >= 1 || tickCount <= 1) { super.setHealth(h); return; }
        super.setHealth(1);
        switch (phase()) {
            case CORPO, ASAS, CAIDA -> { clear(); sweep(); quake(3, position()); flash(0xFFFFFF, .8f); sound(SoundEvents.ENDER_DRAGON_HURT, .5f, 8); phase(Act.QUEDA); film("queda"); }
            case DILUVIO, ABISMO -> { clear(); sweep(); FbDivineStage.prepare(level().getServer(), FbDivineStage.END); quake(4, position()); flash(0xFF6A5A, .8f); sound(SoundEvents.ENDER_DRAGON_HURT, .45f, 8); phase(Act.RASGO); film("rasgo"); }
            case DRAGAO, CORRENTES, LIVRE -> { clear(); sweep(); FbDivineStage.prepare(level().getServer(), FbDivineStage.SPACE); if (dragon != null) dragon.free = true; quake(4, position()); flash(0xD8A0FF, .8f); sound(SoundEvents.ENDER_DRAGON_HURT, .4f, 8); phase(Act.SUBIDA); film("subida"); }
            case ESPACO -> finale();
            default -> {}
        }
    }

    private void end(ServerLevel l) {
        if (act <= 2) FbDivineStage.wake(l.getServer(), arena);
        form(3);
        hover(3 + act * .045, .08); center(.1);
        if (act % 7 == 0) { FbShow.at(l, ParticleTypes.END_ROD, getX(), getY() + 2, getZ(), 40, 1.4, 2, 1.4, .3); sound(SoundEvents.AMETHYST_BLOCK_RESONATE, .5f + act * .004f, 5); }
        if (act > 60 && act % Math.max(4, 22 - act / 12) == 0) { quake(.6 + act * .01, position()); flash(0xFFFFFF, .12f + act * .001f); sound(SoundEvents.GLASS_BREAK, .4f + act * .003f, 8); }
        if (act == 90) say("Que barulho bonito vocês fazem.");
        if (act == 160) say("Agora é com vocês.");
        if (act == 214) { sound(SoundEvents.GENERIC_EXPLODE.value(), .4f, 14); sound(SoundEvents.TOTEM_USE, .5f, 10); flash(0xFFFFFF, 1); quake(4, position()); FbShow.at(l, ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 2, getZ(), 500, 3, 4, 3, .8); }
        if (act < 236) return;
        var server = l.getServer();
        var all = crowd(130).stream().filter(p -> fought.contains(p.getUUID())).toList();
        for (var p : crowd(130)) FbNet.send(p, "div_escuro", new CompoundTag());
        for (var p : crowd(130)) FbDivineStage.home(p);
        var kings = FbKings.crown(server, all, trial, rematch);
        for (var p : all) FbNet.send(p, "reis", kings);
        if (!trial) {
            sleep(server);
            for (var p : server.getPlayerList().getPlayers()) if (!all.contains(p)) FbNet.send(p, "nova_era", FbNet.tag("n", FbKings.names(all), "r", rematch));
        }
        FbDivineStage.release(server);
        discard();
    }

    private void leave() {
        for (var id : echoes) if (id != null && ((ServerLevel) level()).getEntity(id) instanceof Entity e) e.discard();
        clear(); sweep();
        if (dragon != null) dragon.discard();
        warn("Ela voltou a dormir.");
        cast("div_corta", new CompoundTag());
        for (var p : crowd(130)) if (stage() > 2) FbDivineStage.home(p);
        FbDivineStage.release(level().getServer());
        discard();
    }

    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean isPersistenceRequired() { return true; }
    @Override public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance e) { return false; }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 260 * 260; }
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(form() == 0 ? 14 : 160); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.AMETHYST_CLUSTER_BREAK; }
    @Override protected SoundEvent getAmbientSound() { return phase() == Act.CAIDA ? null : SoundEvents.CONDUIT_AMBIENT; }
    @Override public float getVoicePitch() { return .55f; }

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putLong("coracao", heart.asLong()); t.putLong("arena", arena.asLong()); t.putInt("deu", given); t.putInt("estrelas", stage() == 4 ? stars : 0); t.putBoolean("selou", broke); t.putInt("ato", entityData.get(ACT)); t.putInt("asas", wings()); t.putBoolean("de_novo", rematch); t.putBoolean("ensaio", trial);
        for (int i = 0; i < 4; i++) if (echoes[i] != null) t.putUUID("eco" + i, echoes[i]);
        var l = new ListTag(); fought.forEach(u -> l.add(net.minecraft.nbt.NbtUtils.createUUID(u))); t.put("lutaram", l);
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        place(BlockPos.of(t.getLong("coracao"))); arena = t.contains("arena") ? BlockPos.of(t.getLong("arena")) : heart; given = t.getInt("deu"); stars = t.getInt("estrelas"); broke = t.getBoolean("selou"); entityData.set(ACT, resume(t.getInt("ato"))); entityData.set(WINGS, t.getInt("asas")); rematch = t.getBoolean("de_novo"); trial = t.getBoolean("ensaio");
        for (int i = 0; i < 4; i++) if (t.hasUUID("eco" + i)) echoes[i] = t.getUUID("eco" + i);
        for (var x : t.getList("lutaram", 11)) fought.add(net.minecraft.nbt.NbtUtils.loadUUID(x));
        super.readAdditionalSaveData(t);
    }

    /** Servidor que caiu no meio de uma cena retoma no comeco da fase, sem ficar preso nela. */
    private static int resume(int a) {
        return (switch (Act.values()[Mth.clamp(a, 0, Act.values().length - 1)]) { case QUEDA -> Act.DILUVIO; case RASGO -> Act.ABISMO; case FENDA, SUBIDA -> Act.DRAGAO; case CORRENTES -> Act.DRAGAO; case NOITE, FIM, JUNTOS -> Act.ESPACO; default -> Act.values()[a]; }).ordinal();
    }

    /** So para o QA: pula para um ato. */
    void qa(Act a, Move m) {
        if (a == Act.ASAS && phase() != Act.ASAS) split((ServerLevel) level());
        else if (a != phase()) phase(a);
        if (m != null) { make(m, 0); if (m == Move.OLHAR) beam = getYRot() + 90; if (m == Move.SUBIR) cast("presagio_agua", FbNet.tag("x", heart.getX(), "y", heart.getY(), "z", heart.getZ())); }
    }
    void qaBreak() { for (var id : echoes) if (id != null && ((ServerLevel) level()).getEntity(id) instanceof LivingEntity e) e.kill(); }
}
