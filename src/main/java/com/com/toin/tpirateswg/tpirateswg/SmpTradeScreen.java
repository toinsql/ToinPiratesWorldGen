package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

/** Troca dentro da cena. O menu e o do jogo, entao preco, estoque, nivel e desconto continuam os mesmos. */
final class SmpTradeScreen extends AbstractContainerScreen<MerchantMenu> {
    private static final int BRASS = 0xDCA84B, CREAM = 0xEBE5D8, MUTED = 0x93A3B2, RED = 0xE0705E, GREEN = 0x9BDD8B;
    private static final int ROWS = 7;
    private int first, picked = -1, bought;
    private float age, glow;
    private boolean dragging;

    SmpTradeScreen(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 276;
        imageHeight = 166;
    }

    @Override protected void init() {
        super.init();
        leftPos = Math.max(4, width - imageWidth - Math.max(6, width / 40));
        topPos = (height - imageHeight) / 2;
    }

    @Override public void onClose() {
        super.onClose();
        // Volta para a conversa em vez de largar a pessoa no meio.
        if (SmpTalkClient.npc() != null) { SmpTalkClient.send("volta"); Minecraft.getInstance().setScreen(new SmpTalkScreen(new SmpTalk.Say(SmpTalkClient.npc().getId(), "", Component.empty(), java.util.List.of()))); }
    }

    @Override protected void containerTick() { age++; glow *= .85f; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { renderBg(g, partial, mx, my); }

    private int uses() { int n = 0; for (var o : menu.getOffers()) n += o.getUses(); return n; }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        SmpTalkClient.letterbox(g, partial);
        SmpTalkClient.sway(Mth.clamp((mx - width / 2f) / (width / 2f), -1, 1) * .5f, Mth.clamp((my - height / 2f) / (height / 2f), -1, 1) * .5f);
        super.render(g, mx, my, partial);
        int hit = row(mx, my);
        if (hit >= 0) {
            var o = menu.getOffers().get(hit);
            int x = mx - leftPos - 8;
            var stack = x < 24 ? o.getCostA() : x < 46 ? o.getCostB() : x > 62 ? o.getResult() : ItemStack.EMPTY;
            if (!stack.isEmpty()) g.renderTooltip(font, stack, mx, my);
        }
        renderTooltip(g, mx, my);
    }

    private int row(double mx, double my) {
        int i = (int) Math.floor((my - topPos - 20) / 20);
        return mx >= leftPos + 7 && mx < leftPos + 98 && i >= 0 && i < ROWS && i + first < menu.getOffers().size() ? i + first : -1;
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        float in = SmpQuestHud.out((age + partial) / 9);
        SmpTalkClient.nine(g, "panel", leftPos - 4, topPos - 4, imageWidth + 8, imageHeight + 8, 94, 91, 14, 27, 14, 14, in);
        g.fill(leftPos + 101, topPos + 24, leftPos + 102, topPos + imageHeight - 6, SmpQuestHud.alpha(0x425464, .8f * in));
        for (var slot : menu.slots) {
            boolean big = slot.index == 2;
            int pad = big ? 4 : 1, x = leftPos + slot.x - pad, y = topPos + slot.y - pad, size = 16 + pad * 2;
            g.setColor(1, 1, 1, in);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            g.blit(SmpTalkClient.art(big && glow > .1f ? "slot_hover" : "slot_empty"), x, y, size, size, 0, 0, 38, 38, 38, 38);
            g.setColor(1, 1, 1, 1);
        }
        arrow(g, leftPos + 189, topPos + 41, SmpQuestHud.alpha(BRASS, in), false);
        var offers = menu.getOffers();
        int done = uses();
        if (done > bought && age > 5) glow = 1;
        bought = done;
        first = Mth.clamp(first, 0, Math.max(0, offers.size() - ROWS));
        int hot = row(mx, my);
        for (int i = 0; i < ROWS && i + first < offers.size(); i++) {
            float t = SmpQuestHud.out((age + partial - 2 - i * 1.3f) / 8);
            if (t <= .02f) continue;
            var o = offers.get(i + first);
            int x = leftPos + 7 - Math.round((1 - t) * 24), y = topPos + 20 + i * 20;
            boolean on = i + first == picked, over = i + first == hot;
            SmpTalkClient.nine(g, on || over ? "btn_steel_hover" : "btn_steel", x, y, 91, 20, 60, 19, 8, 7, 8, 7, t * (o.isOutOfStock() ? .55f : 1));
            var cost = o.getCostA();
            g.renderItem(cost, x + 5, y + 2);
            g.renderItemDecorations(font, cost, x + 5, y + 2);
            // Desconto: o preco antigo riscado ao lado.
            if (o.getBaseCostA().getCount() != cost.getCount()) g.drawString(font, cost.getCount() < o.getBaseCostA().getCount() ? "↓" : "↑", x + 21, y + 2, SmpQuestHud.alpha(cost.getCount() < o.getBaseCostA().getCount() ? GREEN : RED, t), true);
            if (!o.getCostB().isEmpty()) { g.renderItem(o.getCostB(), x + 28, y + 2); g.renderItemDecorations(font, o.getCostB(), x + 28, y + 2); }
            arrow(g, x + 50, y + 7, SmpQuestHud.alpha(o.isOutOfStock() ? RED : BRASS, t), o.isOutOfStock());
            g.renderItem(o.getResult(), x + 69, y + 2);
            g.renderItemDecorations(font, o.getResult(), x + 69, y + 2);
        }
        if (offers.size() > ROWS) {
            int track = ROWS * 20, size = track * ROWS / offers.size(), y = topPos + 20 + (track - size) * first / (offers.size() - ROWS);
            g.fill(leftPos + 99, topPos + 20, leftPos + 101, topPos + 20 + track, SmpQuestHud.alpha(0x1B232C, .9f));
            g.fill(leftPos + 99, y, leftPos + 101, y + size, SmpQuestHud.alpha(BRASS, 1));
        }
    }

    private static void arrow(GuiGraphics g, int x, int y, int color, boolean cut) {
        g.fill(x, y + 2, x + 9, y + 4, color);
        for (int i = 0; i < 4; i++) g.fill(x + 8 + i, y - 1 + i, x + 9 + i, y + 7 - i, color);
        if (cut) { g.fill(x + 3, y - 2, x + 5, y + 8, color); }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        var npc = SmpTalkClient.npc();
        if (npc != null) {
            var t = SmpNpcSkins.title(npc);
            g.drawString(font, t.name(), 8, 5, 0xFF000000 | BRASS, false);
            int level = menu.getTraderLevel();
            String job = menu.showProgressBar() && level > 0 && level <= 5 ? t.job() + " · " + Component.translatable("merchant.level." + level).getString() : t.job();
            g.drawString(font, job, imageWidth - 8 - font.width(job), 5, 0xFF000000 | MUTED, false);
            if (menu.showProgressBar() && level < 5) {
                int from = VillagerData.getMinXpPerLevel(level), to = VillagerData.getMaxXpPerLevel(level), w = 102;
                float k = Mth.clamp((menu.getTraderXp() - from) / (float) Math.max(1, to - from), 0, 1), next = Mth.clamp((menu.getTraderXp() + menu.getFutureTraderXp() - from) / (float) Math.max(1, to - from), 0, 1);
                g.fill(136, 22, 136 + w, 25, 0xFF1B232C);
                g.fill(136, 22, 136 + Math.round(w * next), 25, 0xFF7B5E2B);
                g.fill(136, 22, 136 + Math.round(w * k), 25, 0xFF000000 | BRASS);
            }
        }
        g.drawString(font, playerInventoryTitle, 107, 73, 0xFF000000 | CREAM, false);
        if (picked >= 0 && picked < menu.getOffers().size() && menu.getOffers().get(picked).isOutOfStock()) g.drawString(font, "Acabou por hoje", 136, 60, 0xFF000000 | RED, false);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int i = row(mx, my);
        if (i >= 0) {
            picked = i;
            menu.setSelectionHint(i);
            menu.tryMoveItems(i);
            minecraft.getConnection().send(new ServerboundSelectTradePacket(i));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2f, .25f));
            return true;
        }
        dragging = mx >= leftPos + 97 && mx < leftPos + 103 && my >= topPos + 20 && my < topPos + 20 + ROWS * 20;
        return super.mouseClicked(mx, my, button);
    }

    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return super.mouseDragged(mx, my, button, dx, dy);
        first = (int) Math.round((my - topPos - 20) / (ROWS * 20) * (menu.getOffers().size() - ROWS));
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { first -= (int) Math.signum(sy); return true; }
}
