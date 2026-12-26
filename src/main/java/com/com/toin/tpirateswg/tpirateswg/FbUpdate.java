package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.loading.FMLPaths;

/**
 * O pacote atualiza antes de o jogo abrir quando o lancador deixa. Se a novidade sai com o jogo aberto, o menu baixa, conta dez segundos, fecha,
 * troca os arquivos e o atualizador abre o jogo de novo. O menu procura ao aparecer (inclusive na volta de um servidor que reiniciou) e a cada cinco minutos.
 * So existe em instalacao do pacote: sem floodborn/atualizador.jar nada acontece.
 */
final class FbUpdate {
    enum State { NADA, OLHANDO, BAIXANDO, PRONTO, REINICIANDO, FALHA }

    static volatile State state = State.NADA;
    static volatile long done, total;
    private static final long COUNT = 10_000;
    private static volatile boolean running;
    private static long looked, seen, left = COUNT;
    /** So com clique: a pessoa adiou, ou o jogo ja reiniciou por esta versao e ela continua pendente. */
    private static volatile boolean manual;

    private FbUpdate() {}

    private static Path game() { return FMLPaths.GAMEDIR.get().toAbsolutePath(); }
    private static Path tool() { return game().resolve("floodborn/atualizador.jar"); }

    private static List<String> command(String... more) {
        var c = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString(), "-Dfile.encoding=UTF-8", "-jar", tool().toString(), game().toString()));
        c.addAll(List.of(more));
        return c;
    }

    static void look() {
        // Quem volta ao menu recebe a contagem inteira.
        left = COUNT; seen = 0;
        long now = System.nanoTime() / 1_000_000;
        if (running || state == State.PRONTO || state == State.REINICIANDO || looked != 0 && now - looked < 30_000 || !Files.exists(tool())) return;
        running = true; looked = now;
        state = State.OLHANDO;
        var t = new Thread(() -> {
            try {
                var p = new ProcessBuilder(command("--baixar")).redirectErrorStream(true).start();
                try (var in = p.inputReader(StandardCharsets.UTF_8)) {
                    for (String l; (l = in.readLine()) != null; ) {
                        String[] c = l.split("\t");
                        switch (c[0]) {
                            case "ANDOU" -> { done = Long.parseLong(c[1]); total = Long.parseLong(c[2]); state = State.BAIXANDO; }
                            case "PRONTO" -> { manual = c.length > 3 && c[3].equals("REPETIDO"); state = State.PRONTO; }
                            case "NADA" -> state = State.NADA;
                            case "FALHA" -> { state = State.FALHA; LogUtils.getLogger().warn("Atualizacao: {}", l); }
                            default -> { }
                        }
                    }
                }
                if (state == State.OLHANDO || state == State.BAIXANDO) state = State.FALHA;
            } catch (IOException | RuntimeException e) { state = State.FALHA; LogUtils.getLogger().warn("Atualizacao nao rodou: {}", e.toString()); }
            finally { running = false; }
        }, "floodborn-atualizacao");
        t.setDaemon(true);
        t.start();
    }

    static String text() {
        return switch (state) {
            case BAIXANDO -> "Baixando novidades: " + (total == 0 ? 0 : 100 * done / total) + "%";
            case PRONTO -> manual ? "Atualização pronta. Clique para reiniciar o jogo." : "Atualização pronta. O jogo reinicia em " + Math.max(1, (left + 999) / 1000) + " s (Esc deixa para depois)";
            case REINICIANDO -> "Reiniciando para atualizar...";
            case FALHA -> "Não deu para ver se há novidades.";
            default -> "";
        };
    }

    /** O menu chama a cada quadro. O tempo so conta com o menu na tela: abrir as opcoes ou entrar no mar para a contagem. */
    static void tick() {
        long now = System.nanoTime() / 1_000_000;
        if (state == State.PRONTO && !manual) {
            // Quadro que demorou (janela minimizada, carga) conta no maximo um segundo.
            if (seen != 0) left -= Math.min(1000, now - seen);
            seen = now;
            if (left <= 0) finish();
        } else if (looked != 0 && now - looked > 300_000) look();
    }

    /** Deixa para depois. Verdadeiro se havia contagem. */
    static boolean later() {
        if (state != State.PRONTO || manual) return false;
        manual = true;
        return true;
    }

    /** Fecha o jogo; o atualizador espera, troca os arquivos e abre o jogo de novo. */
    static boolean finish() {
        if (state != State.PRONTO) return false;
        state = State.REINICIANDO;
        var t = new Thread(() -> {
            try {
                var p = new ProcessBuilder(command("--aplicar", Long.toString(ProcessHandle.current().pid()))).redirectErrorStream(true).start();
                // O atualizador precisa ver o jogo aberto para saber como abri-lo de novo. Ele responde LIDO; sem resposta em 15 s, fecha assim mesmo.
                var read = new Thread(() -> { try { var in = p.inputReader(StandardCharsets.UTF_8); for (String l; (l = in.readLine()) != null && !l.startsWith("LIDO"); ) { } } catch (IOException e) { /* fecha assim mesmo */ } }, "floodborn-reinicio-leitura");
                read.setDaemon(true); read.start(); read.join(15_000);
                if (!p.isAlive()) throw new IOException("o atualizador saiu com " + p.exitValue());
                Minecraft.getInstance().execute(Minecraft.getInstance()::stop);
            } catch (IOException | InterruptedException | RuntimeException e) { manual = true; state = State.FALHA; LogUtils.getLogger().warn("Reinicio nao rodou: {}", e.toString()); }
        }, "floodborn-reinicio");
        t.setDaemon(true); t.start();
        return true;
    }
}
