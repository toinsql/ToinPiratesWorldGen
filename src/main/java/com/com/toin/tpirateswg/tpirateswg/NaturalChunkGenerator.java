package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.neoforged.neoforge.event.level.LevelEvent;

public final class NaturalChunkGenerator extends NoiseBasedChunkGenerator {
    public static final MapCodec<NaturalChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NaturalBiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.source),
            NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(generator -> generator.baseSettings),
            Codec.BOOL.optionalFieldOf("sea_barriers", false).forGetter(generator -> generator.seaBarriers)
    ).apply(instance, NaturalChunkGenerator::new));

    final SmpRoutes routes=new SmpRoutes();
    private final SmpArcheryVillage archeryVillage = new SmpArcheryVillage();
    final SmpClearings clearings=new SmpClearings();
    private final SmpGuitarTrail guitarTrail=new SmpGuitarTrail();
    final SmpFleet fleet=new SmpFleet();
    private final SmpRealDominadaLanding realDominadaLanding=new SmpRealDominadaLanding();
    final SmpEncounters encounters = new SmpEncounters();
    private final SmpEcology ecology = new SmpEcology();
    private final NaturalBiomeSource source;
    private final Holder<NoiseGeneratorSettings> baseSettings;
    private final SmpBaratie baratie = new SmpBaratie();
    final SmpMangroveLanding mangrove = new SmpMangroveLanding();
    private final SmpFlashDiscoveries flashDiscoveries = new SmpFlashDiscoveries();
    final SmpOuterSeas outerSeas = new SmpOuterSeas();
    final SmpSkyHell skyHell = new SmpSkyHell();
    private final boolean seaBarriers;
    private final SmpCasinoShore casinoShore=new SmpCasinoShore();
    private final SmpPirateCove.Paths piratePaths=new SmpPirateCove.Paths();
    final SmpClownPlacement clownPlacement=new SmpClownPlacement();
    private final net.neoforged.neoforge.common.util.Lazy<java.util.Map<Holder<Biome>, BiomeGenerationSettings>> decoration;

    NaturalChunkGenerator(NaturalBiomeSource source, Holder<NoiseGeneratorSettings> settings) {
        this(source, settings, false);
    }

    NaturalChunkGenerator(NaturalBiomeSource source, Holder<NoiseGeneratorSettings> settings, boolean seaBarriers) {
        super(source, NaturalNoise.settings(settings.value(), source, seaBarriers));
        this.source = source;
        this.baseSettings = settings;
        this.seaBarriers = seaBarriers;
        decoration = net.neoforged.neoforge.common.util.Lazy.of(() -> decorationSettings(orderedBiomes(source),source.chart()!=null));
        generationSettingsGetter = biome -> decoration.get().getOrDefault(biome, biome.value().getGenerationSettings());
        featuresPerStep = net.neoforged.neoforge.common.util.Lazy.of(() -> FeatureSorter.buildFeaturesPerStep(
                orderedBiomes(source), biome -> generationSettingsGetter.apply(biome).features(), true));
    }

    @Override
    public void refreshFeaturesPerStep() {
        if (decoration != null) decoration.invalidate();
        super.refreshFeaturesPerStep();
    }

    private static java.util.List<Holder<Biome>> orderedBiomes(NaturalBiomeSource source) {
        return source.possibleBiomes().stream().sorted(java.util.Comparator.comparing(
                biome -> biome.unwrapKey().map(key -> key.location().toString()).orElse(""))).toList();
    }

    static java.util.Map<Holder<Biome>, BiomeGenerationSettings> decorationSettings(java.util.List<Holder<Biome>> biomes) {
        return decorationSettings(biomes,false);
    }

    private static java.util.Map<Holder<Biome>, BiomeGenerationSettings> decorationSettings(
            java.util.List<Holder<Biome>> biomes, boolean smp) {
        if (!smp) try {
            FeatureSorter.buildFeaturesPerStep(biomes, biome -> biome.value().getGenerationSettings().features(), true);
            return java.util.Map.of();
        } catch (IllegalStateException conflict) {
            com.mojang.logging.LogUtils.getLogger().info("Resolving incompatible feature orders in the island biome pools");
        }
        // A common order preserves every feature and step when different biome packs impose conflicting orders.
        var fixed = new java.util.HashMap<Holder<Biome>, BiomeGenerationSettings>();
        var anonymous = new java.util.IdentityHashMap<net.minecraft.world.level.levelgen.placement.PlacedFeature, Integer>();
        for (var biome : biomes) {
            var original = biome.value().getGenerationSettings();
            var builder = new BiomeGenerationSettings.PlainBuilder();
            for (var step : original.getCarvingStages()) {
                original.getCarvers(step).forEach(carver -> builder.addCarver(step, carver));
            }
            for (int index = 0; index < original.features().size(); index++) {
                var step = original.features().get(index).stream().distinct().toList();
                for (var feature : step) anonymous.computeIfAbsent(feature.value(), ignored -> anonymous.size());
                int destination = index;
                step.stream().filter(f -> !smp || SmpEcology.keep(destination,f) && !(SmpGrades.seaIce(biome) && f.unwrapKey()
                                .map(k -> k.location().getPath().equals("freeze_top_layer")).orElse(false))).sorted(java.util.Comparator
                        .comparing((Holder<net.minecraft.world.level.levelgen.placement.PlacedFeature> feature) ->
                                feature.unwrapKey().map(key -> key.location().toString()).orElse(""))
                        .thenComparingInt(feature -> anonymous.get(feature.value())))
                        .forEach(feature -> builder.addFeature(destination,
                                smp ? SmpSkyRockFilter.restrict(SmpJacarandaOrchard.coastalFeature(biome,feature))
                                        : feature));
            }
            fixed.put(biome, builder.build());
        }
        return java.util.Map.copyOf(fixed);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Buscas que nao acharam nada: o mundo nao muda, entao repetir perto dali daria o mesmo e pararia o servidor de novo. */
    private final java.util.Set<String> nowhere = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Override
    public com.mojang.datafixers.util.Pair<BlockPos, net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure>> findNearestMapStructure(net.minecraft.server.level.ServerLevel level,
            net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> wanted, BlockPos from, int radius, boolean fresh) {
        if (source.chart() == null) return super.findNearestMapStructure(level, wanted, from, radius, fresh);
        String key = wanted.stream().map(h -> h.unwrapKey().map(k -> k.location().toString()).orElse("?")).sorted().toList() + " " + (from.getX() >> 9) + " " + (from.getZ() >> 9) + " " + radius + fresh;
        if (nowhere.contains(key)) return null;
        var found = super.findNearestMapStructure(level, wanted, from, radius, fresh);
        if (found == null) nowhere.add(key);
        return found;
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structures, RandomState random, long seed) {
        source.initialize(seed);
        return super.createState(structures, random, seed);
    }

    /** Ligado quando a estrutura em geracao consultou o relevo: ela ja nasce na altura certa do Inferno. */
    static final ThreadLocal<Boolean> HELL_HEIGHT_READ = ThreadLocal.withInitial(() -> false);

    /** Aneis externos do Inferno (fora do Nucleo e do canal do rio). */
    /** Todo o Inferno fora do Nucleo, com as margens do rio e a garganta. */
    private boolean nativeHellMobs(BlockPos pos) {
        return SmpHell.active(source, pos.getX())
                && Math.hypot(pos.getX() - source.chart().hellCoreX, pos.getZ() - source.chart().hellCoreZ) >= SmpAtlas.HELL_RING;
    }

    boolean hellRing(net.minecraft.world.level.ChunkPos cp) {
        var chart = source.chart();
        if (chart == null || chart.atlas.version() != 2) return false;
        int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
        if (chart.atlas.realm(x) != SmpAtlas.HELL) return false;
        double fromCore = Math.hypot(x - chart.hellCoreX, z - chart.hellCoreZ);
        if (fromCore < SmpAtlas.HELL_RING || fromCore > SmpAtlas.HELL_RADIUS) return false;
        return !SmpVolcanoGate.inHellGorge(chart, x, z) && Math.abs(x - chart.hellCoreX) > SmpAtlas.HELL_RIVER_HALF_WIDTH + 48;
    }

    java.util.List<net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.placement.PlacedFeature>> features(Holder<Biome> biome) {
        return generationSettingsGetter.apply(biome).features();
    }

    private boolean custom(ChunkAccess chunk) {
        return SmpTerrain.custom(source,chunk.getPos().getMiddleBlockX(),chunk.getPos().getMiddleBlockZ());
    }

    @Override
    public java.util.concurrent.CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random,
            StructureManager structures, ChunkAccess chunk) {
        if (!custom(chunk)) return super.fillFromNoise(blender,random,structures,chunk);
        if (SmpAbyss.inside(source.chart(),chunk.getPos().getMiddleBlockX(),chunk.getPos().getMiddleBlockZ())) SmpAbyss.fill(source,chunk);
        else if (SmpHell.active(source,chunk.getPos().getMiddleBlockX())) SmpHell.fill(source,skyHell,structures,chunk);
        else SmpTerrain.fill(source,chunk);
        return java.util.concurrent.CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        if (!SmpTerrain.custom(source,x,z)) {
            if (source.chart()!=null) {
                var remade=SmpRemake.of(source,source.layout().cellAt(x & ~15 | 8,z & ~15 | 8));
                if (remade!=null && remade.relief!=null) {
                    // No miolo o relevo nao depende do ruido nativo; so a borda paga a amostragem cara.
                    double top=SmpRemake.height(source,x,z,40), alt=SmpRemake.height(source,x,z,110);
                    if (Double.isNaN(top)!=Double.isNaN(alt) || Math.abs(top-alt)>.01)
                        top=SmpRemake.height(source,x,z,super.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
                    if (!Double.isNaN(top)) {
                        int h=(int)Math.floor(top)+1;
                        return type==Heightmap.Types.OCEAN_FLOOR || type==Heightmap.Types.OCEAN_FLOOR_WG ? h : Math.max(63,h);
                    }
                }
            }
            return super.getBaseHeight(x,z,type,level,random);
        }
        if (SmpAbyss.inside(source.chart(),x,z)) return SmpAbyss.floor(source.chart(),x,z)+1;
        if (SmpHell.active(source,x)) {
            // O chao sob o teto, para casas, cameras e estruturas nao subirem no bedrock.
            HELL_HEIGHT_READ.set(true);
            int floor=SmpHell.floor(source,x,z)+1;
            return type==Heightmap.Types.OCEAN_FLOOR || type==Heightmap.Types.OCEAN_FLOOR_WG ? floor : Math.max(63,floor);
        }
        var c=SmpTerrain.column(source,x,z);
        for (int y=Math.min(level.getMaxBuildHeight()-1,Math.max(62,c.top()));y>=level.getMinBuildHeight();y--)
            if (type.isOpaque().test(c.state(y).defaultBlockState())) return y+1;
        return level.getMinBuildHeight();
    }

    @Override
    public net.minecraft.world.level.NoiseColumn getBaseColumn(int x,int z,LevelHeightAccessor level,RandomState random) {
        if (!SmpTerrain.custom(source,x,z)) return super.getBaseColumn(x,z,level,random);
        if (SmpAbyss.inside(source.chart(),x,z)) return SmpAbyss.column(source.chart(),x,z,level);
        if (SmpHell.active(source,x)) {
            HELL_HEIGHT_READ.set(true);
            return SmpHell.column(source,x,z,level);
        }
        return SmpTerrain.column(source,x,z).sample(level);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes,
                             StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {
        if (custom(chunk)) return;
        if (seaBarriers && chunk instanceof ProtoChunk proto) {
            for (int z = 0; z < 16; z++) {
                int worldZ = chunk.getPos().getBlockZ(z);
                if (!SeaBarriers.contains(worldZ,source.barrier())) continue;
                var mask = proto.getOrCreateCarvingMask(step);
                for (int x = 0; x < 16; x++) {
                    for (int y = getSeaLevel() - SeaBarriers.PASSAGE_DEPTH; y <= SeaBarriers.top(worldZ, getSeaLevel(),source.barrier()); y++) {
                        mask.set(x, y, z);
                    }
                }
            }
        }
        if (chunk instanceof ProtoChunk proto && !source.sculpted().isEmpty()) {
            var mask = proto.getOrCreateCarvingMask(step);
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int worldX = chunk.getPos().getBlockX(x);
                    int worldZ = chunk.getPos().getBlockZ(z);
                    var edited = source.sculptureAt(worldX, worldZ);
                    if (edited != null && NaturalIslands.editable(Math.floorMod(worldX, NaturalIslands.CELL_SIZE),
                            Math.floorMod(worldZ, NaturalIslands.CELL_SIZE))) {
                        int top = edited.height(worldX, worldZ);
                        for (int y = Math.max(chunk.getMinBuildHeight(), top - 4); y <= top; y++) mask.set(x, y, z);
                    }
                }
            }
        }
        if (source.chart()!=null && chunk instanceof ProtoChunk proto) {
            var cp=chunk.getPos();
            var island=source.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
            var district=SmpPorts.get(island.biomeIndex());
            if (district!=null && district.uniqueClearings() && !district.repeat()) {
                if(source.chart().atlas.version()==2 && district.quarter()!=null
                        && SmpSalmoura.margin(island,cp.getMiddleBlockX(),cp.getMiddleBlockZ())<130) {
                    var mask=proto.getOrCreateCarvingMask(step);
                    for(int x=0;x<16;x++) for(int z=0;z<16;z++) {
                        int bottom=terraceBase(island,district,cp.getBlockX(x),cp.getBlockZ(z));
                        for(int y=bottom;y<TERRACE_TOP;y++) mask.set(x,y,z);
                    }
                }
                for (var site:clearings.plan(this,island,region,random)) {
                    if (district!=null && district.theme().equals("seasons") || !cp.equals(site.chunk())) continue;
                    // Protect the roof only below the selected footprint. Leave deep caves intact.
                    var model=SmpModels.coastal(site.model(),site.turn());
                    var mask=proto.getOrCreateCarvingMask(step);
                    int left=8-model.width()/2, north=8-model.length()/2;
                    for (int x=left;x<left+model.width();x++) {
                        for (int z=north;z<north+model.length();z++) {
                            for (int y=site.y()-4;y<=site.y()+1;y++) mask.set(x,y,z);
                        }
                    }
                }
            }
        }
        super.applyCarvers(region, seed, random, biomes, structures, chunk, step);
        if(source.chart()!=null && step==GenerationStep.Carving.AIR) {
            SmpRemake.carve(this,chunk,region,random);
            var cp=chunk.getPos();
            var island=source.layout().cellAt(cp.getMiddleBlockX(),cp.getMiddleBlockZ());
            if(SmpClownPlacement.active(source,island))
                clownPlacement.build(this,island,region,random,chunk);
            if(island.biomeIndex()==SmpTerrain.GUITAR && source.chart().atlas.version()==2) {
                for(var site:clearings.plan(this,island,region,random))
                    if(cp.equals(site.chunk()) && !SmpSalmoura.placeClearing(chunk,island,site))
                        com.mojang.logging.LogUtils.getLogger().error("SMP ilha_violao rejected {}",site);
            }
            var district=SmpPorts.get(island.biomeIndex());
            if(source.chart().atlas.version()==2)
                SmpOutpostGuard.reserveRoute(this,island,region,random,chunk);
            if(source.chart().atlas.version()==2 && district!=null && district.routes()
                    && switch(district.id()) {
                        case "ilha_da_grecia", "ilha_dos_espadachins", "ilha_dos_correios",
                             "ilha_dos_peixes", "ilha_da_musica", "ilha_dos_homens" -> true;
                        default -> false;
                    } && Math.abs(cp.getMiddleBlockX()-district.centerX(island))<=520
                    && Math.abs(cp.getMiddleBlockZ()-district.centerZ(island))<=520) {
                var sites=routes.plan(this,island,region,random);
                int ax=sites.isEmpty()?district.centerX(island):sites.getFirst().x();
                int az=sites.isEmpty()?district.centerZ(island):sites.getFirst().z();
                flashDiscoveries.beforeVegetation(this,island,district,region,random,chunk,ax,az,sites);
            }
            if(source.chart().atlas.version()==2 && district!=null && district.id().equals("ilha_do_farol")
                    && SmpLighthouseTower.available()) {
                var tower=SmpLighthouseTower.plan(this,island,region,random);
                SmpLighthouseTower.draw(tower,chunk);
                flashDiscoveries.beforeVegetation(this,island,district,region,random,chunk,
                        district.centerX(island),district.centerZ(island),
                        tower==null?java.util.List.of():java.util.List.of(tower));
            }
            if(source.chart().atlas.version()==2 && island.biomeIndex()==SmpTerrain.EGG) {
                var eggLots=clearings.plan(this,island,region,random).stream().map(lot->{
                    var m=SmpModels.coastal(lot.model(),lot.turn());
                    return m==null?null:new SmpRoutes.Site(lot.model(),lot.chunk().getMiddleBlockX(),
                            lot.y(),lot.chunk().getMiddleBlockZ(),lot.turn(),m);
                }).filter(java.util.Objects::nonNull).toList();
                flashDiscoveries.beforeVegetation(this,island,"ilha_do_ovo",region,random,chunk,
                        island.x(),island.z(),eggLots);
            }
            if(source.chart().atlas.version()==2 && island.biomeIndex()==SmpTerrain.BIRDS) {
                flashDiscoveries.beforeVegetation(this,island,"ilha_dos_papagaios",region,random,chunk,
                        island.x(),island.z(),java.util.List.of());
            }
            if(district!=null && source.chart().atlas.version()==2
                    && (district.theme().equals("umbrella") || district.theme().equals("heights")
                    || district.theme().equals("resort")) && SmpRoutes.nearby(district,island,cp)
                    && chunk instanceof SmpOutpostGuard.Access guard)
                guard.tpirateswg$protectOutpost(SmpUmbrella.protectVillage(chunk,
                        routes.plan(this,island,region,random)));
            if(nativeDistrictCover(island) && SmpSalmoura.margin(island,cp.getMiddleBlockX(),cp.getMiddleBlockZ())
                    <=SmpSalmoura.chunkReach(island))
                SmpLandmarks.decorate(source,chunk);
            if (source.chart().atlas.version()==2 && district!=null && district.offshoreVessel())
                baratie.beforeVegetation(this,island,district,region,random,chunk);
            if (source.chart().atlas.version()==2 && district!=null && SmpRoutes.earlyDistrict(district)) {
                var sites=routes.beforeVegetation(this,island,region,random,chunk,district);
                if (!sites.isEmpty()) {
                    var center=sites.getFirst();
                    flashDiscoveries.beforeVegetation(this,island,district,region,random,chunk,
                            center.x(),center.z(),sites);
                }
            }
            if (source.chart().atlas.version()==2 && district!=null && district.theme().equals("mangrove")) {
                var mouth=mangrove.beforeVegetation(this,island,district,region,random,chunk);
                var occupied=mangrove.occupied(this,island,district,region,random,mouth);
                for (var post:clearings.plan(this,island,region,random))
                    if (cp.equals(post.chunk()) && !SmpSalmoura.placeClearing(chunk,island,post))
                        com.mojang.logging.LogUtils.getLogger().error("Mangrove landing rejected {}",post);
                if (mouth!=null) flashDiscoveries.beforeVegetation(this,island,district,region,random,chunk,
                        mouth.x(),mouth.z(),occupied);
            }
            if(source.chart().atlas.version()==2 && district!=null && (SmpRepeatBiomes.hasDiscoveries(district)
                    || district.uniqueClearings() && (district.id().equals("ilha_do_cassino") || district.id().equals("ilha_pirata")
                            || district.id().equals("ilha_real_dominada")
                            || district.id().equals(SmpShipyardSite.ID)
                            || district.id().equals("ilha_do_parque")
                            || district.id().equals("ilha_das_mares")
                            || district.id().equals("ilha_do_farol")
                            || district.id().equals(SmpSeasonCamp.ID)))) {
                var sites=clearings.plan(this,island,region,random);
                if (SmpRepeatBiomes.earlyCoastalPosts(district)
                        && SmpSalmoura.margin(island,cp.getMiddleBlockX(),cp.getMiddleBlockZ())>16
                        && sites.stream().noneMatch(site -> site.chunk().equals(cp)))
                    SmpSalmoura.outpost(chunk,island,false);
                for(var site:sites) {
                    if(!site.chunk().equals(cp) || !SmpClearings.beforeVegetation(district,site.model()))continue;
                    java.util.function.Consumer<SmpRoutes.Site> connector=district.id().equals("ilha_real_dominada")
                            ? model->realDominadaLanding.connect(this,island,district,region,random,chunk,model,sites)
                            : SmpWoodlandCamp.beforeVegetation(district,site.model())
                                    ? model->SmpWoodlandCamp.onPlacement(chunk,model) : null;
                    if(!SmpSalmoura.placeClearing(chunk,island,site,connector))
                        com.mojang.logging.LogUtils.getLogger().error("SMP rejected clearing {} {}",district.id(),site);
                }
            }
            if(source.chart().atlas.version()==2 && SmpFlashIslands02.active(island))
                SmpFlashIslands02.beforeVegetation(this,island,region,random,chunk);
            if(source.chart().atlas.version()==2) {
                var outerDef=source.chart().definition(island);
                if(SmpOuterSeas.isOuterSurface(outerDef) && SmpRemake.keepOuter(source,island))
                    outerSeas.beforeVegetation(this,island,outerDef,region,random,chunk);
            }
        }
    }

    private boolean nativeDistrictCover(NaturalIslands.Island island) {
        int kind=island.biomeIndex();
        return source.chart().atlas.version()==2
                && (kind==SmpPorts.kind("ilha_do_cassino") || kind==SmpPorts.kind("ilha_pirata"));
    }

    private static final int TERRACE_TOP=160;

    private static int terraceBase(NaturalIslands.Island island,SmpPorts district,int x,int z) {
        int margin=SmpSalmoura.margin(island,x,z);
        if(margin>120 || z>district.centerZ(island)+20 || island.interior(x,z)<35) return TERRACE_TOP;
        // Feather the support into the inland hillside. Keep caves below sea level.
        return 64+Math.max(0,margin-88)*3;
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk) {
        if (custom(chunk)) return;
        if(source.chart()!=null && source.chart().atlas.version()==2) {
            var cp=chunk.getPos();
            var island=source.layout().cellAt(cp.getMiddleBlockX(),cp.getMiddleBlockZ());
            var district=SmpPorts.get(island.biomeIndex());
            if(district!=null && district.quarter()!=null && SmpSalmoura.margin(island,cp.getMiddleBlockX(),cp.getMiddleBlockZ())<130) {
                var pos=new BlockPos.MutableBlockPos();
                for(int x=0;x<16;x++) for(int z=0;z<16;z++) {
                    int u=cp.getBlockX(x),v=cp.getBlockZ(z);
                    int bottom=terraceBase(island,district,u,v);
                    int top=Math.min(TERRACE_TOP,chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,u,v));
                    for(int y=bottom;y<top;y++) {
                        if(chunk.getBlockState(pos.set(u,y,v)).isAir()) chunk.setBlockState(pos,Blocks.STONE.defaultBlockState(),false);
                    }
                }
            }
        }
        super.buildSurface(region, structures, random, chunk);
        if(source.chart()!=null) {
            var cp=chunk.getPos();
            var site=source.layout().cellAt(cp.getMiddleBlockX(),cp.getMiddleBlockZ());
            var port=SmpPorts.get(site.biomeIndex());
            if(port!=null && port.theme().equals("mangrove")) {
                // Inland aquifers can leave the creek dry. Match only the tidal
                // surface to the ocean, leaving the caves below the bed alone.
                var at=new BlockPos.MutableBlockPos();
                for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)
                    for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
                        int dz=z-port.centerZ(site);
                        if(dz< -14 || dz>port.coastSetback()+26
                                || Math.abs(x-port.centerX(site))>16+Math.max(0,dz)*.15)continue;
                        for(int y=getSeaLevel()-1;y>=port.floor()-5;y--) {
                            var block=chunk.getBlockState(at.set(x,y,z));
                            if(!block.isAir() && !block.is(Blocks.WATER))break;
                            if(block.isAir())chunk.setBlockState(at,Blocks.WATER.defaultBlockState(),false);
                        }
                    }
            }
        }
        if (!seaBarriers) return;
        int sea = getSeaLevel();
        var water = Blocks.WATER.defaultBlockState();
        var archStone = Blocks.COBBLESTONE.defaultBlockState();
        var pos = new BlockPos.MutableBlockPos();
        for (int dz = 0; dz < 16; dz++) {
            int z = chunk.getPos().getBlockZ(dz);
            if (!SeaBarriers.contains(z,source.barrier())) continue;
            int top = SeaBarriers.top(z, sea,source.barrier());
            for (int dx = 0; dx < 16; dx++) {
                int x = chunk.getPos().getBlockX(dx);
                for (int y = Math.max(sea - 2, top - 6); y <= top; y++) {
                    pos.set(x, y, z);
                    if (!chunk.getBlockState(pos).blocksMotion()) continue;
                    double grain = NaturalIslands.noise(371L, x / 27.0 + y / 54.0, z / 18.0 - y / 21.0);
                    var rock = grain > .37 ? Blocks.ANDESITE : grain < -.45 ? Blocks.TUFF : Blocks.STONE;
                    chunk.setBlockState(pos, rock.defaultBlockState(), false);
                }
                if (x < -SeaBarriers.ARCH_HALF_WIDTH || x > SeaBarriers.ARCH_HALF_WIDTH) continue;
                double crown = SeaBarriers.crown(x, sea);
                if (SeaBarriers.passage(x)) {
                    // Give the passage the same water as the ocean, independent of local aquifer levels.
                    for (int y = sea - SeaBarriers.PASSAGE_DEPTH + 1; y < sea; y++) {
                        chunk.setBlockState(pos.set(x, y, z), water, false);
                    }
                }
                int start = SeaBarriers.passage(x) ? (int) Math.ceil(crown) : sea - 1;
                for (int y = start; y < crown + 6 && y <= top; y++) {
                    pos.set(x, y, z);
                    if (chunk.getBlockState(pos).blocksMotion()) chunk.setBlockState(pos, archStone, false);
                }
            }
        }
    }

    @Override
    public WeightedRandomList<SpawnerData> getMobsAt(Holder<Biome> biome, StructureManager structures,
                                                       MobCategory category, BlockPos pos) {
        // Patio de testes: lista vazia, para o jogo nem criar o bicho que seria recusado.
        if (source.chart()!=null && FbPatio.near(pos.getX(),pos.getZ())) return WeightedRandomList.create();
        // Aneis do Inferno: criaturas do proprio bioma e das estruturas (blazes e esqueletos wither na fortaleza).
        if (source.chart()!=null && !nativeHellMobs(pos)) {
            var ids = SmpEcology.species(source,pos);
            if (ids!=null) return ecology.spawns(ids,category,biome.value().getMobSettings());
            int sea = source.chart().atlas.islets() ? source.chart().regionAt(pos.getX(),pos.getZ()) : 5;
            if (sea<5) {
                // Estrutura com elenco proprio (monumento, templo submerso) continua mandando dentro dela.
                var pool = super.getMobsAt(biome,structures,category,pos);
                return pool==biome.value().getMobSettings().getMobs(category) ? ecology.sea(sea,category,biome.value().getMobSettings()) : pool;
            }
        }
        return super.getMobsAt(biome,structures,category,pos);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        if (source.chart()==null || hellRing(region.getCenter())) super.spawnOriginalMobs(region);
    }

    record CloverSample(String name, BlockPos foot, int turn, int height) {}
    static final java.util.Queue<CloverSample> CLOVER_SAMPLES = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final boolean RECORD_CLOVERS = System.getProperty("tpirateswg.islandsQa","").contains("bioma_clover_plains");

    // Use the six approved reference silhouettes. Read only the active
    // feature region. Never request a chunk or plant a partial crown.
    private static void clover(WorldGenLevel level, ChunkAccess chunk, NaturalIslands.Island island,
                               SmpPorts.Habitat habitat) {
        var cp=chunk.getPos();
        var random=new net.minecraft.world.level.levelgen.XoroshiroRandomSource(
                island.salt() ^ net.minecraft.util.Mth.getSeed(cp.x,71,cp.z));
        if(random.nextInt(100)>=habitat.cover())return;
        var key=habitat.canopy().get(random.nextInt(habitat.canopy().size()));
        int turn=random.nextInt(4);
        var model=SmpModels.coastal(key,turn);
        if(model==null || model.width()>32 || model.length()>32)return;
        var pos=new BlockPos.MutableBlockPos();
        for(int attempt=0;attempt<4;attempt++) {
            int x=cp.getMinBlockX()+2+random.nextInt(13), z=cp.getMinBlockZ()+2+random.nextInt(13);
            if(island.interior(x,z)<habitat.inland())continue;
            int y=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,x,z)+1;
            if(y<65)continue;
            // Follow small variations under exposed roots. Keep every support
            // within this chunk and never bridge a stream or uproot a native tree.
            int low=320, high=0;
            var roots=new java.util.ArrayList<BlockPos>();
            for(var cell:model.cells()) {
                if(cell.y()!=0)continue;
                int u=x+cell.x()-model.width()/2, v=z+cell.z()-model.length()/2;
                if((u>>4)!=cp.x || (v>>4)!=cp.z) {high=320;break;}
                int h=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,u,v);
                if(h<64 || !chunk.getBlockState(pos.set(u,h,v)).is(net.minecraft.tags.BlockTags.DIRT)) {
                    high=320;break;
                }
                roots.add(new BlockPos(u,h,v));
                low=Math.min(low,h);
                high=Math.max(high,h);
            }
            if(high==320 || high-low>3 || roots.isEmpty())continue;
            y=high+1;
            var at=new SmpModels.Placement(model,x,y,z);
            boolean clear=true;
            for(var c:model.cells()) {
                pos.set(at.x+c.x(),y+c.y(),at.z+c.z());
                if(!level.ensureCanWrite(pos)) {
                    clear=false;
                    break;
                }
                var state=level.getBlockState(pos);
                if(!state.getFluidState().isEmpty() || !(state.canBeReplaced()
                        || state.getBlock() instanceof net.minecraft.world.level.block.BushBlock)) {
                    clear=false;
                    break;
                }
            }
            if(!clear)continue;
            for(var root:roots) for(int h=root.getY()+1;h<y;h++) {
                var state=chunk.getBlockState(pos.set(root.getX(),h,root.getZ()));
                if(!state.getFluidState().isEmpty() || !state.canBeReplaced())clear=false;
            }
            if(!clear)continue;
            for(var root:roots) for(int h=root.getY()+1;h<y;h++)
                level.setBlock(pos.set(root.getX(),h,root.getZ()),Blocks.OAK_WOOD.defaultBlockState(),2);
            int height=0;
            for(var c:model.cells()) {
                height=Math.max(height,c.y()+1);
                level.setBlock(pos.set(at.x+c.x(),y+c.y(),at.z+c.z()),c.state(),2);
            }
            if(RECORD_CLOVERS) {
                CLOVER_SAMPLES.add(new CloverSample(key,new BlockPos(x,y,z),turn,height));
                com.mojang.logging.LogUtils.getLogger().warn("SMP clover {} {} {} {} turn={}",key,x,y,z,turn);
            }
            return;
        }
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        // Povoados, santuarios e placas entram antes da mata; os bilhetes, nos troncos que ela deixou.
        SmpLife.before(this, level, chunk, structures);
        decorate(level, chunk, structures);
        SmpLife.after(this, level, chunk);
        // Garganta do Vulcao: tuneis e lava da calha por ultimo, sobre a decoracao do bioma.
        if (source.chart() != null && source.chart().atlas.version() == 2) SmpVolcanoGate.carve(source.chart(), chunk);
    }

    /** Bairro, clareira ou caminho proprio que ainda vai ser desenhado neste chunk ou ao lado. */
    boolean reserved(WorldGenLevel level, NaturalIslands.Island island, net.minecraft.world.level.ChunkPos cp) {
        if (source.chart() == null) return true;
        int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
        if (SmpClownPlacement.active(source, island)) return Math.hypot(x - island.x(), z - island.z()) < 190;
        if (!SmpSalmoura.natural(island.biomeIndex())) return false;
        if (SmpSalmoura.margin(island, x, z) < 34) return true;
        var random = level.getLevel().getChunkSource().randomState();
        var district = SmpPorts.get(island.biomeIndex());
        if (district != null) {
            if (district.offshoreVessel()) return true;
            for (var s : clearings.plan(this, island, level, random)) if (s.chunk().getChessboardDistance(cp) <= 1) return true;
            if (district.routes()) for (var s : routes.plan(this, island, level, random)) if (Math.abs(s.x() - x) < s.model().width() / 2 + 14 && Math.abs(s.z() - z) < s.model().length() / 2 + 14) return true;
            if (district.fleet() != null) for (var s : fleet.plan(this, island, level, random)) if (s.near(x, z)) return true;
        }
        return false;
    }

    private void decorate(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        if (custom(chunk)) {
            if (source.chart() != null && source.chart().atlas.version() == 2) {
                var cp = chunk.getPos();
                if (SmpAbyss.inside(source.chart(), cp.getMiddleBlockX(), cp.getMiddleBlockZ())) return;
                int realm = source.chart().atlas.realm(cp.getMiddleBlockX());
                if (realm == SmpAtlas.SKY) {
                    if (!SmpTerrain.hasSkyGround(source, chunk)) { SmpRainbow.draw(source, chunk); return; }
                    skyHell.beforeVegetation(source, chunk);
                    super.applyBiomeDecoration(level, chunk, structures);
                    skyHell.afterVegetation(source, chunk);
                    // Lua por ultimo: o ar dos modelos do laboratorio nao pode apagar a casca.
                    SmpMoon.draw(source, chunk);
                    SmpRainbow.draw(source, chunk);
                    SmpEcology.ores(source, chunk);
                    return;
                }
                if (realm == SmpAtlas.HELL) {
                    skyHell.beforeVegetation(source, chunk);
                    super.applyBiomeDecoration(level, chunk, structures);
                    SmpHell.ceiling(source, level, this, chunk);
                    skyHell.afterVegetation(source, chunk);
                    SmpEcology.ores(source, chunk);
                    return;
                }
                var island = source.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
                var definition = source.chart().definition(island);
                SmpLandmarks.decorate(source, chunk);
                if (SmpOuterSeas.isOuterSurface(definition))
                    outerSeas.beforeVegetation(this, island, definition, level,
                            level.getLevel().getChunkSource().randomState(), chunk);
                SmpEcology.ores(source, chunk);
                return;
            }
            SmpLandmarks.decorate(source, chunk);
            SmpEcology.ores(source, chunk);
            return;
        }
        if (source.chart()!=null) {
            var cp=chunk.getPos();
            int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
            var island=source.layout().cellAt(x,z);
            if(SmpClownPlacement.active(source,island)) {
                super.applyBiomeDecoration(level,chunk,structures);
                SmpEcology.ores(source,chunk);
                return;
            }
            if (SmpSalmoura.natural(island.biomeIndex())) {
                // Leave the imported interiors and farm beds clear of nearby tree origins.
                int margin=SmpSalmoura.margin(island,x,z);
                if(island.biomeIndex()==SmpTerrain.MEADOW && source.chart().atlas.version()==2) {
                    super.applyBiomeDecoration(level,chunk,structures);
                    SmpFlashIslands02.flowers(level,this,island,chunk);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                int reach=SmpSalmoura.chunkReach(island);
                if(island.biomeIndex()==SmpTerrain.ROSES && source.chart().atlas.version()==2) {
                    super.applyBiomeDecoration(level,chunk,structures);
                    SmpFlashIslands02.flowers(level,this,island,chunk);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                var district=SmpPorts.get(island.biomeIndex());
                if (district != null && district.offshoreVessel() && source.chart().atlas.version() == 2) {
                    super.applyBiomeDecoration(level, chunk, structures);
                    return;
                }
                if(island.biomeIndex()==SmpTerrain.FIELDS && source.chart().atlas.version()==2) {
                    super.applyBiomeDecoration(level,chunk,structures);
                    SmpFieldsCoast.draw(this,island,level,level.getLevel().getChunkSource().randomState(),chunk);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                if (district != null && district.theme().equals("mangrove") && source.chart().atlas.version() == 2) {
                    super.applyBiomeDecoration(level,chunk,structures);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                if(district!=null && district.routes() && source.chart().atlas.version()==2) {
                    super.applyBiomeDecoration(level,chunk,structures);
                    SmpEcology.ores(source,chunk);
                    routes.draw(this,island,level,level.getLevel().getChunkSource().randomState(),chunk);
                    if(district.id().equals("ilha_dos_homens"))
                        SmpNavalWorkshop.growSlope(level,this,chunk,island,district);
                    if(district.id().equals("ilha_dos_correios"))routes.drawPier(island,chunk);
                    return;
                }
                if(island.biomeIndex()==SmpTerrain.EGG && source.chart().atlas.version()==2) {
                    super.applyBiomeDecoration(level,chunk,structures);
                    var meadows=clearings.plan(this,island,level,level.getLevel().getChunkSource().randomState());
                    if(meadows.stream().noneMatch(lot->cp.equals(lot.chunk())))
                        SmpEggPasture.grove(level,this,chunk,island);
                    for(var lot:meadows)if(cp.equals(lot.chunk())) {
                        if(!SmpSalmoura.placeClearing(chunk,island,lot))
                            com.mojang.logging.LogUtils.getLogger().error("SMP rejected egg meadow {}",lot);
                        else if(!lot.model().equals("picnic"))SmpEggPasture.illuminate(chunk);
                    }
                    for(var lot:meadows)
                        if(!lot.model().equals("picnic") && cp.getChessboardDistance(lot.chunk())==1
                                && cp.x==lot.chunk().x && cp.z==lot.chunk().z+(lot.turn()%2==0?1:-1))
                            SmpPastureNest.pasture(chunk,island.salt(),Integer.signum(lot.chunk().z-cp.z));
                    SmpEcology.ores(source,chunk);
                    return;
                }
                if(island.biomeIndex()==SmpTerrain.BIRDS && source.chart().atlas.version()==2) {
                    var orchard=SmpJacarandaOrchard.grove(this,island,level,level.getLevel().getChunkSource().randomState());
                    super.applyBiomeDecoration(level,chunk,structures);
                    if(orchard!=null)orchard.draw(chunk);
                    SmpCanopyNest.canopy(chunk,island,orchard);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                if(island.biomeIndex()==SmpTerrain.BAMBOO && source.chart().atlas.version()==2) {
                    var steps=generationSettingsGetter.apply(source.islandBiome(island)).features();
                    var origin=new BlockPos(cp.getMinBlockX(),level.getMinBuildHeight(),cp.getMinBlockZ());
                    var random=new net.minecraft.world.level.levelgen.XoroshiroRandomSource(island.salt()^cp.toLong());
                    for(int s=0;s<steps.size();s++) {
                        for(var feature:steps.get(s)) {
                            if(s==GenerationStep.Decoration.VEGETAL_DECORATION.ordinal()
                                    && SmpBambooNursery.replacesFeature(feature))continue;
                            feature.value().placeWithBiomeCheck(level,this,random,origin);
                        }
                    }
                    SmpBambooNursery.decorate(level,this,chunk,island);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                boolean planned=district!=null && district.uniqueClearings();
                boolean swamp=planned && district.theme().equals("mangrove");
                boolean tide=planned && district.theme().equals("tide");
                if(tide && source.chart().atlas.version()==2 && SmpTideCoast.near(island,district,x,z,8)) {
                    SmpTideCoast.decorate(chunk,island,district);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                if(district!=null && district.theme().equals("wreck")) {
                    // Install the actual masonry cells before native plant features run.
                    // Roots may grow in every remaining natural soil column.
                    if(margin<=reach) {
                        district.draw(chunk,island,district.id().equals("ilha_pirata"));
                        SmpShipyardSite.extendFoundation(chunk,island,district);
                    }
                    SmpShipyardSite.drawMooringPiers(chunk,island,district);
                    super.applyBiomeDecoration(level,chunk,structures);
                    if(Math.abs(x-district.centerX(island))<120 && Math.abs(z-district.centerZ(island))<220)
                        for(var ship:fleet.plan(this,island,level,level.getLevel().getChunkSource().randomState()))
                            if(ship.near(x,z))ship.draw(chunk);
                    for(var post:clearings.plan(this,island,level,level.getLevel().getChunkSource().randomState()))
                        if(cp.equals(post.chunk()) && !SmpClearings.beforeVegetation(district,post.model())
                                && !SmpSalmoura.placeClearing(chunk,island,post))
                            com.mojang.logging.LogUtils.getLogger().error("Rejected shipyard post {}",post);
                    SmpEcology.ores(source,chunk);
                    return;
                }
                boolean buffer=swamp && margin<28;
                SmpClearings.Site clearing=null;
                if(planned) {
                    for(var site:clearings.plan(this,island,level,level.getLevel().getChunkSource().randomState()))
                        if(cp.equals(site.chunk()))clearing=site;
                }
                java.util.List<SmpFleet.Mooring> nearby=java.util.List.of();
                if (district!=null && district.fleet()!=null && Math.abs(x-district.centerX(island))<110
                        && z>district.centerZ(island) && z-district.centerZ(island)<240)
                    nearby=fleet.plan(this,island,level,level.getLevel().getChunkSource().randomState());
                // Prevent neighbouring vegetation patches from planting sprouts inside cabins.
                boolean occupiedCourt=district!=null && district.id().equals("ilha_real_dominada")
                        && district.quarter()!=null;
                boolean landing=occupiedCourt && district.landing(island,x,z);
                boolean lighthouse=district!=null && district.theme().equals("light");
                // Grow the biome before choosing an outpost anchor, including its own chunk.
                if (!landing && (lighthouse || nearby.stream().noneMatch(ship->ship.near(x,z)))) {
                    if (lighthouse || nativeDistrictCover(island) || margin>reach && !buffer
                            || district!=null && (district.theme().equals("seasons")
                            || source.chart().atlas.version()==2 && district.theme().equals("park")))
                        super.applyBiomeDecoration(level,chunk,structures);
                    else if (buffer && margin>reach || occupiedCourt && (margin>=16 || district.outsideCourt(island,x,z))) {
                        // Keep the full buffer against lakes. Only vegetation can start
                        // on the outer shoulder, with eight blocks clear around buildings.
                        var steps=generationSettingsGetter.apply(source.islandBiome(island)).features();
                        int plants=GenerationStep.Decoration.VEGETAL_DECORATION.ordinal();
                        if (plants<steps.size()) {
                            var origin=new BlockPos(cp.getMinBlockX(),level.getMinBuildHeight(),cp.getMinBlockZ());
                            var random=new net.minecraft.world.level.levelgen.XoroshiroRandomSource(island.salt() ^ cp.toLong());
                            for (var feature:steps.get(plants)) {
                                if(swamp && feature.unwrapKey().map(key->key.location().getPath()
                                        .equals("swamp_grass_block_delta")).orElse(false))continue;
                                feature.value().placeWithBiomeCheck(level,this,random,origin);
                            }
                        }
                    }
                }
                if(occupiedCourt && source.chart().atlas.version()==2) {
                    var random=level.getLevel().getChunkSource().randomState();
                    realDominadaLanding.draw(this,island,district,level,random,chunk,
                            clearings.plan(this,island,level,random));
                }
                for(var ship:nearby) ship.draw(chunk);
                boolean woodland=district!=null && district.id().equals(SmpWoodlandCamp.ID)
                        && source.chart().atlas.version()==2;
                if (clearing!=null && (source.chart().atlas.version()!=2
                        || !SmpClearings.beforeVegetation(district,clearing.model()))) {
                    java.util.function.Consumer<SmpRoutes.Site> connection=occupiedCourt && source.chart().atlas.version()==2
                            ? model->realDominadaLanding.connect(this,island,district,level,
                                    level.getLevel().getChunkSource().randomState(),chunk,model,
                                    clearings.plan(this,island,level,level.getLevel().getChunkSource().randomState()))
                            : woodland ? model->SmpWoodlandCamp.onPlacement(chunk,model) : null;
                    if(!SmpSalmoura.placeClearing(chunk,island,clearing,connection))
                        com.mojang.logging.LogUtils.getLogger().error("SMP rejected clearing {} {}",district.id(),clearing);
                }
                if(woodland)
                    SmpWoodlandCamp.decorateChunk(chunk,island,this,level,level.getLevel().getChunkSource().randomState());
                if(district!=null && district.theme().equals("seasons") && source.chart().atlas.version()==2)
                    SmpSeasonCamp.enrichSummer(level,this,chunk,island);
                if(margin>8 && island.biomeIndex()==SmpPorts.kind("ilha_dos_homens")
                        && Math.abs(x-island.x())<28 && z-island.z()<=200 && z-island.z()>80)
                    SmpPorts.get(island.biomeIndex()).draw(chunk,island);
                if(island.biomeIndex()==SmpTerrain.GUITAR && source.chart().atlas.version()==2) {
                    if(Math.abs(x-island.x())<=SmpGuitarTrail.SEARCH_WIDTH+8) {
                        var random=level.getLevel().getChunkSource().randomState();
                        for(var site:clearings.plan(this,island,level,random))
                            if(site.model().equals("wood_camp"))
                                guitarTrail.draw(chunk,island,site,this,level,random);
                    }
                } else if (!planned && margin>16 && (source.chart().atlas.version()==2 || island.biomeIndex()==SmpTerrain.EGG)
                        && !(source.chart().atlas.version()==2 && SmpRepeatBiomes.earlyCoastalPosts(district)))
                    if(!SmpSalmoura.outpost(chunk,island,false) && district!=null && district.habitat()!=null
                            && district.habitat().canopy()!=null && source.chart().atlas.version()==2)
                        clover(level,chunk,island,district.habitat());
                if (district != null && district.theme().equals("mangrove") && margin > reach
                        && Math.abs(x-district.centerX(island)) <= 16
                        && Math.abs(z-district.centerZ(island)-SmpMangroveLanding.TOWER_TOWARD_MOUTH) <= 16)
                    district.draw(chunk,island);
                if(nativeDistrictCover(island) && district.id().equals("ilha_do_cassino"))
                    casinoShore.draw(this,island,district,level,level.getLevel().getChunkSource().randomState(),chunk);
                if(nativeDistrictCover(island) && district.id().equals("ilha_pirata")
                        && Math.abs(x-district.centerX(island))<144 && Math.abs(z-district.centerZ(island))<160) {
                    var random=level.getLevel().getChunkSource().randomState();
                    piratePaths.draw(this,island,district,level,random,chunk,clearings.plan(this,island,level,random));
                }
                if(source.chart().atlas.version()==2 && district!=null && district.id().equals("bioma_marsh"))
                    SmpMarshFishing.growBank(level,this,chunk,island);
                if (margin<=reach && !nativeDistrictCover(island)) {
                    SmpLandmarks.decorate(source,chunk);
                    if(source.chart().atlas.version()==2 && island.biomeIndex()==SmpTerrain.MUSIC)
                        SmpSalmoura.lavenderEdge(chunk,island);
                }
                if (island.biomeIndex() == SmpTerrain.ARCHERY && source.chart().atlas.version() == 2)
                    archeryVillage.markApproach(this, island, level, level.getLevel().getChunkSource().randomState(), chunk);
                SmpEcology.ores(source,chunk);
                return;
            }
        }
        // Zona de vista livre: os pilares nativos nem nascem, em vez de serem cortados depois.
        if (!SmpRemake.open(source, chunk.getPos())) super.applyBiomeDecoration(level, chunk, structures);
        if (source.chart()!=null && source.chart().atlas.version()==2) {
            var cp=chunk.getPos();
            var island=source.layout().cellAt(cp.getMiddleBlockX(),cp.getMiddleBlockZ());
            var outerDef=source.chart().definition(island);
            if (SmpOuterSeas.isOuterSurface(outerDef) && SmpRemake.keepOuter(source,island)) {
                outerSeas.afterVegetation(this,island,outerDef,level,
                        level.getLevel().getChunkSource().randomState(),chunk);
            }
        }
        if (source.chart()!=null) SmpRemake.after(this,level,chunk);
        PiratesChunkGenerator.registerDungeonStarts(level, chunk, true);
        if (source.chart()!=null) {
            SmpEcology.ores(source,chunk);
            return;
        }
        CustomBiomeOreSpawner.placeCustomOres(level, chunk);
        CustomBiomeStructureSpawner.placeCustomStructures(level, chunk, structures);
    }

    @Override
    public void createStructures(net.minecraft.core.RegistryAccess registries, ChunkGeneratorStructureState state,
                                 StructureManager manager, ChunkAccess chunk,
                                 net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templates) {
        if (hellRing(chunk.getPos())) {
            // Autor 22/12: todas as estruturas do Nether, do jogo e dos mods; o Nucleo fica so com a Burning Arena.
            SmpHellStructures.create(this, registries, state, manager, chunk, templates);
            return;
        }
        if (custom(chunk)) return;
        if (source.chart()!=null) {
            var site=source.layout().cellAt(chunk.getPos().getMiddleBlockX(),chunk.getPos().getMiddleBlockZ());
            // Reserve the royal coasts for individually selected structures. Native
            // biome features still run, but default villages must not supply a town.
            var profile = source.chart().definition(site);
            if (profile!=null && (profile.regionalKingdom() || SmpRemake.ALL.containsKey(profile.id()))) return;
            if (SmpSalmoura.natural(site.biomeIndex())) {
                if (source.chart().atlas.version()==2)
                    encounters.start(this, site, registries, state, chunk, templates);
                return;
            }
        }
        super.createStructures(registries, state, manager, chunk, templates);
        var structures = registries.registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        for (var entry : chunk.getAllStarts().entrySet()) {
            var key = structures.getKey(entry.getKey());
            if (source.chart()!=null && key!=null && key.getNamespace().equals("skyarena")
                    && source.chart().atlas.realm(chunk.getPos().getMiddleBlockX())!=SmpAtlas.SKY) {
                chunk.setStartForStructure(entry.getKey(), net.minecraft.world.level.levelgen.structure.StructureStart.INVALID_START);
                continue;
            }
            // Quanto mais longe do centro, mais valiosa pode ser a estrutura.
            if (source.chart()!=null && source.chart().atlas.islets() && key!=null && entry.getValue().isValid()
                    && SmpGrades.structure(key) > source.chart().grade(chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ())) {
                chunk.setStartForStructure(entry.getKey(), net.minecraft.world.level.levelgen.structure.StructureStart.INVALID_START);
                continue;
            }
            if (key != null && isVillage(key.getPath()) && entry.getValue().isValid()
                    && !safeVillageFootprint(chunk, state.randomState(), entry.getValue().getBoundingBox())) {
                chunk.setStartForStructure(entry.getKey(), net.minecraft.world.level.levelgen.structure.StructureStart.INVALID_START);
            }
        }
    }

    static boolean isVillage(String id) {
        return java.util.Arrays.stream(id.toLowerCase(java.util.Locale.ROOT).split("[:/_]"))
                .anyMatch(part -> part.equals("village") || part.equals("villages"));
    }

    boolean safeVillageFootprint(LevelHeightAccessor level, RandomState random,
                                 net.minecraft.world.level.levelgen.structure.BoundingBox footprint) {
        for (int z = footprint.minZ(); ; z = Math.min(z + 8, footprint.maxZ())) {
            for (int x = footprint.minX(); ; x = Math.min(x + 8, footprint.maxX())) {
                if (seaBarriers && SeaBarriers.contains(z,source.barrier()) || source.coastDistance(x, z) < 32
                        || getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random) < getSeaLevel() + 4) return false;
                if (x == footprint.maxX()) break;
            }
            if (z == footprint.maxZ()) return true;
        }
    }

    boolean usesTectonic() {
        return baseSettings.is(NaturalNoise.TECTONIC_SETTINGS);
    }

    boolean usesCoastalSettings() {
        return baseSettings.is(NaturalNoise.COASTAL_SETTINGS);
    }

    boolean hasSeaBarriers() {
        return seaBarriers;
    }

    NaturalBiomeSource naturalBiomes() {
        return source;
    }

    static void setInitialSpawn(LevelEvent.CreateSpawnPosition event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        BlockPos spawn = generator.findSpawn(level, level.getChunkSource().randomState());
        if (spawn != null) {
            event.getSettings().setSpawn(spawn, 0);
            event.setCanceled(true);
        }
    }

    BlockPos findSpawn(LevelHeightAccessor level, RandomState random) {
        if (source.chart()!=null) return new BlockPos(SmpAtlas.STRAND,67,0);
        var origin = source.layout().cell(0, 0);
        for (int distance = 0; distance <= 2000; distance += 40) {
            for (int dz = -distance; dz <= distance; dz += 40) {
                for (int dx = -distance; dx <= distance; dx += 40) {
                    if (Math.abs(dx) != distance && Math.abs(dz) != distance) continue;
                    int x = origin.x() + dx;
                    int z = origin.z() + dz;
                    if (seaBarriers && SeaBarriers.contains(z,source.barrier())) continue;
                    if (source.coastDistance(x, z) < -15 && source.sculptureAt(x, z) == null) continue;
                    int y = getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, random);
                    if (y <= getSeaLevel() || y >= level.getMaxBuildHeight() - 1) continue;
                    var column = getBaseColumn(x, z, level, random);
                    if (!column.getBlock(y - 1).blocksMotion() || !column.getBlock(y).isAir()) continue;
                    return new BlockPos(x, y, z);
                }
            }
        }
        return null;
    }
}
