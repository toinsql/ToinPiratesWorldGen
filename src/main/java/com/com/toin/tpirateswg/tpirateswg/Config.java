package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message to be for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    // a list of strings that are treated as resource locations for items
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), () -> "", Config::validateItemName);

    // ====================================================================
    // SABLE / AEROPORTALS COMPAT (Hell Sea para navios)
    // ====================================================================
    public static final ModConfigSpec.BooleanValue SABLE_COMPAT_ENABLED;
    public static final ModConfigSpec.IntValue SABLE_SCAN_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue SABLE_SHIP_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue SABLE_HELL_SEA_TRIGGER_Y;
    public static final ModConfigSpec.DoubleValue SABLE_NETHER_ARRIVAL_Y;
    public static final ModConfigSpec.DoubleValue SABLE_OVERWORLD_MIN_ARRIVAL_Y;
    public static final ModConfigSpec.DoubleValue SABLE_MAX_SHIP_AABB_VOLUME;

    static {
        BUILDER.push("sable_compat");

        SABLE_COMPAT_ENABLED = BUILDER
                .comment("Master switch for the Sable/AeroPortals ship teleport compatibility.")
                .define("enabled", true);

        SABLE_SCAN_INTERVAL_TICKS = BUILDER
                .comment("How often (server ticks) to scan loaded ships for Hell Sea / portal contact.")
                .defineInRange("scan_interval_ticks", 5, 1, 200);

        SABLE_SHIP_COOLDOWN_TICKS = BUILDER
                .comment("Anti-bounce cooldown per ship after a cross-dimension transfer.")
                .defineInRange("ship_cooldown_ticks", 200, 0, 24000);

        SABLE_HELL_SEA_TRIGGER_Y = BUILDER
                .comment("Overworld Y at or below which a ship's hull triggers the descent to the Nether.")
                .defineInRange("hell_sea_trigger_y", 15.0d, -2048.0d, 2048.0d);

        SABLE_NETHER_ARRIVAL_Y = BUILDER
                .comment("Fixed arrival altitude for ships transferred to the Nether (matches the player obsidian sphere).")
                .defineInRange("nether_arrival_y", 100.0d, 0.0d, 255.0d);

        SABLE_OVERWORLD_MIN_ARRIVAL_Y = BUILDER
                .comment("Minimum Overworld surface Y for returning ships (ocean floor fallback).")
                .defineInRange("overworld_min_arrival_y", 192.0d, -64.0d, 1024.0d);

        SABLE_MAX_SHIP_AABB_VOLUME = BUILDER
                .comment("Ships whose inflated world AABB exceeds this volume (cubic blocks) are ignored.")
                .defineInRange("max_ship_aabb_volume", 200_000.0d, 1.0d, Double.MAX_VALUE);

        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }
}
