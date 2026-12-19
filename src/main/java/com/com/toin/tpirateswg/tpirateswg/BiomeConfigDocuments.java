package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

final class BiomeConfigDocuments {
    private static final String BIOMES = "worldgen/biome/";
    static final String REGIONS_UNEXPLORED = "regions_unexplored";
    static final String BIOMES_WEVE_GONE = "biomeswevegone";
    static final String ALEXS_CAVES = "alexscaves";

    private BiomeConfigDocuments() {
    }

    static Map<ResourceLocation, JsonObject> read(File local) {
        var docs = new LinkedHashMap<ResourceLocation, JsonObject>();
        var mod = ModList.get().getModFileById(tpirateswg.MODID);
        if (mod != null) {
            readDirectory(docs, mod.getFile().findResource("data", tpirateswg.MODID, "worldgen", "biome"));
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.getResourceManager().listResources("worldgen/biome", id ->
                    (id.getNamespace().equals(tpirateswg.MODID) || id.getNamespace().equals("tpirateswg_studio"))
                            && id.getPath().endsWith(".json")).forEach((resourceId, resource) -> {
                var id = ResourceLocation.fromNamespaceAndPath(resourceId.getNamespace(),
                        resourceId.getPath().substring(BIOMES.length(), resourceId.getPath().length() - 5));
                try (var input = resource.openAsReader()) {
                    docs.put(id, JsonParser.parseReader(input).getAsJsonObject());
                } catch (IOException | RuntimeException ex) {
                    LogUtils.getLogger().warn("Could not read biome configuration {}", id, ex);
                }
            });
        }
        if (local != null && !local.toPath().equals(StudioBiomeStore.directory())) readDirectory(docs, local.toPath());
        docs.putAll(published());
        return docs;
    }

    static Map<ResourceLocation, JsonObject> published() {
        var docs = new LinkedHashMap<ResourceLocation, JsonObject>();
        readDirectory(docs, StudioBiomeStore.directory());
        readDirectory(docs, StudioBiomeStore.directory(StudioBiomeStore.PROJECT_NAMESPACE),
                StudioBiomeStore.PROJECT_NAMESPACE);
        return docs;
    }

    static Map<ResourceLocation, JsonObject> regionsUnexplored() {
        return fromMod(REGIONS_UNEXPLORED);
    }

    static Map<ResourceLocation, JsonObject> fromMod(String namespace) {
        var mod = ModList.get().getModFileById(namespace);
        if (mod == null) return Map.of();

        var docs = new LinkedHashMap<ResourceLocation, JsonObject>();
        readDirectory(docs, mod.getFile().findResource("data", namespace, "worldgen", "biome"), namespace);
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.getResourceManager().listResources("worldgen/biome", id ->
                    namespace.equals(id.getNamespace()) && id.getPath().endsWith(".json"))
                    .forEach((file, resource) -> {
                        var id = ResourceLocation.fromNamespaceAndPath(namespace,
                                file.getPath().substring(BIOMES.length(), file.getPath().length() - 5));
                        try (var reader = resource.openAsReader()) {
                            docs.put(id, JsonParser.parseReader(reader).getAsJsonObject());
                        } catch (IOException | RuntimeException ex) {
                            LogUtils.getLogger().warn("Could not read biome template {}", id, ex);
                        }
                    });
        }
        return docs;
    }

    private static void readDirectory(Map<ResourceLocation, JsonObject> docs, Path path) {
        readDirectory(docs, path, tpirateswg.MODID);
    }

    private static void readDirectory(Map<ResourceLocation, JsonObject> docs, Path path, String namespace) {
        if (!Files.isDirectory(path)) return;
        try (var files = Files.walk(path)) {
            for (Path file : files.filter(Files::isRegularFile)
                    .filter(entry -> entry.getFileName().toString().endsWith(".json")).sorted().toList()) {
                String name = path.relativize(file).toString().replace('\\', '/');
                var biome = ResourceLocation.tryBuild(namespace, name.substring(0, name.length() - 5));
                if (biome == null) continue;
                try (var reader = Files.newBufferedReader(file)) {
                    docs.put(biome, JsonParser.parseReader(reader).getAsJsonObject());
                } catch (IOException | RuntimeException ex) {
                    LogUtils.getLogger().warn("Could not read biome configuration {}", file, ex);
                }
            }
        } catch (IOException ex) {
            LogUtils.getLogger().warn("Could not list biome configurations in {}", path, ex);
        }
    }
}
