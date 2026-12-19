package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.*;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class BiomeDimensionSyncHelper {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void syncLegacyPreset() {
        try {
            File biomeDir = resolveBiomeDir();
            if (biomeDir == null || !biomeDir.exists()) {
                LOGGER.warn("[PiratesWG] Biome directory not found for legacy preset sync");
                return;
            }

            Set<String> salmoura = new LinkedHashSet<>(List.of("tpirateswg:plainsnew", "tpirateswg:forestnew"));
            Set<String> larimar = new LinkedHashSet<>(List.of("tpirateswg:birchnew", "tpirateswg:snowytaiganew"));
            Set<String> heliotropio = new LinkedHashSet<>(List.of("tpirateswg:mar_radioativo", "tpirateswg:plainsnew"));
            Set<String> americio = new LinkedHashSet<>(List.of("tpirateswg:cat_island", "tpirateswg:birchnew"));
            Set<String> selenio = new LinkedHashSet<>(List.of("tpirateswg:mar_radioativo", "tpirateswg:forestnew"));

            File[] biomeFiles = biomeDir.listFiles((d, name) -> name.endsWith(".json"));
            if (biomeFiles != null) {
                for (File f : biomeFiles) {
                    String biomeId = f.getName().replace(".json", "");
                    // Skip sea ocean band biomes
                    if (biomeId.equals("mar_salmoura") || biomeId.equals("larimar") ||
                        biomeId.equals("mar_heliotropio") || biomeId.equals("polo_americio") ||
                        biomeId.equals("polo_selenio")) {
                        continue;
                    }

                    String fullId = "tpirateswg:" + biomeId;
                    String targetSea = "mar_salmoura";

                    try {
                        String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                        JsonObject obj = JsonParser.parseString(content).getAsJsonObject();
                        if (obj.has("target_sea")) {
                            targetSea = obj.get("target_sea").getAsString().toLowerCase().trim();
                        } else if (biomeId.contains("larimar") || biomeId.contains("birch") || biomeId.contains("snowy") || biomeId.contains("taiga")) {
                            targetSea = "larimar";
                        } else if (biomeId.contains("heliotropio") || biomeId.contains("radioativo")) {
                            targetSea = "mar_heliotropio";
                        } else if (biomeId.contains("americio") || biomeId.contains("cat")) {
                            targetSea = "polo_americio";
                        } else if (biomeId.contains("selenio")) {
                            targetSea = "polo_selenio";
                        }
                    } catch (Exception ignored) {}

                    // Remove from other seas if present to enforce strictly 1 sea spawn restriction
                    salmoura.remove(fullId);
                    larimar.remove(fullId);
                    heliotropio.remove(fullId);
                    americio.remove(fullId);
                    selenio.remove(fullId);

                    switch (targetSea) {
                        case "larimar" -> larimar.add(fullId);
                        case "mar_heliotropio" -> heliotropio.add(fullId);
                        case "polo_americio" -> americio.add(fullId);
                        case "polo_selenio" -> selenio.add(fullId);
                        default -> salmoura.add(fullId);
                    }
                }
            }

            JsonObject root = new JsonObject();
            root.addProperty("type", "minecraft:overworld");

            JsonObject generator = new JsonObject();
            generator.addProperty("type", "tpirateswg:pirates_generator");

            JsonObject source = new JsonObject();
            source.addProperty("type", "tpirateswg:gerador_de_fronteira");
            source.addProperty("mar_salmoura", "tpirateswg:mar_salmoura");
            source.addProperty("larimar", "tpirateswg:larimar");
            source.addProperty("mar_heliotropio", "tpirateswg:mar_heliotropio");
            source.addProperty("polo_americio", "tpirateswg:polo_americio");
            source.addProperty("polo_selenio", "tpirateswg:polo_selenio");
            source.addProperty("warm_ocean", "minecraft:warm_ocean");

            source.addProperty("radioactive_ocean", "tpirateswg:mar_radioativo");

            source.add("salmoura_islands", toJsonArray(salmoura));
            source.add("larimar_islands", toJsonArray(larimar));
            source.add("heliotropio_islands", toJsonArray(heliotropio));
            source.add("americio_islands", toJsonArray(americio));
            source.add("selenio_islands", toJsonArray(selenio));

            generator.add("biome_source", source);
            root.add("generator", generator);

            File presetFile = resolveLegacyPresetFile();
            JsonObject preset;
            if (presetFile.isFile()) {
                preset = JsonParser.parseString(Files.readString(presetFile.toPath(), StandardCharsets.UTF_8)).getAsJsonObject();
            } else {
                try (var resource = BiomeDimensionSyncHelper.class.getResourceAsStream("/data/tpirateswg/worldgen/world_preset/legacy_islands.json")) {
                    if (resource == null) throw new IllegalStateException("Bundled legacy preset missing");
                    preset = JsonParser.parseString(new String(resource.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
                }
            }
            preset.getAsJsonObject("dimensions").add("minecraft:overworld", root);
            Files.createDirectories(presetFile.toPath().getParent());
            Files.writeString(presetFile.toPath(), GSON.toJson(preset), StandardCharsets.UTF_8);
            LOGGER.info("[PiratesWG] Synced the legacy island preset with sea biomes");
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Failed to sync the legacy preset", e);
        }
    }

    private static JsonArray toJsonArray(Set<String> set) {
        JsonArray arr = new JsonArray();
        for (String s : set) {
            arr.add(s);
        }
        return arr;
    }

    private static File resolveBiomeDir() {
        File srcBiome = new File("src/main/resources/data/tpirateswg/worldgen/biome");
        if (srcBiome.exists()) return srcBiome;

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File candidate = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/biome");
            if (candidate.exists()) return candidate;
        }

        return new File(FMLPaths.GAMEDIR.get().toFile(), "datapacks/tpirateswg_custom/data/tpirateswg/worldgen/biome");
    }

    private static File resolveLegacyPresetFile() {
        File srcDim = new File("src/main/resources/data/tpirateswg/worldgen/world_preset/legacy_islands.json");
        if (srcDim.getParentFile().exists() || new File("src/main/resources").exists()) return srcDim;

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        if (runParent != null) {
            File candidate = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/world_preset/legacy_islands.json");
            if (candidate.getParentFile().exists()) return candidate;
        }

        return new File(FMLPaths.GAMEDIR.get().toFile(), "datapacks/tpirateswg_custom/data/tpirateswg/worldgen/world_preset/legacy_islands.json");
    }
}
