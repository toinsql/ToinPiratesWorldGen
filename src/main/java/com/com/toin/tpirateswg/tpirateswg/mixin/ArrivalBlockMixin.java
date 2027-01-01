package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Em que bloco a pessoa esta?" num lugar que ainda nao nasceu: ar, por enquanto. Antes a pergunta parava o servidor ate o chao nascer (27 s medidos). */
@Mixin(Entity.class)
public abstract class ArrivalBlockMixin {
    @Inject(method = "getInBlockState", at = @At("HEAD"), cancellable = true)
    private void tpirateswg$later(CallbackInfoReturnable<BlockState> cir) {
        if ((Object) this instanceof ServerPlayer p && p.getServer().isSameThread() && p.serverLevel().getChunkSource().getChunkNow(p.getBlockX() >> 4, p.getBlockZ() >> 4) == null)
            cir.setReturnValue(Blocks.AIR.defaultBlockState());
    }
}
