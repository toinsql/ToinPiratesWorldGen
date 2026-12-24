package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * Bau, cama, vaso, placa e estandarte so aparecem quando tem a ficha deles no chunk. As pecas postas direto na geracao saiam sem ela.
 * Completa na carga, antes de o chunk ir para as pessoas, e assim conserta tambem os mundos ja gerados.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpTileRepair {
    static int fixed;

    private SmpTileRepair() {}

    @SubscribeEvent static void load(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk) || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator)) return;
        var sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            var s = sections[i];
            // A paleta responde sem olhar bloco a bloco: a grande maioria das secoes para aqui.
            if (s.hasOnlyAir() || !s.maybeHas(BlockState::hasBlockEntity)) continue;
            int y0 = chunk.getMinBuildHeight() + (i << 4);
            for (int n = 0; n < 4096; n++) {
                var state = s.getBlockState(n & 15, n >> 8, n >> 4 & 15);
                if (!state.hasBlockEntity()) continue;
                var pos = new BlockPos(chunk.getPos().getBlockX(n & 15), y0 + (n >> 8), chunk.getPos().getBlockZ(n >> 4 & 15));
                if (chunk.getBlockEntities().containsKey(pos)) continue;
                try { if (chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE) != null) fixed++; } catch (RuntimeException x) { com.mojang.logging.LogUtils.getLogger().debug("sem ficha em {}: {}", pos, x.toString()); }
            }
        }
    }
}
