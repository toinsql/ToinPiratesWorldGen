package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** As dez funcoes do bando: o que cada uma muda no dia a dia e a habilidade que se ativa. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbRoles {
    /** Segundos de duracao e de espera de cada habilidade. */
    enum Active {
        ARTILHEIRO("Tiro Guiado", "O próximo tiro de canhão persegue o navio que você está olhando.", 15, 90),
        LADRAO("Sombra", "10 s invisível, vendo o dinheiro de quem você olhar.", 10, 75),
        GUERREIRO("Olhar do Rei", "20 s de fúria. Monstros por perto perdem a coragem e fogem.", 20, 90),
        COZINHEIRO("Caça Gourmet", "30 s farejando. Cada monstro temperado que cair vira uma iguaria com um poder dele.", 30, 150),
        MEDICO("Segundo Fôlego", "Caído, levanta sozinho a cada 20 min. De pé, prepara um para outra pessoa.", 0, 1200),
        TIMONEIRO("Mão no Leme", "20 s de curvas bruscas, vento a favor e ondas mansas.", 20, 80),
        BARDO("Canção de Guerra", "30 s: aliados correm e batem 50% mais forte. Você some.", 30, 140),
        NAVEGADOR("Carta Viva", "Mostra todas as ilhas a 2.500 blocos por 1 minuto.", 60, 180),
        MERGULHADOR("Faro do Fundo", "45 s vendo tesouros afundados. O mar esquece você.", 45, 150),
        CARPINTEIRO("Doca Seca", "Ergue o navio vazio que você está olhando, parado e reto. Use de novo para baixar.", 0, 5);
        final String label, text; final int time, wait;
        Active(String label, String text, int time, int wait) { this.label = label; this.text = text; this.time = time; this.wait = wait; }
    }

    /** Resumo das passivas, na ordem de Role. */
    static final String[][] PASSIVE = {
            {"Vê a trajetória do tiro ao apontar o canhão", "Tiros mais explosivos", "Carrega duas balas de canhão"},
            {"Moradores nunca percebem um furto bem feito", "Passos mudos e sem pegadas", "Mais fôlego e pulo mais alto"},
            {"+20% de dano corpo a corpo e à distância", "+20% de resistência"},
            {"Comida colhida ou caçada sacia +50%", "Comida que você prepara sacia +80%", "Cozinha mais rápido, carnes e colheitas +50%"},
            {"Curas 50% mais fortes", "Levanta os outros mais rápido, sem gastar kit"},
            {"Navio 20% mais rápido com você no timão"},
            {"Aliados por perto ganham Pressa", "Aliados por perto demoram a sentir fome", "Toca violão"},
            {"Log pose grava 50% mais rápido", "Prevê o tempo", "Mapa sem gastar tinta e minimapa"},
            {"Nada 50% mais rápido", "Minera embaixo d'água como em terra"},
            {"Conserta sem gastar o material", "Às vezes não gasta o bloco"}};

    private record Running(Active what, int slot, long end, CompoundTag data) {}
    private static final Map<UUID, List<Running>> ON = new HashMap<>();

    private FbRoles() {}

    static void init() {
        FbNet.onServer("funcoes", FbRoles::choose);
        FbNet.onServer("habilidade", (p, t) -> press(p, Math.clamp(t.getInt("n"), 0, 1)));
    }

    // ---- Escolha unica -------------------------------------------------------

    private static void choose(ServerPlayer p, CompoundTag t) {
        var me = FbPerson.of(p);
        if (me.chosen()) return;
        var a = Role.of(t.getString("a"));
        var b = Role.of(t.getString("b"));
        if (a == null || a == b) return;
        me.d.putBoolean("escolheu", true);
        me.d.putString("funcao0", a.key());
        me.d.putString("funcao1", b == null ? "" : b.key());
        me.touch(true);
        strengthen(p);
        FbHorizon.note(p, FbPerson.Path.EXPLORADOR, "Embarquei como " + a.label + (b == null ? "" : " e " + b.label) + ".");
        if (a == Role.BARDO || b == Role.BARDO) p.getInventory().placeItemBackInInventory(new ItemStack(FbItems.GUITAR.get()));
        FbArrival.wake(p);
    }

    /** Administrador devolve a escolha. */
    static void reset(ServerPlayer p) {
        var me = FbPerson.of(p);
        for (var k : List.of("escolheu", "funcao0", "funcao1", "recarga0", "recarga1")) me.d.remove(k);
        me.touch(true);
        strengthen(p);
        FbNet.send(p, "escolher", new CompoundTag());
    }

    static void strengthen(ServerPlayer p) {
        FbKings.strengthen(p);
        var me = FbPerson.of(p);
        FbHorizon.modify(p, Attributes.JUMP_STRENGTH, "ladrao_pulo", me.is(Role.LADRAO) ? .1 : 0, Operation.ADD_VALUE);
        FbHorizon.modify(p, Attributes.SAFE_FALL_DISTANCE, "ladrao_queda", me.is(Role.LADRAO) ? 2 : 0, Operation.ADD_VALUE);
        FbHorizon.modify(p, Attributes.SNEAKING_SPEED, "ladrao_furtivo", me.is(Role.LADRAO) ? .3 : 0, Operation.ADD_VALUE);
        FbHorizon.modify(p, net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, "mergulho", me.is(Role.MERGULHADOR) ? .5 : 0, Operation.ADD_VALUE);
        FbHorizon.modify(p, Attributes.SUBMERGED_MINING_SPEED, "mergulho_mina", me.is(Role.MERGULHADOR) ? .8 : 0, Operation.ADD_VALUE);
        FbHorizon.modify(p, Attributes.OXYGEN_BONUS, "mergulho_ar", me.is(Role.MERGULHADOR) ? 1.5 : 0, Operation.ADD_VALUE);
    }

    // ---- Ligar e desligar ------------------------------------------------------

    static boolean active(LivingEntity e, Active a) {
        var list = ON.get(e.getUUID());
        if (list == null) return false;
        long now = clock(e);
        for (var r : list) if (r.what == a && r.end > now) return true;
        return false;
    }

    private static long clock(LivingEntity e) { return e.getServer().overworld().getGameTime(); }

    static Active of(Role r) { return r == null ? null : Active.values()[r.ordinal()]; }

    private static void press(ServerPlayer p, int slot) {
        var me = FbPerson.of(p);
        var a = of(me.role(slot));
        if (a == null || p.isSpectator() || me.jailed() || me.ghost()) return;
        long now = clock(p), ready = me.d.getLong("recarga" + slot);
        if (me.downed() && a != Active.MEDICO) return;
        if (now < ready && !(a == Active.CARPINTEIRO)) { tell(p, a.label + ": pronta em " + time((ready - now) / 20)); return; }
        String fail = begin(p, a);
        if (fail != null) { if (!fail.isEmpty()) tell(p, fail); return; }
        long rest = a.wait * (FbKings.king(p) ? 7L : 20L);
        me.d.putLong("recarga" + slot, now + rest);
        me.d.putLong("espera" + slot, rest);
        me.d.putLong("ativa" + slot, now + a.time * 20L);
        me.touch(false);
        if (a.time > 0) ON.computeIfAbsent(p.getUUID(), k -> new ArrayList<>()).add(new Running(a, slot, now + a.time * 20L, new CompoundTag()));
        FbNet.near(p, "efeito", FbNet.tag("id", p.getUUID(), "a", a.ordinal(), "t", a.time * 20));
    }

    static String time(long s) { return s >= 60 ? s / 60 + " min " + (s % 60 > 0 ? s % 60 + " s" : "") : s + " s"; }
    static void tell(ServerPlayer p, String text) { FbNet.send(p, "aviso", FbNet.tag("t", text)); }

    /** null = comecou; texto = por que nao deu. */
    private static String begin(ServerPlayer p, Active a) {
        var level = p.serverLevel();
        switch (a) {
            case ARTILHEIRO -> { return FbGunner.aim(p); }
            case LADRAO -> { p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, a.time * 20, 0, false, false)); sound(p, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.4f); smoke(p); }
            case GUERREIRO -> {
                sound(p, SoundEvents.RAID_HORN.value(), 1.3f);
                sound(p, SoundEvents.RAVAGER_ROAR, .8f);
                fear(p, a.time * 20);
            }
            case COZINHEIRO -> { sound(p, SoundEvents.SMOKER_SMOKE, .8f); sound(p, SoundEvents.BELL_BLOCK, 1.5f); }
            case MEDICO -> { return FbFall.medic(p); }
            case TIMONEIRO -> { if (FbShips.on(p) == null) return "Suba num navio primeiro."; sound(p, SoundEvents.BELL_BLOCK, .7f); }
            case BARDO -> {
                p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, a.time * 20, 0, false, false));
                sound(p, SoundEvents.NOTE_BLOCK_BELL.value(), 1);
                FbGuitar.strum(p);
            }
            case NAVEGADOR -> { islands(p, a.time * 20); sound(p, SoundEvents.BOOK_PAGE_TURN, 1); }
            case MERGULHADOR -> { sound(p, SoundEvents.CONDUIT_ACTIVATE, 1.2f); for (var m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(48), m -> m.getTarget() == p && watery(m))) m.setTarget(null); }
            case CARPINTEIRO -> { return FbShips.dock(p); }
        }
        return null;
    }

    private static void sound(ServerPlayer p, net.minecraft.sounds.SoundEvent s, float pitch) { p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 1, pitch); }
    private static void smoke(ServerPlayer p) { p.serverLevel().sendParticles(ParticleTypes.SMOKE, p.getX(), p.getY() + 1, p.getZ(), 24, .3, .6, .3, .02); }

    static boolean watery(Mob m) { return m.getType().getCategory().getName().contains("water") || m instanceof net.minecraft.world.entity.animal.WaterAnimal || m.canBreatheUnderwater() && (m.isInWater() || m.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation); }

    private static final Map<UUID, Long> SCARED = new HashMap<>();
    private static void fear(ServerPlayer p, int ticks) {
        for (var m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(14, 7, 14), m -> m instanceof Enemy && !FbBounty.boss(m) && !FbFall.guard(m))) {
            m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 1));
            SCARED.put(m.getUUID(), p.level().getGameTime() + ticks);
            m.setTarget(null);
            p.serverLevel().sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getEyeY() + .4, m.getZ(), 2, .2, .1, .2, 0);
        }
    }

    // ---- Tick --------------------------------------------------------------------

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        var me = FbPerson.of(p);
        if (!me.chosen()) return;
        long now = clock(p);
        var list = ON.get(p.getUUID());
        if (list != null) {
            list.removeIf(r -> r.end <= now);
            for (var r : list) run(p, r, now);
            if (list.isEmpty()) ON.remove(p.getUUID());
        }
        if (p.tickCount % 40 == 11 && me.is(Role.BARDO) && me.state().isEmpty()) for (var q : FbCrew.near(p, 18)) {
            if (q != p) q.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 80, 0, true, false, true));
            if (p.tickCount % 400 == 11 && q.getFoodData().getSaturationLevel() < q.getFoodData().getFoodLevel()) q.getFoodData().setSaturation(Math.min(q.getFoodData().getFoodLevel(), q.getFoodData().getSaturationLevel() + 1));
        }
        if (me.is(Role.COZINHEIRO)) FbCook.tick(p);
    }

    private static void run(ServerPlayer p, Running r, long now) {
        var level = p.serverLevel();
        switch (r.what) {
            case LADRAO -> { if (now % 5 == 0) FbTheft.peek(p); }
            case GUERREIRO -> {
                if (now % 4 == 0) level.sendParticles(ParticleTypes.CRIT, p.getX(), p.getY() + 1, p.getZ(), 2, .4, .6, .4, .1);
                if (now % 20 == 0) fear(p, (int) (r.end - now));
            }
            case COZINHEIRO -> { if (now % 20 == 0) FbCook.season(p, (int) (r.end - now)); }
            case BARDO -> {
                if (now % 10 == 0) for (var q : FbCrew.near(p, 20)) {
                    q.addEffect(new MobEffectInstance(FbEffects.WAR_SONG, 30, 0, true, false, true));
                    level.sendParticles(ParticleTypes.NOTE, q.getX(), q.getY() + 2.2, q.getZ(), 1, .3, .1, .3, 1);
                }
                if (now % 8 == 0) FbGuitar.note(p, (int) (now / 8));
            }
            case MERGULHADOR -> { if (now % 20 == 0) sunken(p); }
            case TIMONEIRO -> { if (now % 2 == 0) FbShips.helm(p); }
            default -> { }
        }
    }

    @SubscribeEvent static void scared(ServerTickEvent.Post event) {
        if (SCARED.isEmpty() || event.getServer().getTickCount() % 8 != 0) return;
        for (var it = SCARED.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            Mob m = null;
            for (var level : event.getServer().getAllLevels()) if (level.getEntity(e.getKey()) instanceof Mob x) { m = x; break; }
            if (m == null || !m.isAlive() || m.level().getGameTime() > e.getValue()) { it.remove(); continue; }
            var p = m.level().getNearestPlayer(m, 20);
            if (p == null) continue;
            m.setTarget(null);
            if (m instanceof net.minecraft.world.entity.PathfinderMob w && (w.getNavigation().isDone() || w.tickCount % 24 < 8)) {
                var to = DefaultRandomPos.getPosAway(w, 16, 7, p.position());
                if (to != null) w.getNavigation().moveTo(to.x, to.y, to.z, 1.45);
            }
        }
    }

    @SubscribeEvent static void target(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob m) || !(event.getNewAboutToBeSetTarget() instanceof ServerPlayer p)) return;
        if (SCARED.getOrDefault(m.getUUID(), 0L) > m.level().getGameTime() || active(p, Active.MERGULHADOR) && watery(m)) event.setCanceled(true);
    }

    @SubscribeEvent static void quit(PlayerEvent.PlayerLoggedOutEvent event) { ON.remove(event.getEntity().getUUID()); }

    // ---- Combate e cura --------------------------------------------------------------

    @SubscribeEvent static void hurt(LivingIncomingDamageEvent event) {
        DamageSource s = event.getSource();
        if (s.getEntity() instanceof ServerPlayer p && p != event.getEntity() && !s.is(net.minecraft.tags.DamageTypeTags.NO_KNOCKBACK)) {
            if (FbPerson.is(p, Role.GUERREIRO)) event.setAmount(event.getAmount() * (active(p, Active.GUERREIRO) ? 1.55f : 1.2f));
            if (p.hasEffect(FbEffects.WAR_SONG)) event.setAmount(event.getAmount() * 1.5f);
        }
        if (event.getEntity() instanceof ServerPlayer p && FbPerson.is(p, Role.GUERREIRO) && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE)) event.setAmount(event.getAmount() * .8f);
    }

    @SubscribeEvent static void heal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (FbPerson.is(p, Role.MEDICO)) { event.setAmount(event.getAmount() * 1.5f); return; }
        if (event.getAmount() >= 1) for (var q : FbCrew.near(p, 8)) if (FbPerson.is(q, Role.MEDICO)) { event.setAmount(event.getAmount() * 1.5f); return; }
    }

    // ---- Descobertas ------------------------------------------------------------------

    static void islands(ServerPlayer p, int ticks) {
        if (!(p.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        var chart = g.naturalBiomes().chart();
        var home = g.naturalBiomes().layout().cellAt(p.getBlockX(), p.getBlockZ());
        var out = new net.minecraft.nbt.ListTag();
        var done = new java.util.HashSet<Long>();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) for (var i : chart.nearby(home.cellX() + dx, home.cellZ() + dz)) {
            if (!done.add(NaturalIslands.key(i.cellX(), i.cellZ())) || Math.hypot(i.x() - p.getX(), i.z() - p.getZ()) > 2500) continue;
            var def = chart.definition(i);
            if (def == null) continue;
            boolean known = FbHorizon.seen(p, "ilha/" + i.x() + "," + i.z()) > 0;
            out.add(FbNet.tag("x", (int) i.x(), "z", (int) i.z(), "r", (int) i.radius(), "n", known ? def.name() : ""));
        }
        FbNet.send(p, "ilhas", FbNet.tag("l", out, "t", ticks));
    }

    private static void sunken(ServerPlayer p) {
        var level = p.serverLevel();
        var found = new ArrayList<Long>();
        int cx = p.getBlockX() >> 4, cz = p.getBlockZ() >> 4;
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            var chunk = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
            if (chunk == null) continue;
            for (var be : chunk.getBlockEntities().values())
                if (be instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null && be.getBlockPos().getY() < level.getSeaLevel() + 1 && wet(level, be.getBlockPos())) found.add(be.getBlockPos().asLong());
        }
        FbNet.send(p, "afundados", FbNet.tag("l", new LongArrayTag(found), "t", 30));
    }

    private static boolean wet(ServerLevel level, BlockPos at) {
        for (var d : net.minecraft.core.Direction.values()) if (!level.getFluidState(at.relative(d)).isEmpty()) return true;
        return !level.getFluidState(at).isEmpty();
    }

    /** Material do segundo folego: um kit e uma maca dourada. */
    static boolean spend(ServerPlayer p, net.minecraft.world.item.Item... items) {
        for (var i : items) if (p.getInventory().countItem(i) == 0) return false;
        for (var i : items) p.getInventory().clearOrCountMatchingItems(s -> s.is(i), 1, p.inventoryMenu.getCraftSlots());
        return true;
    }
}
