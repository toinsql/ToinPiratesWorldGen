package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.fml.ModList;

@EventBusSubscriber(modid = tpirateswg.MODID) // Replace ExampleMod.MODID with your actual class reference
public class HellTeleportHandler {

    // ====================================================================
    // 1. QUEDA DO OVERWORLD PARA O NETHER
    // ====================================================================
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (isRidingSableSubLevel(player)) {
            return;
        }

        Level level = player.level();
        if (level.getServer() == null) {
            return;
        }

        long currentTime = level.getGameTime();
        long immunityTime = player.getPersistentData().getLong("HellImmunity");

        if (level.dimension() == Level.OVERWORLD && isLegacyOverworld(level)) {

            if (player.getY() <= 15.0 && currentTime > immunityTime) {

                level.getServer().execute(() -> {
                    ServerLevel nether = level.getServer().getLevel(Level.NETHER);
                    if (nether != null) {
                        player.getPersistentData().putLong("HellImmunity", currentTime + 60L);

                        double overworldX = player.getX();
                        double overworldZ = player.getZ();

                        player.getPersistentData().putDouble("HellReturnX", overworldX);
                        player.getPersistentData().putDouble("HellReturnZ", overworldZ);

                        double netherX = overworldX / 8.0;
                        double netherZ = overworldZ / 8.0;
                        int targetX = (int) Math.floor(netherX);
                        int targetZ = (int) Math.floor(netherZ);
                        int targetY = 100;

                        BlockPos center = new BlockPos(targetX, targetY, targetZ);

                        if (!nether.getBlockState(center.below(4)).is(Blocks.OBSIDIAN)) {
                            buildObsidianSphere(nether, center);
                        }

                        player.teleportTo(nether, netherX, targetY - 3.0, netherZ, player.getYRot(), player.getXRot());
                    }
                });
            }
        }
    }

    // ====================================================================
    // 2. RETORNO DO NETHER PARA O OVERWORLD
    // ====================================================================
    @SubscribeEvent
    public static void onDimensionTravel(EntityTravelToDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (isRidingSableSubLevel(player)) {
            return;
        }

        Level level = player.level();
        if (level.getServer() == null) {
            return;
        }

        long currentTime = level.getGameTime();
        long immunityTime = player.getPersistentData().getLong("HellImmunity");

        if (level.dimension() == Level.NETHER && event.getDimension() == Level.OVERWORLD
                && isLegacyOverworld(level.getServer().overworld())) {

            // FIX: If the player currently has immunity, it means WE triggered this dimension change.
            // We return immediately to let the vanilla engine safely finish our custom teleport without looping.
            if (currentTime < immunityTime) {
                return;
            }

            // Cancels the vanilla teleport to prevent the useless bedrock portal
            event.setCanceled(true);

            level.getServer().execute(() -> {
                ServerLevel overworld = level.getServer().getLevel(Level.OVERWORLD);
                if (overworld != null) {

                    // Apply immunity so our upcoming teleportTo doesn't get cancelled by this very event
                    player.getPersistentData().putLong("HellImmunity", currentTime + 60L);

                    double returnX = player.getPersistentData().contains("HellReturnX") ?
                            player.getPersistentData().getDouble("HellReturnX") : player.getX() * 8.0;
                    double returnZ = player.getPersistentData().contains("HellReturnZ") ?
                            player.getPersistentData().getDouble("HellReturnZ") : player.getZ() * 8.0;

                    double returnY = ShipSurfaceHelper.resolveOverworldSurfaceY(overworld, returnX, returnZ);

                    // Safely teleport to the surface
                    player.teleportTo(overworld, returnX, returnY, returnZ, player.getYRot(), player.getXRot());

                    // Force the client GUI to close the infinite purple animation
                    player.setPortalCooldown(0);
                }
            });
        }
    }

    private static boolean isLegacyOverworld(Level level) {
        return level instanceof ServerLevel serverLevel
                && serverLevel.getChunkSource().getGenerator() instanceof PiratesChunkGenerator;
    }

    private static boolean isRidingSableSubLevel(ServerPlayer player) {
        return ModList.get().isLoaded("sable") && SableAccess.isRiding(player);
    }

    private static final class SableAccess {
        private static boolean isRiding(ServerPlayer player) {
            return player instanceof dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension extension
                    && extension.sable$getPlotPosition() != null;
        }
    }

    // ====================================================================
    // GERADOR DA ESFERA DE OBSIDIAN
    // ====================================================================
    private static void buildObsidianSphere(ServerLevel level, BlockPos center) {
        int r = 5;
        int innerR = 4;

        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx*dx + dy*dy + dz*dz <= r*r) {
                        level.setBlock(center.offset(dx, dy, dz), Blocks.OBSIDIAN.defaultBlockState(), 3);
                    }
                }
            }
        }

        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dy = -innerR; dy <= innerR; dy++) {
                for (int dz = -innerR; dz <= innerR; dz++) {
                    if (dx*dx + dy*dy + dz*dz <= innerR*innerR) {
                        level.setBlock(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -3; dy <= 0; dy++) {
                level.setBlock(center.offset(dx, dy, r), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(center.offset(dx, dy, r - 1), Blocks.AIR.defaultBlockState(), 3);
            }
        }

        int pz = -innerR;
        for (int px = -2; px <= 2; px++) {
            for (int py = -4; py <= 1; py++) {
                BlockPos pPos = center.offset(px, py, pz);
                if (px == -2 || px == 2 || py == -4 || py == 1) {
                    level.setBlock(pPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                } else {
                    level.setBlock(pPos, Blocks.NETHER_PORTAL.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.X), 2);
                }
            }
        }
    }
}
