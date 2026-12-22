package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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

/** Onde ficam as ilhas com céu, clima, sons ou efeitos próprios, e as estradas de arco-íris. */
record SmpRemakeScene(int polar, List<Spot> spots, List<SmpRainbow.Road> roads) implements CustomPacketPayload {
    record Spot(String id, int x, int z, int r) {
        double far(double px, double pz) { return Math.hypot(px - x, pz - z) - r; }
    }

    static final Set<String> IDS = Set.of("ilha_dos_olhos", "ilha_da_aurora_morta", "ilha_halloween", "ilha_monocromatica", "ilha_da_noite_impossivel", "ilha_fantasma",
            "ilha_do_redemoinho_de_areia", "ilha_das_miragens", "ilha_do_tornado", "ilha_dos_redemoinhos", "ilha_do_relogio", "ilha_da_escalada", "ilha_da_nevoa", "deserto_infinito", "far_islands", "ilha_da_cachoeira");
    static final Type<SmpRemakeScene> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "remake_scene"));
    static final StreamCodec<FriendlyByteBuf, SmpRemakeScene> CODEC = StreamCodec.of((b, p) -> {
        b.writeInt(p.polar);
        b.writeCollection(p.spots, (o, s) -> { o.writeUtf(s.id); o.writeInt(s.x); o.writeInt(s.z); o.writeInt(s.r); });
        b.writeCollection(p.roads, (o, r) -> { for (double v : new double[]{r.x0(), r.y0(), r.z0(), r.x1(), r.y1(), r.z1()}) o.writeDouble(v); o.writeCollection(r.bumps(), (q, w) -> { for (double v : w) q.writeDouble(v); }); });
    }, b -> new SmpRemakeScene(b.readInt(), b.readList(o -> new Spot(o.readUtf(), o.readInt(), o.readInt(), o.readInt())),
            b.readList(o -> new SmpRainbow.Road(o.readDouble(), o.readDouble(), o.readDouble(), o.readDouble(), o.readDouble(), o.readDouble(), o.readList(q -> new double[]{q.readDouble(), q.readDouble(), q.readDouble()})))));

    @Override public Type<SmpRemakeScene> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> SmpRemakeClient.scene(p))
                .playToClient(SmpPull.TYPE, SmpPull.CODEC, (p, ctx) -> SmpRemakeClient.pull(p));
    }

    /** Hora local (0..24000) onde o céu não segue o mundo; −1 onde segue. A mesma conta no cliente e no servidor. */
    static long localTime(int polar, List<Spot> spots, double x, double z, long now) {
        if (Math.abs(x) > 47000 || Math.abs(z) > 47000) return -1;
        for (var s : spots) {
            if (s.far(x, z) > 200) continue;
            switch (s.id) {
                case "ilha_da_noite_impossivel" -> { return 6000; }
                case "ilha_dos_olhos", "ilha_fantasma" -> { return 18000; }
                case "far_islands" -> { return cycle(now, 2400); }
                case "ilha_do_relogio" -> { // salta de hora sem aviso, a cada 6 a 20 segundos
                    long slot = now / 120, hold = Math.floorMod(net.minecraft.util.Mth.getSeed((int) (slot / 3), 3, 7) >> 9, 3L);
                    return Math.floorMod(net.minecraft.util.Mth.getSeed((int) ((slot + hold) / 3), 11, 5) >> 12, 24000L);
                }
                default -> { }
            }
        }
        return Math.abs(z) > polar ? cycle(now, 6000) : -1;
    }

    /** half ticks de dia e half de noite: o dia ocupa 23500..12500 e a noite o resto. */
    private static long cycle(long now, int half) {
        long t = Math.floorMod(now, half * 2L);
        return t < half ? Math.floorMod(-500 + t * 13000 / half, 24000L) : 12500 + (t - half) * 11000 / half;
    }

    static List<Spot> spots(NaturalBiomeSource src) {
        var out = new ArrayList<Spot>();
        var c = src.chart();
        c.sites().filter(s -> IDS.contains(s.definition().id()) && c.atlas.realm(s.island().x()) == SmpAtlas.SURFACE)
                .forEach(s -> out.add(new Spot(s.definition().id(), s.island().x(), s.island().z(), (int) s.island().radius())));
        return out;
    }

    @EventBusSubscriber(modid = tpirateswg.MODID)
    static final class Sender {
        @SubscribeEvent
        static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (!(event.getEntity() instanceof ServerPlayer p) || !NetworkRegistry.hasChannel(p.connection, TYPE.id())) return;
            if (!(p.server.overworld().getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
            var c = gen.naturalBiomes().chart();
            if (c == null || c.atlas.version() != 2) return;
            PacketDistributor.sendToPlayer(p, new SmpRemakeScene(c.atlas.polarStart(), spots(gen.naturalBiomes()), SmpRainbow.roads(gen.naturalBiomes())));
        }
    }
}
