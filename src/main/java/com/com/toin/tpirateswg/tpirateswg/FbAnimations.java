package com.com.toin.tpirateswg.tpirateswg;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.ref.SoftReference;
import java.lang.reflect.Method;
import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Animacoes grandes da GeckoLib entram na memoria so quando o dono delas aparece e saem quando a memoria aperta. Um bicho ou bloco que entra
 * no alcance ja manda ler a dele em segundo plano, antes de estar perto.
 */
public final class FbAnimations {
    private static final int BIG = 48 * 1024;
    private static final Map<ResourceLocation, Late> LATE = new ConcurrentHashMap<>();
    private static final ThreadLocal<Boolean> READING = ThreadLocal.withInitial(() -> false);
    private static final Map<Class<?>, Method> MODEL = new ConcurrentHashMap<>();
    private static MethodHandle make, read, inside;
    private static Method model, resource;
    private static boolean dead;

    private FbAnimations() {}

    /** Devolve o conjunto que se le sozinho, ou nada quando o arquivo e pequeno ou ja esta sendo lido de verdade. */
    public static Object late(ResourceLocation id, ResourceManager from) {
        if (dead || READING.get()) return null;
        try {
            var file = from.getResource(id).orElse(null);
            if (file == null) return null;
            int size; try (var in = file.open()) { size = in.readAllBytes().length; }
            if (size < BIG) { LATE.remove(id); return null; }
            if (make == null) handles();
            var late = new Late(id);
            LATE.put(id, late);
            return make.invoke((Map<?, ?>) late);
        } catch (Throwable t) { dead = true; com.mojang.logging.LogUtils.getLogger().warn("Animacoes lidas todas de uma vez: {}", t.toString()); return null; }
    }

    private static synchronized void handles() throws Exception {
        if (make != null) return;
        var baked = Class.forName("software.bernie.geckolib.loading.object.BakedAnimations");
        var l = MethodHandles.publicLookup();
        inside = l.findVirtual(baked, "animations", MethodType.methodType(Map.class));
        read = l.findStatic(Class.forName("software.bernie.geckolib.loading.FileLoader"), "loadAnimationsFile", MethodType.methodType(baked, ResourceLocation.class, ResourceManager.class));
        make = l.findConstructor(baked, MethodType.methodType(void.class, Map.class));
    }

    /** O desenhista de um bicho ou bloco que acabou de aparecer. */
    static void warm(Object renderer, Object owner) {
        if (dead || LATE.isEmpty() || renderer == null) return;
        try {
            if (model == null) {
                model = Class.forName("software.bernie.geckolib.renderer.GeoRenderer").getMethod("getGeoModel");
                resource = Class.forName("software.bernie.geckolib.model.GeoModel").getMethod("getAnimationResource", Class.forName("software.bernie.geckolib.animatable.GeoAnimatable"));
            }
            if (!model.getDeclaringClass().isInstance(renderer) || !resource.getParameterTypes()[0].isInstance(owner)) return;
            var geo = model.invoke(renderer);
            var late = geo == null ? null : LATE.get((ResourceLocation) resource.invoke(geo, owner));
            if (late != null && !late.ready()) Util.backgroundExecutor().execute(late::load);
        } catch (ClassNotFoundException e) { dead = true; }
        catch (Throwable ignored) {}
    }

    private static int molds = -1, played;
    private static boolean early = true;

    /** Liga a leitura adiantada e a soltura dos moldes de modelo. So no cliente. */
    static void register(net.neoforged.bus.api.IEventBus mod) {
        mod.addListener((net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional e) -> FbShare.begin());
        mod.addListener((net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted e) -> molds = 200);
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> { if (molds > 0 && Minecraft.getInstance().getOverlay() == null && --molds == 0) { FbTrim.models(Minecraft.getInstance().getModelManager()); FbShare.models(); } FbPixels.tick(Minecraft.getInstance());
            // No menu e um minuto depois de entrar em cada mundo, quando a maioria das classes ja nasceu.
            if (molds == 0 && early || Minecraft.getInstance().level != null && ++played == 1200) { early = false; net.minecraft.Util.backgroundExecutor().execute(FbTrim::mixins); }
            if (Minecraft.getInstance().level == null) played = 0;
        });
        bus.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> { if (e.getLevel().isClientSide && !LATE.isEmpty()) warm(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e.getEntity()), e.getEntity()); });
        bus.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e) -> {
            if (!e.getLevel().isClientSide() || LATE.isEmpty() || !(e.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk c)) return;
            for (var b : c.getBlockEntities().values()) warm(Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(b), b);
        });
    }

    static String state() { return LATE.size() + " animacoes grandes, " + LATE.values().stream().filter(Late::ready).count() + " na memoria"; }

    private static final class Late extends AbstractMap<String, Object> {
        private final ResourceLocation id;
        private volatile SoftReference<Map<String, Object>> kept = new SoftReference<>(null);
        Late(ResourceLocation id) { this.id = id; }
        boolean ready() { return kept.get() != null; }

        @SuppressWarnings("unchecked") Map<String, Object> load() {
            var now = kept.get();
            if (now != null) return now;
            synchronized (this) {
                if ((now = kept.get()) != null) return now;
                READING.set(true);
                try { now = (Map<String, Object>) inside.invoke(read.invoke(id, (ResourceManager) Minecraft.getInstance().getResourceManager())); }
                catch (Throwable t) { com.mojang.logging.LogUtils.getLogger().error("Animacao {} nao abriu", id, t); now = Map.of(); }
                finally { READING.set(false); }
                kept = new SoftReference<>(now);
                return now;
            }
        }
        @Override public Object get(Object key) { return load().get(key); }
        @Override public boolean containsKey(Object key) { return load().containsKey(key); }
        @Override public int size() { return load().size(); }
        @Override public Set<Entry<String, Object>> entrySet() { return load().entrySet(); }
        @Override public int hashCode() { return id.hashCode(); }
        @Override public boolean equals(Object o) { return this == o; }
        @Override public String toString() { return "Animacoes " + id; }
    }
}
