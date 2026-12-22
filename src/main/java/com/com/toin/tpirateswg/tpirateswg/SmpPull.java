package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * Força que se soma ao movimento do jogador, ou do barco que ele conduz, no próprio cliente.
 * O pacote de velocidade do jogo substitui tudo: apagava os passos, o nado e o remo de quem lutava contra a corrente.
 */
record SmpPull(float x, float y, float z, float keep, float cap) implements CustomPacketPayload {
    static final Type<SmpPull> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "pull"));
    static final StreamCodec<FriendlyByteBuf, SmpPull> CODEC = StreamCodec.of((b, p) -> {
        b.writeFloat(p.x); b.writeFloat(p.y); b.writeFloat(p.z); b.writeFloat(p.keep); b.writeFloat(p.cap);
    }, b -> new SmpPull(b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat()));

    @Override public Type<SmpPull> type() { return TYPE; }

    /** keep: quanto da velocidade horizontal atual fica; cap: teto da velocidade de subida. */
    static void apply(Entity e, Vec3 add, double keep, double cap) {
        var driver = e instanceof ServerPlayer p ? p : e.getControllingPassenger();
        if (driver instanceof ServerPlayer p && NetworkRegistry.hasChannel(p.connection, TYPE.id())) {
            PacketDistributor.sendToPlayer(p, new SmpPull((float) add.x, (float) add.y, (float) add.z, (float) keep, (float) cap));
            return;
        }
        e.setDeltaMovement(mix(e.getDeltaMovement(), add, keep, cap));
        e.hurtMarked = true;
        e.hasImpulse = true;
    }

    static Vec3 mix(Vec3 v, Vec3 add, double keep, double cap) {
        return new Vec3(v.x * keep + add.x, add.y > 0 ? Math.max(v.y, Math.min(cap, v.y + add.y)) : v.y + add.y, v.z * keep + add.z);
    }
}
