package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Estruturas do Nether nos quatro anéis: as do jogo e as de qualquer mod instalado, no espaçamento de cada uma.
 * Entra toda estrutura que declara um bioma do Nether; o anel aceita as do bioma próprio e as dos biomas do Nether
 * equivalentes. A altura é corrigida para o mar de lava daqui (62, contra 31 no Nether) e para o chão da caverna.
 */
final class SmpHellStructures {
    private static final String[] NETHER = {"nether_wastes", "crimson_forest", "warped_forest", "soul_sand_valley", "basalt_deltas"};
    /** Só no Núcleo, desenhada por {@link SmpSkyHell}. */
    private static final String ARENA = "cataclysm:burning_arena";

    private SmpHellStructures() {}

    private record Member(Holder<Structure> structure, String id, int weight, Set<String> nether) {}
    private record Group(StructureSet set, List<Member> members) {}
    private static volatile List<Group> groups;
    private static volatile RegistryAccess owner;

    private static Set<String> kin(int region) {
        return switch (region) {
            case 8 -> Set.of("crimson_forest");
            case 9 -> Set.of("nether_wastes", "basalt_deltas");
            case 10 -> Set.of("soul_sand_valley");
            default -> Set.of("warped_forest", "nether_wastes");
        };
    }

    private static List<Group> groups(RegistryAccess registries) {
        var ready = groups;
        if (ready != null && owner == registries) return ready;
        var list = new ArrayList<Group>();
        for (var set : registries.registryOrThrow(Registries.STRUCTURE_SET)) {
            var members = new ArrayList<Member>();
            for (var entry : set.structures()) {
                var id = entry.structure().unwrapKey().map(k -> k.location().toString()).orElse("?");
                if (id.equals(ARENA)) continue;
                var nether = new java.util.HashSet<String>();
                entry.structure().value().biomes().forEach(b -> b.unwrapKey().ifPresent(k -> {
                    if (k.location().getNamespace().equals("minecraft") && List.of(NETHER).contains(k.location().getPath()))
                        nether.add(k.location().getPath());
                }));
                if (!nether.isEmpty()) members.add(new Member(entry.structure(), id, entry.weight(), nether));
            }
            if (!members.isEmpty()) list.add(new Group(set, members));
        }
        owner = registries;
        return groups = List.copyOf(list);
    }

    static void create(NaturalChunkGenerator gen, RegistryAccess registries, ChunkGeneratorStructureState state,
                       StructureManager manager, ChunkAccess chunk, StructureTemplateManager templates) {
        var placed = new ArrayList<BoundingBox>();
        for (var group : groups(registries)) {
            var start = start(gen, group, registries, state, chunk.getPos(), chunk, templates);
            if (start == null || placed.stream().anyMatch(b -> b.intersects(start.getBoundingBox()))) continue;
            placed.add(start.getBoundingBox());
            chunk.setStartForStructure(start.getStructure(), start);
            LogUtils.getLogger().debug("SMP Hell structure {} at {}", registries.registryOrThrow(Registries.STRUCTURE)
                    .getKey(start.getStructure()), start.getBoundingBox().getCenter());
        }
    }

    /**
     * O espaçamento da própria estrutura. As raras (40 chunks ou mais) foram feitas para um Nether infinito: aqui
     * valem também os sorteios de duas outras regiões da mesma malha, cerca de três vezes mais.
     */
    private static boolean chosen(StructureSet set, ChunkGeneratorStructureState state, ChunkPos cp) {
        var place = set.placement();
        if (place.isStructureChunk(state, cp.x, cp.z)) return true;
        return place instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement spread
                && spread.spacing() >= 40
                && (place.isStructureChunk(state, cp.x + 40013, cp.z) || place.isStructureChunk(state, cp.x, cp.z + 40013));
    }

    private static StructureStart start(NaturalChunkGenerator gen, Group group, RegistryAccess registries,
                                        ChunkGeneratorStructureState state, ChunkPos cp, LevelHeightAccessor level,
                                        StructureTemplateManager templates) {
        if (!chosen(group.set, state, cp)) return null;
        var src = gen.naturalBiomes();
        var kin = kin(src.chart().regionAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ()));
        var options = new ArrayList<Member>();
        int total = 0;
        for (var m : group.members) if (m.nether.stream().anyMatch(kin::contains)) { options.add(m); total += m.weight; }
        var random = new WorldgenRandom(new LegacyRandomSource(0));
        random.setLargeFeatureSeed(state.getLevelSeed(), cp.x, cp.z);
        while (!options.isEmpty()) {
            int roll = random.nextInt(total), pick = 0;
            while ((roll -= options.get(pick).weight) >= 0) pick++;
            var member = options.remove(pick);
            total -= member.weight;
            NaturalChunkGenerator.HELL_HEIGHT_READ.set(false);
            var start = member.structure.value().generate(registries, gen, gen.getBiomeSource(), state.randomState(), templates,
                    state.getLevelSeed(), cp, 0, level, biome -> true);
            if (!start.isValid()) continue;
            start = settle(src, member, start, NaturalChunkGenerator.HELL_HEIGHT_READ.get());
            if (start != null && clear(gen, start)) return start;
        }
        return null;
    }

    /** Põe a estrutura na altura certa: sobe o deslocamento do mar de lava ou assenta no chão da caverna. */
    private static StructureStart settle(NaturalBiomeSource src, Member member, StructureStart start, boolean readTerrain) {
        var first = start.getPieces().getFirst();
        var box = start.getBoundingBox();
        int delta = first instanceof PoolElementStructurePiece pool ? pool.getGroundLevelDelta() : 0;
        int ground = first.getBoundingBox().minY() + delta;
        var c = first.getBoundingBox().getCenter();
        boolean small = Math.max(box.getXSpan(), box.getZSpan()) <= 72;
        int dy;
        if (member.id.endsWith("nether_port")) {
            if (!lavaNear(src, c.getX(), c.getZ())) return null; // cais só à beira da lava
            dy = SmpHell.NETHER_SHIFT;
        } else if (readTerrain) {
            boolean fits = ground >= 60 && ground <= SmpHell.CEILING - 12;
            dy = fits ? 0 : SmpHell.floor(src, c.getX(), c.getZ()) + 1 - ground;
        } else if (small) {
            dy = SmpHell.floor(src, c.getX(), c.getZ()) + 1 - ground;
        } else {
            dy = SmpHell.NETHER_SHIFT;
        }
        if (small && !member.id.endsWith("nether_port") && ground + dy < 63) return null; // cairia na lava
        if (dy == 0) return start;
        for (var piece : start.getPieces()) piece.move(0, dy, 0);
        return new StructureStart(start.getStructure(), start.getChunkPos(), 0, new PiecesContainer(start.getPieces()));
    }

    private static boolean lavaNear(NaturalBiomeSource src, int x, int z) {
        for (int r = 24; r <= 72; r += 24) for (int a = 0; a < 8; a++)
            if (SmpTerrain.column(src, x + (int) (r * Math.cos(a * Math.PI / 4)), z + (int) (r * Math.sin(a * Math.PI / 4))).top() < 60) return true;
        return false;
    }

    /** Fora do rio, da Garganta, do Núcleo, da muralha e dos modelos fixos dos anéis. */
    private static boolean clear(NaturalChunkGenerator gen, StructureStart start) {
        var src = gen.naturalBiomes();
        var c = src.chart();
        var whole = start.getBoundingBox();
        if (whole.minY() < -58 || whole.maxY() > SmpHell.ROOF_TOP - 6) return false;
        var models = gen.skyHell.hellIn(src, whole);
        for (var piece : start.getPieces()) {
            var b = piece.getBoundingBox();
            int mx = b.getCenter().getX(), mz = b.getCenter().getZ();
            double dist = SmpHell.fromCore(c, mx, mz);
            if (dist < 620 || dist > SmpAtlas.HELL_RADIUS + 20) return false;
            if (b.maxX() > c.hellCoreX - SmpAtlas.HELL_RIVER_HALF_WIDTH - 12 && b.minX() < c.hellCoreX + SmpAtlas.HELL_RIVER_HALF_WIDTH + 12
                    && b.maxZ() > c.hellCoreZ && b.minZ() < SmpVolcanoGate.riverStartZ(c) + 60) return false;
            if (b.maxX() > c.hellEntryX - 84 && b.minX() < c.hellEntryX + 84 && b.maxZ() > SmpVolcanoGate.b3(c).z - 30) return false;
            for (var m : models) if (b.intersects(m)) return false;
        }
        return true;
    }

    /** QA: a ocorrência de {@code id} mais perto do ponto, procurada chunk a chunk até 2.200 blocos. */
    static BoundingBox example(net.minecraft.server.level.ServerLevel level, NaturalChunkGenerator gen, String id, int x, int z) {
        var state = level.getChunkSource().getGeneratorState();
        var templates = level.getServer().getStructureManager();
        for (var g : groups(level.registryAccess())) {
            if (g.members.stream().noneMatch(m -> m.id.equals(id))) continue;
            for (int r = 0; r <= 138; r++) for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k += Math.abs(i) == r ? 1 : Math.max(1, 2 * r)) {
                var cp = new ChunkPos((x >> 4) + i, (z >> 4) + k);
                if (!gen.hellRing(cp)) continue;
                var s = start(gen, g, level.registryAccess(), state, cp, level, templates);
                if (s != null && level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(s.getStructure()).toString().equals(id))
                    return s.getBoundingBox();
            }
        }
        return null;
    }

    /** Censo de QA: quantas de cada estrutura o Inferno inteiro recebe. Roda fora das threads de geração. */
    static void census(net.minecraft.server.level.ServerLevel level, NaturalChunkGenerator gen) {
        var c = gen.naturalBiomes().chart();
        var state = level.getChunkSource().getGeneratorState();
        var templates = level.getServer().getStructureManager();
        int r = SmpAtlas.HELL_RADIUS >> 4, cx = c.hellCoreX >> 4, cz = c.hellCoreZ >> 4;
        var all = groups(level.registryAccess());
        Thread.ofPlatform().daemon().name("smp-hell-census").start(() -> {
            var counts = new TreeMap<String, int[]>();
            for (var g : all) for (var m : g.members) counts.put(m.id, new int[5]);
            var near = new TreeMap<String, String>();
            try {
                for (var g : all) {
                    // Conjuntos muito densos (fósseis): amostra um quarto do Inferno.
                    for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                        var cp = new ChunkPos(cx + x, cz + z);
                        if (!gen.hellRing(cp) || g.members.size() == 1 && g.members.getFirst().id.equals("minecraft:nether_fossil") && (x < 0 || z < 0)) continue;
                        var s = start(gen, g, level.registryAccess(), state, cp, level, templates);
                        if (s == null) continue;
                        var id = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(s.getStructure()).toString();
                        var n = counts.get(id);
                        n[0]++;
                        n[c.regionAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ()) - 7]++;
                        near.putIfAbsent(id, s.getBoundingBox().getCenter().toShortString());
                    }
                }
                counts.forEach((id, n) -> LogUtils.getLogger().warn("SMP Hell census {} total={} luxuria={} flegetonte={} cemiterio={} limbo={} ex={}",
                        id, n[0], n[1], n[2], n[3], n[4], near.get(id)));
            } catch (Throwable t) {
                LogUtils.getLogger().error("SMP Hell census failed", t);
            }
        });
    }

    /** Censo sem mundo carregado, para {@link SmpAuditQa}: anel → estrutura → quantidade. */
    static java.util.Map<String, java.util.Map<String, Integer>> audit(NaturalChunkGenerator gen, RegistryAccess registries,
            ChunkGeneratorStructureState state, StructureTemplateManager templates, long budget) {
        var c = gen.naturalBiomes().chart();
        var level = LevelHeightAccessor.create(-64, 384);
        int r = SmpAtlas.HELL_RADIUS >> 4, cx = c.hellCoreX >> 4, cz = c.hellCoreZ >> 4;
        var out = new java.util.concurrent.ConcurrentHashMap<String, java.util.Map<String, Integer>>();
        long end = System.currentTimeMillis() + budget;
        for (var g : groups(registries)) for (var m : g.members) out.computeIfAbsent("candidatas", k -> new java.util.concurrent.ConcurrentHashMap<>()).put(m.id, 0);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(3)) {
            for (var g : groups(registries)) pool.execute(() -> {
                for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                    if (System.currentTimeMillis() > end) { out.computeIfAbsent("incompletas", k -> new java.util.concurrent.ConcurrentHashMap<>()).put(g.members.getFirst().id, x + r); return; }
                    var cp = new ChunkPos(cx + x, cz + z);
                    if (!gen.hellRing(cp)) continue;
                    try {
                        var s = start(gen, g, registries, state, cp, level, templates);
                        if (s != null) out.computeIfAbsent(SmpAtlas.SEAS.get(c.regionAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ())), k -> new java.util.concurrent.ConcurrentHashMap<>())
                                .merge(registries.registryOrThrow(Registries.STRUCTURE).getKey(s.getStructure()).toString(), 1, Integer::sum);
                    } catch (Throwable t) { LogUtils.getLogger().warn("SMP audit hell {} {}", g.members.getFirst().id, t.toString()); }
                }
            });
        }
        return out;
    }
}
