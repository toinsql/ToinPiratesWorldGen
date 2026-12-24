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
        } catch (Throwable t) { LOG.warn("JARs internos ficam como estao: {}", t.toString()); }
    }

    private static long share(Map<Long, List<byte[]>> known, Object of, String name) throws Exception {
        if (!(get(of, name) instanceof byte[] mine) || mine.length < 1024) return 0;
        var same = known.computeIfAbsent((long) mine.length << 32 | Arrays.hashCode(mine) & 0xFFFFFFFFL, k -> new ArrayList<>());
        for (var other : same) if (other == mine) return 0; else if (Arrays.equals(other, mine)) { put(of, name, other); return mine.length; }
        same.add(mine);
        return 0;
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
