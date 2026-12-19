package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Executors;

public class StudioHttpServer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int DEFAULT_PORT = 25599;
    private static volatile int port = DEFAULT_PORT;

    private static HttpServer server;
    private static volatile boolean isRunning;

    public static synchronized void startServer() {
        if (isRunning) return;

        try {
            try {
                server = HttpServer.create(new InetSocketAddress("localhost", DEFAULT_PORT), 0);
            } catch (java.net.BindException ex) {
                server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            }
            port = server.getAddress().getPort();
            server.setExecutor(Executors.newCachedThreadPool());

            // API Endpoints
            server.createContext("/api/status", new StatusHandler());
            server.createContext("/api/terrain", TerrainStudio::handle);
            server.createContext("/api/navigation/chart", exchange -> navigationChart(exchange, false));
            server.createContext("/api/navigation/detail", exchange -> navigationChart(exchange, true));
            server.createContext("/api/registry/all", new RegistryHandler());
            server.createContext("/api/biomes", new BiomesHandler());
            server.createContext("/api/biome", new SingleBiomeHandler());
            server.createContext("/api/save", new SaveBiomeHandler());
            server.createContext("/api/studio/code", exchange -> transfer(exchange, false));
            server.createContext("/api/studio/import", exchange -> transfer(exchange, true));
            server.createContext("/api/structures", new StructuresHandler());
            server.createContext("/api/structures/raw", new RawStructuresHandler());
            server.createContext("/api/structures/vanilla", new VanillaStructuresHandler());
            server.createContext("/api/structures/modded", new ModdedStructuresHandler());
            server.createContext("/api/structures/upload", new UploadStructureHandler());
            server.createContext("/api/structures/parse", new ParseStructureHandler());
            server.createContext("/api/structures/pools/detail", new PoolDetailHandler());
            server.createContext("/api/texture/block", new BlockTextureHandler());
            server.createContext("/api/texture/mob", new MobSkinHandler());
            server.createContext("/api/model/block", exchange -> model(exchange, false));
            server.createContext("/api/model/entity", exchange -> model(exchange, true));
            server.createContext("/api/model/tree", StudioHttpServer::treeModel);
            server.createContext("/api/model/texture", StudioHttpServer::modelTexture);
            server.createContext("/api/village/apply", new VillageApplyHandler());

            // Static files (studio/...)
            server.createContext("/", new StaticFileHandler());

            server.start();
            isRunning = true;
            LOGGER.info("[PiratesWG] Studio Web Server running at {}", url());
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Failed to start Studio Web Server", e);
        }
    }

    public static synchronized void stopServer() {
        if (server != null && isRunning) {
            server.stop(0);
            isRunning = false;
            LOGGER.info("[PiratesWG] Studio Web Server stopped.");
        }
    }

    public static String url() {
        return "http://localhost:" + port;
    }

    static boolean allowsStudioRequest(HttpExchange exchange) {
        String host = exchange.getRequestHeaders().getFirst("Host");
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        String ipv4 = "127.0.0.1:" + port;
        String localhost = "localhost:" + port;
        return (localhost.equalsIgnoreCase(host) || ipv4.equalsIgnoreCase(host))
                && (origin == null || origin.equals(url()) || origin.equals("http://" + ipv4));
    }

    public static boolean isRunning() {
        return isRunning;
    }

    private static void navigationChart(HttpExchange exchange, boolean detail) throws IOException {
        try (exchange) {
            if (!allowsStudioRequest(exchange) || !"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 403, "{}");
                return;
            }
            var game = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            if (game == null || !(game.overworld().getChunkSource().getGenerator() instanceof NaturalChunkGenerator natural)) {
                sendJsonResponse(exchange, 409, "{\"error\":\"Abra um mundo de Ilhas Naturais para carregar a carta.\"}");
                return;
            }
            try {
                var world = game.overworld();
                var data = detail ? NavigationChart.detail(world, natural, Integer.parseInt(query(exchange, "x")),
                        Integer.parseInt(query(exchange, "z"))) : NavigationChart.overview(world, natural);
                sendJsonResponse(exchange, 200, GSON.toJson(data));
            } catch (IllegalArgumentException error) {
                var data = new JsonObject();
                data.addProperty("error", error.getMessage());
                sendJsonResponse(exchange, 400, GSON.toJson(data));
            }
        }
    }

    private static String query(HttpExchange exchange, String parameter) {
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null) return "";
        for (String part : query.split("&")) {
            if (part.startsWith(parameter + "=")) {
                return URLDecoder.decode(part.substring(parameter.length() + 1), StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private static void model(HttpExchange exchange, boolean entity) throws IOException {
        try (exchange) {
            if (!allowsStudioRequest(exchange) || !"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 403, "{}");
                return;
            }
            try {
                if (!net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
                    throw new IllegalStateException("Abra o Studio pelo cliente para carregar os modelos do Minecraft.");
                }
                String input = query(exchange, entity ? "id" : "state");
                if (input.isBlank() || input.length() > 512) throw new IllegalArgumentException("Modelo inválido.");
                var result = StudioClientModels.render(() -> entity
                        ? StudioClientModels.entity(ResourceLocation.parse(input)) : StudioClientModels.block(input));
                sendJsonResponse(exchange, 200, GSON.toJson(result));
            } catch (Exception error) {
                var failure = new JsonObject();
                Throwable cause = error instanceof java.util.concurrent.ExecutionException ? error.getCause() : error;
                failure.addProperty("error", cause.getMessage() == null ? "Modelo indisponível." : cause.getMessage());
                sendJsonResponse(exchange, 404, GSON.toJson(failure));
            }
        }
    }

    private static void modelTexture(HttpExchange exchange) throws IOException {
        try (exchange) {
            var id = ResourceLocation.tryParse(query(exchange, "id"));
            if (!allowsStudioRequest(exchange) || id == null || id.getPath().contains("..")
                    || !id.getPath().startsWith("textures/") || !id.getPath().endsWith(".png")) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            byte[] data = net.neoforged.fml.loading.FMLEnvironment.dist.isClient() ? StudioClientModels.asset(id) : null;
            if (data == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            exchange.getResponseHeaders().set("Content-Type", "image/png");
            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
        }
    }

    private static void treeModel(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!allowsStudioRequest(exchange) || !"GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 403, "{}");
                return;
            }
            var response = new JsonObject();
            try {
                var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
                var id = ResourceLocation.tryParse(query(exchange, "id"));
                if (server == null || id == null) throw new IllegalArgumentException("Abra um mundo para carregar árvores do jogo.");
                response = server.submit(() -> StudioTreePreview.tree(server.overworld(), id))
                        .get(12, java.util.concurrent.TimeUnit.SECONDS);
                sendJsonResponse(exchange, 200, GSON.toJson(response));
            } catch (Exception error) {
                Throwable cause = error instanceof java.util.concurrent.ExecutionException ? error.getCause() : error;
                response.addProperty("error", cause.getMessage() == null ? "Árvore indisponível." : cause.getMessage());
                sendJsonResponse(exchange, 404, GSON.toJson(response));
            }
        }
    }

    // ====================================================================
    // HANDLERS
    // ====================================================================

    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }
            JsonObject obj = new JsonObject();
            obj.addProperty("status", "online");
            obj.addProperty("modId", tpirateswg.MODID);
            obj.addProperty("modVersion", "1.0.0");
            obj.addProperty("mcVersion", "1.21.1");
            obj.addProperty("timestamp", System.currentTimeMillis());
            sendJsonResponse(exchange, 200, GSON.toJson(obj));
        }
    }

    /**
     * Extracts ALL registered entity types, blocks, particles, and sounds from Minecraft & all loaded mods!
     */
    private static class RegistryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            JsonObject root = new JsonObject();

            // 1. All Entities / Mobs
            JsonArray mobs = new JsonArray();
            BuiltInRegistries.ENTITY_TYPE.keySet().forEach(key -> mobs.add(key.toString()));
            root.add("mobs", mobs);

            // 2. All Blocks
            JsonArray blocks = new JsonArray();
            BuiltInRegistries.BLOCK.keySet().forEach(key -> blocks.add(key.toString()));
            root.add("blocks", blocks);

            // 3. Dominant Block Colors for ALL blocks (Vanilla + Modded)
            JsonObject blockColors = extractBlockColors();
            root.add("blockColors", blockColors);

            // 4. All Particles
            JsonArray particles = new JsonArray();
            BuiltInRegistries.PARTICLE_TYPE.keySet().forEach(key -> particles.add(key.toString()));
            root.add("particles", particles);

            // 5. All Sound Events
            JsonArray sounds = new JsonArray();
            BuiltInRegistries.SOUND_EVENT.keySet().forEach(key -> sounds.add(key.toString()));
            root.add("sounds", sounds);

            sendJsonResponse(exchange, 200, GSON.toJson(root));
        }
    }

    private static class BlockColorsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }
            JsonObject colors = extractBlockColors();
            sendJsonResponse(exchange, 200, GSON.toJson(colors));
        }
    }

    public static JsonObject extractBlockColors() {
        JsonObject map = new JsonObject();
        BuiltInRegistries.BLOCK.entrySet().forEach(entry -> {
            String key = entry.getKey().location().toString();
            net.minecraft.world.level.block.Block block = entry.getValue();
            int col = 0;
            try {
                net.minecraft.world.level.material.MapColor mapColor = block.defaultBlockState().getMapColor(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
                if (mapColor != null && mapColor.col != 0) {
                    col = mapColor.col;
                }
            } catch (Exception ignored) {
            }

            if (col == 0) {
                col = getKeywordColor(key);
            }

            String hex = String.format("#%06X", (0xFFFFFF & col));
            map.addProperty(key, hex);
        });
        return map;
    }

    public static int getKeywordColor(String name) {
        String n = name.toLowerCase();
        if (n.contains("slime")) return 0x76FF03;
        if (n.contains("wool") || n.contains("sail") || n.contains("white") || n.contains("bone")) return 0xE9ECEF;
        if (n.contains("brass") || n.contains("gold") || n.contains("butter")) return 0xD9A036;
        if (n.contains("zinc") || n.contains("iron") || n.contains("steel") || n.contains("chain")) return 0x92A6A8;
        if (n.contains("copper")) return 0xE0734D;
        if (n.contains("diamond") || n.contains("prismarine")) return 0x4DEDB8;
        if (n.contains("emerald")) return 0x17DD62;
        if (n.contains("redstone") || n.contains("ruby") || n.contains("crimson") || n.contains("lava") || n.contains("fire")) return 0xDD2D2D;
        if (n.contains("lapis") || n.contains("sapphire") || n.contains("water") || n.contains("ocean") || n.contains("ice")) return 0x3F76E4;
        if (n.contains("amethyst") || n.contains("purpur") || n.contains("shulker")) return 0x9B59B6;
        if (n.contains("obsidian") || n.contains("netherite") || n.contains("black") || n.contains("coal") || n.contains("basalt")) return 0x222222;
        if (n.contains("leaf") || n.contains("leaves") || n.contains("grass") || n.contains("moss") || n.contains("vine") || n.contains("foliage")) return 0x59C93C;
        if (n.contains("log") || n.contains("stem") || n.contains("wood") || n.contains("bark")) return 0x5A3D28;
        if (n.contains("plank")) return 0x8B5A2B;
        if (n.contains("sand")) return 0xDEC179;
        if (n.contains("deepslate") || n.contains("tuff") || n.contains("bedrock")) return 0x444444;
        if (n.contains("stone") || n.contains("andesite") || n.contains("cobble")) return 0x777777;
        if (n.contains("diorite") || n.contains("quartz")) return 0xCCCCCC;
        if (n.contains("granite") || n.contains("terracotta") || n.contains("brick")) return 0x9A6C58;
        if (n.contains("coral") || n.contains("sponge") || n.contains("pink")) return 0xFF6B81;
        if (n.contains("glow") || n.contains("lantern") || n.contains("sea_lantern")) return 0x7BED9F;
        if (n.contains("glass")) return 0xCCE5FF;

        int hash = Math.abs(name.hashCode());
        int r = (hash & 0xFF) * 140 / 255 + 60;
        int g = ((hash >> 8) & 0xFF) * 140 / 255 + 60;
        int b = ((hash >> 16) & 0xFF) * 140 / 255 + 60;
        return (r << 16) | (g << 8) | b;
    }

    /**
     * Scans and returns all biome files present in the mod's source data directory!
     */
    private static class BiomesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            var generator = server == null ? null : server.overworld().getChunkSource().getGenerator();
            java.util.Set<ResourceLocation> surface, ocean, caves;
            if (generator instanceof NaturalChunkGenerator natural) {
                surface = natural.naturalBiomes().surfaceBiomeIds();
                ocean = natural.naturalBiomes().oceanBiomeIds();
                caves = natural.naturalBiomes().caveBiomeIds();
            } else if (generator != null && generator.getBiomeSource() instanceof PiratesBiomeSource legacy) {
                surface = legacy.surfaceBiomeIds();
                ocean = legacy.oceanBiomeIds();
                caves = java.util.Set.of();
            } else if (generator == null) {
                surface = TerrainStudio.defaultSurfaceBiomeIds();
                ocean = TerrainStudio.defaultOceanBiomeIds();
                caves = java.util.Set.of();
            } else {
                surface = java.util.Set.of();
                ocean = java.util.Set.of();
                caves = java.util.Set.of();
            }

            JsonArray list = new JsonArray();
            var all = new java.util.LinkedHashMap<ResourceLocation, JsonObject>();
            all.putAll(BiomeConfigDocuments.fromMod(BiomeConfigDocuments.BIOMES_WEVE_GONE));
            all.putAll(BiomeConfigDocuments.read(resolveModBiomeDir()));
            all.putAll(BiomeConfigDocuments.regionsUnexplored());
            all.putAll(BiomeConfigDocuments.fromMod(BiomeConfigDocuments.ALEXS_CAVES));
            all.forEach((id, data) -> {
                boolean readOnly = !tpirateswg.MODID.equals(id.getNamespace())
                        && !StudioBiomeStore.PROJECT_NAMESPACE.equals(id.getNamespace());
                var entry = biomeEntry(id, data, readOnly);
                entry.addProperty("island", surface.contains(id));
                entry.addProperty("ocean", ocean.contains(id));
                entry.addProperty("cave", caves.contains(id));
                entry.addProperty("source", id.getNamespace());
                list.add(entry);
            });

            sendJsonResponse(exchange, 200, GSON.toJson(list));
        }
    }

    private static JsonObject biomeEntry(ResourceLocation id, JsonObject data, boolean readOnly) {
        var item = new JsonObject();
        item.addProperty("id", tpirateswg.MODID.equals(id.getNamespace()) ? id.getPath() : id.toString());
        item.addProperty("filename", id.getPath() + ".json");
        item.addProperty("readOnly", readOnly);
        item.add("data", data);
        return item;
    }

    private static class SingleBiomeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String name = "forestnew";
            if (query != null && query.contains("name=")) {
                for (String param : query.split("&")) {
                    if (param.startsWith("name=")) {
                        name = URLDecoder.decode(param.substring(5), StandardCharsets.UTF_8);
                    }
                }
            }

            if (name.endsWith(".json")) name = name.substring(0, name.length() - 5);
            var id = name.contains(":") ? ResourceLocation.tryParse(name) : ResourceLocation.tryBuild(tpirateswg.MODID, name);
            JsonObject data = id == null ? null : (id.getNamespace().equals(tpirateswg.MODID)
                    || id.getNamespace().equals(StudioBiomeStore.PROJECT_NAMESPACE)
                    ? BiomeConfigDocuments.read(resolveModBiomeDir()) : BiomeConfigDocuments.fromMod(id.getNamespace())).get(id);
            if (data == null) {
                var error = new JsonObject();
                error.addProperty("error", "Biome file not found: " + name);
                sendJsonResponse(exchange, 404, GSON.toJson(error));
            } else {
                sendJsonResponse(exchange, 200, GSON.toJson(data));
            }
        }
    }

    /**
     * Publishes a biome definition in the profile data pack.
     */
    private static class SaveBiomeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try (exchange) {
                if (!checkStudioPost(exchange)) return;
                try {
                    var draft = StudioBiomeStore.Draft.from(readStudioRequest(exchange));
                    sendStudioResult(exchange, publishLocal(draft, draft.encode()));
                } catch (Exception ex) {
                    studioFailure(exchange, ex);
                }
            }
        }
    }

    private static void transfer(HttpExchange exchange, boolean importing) throws IOException {
        try (exchange) {
            if (!checkStudioPost(exchange)) return;
            try {
                var request = readStudioRequest(exchange);
                if (!importing) {
                    if (!hasStudioClient()) {
                        sendStudioResult(exchange, new StudioTransfers.Result(0, false,
                                "Entre no Minecraft com o Studio e abra a página a partir do cliente."));
                        return;
                    }
                    String code = StudioBiomeStore.Draft.from(request).encode();
                    sendStudioResult(exchange, StudioClientBridge.send(StudioTransfers.BOOK, code).get());
                    return;
                }

                var draft = StudioBiomeStore.decode(request.get("code").getAsString());
                String code = draft.encode();
                if (request.has("publish_server") && request.get("publish_server").getAsBoolean()) {
                    if (!hasStudioClient()) {
                        sendStudioResult(exchange, new StudioTransfers.Result(0, false, "Conecte-se ao servidor para publicar o bioma."));
                        return;
                    }
                    sendStudioResult(exchange, StudioClientBridge.send(StudioTransfers.PUBLISH, code).get());
                } else {
                    sendStudioResult(exchange, publishLocal(draft, code));
                }
            } catch (Exception ex) {
                studioFailure(exchange, ex);
            }
        }
    }

    private static boolean hasStudioClient() {
        return net.neoforged.fml.loading.FMLEnvironment.dist.isClient() && StudioClientBridge.hasConnection();
    }

    private static StudioTransfers.Result publishLocal(StudioBiomeStore.Draft draft, String code) throws Exception {
        if (hasStudioClient() && net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() == null) {
            var validated = StudioClientBridge.send(StudioTransfers.VALIDATE, code).get();
            if (!validated.ok()) return validated;
            StudioBiomeStore.publishValidated(draft);
        } else {
            StudioBiomeStore.publish(draft, TerrainStudio.lookup());
        }
        return new StudioTransfers.Result(0, true,
                "Bioma " + draft.id() + " salvo no perfil. Reabra o mundo para carregar a definição.");
    }

    private static boolean checkStudioPost(HttpExchange exchange) throws IOException {
        if (!allowsStudioRequest(exchange)) {
            sendJsonResponse(exchange, 403, "{\"error\":\"Abra o Studio pelo cliente local.\"}");
            return false;
        }
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendJsonResponse(exchange, 405, "{\"error\":\"Método inválido.\"}");
            return false;
        }
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.startsWith("application/json")) {
            sendJsonResponse(exchange, 415, "{\"error\":\"Envie JSON.\"}");
            return false;
        }
        return true;
    }

    private static JsonObject readStudioRequest(HttpExchange exchange) throws IOException {
        byte[] content = exchange.getRequestBody().readNBytes(StudioBiomeStore.MAX_JSON + 1);
        if (content.length > StudioBiomeStore.MAX_JSON) throw new IllegalArgumentException("O rascunho é grande demais.");
        return JsonParser.parseString(new String(content, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static void sendStudioResult(HttpExchange exchange, StudioTransfers.Result result) throws IOException {
        var response = new JsonObject();
        response.addProperty("success", result.ok());
        response.addProperty(result.ok() ? "message" : "error", result.message());
        sendJsonResponse(exchange, result.ok() ? 200 : 400, GSON.toJson(response));
    }

    private static void studioFailure(HttpExchange exchange, Exception exception) throws IOException {
        if (exception instanceof InterruptedException) Thread.currentThread().interrupt();
        if (exception instanceof IOException) LOGGER.warn("Could not write the Studio biome", exception);
        sendStudioResult(exchange, new StudioTransfers.Result(0, false,
                exception instanceof java.util.concurrent.ExecutionException
                        ? "O Minecraft não confirmou a operação. Confira a conexão."
                        : exception.getMessage() == null ? "Definição de bioma inválida." : exception.getMessage()));
    }

    private static class VillageApplyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!checkStudioPost(exchange)) return;
            try {
                JsonObject request = readStudioRequest(exchange);
                String id = request.get("biomeId").getAsString();
                if (id.startsWith("tpirateswg:")) id = id.substring("tpirateswg:".length());
                if (id.endsWith(".json")) id = id.substring(0, id.length() - 5);
                var key = id.contains(":") ? ResourceLocation.tryParse(id) : ResourceLocation.tryBuild(tpirateswg.MODID, id);
                var biome = BiomeConfigDocuments.read(resolveModBiomeDir()).get(key);
                if (biome == null) {
                    sendStudioResult(exchange, new StudioTransfers.Result(0, false, "Salve o bioma antes de aplicar a vila."));
                    return;
                }
                JsonObject config = request.getAsJsonObject("config");
                if (config == null) throw new IllegalArgumentException("Configuração da vila ausente.");
                var updated = new JsonArray();
                if (biome.has("structures") && biome.get("structures").isJsonArray()) {
                    for (var item : biome.getAsJsonArray("structures")) {
                        if (item.isJsonObject() && item.getAsJsonObject().has("_type")
                                && "village_config".equals(item.getAsJsonObject().get("_type").getAsString())) continue;
                        updated.add(item);
                    }
                }
                updated.add(config);
                biome.add("structures", updated);
                var draft = new StudioBiomeStore.Draft(id, biome);
                var result = publishLocal(draft, draft.encode());
                if (result.ok()) CustomBiomeStructureSpawner.reloadStructures();
                sendStudioResult(exchange, result);
            } catch (Exception ex) {
                studioFailure(exchange, ex);
            }
        }
    }

    private static class StructuresHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            JsonArray array = new JsonArray();
            Set<String> visitedNames = new HashSet<>();

            List<File> searchDirs = new ArrayList<>();
            // 1. Mod structures folder
            File modStructDir = resolveModStructuresDir();
            if (modStructDir.exists()) searchDirs.add(modStructDir);

            // 2. run/schematics
            File schematicsDir = new File(FMLPaths.GAMEDIR.get().toFile(), "schematics");
            if (schematicsDir.exists()) searchDirs.add(schematicsDir);

            for (File baseDir : searchDirs) {
                scanStructuresRecursive(baseDir, baseDir, array, visitedNames);
            }

            // If empty, add default starter templates
            if (array.size() == 0) {
                JsonObject defaultShip = new JsonObject();
                defaultShip.addProperty("name", "pirate_ship_sable.nbt");
                defaultShip.addProperty("type", "nbt");
                defaultShip.addProperty("category", "ship");
                defaultShip.addProperty("size", 10240);
                defaultShip.addProperty("isBuiltIn", true);
                array.add(defaultShip);

                JsonObject defaultTree = new JsonObject();
                defaultTree.addProperty("name", "tropical_palm_tree.nbt");
                defaultTree.addProperty("type", "nbt");
                defaultTree.addProperty("category", "tree");
                defaultTree.addProperty("size", 4096);
                defaultTree.addProperty("isBuiltIn", true);
                array.add(defaultTree);
            }

            sendJsonResponse(exchange, 200, GSON.toJson(array));
        }

        private void scanStructuresRecursive(File root, File current, JsonArray array, Set<String> visited) {
            File[] files = current.listFiles();
            if (files == null) return;

            for (File f : files) {
                if (f.isDirectory()) {
                    scanStructuresRecursive(root, f, array, visited);
                } else {
                    String name = f.getName().toLowerCase();
                    if (name.endsWith(".nbt") || name.endsWith(".litematic") || name.endsWith(".schem") || name.endsWith(".schematic")) {
                        String relPath = root.toPath().relativize(f.toPath()).toString().replace("\\", "/");
                        if (!visited.contains(relPath)) {
                            visited.add(relPath);
                            JsonObject obj = new JsonObject();
                            obj.addProperty("name", f.getName());
                            obj.addProperty("relPath", relPath);
                            obj.addProperty("absPath", f.getAbsolutePath());
                            obj.addProperty("type", name.endsWith(".litematic") ? "litematica" : "nbt");
                            obj.addProperty("category", (name.contains("tree") || relPath.contains("tree")) ? "tree" : ((name.contains("ship") || name.contains("boat")) ? "ship" : "structure"));
                            obj.addProperty("size", f.length());
                            array.add(obj);
                        }
                    }
                }
            }
        }
    }

    /**
     * Uploads .nbt or .litematic files directly to src/main/resources/data/tpirateswg/structures/
     */
    private static class UploadStructureHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject req = JsonParser.parseString(body).getAsJsonObject();

                String filename = req.get("filename").getAsString();
                boolean isTree = req.has("isTree") && req.get("isTree").getAsBoolean();
                String base64Data = req.get("base64").getAsString();

                // Clean base64 header if present
                if (base64Data.contains(",")) {
                    base64Data = base64Data.substring(base64Data.indexOf(",") + 1);
                }

                byte[] fileBytes = Base64.getDecoder().decode(base64Data);

                File structDir = resolveModStructuresDir();
                if (isTree) {
                    structDir = new File(structDir, "trees");
                }
                if (!structDir.exists()) structDir.mkdirs();

                File targetFile = new File(structDir, filename);
                Files.write(targetFile.toPath(), fileBytes);

                JsonObject resp = new JsonObject();
                resp.addProperty("success", true);
                resp.addProperty("filename", filename);
                resp.addProperty("savedPath", targetFile.getAbsolutePath());
                resp.addProperty("isTree", isTree);
                resp.addProperty("message", "Uploaded " + filename + " successfully!");

                sendJsonResponse(exchange, 200, GSON.toJson(resp));
                LOGGER.info("[PiratesWG] Structure file uploaded to {}", targetFile.getAbsolutePath());
            } catch (Exception e) {
                LOGGER.error("[PiratesWG] Failed to upload structure file", e);
                sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    /**
     * Parses an .nbt structure file into 3D voxel palette and blocks for Three.js rendering!
     */
    private static class ParseStructureHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            String query = exchange.getRequestURI().getQuery();
            String name = "";
            if (query != null && query.contains("name=")) {
                for (String param : query.split("&")) {
                    if (param.startsWith("name=")) {
                        name = URLDecoder.decode(param.substring(5), StandardCharsets.UTF_8);
                    }
                }
            }
            if (name.isBlank() || name.contains("..") || name.startsWith("/") || name.indexOf('\\') >= 0) {
                sendJsonResponse(exchange, 400, "{\"error\":\"Identificador de estrutura inválido.\"}");
                return;
            }

            File structFile = findStructureFile(name);
            var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            var resource = ResourceLocation.tryParse(name.endsWith(".nbt") ? name.substring(0, name.length() - 4) : name);
            var template = server == null || resource == null || resource.getPath().contains("..")
                    ? java.util.Optional.<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate>empty()
                    : server.getStructureManager().get(resource);
            if (structFile == null && template.isEmpty() && server != null && resource != null
                    && server.registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(resource)) {
                try {
                    var assembled = server.submit(() -> StudioStructurePreview.assemble(server.overworld(), resource))
                            .get(15, java.util.concurrent.TimeUnit.SECONDS);
                    sendJsonResponse(exchange, 200, GSON.toJson(assembled));
                } catch (Exception error) {
                    var failure = new JsonObject();
                    var cause = error.getCause() == null ? error : error.getCause();
                    failure.addProperty("error", cause.getMessage() == null ? "Montagem indisponível." : cause.getMessage());
                    sendJsonResponse(exchange, 422, GSON.toJson(failure));
                }
                return;
            }
            if ((structFile == null || !structFile.exists()) && template.isEmpty()) {
                JsonObject err = new JsonObject();
                err.addProperty("error", "Structure file not found: " + name);
                sendJsonResponse(exchange, 404, GSON.toJson(err));
                return;
            }

            try {
                CompoundTag tag;
                if (template.isPresent()) {
                    tag = template.get().save(new CompoundTag());
                } else {
                    try {
                        tag = NbtIo.readCompressed(structFile.toPath(), NbtAccounter.create(32L << 20));
                    } catch (Exception e) {
                        tag = NbtIo.read(structFile.toPath());
                    }
                }

                JsonObject result = new JsonObject();
                result.addProperty("name", name);

                // Size
                JsonArray sizeArr = new JsonArray();
                if (tag.contains("size")) {
                    ListTag sizeTag = tag.getList("size", Tag.TAG_INT);
                    for (int i = 0; i < sizeTag.size(); i++) {
                        sizeArr.add(sizeTag.getInt(i));
                    }
                } else {
                    sizeArr.add(16); sizeArr.add(16); sizeArr.add(16);
                }
                result.add("size", sizeArr);

                // Palette
                JsonArray paletteArr = new JsonArray();
                if (tag.contains("palette") || tag.contains("palettes")) {
                    ListTag palTag = tag.contains("palette") ? tag.getList("palette", Tag.TAG_COMPOUND)
                            : tag.getList("palettes", Tag.TAG_LIST).getList(0);
                    for (int i = 0; i < palTag.size(); i++) {
                        CompoundTag blockTag = palTag.getCompound(i);
                        String state = blockTag.getString("Name");
                        var properties = blockTag.getCompound("Properties");
                        if (!properties.isEmpty()) {
                            state += properties.getAllKeys().stream().sorted()
                                    .map(key -> key + "=" + properties.getString(key))
                                    .collect(java.util.stream.Collectors.joining(",", "[", "]"));
                        }
                        paletteArr.add(state);
                    }
                }
                result.add("palette", paletteArr);

                // Blocks
                JsonArray blocksArr = new JsonArray();
                if (tag.contains("blocks")) {
                    ListTag blocksTag = tag.getList("blocks", Tag.TAG_COMPOUND);
                    int maxBlocks = Math.min(blocksTag.size(), 120_000);
                    result.addProperty("truncated", maxBlocks < blocksTag.size());
                    for (int i = 0; i < maxBlocks; i++) {
                        CompoundTag b = blocksTag.getCompound(i);
                        JsonObject bObj = new JsonObject();
                        bObj.addProperty("state", b.getInt("state"));

                        ListTag posTag = b.getList("pos", Tag.TAG_INT);
                        JsonArray posArr = new JsonArray();
                        for (int j = 0; j < posTag.size(); j++) {
                            posArr.add(posTag.getInt(j));
                        }
                        bObj.add("pos", posArr);
                        blocksArr.add(bObj);
                    }
                }
                result.add("blocks", blocksArr);

                sendJsonResponse(exchange, 200, GSON.toJson(result));
            } catch (Exception e) {
                LOGGER.error("[PiratesWG] Failed to parse NBT structure " + name, e);
                JsonObject err = new JsonObject();
                err.addProperty("error", "Error parsing NBT: " + e.getMessage());
                sendJsonResponse(exchange, 500, GSON.toJson(err));
            }
        }

        private File findStructureFile(String name) {
            File base = resolveModStructuresDir();
            File f = new File(base, name);
            if (f.exists()) return f;

            File treeF = new File(new File(base, "trees"), name);
            if (treeF.exists()) return treeF;

            File schematicsDir = new File(FMLPaths.GAMEDIR.get().toFile(), "schematics");
            File schF = new File(schematicsDir, name);
            if (schF.exists()) return schF;

            return null;
        }
    }

    /**
     * Serves static HTML/CSS/JS files from the studio/ folder.
     */
    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path == null || path.equals("/") || path.isEmpty()) {
                path = "/index.html";
            }

            if (!path.matches("/[a-zA-Z0-9_.-]+") || path.contains("..")) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            String name = path.substring(1);
            byte[] data = null;
            File generated = FMLPaths.GAMEDIR.get().resolve("studio/game_entities.js").toFile();
            if (name.equals("game_entities.js") && generated.isFile()) {
                data = Files.readAllBytes(generated.toPath());
            }
            if (data == null) {
                try (InputStream resource = StudioHttpServer.class.getResourceAsStream("/studio/" + name)) {
                    if (resource != null) data = resource.readAllBytes();
                }
            }
            if (data == null) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            exchange.getResponseHeaders().set("Content-Type", getMimeType(name));
            exchange.sendResponseHeaders(200, data.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }
        }

        private String getMimeType(String name) {
            if (name.endsWith(".html")) return "text/html; charset=UTF-8";
            if (name.endsWith(".css")) return "text/css; charset=UTF-8";
            if (name.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (name.endsWith(".json")) return "application/json; charset=UTF-8";
            if (name.endsWith(".png")) return "image/png";
            if (name.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }
    }

    /**
     * Groups ALL registered template pools and structures from the live Minecraft registry by namespace (mod).
     * Endpoint: /api/structures/pools/detail
     * Returns: { "minecraft": { "namespace": "minecraft", "displayName": "...", "live": true, "pools": [...], "structures": [...] }, ... }
     * Falls back to a built-in modpack catalog when the game world is not loaded.
     */
    private static class PoolDetailHandler implements HttpHandler {
        private static final String[][] KNOWN_MODS = {
            {"minecraft",               "Vanilla Minecraft",                    "village/plains/town_centers/plains_fountain_01","bastion_remnant","ancient_city/city_center/city_center_1","trail_ruins","trial_chambers/entrance"},
            {"alexscaves",              "Alex's Caves",                         "licowitch_tower","gingerbread_town","abyssal_ruins","cake_cave","soda_bottle","toxic_ruins"},
            {"cataclysm",               "L_Ender's Cataclysm",                  "sunken_city","ancient_factory","burning_arena","soul_black_smith","frosted_citadel","cursed_pyramid"},
            {"dungeons_arise",          "When Dungeons Arise",                  "illager_corsair","illager_galley","undead_pirate_ship","heavenly_challenger","foundry","plague_asylum","bandit_tower"},
            {"nova_structures",         "Dungeons and Taverns",                 "tavern","dungeon","stray_fort","ruined_keep","swamp_outpost"},
            {"betteroceanmonuments",    "YUNG's Better Ocean Monuments",        "ocean_monument/center","ocean_monument/wing_east","ocean_monument/wing_west","ocean_monument/top"},
            {"skyvillages",             "Sky Villages",                         "sky_village/center","sky_village/house","sky_village/bridge"},
            {"aquamirae",               "Aquamirae",                            "shelter","ice_maze","deep_outpost"},
            {"moogs_voyager_structures","Moog's Voyager Structures",            "voyager_ship","ocean_outpost","sea_tower"},
            {"moogs_soaring_structures","Moog's Soaring Structures",            "floating_island","sky_temple","cloud_fortress"},
            {"betterunderwaterruins",   "Hopo's Better Underwater Ruins",       "ruin_cluster","sunken_arch","drowned_stronghold"},
            {"takesapillage",           "It Takes a Pillage",                   "bastille","siege_engine","encampment","raider_ship"},
            {"nordic_structures",       "Nordic Structures",                    "longhouse","watchtower","viking_village_center","nordic_house"},
            {"rpgstructures",           "RPG Structures \u2013 Mage Guild",    "mage_tower","guild_hall","library","alchemist_hut"},
            {"illagerinvasion",         "Illager Invasion",                     "illusioner_tower","illager_fortress","labyrinth_entrance"},
            {"quark",                   "Quark",                                "underground_shrine","pirate_shipwreck","ancient_ruin"},
            {"sunken_spires",           "Sunken Spires",                        "spire_monument","coral_tower"},
            {"tpirateswg",              "PiratesWorldGen (Toin)",               "gingerbread_town","pirate_outpost"}
        };

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            JsonObject byNamespace = new JsonObject();

            try {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.level != null) {
                    // --- LIVE registry mode: group by namespace ---
                    Map<String, List<String>> poolsByNs = new java.util.TreeMap<>();
                    Map<String, List<String>> structsByNs = new java.util.TreeMap<>();

                    var poolReg = mc.level.registryAccess().registry(Registries.TEMPLATE_POOL);
                    if (poolReg.isPresent()) {
                        for (ResourceLocation loc : poolReg.get().keySet()) {
                            poolsByNs.computeIfAbsent(loc.getNamespace(), k -> new ArrayList<>()).add(loc.toString());
                        }
                    }
                    var structReg = mc.level.registryAccess().registry(Registries.STRUCTURE);
                    if (structReg.isPresent()) {
                        for (ResourceLocation loc : structReg.get().keySet()) {
                            structsByNs.computeIfAbsent(loc.getNamespace(), k -> new ArrayList<>()).add(loc.toString());
                        }
                    }

                    Set<String> allNs = new java.util.TreeSet<>();
                    allNs.addAll(poolsByNs.keySet());
                    allNs.addAll(structsByNs.keySet());

                    for (String ns : allNs) {
                        JsonObject nsObj = new JsonObject();
                        nsObj.addProperty("namespace", ns);
                        nsObj.addProperty("displayName", ns);
                        nsObj.addProperty("live", true);
                        JsonArray pools = new JsonArray();
                        for (String p : poolsByNs.getOrDefault(ns, Collections.emptyList())) pools.add(p);
                        nsObj.add("pools", pools);
                        JsonArray structs = new JsonArray();
                        for (String s : structsByNs.getOrDefault(ns, Collections.emptyList())) structs.add(s);
                        nsObj.add("structures", structs);
                        byNamespace.add(ns, nsObj);
                    }
                } else {
                    buildOfflineCatalog(byNamespace);
                }
            } catch (Exception e) {
                LOGGER.warn("[PiratesWG] PoolDetailHandler error: {}", e.getMessage());
                buildOfflineCatalog(byNamespace);
            }

            sendJsonResponse(exchange, 200, GSON.toJson(byNamespace));
        }

        private void buildOfflineCatalog(JsonObject out) {
            for (String[] row : KNOWN_MODS) {
                String ns = row[0];
                JsonObject nsObj = new JsonObject();
                nsObj.addProperty("namespace", ns);
                nsObj.addProperty("displayName", row[1]);
                nsObj.addProperty("live", false);
                JsonArray pools = new JsonArray();
                JsonArray structs = new JsonArray();
                for (int i = 2; i < row.length; i++) {
                    pools.add(ns + ":" + row[i]);
                    structs.add(ns + ":" + row[i]);
                }
                nsObj.add("pools", pools);
                nsObj.add("structures", structs);
                out.add(ns, nsObj);
            }
        }
    }

    private static class VanillaStructuresHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            JsonArray arr = new JsonArray();
            String[][] vanilla = {
                {"minecraft:village_plains", "Village (Plains)", "village"},
                {"minecraft:village_desert", "Village (Desert)", "village"},
                {"minecraft:village_savanna", "Village (Savanna)", "village"},
                {"minecraft:village_snowy", "Village (Snowy)", "village"},
                {"minecraft:village_taiga", "Village (Taiga)", "village"},
                {"minecraft:pillager_outpost", "Pillager Outpost", "outpost"},
                {"minecraft:shipwreck", "Shipwreck (Sunken)", "ship"},
                {"minecraft:shipwreck_beached", "Shipwreck (Beached Beach)", "ship"},
                {"minecraft:monument", "Ocean Monument", "monument"},
                {"minecraft:mansion", "Woodland Mansion", "mansion"},
                {"minecraft:ancient_city", "Ancient City", "ruins"},
                {"minecraft:trail_ruins", "Trail Ruins", "ruins"},
                {"minecraft:desert_pyramid", "Desert Pyramid", "temple"},
                {"minecraft:jungle_pyramid", "Jungle Pyramid", "temple"},
                {"minecraft:swamp_hut", "Witch Swamp Hut", "outpost"},
                {"minecraft:igloo", "Igloo", "village"},
                {"minecraft:mineshaft", "Mineshaft", "underground"},
                {"minecraft:mineshaft_mesa", "Badlands Mineshaft", "underground"},
                {"minecraft:buried_treasure", "Buried Treasure Chest", "treasure"},
                {"minecraft:ruined_portal_ocean", "Ruined Portal (Ocean)", "ruins"},
                {"minecraft:ruined_portal_mountain", "Ruined Portal (Mountain)", "ruins"}
            };

            for (String[] v : vanilla) {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", v[0]);
                obj.addProperty("name", v[1]);
                obj.addProperty("category", v[2]);
                arr.add(obj);
            }

            sendJsonResponse(exchange, 200, GSON.toJson(arr));
        }
    }

    /**
     * Dumps ALL registered structures and template pools from the live Minecraft registry.
     * Endpoint: /api/structures/raw
     * Returns: {"structures":[...], "templatePools":[...], "count":N}
     */
    private static class RawStructuresHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            JsonObject result = new JsonObject();
            JsonArray structures = new JsonArray();
            JsonArray pools = new JsonArray();
            int totalCount = 0;

            try {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.level != null) {
                    // Collect all registered structures
                    var structReg = mc.level.registryAccess().registry(Registries.STRUCTURE);
                    if (structReg.isPresent()) {
                        for (ResourceLocation loc : structReg.get().keySet()) {
                            structures.add(loc.toString());
                            totalCount++;
                        }
                    }
                    // Collect all registered template pools
                    var poolReg = mc.level.registryAccess().registry(Registries.TEMPLATE_POOL);
                    if (poolReg.isPresent()) {
                        for (ResourceLocation loc : poolReg.get().keySet()) {
                            pools.add(loc.toString());
                            totalCount++;
                        }
                    }
                } else {
                    // Fallback: BuiltInRegistries
                    result.addProperty("note", "World not loaded — showing built-in types only");
                    for (ResourceLocation loc : BuiltInRegistries.STRUCTURE_TYPE.keySet()) {
                        structures.add(loc.toString());
                        totalCount++;
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("[PiratesWG] RawStructuresHandler error: {}", e.getMessage());
                result.addProperty("error", e.getMessage());
            }

            result.add("structures", structures);
            result.add("templatePools", pools);
            result.addProperty("count", totalCount);
            sendJsonResponse(exchange, 200, GSON.toJson(result));
        }
    }

    private static class ModdedStructuresHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, "{}");
                return;
            }

            JsonArray arr = new JsonArray();
            Set<String> visited = new HashSet<>();

            // 1. Dynamic query from Minecraft's live world registry (automatically discovers ALL structures from any mod)
            try {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.level != null) {
                    var regOpt = mc.level.registryAccess().registry(Registries.STRUCTURE);
                    if (regOpt.isPresent()) {
                        for (ResourceLocation loc : regOpt.get().keySet()) {
                            if (!loc.getNamespace().equals("minecraft")) {
                                JsonObject obj = new JsonObject();
                                obj.addProperty("id", loc.toString());
                                obj.addProperty("name", formatStructureName(loc.getPath()) + " (" + loc.getNamespace() + ")");
                                obj.addProperty("mod", loc.getNamespace());
                                arr.add(obj);
                                visited.add(loc.toString());
                            }
                        }
                    }
                }
            } catch (Exception ignored) {}

            // 2. BuiltIn structure types scan
            try {
                for (ResourceLocation loc : BuiltInRegistries.STRUCTURE_TYPE.keySet()) {
                    if (!loc.getNamespace().equals("minecraft") && !visited.contains(loc.toString())) {
                        JsonObject obj = new JsonObject();
                        obj.addProperty("id", loc.toString());
                        obj.addProperty("name", formatStructureName(loc.getPath()) + " (" + loc.getNamespace() + ")");
                        obj.addProperty("mod", loc.getNamespace());
                        arr.add(obj);
                        visited.add(loc.toString());
                    }
                }
            } catch (Exception ignored) {}

            String[][] knownModded = {
                {"alexscaves:cake_cave", "Cake Cave (Alex's Caves)", "alexscaves"},
                {"alexscaves:donut_arch", "Donut Arch (Alex's Caves)", "alexscaves"},
                {"alexscaves:gingerbread_town", "Gingerbread Town (Alex's Caves)", "alexscaves"},
                {"alexscaves:licowitch_tower", "Licowitch Tower (Alex's Caves)", "alexscaves"},
                {"alexscaves:soda_bottle", "Soda Bottle (Alex's Caves)", "alexscaves"},
                {"alexscaves:abyssal_ruins", "Abyssal Ruins (Alex's Caves)", "alexscaves"},
                {"alexscaves:toxic_ruins", "Toxic Ruins (Alex's Caves)", "alexscaves"},
                {"alexscaves:forlorn_canyon", "Forlorn Canyon (Alex's Caves)", "alexscaves"},
                {"cataclysm:sunken_city", "Sunken City (Cataclysm)", "cataclysm"},
                {"cataclysm:ancient_factory", "Ancient Factory (Cataclysm)", "cataclysm"},
                {"cataclysm:burning_arena", "Burning Arena (Cataclysm)", "cataclysm"},
                {"cataclysm:soul_black_smith", "Soul Blacksmith (Cataclysm)", "cataclysm"},
                {"cataclysm:frosted_citadel", "Frosted Citadel (Cataclysm)", "cataclysm"},
                {"dungeons_arise:illager_corsair", "Illager Corsair (Dungeons Arise)", "dungeons_arise"},
                {"dungeons_arise:illager_galley", "Illager Galley (Dungeons Arise)", "dungeons_arise"},
                {"dungeons_arise:undead_pirate_ship", "Undead Pirate Ship (Dungeons Arise)", "dungeons_arise"},
                {"dungeons_arise:heavenly_challenger", "Heavenly Challenger (Dungeons Arise)", "dungeons_arise"},
                {"dungeons_arise:foundry", "Foundry (Dungeons Arise)", "dungeons_arise"},
                {"t_and_t:village_ocean", "Ocean Village (Towns & Towers)", "t_and_t"},
                {"t_and_t:outpost_ocean", "Ocean Outpost (Towns & Towers)", "t_and_t"},
                {"takesapillage:bastille", "Bastille (It Takes a Pillage)", "takesapillage"},
                {"takesapillage:siege_engine", "Siege Engine (It Takes a Pillage)", "takesapillage"},
                {"betteroceanmonuments:ocean_monument", "Better Ocean Monument (YUNG's)", "betteroceanmonuments"},
                {"illagerinvasion:illusioner_tower", "Illusioner Tower (Illager Invasion)", "illagerinvasion"},
                {"mvs:voyager_ship", "Voyager Ship (Moog's Structures)", "mvs"},
                {"mss:floating_island", "Floating Island (Moog's Soaring)", "mss"},
                {"unseaworthy:sunken_galleon", "Sunken Galleon (Unseaworthy)", "unseaworthy"},
                {"tpirateswg:pirate_ship_sable", "Pirate Galleon (Create/Sable)", "tpirateswg"},
                {"tpirateswg:pirate_outpost", "Pirate Outpost (Toin Pirates)", "tpirateswg"},
                {"tpirateswg:gingerbread_town", "Gingerbread Town (PiratesWG)", "tpirateswg"}
            };

            for (String[] km : knownModded) {
                if (!visited.contains(km[0])) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("id", km[0]);
                    obj.addProperty("name", km[1]);
                    obj.addProperty("mod", km[2]);
                    arr.add(obj);
                    visited.add(km[0]);
                }
            }

            sendJsonResponse(exchange, 200, GSON.toJson(arr));
        }

        private String formatStructureName(String raw) {
            String[] parts = raw.split("_");
            StringBuilder sb = new StringBuilder();
            for (String p : parts) {
                if (!p.isEmpty()) {
                    sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
                }
            }
            return sb.toString().trim();
        }
    }

    /**
     * Reads a file from the classpath (works for vanilla assets in the mod dev environment and jars).
     * @param entryPath path to the asset, e.g. "assets/minecraft/textures/block/stone.png"
     * @return raw bytes of the file, or null if not found
     */
    private static byte[] readFromMinecraftJar(String entryPath) {
        try (InputStream is = StudioHttpServer.class.getResourceAsStream("/" + entryPath)) {
            if (is != null) {
                return is.readAllBytes();
            }
        } catch (Exception e) {
            // fallback below
        }
        return null;
    }

    /**
     * Maps a block ID to the list of candidate texture paths inside the JAR to try in order.
     * Supports: vanilla blocks, modded blocks (namespace/textures/block/), and common aliases.
     */
    private static List<String> getBlockTexturePaths(String blockId) {
        List<String> paths = new ArrayList<>();
        String namespace = "minecraft";
        String name = blockId;
        if (blockId.contains(":")) {
            String[] parts = blockId.split(":", 2);
            namespace = parts[0];
            name = parts[1];
        }

        // 1. Direct match
        paths.add("assets/" + namespace + "/textures/block/" + name + ".png");

        // 2. Common aliases (grass_block top, log top, etc.)
        if (name.endsWith("_log") || name.endsWith("_wood")) {
            paths.add("assets/" + namespace + "/textures/block/" + name + "_top.png");
        }
        if (name.equals("grass_block")) {
            paths.add("assets/minecraft/textures/block/grass_block_top.png");
        }
        if (name.endsWith("_leaves")) {
            // leaves use same name but sometimes have overlay
            paths.add("assets/" + namespace + "/textures/block/" + name.replace("_leaves", "") + "_leaves.png");
        }
        if (name.equals("water") || name.equals("flowing_water")) {
            paths.add("assets/minecraft/textures/block/water_still.png");
        }
        if (name.equals("lava") || name.equals("flowing_lava")) {
            paths.add("assets/minecraft/textures/block/lava_still.png");
        }

        // 3. Stripped/planks aliases
        if (name.startsWith("stripped_")) {
            paths.add("assets/" + namespace + "/textures/block/" + name + "_top.png");
        }

        // 4. Fallback: try minecraft namespace if modded fails
        if (!namespace.equals("minecraft")) {
            paths.add("assets/minecraft/textures/block/" + name + ".png");
            paths.add("assets/minecraft/textures/block/stone.png"); // ultimate fallback
        }

        return paths;
    }

    /**
     * Maps a mob/entity ID to candidate entity skin texture paths in the Minecraft resources JAR.
     */
    private static List<String> getMobSkinPaths(String entityId) {
        List<String> paths = new ArrayList<>();
        String name = entityId;
        if (entityId.contains(":")) name = entityId.split(":", 2)[1];

        // Direct path
        paths.add("assets/minecraft/textures/entity/" + name + ".png");
        paths.add("assets/minecraft/textures/entity/" + name + "/" + name + ".png");

        // Special mappings for common mobs
        switch (name) {
            case "zombie": case "drowned":
                paths.add("assets/minecraft/textures/entity/zombie/zombie.png");
                if (name.equals("drowned")) paths.add("assets/minecraft/textures/entity/zombie/drowned.png");
                break;
            case "skeleton": case "stray": case "wither_skeleton":
                paths.add("assets/minecraft/textures/entity/skeleton/skeleton.png");
                if (!name.equals("skeleton")) paths.add("assets/minecraft/textures/entity/skeleton/" + name + ".png");
                break;
            case "creeper": paths.add("assets/minecraft/textures/entity/creeper/creeper.png"); break;
            case "spider": paths.add("assets/minecraft/textures/entity/spider/spider.png"); break;
            case "cave_spider": paths.add("assets/minecraft/textures/entity/spider/cave_spider.png"); break;
            case "enderman": paths.add("assets/minecraft/textures/entity/enderman/enderman.png"); break;
            case "blaze": paths.add("assets/minecraft/textures/entity/blaze.png"); break;
            case "witch": paths.add("assets/minecraft/textures/entity/witch.png"); break;
            case "ghast": paths.add("assets/minecraft/textures/entity/ghast/ghast.png"); break;
            case "pig": paths.add("assets/minecraft/textures/entity/pig/pig.png"); break;
            case "cow": paths.add("assets/minecraft/textures/entity/cow/cow.png"); break;
            case "sheep": paths.add("assets/minecraft/textures/entity/sheep/sheep.png"); break;
            case "chicken": paths.add("assets/minecraft/textures/entity/chicken.png"); break;
            case "wolf": paths.add("assets/minecraft/textures/entity/wolf/wolf.png"); break;
            case "cat": paths.add("assets/minecraft/textures/entity/cat/tabby.png"); break;
            case "horse": paths.add("assets/minecraft/textures/entity/horse/horse_white.png"); break;
            case "parrot": paths.add("assets/minecraft/textures/entity/parrot/parrot_red_blue.png"); break;
            case "dolphin": paths.add("assets/minecraft/textures/entity/dolphin.png"); break;
            case "squid": paths.add("assets/minecraft/textures/entity/squid/squid.png"); break;
            case "glow_squid": paths.add("assets/minecraft/textures/entity/squid/glow_squid.png"); break;
            case "turtle": paths.add("assets/minecraft/textures/entity/turtle/big_sea_turtle.png"); break;
            case "axolotl": paths.add("assets/minecraft/textures/entity/axolotl/axolotl_lucy.png"); break;
            case "frog": paths.add("assets/minecraft/textures/entity/frog/temperate_frog.png"); break;
            case "allay": paths.add("assets/minecraft/textures/entity/allay/allay.png"); break;
            case "iron_golem": paths.add("assets/minecraft/textures/entity/iron_golem/iron_golem.png"); break;
            case "phantom": paths.add("assets/minecraft/textures/entity/phantom.png"); break;
            case "bat": paths.add("assets/minecraft/textures/entity/bat.png"); break;
            case "slime": paths.add("assets/minecraft/textures/entity/slime/slime.png"); break;
            case "tropical_fish": paths.add("assets/minecraft/textures/entity/fish/tropical_a.png"); break;
            case "cod": paths.add("assets/minecraft/textures/entity/fish/cod.png"); break;
            case "salmon": paths.add("assets/minecraft/textures/entity/fish/salmon.png"); break;
            case "pufferfish": paths.add("assets/minecraft/textures/entity/fish/pufferfish.png"); break;
        }

        // Final fallback: zombie skin for humanoids
        paths.add("assets/minecraft/textures/entity/zombie/zombie.png");
        paths.add("assets/minecraft/textures/entity/pig/pig.png");
        return paths;
    }

    /**
     * Generates a fallback colored SVG when the PNG texture is not available.
     */
    private static byte[] generateColorSvg(String id) {
        int color = getKeywordColor(id);
        String hex = String.format("#%06X", (0xFFFFFF & color));
        String shortName = id.contains(":") ? id.substring(id.indexOf(":") + 1) : id;
        String svg = "<svg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 64 64'>" +
                "<rect width='64' height='64' fill='" + hex + "' rx='2'/>" +
                "<rect x='1' y='1' width='62' height='62' fill='none' stroke='rgba(255,255,255,0.20)' stroke-width='1.5'/>" +
                "<rect x='1' y='32' width='62' height='31' fill='rgba(0,0,0,0.18)'/>" +
                "<text x='32' y='38' font-family='monospace' font-size='7' font-weight='bold' fill='rgba(255,255,255,0.85)' text-anchor='middle'>" + shortName + "</text>" +
                "</svg>";
        return svg.getBytes(StandardCharsets.UTF_8);
    }

    private static class BlockTextureHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Cache-Control", "public, max-age=86400");

            String query = exchange.getRequestURI().getQuery();
            String id = "minecraft:stone";
            if (query != null) {
                for (String param : query.split("&")) {
                    if (param.startsWith("id=")) {
                        id = URLDecoder.decode(param.substring(3), StandardCharsets.UTF_8);
                    }
                }
            }

            // Try real PNG textures from Minecraft resources JAR
            for (String path : getBlockTexturePaths(id)) {
                byte[] png = readFromMinecraftJar(path);
                if (png != null) {
                    exchange.getResponseHeaders().set("Content-Type", "image/png");
                    exchange.sendResponseHeaders(200, png.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(png);
                    }
                    return;
                }
            }

            // Fallback: color SVG
            byte[] svg = generateColorSvg(id);
            exchange.getResponseHeaders().set("Content-Type", "image/svg+xml; charset=UTF-8");
            exchange.sendResponseHeaders(200, svg.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(svg);
            }
        }
    }

    /**
     * Serves entity/mob skin textures from the Minecraft resources JAR.
     * Endpoint: /api/texture/mob?id=minecraft:zombie
     */
    private static class MobSkinHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Cache-Control", "public, max-age=86400");

            String query = exchange.getRequestURI().getQuery();
            String id = "minecraft:zombie";
            if (query != null) {
                for (String param : query.split("&")) {
                    if (param.startsWith("id=")) {
                        id = URLDecoder.decode(param.substring(3), StandardCharsets.UTF_8);
                    }
                }
            }

            // Try real PNG mob skin
            for (String path : getMobSkinPaths(id)) {
                byte[] png = readFromMinecraftJar(path);
                if (png != null) {
                    exchange.getResponseHeaders().set("Content-Type", "image/png");
                    exchange.sendResponseHeaders(200, png.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(png);
                    }
                    return;
                }
            }

            // Fallback SVG for mob
            byte[] svg = generateColorSvg(id);
            exchange.getResponseHeaders().set("Content-Type", "image/svg+xml; charset=UTF-8");
            exchange.sendResponseHeaders(200, svg.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(svg);
            }
        }
    }

    // ====================================================================
    // PATH RESOLVERS
    // ====================================================================
    private static File resolveModBiomeDir() {
        File srcBiome = new File("src/main/resources/data/tpirateswg/worldgen/biome");
        if (srcBiome.exists()) return srcBiome;

        File runParent = FMLPaths.GAMEDIR.get().toFile().getParentFile();
        File candidate = new File(runParent, "src/main/resources/data/tpirateswg/worldgen/biome");
        if (candidate.exists()) return candidate;

        return StudioBiomeStore.directory().toFile();
    }

    private static File resolveModStructuresDir() {
        File srcStruct = new File("src/main/resources/data/tpirateswg/structures");
        if (!srcStruct.exists()) srcStruct.mkdirs();
        return srcStruct;
    }

}
