package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

final class StudioBiomeStore {
    static final String PROJECT_NAMESPACE = "tpirateswg_studio";
    static final int MAX_CODE = 24_000;
    static final int MAX_JSON = 192_000;
    private static final String PREFIX = "PWG1.";

    record Draft(String id, JsonObject biome) {
        Draft {
            requireId(id);
            if (biome == null) throw new IllegalArgumentException("Bioma ausente.");
        }

        static Draft from(JsonObject data) {
            if (!data.has("filename") || !data.has("json") || !data.get("json").isJsonObject()) {
                throw new IllegalArgumentException("O código precisa conter o ID e a definição de um bioma.");
            }
            String name = data.get("filename").getAsString();
            if (name.endsWith(".json")) name = name.substring(0, name.length() - 5);
            return new Draft(name, data.getAsJsonObject("json"));
        }

        JsonObject document() {
            var data = new JsonObject();
            data.addProperty("filename", id);
            data.add("json", biome);
            return data;
        }

        void validate(HolderLookup.Provider registries) {
            Biome.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), biome).getOrThrow();
            terrain(biome);
        }

        String encode() throws IOException {
            byte[] raw = document().toString().getBytes(StandardCharsets.UTF_8);
            if (raw.length > MAX_JSON) throw new IllegalArgumentException("A definição do bioma é grande demais.");
            var bytes = new ByteArrayOutputStream();
            try (var gzip = new GZIPOutputStream(bytes)) {
                gzip.write(raw);
            }
            String code = PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
            if (code.length() > MAX_CODE) throw new IllegalArgumentException("O código é grande demais para o livro.");
            return code;
        }
    }

    private StudioBiomeStore() {}

    static void requireId(String id) {
        String name = id.startsWith(PROJECT_NAMESPACE + ":") ? id.substring(PROJECT_NAMESPACE.length() + 1) : id;
        if (!name.matches("[a-z0-9_][a-z0-9_.-]{0,63}") || name.contains("..")) {
            throw new IllegalArgumentException("Use um ID de bioma válido, sem caminho.");
        }
    }

    static Draft decode(String input) throws IOException {
        if (input.length() > MAX_CODE + 1024) throw new IllegalArgumentException("Código grande demais.");
        String code = input.replaceAll("\\s+", "");
        if (!code.startsWith(PREFIX) || code.length() > MAX_CODE) throw new IllegalArgumentException("Código do Studio inválido.");
        byte[] compressed = Base64.getUrlDecoder().decode(code.substring(PREFIX.length()));
        try (var gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            byte[] json = gzip.readNBytes(MAX_JSON + 1);
            if (json.length > MAX_JSON) throw new IllegalArgumentException("A definição do bioma é grande demais.");
            return Draft.from(JsonParser.parseString(new String(json, StandardCharsets.UTF_8)).getAsJsonObject());
        }
    }

    private static Path packRoot() {
        return FMLPaths.CONFIGDIR.get().resolve(tpirateswg.MODID).resolve("studio_pack");
    }

    static Path directory() {
        return directory(tpirateswg.MODID);
    }

    static Path directory(String namespace) {
        return packRoot().resolve("data").resolve(namespace).resolve("worldgen").resolve("biome");
    }

    static Map<ResourceLocation, TerrainEdits.Layer> publishedTerrain() {
        var layers = new LinkedHashMap<ResourceLocation, TerrainEdits.Layer>();
        BiomeConfigDocuments.published().forEach((id, biome) -> {
            try {
                var layer = terrain(biome);
                if (!layer.equals(TerrainEdits.Layer.EMPTY)) layers.put(id, layer);
            } catch (RuntimeException ex) {
                LogUtils.getLogger().warn("Could not load the terrain profile of {}", id, ex);
            }
        });
        return layers;
    }

    private static TerrainEdits.Layer terrain(JsonObject biome) {
        var layer = biome.has("pirate_studio_terrain")
                ? TerrainEdits.Layer.CODEC.parse(JsonOps.INSTANCE, biome.get("pirate_studio_terrain")).getOrThrow()
                : TerrainEdits.Layer.EMPTY;
        if (!biome.has("surface_blocks") || layer.surface().isPresent()) return layer;
        var blocks = biome.getAsJsonObject("surface_blocks");
        var palette = new SculptedIsland.Palette(
                surfaceBlock(blocks, "top", Blocks.GRASS_BLOCK.defaultBlockState()),
                surfaceBlock(blocks, "under", Blocks.DIRT.defaultBlockState()),
                surfaceBlock(blocks, "underwater", Blocks.SAND.defaultBlockState()));
        return new TerrainEdits.Layer(layer.style(), layer.paint(), Optional.of(palette), layer.caves());
    }

    private static BlockState surfaceBlock(JsonObject blocks, String name, BlockState fallback) {
        if (!blocks.has(name)) return fallback;
        var id = ResourceLocation.tryParse(blocks.get(name).getAsString());
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
            throw new IllegalArgumentException("Bloco de superfície desconhecido: " + blocks.get(name).getAsString());
        }
        var state = BuiltInRegistries.BLOCK.get(id).defaultBlockState();
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            throw new IllegalArgumentException("Use blocos sólidos na superfície do bioma.");
        }
        return state;
    }

    static void registerPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        try {
            Path root = packRoot();
            Files.createDirectories(directory());
            Path metadata = root.resolve("pack.mcmeta");
            if (!Files.exists(metadata)) {
                atomicWrite(metadata, "{\"pack\":{\"pack_format\":48,\"description\":\"Pirate Studio biomes\"}}");
            }
            var location = new PackLocationInfo("tpirateswg_studio_data", Component.literal("Pirate Studio"),
                    PackSource.BUILT_IN, Optional.empty());
            var pack = Pack.readMetaAndCreate(location, BuiltInPackSource.fromName(info -> new PathPackResources(info, root)),
                    PackType.SERVER_DATA, new PackSelectionConfig(true, Pack.Position.TOP, false));
            if (pack != null) event.addRepositorySource(consumer -> consumer.accept(pack));
        } catch (IOException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Could not open the Pirate Studio data pack", ex);
        }
    }

    static Path publish(Draft draft, HolderLookup.Provider registries) throws IOException {
        draft.validate(registries);
        return publishValidated(draft);
    }

    static Path publishValidated(Draft draft) throws IOException {
        String[] parts = draft.id.split(":", 2);
        Path target = parts.length == 1 ? directory().resolve(parts[0] + ".json")
                : directory(parts[0]).resolve(parts[1] + ".json");
        atomicWrite(target, draft.biome.toString());
        return target;
    }

    static void atomicWrite(Path target, String content) throws IOException {
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), "biome-", ".tmp");
        try {
            Files.writeString(temporary, content);
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
