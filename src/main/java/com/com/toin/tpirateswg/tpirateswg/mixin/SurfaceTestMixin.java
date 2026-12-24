package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbSurface;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$TestRuleSource")
public interface SurfaceTestMixin extends FbSurface.When {
    @Override @Accessor("ifTrue") SurfaceRules.ConditionSource tpirateswg$when();
    @Override @Accessor("thenRun") SurfaceRules.RuleSource tpirateswg$then();
}
