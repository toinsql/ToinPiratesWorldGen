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

/** A mesma pergunta de {@link LoneShapeMixin}, na conta do peso de cada peca: a forma sozinha vem de um mundo vazio. */
@Pseudo @Mixin(targets = "dev.ryanhcode.sable.api.physics.mass.MassTracker$1", remap = false)
public abstract class LoneMassMixin {
    @WrapOperation(method = "lambda$apply$0", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private static VoxelShape tpirateswg$alone(BlockState state, BlockGetter level, BlockPos at, Operation<VoxelShape> original) {
        try { return original.call(state, EmptyBlockGetter.INSTANCE, at); } catch (RuntimeException e) { return original.call(state, level, at); }
    }

    @WrapOperation(method = "lambda$apply$0", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isCollisionShapeFullBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean tpirateswg$full(BlockState state, BlockGetter level, BlockPos at, Operation<Boolean> original) {
        try { return original.call(state, EmptyBlockGetter.INSTANCE, at); } catch (RuntimeException e) { return original.call(state, level, at); }
    }
}
