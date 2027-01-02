package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/**
 * Monta os modelos de blocos e itens em varias linhas do processador. O jogo monta um por um, e na abertura todo o resto fica esperando.
 * So entram os tipos do proprio Minecraft: o que passa por geometria especial de algum mod continua em fila, na linha de sempre, depois destes.
 * -Dtpirateswg.modelosEmFila=true volta ao jeito do jogo.
 */
public final class FbBake {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final boolean OFF = Boolean.getBoolean("tpirateswg.modelosEmFila");
    /** Para os testes: monta tudo de novo em fila e compara face por face. */
    public static final boolean CHECK = Boolean.getBoolean("tpirateswg.confereModelos");

    private FbBake() {}

    public static int hands() { return OFF ? 1 : Math.clamp(Runtime.getRuntime().availableProcessors() - 1, 1, 6); }

    /** Separa o que e so do Minecraft. Devolve grupos com os estados do mesmo bloco juntos, e poe em `others` o que fica em fila. */
    public static List<List<Map.Entry<ModelResourceLocation, UnbakedModel>>> plain(Map<ModelResourceLocation, UnbakedModel> top, Map<ResourceLocation, UnbakedModel> raw, Map<ModelResourceLocation, UnbakedModel> others) {
        var known = new java.util.IdentityHashMap<UnbakedModel, Boolean>();
        var groups = new HashMap<ResourceLocation, List<Map.Entry<ModelResourceLocation, UnbakedModel>>>();
        for (var e : top.entrySet()) {
            if (plain(e.getValue(), raw, known)) groups.computeIfAbsent(e.getKey().id(), k -> new ArrayList<>()).add(e);
            else others.put(e.getKey(), e.getValue());
        }
        return new ArrayList<>(groups.values());
    }

    private static boolean plain(UnbakedModel m, Map<ResourceLocation, UnbakedModel> raw, java.util.IdentityHashMap<UnbakedModel, Boolean> known) {
        if (m == null) return false;
        var before = known.get(m);
        if (before != null) return before;
        // Um modelo que aponta para ele mesmo nao prende a conta; a resposta certa entra logo abaixo.
        known.put(m, true);
        boolean good = false;
        if (m.getClass() == MultiVariant.class) {
            good = true;
            for (var v : ((MultiVariant) m).getVariants()) if (!plain(raw.get(v.getModelLocation()), raw, known)) { good = false; break; }
        } else if (m.getClass() == MultiPart.class) {
            good = true;
            for (var s : ((MultiPart) m).getSelectors()) if (!plain(s.getVariant(), raw, known)) { good = false; break; }
        } else if (m.getClass() == BlockModel.class) {
            good = true;
            for (var b = (BlockModel) m; b != null; b = b.parent) if (b.getClass() != BlockModel.class || b.customData.hasCustomGeometry()) { good = false; break; }
            if (good) for (var o : ((BlockModel) m).getOverrides()) if (!plain(raw.get(o.getModel()), raw, known)) { good = false; break; }
        }
        known.put(m, good);
        return good;
    }

    /** Devolve falso se alguma linha quebrou: quem chamou refaz tudo do jeito do jogo. */
    public static boolean run(List<List<Map.Entry<ModelResourceLocation, UnbakedModel>>> groups, BiConsumer<ModelResourceLocation, UnbakedModel> one, Map<ModelResourceLocation, BakedModel> done) {
        var next = new AtomicInteger(); var broken = new AtomicReference<Throwable>();
        Runnable work = () -> {
            try { for (int i; broken.get() == null && (i = next.getAndIncrement()) < groups.size(); ) group(groups.get(i), one, done); }
            catch (Throwable t) { broken.compareAndSet(null, t); }
            finally { SEEN.remove(); }
        };
        var all = new ArrayList<Thread>(); var loader = Thread.currentThread().getContextClassLoader();
        for (int i = 1; i < hands(); i++) { var t = new Thread(work, "Modelos-" + i); t.setDaemon(true); t.setContextClassLoader(loader); t.start(); all.add(t); }
        work.run();
        boolean stop = false;
        for (var t : all) while (true) try { t.join(); break; } catch (InterruptedException e) { stop = true; }
        if (stop) Thread.currentThread().interrupt();
        if (broken.get() == null) return true;
        LOG.warn("Modelos voltam a ser montados em fila", broken.get());
        return false;
    }

    /** Estados do mesmo bloco costumam apontar para o mesmo modelo cru: o pronto sai uma vez e serve a todos. Com o FerriteCore ja terminava assim, mas depois de montar cada um. */
    private static void group(List<Map.Entry<ModelResourceLocation, UnbakedModel>> group, BiConsumer<ModelResourceLocation, UnbakedModel> one, Map<ModelResourceLocation, BakedModel> done) {
        var first = group.size() < 2 ? null : new java.util.IdentityHashMap<UnbakedModel, ModelResourceLocation>();
        for (var e : group) {
            var same = first == null || !shared(e.getValue()) ? null : first.putIfAbsent(e.getValue(), e.getKey());
            var ready = same == null ? null : done.get(same);
            if (ready == null) one.accept(e.getKey(), e.getValue()); else done.put(e.getKey(), ready);
        }
    }

    /** Modelo de estado de bloco, que o jogo entrega igual para varios estados. */
    public static boolean shared(UnbakedModel m) { return m.getClass() == MultiPart.class || m.getClass() == MultiVariant.class; }

    private static final ThreadLocal<Map<Material, TextureAtlasSprite>> SEEN = ThreadLocal.withInitial(HashMap::new);

    /** O jogo anota as texturas que faltam numa lista que so aceita uma linha por vez; as que existem cada linha guarda para si. */
    public static ModelBakery.TextureGetter shared(ModelBakery.TextureGetter from) {
        return (model, material) -> {
            var seen = SEEN.get(); var known = seen.get(material);
            if (known != null) return known;
            TextureAtlasSprite s;
            synchronized (from) { s = from.get(model, material); }
            if (s != null && !s.contents().name().equals(MissingTextureAtlasSprite.getLocation())) seen.put(material, s);
            return s;
        };
    }
    public static void forget() { SEEN.remove(); }

    public static void told(int plain, int others, long began) { LOG.info("Modelos: {} em {} linhas e {} em fila, {} ms", plain, hands(), others, (System.nanoTime() - began) / 1_000_000); }

    // ---- Prova -----------------------------------------------------------------------------------------------------

    public static <K> void compare(String name, Map<K, BakedModel> fast, Map<K, BakedModel> slow) {
        int same = 0, off = 0, faces = 0; var wrong = new ArrayList<String>();
        for (var e : slow.entrySet()) {
            var a = fast.get(e.getKey()); var b = e.getValue();
            int n = equal(a, b);
            if (n < 0) { off++; if (wrong.size() < 12) wrong.add(e.getKey() + " " + (a == null ? null : a.getClass().getSimpleName())); } else { same++; faces += n; }
        }
        LOG.info("PROVA DOS MODELOS {}: {} iguais, {} diferentes, {} a mais, {} faces conferidas {}", name, same, off, fast.size() - slow.size(), faces, wrong);
    }

    private static int equal(BakedModel a, BakedModel b) {
        if (a == null || b == null) return a == b ? 0 : -1;
        if (a.getClass() != b.getClass()) return -1;
        // Modelo de mod pode precisar de outros ja prontos para responder: nestes, que vem da fila, so o tipo e conferido.
        if (!a.getClass().getName().startsWith("net.minecraft.")) return 0;
        if (a.useAmbientOcclusion() != b.useAmbientOcclusion() || a.isGui3d() != b.isGui3d() || a.usesBlockLight() != b.usesBlockLight() || a.isCustomRenderer() != b.isCustomRenderer()
            || a.getParticleIcon() != b.getParticleIcon() || !String.valueOf(a.getTransforms().gui.rotation).equals(String.valueOf(b.getTransforms().gui.rotation))) return -1;
        int n = 0;
        for (int i = -1; i < 6; i++) {
            var side = i < 0 ? null : Direction.values()[i];
            for (int seed = 0; seed < (a.getClass() == SimpleBakedModel.class ? 1 : 4); seed++) {
                var x = a.getQuads(null, side, RandomSource.create(seed)); var y = b.getQuads(null, side, RandomSource.create(seed));
                if (x.size() != y.size()) return -1;
                for (int k = 0; k < x.size(); k++) {
                    var p = x.get(k); var q = y.get(k);
                    if (p.getSprite() != q.getSprite() || p.getDirection() != q.getDirection() || p.getTintIndex() != q.getTintIndex() || p.isShade() != q.isShade() || !Arrays.equals(p.getVertices(), q.getVertices())) return -1;
                }
                n += x.size();
            }
        }
        return n;
    }
}
