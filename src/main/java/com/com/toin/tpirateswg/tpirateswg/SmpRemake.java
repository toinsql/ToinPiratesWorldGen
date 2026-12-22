package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * Remake das ilhas da superfície (pedido do autor de 22/12). Cada ilha pode ter: relevo próprio (remodela a coluna nativa e
 * mantém cavernas e minérios), pele própria, esculturas/construções ({@link SmpSculpt}) e um volume 3D livre.
 */
final class SmpRemake {
    interface Relief { double at(Site s, int x, int z, double dx, double dz, double inland, double nat); }
    interface Skin { BlockState at(Site s, int x, int y, int z, int top, int slope); }
    interface Build { void run(SmpSculpt m, Site s); }
    interface Volume { void fill(Site s, ChunkAccess chunk); }
    record Site(NaturalIslands.Island island, int x, int z, double r, long salt) {
        double n(double x, double z, double scale, int k) { return NaturalIslands.noise(salt ^ (k * 7349L + 11), x / scale, z / scale); }
    }

    interface Zone { boolean in(double dx, double dz); }

    static final class Rework {
        Relief relief;
        Skin skin;
        Build build;
        Volume volume, finish;
        double dry;
        int vegetation;
        boolean keepOuter = true;
        Zone bare;
        boolean soft;
        Rework relief(Relief r, Skin k) { relief = r; skin = k; return this; }
        Rework build(Build b) { build = b; return this; }
        Rework volume(Volume v) { volume = v; return this; }
        Rework finish(Volume v) { finish = v; return this; }
        Rework dry(double r) { dry = r; return this; }
        Rework green(int n) { vegetation = n; return this; }
        /** Zona aberta: pilares e árvores altas do bioma saem, para a vista ficar livre. */
        Rework bare(Zone z) { bare = z; return this; }
        /** Mata comum: as construções entram por cima dela, em vez de a mata cobrir as construções. */
        Rework soft() { soft = true; return this; }
        Rework alone() { keepOuter = false; return this; }
    }

    static final Map<String, Rework> ALL = new HashMap<>();
    static { SmpRemakeIslands.register(ALL); SmpRemakeTowns.register(ALL); }

    /** Contornos próprios. SEA: nenhum chão perto; FIXED-r: ilha redonda de raio r em blocos. */
    static final int PLAIN = -900, SEA = -901, WHIRL = -902, HAND = -903, WIDE = -904, FIXED = -1000;

    static int contourCode(String id) {
        return switch (id) {
            case "fortaleza_subaquatica", "ilha_dos_fosseis_subaquaticos", "ilha_de_cabeca_para_baixo" -> SEA;
            case "far_islands" -> WIDE;
            case "ilha_dos_redemoinhos" -> WHIRL;
            case "ilha_da_mao" -> HAND;
            case "ilha_elefante" -> FIXED - 150;
            case "ilha_da_arvore_da_vida" -> FIXED - 175;
            case "ilha_da_escalada" -> FIXED - 520;
            case "cactos_finados", "ilha_do_redemoinho_de_areia", "cidade_de_ouro", "ilha_da_cachoeira", "ilha_do_parque" -> PLAIN;
            case "ilha_pirata" -> SmpTerrain.COVE;
            default -> 0;
        };
    }

    static double contour(int code, double x, double z, double distance, double radius, long salt) {
        double n = NaturalIslands.noise(salt, x / 42, z / 42), big = NaturalIslands.noise(salt ^ 71L, x / 130, z / 130);
        if (code <= FIXED) return FIXED - code - distance + 9 * n + 14 * big;
        return switch (code) {
            case SEA -> distance < 330 ? -88 : Math.max(-120, -88 - (distance - 330) * .5);
            // Abaixo de -100 a coluna deixa de ser da ilha: as Far Islands precisam dos 600 blocos inteiros, do cais à arena.
            case WIDE -> distance < 640 ? -88 : Math.max(-120, -88 - (distance - 640) * .5);
            case WHIRL -> {
                // Anel de terra irregular com uma passagem para barcos ao sul.
                double ring = 62 - Math.abs(distance - 215 - 12 * big) + 9 * n;
                double gate = Math.abs(x) - 22 + (z > 0 ? 0 : 9999);
                yield distance < 330 ? Math.max(-88, Math.min(ring, Math.max(gate, -80))) : ring; // abaixo de -100 o mapa vira mar comum
            }
            case HAND -> SmpTerrain.contour(SmpTerrain.HAND, x, z, distance, Math.min(radius, 430), salt);
            default -> radius - distance + 12 * n + 34 * big;
        };
    }

    private static final Map<NaturalIslands.Island, SmpSculpt> MODELS = new ConcurrentHashMap<>();

    static void clear() { MODELS.clear(); }

    static Site site(NaturalIslands.Island i) { return new Site(i, i.x(), i.z(), i.radius(), i.salt()); }

    static Rework of(NaturalBiomeSource src, NaturalIslands.Island island) {
        if (src.chart() == null || src.chart().atlas.version() != 2 || !island.occupied()) return null;
        var def = src.chart().definition(island);
        if (def == null || src.chart().atlas.realm(island.x()) != SmpAtlas.SURFACE) return null;
        return ALL.get(def.id());
    }

    static boolean near(NaturalIslands.Island i, int x, int z) {
        return Math.abs(x - i.x()) < i.radius() + 220 && Math.abs(z - i.z()) < i.radius() + 220;
    }

    static double height(NaturalBiomeSource src, int x, int z, double nat) {
        var island = src.layout().cellAt(x & ~15 | 8, z & ~15 | 8);
        var w = of(src, island);
        if (w == null || w.relief == null || !near(island, x, z)) return Double.NaN;
        return w.relief.at(site(island), x, z, x - island.x(), z - island.z(), island.interior(x, z), nat);
    }

    static SmpSculpt model(NaturalChunkGenerator gen, NaturalIslands.Island island, LevelHeightAccessor level, RandomState random) {
        var w = of(gen.naturalBiomes(), island);
        if (w == null || w.build == null) return null;
        var ready = MODELS.get(island);
        if (ready != null) return ready;
        // Quem viaja muito nao acumula modelos: fica so o que esta por perto (reconstruir e deterministico).
        if (MODELS.size() > 8) MODELS.keySet().removeIf(i -> Math.hypot(i.x() - island.x(), i.z() - island.z()) > 6000);
        return MODELS.computeIfAbsent(island, key -> {
            long t0 = System.nanoTime();
            var cache = new ConcurrentHashMap<Long, Integer>();
            var m = new SmpSculpt(key.salt(), (x, z) -> cache.computeIfAbsent(ChunkPos.asLong(x, z),
                    k -> gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random) - 1));
            w.build.run(m, site(key));
            com.mojang.logging.LogUtils.getLogger().warn("SMP remake {} pronto em {} ms", gen.naturalBiomes().chart().definition(key).id(),
                    (System.nanoTime() - t0) / 1_000_000);
            return m;
        });
    }

    /** Depois do ruído e das cavernas nativas, antes da vegetação. */
    static void carve(NaturalChunkGenerator gen, ChunkAccess chunk, LevelHeightAccessor level, RandomState random) {
        var cp = chunk.getPos();
        var island = gen.naturalBiomes().layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var w = of(gen.naturalBiomes(), island);
        if (w == null || !near(island, cp.getMiddleBlockX(), cp.getMiddleBlockZ())) return;
        var s = site(island);
        if (w.relief != null) reshape(w, s, chunk);
        if (w.volume != null) w.volume.fill(s, chunk);
        var m = model(gen, island, level, random);
        if (m != null) m.draw(chunk);
        if (w.finish != null) w.finish.fill(s, chunk);
    }

    private static void reshape(Rework w, Site s, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        var stone = Blocks.STONE.defaultBlockState();
        var air = Blocks.AIR.defaultBlockState();
        var water = Blocks.WATER.defaultBlockState();
        var tops = new int[256];
        var nats = new int[256];
        for (int i = 0; i < 256; i++) {
            int x = cp.getBlockX(i >> 4), z = cp.getBlockZ(i & 15);
            nats[i] = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
            double want = w.relief.at(s, x, z, x - s.x, z - s.z, s.island.interior(x, z), nats[i]);
            tops[i] = Double.isNaN(want) ? Integer.MIN_VALUE : Math.clamp((int) Math.floor(want), -40, chunk.getMaxBuildHeight() - 4);
        }
        for (int i = 0; i < 256; i++) {
            int top = tops[i], nat = nats[i], u = i >> 4, v = i & 15;
            if (top == Integer.MIN_VALUE) continue;
            int x = cp.getBlockX(u), z = cp.getBlockZ(v), slope = 0;
            for (int j : new int[]{Math.max(0, u - 1) << 4 | v, Math.min(15, u + 1) << 4 | v, u << 4 | Math.max(0, v - 1), u << 4 | Math.min(15, v + 1)})
                if (tops[j] != Integer.MIN_VALUE) slope = Math.max(slope, Math.abs(tops[j] - top));
            int skin = 5 + Math.min(slope, 24);
            for (int y = Math.min(nat, top - skin - 4); y <= top; y++) {
                BlockState b = top - y < skin ? w.skin.at(s, x, y, z, top, slope) : null;
                if (b == null) {
                    var old = chunk.getBlockState(pos.set(x, y, z));
                    if (y <= nat && (!old.isAir() && old.getFluidState().isEmpty() || y < top - 40)) continue;
                    b = stone;
                }
                chunk.setBlockState(pos.set(x, y, z), b, false);
            }
            boolean dry = w.dry > 0 && Math.hypot(x - s.x, z - s.z) < w.dry;
            int surface = Math.max(nat, chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
            for (int y = top + 1; y <= Math.max(surface, 62); y++) chunk.setBlockState(pos.set(x, y, z), y < 63 && !dry ? water : air, false);
        }
    }

    /** Capim, samambaias e flores nas zonas abertas, onde a decoração nativa não roda. */
    private static void meadow(NaturalIslands.Island island, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var g = new java.util.SplittableRandom(island.salt() ^ cp.toLong() * 31);
        var pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 70; i++) {
            int x = cp.getBlockX(g.nextInt(16)), z = cp.getBlockZ(g.nextInt(16)), y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            if (!chunk.getBlockState(pos.set(x, y, z)).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) || !chunk.getBlockState(pos.set(x, y + 1, z)).isAir()) continue;
            int q = g.nextInt(100);
            if (q < 14) {
                var tall = (q < 9 ? net.minecraft.world.level.block.Blocks.TALL_GRASS : net.minecraft.world.level.block.Blocks.LARGE_FERN).defaultBlockState();
                var half = net.minecraft.world.level.block.DoublePlantBlock.HALF;
                chunk.setBlockState(pos.set(x, y + 1, z), tall, false);
                chunk.setBlockState(pos.set(x, y + 2, z), tall.setValue(half, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), false);
            } else chunk.setBlockState(pos.set(x, y + 1, z), (q < 74 ? net.minecraft.world.level.block.Blocks.SHORT_GRASS : q < 92 ? net.minecraft.world.level.block.Blocks.FERN
                    : q < 96 ? net.minecraft.world.level.block.Blocks.POPPY : net.minecraft.world.level.block.Blocks.DANDELION).defaultBlockState(), false);
        }
    }

    static boolean open(NaturalBiomeSource src, ChunkPos cp) {
        if (src.chart() == null) return false;
        var island = src.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var w = of(src, island);
        return w != null && w.bare != null && w.bare.in(cp.getMiddleBlockX() - island.x(), cp.getMiddleBlockZ() - island.z());
    }

    static boolean keepOuter(NaturalBiomeSource src, NaturalIslands.Island island) {
        var w = of(src, island);
        return w == null || w.keepOuter;
    }

    /** Vegetação extra do próprio bioma (selvas densas) e reimpressão das construções por cima das copas. */
    static void after(NaturalChunkGenerator gen, WorldGenLevel level, ChunkAccess chunk) {
        var cp = chunk.getPos();
        var src = gen.naturalBiomes();
        var island = src.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var w = of(src, island);
        if (w == null || !near(island, cp.getMiddleBlockX(), cp.getMiddleBlockZ())) return;
        if (w.vegetation > 0 && island.interior(cp.getMiddleBlockX(), cp.getMiddleBlockZ()) > 12) {
            var steps = gen.features(src.islandBiome(cp.getMiddleBlockX(), cp.getMiddleBlockZ()));
            int plants = GenerationStep.Decoration.VEGETAL_DECORATION.ordinal();
            var origin = new BlockPos(cp.getMinBlockX(), level.getMinBuildHeight(), cp.getMinBlockZ());
            if (plants < steps.size()) for (int i = 0; i < w.vegetation; i++) {
                var random = new net.minecraft.world.level.levelgen.XoroshiroRandomSource(island.salt() ^ cp.toLong() * (31L + i));
                for (var f : steps.get(plants)) f.value().placeWithBiomeCheck(level, gen, random, origin);
            }
        }
        var random = level.getLevel().getChunkSource().randomState();
        if (w.dry > 0 && w.relief != null) {
            // Funil seco: cavernas verdes e lagos que o bioma abriu na parede voltam a ser a parede.
            var st = site(island);
            var pos = new BlockPos.MutableBlockPos();
            var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
            for (int i = 0; i < 256; i++) {
                int x = cp.getBlockX(i >> 4), z = cp.getBlockZ(i & 15);
                double d = Math.hypot(x - island.x(), z - island.z());
                if (d > w.dry - 4 || d < 12) continue;
                int top = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random) - 1, high = Math.max(top, chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
                for (int y = top + 1; y <= high; y++) if (!chunk.getBlockState(pos.set(x, y, z)).isAir()) chunk.setBlockState(pos, air, false);
                for (int y = top; y > top - 4; y--) {
                    var b = w.skin.at(st, x, y, z, top, 1);
                    if (b != null) chunk.setBlockState(pos.set(x, y, z), b, false);
                }
            }
        }
        if (w.bare != null && w.relief != null) {
            var pos = new BlockPos.MutableBlockPos();
            for (int i = 0; i < 256; i++) {
                int x = cp.getBlockX(i >> 4), z = cp.getBlockZ(i & 15);
                if (!w.bare.in(x - island.x(), z - island.z())) continue;
                int top = Math.max(63, gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random)), high = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                high = Math.max(high, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z));
                if (high < top + 6) continue;
                for (int y = high + 1; y > top; y--) chunk.setBlockState(pos.set(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), false);
            }
        }
        var m = model(gen, island, level, random);
        if (m != null && !w.soft) m.stamp(chunk);
        if (open(gen.naturalBiomes(), cp)) meadow(island, chunk);
    }

    static void spawn(ServerLevel level, NaturalChunkGenerator gen, ChunkPos cp) {
        var island = gen.naturalBiomes().layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var m = MODELS.get(island);
        if (m == null) return;
        var list = new ArrayList<SmpSculpt.Mob>();
        m.collectMobs(cp, list);
        spawn(level, cp, list);
    }

    static void spawn(ServerLevel level, ChunkPos cp, List<SmpSculpt.Mob> list) {
        if (list.isEmpty()) return;
        var server = level.getServer();
        server.tell(new net.minecraft.server.TickTask(server.getTickCount() + 2, () -> {
            if (level.getChunkSource().getChunkNow(cp.x, cp.z) == null) return;
            for (var d : list) summon(level, d);
        }));
    }

    static net.minecraft.world.entity.Entity summon(ServerLevel level, SmpSculpt.Mob d) {
        EntityType<?> type = null;
        for (String id : d.type().split("\\|")) {
            type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
            if (type != null) break;
        }
        if (type == null) return null;
        if (type.getCategory() == net.minecraft.world.entity.MobCategory.MONSTER && level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return null;
        var e = type.spawn(level, d.pos(), MobSpawnType.STRUCTURE);
        if (!(e instanceof net.minecraft.world.entity.Mob mob)) return e;
        attr(mob, Attributes.MAX_HEALTH, d.health());
        if (d.health() > 0) mob.setHealth((float) d.health());
        attr(mob, Attributes.ATTACK_DAMAGE, d.damage());
        attr(mob, Attributes.SCALE, d.scale());
        if (d.damage() > 0) attr(mob, Attributes.FOLLOW_RANGE, 48);
        if (d.name() != null) { mob.setCustomName(net.minecraft.network.chat.Component.literal(d.name())); mob.setCustomNameVisible(true); }
        if (d.tag() != null) mob.addTag(d.tag());
        if (mob instanceof net.minecraft.world.entity.monster.AbstractIllager && d.health() > 40) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
            mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS));
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
            attr(mob, Attributes.ARMOR, 18);
        }
        if (mob instanceof net.minecraft.world.entity.raid.Raider r) r.setCanJoinRaid(false);
        mob.addTag("tpirateswg_defender");
        if (d.damage() > 0) watch(mob);
        mob.setPersistenceRequired();
        return mob;
    }

    /** O alvo padrão guarda o alcance de fábrica (12 blocos no Vindicador); este enxerga até o alcance configurado. */
    static void watch(net.minecraft.world.entity.Mob mob) {
        if (!mob.getTags().contains("tpirateswg_vigia")) mob.addTag("tpirateswg_vigia");
        mob.targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(mob, net.minecraft.world.entity.player.Player.class, true));
    }

    static void attr(net.minecraft.world.entity.LivingEntity mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var i = mob.getAttribute(a);
        if (i != null && v > 0) i.setBaseValue(v);
    }

    static double fade(double v) { return NaturalIslands.fade(Math.clamp(v, 0, 1)); }
    static Block block(String id, Block fallback) { return SmpSculpt.st(id, fallback).getBlock(); }
}
