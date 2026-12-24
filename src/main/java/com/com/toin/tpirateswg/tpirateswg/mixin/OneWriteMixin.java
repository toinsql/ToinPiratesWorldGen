package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.io.BufferedOutputStream;
import java.io.OutputStream;
import net.minecraft.nbt.NbtIo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O jogo grava mundo e jogador pedindo ao disco que confirme cada pedaco de 8 KB: 45 esperas em um arquivo de 360 KB, dois segundos com o
 * servidor parado em disco ocupado. O arquivo vai inteiro de uma vez, com a mesma confirmacao.
 */
@Mixin(NbtIo.class)
public abstract class OneWriteMixin {
    @WrapOperation(method = "writeCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V", at = @At(value = "NEW", target = "(Ljava/io/OutputStream;)Ljava/io/BufferedOutputStream;"))
    private static BufferedOutputStream tpirateswg$whole(OutputStream out, Operation<BufferedOutputStream> original) { return new BufferedOutputStream(out, 1 << 20); }
}
