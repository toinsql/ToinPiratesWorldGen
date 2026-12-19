package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class TerrainEdits {
    static final int STEP = 8;
    static final int SIDE = NaturalIslands.CELL_SIZE / STEP + 1;
    static final int MAX_PAINT = 96;
    private static final Codec<Integer> CELL = Codec.intRange(-SculptedIsland.CELL_LIMIT, SculptedIsland.CELL_LIMIT);
    static final TerrainEdits EMPTY = new TerrainEdits(Map.of(), List.of());
    static final Codec<TerrainEdits> CODEC = RecordCodecBuilder.<TerrainEdits>create(builder -> builder.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Layer.CODEC).optionalFieldOf("biomes", Map.of()).forGetter(edits -> edits.biomes),
            Cell.CODEC.listOf(0, 32).optionalFieldOf("islands", List.of()).forGetter(edits -> edits.cells)
    ).apply(builder, TerrainEdits::new)).validate(edits -> edits.cells.size() == edits.byCell.size() && edits.biomes.size() <= 128
            ? DataResult.success(edits) : DataResult.error(() -> "Duplicate island or too many biome profiles"));

    private final Map<ResourceLocation, Layer> biomes;
    private final List<Cell> cells;
    private final Map<Long, Cell> byCell;

    private TerrainEdits(Map<ResourceLocation, Layer> biomes, List<Cell> cells) {
        this.biomes = Map.copyOf(biomes);
        this.cells = List.copyOf(cells);
        var index = new java.util.HashMap<Long, Cell>();
        cells.forEach(cell -> index.put(NaturalIslands.key(cell.x(), cell.z()), cell));
        this.byCell = Map.copyOf(index);
    }

    boolean isEmpty() {
        return biomes.isEmpty() && cells.isEmpty();
    }

    Cell cell(NaturalIslands.Island island) {
        return byCell.isEmpty() ? null : byCell.get(NaturalIslands.key(island.cellX(), island.cellZ()));
    }

    Layer biome(ResourceLocation id) {
        return id == null ? Layer.EMPTY : biomes.getOrDefault(id, Layer.EMPTY);
    }

    Map<ResourceLocation, Layer> biomeLayers() {
        return biomes;
    }

    List<Cell> cells() {
        return cells;
    }

    record Cell(int x, int z, Optional<ResourceLocation> biome, Layer layer) {
        static final Codec<Cell> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                CELL.fieldOf("cell_x").forGetter(Cell::x),
                CELL.fieldOf("cell_z").forGetter(Cell::z),
                ResourceLocation.CODEC.optionalFieldOf("biome").forGetter(Cell::biome),
                Layer.CODEC.fieldOf("layer").forGetter(Cell::layer)
        ).apply(builder, Cell::new));
    }

    record Layer(Optional<Style> style, Optional<Paint> paint, Optional<SculptedIsland.Palette> surface,
                 Optional<CaveRule> caves) {
        static final Layer EMPTY = new Layer(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        static final Codec<Layer> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Style.CODEC.optionalFieldOf("style").forGetter(Layer::style),
                Paint.CODEC.optionalFieldOf("paint").forGetter(Layer::paint),
                SculptedIsland.Palette.CODEC.optionalFieldOf("surface").forGetter(Layer::surface),
                CaveRule.CODEC.optionalFieldOf("caves").forGetter(Layer::caves)
        ).apply(builder, Layer::new));

        double displacement(int x, int z, int profileX, int profileZ) {
            return paint.isPresent() ? paint.get().sample(x, z, profileX, profileZ) : 0;
        }
    }

    record CaveRule(Optional<ResourceLocation> biome, int minY, int maxY, int shoreBuffer) {
        static final Codec<CaveRule> CODEC = RecordCodecBuilder.<CaveRule>create(builder -> builder.group(
                ResourceLocation.CODEC.optionalFieldOf("biome").forGetter(CaveRule::biome),
                Codec.intRange(-64, 39).optionalFieldOf("min_y", -56).forGetter(CaveRule::minY),
                Codec.intRange(-63, 40).optionalFieldOf("max_y", 16).forGetter(CaveRule::maxY),
                Codec.intRange(16, 192).optionalFieldOf("shore_buffer", 48).forGetter(CaveRule::shoreBuffer)
        ).apply(builder, CaveRule::new)).validate(rule -> rule.minY < rule.maxY
                ? DataResult.success(rule) : DataResult.error(() -> "O Y mínimo da caverna precisa ser menor que o máximo."));

        boolean contains(int y, double inland) {
            return y >= minY && y <= maxY && inland >= shoreBuffer;
        }
    }

    record Style(float relief, float roughness, int elevation) {
        static final Style TECTONIC = new Style(1, 1, 0);
        static final Codec<Style> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                Codec.floatRange(.25f, 2.5f).fieldOf("relief").forGetter(Style::relief),
                Codec.floatRange(0, 2.5f).fieldOf("roughness").forGetter(Style::roughness),
                Codec.intRange(-64, 64).fieldOf("elevation").forGetter(Style::elevation)
        ).apply(builder, Style::new));
    }

    static final class Paint {
        static final Codec<Paint> CODEC = Codec.INT_STREAM.comapFlatMap(stream -> {
            int[] values = stream.limit((long) SIDE * SIDE + 1).toArray();
            if (values.length != SIDE * SIDE) return DataResult.error(() -> "Invalid terrain brush grid size");
            for (int value : values) {
                if (value < -MAX_PAINT || value > MAX_PAINT) {
                    return DataResult.error(() -> "Terrain brush intensity is out of range");
                }
            }
            return DataResult.success(new Paint(values));
        }, paint -> IntStream.of(paint.values));

        private final int[] values;

        private Paint(int[] values) {
            this.values = values;
        }

        private double sample(int x, int z, int profileX, int profileZ) {
            int edge = Math.min(edge(x, z), edge(profileX, profileZ));
            if (edge < NaturalIslands.EDIT_MARGIN) return 0;
            int col = profileX / STEP;
            int row = profileZ / STEP;
            int index = row * SIDE + col;
            double fractionX = (profileX % STEP) / (double) STEP;
            double fractionZ = (profileZ % STEP) / (double) STEP;
            double north = Mth.lerp(fractionX, values[index], values[index + 1]);
            double south = Mth.lerp(fractionX, values[index + SIDE], values[index + SIDE + 1]);
            double fade = NaturalIslands.fade(Math.min(1, (edge - NaturalIslands.EDIT_MARGIN) / 36.0));
            return Mth.lerp(fractionZ, north, south) * fade;
        }

        private static int edge(int x, int z) {
            int last = NaturalIslands.CELL_SIZE - 1;
            return Math.min(Math.min(x, z), Math.min(last - x, last - z));
        }
    }
}
