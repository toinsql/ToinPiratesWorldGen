package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpNpcs;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A troca de aldeoes do Villagers Reborn passa por uma fila propria. No SMP ninguem entra nela. */
@Pseudo
@Mixin(targets = "com.javic.slimpatch.events.VanillaReplacementHandler", remap = false)
public class VillagerSwapMixin {
    @Inject(method = {"canQueueVillager", "shouldReplaceQueuedVillager"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$ours(Villager villager, CallbackInfoReturnable<Boolean> cir) {
        if (SmpNpcs.smp(villager.level())) cir.setReturnValue(false);
    }
}
