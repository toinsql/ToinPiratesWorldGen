package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public class LogPoseHUD {
    private static final int TEXTURE_SIZE = 81;
    private static final int TRIPLE_WIDTH = 148;
    private static final int TRIPLE_HEIGHT = 67;
    private static final int NEEDLE_SIZE = 36;

    @SubscribeEvent
    public static void onRenderHUD(RenderGuiEvent.Post event) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.level == null || client.options.hideGui || SmpTalkClient.active()) return;
        ItemStack stack = equipped(player);
        if (!(stack.getItem() instanceof LoguePoseItem pose)) return;

        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var graphics = event.getGuiGraphics();
        int visited = data.getLongArray("Visited").length;
        var targets = data.getList(LoguePoseItem.DESTINATIONS, Tag.TAG_COMPOUND);
        var sea = pose.sea();
        int x = 10;
        int y = 10;
        int center;
        int labels;
        if (pose.heads() == 1) {
            int frame = ExampleModClient.frame(stack, client.level, player, 0);
            var texture = sprite("gui/hud/" + sea.spritePrefix + ExampleModClient.frameName(frame));
            graphics.blit(texture, x, y, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
            center = x + TEXTURE_SIZE / 2;
            labels = y + TEXTURE_SIZE + 5;
        } else {
            var housing = sprite("gui/hud/" + sea.spritePrefix + "triple");
            graphics.blit(housing, x, y, 0, 0, TRIPLE_WIDTH, TRIPLE_HEIGHT, TRIPLE_WIDTH, TRIPLE_HEIGHT);
            for (int i = 0; i < 3; i++) {
                int frame = ExampleModClient.frame(stack, client.level, player, i);
                var needle = sprite("item/triple_needle_" + ExampleModClient.frameName(frame));
                graphics.blit(needle, x + 29 + i * 45 - NEEDLE_SIZE / 2, y + 34 - NEEDLE_SIZE / 2,
                        NEEDLE_SIZE, NEEDLE_SIZE, 0, 0, 32, 32, 32, 32);
            }
            center = x + TRIPLE_WIDTH / 2;
            labels = y + TRIPLE_HEIGHT + 4;
        }

        Component status;
        int color;
        long seconds = (LoguePoseItem.remaining(data, client.level.getGameTime()) + 19) / 20;
        if (data.contains("RechargeStart")) {
            status = Component.translatable("logpose.hud.recording", seconds);
            color = 0xffff55;
        } else if (data.contains("RechargeDuration")) {
            status = Component.translatable("logpose.hud.paused", seconds);
            color = 0xff7777;
        } else if (!targets.isEmpty()) {
            status = Component.translatable("logpose.hud.targets", targets.size());
            color = 0x55ff55;
        } else {
            status = Component.translatable("logpose.hud.searching");
            color = 0xdddddd;
        }
        drawLabel(graphics, client, Component.translatable(pose.getDescriptionId()), center, labels, sea.labelColor);
        drawLabel(graphics, client, status, center, labels + 12, color);
        drawLabel(graphics, client, Component.translatable("logpose.hud.visited", visited), center, labels + 24, 0xffffff);
    }

    private static void drawLabel(GuiGraphics graphics, Minecraft client, Component text, int center, int y, int color) {
        int left = Math.max(4, center - client.font.width(text) / 2);
        graphics.drawString(client.font, text, left, y, color, true);
    }

    private static ItemStack equipped(net.minecraft.world.entity.player.Player player) {
        if (player.getMainHandItem().getItem() instanceof LoguePoseItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof LoguePoseItem) return player.getOffhandItem();
        for (int i = 0; i < 9; i++) {
            var candidate = player.getInventory().getItem(i);
            if (candidate.getItem() instanceof LoguePoseItem) return candidate;
        }
        return ItemStack.EMPTY;
    }

    private static ResourceLocation sprite(String name) {
        return ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/" + name + ".png");
    }
}

