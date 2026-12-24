package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Um mod que cita um bloco inexistente faz o jogo jogar fora a etiqueta inteira. No pacote, o Create Submarine derrubava assim
 * minecraft:logs, mineable/pickaxe, axe e shovel, e com elas a sable:light: ferramenta sem efeito e navio de madeira pesando o dobro.
 * Aqui so o nome que falta fica de fora.
 */
@Mixin(TagEntry.class)
public abstract class TagHoleMixin {
    @Shadow @Final private ResourceLocation id;
    private static final java.util.Set<String> TPIRATESWG$SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Inject(method = "build", at = @At("RETURN"), cancellable = true)
    private void tpirateswg$skip(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        if (TPIRATESWG$SEEN.add(id.toString())) com.mojang.logging.LogUtils.getLogger().info("Etiqueta segue sem {}, que nao existe", id);
        cir.setReturnValue(true);
    }
}
