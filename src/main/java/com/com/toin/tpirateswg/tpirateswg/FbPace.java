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
    /** So para medir com e sem: devolve as passadas de tela inteira que nao mudam nada. */
    public static boolean passes;
    private static final float[] RING = new float[90];
    private static int at, filled, level, calm, wait;
    private static long last, from;
    /** Tempo gasto de verdade no tique e no desenho desde o quadro anterior, sem a espera do limite de quadros. */
    private static float work, load;
    private static boolean ticked, heavy, reuse;
    private static int streak;

    private FbPace() {}

    public static int level() { return !on || !FbGraphics.on(FbGraphics.Opt.GUARDA) ? 0 : fixed >= 0 ? fixed : level; }
    /** Este quadro ja carrega um tique do jogo, que e o trabalho que mais provoca engasgo. */
    public static boolean heavy() { return heavy; }
    /** O mar deste quadro pode usar a malha do quadro anterior. */
    public static boolean reuse() { return reuse && !SmpLodClient.shaderpack(); }
    private static Runnable held;
    private static Object heldIn;
    /** Trabalho do tique que pode esperar um quadro. Nunca se perde nem se acumula: se outro chegar antes, o guardado roda na hora. */
    public static void later(Object level, Runnable work) {
        release();
        if (level() == 0) { work.run(); return; }
        held = work; heldIn = level;
    }
    private static void release() {
        var w = held; var mc = Minecraft.getInstance(); held = null;
        // Ao sair do mundo o jogador some antes do mundo: ali o trabalho guardado ja nao serve.
        if (w != null && mc.level == heldIn && mc.player != null && mc.gameMode != null) w.run();
        heldIn = null;
    }
    static void drawn(boolean again) { streak = again ? streak + 1 : 0; }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void tick(ClientTickEvent.Pre e) { ticked = true; from = System.nanoTime(); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void tock(ClientTickEvent.Post e) { work += (System.nanoTime() - from) / 1e6f; }

    /** Intervalo que o limite de quadros ou a sincronia vertical ja impoem, em ms; 0 sem limite. */
    private static float period(Minecraft mc) {
        int cap = mc.options.framerateLimit().get(), rate = mc.options.enableVsync().get() ? mc.getWindow().getRefreshRate() : 0;
        return Math.max(cap < 260 && cap > 0 ? 1000f / cap : 0, rate > 0 ? 1000f / rate : 0);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void frame(RenderFrameEvent.Pre e) {
        long now = System.nanoTime();
        heavy = ticked; ticked = false;
        if (!heavy) release();
        float ms = last == 0 ? 0 : (now - last) / 1e6f;
        last = from = now;
        load += (work - load) * .03f; work = 0;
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
        // Quem joga preso em 60 tem todo quadro com 16,7 ms: atraso ali e perder a vez, e folga e o trabalho caber de sobra.
        float period = period(mc), limit = Math.max(15.6f, period * 1.2f);
        int late = 0; float sum = 0;
        for (float f : RING) { sum += f; if (f > limit) late++; }
        float mean = sum / RING.length;
        if (late > 6 && level < TOP) { level++; calm = 0; filled = 0; }
        else if (late <= 1 && level > 0 && (mean < 11 || period > 11 && load < 9.5f && FbScale.video() < 11)) { if (++calm > 14) { level--; calm = 0; filled = 0; } }
        else calm = 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void drawn(RenderFrameEvent.Post e) { if (on) FbScale.end(); work += (System.nanoTime() - from) / 1e6f; }

    @SubscribeEvent static void debug(net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.DebugText e) { if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) e.getLeft().add("Floodborn: " + FbProfile.title() + ", " + state()); }

    static String state() { return "folga nivel " + level() + (fixed >= 0 ? " fixo" : "") + ", escala do mundo " + FbScale.now() + ", video " + Math.round(FbScale.video() * 10) / 10. + " ms, trabalho " + Math.round(load * 10) / 10. + " ms, malhas do mar repetidas " + FbSeaMesh.again + " de " + (FbSeaMesh.again + FbSeaMesh.built); }
}
