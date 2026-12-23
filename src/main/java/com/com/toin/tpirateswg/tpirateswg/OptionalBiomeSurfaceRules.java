package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.neoforged.fml.ModList;

final class OptionalBiomeSurfaceRules {
    private OptionalBiomeSurfaceRules() {}

    static List<SurfaceRules.RuleSource> rules() {
        return Rules.NATIVE;
    }

    private static final class Rules {
        static final List<SurfaceRules.RuleSource> NATIVE = load();
    }

    private static List<SurfaceRules.RuleSource> load() {
        var rules = new ArrayList<SurfaceRules.RuleSource>();
        if (ModList.get().isLoaded(BiomeConfigDocuments.BIOMES_WEVE_GONE)) {
            var source = factory("net.potionstudios.biomeswevegone.world.level.levelgen.biome.BWGOverworldSurfaceRules", "makeRules");
            var ids = BiomeConfigDocuments.fromMod(BiomeConfigDocuments.BIOMES_WEVE_GONE).keySet().stream()
                    .map(OptionalBiomeSurfaceRules::biome).toList();
            if (source != null && !ids.isEmpty()) rules.add(SurfaceRules.ifTrue(biomes(ids), source));
        }
        if (ModList.get().isLoaded(BiomeConfigDocuments.ALEXS_CAVES)) {
            var factories = java.util.Map.of("magnetic_caves", "createMagneticCavesRules",
                    "primordial_caves", "createPrimordialCavesRules", "toxic_caves", "createToxicCavesRules",
                    "abyssal_chasm", "createAbyssalChasmRules", "forlorn_hollows", "createForlornHollowsRules",
                    "candy_cavity", "createCandyCavityRules");
            factories.entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(entry -> {
                var source = factory("com.github.alexmodguy.alexscaves.server.level.surface.ACSurfaceRules", entry.getValue());
                if (source != null) rules.add(SurfaceRules.ifTrue(biomes(List.of(biome(ResourceLocation
                        .fromNamespaceAndPath(BiomeConfigDocuments.ALEXS_CAVES, entry.getKey())))), source));
            });
        }
        // Biomas do Nether e do End que viraram ilha: sem isto o chao deles seria grama.
        SmpGrades.surfaces().forEach((id, palette) -> rules.add(SurfaceRules.ifTrue(SurfaceRules.isBiome(biome(id)),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(net.minecraft.world.level.levelgen.VerticalAnchor.absolute(48), 0), SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.state(palette.top().defaultBlockState())),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.state(palette.under().defaultBlockState())))))));
        return List.copyOf(rules);
    }

    private static ResourceKey<Biome> biome(ResourceLocation id) {
        return ResourceKey.create(Registries.BIOME, id);
    }

    @SuppressWarnings("unchecked")
    private static SurfaceRules.ConditionSource biomes(List<ResourceKey<Biome>> ids) {
        return SurfaceRules.isBiome(ids.toArray(ResourceKey[]::new));
    }

    private static SurfaceRules.RuleSource factory(String owner, String method) {
        try {
            return (SurfaceRules.RuleSource) Class.forName(owner).getMethod(method).invoke(null);
        } catch (ReflectiveOperationException | LinkageError error) {
            com.mojang.logging.LogUtils.getLogger().warn("Optional surface rule {} is unavailable", method, error);
            return null;
        }
    }
}
