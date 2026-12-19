package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpKingdom;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create 6.0.10 routes both moving and stationary block breakers through this helper. */
@Pseudo
@Mixin(targets="com.simibubi.create.foundation.utility.BlockHelper", remap=false)
abstract class KingdomCreateMixin {
    @Inject(method="destroyBlockAs", at=@At("HEAD"), cancellable=true, remap=false)
    private static void tpirateswg$protectMachineTarget(Level level, BlockPos target, Player player,
            ItemStack tool, float chance, Consumer<ItemStack> drops, CallbackInfo ci) {
        if (SmpKingdom.protectedAt(level,target)) ci.cancel();
    }
}
