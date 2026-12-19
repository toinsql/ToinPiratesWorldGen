package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.*;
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
                    Biome.CODEC.optionalFieldOf("radioactive_ocean").forGetter(src -> Optional.ofNullable(src.radioactiveOcean)),
                    Biome.CODEC.listOf().optionalFieldOf("salmoura_islands", List.of()).forGetter(src -> src.salmouraIslands),
                    Biome.CODEC.listOf().optionalFieldOf("larimar_islands", List.of()).forGetter(src -> src.larimarIslands),
                    Biome.CODEC.listOf().optionalFieldOf("heliotropio_islands", List.of()).forGetter(src -> src.heliotropioIslands),
                    Biome.CODEC.listOf().optionalFieldOf("americio_islands", List.of()).forGetter(src -> src.americioIslands),
                    Biome.CODEC.listOf().optionalFieldOf("selenio_islands", List.of()).forGetter(src -> src.selenioIslands)
            ).apply(instance, PiratesBiomeSource::new)
    );

    private final Holder<Biome> marSalmoura;
    private final Holder<Biome> larimar;
    private final Holder<Biome> marHeliotropio;
    private final Holder<Biome> poloAmericio;
    private final Holder<Biome> poloSelenio;
    private final Holder<Biome> warmOcean;
    private final Holder<Biome> radioactiveOcean;

    private final List<Holder<Biome>> salmouraIslands;
    private final List<Holder<Biome>> larimarIslands;
    private final List<Holder<Biome>> heliotropioIslands;
    private final List<Holder<Biome>> americioIslands;
    private final List<Holder<Biome>> selenioIslands;

    public PiratesBiomeSource(
            Holder<Biome> marSalmoura, Holder<Biome> larimar, Holder<Biome> marHeliotropio,
            Holder<Biome> poloAmericio, Holder<Biome> poloSelenio, Holder<Biome> warmOcean,
            Optional<Holder<Biome>> radioactiveOcean,
            List<Holder<Biome>> salmouraIslands, List<Holder<Biome>> larimarIslands,
            List<Holder<Biome>> heliotropioIslands, List<Holder<Biome>> americioIslands,
            List<Holder<Biome>> selenioIslands
    ) {
        this.marSalmoura = marSalmoura;
        this.larimar = larimar;
        this.marHeliotropio = marHeliotropio;
        this.poloAmericio = poloAmericio;
        this.poloSelenio = poloSelenio;
        this.warmOcean = warmOcean;
        this.radioactiveOcean = radioactiveOcean.orElse(null);

        this.salmouraIslands = new ArrayList<>(salmouraIslands.isEmpty() ? List.of(marSalmoura) : salmouraIslands);
        this.larimarIslands = new ArrayList<>(larimarIslands.isEmpty() ? List.of(larimar) : larimarIslands);
        this.heliotropioIslands = new ArrayList<>(heliotropioIslands.isEmpty() ? List.of(marHeliotropio) : heliotropioIslands);
        this.americioIslands = new ArrayList<>(americioIslands.isEmpty() ? List.of(poloAmericio) : americioIslands);
        this.selenioIslands = new ArrayList<>(selenioIslands.isEmpty() ? List.of(poloSelenio) : selenioIslands);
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
                // PERF FIX: use the shared LRU cache — never allocate new IslandData() in this hot path.
                // getNoiseBiome() is called millions of times per chunk; allocation here causes GC pressure
                // and triggers IslandShapeRegistry.ensureLoaded() (file I/O) on every call.
                IslandMath.IslandData island = IslandMath.getCachedIslandData(cx, cz);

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
        if (isWater) {
            if (centerZ > 2000 && centerZ <= 13000 && this.radioactiveOcean != null) {
                return seed < 0.5 ? this.radioactiveOcean : this.warmOcean;
            }
            return this.warmOcean;
        }

        List<Holder<Biome>> candidates;
        if (centerZ < -13000) {
            candidates = this.americioIslands;
        } else if (centerZ < -2000) {
            candidates = this.larimarIslands;
        } else if (centerZ <= 2000) {
            candidates = this.salmouraIslands;
        } else if (centerZ <= 13000) {
            candidates = this.heliotropioIslands;
        } else {
            candidates = this.selenioIslands;
        }

        if (candidates == null || candidates.isEmpty()) {
            return this.marSalmoura;
        }

        int index = (int) (Math.abs(seed) * candidates.size()) % candidates.size();
        return candidates.get(index);
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        Set<Holder<Biome>> all = new LinkedHashSet<>();
        all.add(this.marSalmoura);
        all.add(this.larimar);
        all.add(this.marHeliotropio);
        all.add(this.poloAmericio);
        all.add(this.poloSelenio);
        all.add(this.warmOcean);
        if (this.radioactiveOcean != null) all.add(this.radioactiveOcean);
        all.addAll(this.salmouraIslands);
        all.addAll(this.larimarIslands);
        all.addAll(this.heliotropioIslands);
        all.addAll(this.americioIslands);
        all.addAll(this.selenioIslands);
        return all.stream();
    }

    Set<net.minecraft.resources.ResourceLocation> surfaceBiomeIds() {
        return ids(Stream.of(salmouraIslands, larimarIslands, heliotropioIslands, americioIslands, selenioIslands)
                .flatMap(List::stream));
    }

    Set<net.minecraft.resources.ResourceLocation> oceanBiomeIds() {
        return ids(Stream.of(marSalmoura, larimar, marHeliotropio, poloAmericio, poloSelenio, warmOcean, radioactiveOcean)
                .filter(Objects::nonNull));
    }

    private static Set<net.minecraft.resources.ResourceLocation> ids(Stream<Holder<Biome>> biomes) {
        return biomes.flatMap(holder -> holder.unwrapKey().stream()).map(net.minecraft.resources.ResourceKey::location)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
