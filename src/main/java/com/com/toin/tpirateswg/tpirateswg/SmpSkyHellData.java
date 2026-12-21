package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.mojang.logging.LogUtils;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Conflict-free, per-worker data for the Sky landmarks/clusters and the Hell rings.
 * Each worker owns exactly one file: {@code data/tpirateswg/sky_hell/ilha_0N.json}
 * and one model library {@code config/tpirateswg/smp-structures/sky_hell_ilha_0N.nbt}.
 * A Sky id or Hell ring without a profile keeps the built-in fallback in {@link SmpSkyHell}.
 */
final class SmpSkyHellData {
    private static final List<String> WORKER_FILES = List.of(
            "ilha_01", "ilha_02", "ilha_03", "ilha_04", "ilha_05", "ilha_06");

    /**
     * One model on a Sky island. {@code mode}: "ground" (on the island top, default) or
     * "floating" (absolute {@code y}, no footing). Fixed pieces use {@code dx/dz};
     * discoveries use {@code minRadius..maxRadius} from the island centre, picked per seed.
     */
    record Piece(String model, String library, String mode, int dx, int dz, int y, int turn,
                 int minRadius, int maxRadius, String support, int supportDepth, String loot, boolean boss,
                 int residents) {
        String lib() { return library == null || library.isBlank() ? SmpSkyHell.LIB : library; }
        boolean floating() { return "floating".equals(mode); }
        int depth() { return supportDepth > 0 ? supportDepth : 8; }
        Block supportBlock(Block fallback) { return block(support, fallback); }
    }

    /** Sky landmark or cluster profile keyed by the SmpAtlas definition id. */
    record SkyProfile(String id, List<Piece> pieces, List<Piece> discoveries, int pickDiscoveries, String loot) {
        List<Piece> pieceList() { return pieces == null ? List.of() : pieces; }
        List<Piece> discoveryList() { return discoveries == null ? List.of() : discoveries; }
    }

    /** One weighted common structure of a Hell ring (never the Core). */
    record HellModel(String model, String library, int weight, String support, String loot) {
        String lib() { return library == null || library.isBlank() ? SmpSkyHell.LIB : library; }
        int w() { return Math.max(1, weight); }
    }

    /** ring: luxuria | flegetonte | cemiterio | limbo. density: % of 256-block grid cells used. */
    record HellRing(String ring, int density, List<HellModel> models) {
        List<HellModel> modelList() { return models == null ? List.of() : models; }
    }

    record WorkerFile(List<SkyProfile> sky, List<HellRing> hell) {}

    private static final Map<String, SkyProfile> SKY = new HashMap<>();
    private static final Map<Integer, HellRing> HELL = new HashMap<>();
    /** Civil models: villagers instead of hostile guards ({@code "residents": n} in a piece). */
    private static final Map<String, Integer> RESIDENTS = new HashMap<>();

    static {
        var gson = new Gson();
        for (String file : WORKER_FILES) {
            var stream = SmpSkyHellData.class.getResourceAsStream("/data/tpirateswg/sky_hell/" + file + ".json");
            if (stream == null) continue;
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                var data = gson.fromJson(reader, WorkerFile.class);
                if (data == null) continue;
                if (data.sky() != null) for (var p : data.sky()) {
                    if (p == null || p.id() == null || p.id().isBlank()) continue;
                    for (var q : p.pieceList()) if (q.residents() > 0) RESIDENTS.merge(q.model(), q.residents(), Math::max);
                    for (var q : p.discoveryList()) if (q.residents() > 0) RESIDENTS.merge(q.model(), q.residents(), Math::max);
                    if (SKY.put(p.id(), p) != null)
                        throw new IllegalArgumentException("Duplicate sky_hell sky profile: " + p.id() + " in " + file);
                }
                if (data.hell() != null) for (var r : data.hell()) {
                    if (r == null || r.ring() == null) continue;
                    int region = ringRegion(r.ring());
                    if (region < 8 || region > 11)
                        throw new IllegalArgumentException("Hell ring must be luxuria|flegetonte|cemiterio|limbo: " + r.ring());
                    if (HELL.put(region, r) != null)
                        throw new IllegalArgumentException("Duplicate sky_hell hell ring: " + r.ring() + " in " + file);
                }
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new ExceptionInInitializerError(e);
            }
        }
        LogUtils.getLogger().info("SMP loaded {} sky profiles and {} hell ring profiles", SKY.size(), HELL.size());
    }

    private SmpSkyHellData() {}

    static SkyProfile sky(String id) { return id == null ? null : SKY.get(id); }

    static HellRing hell(int region) { return HELL.get(region); }

    static int residents(String model) { return model == null ? 0 : RESIDENTS.getOrDefault(model, 0); }

    static int ringRegion(String ring) {
        return switch (ring) {
            case "luxuria" -> 8;
            case "flegetonte" -> 9;
            case "cemiterio" -> 10;
            case "limbo" -> 11;
            default -> -1;
        };
    }

    static Block block(String id, Block fallback) {
        if (id == null || id.isBlank()) return fallback;
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(fallback);
    }

}
