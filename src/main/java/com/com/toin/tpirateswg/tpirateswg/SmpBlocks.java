package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Blocos próprios do remake: a grama cinza de onde já pegou fogo e o chão físico (invisível) do arco-íris. */
final class SmpBlocks {
    static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(tpirateswg.MODID);
    static final DeferredBlock<Block> BURNT_GRASS = REGISTER.register("grama_queimada", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.COARSE_DIRT)));
    static final DeferredBlock<Rainbow> RAINBOW = REGISTER.register("trilha_arco_iris", Rainbow::new);

    /** A luz colorida é desenhada pelo cliente; aqui fica só a colisão, em degraus de 1/8, e o brilho. */
    static final class Rainbow extends Block {
        static final IntegerProperty HEIGHT = IntegerProperty.create("height", 1, 8);
        private static final VoxelShape[] SHAPES = java.util.stream.IntStream.rangeClosed(0, 8).mapToObj(i -> box(0, 0, 0, 16, Math.max(1, i * 2), 16)).toArray(VoxelShape[]::new);

        Rainbow() {
            super(BlockBehaviour.Properties.of().strength(-1, 3600000).noLootTable().noOcclusion().sound(SoundType.AMETHYST)
                    .lightLevel(s -> 12).pushReaction(PushReaction.BLOCK).isValidSpawn((s, l, p, t) -> false).isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false));
            registerDefaultState(stateDefinition.any().setValue(HEIGHT, 8));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HEIGHT); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(HEIGHT)]; }
        @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; }
        @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
    }
}
