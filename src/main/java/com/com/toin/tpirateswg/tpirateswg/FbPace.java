package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * Guarda dos 60: olha o tempo dos quadros e, so quando falta folga, espalha o trabalho pesado para ele nao cair todo no mesmo quadro.
 * Com folga (nivel 0) o jogo desenha exatamente como sempre.
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbPace {
    public static final int TOP = 3;
    /** Chave geral, para medir com e sem na mesma cena; -1 deixa o nivel automatico. */
    public static volatile boolean on = true;
    static int fixed = -1;
    private static final float[] RING = new float[90];
    private static int at, filled, level, calm, wait;
    private static long last;
    private static boolean ticked, heavy, reuse;
    private static int streak;

    private FbPace() {}

    public static int level() { return !on ? 0 : fixed >= 0 ? fixed : level; }
    /** Este quadro ja carrega um tique do jogo, que e o trabalho que mais provoca engasgo. */
    public static boolean heavy() { return heavy; }
    /** O mar deste quadro pode usar a malha do quadro anterior. */
    public static boolean reuse() { return reuse; }
    private static Runnable held;
    private static Object heldIn;
    /** Trabalho do tique que pode esperar um quadro. Nunca se perde nem se acumula: se outro chegar antes, o guardado roda na hora. */
    public static void later(Object level, Runnable work) {
        release();
        if (level() == 0) { work.run(); return; }
        held = work; heldIn = level;
    }
    private static void release() { var w = held; held = null; if (w != null && Minecraft.getInstance().level == heldIn) w.run(); heldIn = null; }
    static void drawn(boolean again) { streak = again ? streak + 1 : 0; }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void tick(ClientTickEvent.Pre e) { ticked = true; }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void frame(RenderFrameEvent.Pre e) {
        long now = System.nanoTime();
        heavy = ticked; ticked = false;
        if (!heavy) release();
        float ms = last == 0 ? 0 : (now - last) / 1e6f;
        last = now;
        var mc = Minecraft.getInstance();
        if (on) FbScale.begin();
        if (mc.level == null || mc.isPaused() || !mc.isWindowActive() && fixed < 0 && System.getProperty("tpirateswg.roteiro") == null) { filled = 0; level = 0; reuse = false; FbScale.rest(); return; }
        int n = level();
        reuse = n > 0 && (heavy ? streak < (n > 1 ? 2 : 1) : n > 1 && streak < 1) && FbSeaMesh.age(now) + ms < (n > 2 ? 85 : n > 1 ? 60 : 40);
        // Paradas de verdade (carga, troca de mundo) nao dizem nada sobre a folga do PC.
        if (ms <= 0 || ms > 250) return;
        RING[at] = ms; at = (at + 1) % RING.length; if (filled < RING.length) filled++;
        if (filled < RING.length || ++wait < 30) return;
        wait = 0;
        FbScale.judge();
        int late = 0; float sum = 0;
        for (float f : RING) { sum += f; if (f > 15.6f) late++; }
        float mean = sum / RING.length;
        if (late > 6 && level < TOP) { level++; calm = 0; filled = 0; }
        else if (late <= 1 && mean < 11 && level > 0) { if (++calm > 14) { level--; calm = 0; filled = 0; } }
        else calm = 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void drawn(RenderFrameEvent.Post e) { if (on) FbScale.end(); }

    static String state() { return "folga nivel " + level() + (fixed >= 0 ? " fixo" : "") + ", escala do mundo " + FbScale.now() + ", video " + Math.round(FbScale.video() * 10) / 10. + " ms, malhas do mar repetidas " + FbSeaMesh.again + " de " + (FbSeaMesh.again + FbSeaMesh.built); }
}
