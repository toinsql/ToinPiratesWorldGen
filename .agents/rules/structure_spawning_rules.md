---
description: Rules for custom structure placement, Jigsaw assembly, and advancement tracking in PiratesWorldGen
globs: src/main/java/**/*.java
---

# Structure Spawning & Advancement Compatibility Rules

Structures in PiratesWorldGen are placed either via Native Jigsaw (`generateRegisteredStructures`), Jigsaw Surface Assembly (`tryJigsawAssemblyAtSurface`), or NBT Template placement (`placeStructure`).

### 1. Advancements & Structure References
Minecraft advancements (e.g., Alex's Caves `location: { structures: "alexscaves:licowitch_tower" }`) and the `/locate structure` command rely on `StructureManager.getStructureWithPieceAt(pos, structure)`:

1. **The chunk where the player stands MUST contain a reference in its reference table:**
   ```java
   chunk.addReferenceForStructure(structure, startChunkPosLong);
   ```
2. **The origin chunk MUST register both the start and reference directly:**
   - **NEVER** use `getChunkIfLoaded(level, cx, cz)` to look up the origin chunk (`cPos`), because generating chunks are not yet present in `ServerChunkCache.getChunkNow()` and will return `null`.
   - Always call on the provided `chunk` parameter:
     ```java
     chunk.setStartForStructure(structure, start);
     chunk.addReferenceForStructure(structure, chunk.getPos().toLong());
     if (sm != null) {
         try {
             sm.setStartForStructure(SectionPos.bottomOf(chunk), structure, start, chunk);
         } catch (Throwable ignored) {}
     }
     ```
3. **Multi-chunk Bounding Boxes:**
   - When a structure spans multiple chunks, add all overlapping chunk positions to `STRUCTURE_CHUNK_WHITELIST`.
   - For neighbor chunks, if they are already loaded via `getChunkIfLoaded()`, add the reference.

### 2. Multi-Piece Jigsaw Structures (`tryJigsawAssemblyAtSurface`)
- Structures with multiple dynamic pieces (e.g. `alexscaves:gingerbread_town`, `alexscaves:donut_arch`, `alexscaves:licowitch_tower`) do NOT have a single `.nbt` root file.
- They must be assembled at the surface using `JigsawPlacement.addPieces()` with `Structure.GenerationContext` starting at `groundY + 1`.
- Start pool holders and depth/distance parameters must be looked up from the live `Registries.STRUCTURE` and `Registries.TEMPLATE_POOL`.

### 3. NBT Structure Templates (`placeStructure`)
- Always compute the post-rotation bounding box:
  ```java
  BoundingBox bb = template.getBoundingBox(settings, placePos);
  ```
- Wrap the bounding box in a `DummyPiece(bb)` and `StructureStart` so Minecraft knows the structure volume:
  ```java
  DummyPiece dummyPiece = new DummyPiece(bb);
  PiecesContainer container = new PiecesContainer(List.of(dummyPiece));
  StructureStart dummyStart = new StructureStart(structure, chunk.getPos(), 0, container);
  ```
- Foundation fill: only fill downward from actual solid non-air blocks at the structure's base that hover over air. Never extend arches, overhangs, or decoration down to the ground.
