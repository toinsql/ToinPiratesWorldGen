package com.com.toin.tpirateswg.tpirateswg;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.EmptyLevelChunk;

/**
 * Trava contra espera circular na geracao. Em 23/12 um lavagante nascendo no Inferno perguntou ao mar do Sable Seas se estava na agua;
 * a resposta leu um chunk ainda nao pronto e o servidor parou para sempre (o "limbo" da entrada).
 */
public final class SmpChunkWait {
    private static final ThreadLocal<int[]> DEPTH = ThreadLocal.withInitial(() -> new int[1]);
    private static final Set<String> TOLD = ConcurrentHashMap.newKeySet();

    private SmpChunkWait() {}

    public static void enter() { DEPTH.get()[0]++; }
    public static void leave() { var d = DEPTH.get(); if (d[0] > 0) d[0]--; }
    public static boolean generating() { return DEPTH.get()[0] > 0; }

    /** Chunk vazio no lugar do que ainda nao existe. Conta uma vez por culpado no registro. */
    public static EmptyLevelChunk blank(ServerLevel level, int x, int z) {
        var who = StackWalker.getInstance().walk(s -> s.map(f -> f.getClassName() + "." + f.getMethodName()).filter(n -> !n.startsWith("net.minecraft.") && !n.startsWith("java.") && !n.contains("SmpChunkWait")).findFirst().orElse("jogo"));
        if (TOLD.size() < 64 && TOLD.add(who)) com.mojang.logging.LogUtils.getLogger().warn("[floodborn] {} pediu um chunk pronto durante a geracao; respondi vazio para nao travar", who);
        return new EmptyLevelChunk(level, new ChunkPos(x, z), level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS));
    }

    /**
     * O bloco de apoio continua sendo o do lugar antigo ate a pessoa pisar de novo. Quem o le fazia o servidor recarregar aquele mapa
     * (22,7 s medidos). Apoio em mapa carregado, como o conves de um navio, fica.
     */
    public static void forget(net.minecraft.server.level.ServerPlayer p) {
        if (p.mainSupportingBlockPos.isEmpty()) return;
        var at = p.mainSupportingBlockPos.get();
        if (!at.closerThan(p.blockPosition(), 8) && !p.serverLevel().getChunkSource().hasChunk(at.getX() >> 4, at.getZ() >> 4)) p.mainSupportingBlockPos = java.util.Optional.empty();
    }
}
