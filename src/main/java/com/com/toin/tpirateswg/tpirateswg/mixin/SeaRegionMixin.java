package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpSeaBands;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O Sable Seas escolhe a onda pelo clima do mundo inteiro. No SMP cada lugar tem o seu. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.ocean.RegionalSea", remap = false)
public class SeaRegionMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$local(Level level, CallbackInfo ci) {
        if (SmpSeaBands.tick(level)) ci.cancel();
    }
}
