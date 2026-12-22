package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Onde ficam a cratera, o fundo do túnel, a saída da calha e o Núcleo: o cliente desenha a fumaça e o céu do Inferno. */
record SmpVolcanoScene(int craterX, int craterZ, int jumpZ, int hellX, int hellZ, int coreX, int coreZ) implements CustomPacketPayload {
    static final Type<SmpVolcanoScene> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "volcano_scene"));
    static final StreamCodec<FriendlyByteBuf, SmpVolcanoScene> CODEC = StreamCodec.of(
            (buf, p) -> { for (int v : new int[]{p.craterX, p.craterZ, p.jumpZ, p.hellX, p.hellZ, p.coreX, p.coreZ}) buf.writeInt(v); },
            buf -> new SmpVolcanoScene(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()));

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> SmpVolcanoSmokeClient.scene(p));
    }

    @Override public Type<SmpVolcanoScene> type() { return TYPE; }

    @EventBusSubscriber(modid = tpirateswg.MODID)
    static final class Sender {
        @SubscribeEvent
        static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (!(event.getEntity() instanceof ServerPlayer p) || !NetworkRegistry.hasChannel(p.connection, TYPE.id())) return;
            if (!(p.server.overworld().getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
            var c = gen.naturalBiomes().chart();
            if (c == null || c.atlas.version() != 2) return;
            PacketDistributor.sendToPlayer(p, new SmpVolcanoScene(c.volcanoX, c.volcanoZ, (int) SmpVolcanoGate.a2(c).z,
                    c.hellEntryX, c.hellEntryZ, c.hellCoreX, c.hellCoreZ));
        }
    }
}
