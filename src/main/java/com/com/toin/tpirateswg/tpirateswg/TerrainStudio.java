package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import com.sun.net.httpserver.HttpExchange;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

final class TerrainStudio {
    private static final int VERSION = 4;
    private static final String ARCHIVED_PRESET_PATH = "data/tpirateswg/studio/grid1000.json";
    private static final int PREVIEW_STEP = TerrainEdits.STEP;
    private static final int MAX_REQUEST = 12_000_000;
    private static final String PRESET_PATH = "data/tpirateswg/worldgen/world_preset/natural_islands.json";
    private static final Gson JSON = new Gson();

    private TerrainStudio() {
    }

    static void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            // Mutation/export requests only come from the embedded Studio page.
            if (!StudioHttpServer.allowsStudioRequest(exchange)) {
                json(exchange, 403, error("Abra o editor pelo endereço local do Studio."));
                return;
            }
            String operation = exchange.getRequestURI().getPath().substring("/api/terrain".length());
            try {
                if ("GET".equals(exchange.getRequestMethod()) && "/catalog".equals(operation)) {
                    json(exchange, 200, catalog());
                    return;
                }
                if (!"POST".equals(exchange.getRequestMethod())) {
                    json(exchange, 405, error("Método inválido."));
                    return;
                }
                if (exchange.getRequestHeaders().getFirst("Content-Type") == null
                        || !exchange.getRequestHeaders().getFirst("Content-Type").startsWith("application/json")) {
                    json(exchange, 415, error("Envie JSON."));
                    return;
                }
                byte[] bytes = exchange.getRequestBody().readNBytes(MAX_REQUEST + 1);
                if (bytes.length > MAX_REQUEST) {
                    json(exchange, 413, error("O arquivo ultrapassa o tamanho permitido."));
                    return;
                }
                JsonObject request = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
                switch (operation) {
                    case "/preview" -> json(exchange, 200, preview(request));
                    case "/template" -> json(exchange, 200, template(id(request.get("biome").getAsString())));
                    case "/load" -> {
                        Path path = draft(projectName(request));
                        if (!Files.isRegularFile(path)) {
                            json(exchange, 404, error("Rascunho não encontrado."));
                        } else {
                            send(exchange, 200, "application/json; charset=utf-8", Files.readAllBytes(path));
                        }
                    }
                    case "/save" -> {
                        validate(request);
                        Path target = draft(projectName(request));
                        Files.createDirectories(target.getParent());
                        Path staged = Files.createTempFile(target.getParent(), "terrain-", ".tmp");
                        try {
                            Files.writeString(staged, JSON.toJson(request));
                            Files.move(staged, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                        } finally {
                            Files.deleteIfExists(staged);
                        }
                        json(exchange, 200, request.get("project"));
                    }
                    case "/export" -> {
                        validate(request);
                        exchange.getResponseHeaders().set("Content-Disposition",
                                "attachment; filename=\"" + projectName(request) + ".zip\"");
                        send(exchange, 200, "application/zip", export(request));
                    }
                    default -> json(exchange, 404, error("Operação desconhecida."));
                }
            } catch (IllegalArgumentException | IllegalStateException | NullPointerException | com.google.gson.JsonParseException ex) {
                json(exchange, 400, error(ex.getMessage() == null ? "Rascunho ou configuração inválida." : ex.getMessage()));
            } catch (IOException ex) {
                LogUtils.getLogger().warn("Terrain Studio request failed", ex);
                json(exchange, 500, error("Falha ao ler ou salvar o arquivo."));
            }
        }
    }

    private static JsonObject catalog() throws IOException {
        var biomeSource = biomeSource(resource(PRESET_PATH));
        var biomes = new TreeSet<String>();
        var lookup = lookup();
        lookup.lookupOrThrow(Registries.BIOME).listElements().forEach(
                entry -> biomes.add(entry.key().location().toString()));
        BiomeConfigDocuments.read(null).keySet().forEach(id -> biomes.add(id.toString()));
        biomeSource.getAsJsonArray("oceans").forEach(id -> biomes.add(id.getAsString()));
        biomeSource.getAsJsonArray("islands").forEach(pool -> pool.getAsJsonArray().forEach(id -> biomes.add(id.getAsString())));
        var regions = BiomeConfigDocuments.regionsUnexplored().keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
        var gone = BiomeConfigDocuments.fromMod(BiomeConfigDocuments.BIOMES_WEVE_GONE).keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
        var caves = BiomeConfigDocuments.fromMod(BiomeConfigDocuments.ALEXS_CAVES).keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
        biomes.addAll(regions);
        biomes.addAll(gone);
        var response = new JsonObject();
        response.add("biomes", JSON.toJsonTree(biomes));
        response.add("regions_unexplored", JSON.toJsonTree(regions));
        response.add("biomes_weve_gone", JSON.toJsonTree(gone));
        response.add("alex_caves", JSON.toJsonTree(caves));
        var projects = new TreeSet<String>();
        Path folder = draft("example").getParent();
        if (Files.isDirectory(folder)) {
            try (var files = Files.list(folder)) {
                files.map(p -> p.getFileName().toString()).filter(name -> name.matches("[a-z0-9_]{1,48}\\.json"))
                        .forEach(name -> projects.add(name.substring(0, name.length() - 5)));
            }
        }
        response.add("drafts", JSON.toJsonTree(projects));
        return response;
    }

    static java.util.Set<ResourceLocation> defaultSurfaceBiomeIds() throws IOException {
        var source = biomeSource(resource(PRESET_PATH));
        var ids = new java.util.HashSet<ResourceLocation>();
        source.getAsJsonArray("islands").forEach(pool -> pool.getAsJsonArray().forEach(biome -> ids.add(id(biome.getAsString()))));
        var preferred = resource("data/tpirateswg/tags/worldgen/biome/preferred_islands.json");
        var installed = BiomeConfigDocuments.fromMod(BiomeConfigDocuments.BIOMES_WEVE_GONE);
        preferred.getAsJsonArray("values").forEach(value -> {
            var key = id(value.getAsJsonObject().get("id").getAsString());
            if (installed.containsKey(key)) ids.add(key);
        });
        return ids;
    }

    static java.util.Set<ResourceLocation> defaultOceanBiomeIds() throws IOException {
        return biomeSource(resource(PRESET_PATH)).getAsJsonArray("oceans").asList().stream()
                .map(entry -> id(entry.getAsString())).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    static HolderLookup.Provider lookup() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) return server.registryAccess();
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            var connected = StudioClientBridge.registryAccess();
            if (connected != null) return connected;
        }
        return VanillaData.LOOKUP;
    }

    private static final class VanillaData {
        private static final HolderLookup.Provider LOOKUP = VanillaRegistries.createLookup();
    }

    private static final class PreviewNoise {
        private static final RegistryAccess LOOKUP = load();

        private static RegistryAccess load() {
            var root = ModList.get().getModFileById(tpirateswg.MODID).getFile().findResource("data").getParent();
            var location = new PackLocationInfo(tpirateswg.MODID, Component.literal("Pirates WorldGen"),
                    PackSource.BUILT_IN, Optional.empty());
            var data = RegistryDataLoader.WORLDGEN_REGISTRIES.stream().filter(registry ->
                    registry.key().equals(Registries.NOISE) || registry.key().equals(Registries.DENSITY_FUNCTION)
                            || registry.key().equals(Registries.NOISE_SETTINGS)).toList();
            try (var packs = new MultiPackResourceManager(PackType.SERVER_DATA,
                    List.of(ServerPacksSource.createVanillaPackSource(), new PathPackResources(location, root)))) {
                return RegistryDataLoader.load(packs, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), data);
            }
        }
    }

    private static JsonObject preview(JsonObject request) throws IOException {
        int cellX = cell(request, "cell_x");
        int cellZ = cell(request, "cell_z");
        long seed = Long.parseLong(request.get("seed").getAsString());
        var terrain = request.has("terrain") ? request.getAsJsonObject("terrain").deepCopy() : new JsonObject();
        var definitions = definitions(request);
        if (request.has("preview_biome")) {
            var islands = terrain.has("islands") ? terrain.getAsJsonArray("islands") : new JsonArray();
            terrain.add("islands", islands);
            JsonObject selected = null;
            for (var entry : islands) {
                var candidate = entry.getAsJsonObject();
                if (cell(candidate, "cell_x") == cellX && cell(candidate, "cell_z") == cellZ) selected = candidate;
            }
            if (selected == null) {
                selected = new JsonObject();
                selected.addProperty("cell_x", cellX);
                selected.addProperty("cell_z", cellZ);
                selected.add("layer", new JsonObject());
                islands.add(selected);
            }
            selected.add("biome", request.get("preview_biome"));
            // Preview a biome profile without applying an overriding style from the selected island.
            selected.add("layer", new JsonObject());
        }

        var edits = TerrainEdits.CODEC.parse(JsonOps.INSTANCE, terrain).getOrThrow();
        boolean legacy = request.has("legacy_base") && request.get("legacy_base").getAsBoolean();
        boolean classic = !legacy && (!request.has("version") || request.get("version").getAsInt() == VERSION);
        var config = biomeSource(resource(classic ? PRESET_PATH : ARCHIVED_PRESET_PATH));
        configure(config, edits, definitions, false);
        var biomes = lookup().lookupOrThrow(Registries.BIOME);
        java.util.function.Function<com.google.gson.JsonElement, Holder<Biome>> holder = entry -> {
            var key = ResourceKey.create(Registries.BIOME, id(entry.getAsString()));
            return biomes.get(key).orElseGet(() -> Holder.Reference.createStandAlone(biomes, key));
        };
        var oceans = config.getAsJsonArray("oceans").asList().stream().map(holder).toList();
        var pools = config.getAsJsonArray("islands").asList().stream()
                .map(pool -> pool.getAsJsonArray().asList().stream().map(holder).toList()).toList();
        var studio = config.getAsJsonArray("studio_biomes").asList().stream().map(holder).toList();
        var preferred = config.has("preferred_islands") ? biomes.get(net.minecraft.tags.TagKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "preferred_islands"))) : java.util.Optional.<net.minecraft.core.HolderSet.Named<Biome>>empty();
        var source = new NaturalBiomeSource(oceans, pools, List.of(), edits, studio, !legacy, classic,
                preferred.map(set -> (net.minecraft.core.HolderSet<Biome>) set));
        source.initialize(seed);
        var key = legacy ? NoiseGeneratorSettings.OVERWORLD : NaturalNoise.COASTAL_SETTINGS;
        var settings = PreviewNoise.LOOKUP.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(key);
        var random = RandomState.create(NaturalNoise.settings(settings.value(), source, true).value(),
                PreviewNoise.LOOKUP.lookupOrThrow(Registries.NOISE), seed);
        var sample = NaturalNoise.preview(source, random);
        var response = new JsonObject();
        var neighbors = new JsonArray();
        int mapRadius = classic ? 3 : 2;
        for (int z = -mapRadius; z <= mapRadius; z++) {
            for (int x = -mapRadius; x <= mapRadius; x++) {
                var entry = new JsonObject();
                entry.addProperty("x", cellX + x);
                entry.addProperty("z", cellZ + z);
                entry.addProperty("island", source.layout().cell(cellX + x, cellZ + z).occupied());
                neighbors.add(entry);
            }
        }
        response.add("cells", neighbors);
        response.addProperty("step", PREVIEW_STEP);
        var island = source.layout().cell(cellX, cellZ);
        var biome = source.islandBiome(island).unwrapKey().orElseThrow();
        response.addProperty("biome", biome.location().toString());
        var procedural = source.proceduralBiome(island);
        response.addProperty("procedural_biome", procedural.unwrapKey().orElseThrow().location().toString());
        int half = NaturalIslands.CELL_SIZE / 2;
        int originX = classic ? island.x() - half : cellX * NaturalIslands.CELL_SIZE;
        int originZ = classic ? island.z() - half : cellZ * NaturalIslands.CELL_SIZE;
        response.addProperty("center_x", island.x() - originX);
        response.addProperty("center_z", island.z() - originZ);
        response.addProperty("origin_x", originX);
        response.addProperty("origin_z", originZ);
        response.addProperty("island", island.occupied());
        response.addProperty("map_width", mapRadius * 2 + 1);
        var heights = new JsonArray();
        for (int z = 0; z <= NaturalIslands.CELL_SIZE; z += PREVIEW_STEP) {
            for (int x = 0; x <= NaturalIslands.CELL_SIZE; x += PREVIEW_STEP) {
                heights.add(sample.applyAsInt(originX + x, originZ + z));
            }
        }
        response.add("heights", heights);
        return response;
    }

    private static JsonObject template(ResourceLocation id) throws IOException {
        String path = "data/" + id.getNamespace() + "/worldgen/biome/" + id.getPath() + ".json";
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            var current = server.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                    "worldgen/biome/" + id.getPath() + ".json"));
            if (current.isPresent()) {
                try (var reader = current.get().openAsReader()) {
                    return JsonParser.parseReader(reader).getAsJsonObject();
                }
            }
        }
        var definitions = id.getNamespace().equals(tpirateswg.MODID) || id.getNamespace().equals(StudioBiomeStore.PROJECT_NAMESPACE)
                ? BiomeConfigDocuments.read(null) : BiomeConfigDocuments.fromMod(id.getNamespace());
        if (definitions.containsKey(id)) return definitions.get(id);
        return resource(path);
    }

    private static JsonObject resource(String path) throws IOException {
        try (InputStream in = TerrainStudio.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) throw new IllegalArgumentException("Recurso não encontrado: " + path);
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static void validate(JsonObject request) throws IOException {
        int version = request.get("version").getAsInt();
        if (version != 3 && version != VERSION) throw new IllegalArgumentException("Versão de rascunho desconhecida.");
        projectName(request);
        cell(request, "cell_x");
        cell(request, "cell_z");
        Long.parseLong(request.get("seed").getAsString());
        var edits = TerrainEdits.CODEC.parse(JsonOps.INSTANCE, request.get("terrain")).getOrThrow();
        var definitions = definitions(request);
        var ops = RegistryOps.create(JsonOps.INSTANCE, lookup());
        for (var entry : definitions.entrySet()) {
            var key = id(entry.getKey());
            if (!"tpirateswg_studio".equals(key.getNamespace())) {
                throw new IllegalArgumentException("Novos biomas usam o namespace tpirateswg_studio.");
            }
            Biome.DIRECT_CODEC.parse(ops, entry.getValue()).getOrThrow();
        }
        for (var entry : edits.biomeLayers().values()) entry.surface().ifPresent(palette -> {
            for (var block : List.of(palette.top(), palette.under(), palette.underwater())) {
                if (block.isAir() || !block.getFluidState().isEmpty()) {
                    throw new IllegalArgumentException("Use blocos sólidos na superfície do bioma.");
                }
            }
        });
        if (version == VERSION && edits.cells().stream().anyMatch(
                entry -> !IslandMath.getCachedIslandData(entry.x(), entry.z()).isValid)) {
            throw new IllegalArgumentException("As edições de ilha precisam usar uma célula ocupada.");
        }
        configure(biomeSource(projectPreset(request)), edits, definitions, true);
    }

    private static JsonObject definitions(JsonObject project) {
        return project.has("biome_definitions") ? project.getAsJsonObject("biome_definitions") : new JsonObject();
    }

    private static JsonObject biomeSource(JsonObject preset) {
        return preset.getAsJsonObject("dimensions").getAsJsonObject("minecraft:overworld")
                .getAsJsonObject("generator").getAsJsonObject("biome_source");
    }

    private static void configure(JsonObject source, TerrainEdits edits, JsonObject definitions, boolean validate) throws IOException {
        var biomeRegistry = lookup().lookupOrThrow(Registries.BIOME);
        var ids = new TreeSet<ResourceLocation>();
        edits.cells().forEach(cell -> cell.biome().ifPresent(ids::add));
        ids.addAll(edits.biomeLayers().keySet());
        if (ids.size() > 128 || definitions.size() > 128) throw new IllegalArgumentException("O limite é de 128 biomas.");
        var pools = source.getAsJsonArray("islands");
        var poolIds = new java.util.HashSet<ResourceLocation>();
        pools.forEach(pool -> pool.getAsJsonArray().forEach(biome -> poolIds.add(id(biome.getAsString()))));
        for (var biome : ids) {
            var layer = edits.biome(biome);
            if (poolIds.contains(biome)) continue;
            var registered = biomeRegistry.get(ResourceKey.create(Registries.BIOME, biome));
            var definition = definitions.getAsJsonObject(biome.toString());
            if (definition == null && registered.isEmpty()) {
                if (validate || layer.style().isPresent() || layer.paint().isPresent()) definition = template(biome);
            }
            if (layer.style().isPresent() || layer.paint().isPresent()) {
                float temperature = definition == null ? registered.orElseThrow().value().getBaseTemperature()
                        : definition.get("temperature").getAsFloat();
                int climate = temperature < .15f ? 0 : temperature < .45f ? 1 : temperature < .8f ? 2
                        : temperature < 1.25f ? 3 : 4;
                var pool = pools.get(climate).getAsJsonArray();
                if (pool.size() == 128) throw new IllegalArgumentException("O grupo climático atingiu 128 biomas.");
                pool.add(biome.toString());
            }
        }
        var studio = new JsonArray();
        var caveIds = new TreeSet<ResourceLocation>();
        java.util.stream.Stream.concat(edits.biomeLayers().values().stream(), edits.cells().stream().map(TerrainEdits.Cell::layer))
                .flatMap(layer -> layer.caves().stream()).flatMap(rule -> rule.biome().stream()).forEach(caveIds::add);
        for (var cave : caveIds) {
            if (!BiomeConfigDocuments.ALEXS_CAVES.equals(cave.getNamespace())
                    || validate && biomeRegistry.get(ResourceKey.create(Registries.BIOME, cave)).isEmpty()) {
                throw new IllegalArgumentException("Bioma de caverna indisponível: " + cave);
            }
        }
        ids.addAll(caveIds);
        if (ids.size() > 128) throw new IllegalArgumentException("O limite é de 128 biomas.");
        ids.forEach(biome -> studio.add(biome.toString()));
        source.add("studio_biomes", studio);
    }

    private static JsonObject projectPreset(JsonObject draft) throws IOException {
        return resource(draft.get("version").getAsInt() == VERSION ? PRESET_PATH : ARCHIVED_PRESET_PATH);
    }

    private static byte[] export(JsonObject draft) throws IOException {
        var preset = projectPreset(draft);
        var terrain = TerrainEdits.CODEC.parse(JsonOps.INSTANCE, draft.get("terrain")).getOrThrow();
        var definitions = definitions(draft);
        var source = biomeSource(preset);
        configure(source, terrain, definitions, true);
        source.add("terrain", TerrainEdits.CODEC.encodeStart(JsonOps.INSTANCE, terrain).getOrThrow());

        var data = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(data)) {
            var meta = new JsonObject();
            var pack = new JsonObject();
            pack.addProperty("pack_format", 48);
            pack.addProperty("description", "Piratas — " + projectName(draft) + " (Studio v" + draft.get("version").getAsInt() + ")");
            meta.add("pack", pack);
            entry(zip, "pack.mcmeta", JSON.toJson(meta));
            entry(zip, PRESET_PATH, JSON.toJson(preset));
            for (var definition : definitions.entrySet()) {
                var biome = id(definition.getKey());
                entry(zip, "data/" + biome.getNamespace() + "/worldgen/biome/" + biome.getPath() + ".json",
                        JSON.toJson(definition.getValue()));
            }
        }
        return data.toByteArray();
    }

    private static void entry(ZipOutputStream zip, String path, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(path));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static int cell(JsonObject request, String name) {
        int value = Integer.parseInt(request.get(name).getAsString());
        if (Math.abs((long) value) > SculptedIsland.CELL_LIMIT) throw new IllegalArgumentException("Célula fora do mapa.");
        return value;
    }

    private static ResourceLocation id(String value) {
        var id = ResourceLocation.tryParse(value);
        if (id == null || value.contains("..")) throw new IllegalArgumentException("Identificador inválido: " + value);
        return id;
    }

    private static String projectName(JsonObject request) {
        String name = request.get("project").getAsString();
        if (!name.matches("[a-z0-9_]{1,48}")) throw new IllegalArgumentException("Use letras minúsculas, números e _ no nome.");
        return name;
    }

    private static Path draft(String name) {
        return FMLPaths.GAMEDIR.get().resolve("studio/drafts").resolve(name + ".json");
    }

    private static JsonObject error(String message) {
        var error = new JsonObject();
        error.addProperty("error", message);
        return error;
    }

    private static void json(HttpExchange exchange, int status, com.google.gson.JsonElement content) throws IOException {
        send(exchange, status, "application/json; charset=utf-8", JSON.toJson(content).getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] data) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, data.length);
        exchange.getResponseBody().write(data);
    }
}
