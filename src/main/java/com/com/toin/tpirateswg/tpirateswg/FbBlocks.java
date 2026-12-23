package com.com.toin.tpirateswg.tpirateswg;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** O mural de recompensas das vilas e cidades. */
final class FbBlocks {
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, tpirateswg.MODID);
    static final Supplier<Board> MURAL = SmpBlocks.REGISTER.register("mural_de_recompensas", () -> new Board(BlockBehaviour.Properties.of().strength(2.5f, 1200).sound(SoundType.WOOD).noOcclusion()));
    static final Supplier<BlockEntityType<Tile>> MURAL_TILE = TILES.register("mural_de_recompensas", () -> BlockEntityType.Builder.of(Tile::new, MURAL.get()).build(null));
    static final Supplier<Item> MURAL_ITEM = ModRegistries.ITEMS.register("mural_de_recompensas", () -> new BlockItem(MURAL.get(), new Item.Properties()));

    private FbBlocks() {}

    static void init() {}
    static void register(IEventBus bus) { TILES.register(bus); }

    static final class Tile extends BlockEntity { Tile(BlockPos p, BlockState s) { super(MURAL_TILE.get(), p, s); } }

    static final class Board extends BaseEntityBlock {
        private static final com.mojang.serialization.MapCodec<Board> CODEC = simpleCodec(Board::new);
        private static final VoxelShape NS = box(0, 0, 5, 16, 32, 11), EW = box(5, 0, 0, 11, 32, 16);
        Board(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)); }
        @Override protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HorizontalDirectionalBlock.FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(HorizontalDirectionalBlock.FACING).getAxis() == Direction.Axis.Z ? NS : EW; }
        @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Tile(p, s); }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos p, Player who, BlockHitResult hit) {
            if (who instanceof ServerPlayer sp) FbBounty.open(sp);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    /** Levanta um mural em espaco livre, virado para quem passa. So ocupa ar. */
    static boolean plant(ServerLevel level, BlockPos near, java.util.SplittableRandom rng) {
        BlockPos best = null;
        Direction face = Direction.NORTH;
        double top = -1;
        for (int n = 0; n < 220; n++) {
            var at = near.offset(rng.nextInt(-14, 15), rng.nextInt(-3, 4), rng.nextInt(-14, 15));
            if (level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) == null || !level.canSeeSky(at)) continue;
            for (var f : Direction.Plane.HORIZONTAL) {
                double v = fits(level, at, f);
                if (v > top) { top = v; best = at; face = f; }
            }
        }
        if (best == null || top < 0) return false;
        level.setBlockAndUpdate(best, MURAL.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, face));
        return true;
    }

    /** -1 se nao cabe. Pontua chao de rua na frente e parede atras. */
    private static double fits(ServerLevel level, BlockPos at, Direction face) {
        var side = face.getClockWise();
        for (int i = -1; i <= 1; i++) {
            var p = at.relative(side, i);
            if (level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) == null || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) return -1;
            for (int y = 0; y < 3; y++) if (!level.isEmptyBlock(p.above(y))) return -1;
            for (int d = 1; d <= 2; d++) for (int y = 0; y < 2; y++) if (!level.getBlockState(p.relative(face, d).above(y)).getCollisionShape(level, p.relative(face, d).above(y)).isEmpty()) return -1;
        }
        double v = 0;
        for (int d = 1; d <= 4; d++) {
            var under = level.getBlockState(at.relative(face, d).below());
            if (under.is(net.minecraft.world.level.block.Blocks.DIRT_PATH) || under.is(net.minecraft.tags.BlockTags.PLANKS) || under.is(net.neoforged.neoforge.common.Tags.Blocks.COBBLESTONES) || under.is(net.minecraft.world.level.block.Blocks.GRAVEL) || under.is(net.minecraft.tags.BlockTags.STONE_BRICKS)) v += 1;
        }
        if (!level.isEmptyBlock(at.relative(face.getOpposite()))) v += 1.5;
        return v;
    }
}
