package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O NeoForge carrega na hora o chunk para onde uma entidade foi. Para uma pessoa indo a terreno que ainda nao existe, isso para
 * o servidor inteiro ate a ilha nascer (26 s medidos). O resultado nao e usado: para jogadores o pedido normal de chunk basta.
 */
@Mixin(Entity.class)
public abstract class ArrivalChunkMixin {
    @WrapOperation(method = "setPosRaw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;"), require = 0)
    private LevelChunk tpirateswg$later(Level level, int x, int z, Operation<LevelChunk> original) {
        if ((Object) this instanceof ServerPlayer p && p.serverLevel().getChunkSource().getChunkNow(x, z) == null) return null;
        return original.call(level, x, z);
    }
}
