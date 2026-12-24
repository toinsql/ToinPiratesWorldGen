package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbTrust;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Navio que confia na tripulacao aguenta parte das pancadas sem furar. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.hull.HullDamageManager", remap = false)
public class HullTrustMixin {
    @Inject(method = "impact", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$hold(ServerLevel level, BlockPos pos, BlockPos other, double speed, double strength, CallbackInfo ci) { if (FbTrust.holds(level, pos)) ci.cancel(); }
}
