package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbHullBoxes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** O recorte do mar em volta do casco percorria todas as caixas do navio em cada pedaco de agua, tres vezes por quadro. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.hull.HullInteriorQuery$RenderHulls", remap = false)
public abstract class HullBoxesMixin {
    @WrapOperation(method = "clip", require = 0, at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int tpirateswg$count(List<?> boxes, Operation<Integer> original, @Local(name = "lx0") double x0, @Local(name = "lz0") double z0,
                                 @Local(name = "lx1") double x1, @Local(name = "lz1") double z1, @Share("near") LocalRef<List<?>> near, @Share("whole") LocalRef<List<?>> whole) {
        // A conta e refeita a cada navio; dentro do mesmo navio a lista ja escolhida vale ate o fim.
        if (whole.get() != boxes || near.get() == null) { near.set(FbHullBoxes.near(boxes, x0, z0, x1, z1)); whole.set(boxes); }
        return near.get().size();
    }

    @WrapOperation(method = "clip", require = 0, at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;"))
    private Object tpirateswg$one(List<?> boxes, int i, Operation<Object> original, @Share("near") LocalRef<List<?>> near) { return near.get() == null ? original.call(boxes, i) : near.get().get(i); }
}
