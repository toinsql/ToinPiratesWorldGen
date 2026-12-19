package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CustomBiomeSurfaceHelper {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static class BiomeSurface {
        public BlockState top = Blocks.GRASS_BLOCK.defaultBlockState();
        public BlockState under = Blocks.DIRT.defaultBlockState();
        public BlockState underwater = Blocks.SAND.defaultBlockState();
        public BlockState stone = Blocks.STONE.defaultBlockState();
    }

    private static final Map<String, BiomeSurface> SURFACE_CACHE = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    public static BiomeSurface getSurface(ResourceLocation biomeId) {
        if (!initialized) {
            reloadSurfaces();
        }
        if (biomeId == null) return new BiomeSurface();
        String path = biomeId.getPath();
        BiomeSurface s = SURFACE_CACHE.get(path);
        if (s != null) return s;
        return SURFACE_CACHE.getOrDefault(biomeId.toString(), new BiomeSurface());
    }

    public static synchronized void reloadSurfaces() {
        SURFACE_CACHE.clear();
        File biomeDir = resolveBiomeDir();
        if (biomeDir != null && biomeDir.exists()) {
            File[] files = biomeDir.listFiles((d, name) -> name.endsWith(".json"));
            if (files != null) {
                for (File f : files) {
                    try {
                        String id = f.getName().replace(".json", "");
                        String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                        JsonObject obj = JsonParser.parseString(content).getAsJsonObject();
                        BiomeSurface surface = new BiomeSurface();

                        if (obj.has("surface_blocks") && obj.get("surface_blocks").isJsonObject()) {
                            JsonObject sb = obj.getAsJsonObject("surface_blocks");
                            if (sb.has("top")) surface.top = parseBlock(sb.get("top").getAsString(), Blocks.GRASS_BLOCK.defaultBlockState());
                            if (sb.has("under")) surface.under = parseBlock(sb.get("under").getAsString(), Blocks.DIRT.defaultBlockState());
                            if (sb.has("underwater")) surface.underwater = parseBlock(sb.get("underwater").getAsString(), Blocks.SAND.defaultBlockState());
                            if (sb.has("stone")) surface.stone = parseBlock(sb.get("stone").getAsString(), Blocks.STONE.defaultBlockState());
                        } else {
                            // Preset fallbacks
                            if (id.contains("radioativo")) {
                                surface.top = parseBlock("minecraft:podzol", Blocks.PODZOL.defaultBlockState());
                                surface.under = parseBlock("minecraft:dirt", Blocks.DIRT.defaultBlockState());
                                surface.underwater = parseBlock("minecraft:gravel", Blocks.GRAVEL.defaultBlockState());
                                surface.stone = parseBlock("minecraft:deepslate", Blocks.DEEPSLATE.defaultBlockState());
                            } else if (id.contains("cat")) {
                                surface.top = parseBlock("minecraft:white_wool", Blocks.WHITE_WOOL.defaultBlockState());
                                surface.under = parseBlock("minecraft:yellow_wool", Blocks.YELLOW_WOOL.defaultBlockState());
                                surface.underwater = parseBlock("minecraft:pink_wool", Blocks.PINK_WOOL.defaultBlockState());
                                surface.stone = parseBlock("minecraft:smooth_quartz", Blocks.SMOOTH_QUARTZ.defaultBlockState());
                            } else if (id.contains("snowy") || id.contains("taiga")) {
                                surface.top = parseBlock("minecraft:snow_block", Blocks.SNOW_BLOCK.defaultBlockState());
                                surface.under = parseBlock("minecraft:dirt", Blocks.DIRT.defaultBlockState());
                                surface.underwater = parseBlock("minecraft:gravel", Blocks.GRAVEL.defaultBlockState());
                                surface.stone = parseBlock("minecraft:stone", Blocks.STONE.defaultBlockState());
                            }
                        }

                        SURFACE_CACHE.put(id, surface);
                        SURFACE_CACHE.put("tpirateswg:" + id, surface);
                    } catch (Exception e) {
                        LOGGER.error("[PiratesWG] Error loading surface blocks for {}", f.getName(), e);
                    }
                }
            }
        }
        initialized = true;
    }

    private static BlockState parseBlock(String id, BlockState fallback) {
        try {
            if (id == null || id.isBlank()) return fallback;
            ResourceLocation rl = ResourceLocation.tryParse(id.trim());
            if (rl != null && BuiltInRegistries.BLOCK.containsKey(rl)) {
                return BuiltInRegistries.BLOCK.get(rl).defaultBlockState();
            }
        } catch (Exception ignored) {}
        return fallback;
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
}
