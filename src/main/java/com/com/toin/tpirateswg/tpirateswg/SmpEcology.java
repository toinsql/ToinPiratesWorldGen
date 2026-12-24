package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpEcology {
    private record Pool(List<ResourceLocation> species, MobCategory category, MobSpawnSettings nativeSpawns) {}
    private final ConcurrentHashMap<Pool,WeightedRandomList<SpawnerData>> cache = new ConcurrentHashMap<>();

    static boolean keep(int step, net.minecraft.core.Holder<PlacedFeature> placed) {
        if (step == GenerationStep.Decoration.UNDERGROUND_ORES.ordinal()) return false;
        String path = placed.unwrapKey().map(k -> k.location().getPath()).orElse("");
        if (path.contains("end_gateway") || path.equals("end_spike") || path.equals("end_platform")) return false;
        if (path.startsWith("ore_") || path.contains("_ore") || path.contains("/ore")) return false;
        return placed.value().getFeatures().noneMatch(f -> f.config() instanceof OreConfiguration);
    }

    static List<ResourceLocation> species(NaturalBiomeSource source, BlockPos pos) {
        int x = pos.getX(), z = pos.getZ();
        int realm = source.chart().atlas.realm(x);
        if (realm == SmpAtlas.HELL && source.chart().atlas.version() == 2) {
            var ringDef = source.chart().hellRingDef(source.chart().regionAt(x, z));
            return ringDef == null ? List.of() : ringDef.surfaceMobs();
        }
        if (SmpAbyss.inside(source.chart(),x,z)) return SmpAbyss.SPECIES;
        var island = source.layout().cellAt(x,z);
        var def = source.chart().definition(island);
        if (def == null) return realm==SmpAtlas.SURFACE ? null : List.of();
        if (def.beach() && (pos.getY() < 50 || island.interior(x,z) < -25)) return List.of();
        return caveHabitat(island,pos) ? def.caveMobs() : def.surfaceMobs();
    }

    static boolean caveHabitat(NaturalIslands.Island island,BlockPos pos) {
        return pos.getY()<=40 && island.interior(pos.getX(),pos.getZ())>28;
    }

    private record SeaPool(int sea, MobCategory category, MobSpawnSettings biome) {}
    private final ConcurrentHashMap<SeaPool,WeightedRandomList<SpawnerData>> seas = new ConcurrentHashMap<>();
    /** Bicho de todo oceano no modpack, preso a um ou dois mares por tools/conteudo/mares.txt. */
    private static final java.util.Map<ResourceLocation, java.util.Set<String>> SEA_LIFE = seaLife();

    private static java.util.Map<ResourceLocation, java.util.Set<String>> seaLife() {
        var out = new java.util.HashMap<ResourceLocation, java.util.Set<String>>();
        SmpGrades.read("sea_life").entrySet().forEach(e -> {
            var seas = new java.util.HashSet<String>();
            e.getValue().getAsJsonArray().forEach(s -> seas.add(s.getAsString()));
            out.put(ResourceLocation.parse(e.getKey()), java.util.Set.copyOf(seas));
        });
        return java.util.Map.copyOf(out);
    }

    /** Alto-mar: cada mar com os seus. Monstro de terra fora da lista nao nasce; bicho de agua fora dela segue o mod. */
    WeightedRandomList<SpawnerData> sea(int sea, MobCategory category, MobSpawnSettings biome) {
        return seas.computeIfAbsent(new SeaPool(sea, category, biome), key -> WeightedRandomList.create(biome.getMobs(category).unwrap().stream()
                .filter(s -> {
                    var listed = SEA_LIFE.get(BuiltInRegistries.ENTITY_TYPE.getKey(s.type));
                    if (listed != null) return listed.contains(SmpAtlas.SEAS.get(sea));
                    return category != MobCategory.MONSTER && category != MobCategory.AMBIENT
                            || net.minecraft.world.entity.SpawnPlacements.getPlacementType(s.type) == net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER;
                }).toList()));
    }

    WeightedRandomList<SpawnerData> spawns(List<ResourceLocation> ids, MobCategory category, MobSpawnSettings biome) {
        if (ids.isEmpty()) return WeightedRandomList.create();
        return cache.computeIfAbsent(new Pool(ids, category, biome), key -> {
            var nativePool = biome.getMobs(category).unwrap();
            // Use the biome's group sizes and rarity only for approved animals.
            // Never import the rest of its roster or compound duplicate biome modifiers.
            return WeightedRandomList.create(ids.stream().distinct()
                    .flatMap(id -> BuiltInRegistries.ENTITY_TYPE.getOptional(id).stream())
                    .filter(type -> type.getCategory() == category)
                    .map(type -> nativePool.stream().filter(spawn -> spawn.type == type).findFirst()
                            .orElseGet(() -> {
                                if (type == net.minecraft.world.entity.EntityType.TURTLE)
                                    return new SpawnerData(type, 5, 2, 5); // RU grassy_beach
                                if (type == net.minecraft.world.entity.EntityType.TROPICAL_FISH)
                                    return new SpawnerData(type, 25, 8, 8); // RU rocky_reef
                                return new SpawnerData(type, 10, 1, 3);
                            })).toList());
        });
    }

    static boolean forbidden(NaturalBiomeSource source, BlockPos pos, MobSpawnType reason, ResourceLocation id) {
        if (source.chart()==null || (reason!=MobSpawnType.NATURAL && reason!=MobSpawnType.CHUNK_GENERATION))
            return false;
        var allowed=species(source,pos);
        return allowed!=null && !allowed.contains(id);
    }

    private static boolean forbidden(MobSpawnEvent event, MobSpawnType reason) {
        if (reason == MobSpawnType.NATURAL && FbPatio.near(event.getX(), event.getZ())) return true;
        return event.getLevel().getLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g
                && forbidden(g.naturalBiomes(),event.getEntity().blockPosition(),reason,
                        BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()));
    }

    @SubscribeEvent
    static void position(MobSpawnEvent.PositionCheck event) {
        if (forbidden(event,event.getSpawnType())) event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    @SubscribeEvent
    static void finalizeSpawn(FinalizeSpawnEvent event) {
        // Secondary spawns such as riders can skip the initial placement check.
        if (forbidden(event,event.getSpawnType())) {
            event.setSpawnCancelled(true);
            return;
        }
        var mob = event.getEntity();
        if (event.getSpawnType()!=MobSpawnType.NATURAL || mob.getType().getCategory()!=MobCategory.MONSTER
                || !(event.getLevel().getLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return;
        var source = g.naturalBiomes();
        if (source.chart()==null) return;
        var pos = mob.blockPosition();
        var island = source.layout().cellAt(pos.getX(),pos.getZ());
        var def = source.chart().definition(island);
        if (def==null || !def.fallenKingdom() || island.interior(pos.getX(),pos.getZ())<=0) return;
        reinforce(mob);
    }

    static void reinforce(net.minecraft.world.entity.Mob mob) {
        var armor = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        var range = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
        if (armor!=null) armor.setBaseValue(Math.max(10, armor.getBaseValue()));
        if (range!=null) range.setBaseValue(Math.max(40, range.getBaseValue()));
    }

    // Vanilla's initial animal population is disabled in the SMP preset. Seed
    // small resident groups only on first generation, never when a save reloads.
    @SubscribeEvent
    static void residents(net.neoforged.neoforge.event.level.ChunkEvent.Load event) {
        if(!event.isNewChunk() || !(event.getLevel() instanceof net.minecraft.server.level.ServerLevel level)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        var source=generator.naturalBiomes();
        if(source.chart()==null) return;
        var cp=event.getChunk().getPos();
        int x=cp.getMiddleBlockX(), z=cp.getMiddleBlockZ();
        if (source.chart().atlas.version() == 2 && source.chart().atlas.realm(x) != SmpAtlas.SURFACE) {
            SmpSkyHell.onChunkLoad(level, generator, cp);
            return;
        }
        var island=source.layout().cellAt(x,z);
        int k=island.biomeIndex();
        var outerDef=source.chart().definition(island);
        boolean outerSurface=source.chart().atlas.version()==2 && SmpOuterSeas.isOuterSurface(outerDef);
        if(SmpAbyss.inside(source.chart(),x,z)) { SmpAbyss.populate(level,cp); return; }
        SmpRemake.spawn(level,generator,cp);
        boolean islet=outerDef!=null && outerDef.islet();
        if(!SmpSalmoura.natural(k) && !outerSurface && !islet) return;
        if(outerSurface && SmpRemake.keepOuter(source,island)) {
            SmpOuterSeas.spawnVillagers(level,generator,island,outerDef,cp);
            SmpOuterSeas.spawnDefenders(level,generator,island,outerDef,cp);
        }
        if (k == SmpTerrain.ARCHERY && source.chart().atlas.version() == 2)
            SmpArcheryVillage.residents(level, cp, island);
        var port=SmpPorts.get(k);
        if(port!=null && port.routes() && source.chart().atlas.version()==2) {
            if(!SmpRoutes.nearby(port,island,cp))return;
            for(var site:generator.routes.plan(generator,island,level,level.getChunkSource().randomState())) {
                if(Math.abs(x-site.x())>24 || Math.abs(z-site.z())>24)continue;
                for(var cell:site.model().cells()) {
                    if(!(cell.state().getBlock() instanceof net.minecraft.world.level.block.BedBlock)
                            || cell.state().getValue(net.minecraft.world.level.block.BedBlock.PART)
                            !=net.minecraft.world.level.block.state.properties.BedPart.FOOT)continue;
                    var bed=site.at(cell);
                    if(!cp.equals(new net.minecraft.world.level.ChunkPos(bed)))continue;
                    var server=level.getServer();
                    server.tell(new net.minecraft.server.TickTask(server.getTickCount(),()->{
                        var active=level.getChunkSource().getChunkNow(cp.x,cp.z);
                        if(active==null || !active.getBlockState(bed).is(cell.state().getBlock()))return;
                        var type=net.minecraft.world.entity.EntityType.VILLAGER;
                        boolean lavender=port.id().equals("ilha_da_musica");
                        var candidates=lavender?SmpLavenderDuet.residentSpots(site,bed)
                                :net.minecraft.core.Direction.Plane.HORIZONTAL.stream()
                                        .map(bed::relative).toList();
                        for(var feet:candidates) {
                            if(!cp.equals(new net.minecraft.world.level.ChunkPos(feet)))continue;
                            var floor=feet.below();
                            var box=type.getDimensions().makeBoundingBox(feet.getX()+.5,feet.getY(),feet.getZ()+.5);
                            if(!active.getBlockState(floor).isFaceSturdy(active,floor,net.minecraft.core.Direction.UP)
                                    || !lavender && (!active.getBlockState(feet).isAir() || !active.getBlockState(feet.above()).isAir())
                                    || !active.getBlockState(feet).getFluidState().isEmpty()
                                    || !active.getBlockState(feet.above()).getFluidState().isEmpty()
                                    || !level.noCollision(box) || !level.getEntities(null,box).isEmpty())continue;
                            var mob=type.spawn(level,feet,MobSpawnType.STRUCTURE);
                            if(mob!=null) {
                                if(site.name().equals("ilha_dos_espadachins_mestre")) {
                                    mob.setCustomName(net.minecraft.network.chat.Component.literal("Mestre da lâmina"));
                                    mob.addTag("tpirateswg_dojo_master");
                                }
                                mob.addTag("tpirateswg_"+port.id()+"_resident");
                                mob.setPersistenceRequired();
                            }
                            break;
                        }
                    }));
                }
            }
        }
        if(port!=null && port.theme().equals("tide") && source.chart().atlas.version()==2
                && SmpTideCoast.near(island,port,x,z,8))
            SmpTideCoast.residents(level,cp,island,port);
        if(island.interior(x,z)<20)return;
        if(port!=null && port.residents()!=null && source.chart().atlas.version()==2
                && SmpSalmoura.margin(island,x,z)<=SmpSalmoura.chunkReach(island)) {
            var server=level.getServer();
            for(var r:port.residents()) {
                var lot=port.quarter().stream().filter(l->l.model().equals(r.lot())).findFirst().orElseThrow();
                var feet=new BlockPos(port.centerX(island)+lot.x()+r.dx(),port.floor()+r.dy(),
                        port.centerZ(island)+lot.z()+r.dz());
                if(!cp.equals(new net.minecraft.world.level.ChunkPos(feet))) continue;
                server.tell(new net.minecraft.server.TickTask(server.getTickCount(),()->{
                    var chunk=level.getChunkSource().getChunkNow(cp.x,cp.z);
                    if(chunk==null) return;
                    boolean occupied=source.chart().definition(island).fallenKingdom();
                    net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type=occupied
                            ? (r.guard()?net.minecraft.world.entity.EntityType.VINDICATOR:net.minecraft.world.entity.EntityType.PILLAGER)
                            : r.guard()?net.minecraft.world.entity.EntityType.IRON_GOLEM
                            :net.minecraft.world.entity.EntityType.VILLAGER;
                    var box=type.getDimensions().makeBoundingBox(feet.getX()+.5,feet.getY(),feet.getZ()+.5);
                    var floor=feet.below();
                    if(!chunk.getBlockState(floor).isFaceSturdy(chunk,floor,net.minecraft.core.Direction.UP)
                            || !level.noCollision(box) || !level.getEntities(null,box).isEmpty()) {
                        com.mojang.logging.LogUtils.getLogger().warn("SMP blocked resident {} {} {}",port.id(),r.lot(),feet);
                        return;
                    }
                    var mob=type.spawn(level,feet,MobSpawnType.STRUCTURE);
                    if(mob!=null) {
                        if (occupied) {
                            reinforce(mob);
                            if (mob instanceof net.minecraft.world.entity.raid.Raider raider) raider.setCanJoinRaid(false);
                        }
                        mob.setPersistenceRequired();
                        mob.addTag("tpirateswg_"+port.id()+"_"+(r.guard()?"guard":"resident"));
                        if(!System.getProperty("tpirateswg.islandsQa","").isEmpty())
                            com.mojang.logging.LogUtils.getLogger().warn("SMP settlement resident {} {} {} {}",port.id(),
                                    r.lot(),r.guard()?"guard":"resident",feet);
                    }
                }));
            }
        }
        long salt=island.salt()^net.minecraft.util.Mth.getSeed(cp.x,1,cp.z);
        int frequency=k==SmpTerrain.MAPLES && source.chart().atlas.version()==2?25:
                k==SmpTerrain.EGG && source.chart().atlas.version()==2?54:k==SmpTerrain.EGG?18:35;
        if(Math.floorMod(salt,frequency)!=0) return;
        var candidates=source.chart().definition(island).surfaceMobs();
        // As lendas já moram na ilha: Saci, Mapinguari, Cuca, Mula e Capelobo aparecem de dia e de noite.
        boolean legends=source.chart().definition(island).id().equals("ilha_do_folclore") && Math.floorMod(salt>>20,3)!=0;
        if(legends) candidates=candidates.stream().filter(c->c.getNamespace().equals("brazil_legends"))
                .flatMap(c->java.util.Collections.nCopies(c.getPath().equals("saci_perere")?3:1,c).stream()).toList();
        if(candidates.isEmpty()) return;
        var id=switch(k) {
            case SmpTerrain.MAPLES -> ResourceLocation.parse("crittersandcompanions:red_panda");
            case SmpTerrain.EGG -> ResourceLocation.parse("minecraft:chicken");
            case SmpTerrain.BAMBOO -> ResourceLocation.parse("minecraft:panda");
            case SmpTerrain.RESORT -> candidates.get(Math.floorMod(salt>>8,Math.min(2,candidates.size())));
            default -> candidates.get(Math.floorMod(salt>>8,candidates.size()));
        };
        if(!candidates.contains(id)) return;
        var type=BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        if(type==null || !legends && type.getCategory()!=MobCategory.CREATURE) return;
        // Queue after the FULL transition even if the load notification runs on the server thread.
        var server=level.getServer();
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(),()-> {
            var chunk=level.getChunkSource().getChunkNow(cp.x,cp.z);
            if(chunk==null || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) return;
            var rng=new XoroshiroRandomSource(salt);
            int remaining=k==SmpTerrain.EGG && source.chart().atlas.version()!=2?4:legends?1:2;
            for(int attempt=0;attempt<32 && remaining>0;attempt++) {
                int u=x+rng.nextInt(12)-6,v=z+rng.nextInt(12)-6;
                int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,u,v);
                var feet=new BlockPos(u,y+1,v);
                var soil=chunk.getBlockState(feet.below());
                var key=BuiltInRegistries.BLOCK.getKey(soil.getBlock());
                boolean mapleSoil=k==SmpTerrain.MAPLES && source.chart().atlas.version()==2
                        && key.getNamespace().equals("regions_unexplored")
                        && java.util.Set.of("silt_grass_block","silt_dirt","silt_podzol").contains(key.getPath());
                boolean outerSoil=outerSurface && (soil.is(net.minecraft.tags.BlockTags.SAND)
                        || soil.is(net.minecraft.tags.BlockTags.SNOW)
                        || soil.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                        || soil.is(net.minecraft.tags.BlockTags.ICE)
                        || soil.is(Blocks.MOSS_BLOCK) || soil.is(Blocks.SCULK)
                        || soil.is(net.minecraft.tags.BlockTags.NYLIUM) || soil.is(net.minecraft.tags.BlockTags.TERRACOTTA));
                if(y<63 || !(soil.is(net.minecraft.tags.BlockTags.DIRT) || mapleSoil || outerSoil)
                        || !chunk.getBlockState(feet).getFluidState().isEmpty()
                        || !species(source,feet).contains(id)) continue;
                var box=type.getDimensions().makeBoundingBox(u+.5,y+1,v+.5);
                if(!level.noCollision(box) || !level.getEntities(null,box).isEmpty()) continue;
                var born=type.spawn(level,feet,MobSpawnType.CHUNK_GENERATION);
                if(born==null) continue;
                if(legends && born instanceof net.minecraft.world.entity.Mob legend) legend.setPersistenceRequired();
                remaining--;
            }
        }));
    }

    // Bounded walks in the current chunk. No cross-chunk access or scan to remove forbidden deposits.
    static void ores(NaturalBiomeSource source, ChunkAccess chunk) {
        var cp = chunk.getPos();
        int x = cp.getMiddleBlockX(), z = cp.getMiddleBlockZ();
        int realm = source.chart().atlas.realm(x);
        var owner = source.layout().cellAt(x,z);
        SmpAtlas.Definition def;
        long oreSalt;
        if (realm == SmpAtlas.HELL && source.chart().atlas.version() == 2) {
            def = source.chart().hellRingDef(source.chart().regionAt(x, z));
            oreSalt = 0x48454C4C4F5245L ^ cp.toLong();
        } else {
            def = source.chart().definition(owner);
            oreSalt = owner.salt();
            if (def==null || def.ores().isEmpty() || owner.interior(x,z)<0) return;
        }
        if (def==null || def.ores().isEmpty()) return;
        if (owner.biomeIndex()==SmpTerrain.BEACH || owner.biomeIndex()==SmpTerrain.HUB) return;
        var pos = new BlockPos.MutableBlockPos();
        double danger = source.chart().atlas.danger(x,z);
        double grade = source.chart().grade(x, z);
        boolean graded = source.chart().atlas.islets();
        if (graded) danger = grade;
        for (var id : def.ores()) {
            if (graded && SmpGrades.ore(id) > grade + .3) continue;
            var block = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            if (block==null) continue;
            var rng = new XoroshiroRandomSource(oreSalt ^ cp.toLong() ^ (long) id.hashCode()*341873128712L);
            boolean rare = switch(id.getPath()) {
                case "coal_ore","copper_ore","iron_ore","nether_quartz_ore","zinc_ore" -> false;
                default -> true;
            };
            int attempts = rare ? 1+(int)(danger/3) : 7+(int)danger;
            for (int n=0;n<attempts;n++) {
                int bx=cp.getBlockX(rng.nextInt(16)), bz=cp.getBlockZ(rng.nextInt(16));
                int by=realm==SmpAtlas.SKY ? rng.nextInt(100,136) : rng.nextInt(-53,rare?15:57);
                for (int k=0;k<(rare?5:13);k++) {
                    if (cp.getMinBlockX()>bx || cp.getMaxBlockX()<bx || cp.getMinBlockZ()>bz || cp.getMaxBlockZ()<bz
                            || (realm != SmpAtlas.HELL && owner.interior(bx,bz)<8)) break;
                    pos.set(bx,by,bz);
                    var host=chunk.getBlockState(pos);
                    if (host.is(Blocks.STONE) || host.is(Blocks.DEEPSLATE) || host.is(Blocks.TUFF) || host.is(Blocks.CALCITE)
                            || host.is(Blocks.NETHERRACK) || host.is(Blocks.BASALT) || host.is(Blocks.BLACKSTONE))
                        chunk.setBlockState(pos,block.defaultBlockState(),false);
                    switch (rng.nextInt(6)) {
                        case 0 -> bx++;
                        case 1 -> bx--;
                        case 2 -> bz++;
                        case 3 -> bz--;
                        case 4 -> by++;
                        default -> by--;
                    }
                }
            }
        }
    }
}
