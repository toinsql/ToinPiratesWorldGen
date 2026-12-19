package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** Seeded, independent of chunk arrival order. Never loads chunks to scout the terrain. */
final class SmpEncounters {
    private record Rule(String structure, int minInland, int maxInland, int maxRise, int radius) {}
    record Spot(ResourceLocation key, ChunkPos chunk, int y, int radius) {}
    private static final Map<String,List<Rule>> RULES;
    static {
        try (var reader=new InputStreamReader(Objects.requireNonNull(SmpEncounters.class.getResourceAsStream(
                "/data/tpirateswg/island_encounters.json")), StandardCharsets.UTF_8)) {
            RULES=new Gson().fromJson(reader,new TypeToken<Map<String,List<Rule>>>(){}.getType());
            var used=new HashSet<ResourceLocation>();
            for (var rules:RULES.values()) for (var rule:rules) {
                if (!used.add(ResourceLocation.parse(rule.structure)) || rule.minInland<rule.radius ||
                        rule.minInland>=rule.maxInland || rule.radius<1 || rule.maxRise<0)
                    throw new IllegalArgumentException("Invalid or reused encounter "+rule);
            }
        } catch (java.io.IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private final Map<NaturalIslands.Island,List<Spot>> plans=new ConcurrentHashMap<>();

    List<Spot> plan(NaturalChunkGenerator generator,NaturalIslands.Island site,LevelHeightAccessor level,RandomState noise) {
        var district=SmpPorts.get(site.biomeIndex());
        if (district==null || !RULES.containsKey(district.id())) return List.of();
        return plans.computeIfAbsent(site,i->{
            var found=new ArrayList<Spot>();
            int reach=(int)Math.ceil(i.radius()/16);
            for (var rule:RULES.get(district.id())) {
                var random=new SplittableRandom(i.salt() ^ rule.structure.hashCode());
                Spot best=null;
                int least=Integer.MAX_VALUE;
                for (int n=0;n<256;n++) {
                    var cp=new ChunkPos((i.x()>>4)+random.nextInt(-reach,reach+1),
                            (i.z()>>4)+random.nextInt(-reach,reach+1));
                    int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
                    double inland=i.interior(x,z);
                    if (inland<rule.minInland || inland>rule.maxInland ||
                            SmpSalmoura.margin(i,x,z)<64+rule.radius ||
                            found.stream().anyMatch(s->s.chunk.getChessboardDistance(cp)*16<64+s.radius+rule.radius)) continue;
                    int low=320,high=-64,center=0;
                    for (int dx=-1;dx<=1;dx++) for (int dz=-1;dz<=1;dz++) {
                        int h=generator.getBaseHeight(x+dx*rule.radius,z+dz*rule.radius,
                                Heightmap.Types.OCEAN_FLOOR_WG,level,noise);
                        if (dx==0 && dz==0) center=h;
                        low=Math.min(low,h);
                        high=Math.max(high,h);
                    }
                    if (low<=generator.getSeaLevel() || high-low>=least) continue;
                    least=high-low;
                    best=new Spot(ResourceLocation.parse(rule.structure),cp,center,rule.radius);
                    if (least<=rule.maxRise) break;
                }
                if (best==null || least>rule.maxRise)
                    LogUtils.getLogger().error("SMP no suitable terrain for {} at {},{}",rule.structure,i.x(),i.z());
                else found.add(best);
            }
            return List.copyOf(found);
        });
    }

    static int required(String id) {
        return RULES.getOrDefault(id,List.of()).size();
    }

    void start(NaturalChunkGenerator generator,NaturalIslands.Island site,RegistryAccess registries,
               ChunkGeneratorStructureState state,ChunkAccess chunk,StructureTemplateManager templates) {
        for (var spot:plan(generator,site,chunk,state.randomState())) {
            if (!spot.chunk.equals(chunk.getPos())) continue;
            var structure=registries.registryOrThrow(Registries.STRUCTURE).get(spot.key);
            if (structure==null) {
                LogUtils.getLogger().error("SMP missing structure provider for {}",spot.key);
                continue;
            }
            var start=structure.generate(registries,generator,generator.getBiomeSource(),state.randomState(),
                    templates,state.getLevelSeed(),spot.chunk,0,chunk,biome->true);
            if (!start.isValid()) {
                LogUtils.getLogger().error("SMP invalid start {} {}",spot.key,spot.chunk);
                continue;
            }
            chunk.setStartForStructure(structure,start);
            chunk.addReferenceForStructure(structure,spot.chunk.toLong());
            if (!System.getProperty("tpirateswg.islandsQa","").isBlank())
                LogUtils.getLogger().warn("SMP encounter {} {} {}",spot.key,spot.chunk,start.getBoundingBox());
        }
    }
}
