package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.FbFruitStage;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Cada momento do quadro chama so os desenhistas de golpe que o usam. */
@Pseudo
@Mixin(targets = "spmovesets.compat.ClientEventBridge", remap = false)
public class FruitStageMixin {
    @Redirect(method = "lambda$stage$0", at = @At(value = "INVOKE", target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;"), require = 0)
    private static Event tpirateswg$few(IEventBus bus, Event event, RenderLevelStageEvent from, MultiBufferSource.BufferSource shared) {
        return FbFruitStage.post(from.getStage(), event) ? event : bus.post(event);
    }
}
