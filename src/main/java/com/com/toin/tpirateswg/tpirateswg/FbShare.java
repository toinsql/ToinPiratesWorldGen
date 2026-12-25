package com.com.toin.tpirateswg.tpirateswg;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;

/** Mais de um milhao de faces de modelo sao copias exatas umas das outras (cabos de bandeira, castical, tabuas). Depois da carga, as iguais viram uma so. */
public final class FbShare {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final ConcurrentLinkedQueue<SimpleBakedModel> MODELS = new ConcurrentLinkedQueue<>();
    private static volatile boolean open;

    private static final Map<Object, FbTrim.Slot> SLOTS = new HashMap<>();
    private static final String[] PAIR = {"e0", "e1"}, ONE = {"element"};

    private FbShare() {}

    public static void made(SimpleBakedModel m) { if (open && m.getClass() == SimpleBakedModel.class) MODELS.add(m); }

    /** Comeca uma carga de modelos: os da anterior nao interessam mais. */
    static void begin() { MODELS.clear(); open = true; }

    static void models() { open = false; net.minecraft.Util.backgroundExecutor().execute(() -> { try { quads(); } catch (Throwable t) { LOG.warn("Faces de modelo ficam como estao: {}", t.toString()); } finally { MODELS.clear(); } }); }

    private static void quads() {
        long start = System.nanoTime();
        var known = new Known();
        int all = 0;
        for (SimpleBakedModel m; (m = MODELS.poll()) != null; ) {
            all += share(m.getQuads(null, null, net.minecraft.util.RandomSource.create(0)), known);
            for (var side : Direction.values()) all += share(m.getQuads(null, side, net.minecraft.util.RandomSource.create(0)), known);
        }
        LOG.info("Faces de modelo: {} viraram {} em {} ms", all, known.count, (System.nanoTime() - start) / 1_000_000);
    }

    private static int share(List<BakedQuad> list, Known known) {
        int n = list.size();
        if (n == 0) return 0;
        var type = list.getClass().getName();
        // Lista fechada: a troca e feita por dentro, por uma face de mesmo conteudo.
        var inside = switch (type) { case "java.util.ImmutableCollections$ListN" -> "elements"; case "com.google.common.collect.RegularImmutableList" -> "array"; default -> null; };
        if (inside != null) {
            if (SLOTS.computeIfAbsent(type, c -> FbTrim.Slot.find(list.getClass(), inside)).get(list) instanceof Object[] all) for (int i = 0; i < all.length; i++) if (all[i] instanceof BakedQuad q) all[i] = known.same(q);
            return n;
        }
        if (type.equals("java.util.ImmutableCollections$List12") || type.equals("com.google.common.collect.SingletonImmutableList")) {
            for (var name : type.endsWith("12") ? PAIR : ONE) { var s = SLOTS.computeIfAbsent(name, c -> FbTrim.Slot.find(list.getClass(), name)); if (s.get(list) instanceof BakedQuad q) s.put(list, known.same(q)); }
            return n;
        }
        for (int i = 0; i < n; i++) { var q = list.get(i); var one = known.same(q); if (one != q) try { list.set(i, one); } catch (UnsupportedOperationException e) { return n; } }
        return n;
    }

    /** Tabela de faces ja vistas, sem uma ficha por face. */
    private static final class Known {
        private BakedQuad[] at = new BakedQuad[1 << 16];
        private int[] hash = new int[1 << 16];
        int count;

        BakedQuad same(BakedQuad q) {
            if (q == null || q.getClass() != BakedQuad.class) return q;
            int h = Arrays.hashCode(q.getVertices()) * 31 + System.identityHashCode(q.getSprite()), i = slot(h, q);
            if (at[i] != null) return at[i];
            at[i] = q; hash[i] = h;
            if (++count * 2 > at.length) grow();
            return q;
        }

        private int slot(int h, BakedQuad q) {
            int i = (h ^ h >>> 15) * 0x9E3779B1 >>> 8 & at.length - 1;
            while (at[i] != null && !(hash[i] == h && equal(at[i], q))) i = i + 1 & at.length - 1;
            return i;
        }

        private static boolean equal(BakedQuad a, BakedQuad b) {
            return a.getSprite() == b.getSprite() && a.getDirection() == b.getDirection() && a.getTintIndex() == b.getTintIndex() && a.isShade() == b.isShade() && a.hasAmbientOcclusion() == b.hasAmbientOcclusion()
                    && Arrays.equals(a.getVertices(), b.getVertices());
        }

        private void grow() {
            var old = at; var oh = hash;
            at = new BakedQuad[old.length * 2]; hash = new int[at.length];
            for (int j = 0; j < old.length; j++) if (old[j] != null) { int i = (oh[j] ^ oh[j] >>> 15) * 0x9E3779B1 >>> 8 & at.length - 1; while (at[i] != null) i = i + 1 & at.length - 1; at[i] = old[j]; hash[i] = oh[j]; }
        }
    }
}
