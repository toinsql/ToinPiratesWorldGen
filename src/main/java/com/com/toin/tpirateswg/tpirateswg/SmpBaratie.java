package com.com.toin.tpirateswg.tpirateswg;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Direction;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.Vec3;

/** One complete vessel, anchored to an atlas occurrence and painted in its owning chunks. */
@EventBusSubscriber(modid = tpirateswg.MODID)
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
        return BlockPos.containing(point(island, 0, 5, 19));
    }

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
        if (Math.abs(cp.getMiddleBlockX()-centerX(island))>LENGTH_RADIUS+8
                || Math.abs(cp.getMiddleBlockZ()-centerZ(island))>LENGTH_RADIUS+8) return;
        placement.draw(chunk,new BlockPos.MutableBlockPos());
        SmpFlashDiscoveries.protectModel(chunk,placement.model,placement.x,placement.y,placement.z,placement.y+1);
        if (!(chunk instanceof ProtoChunk)) return;
        int u = cp.getMinBlockX() - placement.x, v = cp.getMinBlockZ() - placement.z;
        var stores = BlockPos.containing(point(island, 12, 1, 9));
        for (var cell : placement.model.cells()) {
            if (cell.x() < u || cell.x() >= u + 16 || cell.z() < v || cell.z() >= v + 16
                    || !cell.state().hasBlockEntity()) continue;
            var marker = new CompoundTag();
            marker.putString("id", "DUMMY");
            marker.putInt("x", placement.x + cell.x());
            marker.putInt("y", placement.y + cell.y());
            marker.putInt("z", placement.z + cell.z());
            if (cell.state().is(Blocks.CHEST) && marker.getInt("x") == stores.getX()
                    && marker.getInt("y") == stores.getY() && marker.getInt("z") == stores.getZ()) {
                marker.putString("id", "minecraft:chest");
                marker.putString("LootTable", "minecraft:chests/shipwreck_supply");
                marker.putLong("LootTableSeed", island.salt() ^ stores.asLong());
            }
            chunk.setBlockEntityNbt(marker);
        }
    }

    @SubscribeEvent
    static void residents(ChunkEvent.Load event) {
        if (!event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        var source = generator.naturalBiomes();
        if (source.chart() == null || source.chart().atlas.version() != 2) return;
        var cp = event.getChunk().getPos();
        var island = source.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        var profile = SmpPorts.get(island.biomeIndex());
        if (profile == null || !profile.offshoreVessel()) return;
        schedule(level, cp, BlockPos.containing(point(island, 2, 5, 23)),
                VillagerProfession.BUTCHER, "Cozinha do Baratiê");
        schedule(level, cp, BlockPos.containing(point(island, -4, 5, -21)),
                VillagerProfession.FISHERMAN, "Recepção do Baratiê");
    }

    private static void schedule(ServerLevel level, ChunkPos cp,
                                 BlockPos feet, VillagerProfession role, String name) {
        if (!cp.equals(new ChunkPos(feet))) return;
        var server = level.getServer();
        server.tell(new TickTask(server.getTickCount(), () -> {
            var chunk = level.getChunkSource().getChunkNow(cp.x, cp.z);
            if (chunk == null || !chunk.getBlockState(feet).isAir()
                    || !chunk.getBlockState(feet.above()).isAir()
                    || !chunk.getBlockState(feet.below()).isFaceSturdy(chunk, feet.below(), Direction.UP)
                    || !chunk.getBlockState(feet.below()).is(role == VillagerProfession.BUTCHER
                            ? Blocks.POLISHED_ANDESITE
                            : Blocks.OAK_PLANKS)) return;
            var bounds = EntityType.VILLAGER.getDimensions().makeBoundingBox(
                    feet.getX()+.5, feet.getY(), feet.getZ()+.5);
            if (!level.noCollision(bounds) || !level.getEntities(null, bounds).isEmpty()) return;
            var villager = EntityType.VILLAGER.spawn(level, feet, MobSpawnType.STRUCTURE);
            if (villager != null) {
                villager.setVillagerData(villager.getVillagerData().setProfession(role));
                villager.setCustomName(net.minecraft.network.chat.Component.literal(name));
                villager.setPersistenceRequired();
                villager.addTag("tpirateswg_baratie_crew");
            }
        }));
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
