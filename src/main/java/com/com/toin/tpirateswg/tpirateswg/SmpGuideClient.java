package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;

final class SmpGuideClient {
    static void open(SmpCartography.Guide guide) {
        var client=Minecraft.getInstance();
        if (client.player!=null && !guide.pages().isEmpty())
            client.setScreen(new BookViewScreen(new BookViewScreen.BookAccess(guide.pages())));
    }
}
