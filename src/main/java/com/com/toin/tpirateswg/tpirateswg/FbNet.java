package com.com.toin.tpirateswg.tpirateswg;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Mensagens curtas do FLOODBORN: um nome e um pacote de dados, nos dois sentidos. O servidor confere tudo o que chega. */
final class FbNet {
    record Down(String id, CompoundTag data) implements CustomPacketPayload {
        static final Type<Down> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "fb_down"));
        static final StreamCodec<RegistryFriendlyByteBuf, Down> CODEC = StreamCodec.of((b, m) -> { b.writeUtf(m.id, 32); b.writeNbt(m.data); }, b -> new Down(b.readUtf(32), b.readNbt()));
        @Override public Type<Down> type() { return TYPE; }
    }

    record Up(String id, CompoundTag data) implements CustomPacketPayload {
        static final Type<Up> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "fb_up"));
        static final StreamCodec<RegistryFriendlyByteBuf, Up> CODEC = StreamCodec.of((b, m) -> { b.writeUtf(m.id, 32); b.writeNbt(m.data); }, b -> new Up(b.readUtf(32), b.readNbt()));
        @Override public Type<Up> type() { return TYPE; }
    }

    private static final Map<String, Consumer<CompoundTag>> CLIENT = new HashMap<>();
    private static final Map<String, BiConsumer<ServerPlayer, CompoundTag>> SERVER = new HashMap<>();

    private FbNet() {}

    static void onClient(String id, Consumer<CompoundTag> run) { CLIENT.put(id, run); }
    static void onServer(String id, BiConsumer<ServerPlayer, CompoundTag> run) { SERVER.put(id, run); }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(Down.TYPE, Down.CODEC, (m, c) -> c.enqueueWork(() -> { var run = CLIENT.get(m.id); if (run != null) run.accept(m.data == null ? new CompoundTag() : m.data); }));
        r.playToServer(Up.TYPE, Up.CODEC, (m, c) -> c.enqueueWork(() -> {
            var run = SERVER.get(m.id);
            if (run != null && c.player() instanceof ServerPlayer p && (m.id.equals("senha") || !FbLogin.waiting(p))) run.accept(p, m.data == null ? new CompoundTag() : m.data);
        }));
    }

    static void send(ServerPlayer player, String id, CompoundTag data) {
        if (NetworkRegistry.hasChannel(player.connection, Down.TYPE.id())) PacketDistributor.sendToPlayer(player, new Down(id, data));
    }

    static void near(Entity around, String id, CompoundTag data) {
        if (around.level() instanceof net.minecraft.server.level.ServerLevel level) for (var p : level.players()) if (p == around || p.distanceToSqr(around) < 96 * 96) send(p, id, data);
    }

    static void all(net.minecraft.server.MinecraftServer server, String id, CompoundTag data) { for (var p : server.getPlayerList().getPlayers()) send(p, id, data); }

    static void up(String id, CompoundTag data) { PacketDistributor.sendToServer(new Up(id, data)); }
    static void up(String id) { up(id, new CompoundTag()); }

    /** Atalho para montar os dados numa linha. */
    static CompoundTag tag(Object... pairs) {
        var t = new CompoundTag();
        for (int i = 0; i < pairs.length; i += 2) {
            String k = (String) pairs[i];
            switch (pairs[i + 1]) {
                case Integer v -> t.putInt(k, v);
                case Long v -> t.putLong(k, v);
                case Float v -> t.putFloat(k, v);
                case Double v -> t.putDouble(k, v);
                case Boolean v -> t.putBoolean(k, v);
                case String v -> t.putString(k, v);
                case java.util.UUID v -> t.putUUID(k, v);
                case net.minecraft.nbt.Tag v -> t.put(k, v);
                default -> throw new IllegalArgumentException(k);
            }
        }
        return t;
    }
}
