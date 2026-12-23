package com.com.toin.tpirateswg.tpirateswg;

import java.util.Optional;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * Tesouros perdidos: no maximo um bau enterrado por ilha, sempre no mesmo lugar para a mesma seed.
 * O mapa do tesouro vira do mod de mapas; {@link #locate} e {@link SmpTreasureFoundEvent} sao a porta de entrada dele.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpTreasures {
    static final String TAG = "tpirateswg_tesouro";
    static final int DEPTH = 3;

    private SmpTreasures() {}

    /** Centro do chunk onde o tesouro da ilha em (x, z) esta enterrado. Vazio se a ilha nao guarda nenhum. */
    public static Optional<BlockPos> locate(ServerLevel level, int x, int z) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return Optional.empty();
        var spot = spot(g.naturalBiomes(), g.naturalBiomes().layout().cellAt(x, z));
        return Optional.ofNullable(spot).map(c -> c.getMiddleBlockPosition(63));
    }

    static boolean holds(SmpAtlas.Chart chart, NaturalIslands.Island island) {
        var def = chart.definition(island);
        if (def == null || chart.atlas.version() != 2 || !chart.atlas.islets() || chart.atlas.realm(island.x()) == SmpAtlas.HELL) return false;
        if (!def.repeatable()) return true;
        // Ilhas repetiveis: mais longe, mais chance de alguem ter escondido algo.
        double chance = .18 + .05 * chart.grade(island.x(), island.z());
        return new SplittableRandom(island.salt() ^ 0x5445534FL).nextDouble() < chance;
    }

    static ChunkPos spot(NaturalBiomeSource source, NaturalIslands.Island island) {
        if (!holds(source.chart(), island)) return null;
        var rng = new SplittableRandom(island.salt() ^ 0x54455355524FL);
        ChunkPos best = new ChunkPos(island.x() >> 4, island.z() >> 4);
        double score = -1;
        for (int n = 0; n < 40; n++) {
            double angle = rng.nextDouble(Math.TAU), reach = island.radius() * (n < 20 ? .35 + .6 * rng.nextDouble() : rng.nextDouble() * .7);
            var cp = new ChunkPos((int) Math.floor(island.x() + reach * Math.cos(angle)) >> 4, (int) Math.floor(island.z() + reach * Math.sin(angle)) >> 4);
            double inland = island.interior(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
            // Perto da praia, mas em terra: enterrar tesouro no miolo da vila nao faz sentido.
            double value = inland < 14 ? inland / 100 : 1 - Math.abs(inland - 45) / 1500;
            if (value > score) { score = value; best = cp; }
            if (inland >= 20 && inland <= 90) break;
        }
        return best;
    }

    @SubscribeEvent static void bury(ChunkEvent.Load event) {
        if (!event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level)
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        var cp = event.getChunk().getPos();
        var source = g.naturalBiomes();
        var island = source.layout().cellAt(cp.getMiddleBlockX(), cp.getMiddleBlockZ());
        if (!island.occupied() || !cp.equals(spot(source, island))) return;
        var def = source.chart().definition(island);
        var server = level.getServer();
        server.tell(new TickTask(server.getTickCount(), () -> {
            var chunk = level.getChunkSource().getChunkNow(cp.x, cp.z);
            if (chunk == null || find(chunk) != null) return;
            place(level, chunk, def, island.salt());
        }));
    }

    private static boolean soil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(BlockTags.NYLIUM) || state.is(BlockTags.TERRACOTTA) || state.is(BlockTags.SNOW) || state.is(BlockTags.ICE)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.END_STONE) || state.is(Blocks.SANDSTONE) || state.is(Blocks.WHITE_WOOL);
    }

    private static void place(ServerLevel level, LevelChunk chunk, SmpAtlas.Definition def, long salt) {
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        BlockPos best = null;
        int most = -1;
        int start = Math.floorMod(salt >> 9, 196);
        for (int n = 0; n < 196 && most < 7; n++) {
            int k = (start + n * 37) % 196, x = cp.getMinBlockX() + 1 + k % 14, z = cp.getMinBlockZ() + 1 + k / 14;
            int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
            while (y > level.getMinBuildHeight() + 6 && !soil(chunk.getBlockState(pos.set(x, y, z))) && chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - y < 24) y--;
            int solid = 0;
            for (int d = 0; d < 5; d++) if (soil(chunk.getBlockState(pos.set(x, y - d, z)))) solid++;
            boolean open = !chunk.getBlockState(pos.set(x, y + 1, z)).isSolid() && y == chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
            int value = solid + (open ? 2 : 0);
            if (value > most) { most = value; best = new BlockPos(x, y - DEPTH, z); }
        }
        if (best == null || best.getY() <= level.getMinBuildHeight()) return;
        boolean wet = !chunk.getFluidState(best).isEmpty();
        level.setBlock(best, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, net.minecraft.core.Direction.from2DDataValue((int) (salt & 3)))
                .setValue(BlockStateProperties.WATERLOGGED, wet), 2);
        if (!(level.getBlockEntity(best) instanceof ChestBlockEntity chest)) return;
        String table = def.repeatable() ? "tesouro/mar_" + def.sea() : "tesouro/" + def.id();
        chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, table)), salt);
        chest.getPersistentData().putString(TAG, def.id());
        chest.setChanged();
    }

    static BlockPos find(LevelChunk chunk) {
        for (var e : chunk.getBlockEntities().entrySet())
            if (e.getValue() instanceof ChestBlockEntity chest && chest.getPersistentData().contains(TAG)) return e.getKey();
        return null;
    }

    @SubscribeEvent static void opened(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player) found(player, event.getPos());
    }

    /** Quebrar o bau tambem conta: o loot cai do mesmo jeito. */
    @SubscribeEvent static void broken(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
        if (!event.isCanceled() && event.getPlayer() instanceof ServerPlayer player) found(player, event.getPos());
    }

    private static void found(ServerPlayer player, BlockPos pos) {
        if (player.serverLevel().getBlockEntity(pos) instanceof ChestBlockEntity chest && chest.getLootTable() != null && chest.getPersistentData().contains(TAG))
            NeoForge.EVENT_BUS.post(new SmpTreasureFoundEvent(player, chest.getPersistentData().getString(TAG), pos.immutable()));
    }

    /** Rumo e passos a partir do centro da ilha, sem coordenada: o mapa de verdade vem com o mod de mapas. */
    static String clue(NaturalIslands.Island island, ChunkPos spot) {
        int dx = spot.getMiddleBlockX() - island.x(), dz = spot.getMiddleBlockZ() - island.z();
        String[] names = {"leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste"};
        int steps = (int) (Math.round(Math.hypot(dx, dz) / 10) * 10);
        if (steps < 20) return "bem no meio da ilha";
        return "a uns " + steps + " passos do centro, para " + names[Math.floorMod(Math.round((float) (Math.atan2(dz, dx) / (Math.PI / 4))), 8)];
    }
}
