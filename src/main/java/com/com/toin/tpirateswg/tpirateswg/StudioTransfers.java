package com.com.toin.tpirateswg.tpirateswg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

final class StudioTransfers {
    static final int BOOK = 0;
    static final int PUBLISH = 1;
    static final int VALIDATE = 2;
    static final long OPEN_WEB = 0;
    static final long OPEN_GUI = -1;

    private StudioTransfers() {}

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1").optional();
        registrar.playToServer(Request.TYPE, Request.CODEC, (request, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                PacketDistributor.sendToPlayer(player, handle(player, request));
            }
        });
        registrar.playToClient(Result.TYPE, Result.CODEC, (result, context) -> StudioClientBridge.accept(result));
    }

    static Result handle(ServerPlayer player, Request request) {
        try {
            var draft = StudioBiomeStore.decode(request.code());
            if (request.action() == PUBLISH) {
                if (!player.hasPermissions(2)) {
                    return new Result(request.id(), false, "A publicação no servidor precisa de um operador.");
                }
                StudioBiomeStore.publish(draft, player.serverLevel().registryAccess());
                return new Result(request.id(), true,
                        "Bioma " + draft.id() + " salvo no servidor. Reinicie o mundo para carregar a definição.");
            }

            draft.validate(player.serverLevel().registryAccess());
            if (request.action() == VALIDATE) return new Result(request.id(), true, "Definição validada.");
            if (request.action() != BOOK) return new Result(request.id(), false, "Operação desconhecida.");
            StudioBiomeStore.atomicWrite(draftPath(player, draft.id()), draft.document().toString());
            giveBook(player, draft.id(), request.code());
            return new Result(request.id(), true, "Rascunho salvo. O livro foi entregue no Minecraft.");
        } catch (IOException | RuntimeException ex) {
            return new Result(request.id(), false, ex.getMessage() == null ? "Código inválido." : ex.getMessage());
        }
    }

    static Path draftFolder(ServerPlayer player) {
        return player.serverLevel().getServer().getWorldPath(LevelResource.ROOT)
                .resolve("pirate_studio").resolve("drafts").resolve(player.getStringUUID());
    }

    static Path draftPath(ServerPlayer player, String id) {
        StudioBiomeStore.requireId(id);
        return draftFolder(player).resolve(id.replace(':', '+') + ".json");
    }

    static void recover(ServerPlayer player, String id) throws IOException {
        Path path = draftPath(player, id);
        if (!Files.isRegularFile(path)) throw new IllegalArgumentException("Rascunho não encontrado.");
        var draft = StudioBiomeStore.Draft.from(
                com.google.gson.JsonParser.parseString(Files.readString(path)).getAsJsonObject());
        giveBook(player, draft.id(), draft.encode());
    }

    private static void giveBook(ServerPlayer player, String id, String code) {
        var book = Items.WRITTEN_BOOK.getDefaultInstance();
        var copy = Component.literal("Copiar código do bioma").withStyle(style -> style.withUnderlined(true)
                .withColor(net.minecraft.ChatFormatting.DARK_BLUE)
                .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, code)));
        var page = Component.literal(id + "\n\n").append(copy)
                .append("\n\nAbra o Studio deste cliente e use Importar código.");
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough("Código do Pirate Studio"), player.getGameProfile().getName(),
                0, List.of(Filterable.passThrough(page)), true));
        if (!player.getInventory().add(book)) player.drop(book, false);
    }

    static boolean openFor(ServerPlayer player, long screen) {
        if (!NetworkRegistry.hasChannel(player.connection, Result.TYPE.id())) return false;
        PacketDistributor.sendToPlayer(player, new Result(screen, true, ""));
        return true;
    }

    record Request(long id, int action, String code) implements CustomPacketPayload {
        static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "studio_request"));
        static final StreamCodec<FriendlyByteBuf, Request> CODEC = StreamCodec.of(
                (buffer, packet) -> {
                    buffer.writeVarLong(packet.id());
                    buffer.writeByte(packet.action());
                    buffer.writeUtf(packet.code(), StudioBiomeStore.MAX_CODE);
                },
                buffer -> new Request(buffer.readVarLong(), buffer.readUnsignedByte(), buffer.readUtf(StudioBiomeStore.MAX_CODE)));

        @Override
        public Type<Request> type() { return TYPE; }
    }

    record Result(long id, boolean ok, String message) implements CustomPacketPayload {
        static final Type<Result> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "studio_result"));
        static final StreamCodec<FriendlyByteBuf, Result> CODEC = StreamCodec.of(
                (buffer, packet) -> {
                    buffer.writeVarLong(packet.id());
                    buffer.writeBoolean(packet.ok());
                    buffer.writeUtf(packet.message().substring(0, Math.min(packet.message().length(), 1024)), 1024);
                },
                buffer -> new Result(buffer.readVarLong(), buffer.readBoolean(), buffer.readUtf(1024)));

        @Override
        public Type<Result> type() { return TYPE; }
    }
}
