package com.com.toin.tpirateswg.tpirateswg;

import java.nio.charset.StandardCharsets;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Entrar no mundo parava o jogo por segundos porque milhares de classes dos mods so eram abertas na primeira vez que faziam falta.
 * Aqui elas sao abertas na tela de titulo, numa linha de baixa prioridade. Nada e executado: so carregado (sem inicializar).
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbWarm {
    private static boolean began;
    static volatile String state = "nao comecou";

    private FbWarm() {}

    @SubscribeEvent static void title(ScreenEvent.Init.Post e) {
        // O jogo so poe a linha do desenho na frente em PC com mais de 4 nucleos; nos outros o compilador e a limpeza do Java passavam por cima dela.
        if (Thread.currentThread().getPriority() < Thread.MAX_PRIORITY) Thread.currentThread().setPriority(Thread.MAX_PRIORITY);
        if (began || !(e.getScreen() instanceof TitleScreen) || Boolean.getBoolean("tpirateswg.semAquecer")) return;
        began = true;
        var t = new Thread(FbWarm::run, "FLOODBORN aquecimento");
        t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
    }

    private static void run() {
        long from = System.nanoTime(); int ok = 0, no = 0;
        var loader = FbWarm.class.getClassLoader();
        try (var in = FbWarm.class.getResourceAsStream("/tpirateswg_aquece.txt")) {
            if (in == null) return;
            for (var name : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (name.isBlank()) continue;
                try { Class.forName(name, false, loader); ok++; } catch (Throwable missing) { no++; }
            }
        } catch (java.io.IOException e) { return; }
        state = ok + " classes, " + no + " ausentes, " + (System.nanoTime() - from) / 1000000 + " ms";
        com.mojang.logging.LogUtils.getLogger().info("Aquecimento: {}", state);
    }
}
