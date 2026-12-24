package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.UnlockIndex;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O Quark libera todas as receitas na primeira entrada, e cada uma percorria todas as conquistas a espera de alguma receita: 4,5 s
 * de servidor parado. A mesma conta sai por um indice de receita, com os mesmos premios.
 */
@Mixin(SimpleCriterionTrigger.class)
public abstract class UnlockIndexMixin implements UnlockIndex {
    @Shadow @Final private Map<PlayerAdvancements, Set<CriterionTrigger.Listener<?>>> players;
    @Unique private Map<PlayerAdvancements, Map<ResourceLocation, List<CriterionTrigger.Listener<?>>>> tpirateswg$index;

    @Inject(method = "addPlayerListener", at = @At("HEAD"))
    private void tpirateswg$added(PlayerAdvancements of, CriterionTrigger.Listener<?> listener, CallbackInfo ci) {
        if (tpirateswg$index != null) tpirateswg$index.remove(of);
    }

    @Inject(method = "removePlayerListeners", at = @At("HEAD"))
    private void tpirateswg$gone(PlayerAdvancements of, CallbackInfo ci) {
        if (tpirateswg$index != null) tpirateswg$index.remove(of);
    }

    @Override public void tpirateswg$unlocked(ServerPlayer player, ResourceLocation recipe) {
        var of = player.getAdvancements();
        var waiting = players.get(of);
        if (waiting == null || waiting.isEmpty()) return;
        if (tpirateswg$index == null) tpirateswg$index = new WeakHashMap<>();
        var index = tpirateswg$index.get(of);
        if (index == null) {
            index = new HashMap<>(waiting.size() * 2);
            for (var l : waiting) if (l.trigger() instanceof RecipeUnlockedTrigger.TriggerInstance t) index.computeIfAbsent(t.recipe(), k -> new ArrayList<>(1)).add(l);
            tpirateswg$index.put(of, index);
        }
        var found = index.get(recipe);
        if (found == null) return;
        List<CriterionTrigger.Listener<?>> ready = null;
        for (var l : found) {
            if (!waiting.contains(l)) continue; // conquista ja ganha
            var who = ((RecipeUnlockedTrigger.TriggerInstance) l.trigger()).player();
            if (who.isPresent() && !who.get().matches(EntityPredicate.createContext(player, player))) continue;
            if (ready == null) ready = new ArrayList<>(found.size());
            ready.add(l);
        }
        if (ready != null) for (var l : ready) l.run(of);
    }
}
