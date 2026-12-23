package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.LodHooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ChunkEvent.Unload nao dispara quando o jogador e teleportado; este metodo passa por todo descarte. */
@Mixin(ClientLevel.class)
abstract class ClientUnloadMixin {
    @Inject(method = "unload", at = @At("HEAD"))
    private void tpirateswg$keepShape(LevelChunk chunk, CallbackInfo ci) {
        LodHooks.leaving((ClientLevel) (Object) this, chunk);
    }
}
