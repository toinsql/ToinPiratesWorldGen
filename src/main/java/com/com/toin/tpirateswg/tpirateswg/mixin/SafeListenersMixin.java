package com.com.toin.tpirateswg.tpirateswg.mixin;

import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ha mod que cadastra eventos do Architectury numa linha paralela enquanto o menu ja esta rodando, e a lista mudava no meio da leitura:
 * o jogo fechava com ConcurrentModificationException. A lista lida nunca muda; quem cadastra poe outra no lugar.
 */
@Pseudo @Mixin(targets = "dev.architectury.event.EventFactory$EventImpl", remap = false)
public abstract class SafeListenersMixin {
    @Shadow private Object invoker;
    @Shadow private ArrayList<Object> listeners;

    @Inject(method = "register", at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$copy(Object listener, CallbackInfo ci) {
        synchronized (this) { var l = new ArrayList<>(listeners); l.add(listener); listeners = l; invoker = null; }
        ci.cancel();
    }
    @Inject(method = "unregister", at = @At("HEAD"), cancellable = true, require = 0)
    private void tpirateswg$drop(Object listener, CallbackInfo ci) {
        synchronized (this) { var l = new ArrayList<>(listeners); l.remove(listener); listeners = l; invoker = null; }
        ci.cancel();
    }
}
