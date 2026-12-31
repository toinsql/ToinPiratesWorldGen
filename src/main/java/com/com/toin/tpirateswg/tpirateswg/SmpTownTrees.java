package com.com.toin.tpirateswg.tpirateswg;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

/** Quais plantas grandes cedem lugar ao povoado. Mato, flores e um terco das arvores continuam. */
public final class SmpTownTrees {
    private static final Map<Feature<?>, Boolean> BIG = new ConcurrentHashMap<>();
    private SmpTownTrees() {}

    public static boolean refuse(ConfiguredFeature<?, ?> f, WorldGenLevel level, ChunkGenerator gen, BlockPos pos) {
        if (level instanceof SmpSwatch.Plot || !(gen instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return false;
        if (!(f.config() instanceof TreeConfiguration) && !BIG.computeIfAbsent(f.feature(), k -> {
            var id = BuiltInRegistries.FEATURE.getKey(k);
            return id != null && id.getPath().matches(".*(tree|log|fallen|boulder|huge|rock|giant|stump|bush_big|spike|willow|palm).*") && !id.getPath().contains("ore");
        })) return false;
        return SmpLife.clearing(g, level, pos);
    }
}
