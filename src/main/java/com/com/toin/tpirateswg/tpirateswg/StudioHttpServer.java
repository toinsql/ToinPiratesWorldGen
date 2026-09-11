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
    public static final int PORT = 25599;

    private static HttpServer server;
    private static boolean isRunning = false;

    public static synchronized void startServer() {
        if (isRunning) return;

        try {
            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.setExecutor(Executors.newCachedThreadPool());

            // API Endpoints
            server.createContext("/api/status", new StatusHandler());
            server.createContext("/api/registry/all", new RegistryHandler());
            server.createContext("/api/biomes", new BiomesHandler());
            server.createContext("/api/biome", new SingleBiomeHandler());
            server.createContext("/api/save", new SaveBiomeHandler());
            server.createContext("/api/structures", new StructuresHandler());
            server.createContext("/api/structures/raw", new RawStructuresHandler());
            server.createContext("/api/structures/vanilla", new VanillaStructuresHandler());
            server.createContext("/api/structures/modded", new ModdedStructuresHandler());
            server.createContext("/api/structures/upload", new UploadStructureHandler());
            server.createContext("/api/structures/parse", new ParseStructureHandler());
            server.createContext("/api/texture/block", new BlockTextureHandler());
            server.createContext("/api/texture/mob", new MobSkinHandler());

            // Static files (studio/...)
            server.createContext("/", new StaticFileHandler());

            server.start();
            isRunning = true;
            LOGGER.info("[PiratesWG] Studio Web Server running at http://localhost:{}", PORT);
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Failed to start Studio Web Server on port " + PORT, e);
        }
    }

    public static synchronized void stopServer() {
        if (server != null && isRunning) {
            server.stop(0);
            isRunning = false;
            LOGGER.info("[PiratesWG] Studio Web Server stopped.");
        }
    }

    public static boolean isRunning() {
        return isRunning;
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

            JsonArray list = new JsonArray();
            File biomeDir = resolveModBiomeDir();

            if (biomeDir != null && biomeDir.exists() && biomeDir.isDirectory()) {
                File[] files = biomeDir.listFiles((dir, name) -> name.endsWith(".json"));
                if (files != null) {
                    for (File f : files) {
                        try {
                            String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                            JsonObject json = JsonParser.parseString(content).getAsJsonObject();
                            JsonObject item = new JsonObject();
                            item.addProperty("id", f.getName().replace(".json", ""));
                            item.addProperty("filename", f.getName());
                            item.addProperty("path", f.getAbsolutePath());
                            item.add("data", json);
                            list.add(item);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            sendJsonResponse(exchange, 200, GSON.toJson(list));
        }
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

            if (!name.endsWith(".json")) name = name + ".json";

            File biomeDir = resolveModBiomeDir();
            File targetFile = new File(biomeDir, name);

            if (targetFile.exists()) {
                String content = Files.readString(targetFile.toPath(), StandardCharsets.UTF_8);
                sendJsonResponse(exchange, 200, content);
            } else {
                JsonObject err = new JsonObject();
                err.addProperty("error", "Biome file not found: " + name);
                sendJsonResponse(exchange, 404, GSON.toJson(err));
            }
        }
    }

    /**
     * Saves a biome JSON directly into the mod's source data directory!
     */
    private static class SaveBiomeHandler implements HttpHandler {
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
                if (!filename.endsWith(".json")) filename = filename + ".json";

                JsonObject biomeData = req.getAsJsonObject("json");

                File biomeDir = resolveModBiomeDir();
                if (biomeDir != null) {
                    if (!biomeDir.exists()) biomeDir.mkdirs();
                    File dest = new File(biomeDir, filename);
                    Files.writeString(dest.toPath(), GSON.toJson(biomeData), StandardCharsets.UTF_8);
                    BiomeDimensionSyncHelper.syncOverworldDimension();
                    CustomBiomeSurfaceHelper.reloadSurfaces();
                    CustomBiomeStructureSpawner.reloadStructures();
                    CustomBiomeOreSpawner.forceReload();
                    CustomBiomeOreSpawner.reloadOres();
                    IslandMath.IslandShapeRegistry.reload();

                    JsonObject resp = new JsonObject();
                    resp.addProperty("success", true);
                    resp.addProperty("savedPath", dest.getAbsolutePath());
                    resp.addProperty("message", "Successfully saved to " + dest.getName());
                    sendJsonResponse(exchange, 200, GSON.toJson(resp));
                    LOGGER.info("[PiratesWG] Biome saved directly to {}", dest.getAbsolutePath());
                    return;
                }

                sendJsonResponse(exchange, 500, "{\"error\":\"Could not resolve mod biome directory\"}");
            } catch (Exception e) {
                LOGGER.error("[PiratesWG] Error saving biome", e);
                sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    /**
     * Lists structure files in mod data, Minecraft structures, and run/schematics/!
     */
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

            File structFile = findStructureFile(name);
            if (structFile == null || !structFile.exists()) {
                JsonObject err = new JsonObject();
                err.addProperty("error", "Structure file not found: " + name);
                sendJsonResponse(exchange, 404, GSON.toJson(err));
                return;
            }

            try {
                CompoundTag tag;
                try {
                    tag = NbtIo.readCompressed(structFile.toPath(), NbtAccounter.unlimitedHeap());
                } catch (Exception e) {
                    tag = NbtIo.read(structFile.toPath());
                }

                JsonObject result = new JsonObject();
                result.addProperty("name", structFile.getName());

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
                if (tag.contains("palette")) {
                    ListTag palTag = tag.getList("palette", Tag.TAG_COMPOUND);
                    for (int i = 0; i < palTag.size(); i++) {
                        CompoundTag blockTag = palTag.getCompound(i);
                        paletteArr.add(blockTag.getString("Name"));
                    }
                }
                result.add("palette", paletteArr);

                // Blocks
                JsonArray blocksArr = new JsonArray();
                if (tag.contains("blocks")) {
                    ListTag blocksTag = tag.getList("blocks", Tag.TAG_COMPOUND);
                    int maxBlocks = Math.min(blocksTag.size(), 8000); // safety cap for web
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

            File studioRoot = resolveStudioDir();
            File target = new File(studioRoot, path.startsWith("/") ? path.substring(1) : path);

            if (!target.exists() || target.isDirectory()) {
                target = new File(studioRoot, "index.html");
            }

            if (target.exists() && !target.isDirectory()) {
                byte[] data = Files.readAllBytes(target.toPath());
                String mime = getMimeType(target.getName());
                exchange.getResponseHeaders().set("Content-Type", mime);
                exchange.sendResponseHeaders(200, data.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(data);
                }
            } else {
                String notFound = "<h1>404 Not Found</h1><p>Studio files not located.</p>";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes(StandardCharsets.UTF_8));
                }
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

        File dp = new File(FMLPaths.GAMEDIR.get().toFile(), "datapacks/tpirateswg_custom/data/tpirateswg/worldgen/biome");
        if (!dp.exists()) dp.mkdirs();
        return dp;
    }

    private static File resolveModStructuresDir() {
        File srcStruct = new File("src/main/resources/data/tpirateswg/structures");
        if (!srcStruct.exists()) srcStruct.mkdirs();
        return srcStruct;
    }

    private static File resolveStudioDir() {
        List<File> candidates = new ArrayList<>();
        candidates.add(new File("studio"));
        candidates.add(new File("../studio"));
        candidates.add(new File("C:/Projetos/Mod/PiratesWorldGen/studio"));
        
        try {
            java.nio.file.Path gamePath = FMLPaths.GAMEDIR.get().toAbsolutePath().normalize();
            candidates.add(gamePath.resolve("studio").toFile());
            if (gamePath.getParent() != null) {
                candidates.add(gamePath.getParent().resolve("studio").toFile());
            }
        } catch (Exception ignored) {}

        for (File candidate : candidates) {
            if (candidate != null && candidate.exists() && candidate.isDirectory()) {
                File index = new File(candidate, "index.html");
                if (index.exists()) {
                    LOGGER.info("[PiratesWG] Found valid studio directory at: {}", candidate.getAbsolutePath());
                    return candidate;
                }
            }
        }

        return new File("studio");
    }
}
