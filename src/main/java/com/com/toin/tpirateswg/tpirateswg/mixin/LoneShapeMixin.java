package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O Sable pergunta uma vez a forma de cada bloco na posicao (0, 0, 0) do mundo. Peca que olha os vizinhos (mastro e verga) fazia o servidor
 * gerar o centro do Reino na hora, oito segundos parado, com a pessoa em qualquer mar. A forma sozinha se pergunta a um mundo vazio.
 */
@Pseudo @Mixin(targets = {"dev.ryanhcode.sable.physics.chunk.VoxelNeighborhoodState$1", "dev.ryanhcode.sable.physics.chunk.VoxelNeighborhoodState$2"}, remap = false)
public abstract class LoneShapeMixin {
    @WrapOperation(method = "apply(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/lang/Boolean;", require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape tpirateswg$alone(BlockState state, BlockGetter level, BlockPos at, Operation<VoxelShape> original) {
        try { return original.call(state, EmptyBlockGetter.INSTANCE, at); } catch (RuntimeException e) { return original.call(state, level, at); }
    }

    @WrapOperation(method = "apply(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/lang/Boolean;", require = 0,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isCollisionShapeFullBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean tpirateswg$full(BlockState state, BlockGetter level, BlockPos at, Operation<Boolean> original) {
        try { return original.call(state, EmptyBlockGetter.INSTANCE, at); } catch (RuntimeException e) { return original.call(state, level, at); }
    }
}
