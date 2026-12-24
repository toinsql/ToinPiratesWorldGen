package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;

/** Ouro da cidade tem dono. Quebrar na frente de alguem chama os guardas; na cidade de ouro ninguem precisa ver, a cidade inteira escuta. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbGold {
    private static final Map<UUID, Long> ALARM = new HashMap<>();

    /** Ouro que a propria pessoa colocou nao e roubo. */
    static final class Mine extends SavedData {
        private static final Factory<Mine> FACTORY = new Factory<>(Mine::new, (t, r) -> { var s = new Mine(); for (long v : t.getLongArray("l")) s.at.add(v); return s; });
        final it.unimi.dsi.fastutil.longs.LongOpenHashSet at = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
        static Mine get(ServerLevel l) { return l.getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_ouro_posto"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { t.putLongArray("l", at.toLongArray()); return t; }
    }

    private FbGold() {}

    private static boolean gold(BlockState s) {
        if (s.is(Blocks.GOLD_BLOCK) || s.is(Blocks.RAW_GOLD_BLOCK) || s.is(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE)) return true;
        String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        return (id.startsWith("gold_") || id.startsWith("golden_") || id.contains("_gold_") || id.endsWith("_gold")) && !id.contains("ore") && !id.contains("rose") && !id.contains("marigold") && !id.contains("rail");
    }

    private static boolean city(ServerPlayer p) {
        var def = FbHorizon.island(p);
        return def != null && (def.id().equals("cidade_de_ouro") || def.id().contains("dourada"));
    }

    @SubscribeEvent static void put(BlockEvent.EntityPlaceEvent e) {
        if (e.getLevel() instanceof ServerLevel level && e.getEntity() instanceof ServerPlayer && gold(e.getPlacedBlock())) { var m = Mine.get(level); m.at.add(e.getPos().asLong()); m.setDirty(); }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void broke(BlockEvent.BreakEvent e) {
        if (e.isCanceled() || !(e.getPlayer() instanceof ServerPlayer p) || !gold(e.getState()) || !SmpNpcs.smp(p.level())) return;
        var level = p.serverLevel();
        var mine = Mine.get(level);
        if (mine.at.remove(e.getPos().asLong())) { mine.setDirty(); return; }
        if (p.isCreative() || !FbPerson.of(p).state().isEmpty()) return;
        if (city(p)) alarm(level, p, e.getPos());
        else {
            Mob saw = null;
            for (var m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(26, 12, 26), m -> SmpNpcs.person(m) || m instanceof FbGuard)) if (FbStealth.sees(m, p)) { saw = m; if (m instanceof FbGuard) break; }
            if (saw == null) return;
            if (saw instanceof FbGuard) FbRoles.tell(p, "O guarda viu você levar o ouro!"); else FbRoles.tell(p, "Viram você levar o ouro!");
            FbTheft.shout(p, saw, 64);
            FbBounty.add(p, 300, "roubo de ouro");
        }
    }

    private static void alarm(ServerLevel level, ServerPlayer p, BlockPos at) {
        long now = level.getGameTime();
        boolean fresh = now > ALARM.getOrDefault(p.getUUID(), 0L);
        ALARM.put(p.getUUID(), now + 1200);
        var guards = level.getEntitiesOfClass(FbGuard.class, p.getBoundingBox().inflate(110, 60, 110));
        if (fresh) {
            // Sem guarda perto, a ronda da cidade chega pelas ruas.
            var rng = new SplittableRandom(level.getSeed() ^ now);
            for (int n = guards.size(); n < 6; n++) {
                double a = rng.nextDouble(Math.TAU);
                var near = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.offset((int) (Math.cos(a) * 22), 0, (int) (Math.sin(a) * 22)));
                if (Math.abs(near.getY() - at.getY()) > 14) near = at;
                var g = FbGuard.place(level, near, rng);
                if (g != null) guards.add(g);
            }
            level.playSound(null, at, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4, .7f);
            level.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 3, .8f);
            FbRoles.tell(p, "O sino tocou. A cidade inteira sabe.");
            FbBounty.add(p, 1500, "roubo na cidade de ouro");
        } else FbBounty.add(p, 200, "roubo na cidade de ouro");
        for (var g : guards) g.blame(p, 3600);
    }
}
