package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/** Structure placement, anti-tree shield, Ignis Core Boss and Sky landmarks for Inferno & Sky realms. */
final class SmpSkyHell {
    static final String LIB = "sky_hell";
    private static final int HELL_GRID = 256;

    record Placed(SmpRoutes.Site site, Block support, int supportDepth, String lootTable, boolean isBossCore) {}

    private final Map<NaturalIslands.Island, List<Placed>> skyPlans = new ConcurrentHashMap<>();

    // --- HELL PLACEMENT (5 concentric rings: common structures in 8..11, ONLY Ignis Burning Arena in 12) ---
    List<Placed> hellNear(NaturalBiomeSource src, ChunkPos cp) {
        var chart = src.chart();
        if (chart == null || chart.atlas.version() != 2) return List.of();
        int cx = cp.getMiddleBlockX(), cz = cp.getMiddleBlockZ();
        var list = new ArrayList<Placed>();

        // 1. Core Ignis Burning Arena — ONLY structure in Nucleo (centered at hellCoreX, 66, hellCoreZ)
        if (Math.abs(cx - chart.hellCoreX) <= 64 && Math.abs(cz - chart.hellCoreZ) <= 64) {
            var arena = SmpModels.outer(LIB, "burning_arena", 0);
            if (arena != null) {
                list.add(new Placed(new SmpRoutes.Site("burning_arena", chart.hellCoreX, 66, chart.hellCoreZ, 0, arena),
                        Blocks.BLACKSTONE, 10, "minecraft:chests/bastion_treasure", true));
            }
            return list;
        }

        // 2. A chegada e o gemeo da cratera do Vulcao (SmpVolcanoGate); sem pier nem arco de retorno.
        int pierX = chart.hellEntryX, pierZ = chart.hellEntryZ;

        // 3. Common ring structures on a deterministic 256-block grid across outer rings (8..11) ONLY
        int gx0 = Math.floorDiv(cx - 48, HELL_GRID);
        int gx1 = Math.floorDiv(cx + 48, HELL_GRID);
        int gz0 = Math.floorDiv(cz - 48, HELL_GRID);
        int gz1 = Math.floorDiv(cz + 48, HELL_GRID);
        for (int gx = gx0; gx <= gx1; gx++) {
            for (int gz = gz0; gz <= gz1; gz++) {
                long cellSalt = (gx * 341873128712L) ^ (gz * 132897987541L) ^ 0x48454C4CL;
                var rng = new SplittableRandom(cellSalt);
                int roll = rng.nextInt(100);
                int sx = gx * HELL_GRID + 48 + rng.nextInt(HELL_GRID - 96);
                int sz = gz * HELL_GRID + 48 + rng.nextInt(HELL_GRID - 96);
                int region = chart.regionAt(sx, sz);
                if (region < 8 || region > 11) continue; // NEVER inside Core (12)
                var ringData = SmpSkyHellData.hell(region);
                int density = ringData != null && ringData.density() > 0 ? Math.min(90, ringData.density()) : 42;
                if (roll >= density) continue; // share of 256-block grid cells with a common Nether structure
                double distCore = Math.hypot(sx - chart.hellCoreX, sz - chart.hellCoreZ);
                if (distCore > SmpAtlas.HELL_RADIUS - 120 || distCore < SmpAtlas.HELL_RING + 80) continue;
                // Never block the Straight Lava River or its canyon banks or arrival pier!
                if (Math.abs(sx - chart.hellCoreX) < SmpAtlas.HELL_RIVER_HALF_WIDTH + 75
                        && sz >= chart.hellCoreZ + 120 && sz <= chart.hellEntryZ) continue;
                if (SmpVolcanoGate.inHellGorge(chart, sx, sz)) continue;

                var col = SmpTerrain.column(src, sx, sz);
                if (col.top() < 65 || col.top() > 96) continue;
                SmpSkyHellData.HellModel picked = ringData != null ? pickHellData(ringData, rng) : null;
                String modelName = picked != null ? picked.model() : pickHellModel(region, rng);
                int turn = rng.nextInt(4);
                var model = SmpModels.outer(picked != null ? picked.lib() : LIB, modelName, turn);
                if (model == null) continue;
                if (Math.abs(sx - cx) > model.width() / 2 + 20 || Math.abs(sz - cz) > model.length() / 2 + 20) continue;
                // Check corners stay on solid Nether land (not hanging over open lava)
                int hw = Math.max(4, model.width() / 2 - 2), hl = Math.max(4, model.length() / 2 - 2);
                if (SmpTerrain.column(src, sx - hw, sz - hl).top() < 63
                        || SmpTerrain.column(src, sx + hw, sz + hl).top() < 63) continue;
                Block sup = region == 9 ? Blocks.BASALT : (region == 11 ? Blocks.BLACKSTONE : Blocks.NETHER_BRICKS);
                String loot = region == 11 ? "minecraft:chests/bastion_treasure"
                        : (region == 8 ? "minecraft:chests/bastion_other" : "minecraft:chests/nether_bridge");
                if (picked != null) {
                    sup = SmpSkyHellData.block(picked.support(), sup);
                    if (picked.loot() != null && !picked.loot().isBlank()) loot = picked.loot();
                }
                list.add(new Placed(new SmpRoutes.Site(modelName, sx, SmpHell.floor(src, sx, sz) + 1, sz, turn, model),
                        sup, 10, loot, false));
            }
        }
        return list;
    }

    /** Caixas dos modelos fixos que tocam a area. */
    List<net.minecraft.world.level.levelgen.structure.BoundingBox> hellIn(NaturalBiomeSource src,
            net.minecraft.world.level.levelgen.structure.BoundingBox area) {
        var seen = new java.util.HashMap<Long, net.minecraft.world.level.levelgen.structure.BoundingBox>();
        for (int x = area.minX() - 32; x <= area.maxX() + 32; x += 32) for (int z = area.minZ() - 32; z <= area.maxZ() + 32; z += 32)
            for (var p : hellNear(src, new ChunkPos(x >> 4, z >> 4)))
                seen.putIfAbsent(BlockPos.asLong(p.site().x(), 0, p.site().z()), box(p));
        return List.copyOf(seen.values());
    }

    static net.minecraft.world.level.levelgen.structure.BoundingBox box(Placed p) {
        var s = p.site();
        var m = s.model();
        int top = 6;
        for (var c : m.cells()) if (c.y() > top) top = c.y();
        int x = s.x() - m.width() / 2, z = s.z() - m.length() / 2;
        return new net.minecraft.world.level.levelgen.structure.BoundingBox(x, s.y(), z, x + m.width() - 1, s.y() + top, z + m.length() - 1);
    }

    private static SmpSkyHellData.HellModel pickHellData(SmpSkyHellData.HellRing ring, SplittableRandom rng) {
        var models = ring.modelList();
        if (models.isEmpty()) return null;
        int total = 0;
        for (var m : models) total += m.w();
        int roll = rng.nextInt(total);
        for (var m : models) {
            roll -= m.w();
            if (roll < 0) return m;
        }
        return models.get(models.size() - 1);
    }

    private static String pickHellModel(int region, SplittableRandom rng) {
        return switch (region) {
            case 8 -> switch (rng.nextInt(5)) {
                case 0 -> "hell_nether_port";
                case 1 -> "hell_piglin_house1";
                case 2 -> "hell_piglin_house2";
                case 3 -> "hell_crimson_tower";
                default -> "hell_piglin_bank";
            };
            case 9 -> switch (rng.nextInt(4)) {
                case 0 -> "hell_blaze_shrine";
                case 1 -> "hell_basalt_tower";
                case 2 -> "hell_basalt_fort";
                default -> "hell_magma_arena";
            };
            case 10 -> switch (rng.nextInt(4)) {
                case 0 -> "hell_soul_tower";
                case 1 -> "hell_graveyard";
                case 2 -> "hell_soul_keep";
                default -> "hell_soul_arena";
            };
            default -> switch (rng.nextInt(4)) {
                case 0 -> "hell_limbo_fort";
                case 1 -> "hell_limbo_tower";
                case 2 -> "hell_limbo_jail";
                default -> "hell_limbo_vault";
            };
        };
    }

    // --- SKY PLACEMENT (16 playable landmarks + lightweight discoveries on clustered biome islands) ---
    List<Placed> skyPlan(NaturalBiomeSource src, NaturalIslands.Island island, SmpAtlas.Definition def) {
        if (def == null) return List.of();
        return skyPlans.computeIfAbsent(island, key -> solveSky(src, key, def));
    }

    private static List<Placed> solveSky(NaturalBiomeSource src, NaturalIslands.Island island, SmpAtlas.Definition def) {
        var result = new ArrayList<Placed>();
        var rng = new SplittableRandom(island.salt() ^ def.id().hashCode() ^ 0x534B59L);
        String id = def.id();
        String loot = def.sea().equals("afrodite") ? "minecraft:chests/end_city_treasure"
                : (def.sea().equals("branco") ? "minecraft:chests/ancient_city" : "minecraft:chests/bastion_treasure");
        Block support = def.sea().equals("afrodite") ? Blocks.SMOOTH_QUARTZ
                : (def.preferred().getPath().contains("snow") ? Blocks.SNOW_BLOCK : Blocks.STONE_BRICKS);

        var data = SmpSkyHellData.sky(id);
        if (data != null) {
            String dataLoot = data.loot() != null && !data.loot().isBlank() ? data.loot() : loot;
            for (var p : data.pieceList()) placeData(src, island, p, p.dx(), p.dz(), support, dataLoot, result);
            var pool = new ArrayList<>(data.discoveryList());
            int want = data.pickDiscoveries() > 0 ? Math.min(data.pickDiscoveries(), pool.size()) : pool.size();
            for (int placed = 0; placed < want && !pool.isEmpty(); ) {
                var p = pool.remove(rng.nextInt(pool.size()));
                int before = result.size();
                int lo = Math.max(0, p.minRadius());
                int hi = Math.max(lo + 1, p.maxRadius() > 0 ? p.maxRadius() : (int) (island.radius() * 0.8));
                for (int attempt = 0; attempt < 24 && result.size() == before; attempt++) {
                    double ang = rng.nextDouble(Math.TAU);
                    int r = lo + rng.nextInt(hi - lo);
                    placeData(src, island, p, (int) (r * Math.cos(ang)), (int) (r * Math.sin(ang)), support, dataLoot, result);
                }
                if (result.size() > before) placed++;
            }
            return List.copyOf(result);
        }

        if (def.repeatable()) {
            // Clustered biome island: 1-2 light scenic structures so each floating archipelago feels alive & fast
            String m1 = pickClusterSkyModel(id, rng);
            placeOnSkyIsland(src, island, m1, 0, 0, rng.nextInt(4), support, loot, false, result);
            if (island.radius() >= 125) {
                String m2 = pickClusterSkyModel(id, rng);
                double ang = rng.nextDouble(Math.TAU);
                int r = (int) (island.radius() * 0.45);
                placeOnSkyIsland(src, island, m2, (int) (r * Math.cos(ang)), (int) (r * Math.sin(ang)),
                        rng.nextInt(4), support, loot, false, result);
            }
            return List.copyOf(result);
        }

        // Unique playable Sky landmarks
        switch (id) {
            case "porto_celeste" -> {
                placeOnSkyIsland(src, island, "sky_porto_celeste", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
                placeOnSkyIsland(src, island, "sky_white_house", 58, -42, 1, Blocks.STONE_BRICKS, loot, false, result);
                placeOnSkyIsland(src, island, "sky_small_tower", -54, 46, 2, Blocks.STONE_BRICKS, loot, false, result);
            }
            case "ilha_dos_aeronautas" -> {
                placeOnSkyIsland(src, island, "sky_diorite_house", 0, 0, 0, Blocks.CALCITE, loot, false, result);
                placeFloatingSky(island, "sky_whale_small", 76, 24, 154, 1, loot, result);
                placeOnSkyIsland(src, island, "sky_small_tower", -52, -38, 3, Blocks.CALCITE, loot, false, result);
            }
            case "ilha_rosquinha" -> {
                int rim = (int) (island.radius() * 0.68);
                placeOnSkyIsland(src, island, "sky_large_tower", rim, 0, 0, Blocks.STONE_BRICKS, loot, false, result);
                placeOnSkyIsland(src, island, "sky_calcite_house", -rim, 0, 2, Blocks.CALCITE, loot, false, result);
                placeOnSkyIsland(src, island, "sky_small_tower", 0, rim, 1, Blocks.STONE_BRICKS, loot, false, result);
            }
            case "cidade_dourada_celeste" -> {
                placeOnSkyIsland(src, island, "sky_white_house", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
                placeOnSkyIsland(src, island, "sky_castle_tower", 58, 36, 1, Blocks.GOLD_BLOCK, loot, false, result);
                placeOnSkyIsland(src, island, "sky_calcite_house", -56, 30, 2, Blocks.SMOOTH_QUARTZ, loot, false, result);
                placeOnSkyIsland(src, island, "sky_small_oak_house", 0, -64, 3, Blocks.STONE_BRICKS, loot, false, result);
            }
            case "inicio_do_arco_iris", "final_do_arco_iris" -> {
                placeOnSkyIsland(src, island, "sky_rainbow_arch", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
                placeOnSkyIsland(src, island, id.startsWith("inicio") ? "sky_cherry_river" : "sky_leaf_hollow",
                        48, -32, 1, Blocks.SMOOTH_QUARTZ, loot, false, result);
            }
            case "ilha_do_deus_do_mar_claro", "ilha_do_deus_do_mar_branco" -> {
                placeOnSkyIsland(src, island, "sky_god_gate", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
                placeOnSkyIsland(src, island, id.contains("claro") ? "sky_castle_tower" : "sky_castle_ruin",
                        56, 44, 2, Blocks.SMOOTH_QUARTZ, loot, false, result);
            }
            case "ilha_da_lua" -> {
                // Hollow moon sphere is generated by SmpTerrain; place observatory tower perched on top!
                var col = SmpTerrain.column(src, island.x(), island.z());
                placeFloatingSky(island, "sky_small_tower", 0, 0, Math.min(245, col.top() + 1), 0, loot, result);
            }
            case "arena_celestial" ->
                    placeOnSkyIsland(src, island, "sky_arena", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
            case "arena_glacial" ->
                    placeOnSkyIsland(src, island, "ice_arena", 0, 0, 0, Blocks.PACKED_ICE, loot, false, result);
            case "ilha_das_baleias_voadoras" -> {
                placeOnSkyIsland(src, island, "sky_castle_tower", 0, 0, 0, Blocks.STONE_BRICKS, loot, false, result);
                placeFloatingSky(island, "sky_whale_1", 82, -20, 162, 0, loot, result);
                placeFloatingSky(island, "sky_whale_2", -84, 34, 174, 2, loot, result);
                placeFloatingSky(island, "sky_whale_small", 12, 88, 156, 1, loot, result);
            }
            case "estaleiro_das_nuvens" -> {
                placeOnSkyIsland(src, island, "sky_castle_ruin", 0, 0, 0, Blocks.STONE_BRICKS, loot, false, result);
                placeOnSkyIsland(src, island, "sky_diorite_house", -60, -20, 1, Blocks.CALCITE, loot, false, result);
                placeFloatingSky(island, "sky_whale_small", 74, 28, 158, 3, loot, result);
            }
            case "ilha_dos_anjos_biblicos" -> {
                placeOnSkyIsland(src, island, "sky_angel_rings", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
                placeOnSkyIsland(src, island, "sky_small_tower", 48, 36, 0, Blocks.SMOOTH_QUARTZ, loot, false, result);
            }
            case "ilha_do_deus_de_afrodite" -> {
                placeOnSkyIsland(src, island, "sky_god_gate", 0, 0, 0, Blocks.SMOOTH_QUARTZ, loot, true, result);
                placeFloatingSky(island, "sky_angel_rings", 0, -56, 152, 0, loot, result);
            }
            case "prisao_da_divindade" ->
                    placeOnSkyIsland(src, island, "sky_divinity_prison", 0, 0, 0, Blocks.OBSIDIAN, loot, false, result);
            default ->
                    placeOnSkyIsland(src, island, "sky_small_tower", 0, 0, 0, support, loot, false, result);
        }
        return List.copyOf(result);
    }

    private static String pickClusterSkyModel(String id, SplittableRandom rng) {
        if (id.contains("sakura")) return rng.nextBoolean() ? "sky_cherry_river" : "sky_small_oak_house";
        if (id.contains("snowblossom")) return rng.nextBoolean() ? "sky_frozen_pond" : "sky_spruce_huts";
        if (id.contains("chalk") || id.contains("skyris")) return rng.nextBoolean() ? "sky_calcite_house" : "sky_small_tower";
        if (id.contains("mystic") || id.contains("enchanted")) return rng.nextBoolean() ? "sky_leaf_hollow" : "sky_castle_tower";
        if (id.contains("auroral") || id.contains("lush")) return rng.nextBoolean() ? "sky_birch_river" : "sky_castle_ruin";
        if (id.contains("afrodite")) return switch (rng.nextInt(3)) {
            case 0 -> "sky_calcite_house";
            case 1 -> "sky_rainbow_arch";
            default -> "sky_small_tower";
        };
        return switch (rng.nextInt(4)) {
            case 0 -> "sky_small_oak_house";
            case 1 -> "sky_small_tower";
            case 2 -> "sky_birch_river";
            default -> "sky_desert_well";
        };
    }

    private static void placeOnSkyIsland(NaturalBiomeSource src, NaturalIslands.Island island, String modelName,
                                         int dx, int dz, int turn, Block support, String loot, boolean boss,
                                         List<Placed> out) {
        var model = SmpModels.outer(LIB, modelName, turn);
        if (model == null) return;
        int sx = island.x() + dx, sz = island.z() + dz;
        var col = SmpTerrain.column(src, sx, sz);
        int y = col.top() >= 100 ? col.top() + 1 : 142;
        if (out.stream().anyMatch(o -> o.site().overlaps(sx, sz, model))) return;
        out.add(new Placed(new SmpRoutes.Site(modelName, sx, y, sz, turn, model), support, 8, loot, boss));
    }

    /** Data-driven piece: ground pieces need real Sky ground (top >= 100) under the centre; turn -1 = per-seed. */
    private static void placeData(NaturalBiomeSource src, NaturalIslands.Island island, SmpSkyHellData.Piece p,
                                  int dx, int dz, Block fallbackSupport, String loot, List<Placed> out) {
        int turn = p.turn() < 0 ? (int) Math.floorMod(island.salt() ^ p.model().hashCode() ^ dx * 31L ^ dz, 4L) : p.turn();
        var model = SmpModels.outer(p.lib(), p.model(), turn);
        if (model == null) {
            LogUtils.getLogger().warn("SMP sky model missing: {}/{}", p.lib(), p.model());
            return;
        }
        int sx = island.x() + dx, sz = island.z() + dz;
        if (out.stream().anyMatch(o -> o.site().overlaps(sx, sz, model))) return;
        String pieceLoot = p.loot() != null && !p.loot().isBlank() ? p.loot() : loot;
        if (p.floating()) {
            int y = p.y() > 0 ? p.y() : 160;
            out.add(new Placed(new SmpRoutes.Site(p.model(), sx, y, sz, turn, model), Blocks.AIR, 0, pieceLoot, p.boss()));
            return;
        }
        var col = SmpTerrain.column(src, sx, sz);
        if (col.top() < 100) return; // never hang a ground piece over the void
        out.add(new Placed(new SmpRoutes.Site(p.model(), sx, col.top() + 1, sz, turn, model),
                p.supportBlock(fallbackSupport), p.depth(), pieceLoot, p.boss()));
    }

    private static void placeFloatingSky(NaturalIslands.Island island, String modelName, int dx, int dz, int y,
                                         int turn, String loot, List<Placed> out) {
        var model = SmpModels.outer(LIB, modelName, turn);
        if (model == null) return;
        int sx = island.x() + dx, sz = island.z() + dz;
        out.add(new Placed(new SmpRoutes.Site(modelName, sx, y, sz, turn, model), Blocks.AIR, 0, loot, false));
    }

    // --- DRAWING & ANTI-TREE SHIELD ---
    void beforeVegetation(NaturalBiomeSource src, ChunkAccess chunk) {
        var placements = activeForChunk(src, chunk.getPos());
        if (placements.isEmpty()) return;
        for (var p : placements) {
            var site = p.site();
            var model = site.model();
            if (p.supportDepth() > 0 && p.support() != Blocks.AIR) {
                buildFootings(chunk, site, p.support(), p.supportDepth());
            }
            site.draw(chunk);
            stockContainers(chunk, site, p.lootTable(), chunk.getPos().toLong());
            SmpFlashDiscoveries.protectModel(chunk, model,
                    site.x() - model.width() / 2, site.y(), site.z() - model.length() / 2, site.y() + 1);
        }
    }

    void afterVegetation(NaturalBiomeSource src, ChunkAccess chunk) {
        var placements = activeForChunk(src, chunk.getPos());
        if (placements.isEmpty()) return;
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        int cMinX = cp.getMinBlockX(), cMaxX = cp.getMaxBlockX();
        int cMinZ = cp.getMinBlockZ(), cMaxZ = cp.getMaxBlockZ();
        for (var p : placements) {
            var site = p.site();
            var model = site.model();
            int ox = site.x() - model.width() / 2;
            int oz = site.z() - model.length() / 2;
            int x0 = Math.max(cMinX, ox - 2);
            int x1 = Math.min(cMaxX, ox + model.width() + 1);
            int z0 = Math.max(cMinZ, oz - 2);
            int z1 = Math.min(cMaxZ, oz + model.length() + 1);
            if (x0 > x1 || z0 > z1) continue;
            int mh = 8;
            // Ilha-03 / autor 18/12: limpar so as colunas efetivas da peca (+1 de folga), nunca o retangulo.
            boolean[][] used = new boolean[model.width() + 2][model.length() + 2];
            for (var c : model.cells()) {
                if (c.y() > mh) mh = c.y();
                if (c.state().isAir()) continue;
                for (int ux = -1; ux <= 1; ux++) for (int uz = -1; uz <= 1; uz++) {
                    int ix = c.x() + 1 + ux, iz = c.z() + 1 + uz;
                    if (ix >= 0 && iz >= 0 && ix < used.length && iz < used[0].length) used[ix][iz] = true;
                }
            }
            int y0 = Math.max(chunk.getMinBuildHeight() + 1, site.y());
            int y1 = Math.min(chunk.getMaxBuildHeight() - 1, site.y() + mh + 4);
            for (int bx = x0; bx <= x1; bx++) {
                for (int bz = z0; bz <= z1; bz++) {
                    int ux = bx - ox + 1, uz = bz - oz + 1;
                    if (ux < 0 || uz < 0 || ux >= used.length || uz >= used[0].length || !used[ux][uz]) continue;
                    for (int by = y0; by <= y1; by++) {
                        var st = chunk.getBlockState(pos.set(bx, by, bz));
                        if (!st.isAir() && (st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES)
                                || st.is(BlockTags.SAPLINGS) || st.is(BlockTags.WART_BLOCKS)
                                || st.is(Blocks.CRIMSON_STEM) || st.is(Blocks.WARPED_STEM)
                                || st.is(Blocks.VINE) || st.is(Blocks.WEEPING_VINES)
                                || st.is(Blocks.TWISTING_VINES))) {
                            chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                        }
                    }
                }
            }
            site.draw(chunk);
        }
    }

    private List<Placed> activeForChunk(NaturalBiomeSource src, ChunkPos cp) {
        var chart = src.chart();
        if (chart == null || chart.atlas.version() != 2) return List.of();
        int mx = cp.getMiddleBlockX(), mz = cp.getMiddleBlockZ();
        int realm = chart.atlas.realm(mx);
        List<Placed> all;
        if (realm == SmpAtlas.HELL) {
            all = hellNear(src, cp);
        } else if (realm == SmpAtlas.SKY) {
            var island = src.layout().cellAt(mx, mz);
            if (!island.occupied()) return List.of();
            all = skyPlan(src, island, chart.definition(island));
        } else {
            return List.of();
        }
        if (all.isEmpty()) return List.of();
        var filtered = new ArrayList<Placed>();
        for (var p : all) {
            var s = p.site();
            var m = s.model();
            if (Math.abs(s.x() - mx) <= m.width() / 2 + 12 && Math.abs(s.z() - mz) <= m.length() / 2 + 12) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    // --- BOSSES, GUARDS & RESIDENTS ON NEW CHUNK LOAD ---
    static void onChunkLoad(ServerLevel level, NaturalChunkGenerator gen, ChunkPos cp) {
        var src = gen.naturalBiomes();
        var chart = src.chart();
        if (chart == null || chart.atlas.version() != 2 || level.getDifficulty() == Difficulty.PEACEFUL) return;
        int mx = cp.getMiddleBlockX(), mz = cp.getMiddleBlockZ();
        int realm = chart.atlas.realm(mx);
        if (realm == SmpAtlas.SURFACE) return;

        var placements = gen.skyHell.activeForChunk(src, cp);
        if (placements.isEmpty()) return;
        var server = level.getServer();

        for (var p : placements) {
            var site = p.site();
            var centerChunk = new ChunkPos(site.x() >> 4, site.z() >> 4);
            if (!cp.equals(centerChunk)) continue;

            // 1. INFERNO CORE BOSS: IGNIS inside Cataclysm Burning Arena!
            if (realm == SmpAtlas.HELL && p.isBossCore()) {
                server.tell(new net.minecraft.server.TickTask(server.getTickCount() + 5, () -> {
                    var active = level.getChunkSource().getChunkNow(cp.x, cp.z);
                    if (active == null) return;
                    // Piso de luta da Burning Arena: 43 acima da base, ao lado do altar. Embaixo dele ha uma coluna de lava.
                    var bossPos = new BlockPos(site.x(), site.y() + ARENA_FLOOR, site.z() + 10);
                    var ignisType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("cataclysm:ignis")).orElse(null);
                    Mob boss;
                    if (ignisType != null && ignisType.create(level) instanceof Mob m) {
                        boss = (Mob) ignisType.spawn(level, bossPos, MobSpawnType.STRUCTURE);
                    } else {
                        boss = EntityType.WITHER_SKELETON.spawn(level, bossPos, MobSpawnType.STRUCTURE);
                        if (boss != null) {
                            boss.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
                            boss.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                            boss.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
                        }
                    }
                    if (boss != null) {
                        boss.setCustomName(Component.literal("§6Ignis — Guardião da Asa das Cinzas"));
                        boss.addTag(SmpAngelPieces.TAG_BOSS_IGNIS);
                        boss.setPersistenceRequired();
                        setHome(boss, level, bossPos);
                        LogUtils.getLogger().warn("SMP spawned Inferno Core Boss {} at {}", BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()), bossPos);
                    }
                    // 2 Ignited Revenants / Blaze Honor Guards flanking the arena
                    var revType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("cataclysm:ignited_revenant")).orElse(null);
                    for (int side : new int[]{-14, 14}) {
                        var gp = new BlockPos(site.x() + side, site.y() + ARENA_FLOOR, site.z() + 14);
                        var g = (revType != null ? revType : EntityType.BLAZE).spawn(level, gp, MobSpawnType.STRUCTURE);
                        if (g instanceof Mob gm) {
                            gm.addTag("tpirateswg_core_guard");
                            gm.setPersistenceRequired();
                        }
                    }
                }));
                continue;
            }

            // 2. AFRODITE BOSS: Guardian of Asa da Ascensao!
            if (realm == SmpAtlas.SKY && p.isBossCore()) {
                server.tell(new net.minecraft.server.TickTask(server.getTickCount() + 5, () -> {
                    var active = level.getChunkSource().getChunkNow(cp.x, cp.z);
                    if (active == null) return;
                    var bossPos = new BlockPos(site.x(), site.y() + 4, site.z());
                    var boss = EntityType.EVOKER.spawn(level, bossPos, MobSpawnType.STRUCTURE);
                    if (boss != null) {
                        boss.setCustomName(Component.literal("§bArcanjo de Afrodite — Portador da Asa da Ascensão"));
                        boss.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
                        boss.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                        boss.addTag(SmpAngelPieces.TAG_BOSS_AFRODITE);
                        boss.setPersistenceRequired();
                    }
                    for (int side : new int[]{-6, 6}) {
                        var b = EntityType.BREEZE.spawn(level, bossPos.offset(side, 1, 4), MobSpawnType.STRUCTURE);
                        if (b != null) b.setPersistenceRequired();
                    }
                }));
                continue;
            }

            // 3. Common ring mobs (Hell) & Sky guards/residents (Sky)
            int region = chart.regionAt(site.x(), site.z());
            server.tell(new net.minecraft.server.TickTask(server.getTickCount() + 3, () -> {
                var active = level.getChunkSource().getChunkNow(cp.x, cp.z);
                if (active == null) return;
                var rng = new SplittableRandom(cp.toLong() ^ site.name().hashCode());
                int residents = SmpSkyHellData.residents(site.name());
                if (residents > 0) {
                    for (int i = 0; i < residents; i++) {
                        int vx = site.x() + rng.nextInt(-3, 4), vz = site.z() + rng.nextInt(-3, 4);
                        if ((vx >> 4) != cp.x || (vz >> 4) != cp.z) { vx = site.x(); vz = site.z(); }
                        int vy = active.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, vx & 15, vz & 15) + 1;
                        var v = EntityType.VILLAGER.spawn(level, new BlockPos(vx, Math.max(vy, site.y() + 1), vz), MobSpawnType.STRUCTURE);
                        if (v != null) v.setPersistenceRequired();
                    }
                    return;
                }
                if (site.name().equals("sky_porto_celeste")) {
                    for (int i = 0; i < 4; i++) {
                        var vp = new BlockPos(site.x() + (i - 2) * 3, site.y() + 1, site.z() + 3);
                        var v = EntityType.VILLAGER.spawn(level, vp, MobSpawnType.STRUCTURE);
                        if (v != null) v.setPersistenceRequired();
                    }
                    return;
                }
                int count = realm == SmpAtlas.HELL ? 3 : 2;
                for (int i = 0; i < count; i++) {
                    int sx = site.x() + rng.nextInt(-5, 6);
                    int sz = site.z() + rng.nextInt(-5, 6);
                    if ((sx >> 4) != cp.x || (sz >> 4) != cp.z) { sx = cp.getMiddleBlockX(); sz = cp.getMiddleBlockZ(); }
                    BlockPos feet;
                    if (realm == SmpAtlas.HELL) { // sob o teto o mapa de altura aponta para o bedrock
                        feet = new BlockPos(sx, site.y() + 1, sz);
                        for (int k = 0; k < 24 && !(level.isEmptyBlock(feet) && level.isEmptyBlock(feet.above())); k++) feet = feet.above();
                    } else {
                        int sy = active.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx & 15, sz & 15) + 1;
                        feet = new BlockPos(sx, Math.max(sy, site.y() + 1), sz);
                    }
                    EntityType<? extends Mob> type = pickGuard(realm, region, i);
                    var mob = type.spawn(level, feet, MobSpawnType.STRUCTURE);
                    if (mob != null) {
                        mob.addTag("tpirateswg_skyhell_guard");
                        mob.setPersistenceRequired();
                    }
                }
            }));
        }
    }

    /** Altura do piso de luta da Burning Arena acima da base do modelo. */
    static final int ARENA_FLOOR = 43;

    /** Os chefes do Cataclysm voltam para casa quando perdem o alvo; sem casa eles vagam para fora da arena. */
    private static void setHome(Mob boss, ServerLevel level, BlockPos pos) {
        try {
            boss.getClass().getMethod("setHomePos", net.minecraft.core.GlobalPos.class)
                    .invoke(boss, net.minecraft.core.GlobalPos.of(level.dimension(), pos));
        } catch (ReflectiveOperationException e) {
            LogUtils.getLogger().debug("Boss without home position: {}", boss.getType());
        }
    }

    /** QA do Nucleo: chefe, guardas e integridade da arena, bloco a bloco. */
    static void auditCore(ServerLevel level) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        var c = gen.naturalBiomes().chart();
        var box = new net.minecraft.world.phys.AABB(c.hellCoreX - 200, -64, c.hellCoreZ - 200, c.hellCoreX + 200, 320, c.hellCoreZ + 200);
        for (var m : level.getEntitiesOfClass(Mob.class, box))
            LogUtils.getLogger().warn("SMP core audit mob {} at {} health={} tags={}", BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()), m.blockPosition(), m.getHealth(), m.getTags());
        for (var p : gen.skyHell.hellNear(gen.naturalBiomes(), new ChunkPos(c.hellCoreX >> 4, c.hellCoreZ >> 4))) {
            int same = 0, other = 0, ox = p.site().x() - p.site().model().width() / 2, oz = p.site().z() - p.site().model().length() / 2;
            for (var cell : p.site().model().cells()) {
                if (cell.state().isAir()) continue;
                if (level.getBlockState(new BlockPos(ox + cell.x(), p.site().y() + cell.y(), oz + cell.z())).is(cell.state().getBlock())) same++; else other++;
            }
            LogUtils.getLogger().warn("SMP core audit arena {} blocks ok={} different={}", p.site().name(), same, other);
        }
    }

    private static EntityType<? extends Mob> pickGuard(int realm, int region, int i) {
        if (realm == SmpAtlas.HELL) {
            return switch (region) {
                case 8 -> i == 0 ? EntityType.PIGLIN_BRUTE : EntityType.PIGLIN;
                case 9 -> i == 0 ? EntityType.BLAZE : EntityType.MAGMA_CUBE;
                case 10 -> i == 0 ? EntityType.WITHER_SKELETON : EntityType.SKELETON;
                default -> i == 0 ? EntityType.WITHER_SKELETON : EntityType.ENDERMAN;
            };
        }
        return switch (region) {
            case 7 -> i == 0 ? EntityType.BREEZE : EntityType.VINDICATOR;
            case 6 -> i == 0 ? EntityType.BREEZE : EntityType.STRAY;
            default -> i == 0 ? EntityType.PILLAGER : EntityType.VINDICATOR;
        };
    }

    private static void buildFootings(ChunkAccess chunk, SmpRoutes.Site site, Block material, int maxDepth) {
        var cp = chunk.getPos();
        var guard = new HashMap<Long, BlockState>();
        var state = material.defaultBlockState();
        for (var cell : site.model().cells()) {
            if (cell.y() != 0 || cell.state().isAir()) continue;
            var foot = site.at(cell).below();
            if (!cp.equals(new ChunkPos(foot))) continue;
            for (int d = 0; d < maxDepth; d++) {
                var p = foot.below(d);
                if (p.getY() <= chunk.getMinBuildHeight() + 1) break;
                var cur = chunk.getBlockState(p);
                if (cur.isFaceSturdy(chunk, p, Direction.UP) && !cur.is(Blocks.LAVA) && !cur.is(Blocks.WATER)) break;
                chunk.setBlockState(p, state, false);
                guard.put(p.asLong(), state);
            }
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
            if (++stocked >= 4) return;
        }
    }
}
