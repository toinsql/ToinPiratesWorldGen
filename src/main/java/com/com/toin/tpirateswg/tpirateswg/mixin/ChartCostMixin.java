package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbChart;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Aumentar a folha tambem nao pede tinta do navegador. */
@Pseudo
@Mixin(targets = "br.com.toin.piratemaps.Cartography", remap = false)
public class ChartCostMixin {
    @ModifyVariable(method = {"hasMaterials", "spendMaterials"}, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private static int tpirateswg$ink(int ink, @Local(argsOnly = true) ServerPlayer player) { return FbChart.free(player) ? 0 : ink; }
}
