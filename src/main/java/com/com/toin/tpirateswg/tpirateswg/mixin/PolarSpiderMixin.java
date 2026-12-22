package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpRemakeWorld;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Aranhas atacam de dia do mesmo jeito nos polos e na Ilha das Aranhas. */
@Mixin(targets = {"net.minecraft.world.entity.monster.Spider$SpiderTargetGoal"})
public class PolarSpiderMixin {
    @Redirect(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getLightLevelDependentMagicValue()F"))
    private float tpirateswg$dark(Mob mob) {
        return SmpRemakeWorld.sunless(mob) ? 0 : mob.getLightLevelDependentMagicValue();
    }
}
