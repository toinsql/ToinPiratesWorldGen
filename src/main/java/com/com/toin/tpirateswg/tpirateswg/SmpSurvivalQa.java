package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** QA: o jogador real, em sobrevivência e com teclas apertadas, passa por cada efeito das ilhas refeitas. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class SmpSurvivalQa {
    private static final String GROUPS = System.getenv().getOrDefault("PIRATES_QA_SURVIVE", "");
    static final boolean ON = !GROUPS.isBlank();

    /** Uma cena: onde começa, o que veste, o que faz a cada tick no servidor. tick devolve o resultado, ou null para continuar. */
    private abstract static class Case {
        final String name;
        final int limit;
        Vec3 start = Vec3.ZERO;
        Case(String name, int limit) { this.name = name; this.limit = limit; }
        abstract Vec3 place(ServerLevel level);
        void begin(ServerLevel level, ServerPlayer p) {}
        abstract String tick(ServerLevel level, ServerPlayer p, int t);
        String timeout(ServerPlayer p) { return "FALHOU tempo esgotado"; }
    }

    private static List<Case> cases;
    private static int index, ticks, settled;
    private static boolean running, done;
    private static CompletableFuture<?> job;
    private static volatile boolean forward, jump, sprint;
    private static volatile float yaw, pitch;
    private static volatile String result;
    private static volatile double damage;
    private static volatile int deaths;
    private static final Map<String, Double> SOURCES = new TreeMap<>();
    private static final Map<String, Integer> SOUNDS = new java.util.concurrent.ConcurrentSkipListMap<>();
    private static volatile int timeJumps;
    private static volatile long clientTime, firstTime;
    private static volatile int timeSamples;
    private static NaturalChunkGenerator gen;

    private SmpSurvivalQa() {}

    private static void log(String s, Object... a) { LogUtils.getLogger().warn("SMP survive " + s, a); }

    @SubscribeEvent
    static void onDamage(LivingDamageEvent.Post e) {
        if (!ON || !(e.getEntity() instanceof ServerPlayer) || !running) return;
        damage += e.getNewDamage();
        SOURCES.merge(e.getSource().getMsgId(), (double) e.getNewDamage(), Double::sum);
    }

    @SubscribeEvent
    static void onDeath(LivingDeathEvent e) {
        if (ON && running && e.getEntity() instanceof ServerPlayer p) {
            deaths++;
            log("morte: {}", p.getCombatTracker().getDeathMessage().getString());
        }
    }

    @SubscribeEvent
    static void onSound(PlaySoundEvent e) {
        if (ON && running && e.getOriginalSound().getSource() == SoundSource.AMBIENT) SOUNDS.merge(e.getOriginalSound().getLocation().getPath(), 1, Integer::sum);
    }

    static void tick(Minecraft mc, IntegratedServer server) {
        if (done) return;
        if (mc.screen != null) mc.setScreen(null);
        var level = server.overworld();
        var id = mc.player.getUUID();
        if (cases == null) {
            gen = (NaturalChunkGenerator) level.getChunkSource().getGenerator();
            cases = new ArrayList<>();
            for (String g : GROUPS.split(",")) add(g.trim());
            mc.options.autoJump().set(true);
            mc.options.renderDistance().set(6);
            server.execute(() -> {
                var r = level.getGameRules();
                r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
                r.getRule(GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(true, server);
                r.getRule(GameRules.RULE_KEEPINVENTORY).set(true, server);
                r.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                level.setDayTime(6000);
                level.setWeatherParameters(600000, 0, false, false);
            });
            log("cenas={}", cases.size());
        }
        if (index >= cases.size()) {
            done = true;
            keys(mc, false);
            LogUtils.getLogger().warn("SMP coast completed");
            mc.stop();
            return;
        }
        var c = cases.get(index);
        if (job != null && !job.isDone()) return;
        if (job != null && job.isCompletedExceptionally()) {
            try { job.join(); } catch (RuntimeException e) { LogUtils.getLogger().error("SMP survive erro em " + c.name, e); }
            job = null;
            result = "FALHOU erro no teste";
        }
        if (result != null) {
            log("RESULTADO {} | {} | t={} dano={} fontes={} mortes={}", c.name, result, ticks, String.format("%.1f", damage), SOURCES, deaths);
            result = null;
            job = null;
            index++;
            ticks = 0;
            running = false;
            keys(mc, false);
            return;
        }
        if (!running) {
            if (ticks++ == 0) {
                job = server.submit(() -> {
                    var p = server.getPlayerList().getPlayer(id);
                    p.stopRiding();
                    p.setGameMode(GameType.CREATIVE);
                    p.getAbilities().flying = true;
                    p.onUpdateAbilities();
                    c.start = c.place(level);
                    p.teleportTo(level, c.start.x, c.start.y + 3, c.start.z, 0, 0);
                });
                return;
            }
            int cx = Mth.floor(c.start.x) >> 4, cz = Mth.floor(c.start.z) >> 4, missing = 0;
            for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (mc.level.getChunkSource().getChunk(cx + a, cz + b, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) == null) missing++;
            settled = missing == 0 ? settled + 1 : 0;
            if (settled < 50 && ticks < 2400) return;
            settled = 0;
            damage = 0;
            deaths = 0;
            timeJumps = timeSamples = 0;
            clientTime = -1;
            SOURCES.clear();
            SOUNDS.clear();
            forward = jump = sprint = false;
            pitch = 0;
            ticks = 0;
            job = server.submit(() -> {
                var p = server.getPlayerList().getPlayer(id);
                p.getInventory().clearContent();
                p.removeAllEffects();
                p.setTicksFrozen(0);
                p.setHealth(20);
                p.getFoodData().setFoodLevel(20);
                p.getFoodData().setSaturation(5);
                p.setGameMode(GameType.SURVIVAL);
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
                p.setDeltaMovement(Vec3.ZERO);
                p.resetFallDistance();
                p.teleportTo(level, c.start.x, c.start.y, c.start.z, yaw, 0);
                c.begin(level, p);
                running = true;
            });
            return;
        }
        long day = mc.level.getDayTime();
        if (clientTime < 0) firstTime = day;
        else if (Math.abs(Mth.positiveModulo(day - clientTime + 12000, 24000) - 12000) > 1200) timeJumps++;
        clientTime = day;
        timeSamples++;
        keys(mc, true);
        int t = ++ticks;
        job = server.submit(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (p == null) return;
            if (t % 40 == 0) log("  {} t={} pos={},{},{} vida={} gelo={}", c.name, t, Mth.floor(p.getX()), Mth.floor(p.getY()), Mth.floor(p.getZ()), String.format("%.1f", p.getHealth()), p.getTicksFrozen());
            String r = c.tick(level, p, t);
            if (r == null && t >= c.limit) r = c.timeout(p);
            result = r;
        });
    }

    private static void keys(Minecraft mc, boolean on) {
        mc.options.keyUp.setDown(on && forward);
        mc.options.keyJump.setDown(on && jump);
        mc.options.keySprint.setDown(on && sprint);
        if (on) { mc.player.setYRot(yaw); mc.player.setXRot(pitch); }
    }

    // ------------------------------------------------------------------ ferramentas

    private static NaturalIslands.Island island(String id) {
        return gen.naturalBiomes().chart().sites().filter(s -> s.definition().id().equals(id)).findFirst().orElseThrow().island();
    }

    private static Vec3 ground(ServerLevel level, double x, double z) {
        int u = Mth.floor(x), w = Mth.floor(z);
        level.getChunk(u >> 4, w >> 4);
        return new Vec3(u + .5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, u, w), w + .5);
    }

    private static void face(Vec3 from, double x, double z) { yaw = (float) Math.toDegrees(Math.atan2(-(x - from.x), z - from.z)); }
    private static double dist(ServerPlayer p, NaturalIslands.Island i) { return Math.hypot(p.getX() - i.x(), p.getZ() - i.z()); }
    private static String f(double v) { return String.format("%.1f", v); }

    private static void wear(ServerPlayer p, Item... armor) {
        var slots = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        for (int i = 0; i < armor.length; i++) if (armor[i] != null) p.setItemSlot(slots[i], new ItemStack(armor[i]));
    }

    private static Item helmet() {
        return BuiltInRegistries.ITEM.stream().filter(i -> BuiltInRegistries.ITEM.getKey(i).getPath().contains("diving_helmet")).findFirst().orElseThrow();
    }

    private static boolean stand(ServerLevel l, BlockPos p) {
        return !l.getBlockState(p.below()).getCollisionShape(l, p.below()).isEmpty() && l.getBlockState(p).getCollisionShape(l, p).isEmpty()
                && l.getBlockState(p.above()).getCollisionShape(l, p.above()).isEmpty() && !l.getBlockState(p).is(Blocks.LAVA) && !l.getBlockState(p).is(Blocks.FIRE);
    }

    /** Dá para ir a pé (andando, subindo 1, pulando vãos de até 3 blocos, caindo até 5)? Devolve a menor distância alcançada. */
    private static double walk(ServerLevel l, BlockPos from, BlockPos to) {
        for (int k = 0; k < 4 && !stand(l, from); k++) from = from.above();
        var seen = new HashSet<BlockPos>();
        var queue = new PriorityQueue<BlockPos>(Comparator.comparingDouble(q -> q.distSqr(to)));
        queue.add(from);
        seen.add(from);
        double best = 1e9;
        for (int n = 0; n < 9000 && !queue.isEmpty(); n++) {
            var q = queue.poll();
            best = Math.min(best, Math.sqrt(q.distSqr(to)));
            if (best < 3) return best;
            boolean head = l.getBlockState(q.above(2)).getCollisionShape(l, q.above(2)).isEmpty();
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = Math.hypot(x, z);
                if (d == 0 || d > 4.2) continue;
                for (int y = head ? 1 : 0; y >= -5; y--) {
                    if (d > 1.5 && !head || y > 0 && d > 3.7) continue;
                    var r = q.offset(x, y, z);
                    if (seen.contains(r) || !stand(l, r)) continue;
                    if (d > 1.5 && !l.getBlockState(q.offset(x / 2, 1, z / 2)).getCollisionShape(l, q.offset(x / 2, 1, z / 2)).isEmpty()) continue;
                    seen.add(r);
                    queue.add(r);
                    break;
                }
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ cenas

    private static void add(String group) {
        switch (group) {
            case "areia" -> sand(false);
            case "funil" -> sand(true);
            case "agua" -> water();
            case "tornado" -> tornado();
            case "escalada" -> climb(4);
            case "avalanche" -> climb(2);
            case "selva" -> jungle();
            case "far" -> far("");
            case "chefe" -> far("|11|");
            case "farpontas" -> far("|0|1|9|10|11|");
            case "ouro" -> gold();
            case "halloween" -> halloween();
            case "relogio" -> clock();
            case "polo" -> polar();
            case "missao" -> mission();
            case "mares" -> seas();
            default -> throw new IllegalArgumentException(group);
        }
    }

    /** Tesouro no lugar e fechado, desafio que conta, campeao que aparece, loot filtrado e portal que nao acende. */
    private static void mission() {
        for (var id : List.of("ilha_dos_campos", "ilha_do_farol", "ilha_dos_fosseis_subaquaticos", "ilha_da_preguica", "far_islands", "porto_celeste", "ilha_de_cabeca_para_baixo")) {
            var i = island(id);
            cases.add(new Case("tesouro-" + id, 60) {
                Vec3 place(ServerLevel l) {
                    var c = SmpTreasures.spot(gen.naturalBiomes(), i);
                    return ground(l, c.getMiddleBlockX(), c.getMiddleBlockZ());
                }
                void begin(ServerLevel l, ServerPlayer p) { p.getAbilities().mayfly = p.getAbilities().flying = true; p.getAbilities().invulnerable = true; p.onUpdateAbilities(); }
                String tick(ServerLevel l, ServerPlayer p, int t) {
                    if (t < 30) return null;
                    var c = SmpTreasures.spot(gen.naturalBiomes(), i);
                    var chunk = l.getChunk(c.x, c.z);
                    var at = SmpTreasures.find(chunk);
                    if (at == null) return "FALHOU sem bau no chunk " + c;
                    int roof = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, at.getX(), at.getZ());
                    var box = (net.minecraft.world.level.block.entity.ChestBlockEntity) l.getBlockEntity(at);
                    boolean locked = box.getLootTable() != null;
                    box.unpackLootTable(p);
                    var items = new ArrayList<String>();
                    double top = 0;
                    for (int n = 0; n < box.getContainerSize(); n++) if (!box.getItem(n).isEmpty()) { items.add(box.getItem(n).toString()); top = Math.max(top, SmpLoot.level(box.getItem(n))); }
                    var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(l).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(at)).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
                    double best = 0;
                    var city = l.getServer().reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.END_CITY_TREASURE);
                    for (int n = 0; n < 60; n++) for (var s : city.getRandomItems(params, n)) best = Math.max(best, SmpLoot.level(s));
                    double value = gen.naturalBiomes().chart().grade(at.getX(), at.getZ());
                    return (locked && !items.isEmpty() && roof > at.getY() ? "OK" : "FALHOU") + " bau em y=" + at.getY() + " chao=" + roof + " valor=" + f(value) + " itens=" + items + " nivel=" + f(top) + " | cidade do End aqui da nivel " + f(best);
                }
            });
        }
        cases.add(new Case("desafio-caca-no-vulcao", 200) {
            Vec3 place(ServerLevel l) { var i = island("ilha_do_vulcao"); return ground(l, i.x() + (int) (i.radius() * .8), i.z()); }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                var log = SmpPurpose.Log.get(l);
                if (log.done(p.getUUID(), "ilha_do_vulcao")) return "OK venceu com " + t / 5 + " blazes";
                if (t % 5 == 0) {
                    var b = EntityType.BLAZE.spawn(l, p.blockPosition().above(3), MobSpawnType.COMMAND);
                    b.hurt(l.damageSources().playerAttack(p), 999);
                }
                return null;
            }
            String timeout(ServerPlayer p) { return "FALHOU contou " + SmpPurpose.Log.get(p.serverLevel()).value(p.getUUID(), "ilha_do_vulcao"); }
        });
        cases.add(new Case("desafio-campeao-dos-vampiros", 900) {
            int seen;
            Vec3 place(ServerLevel l) { var i = island("ilha_dos_vampiros"); return ground(l, i.x() + 60, i.z() + 60); }
            void begin(ServerLevel l, ServerPlayer p) { p.getAbilities().invulnerable = true; }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (SmpPurpose.Log.get(l).done(p.getUUID(), "ilha_dos_vampiros")) return "OK apareceu em t=" + seen + " e contou a vitoria";
                for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(70), m -> m.getTags().contains(SmpPurpose.CHAMPION))) {
                    if (seen == 0) { seen = t; log("campeao {} vida={} a {} blocos", m.getType(), m.getMaxHealth(), f(m.distanceTo(p))); }
                    if (t > seen + 60) { m.invulnerableTime = 0; m.hurt(l.damageSources().playerAttack(p), 60); }
                }
                return null;
            }
            String timeout(ServerPlayer p) { return "FALHOU " + (seen == 0 ? "campeao nao apareceu" : "campeao nao morreu"); }
        });
        cases.add(new Case("portal-do-nether-nao-acende", 60) {
            Vec3 place(ServerLevel l) { var i = island("ilha_dos_campos"); return ground(l, i.x() + 90, i.z()); }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                var o = BlockPos.containing(start).offset(4, 6, 0);
                if (t == 5) for (int a = 0; a < 4; a++) for (int b = 0; b < 5; b++)
                    l.setBlockAndUpdate(o.offset(a, b, 0), a == 0 || a == 3 || b == 0 || b == 4 ? net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                if (t == 8) l.setBlockAndUpdate(o.offset(1, 1, 0), net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
                if (t < 20) return null;
                return l.getBlockState(o.offset(1, 2, 0)).is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL) ? "FALHOU acendeu" : "OK";
            }
        });
    }

    /** Meio minuto parado em alto-mar de cada um dos cinco mares, com o nascimento natural ligado. */
    private static void seas() {
        for (int region = 0; region < 5; region++) {
            int r = region;
            cases.add(new Case("mar-" + SmpAtlas.SEAS.get(region), 700) {
                Vec3 place(ServerLevel l) {
                    var rng = new java.util.SplittableRandom(40 + r);
                    var src = gen.naturalBiomes();
                    // O mar esta cheio de ilhas: fica com o ponto mais longe de qualquer costa.
                    double far = 0;
                    var best = new Vec3(0, 200, 0);
                    for (int n = 0, hits = 0; n < 200_000 && hits < 1500; n++) {
                        int x = rng.nextInt(-36000, 36000), z = rng.nextInt(-36000, 36000);
                        if (src.chart().regionAt(x, z) != r) continue;
                        hits++;
                        double d = src.coastDistance(x, z);
                        if (d < far) { far = d; best = new Vec3(x + .5, 72, z + .5); }
                    }
                    log("mar {} a {} blocos da costa em {}", SmpAtlas.SEAS.get(r), f(-far), best);
                    return best;
                }
                void begin(ServerLevel l, ServerPlayer p) {
                    p.getAbilities().mayfly = p.getAbilities().flying = p.getAbilities().invulnerable = true;
                    p.onUpdateAbilities();
                    l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(true, l.getServer());
                }
                String tick(ServerLevel l, ServerPlayer p, int t) { return null; }
                String timeout(ServerPlayer p) {
                    var l = p.serverLevel();
                    var count = new TreeMap<String, Integer>();
                    for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(110, 200, 110))) count.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString(), 1, Integer::sum);
                    l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, l.getServer());
                    return (count.size() >= 3 ? "OK " : "FALHOU ") + l.getBiome(p.blockPosition()).getRegisteredName() + " em " + p.blockPosition().toShortString() + " " + count;
                }
            });
        }
    }

    private static void sand(boolean funnel) {
        var i = island("ilha_do_redemoinho_de_areia");
        if (!funnel) for (boolean run : new boolean[]{false, true}) cases.add(new Case(run ? "areia-foge-correndo" : "areia-borda-parado", 120) {
            Vec3 place(ServerLevel l) { return ground(l, i.x() + 250, i.z()); }
            void begin(ServerLevel l, ServerPlayer p) { face(start, i.x() + 900, i.z()); forward = sprint = run; }
            String tick(ServerLevel l, ServerPlayer p, int t) { return null; }
            String timeout(ServerPlayer p) {
                double d = dist(p, i) - 250;
                return (run ? d > 8 : d < -2) ? "OK andou " + f(d) + " (positivo = para longe)" : "FALHOU andou " + f(d);
            }
        });
        cases.add(new Case("areia-funil-ate-a-sala", 1800) {
            Vec3 place(ServerLevel l) { return ground(l, i.x() + 165, i.z()); }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (deaths > 0) return "FALHOU morreu antes de chegar na sala";
                return p.getY() < SmpRemakeIslands.SAND_HALL + 6 && (p.onGround() || p.isInWater()) ? "OK chegou vivo com vida " + f(p.getHealth()) : null;
            }
            String timeout(ServerPlayer p) { return "FALHOU parou em d=" + f(dist(p, i)) + " y=" + f(p.getY()); }
        });
        cases.add(new Case("areia-saida-da-sala", 700) {
            Vec3 place(ServerLevel l) { return new Vec3(i.x() + 186.5, SmpRemakeIslands.SAND_HALL, i.z() + .5); }
            void begin(ServerLevel l, ServerPlayer p) { face(start, i.x() + 210.5, i.z() + .5); forward = true; }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (deaths > 0) return "FALHOU morreu";
                if (Math.abs(p.getX() - i.x() - 210.5) < .8) forward = false;
                jump = p.isInWater();
                return p.getY() > 69 ? "OK saiu na superfície" : null;
            }
            String timeout(ServerPlayer p) { return "FALHOU ficou em x+" + f(p.getX() - i.x()) + " y=" + f(p.getY()); }
        });
    }

    private static void water() {
        var i = island("ilha_dos_redemoinhos");
        for (int kind = 0; kind < 3; kind++) {
            int k = kind;
            cases.add(new Case(new String[]{"agua-puxa-sem-capacete", "agua-puxa-de-barco", "agua-tenta-fugir-nadando"}[k], k == 2 ? 200 : 1400) {
                int arrived;
                Vec3 place(ServerLevel l) { ground(l, i.x() + 135, i.z()); return new Vec3(i.x() + 135.5, 62, i.z() + .5); }
                void begin(ServerLevel l, ServerPlayer p) {
                    if (k == 1) {
                        var b = EntityType.BOAT.spawn(l, BlockPos.containing(start.x, 63, start.z), MobSpawnType.COMMAND);
                        p.startRiding(b, true);
                    }
                    if (k == 2) { face(start, i.x() + 900, i.z()); forward = sprint = jump = true; }
                }
                String tick(ServerLevel l, ServerPlayer p, int t) {
                    if (arrived == 0) {
                        if (deaths > 0) return "FALHOU morreu antes de entrar";
                        if (Math.abs(p.getZ() - SmpAbyss.Z) < 600) arrived = t;
                        return null;
                    }
                    if (k == 1) return p.isPassenger() ? "FALHOU chegou ainda no barco" : "OK entrou em " + arrived / 20 + " s";
                    var e = SmpAbyss.exit(1);
                    face(p.position(), e.getX() + .5, e.getZ() + .5);
                    forward = sprint = true;
                    if (deaths > 0) return "OK entrou em " + arrived / 20 + " s e a pressão matou em " + (t - arrived) / 20 + " s";
                    return p.getZ() < 48000 ? "INFO escapou sem capacete com vida " + f(p.getHealth()) : null;
                }
                String timeout(ServerPlayer p) { return k == 2 ? "INFO distância do centro 135 -> " + f(dist(p, i)) : "FALHOU d=" + f(dist(p, i)) + " y=" + f(p.getY()); }
            });
        }
        cases.add(new Case("agua-reino-com-capacete-e-bolhas", 900) {
            Vec3 place(ServerLevel l) { return Vec3.atBottomCenterOf(SmpAbyss.ARRIVAL); }
            void begin(ServerLevel l, ServerPlayer p) { wear(p, null, null, null, helmet()); }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (deaths > 0) return "FALHOU morreu de capacete";
                if (t < 200) return damage > 0 ? "FALHOU o capacete não protegeu" : null;
                var e = SmpAbyss.exit(1);
                boolean in = Math.hypot(p.getX() - e.getX() - .5, p.getZ() - e.getZ() - .5) < 2;
                if (!in) face(p.position(), e.getX() + .5, e.getZ() + .5);
                forward = sprint = !in;
                return p.getZ() < 48000 ? "OK saiu pelas bolhas, vida " + f(p.getHealth()) + ", caiu em " + p.blockPosition().toShortString() : null;
            }
            String timeout(ServerPlayer p) { return "FALHOU parou em " + p.blockPosition().toShortString(); }
        });
    }

    private static void tornado() {
        var i = island("ilha_do_tornado");
        for (boolean run : new boolean[]{false, true}) cases.add(new Case(run ? "tornado-foge-correndo" : "tornado-parado", 700) {
            double high;
            float low = 20;
            final double[] at = SmpRemakeWorld.tornado(i.x(), i.z(), (int) i.radius(), 2620);
            Vec3 place(ServerLevel l) { return ground(l, at[0], at[1]); }
            void begin(ServerLevel l, ServerPlayer p) {
                ((net.minecraft.world.level.storage.ServerLevelData) l.getLevelData()).setGameTime(2440);
                if (run) wear(p, Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET);
            }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                var w = SmpRemakeWorld.tornado(i.x(), i.z(), (int) i.radius(), l.getGameTime());
                if (t % 20 == 0) log("  tornado a {} força {}", f(Math.hypot(p.getX() - w[0], p.getZ() - w[1])), f(w[2]));
                if (run) { face(p.position(), 2 * p.getX() - w[0], 2 * p.getZ() - w[1]); forward = sprint = true; }
                high = Math.max(high, p.getY() - start.y);
                low = Math.min(low, p.getHealth());
                return deaths > 0 ? "FALHOU matou sem chance; subiu " + f(high) + " blocos" : null;
            }
            String timeout(ServerPlayer p) { return (high > 6 || run ? "OK" : "FALHOU") + " sobreviveu; subiu " + f(high) + " blocos, vida mínima " + f(low); }
        });
    }

    private static Vec3 slope(ServerLevel l, NaturalIslands.Island i, int low, int high) {
        for (double a = 1; a < 7; a += .21) for (int d = 30; d < 430; d += 3) {
            int x = i.x() + (int) (d * Math.cos(a)), z = i.z() + (int) (d * Math.sin(a));
            int h = gen.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, l, l.getChunkSource().randomState());
            if (h < low || h > high) continue;
            var g = ground(l, x, z);
            if (g.y < low || g.y > high || Math.abs(ground(l, x + 2, z).y - g.y) > 2 || !l.canSeeSky(BlockPos.containing(g).above())) continue;
            if (BlockPos.betweenClosedStream(BlockPos.containing(g).offset(-8, -3, -8), BlockPos.containing(g).offset(8, 3, 8)).anyMatch(q -> l.getBlockState(q).is(Blocks.CAMPFIRE))) continue;
            return g;
        }
        throw new IllegalStateException("sem encosta entre " + low + " e " + high);
    }

    private static void climb(int kinds) {
        var i = island("ilha_da_escalada");
        for (int kind = 0; kind < kinds; kind++) {
            int k = kind;
            cases.add(new Case(new String[]{"escalada-frio-sem-roupa", "escalada-couro", "escalada-fogueira", "escalada-pico"}[k], k < 2 ? 420 : 200) {
                int frozen;
                double moved;
                Vec3 place(ServerLevel l) { return k == 3 ? slope(l, i, 360, 440) : slope(l, i, 185, 250); }
                void begin(ServerLevel l, ServerPlayer p) {
                    if (k == 1 || k == 3) wear(p, Items.LEATHER_BOOTS);
                    if (k == 2) l.setBlockAndUpdate(BlockPos.containing(start).offset(2, 0, 0), Blocks.CAMPFIRE.defaultBlockState());
                    for (var m : l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(70))) m.discard();
                    // A avalanche volta a cada 900 ticks; começa a cena 150 antes dela.
                    long now = l.getGameTime();
                    ((net.minecraft.world.level.storage.ServerLevelData) l.getLevelData()).setGameTime(now + Math.floorMod(750 - now - p.getId() * 37L, 900L));
                }
                String tick(ServerLevel l, ServerPlayer p, int t) {
                    frozen = Math.max(frozen, p.getTicksFrozen());
                    if (deaths == 0) moved = Math.max(moved, p.position().distanceTo(start));
                    if (deaths > 0) return "FALHOU morreu em " + t / 20 + " s; avalanche moveu " + f(moved);
                    return null;
                }
                String timeout(ServerPlayer p) {
                    String info = " gelo máx " + frozen + ", deslocou " + f(moved) + ", vida " + f(p.getHealth()) + ", efeitos " + effects(p);
                    boolean ok = switch (k) {
                        case 0 -> SOURCES.containsKey("freeze") && moved > 3;
                        case 1 -> moved > 3 && p.getHealth() > 8;
                        case 2 -> frozen < 140;
                        default -> effects(p).contains("mining_fatigue");
                    };
                    return (ok ? "OK" : "FALHOU") + info;
                }
            });
        }
    }

    private static List<String> effects(ServerPlayer p) {
        return p.getActiveEffects().stream().map(e -> e.getEffect().unwrapKey().orElseThrow().location().getPath()).sorted().toList();
    }

    private static void jungle() {
        var i = island("selva_exotica");
        cases.add(new Case("selva-doencas", 700) {
            final HashSet<String> got = new HashSet<>();
            Vec3 place(ServerLevel l) { return ground(l, i.x() + 60, i.z() + 60); }
            void begin(ServerLevel l, ServerPlayer p) {
                for (String s : new String[]{"minecraft:spider", "minecraft:husk", "minecraft:hoglin", "alexsmobs:crocodile"}) {
                    var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(s)).orElse(null);
                    if (type != null && type.spawn(l, p.blockPosition().offset(2, 1, 0), MobSpawnType.COMMAND) instanceof Mob m) m.setTarget(p);
                }
            }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (t % 5 == 0) {
                    p.setHealth(20);
                    for (var m : l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20))) m.setTarget(p);
                }
                got.addAll(effects(p));
                return got.size() >= 3 ? timeout(p) : null;
            }
            String timeout(ServerPlayer p) { return (got.isEmpty() ? "FALHOU" : "OK") + " doenças " + new java.util.TreeSet<>(got); }
        });
    }

    private static void far(String only) {
        var i = island("far_islands");
        if (!only.equals("|11|")) cases.add(new Case("far-cais-ate-placa-1", 40) {
            Vec3 place(ServerLevel l) { return ground(l, i.x() - SmpFarLands.R + 10, i.z()); }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (t < 20) return null;
                double r = walk(l, p.blockPosition(), SmpFarLands.pad(i, 0).above());
                return (r < 3 ? "OK" : "FALHOU") + " a pé chega a " + f(r) + " blocos da placa";
            }
        });
        for (int n = 0; n < SmpFarLands.PADS; n++) {
            int k = n;
            if (!only.isEmpty() && !only.contains("|" + n + "|")) continue;
            cases.add(new Case("far-placa-" + (k + 1), k == SmpFarLands.PADS - 1 ? 500 : 200) {
                int landed;
                Vec3 place(ServerLevel l) { return Vec3.atBottomCenterOf(SmpFarLands.pad(i, k).offset(-4, 1, 0)); }
                void begin(ServerLevel l, ServerPlayer p) { face(start, start.x + 9, start.z); forward = true; }
                String tick(ServerLevel l, ServerPlayer p, int t) {
                    var to = SmpFarLands.landing(i, k);
                    if (landed == 0) {
                        if (p.position().distanceTo(Vec3.atBottomCenterOf(to)) < 5) { landed = t; forward = false; }
                        return null;
                    }
                    if (t < landed + 40) return null;
                    if (k < SmpFarLands.PADS - 1 && (deaths > 0 || damage > 0) || t == landed + 40 && !p.onGround()) return "FALHOU queda ruim: chão=" + p.onGround() + " dano=" + f(damage) + " y=" + f(p.getY()) + " esperado " + to.getY();
                    if (k == SmpFarLands.PADS - 1) return boss(l, p, t);
                    double r = walk(l, p.blockPosition(), SmpFarLands.pad(i, k + 1).above());
                    return (r < 3 ? "OK" : "FALHOU") + " caminho até a próxima placa: " + f(r);
                }
                String timeout(ServerPlayer p) { return "FALHOU a placa não levou; está em " + p.blockPosition().toShortString(); }
            });
        }
    }

    private static String boss(ServerLevel l, ServerPlayer p, int t) {
        var box = p.getBoundingBox().inflate(90);
        var found = l.getEntitiesOfClass(LivingEntity.class, box, e -> e.getTags().contains(SmpAngelPieces.TAG_BOSS_RUINA));
        // O chunk dele termina de carregar depois da chegada; espera também ele perceber o jogador.
        if (found.size() > 1 || t > 460) return "FALHOU chefes na arena: " + found.size() + found.stream().map(e -> " alvo=" + (((Mob) e).getTarget() == p)).toList();
        if (found.isEmpty() || ((Mob) found.getFirst()).getTarget() != p) return null;
        var b = found.getFirst();
        String who = BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()) + " vida " + f(b.getMaxHealth()) + " no chão=" + b.onGround();
        b.die(l.damageSources().playerAttack(p));
        boolean wing = !l.getEntitiesOfClass(ItemEntity.class, box, e -> BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).getPath().equals("asa_da_ruina")).isEmpty();
        return (wing ? "OK" : "FALHOU sem asa") + " chefe " + who + ", soltou a asa=" + wing;
    }

    private static void gold() {
        var i = island("cidade_de_ouro");
        for (boolean best : new boolean[]{false, true}) cases.add(new Case(best ? "ouro-guardas-contra-netherite" : "ouro-guardas-contra-ferro", 700) {
            int guards, first;
            Vec3 place(ServerLevel l) { return ground(l, i.x() + (best ? -1 : 1) * 338, i.z()); }
            void begin(ServerLevel l, ServerPlayer p) {
                if (best) wear(p, Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET);
                else wear(p, Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET);
            }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                if (deaths == 0) guards = Math.max(guards, l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(60), e -> e.getTags().contains("tpirateswg_guarda_ouro")).size());
                if (first == 0 && damage > 0) first = t;
                return deaths > 0 ? (guards >= 5 ? "OK " : "FALHOU ") + guards + " guardas; primeiro golpe " + f(first / 20.) + " s, morte " + f(t / 20.) + " s" : null;
            }
            String timeout(ServerPlayer p) { return (damage > 10 ? "INFO" : "FALHOU") + " sobreviveu 35 s; " + guards + " guardas, primeiro golpe " + f(first / 20.) + " s"; }
        });
    }

    private static void halloween() {
        var i = island("ilha_halloween");
        cases.add(new Case("halloween-sons", 1200) {
            Vec3 place(ServerLevel l) { return ground(l, i.x() + 24, i.z() + 60); }
            String tick(ServerLevel l, ServerPlayer p, int t) { return timeout(p).startsWith("OK") ? timeout(p) : null; }
            String timeout(ServerPlayer p) {
                int n = SOUNDS.values().stream().mapToInt(v -> v).sum();
                return (n >= 4 && SOUNDS.size() >= 3 ? "OK " : "FALHOU ") + n + " sons em " + ticks / 20 + " s: " + SOUNDS;
            }
        });
    }

    private static void clock() {
        var i = island("ilha_do_relogio");
        cases.add(new Case("relogio-hora-e-log-pose", 1400) {
            long duration;
            Vec3 place(ServerLevel l) { return ground(l, i.x() + 60, i.z() + 60); }
            void begin(ServerLevel l, ServerPlayer p) { BuiltInRegistries.ITEM.stream().filter(x -> x instanceof LoguePoseItem).forEach(x -> p.getInventory().add(new ItemStack(x))); }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                for (var s : p.getInventory().items) {
                    var d = s.get(DataComponents.CUSTOM_DATA);
                    if (d != null && d.contains("RechargeDuration")) duration = Math.max(duration, d.copyTag().getLong("RechargeDuration"));
                }
                return timeout(p).startsWith("OK") ? timeout(p) : null;
            }
            String timeout(ServerPlayer p) {
                boolean ok = timeJumps >= 3 && duration >= 36000;
                return (ok ? "OK" : "FALHOU") + " saltos de hora em " + ticks / 20 + " s: " + timeJumps + "; gravação do log pose " + duration / 1200 + " min (normal 10 a 40)";
            }
        });
    }

    private static void polar() {
        int edge = gen.naturalBiomes().chart().atlas.polarStart();
        for (boolean pole : new boolean[]{true, false}) cases.add(new Case(pole ? "polo-dia-rapido-e-zumbi" : "polo-comparacao-fora-dele", 200) {
            Mob zombie;
            boolean burned, hunted;
            Vec3 place(ServerLevel l) {
                var i = pole ? gen.naturalBiomes().chart().sites().filter(s -> Math.abs(s.island().z()) > edge + 500 && Math.abs(s.island().x()) < 47000 && Math.abs(s.island().z()) < 47000
                        && !s.definition().id().matches("far_islands|ilha_dos_olhos|ilha_fantasma")).findFirst().orElseThrow().island() : island("ilha_do_relogio");
                for (int d = 0; d < 300; d += 12) {
                    var g = ground(l, i.x() + d, i.z() + 30);
                    if (g.y > 63 && l.canSeeSky(BlockPos.containing(g)) && l.canSeeSky(BlockPos.containing(g).offset(4, 1, 0))) return g;
                }
                throw new IllegalStateException("sem lugar aberto");
            }
            void begin(ServerLevel l, ServerPlayer p) {
                zombie = EntityType.ZOMBIE.spawn(l, BlockPos.containing(ground(l, start.x + 4, start.z)), MobSpawnType.COMMAND);
                zombie.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                zombie.setBaby(false);
            }
            String tick(ServerLevel l, ServerPlayer p, int t) {
                p.setHealth(20);
                burned |= zombie.isOnFire();
                hunted |= zombie.getTarget() == p;
                return null;
            }
            String timeout(ServerPlayer p) {
                double rate = Mth.positiveModulo(clientTime - firstTime, 24000) / (double) Math.max(1, timeSamples);
                return ((pole ? !burned && hunted && rate > 1.6 : burned) ? "OK" : "FALHOU") + " zumbi queimou=" + burned + " atacou=" + hunted + " velocidade do dia=" + f(rate) + "x";
            }
        });
    }
}
