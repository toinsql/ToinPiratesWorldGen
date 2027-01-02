package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbBake;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Modelos montados por varias linhas (FbBake). As tres tabelas do jogo so aceitam uma linha por vez: enquanto isso valem copias que aceitam varias. */
@Mixin(ModelBakery.class)
public class ManyHandsMixin {
    @Shadow @Final @Mutable private Map<ResourceLocation, UnbakedModel> unbakedCache;
    @Shadow @Final @Mutable Map<?, BakedModel> bakedCache;
    @Shadow @Final @Mutable private Map<ModelResourceLocation, BakedModel> bakedTopLevelModels;

    /** Modelos de bloco cujas pecas ja foram lidas; some com o resto quando a carga termina. */
    @Unique private Set<UnbakedModel> tpirateswg$read;

    /** Um bloco de milhares de estados relia a lista de pecas do mesmo modelo em cada um deles. */
    @WrapOperation(method = "registerModelAndLoadDependencies", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/UnbakedModel;getDependencies()Ljava/util/Collection;"))
    private Collection<ResourceLocation> tpirateswg$once(UnbakedModel m, Operation<Collection<ResourceLocation>> original) {
        if (!FbBake.shared(m)) return original.call(m);
        if (tpirateswg$read == null) tpirateswg$read = Collections.newSetFromMap(new IdentityHashMap<>());
        return tpirateswg$read.add(m) ? original.call(m) : List.of();
    }

    /** E o pai das pecas era procurado uma vez por estado, sempre com a mesma resposta. */
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"))
    private void tpirateswg$parents(Collection<UnbakedModel> all, Consumer<UnbakedModel> one, Operation<Void> original) {
        tpirateswg$read = null;
        Set<UnbakedModel> each = Collections.newSetFromMap(new IdentityHashMap<>());
        for (var m : all) if (each.add(m)) one.accept(m);
    }

    @ModifyVariable(method = "bakeModels", at = @At("HEAD"), argsOnly = true)
    private ModelBakery.TextureGetter tpirateswg$shared(ModelBakery.TextureGetter from) { return FbBake.hands() > 1 ? FbBake.shared(from) : from; }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @WrapOperation(method = "bakeModels", at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V"))
    private void tpirateswg$hands(Map<ModelResourceLocation, UnbakedModel> top, BiConsumer<ModelResourceLocation, UnbakedModel> one, Operation<Void> original) {
        if (FbBake.hands() < 2) { original.call(top, one); return; }
        long began = System.nanoTime();
        Map raw = unbakedCache, parts = bakedCache, done = bakedTopLevelModels;
        var others = new HashMap<ModelResourceLocation, UnbakedModel>();
        var groups = FbBake.plain(top, raw, others);
        boolean good;
        Map fastParts = new ConcurrentHashMap<>(1 << 16), fastDone = new ConcurrentHashMap<>(1 << 17), all = new ConcurrentHashMap<>(raw);
        try {
            unbakedCache = all; bakedCache = fastParts; bakedTopLevelModels = fastDone;
            good = FbBake.run(groups, one, fastDone);
        } finally { unbakedCache = raw; bakedCache = parts; bakedTopLevelModels = done; }
        if (good) { parts.putAll(fastParts); done.putAll(fastDone); others.forEach(one); } else original.call(top, one);
        FbBake.told(top.size() - others.size(), others.size(), began);
        if (FbBake.CHECK) {
            Map slowParts = new HashMap<>(), slowDone = new HashMap<>();
            try { bakedCache = slowParts; bakedTopLevelModels = slowDone; original.call(top, one); } finally { bakedCache = parts; bakedTopLevelModels = done; }
            FbBake.compare("partes", parts, slowParts);
            FbBake.compare("prontos", done, slowDone);
        }
        FbBake.forget();
    }
}
