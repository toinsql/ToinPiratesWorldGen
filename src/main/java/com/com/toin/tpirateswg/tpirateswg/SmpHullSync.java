package com.com.toin.tpirateswg.tpirateswg;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Absolute position for a discontinuous Sable jump, sent before the vanilla player teleport. */
record SmpHullSync(UUID id, double x, double y, double z) implements CustomPacketPayload {
    static final Type<SmpHullSync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "hull_jump"));
    static final StreamCodec<FriendlyByteBuf, SmpHullSync> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.id);
                buf.writeDouble(p.x);
                buf.writeDouble(p.y);
                buf.writeDouble(p.z);
            }, buf -> new SmpHullSync(buf.readUUID(), buf.readDouble(), buf.readDouble(), buf.readDouble()));

    static void register(RegisterPayloadHandlersEvent event) {
        if (ModList.get().isLoaded("sable"))
            event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> SmpHullClient.apply(p));
    }

    @Override public Type<SmpHullSync> type() { return TYPE; }
}
