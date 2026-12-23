package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Motivo de cada ilha: um desafio jogavel por ilha unica e um guardiao nas repetiveis que escondem tesouro.
 * Vencer revela onde o tesouro daquela ilha esta enterrado. Textos e metas em tools/conteudo/unicas_*.txt.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpPurpose {
    record Trial(String motivo, String tipo, List<String> alvos, int n, String nome, String reliquia) {}
    private record File(Map<String, Trial> ilhas, Map<String, List<String>> campeoes) {}
    private record Here(NaturalChunkGenerator generator, NaturalIslands.Island island, SmpAtlas.Definition def, Trial trial, String key) {}
    private static final File DATA = new Gson().fromJson(SmpGrades.read("island_purpose"), new TypeToken<File>() {}.getType());
    static final String CHAMPION = "tpirateswg_campeao";
    private static final int CHAMPION_REST = 12000;

    static final class Log extends SavedData {
        private static final Factory<Log> FACTORY = new Factory<>(Log::new, Log::load);
        private final Map<UUID, CompoundTag> players = new HashMap<>();
        private final Map<String, Long> rest = new HashMap<>();

        static Log get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_smp_desafios"); }

        private static Log load(CompoundTag tag, HolderLookup.Provider registries) {
            var log = new Log();
            for (var key : tag.getAllKeys()) log.players.put(UUID.fromString(key), tag.getCompound(key));
            return log;
        }

        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            players.forEach((id, entry) -> tag.put(id.toString(), entry.copy()));
            return tag;
        }

        int value(UUID player, String island) { return players.getOrDefault(player, new CompoundTag()).getInt(island); }

        void set(UUID player, String island, int value) {
            players.computeIfAbsent(player, id -> new CompoundTag()).putInt(island, value);
            setDirty();
        }

        boolean done(UUID player, String island) { return value(player, island) < 0; }
    }

    private SmpPurpose() {}

    private static final java.util.Map<String, Trial> READY = new java.util.concurrent.ConcurrentHashMap<>();

    static Trial trial(String id) {
        var t = DATA.ilhas.get(id);
        return t == null ? null : READY.computeIfAbsent(id, k -> possible(t));
    }

    private static boolean mob(String id) { return BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id)); }

    /** Sem o mod do alvo instalado, o desafio vira caca a monstros em vez de ficar impossivel. */
    private static Trial possible(Trial t) {
        if (t.alvos == null || t.alvos.isEmpty() || t.alvos.contains("monstros")) return t;
        boolean ok = switch (t.tipo) {
            case "caca", "cria", "elite" -> t.alvos.stream().anyMatch(SmpPurpose::mob);
            case "minera" -> t.alvos.stream().anyMatch(b -> BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(b)));
            case "coleta" -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(t.alvos.getFirst()));
            default -> true;
        };
        return ok ? t : new Trial(t.motivo, "caca", List.of("monstros"), 15, t.nome, t.reliquia);
    }

    private static Trial trial(SmpAtlas.Chart chart, NaturalIslands.Island island, SmpAtlas.Definition def) {
        if (!def.repeatable()) return trial(def.id());
        var pool = DATA.campeoes.getOrDefault(def.sea(), List.of()).stream().filter(SmpPurpose::mob).toList();
        if (pool.isEmpty() || !SmpTreasures.holds(chart, island)) return null;
        String champion = pool.get((int) Math.floorMod(island.salt() >>> 7, (long) pool.size()));
        return new Trial("Alguém escondeu um tesouro aqui e deixou um guardião no lugar do mapa.", "elite", List.of(champion), 1, "Guardião de " + def.name(), null);
    }

    private static Here at(ServerLevel level, BlockPos pos) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return null;
        var source = g.naturalBiomes();
        var chart = source.chart();
        if (chart == null || !chart.atlas.islets()) return null;
        SmpAtlas.Definition def;
        NaturalIslands.Island island;
        if (chart.atlas.realm(pos.getX()) == SmpAtlas.HELL) {
            def = chart.hellRingDef(chart.regionAt(pos.getX(), pos.getZ()));
            if (def == null) return null;
            var site = chart.findSite(def.id());
            if (site == null) return null;
            island = site.island();
        } else {
            island = source.layout().cellAt(pos.getX(), pos.getZ());
            def = chart.definition(island);
            if (def == null || island.interior(pos.getX(), pos.getZ()) < -120) return null;
        }
        var trial = trial(chart, island, def);
        return trial == null ? null : new Here(g, island, def, trial, def.repeatable() ? island.cellX() + "," + island.cellZ() : def.id());
    }

    private static boolean matches(Trial trial, LivingEntity mob) {
        if (trial.alvos == null) return false;
        if (trial.alvos.contains("monstros")) return mob instanceof Enemy;
        return trial.alvos.contains(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString());
    }

    @SubscribeEvent static void landed(SmpIslandDiscoveredEvent event) {
        var player = (ServerPlayer) event.getEntity();
        var here = at(player.serverLevel(), player.blockPosition());
        if (here == null) return;
        player.sendSystemMessage(Component.literal(here.trial.motivo).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        player.sendSystemMessage(Component.literal("Desafio: ").withStyle(ChatFormatting.YELLOW).append(goal(here.trial).withStyle(ChatFormatting.WHITE)));
    }

    /** O que fazer, em uma frase. */
    static MutableComponent goal(Trial t) {
        return switch (t.tipo) {
            case "caca" -> t.alvos.contains("monstros") ? Component.literal("vença " + t.n + " monstros nesta ilha")
                    : Component.literal("vença " + t.n + ": ").append(names(t, true));
            case "elite" -> Component.literal("encontre e vença " + t.nome);
            case "cria" -> Component.literal("faça nascer " + t.n + (t.n > 1 ? " filhotes: " : " filhote: ")).append(names(t, true));
            case "minera" -> Component.literal("minere " + t.n + " blocos: ").append(names(t, false));
            case "coleta" -> Component.literal("reúna na ilha " + t.n + "× ").append(names(t, false));
            case "pesca" -> Component.literal("pesque " + t.n + " vezes na costa");
            case "mergulho" -> Component.literal("passe " + t.n + " segundos debaixo d'água");
            case "topo" -> Component.literal("suba até a altura " + t.n);
            case "fundo" -> Component.literal("desça até a profundidade " + t.n);
            case "rota" -> Component.literal("percorra " + t.n + " cantos diferentes da ilha");
            case "noite" -> Component.literal("fique acordado na ilha durante uma noite inteira");
            default -> Component.literal(t.tipo);
        };
    }

    private static MutableComponent names(Trial t, boolean mobs) {
        var out = Component.empty();
        var seen = new java.util.LinkedHashSet<String>();
        for (var a : t.alvos) {
            var id = ResourceLocation.parse(a);
            if (mobs) BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresent(e -> seen.add(e.getDescriptionId()));
            else BuiltInRegistries.ITEM.getOptional(id).filter(i -> !id.getPath().startsWith("deepslate_")).ifPresent(i -> seen.add(i.getDescriptionId()));
        }
        int n = 0;
        for (var key : seen) out.append(n++ == 0 ? "" : ", ").append(Component.translatable(key));
        return out;
    }

    static int goalCount(Trial t) {
        return switch (t.tipo) {
            case "topo", "fundo" -> 1;
            case "noite" -> 330;
            default -> Math.max(1, t.n);
        };
    }

    private static void advance(ServerPlayer player, Here here, int value) {
        var log = Log.get(player.serverLevel());
        int before = log.value(player.getUUID(), here.key), goal = goalCount(here.trial);
        if (before < 0 || value <= before) return;
        if (value < goal) {
            log.set(player.getUUID(), here.key, value);
            boolean slow = here.trial.tipo.equals("noite") || here.trial.tipo.equals("mergulho");
            if (!slow || value % 30 == 0)
                player.displayClientMessage(Component.literal("Desafio: " + value + "/" + goal).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        log.set(player.getUUID(), here.key, -1);
        player.sendSystemMessage(Component.literal("Desafio de " + here.def.name() + " vencido.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        var spot = SmpTreasures.spot(here.generator.naturalBiomes(), here.island);
        if (spot != null) player.sendSystemMessage(Component.literal("O tesouro perdido desta ilha está enterrado "
                + SmpTreasures.clue(here.island, spot) + ". Perto dele, o chão soa oco.").withStyle(ChatFormatting.YELLOW));
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, .8f, .8f);
        player.giveExperiencePoints(30 + (int) (40 * here.generator.naturalBiomes().chart().grade(player.getBlockX(), player.getBlockZ())));
    }

    private static void step(ServerPlayer player, Here here) {
        var log = Log.get(player.serverLevel());
        if (!log.done(player.getUUID(), here.key)) advance(player, here, log.value(player.getUUID(), here.key) + 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void killed(LivingDeathEvent event) {
        var mob = event.getEntity();
        if (!(mob.level() instanceof ServerLevel level) || mob instanceof ServerPlayer) return;
        if (mob.getTags().contains(CHAMPION)) {
            var here = at(level, mob.blockPosition());
            if (here == null || !here.trial.tipo.equals("elite")) return;
            // Vale para a tripulacao que lutou junto.
            for (var player : level.getEntitiesOfClass(ServerPlayer.class, mob.getBoundingBox().inflate(48), p -> !p.isSpectator())) step(player, here);
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        var here = at(level, mob.blockPosition());
        if (here != null && here.trial.tipo.equals("caca") && matches(here.trial, mob)) step(player, here);
    }

    @SubscribeEvent static void born(BabyEntitySpawnEvent event) {
        if (!(event.getCausedByPlayer() instanceof ServerPlayer player) || event.getChild() == null) return;
        var here = at(player.serverLevel(), event.getParentA().blockPosition());
        if (here != null && here.trial.tipo.equals("cria") && matches(here.trial, event.getParentA())) step(player, here);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void mined(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) return;
        var here = at(player.serverLevel(), event.getPos());
        if (here != null && here.trial.tipo.equals("minera")
                && here.trial.alvos.contains(BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).toString())) step(player, here);
    }

    @SubscribeEvent static void fished(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var here = at(player.serverLevel(), player.blockPosition());
        if (here != null && here.trial.tipo.equals("pesca")) step(player, here);
    }

    @SubscribeEvent static void walk(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 7 || player.isSpectator() || !player.isAlive()) return;
        var level = player.serverLevel();
        var here = at(level, player.blockPosition());
        if (here == null) return;
        var log = Log.get(level);
        boolean done = log.done(player.getUUID(), here.key);
        if (done) { hollow(player, here); return; }
        var t = here.trial;
        switch (t.tipo) {
            case "topo" -> { if (player.onGround() && player.getY() >= t.n) advance(player, here, 1); }
            case "fundo" -> { if (player.getY() <= t.n && player.getY() > t.n - 60 && here.island.interior(player.getBlockX(), player.getBlockZ()) > 0) advance(player, here, 1); }
            case "mergulho" -> { if (player.isUnderWater()) step(player, here); }
            case "noite" -> {
                long time = Math.floorMod(level.getDayTime(), 24000L);
                if (time > 13000 && time < 23500 && !player.isSleeping()) step(player, here);
            }
            case "coleta" -> {
                var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(t.alvos.getFirst())).orElse(null);
                if (item != null) advance(player, here, Math.min(t.n, player.getInventory().countItem(item)));
            }
            case "rota" -> route(player, here, log);
            case "elite" -> summon(player, here, log);
            default -> { }
        }
    }


    /** Oito setores em volta do centro. Vale pisar em cada um longe do miolo. */
    private static void route(ServerPlayer player, Here here, Log log) {
        if (!player.onGround() || player.isInWater()) return;
        double dx = player.getX() - here.island.x(), dz = player.getZ() - here.island.z();
        if (Math.hypot(dx, dz) < here.island.radius() * .22) return;
        int sector = Math.floorMod((int) Math.floor(Math.atan2(dz, dx) / (Math.PI / 4)), 8);
        String mask = here.key + "#";
        int seen = log.value(player.getUUID(), mask);
        if ((seen & 1 << sector) != 0) return;
        log.set(player.getUUID(), mask, seen | 1 << sector);
        advance(player, here, Integer.bitCount(seen | 1 << sector));
    }

    private static void summon(ServerPlayer player, Here here, Log log) {
        var level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL || !player.onGround() || player.isCreative() && !QA) return;
        double inland = here.island.interior(player.getBlockX(), player.getBlockZ());
        if (inland < Math.min(60, here.island.radius() * .3)) return;
        long now = level.getGameTime();
        if (log.rest.getOrDefault(here.key, Long.MIN_VALUE / 2) + CHAMPION_REST > now) return;
        if (!level.getEntitiesOfClass(Mob.class, new AABB(player.blockPosition()).inflate(120), m -> m.getTags().contains(CHAMPION)).isEmpty()) return;
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(here.trial.alvos.getFirst())).orElse(null);
        if (type == null) return;
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = level.random.nextDouble() * Math.TAU, far = 22 + level.random.nextInt(16);
            int x = (int) (player.getX() + far * Math.cos(angle)), z = (int) (player.getZ() + far * Math.sin(angle));
            if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
            var feet = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(feet.getY() - player.getY()) > 14 || !level.getFluidState(feet.below()).isEmpty()
                    || !level.noCollision(type.getDimensions().makeBoundingBox(x + .5, feet.getY() + .1, z + .5))) continue;
            if (!(type.spawn(level, feet, MobSpawnType.EVENT) instanceof Mob mob)) continue;
            mob.addTag(CHAMPION);
            mob.setCustomName(Component.literal(here.trial.nome).withStyle(ChatFormatting.GOLD));
            mob.setPersistenceRequired();
            var health = mob.getAttribute(Attributes.MAX_HEALTH);
            // Chefe de verdade ja tem vida propria; so o comum precisa parecer campeao.
            if (health != null && health.getBaseValue() < 80) {
                health.setBaseValue(Math.min(120, health.getBaseValue() * (1.6 + .2 * here.generator.naturalBiomes().chart().grade(x, z))));
                mob.setHealth(mob.getMaxHealth());
            }
            log.rest.put(here.key, now);
            level.playSound(null, feet, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 3f, .8f);
            player.displayClientMessage(Component.literal(here.trial.nome + " está por perto").withStyle(ChatFormatting.RED), true);
            return;
        }
    }

    static final boolean QA = !System.getProperty("tpirateswg.islandsQa", "").isEmpty();

    /** Com o desafio vencido, o chao denuncia o bau a poucos passos. */
    private static void hollow(ServerPlayer player, Here here) {
        var spot = SmpTreasures.spot(here.generator.naturalBiomes(), here.island);
        if (spot == null || Math.abs(player.chunkPosition().x - spot.x) > 1 || Math.abs(player.chunkPosition().z - spot.z) > 1) return;
        var chunk = player.serverLevel().getChunkSource().getChunkNow(spot.x, spot.z);
        var chest = chunk == null ? null : SmpTreasures.find(chunk);
        if (chest == null || !(chunk.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) || box.getLootTable() == null
                || player.blockPosition().distManhattan(chest) > 18) return;
        var level = player.serverLevel();
        int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR, chest.getX(), chest.getZ());
        level.sendParticles(player, ParticleTypes.WAX_ON, true, chest.getX() + .5, top + .3, chest.getZ() + .5, 5, .3, .1, .3, 0);
        level.playSound(null, chest, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.BLOCKS, 1.2f, .6f);
    }

    /** Pagina do diario sobre a ilha onde o jogador esta. */
    static List<Component> pages(ServerPlayer player, NaturalChunkGenerator generator, NaturalIslands.Island island) {
        var out = new ArrayList<Component>();
        var chart = generator.naturalBiomes().chart();
        var def = chart.definition(island);
        if (def == null || !chart.atlas.islets()) return out;
        var trial = trial(chart, island, def);
        if (trial == null) return out;
        var log = Log.get(player.serverLevel());
        String key = def.repeatable() ? island.cellX() + "," + island.cellZ() : def.id();
        boolean done = log.done(player.getUUID(), key);
        var page = Component.empty().append(Component.literal("Por que vir aqui").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
                .append("\n\n" + trial.motivo + "\n\n").append(Component.literal("Desafio: ").withStyle(ChatFormatting.BOLD)).append(goal(trial));
        if (!done && !trial.tipo.equals("elite") && goalCount(trial) > 1)
            page.append("\n" + log.value(player.getUUID(), key) + " de " + goalCount(trial));
        out.add(page);
        if (done) {
            var spot = SmpTreasures.spot(generator.naturalBiomes(), island);
            out.add(Component.empty().append(Component.literal("Tesouro perdido").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
                    .append(spot == null ? "\n\nEsta ilha não guarda nenhum." : "\n\nEnterrado " + SmpTreasures.clue(island, spot) + ". Perto dele, o chão soa oco."));
        }
        return out;
    }

    /** O Inferno agora tem lugar no mapa. Um portal na primeira hora entregaria netherita sem viagem. */
    @SubscribeEvent static void portal(BlockEvent.PortalSpawnEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g
                && g.naturalBiomes().chart() != null && g.naturalBiomes().chart().atlas.islets()) {
            event.setCanceled(true);
            LogUtils.getLogger().info("SMP nether portal refused at {}", event.getPos());
        }
    }
}
