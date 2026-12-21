package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Intensidade da fumaça da Garganta do Vulcão (0 a 1) para o cliente de quem está descendo. */
record SmpVolcanoSmoke(float strength) implements CustomPacketPayload {
    static final Type<SmpVolcanoSmoke> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "volcano_smoke"));
    static final StreamCodec<FriendlyByteBuf, SmpVolcanoSmoke> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeFloat(p.strength), buf -> new SmpVolcanoSmoke(buf.readFloat()));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> SmpVolcanoSmokeClient.set(p.strength()));
    }

    @Override public Type<SmpVolcanoSmoke> type() { return TYPE; }
}
