package com.com.toin.tpirateswg.tpirateswg;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.opengl.GL33;

/** Medidor do teste remoto: quadros, piores quadros, processador e video por trecho, tique do servidor e memoria. Parado custa uma comparacao. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbProbe {
    private static final int RING = 8, MOST = 220;
    private static final int[][] QUERY = new int[RING][];
    private static final String[][] LABEL = new String[RING][MOST];
    private static final int[] COUNT = new int[RING];
    private static final Map<String, long[]> COST = new HashMap<>();
    private static final List<Long> FRAMES = new ArrayList<>(), TICKS = new ArrayList<>();
    private static volatile boolean on;
    private static boolean open;
    private static int slot, passed;
    private static long until, before, last, start, work, gpu, clientTick, clientTicks, serverTick, gcTime, gcCount;
    private static String title = "";
    private static Runnable after;

    private FbProbe() {}

    static void run(String name, int seconds, Runnable then) {
        COST.clear(); FRAMES.clear(); synchronized (TICKS) { TICKS.clear(); }
        java.util.Arrays.fill(COUNT, 0);
        title = name; after = then; before = 0; passed = 0; work = gpu = clientTicks = 0; open = false;
        gcTime = gc(true); gcCount = gc(false);
        until = System.nanoTime() + seconds * 1_000_000_000L;
        on = true;
    }

    private static long gc(boolean time) {
        long n = 0;
        for (var b : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) if (!b.getName().contains("Concurrent") && !b.getName().contains("Cycles")) n += time ? b.getCollectionTime() : b.getCollectionCount();
        return n;
    }

    /** Fecha o trecho que vinha correndo e lhe da nome. */
    static void mark(String label) {
        if (!on || !open || COUNT[slot] >= MOST) return;
        long now = System.nanoTime();
        int n = COUNT[slot];
        var names = LABEL[slot];
        if (label != null) for (int i = n - 1; i > 0; i--) if (names[i] == null) names[i] = label;
        names[n] = label;
        CPU[slot][n] = now;
        GL33.glQueryCounter(QUERY[slot][n], GL33.GL_TIMESTAMP);
        COUNT[slot]++;
    }
    private static final long[][] CPU = new long[RING][MOST];

    /** Em volta de um trecho nosso. */
    static void begin() { if (on) mark(null); }
    static void end(String label) {
        if (!on || !open || COUNT[slot] >= MOST) return;
        int n = COUNT[slot];
        LABEL[slot][n] = label;
        CPU[slot][n] = System.nanoTime();
        GL33.glQueryCounter(QUERY[slot][n], GL33.GL_TIMESTAMP);
        COUNT[slot]++;
    }

    private static void collect(int s) {
        int n = COUNT[s];
        if (n < 2) return;
        long a = GL33.glGetQueryObjectui64(QUERY[s][0], GL33.GL_QUERY_RESULT), first = a;
        for (int i = 1; i < n; i++) {
            long b = GL33.glGetQueryObjectui64(QUERY[s][i], GL33.GL_QUERY_RESULT);
            var c = COST.computeIfAbsent(LABEL[s][i] == null ? "resto" : LABEL[s][i], k -> new long[2]);
            c[0] += CPU[s][i] - CPU[s][i - 1];
            c[1] += Math.max(0, b - a);
            a = b;
        }
        gpu += a - first;
        COUNT[s] = 0;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST) static void pre(RenderFrameEvent.Pre e) {
        if (!on) return;
        long now = System.nanoTime();
        if (before != 0) FRAMES.add(now - before);
        before = now;
        if (now > until) { for (int i = 0; i < RING; i++) collect(i); on = false; open = false; report(); return; }
        slot = (slot + 1) % RING;
        if (QUERY[slot] == null) { QUERY[slot] = new int[MOST]; GL33.glGenQueries(QUERY[slot]); }
        collect(slot);
        open = true;
        start = now;
        mark("inicio");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void post(RenderFrameEvent.Post e) {
        if (!on || !open) return;
        mark("fim do quadro");
        work += System.nanoTime() - start;
        passed++;
        open = false;
    }

    private static String name(Object o) { String s = o.toString(); return s.startsWith("minecraft:") ? s.substring(10) : s; }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void stage(RenderLevelStageEvent e) { if (on) mark(name(e.getStage())); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void staged(RenderLevelStageEvent e) { if (on) mark("mods em " + name(e.getStage())); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void gui(RenderGuiEvent.Pre e) { if (on) mark("mundo, mao e pos"); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void guiOpen(RenderGuiEvent.Pre e) { if (on) mark("hud antes"); }
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true) static void layer(RenderGuiLayerEvent.Post e) { if (on) mark("hud " + name(e.getName())); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void guiShut(RenderGuiEvent.Post e) { if (on) mark("hud resto"); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void guiDone(RenderGuiEvent.Post e) { if (on) mark("hud mods"); }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void tick(ClientTickEvent.Pre e) { clientTick = System.nanoTime(); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void ticked(ClientTickEvent.Post e) { if (on) clientTicks += System.nanoTime() - clientTick; }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void serverPre(ServerTickEvent.Pre e) { serverTick = System.nanoTime(); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void serverPost(ServerTickEvent.Post e) { if (on) synchronized (TICKS) { TICKS.add(System.nanoTime() - serverTick); } }

    private static void report() {
        var mc = Minecraft.getInstance();
        var f = FRAMES.stream().sorted((a, b) -> Long.compare(b, a)).toList();
        int n = Math.max(1, f.size()), worst = Math.max(1, n / 100);
        double sum = f.stream().mapToLong(x -> x).sum() / 1e6, bad = f.stream().limit(worst).mapToLong(x -> x).sum() / 1e6 / worst;
        List<Long> t;
        synchronized (TICKS) { t = TICKS.stream().sorted().toList(); }
        int p = Math.max(1, passed);
        FbRemoteQa.log(String.format(Locale.ROOT, "MEDIDA %s | %dx%d | fps %.1f | 1%% piores %.1f | pior quadro %.0f ms | acima de 50 ms %d | processador %.2f ms | tiques do cliente %.2f ms por quadro | video %.2f ms | servidor %.1f ms, 95%% %.1f, pior %.0f | lixo %d vezes %d ms | memoria java %d MB de %d | processo %d MB",
                title, mc.getWindow().getWidth(), mc.getWindow().getHeight(), n * 1000 / Math.max(.001, sum), 1000 / Math.max(.001, bad), f.isEmpty() ? 0 : f.getFirst() / 1e6, f.stream().filter(x -> x > 50_000_000).count(), work / 1e6 / p, clientTicks / 1e6 / p, gpu / 1e6 / p,
                t.stream().mapToLong(x -> x).average().orElse(0) / 1e6, t.isEmpty() ? 0 : t.get(t.size() * 95 / 100) / 1e6, t.isEmpty() ? 0 : t.getLast() / 1e6, gc(false) - gcCount, gc(true) - gcTime, heap(), Runtime.getRuntime().maxMemory() >> 20, resident()));
        var out = new StringBuilder("TRECHOS " + title + " (processador / video, ms por quadro)");
        COST.entrySet().stream().sorted((a, b) -> Long.compare(Math.max(b.getValue()[0], b.getValue()[1]), Math.max(a.getValue()[0], a.getValue()[1]))).limit(34)
                .forEach(e -> out.append(String.format(Locale.ROOT, " | %s %.2f/%.2f", e.getKey(), e.getValue()[0] / 1e6 / p, e.getValue()[1] / 1e6 / p)));
        FbRemoteQa.log(out.toString());
        var go = after; after = null;
        if (go != null) go.run();
    }

    static long heap() { var r = Runtime.getRuntime(); return r.totalMemory() - r.freeMemory() >> 20; }
    /** Memoria real do processo, perguntada ao Windows. */
    static long resident() {
        try {
            var p = new ProcessBuilder("tasklist", "/FI", "PID eq " + ProcessHandle.current().pid(), "/FO", "CSV", "/NH").redirectErrorStream(true).start();
            var line = new String(p.getInputStream().readAllBytes()).strip().split("\"");
            return Long.parseLong(line[line.length - 1].replaceAll("[^0-9]", "")) >> 10;
        } catch (Exception e) { return -1; }
    }
    /** Copia da memoria viva em arquivo, para descobrir quem segura o que. */
    static void dump(String name) {
        try {
            var at = Minecraft.getInstance().gameDirectory.toPath().resolve("medidas/" + name + ".hprof"); Files.deleteIfExists(at);
            java.lang.management.ManagementFactory.getPlatformMXBean(com.sun.management.HotSpotDiagnosticMXBean.class).dumpHeap(at.toAbsolutePath().toString(), true);
            FbRemoteQa.log("despejo " + (Files.size(at) >> 20) + " MB");
        } catch (Exception e) { FbRemoteQa.log("despejo " + e); }
    }

    /** Onde uma linha de execucao gasta o tempo, em arquivo: metodos do topo, metodos por dentro e o mod dono. */
    static void sample(Thread t, String name, int seconds, Runnable then) {
        var worker = new Thread(() -> {
            var self = new HashMap<String, Integer>(); var in = new HashMap<String, Integer>(); var owner = new HashMap<String, Integer>(); var raw = new HashMap<String, Integer>();
            int busy = 0, all = 0;
            long end = System.nanoTime() + seconds * 1_000_000_000L;
            while (System.nanoTime() < end) {
                var s = t.getStackTrace(); all++;
                boolean idle = s.length == 0;
                for (var x : s) { String m = x.getMethodName(); if (m.equals("waitUntilNextTick") || m.equals("limitDisplayFPS")) idle = true; }
                if (!idle) {
                    busy++;
                    var once = new HashSet<String>(); String who = null, top = null;
                    for (var x : s) {
                        String c = x.getClassName(), m = x.getMethodName(), k = c.substring(c.lastIndexOf('.') + 1) + "." + m;
                        if (once.add(k)) in.merge(k, 1, Integer::sum);
                        if (top == null) { top = k; self.merge(k, 1, Integer::sum); }
                        if (who == null) who = mod(c, m);
                    }
                    owner.merge(who == null ? "minecraft" : who, 1, Integer::sum);
                    var line = new StringBuilder(); for (int i = s.length - 1; i >= 0; i--) { String c = s[i].getClassName(); line.append(c.substring(c.lastIndexOf('.') + 1)).append('.').append(s[i].getMethodName()).append(';'); }
                    raw.merge(line.toString(), 1, Integer::sum);
                }
                try { Thread.sleep(4); } catch (InterruptedException e) { return; }
            }
            var out = new StringBuilder(name + " amostras " + all + " ocupado " + busy * 100 / Math.max(1, all) + "%\n");
            int n = Math.max(1, busy);
            for (var part : List.of(Map.entry("DONOS", owner), Map.entry("POR DENTRO", in), Map.entry("NO TOPO", self))) {
                out.append("== ").append(part.getKey()).append('\n');
                part.getValue().entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(part.getKey().equals("POR DENTRO") ? 260 : 60).forEach(e -> out.append(String.format(Locale.ROOT, "%5.1f%% %s%n", e.getValue() * 100. / n, e.getKey())));
            }
            try { Files.createDirectories(Minecraft.getInstance().gameDirectory.toPath().resolve("medidas")); Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("medidas/" + name + ".txt"), out); Files.writeString(Minecraft.getInstance().gameDirectory.toPath().resolve("medidas/" + name + ".pilhas"), raw.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).collect(java.util.stream.Collectors.joining("\n"))); } catch (java.io.IOException e) { FbRemoteQa.log(e.toString()); }
            if (then != null) then.run();
        }, "amostras");
        worker.setDaemon(true);
        worker.start();
    }

    private static String mod(String c, String m) {
        if (m.contains("$")) { var p = m.split("\\$"); if (p.length >= 3 && (p[0].equals("handler") || p[0].startsWith("redirect") || p[0].startsWith("wrap") || p[0].startsWith("modify") || p[0].equals("localvar") || p[0].equals("constant"))) return "mixin " + (p.length > 3 ? p[2] : p[1]) + "." + p[p.length - 1]; }
        if (c.startsWith("java.") || c.startsWith("jdk.") || c.startsWith("sun.") || c.startsWith("net.minecraft.") || c.startsWith("com.mojang.") || c.startsWith("org.lwjgl.") || c.startsWith("it.unimi") || c.startsWith("net.neoforged") || c.startsWith("com.google") || c.startsWith("org.joml") || c.startsWith("io.netty") || c.startsWith("cpw.") || c.startsWith("org.apache") || c.startsWith("com.llamalad7") || c.startsWith("org.spongepowered")) return null;
        var p = c.split("\\."); return String.join(".", java.util.Arrays.copyOf(p, Math.min(p.length - 1, 4)));
    }

    /** Memoria viva depois de uma limpeza completa e as classes que mais ocupam. */
    static void memory(String name) {
        System.gc();
        long used = heap(), direct = 0;
        for (var b : java.lang.management.ManagementFactory.getPlatformMXBeans(java.lang.management.BufferPoolMXBean.class)) direct += b.getMemoryUsed() >> 20;
        FbRemoteQa.log("MEMORIA " + name + " viva " + used + " MB, fora do java " + direct + " MB, processo " + resident() + " MB, classes " + java.lang.management.ManagementFactory.getClassLoadingMXBean().getLoadedClassCount() + ", metaspace " + (java.lang.management.ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage().getUsed() >> 20) + " MB");
        try {
            var text = (String) java.lang.management.ManagementFactory.getPlatformMBeanServer().invoke(new javax.management.ObjectName("com.sun.management:type=DiagnosticCommand"), "gcClassHistogram", new Object[]{new String[0]}, new String[]{String[].class.getName()});
            var at = Minecraft.getInstance().gameDirectory.toPath().resolve("medidas"); Files.createDirectories(at);
            Files.writeString(at.resolve("classes_" + name + ".txt"), text.lines().limit(400).collect(java.util.stream.Collectors.joining("\n")));
        } catch (Exception e) { FbRemoteQa.log("classes " + e); }
    }
}
