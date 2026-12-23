package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpFishing;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Os mares e aneis do mod entram no livro do pescador. */
@Pseudo
@Mixin(targets = "br.com.toin.reelandripple.data.FishRegion", remap = false)
public class FishRegionMixin {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "fromBiomeId", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$region(ResourceLocation biome, CallbackInfoReturnable cir) {
        var name = SmpFishing.region(biome);
        if (name == null) return;
        try { cir.setReturnValue(Enum.valueOf((Class) Class.forName("br.com.toin.reelandripple.data.FishRegion", false, FishRegionMixin.class.getClassLoader()), name)); }
        catch (ClassNotFoundException | IllegalArgumentException ignored) {}
    }
}
