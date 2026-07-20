package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
public class LogPoseHUD {

    @SubscribeEvent
    public static void onRenderHUD(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        boolean inHotbar = false;
        ItemStack logPoseStack = ItemStack.EMPTY;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof LoguePoseItem) {
                inHotbar = true;
                logPoseStack = stack;
                break;
            }
        }

        boolean inMainHand = player.getMainHandItem().getItem() instanceof LoguePoseItem;
        boolean inOffHand = player.getOffhandItem().getItem() instanceof LoguePoseItem;

        if (inHotbar && !inMainHand && !inOffHand) {

            ItemPropertyFunction angleProp = ItemProperties.getProperty(logPoseStack, ResourceLocation.withDefaultNamespace("angle"));

            if (angleProp != null) {
                float angle = angleProp.call(logPoseStack, mc.level, player, 0);

                int frame = (int) Math.round(angle * 32.0f) % 32;
                if (frame < 0) frame += 32;

                String frameStr = String.format("%02d", frame);
                ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("tpirateswg", "textures/gui/hud/log_pose_" + frameStr + ".png");

                GuiGraphics graphics = event.getGuiGraphics();
                Font font = mc.font;

                int size = 100;
                int x = 10;
                int y = 10;

                graphics.blit(texture, x, y, 0, 0, size, size, size, size);

                CustomData customData = logPoseStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                CompoundTag tag = customData.copyTag();

                long[] visited = tag.contains("Visited") ? tag.getLongArray("Visited") : new long[0];
                String visitedText = "Ilhas Visitadas: " + visited.length;

                String statusText;
                int statusColor;

                // =========================================================
                // EXIBIÇÃO DA DETECÇÃO NO HUD (TEXTO LARANJA)
                // =========================================================
                if (tag.contains("DetectionStart")) {
                    long startTick = tag.getLong("DetectionStart");
                    long elapsed = mc.level.getGameTime() - startTick;
                    long secondsLeft = 5 - (elapsed / 20);
                    if (secondsLeft < 0) secondsLeft = 0;

                    statusText = "Detectando: " + secondsLeft + "s";
                    statusColor = 0xFFAA00; // Laranja/Gold
                } else if (tag.contains("RechargeStart")) {
                    long startTick = tag.getLong("RechargeStart");
                    long duration = tag.getLong("RechargeDuration");
                    long elapsed = mc.level.getGameTime() - startTick;
                    long remainingTicks = duration - elapsed;
                    if (remainingTicks < 0) remainingTicks = 0;
                    long minutes = remainingTicks / 1200;

                    statusText = "Gravando: " + minutes + "m";
                    statusColor = 0xFFFF55;
                } else if (tag.contains("RechargeDuration")) {
                    long duration = tag.getLong("RechargeDuration");
                    long minutes = duration / 1200;

                    statusText = "Pausado: " + minutes + "m";
                    statusColor = 0xFF5555;
                } else if (tag.contains("TargetCellX")) {
                    statusText = "Log Pose Fixado";
                    statusColor = 0x55FF55;
                } else {
                    statusText = "Buscando...";
                    statusColor = 0xAAAAAA;
                }

                int centerX = x + (size / 2);
                int textY = y + size + 5;

                graphics.drawCenteredString(font, visitedText, centerX, textY, 0xFFFFFF);
                graphics.drawCenteredString(font, statusText, centerX, textY + 12, statusColor);
            }
        }
    }
}