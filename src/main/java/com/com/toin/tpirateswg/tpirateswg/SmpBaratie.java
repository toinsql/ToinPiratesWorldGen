package com.com.toin.tpirateswg.tpirateswg;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.Vec3;

/** One complete vessel, anchored to an atlas occurrence and painted in its owning chunks. */
final class SmpBaratie {
    static final String ID = "baratie";
    private static final int KEEL = 55;
    private static final int WATERLINE = 63;
    private static final int LENGTH_RADIUS = 70;
    private static final int WIDTH_RADIUS = 44;
    private final ConcurrentHashMap<NaturalIslands.Island, Optional<SmpModels.Placement>> plans =
            new ConcurrentHashMap<>();
    private final SmpFlashDiscoveries harbor = new SmpFlashDiscoveries();

    private static int turn(NaturalIslands.Island island) {
        return Math.floorMod(island.salt(), 4);
    }

    private static int centerX(NaturalIslands.Island island) {
        return island.x() + Math.floorMod(island.salt() >> 16, 41) - 20;
    }

    private static int centerZ(NaturalIslands.Island island) {
        return island.z() + Math.floorMod(island.salt() >> 32, 41) - 20;
    }

    static Vec3 point(NaturalIslands.Island island, double x, double y, double z) {
        double u, v;
        switch (turn(island)) {
            case 1 -> { u = -z; v = x; }
            case 2 -> { u = -x; v = -z; }
            case 3 -> { u = z; v = -x; }
            default -> { u = x; v = z; }
        }
        return new Vec3(centerX(island) + u, WATERLINE + y, centerZ(island) + v);
    }

    static BlockPos counter(NaturalIslands.Island island) {
        return cell(island, 0, 7, 16);
    }

    /** Celula do modelo no mundo, girada como ele. */
    static BlockPos cell(NaturalIslands.Island island, int x, int y, int z) { var p = point(island, x, y, z); return new BlockPos((int) Math.round(p.x), (int) Math.round(p.y), (int) Math.round(p.z)); }

    void beforeVegetation(NaturalChunkGenerator generator,NaturalIslands.Island island,SmpPorts district,
                          WorldGenLevel level,RandomState random,ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        if (Math.abs(cp.getMiddleBlockX()-centerX(island))>151
                || Math.abs(cp.getMiddleBlockZ()-centerZ(island))>151) return;
        var result = plans.computeIfAbsent(island, key -> plan(generator, key, level, random));
        if (result.isEmpty()) return;
        var placement = result.get();
        var hull=new SmpRoutes.Site(ID,centerX(island),KEEL,centerZ(island),turn(island),placement.model);
        harbor.beforeVegetation(generator,island,district,level,random,chunk,
                centerX(island),centerZ(island),java.util.List.of(hull));
        // Fregueses atracados: botes e veleiros de cores diferentes, dos dois lados e atras da cauda.
        for (var b : fleet(island)) if (Math.abs(cp.getMiddleBlockX()-b.x)<26 && Math.abs(cp.getMiddleBlockZ()-b.z)<26) b.draw(chunk,new BlockPos.MutableBlockPos());
        if (Math.abs(cp.getMiddleBlockX()-centerX(island))>LENGTH_RADIUS+8
                || Math.abs(cp.getMiddleBlockZ()-centerZ(island))>LENGTH_RADIUS+8) return;
        placement.draw(chunk,new BlockPos.MutableBlockPos());
        SmpFlashDiscoveries.protectModel(chunk,placement.model,placement.x,placement.y,placement.z,placement.y+1);
        if (!(chunk instanceof ProtoChunk)) return;
        int u = cp.getMinBlockX() - placement.x, v = cp.getMinBlockZ() - placement.z;
        for (var cell : placement.model.cells()) {
            if (cell.x() < u || cell.x() >= u + 16 || cell.z() < v || cell.z() >= v + 16
                    || !cell.state().hasBlockEntity()) continue;
            var marker = new CompoundTag();
            marker.putString("id", "DUMMY");
            marker.putInt("x", placement.x + cell.x());
            marker.putInt("y", placement.y + cell.y());
            marker.putInt("z", placement.z + cell.z());
            if (cell.state().is(Blocks.CHEST) || cell.state().is(Blocks.BARREL)) {
                long seed = SmpClimate.mix(island.salt() ^ (cell.x() * 73856093L ^ cell.y() * 19349663L ^ cell.z() * 83492791L));
                marker.putString("id", cell.state().is(Blocks.CHEST) ? "minecraft:chest" : "minecraft:barrel");
                marker.putString("LootTable", SmpStock.table(ID, cell.state().is(Blocks.BARREL), seed).location().toString());
                marker.putLong("LootTableSeed", seed);
            }
            chunk.setBlockEntityNbt(marker);
        }
    }

    private final ConcurrentHashMap<NaturalIslands.Island, java.util.List<SmpModels.Placement>> boats = new ConcurrentHashMap<>();
    /** x, z no espaco do navio, modelo e giro. */
    private static final int[][] MOORED = {{-54,-12,0,1},{-52,14,1,0},{-58,34,4,0},{-60,-38,2,1},{-70,2,5,1},{-74,-20,6,0},{-72,58,3,1},{54,-26,1,2},{57,22,3,0},{52,2,0,3},{68,-6,4,2},{70,44,2,1},{62,-56,6,1},{-18,-88,2,0},{22,-92,5,1},{4,92,1,3},{-30,84,0,0}};

    private java.util.List<SmpModels.Placement> fleet(NaturalIslands.Island island) {
        return boats.computeIfAbsent(island, k -> {
            var out = new java.util.ArrayList<SmpModels.Placement>();
            var rng = new java.util.SplittableRandom(k.salt() ^ 0x424F4154L);
            for (var m : MOORED) {
                if (rng.nextInt(6) == 0) continue;
                var p = point(k, m[0] + rng.nextInt(5) - 2, 0, m[1] + rng.nextInt(5) - 2);
                var model = SmpModels.boat(m[2], turn(k) + m[3]);
                if (model != null) out.add(new SmpModels.Placement(model, (int) p.x, WATERLINE - 2, (int) p.z));
            }
            return java.util.List.copyOf(out);
        });
    }

    private static Optional<SmpModels.Placement> plan(NaturalChunkGenerator generator,
                                                     NaturalIslands.Island island, WorldGenLevel level,
                                                     RandomState random) {
        var model = SmpModels.baratie(turn(island));
        if (model == null) return Optional.empty();
        int x = centerX(island), z = centerZ(island);
        // Check the hull and its sea approach without requesting neighbouring chunks.
        for (int dx = -WIDTH_RADIUS-8; dx <= WIDTH_RADIUS+8; dx += 9) {
            for (int dz = -LENGTH_RADIUS-10; dz <= LENGTH_RADIUS+10; dz += 10) {
                var p = point(island, dx, 0, dz);
                if (!generator.naturalBiomes().layout().cellAt((int)p.x, (int)p.z).equals(island)
                        || generator.getBaseHeight((int)p.x, (int)p.z, Heightmap.Types.OCEAN_FLOOR_WG,
                                level, random) >= KEEL) {
                    com.mojang.logging.LogUtils.getLogger().warn("Baratie rejected seabed at {} for {}", p, island.salt());
                    return Optional.empty();
                }
            }
        }
        com.mojang.logging.LogUtils.getLogger().info("Baratie x={} z={} keel={} turn={}", x, z, KEEL, turn(island));
        return Optional.of(new SmpModels.Placement(model, x, KEEL, z));
    }
}
