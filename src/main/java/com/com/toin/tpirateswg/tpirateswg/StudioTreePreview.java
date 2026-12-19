package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.material.FluidState;

final class StudioTreePreview {
    private StudioTreePreview() {}

    static JsonObject tree(ServerLevel level, ResourceLocation id) {
        var registry = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var tree = registry.getOptional(id).orElseThrow(() -> new IllegalArgumentException("Árvore indisponível: " + id));
        if (!(tree.feature() instanceof TreeFeature)) throw new IllegalArgumentException("Esse recurso não é uma árvore.");
        var blocks = new LinkedHashMap<BlockPos, BlockState>();
        var random = RandomSource.create(7);
        var origin = new BlockPos(0, 64, 0);
        var preview = sandbox(level, blocks, origin, random);
        if (!tree.place(preview, level.getChunkSource().getGenerator(), random, origin)) {
            throw new IllegalArgumentException("A árvore não foi gerada na amostra.");
        }
        return encode(blocks, origin.getY());
    }

    @SuppressWarnings("unchecked")
    static WorldGenLevel sandbox(ServerLevel level, Map<BlockPos, BlockState> blocks, BlockPos origin, RandomSource random) {
        var subTicks = new java.util.concurrent.atomic.AtomicLong();
        return (WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class}, (instance, method, args) -> switch (method.getName()) {
                    case "getBlockState" -> sample(blocks, (BlockPos) args[0], origin.getY());
                    case "getFluidState" -> sample(blocks, (BlockPos) args[0], origin.getY()).getFluidState();
                    case "isStateAtPosition" -> ((Predicate<BlockState>) args[1]).test(sample(blocks, (BlockPos) args[0], origin.getY()));
                    case "isFluidAtPosition" -> ((Predicate<FluidState>) args[1]).test(sample(blocks, (BlockPos) args[0], origin.getY()).getFluidState());
                    case "setBlock" -> {
                        var position = (BlockPos) args[0];
                        if (!writable(position, origin)) yield false;
                        blocks.put(position.immutable(), (BlockState) args[1]);
                        yield true;
                    }
                    case "ensureCanWrite" -> writable((BlockPos) args[0], origin);
                    case "getMinBuildHeight" -> -64;
                    case "getHeight" -> args == null ? 384 : origin.getY();
                    case "getMaxBuildHeight" -> 320;
                    case "isOutsideBuildHeight" -> args[0] instanceof BlockPos pos
                            ? pos.getY() < -64 || pos.getY() >= 320 : (int) args[0] < -64 || (int) args[0] >= 320;
                    case "getBlockEntity" -> null;
                    case "getBlockTicks", "getFluidTicks" -> net.minecraft.world.ticks.BlackholeTickAccess.emptyLevelList();
                    case "getLevelData" -> level.getLevelData();
                    case "nextSubTickCount" -> subTicks.incrementAndGet();
                    case "getRandom" -> random;
                    case "getMaxLocalRawBrightness" -> 15;
                    case "hasChunk" -> true;
                    case "registryAccess" -> level.registryAccess();
                    default -> {
                        if (method.isDefault()) yield java.lang.reflect.InvocationHandler.invokeDefault(instance, method, args);
                        throw new IllegalArgumentException("A árvore precisa de contexto de mundo: " + method.getName());
                    }
                });
    }

    static JsonObject encode(Map<BlockPos, BlockState> blocks, int yOffset) {
        var palette = new LinkedHashMap<BlockState, Integer>();
        var output = new JsonArray();
        blocks.forEach((position, state) -> {
            if (state.isAir()) return;
            var entry = new JsonObject();
            entry.addProperty("state", palette.computeIfAbsent(state, ignored -> palette.size()));
            var pos = new JsonArray();
            pos.add(position.getX());
            pos.add(position.getY() - yOffset);
            pos.add(position.getZ());
            entry.add("pos", pos);
            output.add(entry);
        });
        var states = new JsonArray();
        palette.keySet().forEach(state -> states.add(stateString(state)));
        var result = new JsonObject();
        result.add("palette", states);
        result.add("blocks", output);
        return result;
    }

    private static BlockState sample(Map<BlockPos, BlockState> blocks, BlockPos pos, int ground) {
        var state = blocks.get(pos);
        if (state != null) return state;
        return (pos.getY() >= ground ? Blocks.AIR : pos.getY() == ground - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState();
    }

    private static boolean writable(BlockPos pos, BlockPos origin) {
        return Math.abs(pos.getX() - origin.getX()) <= 32 && Math.abs(pos.getZ() - origin.getZ()) <= 32
                && pos.getY() >= origin.getY() - 4 && pos.getY() <= origin.getY() + 64;
    }

    private static String stateString(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        if (state.getValues().isEmpty()) return id;
        return id + state.getValues().keySet().stream().map(property -> propertyName(state, property))
                .collect(java.util.stream.Collectors.joining(",", "[", "]"));
    }

    private static <T extends Comparable<T>> String propertyName(BlockState state, net.minecraft.world.level.block.state.properties.Property<T> property) {
        return property.getName() + "=" + property.getName(state.getValue(property));
    }
}
