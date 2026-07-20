package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import java.util.Optional;

public class LoguePoseItem extends Item {

    public LoguePoseItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(entity instanceof Player player)) return;

        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        boolean tagChanged = false;

        int playerX = player.getBlockX();
        int playerZ = player.getBlockZ();
        int playerY = player.getBlockY();

        int cellX = Math.floorDiv(playerX, IslandMath.CELL_SIZE);
        int cellZ = Math.floorDiv(playerZ, IslandMath.CELL_SIZE);
        boolean isOnAnyLand = false;
        int currentCx = 0;
        int currentCz = 0;

        long[] visited = tag.contains("Visited") ? tag.getLongArray("Visited") : new long[0];

        // Escaneia a ilha local
        for (int cx = cellX - 1; cx <= cellX + 1; cx++) {
            for (int cz = cellZ - 1; cz <= cellZ + 1; cz++) {
                long hash = getIslandHash(cx, cz);
                boolean alreadyVisited = false;
                for (long v : visited) {
                    if (v == hash) { alreadyVisited = true; break; }
                }

                if (!alreadyVisited) {
                    IslandMath.IslandData island = new IslandMath.IslandData(cx, cz);
                    if (island.isInsideDemarcation(playerX, playerZ, 8.0)) {
                        isOnAnyLand = true;
                        currentCx = cx;
                        currentCz = cz;
                        break;
                    }
                }
            }
            if (isOnAnyLand) break;
        }

        boolean isOnLand = isOnAnyLand && playerY >= 61;
        long currentTime = level.getGameTime();

        // =========================================================
        // FASE DE DETECÇÃO (NOVO CAMPO MAGNÉTICO - 5 SEGUNDOS)
        // =========================================================
        if (tag.contains("DetectionStart")) {
            int detCx = tag.getInt("DetectionCx");
            int detCz = tag.getInt("DetectionCz");

            if (!isOnLand || currentCx != detCx || currentCz != detCz) {
                tag.remove("DetectionStart");
                tag.remove("DetectionCx");
                tag.remove("DetectionCz");
                tagChanged = true;
                player.displayClientMessage(Component.literal("§cDetecção cancelada!"), true);
            } else {
                long elapsed = currentTime - tag.getLong("DetectionStart");

                if (elapsed >= 100) {
                    tag.remove("RechargeStart");
                    tag.remove("RechargeDuration");
                    tag.remove("PauseTick"); // Limpa qualquer freeze anterior

                    tag.putLong("RechargeStart", currentTime);
                    tag.putLong("RechargeDuration", 12000 + level.random.nextInt(36001));
                    tag.putInt("RecordingCx", currentCx);
                    tag.putInt("RecordingCz", currentCz);

                    tag.remove("DetectionStart");
                    tag.remove("DetectionCx");
                    tag.remove("DetectionCz");
                    tagChanged = true;

                    level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.0F);
                    player.displayClientMessage(Component.literal("§aO campo magnético desta ilha começou a ser gravado."), true);
                } else {
                    if (elapsed % 20 == 0) {
                        long segundosFaltando = 5 - (elapsed / 20);
                        player.displayClientMessage(Component.literal("§6Você entrou em outra ilha! Detectando novo campo magnético..."), true);
                    }
                }
            }

            if (stack.has(DataComponents.LODESTONE_TRACKER)) {
                stack.remove(DataComponents.LODESTONE_TRACKER);
                tagChanged = true;
            }

        } else {
            // =========================================================
            // MÁQUINA DE ESTADOS PADRÃO DO LOG POSE
            // =========================================================
            if (tag.contains("RechargeStart")) { // GRAVANDO ATIVAMENTE
                long startTick = tag.getLong("RechargeStart");
                long duration = tag.getLong("RechargeDuration");
                long elapsed = currentTime - startTick;

                if (isOnLand) {
                    if (tag.contains("RecordingCx") && (currentCx != tag.getInt("RecordingCx") || currentCz != tag.getInt("RecordingCz"))) {
                        tag.putLong("DetectionStart", currentTime);
                        tag.putInt("DetectionCx", currentCx);
                        tag.putInt("DetectionCz", currentCz);
                        tagChanged = true;

                        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0F, 0.5F);
                        player.displayClientMessage(Component.literal("§6Detectando novo campo magnético..."), true);
                    }
                    else if (elapsed >= duration) {
                        long islandHash = getIslandHash(currentCx, currentCz);
                        long[] newVisited = new long[visited.length + 1];
                        System.arraycopy(visited, 0, newVisited, 0, visited.length);
                        newVisited[visited.length] = islandHash;
                        tag.putLongArray("Visited", newVisited);

                        tag.putInt("LastRecordedCx", currentCx);
                        tag.putInt("LastRecordedCz", currentCz);

                        tag.remove("TargetCellX");
                        tag.remove("TargetCellZ");
                        tag.remove("RechargeStart");
                        tag.remove("RechargeDuration");
                        tag.remove("RecordingCx");
                        tag.remove("RecordingCz");
                        tag.remove("PauseTick"); // Limpeza total
                        tagChanged = true;

                        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.0F);
                        player.displayClientMessage(Component.literal("§aGravação concluída. O Log Pose agora aponta para a próxima ilha."), true);
                    }
                } else {
                    // SAIU DA ILHA: PAUSA E SALVA O TICK EXATO DO FREEZE!
                    tag.putLong("RechargeDuration", duration - elapsed);
                    tag.putLong("PauseTick", currentTime);
                    tag.remove("RechargeStart");
                    tagChanged = true;

                    level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 1.0F, 1.5F);
                    player.displayClientMessage(Component.literal("§cVocê saiu da ilha! A gravação foi pausada."), true);
                }

                if (stack.has(DataComponents.LODESTONE_TRACKER)) {
                    stack.remove(DataComponents.LODESTONE_TRACKER);
                    tagChanged = true;
                }

            } else if (tag.contains("RechargeDuration")) { // ESTÁ PAUSADO
                if (isOnLand) {
                    if (tag.contains("RecordingCx") && (currentCx != tag.getInt("RecordingCx") || currentCz != tag.getInt("RecordingCz"))) {
                        tag.putLong("DetectionStart", currentTime);
                        tag.putInt("DetectionCx", currentCx);
                        tag.putInt("DetectionCz", currentCz);
                        tagChanged = true;

                        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0F, 0.5F);
                        player.displayClientMessage(Component.literal("§6Detectando novo campo magnético..."), true);
                    } else {
                        // MESMA ILHA: RETOMA A GRAVAÇÃO E APAGA O FREEZE
                        tag.putLong("RechargeStart", currentTime);
                        tag.remove("PauseTick");
                        tagChanged = true;

                        level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.0F);
                        player.displayClientMessage(Component.literal("§aGravação retomada."), true);
                    }
                }
                if (stack.has(DataComponents.LODESTONE_TRACKER)) {
                    stack.remove(DataComponents.LODESTONE_TRACKER);
                    tagChanged = true;
                }

            } else { // VIAJANDO OU BUSCANDO PRIMEIRA ILHA
                if (isOnLand) {
                    tag.putLong("RechargeStart", currentTime);
                    tag.putLong("RechargeDuration", 12000 + level.random.nextInt(36001));

                    tag.putInt("RecordingCx", currentCx);
                    tag.putInt("RecordingCz", currentCz);
                    tagChanged = true;

                    level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.0F);
                    player.displayClientMessage(Component.literal("§aO campo magnético desta ilha começou a ser gravado."), true);

                    if (stack.has(DataComponents.LODESTONE_TRACKER)) {
                        stack.remove(DataComponents.LODESTONE_TRACKER);
                        tagChanged = true;
                    }
                } else {
                    if (!tag.contains("TargetCellX")) {
                        findAndSetNextIsland(playerX, playerZ, tag, visited, level);
                        tagChanged = true;
                    }

                    int targetCx = tag.getInt("TargetCellX");
                    int targetCz = tag.getInt("TargetCellZ");

                    if (!stack.has(DataComponents.LODESTONE_TRACKER)) {
                        IslandMath.IslandData targetIsland = new IslandMath.IslandData(targetCx, targetCz);
                        BlockPos targetPos = new BlockPos(targetIsland.centerX, 63, targetIsland.centerZ);
                        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), targetPos)), false));
                        tagChanged = true;
                    }
                }
            }
        }

        // =========================================================
        // NOME DINÂMICO E CORES NA HOTBAR
        // =========================================================
        String dynamicName = "§fLog Pose";

        if (tag.contains("DetectionStart")) {
            dynamicName = "§6Log Pose [Detectando...]";
        } else if (tag.contains("RechargeStart")) {
            long startTick = tag.getLong("RechargeStart");
            long duration = tag.getLong("RechargeDuration");
            long elapsed = currentTime - startTick;
            long remainingTicks = duration - elapsed;
            if (remainingTicks < 0) remainingTicks = 0;
            long minutes = remainingTicks / 1200;

            dynamicName = "§eLog Pose [" + minutes + "m]";
        } else if (tag.contains("RechargeDuration")) {
            dynamicName = "§cLog Pose";
        } else if (tag.contains("TargetCellX")) {
            dynamicName = "§aLog Pose";
        }

        Component correctName = Component.literal(dynamicName)
                .withStyle(net.minecraft.network.chat.Style.EMPTY.withItalic(false));

        if (!stack.has(DataComponents.ITEM_NAME) || !stack.get(DataComponents.ITEM_NAME).equals(correctName)) {
            stack.set(DataComponents.ITEM_NAME, correctName);
            tagChanged = true;
        }

        if (tagChanged) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }

    private void findAndSetNextIsland(int playerX, int playerZ, CompoundTag tag, long[] visited, Level level) {
        int originX = playerX;
        int originZ = playerZ;
        int cellX = Math.floorDiv(playerX, IslandMath.CELL_SIZE);
        int cellZ = Math.floorDiv(playerZ, IslandMath.CELL_SIZE);

        if (tag.contains("LastRecordedCx") && tag.contains("LastRecordedCz")) {
            int lastCx = tag.getInt("LastRecordedCx");
            int lastCz = tag.getInt("LastRecordedCz");
            IslandMath.IslandData lastIsland = new IslandMath.IslandData(lastCx, lastCz);
            originX = lastIsland.centerX;
            originZ = lastIsland.centerZ;
            cellX = lastCx;
            cellZ = lastCz;
        }

        double minDistance = Double.MAX_VALUE;
        java.util.List<IslandMath.IslandData> allUnvisited = new java.util.ArrayList<>();

        for (int r = 1; r <= 8; r++) {
            for (int cx = cellX - r; cx <= cellX + r; cx++) {
                for (int cz = cellZ - r; cz <= cellZ + r; cz++) {
                    if (Math.max(Math.abs(cx - cellX), Math.abs(cz - cellZ)) == r) {
                        long hash = getIslandHash(cx, cz);
                        boolean alreadyVisited = false;
                        for (long v : visited) {
                            if (v == hash) { alreadyVisited = true; break; }
                        }

                        if (!alreadyVisited) {
                            IslandMath.IslandData potentialIsland = new IslandMath.IslandData(cx, cz);

                            if (!potentialIsland.isValid) continue;

                            double deltaX = potentialIsland.centerX - originX;
                            double deltaZ = potentialIsland.centerZ - originZ;
                            double dist = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

                            allUnvisited.add(potentialIsland);
                            if (dist < minDistance) {
                                minDistance = dist;
                            }
                        }
                    }
                }
            }
            if (minDistance != Double.MAX_VALUE && (r * IslandMath.CELL_SIZE > minDistance + 3000)) {
                break;
            }
        }

        if (!allUnvisited.isEmpty()) {
            java.util.List<IslandMath.IslandData> validCandidates = new java.util.ArrayList<>();
            double maxAllowedDistance = minDistance + 400.0;

            for (IslandMath.IslandData island : allUnvisited) {
                double deltaX = island.centerX - originX;
                double deltaZ = island.centerZ - originZ;
                double dist = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

                if (dist <= maxAllowedDistance) {
                    validCandidates.add(island);
                }
            }

            IslandMath.IslandData chosen = validCandidates.get(level.random.nextInt(validCandidates.size()));
            tag.putInt("TargetCellX", chosen.cx);
            tag.putInt("TargetCellZ", chosen.cz);

        } else {
            tag.putInt("TargetCellX", cellX);
            tag.putInt("TargetCellZ", cellZ);
        }
    }

    private long getIslandHash(int cx, int cz) {
        return ((long) cx & 0xFFFFFFFFL) | (((long) cz & 0xFFFFFFFFL) << 32);
    }
}