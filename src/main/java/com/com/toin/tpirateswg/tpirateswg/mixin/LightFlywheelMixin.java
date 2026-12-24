package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbProfile;
import com.mojang.blaze3d.platform.GlUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No automatico, o Flywheel da ao video integrado da AMD o modo feito para placa propria: a mesma imagem por quatro vezes o custo. */
@Pseudo @Mixin(targets = "dev.engine_room.flywheel.impl.BackendManagerImpl", remap = false)
public abstract class LightFlywheelMixin {
    @Inject(method = "defaultBackend", at = @At("RETURN"), cancellable = true, require = 0)
    private static void tpirateswg$light(CallbackInfoReturnable<Object> cir) {
        try {
            if (!FbProfile.own(GlUtil.getRenderer())) cir.setReturnValue(Class.forName("dev.engine_room.flywheel.backend.Backends").getField("INSTANCING").get(null));
        } catch (Throwable t) { com.mojang.logging.LogUtils.getLogger().warn("Flywheel fica no modo dele: {}", t.toString()); }
    }
}
