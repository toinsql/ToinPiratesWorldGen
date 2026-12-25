package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbShare;
import net.minecraft.client.resources.model.SimpleBakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Anota os modelos prontos para as faces iguais serem divididas depois da carga. */
@Mixin(SimpleBakedModel.class)
public class SharedModelMixin {
    @Inject(method = "<init>*", at = @At("RETURN"))
    private void tpirateswg$made(CallbackInfo ci) { FbShare.made((SimpleBakedModel) (Object) this); }
}
