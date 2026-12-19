package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

@EventBusSubscriber(modid = tpirateswg.MODID)
public class StructureSpawnBypassHandler {

    @SubscribeEvent
    public static void onMobSpawnCheck(MobSpawnEvent.PositionCheck event) {
        // If the chunk is in our whitelist (a custom structure is placed here)
        // we can relax spawn rules so mobs from the biome can spawn on the structure's blocks (like wood, bricks, etc)
        long chunkLong = ChunkPos.asLong(event.getEntity().getBlockX() >> 4, event.getEntity().getBlockZ() >> 4);
        if (CustomBiomeStructureSpawner.STRUCTURE_CHUNK_WHITELIST.contains(chunkLong)) {
            // Force allow the spawn position check so biome mobs can spawn on any solid block of the structure
            event.setResult(MobSpawnEvent.PositionCheck.Result.SUCCEED);
        }
    }
}
