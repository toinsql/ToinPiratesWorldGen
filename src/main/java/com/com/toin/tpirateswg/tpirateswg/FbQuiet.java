package com.com.toin.tpirateswg.tpirateswg;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

/** Quando a tela e da historia, o resto dos avisos espera. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbQuiet {
    /** Propaganda e avisos de carregamento de outros mods, repetidos a cada entrada no mundo. */
    private static final String[] NOISE = {"Fishing Crates", "It is recommended you download", "To hide this notice, run /progressivestages", "To disable creative bypass entirely", "bypasses most ProgressiveStages locks"};
    private FbQuiet() {}
    public static boolean scene() { return FbScene.active() || FbKingsClient.on(); }
    public static boolean covered() { return FbKingsClient.covers(); }
    public static boolean jailed() { return !FbPerson.mine.state().isEmpty(); }
    public static boolean bar() { return scene() || FbDivineHud.on(); }

    @SubscribeEvent static void chat(ClientChatReceivedEvent.System event) {
        if (event.isOverlay()) return;
        String text = event.getMessage().getString();
        for (String n : NOISE) if (text.contains(n)) { event.setCanceled(true); return; }
    }
}
