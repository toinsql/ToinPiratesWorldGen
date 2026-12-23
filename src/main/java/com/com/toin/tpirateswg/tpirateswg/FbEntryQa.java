package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Teste da porta de entrada: menu, servidor ou mundo novo, senha errada, senha certa, volta sem digitar. Parado sem a propriedade. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbEntryQa {
    private static final String MODE = System.getProperty("tpirateswg.entrada", "");
    private static final String GOOD = "mar" + Integer.toHexString(MODE.hashCode()) + "xyz";
    private static int t, visit, inside, typed;
    private static boolean pressed;

    private FbEntryQa() {}

    private static void log(String s) { com.mojang.logging.LogUtils.getLogger().warn("ENTRADA {} | visita {} | {}", MODE, visit, s); }
    private static void shot(String n) { var mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, "entrada_" + MODE + "_" + visit + "_" + n + ".png", mc.getMainRenderTarget(), c -> {}); }
    private static void type(net.minecraft.client.gui.screens.Screen s, String text) { for (char c : text.toCharArray()) s.charTyped(c, 0); }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (MODE.isEmpty()) return;
        var mc = Minecraft.getInstance();
        t++;
        // "novidade": espera o aviso de atualizacao no menu e aceita.
        if (MODE.equals("novidade")) {
            if (!(mc.screen instanceof FbMenuScreen)) { if (t % 200 == 0 && mc.screen != null) for (var w : java.util.List.copyOf(mc.screen.children()).reversed()) if (w instanceof net.minecraft.client.gui.components.Button b && b.active) { b.onPress(); break; } return; }
            if (t % 40 == 0) log(FbUpdate.state + " " + FbUpdate.done + "/" + FbUpdate.total + " '" + FbUpdate.text() + "'");
            if (FbUpdate.state == FbUpdate.State.PRONTO && t % 60 == 0) { shot(pressed ? "fechando" : "aviso"); if (pressed) log("aceitou " + FbUpdate.finish()); pressed = true; }
            return;
        }
        if (mc.screen instanceof FbMenuScreen && !pressed && t > 100) {
            if (visit == 2) { log("fim"); mc.stop(); return; }
            pressed = true; inside = 0; typed = 0;
            shot("menu"); log("entrar"); FbMenu.enter(mc.screen, false);
        }
        if (t % 100 == 0 && !(mc.screen instanceof FbMenuScreen) && mc.level == null) { log("esperando em " + (mc.screen == null ? null : mc.screen.getClass().getName() + " \"" + mc.screen.getTitle().getString() + "\"") + " aviso " + mc.getOverlay()); if (t % 400 == 0) shot("espera");
            // Aviso de outro mod na primeira abertura: aperta o botao de quem leu, como a pessoa faria.
            if (t % 200 == 0 && mc.screen != null && !mc.screen.getClass().getName().startsWith("net.minecraft")) for (var w : java.util.List.copyOf(mc.screen.children()).reversed()) if (w instanceof net.minecraft.client.gui.components.Button b && b.active && b.visible && b.getMessage().getString().matches(".*(understand|later).*")) { log("aperta " + b.getMessage().getString()); b.onPress(); break; }
        }
        if (mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen && t % 40 == 0) { shot("caiu"); log("desconectado"); mc.stop(); }
        if (mc.level == null || mc.player == null) return;
        inside++;
        if (mc.screen instanceof FbLoginScreen s && inside % 40 == 0) {
            shot("senha" + typed);
            boolean wrong = visit == 1 && typed == 0;
            type(s, wrong ? "errada123" : GOOD); s.keyPressed(258, 0, 0); type(s, visit == 0 ? GOOD : "");
            log("digitou " + (wrong ? "errada" : "certa")); typed++;
            s.keyPressed(257, 0, 0);
        }
        // Na segunda visita apaga a chave guardada antes de entrar, para a tela aparecer de novo.
        if (inside == 300) { shot("dentro"); log("tela " + mc.screen + " vida " + mc.player.getHealth() + " em " + mc.player.blockPosition()); }
        if (inside == 700) {
            shot("fim"); log("tela " + mc.screen + " em " + mc.player.blockPosition() + " bioma " + mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("?"));
            if (visit == 0) try { java.nio.file.Files.deleteIfExists(FbMenu.folder().resolve("chaves.json")); } catch (java.io.IOException x) { log(x.toString()); }
            visit++; pressed = false; t = 0;
            mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.empty())); mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
        }
    }
}
