---
description: NeoForge 1.21.1 package paths, signatures, and API conventions for PiratesWorldGen
globs: src/main/java/**/*.java
---

# NeoForge 1.21.1 API & Mapping Rules

When writing code against NeoForge 1.21.1 (`21.1.248`), follow these confirmed class locations:

### 1. Structure Packages
- `DimensionPadding` is located in `net.minecraft.world.level.levelgen.structure.pools.DimensionPadding` (Use `DimensionPadding.ZERO`). Do **NOT** import from `structure.DimensionPadding`.
- `PoolAliasLookup` is in `net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup` (Use `PoolAliasLookup.EMPTY`).
- `LiquidSettings` is in `net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings` (Use `LiquidSettings.APPLY_WATERLOGGING`).
- `JigsawPlacement.addPieces(...)` signature in 1.21.1 takes 11 parameters:
  ```java
  JigsawPlacement.addPieces(
      genCtx,
      startPoolHolder,
      Optional<ResourceLocation> startJigsawName,
      int depth,
      BlockPos startPos,
      boolean useExpansionHack,
      Optional<Heightmap.Types> heightmap,
      int maxDistFromCenter,
      PoolAliasLookup poolAliasLookup,
      DimensionPadding dimensionPadding,
      LiquidSettings liquidSettings
  );
  ```

### 2. World & Generator Context
- `WorldGenLevel` does **NOT** have a `structureManager()` method. Use `level.getLevel().structureManager()`.
- `WorldgenRandom.setDecoratorSeed(...)` does not exist in 1.21.1. Seed `XoroshiroRandomSource` or `WorldgenRandom` directly via its constructor.
- `GenerationStub.generator()` returns `Either<Consumer<StructurePiecesBuilder>, StructurePiecesBuilder>`. Check `either.right().isPresent()` and `either.left().ifPresent(...)`.
