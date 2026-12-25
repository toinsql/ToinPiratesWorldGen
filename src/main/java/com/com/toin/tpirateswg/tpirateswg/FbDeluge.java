package com.com.toin.tpirateswg.tpirateswg;

import dev.toin.zenith.api.BossEvent;
import dev.toin.zenith.api.ZenithApi;
import dev.toin.zenith.entity.Ismare;
import dev.toin.zenith.entity.Titan;
import dev.toin.zenith.entity.ZBoss;
import dev.toin.zenith.entity.ZProp;
import dev.toin.zenith.trial.Trial;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * A batalha final com o Zenith: golpes, fases e palcos sao dele; daqui saem a abertura, as cenas entre as fases, a queda de quem luta,
 * a volta para a arena, a coroa e os sete dias de sono. O Zenith avisa cada momento pelo BossEvent.
 */
final class FbDeluge {
    /** Quanto dura cada gesto dela, em tiques (as animacoes do Zenith 2.1), e quando o nome da fase aparece. */
    private static final int WAKE = 200, RISE = 190, LEAVE = 130, DARK = 118, NIGHT = 240, DEATH = 340;
    private static final double REACH = 44;

    /** A luta guardada no mundo: se o servidor cair no meio, ela continua de onde o Zenith recomecar. */
    static final class War extends SavedData {
        private static final Factory<War> FACTORY = new Factory<>(War::new, War::load);
        boolean on, trial, rematch;
        BlockPos arena = BlockPos.ZERO;
        /** Cenas ja vistas nesta luta, um bit por fase. */
        int seen;
        final Set<UUID> fought = new HashSet<>(), last = new HashSet<>();
        static War get(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_batalha"); }
        private static War load(CompoundTag t, HolderLookup.Provider r) {
            var w = new War();
            w.on = t.getBoolean("viva"); w.trial = t.getBoolean("ensaio"); w.rematch = t.getBoolean("de_novo"); w.arena = BlockPos.of(t.getLong("arena")); w.seen = t.getInt("cenas");
            for (var x : t.getList("lutaram", Tag.TAG_INT_ARRAY)) w.fought.add(NbtUtils.loadUUID(x));
            for (var x : t.getList("fim", Tag.TAG_INT_ARRAY)) w.last.add(NbtUtils.loadUUID(x));
            return w;
        }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
            t.putBoolean("viva", on); t.putBoolean("ensaio", trial); t.putBoolean("de_novo", rematch); t.putLong("arena", arena.asLong()); t.putInt("cenas", seen);
            var a = new ListTag(); fought.forEach(u -> a.add(NbtUtils.createUUID(u))); t.put("lutaram", a);
            var b = new ListTag(); last.forEach(u -> b.add(NbtUtils.createUUID(u))); t.put("fim", b);
            return t;
        }
    }

    // So desta sessao do servidor.
    private static ZBoss boss;
    private static int empty, lost, scene, dark = -1, crown = -1;
    private static boolean ending;

    private FbDeluge() {}

    static void init(IEventBus bus) {
        bus.addListener(FbDeluge::moment);
        bus.addListener(FbDeluge::tick);
        bus.addListener(FbDeluge::struck);
        bus.addListener((ServerStoppedEvent e) -> reset());
    }
    private static void reset() { boss = null; empty = lost = scene = 0; dark = crown = -1; ending = false; }

    static boolean goddess(Entity e) { return e instanceof Ismare || e instanceof Titan; }
    static boolean busy(ServerLevel l, BlockPos at) { return ZenithApi.trialRunning(l.getServer()) || crown >= 0 || !l.getEntitiesOfClass(Ismare.class, new AABB(at).inflate(140), Entity::isAlive).isEmpty(); }
    static boolean trying(MinecraftServer s) { var w = War.get(s); return w.on && w.trial; }

    // ---- Comeco ----------------------------------------------------------------------------------------------------------

    /** A esfera ja rachou: ela nasce la dentro. */
    static void open(FbDivinity stage) {
        var l = (ServerLevel) stage.level();
        var w = War.get(l.getServer());
        reset();
        w.on = true; w.trial = stage.rehearsal(); w.rematch = stage.again(); w.arena = stage.home(); w.seen = 0; w.last.clear(); w.fought.clear(); w.fought.addAll(stage.fought()); w.setDirty();
        boss = ZenithApi.awakenGoddess(l, stage.mid(), REACH);
        if (boss == null) { w.on = false; return; }
        scene = WAKE;
    }

    // ---- O que o Zenith avisa ------------------------------------------------------------------------------------------------

    private static void moment(BossEvent e) {
        if (!goddess(e.boss) || !(e.boss.level() instanceof ServerLevel l)) return;
        var w = War.get(l.getServer());
        if (!w.on) return;
        // Uma segunda Divindade chamada por comando em outro lugar nao e a nossa.
        if (!Trial.sky(l) && e.boss.position().distanceTo(Vec3.atBottomCenterOf(w.arena)) > 130) return;
        boss = e.boss;
        switch (e.moment) {
            case AWAKEN -> { if (Trial.sky(l)) arrive(w, l, e.boss); }
            case PHASE -> film(w, 2, "queda", RISE - 6, 101);
            case LEAVE -> { film(w, e.boss.phase() == 2 ? 3 : 5, e.boss.phase() == 2 ? "rasgo" : "subida", LEAVE + 8, -1); scene = Math.max(scene, LEAVE); dark = DARK; }
            // Quem esta caido levanta para o ultimo toque: ela so para quando todos tocam.
            case LAST_TOUCH -> { for (var p : crowd(l)) if (FbPerson.of(p).downed()) { FbFall.rise(p, Math.max(8, p.getMaxHealth() * .3f), false); FbNet.send(p, "levantou", new CompoundTag()); } }
            // O ensaio do patio nao da premio: sem os itens e a experiencia que o Zenith entrega a quem venceu.
            case DEFEATED -> { if (e.boss instanceof Titan t) { crown = 1; if (w.trial) { t.lootTable = net.minecraft.world.level.storage.loot.BuiltInLootTables.EMPTY; t.xpReward = 0; } } }
            default -> {}
        }
    }

    /** O grupo chegou a um dos ceus. */
    private static void arrive(War w, ServerLevel l, ZBoss b) {
        for (var p : crowd(l)) if (FbPerson.of(p).downed()) FbFall.rise(p, 10, false);
        if (b instanceof Titan) film(w, 6, "noite", NIGHT - 8, 151); else film(w, 4, "fenda", RISE - 6, 101);
        scene = Math.max(scene, b instanceof Titan ? NIGHT : RISE);
    }

    /** Manda a cena para todos. Cada uma passa uma vez por luta; quem volta pela fenda nao assiste de novo. */
    private static void film(War w, int bit, String id, int length, int title) {
        if ((w.seen & 1 << bit) != 0) return;
        w.seen |= 1 << bit; w.setDirty();
        var l = (ServerLevel) boss.level();
        var at = Trial.sky(l) ? new Vec3(0, 81, 0) : Vec3.atLowerCornerOf(w.arena);
        cast(l, "cena", FbNet.tag("id", id, "x", (int) at.x, "y", (int) at.y, "z", (int) at.z, "q", new ListTag(), "d", length, "n", title));
        scene = Math.max(scene, length);
    }

    // ---- Quem luta ----------------------------------------------------------------------------------------------------------------

    private static List<ServerPlayer> crowd(ServerLevel l) {
        var at = Vec3.atBottomCenterOf(War.get(l.getServer()).arena);
        return l.getPlayers(p -> !p.isSpectator() && (Trial.sky(l) || p.position().distanceToSqr(at) < 130 * 130));
    }
    private static void cast(ServerLevel l, String id, CompoundTag t) { for (var p : crowd(l)) FbNet.send(p, id, t); }
    private static boolean stands(ServerPlayer p) { return p.isAlive() && !(p.isCreative() && !FbArrival.QA) && !FbFall.helpless(p); }

    /** So quem luta fere: parede, queda de bloco, raio e coisas do cenario nao contam, e nada a fere durante uma cena. */
    private static void struck(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if (!goddess(e.getEntity()) || e.getEntity().level().isClientSide) return;
        var by = e.getSource();
        boolean order = by.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY), stop = !order && (by.getEntity() == null || scene > 0 && War.get(e.getEntity().getServer()).on);
        if (FbArrival.QA && hits++ < 60) note("golpe nela " + by.getMsgId() + " " + e.getAmount() + " de " + by.getEntity() + " por " + by.getDirectEntity() + (stop ? " barrado" : "") + (order ? " " + java.util.Arrays.stream(Thread.currentThread().getStackTrace()).skip(2).map(x -> x.getClassName().replaceAll(".*\\.", "") + "." + x.getMethodName()).filter(x -> !x.contains("EventBus") && !x.contains("lambda")).limit(14).toList() : ""));
        if (stop) e.setCanceled(true);
    }
    private static int hits;
    private static float before;
    private static void note(String s) { com.mojang.logging.LogUtils.getLogger().warn("ROTEIRO | {}", s); }

    // ---- A cada tique ----------------------------------------------------------------------------------------------------------------

    private static void tick(ServerTickEvent.Post e) {
        var s = e.getServer();
        var w = War.get(s);
        if (crown > 0 && --crown == 0) { crown = -1; finish(s, w); return; }
        if (!w.on) return;
        if (boss == null || boss.isRemoved()) boss = find(s, w);
        if (boss == null) { gone(s, w); return; }
        if (FbArrival.QA) { float now = boss.getHealth(); if (before - now > 20) note("vida dela caiu de " + (int) before + " para " + (int) now + " gesto " + boss.animator.clip()); before = now; }
        lost = 0;
        var l = (ServerLevel) boss.level();
        var all = crowd(l);
        boolean anyone = false;
        for (var p : all) if (stands(p)) {
            anyone = true;
            if (w.fought.add(p.getUUID())) w.setDirty();
            if (boss instanceof Titan && w.last.add(p.getUUID())) w.setDirty();
        }
        // Durante uma cena ninguem se machuca, e o sono dela de frente para quem filma.
        if (scene > 0) {
            if (scene % 5 == 0) FbDivineStage.spare(all);
            scene--;
            if (boss instanceof Ismare && boss.phase() == 1 && boss.animator.clip().equals("spawn")) { boss.setYRot(180); boss.setYBodyRot(180); boss.setYHeadRot(180); }
        }
        if (dark >= 0 && dark-- == 0) for (var p : all) FbNet.send(p, "div_escuro", new CompoundTag());
        if (boss instanceof Titan t) {
            if (s.getTickCount() % 200 == 1) FbDivineStage.wake(s, w.arena);
            if (!ending && t.animator.clip().equals("death")) { ending = true; film(w, 7, "fim", DEATH, -1); }
        }
        // Na arena, um minuto sem ninguem em pe e ela volta a dormir. Nos ceus quem conta esse tempo e o Zenith.
        if (Trial.sky(l)) { empty = 0; return; }
        empty = anyone ? 0 : empty + 1;
        if (empty > 1180) stop(s);
    }

    private static ZBoss find(MinecraftServer s, War w) {
        for (var l : s.getAllLevels()) {
            boolean sky = Trial.sky(l);
            if (!sky && l.dimension() != Level.OVERWORLD || sky && l.players().isEmpty()) continue;
            var at = sky ? new Vec3(0, 81, 0) : Vec3.atBottomCenterOf(w.arena);
            for (var b : l.getEntitiesOfClass(ZBoss.class, new AABB(at, at).inflate(140), b -> goddess(b) && b.isAlive())) return b;
        }
        return null;
    }

    /** Sem ela a vista: na troca de ceu, com o lugar descarregado ou depois de todos cairem. */
    private static void gone(MinecraftServer s, War w) {
        if (ZenithApi.trialRunning(s)) { lost = 0; return; }
        // Ja tinha saido da arena, e o ceu fechou sem vitoria.
        if ((w.seen & (1 << 4 | 1 << 6)) != 0) { stop(s); return; }
        // Lugar descarregado: ela esta guardada no chunk e volta com ele.
        if (!s.overworld().isPositionEntityTicking(w.arena)) return;
        if (++lost > 100) stop(s);
    }

    /** Ela volta a dormir, e nada do que ela chamou fica para tras. */
    static void stop(MinecraftServer s) {
        var w = War.get(s);
        if (!w.on) return;
        var arena = Vec3.atBottomCenterOf(w.arena);
        for (var l : s.getAllLevels()) {
            boolean sky = Trial.sky(l);
            if (!sky && l.dimension() != Level.OVERWORLD) continue;
            for (var p : List.copyOf(crowd(l))) { FbRoles.tell(p, "Ela voltou a dormir."); FbNet.send(p, "div_corta", new CompoundTag()); if (sky) home(p, w); }
            var out = new ArrayList<Entity>();
            var all = sky ? com.google.common.collect.Lists.newArrayList(l.getAllEntities()) : l.getEntities((Entity) null, new AABB(arena, arena).inflate(140), x -> true);
            for (var x : all) if (goddess(x) || x instanceof ZProp || x.getTags().contains("zenith_host") || x.getTags().contains("zenith_echo") || x instanceof EnderDragon && x.getTags().contains("zenith_ally") || sky && !(x instanceof ServerPlayer)) out.add(x);
            out.forEach(Entity::discard);
            // Fecha a fenda na hora, para ninguem entrar num ceu vazio.
            if (sky && ZenithApi.trialRunning(s)) Trial.won(l);
        }
        w.on = false; w.setDirty();
        reset();
    }

    // ---- Queda e volta -----------------------------------------------------------------------------------------------------------------

    private static void home(ServerPlayer p, War w) {
        FbPerson.of(p).d.putLong(FbDivineStage.BACK, w.arena.asLong());
        FbDivineStage.home(p);
    }

    /** Quem cai de vez nos ceus acorda na arena, com tudo o que levava, ao lado da fenda que leva de volta. */
    static boolean expel(ServerPlayer p) {
        var w = War.get(p.server);
        p.setHealth(Math.max(6, p.getMaxHealth() * .4f));
        if (w.on) home(p, w);
        else {
            if (FbPerson.of(p).downed()) FbFall.rise(p, 10, false);
            var o = p.server.overworld(); var at = o.getSharedSpawnPos();
            p.teleportTo(o, at.getX() + .5, at.getY() + 1, at.getZ() + .5, 0, 0); p.fallDistance = 0; p.clearFire();
        }
        FbRoles.tell(p, "Ela cuspiu você de volta. A fenda no meio da arena leva você até os outros.");
        return true;
    }

    // ---- Vitoria ---------------------------------------------------------------------------------------------------------------------------

    private static void finish(MinecraftServer s, War w) {
        if (!w.on) return;
        var arena = Vec3.atBottomCenterOf(w.arena);
        var here = new ArrayList<ServerPlayer>();
        for (var p : s.getPlayerList().getPlayers()) if (Trial.sky(p.level())) here.add(p);
        // Quem lutou a ultima fase e caiu um instante antes do fim tambem a derrubou.
        var all = s.getPlayerList().getPlayers().stream().filter(p -> w.last.contains(p.getUUID()) && !p.isSpectator() && (here.contains(p) || p.level().dimension() == Level.OVERWORLD && p.position().distanceToSqr(arena) < 130 * 130)).toList();
        for (var p : here) FbNet.send(p, "div_escuro", new CompoundTag());
        for (var p : here) if (!p.isSpectator() || p.isCreative()) home(p, w);
        var kings = FbKings.crown(s, all, w.trial, w.rematch);
        for (var p : all) FbNet.send(p, "reis", kings);
        if (!w.trial) {
            FbDivinity.sleep(s);
            for (var p : s.getPlayerList().getPlayers()) if (!all.contains(p)) FbNet.send(p, "nova_era", FbNet.tag("n", FbKings.names(all), "r", w.rematch));
        }
        w.on = false; w.setDirty();
        reset();
    }

    // ---- Ensaio, no patio de testes --------------------------------------------------------------------------------------------------------------

    static void skip(ServerPlayer who, String to) {
        var s = who.server; var w = War.get(s);
        if (!w.on || !w.trial || boss == null) return;
        cast((ServerLevel) boss.level(), "div_corta", new CompoundTag());
        scene = 0;
        int now = boss.phase();
        switch (to) {
            case "asas" -> { if (now == 1) hurtTo(.55f); }
            case "diluvio" -> { if (now == 1) fall(); }
            case "abismo" -> { if (now == 1) fall(); if (boss.phase() == 2) boss.forceAttack("fury"); }
            case "fim_do_mundo" -> { if (now < 3) climb(s, w, 3); }
            case "correntes" -> { if (now == 3) hurtTo(.57f); }
            case "livre" -> { if (now == 3) shatter(who); }
            case "espaco" -> { if (now < 4) climb(s, w, 4); }
            case "estrela" -> { if (now == 4) hurtTo(.79f); }
            case "juntos" -> { if (now == 4) fall(); }
            case "vence" -> { if (now == 4) boss.kill(); }
            default -> {}
        }
    }
    private static void hurtTo(float k) { boss.setHealth(boss.getMaxHealth() * k); }
    private static void fall() { boss.die(boss.damageSources().generic()); }
    /** Quebra o que estiver quebravel: selos, correntes ou a estrela. */
    static int shatter(ServerPlayer by) {
        int n = 0;
        for (var x : List.copyOf(by.serverLevel().getEntitiesOfClass(ZProp.class, by.getBoundingBox().inflate(160)))) { n++; for (int i = 0; i < 4 && !x.isRemoved(); i++) x.hurt(x.damageSources().playerAttack(by), 1e6f); }
        return n;
    }
    private static void climb(MinecraftServer s, War w, int stage) {
        var old = boss;
        var go = List.copyOf(crowd((ServerLevel) old.level()));
        if (go.isEmpty()) return;
        if (old.phase() == stage - 1) { fall(); return; }
        old.discard();
        boss = null;
        Trial.jump(go.getFirst(), stage);
    }

    // ---- So para o QA ------------------------------------------------------------------------------------------------------------------------------

    static String state(MinecraftServer s) {
        var w = War.get(s);
        int many = 0;
        for (var l : s.getAllLevels()) for (var x : l.getAllEntities()) if (goddess(x)) many++;
        return "batalha " + w.on + " ensaio " + w.trial + " deusas " + many + " lutaram " + w.fought.size() + " no fim " + w.last.size() + " cena " + scene + " ceu " + ZenithApi.trialRunning(s) + (boss == null ? " sem ela" : " fase " + boss.phase() + " gesto " + boss.animator.clip() + " vida " + (int) boss.getHealth() + "/" + (int) boss.getMaxHealth() + " em " + boss.level().dimension().location() + " " + boss.blockPosition().toShortString());
    }
    static void hit(ServerPlayer by, int times, float n) { for (int i = 0; i < times && boss != null; i++) { boss.invulnerableTime = 0; boss.hurt(boss.damageSources().playerAttack(by), n); } }
    static void act(String clip) { if (boss != null) boss.forceAttack(clip); }
    static void set(float k) { if (boss != null) hurtTo(k); }
    static void drop() { if (boss != null) fall(); }
}
