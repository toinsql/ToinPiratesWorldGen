package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Leva a missao da ilha para a tela. */
final class SmpQuests {
    /** LUGAR: chegou a uma ilha, sem alarde. SAIDA: foi embora. */
    enum Phase { LUGAR, INICIO, AVANCO, FIM, SAIDA }

    record Show(Phase phase, SmpPurpose.State state, String island, String tipo, Component name, Component goal, String intro, int value, int total, List<ItemStack> reward) implements CustomPacketPayload {
        static final Type<Show> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "quest"));
        static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.of((b, s) -> {
            b.writeEnum(s.phase); b.writeEnum(s.state); b.writeUtf(s.island); b.writeUtf(s.tipo);
            ComponentSerialization.STREAM_CODEC.encode(b, s.name); ComponentSerialization.STREAM_CODEC.encode(b, s.goal);
            b.writeUtf(s.intro); b.writeVarInt(s.value); b.writeVarInt(s.total);
            ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(b, s.reward);
        }, b -> new Show(b.readEnum(Phase.class), b.readEnum(SmpPurpose.State.class), b.readUtf(), b.readUtf(), ComponentSerialization.STREAM_CODEC.decode(b),
                ComponentSerialization.STREAM_CODEC.decode(b), b.readUtf(), b.readVarInt(), b.readVarInt(), ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(b)));
        @Override public Type<Show> type() { return TYPE; }
    }

    private SmpQuests() {}

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Show.TYPE, Show.CODEC, (show, ctx) -> ctx.enqueueWork(() -> SmpQuestHud.show(show)));
    }

    static void send(ServerPlayer player, Phase phase, SmpPurpose.Quest q, String intro) {
        push(player, new Show(phase, q.state(), q.island(), q.trial().tipo(), Component.literal(q.name()),
                q.state() == SmpPurpose.State.ESCONDIDA ? Component.empty() : SmpPurpose.goal(q.trial()), intro, q.value(), q.goal(), q.reward()));
    }

    static void errand(ServerPlayer player, Phase phase, String tipo, String name, Component goal, String intro, int v, int n, List<ItemStack> reward) {
        push(player, new Show(phase, SmpPurpose.State.ATIVA, "", tipo, Component.literal(name), goal, intro, v, Math.max(1, n), reward));
    }

    static void clear(ServerPlayer player) {
        push(player, new Show(Phase.SAIDA, SmpPurpose.State.NENHUMA, "", "", Component.empty(), Component.empty(), "", 0, 1, List.of()));
    }

    private static void push(ServerPlayer player, Show show) {
        if (NetworkRegistry.hasChannel(player.connection, Show.TYPE.id())) PacketDistributor.sendToPlayer(player, show);
    }

    /** Uma linha que conta de onde veio o pedido. */
    static String intro(String tipo, SmpPurpose.How how) {
        return switch (how) {
            case CONVERSA -> "Um pedido feito cara a cara.";
            case LUGAR -> switch (tipo) {
                case "caca" -> "Riscos na parede contam quantos já caíram.";
                case "elite" -> "Alguém gravou um nome aqui e fugiu.";
                case "coleta" -> "Uma lista de compras que ninguém terminou.";
                case "minera" -> "Um plano de mina pela metade.";
                case "cria" -> "Um cocho vazio e um caderno de criação.";
                case "pesca" -> "Uma vara encostada e um recorde a bater.";
                case "mergulho" -> "Anotações de um mergulhador, molhadas até hoje.";
                case "topo" -> "Um desenho da ilha vista de cima, com um X no pico.";
                case "fundo" -> "Degraus gastos e um aviso quase apagado: desça.";
                case "rota" -> "Um mapa da ilha só com as bordas desenhadas.";
                default -> "Uma vigília marcada, e ninguém ficou.";
            };
            case ACASO -> switch (tipo) {
                case "caca" -> "O primeiro caiu. Os outros ouviram.";
                case "elite" -> "Uma corneta ao longe. Alguém sabe que você chegou.";
                case "coleta" -> "Isto cresce só aqui. Vale juntar mais.";
                case "minera" -> "O veio continua para dentro da rocha.";
                case "cria" -> "A ilha andava sem filhotes.";
                case "pesca" -> "A linha mal tocou a água e já puxaram.";
                case "mergulho" -> "Lá embaixo tudo fica quieto. Quanto você aguenta?";
                case "topo" -> "O pico está logo ali.";
                case "fundo" -> "O ar esfria. Tem mais ilha para baixo.";
                case "rota" -> "Cada canto da ilha é outro lugar.";
                default -> "Escureceu, e a ilha ficou diferente.";
            };
        };
    }
}
