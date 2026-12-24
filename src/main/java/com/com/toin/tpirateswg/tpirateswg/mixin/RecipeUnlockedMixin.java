package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.UnlockIndex;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Usa o indice de UnlockIndexMixin. */
@Mixin(RecipeUnlockedTrigger.class)
public abstract class RecipeUnlockedMixin {
    @Inject(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)V", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$fast(ServerPlayer player, RecipeHolder<?> recipe, CallbackInfo ci) {
        ((UnlockIndex) this).tpirateswg$unlocked(player, recipe.id());
        ci.cancel();
    }
}
