package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpLodFar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O pacote de shader dissolve os chunks na borda da distancia. Com a vista ao longe ligada, a borda dele vai para o horizonte. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.CameraUniforms", remap = false)
public class IrisFarMixin {
    @Inject(method = "getRenderDistanceInBlocks", at = @At("RETURN"), cancellable = true, require = 0)
    private static void tpirateswg$horizon(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(SmpLodFar.push(cir.getReturnValue()));
    }
}
