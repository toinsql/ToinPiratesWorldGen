package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.awt.image.BufferedImage;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** O que as folhas do Pirate Maps ganham neste mundo: nome das ilhas, desenho e nome de cada estrutura, tinta de graca para o navegador. */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbChart {
    private static final JsonObject MARKS = SmpGrades.read("mapa_estruturas");
    private static final Map<String, BufferedImage> ART = new HashMap<>();
    /** Desenho pedido pelo marco que esta sendo riscado agora. */
    private static final ThreadLocal<String> NEXT = new ThreadLocal<>();

    private FbChart() {}

    // ---- Desenho e nome das estruturas -----------------------------------------------------------------------------

    public static String title(String id, String fallback) { return MARKS.has(id) ? MARKS.getAsJsonArray(id).get(1).getAsString() : fallback; }

    /** Guarda o desenho do marco e devolve um nome que o mapa ja trata como construcao. */
    public static String choose(String type, String fallback) {
        if (!MARKS.has(type)) return fallback;
        String icon = MARKS.getAsJsonArray(type).get(0).getAsString();
        if (icon.equals("vila") || icon.equals("casa")) return icon.equals("vila") ? "atlas/village" : "atlas/cottage";
        NEXT.set("fb/" + icon);
        return "atlas/fort";
    }

    public static String chosen(String name) {
        String next = NEXT.get();
        if (next == null) return name;
        NEXT.remove();
        return next;
    }

    public static BufferedImage art(String name) {
        synchronized (ART) {
            return ART.computeIfAbsent(name, n -> {
                try (var in = FbChart.class.getResourceAsStream("/assets/tpirateswg/mapa/" + n.substring(3) + ".png")) { return ImageIO.read(in); }
                catch (java.io.IOException | RuntimeException e) { LogUtils.getLogger().warn("Mapa sem o desenho {}", n); return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB); }
            });
        }
    }

    // ---- Navegador -----------------------------------------------------------------------------------------------------

    public static boolean free(Player p) { return p instanceof ServerPlayer s && FbPerson.is(s, FbPerson.Role.NAVEGADOR); }

    // ---- Marcos que nao sao estruturas do jogo ---------------------------------------------------------------------------

    private static Method add;

    public static boolean sight(ServerPlayer p, Object map, int layer) {
        var level = p.serverLevel();
        if (!SmpNpcs.smp(level)) return false;
        boolean any = false;
        if (Math.abs(p.getBlockX()) < 460 && Math.abs(p.getBlockZ()) < 460) {
            var quay = FbPort.Quay.get(level).data;
            if (quay.contains("armador")) any |= mark(p, map, "tpirateswg:porto", new BlockPos(0, 64, SmpKingdom.PIER_END - 20), layer);
            if (quay.contains("doca")) any |= mark(p, map, "tpirateswg:doca", new BlockPos(SmpKingdom.PIER_END - 20, 64, 0), layer);
        }
        var cage = FbPrison.at(level, p.blockPosition());
        return cage == null ? any : any | mark(p, map, "tpirateswg:cativeiro", cage, layer);
    }

    private static boolean mark(ServerPlayer p, Object map, String type, BlockPos at, int layer) {
        if (p.blockPosition().distManhattan(at.atY(p.getBlockY())) > 90) return false;
        try {
            if (add == null) { add = map.getClass().getDeclaredMethod("addLandmark", String.class, String.class, String.class, BlockPos.class, int.class); add.setAccessible(true); }
            return (boolean) add.invoke(map, "structure", type, at.getX() + "," + at.getZ(), at, layer);
        } catch (ReflectiveOperationException e) { return false; }
    }

    // ---- Nome das ilhas ----------------------------------------------------------------------------------------------------

    @SubscribeEvent static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) tell(p); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void island(SmpIslandDiscoveredEvent e) { if (e.getEntity() instanceof ServerPlayer p) tell(p); }

    static void tell(ServerPlayer p) {
        if (!(p.server.overworld().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return;
        var chart = g.naturalBiomes().chart();
        var list = new ListTag();
        for (long cell : SmpCartography.data(p.server.overworld().getDataStorage()).islands(p.getUUID())) {
            var s = chart.site((int) (cell >> 32), (int) cell);
            if (s != null) list.add(FbNet.tag("n", s.definition().name(), "x", s.island().x(), "z", s.island().z(), "r", (int) s.island().radius()));
        }
        var t = new CompoundTag();
        t.put("l", list);
        FbNet.send(p, "ilhas", t);
    }
}
