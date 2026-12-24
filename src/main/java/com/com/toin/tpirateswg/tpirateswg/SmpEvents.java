package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Coisas que acontecem sem hora marcada (autor 24/12): ladrao na rua, saque, festa, estrela cadente, chuva de peixe. E a reza nos altares. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpEvents {
    private SmpEvents() {}

    private static final class State { int wait = 2400 + (int) (Math.random() * 2400), left; String kind = ""; UUID mob; BlockPos at; int wave; }
    private static final Map<UUID, State> STATES = new HashMap<>();
    static final String THIEF = "tpirateswg_gatuno", RAIDER = "tpirateswg_saqueador";

    @SubscribeEvent static void out(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) { STATES.remove(e.getEntity().getUUID()); }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 6 || !p.isAlive() || p.isSpectator() || !SmpNpcs.smp(p.level())) return;
        var s = STATES.computeIfAbsent(p.getUUID(), k -> new State());
        if (!s.kind.isEmpty()) { run(p, s); return; }
        if (FbPerson.of(p).jailed() || FbFall.down(p) || p.isPassenger()) return;
        if ((s.wait -= 10) > 0) return;
        s.wait = 7000 + p.getRandom().nextInt(7000);
        // Um grupo junto vive o mesmo acontecimento, nao um para cada.
        for (var q : p.serverLevel().players()) if (q != p && q.distanceToSqr(p) < 90 * 90 && STATES.containsKey(q.getUUID()) && !STATES.get(q.getUUID()).kind.isEmpty()) return;
        var town = people(p, 40);
        if (town.size() >= 3) start(p, s, List.of("gatuno", "saque", "festa", "meteoro", "peixes", "doente", "aposta").get(p.getRandom().nextInt(7)));
        else if (p.level().canSeeSky(p.blockPosition())) start(p, s, p.getRandom().nextInt(3) == 0 ? "peixes" : "meteoro");
    }

    private static List<Villager> people(ServerPlayer p, int r) { return p.serverLevel().getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(r, 16, r), v -> v.isAlive() && !v.isBaby() && !v.isSleeping()); }

    private static void shout(ServerPlayer p, String text) { for (var q : p.serverLevel().players()) if (q.distanceToSqr(p) < 64 * 64) q.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.GOLD), true); }

    /** Tambem chamado pelo QA. */
    static boolean start(ServerPlayer p, String kind) { return start(p, STATES.computeIfAbsent(p.getUUID(), k -> new State()), kind); }

    private static boolean start(ServerPlayer p, State s, String kind) {
        var level = p.serverLevel();
        var rng = new SplittableRandom(level.getGameTime() ^ p.getUUID().getLeastSignificantBits());
        var folk = people(p, 40);
        double tier = SmpTough.tier(level, p.getBlockX(), p.getBlockZ());
        end(s);
        switch (kind) {
            case "gatuno" -> {
                if (folk.isEmpty()) return false;
                var victim = folk.get(rng.nextInt(folk.size()));
                var at = SmpNpcs.free(level, victim.blockPosition(), EntityType.PILLAGER, rng, 20);
                var m = at == null ? null : EntityType.PILLAGER.create(level);
                if (m == null) return false;
                m.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
                m.goalSelector.removeAllGoals(g -> true);
                m.targetSelector.removeAllGoals(g -> true);
                m.goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(m));
                m.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.BUNDLE));
                m.setCustomName(Component.literal("Ladrão").withStyle(ChatFormatting.RED));
                m.setCustomNameVisible(true);
                m.setGlowingTag(true);
                m.setCanJoinRaid(false);
                m.addTag(THIEF);
                m.setPersistenceRequired();
                m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.36);
                level.addFreshEntity(m);
                s.mob = m.getUUID();
                s.left = 900;
                level.playSound(null, at, SoundEvents.VILLAGER_HURT, SoundSource.NEUTRAL, 1.4f, 1);
                shout(p, "Pega ladrão! Levaram a bolsa de alguém!");
            }
            case "saque" -> {
                if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return false;
                s.at = p.blockPosition();
                s.left = 2400;
                int born = 0, count = 4 + (int) tier;
                for (int n = 0; n < count; n++) {
                    var at = SmpErrands.spot(level, null, s.at, rng, 26, 40);
                    if (at == null) continue;
                    var m = (n % 3 == 2 ? EntityType.VINDICATOR : EntityType.PILLAGER).spawn(level, at, MobSpawnType.EVENT);
                    if (m == null) continue;
                    ((net.minecraft.world.entity.raid.Raider) m).setCanJoinRaid(false);
                    m.addTag(RAIDER);
                    m.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(56);
                    m.setTarget(p);
                    born++;
                }
                if (born == 0) return false;
                level.playSound(null, s.at, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 6, 1);
                shout(p, "Saqueadores! Defenda a vila!");
            }
            case "festa" -> {
                if (folk.size() < 3) return false;
                s.at = folk.get(rng.nextInt(folk.size())).blockPosition();
                s.left = 1200;
                var songs = List.of(SoundEvents.MUSIC_DISC_CAT, SoundEvents.MUSIC_DISC_MELLOHI, SoundEvents.MUSIC_DISC_STAL, SoundEvents.MUSIC_DISC_WAIT);
                level.playSound(null, s.at, songs.get(rng.nextInt(4)).value(), SoundSource.RECORDS, 2.2f, 1);
                shout(p, "Começou uma festa ali perto. Todos estão convidados.");
            }
            case "meteoro" -> {
                s.at = SmpErrands.spot(level, null, p.blockPosition(), rng, 24, 70);
                if (s.at == null) return false;
                s.left = 60;
            }
            case "peixes" -> { s.left = 260; shout(p, "Começou a chover peixe. Ninguém sabe explicar."); }
            case "doente" -> {
                if (folk.isEmpty()) return false;
                var v = folk.get(rng.nextInt(folk.size()));
                s.mob = v.getUUID();
                s.left = 2400;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2400, 4));
                v.setGlowingTag(true);
                shout(p, "Alguém passou mal na rua. Uma fruta, um mel ou uma sopa ajudaria.");
            }
            case "aposta" -> {
                if (folk.isEmpty()) return false;
                s.at = SmpErrands.spot(level, null, p.blockPosition(), rng, 60, 110);
                if (s.at == null) return false;
                s.left = 700;
                s.wave = (int) Math.sqrt(s.at.distSqr(p.blockPosition()));
                shout(p, "\"Aposto que você não chega àquela luz em 35 segundos!\"");
            }
            default -> { return false; }
        }
        s.kind = kind;
        return true;
    }

    /** Teste: onde esta acontecendo o evento de quem testa. */
    static BlockPos where(ServerPlayer p) {
        var s = STATES.get(p.getUUID());
        if (s == null) return null;
        if (s.mob != null && p.serverLevel().getEntity(s.mob) != null) return p.serverLevel().getEntity(s.mob).blockPosition();
        var foe = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(60), m -> m.getTags().contains(RAIDER)).stream().min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(p)));
        return foe.isPresent() ? foe.get().blockPosition() : s.at;
    }

    private static void end(State s) { s.kind = ""; s.mob = null; s.at = null; }

    private static int prize(ServerPlayer p, double k) { return (int) Math.round(k * (5 + 5 * SmpTough.tier(p.serverLevel(), p.getBlockX(), p.getBlockZ()))) * 100; }

    private static void run(ServerPlayer p, State s) {
        var level = p.serverLevel();
        s.left -= 10;
        switch (s.kind) {
            case "gatuno" -> {
                if (!(level.getEntity(s.mob) instanceof PathfinderMob m) || !m.isAlive()) { end(s); return; }
                if (s.left <= 0 || m.distanceToSqr(p) > 80 * 80) { m.discard(); shout(p, "O ladrão escapou."); end(s); return; }
                if (m.getNavigation().isDone() || m.distanceToSqr(p) < 36) {
                    var away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(m, 18, 6, p.position());
                    if (away != null) m.getNavigation().moveTo(away.x, away.y, away.z, m.distanceToSqr(p) < 60 ? 1.25 : 1);
                }
                FbShow.at(level, ParticleTypes.CLOUD, m.getX(), m.getY() + .1, m.getZ(), 2, .1, 0, .1, .01);
            }
            case "saque" -> {
                var foes = level.getEntitiesOfClass(Mob.class, new AABB(s.at).inflate(80, 40, 80), m -> m.isAlive() && m.getTags().contains(RAIDER));
                if (foes.isEmpty()) {
                    for (var q : level.players()) if (q.blockPosition().distSqr(s.at) < 80 * 80) { FbMoney.pay(q, prize(q, 1.6), "Defendeu a vila"); FbHorizon.deed(q, FbPerson.Path.COMBATENTE, "saque/" + s.at.asLong(), 14, "Defendi uma vila de saqueadores."); q.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 12000, 0)); }
                    for (var v : people(p, 40)) FbShow.at(level, ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 2, v.getZ(), 6, .3, .3, .3, 0);
                    end(s);
                } else if (s.left <= 0) { foes.forEach(net.minecraft.world.entity.Entity::discard); end(s); }
                else if (s.left % 200 == 0) for (var m : foes) if (m.getTarget() == null) m.setTarget(p);
            }
            case "festa" -> {
                if (s.left <= 0) { end(s); return; }
                var rng = level.random;
                for (var v : people(p, 48)) {
                    if (v.blockPosition().distSqr(s.at) > 25) v.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET, new net.minecraft.world.entity.ai.memory.WalkTarget(s.at, .6f, 2));
                    else { if (v.onGround() && rng.nextInt(2) == 0) v.jumpFromGround(); FbShow.at(level, ParticleTypes.NOTE, v.getX(), v.getY() + 2.2, v.getZ(), 1, .3, .1, .3, rng.nextDouble()); }
                }
                if (s.left % 100 == 0) firework(level, s.at.getX() + rng.nextInt(9) - 4, s.at.getY() + 1, s.at.getZ() + rng.nextInt(9) - 4, rng.nextInt(16));
                if (p.blockPosition().distSqr(s.at) < 100) { p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false)); if (s.left == 400) { p.getFoodData().eat(8, .8f); p.displayClientMessage(Component.literal("Alguém enche o seu prato e não aceita não como resposta."), true); } }
            }
            case "meteoro" -> {
                double k = s.left / 60.;
                var from = Vec3.atCenterOf(s.at).add(60 * k, 90 * k, 24 * k);
                for (int i = 0; i < 10; i++) level.players().forEach(q -> { if (q.distanceToSqr(from) < 200 * 200) level.sendParticles(q, ParticleTypes.FLAME, true, from.x, from.y, from.z, 6, .8, .8, .8, .02); });
                if (s.left > 0) return;
                level.playSound(null, s.at, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.AMBIENT, 5, .6f);
                FbShow.at(level, ParticleTypes.EXPLOSION_EMITTER, s.at.getX() + .5, s.at.getY() + 1, s.at.getZ() + .5, 1, 0, 0, 0, 0);
                var box = net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, net.minecraft.core.Direction.UP);
                level.setBlockAndUpdate(s.at, box);
                if (level.getBlockEntity(s.at) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity b) b.setItem(13, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "fragmento_estelar")), 1 + level.random.nextInt(2)));
                SmpStock.extra(level, s.at);
                shout(p, "Algo caiu do céu e ainda fumega ali perto.");
                s.left = 0;
                end(s);
            }
            case "peixes" -> {
                if (s.left <= 0) { end(s); return; }
                var kinds = List.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.INK_SAC, Items.KELP);
                for (int n = 0; n < 2; n++) {
                    double x = p.getX() + level.random.nextInt(25) - 12, z = p.getZ() + level.random.nextInt(25) - 12;
                    var e = new net.minecraft.world.entity.item.ItemEntity(level, x, p.getY() + 22, z, new ItemStack(kinds.get(level.random.nextInt(level.random.nextInt(4) == 0 ? 6 : 3))));
                    e.lifespan = 900;
                    level.addFreshEntity(e);
                }
                if (s.left % 40 == 0) level.playSound(null, p.blockPosition(), SoundEvents.COD_FLOP, SoundSource.AMBIENT, 1, 1);
            }
            case "doente" -> {
                if (!(level.getEntity(s.mob) instanceof Villager v) || s.left <= 0) { if (s.mob != null && level.getEntity(s.mob) instanceof Villager v) v.setGlowingTag(false); end(s); return; }
                FbShow.at(level, ParticleTypes.SNEEZE, v.getX(), v.getEyeY(), v.getZ(), 1, .1, .1, .1, 0);
                var hand = p.getMainHandItem();
                if (v.distanceToSqr(p) > 6 || !p.isShiftKeyDown() || !(hand.is(Items.APPLE) || hand.is(Items.GOLDEN_APPLE) || hand.is(Items.HONEY_BOTTLE) || hand.is(Items.MUSHROOM_STEW) || hand.is(Items.RABBIT_STEW) || hand.is(Items.BEETROOT_SOUP) || hand.is(Items.MELON_SLICE) || hand.is(Items.SWEET_BERRIES))) {
                    if (v.distanceToSqr(p) < 9 && s.left % 60 == 0) p.displayClientMessage(Component.literal("Agache perto com uma fruta, mel ou sopa na mão."), true);
                    return;
                }
                hand.shrink(1);
                v.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                v.setGlowingTag(false);
                FbShow.at(level, ParticleTypes.HEART, v.getX(), v.getY() + 2, v.getZ(), 8, .4, .3, .4, 0);
                level.playSound(null, v.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1, 1);
                FbMoney.pay(p, prize(p, .8), "Gratidão");
                FbHorizon.deed(p, FbPerson.Path.EXPLORADOR, "cuidado/" + v.getUUID(), 7, "Cuidei de alguém que passou mal na rua.");
                end(s);
            }
            case "aposta" -> {
                for (int i = 0; i < 10; i++) level.sendParticles(p, ParticleTypes.END_ROD, true, s.at.getX() + .5, s.at.getY() + 1 + i, s.at.getZ() + .5, 2, .1, .3, .1, 0);
                if (s.left % 100 == 0 && s.left > 0) p.displayClientMessage(Component.literal(s.left / 20 + " segundos").withStyle(ChatFormatting.YELLOW), true);
                if (p.blockPosition().distSqr(s.at) < 12) { FbMoney.pay(p, prize(p, .9), "Aposta ganha"); firework(level, p.getX(), p.getY(), p.getZ(), 4); FbHorizon.deed(p, FbPerson.Path.EXPLORADOR, "aposta", 5, null); end(s); }
                else if (s.left <= 0) { p.displayClientMessage(Component.literal("Alguém ri ao longe. A aposta foi perdida."), true); end(s); }
            }
            default -> end(s);
        }
    }

    static void firework(ServerLevel level, double x, double y, double z, int color) {
        var stack = new ItemStack(Items.FIREWORK_ROCKET);
        int rgb = net.minecraft.world.item.DyeColor.byId(color).getFireworkColor();
        stack.set(net.minecraft.core.component.DataComponents.FIREWORKS, new net.minecraft.world.item.component.Fireworks(1, List.of(new net.minecraft.world.item.component.FireworkExplosion(net.minecraft.world.item.component.FireworkExplosion.Shape.values()[color % 3], it.unimi.dsi.fastutil.ints.IntList.of(rgb), it.unimi.dsi.fastutil.ints.IntList.of(0xFFFFFF), true, color % 2 == 0))));
        level.addFreshEntity(new net.minecraft.world.entity.projectile.FireworkRocketEntity(level, x, y, z, stack));
    }

    @SubscribeEvent static void caught(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel level) || !e.getEntity().getTags().contains(THIEF)) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        FbMoney.pay(p, prize(p, 1.1), "Bolsa devolvida");
        FbHorizon.deed(p, FbPerson.Path.CACADOR, "gatuno", 9, "Peguei um ladrão no meio da rua.");
        for (var v : people(p, 24)) FbShow.at(level, ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 2, v.getZ(), 5, .3, .3, .3, 0);
    }

    // ---------------------------------------------------------------- reza

    private static final String[] WORDS = {"O vento para por um instante, como quem escuta.", "Uma chama se acende onde não havia vela.", "Alguém rezou aqui antes de você. Ainda dá para sentir.", "A pedra está quente. O sol não chega aqui.", "Você não sabe o nome de quem ouve. Quem ouve sabe o seu.",
            "O mar responde longe, uma onda só.", "Cheiro de incenso, e ninguém por perto."};

    static void pray(ServerPlayer p, BlockPos at) {
        var level = p.serverLevel();
        var data = p.getPersistentData();
        long day = level.getDayTime() / 24000;
        String key = "fb_reza";
        var old = data.getCompound(key);
        String here = Long.toString(at.asLong());
        if (old.contains(here) && old.getLong(here) == day) { p.displayClientMessage(Component.literal("Você já rezou aqui hoje. Volte quando o sol nascer de novo."), true); return; }
        if (old.getAllKeys().size() > 60) old = new net.minecraft.nbt.CompoundTag();
        old.putLong(here, day);
        data.put(key, old);
        var hand = p.getMainHandItem();
        // Oferenda: flor, comida ou metal precioso. A bencao dura mais.
        boolean gift = !hand.isEmpty() && (hand.is(net.minecraft.tags.ItemTags.FLOWERS) || hand.has(net.minecraft.core.component.DataComponents.FOOD) || hand.is(Items.GOLD_INGOT) || hand.is(Items.GOLD_NUGGET) || hand.is(Items.EMERALD));
        if (gift && !p.isCreative()) hand.shrink(1);
        var rng = new SplittableRandom(SmpClimate.mix(at.asLong() ^ day));
        var list = List.of(MobEffects.LUCK, MobEffects.DOLPHINS_GRACE, MobEffects.DIG_SPEED, MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_RESISTANCE, MobEffects.NIGHT_VISION, MobEffects.HEALTH_BOOST, MobEffects.DAMAGE_BOOST);
        p.addEffect(new MobEffectInstance(list.get(rng.nextInt(list.size())), gift ? 14400 : 6000, 0));
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        FbShow.at(level, ParticleTypes.END_ROD, at.getX() + .5, at.getY() + 1.3, at.getZ() + .5, 30, .4, .6, .4, .03);
        FbShow.at(level, ParticleTypes.CHERRY_LEAVES, at.getX() + .5, at.getY() + 3, at.getZ() + .5, 24, 1.6, .5, 1.6, 0);
        level.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.6f, .9f);
        level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.4f, .7f);
        var quest = SmpPurpose.quest(p);
        String say = gift && rng.nextInt(3) == 0 && quest != null && quest.state() == SmpPurpose.State.ESCONDIDA ? "\"Alguém nesta ilha espera por você e ainda não sabe pedir.\"" : WORDS[rng.nextInt(WORDS.length)];
        p.displayClientMessage(Component.literal(say).withStyle(ChatFormatting.ITALIC, ChatFormatting.AQUA), true);
        FbHorizon.deed(p, FbPerson.Path.EXPLORADOR, "santuario/" + at.asLong(), 5, "Parei para rezar num santuário.");
    }
}
