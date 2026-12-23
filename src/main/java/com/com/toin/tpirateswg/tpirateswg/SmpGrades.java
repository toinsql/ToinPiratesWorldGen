package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Valor por distancia: tabelas geradas por tools/smp_conteudo.py e comparadas com {@link SmpAtlas.Chart#grade}. */
final class SmpGrades {
    record Palette(Block top, Block under) {}

    private static final Map<ResourceLocation, Double> STRUCTURES = numbers("structure_grades");
    private static final Map<ResourceLocation, Double> ITEMS = numbers("item_levels");

    private SmpGrades() {}

    static JsonObject read(String name) {
        try (var in = SmpGrades.class.getResourceAsStream("/data/tpirateswg/" + name + ".json")) {
            return JsonParser.parseReader(new InputStreamReader(java.util.Objects.requireNonNull(in, name), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException error) {
            throw new IllegalStateException(name, error);
        }
    }

    private static Map<ResourceLocation, Double> numbers(String name) {
        var out = new HashMap<ResourceLocation, Double>();
        read(name).entrySet().forEach(e -> out.put(ResourceLocation.parse(e.getKey()), e.getValue().getAsDouble()));
        return Map.copyOf(out);
    }

    static double structure(ResourceLocation id) { return STRUCTURES.getOrDefault(id, 0.0); }

    static double item(ResourceLocation id) { return ITEMS.getOrDefault(id, 0.0); }

    static double ore(ResourceLocation id) {
        return switch (id.getPath()) {
            case "ancient_debris" -> 7.5;
            case "mithril_ore", "platinum_ore", "radrock_uranium_ore" -> 4;
            case "diamond_ore" -> 3.6;
            case "emerald_ore" -> 1.8;
            default -> 0;
        };
    }

    /** Oceanos gelados do jogo cobririam a rota com gelo continuo; os icebergs ficam, a tampa nao. */
    static boolean seaIce(Holder<Biome> biome) {
        return biome.unwrapKey().map(k -> {
            String path = k.location().getPath();
            return path.contains("ocean") || path.endsWith("trench");
        }).orElse(false);
    }

    static Map<ResourceLocation, Palette> surfaces() { return Surfaces.ALL; }

    private static final class Surfaces {
        static final Map<ResourceLocation, Palette> ALL = load();

        private static Map<ResourceLocation, Palette> load() {
            var out = new LinkedHashMap<ResourceLocation, Palette>();
            read("foreign_surfaces").entrySet().forEach(e -> out.put(ResourceLocation.parse(e.getKey()), new Palette(
                    block(e.getValue().getAsJsonArray().get(0).getAsString(), Blocks.NETHERRACK),
                    block(e.getValue().getAsJsonArray().get(1).getAsString(), Blocks.STONE))));
            return out;
        }

        private static Block block(String id, Block fallback) {
            return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(fallback);
        }
    }
}
