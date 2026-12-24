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
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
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
 * A missao comeca escondida e aparece ao conversar, entrar numa construcao ou por um acontecimento. Textos e metas em tools/conteudo/unicas_*.txt.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpPurpose {
    record Trial(String motivo, String tipo, List<String> alvos, int n, String nome, String reliquia) {}
    private record File(Map<String, Trial> ilhas, Map<String, List<String>> campeoes) {}
    private record Here(NaturalChunkGenerator generator, NaturalIslands.Island island, SmpAtlas.Definition def, Trial trial, String key) {}
    private static final File DATA = new Gson().fromJson(SmpGrades.read("island_purpose"), new TypeToken<File>() {}.getType());
    /** Chefes que guardam as ilhas deste mar, so os que existem no pacote. */
    static List<String> champions(String sea) { return DATA.campeoes.getOrDefault(sea, List.of()).stream().filter(SmpPurpose::mob).toList(); }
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

        /** Quem ja tinha progresso no sistema antigo continua com a missao em maos. */
        boolean found(UUID player, String island) { return value(player, island) != 0 || value(player, island + "?") != 0; }

        void find(UUID player, String island) { set(player, island + "?", 1); }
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

    /** Como a pessoa achou a missao. */
    enum How { CONVERSA, LUGAR, ACASO }

    /** O pedido desta ilha para esta pessoa. */
    enum State { NENHUMA, ESCONDIDA, ATIVA, FEITA }

    record Quest(String island, String name, Trial trial, State state, int value, int goal, List<ItemStack> reward) {}

    private static Quest quest(ServerPlayer player, Here here) {
        var log = Log.get(player.serverLevel());
        int value = log.value(player.getUUID(), here.key);
        var state = value < 0 ? State.FEITA : log.found(player.getUUID(), here.key) ? State.ATIVA : State.ESCONDIDA;
        return new Quest(here.key, here.def.name(), here.trial, state, Math.max(0, value), goalCount(here.trial), reward(here));
    }

    /** Missao da ilha onde a pessoa esta. Serve ao mostrador de missoes que ainda vem. */
    static Quest quest(ServerPlayer player) {
        var here = at(player.serverLevel(), player.blockPosition());
        return here == null ? null : quest(player, here);
    }

    private static final String[][] PRIZES = {
            {"minecraft:golden_carrot*12", "minecraft:spyglass", "minecraft:saddle", "minecraft:ender_pearl*4", "minecraft:name_tag*2", "minecraft:experience_bottle*8", "minecraft:lead*4"},
            {"minecraft:golden_apple*2", "minecraft:diamond*2", "minecraft:experience_bottle*16", "minecraft:ender_pearl*8", "minecraft:nautilus_shell*2", "minecraft:diamond_horse_armor"},
            {"minecraft:diamond*4", "minecraft:golden_apple*4", "minecraft:heart_of_the_sea", "minecraft:trident", "minecraft:nautilus_shell*5", "tpirateswg:fragmento_estelar"},
            {"minecraft:diamond*7", "minecraft:totem_of_undying", "minecraft:netherite_scrap", "tpirateswg:fragmento_estelar*2", "minecraft:shulker_shell"},
            {"minecraft:netherite_scrap*3", "minecraft:enchanted_golden_apple", "minecraft:totem_of_undying*2", "minecraft:shulker_shell*3", "tpirateswg:fragmento_estelar*3"}};

    /** Mais longe, melhor paga. Sempre a mesma para a mesma ilha, porque ela e anunciada junto do pedido. */
    private static List<ItemStack> reward(Here here) {
        double grade = here.generator.naturalBiomes().chart().grade(here.island.x(), here.island.z());
        var pool = PRIZES[Math.clamp((int) (grade / 2), 0, PRIZES.length - 1)];
        long salt = SmpClimate.mix(here.island.salt() ^ here.key.hashCode());
        var out = new ArrayList<ItemStack>();
        out.add(FbMoney.of(Math.clamp((int) Math.round(1.5 + grade * .85) * 1000, 1500, FbMoney.WAD)));
        var pick = pool[(int) Math.floorMod(salt, (long) pool.length)].split("\\*");
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(pick[0])).ifPresent(i -> out.add(new ItemStack(i, pick.length > 1 ? Integer.parseInt(pick[1]) : 1)));
        return out;
    }

    /** A missao so existe depois de achada: numa conversa, dentro de uma construcao ou por algo que aconteceu. */
    private static void reveal(ServerPlayer player, Here here, How how) {
        var log = Log.get(player.serverLevel());
        if (log.done(player.getUUID(), here.key) || log.found(player.getUUID(), here.key)) return;
        log.find(player.getUUID(), here.key);
        var q = quest(player, here);
        SmpQuests.send(player, SmpQuests.Phase.INICIO, q, SmpQuests.intro(here.trial.tipo, how));
        NeoForge.EVENT_BUS.post(new SmpQuestEvent(player, here.key, SmpQuestEvent.Stage.STARTED));
        if (here.trial.tipo.equals("coleta")) gather(player, here);
    }

    /** Alguem da ilha contou. */
    static void tell(ServerPlayer player) {
        var here = at(player.serverLevel(), player.blockPosition());
        if (here != null) reveal(player, here, How.CONVERSA);
    }

    private static void gather(ServerPlayer player, Here here) {
        var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(here.trial.alvos.getFirst())).orElse(null);
        if (item != null) advance(player, here, Math.min(here.trial.n, player.getInventory().countItem(item)));
    }

    /** Dentro ou encostado em algo construido? Conta blocos de obra em volta, o que vale para qualquer mod. */
    private static boolean built(ServerPlayer player) {
        var level = player.serverLevel();
        var pos = new BlockPos.MutableBlockPos();
        int n = 0;
        boolean roof = false;
        for (int x = -4; x <= 4; x += 1) for (int z = -4; z <= 4; z += 1) for (int y = -1; y <= 5; y++) {
            pos.set(player.getBlockX() + x, player.getBlockY() + y, player.getBlockZ() + z);
            var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) continue;
            var state = chunk.getBlockState(pos);
            if (state.isAir()) continue;
            if (state.is(BlockTags.PLANKS) || state.is(BlockTags.STAIRS) || state.is(BlockTags.SLABS) || state.is(BlockTags.WALLS) || state.is(BlockTags.STONE_BRICKS)
                    || state.is(BlockTags.FENCES) || state.is(BlockTags.DOORS) || state.is(BlockTags.TRAPDOORS) || state.is(BlockTags.WOOL) || state.is(Tags.Blocks.CHESTS) || state.is(BlockTags.BEDS)) {
                n++;
                roof |= y >= 2 && Math.abs(x) < 2 && Math.abs(z) < 2;
            }
        }
        return n >= 26 && roof || n >= 60;
    }

    /** O que fazer, em uma frase. */
    static MutableComponent goal(Trial t) {
        return switch (t.tipo) {
            case "caca" -> t.alvos.contains("monstros") ? Component.literal("Vença " + t.n + " monstros nesta ilha")
                    : Component.literal("Vença " + t.n + (t.alvos.size() > 1 ? " entre " : " × ")).append(names(t, true));
            case "elite" -> Component.literal("Encontre e vença " + t.nome);
            case "cria" -> Component.literal("Faça nascer " + t.n + (t.n > 1 ? " filhotes de " : " filhote de ")).append(names(t, true));
            case "minera" -> Component.literal("Minere " + t.n + " blocos de ").append(names(t, false));
            case "coleta" -> Component.literal("Reúna na ilha " + t.n + "× ").append(names(t, false));
            case "pesca" -> Component.literal("Pesque " + t.n + " vezes na costa");
            case "mergulho" -> Component.literal("Passe " + t.n + " segundos debaixo d'água");
            case "topo" -> Component.literal("Suba até a altura " + t.n);
            case "fundo" -> Component.literal("Desça até a profundidade " + t.n);
            case "rota" -> Component.literal("Percorra " + t.n + " cantos diferentes da ilha");
            case "noite" -> Component.literal("Fique de vigia na ilha durante uma noite inteira");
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
        for (var key : seen) out.append(n++ == 0 ? "" : n == seen.size() ? " ou " : ", ").append(Component.translatable(key));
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
        // Autor 24/12: o desafio vem de alguem. So se revela sozinho quando ele mesmo leva a um segredo da ilha.
        if (!log.found(player.getUUID(), here.key)) { if (!secret(here.trial)) return; reveal(player, here, How.ACASO); }
        if (value < goal) {
            log.set(player.getUUID(), here.key, value);
            boolean slow = here.trial.tipo.equals("noite");
            if (!slow || value % 10 == 0) SmpQuests.send(player, SmpQuests.Phase.AVANCO, quest(player, here), "");
            return;
        }
        log.set(player.getUUID(), here.key, goal);
        var q = quest(player, here);
        log.set(player.getUUID(), here.key, -1);
        SmpQuests.send(player, SmpQuests.Phase.FIM, q, "");
        // A paga entra quando a faixa a mostra na tela.
        player.getServer().tell(new net.minecraft.server.TickTask(player.getServer().getTickCount() + 34, () -> {
            for (var stack : q.reward()) if (FbMoney.loose(stack)) FbMoney.pay(player, FbMoney.value(stack), "Missão cumprida"); else player.getInventory().placeItemBackInInventory(stack.copy());
            player.giveExperiencePoints(30 + (int) (40 * here.generator.naturalBiomes().chart().grade(here.island.x(), here.island.z())));
        }));
        NeoForge.EVENT_BUS.post(new SmpQuestEvent(player, here.key, SmpQuestEvent.Stage.COMPLETED));
    }

    /** So para o QA. */
    static void qa(ServerPlayer player, int more) {
        var here = at(player.serverLevel(), player.blockPosition());
        if (here != null) advance(player, here, Log.get(player.serverLevel()).value(player.getUUID(), here.key) + more);
    }

    /** O que esta embaixo, dentro ou guardado por um campeao: descobrir faz parte da ilha. */
    private static boolean secret(Trial t) { return t.tipo.equals("elite") || t.tipo.equals("fundo") || t.tipo.equals("mergulho"); }

    private static void step(ServerPlayer player, Here here) {
        var log = Log.get(player.serverLevel());
        if (!log.done(player.getUUID(), here.key)) advance(player, here, log.value(player.getUUID(), here.key) + 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void killed(LivingDeathEvent event) {
        var mob = event.getEntity();
        if (!(mob.level() instanceof ServerLevel level) || mob instanceof ServerPlayer) return;
        if (mob.getTags().contains(CHAMPION)) {
            var here = at(level, mob.blockPosition());
            var shard = here == null ? null : FbItems.magnet(here.def.sea());
            if (shard != null) for (var player : level.getEntitiesOfClass(ServerPlayer.class, mob.getBoundingBox().inflate(48), p -> !p.isSpectator())) FbTheft.give(player, new net.minecraft.world.item.ItemStack(shard, 2));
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

    private static final Map<UUID, String> SHOWN = new HashMap<>();
    private static final Map<UUID, Integer> SEEN = new HashMap<>();

    @SubscribeEvent static void leave(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        SHOWN.remove(event.getEntity().getUUID());
        SEEN.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent static void walk(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 7 || player.isSpectator() || !player.isAlive() || FbPerson.of(player).jailed()) return;
        var level = player.serverLevel();
        var here = at(level, player.blockPosition());
        var id = player.getUUID();
        if (here == null) {
            if (SHOWN.remove(id) != null) { SmpQuests.clear(player); SEEN.remove(id); }
            return;
        }
        var log = Log.get(level);
        if (!here.key.equals(SHOWN.put(id, here.key))) {
            SEEN.remove(id);
            SmpQuests.send(player, SmpQuests.Phase.LUGAR, quest(player, here), "");
        }
        hollow(player, here);
        if (log.done(id, here.key)) return;
        boolean found = log.found(id, here.key);
        var t = here.trial;
        if (!found && player.tickCount % 40 == 7 && built(player)) SmpNpcs.wanderer(player, here.island);
        switch (t.tipo) {
            case "topo" -> {
                if (!player.onGround()) break;
                if (player.getY() >= t.n) advance(player, here, 1);
            }
            case "fundo" -> {
                if (player.getY() > t.n - 60 && here.island.interior(player.getBlockX(), player.getBlockZ()) > 0) {
                    if (player.getY() <= t.n) advance(player, here, 1);
                    else if (!found && player.getY() < 60 - (60 - t.n) * .45) reveal(player, here, How.ACASO);
                }
            }
            case "mergulho" -> { if (player.isUnderWater() && (found || SEEN.merge(id, 1, Integer::sum) >= 8)) step(player, here); }
            case "noite" -> {
                long time = Math.floorMod(level.getDayTime(), 24000L);
                if (time > 13000 && time < 23500 && !player.isSleeping() && found) step(player, here);
            }
            case "coleta" -> gather(player, here);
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
        int corners = Integer.bitCount(seen | 1 << sector);
        if (log.found(player.getUUID(), here.key)) advance(player, here, corners);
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
            reveal(player, here, How.ACASO);
            return;
        }
    }

    static final boolean QA = !System.getProperty("tpirateswg.islandsQa", "").isEmpty();

    /** Com o mapa certo no bolso, o chao denuncia o bau a poucos passos. */
    private static void hollow(ServerPlayer player, Here here) {
        if (!SmpLostMaps.carries(player, here.island)) return;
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
        var id = player.getUUID();
        var page = Component.empty().append(Component.literal("Por que vir aqui").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
                .append("\n\n" + trial.motivo + "\n\n");
        if (!log.found(id, key)) page.append(Component.literal("Alguém ou algo nesta ilha precisa de você. Converse, entre nas construções, mexa no lugar.").withStyle(ChatFormatting.ITALIC));
        else {
            page.append(Component.literal(log.done(id, key) ? "Missão concluída: " : "Missão: ").withStyle(ChatFormatting.BOLD)).append(goal(trial));
            if (!log.done(id, key) && !trial.tipo.equals("elite") && goalCount(trial) > 1) page.append("\n" + log.value(id, key) + " de " + goalCount(trial));
        }
        out.add(page);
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
