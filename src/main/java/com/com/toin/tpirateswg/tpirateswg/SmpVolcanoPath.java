package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Ponto do trilho da Garganta para o cliente que controla o barco, a montaria ou o próprio corpo. Esses
 * veículos são movidos pelo cliente; se o servidor os empurrasse, os dois brigariam e o barco tremeria.
 */
record SmpVolcanoPath(boolean active, double x, double y, double z, double vx, double vy, double vz) implements CustomPacketPayload {
    static final Type<SmpVolcanoPath> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "volcano_path"));
    static final StreamCodec<FriendlyByteBuf, SmpVolcanoPath> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.active);
                buf.writeDouble(p.x); buf.writeDouble(p.y); buf.writeDouble(p.z);
                buf.writeDouble(p.vx); buf.writeDouble(p.vy); buf.writeDouble(p.vz);
            }, buf -> new SmpVolcanoPath(buf.readBoolean(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble()));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> SmpVolcanoPathClient.set(p));
    }

    @Override public Type<SmpVolcanoPath> type() { return TYPE; }
}
