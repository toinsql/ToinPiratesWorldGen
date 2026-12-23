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
 * O pacote atualiza antes de o jogo abrir quando o lancador deixa. Nos outros, este aviso no menu baixa com o jogo aberto e troca ao fechar.
 * So existe em instalacao do pacote: sem floodborn/atualizador.jar nada acontece.
 */
final class FbUpdate {
    enum State { NADA, OLHANDO, BAIXANDO, PRONTO, FALHA }

    static volatile State state = State.NADA;
    static volatile long done, total;
    private static boolean started;

    private FbUpdate() {}

    private static Path game() { return FMLPaths.GAMEDIR.get().toAbsolutePath(); }
    private static Path tool() { return game().resolve("floodborn/atualizador.jar"); }

    private static List<String> command(String... more) {
        var c = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString(), "-Dfile.encoding=UTF-8", "-jar", tool().toString(), game().toString()));
        c.addAll(List.of(more));
        return c;
    }

    static void look() {
        if (started || !Files.exists(tool())) return;
        started = true;
        state = State.OLHANDO;
        var t = new Thread(() -> {
            try {
                var p = new ProcessBuilder(command("--baixar")).redirectErrorStream(true).start();
                try (var in = p.inputReader(StandardCharsets.UTF_8)) {
                    for (String l; (l = in.readLine()) != null; ) {
                        String[] c = l.split("\t");
                        switch (c[0]) {
                            case "ANDOU" -> { done = Long.parseLong(c[1]); total = Long.parseLong(c[2]); state = State.BAIXANDO; }
                            case "PRONTO" -> state = State.PRONTO;
                            case "NADA" -> state = State.NADA;
                            case "FALHA" -> { state = State.FALHA; LogUtils.getLogger().warn("Atualizacao: {}", l); }
                            default -> { }
                        }
                    }
                }
                if (state == State.OLHANDO || state == State.BAIXANDO) state = State.FALHA;
            } catch (IOException | RuntimeException e) { state = State.FALHA; LogUtils.getLogger().warn("Atualizacao nao rodou: {}", e.toString()); }
        }, "floodborn-atualizacao");
        t.setDaemon(true);
        t.start();
    }

    static String text() {
        return switch (state) {
            case BAIXANDO -> "Baixando novidades: " + (total == 0 ? 0 : 100 * done / total) + "%";
            case PRONTO -> "Atualização pronta. Clique para fechar e trocar.";
            case FALHA -> "Não deu para ver se há novidades.";
            default -> "";
        };
    }

    /** Fecha o jogo; o atualizador espera e troca os arquivos. */
    static boolean finish() {
        if (state != State.PRONTO) return false;
        try { new ProcessBuilder(command("--aplicar", Long.toString(ProcessHandle.current().pid()))).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start(); }
        catch (IOException e) { state = State.FALHA; return false; }
        Minecraft.getInstance().stop();
        return true;
    }
}
