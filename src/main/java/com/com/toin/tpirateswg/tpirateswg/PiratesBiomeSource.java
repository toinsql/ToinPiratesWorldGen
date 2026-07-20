package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import java.util.stream.Stream;

public class PiratesBiomeSource extends BiomeSource {

    public static final MapCodec<PiratesBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Biome.CODEC.fieldOf("mar_salmoura").forGetter(src -> src.marSalmoura),
                    Biome.CODEC.fieldOf("larimar").forGetter(src -> src.larimar),
                    Biome.CODEC.fieldOf("mar_heliotropio").forGetter(src -> src.marHeliotropio),
                    Biome.CODEC.fieldOf("polo_americio").forGetter(src -> src.poloAmericio),
                    Biome.CODEC.fieldOf("polo_selenio").forGetter(src -> src.poloSelenio),
                    Biome.CODEC.fieldOf("warm_ocean").forGetter(src -> src.warmOcean),
                    Biome.CODEC.fieldOf("land_a").forGetter(src -> src.landA),
                    Biome.CODEC.fieldOf("land_b").forGetter(src -> src.landB),
                    Biome.CODEC.fieldOf("land_c").forGetter(src -> src.landC),
                    Biome.CODEC.fieldOf("land_d").forGetter(src -> src.landD),
                    Biome.CODEC.fieldOf("radioactive_ocean").forGetter(src -> src.radioactiveOcean),
                    Biome.CODEC.fieldOf("radioactive_land").forGetter(src -> src.radioactiveLand),
                    Biome.CODEC.fieldOf("cat_island").forGetter(src -> src.catIsland)
            ).apply(instance, PiratesBiomeSource::new)
    );

    // ... (Keep all your private final Holder variables and Constructor exactly the same as before) ...
    private final Holder<Biome> marSalmoura;
    private final Holder<Biome> larimar;
    private final Holder<Biome> marHeliotropio;
    private final Holder<Biome> poloAmericio;
    private final Holder<Biome> poloSelenio;
    private final Holder<Biome> warmOcean;
    private final Holder<Biome> landA;
    private final Holder<Biome> landB;
    private final Holder<Biome> landC;
    private final Holder<Biome> landD;
    private final Holder<Biome> radioactiveOcean;
    private final Holder<Biome> radioactiveLand;
    private final Holder<Biome> catIsland;

    public PiratesBiomeSource(Holder<Biome> marSalmoura, Holder<Biome> larimar, Holder<Biome> marHeliotropio,
                              Holder<Biome> poloAmericio, Holder<Biome> poloSelenio, Holder<Biome> warmOcean,
                              Holder<Biome> landA, Holder<Biome> landB, Holder<Biome> landC, Holder<Biome> landD,
                              Holder<Biome> radioactiveOcean, Holder<Biome> radioactiveLand, Holder<Biome> catIsland) {
        this.marSalmoura = marSalmoura; this.larimar = larimar; this.marHeliotropio = marHeliotropio;
        this.poloAmericio = poloAmericio; this.poloSelenio = poloSelenio; this.warmOcean = warmOcean;
        this.landA = landA; this.landB = landB; this.landC = landC; this.landD = landD;
        this.radioactiveOcean = radioactiveOcean; this.radioactiveLand = radioactiveLand; this.catIsland = catIsland;
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() { return CODEC; }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        int realX = x * 4;
        int realZ = z * 4;

        int currentCellX = Math.floorDiv(realX, IslandMath.CELL_SIZE);
        int currentCellZ = Math.floorDiv(realZ, IslandMath.CELL_SIZE);

        for (int cx = currentCellX - 2; cx <= currentCellX + 2; cx++) {
            for (int cz = currentCellZ - 2; cz <= currentCellZ + 2; cz++) {
                IslandMath.IslandData island = new IslandMath.IslandData(cx, cz);

                if (!island.isValid) continue;

                double adjustedDistance = island.getAdjustedDistance(realX, realZ);
                int biomeRadius = (int) (island.islandRadius * island.biomeFactor);

                if (adjustedDistance < island.islandRadius) return getIslandBiome(island.centerZ, island.biomeSeed, false);

                double distanceToCenter = Math.sqrt(Math.pow(realX - island.centerX, 2) + Math.pow(realZ - island.centerZ, 2));
                if (distanceToCenter < biomeRadius) return getIslandBiome(island.centerZ, island.biomeSeed, true);
            }
        }

        // Expanded 30,000 boundaries
        if (realZ < -13000) return this.poloAmericio;
        else if (realZ < -2000) return this.larimar;
        else if (realZ <= 2000) return this.marSalmoura;
        else if (realZ <= 13000) return this.marHeliotropio;
        else return this.poloSelenio;
    }

    private Holder<Biome> getIslandBiome(int centerZ, double seed, boolean isWater) {
        if (centerZ < -13000) {
            if (seed < 0.5) return isWater ? this.warmOcean : this.catIsland;
            return isWater ? this.warmOcean : this.landC;
        } else if (centerZ < -2000) {
            if (seed < 0.5) return isWater ? this.warmOcean : this.landD;
            return isWater ? this.warmOcean : this.catIsland;
        } else if (centerZ <= 2000) {
            if (seed < 0.33) return isWater ? this.warmOcean : this.landB;
            if (seed < 0.66) return isWater ? this.warmOcean : this.landC;
            return isWater ? this.warmOcean : this.landA;
        } else if (centerZ <= 13000) {
            if (seed < 0.5) return isWater ? this.radioactiveOcean : this.radioactiveLand;
            return isWater ? this.warmOcean : this.landA;
        } else {
            if (seed < 0.5) return isWater ? this.radioactiveOcean : this.radioactiveLand;
            return isWater ? this.warmOcean : this.landB;
        }
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(
                this.marSalmoura, this.larimar, this.marHeliotropio, this.poloAmericio, this.poloSelenio,
                this.warmOcean, this.landA, this.landB, this.landC, this.landD,
                this.radioactiveOcean, this.radioactiveLand, this.catIsland
        );
    }
}