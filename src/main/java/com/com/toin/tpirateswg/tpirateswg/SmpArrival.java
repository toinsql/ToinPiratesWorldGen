package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpArrival extends SavedData {
    static final int BERTH_COUNT = 3;
    private static final Factory<SmpArrival> FACTORY = new Factory<>(SmpArrival::new,SmpArrival::load);
    private final Map<UUID,Integer> arrivals = new HashMap<>();
    private final Map<UUID,UUID> rafts = new HashMap<>();

    private final Set<UUID> ashore = new HashSet<>();

    static SmpArrival load(CompoundTag tag,HolderLookup.Provider registries) {
        var state=new SmpArrival();
        state.began = tag.getLong("began");
        for (String key:tag.getAllKeys()) {
            if (key.equals("began")) continue;
            var player=tag.getCompound(key);
            var id=UUID.fromString(key);
            state.arrivals.put(id,player.getInt("slot"));
            if (player.hasUUID("raft")) {
                state.rafts.put(id,player.getUUID("raft"));
                if (player.getBoolean("ashore")) state.ashore.add(id);
            }
        }
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries) {
        if (began != 0) tag.putLong("began", began);
        arrivals.forEach((id,slot)->{
            var player=new CompoundTag();
            player.putInt("slot",slot);
            if (rafts.containsKey(id)) player.putUUID("raft",rafts.get(id));
            if (ashore.contains(id)) player.putBoolean("ashore",true);
            tag.put(id.toString(),player);
        });
        return tag;
    }

    static BlockPos beach(int slot) {
        int r=SmpAtlas.STRAND;
        return switch (slot%4) {
            case 0 -> new BlockPos(r,67,0);
            case 1 -> new BlockPos(0,67,r);
            case 2 -> new BlockPos(-r,67,0);
            default -> new BlockPos(0,67,-r);
        };
    }

    static SmpArrival data(DimensionDataStorage storage) {
        return storage.computeIfAbsent(FACTORY,"tpirateswg_smp_arrivals");
    }

    /** Hora real em que a primeira pessoa chegou. 0 nas partidas antigas e nos testes. */
    long began;
    private static final long SAME_ISLAND = 6 * 3_600_000L;

    /** Nas primeiras seis horas reais todos acordam na mesma ilha. Depois, nas outras tres, uma de cada vez. */
    private int next() {
        if (began == 0) return arrivals.size();
        boolean early = System.currentTimeMillis() - began < SAME_ISLAND;
        for (int slot = 0; ; slot++) if (slot % 4 == 0 == early && !arrivals.containsValue(slot)) return slot;
    }

    int assign(UUID id) {
        if (arrivals.containsKey(id)) return -1;
        int slot=next();
        arrivals.put(id,slot);
        setDirty();
        return slot;
    }

    Integer pendingSlot(UUID id) {
        return rafts.containsKey(id) ? null : arrivals.get(id);
    }

    UUID raft(UUID id) {
        return rafts.get(id);
    }

    void recordRaft(UUID id, UUID ship) {
        if (pendingSlot(id) == null || ship == null || rafts.containsValue(ship)) {
            throw new IllegalStateException("No pending raft or invalid ship for " + id);
        }
        rafts.put(id,ship);
        ashore.add(id);
        setDirty();
    }

    Integer launchSlot(UUID id) {
        return ashore.contains(id) ? arrivals.get(id) : null;
    }

    void launched(UUID id) {
        if (ashore.remove(id)) setDirty();
    }

    private static BlockPos lane(int slot, int distance, int height) {
        var center = beach(slot).atY(height);
        int dx = Integer.signum(center.getX()), dz = Integer.signum(center.getZ());
        int lane = switch (slot / 4 % 3) { case 1 -> -7; case 2 -> 7; default -> 0; };
        return center.offset(-dx * distance + dz * lane, 0, -dz * distance - dx * lane);
    }

    static BlockPos berth(int slot, int attempt) {
        int shift = switch (slot / 4 % 3) { case 1 -> 1; case 2 -> -1; default -> 0; };
        return switch (attempt) {
            case 0 -> lane(slot, 11 + shift, 66);
            case 1 -> lane(slot, 17 + shift, 65);
            case 2 -> lane(slot, 5 + shift, 67);
            default -> throw new IllegalArgumentException("Invalid berth");
        };
    }

    // Same three positions per lane as berth(), expressed in local beach coordinates.
    // Used by both the terrain and the canopy, including the two alternate dry positions.
    static int sandHeight(boolean alongZ, int forward, int side) {
        int depth = alongZ ? 2 : 1;
        int lane = Math.round(side / 7f);
        if (Math.abs(lane) > 1 || Math.abs(side - lane * 7) > 3 - depth) return -1;
        int along = forward + lane;
        if (Math.abs(along - 5) <= depth) return 66;
        if (Math.abs(along - 11) <= depth) return 65;
        if (Math.abs(along - 17) <= depth) return 64;
        return -1;
    }

    static BlockPos launchPoint(int slot, int attempt) {
        return lane(slot, 33 + attempt * 9, NaturalIslands.SEA_LEVEL);
    }

    private static boolean active(ServerLevel level) {
        return level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart()!=null;
    }

    @SubscribeEvent
    static void join(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer joining) SmpSkyline.send(joining);
        if (!(event.getEntity() instanceof ServerPlayer player) || !active(player.serverLevel())) return;
        var state = data(player.serverLevel().getDataStorage());
        if (state.arrivals.isEmpty()) { state.began = System.currentTimeMillis(); state.setDirty(); }
        arrive(player, state);
    }

    private static final java.util.Map<UUID, Integer> LATE = new java.util.HashMap<>();

    static void arrive(ServerPlayer player, SmpArrival state) {
        var id = player.getUUID();
        boolean first = state.assign(id) >= 0;
        var slot = state.pendingSlot(id);
        if (slot == null || (!first && (!ModList.get().isLoaded("sable")
                || !ModList.get().isLoaded("create_high_seas") || player.blockPosition().closerThan(beach(slot), 80)))) return;
        var pos=beach(slot);
        // Praia ainda nao carregada: a pessoa espera no ponto certo e o servidor segue; o lugar definitivo sai assim que der.
        if (state.began != 0 && !FbPort.ready(player.serverLevel(), pos.getX() - 20, pos.getZ() - 20, pos.getX() + 20, pos.getZ() + 20)) {
            FbPort.hold(player.serverLevel(), pos);
            LATE.put(id, slot);
            player.teleportTo(player.serverLevel(), pos.getX() + .5, pos.getY(), pos.getZ() + .5, 90 + 90 * (slot % 4), 0);
            return;
        }
        LATE.remove(id);
        var free = state.began == 0 ? pos : FbArrival.free(player.serverLevel(), pos, slot / 4);
        player.teleportTo(player.serverLevel(),free.getX()+.5,free.getY(),free.getZ()+.5,90+90*(slot%4),0);
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%20!=0
                || !active(player.serverLevel()) || !ModList.get().isLoaded("sable")) return;
        var state=data(player.serverLevel().getDataStorage());
        var id=player.getUUID();
        var late = LATE.get(id);
        if (late != null) {
            var pos = beach(late);
            if (!FbPort.ready(player.serverLevel(), pos.getX() - 20, pos.getZ() - 20, pos.getX() + 20, pos.getZ() + 20)) return;
            LATE.remove(id);
            var free = FbArrival.free(player.serverLevel(), pos, late / 4);
            if (player.blockPosition().closerThan(pos, 12)) player.teleportTo(player.serverLevel(), free.getX() + .5, free.getY(), free.getZ() + .5, 90 + 90 * (late % 4), 0);
        }
        var slot=state.pendingSlot(id);
        if (slot != null && player.blockPosition().closerThan(beach(slot),80)) {
            SmpRaft.deliver(player, state, attempt -> berth(slot, attempt));
            if (slot < 4 && state.raft(id) != null) SmpBeach.settle(player.serverLevel(), slot);
        } else {
            var launch = state.launchSlot(id);
            if (launch != null && player.blockPosition().closerThan(beach(launch), 30))
                SmpRaft.tryLaunch(player, state, launch);
        }
    }
}
