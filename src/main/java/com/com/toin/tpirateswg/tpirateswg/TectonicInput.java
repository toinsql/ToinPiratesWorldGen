package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Identifies which inputs of the bundled Tectonic graph the island generator can adapt. */
record TectonicInput(String role, DensityFunction input, Optional<DensityFunction> profile) implements DensityFunction {
    static final KeyDispatchDataCodec<TectonicInput> CODEC = KeyDispatchDataCodec.of(
            RecordCodecBuilder.mapCodec(builder -> builder.group(
                    Codec.STRING.fieldOf("role").forGetter(TectonicInput::role),
                    DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(TectonicInput::input),
                    DensityFunction.HOLDER_HELPER_CODEC.optionalFieldOf("profile").forGetter(TectonicInput::profile)
            ).apply(builder, TectonicInput::new)));

    @Override
    public double compute(FunctionContext context) {
        return input.compute(context);
    }

    @Override
    public void fillArray(double[] values, ContextProvider provider) {
        input.fillArray(values, provider);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new TectonicInput(role, input.mapAll(visitor), profile.map(value -> value.mapAll(visitor))));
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
    public KeyDispatchDataCodec<TectonicInput> codec() {
        return CODEC;
    }
}
