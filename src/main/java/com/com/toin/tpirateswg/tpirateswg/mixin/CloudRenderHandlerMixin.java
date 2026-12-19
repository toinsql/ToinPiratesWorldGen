// Disabled: Distant Horizons is not present in runtime dependencies
// Uncomment and add Distant Horizons to dependencies if needed in the future.
package com.com.toin.tpirateswg.tpirateswg.mixin;

/*
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = com.seibel.distanthorizons.core.render.renderer.CloudRenderHandler.class, remap = false)
public class CloudRenderHandlerMixin {

    @Redirect(
        method = "preRender",
        at = @At(
            value = "INVOKE",
            target = "Lcom/seibel/distanthorizons/core/wrapperInterfaces/world/ILevelWrapper;getMaxHeight()I"
        ),
        remap = false
    )
    private int redirectGetMaxHeight(ILevelWrapper instance) {
        // Distant Horizons adds 200 to this value to determine the cloud height.
        // We want volumetric clouds at exactly Y = 641, so 641 - 200 = 441.
        return 441;
    }
}
*/
