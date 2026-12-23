package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpClimate;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A forca global das ondas fica fixa: chuva e trovoada ja entram na altura de cada lugar. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.SableSeasMod", remap = false)
public class SeaWeatherMixin {
    @Redirect(method = "onLevelTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isThundering()Z"), require = 0)
    private boolean tpirateswg$thunder(Level level) { return !SmpClimate.rules(level) && level.isThundering(); }

    @Redirect(method = "onLevelTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isRaining()Z"), require = 0)
    private boolean tpirateswg$rain(Level level) { return !SmpClimate.rules(level) && level.isRaining(); }
}
