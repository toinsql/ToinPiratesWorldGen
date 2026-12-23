package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbHelm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Carpinteiro remenda o casco sem gastar a tabua. */
@Pseudo
@Mixin(targets = "com.toin.piratesableseas.hull.HullDamageManager", remap = false)
public class HullPatchMixin {
    @Redirect(method = "repair", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), require = 0)
    private static void tpirateswg$keep(ItemStack stack, int n, PlayerInteractEvent.RightClickBlock event) { FbHelm.patch(event.getEntity(), stack, n); }
}
