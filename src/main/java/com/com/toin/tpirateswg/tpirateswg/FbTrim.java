package com.com.toin.tpirateswg.tpirateswg;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.objectweb.asm.Type;

/**
 * Solta memoria que so servia para abrir o jogo: copias repetidas dos JARs guardados dentro de outros JARs, a lista de classes lida na
 * abertura e os moldes dos modelos que ja viraram modelo pronto. Nada aqui muda o que o jogo mostra ou faz.
 */
public final class FbTrim {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static sun.misc.Unsafe unsafe;
    private static MethodHandles.Lookup all;

    private FbTrim() {}

    private static void open() throws Exception {
        if (all != null) return;
        var f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true); unsafe = (sun.misc.Unsafe) f.get(null);
        var l = MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP");
        all = (MethodHandles.Lookup) unsafe.getObject(unsafe.staticFieldBase(l), unsafe.staticFieldOffset(l));
    }

    /** Acesso inteiro a uma classe de outro mod, exigido para gerar chamadas diretas. */
    static MethodHandles.Lookup inside(Class<?> type) throws Exception { open(); return all.in(type); }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (var c = type; c != null; c = c.getSuperclass()) try { return c.getDeclaredField(name); } catch (NoSuchFieldException ignored) {}
        throw new NoSuchFieldException(type.getName() + "." + name);
    }
    private static Object get(Object from, String name) throws Exception { if (from == null) return null; try { return all.unreflectGetter(field(from.getClass(), name)).invoke(from); } catch (Exception e) { throw e; } catch (Throwable t) { throw new IllegalStateException(t); } }
    private static void put(Object to, String name, Object value) throws Exception { unsafe.putObject(to, unsafe.objectFieldOffset(field(to.getClass(), name)), value); }

    /** Campo de outro mod lido centenas de milhares de vezes: a posicao dele e procurada uma vez so. */
    record Slot(long at) {
        static Slot of(Class<?> type, String name) throws Exception { open(); return new Slot(unsafe.objectFieldOffset(field(type, name))); }
        static Slot find(Class<?> type, String name) { try { return of(type, name); } catch (Exception e) { throw new IllegalStateException(e); } }
        Object get(Object from) { return unsafe.getObject(from, at); }
        void put(Object to, Object value) { unsafe.putObject(to, at, value); }
    }

    /** Uma vez, com todos os mods prontos. */
    public static void loaded() {
        try { open(); } catch (Throwable t) { LOG.warn("Memoria da abertura fica como esta: {}", t.toString()); return; }
        jars();
        scans();
    }

    /**
     * O Wildex cria um bicho de cada tipo para contar quantos existem, na entrada da primeira pessoa, e o jogo parava dois segundos.
     * A mesma conta feita ao abrir o mundo fica guardada por ele.
     */
    static void count(net.neoforged.neoforge.event.server.ServerStartedEvent e) {
        // A planta da capital tambem era montada na entrada; aqui ela adianta em segundo plano.
        if (e.getServer().overworld().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null) net.minecraft.Util.backgroundExecutor().execute(g.naturalBiomes().chart()::town);
        if (e.getServer().isDedicatedServer()) java.util.concurrent.CompletableFuture.delayedExecutor(90, java.util.concurrent.TimeUnit.SECONDS).execute(FbTrim::mixins);
        if (!ModList.get().isLoaded("wildex")) return;
        try { Class.forName("de.coldfang.wildex.server.WildexCompletionHelper").getMethod("getTotalMobCount", net.minecraft.server.level.ServerLevel.class).invoke(null, e.getServer().overworld()); }
        catch (Throwable t) { LOG.warn("Contagem do Wildex fica para a entrada: {}", t.toString()); }
    }

    // ---- JARs dentro de JARs ----------------------------------------------------------------------

    /** O carregador le cada JAR interno tres vezes e guarda as tres copias. Todas passam a apontar para a mesma. */
    private static void jars() {
        try {
            var zips = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            var channels = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            var owners = new ArrayList<Object>(FileSystemProvider.installedProviders());
            for (var name : List.of("cpw.mods.jarhandling.VirtualJar", "cpw.mods.jarhandling.impl.Jar")) try {
                var c = Class.forName(name);
                for (var f : c.getDeclaredFields()) if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && FileSystemProvider.class.isAssignableFrom(f.getType())) owners.add(unsafe.getObject(unsafe.staticFieldBase(f), unsafe.staticFieldOffset(f)));
            } catch (ClassNotFoundException ignored) {}
            for (var p : owners) {
                if (p == null) continue;
                String kind = p.getClass().getSimpleName();
                if (kind.equals("UnionFileSystemProvider")) for (var fs : List.copyOf(((Map<?, ?>) get(p, "fileSystems")).values()))
                    for (var inner : List.copyOf(((Map<?, ?>) get(fs, "embeddedFileSystems")).values())) { zips.add(get(inner, "fs")); channels.add(get(inner, "fsCh")); }
                else if (kind.equals("LayeredZipFileSystemProvider") || kind.equals("PathFileSystemProvider")) for (var fs : List.copyOf(((Map<?, ?>) get(p, "fileSystems")).values())) zips.add(get(get(fs, "innerSystem"), "value"));
            }
            zips.removeIf(z -> z == null || !z.getClass().getName().equals("jdk.nio.zipfs.ZipFileSystem"));
            for (var z : zips) channels.add(get(z, "ch"));
            channels.removeIf(c -> c == null || !c.getClass().getName().equals("jdk.nio.zipfs.ByteArrayChannel"));
            var known = new HashMap<Long, List<byte[]>>();
            long saved = 0;
            for (var c : channels) saved += share(known, c, "buf");
            int copies = channels.size();
            for (var z : zips) saved += share(known, z, "cen");
            LOG.info("JARs internos: {} copias em memoria, {} indices, {} MB repetidos soltos", copies, zips.size(), saved >> 20);
            var holders = new ArrayList<Object>();
            for (var p : owners) if (p != null && p.getClass().getSimpleName().equals("UnionFileSystemProvider")) for (var fs : List.copyOf(((Map<?, ?>) get(p, "fileSystems")).values())) holders.addAll(((Map<?, ?>) get(fs, "embeddedFileSystems")).values());
            var t = new Thread(() -> disk(zips, holders), "FLOODBORN jars"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
        } catch (Throwable t) { LOG.warn("JARs internos ficam como estao: {}", t.toString()); }
    }

    /** Os JARs internos saem da memoria do Java para um arquivo de trabalho; o sistema guarda em cache so o pedaco que o jogo usa. */
    private static void disk(java.util.Set<Object> zips, List<Object> holders) {
        try {
            var dir = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("floodborn"); java.nio.file.Files.createDirectories(dir);
            try (var old = java.nio.file.Files.newDirectoryStream(dir, "jars-*.tmp")) { for (var p : old) try { java.nio.file.Files.delete(p); } catch (java.io.IOException aberto) { /* outro jogo aberto na mesma pasta */ } }
            var path = java.nio.file.Files.createTempFile(dir, "jars-", ".tmp"); path.toFile().deleteOnExit();
            var file = new java.io.RandomAccessFile(path.toFile(), "rw");
            var places = new IdentityHashMap<byte[], long[]>();
            long at = 0;
            for (var z : zips) if (get(z, "ch") instanceof java.nio.channels.SeekableByteChannel c && c.getClass().getName().equals("jdk.nio.zipfs.ByteArrayChannel") && get(c, "buf") instanceof byte[] b && !places.containsKey(b)) {
                int size = (int) c.size(); file.write(b, 0, size); places.put(b, new long[]{at, size}); at += size;
            }
            // Quem ja abriu um arquivo la dentro termina de ler pela copia antiga; os proximos leem do disco.
            for (var z : zips) { var there = places.get(buffer(get(z, "ch"))); if (there != null) put(z, "ch", new DiskPart(file, there[0], there[1])); }
            for (var h : holders) { var there = places.get(buffer(get(h, "fsCh"))); if (there != null) seal(h, "fsCh", new DiskPart(file, there[0], there[1])); }
            LOG.info("JARs internos: {} MB passaram para o disco", at >> 20);
        } catch (Throwable t) { LOG.warn("JARs internos ficam na memoria: {}", t.toString()); }
    }

    private static byte[] buffer(Object channel) throws Exception { return channel != null && channel.getClass().getName().equals("jdk.nio.zipfs.ByteArrayChannel") ? (byte[]) get(channel, "buf") : null; }

    /** Campo de record: a porta comum do Java nao deixa. */
    private static void seal(Object to, String name, Object value) throws Exception {
        try {
            var type = Class.forName("jdk.internal.misc.Unsafe"); var inner = all.findStatic(type, "getUnsafe", java.lang.invoke.MethodType.methodType(type)).invoke();
            long at = (long) all.findVirtual(type, "objectFieldOffset", java.lang.invoke.MethodType.methodType(long.class, Field.class)).invoke(inner, field(to.getClass(), name));
            all.findVirtual(type, "putReference", java.lang.invoke.MethodType.methodType(void.class, Object.class, long.class, Object.class)).invoke(inner, to, at, value);
        } catch (Exception e) { throw e; } catch (Throwable t) { throw new IllegalStateException(t); }
    }

    /** Trecho de um arquivo com a cara de um arquivo inteiro. Nao fecha quando a linha que le e interrompida, ao contrario do canal comum do Java. */
    private static final class DiskPart implements java.nio.channels.SeekableByteChannel {
        private final java.io.RandomAccessFile file;
        private final long start, size;
        private long at;
        DiskPart(java.io.RandomAccessFile file, long start, long size) { this.file = file; this.start = start; this.size = size; }

        @Override public synchronized int read(java.nio.ByteBuffer to) throws java.io.IOException {
            int n = (int) Math.min(to.remaining(), size - at);
            if (n <= 0) return size > at ? 0 : -1;
            var b = to.hasArray() ? to.array() : new byte[n];
            int from = to.hasArray() ? to.arrayOffset() + to.position() : 0;
            synchronized (file) { file.seek(start + at); file.readFully(b, from, n); }
            if (to.hasArray()) to.position(to.position() + n); else to.put(b);
            at += n;
            return n;
        }
        @Override public synchronized long position() { return at; }
        @Override public synchronized java.nio.channels.SeekableByteChannel position(long to) { at = to; return this; }
        @Override public long size() { return size; }
        @Override public boolean isOpen() { return true; }
        @Override public void close() {}
        @Override public int write(java.nio.ByteBuffer from) { throw new java.nio.channels.NonWritableChannelException(); }
        @Override public java.nio.channels.SeekableByteChannel truncate(long to) { throw new java.nio.channels.NonWritableChannelException(); }
    }

    private static long share(Map<Long, List<byte[]>> known, Object of, String name) throws Exception {
        if (!(get(of, name) instanceof byte[] mine) || mine.length < 1024) return 0;
        var same = known.computeIfAbsent((long) mine.length << 32 | Arrays.hashCode(mine) & 0xFFFFFFFFL, k -> new ArrayList<>());
        for (var other : same) if (other == mine) return 0; else if (Arrays.equals(other, mine)) { put(of, name, other); return mine.length; }
        same.add(mine);
        return 0;
    }

    // ---- Receitas de mixin ja aplicadas -----------------------------------------------------------

    /**
     * Cada mixin guarda o proprio codigo inteiro para aplicar quando a classe alvo nascer. Com todos os alvos ja nascidos ele nunca mais e lido: fica so o
     * cabecalho. Mixin com alvo que ainda pode nascer continua inteiro.
     */
    static void mixins() {
        try {
            open();
            var home = FbTrim.class.getClassLoader();
            var born = all.findVirtual(ClassLoader.class, "findLoadedClass", java.lang.invoke.MethodType.methodType(Class.class, String.class));
            var info = Class.forName("org.spongepowered.asm.mixin.transformer.ClassInfo");
            var cache = (Map<?, ?>) all.unreflectGetter(info.getDeclaredField("cache")).invoke();
            int gone = 0, kept = 0;
            Slot mixin = Slot.of(info, "mixin"), state = null, code = null, targets = null;
            for (var c : cache.values().toArray()) {
                var m = c == null ? null : mixin.get(c);
                if (m == null) continue;
                if (state == null) { state = Slot.of(m.getClass(), "state"); targets = Slot.of(m.getClass(), "targetClassNames"); }
                var s = state.get(m);
                if (s == null) continue;
                if (code == null) code = Slot.of(Class.forName("org.spongepowered.asm.mixin.transformer.MixinInfo$State"), "classNode");
                if (!(code.get(s) instanceof org.objectweb.asm.tree.ClassNode full) || full instanceof Header) continue;
                boolean done = true;
                for (var name : (List<?>) targets.get(m)) if ((Class<?>) born.invoke(home, ((String) name).replace('/', '.')) == null) { done = false; break; }
                if (!done) { kept++; continue; }
                code.put(s, new Header(full)); gone++;
            }
            LOG.info("Mixins ja aplicados: {} soltos, {} ainda esperam a classe", gone, kept);
        } catch (Throwable t) { LOG.warn("Mixins ficam na memoria: {}", t.toString()); }
    }

    private static final class Header extends org.objectweb.asm.tree.ClassNode {
        Header(org.objectweb.asm.tree.ClassNode of) {
            super(org.objectweb.asm.Opcodes.ASM9);
            version = of.version; access = of.access; name = of.name; signature = of.signature; superName = of.superName; interfaces = of.interfaces; sourceFile = of.sourceFile;
            visibleAnnotations = of.visibleAnnotations; invisibleAnnotations = of.invisibleAnnotations;
        }
    }

    // ---- Lista de classes dos mods ----------------------------------------------------------------

    /** As classes de cada mod so sao consultadas na abertura; as anotacoes ficam, dividindo os nomes repetidos. */
    private static void scans() {
        try {
            var types = new HashMap<Type, Type>();
            var words = new HashMap<String, String>();
            int gone = 0;
            for (var data : ModList.get().getAllScanData()) {
                gone += ((Collection<?>) get(data, "classes")).size();
                put(data, "classes", new java.util.LinkedHashSet<>());
                var slim = new java.util.LinkedHashSet<ModFileScanData.AnnotationData>();
                for (var a : data.getAnnotations()) slim.add(new ModFileScanData.AnnotationData(types.computeIfAbsent(a.annotationType(), k -> k), a.targetType(), types.computeIfAbsent(a.clazz(), k -> k),
                        words.computeIfAbsent(a.memberName(), k -> k), a.annotationData().isEmpty() ? Map.of() : a.annotationData()));
                put(data, "annotations", slim);
            }
            LOG.info("Lista de abertura: {} classes soltas, {} nomes divididos", gone, types.size() + words.size());
        } catch (Throwable t) { LOG.warn("Lista de abertura fica como esta: {}", t.toString()); }
    }

    // ---- Moldes dos modelos -----------------------------------------------------------------------

    /** Depois de prontos, os modelos nao consultam mais os arquivos de onde vieram. Uma nova carga de recursos le tudo outra vez. */
    static void models(Object manager) {
        try {
            open();
            var bakery = get(manager, "modelBakery");
            if (bakery == null) return;
            var parts = List.of("modelResources", "unbakedCache", "topLevelModels", "bakedCache");
            // Com os modelos sob demanda do ModernFix (dynamic_resources) os moldes seguem em uso e ele mesmo solta os parados.
            for (var name : parts) if (!get(bakery, name).getClass().getName().startsWith("java.util.")) { LOG.info("Moldes de modelos ficam com o ModernFix"); return; }
            int gone = 0;
            for (var name : parts) { gone += ((Map<?, ?>) get(bakery, name)).size(); put(bakery, name, new HashMap<>()); }
            LOG.info("Moldes de modelos soltos: {}", gone);
        } catch (Throwable t) { LOG.warn("Moldes de modelos ficam como estao: {}", t.toString()); }
    }
}
