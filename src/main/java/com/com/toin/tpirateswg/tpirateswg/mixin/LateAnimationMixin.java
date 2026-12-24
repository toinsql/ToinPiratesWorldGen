package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbAnimations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Arquivo grande de animacao da GeckoLib e lido so quando alguem o usa. */
@Pseudo
@Mixin(targets = "software.bernie.geckolib.loading.FileLoader", remap = false)
public class LateAnimationMixin {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "loadAnimationsFile", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$late(ResourceLocation id, ResourceManager from, CallbackInfoReturnable ci) {
        var late = FbAnimations.late(id, from);
        if (late != null) ci.setReturnValue(late);
    }
}
