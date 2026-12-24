package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

public final class NaturalBiomeSource extends BiomeSource {
    private static final Codec<List<Holder<Biome>>> BIOMES = Biome.CODEC.listOf(1, 128);
    private static final Codec<List<List<Holder<Biome>>>> POOLS = BIOMES.listOf(5, 5);

    public static final MapCodec<NaturalBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Biome.CODEC.listOf(5, 5).fieldOf("oceans").forGetter(source -> source.oceans),
            POOLS.fieldOf("islands").forGetter(source -> source.islands),
            SculptedIsland.CODEC.listOf(0, 32).optionalFieldOf("sculpted", List.of()).forGetter(source -> source.sculpted),
            TerrainEdits.CODEC.optionalFieldOf("terrain", TerrainEdits.EMPTY).forGetter(source -> source.terrain),
            Biome.CODEC.listOf(0, 128).optionalFieldOf("studio_biomes", List.of()).forGetter(source -> source.studioBiomes),
            Codec.BOOL.optionalFieldOf("submerged_shelf", false).forGetter(source -> source.submergedShelf),
            Codec.BOOL.optionalFieldOf("classic_layout", false).forGetter(source -> source.classicLayout),
            Biome.LIST_CODEC.optionalFieldOf("preferred_islands").forGetter(source -> source.preferredIslands),
            SmpAtlas.CODEC.optionalFieldOf("smp").forGetter(source -> source.smp),
            ResourceLocation.CODEC.listOf().listOf().optionalFieldOf("sea_regions", List.of()).forGetter(source -> source.seaRegions)
    ).apply(instance, NaturalBiomeSource::new));

    private final List<Holder<Biome>> oceans;
    private final List<List<Holder<Biome>>> islands;
    private final List<SculptedIsland> sculpted;
    private final TerrainEdits terrain;
    private final Map<ResourceLocation, TerrainEdits.Layer> biomeLayers;
    private final boolean hasTerrainInfluences;
    private final boolean hasCaveRules;
    private final boolean submergedShelf;
    private final boolean classicLayout;
    private final List<Holder<Biome>> studioBiomes;
    private final Optional<HolderSet<Biome>> preferredIslands;
    private volatile List<List<Holder<Biome>>> preferredPools;
    private final Map<ResourceLocation, Holder<Biome>> byId;
    private volatile Map<ResourceLocation, Holder<Biome>> resolved;
    private final java.util.Map<Long, SculptedIsland> byCell;
    private volatile NaturalIslands layout;
    private final Optional<SmpAtlas> smp;
    private final List<List<ResourceLocation>> seaRegions;
    int barrier() { return chart()==null ? SeaBarriers.SOUTH : chart().atlas.barrier(); }
    SmpAtlas.Chart chart() { return layout.chart; }

    NaturalBiomeSource(List<Holder<Biome>> oceans, List<List<Holder<Biome>>> islands, List<SculptedIsland> sculpted) {
        this(oceans, islands, sculpted, TerrainEdits.EMPTY, List.of(), false, false);
    }

    NaturalBiomeSource(List<Holder<Biome>> oceans, List<List<Holder<Biome>>> islands, List<SculptedIsland> sculpted,
                      TerrainEdits terrain, List<Holder<Biome>> studioBiomes, boolean submergedShelf, boolean classicLayout) {
        this(oceans, islands, sculpted, terrain, studioBiomes, submergedShelf, classicLayout, Optional.empty());
    }

    NaturalBiomeSource(List<Holder<Biome>> oceans, List<List<Holder<Biome>>> islands, List<SculptedIsland> sculpted,
                      TerrainEdits terrain, List<Holder<Biome>> studioBiomes, boolean submergedShelf, boolean classicLayout,
                      Optional<HolderSet<Biome>> preferredIslands) {
        this(oceans, islands, sculpted, terrain, studioBiomes, submergedShelf, classicLayout, preferredIslands, Optional.empty(), List.of());
    }

    private NaturalBiomeSource(List<Holder<Biome>> oceans, List<List<Holder<Biome>>> islands, List<SculptedIsland> sculpted,
                      TerrainEdits terrain, List<Holder<Biome>> studioBiomes, boolean submergedShelf, boolean classicLayout,
                      Optional<HolderSet<Biome>> preferredIslands, Optional<SmpAtlas> smp, List<List<ResourceLocation>> seaRegions) {
        this.smp = smp;
        this.seaRegions = seaRegions;
        if (smp.isPresent() && !classicLayout) throw new IllegalArgumentException("SMP requires classic spacing");
        this.terrain = terrain;
        this.submergedShelf = submergedShelf;
        this.classicLayout = classicLayout;
        this.layout = new NaturalIslands(0, classicLayout, smp.orElse(null));
        this.studioBiomes = List.copyOf(studioBiomes);
        this.preferredIslands = preferredIslands;
        var biomeIndex = new java.util.HashMap<ResourceLocation, Holder<Biome>>();
        Stream.concat(islands.stream().flatMap(List::stream), studioBiomes.stream()).forEach(
                holder -> holder.unwrapKey().ifPresent(key -> biomeIndex.put(key.location(), holder)));
        if (smp.isPresent()) {
            preferredBiomes().forEach(holder -> holder.unwrapKey().ifPresent(k -> biomeIndex.put(k.location(), holder)));
            smp.get().islands().forEach(def -> def.base().unwrapKey().ifPresent(k -> biomeIndex.put(k.location(),def.base())));
        }
        this.byId = Map.copyOf(biomeIndex);
        this.resolved = byId;
        this.oceans = List.copyOf(oceans);
        var profiles = new java.util.HashMap<>(StudioBiomeStore.publishedTerrain());
        var usedBiomes = new java.util.HashSet<>(byId.keySet());
        oceans.forEach(holder -> holder.unwrapKey().ifPresent(key -> usedBiomes.add(key.location())));
        profiles.keySet().retainAll(usedBiomes);
        terrain.biomeLayers().forEach((id, layer) -> profiles.merge(id, layer, (saved, edited) ->
                new TerrainEdits.Layer(edited.style().or(saved::style), edited.paint().or(saved::paint),
                        edited.surface().or(saved::surface), edited.caves().or(saved::caves))));
        this.biomeLayers = Map.copyOf(profiles);
        this.hasTerrainInfluences = !terrain.isEmpty()
                || profiles.values().stream().anyMatch(layer -> layer.style().isPresent() || layer.paint().isPresent());
        this.hasCaveRules = profiles.values().stream().anyMatch(layer -> layer.caves().isPresent())
                || terrain.cells().stream().anyMatch(cell -> cell.layer().caves().isPresent());
        this.islands = islands.stream().map(List::copyOf).toList();
        this.sculpted = List.copyOf(sculpted);
        this.byCell = sculpted.stream().collect(java.util.stream.Collectors.toUnmodifiableMap(
                entry -> NaturalIslands.key(entry.cellX(), entry.cellZ()), entry -> entry));
    }

    void initialize(long seed) {
        // Named biome tags are populated after the preset codec constructs this source.
        if (smp.isPresent()) {
            var index=new java.util.HashMap<>(byId);
            preferredBiomes().filter(Holder::isBound).forEach(b -> b.unwrapKey().ifPresent(k -> index.put(k.location(),b)));
            resolved=Map.copyOf(index);
        }
        layout = new NaturalIslands(seed, classicLayout, smp.orElse(null));
        preferredPools = preferredPools();
    }

    NaturalBiomeSource withSubmergedShelf(boolean enabled) {
        return new NaturalBiomeSource(oceans, islands, sculpted, terrain, studioBiomes, enabled, classicLayout, preferredIslands, smp, seaRegions);
    }

    boolean hasSubmergedShelf() {
        return submergedShelf;
    }

    boolean usesClassicLayout() {
        return classicLayout;
    }

    NaturalIslands layout() {
        return layout;
    }

    Map<ResourceLocation, TerrainEdits.Layer> biomeLayers() {
        return biomeLayers;
    }

    List<SculptedIsland> sculpted() {
        return sculpted;
    }

    SculptedIsland sculptureAt(int x, int z) {
        if (byCell.isEmpty()) return null;
        return byCell.get(NaturalIslands.key(Math.floorDiv(x, NaturalIslands.CELL_SIZE),
                Math.floorDiv(z, NaturalIslands.CELL_SIZE)));
    }

    private static final ResourceLocation SPRING=ResourceLocation.parse("biomeswevegone:sakura_grove");
    private static final ResourceLocation SUMMER=ResourceLocation.parse("regions_unexplored:grassland");
    private static final ResourceLocation WINTER=ResourceLocation.parse("biomesoplenty:snowy_coniferous_forest");

    private static final String[] FAR = {"biomesoplenty:lavender_field", "regions_unexplored:clover_plains", "biomesoplenty:snowy_coniferous_forest", "biomeswevegone:pale_bog", "biomesoplenty:woodland",
            "biomesoplenty:hot_springs", "regions_unexplored:baobab_savanna", "biomeswevegone:mojave_desert", "biomeswevegone:sakura_grove", "regions_unexplored:fungal_fen", "biomeswevegone:jacaranda_jungle", "minecraft:badlands", "regions_unexplored:autumnal_maple_forest"};

    Holder<Biome> islandBiome(int x, int z) {
        var island=layout.cellAt(x,z);
        if(chart()!=null && chart().atlas.version()==2 && island.occupied() && chart().definition(island).id().equals("far_islands")) {
            // Biomas trocados em faixas curtas, sem transição.
            int cell=(int)Math.floorMod(Mth.getSeed(x>>6,3,z>>5)>>13,(long)FAR.length);
            for(int k=0;k<FAR.length;k++) { var b=resolved.get(ResourceLocation.parse(FAR[(cell+k)%FAR.length])); if(b!=null) return b; }
        }
        var base=islandBiome(island);
        if(chart()!=null && chart().atlas.version()==2 && island.occupied()
                && island.biomeIndex()==SmpTerrain.EGG && SmpEggPasture.green(island,x,z))
            return chart().definition(island).base();
        var region=SmpPorts.get(island.biomeIndex());
        if(chart()==null || region==null || !region.theme().equals("seasons")) return base;
        int u=x-island.x(),v=z-island.z();
        if(Math.abs(u)+Math.abs(v)<5) return base;
        double edge=Math.min(1.0,Math.hypot(u,v)/160.0);
        boolean east=u+edge*(44*NaturalIslands.noise(island.salt(),v/89.,1)
                +16*NaturalIslands.noise(island.salt()^17L,v/37.,3))>0;
        boolean south=v+edge*(44*NaturalIslands.noise(island.salt(),u/83.,5)
                +16*NaturalIslands.noise(island.salt()^29L,u/31.,7))>0;
        if(south && !east) return base;
        return resolved.getOrDefault(south?SUMMER:east?SPRING:WINTER,base);
    }

    Holder<Biome> islandBiome(NaturalIslands.Island island) {
        if (chart() != null && island.occupied()) {
            var def = chart().definition(island);
            return resolved.getOrDefault(def.preferred(), def.base());
        }
        var cell = terrain.cell(island);
        if (cell != null && cell.biome().isPresent()) {
            var selected = byId.get(cell.biome().get());
            if (selected != null) return selected;
        }
        return proceduralBiome(island);
    }

    Holder<Biome> proceduralBiome(NaturalIslands.Island island) {
        var standard = islands.get(island.climate());
        if (preferredPools != null) {
            var preferred = preferredPools.get(island.climate());
            if (!preferred.isEmpty()) {
                // Use a separate roll so every biome within a climate can be selected.
                var chosen = island.biomeIndex(100) < 75 ? preferred : standard;
                int choice = Math.floorMod(net.minecraft.util.Mth.getSeed(island.cellX(), 0, island.cellZ()), chosen.size());
                return chosen.get(choice);
            }
        }
        return standard.get(island.biomeIndex(standard.size()));
    }

    private List<List<Holder<Biome>>> preferredPools() {
        var pools = java.util.stream.IntStream.range(0, 5).mapToObj(i -> new java.util.ArrayList<Holder<Biome>>()).toList();
        preferredBiomes().filter(Holder::isBound).sorted(java.util.Comparator.comparing(
                entry -> entry.unwrapKey().orElseThrow().location())).forEach(biome -> {
            int zone = climateBand(biome.value().getBaseTemperature());
            pools.get(zone).add(biome);
        });
        return pools.stream().map(List::copyOf).toList();
    }

    static int climateBand(float temperature) {
        return temperature < .15f ? 0 : temperature < .45f ? 1 : temperature < .8f ? 2 : temperature < 1.25f ? 3 : 4;
    }

    private Stream<Holder<Biome>> preferredBiomes() {
        return preferredIslands.stream().flatMap(HolderSet::stream);
    }

    Set<ResourceLocation> surfaceBiomeIds() {
        return Stream.concat(Stream.concat(islands.stream().flatMap(List::stream), preferredBiomes()),
                Stream.concat(sculpted.stream().map(SculptedIsland::biome),
                        terrain.cells().stream().flatMap(cell -> cell.biome().stream()).map(byId::get)
                                .filter(java.util.Objects::nonNull)))
                .flatMap(biome -> biome.unwrapKey().stream()).map(net.minecraft.resources.ResourceKey::location)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    Set<ResourceLocation> oceanBiomeIds() {
        return oceans.stream().flatMap(biome -> biome.unwrapKey().stream())
                .map(net.minecraft.resources.ResourceKey::location).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    Set<ResourceLocation> caveBiomeIds() {
        return Stream.concat(biomeLayers.values().stream(), terrain.cells().stream().map(TerrainEdits.Cell::layer))
                .flatMap(layer -> layer.caves().stream()).flatMap(rule -> rule.biome().stream())
                .filter(byId::containsKey).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private Holder<Biome> ownedBiome(int x, int y, int z, Holder<Biome> surface) {
        if (chart() != null && y <= 40 && chart().atlas.realm(x)==SmpAtlas.SURFACE) {
            var owner = layout.cellAt(x,z);
            if (owner.occupied() && owner.interior(x,z)>28)
                return resolved.getOrDefault(chart().definition(owner).cave(), surface);
        }
        if (!hasCaveRules || y > 40) return surface;
        var island = layout.cellAt(x, z);
        if (!island.occupied()) return surface;
        var cell = terrain.cell(island);
        var id = surface.unwrapKey().map(net.minecraft.resources.ResourceKey::location);
        var inland = island.interior(x, z);
        var rule = (cell == null ? Optional.<TerrainEdits.CaveRule>empty() : cell.layer().caves()).or(() ->
                id.map(biome -> biomeLayers.getOrDefault(biome, TerrainEdits.Layer.EMPTY)).flatMap(TerrainEdits.Layer::caves));
        return rule.filter(caves -> caves.contains(y, inland)).flatMap(TerrainEdits.CaveRule::biome)
                .map(byId::get).orElse(surface);
    }

    private TerrainEdits.Layer biomeLayer(NaturalIslands.Island island, TerrainEdits.Cell cell) {
        if (!island.occupied() && classicLayout) return TerrainEdits.Layer.EMPTY;
        if (cell != null && cell.biome().isPresent()) {
            return biomeLayers.getOrDefault(cell.biome().get(), TerrainEdits.Layer.EMPTY);
        }
        if (!island.occupied()) return TerrainEdits.Layer.EMPTY;
        return islandBiome(island).unwrapKey()
                .map(key -> biomeLayers.getOrDefault(key.location(), TerrainEdits.Layer.EMPTY))
                .orElse(TerrainEdits.Layer.EMPTY);
    }

    double terrainPaint(int x, int z) {
        if (!hasTerrainInfluences) return 0;
        var island = layout.cellAt(x, z);
        if (classicLayout && !island.occupied()) return 0;
        var cell = terrain.cell(island);
        int halfCell = NaturalIslands.CELL_SIZE / 2;
        int profileX = x - island.x() + halfCell;
        int profileZ = z - island.z() + halfCell;
        int localX = classicLayout ? profileX : Math.floorMod(x, NaturalIslands.CELL_SIZE);
        int localZ = classicLayout ? profileZ : Math.floorMod(z, NaturalIslands.CELL_SIZE);
        var profile = biomeLayer(island, cell);
        double delta = 0;
        if (profile.paint().isPresent()) {
            delta = profile.displacement(localX, localZ, profileX, profileZ);
        }
        if (cell != null) delta += cell.layer().displacement(localX, localZ, localX, localZ);
        return Mth.clamp(delta, -TerrainEdits.MAX_PAINT, TerrainEdits.MAX_PAINT);
    }

    TerrainEdits.Style terrainStyle(int x, int z) {
        if (!hasTerrainInfluences) return TerrainEdits.Style.TECTONIC;
        var island = layout.cellAt(x, z);
        if (classicLayout && !island.occupied()) return TerrainEdits.Style.TECTONIC;
        var cell = terrain.cell(island);
        if (cell != null && cell.layer().style().isPresent()) return cell.layer().style().get();
        return biomeLayer(island, cell).style().orElse(TerrainEdits.Style.TECTONIC);
    }

    double coastDistance(int x, int z) {
        var island = layout.cellAt(x, z);
        var smp = chart();
        if (smp != null && smp.atlas.version() == 2) {
            var district = SmpPorts.get(island.biomeIndex());
            if (district != null && district.offshoreVessel()) return -96;
        }
        double vanilla = layout.interiorAt(x, z);
        if (terrain.isEmpty()) return vanilla;
        double paint = terrainPaint(x, z);
        if (paint == 0) return vanilla;
        if (classicLayout) {
            double shoreWeight = Mth.clamp((95 - vanilla) / 55, 0, 1);
            // Sculpting can change the beach without occupying a neighboring sea lane.
            return vanilla + Math.min(32, paint * 1.1 * shoreWeight);
        }
        int localX = Math.floorMod(x, NaturalIslands.CELL_SIZE);
        int localZ = Math.floorMod(z, NaturalIslands.CELL_SIZE);
        int border = Math.min(Math.min(localX, localZ),
                Math.min(NaturalIslands.CELL_SIZE - 1 - localX, NaturalIslands.CELL_SIZE - 1 - localZ));
        double shoreWeight = Mth.clamp((95 - vanilla) / 55, 0, 1);
        return Math.min(vanilla + paint * (submergedShelf ? 1.1 : 2.8) * shoreWeight,
                border - NaturalIslands.EDIT_MARGIN);
    }

    private boolean ownsShelf(int x, int z) {
        var island = layout.cellAt(x, z);
        if (classicLayout) return island.interior(x, z) >= -100
                || (!terrain.isEmpty() && coastDistance(x, z) >= -100);
        int left = Math.floorMod(x, NaturalIslands.CELL_SIZE);
        int top = Math.floorMod(z, NaturalIslands.CELL_SIZE);
        if (!NaturalIslands.editable(left, top)) return false;
        // Depressions can change the terrain and water, while the island keeps its original biome.
        return island.interior(x, z) >= -100 || (!terrain.isEmpty() && coastDistance(x, z) >= -100);
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        int x = QuartPos.toBlock(quartX);
        int y = QuartPos.toBlock(quartY);
        int z = QuartPos.toBlock(quartZ);
        // The two hand-shaped coasts have their own seabed. Do not tint the
        // hundred-block generation margin with the land biome's water colour.
        // Tidal reefs can be tens of thousands of blocks from the starter beaches.
        if (chart() != null && chart().atlas.version() == 2 && chart().atlas.realm(x) == SmpAtlas.HELL) {
            int hr = chart().regionAt(x, z);
            var ringDef = chart().hellRingDef(hr);
            if (ringDef != null) return resolved.getOrDefault(ringDef.preferred(), ringDef.base());
            return studioBiomes.get(hr - 5);
        }
        if (SmpAbyss.inside(chart(), x, z)) return oceans.get(2);
        boolean starter=SmpTerrain.inStartingSea(x,z);
        if (smp.isPresent() && (starter || y>=48 && y<=68 && chart().atlas.version()==2)) {
            var island=layout.cellAt(x,z);
            // Keep the wetland inland and the native Salmoura water tint over the reef.
            if(y>=48 && y<=68 && chart().atlas.version()==2) {
                var district=SmpPorts.get(island.biomeIndex());
                if(district!=null && district.theme().equals("tide")) {
                    int east=x-district.centerX(island),south=z-district.centerZ(island);
                    if(Math.abs(east)<165 && south>=28 && south<=150)
                        return oceans.get(island.climate());
                }
            }
            if (starter && (island.biomeIndex()==SmpTerrain.HUB || island.biomeIndex()==SmpTerrain.BEACH)
                    && island.interior(x,z)<-12) return oceans.get(island.climate());
        }
        SculptedIsland sculpture = sculptureAt(x, z);
        if (sculpture != null) {
            int localX = Math.floorMod(x, NaturalIslands.CELL_SIZE);
            int localZ = Math.floorMod(z, NaturalIslands.CELL_SIZE);
            if (localX >= 20 && localX < NaturalIslands.CELL_SIZE - 20
                    && localZ >= 20 && localZ < NaturalIslands.CELL_SIZE - 20) return ownedBiome(x, y, z, sculpture.biome());
        } else if (submergedShelf) {
            if (ownsShelf(x, z)) return ownedBiome(x, y, z, islandBiome(x, z));
        } else {
            if (coastDistance(x, z) >= -49) return ownedBiome(x, y, z, islandBiome(x, z));
            // Allow the same biome in neighboring quarts around a painted inlet or peninsula.
            if (!terrain.isEmpty()) {
                for (int dz = -8; dz <= 8; dz += 8) {
                    for (int dx = -8; dx <= 8; dx += 8) {
                        if (Math.floorDiv(x, NaturalIslands.CELL_SIZE) == Math.floorDiv(x + dx, NaturalIslands.CELL_SIZE)
                                && Math.floorDiv(z, NaturalIslands.CELL_SIZE) == Math.floorDiv(z + dz, NaturalIslands.CELL_SIZE)
                                && coastDistance(x + dx, z + dz) >= -33) return islandBiome(x, z);
                    }
                }
            }
        }
        int region = layout.climate(x,z);
        if (region >= 5) return studioBiomes.get(region-5);
        return sea(region, x, z);
    }

    /** Cada mar tem o proprio bioma e regioes submersas dos biomas de oceano do jogo e dos mods. */
    Holder<Biome> sea(int region, int x, int z) {
        var own = oceans.get(region);
        if (region >= seaRegions.size() || seaRegions.get(region).isEmpty()
                || Math.max(Math.abs(x), Math.abs(z)) < 1500) return own;
        long salt = 0x5345415345415FL + region;
        double u = x + 260 * NaturalIslands.noise(salt, x / 420.0, z / 420.0), v = z + 260 * NaturalIslands.noise(salt ^ 91, x / 420.0, z / 420.0);
        int step = 1700, cx = Mth.floor(u / step), cz = Mth.floor(v / step);
        long best = 0;
        double near = Double.MAX_VALUE;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            long h = Mth.getSeed(cx + i, region + 5, cz + j) ^ layout.seed();
            h ^= h >>> 29; h *= 0xBF58476D1CE4E5B9L; h ^= h >>> 32;
            double px = (cx + i + .2 + .6 * ((h & 1023) / 1023.0)) * step, pz = (cz + j + .2 + .6 * ((h >>> 10 & 1023) / 1023.0)) * step;
            double d = Math.hypot(u - px, v - pz);
            if (d < near) { near = d; best = h; }
        }
        var list = seaRegions.get(region);
        // Pouco mais da metade continua sendo o mar com a cor propria dele.
        int pick = (int) Math.floorMod(best >>> 24, list.size() * 2L + 1);
        return pick >= list.size() ? own : resolved.getOrDefault(list.get(pick), own);
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        if (smp.isPresent()) return Stream.concat(Stream.concat(oceans.stream(), byId.values().stream()),
                preferredBiomes().filter(Holder::isBound)).distinct();
        return Stream.concat(Stream.concat(oceans.stream(), islands.stream().flatMap(List::stream)),
                Stream.concat(preferredBiomes(), Stream.concat(sculpted.stream().map(SculptedIsland::biome),
                        studioBiomes.stream()))).distinct();
    }
}
