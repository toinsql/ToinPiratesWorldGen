package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlUtil;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Quando o jogo passa um tempo abaixo de 30 quadros, anota em floodborn/desempenho.txt onde o computador gasta o tempo: 12 segundos de amostras, ate tres vezes por sessao.
 * So fala do desempenho: nada de nome, lugar ou conversa, e nada sai do computador.
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbReport {
    private static final int SECONDS = 12;
    private static int inside, slow, made, pause;
    private static volatile boolean busy;

    private FbReport() {}

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) { inside = slow = 0; return; }
        if (mc.isPaused() || !mc.isWindowActive()) { slow = 0; return; }
        // O primeiro minuto do mundo e carga, nao jogo.
        if (++inside < 1200 || made > 2 || busy || --pause > 0) return;
        slow = FbPace.mean() > 34 ? slow + 1 : Math.max(0, slow - 2);
        if (slow > 300) { slow = 0; pause = 6000; start(mc, "automatico"); }
    }

    static void start(Minecraft mc, String why) {
        if (busy) return;
        busy = true; made++;
        var draw = Thread.currentThread(); var local = mc.getSingleplayerServer(); var serve = local == null ? null : local.getRunningThread();
        String card = GlUtil.getRenderer() + " " + GlUtil.getOpenGLVersion(), state = FbPace.state();
        var head = String.format(Locale.ROOT, "== %s, %s, janela %dx%d, distancia %d, %s%n%s%nvideo: %s%n", why, FbProfile.title(), mc.getWindow().getWidth(), mc.getWindow().getHeight(), mc.options.getEffectiveRenderDistance(),
            local == null ? "servidor de fora" : String.format(Locale.ROOT, "mundo proprio, tique %.1f ms", local.getAverageTickTimeNanos() / 1e6), state, card);
        var worker = new Thread(() -> { try { write(head, draw, serve); } catch (Exception x) { com.mojang.logging.LogUtils.getLogger().warn("Relatorio de desempenho: {}", x.toString()); } finally { busy = false; } }, "Relatorio de desempenho");
        worker.setDaemon(true);
        worker.start();
    }

    private static final class Tally {
        final Thread of; int all, busy; final Map<String, Integer> owner = new HashMap<>(), in = new HashMap<>(), top = new HashMap<>();
        Tally(Thread of) { this.of = of; }
        void take() {
            var s = of.getStackTrace(); all++;
            if (s.length == 0) return;
            for (var x : s) { String m = x.getMethodName(); if (m.equals("waitUntilNextTick") || m.equals("limitDisplayFPS")) return; }
            busy++;
            var once = new HashSet<String>(); String who = null;
            for (int i = 0; i < s.length; i++) {
                String c = s[i].getClassName(), m = s[i].getMethodName(), k = c.substring(c.lastIndexOf('.') + 1) + "." + m;
                if (i == 0) top.merge(k, 1, Integer::sum);
                if (once.add(k)) in.merge(k, 1, Integer::sum);
                if (who == null) who = FbProbe.mod(c, m);
            }
            owner.merge(who == null ? "minecraft" : who, 1, Integer::sum);
        }
        void tell(StringBuilder out, String name) {
            out.append(String.format(Locale.ROOT, "%n-- %s: ocupada %d%% de %d amostras%n", name, busy * 100 / Math.max(1, all), all));
            for (var part : List.of(Map.entry("donos", owner), Map.entry("no topo", top), Map.entry("por dentro", in))) {
                out.append(part.getKey()).append(": ");
                part.getValue().entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(part.getKey().equals("por dentro") ? 220 : 45)
                    .forEach(x -> out.append(String.format(Locale.ROOT, "%.1f %s; ", x.getValue() * 100. / Math.max(1, busy), x.getKey())));
                out.append(System.lineSeparator());
            }
        }
    }

    private static long gc() { long n = 0; for (var b : ManagementFactory.getGarbageCollectorMXBeans()) n += Math.max(0, b.getCollectionTime()); return n; }

    private static void write(String head, Thread draw, Thread serve) throws Exception {
        var os = (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        var jit = ManagementFactory.getCompilationMXBean();
        var tallies = serve == null ? List.of(new Tally(draw)) : List.of(new Tally(draw), new Tally(serve));
        os.getCpuLoad(); os.getProcessCpuLoad();
        long gc = gc(), compiled = jit.getTotalCompilationTime(), began = System.nanoTime(), end = began + SECONDS * 1_000_000_000L;
        while (System.nanoTime() < end) { for (var t : tallies) t.take(); Thread.sleep(12); }
        var r = Runtime.getRuntime();
        var out = new StringBuilder(head);
        out.append(String.format(Locale.ROOT, "processador: %d linhas, computador todo %.0f%%, so o jogo %.0f%%%nmemoria: computador %d MB, livre %d MB; jogo usa %d de %d MB%nem %d s: limpeza de memoria %d ms, java traduzindo codigo %d ms%n",
            r.availableProcessors(), os.getCpuLoad() * 100, os.getProcessCpuLoad() * 100, os.getTotalMemorySize() >> 20, os.getFreeMemorySize() >> 20, r.totalMemory() - r.freeMemory() >> 20, r.maxMemory() >> 20,
            SECONDS, gc() - gc, jit.getTotalCompilationTime() - compiled));
        tallies.getFirst().tell(out, "desenho");
        if (tallies.size() > 1) tallies.get(1).tell(out, "servidor de dentro");
        out.append(System.lineSeparator());
        var file = FMLPaths.GAMEDIR.get().resolve("floodborn").resolve("desempenho.txt");
        Files.createDirectories(file.getParent());
        // So a ultima sessao interessa: o primeiro relatorio apaga os antigos.
        if (made < 2) Files.writeString(file, out); else Files.writeString(file, out, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        com.mojang.logging.LogUtils.getLogger().info("Relatorio de desempenho gravado em floodborn/desempenho.txt");
    }
}
