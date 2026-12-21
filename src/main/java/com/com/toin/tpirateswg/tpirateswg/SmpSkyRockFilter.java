package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

final class SmpSkyRockFilter extends PlacementFilter {
    private static final ResourceKey<PlacedFeature> LUSH_ROUNDED_ROCK = ResourceKey.create(
            Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("biomeswevegone", "lush_rounded_rock"));
    private static final SmpSkyRockFilter INSTANCE = new SmpSkyRockFilter();
    static final MapCodec<SmpSkyRockFilter> CODEC = MapCodec.unit(INSTANCE);

    private SmpSkyRockFilter() {}

    static Holder<PlacedFeature> restrict(Holder<PlacedFeature> feature) {
        if (!feature.is(LUSH_ROUNDED_ROCK)) return feature;

        var original = feature.value();
        var modifiers = new ArrayList<>(original.placement());
        // Follows the mod's position modifiers so the filter sees the actual rock origin.
        modifiers.add(INSTANCE);
        return Holder.direct(new PlacedFeature(original.feature(), List.copyOf(modifiers)));
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos origin) {
        if (!(context.generator() instanceof NaturalChunkGenerator generator)) return true;
        var source = generator.naturalBiomes();
        var chart = source.chart();
        int x = origin.getX(), z = origin.getZ();
        if (chart == null || chart.atlas.version() != 2 || chart.atlas.realm(x) != SmpAtlas.SKY) return true;

        var definition = chart.definition(source.layout().cellAt(x, z));
        return definition == null || switch (definition.id()) {
            case "sky_branco_lush", "ilha_das_baleias_voadoras" -> false;
            default -> true;
        };
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModRegistries.SKY_ROCK_FILTER.get();
    }
}
