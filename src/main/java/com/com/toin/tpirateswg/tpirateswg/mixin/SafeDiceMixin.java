package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** O sorteio do mundo aguenta ser usado por duas linhas de execucao: algum mod do pacote faz isso ao gerar terreno, e o jogo fechava na hora. */
@Mixin(Level.class)
public abstract class SafeDiceMixin {
    @SuppressWarnings("deprecation")
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;create()Lnet/minecraft/util/RandomSource;"), require = 0)
    private RandomSource tpirateswg$safe(RandomSource plain) { return RandomSource.createThreadSafe(); }
}
