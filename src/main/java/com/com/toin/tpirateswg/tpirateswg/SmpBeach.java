package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import static net.minecraft.world.level.block.Blocks.*;

/** Reconstruct the same small grove in each intersecting chunk. No writes to neighbors. */
final class SmpBeach {
    private final NaturalBiomeSource source;
    private final ChunkAccess chunk;
    private final NaturalIslands.Island island;
    private final int outwardX, outwardZ;
    private final Block trunk;
    private final BlockState foliage;

    private SmpBeach(NaturalBiomeSource source, ChunkAccess chunk, NaturalIslands.Island island) {
        this.source = source;
        this.chunk = chunk;
        this.island = island;
        outwardX = Integer.signum(island.x());
        outwardZ = Integer.signum(island.z());
        String wood = switch (Math.floorMod(island.salt() >>> 8, 3)) {
            case 0 -> "regions_unexplored";
            case 1 -> "biomesoplenty";
            default -> "biomeswevegone";
        };
        trunk = optional(wood + ":palm_log", JUNGLE_LOG);
        var leaves = optional(wood + ":palm_leaves", JUNGLE_LEAVES).defaultBlockState();
        if (!leaves.hasProperty(LeavesBlock.PERSISTENT)) leaves = JUNGLE_LEAVES.defaultBlockState();
        foliage = leaves.setValue(LeavesBlock.PERSISTENT, true);
    }

    private static Block optional(String name, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(name)).orElse(fallback);
    }

    static void decorate(NaturalBiomeSource source, ChunkAccess chunk, NaturalIslands.Island island) {
        var cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX() - island.x()) > 54 || Math.abs(cp.getMiddleBlockZ() - island.z()) > 54) return;
        var beach = new SmpBeach(source, chunk, island);
        beach.shore();
        var random = new XoroshiroRandomSource(island.salt());
        // Local coordinates face the kingdom. Keep the approach between the two groups open.
        int bank = random.nextBoolean() ? 1 : -1;
        beach.palm(7 + random.nextInt(3), -4 * bank, 6, random);
        beach.palm(12 + random.nextInt(3), 4 * bank, 7, random);
        // Two unequal groups, sometimes separated by a crescent of bare sand.
        int grove = 2 + random.nextInt(5);
        beach.palm(grove, -12 * bank, 8, random);
        beach.palm(grove + 5, -13 * bank, 5, random);
        if (random.nextBoolean()) beach.palm(grove - 7, -14 * bank, 10, random);
        beach.palm(5 + random.nextInt(5), 12 * bank, 10, random);
        if (random.nextBoolean()) beach.palm(0, 14 * bank, 6, random);
        beach.palm(-8 - random.nextInt(5), (6 + random.nextInt(4)) * bank, 8, random);
        beach.palm(-13, -random.nextInt(8) * bank, 6, random);
    }

    // The SMP skips vanilla's unrestricted generation pool. Seed a small group on first
    // settlement only. This runs in the server player tick, never on a generation worker.
    static void settle(ServerLevel level, int slot) {
        if (slot < 0 || slot >= 4 || !level.getServer().isSameThread()
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        var source = generator.naturalBiomes();
        var center = SmpArrival.beach(slot);
        var permitted = SmpEcology.species(source, center);
        if (permitted == null || !permitted.contains(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.TURTLE))) return;
        int remaining = 2 - level.getEntitiesOfClass(Turtle.class, new AABB(center).inflate(35, 16, 35)).size();
        int dx = Integer.signum(center.getX()), dz = Integer.signum(center.getZ());
        var rng = new XoroshiroRandomSource(level.getSeed() ^ center.asLong());
        int bank = rng.nextBoolean() ? 1 : -1;
        for (int i = 0; remaining > 0 && i < 36; i++) {
            int side = (i < 18 ? bank : -bank) * (12 + rng.nextInt(7));
            int front = 6 + rng.nextInt(10);
            int x = center.getX() - dx * front + dz * side;
            int z = center.getZ() - dz * front - dx * side;
            var pos = new BlockPos(x, SmpTerrain.column(source,x,z).top() + 1, z);
            if (pos.getY() < 64 || pos.getY() > 66 || !level.isPositionEntityTicking(pos)
                    || level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
            var area = new AABB(pos).inflate(.4, 0, .4);
            if (!level.isEmptyBlock(pos) || !level.noCollision(area)
                    || !level.getEntities(null, area.inflate(.5)).isEmpty()
                    || !SpawnPlacements.checkSpawnRules(EntityType.TURTLE, level, MobSpawnType.CHUNK_GENERATION, pos, rng))
                continue;
            if (EntityType.TURTLE.spawn(level, pos, MobSpawnType.CHUNK_GENERATION) != null) remaining--;
        }
    }

    private void shore() {
        var cp = chunk.getPos();
        var random = new XoroshiroRandomSource(island.salt() ^ cp.toLong() ^ 93875L);
        Block[] grasses = {optional("biomeswevegone:beach_grass", null),
                optional("regions_unexplored:short_sandy_grass", null),
                optional("biomesoplenty:dune_grass", null)};
        for (int i = 0; i < 16; i++) for (int k = 0; k < 16; k++) {
            int x = cp.getBlockX(i), z = cp.getBlockZ(k);
            int dx = x - island.x(), dz = z - island.z();
            int r2 = dx*dx + dz*dz;
            int forward = -dx*outwardX - dz*outwardZ;
            int side = dx*outwardZ - dz*outwardX;
            boolean strip = Math.abs(side) == 3 || Math.abs(side) == 4;
            if (r2 < 16 || r2 > 44*44 || forward > 0 && !strip && Math.abs(side) <= 10) continue;
            int y = SmpTerrain.column(source, x, z).top();
            var floor = new BlockPos(x, y, z);
            if (!chunk.getBlockState(floor).is(SAND)) continue;
            double patch = NaturalIslands.noise(island.salt()+57, dx/4.7, dz/4.7);
            if (y >= 63 && chunk.getBlockState(floor.above()).isAir()) {
                Block grass = grasses[Math.floorMod((dx >> 3) + (dz >> 3), 3)];
                if ((patch > .14 || strip) && random.nextFloat() < .53) {
                    if (grass != null && !grass.defaultBlockState().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF))
                        chunk.setBlockState(floor.above(), grass.defaultBlockState(), false);
                    else if (random.nextInt(7) == 0) chunk.setBlockState(floor.above(), DEAD_BUSH.defaultBlockState(), false);
                }
            } else if (y >= 50 && y < 61 && patch > .07 && chunk.getBlockState(floor.above()).is(WATER)) {
                if (random.nextInt(9) == 0) {
                    chunk.setBlockState(floor, BRAIN_CORAL_BLOCK.defaultBlockState(), false);
                    chunk.setBlockState(floor.above(), SEA_PICKLE.defaultBlockState()
                            .setValue(SeaPickleBlock.PICKLES, 1 + random.nextInt(3)), false);
                } else if (random.nextBoolean()) chunk.setBlockState(floor.above(), SEAGRASS.defaultBlockState(), false);
            }
        }
    }

    private void put(int x, int y, int z, BlockState state) {
        if ((x >> 4) != chunk.getPos().x || (z >> 4) != chunk.getPos().z) return;
        int dx = x - island.x(), dz = z - island.z();
        int pad = SmpArrival.sandHeight(outwardX == 0, -dx*outwardX - dz*outwardZ, dx*outwardZ - dz*outwardX);
        // Keep the broken mast and standing passengers clear of drooping fronds.
        if (pad >= 0 && y <= pad + 4) return;
        chunk.setBlockState(new BlockPos(x, y, z), state, false);
    }

    private void palm(int front, int side, int height, XoroshiroRandomSource random) {
        int x = island.x() - outwardX*front + outwardZ*side;
        int z = island.z() - outwardZ*front - outwardX*side;
        int y = SmpTerrain.column(source, x, z).top();
        int h = height + random.nextInt(3);
        int leanX = Math.abs(front) > Math.abs(side) ? -Integer.signum(front)*outwardX : Integer.signum(side)*outwardZ;
        int leanZ = Math.abs(front) > Math.abs(side) ? -Integer.signum(front)*outwardZ : -Integer.signum(side)*outwardX;
        for (int i = 1; i <= h; i++) {
            put(x, y+i, z, trunk.defaultBlockState());
            if (i == 3 || i == 6) {
                x += leanX;
                z += leanZ;
                put(x, y+i, z, trunk.defaultBlockState());
            }
        }
        y += h;
        put(x, y+1, z, foliage);
        put(x, y+2, z, foliage);
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
            if (a == 0 && b == 0) continue;
            int length = (a*b == 0 ? 4 : 3) + random.nextInt(2);
            for (int i = 1; i <= length; i++) {
                int drop = i == length ? 2 : i == length-1 ? 1 : 0;
                put(x+a*i, y+1-drop, z+b*i, foliage);
                if (i == 1 || drop > 0) put(x+a*i, y+2-drop, z+b*i, foliage);
                if (i == 2 && a*b == 0) put(x+a*i+b, y+1, z+b*i-a, foliage);
            }
        }
    }
}
