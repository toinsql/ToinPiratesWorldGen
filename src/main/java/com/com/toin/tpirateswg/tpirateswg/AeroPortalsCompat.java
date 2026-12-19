package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;

import com.breakinblocks.aeroportals.portal.SableBridge;
import com.mojang.logging.LogUtils;

import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.fml.ModList;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;

/**
 * Bridges the Hell Sea mechanic with AeroPortals' Sable SubLevel teleportation.
 *
 * Flow:
 *   1. Overworld → Nether: Our tick handler detects ship below Y=15, calls SableBridge to move it.
 *   2. Nether → Overworld: AeroPortals moves the ship through a portal. We intercept the
 *      SubLevelTransferEvent and IMMEDIATELY reposition to the Overworld surface so the ship
 *      doesn't sit at portal-level and trigger an infinite re-detection loop.
 *
 * The infinite loop bug was caused by AeroPortals placing the ship near the linked Overworld portal
 * (at Y≈97), then re-detecting the overlap every tick. The destination in the Nether was blocked
 * by our obsidian sphere, so the teleport was aborted but the ship was never moved away.
 */
public final class AeroPortalsCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String AEROPORTALS_MODID = "aeroportals";

    // Anti-bounce cooldown: prevents re-processing a ship we just teleported
    private static final Map<UUID, Long> TELEPORT_COOLDOWNS = new HashMap<>();

    // Safety net: sub-level UUIDs that returned from the Nether and may need tick-based surfacing
    // if the event-based immediate reposition didn't fully apply. Maps UUID → registration gameTime.
    private static final Map<UUID, Long> PENDING_SURFACE = new HashMap<>();

    private static boolean registered;

    private AeroPortalsCompat() {
    }

    // ThreadLocal flag to distinguish our manual teleports from AeroPortals' automatic ones
    private static final ThreadLocal<Boolean> IS_MANUAL_TELEPORT = ThreadLocal.withInitial(() -> false);

    public static void register() {
        if (registered || !ModList.get().isLoaded(AEROPORTALS_MODID)) {
            return;
        }

        registered = true;
        // Run on Pre-tick with HIGHEST priority to intercept players before Vanilla portals teleport them
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, ServerTickEvent.Pre.class, AeroPortalsCompat::onServerTick);
        LOGGER.info("Enabled AeroPortals / Sable Hell Sea compatibility.");
    }

    // ======================================================================
    // TICK HANDLER: Hell Sea descent scan + safety-net surfacing
    // ======================================================================

    private static void onServerTick(ServerTickEvent.Pre event) {
        if (!Config.SABLE_COMPAT_ENABLED.get()) return;

        MinecraftServer server = event.getServer();
        long gameTime = server.getTickCount();

        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        ServerLevel nether = server.getLevel(Level.NETHER);
        if (overworld == null || nether == null
                || !(overworld.getChunkSource().getGenerator() instanceof PiratesChunkGenerator)) {
            return;
        }

        ServerSubLevelContainer overworldContainer = SubLevelContainer.getContainer(overworld);
        if (overworldContainer == null) {
            return;
        }

        double triggerY = Config.SABLE_HELL_SEA_TRIGGER_Y.get();
        double netherArrivalY = Config.SABLE_NETHER_ARRIVAL_Y.get();
        double maxVolume = Config.SABLE_MAX_SHIP_AABB_VOLUME.get();

        for (ServerSubLevel subLevel : overworldContainer.getAllSubLevels()) {
            if (subLevel == null || isSubLevelRemoved(subLevel)) {
                continue;
            }

            UUID subLevelId = readSubLevelUuid(subLevel);
            if (isOnCooldown(subLevelId, gameTime)) {
                continue;
            }

            // --- SAFETY NET: Surface ships that returned from Nether but are stuck below surface ---
            if (subLevelId != null && PENDING_SURFACE.containsKey(subLevelId)) {
                surfacePendingShip(overworld, subLevel, subLevelId);
                continue;
            }

            // --- HELL SEA DESCENT: Ship sank below trigger Y OR touched Nether Portal ---
            Double volume = readSubLevelBoundingBoxValue(subLevel, "volume");
            if (volume != null && volume > maxVolume) {
                continue;
            }

            Vec3 shipPos = readSubLevelPosition(subLevel);
            if (shipPos == null) {
                continue;
            }

            net.minecraft.world.phys.AABB globalBounds = getSubLevelGlobalAABB(subLevel);
            boolean belowY = false;
            if (globalBounds != null) {
                belowY = (globalBounds.minY <= triggerY);
            } else {
                belowY = (shipPos.y <= triggerY);
            }

            boolean touchingPortal = isTouchingPortalApprox(overworld, subLevel);

            if (belowY || touchingPortal) {
                Vec3 destination = new Vec3(shipPos.x / 8.0d, netherArrivalY, shipPos.z / 8.0d);
                List<PlayerSnapshot> playerSnapshots = capturePlayersOnShip(server, overworld, subLevel);

                markCooldown(subLevelId, gameTime);
                server.execute(() -> moveSubLevelToNether(subLevel, overworld, nether, destination, playerSnapshots));
            }
        }

        // --- NETHER ESCAPE: Ship touches Nether Portal in the Nether ---
        ServerSubLevelContainer netherContainer = SubLevelContainer.getContainer(nether);
        if (netherContainer != null) {
            for (ServerSubLevel subLevel : netherContainer.getAllSubLevels()) {
                if (subLevel == null || isSubLevelRemoved(subLevel)) {
                    continue;
                }

                UUID subLevelId = readSubLevelUuid(subLevel);
                if (isOnCooldown(subLevelId, gameTime)) {
                    continue;
                }

                if (isTouchingPortalApprox(nether, subLevel)) {
                    Vec3 position = readSubLevelPosition(subLevel);
                    if (position == null) continue;

                    double x = position.x * 8.0d;
                    double z = position.z * 8.0d;
                    double surfaceY = ShipSurfaceHelper.resolveOverworldSurfaceY(overworld, x, z);
                    Vec3 destination = new Vec3(x, surfaceY, z);

                    LOGGER.info("[PiratesWG] Manual portal escape: Teleporting ship {} from Nether to Overworld Y={}",
                            subLevelId, String.format("%.1f", surfaceY));

                    List<PlayerSnapshot> playerSnapshots = capturePlayersOnShip(server, nether, subLevel);
                    markCooldown(subLevelId, gameTime);
                    server.execute(() -> moveSubLevelToNether(subLevel, nether, overworld, destination, playerSnapshots));
                }
            }
        }
    }

    private static net.minecraft.world.phys.AABB getSubLevelGlobalAABB(ServerSubLevel subLevel) {
        Double lMinX = readSubLevelBoundingBoxValue(subLevel, "minX");
        Double lMinY = readSubLevelBoundingBoxValue(subLevel, "minY");
        Double lMinZ = readSubLevelBoundingBoxValue(subLevel, "minZ");
        Double lMaxX = readSubLevelBoundingBoxValue(subLevel, "maxX");
        Double lMaxY = readSubLevelBoundingBoxValue(subLevel, "maxY");
        Double lMaxZ = readSubLevelBoundingBoxValue(subLevel, "maxZ");

        if (lMinX != null && lMaxX != null) {
            Vec3 shipPos = readSubLevelPosition(subLevel);
            if (shipPos != null) {
                // Adaptive Center-Alignment:
                // If bounding box is in Plot Coordinates, this calculates the translation offset to World.
                // If it is already in World Coordinates, the offset naturally becomes 0.
                double lCenterX = (lMinX + lMaxX) / 2.0;
                double lCenterY = (lMinY + lMaxY) / 2.0;
                double lCenterZ = (lMinZ + lMaxZ) / 2.0;
                
                double offsetX = shipPos.x - lCenterX;
                double offsetY = shipPos.y - lCenterY;
                double offsetZ = shipPos.z - lCenterZ;
                
                double wMinX = lMinX + offsetX;
                double wMinY = lMinY + offsetY;
                double wMinZ = lMinZ + offsetZ;
                double wMaxX = lMaxX + offsetX;
                double wMaxY = lMaxY + offsetY;
                double wMaxZ = lMaxZ + offsetZ;
                
                return new net.minecraft.world.phys.AABB(wMinX, wMinY, wMinZ, wMaxX, wMaxY, wMaxZ);
            }
        }
        return null;
    }

    private static boolean isTouchingPortalApprox(ServerLevel level, ServerSubLevel subLevel) {
        net.minecraft.world.phys.AABB bounds = getSubLevelGlobalAABB(subLevel);
        if (bounds == null) return false;

        // Inflate slightly to ensure we touch portal blocks at the exact edges
        bounds = bounds.inflate(1.0);

        net.minecraft.core.BlockPos minPos = new net.minecraft.core.BlockPos((int)Math.floor(bounds.minX), (int)Math.floor(bounds.minY), (int)Math.floor(bounds.minZ));
        net.minecraft.core.BlockPos maxPos = new net.minecraft.core.BlockPos((int)Math.floor(bounds.maxX), (int)Math.floor(bounds.maxY), (int)Math.floor(bounds.maxZ));

        long volume = (long)(maxPos.getX() - minPos.getX() + 1) *
                      (long)(maxPos.getY() - minPos.getY() + 1) *
                      (long)(maxPos.getZ() - minPos.getZ() + 1);

        if (volume > Config.SABLE_MAX_SHIP_AABB_VOLUME.get()) {
            return false;
        }

        for (net.minecraft.core.BlockPos bp : net.minecraft.core.BlockPos.betweenClosed(minPos, maxPos)) {
            if (level.getBlockState(bp).is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Safety net: if a ship returned from the Nether but the event-based reposition didn't stick
     * (e.g. bounds weren't refreshed in time), this tick-based check surfaces it.
     */
    private static void surfacePendingShip(ServerLevel overworld, ServerSubLevel subLevel, UUID subLevelId) {
        Vec3 pos = readSubLevelPosition(subLevel);
        if (pos != null) {
            double surfaceY = ShipSurfaceHelper.resolveOverworldSurfaceY(overworld, pos.x, pos.z);
            if (pos.y < surfaceY - 5.0) {
                LOGGER.info("[PiratesWG] Safety-net surfacing ship {} from Y={} to Y={}",
                        subLevelId, String.format("%.1f", pos.y), String.format("%.1f", surfaceY));
                writeSubLevelPosition(subLevel, pos.x, surfaceY, pos.z);
                refreshSubLevelBounds(subLevel);
            }
        }
        PENDING_SURFACE.remove(subLevelId);
    }

    // ======================================================================

    // ======================================================================
    // OVERWORLD → NETHER: Move ship via SableBridge
    // ======================================================================

    private static void moveSubLevelToNether(
            ServerSubLevel subLevel,
            ServerLevel overworld,
            ServerLevel nether,
            Vec3 destination,
            List<PlayerSnapshot> playerSnapshots) {

        if (isSubLevelRemoved(subLevel)) {
            return;
        }

        ServerSubLevel movedSub = callSableBridgeMove(subLevel, overworld, nether, destination);

        if (movedSub != null) {
            refreshSubLevelBounds(movedSub);
            teleportPlayersToShip(nether, movedSub, playerSnapshots, destination);
        } else {
            LOGGER.warn("[PiratesWG] SableBridge cross-dimension move returned null. Teleport aborted.");
        }
    }

    private static ServerSubLevel callSableBridgeMove(
            ServerSubLevel subLevel, ServerLevel srcLevel, ServerLevel dstLevel, Vec3 dstPos) {
        IS_MANUAL_TELEPORT.set(true);
        try {
            Class<?> sableBridge = Class.forName("com.breakinblocks.aeroportals.portal.SableBridge");
            java.lang.reflect.Method moveMethod = sableBridge.getMethod("moveAcrossDimensions",
                    ServerSubLevel.class, ServerLevel.class, ServerLevel.class, Vec3.class);
            Object result = moveMethod.invoke(null, subLevel, srcLevel, dstLevel, dstPos);
            
            if (result instanceof ServerSubLevel) {
                return (ServerSubLevel) result;
            } else if (result != null) {
                // If it returns a Moved record, extract the ServerSubLevel
                for (java.lang.reflect.Method m : result.getClass().getMethods()) {
                    if (m.getReturnType() == ServerSubLevel.class && m.getParameterCount() == 0) {
                        return (ServerSubLevel) m.invoke(result);
                    }
                }
            }
            return null;
        } catch (Exception e) {
            LOGGER.error("[PiratesWG] Failed to move sublevel across dimensions via SableBridge", e);
            return null;
        } finally {
            IS_MANUAL_TELEPORT.set(false);
        }
    }

    // ======================================================================
    // PLAYER SEAT MANAGEMENT & TELEPORTATION
    // ======================================================================

    /**
     * Captures all players physically located within the ship's global bounding box,
     * maintaining their seat if they have one, and their relative position to the ship.
     */
    private static List<PlayerSnapshot> capturePlayersOnShip(
            MinecraftServer server, ServerLevel level, ServerSubLevel subLevel) {
        if (server == null || level == null || subLevel == null) {
            return List.of();
        }

        net.minecraft.world.phys.AABB bounds = getSubLevelGlobalAABB(subLevel);
        if (bounds == null) {
            return List.of();
        }

        Vec3 shipPos = readSubLevelPosition(subLevel);
        if (shipPos == null) return List.of();

        // Inflate vertically to catch falling/jumping players, but keep horizontal tight to avoid bystanders
        net.minecraft.world.phys.AABB expanded = bounds.inflate(1.5, 3.0, 1.5);

        List<PlayerSnapshot> snapshots = new ArrayList<>();
        
        // Check all players in the dimension
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;

            if (player.getBoundingBox().intersects(expanded)) {

                Vec3 plotPos = null;
                if (player instanceof EntityStickExtension stickExt) {
                    plotPos = stickExt.sable$getPlotPosition();
                }

                Vec3 relativePos = player.position().subtract(shipPos);
                snapshots.add(new PlayerSnapshot(player.getUUID(), plotPos, relativePos));
            }
        }

        return snapshots;
    }

    /**
     * Teleports players to the ship's NEW dimension and position.
     * Sets HellImmunity so the player tick handler doesn't independently teleport them.
     */
    private static void teleportPlayersToShip(
            ServerLevel destinationLevel, ServerSubLevel subLevel,
            List<PlayerSnapshot> snapshots, Vec3 shipPosition) {

        if (destinationLevel == null || subLevel == null || snapshots == null || snapshots.isEmpty()) {
            return;
        }

        MinecraftServer server = destinationLevel.getServer();
        if (server == null) {
            return;
        }

        for (PlayerSnapshot snapshot : snapshots) {
            ServerPlayer player = server.getPlayerList().getPlayer(snapshot.playerUuid());
            if (player == null) continue;

            // Prevent HellTeleportHandler from interfering during the transition window
            long gameTime = destinationLevel.getGameTime();
            player.getPersistentData().putLong("HellImmunity", gameTime + 100L);

            Vec3 newPos = shipPosition.add(snapshot.relativePosition());

            // Move the player to the ship's dimension if they haven't already crossed over
            if (player.level() != destinationLevel) {
                player.teleportTo(destinationLevel,
                        newPos.x, newPos.y, newPos.z,
                        player.getYRot(), player.getXRot());
            } else {
                player.teleportTo(newPos.x, newPos.y, newPos.z);
            }

            // Re-attach the player to their seat on the ship if they had one
            if (snapshot.plotPosition() != null && player instanceof EntityStickExtension stickExt) {
                stickExt.sable$setPlotPosition(snapshot.plotPosition());
            }
        }
    }

    /**
     * Restores players after the ship returns from the Nether to the Overworld surface.
     */
    private static void restorePlayersOnReturn(
            ServerLevel level, ServerSubLevel subLevel,
            List<PlayerSnapshot> snapshots, Vec3 shipPosition) {

        teleportPlayersToShip(level, subLevel, snapshots, shipPosition);
    }

    // ======================================================================
    // SUB-LEVEL STATE HELPERS
    // ======================================================================

    /** Refreshes the sub-level's bounding box and global bounds after a position change. */
    private static void refreshSubLevelBounds(ServerSubLevel subLevel) {
        invokeNoArgs(subLevel, "updateBoundingBox");
        invokeNoArgs(subLevel, "forceUpdateGlobalBounds");
        invokeNoArgs(subLevel, "onPlotBoundsChanged");
    }

    private static boolean isSubLevelRemoved(ServerSubLevel subLevel) {
        Object removed = invokeNoArgs(subLevel, "isRemoved");
        return removed instanceof Boolean booleanValue && booleanValue;
    }

    private static Vec3 readSubLevelPosition(ServerSubLevel subLevel) {
        Object pose = invokeNoArgs(subLevel, "logicalPose");
        if (pose == null) {
            return null;
        }

        Object position = invokeNoArgs(pose, "position");
        if (position == null) {
            return null;
        }

        Double x = readDoubleMember(position, "x", "getX");
        Double y = readDoubleMember(position, "y", "getY");
        Double z = readDoubleMember(position, "z", "getZ");
        if (x == null || y == null || z == null) {
            return null;
        }

        return new Vec3(x, y, z);
    }

    private static void writeSubLevelPosition(ServerSubLevel subLevel, double x, double y, double z) {
        Object pose = invokeNoArgs(subLevel, "logicalPose");
        if (pose == null) {
            return;
        }

        Object position = invokeNoArgs(pose, "position");
        if (position == null) {
            return;
        }

        if (invokeSetPosition(position, x, y, z)) {
            return;
        }

        writeDoubleMember(position, "x", x);
        writeDoubleMember(position, "y", y);
        writeDoubleMember(position, "z", z);
    }

    private static boolean invokeSetPosition(Object target, double x, double y, double z) {
        if (target == null) {
            return false;
        }

        try {
            target.getClass().getMethod("set", double.class, double.class, double.class).invoke(target, x, y, z);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private static UUID readTrackedPlayerUuid(Object trackedPlayer) {
        if (trackedPlayer instanceof UUID uuid) {
            return uuid;
        }

        if (trackedPlayer instanceof net.minecraft.world.entity.player.Player player) {
            return player.getUUID();
        }

        Object uuid = invokeNoArgs(trackedPlayer, "getUUID");
        if (uuid instanceof UUID value) {
            return value;
        }

        uuid = invokeNoArgs(trackedPlayer, "playerUuid");
        return uuid instanceof UUID value ? value : null;
    }

    private static Double readSubLevelBoundingBoxValue(ServerSubLevel subLevel, String memberName) {
        Object boundingBox = invokeNoArgs(subLevel, "boundingBox");
        if (boundingBox == null) {
            return null;
        }

        return readDoubleMember(boundingBox, memberName,
                memberName.substring(0, 1).toUpperCase() + memberName.substring(1));
    }

    private static UUID readSubLevelUuid(ServerSubLevel subLevel) {
        Object uuid = invokeNoArgs(subLevel, "getUniqueId");
        return uuid instanceof UUID value ? value : null;
    }

    // ======================================================================
    // COOLDOWN MANAGEMENT
    // ======================================================================

    private static boolean isOnCooldown(UUID subLevelId, long gameTime) {
        Long cooldownUntil = TELEPORT_COOLDOWNS.get(subLevelId);
        return cooldownUntil != null && gameTime < cooldownUntil;
    }

    private static void markCooldown(UUID subLevelId, long gameTime) {
        TELEPORT_COOLDOWNS.put(subLevelId, gameTime + Config.SABLE_SHIP_COOLDOWN_TICKS.getAsInt());
    }

    // ======================================================================
    // REFLECTION UTILITIES
    // ======================================================================

    private static Object invokeNoArgs(Object target, String methodName) {
        if (target == null) {
            return null;
        }

        try {
            return target.getClass().getMethod(methodName).invoke(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Double readDoubleMember(Object target, String... candidateNames) {
        if (target == null) {
            return null;
        }

        for (String candidateName : candidateNames) {
            Object methodValue = invokeNoArgs(target, candidateName);
            if (methodValue instanceof Number number) {
                return number.doubleValue();
            }

            try {
                var field = target.getClass().getDeclaredField(candidateName);
                field.setAccessible(true);
                Object fieldValue = field.get(target);
                if (fieldValue instanceof Number numberValue) {
                    return numberValue.doubleValue();
                }
            } catch (ReflectiveOperationException ignored) {
                // Try the next candidate.
            }
        }

        return null;
    }

    private static void writeDoubleMember(Object target, String fieldName, double value) {
        if (target == null) {
            return;
        }

        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.setDouble(target, value);
        } catch (ReflectiveOperationException ignored) {
            // Try the next lifecycle tick if the runtime object shape differs.
        }
    }

    // ======================================================================
    // DATA
    // ======================================================================

    private record PlayerSnapshot(UUID playerUuid, Vec3 plotPosition, Vec3 relativePosition) {
    }
}
