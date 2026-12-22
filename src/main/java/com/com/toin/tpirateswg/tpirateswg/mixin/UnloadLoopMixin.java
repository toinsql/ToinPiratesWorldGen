package com.com.toin.tpirateswg.tpirateswg.mixin;

import java.util.Queue;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sair do mundo com terreno ainda gerando prendia o jogo em "Salvando mundo": o chunk pendente volta para a fila
 * no mesmo instante, e ao fechar o laço original nunca para. Cada passada agora só atende quem já estava na fila,
 * o servidor respira entre elas e a geração pendente termina.
 */
@Mixin(ChunkMap.class)
public class UnloadLoopMixin {
    @Unique private int tpirateswg$left;

    @Inject(method = "processUnloads", at = @At("HEAD"))
    private void tpirateswg$count(BooleanSupplier hasMoreTime, CallbackInfo ci) { tpirateswg$left = -1; }

    @Redirect(method = "processUnloads", at = @At(value = "INVOKE", target = "Ljava/util/Queue;poll()Ljava/lang/Object;"))
    private Object tpirateswg$poll(Queue<Runnable> queue) {
        // Contado na primeira retirada: a parte de cima do método ainda acrescenta chunks à fila.
        if (tpirateswg$left < 0) tpirateswg$left = queue.size();
        return tpirateswg$left-- > 0 ? queue.poll() : null;
    }
}
