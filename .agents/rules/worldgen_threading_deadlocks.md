---
description: Thread safety and deadlock prevention rules for PiratesWorldGen world generation
globs: src/main/java/**/*.java
---

# WorldGen Thread Safety & Deadlock Prevention

Minecraft world generation runs concurrently across multiple worker threads (`applyBiomeDecoration`, `createStructures`, etc.). Violating thread safety will freeze or deadlock the integrated server.

### 1. Chunk Access
- **NEVER call `level.getChunk(cx, cz)` on worker threads.** This is a blocking call that waits for chunk generation. If the requested chunk is waiting on this worker thread, it deadlocks.
- **Always use the current chunk directly** (`chunk` parameter passed into methods).
- **For neighboring chunks, use non-blocking lookup:**
  ```java
  if (level.getLevel() instanceof ServerLevel sl && sl.getChunkSource() instanceof ServerChunkCache scc) {
      ChunkAccess neighbor = scc.getChunkNow(cx, cz); // Returns null if not ready; NEVER blocks
  }
  ```

### 2. Entity Spawning
- **NEVER call `level.addFreshEntity()` or `level.getLevel().addFreshEntity()` directly on a worldgen worker thread.**
- **NEVER call `level.getCurrentDifficultyAt()`** or instantiate `DifficultyInstance` with live world difficulty on worker threads (it queries `ServerChunkCache` and blocks).
- **ALWAYS defer entity and boss spawning to the server thread:**
  ```java
  if (level.getServer() != null) {
      final WorldGenLevel finalLevel = level;
      final BlockPos finalPos = spawnPos;
      level.getServer().execute(() -> {
          Entity entity = entityType.create(finalLevel.getLevel());
          if (entity != null) {
              entity.setPos(finalPos.getX() + 0.5, finalPos.getY(), finalPos.getZ() + 0.5);
              if (entity instanceof Mob mob) {
                  DifficultyInstance diff = new DifficultyInstance(finalLevel.getLevel().getDifficulty(), 0L, 0L, 0.0F);
                  mob.finalizeSpawn(finalLevel, diff, MobSpawnType.STRUCTURE, null);
                  mob.setPersistenceRequired();
              }
              finalLevel.getLevel().addFreshEntity(entity);
          }
      });
  }
  ```

### 3. Concurrency & Random Sources
- **NEVER call `level.getRandom()`** on worldgen worker threads. Under load, `LegacyRandomSource` concurrent access throws crashes.
- **ALWAYS use deterministic local random sources:**
  ```java
  RandomSource random = RandomSource.create(level.getSeed() ^ cPos.toLong());
  // or
  XoroshiroRandomSource xoro = new XoroshiroRandomSource(seed);
  ```
