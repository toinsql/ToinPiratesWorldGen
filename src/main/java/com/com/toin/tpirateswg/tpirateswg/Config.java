package com.com.toin.tpirateswg.tpirateswg;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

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
}
