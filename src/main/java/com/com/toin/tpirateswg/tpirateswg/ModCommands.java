package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("logpose")
                .then(Commands.literal("info").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();
                    if (!(stack.getItem() instanceof LoguePoseItem)) {
                        player.sendSystemMessage(Component.literal("§cVocê precisa segurar o Log Pose na mão principal!"));
                        return 0;
                    }
                    CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                    CompoundTag tag = data.copyTag();

                    long[] visited = tag.contains("Visited") ? tag.getLongArray("Visited") : new long[0];

                    player.sendSystemMessage(Component.literal("§e--- Status do Log Pose ---"));

                    if (tag.contains("TargetCellX")) {
                        int targetCx = tag.getInt("TargetCellX");
                        int targetCz = tag.getInt("TargetCellZ");
                        IslandMath.IslandData targetIsland = new IslandMath.IslandData(targetCx, targetCz);

                        player.sendSystemMessage(Component.literal("Alvo Atual: Célula (" + targetCx + ", " + targetCz + ")"));
                        player.sendSystemMessage(Component.literal("§bCoordenadas do Alvo: X: " + targetIsland.centerX + " | Z: " + targetIsland.centerZ));
                    } else {
                        player.sendSystemMessage(Component.literal("Alvo Atual: Nenhum (Buscando...)"));
                    }

                    if (tag.contains("RechargeStart")) {
                        long startTick = tag.getLong("RechargeStart");
                        long duration = tag.getLong("RechargeDuration");
                        long elapsed = player.level().getGameTime() - startTick;
                        long remainingTicks = duration - elapsed;
                        if (remainingTicks < 0) remainingTicks = 0;
                        long minutos = remainingTicks / 1200;
                        player.sendSystemMessage(Component.literal("Tempo Restante: " + remainingTicks + " ticks (" + minutos + " minutos)"));
                    } else if (tag.contains("RechargeDuration")) {
                        long duration = tag.getLong("RechargeDuration");
                        long minutos = duration / 1200;
                        player.sendSystemMessage(Component.literal("Pausado! Tempo Restante: " + duration + " ticks (" + minutos + " minutos)"));
                    } else {
                        player.sendSystemMessage(Component.literal("Status: Viajando..."));
                    }

                    player.sendSystemMessage(Component.literal("Ilhas já visitadas: " + visited.length));
                    player.sendSystemMessage(Component.literal(" "));

                    // ESCANEAMENTO DE ILHAS PRÓXIMAS
                    int px = player.getBlockX();
                    int pz = player.getBlockZ();
                    int cellX = Math.floorDiv(px, IslandMath.CELL_SIZE);
                    int cellZ = Math.floorDiv(pz, IslandMath.CELL_SIZE);

                    player.sendSystemMessage(Component.literal("§6--- Ilhas Próximas à sua região ---"));
                    int count = 0;
                    for (int cx = cellX - 1; cx <= cellX + 1; cx++) {
                        for (int cz = cellZ - 1; cz <= cellZ + 1; cz++) {
                            IslandMath.IslandData iso = new IslandMath.IslandData(cx, cz);
                            double dist = Math.sqrt(Math.pow(px - iso.centerX, 2) + Math.pow(pz - iso.centerZ, 2));
                            player.sendSystemMessage(Component.literal("Ilha " + cx + "," + cz + " -> §aX: " + iso.centerX + " | Z: " + iso.centerZ + " §f(Dist: " + (int)dist + " blocos)"));
                            count++;
                        }
                    }
                    player.sendSystemMessage(Component.literal("Total detectado: " + count + " ilhas na região."));

                    return 1;
                }))
                .then(Commands.literal("recharge").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();
                    if (stack.getItem() instanceof LoguePoseItem) {
                        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                        CompoundTag tag = data.copyTag();

                        if (tag.contains("RechargeStart") || tag.contains("RechargeDuration")) {
                            tag.putLong("RechargeDuration", 0);
                            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                            player.sendSystemMessage(Component.literal("§aLog Pose forçado a recarregar totalmente!"));
                        } else {
                            player.sendSystemMessage(Component.literal("O Log Pose não está recarregando no momento."));
                        }
                    }
                    return 1;
                }))
                .then(Commands.literal("clear").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ItemStack stack = player.getMainHandItem();
                    if (stack.getItem() instanceof LoguePoseItem) {
                        stack.set(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                        stack.remove(DataComponents.LODESTONE_TRACKER);
                        player.sendSystemMessage(Component.literal("§cMemória do Log Pose apagada!"));
                    }
                    return 1;
                }))
                // ==========================================
                // NOVO COMANDO: /logpose settime <minutos>
                // ==========================================
                .then(Commands.literal("settime")
                        .then(Commands.argument("minutos", IntegerArgumentType.integer(0))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int minutos = IntegerArgumentType.getInteger(context, "minutos");
                                    ItemStack stack = player.getMainHandItem();

                                    if (stack.getItem() instanceof LoguePoseItem) {
                                        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                                        CompoundTag tag = data.copyTag();

                                        long novosTicks = minutos * 1200L;

                                        if (tag.contains("RechargeStart")) {
                                            // Se estiver gravando ativamente, a gente reinicia o cronômetro pra "agora"
                                            // e define a duração para ser exatamente o tempo novo solicitado.
                                            tag.putLong("RechargeStart", player.level().getGameTime());
                                            tag.putLong("RechargeDuration", novosTicks);

                                            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                                            player.sendSystemMessage(Component.literal("§aTempo restante do Log Pose definido para " + minutos + " minuto(s)."));
                                        } else if (tag.contains("RechargeDuration")) {
                                            // Se estiver pausado, é só trocar a memória do tempo pausado
                                            tag.putLong("RechargeDuration", novosTicks);

                                            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                                            player.sendSystemMessage(Component.literal("§aTempo do Log Pose pausado definido para " + minutos + " minuto(s)."));
                                        } else {
                                            player.sendSystemMessage(Component.literal("§cO Log Pose não está gravando nenhuma ilha no momento."));
                                        }
                                    } else {
                                        player.sendSystemMessage(Component.literal("§cVocê precisa segurar o Log Pose na mão principal!"));
                                    }
                                    return 1;
                                })
                        )
                )
        );
    }
}