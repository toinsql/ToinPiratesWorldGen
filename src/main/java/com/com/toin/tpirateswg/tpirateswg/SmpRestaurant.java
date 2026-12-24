package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * O Baratie funcionando (autor 24/12): mesas ocupadas, garcons levando pratos, cozinheiros no fogao, fregueses que chegam e vao embora.
 * Quem se senta espera o garcom, escolhe no cardapio e recebe o prato na mesa.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpRestaurant {
    private record Seat(int[] m, int[][] c) {}
    private record Plan(Seat[] mesas, int[][] cozinha, int[] dono, int[][] balcao, int[] porta, int[] cais, int[] musica, int[][] conves, int[] peixe) {}
    private static final Plan PLAN = new Gson().fromJson(SmpGrades.read("baratie"), Plan.class);
    private static final String TAG = "tpirateswg_baratie", BRAWLER = "tpirateswg_caloteiro";

    record Dish(String name, String item, int price, String lore, Holder<MobEffect> a, int la, Holder<MobEffect> b, int lb, int minutes) {}
    static final List<Dish> MENU = List.of(
            new Dish("Arroz frito do mar", "farmersdelight:fried_rice", 400, "Leve. Dá vontade de correr no convés.", MobEffects.MOVEMENT_SPEED, 1, MobEffects.SATURATION, 0, 8),
            new Dish("Caldeirada da casa", "farmersdelight:fish_stew", 600, "O mar inteiro numa tigela.", MobEffects.WATER_BREATHING, 0, MobEffects.DOLPHINS_GRACE, 0, 12),
            new Dish("Macarrão negro", "farmersdelight:squid_ink_pasta", 800, "Escuro como a noite que ele deixa ver.", MobEffects.NIGHT_VISION, 0, MobEffects.DAMAGE_BOOST, 0, 12),
            new Dish("Frango do chef", "farmersdelight:roast_chicken", 1000, "Ninguém termina sozinho. Quase ninguém.", MobEffects.HEALTH_BOOST, 1, MobEffects.REGENERATION, 0, 10),
            new Dish("Torta do capitão", "farmersdelight:shepherds_pie", 1200, "Feita para quem vai brigar depois.", MobEffects.DAMAGE_RESISTANCE, 0, MobEffects.DAMAGE_BOOST, 0, 12),
            new Dish("Prato secreto", "farmersdelight:honey_glazed_ham", 4000, "Só sai da cozinha quando ele gosta da sua cara.", MobEffects.DAMAGE_BOOST, 1, MobEffects.HEALTH_BOOST, 2, 15));

    /** Um posto e quem o ocupa agora. */
    private static final class Post {
        final String key;
        final SmpNpcEntity.Role role;
        final BlockPos at;
        UUID who;
        int missing, clock;
        String act = "";
        BlockPos goal;
        Post(String key, SmpNpcEntity.Role role, BlockPos at) { this.key = key; this.role = role; this.at = at; }
    }

    private static final class Order { String phase = "chama"; Post waiter; int clock, dish = -1; BlockPos table; boolean own; }

    private static final class House {
        final NaturalIslands.Island island;
        final List<Post> posts = new ArrayList<>();
        final Map<UUID, Order> orders = new HashMap<>();
        final SplittableRandom rng;
        int brawl = 3600;
        House(NaturalIslands.Island island) { this.island = island; rng = new SplittableRandom(island.salt() ^ System.nanoTime()); }
        BlockPos at(int[] p) { return SmpBaratie.cell(island, p[0], p[1], p[2]); }
    }

    private static final Map<NaturalIslands.Island, House> HOUSES = new HashMap<>();

    private SmpRestaurant() {}

    static void clear() { HOUSES.clear(); }

    private static House open(NaturalIslands.Island island) {
        return HOUSES.computeIfAbsent(island, k -> {
            var h = new House(k);
            for (int i = 0; i < PLAN.cozinha.length; i++) h.posts.add(new Post("c" + i, SmpNpcEntity.Role.COZINHEIRO, h.at(PLAN.cozinha[i])));
            h.posts.add(new Post("z", SmpNpcEntity.Role.DONO, h.at(PLAN.dono)));
            for (int i = 0; i < PLAN.balcao.length; i++) h.posts.add(new Post("g" + i, SmpNpcEntity.Role.GARCOM, h.at(PLAN.balcao[i])));
            h.posts.add(new Post("m", SmpNpcEntity.Role.BARDO, h.at(PLAN.musica)));
            h.posts.add(new Post("r", SmpNpcEntity.Role.TAVERNEIRA, h.at(PLAN.porta)));
            // Dois de cada tres lugares servidos: movimento em todos os andares, com mesa livre para quem chega.
            var rng = new SplittableRandom(k.salt() ^ 0x424152L);
            for (int i = 0; i < PLAN.mesas.length; i++) {
                if (i % 4 == 3) continue;
                var chairs = PLAN.mesas[i].c;
                int n = 1 + rng.nextInt(Math.min(2, chairs.length));
                for (int j = 0; j < n; j++) h.posts.add(new Post("f" + i + "_" + j, SmpNpcEntity.Role.FREGUES, h.at(chairs[j])));
            }
            return h;
        });
    }

    @SubscribeEvent static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 3 || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        var src = g.naturalBiomes();
        var near = new HashSet<NaturalIslands.Island>();
        for (var p : level.players()) {
            var island = src.layout().cellAt(p.getBlockX(), p.getBlockZ());
            var def = src.chart().definition(island);
            if (def != null && def.id().equals(SmpBaratie.ID) && Math.hypot(p.getX() - island.x(), p.getZ() - island.z()) < 130) near.add(island);
        }
        for (var island : near) run(level, open(island));
    }

    private static boolean loaded(ServerLevel level, BlockPos at) { return level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) != null && level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at)); }

    private static void run(ServerLevel level, House h) {
        int slot = 0;
        for (var post : h.posts) {
            slot++;
            if (!loaded(level, post.at)) continue;
            var npc = post.who == null ? null : level.getEntity(post.who) instanceof SmpNpcEntity n && n.isAlive() ? n : null;
            if (npc == null) {
                // Pode ter vindo do disco: procura pelo nome do posto antes de chamar outra pessoa.
                if (++post.missing < 3 || (post.missing + slot) % 4 != 0) continue;
                for (var n : level.getEntitiesOfClass(SmpNpcEntity.class, new AABB(post.at).inflate(100, 60, 100), n -> n.getTags().contains(TAG) && n.getTags().contains(TAG + "_" + post.key))) if (npc == null) npc = n; else n.discard();
                if (npc == null) npc = hire(level, h, post);
                if (npc == null) continue;
                post.who = npc.getUUID();
                post.missing = 0;
            }
            switch (post.role) {
                case FREGUES -> guest(level, h, post, npc);
                case GARCOM -> { if (h.orders.values().stream().noneMatch(o -> o.waiter == post)) serve(level, h, post, npc); }
                case COZINHEIRO, DONO -> cook(level, h, post, npc);
                default -> { }
            }
        }
        for (var p : level.players()) if (Math.hypot(p.getX() - h.island.x(), p.getZ() - h.island.z()) < 110) attend(level, h, p);
        h.orders.keySet().removeIf(id -> level.getPlayerByUUID(id) == null);
        if (!level.players().isEmpty() && (h.brawl -= 10) <= 0) { h.brawl = 9000 + h.rng.nextInt(9000); for (var p : level.players()) if (brawl(level, h, p)) break; }
    }

    private static SmpNpcEntity hire(ServerLevel level, House h, Post post) {
        var npc = ModRegistries.NPC.get().create(level);
        if (npc == null) return null;
        // Freguesia nova entra pelo cais quando alguem poderia ver a cadeira se encher do nada.
        boolean walk = post.role == SmpNpcEntity.Role.FREGUES && post.clock > 0;
        var at = walk ? h.at(PLAN.cais) : post.at;
        npc.moveTo(at.getX() + .5, at.getY() + .05, at.getZ() + .5, h.rng.nextInt(360), 0);
        npc.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null);
        npc.settle(post.role, post.at);
        npc.addTag(TAG);
        npc.addTag(TAG + "_" + post.key);
        if (post.role == SmpNpcEntity.Role.DONO) npc.setCustomName(Component.literal("Zeff"));
        if (post.role == SmpNpcEntity.Role.COZINHEIRO) npc.setItemInHand(InteractionHand.MAIN_HAND, stack(h.rng.nextBoolean() ? "farmersdelight:iron_knife" : "farmersdelight:skillet", Items.IRON_SHOVEL));
        level.addFreshEntity(npc);
        post.act = walk ? "chega" : "";
        post.clock = post.role == SmpNpcEntity.Role.GARCOM ? 40 + h.rng.nextInt(240) : 2400 + h.rng.nextInt(4800);
        if (walk) go(npc, post.at, .55);
        return npc;
    }

    private static ItemStack stack(String id, Item other) { return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).map(ItemStack::new).orElse(new ItemStack(other)); }

    private static void go(SmpNpcEntity npc, BlockPos to, double pace) { npc.getNavigation().moveTo(to.getX() + .5, to.getY(), to.getZ() + .5, pace); }

    private static boolean sit(ServerLevel level, SmpNpcEntity npc, BlockPos chair) {
        if (npc.isPassenger()) return true;
        if (!(level.getBlockState(chair).getBlock() instanceof com.simibubi.create.content.contraptions.actors.seat.SeatBlock) || com.simibubi.create.content.contraptions.actors.seat.SeatBlock.isSeatOccupied(level, chair)) return false;
        com.simibubi.create.content.contraptions.actors.seat.SeatBlock.sitDown(level, chair, npc);
        return npc.isPassenger();
    }

    private static final String[] TALK = {"Garçom! Mais uma rodada!", "Isto aqui é melhor que tesouro.", "Dizem que o dono já foi pirata.", "Não olhe agora, mas aquele ali tem recompensa.", "Atravessei dois mares por essa caldeirada.", "Você viu o tamanho daquele peixe na frente do navio?", "A conta eu pago com histórias."};

    private static void guest(ServerLevel level, House h, Post post, SmpNpcEntity npc) {
        post.clock -= 10;
        switch (post.act) {
            case "chega" -> {
                if (npc.distanceToSqr(post.at.getCenter()) < 5 || post.clock < 1200) { npc.getNavigation().stop(); npc.moveTo(post.at.getX() + .5, post.at.getY(), post.at.getZ() + .5); sit(level, npc, post.at); post.act = ""; }
                else if (npc.getNavigation().isDone()) go(npc, post.at, .55);
            }
            case "sai" -> {
                var door = h.at(PLAN.cais);
                if (npc.distanceToSqr(door.getCenter()) < 9 || post.clock < -1500) { npc.discard(); post.who = null; post.missing = -h.rng.nextInt(40); post.clock = 1; }
                else if (npc.getNavigation().isDone()) go(npc, door, .55);
            }
            default -> {
                sit(level, npc, post.at);
                var table = table(post.at, h);
                if (table != null) npc.getLookControl().setLookAt(table.getX() + .5, table.getY() + 1.6, table.getZ() + .5);
                if (h.rng.nextInt(24) == 0) { npc.swing(InteractionHand.MAIN_HAND); level.playSound(null, npc.blockPosition(), h.rng.nextInt(3) == 0 ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, .3f, .9f + .2f * h.rng.nextInt(2)); }
                if (npc.getMainHandItem().isEmpty()) npc.setItemInHand(InteractionHand.MAIN_HAND, stack(MENU.get(h.rng.nextInt(5)).item, Items.BREAD));
                if (h.rng.nextInt(260) == 0) for (var p : level.players()) if (p.distanceToSqr(npc) < 36) p.displayClientMessage(Component.literal("\"" + TALK[h.rng.nextInt(TALK.length)] + "\"").withStyle(ChatFormatting.ITALIC), true);
                if (post.clock <= 0) { npc.stopRiding(); npc.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); npc.moveTo(npc.getX(), post.at.getY() + .1, npc.getZ()); post.act = "sai"; post.clock = 0; }
            }
        }
    }

    private static BlockPos table(BlockPos chair, House h) {
        for (var t : PLAN.mesas) { var m = h.at(t.m); if (Math.abs(m.getY() - chair.getY()) < 2 && Math.abs(m.getX() - chair.getX()) + Math.abs(m.getZ() - chair.getZ()) <= 3) return m; }
        return null;
    }

    /** Vai e volta entre o passa-pratos e as mesas, mesmo sem jogador sentado. */
    private static void serve(ServerLevel level, House h, Post post, SmpNpcEntity npc) {
        post.clock -= 10;
        if (post.act.equals("leva")) {
            if (npc.distanceToSqr(post.goal.getCenter()) < 12 || post.clock <= 0) {
                npc.swing(InteractionHand.MAIN_HAND);
                npc.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                level.playSound(null, npc.blockPosition(), SoundEvents.DECORATED_POT_PLACE, SoundSource.NEUTRAL, .5f, 1.4f);
                post.act = "volta"; post.clock = 500; go(npc, post.at, .6);
            } else if (npc.getNavigation().isDone()) go(npc, post.goal, .6);
        } else if (post.act.equals("volta")) {
            if (npc.distanceToSqr(post.at.getCenter()) < 4 || post.clock <= 0) { post.act = ""; post.clock = 60 + h.rng.nextInt(180); } else if (npc.getNavigation().isDone()) go(npc, post.at, .6);
        } else if (post.clock <= 0) {
            // So mesas do salao: o resto da casa cabe a quem tem escada nas pernas.
            var tables = java.util.Arrays.stream(PLAN.mesas).filter(t -> t.m[1] == PLAN.balcao[0][1] && Math.abs(t.m[2]) < 27).toList();
            post.goal = h.at(tables.get(h.rng.nextInt(tables.size())).m);
            post.act = "leva";
            post.clock = 600;
            npc.setItemInHand(InteractionHand.MAIN_HAND, stack(MENU.get(h.rng.nextInt(5)).item, Items.BREAD));
            go(npc, post.goal, .6);
        }
    }

    private static void cook(ServerLevel level, House h, Post post, SmpNpcEntity npc) {
        if (h.rng.nextInt(5) == 0) npc.swing(InteractionHand.MAIN_HAND);
        if (h.rng.nextInt(9) == 0) level.playSound(null, npc.blockPosition(), h.rng.nextBoolean() ? SoundEvents.CAMPFIRE_CRACKLE : SoundEvents.SMOKER_SMOKE, SoundSource.NEUTRAL, .6f, 1);
        if (h.rng.nextInt(6) == 0) FbShow.at(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, npc.getX(), npc.getY() + 1.5, npc.getZ(), 1, .5, .1, .5, .005);
        if (npc.distanceToSqr(post.at.getCenter()) > 9 && npc.getNavigation().isDone()) go(npc, post.at, .5);
    }

    // ---------------------------------------------------------------- o pedido do jogador

    private static void attend(ServerLevel level, House h, ServerPlayer p) {
        var o = h.orders.get(p.getUUID());
        var chair = p.getVehicle() == null ? null : p.getVehicle().blockPosition();
        var table = chair == null ? null : table(chair, h) != null ? table(chair, h) : table(chair.above(), h);
        if (o == null) {
            if (table == null || p.getPersistentData().getLong("fb_servido") > level.getGameTime()) return;
            Post best = null;
            for (var post : h.posts) if (post.role == SmpNpcEntity.Role.GARCOM && post.who != null && level.getEntity(post.who) instanceof SmpNpcEntity n && h.orders.values().stream().noneMatch(q -> q.waiter == post)
                    && (best == null || n.distanceToSqr(p) < level.getEntity(best.who).distanceToSqr(p))) best = post;
            if (best == null) return;
            o = new Order();
            o.waiter = best;
            o.table = table;
            o.clock = 900;
            h.orders.put(p.getUUID(), o);
            p.displayClientMessage(Component.literal("O garçom já viu você. Fique à vontade."), true);
        }
        if (!(level.getEntity(o.waiter.who) instanceof SmpNpcEntity npc)) { h.orders.remove(p.getUUID()); return; }
        if (table == null && !o.phase.equals("sirva")) { drop(level, h, p, o, npc); p.displayClientMessage(Component.literal("Você se levantou e o pedido foi cancelado."), true); return; }
        o.clock -= 10;
        var beside = o.table;
        boolean there = npc.distanceToSqr(p) < 14;
        switch (o.phase) {
            case "chama" -> {
                if (there || o.clock <= 0) {
                    if (!there) bring(level, npc, p);
                    npc.getNavigation().stop();
                    npc.getLookControl().setLookAt(p);
                    o.phase = "cardapio";
                    o.clock = 1200;
                    SmpTalk.begin(p, npc);
                } else if (npc.getNavigation().isDone()) go(npc, beside, .7);
            }
            case "cardapio" -> { npc.getNavigation().stop(); if (o.clock <= 0) drop(level, h, p, o, npc); }
            case "leva" -> {
                var pass = o.waiter.at;
                if (npc.distanceToSqr(pass.getCenter()) < 5 || o.clock <= 0) { o.phase = "cozinha"; o.clock = 160 + h.rng.nextInt(120); level.playSound(null, npc.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 1.4f, 1.6f); }
                else if (npc.getNavigation().isDone()) go(npc, pass, .75);
            }
            case "cozinha" -> {
                for (var post : h.posts) if (post.role == SmpNpcEntity.Role.COZINHEIRO && h.rng.nextInt(3) == 0 && post.who != null && level.getEntity(post.who) instanceof SmpNpcEntity c) { c.swing(InteractionHand.MAIN_HAND); FbShow.at(level, ParticleTypes.FLAME, c.getX(), c.getY() + 1.3, c.getZ(), 4, .3, .1, .3, .02); }
                if (o.clock <= 0) { o.phase = "sirva"; o.clock = 700; npc.setItemInHand(InteractionHand.MAIN_HAND, plate(o)); level.playSound(null, npc.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 1.4f, 2); go(npc, beside, .7); }
            }
            case "sirva" -> {
                if (there || o.clock <= 0) {
                    if (!there) bring(level, npc, p);
                    npc.swing(InteractionHand.MAIN_HAND);
                    npc.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    var dish = plate(o);
                    if (!p.getInventory().add(dish)) p.drop(dish, false);
                    level.playSound(null, p.blockPosition(), SoundEvents.DECORATED_POT_PLACE, SoundSource.NEUTRAL, 1, 1.3f);
                    FbShow.at(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, o.table.getX() + .5, o.table.getY() + 1.3, o.table.getZ() + .5, 5, .3, .1, .3, .01);
                    p.displayClientMessage(Component.literal("\"" + (o.own ? "Seu peixe, do jeito do chef." : MENU.get(o.dish).name + ". Bom apetite!") + "\"").withStyle(ChatFormatting.GOLD), true);
                    FbHorizon.deed(p, FbPerson.Path.COMERCIANTE, "baratie/" + o.dish, 8, o.dish < 0 ? "Comi no Baratiê o peixe que eu mesmo trouxe." : "Provei no Baratiê: " + MENU.get(o.dish).name + ".");
                    p.getPersistentData().putLong("fb_servido", level.getGameTime() + 400);
                    o.waiter.act = "volta"; o.waiter.clock = 500;
                    h.orders.remove(p.getUUID());
                } else if (npc.getNavigation().isDone()) go(npc, beside, .7);
            }
            default -> { }
        }
    }

    /** Caminho bloqueado por outro navio, bicho ou bloco: a pessoa aparece ao lado, fora da vista de quem come. */
    private static void bring(ServerLevel level, SmpNpcEntity npc, ServerPlayer p) {
        var at = SmpNpcs.free(level, p.blockPosition(), npc.getType(), new SplittableRandom(level.getGameTime()), 40);
        if (at != null) npc.teleportTo(at.getX() + .5, at.getY(), at.getZ() + .5);
    }

    private static void drop(ServerLevel level, House h, ServerPlayer p, Order o, SmpNpcEntity npc) {
        h.orders.remove(p.getUUID());
        npc.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        o.waiter.act = "volta";
        o.waiter.clock = 500;
        p.getPersistentData().putLong("fb_servido", level.getGameTime() + 200);
        // Ja tinha pago e ainda nao recebeu: devolve.
        if (o.dish >= 0) FbMoney.give(p, MENU.get(o.dish).price);
    }

    private static ItemStack plate(Order o) {
        var d = o.dish < 0 ? null : MENU.get(o.dish);
        var s = stack(d == null ? "farmersdelight:grilled_salmon" : d.item, Items.COOKED_SALMON);
        s.set(DataComponents.ITEM_NAME, Component.literal(d == null ? "Peixe fresco do Baratiê" : d.name).withStyle(ChatFormatting.GOLD));
        s.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(d == null ? "Pescado por você, temperado por eles." : d.lore).withStyle(ChatFormatting.GRAY))));
        var tag = new CompoundTag();
        tag.putInt("fb_prato", d == null ? 99 : o.dish);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        s.set(DataComponents.MAX_STACK_SIZE, 1);
        return s;
    }

    private static Order order(ServerPlayer p, LivingEntity npc) {
        for (var h : HOUSES.values()) { var o = h.orders.get(p.getUUID()); if (o != null && npc.getUUID().equals(o.waiter.who)) return o; }
        return null;
    }

    /** Teste dirigido: onde esta cada garcom, o que faz e se acha caminho. */
    static List<String> waiters(ServerLevel level) {
        var out = new ArrayList<String>();
        for (var h : HOUSES.values()) for (var post : h.posts) if (post.role == SmpNpcEntity.Role.GARCOM) {
            if (post.who == null || !(level.getEntity(post.who) instanceof SmpNpcEntity n)) { out.add("vago"); continue; }
            var to = post.goal == null ? post.at : post.goal; var path = n.getNavigation().createPath(to, 1); var back = n.getNavigation().createPath(post.at, 1);
            out.add(n.blockPosition().toShortString() + " faz '" + post.act + "' relogio " + post.clock + " posto " + post.at.toShortString() + " meta " + to.toShortString() + " ida " + (path == null ? "nada" : path.canReach() + "/" + path.getNodeCount()) + " volta " + (back == null ? "nada" : back.canReach() + "/" + back.getNodeCount()) + " anda " + !n.getNavigation().isDone() + " em " + level.getBlockState(n.blockPosition()).getBlock().getDescriptionId());
        }
        return out;
    }

    /** Teste dirigido: em que pe esta o pedido; com um prato, responde ao garcom. */
    static String qa(ServerPlayer p, String dish) {
        for (var h : HOUSES.values()) { var o = h.orders.get(p.getUUID()); if (o == null) continue;
            var npc = p.serverLevel().getEntity(o.waiter.who) instanceof SmpNpcEntity n ? n : null;
            String said = "";
            if (!dish.isEmpty() && npc != null && o.phase.equals("cardapio")) { SmpTalk.pick(p, "prato_" + dish); said = " escolheu " + dish; }
            return o.phase + " prato " + o.dish + " relogio " + o.clock + " garcom a " + (npc == null ? "?" : (int) npc.distanceTo(p)) + said; }
        return "sem pedido; na mao " + p.getInventory().items.stream().filter(s -> s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains("fb_prato")).map(s -> s.getHoverName().getString()).toList() + " efeitos " + p.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList();
    }

    static boolean busy(ServerPlayer p, LivingEntity npc) { var o = order(p, npc); return o != null && (o.phase.equals("leva") || o.phase.equals("cozinha") || o.phase.equals("sirva")); }

    static boolean waiting(ServerPlayer p, LivingEntity npc) { var o = order(p, npc); return o != null && o.phase.equals("cardapio"); }

    private static boolean fish(ItemStack s) { return s.is(net.minecraft.tags.ItemTags.FISHES) || BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("reelandripple") && s.has(DataComponents.FOOD); }

    static boolean catching(ServerPlayer p) { return p.getInventory().items.stream().anyMatch(SmpRestaurant::fish); }

    /** Resposta do garcom; vazia quando o pedido foi aceito. */
    static String choose(ServerPlayer p, LivingEntity npc, String id) {
        var o = order(p, npc);
        if (o == null) return "Sente-se em qualquer mesa livre e eu já vou até você.";
        if (id.equals("prato_peixe")) {
            var mine = p.getInventory().items.stream().filter(SmpRestaurant::fish).findFirst().orElse(null);
            if (mine == null) return "Cadê o peixe?";
            mine.shrink(1);
            o.own = true;
        } else {
            int n = id.charAt(6) - '0';
            if (n < 0 || n >= MENU.size()) return "Isso não está no cardápio.";
            if (!FbMoney.take(p, MENU.get(n).price)) return "Aqui se paga antes. Já nos deram muito calote.";
            o.dish = n;
        }
        o.phase = "leva";
        o.clock = 600;
        return "";
    }

    @SubscribeEvent static void eat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        int n = e.getItem().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains("fb_prato") ? e.getItem().get(DataComponents.CUSTOM_DATA).copyTag().getInt("fb_prato") : -1;
        if (n < 0) return;
        if (n >= MENU.size()) { p.addEffect(new MobEffectInstance(MobEffects.LUCK, 14400, 1)); p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 7200)); return; }
        var d = MENU.get(n);
        p.addEffect(new MobEffectInstance(d.a, d.minutes * 1200, d.la));
        p.addEffect(new MobEffectInstance(d.b, d.b == MobEffects.SATURATION ? 40 : d.b == MobEffects.REGENERATION ? 600 : d.minutes * 1200, d.lb));
        if (d.a == MobEffects.HEALTH_BOOST || d.b == MobEffects.HEALTH_BOOST) p.heal(12);
    }

    // ---------------------------------------------------------------- confusao no salao

    static boolean brawl(ServerPlayer p) { for (var h : HOUSES.values()) if (brawl(p.serverLevel(), h, p)) return true; return false; }

    /** Um freguês vira a mesa e nao quer pagar. Quem ajudar a casa come de graca. */
    private static boolean brawl(ServerLevel level, House h, ServerPlayer p) {
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || p.isCreative() && FbQaOff() || Math.hypot(p.getX() - h.island.x(), p.getZ() - h.island.z()) > 40 || FbFall.down(p) || FbPerson.of(p).jailed()) return false;
        int born = 0;
        for (int n = 0; n < 3; n++) {
            var at = SmpNpcs.free(level, p.blockPosition(), EntityType.VINDICATOR, h.rng, 40);
            var m = at == null ? null : (n == 0 ? EntityType.VINDICATOR : EntityType.PILLAGER).spawn(level, at, MobSpawnType.EVENT);
            if (m == null) continue;
            ((net.minecraft.world.entity.raid.Raider) m).setCanJoinRaid(false);
            m.addTag(BRAWLER);
            m.setCustomName(Component.literal(n == 0 ? "Caloteiro" : "Capanga"));
            m.setTarget(p);
            born++;
        }
        if (born == 0) return false;
        level.playSound(null, p.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1, 1.2f);
        for (var q : level.players()) if (q.distanceToSqr(p) < 2500) q.displayClientMessage(Component.literal("\"Eu não vou pagar por esta comida!\"").withStyle(ChatFormatting.RED), true);
        return true;
    }

    private static boolean FbQaOff() { return System.getProperty("tpirateswg.roteiro", "").isEmpty(); }

    @SubscribeEvent static void calm(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel level) || !e.getEntity().getTags().contains(BRAWLER) || !(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        FbHorizon.deed(p, FbPerson.Path.COMBATENTE, "caloteiro", 6, "Pus um caloteiro para fora do Baratiê.");
        if (level.getEntitiesOfClass(Mob.class, e.getEntity().getBoundingBox().inflate(40), m -> m != e.getEntity() && m.isAlive() && m.getTags().contains(BRAWLER)).isEmpty()) {
            var o = new Order();
            o.dish = 3 + level.random.nextInt(3);
            var s = plate(o);
            if (!p.getInventory().add(s)) p.drop(s, false);
            p.displayClientMessage(Component.literal("\"Por conta da casa. E limpe essa espada.\"").withStyle(ChatFormatting.GOLD), true);
        }
    }
}
