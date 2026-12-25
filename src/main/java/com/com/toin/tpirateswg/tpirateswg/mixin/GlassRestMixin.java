package com.com.toin.tpirateswg.tpirateswg.mixin;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Os vidros de cada navio eram procurados bloco a bloco a cada mudanca no casco, ate todo quadro; a lista agora vale 400 ms. */
@Pseudo @Mixin(targets = "com.toin.piratesableseas.client.MarineViewRenderer", remap = false)
public class GlassRestMixin {
    @Unique private static final Map<Object, Object[]> tpirateswg$glass = new WeakHashMap<>();

    @Inject(method = "glassBoxes", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$recent(@org.spongepowered.asm.mixin.injection.Coerce Object map, Object ship, CallbackInfoReturnable<List<?>> cir) {
        var had = ship == null ? null : tpirateswg$glass.get(ship);
        if (had != null && System.currentTimeMillis() - (long) had[0] < 400) cir.setReturnValue((List<?>) had[1]);
    }

    @Inject(method = "glassBoxes", at = @At("RETURN"), require = 0)
    private static void tpirateswg$note(@org.spongepowered.asm.mixin.injection.Coerce Object map, Object ship, CallbackInfoReturnable<List<?>> cir) {
        if (ship == null) return;
        var had = tpirateswg$glass.get(ship);
        if (had == null || System.currentTimeMillis() - (long) had[0] >= 400) tpirateswg$glass.put(ship, new Object[]{System.currentTimeMillis(), cir.getReturnValue()});
    }
}
