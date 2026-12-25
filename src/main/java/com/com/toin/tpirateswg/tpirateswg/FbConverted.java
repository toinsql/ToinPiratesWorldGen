package com.com.toin.tpirateswg.tpirateswg;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.UnaryOperator;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;

/**
 * Milhares de estruturas dos mods foram salvas em versoes antigas do jogo, e a primeira de cada partida acordava o conversor da Mojang: segundos de
 * servidor parado e mais de 100 MB de regras na memoria. O pacote traz as conversoes prontas em floodborn/estruturas.bin. A chave e o conteudo
 * original: se um mod mudar a estrutura, ela volta a ser convertida na hora, como antes.
 */
public final class FbConverted {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final int MAGIC = 0x46424531;
    private static ConcurrentSkipListMap<byte[], byte[]> making;
    private static Book book;
    private static int hits, misses;

    private FbConverted() {}

    private static Path path() { return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("floodborn/estruturas.bin"); }

    static CompoundTag of(CompoundTag old, UnaryOperator<CompoundTag> fixer) {
        byte[] key;
        try { key = key(old); } catch (Exception e) { return fixer.apply(old); }
        var into = making;
        if (into == null) {
            var ready = book().find(key);
            if (ready != null) { hits++; return ready; }
            misses++;
        }
        var out = fixer.apply(old);
        if (into != null) try { into.put(key, squeeze(out)); } catch (IOException e) { LOG.warn("Conversao nao guardada: {}", e.toString()); }
        return out;
    }

    // ---- Chave: o conteudo, em ordem fixa ---------------------------------------------------------

    private static byte[] key(CompoundTag tag) throws Exception {
        var md = MessageDigest.getInstance("MD5");
        try (var out = new DataOutputStream(new java.io.BufferedOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(), md), 1 << 13))) { feed(tag, out); }
        return md.digest();
    }

    private static void feed(Tag t, DataOutput out) throws IOException {
        out.writeByte(t.getId());
        if (t instanceof CompoundTag c) {
            var names = c.getAllKeys().toArray(String[]::new); Arrays.sort(names);
            out.writeInt(names.length);
            for (var n : names) { out.writeUTF(n); feed(c.get(n), out); }
        } else if (t instanceof ListTag l) { out.writeInt(l.size()); for (int i = 0; i < l.size(); i++) feed(l.get(i), out); }
        else t.write(out);
    }

    // ---- Arquivo ----------------------------------------------------------------------------------

    private static byte[] squeeze(CompoundTag t) throws IOException {
        var bytes = new ByteArrayOutputStream();
        var d = new Deflater(Deflater.BEST_COMPRESSION, true);
        try (var out = new DataOutputStream(new DeflaterOutputStream(bytes, d))) { NbtIo.write(t, out); } finally { d.end(); }
        return bytes.toByteArray();
    }

    private static synchronized Book book() { if (book == null) book = Book.open(path()); return book; }

    /** Indice em memoria, corpos no disco. */
    private record Book(FileChannel file, byte[] keys, int[] at) {
        static Book open(Path p) {
            try {
                if (Files.isRegularFile(p)) {
                    var f = FileChannel.open(p);
                    var head = ByteBuffer.allocate(8); read(f, head, 0);
                    int n = head.getInt(4);
                    if (head.getInt(0) == MAGIC && n >= 0 && n < 1 << 20) {
                        var index = ByteBuffer.allocate(n * 20 + 4); read(f, index, 8);
                        var keys = new byte[n * 16]; index.get(keys);
                        var at = new int[n + 1]; index.asIntBuffer().get(at);
                        if (at[n] == f.size()) { LOG.info("Estruturas antigas ja convertidas: {}", n); return new Book(f, keys, at); }
                    }
                    f.close(); LOG.warn("Arquivo de estruturas convertidas invalido; a conversao segue na hora");
                }
            } catch (Exception e) { LOG.warn("Estruturas convertidas ficam de fora: {}", e.toString()); }
            return new Book(null, new byte[0], new int[1]);
        }

        private static void read(FileChannel f, ByteBuffer to, long at) throws IOException {
            while (to.hasRemaining()) { int n = f.read(to, at); if (n < 0) throw new IOException("arquivo cortado"); at += n; }
            to.flip();
        }

        CompoundTag find(byte[] key) {
            int lo = 0, hi = at.length - 2;
            while (lo <= hi) {
                int mid = lo + hi >>> 1, c = Arrays.compareUnsigned(keys, mid * 16, mid * 16 + 16, key, 0, 16);
                if (c < 0) lo = mid + 1; else if (c > 0) hi = mid - 1;
                else try {
                    var body = ByteBuffer.allocate(at[mid + 1] - at[mid]); read(file, body, at[mid]);
                    try (var in = new DataInputStream(new java.io.BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(body.array()), new java.util.zip.Inflater(true))))) { return NbtIo.read(in, NbtAccounter.unlimitedHeap()); }
                } catch (Exception e) { LOG.warn("Estrutura convertida ilegivel: {}", e.toString()); return null; }
            }
            return null;
        }
    }

    static String state() { return "estruturas antigas: " + hits + " prontas, " + misses + " convertidas na hora"; }

    // ---- Oficina: so pelo roteiro de teste, para montar o arquivo do pacote -----------------------

    static String make(net.minecraft.server.MinecraftServer server) {
        making = new ConcurrentSkipListMap<>(Arrays::compareUnsigned);
        try {
            var all = server.getResourceManager().listResources("structure", id -> id.getPath().endsWith(".nbt"));
            var bad = new java.util.concurrent.atomic.AtomicInteger();
            all.entrySet().parallelStream().forEach(e -> {
                try (var in = e.getValue().open()) {
                    var tag = FbTemplates.read(in, NbtAccounter.unlimitedHeap());
                    int version = net.minecraft.nbt.NbtUtils.getDataVersion(tag, 500);
                    FbTemplates.convert(tag, version, t -> net.minecraft.util.datafix.DataFixTypes.STRUCTURE.updateToCurrentVersion(net.minecraft.util.datafix.DataFixers.getDataFixer(), t, version));
                } catch (Exception x) { bad.incrementAndGet(); LOG.warn("Estrutura {} fora: {}", e.getKey(), x.toString()); }
            });
            var to = path(); Files.createDirectories(to.getParent());
            var sorted = new TreeMap<>(making);
            try (var out = new DataOutputStream(new java.io.BufferedOutputStream(Files.newOutputStream(to)))) {
                out.writeInt(MAGIC); out.writeInt(sorted.size());
                for (var k : sorted.keySet()) out.write(k);
                int at = 8 + sorted.size() * 20 + 4;
                for (var v : sorted.values()) { out.writeInt(at); at += v.length; }
                out.writeInt(at);
                for (var v : sorted.values()) out.write(v);
            }
            synchronized (FbConverted.class) { book = null; }
            return all.size() + " estruturas, " + sorted.size() + " conversoes, " + bad + " fora, " + (Files.size(to) >> 10) + " KB";
        } catch (IOException e) { return e.toString(); }
        finally { making = null; }
    }

    /** Cada conversao pronta comparada com a feita agora pelo conversor da Mojang. */
    static String check(net.minecraft.server.MinecraftServer server, int step) {
        var n = new java.util.concurrent.atomic.AtomicInteger(); var other = new java.util.concurrent.atomic.AtomicInteger(); var lost = new java.util.concurrent.atomic.AtomicInteger();
        var all = new java.util.ArrayList<>(server.getResourceManager().listResources("structure", id -> id.getPath().endsWith(".nbt")).values());
        java.util.stream.IntStream.range(0, all.size()).filter(i -> i % step == 0).parallel().forEach(i -> {
            try (var a = all.get(i).open(); var b = all.get(i).open()) {
                var one = FbTemplates.read(a, NbtAccounter.unlimitedHeap()); var two = FbTemplates.read(b, NbtAccounter.unlimitedHeap());
                int version = net.minecraft.nbt.NbtUtils.getDataVersion(one, 500);
                UnaryOperator<CompoundTag> fixer = t -> net.minecraft.util.datafix.DataFixTypes.STRUCTURE.updateToCurrentVersion(net.minecraft.util.datafix.DataFixers.getDataFixer(), t, version);
                var ready = FbTemplates.convert(one, version, t -> { lost.incrementAndGet(); return fixer.apply(t); });
                var now = FbTemplates.convert(two, Integer.MAX_VALUE, fixer);
                n.incrementAndGet(); if (!ready.equals(now)) other.incrementAndGet();
            } catch (Exception ignored) {}
        });
        return n + " comparadas, " + other + " diferentes, " + lost + " sem conversao pronta ou ja atuais";
    }
}
