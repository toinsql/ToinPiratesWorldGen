package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.mojang.logging.LogUtils;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntBinaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Data-driven, conflict-free placement engine for Larimar, Heliotropio, Americio and Selenio. */
final class SmpOuterSeas {
    private static final Set<String> OUTER_SURFACE_SEAS = Set.of("larimar", "heliotropio", "americio", "selenio");
    private static final List<String> WORKER_FILES = List.of(
            "ilha_01", "ilha_02", "ilha_03", "ilha_04", "ilha_05", "ilha_06");

    record PieceSpec(String model, String ground, int minRadius, int maxRadius,
                     int minInland, int maxInland, int maxSlope, int supportDepth,
                     String supportBlock, int waterline, int turn) {
        String groundMode() { return ground == null || ground.isBlank() ? "land" : ground; }
        int slopeLimit() { return maxSlope > 0 ? maxSlope : 4; }
        int depthLimit() { return supportDepth > 0 ? supportDepth : 8; }
        Block supportMaterial() {
            if (supportBlock == null || supportBlock.isBlank()) return Blocks.COBBLESTONE;
            return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(supportBlock))
                    .orElse(Blocks.COBBLESTONE);
        }
    }

    record Profile(String id, String library, String contour, PieceSpec landmark,
                   List<PieceSpec> cluster, List<PieceSpec> discoveries,
                   int pickDiscoveries, String loot, int villagers) {
        String lib() { return library == null || library.isBlank() ? "salmoura" : library; }
        List<PieceSpec> clusterList() { return cluster == null ? List.of() : cluster; }
        List<PieceSpec> discoveryList() { return discoveries == null ? List.of() : discoveries; }
        String lootTable() {
            return loot == null || loot.isBlank() ? "minecraft:chests/shipwreck_supply" : loot;
        }
    }

    record Placed(SmpRoutes.Site site, String ground, Block support, int supportDepth,
                  boolean isLandmark, String lootTable) {}

    private static final Map<String, Profile> PROFILES = loadProfiles();

    private static Map<String, Profile> loadProfiles() {
        var map = new HashMap<String, Profile>();
        var gson = new Gson();
        for (String file : WORKER_FILES) {
            var stream = SmpOuterSeas.class.getResourceAsStream("/data/tpirateswg/outer_seas/" + file + ".json");
            if (stream == null) continue;
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Profile[] list = gson.fromJson(reader, Profile[].class);
                if (list == null) continue;
                for (var p : list) {
                    if (p == null || p.id == null || p.id.isBlank()) continue;
                    if (map.put(p.id, p) != null)
                        throw new IllegalArgumentException("Duplicate outer_seas profile: " + p.id);
                }
            } catch (Exception e) {
                throw new ExceptionInInitializerError(e);
            }
        }
        LogUtils.getLogger().info("SMP loaded {} outer-sea island profiles", map.size());
        return Map.copyOf(map);
    }

    static boolean isOuterSurface(SmpAtlas.Definition def) {
        return def != null && OUTER_SURFACE_SEAS.contains(def.sea());
    }

    static Profile profile(String id) {
        return PROFILES.get(id);
    }

    static int contourCode(String id) {
        var p = PROFILES.get(id);
        if (p == null || p.contour == null) return 0;
        return switch (p.contour) {
            case "ring" -> SmpTerrain.RING;
            case "star" -> SmpTerrain.STAR;
            case "skull" -> SmpTerrain.SKULL;
            case "whirlpool" -> SmpTerrain.WHIRLPOOL;
            case "hand" -> SmpTerrain.HAND;
            case "split" -> SmpTerrain.SPLIT;
            case "archipelago" -> SmpTerrain.ARCHIPELAGO;
            case "cove" -> SmpTerrain.COVE;
            default -> 0;
        };
    }

    private final Map<NaturalIslands.Island, List<Placed>> plans = new ConcurrentHashMap<>();

    List<Placed> plan(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def,
                      LevelHeightAccessor level, RandomState random) {
        var profile = PROFILES.get(def.id());
        if (profile == null) return List.of();
        return plans.computeIfAbsent(island, key -> solve(gen, key, profile, level, random));
    }

    void beforeVegetation(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def,
                          LevelHeightAccessor level, RandomState random, ChunkAccess chunk) {
        var profile = PROFILES.get(def.id());
        if (profile == null) return;
        var cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX() - island.x()) > island.radius() + 260
                || Math.abs(cp.getMiddleBlockZ() - island.z()) > island.radius() + 260) return;
        for (var placed : plan(gen, island, def, level, random)) {
            var site = placed.site();
            var model = site.model();
            if (Math.abs(site.x() - cp.getMiddleBlockX()) > model.width() / 2 + 8
                    || Math.abs(site.z() - cp.getMiddleBlockZ()) > model.length() / 2 + 8) continue;
            if (!placed.ground().equals("floating") && !placed.ground().equals("submerged")) {
                buildFootings(chunk, site, placed.support(), placed.supportDepth(), placed.ground().equals("tidal"));
            }
            site.draw(chunk);
            if (placed.ground().equals("floating")) moorFloating(chunk, site);
            stockContainers(chunk, site, effectiveLoot(def, placed.lootTable()), island.salt());
            SmpFlashDiscoveries.protectModel(chunk, model,
                    site.x() - model.width() / 2, site.y(), site.z() - model.length() / 2, site.y() + 1);
        }
    }

    /** Post-vegetation tree & foliage shield: clears mod trees invading any outer-surface structure and restores blocks. */
    void afterVegetation(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def,
                         LevelHeightAccessor level, RandomState random, ChunkAccess chunk) {
        var profile = PROFILES.get(def.id());
        if (profile == null) return;
        var cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX() - island.x()) > island.radius() + 260
                || Math.abs(cp.getMiddleBlockZ() - island.z()) > island.radius() + 260) return;
        var pos = new BlockPos.MutableBlockPos();
        int cMinX = cp.getMinBlockX(), cMaxX = cp.getMaxBlockX();
        int cMinZ = cp.getMinBlockZ(), cMaxZ = cp.getMaxBlockZ();
        for (var placed : plan(gen, island, def, level, random)) {
            var site = placed.site();
            var model = site.model();
            int ox = site.x() - model.width() / 2;
            int oz = site.z() - model.length() / 2;
            int pad = 2;
            int x0 = Math.max(cMinX, ox - pad);
            int x1 = Math.min(cMaxX, ox + model.width() - 1 + pad);
            int z0 = Math.max(cMinZ, oz - pad);
            int z1 = Math.min(cMaxZ, oz + model.length() - 1 + pad);
            if (x0 > x1 || z0 > z1) continue;
            int mh = 8;
            for (var c : model.cells()) if (c.y() > mh) mh = c.y();
            int y0 = Math.max(chunk.getMinBuildHeight() + 1, site.y());
            int y1 = Math.min(chunk.getMaxBuildHeight() - 1, site.y() + mh + 4);
            for (int bx = x0; bx <= x1; bx++) {
                for (int bz = z0; bz <= z1; bz++) {
                    for (int by = y0; by <= y1; by++) {
                        var st = chunk.getBlockState(pos.set(bx, by, bz));
                        if (isIntrudingVegetation(st)) {
                            chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                        }
                    }
                }
            }
            site.draw(chunk);
        }
    }

    private static boolean isIntrudingVegetation(BlockState state) {
        if (state.isAir()) return false;
        return state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.WART_BLOCKS)
                || state.is(Blocks.MANGROVE_ROOTS)
                || state.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || state.is(Blocks.BAMBOO)
                || state.is(Blocks.BAMBOO_SAPLING)
                || state.is(Blocks.VINE)
                || state.is(Blocks.SNOW);
    }

    private static String effectiveLoot(SmpAtlas.Definition def, String configured) {
        if (configured != null && !configured.equals("minecraft:chests/shipwreck_supply")) return configured;
        return switch (def.sea()) {
            case "americio", "selenio" -> "minecraft:chests/ancient_city";
            case "heliotropio" -> "minecraft:chests/bastion_treasure";
            default -> "minecraft:chests/igloo_chest";
        };
    }

    /** Spawns persistent, escalating hostile defenders around outer-surface landmarks and discoveries. */
    static void spawnDefenders(ServerLevel level, NaturalChunkGenerator gen, NaturalIslands.Island island,
                               SmpAtlas.Definition def, ChunkPos cp) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        var profile = PROFILES.get(def.id());
        if (profile == null) return;
        int tier = switch (def.sea()) {
            case "americio", "selenio" -> 3;
            case "heliotropio" -> 2;
            default -> 1;
        };
        var sites = gen.outerSeas.plan(gen, island, def, level, level.getChunkSource().randomState());
        for (var placed : sites) {
            var site = placed.site();
            var centerChunk = new ChunkPos(site.x() >> 4, site.z() >> 4);
            if (!cp.equals(centerChunk)) continue;
            int count = placed.isLandmark() ? (tier == 3 ? 6 : tier == 2 ? 5 : 4) : (tier >= 2 ? 2 : 1);
            var server = level.getServer();
            server.tell(new net.minecraft.server.TickTask(server.getTickCount() + 2, () -> {
                var active = level.getChunkSource().getChunkNow(cp.x, cp.z);
                if (active == null) return;
                var rng = new SplittableRandom(island.salt() ^ cp.toLong() ^ site.name().hashCode());
                int span = Math.max(8, Math.max(site.model().width(), site.model().length()) / 2 + 3);
                for (int i = 0; i < count; i++) {
                    double ang = (Math.TAU * i / count) + rng.nextDouble(-0.3, 0.3);
                    int dist = Math.min(7, span);
                    int sx = site.x() + (int) Math.round(Math.cos(ang) * dist);
                    int sz = site.z() + (int) Math.round(Math.sin(ang) * dist);
                    if ((sx >> 4) != cp.x || (sz >> 4) != cp.z) {
                        sx = cp.getBlockX(3 + rng.nextInt(10));
                        sz = cp.getBlockZ(3 + rng.nextInt(10));
                    }
                    int sy = active.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx & 15, sz & 15) + 1;
                    if (sy < 63 && !placed.ground().equals("submerged")) continue;
                    var feet = new BlockPos(sx, Math.max(sy, site.y() + 1), sz);
                    var type = pickDefender(def.id(), def.sea(), placed.ground(), tier, i, rng);
                    var entity = type.spawn(level, feet, MobSpawnType.STRUCTURE);
                    if (entity instanceof Mob mob) {
                        equipDefender(mob, tier, i);
                        mob.addTag("tpirateswg_defender");
                        mob.addTag("tpirateswg_" + def.id());
                        if (placed.isLandmark() && i == 0 && def.id().equals("santuario_da_asa_norte")) {
                            boolean north = def.id().equals("santuario_da_asa_norte");
                            mob.addTag(north ? SmpAngelPieces.TAG_BOSS_SILENCIO : SmpAngelPieces.TAG_BOSS_RUINA);
                            mob.setCustomName(net.minecraft.network.chat.Component.literal(
                                    north ? "§bGuardião da Asa do Silêncio" : "§2Guardião da Asa da Ruína"));
                            mob.setCustomNameVisible(true);
                            mob.setGlowingTag(true);
                            var hp = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                            if (hp != null) { hp.setBaseValue(140.0); mob.setHealth(140.0f); }
                            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
                        }
                        mob.setPersistenceRequired();
                    }
                }
            }));
        }
    }

    private static EntityType<? extends Mob> pickDefender(String id, String sea, String ground, int tier,
                                                          int idx, SplittableRandom rng) {
        if (id.equals("ilha_do_warden") && idx == 0) return EntityType.WARDEN;
        if (ground.equals("submerged") || id.contains("submers") || id.contains("subaquat")
                || id.equals("ilha_de_poseidon") || id.equals("ilha_das_profundezas")) {
            return idx == 0 && tier >= 2 ? EntityType.ELDER_GUARDIAN : (idx % 2 == 0 ? EntityType.GUARDIAN : EntityType.DROWNED);
        }
        if (id.contains("aranha") || id.contains("inseto")) return idx % 2 == 0 ? EntityType.CAVE_SPIDER : EntityType.SPIDER;
        if (id.contains("vulcao") || id.contains("fogo") || id.contains("queimada")) {
            return idx % 3 == 0 ? EntityType.WITHER_SKELETON : (idx % 3 == 1 ? EntityType.BLAZE : EntityType.PIGLIN_BRUTE);
        }
        if (id.contains("deserto") || id.contains("egito") || id.contains("cactos") || id.contains("oeste") || id.contains("areia")) {
            return idx % 3 == 0 ? EntityType.HUSK : (idx % 3 == 1 ? EntityType.PILLAGER : EntityType.VINDICATOR);
        }
        if (id.contains("zumbi") || id.contains("morta") || id.contains("hospital") || id.contains("fantasma")) {
            return idx % 3 == 0 ? EntityType.WITHER_SKELETON : (idx % 3 == 1 ? EntityType.WITCH : EntityType.ZOMBIE);
        }
        if (id.contains("vampiro") || id.contains("castelo_negro") || id.contains("halloween") || id.contains("olhos") || id.contains("eclipse")) {
            return idx == 0 ? EntityType.EVOKER : (idx % 2 == 0 ? EntityType.VINDICATOR : EntityType.WITHER_SKELETON);
        }
        if (tier == 3) {
            return switch (idx % 4) {
                case 0 -> EntityType.EVOKER;
                case 1 -> EntityType.WITHER_SKELETON;
                case 2 -> EntityType.VINDICATOR;
                default -> EntityType.STRAY;
            };
        }
        if (tier == 2) {
            return switch (idx % 4) {
                case 0 -> EntityType.EVOKER;
                case 1 -> EntityType.VINDICATOR;
                case 2 -> EntityType.WITCH;
                default -> EntityType.BOGGED;
            };
        }
        return switch (idx % 4) {
            case 0 -> EntityType.VINDICATOR;
            case 1 -> EntityType.STRAY;
            case 2 -> EntityType.PILLAGER;
            default -> EntityType.WITCH;
        };
    }

    private static void equipDefender(Mob mob, int tier, int idx) {
        if (mob.getType() == EntityType.WARDEN || mob.getType() == EntityType.ELDER_GUARDIAN
                || mob.getType() == EntityType.GUARDIAN || mob.getType() == EntityType.BLAZE
                || mob.getType() == EntityType.CAVE_SPIDER || mob.getType() == EntityType.SPIDER) return;
        if (tier >= 3) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            if (mob.getType() == EntityType.WITHER_SKELETON || mob.getType() == EntityType.ZOMBIE) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
            }
        } else if (tier == 2) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            if (mob.getType() == EntityType.ZOMBIE || mob.getType() == EntityType.HUSK) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            }
        } else if (idx == 0) {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CHAINMAIL_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
        }
    }

    static void spawnVillagers(ServerLevel level, NaturalChunkGenerator gen, NaturalIslands.Island island,
                               SmpAtlas.Definition def, ChunkPos cp) {
        var profile = PROFILES.get(def.id());
        if (profile == null || profile.villagers <= 0) return;
        var sites = gen.outerSeas.plan(gen, island, def, level, level.getChunkSource().randomState());
        for (var placed : sites) {
            var site = placed.site();
            if (Math.abs(cp.getMiddleBlockX() - site.x()) > site.model().width() / 2 + 16
                    || Math.abs(cp.getMiddleBlockZ() - site.z()) > site.model().length() / 2 + 16) continue;
            for (var cell : site.model().cells()) {
                if (!(cell.state().getBlock() instanceof BedBlock)
                        || cell.state().getValue(BedBlock.PART) != BedPart.FOOT) continue;
                var bed = site.at(cell);
                if (!cp.equals(new ChunkPos(bed))) continue;
                var server = level.getServer();
                server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () -> {
                    var active = level.getChunkSource().getChunkNow(cp.x, cp.z);
                    if (active == null || !active.getBlockState(bed).is(cell.state().getBlock())) return;
                    for (var dir : Direction.Plane.HORIZONTAL) {
                        var feet = bed.relative(dir);
                        if (!cp.equals(new ChunkPos(feet))) continue;
                        var floor = feet.below();
                        var box = EntityType.VILLAGER.getDimensions().makeBoundingBox(
                                feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
                        if (!active.getBlockState(floor).isFaceSturdy(active, floor, Direction.UP)
                                || !active.getBlockState(feet).getFluidState().isEmpty()
                                || !level.noCollision(box) || !level.getEntities(null, box).isEmpty()) continue;
                        var mob = EntityType.VILLAGER.spawn(level, feet, MobSpawnType.STRUCTURE);
                        if (mob != null) {
                            mob.addTag("tpirateswg_" + def.id() + "_resident");
                            mob.setPersistenceRequired();
                        }
                        break;
                    }
                }));
            }
        }
    }

    private static List<Placed> solve(NaturalChunkGenerator gen, NaturalIslands.Island island, Profile profile,
                                      LevelHeightAccessor level, RandomState random) {
        var rng = new SplittableRandom(island.salt() ^ profile.id.hashCode() ^ 0x4F55544552L);
        var terrain = new SmpRouteHeights(gen, level, random);
        var bedCache = new HashMap<Long, Integer>();
        IntBinaryOperator seabed = (x, z) -> bedCache.computeIfAbsent(ChunkPos.asLong(x, z),
                k -> gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random) - 1);
        var result = new ArrayList<Placed>();
        int anchorX = island.x(), anchorZ = island.z();

        if (profile.landmark != null) {
            var lm = fitPiece(gen, island, profile, profile.landmark, anchorX, anchorZ,
                    true, terrain, seabed, result, rng, 0.0);
            if (lm != null) {
                result.add(lm);
                anchorX = lm.site().x();
                anchorZ = lm.site().z();
                LogUtils.getLogger().warn("SMP Outer landmark {} {} x={} y={} z={} turn={}",
                        profile.id, profile.landmark.model, anchorX, lm.site().y(), anchorZ, lm.site().turn());
            } else {
                LogUtils.getLogger().warn("SMP Outer missing landmark {} {}", profile.id, profile.landmark.model);
            }
        }

        var cluster = profile.clusterList();
        double baseAngle = rng.nextDouble(Math.TAU);
        for (int i = 0; i < cluster.size(); i++) {
            double sector = baseAngle + Math.TAU * i / Math.max(1, cluster.size());
            var p = fitPiece(gen, island, profile, cluster.get(i), anchorX, anchorZ,
                    false, terrain, seabed, result, rng, sector);
            if (p != null) result.add(p);
        }

        var pool = new ArrayList<>(profile.discoveryList());
        if (profile.pickDiscoveries > 0 && profile.pickDiscoveries < pool.size()) {
            Collections.shuffle(pool, new Random(island.salt() ^ 0x524550454154L));
        }
        int limit = profile.pickDiscoveries > 0 ? Math.min(profile.pickDiscoveries, pool.size()) : pool.size();
        int fittedDiscoveries = 0;
        for (int i = 0; i < pool.size() && fittedDiscoveries < limit; i++) {
            double sector = baseAngle + 0.37 + Math.TAU * i / Math.max(1, pool.size());
            var p = fitPiece(gen, island, profile, pool.get(i), anchorX, anchorZ,
                    false, terrain, seabed, result, rng, sector);
            if (p != null) {
                result.add(p);
                fittedDiscoveries++;
            }
        }
        LogUtils.getLogger().warn("SMP Outer {} placed {}/{} structures (anchor {},{})",
                profile.id, result.size(),
                (profile.landmark != null ? 1 : 0) + cluster.size() + limit, anchorX, anchorZ);
        return List.copyOf(result);
    }

    private static Placed fitPiece(NaturalChunkGenerator gen, NaturalIslands.Island island, Profile profile,
                                   PieceSpec spec, int anchorX, int anchorZ, boolean isLandmark,
                                   SmpRouteHeights terrain, IntBinaryOperator seabed,
                                   List<Placed> existing, SplittableRandom rng, double sector) {
        String mode = spec.groundMode();
        int attempts = isLandmark ? 420 : 280;
        int minR = spec.minRadius > 0 ? spec.minRadius : (isLandmark ? 0 : 48);
        int maxR = spec.maxRadius > minR ? spec.maxRadius
                : (isLandmark ? Math.max(140, (int) (island.radius() * 0.55))
                : Math.max(minR + 80, (int) (island.radius() * 0.85)));
        if (mode.equals("coast") || mode.equals("tidal") || mode.equals("floating") || mode.equals("submerged")) {
            maxR = Math.max(maxR, (int) island.radius() + 120);
        }

        var remade = SmpRemake.of(gen.naturalBiomes(), island);
        Placed best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (int n = 0; n < attempts; n++) {
            int turn = spec.turn >= 0 && spec.turn <= 3 ? spec.turn : rng.nextInt(4);
            var model = SmpModels.outer(profile.lib(), spec.model, turn);
            if (model == null) model = SmpModels.coastal(spec.model, turn);
            if (model == null) {
                LogUtils.getLogger().warn("SMP Outer missing model {}:{}", profile.lib(), spec.model);
                return null;
            }
            int x, z;
            if (isLandmark && (mode.equals("coast") || mode.equals("tidal") || mode.equals("floating"))) {
                // Search southern approach arc first so arrival from the sea reveals the landmark.
                double arc = n < attempts / 2 ? Math.PI * 0.5 + rng.nextDouble(-0.9, 0.9) : rng.nextDouble(Math.TAU);
                double targetR = mode.equals("floating") ? island.radius() * rng.nextDouble(0.85, 1.15)
                        : island.radius() * rng.nextDouble(0.45, 0.98);
                x = island.x() + (int) Math.round(targetR * Math.cos(arc));
                z = island.z() + (int) Math.round(targetR * Math.sin(arc));
            } else {
                double angle = n < attempts / 2 ? sector + rng.nextDouble(-0.65, 0.65) : rng.nextDouble(Math.TAU);
                int r = minR == maxR ? minR : rng.nextInt(minR, maxR + 1);
                x = anchorX + (int) Math.round(r * Math.cos(angle));
                z = anchorZ + (int) Math.round(r * Math.sin(angle));
            }
            if (!gen.naturalBiomes().layout().cellAt((x & ~15) + 8, (z & ~15) + 8).equals(island)) continue;
            var testModel = model;
            if (existing.stream().anyMatch(other -> other.site().overlaps(x, z, testModel))) continue;

            double inland = island.interior(x, z);
            // Nas ilhas refeitas, a costa ja diz onde nao ha agua: evita medir milhares de colunas de ruido a toa.
            if (remade != null && (mode.equals("floating") && inland > 6 || mode.equals("tidal") && Math.abs(inland) > 34)) continue;
            int y = switch (mode) {
                case "floating" -> openWater(model, x, z, seabed) ? 63 - spec.waterline : Integer.MIN_VALUE;
                case "submerged" -> submergedFloor(model, x, z, seabed, spec.slopeLimit());
                case "tidal" -> tidalFloor(model, x, z, seabed);
                default -> {
                    int minIn = spec.minInland > 0 ? spec.minInland : Math.max(12, Math.max(model.width(), model.length()) / 2 + 4);
                    if (inland < minIn) yield Integer.MIN_VALUE;
                    if (spec.maxInland > 0 && inland > spec.maxInland && n < attempts * 2 / 3) yield Integer.MIN_VALUE;
                    yield dryFloor(model, x, z, terrain, spec.slopeLimit());
                }
            };
            if (y == Integer.MIN_VALUE) continue;

            double score = switch (mode) {
                case "peak" -> -y * 3.0 + Math.hypot(x - island.x(), z - island.z()) * 0.08;
                case "coast" -> Math.abs(inland - 45.0) * 2.0 + Math.abs(y - 70) * 1.5;
                default -> Math.hypot(x - anchorX, z - anchorZ) * 0.05;
            };
            if (score < bestScore) {
                bestScore = score;
                best = new Placed(new SmpRoutes.Site(spec.model, x, y, z, turn, model),
                        mode, spec.supportMaterial(), spec.depthLimit(), isLandmark, profile.lootTable());
                if (!mode.equals("peak") && !mode.equals("coast") && n > 16) break;
            }
        }
        return best;
    }

    private static int dryFloor(SmpModels.Model model, int x, int z, SmpRouteHeights terrain, int maxSlope) {
        int lo = 320, hi = -64;
        int hw = Math.max(1, model.width() / 2), hl = Math.max(1, model.length() / 2);
        for (int dx : new int[]{-hw, 0, hw}) {
            for (int dz : new int[]{-hl, 0, hl}) {
                int h = terrain.at(x + dx, z + dz);
                if (h < 64 || h > 260) return Integer.MIN_VALUE;
                lo = Math.min(lo, h);
                hi = Math.max(hi, h);
                if (hi - lo > maxSlope) return Integer.MIN_VALUE;
            }
        }
        return hi;
    }

    private static int tidalFloor(SmpModels.Model model, int x, int z, IntBinaryOperator seabed) {
        int center = seabed.applyAsInt(x, z);
        if (center < 48 || center > 63) return Integer.MIN_VALUE;
        int hw = Math.max(1, model.width() / 2), hl = Math.max(1, model.length() / 2);
        for (int dx : new int[]{-hw, hw}) {
            for (int dz : new int[]{-hl, hl}) {
                int h = seabed.applyAsInt(x + dx, z + dz);
                if (h < 45 || h > 65) return Integer.MIN_VALUE;
            }
        }
        return 63;
    }

    private static int submergedFloor(SmpModels.Model model, int x, int z, IntBinaryOperator seabed, int maxSlope) {
        int lo = 320, hi = -64;
        int hw = Math.max(1, model.width() / 2), hl = Math.max(1, model.length() / 2);
        for (int dx : new int[]{-hw, 0, hw}) {
            for (int dz : new int[]{-hl, 0, hl}) {
                int h = seabed.applyAsInt(x + dx, z + dz);
                if (h < 34 || h > 56) return Integer.MIN_VALUE;
                lo = Math.min(lo, h);
                hi = Math.max(hi, h);
                if (hi - lo > maxSlope + 2) return Integer.MIN_VALUE;
            }
        }
        return lo + 1;
    }

    private static boolean openWater(SmpModels.Model model, int x, int z, IntBinaryOperator seabed) {
        int hw = model.width() / 2 + 4, hl = model.length() / 2 + 4;
        for (int dx : new int[]{-hw, 0, hw}) {
            for (int dz : new int[]{-hl, 0, hl}) {
                if (seabed.applyAsInt(x + dx, z + dz) > 56) return false;
            }
        }
        return true;
    }

    private static void buildFootings(ChunkAccess chunk, SmpRoutes.Site site, Block material, int maxDepth, boolean tidal) {
        var cp = chunk.getPos();
        var guard = new HashMap<Long, BlockState>();
        var state = material.defaultBlockState();
        for (var cell : site.model().cells()) {
            if (cell.y() != 0 || cell.state().isAir()) continue;
            var foot = site.at(cell).below();
            if (!cp.equals(new ChunkPos(foot))) continue;
            int depthLimit = tidal ? 16 : maxDepth;
            for (int d = 0; d < depthLimit; d++) {
                var p = foot.below(d);
                if (p.getY() <= chunk.getMinBuildHeight() + 1) break;
                var cur = chunk.getBlockState(p);
                if (cur.isFaceSturdy(chunk, p, Direction.UP) && !cur.is(Blocks.WATER)) break;
                chunk.setBlockState(p, state, false);
                guard.put(p.asLong(), state);
            }
        }
        SmpFlashDiscoveries.protect(chunk, guard);
    }

    private static void moorFloating(ChunkAccess chunk, SmpRoutes.Site site) {
        var cp = chunk.getPos();
        var top = new BlockPos(site.x(), site.y() - 1, site.z());
        if (!cp.equals(new ChunkPos(top))) return;
        var chain = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.WATERLOGGED, true);
        var guard = new HashMap<Long, BlockState>();
        for (var p = top; p.getY() > chunk.getMinBuildHeight() + 2; p = p.below()) {
            var cur = chunk.getBlockState(p);
            if (!cur.is(Blocks.WATER) && !cur.isAir()) break;
            chunk.setBlockState(p, chain, false);
            guard.put(p.asLong(), chain);
        }
        SmpFlashDiscoveries.protect(chunk, guard);
    }

    private static void stockContainers(ChunkAccess chunk, SmpRoutes.Site site, String lootTable, long salt) {
        if (!(chunk instanceof ProtoChunk)) return;
        var cp = chunk.getPos();
        int stocked = 0;
        for (var cell : site.model().cells()) {
            boolean chest = cell.state().is(Blocks.CHEST);
            if (!chest && !cell.state().is(Blocks.BARREL)) continue;
            var pos = site.at(cell);
            if (cp.equals(new ChunkPos(pos))) {
                var tag = new CompoundTag();
                tag.putString("id", chest ? "minecraft:chest" : "minecraft:barrel");
                tag.putInt("x", pos.getX());
                tag.putInt("y", pos.getY());
                tag.putInt("z", pos.getZ());
                tag.putString("LootTable", lootTable);
                tag.putLong("LootTableSeed", salt ^ pos.asLong());
                chunk.setBlockEntityNbt(tag);
            }
            if (++stocked >= 3) return;
        }
    }
}
