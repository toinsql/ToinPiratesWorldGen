package com.com.toin.tpirateswg.tpirateswg;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

/**
 * Mundo e jogador eram gravados com o servidor parado ate o disco confirmar: 3 a 7 segundos quando o disco esta ocupado com os pedacos do mapa.
 * O conteudo e fechado na hora, na linha do servidor; so a espera pelo disco vai para outra linha, na mesma ordem e com a mesma confirmacao.
 */
public final class FbDisk {
    private static final ExecutorService LINE = Executors.newSingleThreadExecutor(r -> { var t = new Thread(r, "FLOODBORN gravacao"); t.setDaemon(true); return t; });
    private static volatile Future<?> last;
    /** -Dtpirateswg.gravaNaHora=true volta ao jeito antigo, para comparar. */
    private static final boolean NOW = Boolean.getBoolean("tpirateswg.gravaNaHora");

    // Fechar o jogo, mesmo por erro, espera a gravacao que ainda esta a caminho do disco.
    static { Runtime.getRuntime().addShutdownHook(new Thread(FbDisk::drain, "FLOODBORN fim da gravacao")); }

    private FbDisk() {}

    /** Falso quando nao deu para adiar: quem chamou grava do jeito normal. */
    public static boolean later(CompoundTag tag, Path folder, String prefix, Path file, Path old) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (NOW || server == null || !server.isRunning() || !server.isSameThread()) { drain(); return false; }
        byte[] whole;
        try (var out = new ByteArrayOutputStream(1 << 18)) { NbtIo.writeCompressed(tag, out); whole = out.toByteArray(); }
        catch (Exception e) { return false; }
        last = LINE.submit(() -> {
            long from = System.nanoTime();
            try {
                var fresh = Files.createTempFile(folder, prefix, ".dat");
                Files.write(fresh, whole, StandardOpenOption.SYNC, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
                Util.safeReplaceFile(file, fresh, old);
                long ms = (System.nanoTime() - from) / 1000000;
                if (ms > 250) com.mojang.logging.LogUtils.getLogger().info("Disco lento: {} levou {} ms, sem parar o servidor", file.getFileName(), ms);
            } catch (Exception e) { com.mojang.logging.LogUtils.getLogger().error("Gravacao de {} falhou", file, e); }
        });
        return true;
    }

    /** Espera o que ainda esta a caminho do disco: antes de ler de volta e antes de fechar o mundo. */
    public static void drain() {
        var f = last;
        if (f == null || f.isDone()) return;
        try { f.get(60, TimeUnit.SECONDS); } catch (Exception e) { com.mojang.logging.LogUtils.getLogger().warn("Gravacao pendente: {}", e.toString()); }
    }
}
