package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/** Seasonal clearing selection, access checks, warm lighting, summer groves and picnic barrel lookup. */
final class SmpSeasonCamp {
    static final String ID = "ilha_das_estacoes";
    static final String SPRING_ID = "biomeswevegone:sakura_grove";
    static final String SUMMER_ID = "regions_unexplored:grassland";
    static final String AUTUMN_ID = "biomesoplenty:seasonal_forest";
    static final String WINTER_ID = "biomesoplenty:snowy_coniferous_forest";

    static boolean beforeVegetation(SmpPorts district, String model) {
        return district.id().equals(ID)
                && (model.equals("picnic") || model.equals("apiary") || model.equals("season_stall"));
    }

    static boolean appliesGuard(int kind, String name) {
        return kind == SmpPorts.kind(ID)
                && (name.equals("picnic") || name.equals("apiary") || name.equals("season_stall"));
    }

    private static final List<ResourceLocation> SUMMER_TREES = List.of(
            ResourceLocation.parse("biomesoplenty:flowering_oak_tree"),
            ResourceLocation.parse("biomesoplenty:flowering_oak_tree"),
            ResourceLocation.parse("biomeswevegone:orchard_tree1"),
            ResourceLocation.parse("biomeswevegone:orchard_tree2"),
            ResourceLocation.parse("biomeswevegone:orchard_tree5"));
    private static final ResourceLocation SUMMER_BUSH = ResourceLocation.parse("biomesoplenty:oak_bush");
    private static final List<ResourceLocation> SUMMER_FLORA = List.of(
            ResourceLocation.parse("biomesoplenty:sunflower"),
            ResourceLocation.parse("regions_unexplored:patch/prairie_flowers"),
            ResourceLocation.parse("biomeswevegone:clover_patch"),
            ResourceLocation.parse("biomeswevegone:yellow_daffodil"),
            ResourceLocation.parse("biomesoplenty:flower_field"),
            ResourceLocation.parse("regions_unexplored:patch/clover"));

    static BlockPos counter(NaturalChunkGenerator generator, NaturalIslands.Island island, ServerLevel level) {
        var sites = generator.clearings.plan(generator, island, level, level.getChunkSource().randomState());
        for (var site : sites) {
            if (!site.model().equals("picnic")) continue;
            var cp = site.chunk();
            var chunk = level.getChunkSource().getChunkNow(cp.x, cp.z);
            if (chunk == null) return null;
            var pos = new BlockPos.MutableBlockPos();
            for (int x = cp.getMinBlockX() + 1; x < cp.getMaxBlockX(); x++)
                for (int z = cp.getMinBlockZ() + 1; z < cp.getMaxBlockZ(); z++)
                    for (int y = site.y() - 5; y <= site.y() + 7; y++) {
                        if (!chunk.getBlockState(pos.set(x, y, z)).is(Blocks.BARREL)) continue;
                        for (var dir : Direction.Plane.HORIZONTAL) {
                            var next = chunk.getBlockState(pos.relative(dir));
                            if (next.is(Blocks.RED_CARPET) || next.is(Blocks.BLUE_CARPET))
                                return pos.immutable();
                        }
                    }
        }
        return null;
    }

    static List<SmpClearings.Site> plan(NaturalChunkGenerator generator, NaturalIslands.Island island,
                                        SmpPorts district, LevelHeightAccessor level, RandomState random) {
        var heights = new SmpRouteHeights(generator, level, random);
        var biomes = generator.naturalBiomes();
        var center = new ChunkPos(island.x() >> 4, island.z() >> 4);
        var selected = new ArrayList<SmpClearings.Site>();
        for (String name : district.outposts()) {
            var rng = new SplittableRandom(island.salt() ^ name.hashCode());
            boolean picnic = name.equals("picnic");
            var anchor = selected.isEmpty() ? center : selected.getFirst().chunk();
            int span = picnic ? 4 : 2;
            SmpClearings.Site best = null;
            double cost = Double.POSITIVE_INFINITY;
            for (int u = -span; u <= span; u++)
                for (int v = -span; v <= span; v++) {
                    var cp = new ChunkPos(anchor.x + u, anchor.z + v);
                    if (selected.stream().anyMatch(s -> s.chunk().equals(cp))) continue;
                    int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
                    double distance = Math.hypot(x - anchor.getMiddleBlockX(), z - anchor.getMiddleBlockZ());
                    if (!picnic && (distance < 12 || distance > 38) || island.interior(x, z) < 18) continue;
                    if (!picnic && selected.stream().anyMatch(s ->
                            Math.hypot(x - s.chunk().getMiddleBlockX(), z - s.chunk().getMiddleBlockZ()) < 12))
                        continue;
                    int y = heights.at(x, z), lo = y, hi = y;
                    int extent = picnic ? 2 : 1;
                    for (int dx : new int[]{-extent, 0, extent})
                        for (int dz : new int[]{-extent, 0, extent}) {
                            int h = heights.at(x + dx, z + dz);
                            lo = Math.min(lo, h);
                            hi = Math.max(hi, h);
                        }
                    if (lo < 64 || hi - lo > 1) continue;
                    String biomeId = biomes.islandBiome(x, z).unwrapKey()
                            .map(k -> k.location().toString()).orElse("");
                    double seasonPenalty = seasonPenalty(name, biomeId);
                    int anchorY = selected.isEmpty() ? 78 : selected.getFirst().y();
                    double heightGap = Math.abs(y - anchorY);
                    if (!picnic && heightGap > 2) heightGap += 10;
                    double score = distance * (picnic ? 0.8 : 1.0) + heightGap * 3.0
                            + 8.0 * (hi - lo) + seasonPenalty + rng.nextDouble(5.0);
                    if (score < cost) {
                        best = new SmpClearings.Site(name, cp, hi, rng.nextInt(4));
                        cost = score;
                    }
                }
            if (best != null) selected.add(best);
            else com.mojang.logging.LogUtils.getLogger().error("Missing seasonal site {} {}", name, island.salt());
        }
        return List.copyOf(selected);
    }

    private static double seasonPenalty(String name, String biomeId) {
        return switch (name) {
            case "picnic" -> switch (biomeId) {
                case SUMMER_ID -> 0;
                case SPRING_ID -> 24;
                case AUTUMN_ID -> 28;
                case WINTER_ID -> 60;
                default -> 30;
            };
            case "apiary" -> switch (biomeId) {
                case SPRING_ID -> 0;
                case SUMMER_ID -> 2;
                case AUTUMN_ID -> 24;
                case WINTER_ID -> 60;
                default -> 30;
            };
            case "season_stall" -> switch (biomeId) {
                case SUMMER_ID -> 0;
                case AUTUMN_ID -> 8;
                case SPRING_ID -> 14;
                case WINTER_ID -> 60;
                default -> 30;
            };
            default -> 0;
        };
    }

    /** Require at least one walkable open side so pre-vegetation fits remain reachable. */
    static boolean hasOpenApproach(ChunkAccess c, int left, int floor, int north, String name, SmpModels.Model m) {
        var cp = c.getPos();
        var p = new BlockPos.MutableBlockPos();
        int maxX = left + m.width() - 1;
        int maxZ = north + m.length() - 1;
        int openSides = 0;
        int checkedSides = 0;
        for (var dir : Direction.Plane.HORIZONTAL) {
            boolean sideChecked = false;
            boolean sideOpen = false;
            int length = dir.getAxis() == Direction.Axis.X ? m.length() : m.width();
            for (int i = 0; i < length; i++) {
                int u = switch (dir) {
                    case WEST -> left - 1;
                    case EAST -> maxX + 1;
                    default -> left + i;
                };
                int v = switch (dir) {
                    case NORTH -> north - 1;
                    case SOUTH -> maxZ + 1;
                    default -> north + i;
                };
                if (!inChunk(cp, u, v)) continue;
                sideChecked = true;
                if (walkable(c, p, u, floor, v)) {
                    sideOpen = true;
                    break;
                }
            }
            if (sideChecked) checkedSides++;
            if (sideOpen) openSides++;
        }
        return checkedSides == 0 || openSides >= 1;
    }

    private static boolean walkable(ChunkAccess c, BlockPos.MutableBlockPos p, int u, int floor, int v) {
        int ground = c.getHeight(Heightmap.Types.OCEAN_FLOOR, u & 15, v & 15);
        if (Math.abs(ground - floor) > 1 || ground < 63) return false;
        var soil = c.getBlockState(p.set(u, ground, v));
        if (!soil.isSolid() || !soil.getFluidState().isEmpty()) return false;
        for (int dy = 1; dy <= 2; dy++) {
            var head = c.getBlockState(p.set(u, ground + dy, v));
            if (!head.getFluidState().isEmpty() || head.is(BlockTags.LOGS) || head.is(BlockTags.LEAVES))
                return false;
            if (!head.isAir() && !head.canBeReplaced()) return false;
        }
        return true;
    }

    /** Add warm lanterns solely in air slots anchored to structural cells and guard them during worldgen. */
    static void lightPost(ChunkAccess c, SmpModels.Placement placed, SmpModels.Model m, String name) {
        var cp = c.getPos();
        var p = new BlockPos.MutableBlockPos();
        var protectedLights = new java.util.HashMap<Long, net.minecraft.world.level.block.state.BlockState>();
        if (name.equals("picnic")) {
            // Keep all original grass/carpet/barrel blocks untouched for strict model verification.
            // Hang up to 2 warm lanterns under clear trapdoor corners away from barrel, cake and seat.
            var lit = new ArrayList<BlockPos>();
            for (var cell : m.cells()) {
                if (cell.y() != 3 || !cell.state().is(Blocks.OAK_TRAPDOOR)) continue;
                if (cell.state().getValue(TrapDoorBlock.HALF) != Half.TOP
                        || cell.state().getValue(TrapDoorBlock.OPEN)) continue;
                int lx = placed.x + cell.x(), ly = placed.y + 2, lz = placed.z + cell.z();
                if (!inChunk(cp, lx, lz) || !c.getBlockState(p.set(lx, ly, lz)).isAir()) continue;
                var below = c.getBlockState(p.set(lx, ly - 1, lz));
                if (!below.is(Blocks.RED_CARPET) && !below.is(Blocks.BLUE_CARPET)) continue;
                boolean nearProp = false;
                for (var dir : Direction.Plane.HORIZONTAL) {
                    var adj = c.getBlockState(p.set(lx + dir.getStepX(), ly - 1, lz + dir.getStepZ()));
                    if (adj.is(Blocks.BARREL) || adj.is(Blocks.CAKE) || adj.is(Blocks.OAK_STAIRS)) {
                        nearProp = true;
                        break;
                    }
                }
                if (nearProp) continue;
                if (lit.stream().anyMatch(prev -> prev.distManhattan(new BlockPos(lx, ly, lz)) < 2)) continue;
                var at = new BlockPos(lx, ly, lz);
                var lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
                c.setBlockState(at, lantern, false);
                protectedLights.put(at.asLong(), lantern);
                lit.add(at);
                if (lit.size() >= 2) break;
            }
        } else if (name.equals("apiary")) {
            for (var cell : m.cells()) {
                if (cell.y() != 2 || !cell.state().is(Blocks.OAK_FENCE)) continue;
                int lx = placed.x + cell.x(), ly = placed.y + 3, lz = placed.z + cell.z();
                if (inChunk(cp, lx, lz) && c.getBlockState(p.set(lx, ly, lz)).isAir()) {
                    var lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
                    c.setBlockState(p, lantern, false);
                    protectedLights.put(p.asLong(), lantern);
                    break;
                }
            }
        } else if (name.equals("season_stall")) {
            int placedCount = 0;
            for (var cell : m.cells()) {
                if (cell.y() != 0 || !cell.state().is(Blocks.MOSSY_COBBLESTONE)) continue;
                int lx = placed.x + cell.x(), lz = placed.z + cell.z();
                if (!inChunk(cp, lx, lz)) continue;
                var roof = c.getBlockState(p.set(lx, placed.y + 3, lz));
                if (!roof.is(Blocks.WHITE_WOOL) && !roof.is(Blocks.BROWN_WOOL)) continue;
                if (!c.getBlockState(p.set(lx, placed.y + 1, lz)).isAir()) continue;
                if (!c.getBlockState(p.set(lx, placed.y + 2, lz)).isAir()) continue;
                var lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
                c.setBlockState(p, lantern, false);
                protectedLights.put(p.asLong(), lantern);
                if (++placedCount >= 2) break;
            }
        }
        if (!protectedLights.isEmpty() && c instanceof SmpOutpostGuard.Access guard)
            guard.tpirateswg$protectOutpost(java.util.Map.copyOf(protectedLights));
    }

    /** Camera focus/eyes aimed directly at the planned sunlit clearing holding the 3 seasonal posts. */
    static net.minecraft.world.phys.Vec3 campFocus(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                                   LevelHeightAccessor level, RandomState random) {
        var sites = gen.clearings.plan(gen, island, level, random);
        if (sites.isEmpty()) return null;
        double sx = 0, sy = 0, sz = 0;
        for (var s : sites) {
            sx += s.chunk().getMiddleBlockX() + 0.5;
            sy += s.y();
            sz += s.chunk().getMiddleBlockZ() + 0.5;
        }
        double n = sites.size();
        return new net.minecraft.world.phys.Vec3(sx / n, sy / n + 1.5, sz / n);
    }

    static net.minecraft.world.phys.Vec3 groundEye(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                                   LevelHeightAccessor level, RandomState random) {
        var sites = gen.clearings.plan(gen, island, level, random);
        if (sites.isEmpty()) return null;
        var anchor = sites.getFirst();
        return new net.minecraft.world.phys.Vec3(
                anchor.chunk().getMiddleBlockX() + 6.5,
                anchor.y() + 2.8,
                anchor.chunk().getMiddleBlockZ() + 10.5);
    }

    static net.minecraft.world.phys.Vec3 nightEye(NaturalChunkGenerator gen, NaturalIslands.Island island,
                                                  LevelHeightAccessor level, RandomState random) {
        var sites = gen.clearings.plan(gen, island, level, random);
        if (sites.isEmpty()) return null;
        var anchor = sites.getFirst();
        return new net.minecraft.world.phys.Vec3(
                anchor.chunk().getMiddleBlockX() + 10.5,
                anchor.y() + 6.5,
                anchor.chunk().getMiddleBlockZ() + 13.5);
    }

    /** Give the summer grassland sector lush orchard/flowering oak groves, bushes, sunflowers and clover meadows. */
    static void enrichSummer(WorldGenLevel level, NaturalChunkGenerator gen,
                             ChunkAccess chunk, NaturalIslands.Island island) {
        var cp = chunk.getPos();
        int midX = cp.getMiddleBlockX(), midZ = cp.getMiddleBlockZ();
        if (island.interior(midX, midZ) < 6) return;
        var biomes = gen.naturalBiomes();
        boolean hasSummer = false;
        for (int dx : new int[]{2, 8, 13})
            for (int dz : new int[]{2, 8, 13})
                if (isSummer(biomes, cp.getBlockX(dx), cp.getBlockZ(dz))) {
                    hasSummer = true;
                    break;
                }
        if (!hasSummer) return;

        var sites = gen.clearings.plan(gen, island, level, level.getLevel().getChunkSource().randomState());
        var features = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var random = new XoroshiroRandomSource(island.salt() ^ cp.toLong() ^ 0x5A33E4L);
        var pos = new BlockPos.MutableBlockPos();

        // Lush Clover-Plains-rhythm groves alternating with sunlit wildflower meadows (sampled per position).
        for (int n = 0; n < 5; n++) {
            int u = cp.getBlockX(2 + random.nextInt(12));
            int v = cp.getBlockZ(2 + random.nextInt(12));
            if (!isSummer(biomes, u, v) || island.interior(u, v) < 10) continue;
            double grove = groveDensity(island, u, v);
            if (grove > -0.18) {
                if (nearSite(sites, u, v, 14)) continue;
                var soil = grassSurface(chunk, pos, u, v);
                if (soil == null || !level.ensureCanWrite(soil.above()) || crowdedTree(chunk, pos, soil)) continue;
                var tree = pickTree(features, random);
                if (tree.isPresent()) tree.get().value().place(level, gen, random, soil.above());
            }
        }

        // Soft shrub edge transition between groves and sunlit meadows.
        for (int n = 0; n < 2; n++) {
            int u = cp.getBlockX(2 + random.nextInt(12));
            int v = cp.getBlockZ(2 + random.nextInt(12));
            if (!isSummer(biomes, u, v) || island.interior(u, v) < 8 || nearSite(sites, u, v, 10)) continue;
            if (groveDensity(island, u, v) <= -0.35 || random.nextInt(100) >= 65) continue;
            var soil = grassSurface(chunk, pos, u, v);
            if (soil != null && level.ensureCanWrite(soil.above())) {
                var bush = features.getHolder(ResourceKey.create(Registries.CONFIGURED_FEATURE, SUMMER_BUSH));
                if (bush.isPresent()) bush.get().value().place(level, gen, random, soil.above());
            }
        }

        // Dense summer meadow flora: sunflowers, prairie blooms, daffodils and clover patches.
        for (int n = 0; n < 6; n++) {
            int u = cp.getBlockX(1 + random.nextInt(14));
            int v = cp.getBlockZ(1 + random.nextInt(14));
            if (!isSummer(biomes, u, v) || island.interior(u, v) < 8 || nearSite(sites, u, v, 7)) continue;
            var soil = grassSurface(chunk, pos, u, v);
            if (soil == null || !level.ensureCanWrite(soil.above())) continue;
            boolean meadow = groveDensity(island, u, v) <= -0.05;
            var flora = pickFlora(features, random, meadow);
            if (flora.isPresent()) flora.get().value().place(level, gen, random, soil.above());
        }
    }

    private static double groveDensity(NaturalIslands.Island island, int x, int z) {
        return NaturalIslands.noise(island.salt() ^ 911L, x / 52., z / 52.)
                + 0.35 * NaturalIslands.noise(island.salt() ^ 1307L, x / 23., z / 23.);
    }

    private static Optional<Holder.Reference<ConfiguredFeature<?, ?>>> pickTree(
            Registry<ConfiguredFeature<?, ?>> features, XoroshiroRandomSource random) {
        if (random.nextInt(10) == 0)
            return features.getHolder(random.nextBoolean() ? TreeFeatures.FANCY_OAK : TreeFeatures.BIRCH);
        var id = SUMMER_TREES.get(random.nextInt(SUMMER_TREES.size()));
        var chosen = features.getHolder(ResourceKey.create(Registries.CONFIGURED_FEATURE, id));
        return chosen.isPresent() ? chosen : features.getHolder(TreeFeatures.FANCY_OAK);
    }

    private static Optional<Holder.Reference<ConfiguredFeature<?, ?>>> pickFlora(
            Registry<ConfiguredFeature<?, ?>> features, XoroshiroRandomSource random, boolean meadow) {
        ResourceLocation id = meadow && random.nextInt(3) == 0
                ? SUMMER_FLORA.get(0) // Emphasize sunflowers in sunlit open meadows.
                : SUMMER_FLORA.get(random.nextInt(SUMMER_FLORA.size()));
        var chosen = features.getHolder(ResourceKey.create(Registries.CONFIGURED_FEATURE, id));
        if (chosen.isPresent()) return chosen;
        return features.getHolder(meadow ? VegetationFeatures.PATCH_SUNFLOWER : VegetationFeatures.FLOWER_MEADOW);
    }

    private static BlockPos grassSurface(ChunkAccess chunk, BlockPos.MutableBlockPos p, int u, int v) {
        int h = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, u & 15, v & 15);
        while (h >= 64) {
            var state = chunk.getBlockState(p.set(u, h, v));
            if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || !state.getFluidState().isEmpty())
                return null;
            if (state.is(Blocks.GRASS_BLOCK)) return p.immutable();
            if (!(state.isAir() || state.canBeReplaced() || state.is(BlockTags.FLOWERS)
                    || state.getBlock() instanceof BushBlock)) return null;
            h--;
        }
        return null;
    }

    private static boolean crowdedTree(ChunkAccess chunk, BlockPos.MutableBlockPos p, BlockPos soil) {
        var cp = chunk.getPos();
        for (int dx = -2; dx <= 2; dx += 2)
            for (int dz = -2; dz <= 2; dz += 2) {
                int x = soil.getX() + dx, z = soil.getZ() + dz;
                if (!inChunk(cp, x, z)) continue;
                for (int dy = 1; dy <= 3; dy++) {
                    if (chunk.getBlockState(p.set(x, soil.getY() + dy, z)).is(BlockTags.LOGS)) return true;
                }
            }
        return false;
    }

    private static boolean nearSite(List<SmpClearings.Site> sites, int x, int z, double minDist) {
        for (var site : sites) {
            double dx = x - site.chunk().getMiddleBlockX();
            double dz = z - site.chunk().getMiddleBlockZ();
            if (dx * dx + dz * dz < minDist * minDist) return true;
        }
        return false;
    }

    private static boolean isSummer(NaturalBiomeSource biomes, int x, int z) {
        return biomes.islandBiome(x, z).unwrapKey()
                .map(k -> k.location().toString().equals(SUMMER_ID)).orElse(false);
    }

    private static boolean inChunk(ChunkPos cp, int x, int z) {
        return x >= cp.getMinBlockX() && x <= cp.getMaxBlockX()
                && z >= cp.getMinBlockZ() && z <= cp.getMaxBlockZ();
    }
}
