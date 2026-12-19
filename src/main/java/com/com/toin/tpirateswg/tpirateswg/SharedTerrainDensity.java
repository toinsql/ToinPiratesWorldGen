package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Keeps registry entries shared when a density visitor compiles the graph for a NoiseChunk. */
final class SharedTerrainDensity implements DensityFunction {
    static final KeyDispatchDataCodec<SharedTerrainDensity> CODEC = KeyDispatchDataCodec.of(
            RecordCodecBuilder.mapCodec(builder -> builder.group(
                    DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(node -> node.input)
            ).apply(builder, SharedTerrainDensity::new)));

    private static final ThreadLocal<Visit> CURRENT_VISIT = new ThreadLocal<>();
    private final DensityFunction input;

    private SharedTerrainDensity(DensityFunction input) {
        this.input = input;
    }

    @Override
    public double compute(FunctionContext context) {
        return input.compute(context);
    }

    @Override
    public void fillArray(double[] output, ContextProvider context) {
        input.fillArray(output, context);
    }

    @Override
    public double minValue() {
        return input.minValue();
    }

    @Override
    public double maxValue() {
        return input.maxValue();
    }

    @Override
    public KeyDispatchDataCodec<SharedTerrainDensity> codec() {
        return CODEC;
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        Visit visit = CURRENT_VISIT.get();
        if (visit == null || visit.visitor.get() != visitor) {
            visit = new Visit(visitor);
            CURRENT_VISIT.set(visit);
        }
        var reference = visit.results.get(this);
        DensityFunction mapped = reference == null ? null : reference.get();
        if (mapped == null) {
            mapped = visitor.apply(new SharedTerrainDensity(input.mapAll(visitor)));
            visit.results.put(this, new WeakReference<>(mapped));
        }
        return mapped;
    }

    private static final class Visit {
        private final WeakReference<Visitor> visitor;
        private final WeakHashMap<SharedTerrainDensity, WeakReference<DensityFunction>> results = new WeakHashMap<>();

        private Visit(Visitor visitor) {
            this.visitor = new WeakReference<>(visitor);
        }
    }
}
