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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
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
            stockContainers(chunk, site, placed.lootTable(), island.salt());
            SmpFlashDiscoveries.protectModel(chunk, model,
                    site.x() - model.width() / 2, site.y(), site.z() - model.length() / 2, site.y() + 1);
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
