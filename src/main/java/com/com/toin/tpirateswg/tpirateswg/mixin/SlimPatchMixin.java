package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimate;
import com.com.toin.tpirateswg.tpirateswg.SmpNpcs;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O Villagers Reborn troca todo aldeao pelo dele. No SMP os moradores sao os nossos, e os do mod continuam fora daqui. */
@Pseudo
@Mixin(targets = "com.javic.slimpatch.SlimPatch", remap = false)
public class SlimPatchMixin {
    @Inject(method = "replaceVanillaEntities", at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$ours(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (SmpNpcs.smp(event.getLevel()) && SmpNpcs.person(event.getEntity())) ci.cancel();
    }
}
