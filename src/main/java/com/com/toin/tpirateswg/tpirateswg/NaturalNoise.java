package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntBinaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

final class NaturalNoise {
    static final ResourceKey<NoiseGeneratorSettings> COASTAL_SETTINGS = ResourceKey.create(
            Registries.NOISE_SETTINGS, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "coastal_overworld"));
    static final ResourceKey<NoiseGeneratorSettings> TECTONIC_SETTINGS = ResourceKey.create(
            Registries.NOISE_SETTINGS, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "tectonic_overworld"));

    private NaturalNoise() {
    }

    static Holder<NoiseGeneratorSettings> settings(NoiseGeneratorSettings vanilla, NaturalBiomeSource source, boolean seaBarriers) {
        var router = coastRouter(vanilla.noiseRouter(), source, vanilla.seaLevel(), seaBarriers);
        return Holder.direct(new NoiseGeneratorSettings(vanilla.noiseSettings(), vanilla.defaultBlock(),
                vanilla.defaultFluid(), router, surfaceRules(vanilla, source), List.of(), vanilla.seaLevel(),
                vanilla.disableMobGeneration(), vanilla.isAquifersEnabled(), source.chart() == null && vanilla.oreVeinsEnabled(),
                vanilla.useLegacyRandomSource()));
    }

    private static NoiseRouter coastRouter(NoiseRouter original, NaturalBiomeSource source, int seaLevel, boolean seaBarriers) {
        // Mojang uses the same continentalness function in its offset, factor and jaggedness splines.
        // Replace it before RandomState seeds the graph, so all of those splines see the same coast.
        boolean tectonic = original.continents() instanceof DensityFunctions.HolderHolder entry
                && entry.function().is(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID,
                        "tectonic/minecraft/overworld/noise_router/continents"));
        boolean smoothShelf = source.hasSubmergedShelf();
        DensityFunction continentalness = tectonic || smoothShelf ? null : unwrap(original.continents()).mapAll(node -> node);
        var rewriter = new DensityFunction.Visitor() {
            @Override
            public DensityFunction apply(DensityFunction node) {
                if (node instanceof TectonicInput marker) {
                    return switch (marker.role()) {
                        case "coast" -> new Coast(source, marker.input());
                        case "relief" -> new Relief(source, marker.input(), seaLevel, java.util.Optional.empty());
                        case "coastal_relief" -> new Relief(source, marker.input(), seaLevel, marker.profile());
                        default -> throw new IllegalArgumentException("Unknown Tectonic input " + marker.role());
                    };
                }
                if (continentalness != null && node.getClass() == continentalness.getClass() && continentalness.equals(node)) {
                    return new Coast(source, node);
                }
                return node;
            }
        };
        var nativeRouter = original.mapAll(rewriter);
        DensityFunction coast = new CoastDistance(source);
        // FlatCache snaps X/Z to a biome quart. The shelf needs the current block position.
        DensityFunction distance = smoothShelf ? DensityFunctions.cache2d(coast) : DensityFunctions.flatCache(coast);
        DensityFunction initial = new ShoreBoundary(source, nativeRouter.initialDensityWithoutJaggedness(), distance, seaLevel, true, tectonic);
        DensityFunction terrain = new ShoreBoundary(source, nativeRouter.finalDensity(), distance, seaLevel, false, tectonic);
        if (seaBarriers) {
            initial = new SeaBarrierDensity(source.barrier(), initial, seaLevel, true);
            terrain = new SeaBarrierDensity(source.barrier(), terrain, seaLevel, false);
        }
        return new NoiseRouter(nativeRouter.barrierNoise(), nativeRouter.fluidLevelFloodednessNoise(),
                nativeRouter.fluidLevelSpreadNoise(), nativeRouter.lavaNoise(), nativeRouter.temperature(),
                nativeRouter.vegetation(), nativeRouter.continents(), nativeRouter.erosion(),
                nativeRouter.depth(), nativeRouter.ridges(), initial, terrain, nativeRouter.veinToggle(),
                nativeRouter.veinRidged(), nativeRouter.veinGap());
    }

    private static DensityFunction unwrap(DensityFunction node) {
        while (true) {
            if (node instanceof DensityFunctions.MarkerOrMarked marker) {
                node = marker.wrapped();
            } else if (node instanceof DensityFunctions.HolderHolder holder) {
                node = holder.function().value();
            } else {
                return node;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static SurfaceRules.RuleSource surfaceRules(NoiseGeneratorSettings vanilla, NaturalBiomeSource source) {
        var rules = new ArrayList<SurfaceRules.RuleSource>();
        int sea = vanilla.seaLevel();
        for (var edited : source.sculpted()) {
            var key = edited.biome().unwrapKey();
            if (key.isEmpty() || edited.surface().isEmpty()) continue;
            rules.add(paletteRule(key.get(), edited.surface().get(), sea));
        }
        source.biomeLayers().forEach((id, layer) -> layer.surface().ifPresent(palette -> rules.add(
                paletteRule(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, id),
                        palette, sea))));
        rules.addAll(OptionalBiomeSurfaceRules.rules());
        // A sandy shelf uses the island's biome, with sand only near the water.
        var beach = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.state(Blocks.SAND.defaultBlockState())),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.state(Blocks.SANDSTONE.defaultBlockState())));
        rules.add(SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.steep()),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(sea - 2), 0),
                        SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(sea + 3), 0)), beach))));
        rules.add(vanilla.surfaceRule());
        return SurfaceRules.sequence(rules.toArray(SurfaceRules.RuleSource[]::new));
    }

    @SuppressWarnings("unchecked")
    private static SurfaceRules.RuleSource paletteRule(
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> key,
            SculptedIsland.Palette palette, int sea) {
        return SurfaceRules.ifTrue(SurfaceRules.isBiome(key), SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(sea), 0),
                                SurfaceRules.state(palette.top())), SurfaceRules.state(palette.underwater()))),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.state(palette.under()))));
    }

    private interface DerivedDensity extends DensityFunction.SimpleFunction {
        @Override
        default KeyDispatchDataCodec<? extends DensityFunction> codec() {
            throw new UnsupportedOperationException("Derived from the selected vanilla noise settings");
        }
    }

    private record SeaBarrierDensity(int boundary, DensityFunction original, int seaLevel, boolean preliminary) implements DerivedDensity {
        @Override
        public double compute(FunctionContext context) {
            int z = context.blockZ();
            int y = context.blockY();
            int distance = SeaBarriers.distance(z,boundary);
            if (distance >= SeaBarriers.HALF_WIDTH + SeaBarriers.COAST_CLEARANCE
                    || y < seaLevel - SeaBarriers.PASSAGE_DEPTH) return original.compute(context);
            if (distance >= SeaBarriers.HALF_WIDTH) {
                // Keep an ocean lane between the foot of the barrier and the nearest island.
                double density = original.compute(context);
                double floor = (seaLevel - 15.0 - y) / 5;
                double waterClearance = 9 * fadeIn(y, seaLevel - 13, seaLevel - 1);
                double gap = distance - SeaBarriers.HALF_WIDTH;
                return Mth.lerp(fadeIn(gap, 24, SeaBarriers.COAST_CLEARANCE),
                        Math.min(density, floor - waterClearance), density);
            }
            int x = context.blockX();
            if (!preliminary && SeaBarriers.passage(x) && y > seaLevel - SeaBarriers.PASSAGE_DEPTH
                    && y < SeaBarriers.crown(x, seaLevel)) return -64;
            double wall = (SeaBarriers.top(z, seaLevel,boundary) + .5 - y) / 8;
            return Math.max(original.compute(context), wall + (preliminary ? .4 : 0));
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new SeaBarrierDensity(boundary, original.mapAll(visitor), seaLevel, preliminary));
        }

        @Override public double minValue() { return Math.min(-64, original.minValue()); }
        @Override public double maxValue() { return Math.max(32, original.maxValue()); }
    }

    private record Coast(NaturalBiomeSource source, DensityFunction vanilla) implements DerivedDensity {
        @Override
        public double compute(FunctionContext context) {
            int x = context.blockX();
            int z = context.blockZ();
            double continentalness = vanilla.compute(context);
            double distance = source.coastDistance(x, z);
            var edited = source.sculptureAt(x, z);
            if (edited != null && NaturalIslands.editable(Math.floorMod(x, NaturalIslands.CELL_SIZE),
                    Math.floorMod(z, NaturalIslands.CELL_SIZE))) {
                distance = edited.height(x, z) >= NaturalIslands.SEA_LEVEL ? 100 : -90;
            }
            double ocean = Mth.clamp(-.51 + continentalness * .28, -.92, -.28);
            if (source.hasSubmergedShelf()) {
                double shelf = Mth.lerp(fadeIn(distance, -92, -12), ocean, -.17);
                double land = Mth.clamp(.14 + continentalness * .52, -.025, .58);
                return Mth.lerp(fadeIn(distance, -12, 125), shelf, land);
            }
            if (distance <= -65) return ocean;
            if (distance <= 0) {
                return Mth.lerp(NaturalIslands.fade((distance + 65) / 65), ocean, -.17);
            }
            double inland = Mth.clamp(.19 + continentalness * .85, -.095, .92);
            return Mth.lerp(NaturalIslands.fade(Math.min(distance / 70, 1)), -.17, inland);
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Coast(source, vanilla.mapAll(visitor)));
        }

        @Override
        public double minValue() {
            return -.92;
        }

        @Override
        public double maxValue() {
            return .92;
        }
    }

    private static double fadeIn(double value, double start, double end) {
        return NaturalIslands.fade(Mth.clamp((value - start) / (end - start), 0, 1));
    }

    private record Relief(NaturalBiomeSource source, DensityFunction original, int seaLevel,
                          java.util.Optional<DensityFunction> tectonicProfile) implements DerivedDensity {
        @Override
        public double compute(FunctionContext context) {
            double base = original.compute(context);
            int x = context.blockX();
            int z = context.blockZ();
            TerrainEdits.Style style = source.terrainStyle(x, z);
            double paint = source.terrainPaint(x, z);
            if (tectonicProfile.isEmpty() && style.equals(TerrainEdits.Style.TECTONIC) && paint == 0) return base;
            double coast = source.coastDistance(x, z);
            double weight = fadeIn(coast, -28, 46);
            if (weight == 0) return base;
            // Both depth gradients change by one density unit per 128 vertical blocks.
            double seaDatum = seaLevel / 128.0 - 1;
            double relative = base - seaDatum;
            if (tectonicProfile.isPresent()) {
                double inland = fadeIn(coast, 48, 180);
                if (inland > 0) {
                    double tectonic = tectonicProfile.get().compute(context);
                    relative += inland * .48 * Mth.clamp(tectonic * 1.125 - relative, -.35, .60);
                }
            }
            if (source.usesClassicLayout()) {
                // Keep the body of a charted island above the sea through low erosion profiles.
                double core = fadeIn(coast, 20, 105);
                relative += core * Math.max(0, .22 - relative);
            }
            double scale = relative * style.relief() - (base - seaDatum);
            double detail = 0;
            if (style.roughness() != 1) {
                long salt = source.layout().cellAt(x, z).salt();
                double roughness = tectonicProfile.isPresent() ? .11 : .22;
                detail = NaturalIslands.noise(salt ^ 220L, x / 46.0, z / 46.0) * (style.roughness() - 1) * roughness;
            }
            return base + weight * (scale + detail + (style.elevation() + paint) / 128);
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Relief(source, original.mapAll(visitor), seaLevel,
                    tectonicProfile.map(profile -> profile.mapAll(visitor))));
        }

        @Override
        public double minValue() {
            return -16;
        }

        @Override
        public double maxValue() {
            return 16;
        }
    }

    private record CoastDistance(NaturalBiomeSource source) implements DerivedDensity {
        @Override
        public double compute(FunctionContext context) {
            return source.coastDistance(context.blockX(), context.blockZ());
        }

        @Override
        public double minValue() {
            return -2048;
        }

        @Override
        public double maxValue() {
            return 512;
        }
    }

    private record ShoreBoundary(NaturalBiomeSource source, DensityFunction vanilla, DensityFunction coastDistance,
                                 int seaLevel, boolean preliminary, boolean protectAquifer) implements DerivedDensity {
        @Override
        public double compute(FunctionContext context) {
            int x = context.blockX();
            int z = context.blockZ();
            int y = context.blockY();
            var sculpture = source.sculptureAt(x, z);
            if (sculpture != null && NaturalIslands.editable(Math.floorMod(x, NaturalIslands.CELL_SIZE),
                    Math.floorMod(z, NaturalIslands.CELL_SIZE))) {
                double relative = sculpture.height(x, z) + .5 - y;
                if (preliminary) return .4 + relative / 8;
                if (relative <= 5) return relative / 8;
                double original = vanilla.compute(context);
                return y > seaLevel + 3 ? Math.max(original, .16) : original;
            }
            if (source.chart()!=null && y>=50 && source.chart().atlas.realm(x)==SmpAtlas.SURFACE) {
                var island=source.layout().cellAt(x,z);
                if (island.biomeIndex()==SmpTerrain.BAMBOO && source.chart().atlas.version()==2) {
                    double density=source.hasSubmergedShelf()?coastalDensity(context,y):vanilla.compute(context);
                    return SmpBambooNursery.creek(island,x,y,z,seaLevel,density);
                }
                if (!SmpClownPlacement.active(source,island) && !(island.biomeIndex()==SmpTerrain.FIELDS && source.chart().atlas.version()==2)
                        && SmpSalmoura.margin(island,x,z)<(source.chart().atlas.version()==2?92:36)) {
                    double density=source.hasSubmergedShelf()?coastalDensity(context,y):vanilla.compute(context);
                    return SmpSalmoura.foundation(island,x,y,z,density,preliminary,source.chart().atlas.version()==2);
                }
            }
            if (source.hasSubmergedShelf()) return coastalDensity(context, y);
            // Quart biome sampling can reach six blocks past a column. Keep the edge of the
            // ownership mask underwater without bounding how high vanilla terrain rises inland.
            double nativeDensity = vanilla.compute(context);
            if (y < seaLevel - 6) return nativeDensity;
            double distance = coastDistance.compute(context);
            if (distance >= -15) return nativeDensity;
            double blend = NaturalIslands.fade(Mth.clamp((distance + 33) / 18, 0, 1));
            double boundary = (seaLevel - .5 - y) / 8 + blend * 4;
            if (!protectAquifer) return Math.min(nativeDensity, boundary);
            // A slightly negative density can still turn to stone under vanilla aquifer pressure.
            // Fade the extra clearance in on the submerged side of the beach and near the waterline.
            double offshore = NaturalIslands.fade(Mth.clamp((-distance - 28) / 18, 0, 1));
            double nearWaterline = NaturalIslands.fade(Mth.clamp((y - seaLevel + 6) / 6.0, 0, 1));
            return Math.min(nativeDensity, boundary - 64 * offshore * nearWaterline);
        }

        private double coastalDensity(FunctionContext context, int y) {
            double nativeDensity = vanilla.compute(context);
            if (y <= seaLevel - 40) return nativeDensity;
            double distance = coastDistance.compute(context);
            if (distance >= -10) return nativeDensity;
            double shelfTop = seaLevel + Mth.lerp(fadeIn(distance, -91, -10), -29, 16);
            double limit = (shelfTop - y) / 9;
            // Keep aquifer barriers below the waterline before reaching the ocean biome.
            double marineClearance = 9 * (1 - fadeIn(distance, -78, -34)) * fadeIn(y, seaLevel - 19, seaLevel + 2);
            double capped = Math.min(nativeDensity, limit - marineClearance);
            return Mth.lerp(fadeIn(distance, -38, -10), capped, nativeDensity);
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new ShoreBoundary(source, vanilla.mapAll(visitor), coastDistance.mapAll(visitor), seaLevel, preliminary, protectAquifer));
        }

        @Override
        public double minValue() {
            return -256;
        }

        @Override
        public double maxValue() {
            return 256;
        }
    }

    // The Studio walks vertical columns. Reuse the graph's horizontal values at each X/Z pair.
    private static final class PreviewColumnCache implements DerivedDensity {
        private final DensityFunction function;
        private long key = Long.MIN_VALUE;
        private double value;

        private PreviewColumnCache(DensityFunction function) {
            this.function = function;
        }

        @Override
        public double compute(FunctionContext context) {
            long position = NaturalIslands.key(context.blockX(), context.blockZ());
            if (key != position) {
                value = function.compute(context);
                key = position;
            }
            return value;
        }

        @Override
        public double minValue() {
            return function.minValue();
        }

        @Override
        public double maxValue() {
            return function.maxValue();
        }
    }

    static IntBinaryOperator preview(NaturalBiomeSource source, RandomState state) {
        NoiseRouter router = state.router().mapAll(node -> {
            if (node instanceof DensityFunctions.MarkerOrMarked marker) {
                String type = String.valueOf(marker.type());
                if (type.equals("FlatCache") || type.equals("Cache2D")) return new PreviewColumnCache(marker.wrapped());
            }
            return node;
        });
        return (x, z) -> {
            int bottom = NaturalIslands.MIN_BUILD_Y;
            int high = NaturalIslands.MAX_BUILD_Y;
            int upper = high;
            var preliminary = router.initialDensityWithoutJaggedness();
            while (bottom < upper) {
                int middle = (bottom + upper + 1) >> 1;
                if (preliminary.compute(new DensityFunction.SinglePointContext(x, middle, z)) > .390625) bottom = middle;
                else upper = middle - 1;
            }
            var terrain = router.finalDensity();
            int radius = source.coastDistance(x, z) > 0 ? 56 : 12;
            high = Math.min(high, bottom + radius);
            for (int y = high; y >= Math.max(NaturalIslands.MIN_BUILD_Y, bottom - 30); y -= 2) {
                if (terrain.compute(new DensityFunction.SinglePointContext(x, y, z)) > 0) {
                    if (y < high && terrain.compute(new DensityFunction.SinglePointContext(x, y + 1, z)) > 0) return y + 1;
                    return y;
                }
            }
            return bottom;
        };
    }
}
