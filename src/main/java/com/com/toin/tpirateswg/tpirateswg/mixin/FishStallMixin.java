package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpNpcs;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No SMP a tenda nao brota em qualquer praia: SmpFishing escolhe o lugar. */
@Pseudo
@Mixin(targets = "br.com.toin.reelandripple.world.CoastalStallSpawner", remap = false)
public class FishStallMixin {
    @Inject(method = "trySpawnCoastalStallNearPlayers", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$stall(ServerLevel level, CallbackInfo ci) { if (SmpNpcs.smp(level)) ci.cancel(); }
}
