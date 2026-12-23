package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Pele escolhida no menu. O servidor guarda e mostra a todos, sem depender da conta. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbSkins {
    static final int LIMIT = 24_000;

    private FbSkins() {}

    // ---- Servidor -----------------------------------------------------------------------------------------------------

    private static Path file(MinecraftServer s, UUID id) { return s.getWorldPath(LevelResource.ROOT).resolve(tpirateswg.MODID).resolve("peles").resolve(id + ".nbt"); }

    /** Um PNG de pele, do tamanho certo, e nada alem disso. */
    static boolean valid(byte[] b) {
        if (b.length < 60 || b.length > LIMIT || b[0] != (byte) 0x89 || b[1] != 'P' || b[2] != 'N' || b[3] != 'G') return false;
        int w = (b[16] & 255) << 24 | (b[17] & 255) << 16 | (b[18] & 255) << 8 | b[19] & 255, h = (b[20] & 255) << 24 | (b[21] & 255) << 16 | (b[22] & 255) << 8 | b[23] & 255;
        if (w != 64 || h != 64 && h != 32) return false;
        try { return ImageIO.read(new ByteArrayInputStream(b)) != null; } catch (IOException | RuntimeException e) { return false; }
    }

    private static CompoundTag stored(MinecraftServer s, UUID id) {
        var f = file(s, id);
        try { if (Files.exists(f)) return net.minecraft.nbt.NbtIo.readCompressed(f, net.minecraft.nbt.NbtAccounter.create(1 << 16)); }
        catch (IOException | RuntimeException e) { LogUtils.getLogger().warn("Pele de {} ilegivel", id); }
        return null;
    }

    static void init() {
        FbNet.onServer("pele", (p, t) -> {
            byte[] b = t.getByteArray("b");
            var out = FbNet.tag("id", p.getUUID(), "f", t.getBoolean("f"));
            try {
                if (b.length == 0) Files.deleteIfExists(file(p.server, p.getUUID()));
                else {
                    if (!valid(b)) return;
                    out.putByteArray("b", b);
                    Files.createDirectories(file(p.server, p.getUUID()).getParent());
                    net.minecraft.nbt.NbtIo.writeCompressed(out, file(p.server, p.getUUID()));
                }
            } catch (IOException e) { LogUtils.getLogger().warn("Pele de {} nao guardada: {}", p.getUUID(), e.toString()); }
            FbNet.all(p.server, "pele", out);
        });
        // Cartaz de quem nao esta no jogo.
        FbNet.onServer("pele_de", (p, t) -> { if (!t.hasUUID("id")) return; var s = stored(p.server, t.getUUID("id")); if (s != null) FbNet.send(p, "pele", s); });
    }

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        for (var q : p.server.getPlayerList().getPlayers()) { var s = stored(p.server, q.getUUID()); if (s != null) FbNet.send(p, "pele", s); }
    }
}
