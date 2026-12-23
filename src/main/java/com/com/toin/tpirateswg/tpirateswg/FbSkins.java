package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Pele escolhida no menu. O servidor guarda e mostra a todos, sem depender da conta. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbSkins {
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

    // ---- Cliente ---------------------------------------------------------------------------------------------------------

    private static final Map<UUID, PlayerSkin> SKINS = new HashMap<>();
    private static final Set<UUID> ASKED = new HashSet<>();
    private static PlayerSkin mine;
    private static boolean read;

    static Path own() { return FbMenu.folder().resolve("pele.png"); }
    private static Path thin() { return FbMenu.folder().resolve("pele_fina.txt"); }
    static boolean slim() { return Files.exists(thin()); }

    private static PlayerSkin load(String name, byte[] b, boolean slim) {
        try {
            var img = NativeImage.read(b);
            if (img.getHeight() == 32) img = legacy(img);
            var at = ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "peles/" + name);
            Minecraft.getInstance().getTextureManager().register(at, new DynamicTexture(img));
            return new PlayerSkin(at, null, null, null, slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, true);
        } catch (IOException | RuntimeException e) { return null; }
    }

    /** Pele antiga de meia altura: o braco e a perna esquerdos sao os direitos espelhados. */
    private static NativeImage legacy(NativeImage a) {
        var b = new NativeImage(64, 64, true);
        b.copyFrom(a);
        a.close();
        int[][] parts = {{4, 16, 16, 32, 4, 4}, {8, 16, 16, 32, 4, 4}, {0, 20, 24, 32, 4, 12}, {4, 20, 16, 32, 4, 12}, {8, 20, 8, 32, 4, 12}, {12, 20, 16, 32, 4, 12},
                {44, 16, -8, 32, 4, 4}, {48, 16, -8, 32, 4, 4}, {40, 20, 0, 32, 4, 12}, {44, 20, -8, 32, 4, 12}, {48, 20, -16, 32, 4, 12}, {52, 20, -8, 32, 4, 12}};
        for (int[] p : parts) b.copyRect(p[0], p[1], p[2], p[3], p[4], p[5], true, false);
        return b;
    }

    /** A pele que aparece no menu: a escolhida ou a da conta. */
    static PlayerSkin mine() {
        if (!read) {
            read = true;
            mine = null;
            try { if (Files.exists(own())) { byte[] b = Files.readAllBytes(own()); if (valid(b)) mine = load("minha", b, slim()); } } catch (IOException e) { mine = null; }
        }
        if (mine != null) return mine;
        var mc = Minecraft.getInstance();
        return mc.getSkinManager().getInsecureSkin(mc.getGameProfile());
    }

    /** Guarda e, se houver servidor, troca na hora. bytes nulos voltam para a pele da conta. */
    static boolean choose(byte[] b, boolean slim) {
        if (b != null && !valid(b)) return false;
        try {
            Files.createDirectories(FbMenu.folder());
            if (b == null) Files.deleteIfExists(own()); else Files.write(own(), b);
            if (slim) Files.writeString(thin(), "braco fino"); else Files.deleteIfExists(thin());
        } catch (IOException e) { return false; }
        read = false;
        tell();
        return true;
    }

    static void tell() {
        var mc = Minecraft.getInstance();
        if (mc.getConnection() == null || !mc.getConnection().hasChannel(FbNet.Up.TYPE)) return;
        var t = FbNet.tag("f", slim());
        try { if (Files.exists(own())) t.putByteArray("b", Files.readAllBytes(own())); } catch (IOException e) { return; }
        FbNet.up("pele", t);
    }

    static void receive(CompoundTag t) {
        var id = t.getUUID("id");
        if (t.getByteArray("b").length == 0) { SKINS.remove(id); return; }
        var s = load(id.toString(), t.getByteArray("b"), t.getBoolean("f"));
        if (s != null) SKINS.put(id, s);
    }

    static void forget() { SKINS.clear(); ASKED.clear(); }

    /** Usado por PlayerInfo: nula quando a pessoa usa a pele da propria conta. */
    public static PlayerSkin of(UUID id) { return SKINS.get(id); }

    /** Para quem esta fora do jogo: pergunta uma vez ao servidor. */
    static PlayerSkin away(UUID id) {
        var s = SKINS.get(id);
        if (s == null && ASKED.add(id)) FbNet.up("pele_de", FbNet.tag("id", id));
        return s;
    }
}
