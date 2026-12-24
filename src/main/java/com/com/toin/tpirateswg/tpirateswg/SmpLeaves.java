package com.com.toin.tpirateswg.tpirateswg;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Copa larga nasce com folha longe do tronco. A regra do jogo apodrecia essas folhas: a floresta sumia e largava milhares de itens
 * (8.049 na Real Dominada, 346 ms por tick). Aqui a folha so cai perto de um tronco que alguem cortou.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpLeaves {
    private static final int SIDE = 7, UP = 40, PER_CHUNK = 96;

    static final class Cuts extends SavedData {
        private static final Factory<Cuts> FACTORY = new Factory<>(Cuts::new, Cuts::load);
        final Long2ObjectOpenHashMap<LongArrayList> at = new Long2ObjectOpenHashMap<>();
        static Cuts get(ServerLevel l) { return l.getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_troncos"); }
        private static Cuts load(CompoundTag t, HolderLookup.Provider r) { var c = new Cuts(); for (var k : t.getAllKeys()) c.at.put(Long.parseLong(k), new LongArrayList(t.getLongArray(k))); return c; }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { at.forEach((k, v) -> t.putLongArray(Long.toString(k), v.toLongArray())); return t; }
    }

    private SmpLeaves() {}

    private static boolean ours(ServerLevel level) { return level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator; }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void cut(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !e.getState().is(BlockTags.LOGS) || !ours(level)) return;
        var cuts = Cuts.get(level);
        var list = cuts.at.computeIfAbsent(new ChunkPos(e.getPos()).toLong(), k -> new LongArrayList());
        if (list.size() >= PER_CHUNK) list.removeLong(0);
        list.add(e.getPos().asLong());
        cuts.setDirty();
    }

    /** Pode apodrecer? So quando a arvore dela foi cortada. */
    public static boolean mayRot(ServerLevel level, BlockPos leaf) {
        if (!ours(level)) return true;
        var cuts = Cuts.get(level).at;
        if (cuts.isEmpty()) return false;
        for (int cx = leaf.getX() - SIDE >> 4; cx <= leaf.getX() + SIDE >> 4; cx++) for (int cz = leaf.getZ() - SIDE >> 4; cz <= leaf.getZ() + SIDE >> 4; cz++) {
            var list = cuts.get(ChunkPos.asLong(cx, cz));
            if (list != null) for (int i = 0; i < list.size(); i++) {
                long p = list.getLong(i);
                int dy = leaf.getY() - BlockPos.getY(p);
                if (Math.abs(leaf.getX() - BlockPos.getX(p)) <= SIDE && Math.abs(leaf.getZ() - BlockPos.getZ(p)) <= SIDE && dy >= -4 && dy <= UP) return true;
            }
        }
        return false;
    }
}
