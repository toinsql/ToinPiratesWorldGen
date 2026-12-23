package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

public class LoguePoseItem extends Item {
    static final String DESTINATIONS = "MagneticDestinations";
    private final LogPoseSea sea;
    private final int heads;

    LoguePoseItem(Properties properties, LogPoseSea sea, int heads) {
        super(properties);
        this.sea = sea;
        this.heads = heads;
    }

    LogPoseSea sea() { return sea; }
    int heads() { return heads; }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return;
        var navigation = new IslandNavigation(server);
        var previous = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var data = previous.copyTag();
        long now = server.getGameTime();
        if (!navigation.available()) {
            if (data.contains("RechargeStart")) {
                pause(data, now);
                write(stack, previous, data);
                name(stack, data, now);
            }
            return;
        }
        migrate(stack, data, navigation);

        var recording = currentRecording(data, navigation);
        var field = navigation.fieldAt(player.getBlockX(), player.getY(), player.getBlockZ());
        var contact = navigation.touchingLand(player);
        if (field == null) field = contact;
        if (heads == 3 && contact == null) {
            var moored = navigation.dockedBoat(player);
            if (navigation.belongsToSea(sea, moored)) {
                contact = moored;
                if (field == null) field = moored;
            }
        }

        if (recording != null && recording.equals(field)) {
            if (!data.contains("RechargeStart")) {
                data.putLong("RechargeStart", now);
                data.remove("PauseTick");
                message(player, "resume", ChatFormatting.GREEN);
            }
            if (remaining(data, now) == 0) {
                complete(data, recording);
                server.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, .8f, 1);
                message(player, "complete", ChatFormatting.GREEN);
            }
        } else if (navigation.belongsToSea(sea, contact) && !visited(data, contact)) {
            begin(data, player, contact, now);
            server.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, .8f, 1);
            message(player, "start", ChatFormatting.GREEN);
        } else if (data.contains("RechargeStart")) {
            pause(data, now);
            message(player, "pause", ChatFormatting.RED);
        }

        boolean tracking = heads == 3 || !data.contains("RechargeDuration");
        if (tracking && !data.contains(DESTINATIONS) && now >= data.getLong("NextSearch")) {
            var targets = findDestinations(navigation, player, data);
            if (targets.isEmpty()) data.putLong("NextSearch", now + 100);
            else {
                data.put(DESTINATIONS, targets);
                var first = targets.getCompound(0);
                data.putInt("TargetCellX", first.getInt("CellX"));
                data.putInt("TargetCellZ", first.getInt("CellZ"));
                data.remove("NextSearch");
            }
        }
        var targets = data.getList(DESTINATIONS, Tag.TAG_COMPOUND);
        if (tracking && !targets.isEmpty()) {
            var destination = BlockPos.of(targets.getCompound(0).getLong("Position"));
            var tracker = new LodestoneTracker(Optional.of(GlobalPos.of(server.dimension(), destination)), false);
            if (!tracker.equals(stack.get(DataComponents.LODESTONE_TRACKER))) stack.set(DataComponents.LODESTONE_TRACKER, tracker);
        } else if (stack.has(DataComponents.LODESTONE_TRACKER)) stack.remove(DataComponents.LODESTONE_TRACKER);
        write(stack, previous, data);
        name(stack, data, now);
    }

    private IslandNavigation.Island currentRecording(CompoundTag data, IslandNavigation navigation) {
        if (!data.contains("RechargeDuration") || !data.contains("RecordingCx")) return null;
        var island = navigation.island(data.getInt("RecordingCx"), data.getInt("RecordingCz"));
        return navigation.belongsToSea(sea, island) ? island : null;
    }

    private void migrate(ItemStack stack, CompoundTag data, IslandNavigation navigation) {
        if (!data.getString("IslandMap").equals(navigation.mapId())) {
            if (data.contains("IslandMap") || !navigation.mapId().equals("classic")) {
                data.remove("Visited");
                data.remove("LastRecordedCx");
                data.remove("LastRecordedCz");
                clearRecording(data);
            }
            data.putString("IslandMap", navigation.mapId());
            resetRoute(data);
        }
        if (data.getInt("MagneticVersion") != 1) {
            data.remove("DetectionStart");
            data.remove("DetectionCx");
            data.remove("DetectionCz");
            stack.remove(DataComponents.LODESTONE_TRACKER);
            resetRoute(data);
            if (currentRecording(data, navigation) == null) clearRecording(data);
            var entries = Arrays.stream(data.getLongArray("Visited")).filter(key -> navigation.belongsToSea(sea,
                    navigation.island((int) key, (int) (key >> 32)))).toArray();
            data.putLongArray("Visited", entries);
            data.putInt("MagneticVersion", 1);
        }
    }

    private static void begin(CompoundTag data, Player player, IslandNavigation.Island island, long now) {
        clearRecording(data);
        resetRoute(data);
        data.putInt("RecordingCx", island.cellX());
        data.putInt("RecordingCz", island.cellZ());
        data.putLong("RechargeStart", now);
        var random = RandomSource.create(now ^ player.getUUID().getLeastSignificantBits()
                ^ Mth.getSeed(island.cellX(), 0, island.cellZ()));
        // O campo da Ilha do Relógio é instável: gravar leva o triplo do tempo.
        // Ilha grande tem campo mais forte e demora mais: o sorteio continua, so a faixa muda.
        double size = Math.clamp((reach(player) - 150) / 1100, 0, 1);
        long low = (long) (7000 + 13000 * size), high = (long) (20000 + 40000 * size), duration = low + random.nextInt((int) (high - low) + 1);
        if (FbPerson.is(player, FbPerson.Role.NAVEGADOR)) duration = duration * 2 / 3;
        data.putLong("RechargeDuration", SmpRemakeWorld.clockwork(player.getX(), player.getZ()) ? duration * 3 : duration);
    }

    /** Raio da ilha onde a pessoa esta. */
    private static double reach(Player player) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level) || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return 700;
        var here = g.naturalBiomes().layout().cellAt(player.getBlockX(), player.getBlockZ());
        return here == null ? 700 : here.radius();
    }

    private static void complete(CompoundTag data, IslandNavigation.Island island) {
        var visited = data.getLongArray("Visited");
        var updated = Arrays.copyOf(visited, visited.length + 1);
        updated[visited.length] = key(island);
        data.putLongArray("Visited", updated);
        data.putInt("LastRecordedCx", island.cellX());
        data.putInt("LastRecordedCz", island.cellZ());
        clearRecording(data);
        resetRoute(data);
    }

    private static void clearRecording(CompoundTag data) {
        for (String key : List.of("RechargeStart", "RechargeDuration", "PauseTick", "RecordingCx", "RecordingCz")) {
            data.remove(key);
        }
    }

    private static void resetRoute(CompoundTag data) {
        for (String key : List.of(DESTINATIONS, "TargetCellX", "TargetCellZ", "NextSearch")) data.remove(key);
    }

    private static void pause(CompoundTag data, long now) {
        data.putLong("RechargeDuration", remaining(data, now));
        data.putLong("PauseTick", now);
        data.remove("RechargeStart");
    }

    static long remaining(CompoundTag data, long now) {
        long spent = data.contains("RechargeStart") ? Math.max(0, now - data.getLong("RechargeStart")) : 0;
        return Math.max(0, data.getLong("RechargeDuration") - spent);
    }

    private static long key(IslandNavigation.Island island) {
        return (island.cellX() & 0xffffffffL) | ((long) island.cellZ() << 32);
    }

    private static boolean visited(CompoundTag data, IslandNavigation.Island island) {
        long key = key(island);
        for (long previous : data.getLongArray("Visited")) if (previous == key) return true;
        return false;
    }

    private record Candidate(IslandNavigation.Island island, double distance) {}

    private ListTag findDestinations(IslandNavigation navigation, Player player, CompoundTag data) {
        var anchor = currentRecording(data, navigation);
        if (anchor == null && data.contains("LastRecordedCx")) {
            anchor = navigation.island(data.getInt("LastRecordedCx"), data.getInt("LastRecordedCz"));
        }
        int x = navigation.belongsToSea(sea, anchor) ? anchor.x() : player.getBlockX();
        int z = navigation.belongsToSea(sea, anchor) ? anchor.z() : player.getBlockZ();
        int cellSize = navigation.cellSize();
        int cellX = Math.floorDiv(x, cellSize);
        int cellZ = Math.floorDiv(navigation.nearestZ(sea,z), cellSize);
        var excluded = currentRecording(data, navigation);
        var candidates = new ArrayList<Candidate>();
        for (int cz = cellZ - 10; cz <= cellZ + 10; cz++) {
            for (int cx = cellX - 10; cx <= cellX + 10; cx++) {
                var island = navigation.island(cx, cz);
                if (!navigation.belongsToSea(sea, island) || island.equals(excluded) || visited(data, island)) continue;
                candidates.add(new Candidate(island, Math.hypot(island.x() - (double) x, island.z() - (double) z)));
            }
        }
        candidates.sort(Comparator.comparingDouble(Candidate::distance));
        var result = new ListTag();
        for (var candidate : candidates) {
            var island = candidate.island;
            var target = navigation.destination(island);
            if (target == null) continue;
            var entry = new CompoundTag();
            entry.putInt("CellX", island.cellX());
            entry.putInt("CellZ", island.cellZ());
            entry.putLong("Position", target.asLong());
            int instability = RandomSource.create(navigation.level().getSeed() ^ Mth.getSeed(
                    island.cellX(), 0, island.cellZ())).nextInt(4);
            entry.putInt("Instability", instability);
            result.add(entry);
            if (result.size() == heads) break;
        }
        return result;
    }

    private static void write(ItemStack stack, CustomData previous, CompoundTag data) {
        var updated = CustomData.of(data);
        if (!updated.equals(previous)) stack.set(DataComponents.CUSTOM_DATA, updated);
    }

    private void name(ItemStack stack, CompoundTag data, long now) {
        var name = Component.translatable(getDescriptionId());
        if (data.contains("RechargeStart")) {
            long minutes = (remaining(data, now) + 1199) / 1200;
            name.append(Component.literal(" [" + minutes + "m]").withStyle(ChatFormatting.YELLOW));
        } else if (data.contains("RechargeDuration")) {
            name.append(Component.translatable("logpose.status.paused").withStyle(ChatFormatting.RED));
        }
        if (!name.equals(stack.get(DataComponents.ITEM_NAME))) stack.set(DataComponents.ITEM_NAME, name);
    }

    private static void message(Player player, String event, ChatFormatting color) {
        player.displayClientMessage(Component.translatable("logpose.message." + event).withStyle(color), true);
    }
}

