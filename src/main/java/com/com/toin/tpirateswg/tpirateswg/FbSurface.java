package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SurfaceRules;

/**
 * Chao dos biomas. As listas de regras perguntam "o bioma e este?" dezenas de vezes por bloco, uma regra de cada vez.
 * Aqui a pergunta e feita uma vez por bioma e a lista ja vem com as regras dele, na mesma ordem: o chao sai igual.
 */
public final class FbSurface extends SurfaceRules {
    /** O que os mixins mostram das pecas internas do jogo. */
    public interface Ground { Supplier<Holder<Biome>> tpirateswg$biome(); }
    public interface Only { Predicate<ResourceKey<Biome>> tpirateswg$only(); }
    public interface When { SurfaceRules.ConditionSource tpirateswg$when(); SurfaceRules.RuleSource tpirateswg$then(); }
    public interface Many { List<SurfaceRules.RuleSource> tpirateswg$all(); }

    private FbSurface() {}

    /** Nulo quando a lista nao tem regras por bioma que valham a troca. */
    public static Object of(List<?> rules, Object context) {
        int n = 0;
        for (var r : rules) if (biomes(r)) n++;
        return n < 3 || !(context instanceof Ground g) ? null : new ByBiome(rules, (Context) context, g);
    }

    /** A regra depende do bioma em algum ponto da corrente? */
    private static boolean biomes(Object r) {
        return r instanceof When w ? w.tpirateswg$when() instanceof Only || biomes(w.tpirateswg$then()) : r instanceof Many m && m.tpirateswg$all().stream().anyMatch(FbSurface::biomes);
    }

    /** Neste bioma a regra nunca responde nada. */
    private static boolean mute(Object r, Holder<Biome> biome) {
        return r instanceof When w ? w.tpirateswg$when() instanceof Only o && !biome.is(o.tpirateswg$only()) || mute(w.tpirateswg$then(), biome)
                : r instanceof Many m && m.tpirateswg$all().stream().allMatch(x -> mute(x, biome));
    }

    private static final class ByBiome implements SurfaceRules.SurfaceRule {
        private final List<?> all;
        private final Context context;
        private final Ground ground;
        private final IdentityHashMap<Object, SurfaceRule> made = new IdentityHashMap<>();
        private final IdentityHashMap<Holder<Biome>, SurfaceRule[]> known = new IdentityHashMap<>();
        private Holder<Biome> last;
        private SurfaceRule[] now;

        ByBiome(List<?> all, Context context, Ground ground) {
            this.all = all; this.context = context; this.ground = ground;
        }

        private SurfaceRule[] pick(Holder<Biome> biome) {
            var out = new ArrayList<SurfaceRule>();
            for (var r : all) add((RuleSource) r, biome, out);
            return out.toArray(SurfaceRule[]::new);
        }

        private void add(RuleSource r, Holder<Biome> biome, List<SurfaceRule> out) {
            if (mute(r, biome)) return;
            if (r instanceof When w && w.tpirateswg$when() instanceof Only) { add(w.tpirateswg$then(), biome, out); return; }
            if (r instanceof Many m) { for (var x : m.tpirateswg$all()) add(x, biome, out); return; }
            out.add(made.computeIfAbsent(r, x -> ((RuleSource) x).apply(context)));
        }

        @Override public BlockState tryApply(int x, int y, int z) {
            var biome = ground.tpirateswg$biome().get();
            if (biome != last) { last = biome; now = known.computeIfAbsent(biome, this::pick); }
            for (var r : now) { var s = r.tryApply(x, y, z); if (s != null) return s; }
            return null;
        }
    }
}
