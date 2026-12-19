package com.com.toin.tpirateswg.tpirateswg;

import java.net.URI;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

final class StudioClientBridge {
    private static final AtomicLong NEXT = new AtomicLong();
    private static final ConcurrentHashMap<Long, CompletableFuture<StudioTransfers.Result>> PENDING = new ConcurrentHashMap<>();

    private StudioClientBridge() {}

    static boolean hasConnection() {
        return Minecraft.getInstance().getConnection() != null;
    }

    static net.minecraft.core.RegistryAccess registryAccess() {
        var connection = Minecraft.getInstance().getConnection();
        return connection == null ? null : connection.registryAccess();
    }

    static CompletableFuture<StudioTransfers.Result> send(int action, String code) {
        long id = NEXT.incrementAndGet();
        var future = new CompletableFuture<StudioTransfers.Result>();
        PENDING.put(id, future);
        future.orTimeout(12, TimeUnit.SECONDS).whenComplete((result, error) -> PENDING.remove(id, future));
        var client = Minecraft.getInstance();
        client.execute(() -> {
            try {
                var connection = client.getConnection();
                if (client.player == null || connection == null
                        || !NetworkRegistry.hasChannel(connection, StudioTransfers.Request.TYPE.id())) {
                    future.complete(new StudioTransfers.Result(id, false,
                            "Entre num mundo com Pirate Studio para usar os livros ou publicar no servidor."));
                    return;
                }
                PacketDistributor.sendToServer(new StudioTransfers.Request(id, action, code));
            } catch (RuntimeException ex) {
                future.completeExceptionally(ex);
            }
        });
        return future;
    }

    static void accept(StudioTransfers.Result result) {
        if (result.id() == StudioTransfers.OPEN_WEB && result.ok()) {
            openStudio();
            return;
        }
        if (result.id() == StudioTransfers.OPEN_GUI && result.ok()) {
            StudioItem.ClientOpener.openStudio();
            return;
        }
        var pending = PENDING.get(result.id());
        if (pending != null) pending.complete(result);
    }

    static void openStudio() {
        StudioHttpServer.startServer();
        if (StudioHttpServer.isRunning()) Util.getPlatform().openUri(URI.create(StudioHttpServer.url()));
    }
}
