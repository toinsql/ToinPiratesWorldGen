package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbSurface;
import java.util.List;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$SequenceRuleSource")
public class SurfaceSequenceMixin implements FbSurface.Many {
    @Shadow @Final private List<SurfaceRules.RuleSource> sequence;

    @Override public List<SurfaceRules.RuleSource> tpirateswg$all() { return sequence; }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "apply(Lnet/minecraft/world/level/levelgen/SurfaceRules$Context;)Lnet/minecraft/world/level/levelgen/SurfaceRules$SurfaceRule;", at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$byBiome(@Coerce Object context, CallbackInfoReturnable cir) {
        var rule = FbSurface.of(sequence, context);
        if (rule != null) cir.setReturnValue(rule);
    }
}
