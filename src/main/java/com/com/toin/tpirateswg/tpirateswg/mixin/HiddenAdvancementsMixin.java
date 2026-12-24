package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.advancements.AdvancementHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O ProgressiveStages, para cada conquista com progresso, percorria a lista inteira de conquistas novas: dois segundos parados na
 * entrada de quem chega. A mesma pergunta ("ja esta na lista?") sai por um conjunto.
 */
@Pseudo @Mixin(targets = "com.enviouse.progressivestages.server.enforcement.AdvancementHider", remap = false)
public abstract class HiddenAdvancementsMixin {
    @WrapOperation(method = "filterUpdate", at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;"))
    private static Stream<AdvancementHolder> tpirateswg$list(List<AdvancementHolder> added, Operation<Stream<AdvancementHolder>> original, @Share("ids") LocalRef<Set<Object>> ids, @Share("read") LocalIntRef read) {
        if (ids.get() == null) ids.set(new HashSet<>(added.size() * 2 + 16));
        for (int i = read.get(); i < added.size(); i++) ids.get().add(added.get(i).id()); // a lista so cresce
        read.set(added.size());
        return Stream.empty();
    }

    @WrapOperation(method = "filterUpdate", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;noneMatch(Ljava/util/function/Predicate;)Z"))
    private static boolean tpirateswg$has(Stream<?> none, Predicate<?> test, Operation<Boolean> original, @Local Map.Entry<?, ?> entry, @Share("ids") LocalRef<Set<Object>> ids) {
        return !ids.get().contains(entry.getKey());
    }
}
