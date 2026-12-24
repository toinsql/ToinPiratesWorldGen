package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** O que as ilhas refeitas fazem com quem está nelas: puxões, tornado, avalanches, frio, doenças, placas e bolhas. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpRemakeWorld {
    private static volatile List<SmpRemakeScene.Spot> spots;
    private static volatile Map<String, NaturalIslands.Island> islands = Map.of();
    private static volatile int polar;
    private static final boolean QA = !System.getProperty("tpirateswg.islandsQa", "").isBlank() && System.getenv().getOrDefault("PIRATES_QA_SURVIVE", "").isBlank();
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    private static boolean ready(Level level) {
        if (level.dimension() != Level.OVERWORLD || !(level instanceof ServerLevel server)) return false;
        if (spots != null) return !spots.isEmpty();
        if (!(server.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return false;
        var c = gen.naturalBiomes().chart();
        if (c == null || c.atlas.version() != 2) return false;
        var map = new HashMap<String, NaturalIslands.Island>();
        c.sites().filter(s -> !s.definition().repeatable()).forEach(s -> map.put(s.definition().id(), s.island()));
        islands = Map.copyOf(map);
        polar = c.atlas.polarStart();
        spots = SmpRemakeScene.spots(gen.naturalBiomes());
        return true;
    }

    @SubscribeEvent
    static void onStopped(ServerStoppedEvent event) {
        spots = null;
        islands = Map.of();
        COOLDOWN.clear();
        TOSSED.clear();
        SmpRemake.clear();
        SmpRainbow.clear();
        SmpDriftIsland.clear();
        SmpLifeTower.clear(); SmpLife.clear(); SmpRestaurant.clear();
    }

    private static double from(String id, double x, double z) {
        var i = islands.get(id);
        return i == null ? 1e9 : Math.hypot(x - i.x(), z - i.z());
    }

    private static boolean on(String id, double x, double z) {
        var i = islands.get(id);
        return i != null && i.interior(Mth.floor(x), Mth.floor(z)) > 0;
    }

    public static boolean sunless(Entity e) { return e.level() instanceof ServerLevel s && sunless(s, e.getX(), e.getZ()); }

    public static boolean sunless(ServerLevel level, double x, double z) {
        if (!ready(level) || Math.abs(x) > 47000 || Math.abs(z) > 47000) return false;
        return Math.abs(z) > polar || on("ilha_dos_olhos", x, z) || on("ilha_fantasma", x, z) || on("ilha_das_aranhas", x, z);
    }

    public static boolean sculptedWater(Level level, BlockPos p) {
        if (!ready(level)) return false;
        double x = p.getX(), z = p.getZ();
        if (from("ilha_dos_redemoinhos", x, z) < 80 && p.getY() > 8) return true;
        var f = islands.get("ilha_da_cachoeira");
        if (f != null && Math.abs(x - f.x()) < 100 && z - f.z() > -310 && z - f.z() < 20 && p.getY() > 62) return true;
        return from("ilha_da_fonte", x, z) < 62 && p.getY() > 72;
    }

    /** Posição e força (0..1) do tornado: dois minutos de calmaria, um e meio de fúria, sempre por outro caminho. */
    static double[] tornado(int x, int z, int r, double now) {
        if (QA) now = 2400; // foto parada
        double period = 4200, t = Mth.positiveModulo(now, period), n = Math.floor(now / period);
        double k = QA ? 1 : Math.clamp(Math.min(t - 2400, period - t) / 160, 0, 1);
        double a = n * 2.4 + (t - 2400) / 520, d = r * (.38 + .24 * Math.sin((t - 2400) / 310 + n));
        return new double[]{x + d * Math.cos(a), z + d * Math.sin(a), k};
    }

    @SubscribeEvent
    static void onTick(ServerTickEvent.Post event) {
        var level = event.getServer().overworld();
        if (!ready(level)) return;
        long now = level.getGameTime();
        SmpDriftIsland.tick(level, now);
        for (var p : List.copyOf(level.players())) {
            if (!p.isAlive() || p.isSpectator()) continue;
            double x = p.getX(), z = p.getZ();
            if (Math.hypot(x - SmpAbyss.X, z - SmpAbyss.Z) < SmpAbyss.R + 60) { abyss(level, p, now); continue; }
            if (Math.abs(x) > 47000) continue;
            whirl(level, p, now);
            sand(level, p);
            storm(level, p, now);
            pads(level, p, now);
            climb(level, p, now);
        }
        pullMobs(level, now);
    }

    private static boolean cooling(ServerPlayer p, long now) { return COOLDOWN.getOrDefault(p.getUUID(), 0L) > now; }

    /** Quem o vento ou a neve jogou longe cai com dano limitado: dói, mas quem está inteiro sobrevive. */
    private static final Map<UUID, Long> TOSSED = new HashMap<>();

    @SubscribeEvent
    static void onFall(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var until = TOSSED.remove(p.getUUID());
        if (until != null && until > p.level().getGameTime() && event.getDistance() > 13) event.setDistance(13);
    }

    private static net.minecraft.world.damagesource.DamageSource harm(ServerLevel level, String id) {
        return new net.minecraft.world.damagesource.DamageSource(level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id))));
    }

    /** Força em espiral: aperta para dentro e gira, mais forte perto do centro. */
    private static Vec3 spiral(double dx, double dz, double in, double turn, double down) {
        double d = Math.max(.5, Math.hypot(dx, dz));
        return new Vec3(-dx / d * in - dz / d * turn, -down, -dz / d * in + dx / d * turn);
    }

    private static void whirl(ServerLevel level, ServerPlayer p, long now) {
        var i = islands.get("ilha_dos_redemoinhos");
        if (i == null || p.getAbilities().flying) return;
        double dx = p.getX() - i.x(), dz = p.getZ() - i.z(), d = Math.hypot(dx, dz);
        if (d > 150 || p.getY() > 72) return;
        Entity body = p.getRootVehicle();
        if (d < 12 && p.getY() < 26 && !cooling(p, now)) {
            p.stopRiding();
            COOLDOWN.put(p.getUUID(), now + 100);
            var a = SmpAbyss.ARRIVAL;
            p.teleportTo(level, a.getX() + .5, a.getY(), a.getZ() + .5, 180, 20);
            p.resetFallDistance();
            level.playSound(null, a, SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.5f, .7f);
            p.sendSystemMessage(Component.literal(helmet(p) ? "§b✦ O redemoinho levou você ao Reino dos Homens-Peixe. Procure as colunas de bolhas para sair."
                    : "§c✦ Reino dos Homens-Peixe: sem um capacete de mergulho a pressão vai matar você! Corra para as colunas de bolhas."));
            return;
        }
        if (!(p.isInWater() || body != p || d < 74)) return;
        double k = Math.pow(1 - d / 150, 1.2);
        SmpPull.apply(body, spiral(dx, dz, .02 + .12 * k, .03 + .16 * k, d < 70 ? .03 : 0), 1, 1);
        p.setAirSupply(p.getMaxAirSupply()); // o giro afunda o jogador; quem mata é a pressão lá embaixo, não o caminho
        body.resetFallDistance();
        p.resetFallDistance();
        if (now % 30 == 0) level.playSound(null, i.x(), 60, i.z(), SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.AMBIENT, 6, .6f);
    }

    private static boolean helmet(Player p) {
        return BuiltInRegistries.ITEM.getKey(p.getItemBySlot(EquipmentSlot.HEAD).getItem()).getPath().contains("diving_helmet");
    }

    private static void abyss(ServerLevel level, ServerPlayer p, long now) {
        if (p.getY() > SmpAbyss.CEILING + 12) return;
        if (now % 20 == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
            if (helmet(p)) {
                p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 100, 0, true, false, true));
                p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 0, true, false, false));
            } else if (!p.isCreative()) p.hurt(level.damageSources().drown(), 3);
        }
        if (cooling(p, now)) return;
        for (int n = 0; n < 6; n++) {
            var e = SmpAbyss.exit(n);
            if (Math.hypot(p.getX() - e.getX() - .5, p.getZ() - e.getZ() - .5) > 4.6) continue;
            SmpPull.apply(p, new Vec3(0, .22, 0), .6, 1.1);
            if (p.getY() < 24) return;
            var i = islands.get("ilha_dos_redemoinhos");
            if (i == null) return;
            // As bolhas cospem o jogador no mar, do lado de fora do anel.
            COOLDOWN.put(p.getUUID(), now + 200);
            p.teleportTo(level, i.x() + .5, 66, i.z() + 318.5, 0, -20);
            SmpPull.apply(p, new Vec3(0, 1.5, .35), 0, 1.5);
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false));
            level.sendParticles(ParticleTypes.SPLASH, p.getX(), 64, p.getZ(), 220, 2, 1, 2, .4);
            level.playSound(null, p.blockPosition(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.PLAYERS, 2, .8f);
            return;
        }
    }

    private static void sand(ServerLevel level, ServerPlayer p) {
        var i = islands.get("ilha_do_redemoinho_de_areia");
        if (i == null || p.getAbilities().flying) return;
        double dx = p.getX() - i.x(), dz = p.getZ() - i.z(), d = Math.hypot(dx, dz), y = p.getY();
        if (d < 14 && y < 0 && y > SmpRemakeIslands.SAND_HALL - 3) {
            // O ralo solta o jogador do teto da sala secreta: a areia que cai junto amortece.
            p.resetFallDistance();
            if (y > SmpRemakeIslands.SAND_HALL + 8) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 50, 0, true, false));
        }
        if (d > 330 || y > 95 || y < SmpRemakeIslands.SAND_HALL + 20) return;
        double k = 1 - d / 330;
        boolean funnel = d < 172;
        // Fora do funil: no elevador de saída, dentro d'água ou embaixo da terra, a areia não alcança.
        if (!funnel && (p.isInWater() || !level.canSeeSky(p.blockPosition().above()))) return;
        // De longe é um empurrão que dá para vencer andando; dentro do funil a areia corre para o fundo.
        SmpPull.apply(p, spiral(dx, dz, .01 + (funnel ? .09 * k : .03 * k), funnel ? .07 * k : .014 * k, funnel ? .03 : 0), 1, 1);
        if (funnel) p.resetFallDistance();
        if (funnel && level.getGameTime() % 40 == 0 && d > 14 && !p.isCreative()) p.hurt(harm(level, "areia"), d < 40 ? 2 : 1);
        if (level.getGameTime() % 40 == 0) level.playSound(null, p.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.AMBIENT, 1.4f, .4f);
    }

    private static void storm(ServerLevel level, ServerPlayer p, long now) {
        var i = islands.get("ilha_do_tornado");
        if (i == null || Math.hypot(p.getX() - i.x(), p.getZ() - i.z()) > i.radius() + 200) return;
        var t = tornado(i.x(), i.z(), (int) i.radius(), now);
        if (t[2] <= 0) return;
        blow(p, t);
        if (now % 20 == 0) level.playSound(null, t[0], 90, t[1], SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, (float) (9 * t[2]), .5f);
        if (now % 90 == 0) level.playSound(null, t[0], 90, t[1], SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, (float) (7 * t[2]), .6f);
    }

    private static void blow(Entity e, double[] t) {
        double dx = e.getX() - t[0], dz = e.getZ() - t[1], d = Math.hypot(dx, dz);
        if (d > 110 || e instanceof Player p && p.getAbilities().flying) return;
        double k = Math.pow(1 - d / 110, 1.6) * t[2];
        var v = spiral(dx, dz, .16 * k, .24 * k, 0);
        // Dentro da parede o vento levanta; no alto ele arremessa para fora.
        double lift = d < 34 ? e.getY() < 128 ? .17 * t[2] : -.02 : .02 * k;
        if (d < 34 && e.getY() > 126) v = new Vec3(v.x + dx / Math.max(1, d) * .4, v.y, v.z + dz / Math.max(1, d) * .4);
        if (d < 60 && e instanceof ServerPlayer p) { TOSSED.put(p.getUUID(), e.level().getGameTime() + 400); p.resetFallDistance(); }
        SmpPull.apply(e, new Vec3(v.x, lift, v.z), .97, .95);
        if (d < 26 && e.tickCount % 20 == 0 && e instanceof LivingEntity l) l.hurt(e.level().damageSources().flyIntoWall(), 2);
    }

    private static void pullMobs(ServerLevel level, long now) {
        if (now % 4 != 0) return;
        var i = islands.get("ilha_do_tornado");
        if (i == null) return;
        var t = tornado(i.x(), i.z(), (int) i.radius(), now);
        if (t[2] <= 0 || level.getNearestPlayer(t[0], 80, t[1], 260, false) == null) return;
        for (var e : level.getEntities((Entity) null, new AABB(t[0] - 60, 50, t[1] - 60, t[0] + 60, 200, t[1] + 60), q -> !(q instanceof Player) && q.isPushable())) blow(e, t);
    }

    private static void pads(ServerLevel level, ServerPlayer p, long now) {
        var i = islands.get("far_islands");
        if (i == null || Math.hypot(p.getX() - i.x(), p.getZ() - i.z()) > SmpFarLands.R + 80) return;
        if (now % 160 == 0 && level.random.nextInt(3) == 0) level.playSound(null, p.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.AMBIENT, .3f, .5f + level.random.nextFloat());
        if (cooling(p, now) || !p.onGround()) return;
        for (int n = 0; n < SmpFarLands.PADS; n++) {
            var a = SmpFarLands.pad(i, n);
            if (Math.abs(p.getX() - a.getX() - .5) > 1.8 || Math.abs(p.getZ() - a.getZ() - .5) > 1.8 || Math.abs(p.getY() - a.getY() - 1) > 1.2) continue;
            var to = SmpFarLands.landing(i, n);
            COOLDOWN.put(p.getUUID(), now + 40);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 1, p.getZ(), 90, .6, 1, .6, .2);
            p.teleportTo(level, to.getX() + .5, to.getY() + 1.1, to.getZ() + .5, -90 + level.random.nextInt(120) - 60, 0);
            p.resetFallDistance();
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0, true, false));
            level.playSound(null, to, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, .5f);
            p.displayClientMessage(Component.literal(n == SmpFarLands.PADS - 1 ? "§5§kaaa§r §dO fim do mundo §5§kaaa" : "§d§k" + "x".repeat(n + 1) + "§r §7setor " + (n + 1) + " de " + SmpFarLands.PADS), true);
            return;
        }
    }

    private static void climb(ServerLevel level, ServerPlayer p, long now) {
        var i = islands.get("ilha_da_escalada");
        if (i == null || p.isCreative()) return;
        double dx = p.getX() - i.x(), dz = p.getZ() - i.z(), d = Math.hypot(dx, dz), y = p.getY();
        if (d > 480 || y < 100) return;
        boolean open = level.canSeeSky(p.blockPosition().above());
        if (now % 20 == 0) {
            boolean warm = p.getArmorCoverPercentage() > 0 && java.util.stream.StreamSupport.stream(p.getArmorSlots().spliterator(), false).anyMatch(s -> s.is(net.minecraft.tags.ItemTags.FREEZE_IMMUNE_WEARABLES));
            for (var q : BlockPos.betweenClosed(p.blockPosition().offset(-5, -2, -5), p.blockPosition().offset(5, 2, 5)))
                if (level.getBlockState(q).getBlock() instanceof CampfireBlock) { warm = true; break; }
            if (y > 170 && !warm) p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 60, p.getTicksFrozen() + 48));
            if (y > 270 && !warm) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0, true, false));
            if (y > 350) { p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 50, 1, true, false)); p.causeFoodExhaustion(1.2f); }
        }
        // Avalanche: ronca antes, depois a neve desce a encosta e empurra.
        int phase = (int) Math.floorMod(now + p.getId() * 37L, 900L);
        if (!open || y > SmpRemakeIslands.SUMMIT - 4) return;
        if (phase == 0) {
            level.playSound(null, p.getX() - dx / d * 20, y + 20, p.getZ() - dz / d * 20, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.WEATHER, 5, .4f);
            p.displayClientMessage(Component.literal("§f❄ A montanha está roncando... procure abrigo!"), true);
        }
        if (phase < 60 || phase > 130) return;
        double ux = dx / Math.max(1, d), uz = dz / Math.max(1, d), run = (phase - 60) / 70.;
        double cx = p.getX() - ux * (24 - 40 * run), cz = p.getZ() - uz * (24 - 40 * run);
        double cy = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) cx, (int) cz);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), cx, cy + 1.5, cz, 90, 5, 1.6, 5, .3);
        level.sendParticles(ParticleTypes.CLOUD, cx, cy + 2, cz, 34, 5, 2, 5, .08);
        if (phase % 8 == 0) level.playSound(null, cx, cy, cz, SoundEvents.SNOW_BREAK, SoundSource.WEATHER, 4, .5f);
        if (Math.hypot(cx - p.getX(), cz - p.getZ()) < 7 && Math.abs(cy - y) < 14) {
            SmpPull.apply(p, new Vec3(ux * .22, .06, uz * .22), 1, .5);
            TOSSED.put(p.getUUID(), now + 200);
            if (phase % 10 == 0) { p.hurt(level.damageSources().freeze(), 2); p.setTicksFrozen(p.getTicksRequiredToFreeze() + 40); }
        }
    }

    // ------------------------------------------------------------------ criaturas

    @SubscribeEvent
    static void onSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL && event.getSpawnType() != MobSpawnType.CHUNK_GENERATION) return;
        if (!ready(event.getLevel().getLevel())) return;
        var mob = event.getEntity();
        double x = mob.getX(), z = mob.getZ();
        var random = event.getLevel().getRandom();
        if (on("ilha_das_aranhas", x, z) && mob instanceof Enemy) grow(mob, 1.4 + 1.9 * random.nextDouble(), 3.2, 2.1);
        else if (on("little_garden", x, z) && !BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().matches("bat|cave_spider")) grow(mob, 1.7 + 1.1 * random.nextDouble(), 2.4, 1.6);
    }

    /** Os poleiros do Alex's Caves enchem a Little Garden de pterossauros; só um em cada cinco permanece. */
    @SubscribeEvent
    static void onRoost(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        var e = event.getEntity();
        if (!(event.getLevel() instanceof ServerLevel level) || !BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals("alexscaves:subterranodon")) return;
        if (e.getTags().contains("tpirateswg_poleiro") || !ready(level) || !on("little_garden", e.getX(), e.getZ())) return;
        if (event.loadedFromDisk() && Math.floorMod(e.getUUID().getLeastSignificantBits() >> 7, 5L) != 0) event.setCanceled(true);
        else e.addTag("tpirateswg_poleiro");
    }

    @SubscribeEvent
    static void onWatch(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getLevel() instanceof ServerLevel && event.getEntity() instanceof net.minecraft.world.entity.Mob mob && mob.getTags().contains("tpirateswg_vigia")) SmpRemake.watch(mob);
    }

    private static void grow(LivingEntity mob, double scale, double health, double damage) {
        SmpRemake.attr(mob, Attributes.SCALE, scale);
        var hp = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) { hp.setBaseValue(hp.getBaseValue() * health); mob.setHealth(mob.getMaxHealth()); }
        var hit = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (hit != null) hit.setBaseValue(hit.getBaseValue() * damage);
    }

    /** Selva Exótica: cada mordida ou picada pode trazer uma doença diferente, conforme o bicho. */
    @SubscribeEvent
    static void onHurt(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(event.getSource().getEntity() instanceof LivingEntity by) || by instanceof Player || !ready(p.level())) return;
        if (!on("selva_exotica", p.getX(), p.getZ()) || p.getRandom().nextInt(100) >= 55) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(by.getType()).getPath();
        int kind = Math.floorMod(id.hashCode(), 4);
        String[] name = {"Febre da Selva", "Podridão Verde", "Mal do Sono", "Delírio Tropical"};
        List<net.minecraft.core.Holder<MobEffect>> effects = switch (kind) {
            case 0 -> List.of(MobEffects.WEAKNESS, MobEffects.HUNGER);
            case 1 -> List.of(MobEffects.POISON, MobEffects.HUNGER);
            case 2 -> List.of(MobEffects.MOVEMENT_SLOWDOWN, MobEffects.DIG_SLOWDOWN);
            default -> List.of(MobEffects.CONFUSION, MobEffects.WEAKNESS);
        };
        for (var e : effects) p.addEffect(new MobEffectInstance(e, e == MobEffects.POISON ? 200 : e == MobEffects.CONFUSION ? 260 : 1800, 0));
        p.displayClientMessage(Component.literal("§2☣ Você contraiu " + name[kind] + ". Leite cura."), true);
    }

    /** Perto das ilhas mais altas que a camada de nuvens o voo livre só passa para o Céu acima delas. */
    static boolean tall(double x, double z) {
        for (String id : new String[]{"ilha_da_escalada", "ilha_da_arvore_gigante", "ilha_da_arvore_da_vida", "montanhas_de_gelo", "massive_garden", "far_islands"})
            if (from(id, x, z) < 1500) return true;
        return false;
    }

    static boolean clockwork(double x, double z) {
        var i = islands.get("ilha_do_relogio");
        return i != null && Math.hypot(x - i.x(), z - i.z()) < i.radius() + 200;
    }
}
