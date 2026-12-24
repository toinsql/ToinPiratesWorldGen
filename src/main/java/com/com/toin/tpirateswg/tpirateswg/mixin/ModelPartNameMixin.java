package com.com.toin.tpirateswg.tpirateswg.mixin;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Animacao por nome procurava cada osso no modelo inteiro em todo quadro. Os ossos nao mudam: a primeira busca vale para sempre. */
@Mixin(HierarchicalModel.class)
public abstract class ModelPartNameMixin {
    @Shadow public abstract ModelPart root();
    @Unique private Map<String, Optional<ModelPart>> tpirateswg$parts;
    @Unique private ModelPart tpirateswg$from;

    @Inject(method = "getAnyDescendantWithName", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$known(String name, CallbackInfoReturnable<Optional<ModelPart>> cir) {
        if (tpirateswg$parts == null || tpirateswg$from != root()) return;
        var found = tpirateswg$parts.get(name);
        if (found != null) cir.setReturnValue(found);
    }

    @Inject(method = "getAnyDescendantWithName", at = @At("RETURN"))
    private void tpirateswg$learn(String name, CallbackInfoReturnable<Optional<ModelPart>> cir) {
        var root = root();
        if (tpirateswg$parts == null || tpirateswg$from != root) { tpirateswg$parts = new HashMap<>(); tpirateswg$from = root; }
        tpirateswg$parts.put(name, cir.getReturnValue());
    }
}
