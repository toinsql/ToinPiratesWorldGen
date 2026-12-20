package com.com.toin.tpirateswg.tpirateswg;

import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpBambooNursery {
    private static final int WATER_TOP = 62;
    private static final ResourceKey<ConfiguredFeature<?, ?>> RU_BAMBOO_TREE = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath("regions_unexplored", "tree/bamboo"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> JUNGLE_CANOPY_TREE = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath("minecraft", "jungle_tree"));

    // Intercept only the two dense RU bamboo-wall tree placements so every stalk
    // and crown follows the same smooth organic clearing, shore, and creek field.
    static boolean replacesFeature(Holder<PlacedFeature> feature) {
        return feature.unwrapKey().map(key -> {
            var id = key.location();
            return id.getNamespace().equals("regions_unexplored")
                    && (id.getPath().equals("tree/group/bamboo_forest_primary")
                    || id.getPath().equals("tree/group/bamboo_forest_secondary"));
        }).orElse(false);
    }

    static void decorate(WorldGenLevel level, NaturalChunkGenerator gen, ChunkAccess chunk,
                         NaturalIslands.Island island) {
        var cp = chunk.getPos();
        fillCreek(chunk, island);
        dressCreekAndBanks(level, chunk, island);
        var rng = new SplittableRandom(island.salt() ^ cp.toLong());
        placeFlora(level, gen, chunk, island, rng);
    }

    static void grow(ChunkAccess chunk, NaturalIslands.Island island) {
        var cp = chunk.getPos();
        fillCreek(chunk, island);
        dressCreekAndBanks(null, chunk, island);
        var rng = new SplittableRandom(island.salt() ^ cp.toLong());
        placeFlora(null, null, chunk, island, rng);
    }

    // Shape one shallow tidal creek into the south cove before vegetation runs.
    // The water fill stops strictly at Y=62 so it sits flush with the ocean surface.
    static double creek(NaturalIslands.Island island, int x, int y, int z, int seaLevel, double density) {
        double dx = x - island.x(), dz = z - island.z();
        double radius = island.radius();
        if (dz < radius * .22 || dz > radius * 1.25 || y < seaLevel - 9) return density;
        double cd = creekDistance(island, dx, dz);
        double head = NaturalIslands.fade(Math.clamp((dz - radius * .22) / 30., 0., 1.));
        double mouth = 1 - NaturalIslands.fade(Math.clamp((dz - radius * .92) / (radius * .22), 0., 1.));
        double influence = head * mouth * (1 - NaturalIslands.fade(Math.clamp(cd / 22., 0., 1.)));
        if (influence <= 0) return density;
        double t = Math.clamp((dz - radius * .22) / (radius * .78), 0., 1.);
        double bed = seaLevel - 2.2 - 1.5 * t + NaturalIslands.noise(island.salt(), x / 14., z / 14.);
        double limit = (bed - y) / 5.5;
        return density + (Math.min(density, limit) - density) * influence;
    }

    private static double creekCenter(NaturalIslands.Island island, double dz) {
        double radius = island.radius();
        double phase = NaturalIslands.noise(island.salt(), 0, 1) * Math.PI;
        double lateral = radius * .07 * Math.sin(island.salt() * .000000013);
        double centerPull = 1 - NaturalIslands.fade(Math.clamp(1 - Math.abs(dz) / (radius * .25), 0., 1.)) * .65;
        return (lateral + radius * .085 * Math.sin(dz / 52. + phase)) * centerPull;
    }

    private static double creekDistance(NaturalIslands.Island island, double dx, double dz) {
        double radius = island.radius();
        if (dz < -radius * .18 || dz > radius * 1.25) return 999.;
        double t = Math.clamp((dz + radius * .18) / (radius * 1.18), 0., 1.);
        double center = creekCenter(island, dz);
        double width = 4.2 + 7.5 * Math.pow(t, 1.4)
                + 2.8 * NaturalIslands.noise(island.salt() ^ 972L, dx / 27., dz / 27.);
        return Math.abs(dx - center) - Math.max(3.2, width);
    }

    private static double shoreEdge(NaturalIslands.Island island, int x, int z) {
        return 8.5 + 4.5 * NaturalIslands.noise(island.salt() ^ 103L, x / 36., z / 36.);
    }

    private static double heartClearingDistance(NaturalIslands.Island island, double dx, double dz) {
        double radius = island.radius();
        double hx = radius * .012 * Math.sin((island.salt() ^ 0x55L) * .000000021);
        double hz = 4. + radius * .012 * Math.cos((island.salt() ^ 0x77L) * .000000019);
        double warp = 4.5 * NaturalIslands.noise(island.salt() ^ 419L, dx / 22., dz / 22.);
        return Math.hypot((dx - hx) * .94, (dz - hz) * .88) + warp;
    }

    // Calibrated world-space canopy score (~74% lush layered bamboo, ~26% open glades/valley/shore):
    // < 0.00 sunlit glade, [0.00, 0.15) young edge shoots, [0.15, 0.34) tall slender bamboo,
    // >= 0.34 dense cathedral groves with selective RU bamboo towers and vined jungle crowns.
    private static double groveScore(NaturalIslands.Island island, int x, int z, double inland, double cd) {
        double edge = shoreEdge(island, x, z);
        if (inland < edge) return -1.;
        double creekOpen = 5.5 + 2.5 * NaturalIslands.noise(island.salt() ^ 317L, x / 28., z / 28.);
        if (cd < creekOpen) return -1.;
        double dx = x - island.x(), dz = z - island.z();
        if (heartClearingDistance(island, dx, dz) < 20.) return -1.;
        double macro = NaturalIslands.noise(island.salt() ^ 731L, x / 68., z / 68.);
        double mid = NaturalIslands.noise(island.salt() ^ 211L, x / 30., z / 30.);
        double detail = NaturalIslands.noise(island.salt() ^ 997L, x / 15., z / 15.);
        double density = .50 * macro + .35 * mid + .15 * detail;
        double shoreFade = Math.clamp((inland - edge) / 22., 0., 1.);
        return density + .28 * shoreFade - .04;
    }

    private static void fillCreek(ChunkAccess chunk, NaturalIslands.Island island) {
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        double radius = island.radius();
        for (int lx = 0; lx < 16; lx++) {
            int x = cp.getBlockX(lx);
            double dx = x - island.x();
            for (int lz = 0; lz < 16; lz++) {
                int z = cp.getBlockZ(lz);
                double dz = z - island.z();
                if (dz < radius * .22 || dz > radius * 1.25) continue;
                if (creekDistance(island, dx, dz) > 0) continue;
                int bed = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
                // Keep water strictly flush with the ocean surface (Y=62, seaLevel-1).
                if (bed < 55 || bed > WATER_TOP || !chunk.getBlockState(pos.set(x, bed, z)).isSolid()) continue;
                for (int y = bed + 1; y <= WATER_TOP; y++) {
                    var block = chunk.getBlockState(pos.setY(y));
                    if (block.isAir()) chunk.setBlockState(pos, Blocks.WATER.defaultBlockState(), false);
                    else if (!block.is(Blocks.WATER)) break;
                }
            }
        }
    }

    private static void dressCreekAndBanks(WorldGenLevel level, ChunkAccess chunk, NaturalIslands.Island island) {
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        var aux = new BlockPos.MutableBlockPos();
        double radius = island.radius();
        int maxY = chunk.getMaxBuildHeight() - 8;
        for (int lx = 0; lx < 16; lx++) {
            int x = cp.getBlockX(lx);
            double dx = x - island.x();
            for (int lz = 0; lz < 16; lz++) {
                int z = cp.getBlockZ(lz);
                double dz = z - island.z();
                if (dz < -radius * .18 || dz > radius * 1.10) continue;
                double cd = creekDistance(island, dx, dz);
                if (cd > 4.5) continue;
                int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
                if (y < 57 || y > maxY) continue;
                var top = chunk.getBlockState(pos.set(x, y, z));
                if (!isNaturalTerrain(top)) continue;
                double patch = NaturalIslands.noise(island.salt() ^ 613L, x / 7., z / 7.);
                if (cd <= 0) {
                    if (y <= WATER_TOP) {
                        var bedBlock = patch > .35 ? Blocks.MOSSY_COBBLESTONE
                                : patch > -.15 ? Blocks.GRAVEL : Blocks.SAND;
                        chunk.setBlockState(pos, bedBlock.defaultBlockState(), false);
                        continue;
                    }
                    // Continuous shallow mossy brook across chunk borders via WorldGenRegion's
                    // 3x3 buffer. Every water cell is checked on all 4 cardinal sides + bottom.
                    if (isSealedBasin(level, chunk, cp, aux, x, y, z)) {
                        var above = chunk.getBlockState(aux.set(x, y + 1, z));
                        if (above.isAir() || isClearablePlant(above)) {
                            if (!above.isAir()) chunk.setBlockState(aux, Blocks.AIR.defaultBlockState(), false);
                            var lining = patch > .25 ? Blocks.MOSSY_COBBLESTONE
                                    : patch > -.25 ? Blocks.GRAVEL : Blocks.SAND;
                            chunk.setBlockState(aux.set(x, y - 1, z), lining.defaultBlockState(), false);
                            chunk.setBlockState(pos, Blocks.WATER.defaultBlockState(), false);
                            continue;
                        }
                    }
                    // Exposed 1-block slope step ledge: mossy stone/gravel/moss weir (no gray grid).
                    var ledge = patch > .22 ? Blocks.MOSS_BLOCK
                            : patch > -.25 ? Blocks.MOSSY_COBBLESTONE : Blocks.GRAVEL;
                    chunk.setBlockState(pos, ledge.defaultBlockState(), false);
                } else if (y <= 88 && (top.is(Blocks.GRASS_BLOCK) || top.is(Blocks.DIRT) || top.is(Blocks.PODZOL))) {
                    if (cd <= 2.6 && patch > .02) {
                        chunk.setBlockState(pos, Blocks.MOSS_BLOCK.defaultBlockState(), false);
                    } else if (cd <= 1.8 && patch < -.55 && y >= 63) {
                        chunk.setBlockState(pos, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
                    } else if (cd <= 4.0 && patch > .36) {
                        chunk.setBlockState(pos, Blocks.MOSS_BLOCK.defaultBlockState(), false);
                    }
                }
            }
        }
    }

    private static boolean isSealedBasin(WorldGenLevel level, ChunkAccess chunk, ChunkPos cp,
                                         BlockPos.MutableBlockPos aux, int x, int y, int z) {
        if (!chunk.getBlockState(aux.set(x, y - 1, z)).isSolid()) return false;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (var d : dirs) {
            int nx = x + d[0], nz = z + d[1];
            int ncx = nx >> 4, ncz = nz >> 4;
            BlockState side;
            if (ncx == cp.x && ncz == cp.z) {
                side = chunk.getBlockState(aux.set(nx, y, nz));
            } else if (level != null && Math.abs(ncx - cp.x) <= 1 && Math.abs(ncz - cp.z) <= 1) {
                side = level.getBlockState(aux.set(nx, y, nz));
            } else {
                return false;
            }
            if (!side.isSolid() && !side.is(Blocks.WATER)) return false;
        }
        return true;
    }

    private static boolean isNaturalTerrain(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.STONE)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.SAND) || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE) || state.is(Blocks.GRANITE) || state.is(Blocks.TUFF);
    }

    private static boolean isClearablePlant(BlockState state) {
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.FERN)
                || state.is(Blocks.MOSS_CARPET) || state.is(BlockTags.SMALL_FLOWERS);
    }

    private static boolean isSoil(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.MOSS_BLOCK);
    }

    private static void placeFlora(WorldGenLevel level, NaturalChunkGenerator gen, ChunkAccess chunk,
                                   NaturalIslands.Island island, SplittableRandom rng) {
        var cp = chunk.getPos();
        var p = new BlockPos.MutableBlockPos();
        var aux = new BlockPos.MutableBlockPos();
        int maxBuild = chunk.getMaxBuildHeight() - 24;

        // 1. Place tall sculptural trees FIRST so bamboo stalks and grass never block them.
        if (level != null && gen != null) {
            var registry = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
            var ruBamboo = registry.getHolder(RU_BAMBOO_TREE);
            var jungle = registry.getHolder(JUNGLE_CANOPY_TREE);
            var mcRng = new XoroshiroRandomSource(island.salt() ^ cp.toLong() ^ 0x4B17L);

            if (ruBamboo.isPresent()) {
                for (int n = 0; n < 5; n++) {
                    int lx = 2 + rng.nextInt(12), lz = 2 + rng.nextInt(12);
                    int x = cp.getBlockX(lx), z = cp.getBlockZ(lz);
                    double inland = island.interior(x, z);
                    double edge = shoreEdge(island, x, z);
                    double cd = creekDistance(island, x - island.x(), z - island.z());
                    double score = groveScore(island, x, z, inland, cd);
                    if (score < .22) continue;
                    if (score < .34 && (n >= 2 || inland < edge + 14. || cd < 10.)) continue;
                    if (inland < edge + 8. || cd < 8.) continue;
                    int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
                    if (y < 64 || y > maxBuild) continue;
                    var soil = chunk.getBlockState(p.set(x, y, z));
                    if (!isSoil(soil)) continue;
                    var above = chunk.getBlockState(aux.set(x, y + 1, z));
                    if (!above.isAir() && !isClearablePlant(above)) continue;
                    if (!above.isAir()) chunk.setBlockState(aux, Blocks.AIR.defaultBlockState(), false);
                    ruBamboo.get().value().place(level, gen, mcRng, aux.immutable());
                }
            }

            if (jungle.isPresent() && rng.nextDouble() < .58) {
                int lx = 3 + rng.nextInt(10), lz = 3 + rng.nextInt(10);
                int x = cp.getBlockX(lx), z = cp.getBlockZ(lz);
                double inland = island.interior(x, z);
                double edge = shoreEdge(island, x, z);
                double cd = creekDistance(island, x - island.x(), z - island.z());
                double score = groveScore(island, x, z, inland, cd);
                if (inland >= edge + 20. && cd >= 14. && score >= .36) {
                    int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
                    if (y >= 67 && y <= maxBuild - 4) {
                        var soil = chunk.getBlockState(p.set(x, y, z));
                        boolean clear = isSoil(soil);
                        for (int h = 1; clear && h <= 7; h++) {
                            var s = chunk.getBlockState(aux.set(x, y + h, z));
                            if (!s.isAir() && !(h == 1 && isClearablePlant(s))) clear = false;
                        }
                        if (clear) {
                            var base = new BlockPos(x, y + 1, z);
                            if (!chunk.getBlockState(base).isAir()) {
                                chunk.setBlockState(base, Blocks.AIR.defaultBlockState(), false);
                            }
                            jungle.get().value().place(level, gen, mcRng, base);
                        }
                    }
                }
            }
        }

        // 2. Dense layered slender minecraft:bamboo groves using OCEAN_FLOOR so stalks
        // root cleanly beneath canopies and stop naturally below overhead leaves.
        for (int n = 0; n < 190; n++) {
            int lx = rng.nextInt(16), lz = rng.nextInt(16);
            int x = cp.getBlockX(lx), z = cp.getBlockZ(lz);
            double inland = island.interior(x, z);
            double cd = creekDistance(island, x - island.x(), z - island.z());
            double score = groveScore(island, x, z, inland, cd);
            if (score < 0.) continue;
            if (score < .15 && rng.nextDouble() > .48) continue;
            if (score < .34 && rng.nextDouble() > .78) continue;
            int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
            if (y < 64 || y > maxBuild) continue;
            var soil = chunk.getBlockState(p.set(x, y, z));
            if (!soil.is(BlockTags.BAMBOO_PLANTABLE_ON)
                    || soil.is(Blocks.BAMBOO) || soil.is(Blocks.BAMBOO_SAPLING)) continue;
            int height = score < .15 ? rng.nextInt(4, 10)
                    : score < .34 ? rng.nextInt(8, 16)
                    : rng.nextInt(11, 23);
            boolean open = true;
            for (int h = 1; h <= height; h++) {
                if (!chunk.getBlockState(p.setY(y + h)).isAir()) {
                    open = false;
                    break;
                }
            }
            if (!open) continue;
            for (int h = 1; h <= height; h++) {
                var leaves = h == height ? BambooLeaves.LARGE
                        : h >= height - 2 ? BambooLeaves.SMALL
                        : BambooLeaves.NONE;
                var stalk = Blocks.BAMBOO.defaultBlockState()
                        .setValue(BambooStalkBlock.AGE, 1)
                        .setValue(BambooStalkBlock.LEAVES, leaves)
                        .setValue(BambooStalkBlock.STAGE, h == height ? 1 : 0);
                chunk.setBlockState(p.setY(y + h), stalk, false);
            }
        }

        // 3. Lush mossy/grassy understory across clearings, creek banks, and grove floors.
        for (int n = 0; n < 64; n++) {
            int lx = rng.nextInt(16), lz = rng.nextInt(16);
            int x = cp.getBlockX(lx), z = cp.getBlockZ(lz);
            double inland = island.interior(x, z);
            if (inland < 3.) continue;
            double cd = creekDistance(island, x - island.x(), z - island.z());
            if (cd <= .4) continue;
            int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
            if (y < 64 || y > maxBuild) continue;
            var soil = chunk.getBlockState(p.set(x, y, z));
            if (!(soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.MOSS_BLOCK) || soil.is(Blocks.PODZOL))) continue;
            if (!chunk.getBlockState(aux.set(x, y + 1, z)).isAir()) continue;
            double score = groveScore(island, x, z, inland, cd);
            double mossNoise = NaturalIslands.noise(island.salt() ^ 881L, x / 13., z / 13.);
            if (mossNoise > .35 && soil.is(Blocks.GRASS_BLOCK)) {
                chunk.setBlockState(p, Blocks.MOSS_BLOCK.defaultBlockState(), false);
                soil = Blocks.MOSS_BLOCK.defaultBlockState();
            }
            int roll = rng.nextInt(100);
            if (roll < 24 && (soil.is(Blocks.MOSS_BLOCK) || mossNoise > .20)) {
                chunk.setBlockState(aux, Blocks.MOSS_CARPET.defaultBlockState(), false);
            } else if (roll < 56) {
                chunk.setBlockState(aux, Blocks.SHORT_GRASS.defaultBlockState(), false);
            } else if (roll < 80) {
                chunk.setBlockState(aux, Blocks.FERN.defaultBlockState(), false);
            } else if (roll < 90 && chunk.getBlockState(aux.set(x, y + 2, z)).isAir()) {
                chunk.setBlockState(aux.set(x, y + 1, z),
                        Blocks.LARGE_FERN.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), false);
                chunk.setBlockState(aux.set(x, y + 2, z),
                        Blocks.LARGE_FERN.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), false);
            } else if (score < 0. && roll < 96) {
                chunk.setBlockState(aux, Blocks.PINK_TULIP.defaultBlockState(), false);
            }
        }
    }

    @SubscribeEvent
    static void visit(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 ||
                !player.isAlive() || player.isCreative() || player.isSpectator()) return;
        var level = player.serverLevel();
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        var source = gen.naturalBiomes();
        if (source.chart() == null || source.chart().atlas.version() != 2) return;
        var pos = player.blockPosition();
        var island = source.layout().cellAt(pos.getX(), pos.getZ());
        if (!island.occupied() || island.biomeIndex() != SmpTerrain.BAMBOO
                || pos.getY() < 63 || island.interior(pos.getX(), pos.getZ()) < 8) return;
        var root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        var journal = root.getCompound(Player.PERSISTED_NBT_TAG);
        String key = "tpirateswg.SmpBambooNursery." + Long.toHexString(island.salt());
        if (journal.getBoolean(key)) return;
        if (!player.isShiftKeyDown() || !player.getMainHandItem().is(Items.BAMBOO)) {
            if (player.tickCount % 600 == 20) player.displayClientMessage(Component.translatableWithFallback(
                    "trip.tpirateswg.bamboo_watch", "Agache com bambu perto de um panda. Procure oito brotos altos ao redor dele."), true);
            return;
        }
        var pandas = level.getEntitiesOfClass(Panda.class,
                player.getBoundingBox().inflate(10, 4, 10), p -> p.isAlive() && player.hasLineOfSight(p));
        int best = 0;
        for (var panda : pandas) {
            var feet = panda.blockPosition();
            int stalks = 0;
            // One rooted stalk per column. A tall culm never counts as several plants.
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                var at = feet.offset(x, 0, z);
                if (!level.hasChunkAt(at)) continue;
                for (int dy = -2; dy <= 2; dy++) {
                    var base = at.above(dy);
                    if (level.getBlockState(base).is(Blocks.BAMBOO) && level.getBlockState(base.above()).is(Blocks.BAMBOO)
                            && !level.getBlockState(base.below()).is(Blocks.BAMBOO)) {
                        stalks++;
                        break;
                    }
                }
            }
            best = Math.max(best, stalks);
            if (stalks < 8) continue;
            journal.putBoolean(key, true);
            level.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, false, panda.getX(), panda.getEyeY(), panda.getZ(), 9, .4, .2, .4, .01);
            var gift = new ItemStack(Items.BONE_MEAL, 4);
            if (!player.addItem(gift)) player.drop(gift, false);
            player.displayClientMessage(Component.translatableWithFallback("trip.tpirateswg.bamboo_nursery",
                    "Clareira de criação encontrada. Use a farinha de osso para recuperar outro bambuzal."), false);
            return;
        }
        if (!pandas.isEmpty()) player.displayClientMessage(Component.translatableWithFallback(
                "trip.tpirateswg.bamboo_stems", "Bambus altos perto do panda · %s/8", best), true);
    }
}
