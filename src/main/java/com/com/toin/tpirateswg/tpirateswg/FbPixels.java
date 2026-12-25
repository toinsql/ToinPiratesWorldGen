package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.NativeImage;
import java.lang.ref.Cleaner;
import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.lwjgl.system.MemoryUtil;

/**
 * Depois de subir para o video, a figura de cada bloco e item continuava inteira na memoria do computador, com todos os quadros das animadas.
 * Aqui ela fica comprimida, sem perda, e volta sozinha se alguem pedir um ponto dela.
 */
public final class FbPixels {
    private static final boolean OFF = Boolean.getBoolean("tpirateswg.figurasInteiras");
    private static final int SMALL = 64, BLOCK = 1 << 20, PER_TICK = 6000;
    private static final Cleaner CLEANER = Cleaner.create();
    private static final ArrayDeque<NativeImage> WAITING = new ArrayDeque<>();
    private static final ConcurrentLinkedQueue<Ready> READY = new ConcurrentLinkedQueue<>();
    private static volatile boolean working;
    private static int rest;
    private static long before, after, woken;

    private FbPixels() {}

    /** O que cada figura ganha: onde esta a copia comprimida e se ela espera a vez. */
    public interface Image {
        Packed tpirateswg$packed();
        boolean tpirateswg$waiting();
        void tpirateswg$wait(boolean yes);
        long tpirateswg$at();
        long tpirateswg$size();
        void tpirateswg$drop(Packed to);
        void tpirateswg$back(long pixels);
    }

    public record Packed(Slab in, int at, int length) {}
    private record Ready(NativeImage image, Packed packed) {}

    /** Pedaco de memoria fora do Java onde as copias ficam uma atras da outra; vai embora quando a ultima figura dele for. */
    private static final class Slab {
        final long at;
        int used;
        Slab(int size) { long p = at = MemoryUtil.nmemAllocChecked(size); CLEANER.register(this, () -> MemoryUtil.nmemFree(p)); }
    }

    public static void uploaded(List<SpriteContents> all) {
        if (OFF) return;
        synchronized (WAITING) {
            for (var s : all) for (var i : s.byMipLevel) if (i != null) {
                var m = (Image) (Object) i;
                if (m.tpirateswg$at() == 0 || m.tpirateswg$size() <= SMALL || m.tpirateswg$waiting()) continue;
                m.tpirateswg$wait(true); WAITING.add(i);
            }
        }
        rest = 60;
    }

    /** Um tique do jogo, na linha do desenho: so ela solta memoria, e so de figura que ninguem tocou desde a copia. */
    static void tick(Minecraft mc) {
        if (OFF || mc.getOverlay() != null) return;
        for (int n = 0; n < PER_TICK; n++) {
            var r = READY.poll();
            if (r == null) break;
            var m = (Image) (Object) r.image;
            if (!m.tpirateswg$waiting() || m.tpirateswg$at() == 0) continue;
            m.tpirateswg$wait(false);
            before += m.tpirateswg$size(); after += r.packed.length;
            m.tpirateswg$drop(r.packed);
        }
        if (working || rest > 0 && --rest > 0) return;
        synchronized (WAITING) { if (WAITING.isEmpty()) return; }
        working = true;
        net.minecraft.Util.backgroundExecutor().execute(FbPixels::pack);
    }

    private static void pack() {
        var deflater = new Deflater(Deflater.BEST_SPEED, true);
        int count = 0;
        try {
            Slab slab = null;
            var out = MemoryUtil.memAlloc(BLOCK);
            try {
                while (true) {
                    // A figura so pode ser fechada fora deste trecho: close() espera a mesma chave.
                    synchronized (WAITING) {
                        var i = WAITING.poll();
                        if (i == null) break;
                        var m = (Image) (Object) i;
                        long at = m.tpirateswg$at(), size = m.tpirateswg$size();
                        if (at == 0 || !m.tpirateswg$waiting() || size > Integer.MAX_VALUE) continue;
                        deflater.reset(); deflater.setInput(MemoryUtil.memByteBuffer(at, (int) size)); deflater.finish();
                        out.clear(); deflater.deflate(out);
                        int length = out.position();
                        if (!deflater.finished() || length >= size) { m.tpirateswg$wait(false); continue; }
                        if (slab == null || slab.used + length > BLOCK) slab = new Slab(BLOCK);
                        MemoryUtil.memCopy(MemoryUtil.memAddress0(out), slab.at + slab.used, length);
                        READY.add(new Ready(i, new Packed(slab, slab.used, length)));
                        slab.used += length; count++;
                    }
                }
            } finally { MemoryUtil.memFree(out); }
        } catch (Throwable t) { com.mojang.logging.LogUtils.getLogger().warn("Figuras ficam inteiras na memoria: {}", t.toString()); }
        finally {
            deflater.end(); working = false;
            if (count > 0) com.mojang.logging.LogUtils.getLogger().info("Figuras comprimidas na memoria: {}", count);
        }
    }

    /** Alguem quer ler ou pintar a figura. */
    public static void touch(NativeImage i) {
        var m = (Image) (Object) i;
        if (m.tpirateswg$waiting()) m.tpirateswg$wait(false);
        if (m.tpirateswg$at() != 0 || m.tpirateswg$packed() == null) return;
        synchronized (i) {
            var p = m.tpirateswg$packed();
            if (p == null) return;
            long size = m.tpirateswg$size(), at = MemoryUtil.nmemAllocChecked(size);
            var inflater = new Inflater(true);
            try {
                inflater.setInput(MemoryUtil.memByteBuffer(p.in.at + p.at, p.length));
                var to = MemoryUtil.memByteBuffer(at, (int) size);
                while (to.hasRemaining() && inflater.inflate(to) > 0) {}
                if (to.hasRemaining()) throw new IllegalStateException("figura incompleta");
            } catch (DataFormatException e) { throw new IllegalStateException(e); }
            finally { inflater.end(); java.lang.ref.Reference.reachabilityFence(p); }
            m.tpirateswg$back(at); woken += size;
        }
    }

    /** Quem fecha uma figura na fila espera a compressao dela terminar. */
    public static void closing(NativeImage i) { synchronized (WAITING) { ((Image) (Object) i).tpirateswg$wait(false); } }

    static String state() { return "figuras: " + (before >> 20) + " MB viraram " + (after >> 20) + " MB, " + (woken >> 20) + " MB voltaram"; }
}
