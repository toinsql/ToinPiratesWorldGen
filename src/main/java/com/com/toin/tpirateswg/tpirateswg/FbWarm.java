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

    private static boolean running;

    /**
     * A abertura espera classe por classe, quase sempre numa linha so, enquanto as outras sobram. Aqui as que ela vai pedir daqui a pouco, na ordem em que
     * pede, sao abertas antes, ao lado. Comeca quando o jogo assume: nessa hora as listas de remendos dos mods ja foram todas lidas.
     *
     * So entra classe que nenhum remendo toca, e isso depende da floodborn-largada: uma linha que segura uma classe e espera a trava dos remendos, ou outra
     * classe, pode travar o jogo para sempre, porque quem ela espera as vezes pede essa mesma classe. Sem a largada nada e adiantado.
     */
    public static synchronized void early() {
        int cores = Runtime.getRuntime().availableProcessors();
        if (running || cores < 4 || net.neoforged.fml.loading.FMLEnvironment.dist != Dist.CLIENT || Boolean.getBoolean("tpirateswg.semAquecer")) return;
        running = true;
        java.lang.reflect.Field gate; var open = java.util.concurrent.ConcurrentHashMap.<String>newKeySet();
        try {
            var carrier = Class.forName("cpw.mods.modlauncher.ClassTransformer");
            carrier.getField("largada$abertas").set(null, open); gate = carrier.getField("largada$livres");
        } catch (ReflectiveOperationException | LinkageError plain) { com.mojang.logging.LogUtils.getLogger().info("Abertura sem adiantar classes: {}", plain.toString()); return; }
        int hands = Integer.getInteger("tpirateswg.aquecedores", cores < 8 ? 1 : 2);
        var boss = new Thread(() -> {
            String[] names;
            try (var in = FbWarm.class.getResourceAsStream("/tpirateswg_abertura.txt")) {
                if (in == null) return;
                names = new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R");
            } catch (java.io.IOException e) { return; }
            long from = System.nanoTime();
            // Aqui esta linha ainda nao segura classe nenhuma, entao pode esperar pela trava a vontade.
            var free = new java.util.HashSet<String>(names.length * 2); var order = new java.util.ArrayList<String>(names.length);
            try {
                var now = org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment(); var mixin = (org.spongepowered.asm.mixin.transformer.IMixinTransformer) now.getActiveTransformer();
                for (var n : names) if (!mixin.couldTransformClass(now, n) && free.add(n)) order.add(n);
                gate.set(null, java.util.Collections.unmodifiableSet(free));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { com.mojang.logging.LogUtils.getLogger().warn("Abertura sem adiantar classes: {}", e.toString()); return; }
            long sorted = System.nanoTime();
            var loader = FbWarm.class.getClassLoader(); var next = new java.util.concurrent.atomic.AtomicInteger(); var left = new java.util.concurrent.atomic.AtomicInteger(hands); var late = new java.util.concurrent.atomic.AtomicInteger();
            for (int h = 0; h < hands; h++) {
                var t = new Thread(() -> {
                    // So abre, nao inicia: nada do mod roda fora de hora.
                    for (int i; (i = next.getAndIncrement()) < order.size(); ) if (!ahead(order.get(i), loader, open, 0)) late.incrementAndGet();
                    if (left.decrementAndGet() == 0) com.mojang.logging.LogUtils.getLogger().info("Classes da abertura: {} adiantadas em {} ms, {} remendadas e {} que dependem delas ficaram para depois; separar levou {} ms",
                        order.size() - late.get(), (System.nanoTime() - sorted) / 1_000_000, names.length - order.size(), late.get(), (sorted - from) / 1_000_000);
                }, "FLOODBORN abertura " + (h + 1));
                t.setDaemon(true); t.start();
            }
        }, "FLOODBORN lista da abertura");
        boss.setDaemon(true); boss.start();
    }

    /** Abre uma classe. Se a largada disser que a mae ou uma interface ainda nao esta aberta, abre aquela antes, sem segurar esta. */
    private static boolean ahead(String name, ClassLoader loader, java.util.Set<String> open, int deep) {
        for (int go = 0; go < 2; go++) try { Class.forName(name, false, loader); open.add(name.replace('.', '/')); return true; }
        catch (LinkageError e) {
            var why = e.getMessage();
            if (go > 0 || deep > 12 || why == null || !why.startsWith("FLOODBORN falta ")) return false;
            for (var n : why.substring(16).split(" ")) if (!ahead(n.replace('/', '.'), loader, open, deep + 1)) return false;
        } catch (Throwable missing) { return false; }
        return false;
    }

    @SubscribeEvent static void title(ScreenEvent.Init.Post e) {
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
