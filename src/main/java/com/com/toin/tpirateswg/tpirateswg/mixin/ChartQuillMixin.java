package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbChart;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O navegador risca o mapa sem gastar tinta. */
@Pseudo
@Mixin(targets = "br.com.toin.piratemaps.PirateMaps", remap = false)
public class ChartQuillMixin {
    @Inject(method = "findInk", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$free(ServerPlayer player, CallbackInfoReturnable<ItemStack> cir) { if (FbChart.free(player)) cir.setReturnValue(new ItemStack(Items.INK_SAC, 64)); }
}
