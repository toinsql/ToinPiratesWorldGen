package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Intensidade da fumaça e do tremor de câmera da Garganta do Vulcão (0 a 1) para o cliente de quem está descendo. */
record SmpVolcanoSmoke(float strength, float shake) implements CustomPacketPayload {
    static final Type<SmpVolcanoSmoke> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "volcano_smoke"));
    static final StreamCodec<FriendlyByteBuf, SmpVolcanoSmoke> CODEC = StreamCodec.of(
            (buf, p) -> { buf.writeFloat(p.strength); buf.writeFloat(p.shake); }, buf -> new SmpVolcanoSmoke(buf.readFloat(), buf.readFloat()));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> SmpVolcanoSmokeClient.set(p.strength(), p.shake()));
    }

    @Override public Type<SmpVolcanoSmoke> type() { return TYPE; }
}
