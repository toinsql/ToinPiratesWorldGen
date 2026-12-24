package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpNpcs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

/** Carry On so levanta bicho pacifico e de tamanho normal: agachar atras de gente ou de inimigo e furto, nao colo. */
@Pseudo
@Mixin(targets = "tschipp.carryon.common.carry.PickupHandler", remap = false)
public class CarryMixin {
    @Inject(method = "tryPickupEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$peaceful(ServerPlayer player, Entity entity, Function<Entity, Boolean> check, CallbackInfoReturnable<Boolean> cir) { if (!SmpNpcs.liftable(entity)) cir.setReturnValue(false); }
}
