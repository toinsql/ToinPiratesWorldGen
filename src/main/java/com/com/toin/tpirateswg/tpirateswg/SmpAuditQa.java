package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Censo do modpack: o que cada mod registra e o que cada ilha do preset SMP realmente recebe. Só com PIRATES_QA_AUDIT. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpAuditQa {
    private static final String OUT = System.getenv("PIRATES_QA_AUDIT");
    private static final long SEED = 2235;
    private static final LevelHeightAccessor HEIGHT = LevelHeightAccessor.create(-64, 384);

    @SubscribeEvent
    static void started(ServerStartedEvent event) {
        if (OUT == null || OUT.isBlank()) return;
        var server = event.getServer();
        for (var phase : List.<Map.Entry<String, Callable<Object>>>of(Map.entry("registries", () -> registries(server)),
                Map.entry("islands", () -> islands(server)), Map.entry("census", () -> census(server)), Map.entry("contents", () -> contents(server)))) {
            String only = System.getenv("PIRATES_QA_AUDIT_PHASES");
            if (only != null && !List.of(only.split(",")).contains(phase.getKey())) continue;
            long t = System.currentTimeMillis();
            try {
                Files.writeString(Path.of(OUT, phase.getKey() + ".json"), new GsonBuilder().setPrettyPrinting().create().toJson(phase.getValue().call()));
                LogUtils.getLogger().warn("SMP audit {} ok em {} ms", phase.getKey(), System.currentTimeMillis() - t);
            } catch (Throwable e) { LogUtils.getLogger().error("SMP audit {} falhou", phase.getKey(), e); }
        }
        LogUtils.getLogger().warn("SMP audit completed");
        Runtime.getRuntime().halt(0);
    }

    private static String id(Holder<?> h) { return h.unwrapKey().map(k -> k.location().toString()).orElse("?"); }

    private static NaturalChunkGenerator generator(MinecraftServer server) {
        var preset = server.registryAccess().registryOrThrow(Registries.WORLD_PRESET)
                .getOrThrow(ResourceKey.create(Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "smp")));
        var gen = (NaturalChunkGenerator) preset.createWorldDimensions().overworld();
        gen.naturalBiomes().initialize(SEED);
        return gen;
    }

    private static Map<String, List<String>> spawns(Biome b) {
        var out = new TreeMap<String, List<String>>();
        for (var c : MobCategory.values()) {
            var l = b.getMobSettings().getMobs(c).unwrap().stream().map(s -> BuiltInRegistries.ENTITY_TYPE.getKey(s.type).toString()).distinct().sorted().toList();
            if (!l.isEmpty()) out.put(c.getName(), l);
        }
        return out;
    }

    private static Object registries(MinecraftServer server) {
        var ra = server.registryAccess();
        var entities = new TreeMap<String, Object>();
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            boolean living = DefaultAttributes.hasSupplier(type), enemy = false, mob = false;
            if (living) try {
                var e = type.create(server.overworld());
                enemy = e instanceof net.minecraft.world.entity.monster.Enemy;
                mob = e instanceof Mob;
                if (e != null) e.discard();
            } catch (Throwable t) { mob = true; }
            if (living) entities.put(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString(),
                    Map.of("category", type.getCategory().getName(), "enemy", enemy, "mob", mob,
                            "egg", net.neoforged.neoforge.common.DeferredSpawnEggItem.byId(type) != null));
        }
        var biomes = new TreeMap<String, Object>();
        ra.registryOrThrow(Registries.BIOME).holders().forEach(b -> biomes.put(id(b), Map.of("spawns", spawns(b.value()),
                "tags", b.tags().map(t -> t.location().toString()).sorted().toList(),
                "features", b.value().getGenerationSettings().features().stream().flatMap(net.minecraft.core.HolderSet::stream).map(SmpAuditQa::id).distinct().toList())));
        var sets = new TreeMap<String, Object>();
        var inSet = new HashMap<String, List<String>>();
        for (var e : ra.registryOrThrow(Registries.STRUCTURE_SET).entrySet()) {
            var p = e.getValue().placement();
            sets.put(e.getKey().location().toString(), Map.of("members", e.getValue().structures().stream().map(m -> id(m.structure())).toList(),
                    "placement", p.getClass().getSimpleName(), "spacing", p instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement r ? r.spacing() : 0));
            for (var m : e.getValue().structures()) inSet.computeIfAbsent(id(m.structure()), k -> new ArrayList<>()).add(e.getKey().location().toString());
        }
        var structures = new TreeMap<String, Object>();
        ra.registryOrThrow(Registries.STRUCTURE).holders().forEach(s -> {
            var over = new TreeSet<String>();
            s.value().spawnOverrides().values().forEach(o -> o.spawns().unwrap().forEach(x -> over.add(BuiltInRegistries.ENTITY_TYPE.getKey(x.type).toString())));
            structures.put(id(s), Map.of("type", String.valueOf(BuiltInRegistries.STRUCTURE_TYPE.getKey(s.value().type())),
                    "biomes", s.value().biomes().stream().map(SmpAuditQa::id).sorted().toList(), "sets", inSet.getOrDefault(id(s), List.of()), "overrides", over,
                    "step", s.value().step().getName()));
        });
        var ores = new TreeSet<String>();
        for (var b : BuiltInRegistries.BLOCK) {
            var k = BuiltInRegistries.BLOCK.getKey(b);
            if (b.defaultBlockState().is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || k.getPath().endsWith("_ore")) ores.add(k.toString());
        }
        var pools = new TreeMap<String, Integer>();
        for (var e : ra.registryOrThrow(Registries.TEMPLATE_POOL).entrySet()) pools.put(e.getKey().location().toString(), e.getValue().size());
        var dims = ra.registryOrThrow(Registries.LEVEL_STEM).keySet().stream().map(Object::toString).sorted().toList();
        return Map.of("entities", entities, "biomes", biomes, "sets", sets, "structures", structures, "ores", ores, "pools", pools, "dimensions", dims,
                "mods", net.neoforged.fml.ModList.get().getMods().stream().map(m -> m.getModId() + " " + m.getVersion()).sorted().toList());
    }

    private static Object islands(MinecraftServer server) {
        var gen = generator(server);
        var src = gen.naturalBiomes();
        var chart = src.chart();
        var out = new TreeMap<String, Object>();
        for (var site : (Iterable<SmpAtlas.Site>) chart.sites()::iterator) {
            var def = site.definition();
            if (out.containsKey(def.id())) continue;
            var i = site.island();
            var biomes = new TreeSet<String>();
            var caves = new TreeSet<String>();
            var surface = new TreeMap<String, TreeSet<String>>();
            var under = new TreeMap<String, TreeSet<String>>();
            boolean hell = chart.atlas.realm(i.x()) == SmpAtlas.HELL;
            double inland = -999;
            int r = (int) i.radius() + 40, step = Math.max(4, r / 24);
            for (int dx = -r; dx <= r; dx += step) for (int dz = -r; dz <= r; dz += step) {
                int x = i.x() + dx, z = i.z() + dz;
                inland = Math.max(inland, i.interior(x, z));
                if (hell || src.layout().cellAt(x, z).equals(i)) for (int y : new int[]{70, 0}) {
                    var b = src.getNoiseBiome(x >> 2, y >> 2, z >> 2, Climate.empty());
                    boolean cave = y == 0;
                    if (cave && i.interior(x, z) <= 28) continue;
                    if (!(cave ? caves : biomes).add(id(b)) && !(dx == 0 && dz == 0)) continue;
                    var list = SmpEcology.species(src, new BlockPos(x, y, z));
                    for (var c : MobCategory.values()) {
                        var pool = hell ? b.value().getMobSettings().getMobs(c) : list == null ? null : gen.getMobsAt(b, null, c, new BlockPos(x, y, z));
                        if (pool != null) for (var s : pool.unwrap()) (cave ? under : surface).computeIfAbsent(c.getName(), k -> new TreeSet<>()).add(BuiltInRegistries.ENTITY_TYPE.getKey(s.type).toString());
                    }
                }
            }
            var rw = SmpRemake.ALL.containsKey(def.id());
            var m = new TreeMap<String, Object>(Map.of("name", def.name(), "sea", def.sea(), "biomes", biomes, "caves", caves, "surface", surface, "under", under,
                    "ores", def.ores().stream().map(Object::toString).toList(), "repeatable", def.repeatable(), "remade", rw));
            m.put("missingOres", def.ores().stream().filter(o -> !BuiltInRegistries.BLOCK.containsKey(o)).map(Object::toString).toList());
            m.put("missingMobs", java.util.stream.Stream.concat(def.surfaceMobs().stream(), def.caveMobs().stream()).filter(o -> !BuiltInRegistries.ENTITY_TYPE.containsKey(o)).map(Object::toString).toList());
            m.put("declaredSurface", def.surfaceMobs().stream().map(Object::toString).toList());
            m.put("declaredCave", def.caveMobs().stream().map(Object::toString).toList());
            m.put("nativeStructures", !hell && chart.atlas.realm(i.x()) == SmpAtlas.SURFACE && !def.regionalKingdom() && !rw
                    && !SmpSalmoura.natural(i.biomeIndex()) && !SmpTerrain.custom(src, i.x(), i.z()));
            m.put("x", i.x()); m.put("z", i.z()); m.put("radius", (int) i.radius());
            m.put("copies", chart.sites().filter(s -> s.definition() == def).count());
            m.put("coordHell", hell);
            m.put("inland", inland);
            out.put(def.id(), m);
        }
        return out;
    }

    /** Onde cada estrutura realmente nasce: mesma regra de createStructures, sem gerar chunk. */
    private static Object census(MinecraftServer server) throws Exception {
        var gen = generator(server);
        var ra = server.registryAccess();
        var random = RandomState.create(gen.generatorSettings().value(), ra.lookupOrThrow(Registries.NOISE), SEED);
        var state = gen.createState(ra.lookupOrThrow(Registries.STRUCTURE_SET), random, SEED);
        var src = gen.naturalBiomes();
        var chart = src.chart();
        var templates = server.getStructureManager();
        var found = new ConcurrentHashMap<String, ConcurrentHashMap<String, AtomicInteger>>();
        var tried = new AtomicInteger();
        var errors = new ConcurrentHashMap<String, String>();
        record Job(StructureSet set, ChunkPos cp, String where) {}
        var jobs = new ArrayList<Job>();
        // Biomas que cada ilha tem de fato (fase islands): so testa onde a estrutura poderia nascer.
        var biomes = new java.util.HashMap<String, java.util.Set<String>>();
        for (var e : com.google.gson.JsonParser.parseString(Files.readString(Path.of(OUT, "islands.json"))).getAsJsonObject().entrySet()) {
            var all = new HashSet<String>();
            for (var key : List.of("biomes", "caves")) e.getValue().getAsJsonObject().getAsJsonArray(key).forEach(b -> all.add(b.getAsString()));
            biomes.put(e.getKey(), all);
        }
        int edge = 37800 >> 4;
        var queues = new ArrayList<java.util.ArrayDeque<Job>>();
        for (var holder : state.possibleStructureSets()) {
            var place = holder.value().placement();
            if (!(place instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement spread)) continue;
            int s = spread.spacing(), lim = edge / s + 1;
            var allowed = new HashSet<String>();
            for (var o : holder.value().structures()) o.structure().value().biomes().forEach(b -> allowed.add(id(b)));
            var sea = new ArrayList<Job>();
            var land = new ArrayList<Job>();
            for (int a = -lim; a <= lim; a++) for (int b = -lim; b <= lim; b++) {
                var cp = spread.getPotentialStructureChunk(state.getLevelSeed(), a * s, b * s);
                if (Math.abs(cp.x) > edge || Math.abs(cp.z) > edge) continue;
                int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
                if (SmpTerrain.custom(src, x, z)) continue;
                var island = src.layout().cellAt(x, z);
                var def = chart.definition(island);
                if (def != null && (def.regionalKingdom() || SmpRemake.ALL.containsKey(def.id()) || SmpSalmoura.natural(island.biomeIndex()))) continue;
                if (def != null && java.util.Collections.disjoint(allowed, biomes.getOrDefault(def.id(), java.util.Set.of()))) continue;
                if (def == null && sea.size() >= 100) continue;
                if (!spread.isStructureChunk(state, cp.x, cp.z)) continue;
                (def == null ? sea : land).add(new Job(holder.value(), cp, def == null ? "mar:" + src.layout().climate(x, z) : def.id()));
            }
            // Uma vez por estrutura em cada volta: sem isso as muito frequentes gastam o tempo das raras.
            Collections.shuffle(land, new Random(SEED));
            Collections.shuffle(sea, new Random(SEED));
            queues.add(new java.util.ArrayDeque<>(land));
            queues.add(new java.util.ArrayDeque<>(sea.subList(0, Math.min(sea.size(), 700))));
        }
        queues.removeIf(java.util.ArrayDeque::isEmpty);
        while (!queues.isEmpty()) queues.removeIf(q -> { jobs.add(q.poll()); return q.isEmpty(); });
        LogUtils.getLogger().warn("SMP audit census jobs={} sets={}", jobs.size(), state.possibleStructureSets().size());
        long end = System.currentTimeMillis() + 420_000;
        var skipped = new AtomicInteger();
        var late = new ConcurrentHashMap<String, AtomicInteger>();
        try (var pool = Executors.newFixedThreadPool(3)) {
            for (var j : jobs) pool.execute(() -> {
                if (System.currentTimeMillis() > end) { skipped.incrementAndGet(); late.computeIfAbsent(id(j.set.structures().getFirst().structure()), k -> new AtomicInteger()).incrementAndGet(); return; }
                try {
                    if (!j.set.placement().isStructureChunk(state, j.cp.x, j.cp.z)) return;
                    tried.incrementAndGet();
                    var options = new ArrayList<>(j.set.structures());
                    var rng = new WorldgenRandom(new LegacyRandomSource(0));
                    rng.setLargeFeatureSeed(state.getLevelSeed(), j.cp.x, j.cp.z);
                    int total = options.stream().mapToInt(StructureSet.StructureSelectionEntry::weight).sum();
                    while (!options.isEmpty()) {
                        int roll = rng.nextInt(total), pick = 0;
                        for (var o : options) { roll -= o.weight(); if (roll < 0) break; pick++; }
                        var o = options.remove(pick);
                        total -= o.weight();
                        var st = o.structure().value();
                        var name = id(o.structure());
                        if (name.startsWith("skyarena:")) continue;
                        var start = st.generate(ra, gen, gen.getBiomeSource(), random, templates, state.getLevelSeed(), j.cp, 0, HEIGHT, st.biomes()::contains);
                        if (!start.isValid()) continue;
                        if (NaturalChunkGenerator.isVillage(ResourceLocation.parse(name).getPath()) && !gen.safeVillageFootprint(HEIGHT, random, start.getBoundingBox())) return;
                        found.computeIfAbsent(j.where, k -> new ConcurrentHashMap<>()).computeIfAbsent(name, k -> new AtomicInteger()).incrementAndGet();
                        return;
                    }
                } catch (Throwable t) { errors.putIfAbsent(j.set.structures().getFirst().structure().unwrapKey().map(Object::toString).orElse("?"), t.toString()); }
            });
        }
        var result = new TreeMap<String, Object>();
        result.put("where", found);
        result.put("tried", tried.get());
        result.put("jobs", jobs.size());
        result.put("skipped", skipped.get());
        result.put("skippedSets", late);
        result.put("errors", errors);
        result.put("sets", state.possibleStructureSets().stream().map(SmpAuditQa::id).sorted().toList());
        result.put("hell", SmpHellStructures.audit(gen, ra, state, templates, 150_000));
        return result;
    }

    /** Mobs que cada estrutura traz: monta a peça no mundo plano e lê as criaturas e os geradores. */
    private static Object contents(MinecraftServer server) {
        var level = server.overworld();
        var gen = level.getChunkSource().getGenerator();
        var ra = server.registryAccess();
        var out = new TreeMap<String, Object>();
        var types = new HashSet<String>();
        for (var t : BuiltInRegistries.ENTITY_TYPE) if (DefaultAttributes.hasSupplier(t)) types.add(BuiltInRegistries.ENTITY_TYPE.getKey(t).toString());
        var idPattern = java.util.regex.Pattern.compile("[a-z0-9_]+:[a-z0-9_/]+");
        long end = System.currentTimeMillis() + 540_000;
        for (var h : ra.registryOrThrow(Registries.STRUCTURE).holders().toList()) {
            var mobs = new TreeSet<String>();
            var spawners = new TreeSet<String>();
            int parts = 0;
            String error = "";
            if (System.currentTimeMillis() > end) error = "tempo";
            else try {
                for (int n = 0; n < 2; n++) {
                    var start = h.value().generate(ra, gen, gen.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), SEED + n * 7919L,
                            new ChunkPos(400, 400), 0, level, b -> true);
                    if (!start.isValid()) continue;
                    parts = Math.max(parts, start.getPieces().size());
                    var box = start.getBoundingBox();
                    var a = new ChunkPos(box.minX() >> 4, box.minZ() >> 4);
                    var b = new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4);
                    if ((b.x - a.x) * (b.z - a.z) > 900) { error = "grande demais"; break; }
                    var chunks = ChunkPos.rangeClosed(a, b).toList();
                    for (var cp : chunks) level.getChunk(cp.x, cp.z);
                    for (var cp : chunks) start.placeInChunk(level, level.structureManager(), gen, level.getRandom(),
                            new BoundingBox(cp.getMinBlockX(), level.getMinBuildHeight(), cp.getMinBlockZ(), cp.getMaxBlockX(), level.getMaxBuildHeight(), cp.getMaxBlockZ()), cp);
                    var area = net.minecraft.world.phys.AABB.of(box).inflate(24);
                    for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, area)) {
                        if (e instanceof LivingEntity) mobs.add(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
                        e.discard();
                    }
                    for (var cp : chunks) {
                        var chunk = level.getChunk(cp.x, cp.z);
                        for (var pos : List.copyOf(chunk.getBlockEntities().keySet())) {
                            var be = chunk.getBlockEntity(pos);
                            if (be != null) {
                                String block = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).toString(), nbt = be.saveWithoutMetadata(ra).toString();
                                var m = idPattern.matcher(nbt);
                                if (nbt.contains("pawn") || block.contains("spawn") || block.contains("altar")) while (m.find()) if (types.contains(m.group())) spawners.add(m.group());
                                if (block.contains("spawn") && !block.equals("minecraft:spawner")) spawners.add("bloco " + block);
                            }
                            level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                            chunk.removeBlockEntity(pos);
                        }
                    }
                }
            } catch (Throwable t) { error = t.toString(); }
            out.put(id(h), Map.of("mobs", mobs, "spawners", spawners, "parts", parts, "error", error));
        }
        return out;
    }
}
