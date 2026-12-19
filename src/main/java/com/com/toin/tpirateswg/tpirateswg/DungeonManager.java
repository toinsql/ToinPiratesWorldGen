package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// NOTE: NEVER call level.getCurrentDifficultyAt() or level.getHeight() during worldgen decoration
// (applyBiomeDecoration). Both internally call ServerChunkCache.getChunk() synchronously which
// deadlocks when called from a Worker-Main thread while the server thread is waiting for worker
// tasks. Use a safe static DifficultyInstance instead.

public class DungeonManager {
    
    // Tracks active dungeons: Structure Name -> List of Active Dungeons
    public static class DungeonInstance {
        public String structureName;
        public String mobId; // Configured mob ID to spawn
        public AABB boundingBox;
        public UUID bossId;
        public boolean isConquered;
        public long lastSpawnTick;
        
        public DungeonInstance(String name, String mobId, AABB bb) {
            this.structureName = name;
            this.mobId = mobId;
            this.boundingBox = bb;
            this.isConquered = false;
        }
    }
    
    // In a real mod, this should be serialized to World Saved Data!
    // For now, keeping it in memory.
    private static final Map<UUID, DungeonInstance> activeDungeons = new ConcurrentHashMap<>();

    public static DungeonInstance getDungeonAt(BlockPos pos) {
        if (pos == null) return null;
        for (DungeonInstance d : activeDungeons.values()) {
            if (d.boundingBox != null && d.boundingBox.contains(pos.getX(), pos.getY(), pos.getZ())) {
                return d;
            }
        }
        return null;
    }
    
    public static void registerDungeon(Level level, String structureName, String bossId, String mobId, net.minecraft.world.level.levelgen.structure.BoundingBox box) {
        AABB aabb = new AABB(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
        DungeonInstance dungeon = new DungeonInstance(structureName, mobId, aabb);
        
        if (level instanceof ServerLevel serverLevel) {
            // Spawn the Boss!
            if (bossId != null && !bossId.isBlank()) {
                String[] availableBosses = bossId.split(",");
                // Use a local seeded random - NEVER use level.getRandom() on worldgen threads (crashes LegacyRandomSource)
                java.util.Random localRand = new java.util.Random(box.minX() * 31L + box.minZ());
                String selectedBoss = availableBosses[localRand.nextInt(availableBosses.length)].trim();
                
                var typeOpt = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(selectedBoss));
                if (typeOpt.isPresent() && serverLevel.getServer() != null) {
                    final var bossType = typeOpt.get();
                    final String bossName = selectedBoss;
                    serverLevel.getServer().execute(() -> {
                        Entity boss = bossType.create(serverLevel);
                        if (boss != null) {
                            double cx = box.minX() + (box.maxX() - box.minX()) / 2.0;
                            double cz = box.minZ() + (box.maxZ() - box.minZ()) / 2.0;
                            int y = box.minY() + 1;
                            boss.setPos(cx, y, cz);
                            if (boss instanceof Mob mob) {
                                DifficultyInstance difficulty = new DifficultyInstance(serverLevel.getDifficulty(), 0L, 0L, 0.0F);
                                mob.finalizeSpawn(serverLevel, difficulty, MobSpawnType.STRUCTURE, null);
                                mob.setPersistenceRequired();
                            }
                            serverLevel.addFreshEntity(boss);
                            dungeon.bossId = boss.getUUID();
                            tpirateswg.LOGGER.info("[DungeonManager] Spawned Boss {} for dungeon {} at pos ({}, {}, {}) (deferred)", bossName, structureName, (int)cx, y, (int)cz);
                        }
                    });
                }
            }
        }
        
        activeDungeons.put(UUID.randomUUID(), dungeon);
    }
    
    public static void tick(ServerLevel level) {
        long time = level.getGameTime();
        if (time % 100 != 0) return; // Process every 5 seconds

        for (DungeonInstance dungeon : activeDungeons.values()) {
            if (dungeon.isConquered) continue;

            // Check if boss is dead
            if (dungeon.bossId != null) {
                Entity boss = level.getEntity(dungeon.bossId);
                if (boss == null || !boss.isAlive()) {
                    dungeon.isConquered = true;
                    tpirateswg.LOGGER.info("[DungeonManager] Boss defeated! Dungeon {} is conquered.", dungeon.structureName);
                    continue;
                }
            }

            // Spawn regular mobs
            String mobIdStr = dungeon.mobId;
            if (mobIdStr != null && !mobIdStr.isBlank() && (time - dungeon.lastSpawnTick > 400)) {
                String[] availableMobs = mobIdStr.split(",");
                String mobId = availableMobs[level.random.nextInt(availableMobs.length)].trim();

                // Count current mobs of this type in the bounding box
                var typeOpt = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(mobId));
                if (typeOpt.isEmpty()) continue;

                var entityType = typeOpt.get();
                long count = level.getEntities(entityType, dungeon.boundingBox, e -> e.isAlive()).size();

                if (count < 10) { // Max 10 mobs per dungeon
                    double x = dungeon.boundingBox.minX + level.random.nextDouble() * (dungeon.boundingBox.maxX - dungeon.boundingBox.minX);
                    double z = dungeon.boundingBox.minZ + level.random.nextDouble() * (dungeon.boundingBox.maxZ - dungeon.boundingBox.minZ);

                    // PERF FIX: only query height if the chunk is already loaded — level.getHeight() can
                    // trigger a synchronous chunk load on the server tick thread which causes stalls.
                    int cx = ((int) x) >> 4;
                    int cz = ((int) z) >> 4;
                    if (!level.hasChunk(cx, cz)) continue;

                    int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)x, (int)z);

                    if (y >= dungeon.boundingBox.minY && y <= dungeon.boundingBox.maxY) {
                        Entity mob = entityType.create(level);
                        if (mob != null) {
                            mob.setPos(x, y + 1, z);
                            if (mob instanceof Mob m) {
                                // Safe: never call getCurrentDifficultyAt on a worker/server tick thread path
                                DifficultyInstance difficulty = new DifficultyInstance(level.getDifficulty(), 0L, 0L, 0.0F);
                                m.finalizeSpawn(level, difficulty, MobSpawnType.SPAWNER, null);
                            }
                            level.addFreshEntity(mob);
                            dungeon.lastSpawnTick = time;
                        }
                    }
                }
            }
        }
    }
}
