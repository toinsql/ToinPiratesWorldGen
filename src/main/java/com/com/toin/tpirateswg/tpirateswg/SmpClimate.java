package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * Clima local (autor 23/12). O tempo e uma conta sobre lugar e hora, igual no servidor e no cliente: frentes de chuva andam
 * pelo mar e cada regiao tem a sua. So o que alguem forca por comando, ou uma estrela que cai, precisa de mensagem.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpClimate {
    /** O que o cliente precisa para fazer a mesma conta. */
    record Rules(boolean on, long seed, int barrier, int polar) implements CustomPacketPayload {
        static final Type<Rules> TYPE = key("clima");
        static final StreamCodec<FriendlyByteBuf, Rules> CODEC = StreamCodec.of(
                (b, p) -> { b.writeBoolean(p.on); b.writeLong(p.seed); b.writeVarInt(p.barrier); b.writeVarInt(p.polar); },
                b -> new Rules(b.readBoolean(), b.readLong(), b.readVarInt(), b.readVarInt()));
        @Override public Type<Rules> type() { return TYPE; }
    }

    enum Kind { LIMPO, CHUVA, TEMPESTADE, NEVOEIRO, AURORA, ECLIPSE, ESTRELAS, MARE_DE_LUZ, ARCO_IRIS }

    /** Tempo forcado num circulo, ate a hora marcada do relogio do jogo. */
    record Forced(int kind, int x, int z, int radius, long from, long until) implements CustomPacketPayload {
        static final Type<Forced> TYPE = key("clima_forcado");
        static final StreamCodec<FriendlyByteBuf, Forced> CODEC = StreamCodec.of(
                (b, p) -> { b.writeVarInt(p.kind); b.writeVarInt(p.x); b.writeVarInt(p.z); b.writeVarInt(p.radius); b.writeVarLong(p.from); b.writeVarLong(p.until); },
                b -> new Forced(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarLong(), b.readVarLong()));
        @Override public Type<Forced> type() { return TYPE; }

        float weight(double px, double pz, long now) {
            if (now < from || now > until) return 0;
            float space = (float) Math.clamp((radius - Math.hypot(px - x, pz - z)) / 160, 0, 1);
            return space * Math.clamp(Math.min(now - from, until - now) / 100f, 0, 1);
        }
    }

    /** Uma estrela que cai de verdade: o cliente desenha o risco ate este ponto. */
    record Star(double x, double y, double z, long at) implements CustomPacketPayload {
        static final Type<Star> TYPE = key("estrela");
        static final StreamCodec<FriendlyByteBuf, Star> CODEC = StreamCodec.of(
                (b, p) -> { b.writeDouble(p.x); b.writeDouble(p.y); b.writeDouble(p.z); b.writeVarLong(p.at); },
                b -> new Star(b.readDouble(), b.readDouble(), b.readDouble(), b.readVarLong()));
        @Override public Type<Star> type() { return TYPE; }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> key(String id) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id));
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(Rules.TYPE, Rules.CODEC, (p, c) -> { CLIENT.rules = p; CLIENT.forced = List.of(); });
        r.playToClient(Forced.TYPE, Forced.CODEC, (p, c) -> CLIENT.force(p));
        r.playToClient(Star.TYPE, Star.CODEC, (p, c) -> SmpSkyClient.star(p));
    }

    // ---------------------------------------------------------------- a conta

    static final class Side {
        volatile Rules rules;
        volatile List<Forced> forced = List.of();

        void force(Forced f) {
            var list = new ArrayList<Forced>();
            // LIMPO apaga o que estava no caminho; o resto se soma.
            if (f.kind != Kind.LIMPO.ordinal()) for (var o : forced) if (o.until > f.from) list.add(o);
            list.add(f);
            forced = List.copyOf(list);
        }

        boolean on() { var r = rules; return r != null && r.on; }

        float forced(Kind kind, double x, double z, long now) {
            float best = 0;
            for (var f : forced) if (f.kind == kind.ordinal()) best = Math.max(best, f.weight(x, z, now));
            return best;
        }

        /** Umidade da frente que passa por aqui, 0 a 1. */
        private double front(double x, double z, double t, int layer) {
            long s = rules.seed + layer * 7919L;
            double u = x / 1500 - t / 26000, v = z / 1500 + t / 61000, w = t / 15000;
            return .68 * noise(s, u, v, w) + .32 * noise(s ^ 0x51EDL, u * 2.3, v * 2.3, w * 1.4);
        }

        float rain(double x, double z, double t) {
            if (!on() || x < -47000) return 0;
            long now = (long) t;
            float calm = 1 - forced(Kind.LIMPO, x, z, now), push = Math.max(forced(Kind.CHUVA, x, z, now), forced(Kind.TEMPESTADE, x, z, now));
            double edge = Mth.lerp(polar(x, z), Mth.lerp(rough(x, z), .635, .60), .555);
            // Do lado de um eclipse ou de uma aurora ninguem quer uma nuvem.
            float open = 1 - Math.max(eclipseDay(now) ? .9f : 0, Math.max(forced(Kind.ECLIPSE, x, z, now), Math.max(forced(Kind.AURORA, x, z, now), forced(Kind.ESTRELAS, x, z, now))));
            return Math.max(push, calm * open * (float) step(edge, edge + .055, front(x, z, t, 0)));
        }

        /** Quanto o ceu esta fechado antes de chover, 0 a 1. As nuvens engrossam enquanto a frente chega. */
        float humid(double x, double z, double t) {
            if (!on() || x < -47000) return 0;
            long now = (long) t;
            double edge = Mth.lerp(polar(x, z), Mth.lerp(rough(x, z), .635, .60), .555);
            float open = 1 - Math.max(eclipseDay(now) ? .8f : 0, Math.max(forced(Kind.ECLIPSE, x, z, now), Math.max(forced(Kind.AURORA, x, z, now), forced(Kind.ESTRELAS, x, z, now))));
            float natural = (float) step(.30, edge + .02, front(x, z, t, 0)) * (1 - .6f * forced(Kind.LIMPO, x, z, now));
            return Math.max(rain(x, z, t), open * natural);
        }

        float thunder(double x, double z, double t) {
            if (!on() || x < -47000) return 0;
            long now = (long) t;
            double edge = Mth.lerp(polar(x, z), Mth.lerp(rough(x, z), .735, .70), .655);
            float natural = eclipseDay(now) ? 0 : (float) step(edge, edge + .04, front(x, z, t, 0));
            return Math.max(forced(Kind.TEMPESTADE, x, z, now), (1 - forced(Kind.LIMPO, x, z, now)) * natural);
        }

        /** Nevoeiro baixo: manhas e fins de tarde no mar aberto. */
        float fog(double x, double z, double t, long day) {
            if (!on() || Math.abs(x) > 47000) return 0;
            long now = (long) t, hour = Math.floorMod(day, 24000L);
            double early = hour > 21500 || hour < 2600 ? 1 : hour > 11000 && hour < 14500 ? .6 : .2;
            float natural = (float) (step(.66, .74, front(x + 9000, z - 4000, t, 3)) * early) * (1 - rain(x, z, t));
            return Math.max(forced(Kind.NEVOEIRO, x, z, now), (1 - forced(Kind.LIMPO, x, z, now)) * natural);
        }

        /** 0 em Salmoura, 1 em Larimar e Heliotropio, com transicao em volta do cinturao. */
        double rough(double x, double z) { return Math.abs(x) > 47000 ? 0 : step(-300, 300, Math.abs(z) - rules.barrier); }

        double polar(double x, double z) { return Math.abs(x) > 47000 ? 0 : step(-200, 500, Math.abs(z) - rules.polar); }

        private boolean eclipseDay(long now) { return eclipsing; }

        volatile boolean eclipsing;

        /** Quanto o sol esta coberto, 0 a 1. Os polos e as ilhas de noite eterna tem outro ceu. */
        float eclipse(double x, double z, long now, long day) {
            if (!on() || x < -47000 || polar(x, z) > 0) return 0;
            float f = forced(Kind.ECLIPSE, x, z, now);
            long n = Math.floorDiv(day, 24000L), block = Math.floorDiv(n, 10L), hour = Math.floorMod(day, 24000L);
            boolean today = n >= 3 && n == block * 10 + Math.floorMod(mix(rules.seed ^ block * 0x9E37L), 10L);
            eclipsing = today && hour > 4000 && hour < 8400;
            return today ? Math.max(f, (float) Math.clamp(Math.min(hour - 4600, 8000 - hour) / 900.0, 0, 1)) : f;
        }

        float aurora(double x, double z, long now, long day) {
            if (!on() || x < -47000) return 0;
            double dark = night(day);
            long n = Math.floorDiv(day + 6000, 24000L), block = Math.floorDiv(n, 6L);
            boolean tonight = n >= 1 && n == block * 6 + Math.floorMod(mix(rules.seed ^ block * 0x4F1BL), 6L);
            double p = polar(x, z), field = p > 0 ? p * step(.40, .58, front(x, z, now * .7, 5)) : tonight ? 1 : 0;
            if (x > 47000) field = Math.max(field, step(.5, .62, front(x, z, now * .7, 5)));
            return Math.max(forced(Kind.AURORA, x, z, now), (float) (field * dark) * (1 - rain(x, z, now)));
        }

        float stars(double x, double z, long now, long day) {
            if (!on() || x < -47000) return 0;
            long n = Math.floorDiv(day + 6000, 24000L), block = Math.floorDiv(n, 4L), hour = Math.floorMod(day, 24000L);
            boolean tonight = n >= 2 && n == block * 4 + Math.floorMod(mix(rules.seed ^ block * 0x7A3DL), 4L);
            double when = tonight ? Math.clamp(Math.min(hour - 13800, 21800 - hour) / 700.0, 0, 1) : 0;
            return Math.max(forced(Kind.ESTRELAS, x, z, now), (float) when * (1 - rain(x, z, now)));
        }

        /** Maré de luz: o mar acende por dentro em algumas noites, mais em Heliotropio. */
        float glow(double x, double z, long now, long day) {
            if (!on() || Math.abs(x) > 47000) return 0;
            double edge = z > rules.barrier && z < rules.polar ? .52 : .66;
            return Math.max(forced(Kind.MARE_DE_LUZ, x, z, now), (float) (step(edge, edge + .07, front(x - 7000, z + 3000, now * .6, 7)) * night(day)) * (1 - rain(x, z, now)));
        }

        /** Sol de volta depois da chuva. */
        float rainbow(double x, double z, long now, long day) {
            if (!on() || x < -47000 || polar(x, z) > 0) return 0;
            float before = Math.max(rain(x, z, now - 700), rain(x, z, now - 1300)), here = rain(x, z, now);
            long hour = Math.floorMod(day, 24000L);
            double low = Math.clamp(Math.min(hour + 200, 12400 - hour) / 600.0, 0, 1);
            return Math.max(forced(Kind.ARCO_IRIS, x, z, now), (float) (before * (1 - Math.min(1, here * 1.6f)) * low));
        }

        /** Altura do mar em relacao ao normal de Salmoura. */
        double swell(double x, double z, long now, long day) {
            double sea = Mth.lerp(polar(x, z), Mth.lerp(rough(x, z), 1, 1.6), 2.5);
            double t = now, breath = .88 + .26 * noise(rules.seed ^ 0x3AL, x / 900, z / 900, t / 7000);
            double push = Math.max(1 + .3 * rain(x, z, t) + .5 * thunder(x, z, t), 0);
            // Aurora, eclipse e nevoeiro param o vento: o mar vira espelho.
            double still = Math.max(Math.max(aurora(x, z, now, day), .92 * eclipse(x, z, now, day)), Math.max(.55 * fog(x, z, t, day), .5 * glow(x, z, now, day)));
            return Math.max(.12, sea * breath * push * (1 - .82 * still) * belt(x, z));
        }

        /** Cinturao calmo: uma faixa quase sem onda entre um mar e outro, onde o desenho das ondas pode mudar sem degrau. */
        double belt(double x, double z) {
            double a = Math.abs(z), d = Math.min(Math.abs(a - rules.barrier), Math.abs(a - rules.polar));
            return Mth.lerp(step(20, 420, d), .16, 1);
        }

        double wind(double x, double z, long now, long day) {
            double sea = Mth.lerp(polar(x, z), Mth.lerp(rough(x, z), 10, 16), 30);
            double still = Math.max(aurora(x, z, now, day), .9 * eclipse(x, z, now, day));
            return Math.clamp(sea * (.8 + .45 * noise(rules.seed ^ 0x77L, x / 1100, z / 1100, now / 5000.0)) * (1 + .3 * rain(x, z, now) + .45 * thunder(x, z, now)) * (1 - .7 * still)
                    * Mth.lerp(belt(x, z), .5, 1), 2, 48);
        }

        double angle(double x, double z, long now) { return 32 + 70 * (noise(rules.seed ^ 0x19L, x / 2600, z / 2600, now / 16000.0) - .5); }
    }

    static final Side SERVER = new Side(), CLIENT = new Side();

    static Side of(Level level) { return level.isClientSide ? CLIENT : SERVER; }

    /** Esta dimensao usa o clima local? */
    public static boolean rules(Level level) { return level.dimension() == Level.OVERWORLD && of(level).on(); }

    static double night(long day) {
        long hour = Math.floorMod(day, 24000L);
        return Math.clamp(Math.min(hour - 12800, 23200 - hour) / 900.0, 0, 1);
    }

    static double step(double a, double b, double v) { double k = Math.clamp((v - a) / (b - a), 0, 1); return k * k * (3 - 2 * k); }

    static long mix(long v) {
        v = (v ^ v >>> 30) * 0xBF58476D1CE4E5B9L;
        v = (v ^ v >>> 27) * 0x94D049BB133111EBL;
        return v ^ v >>> 31;
    }

    private static double lattice(long s, long x, long y, long z) { return (mix(s ^ x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L) >>> 11) * 0x1.0p-53; }

    static double noise(long s, double x, double y, double z) {
        long i = (long) Math.floor(x), j = (long) Math.floor(y), k = (long) Math.floor(z);
        double u = x - i, v = y - j, w = z - k;
        u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); w = w * w * (3 - 2 * w);
        double out = 0;
        for (int c = 0; c < 8; c++)
            out += lattice(s, i + (c & 1), j + (c >> 1 & 1), k + (c >> 2)) * ((c & 1) == 0 ? 1 - u : u) * ((c >> 1 & 1) == 0 ? 1 - v : v) * (c >> 2 == 0 ? 1 - w : w);
        return out;
    }

    // ---------------------------------------------------------------- perguntas do jogo (mixins)

    /** Nulo: deixe o jogo responder. */
    public static Boolean rainingAt(Level level, BlockPos pos) {
        if (!rules(level)) return null;
        if (of(level).rain(pos.getX(), pos.getZ(), level.getGameTime()) < .3f || !level.canSeeSky(pos)
                || level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY()) return false;
        return level.getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.RAIN;
    }

    public static boolean storm(Level level, BlockPos pos) { return rules(level) ? of(level).thunder(pos.getX(), pos.getZ(), level.getGameTime()) > .5f : level.isThundering(); }

    public static boolean wet(Level level, BlockPos pos) { return rules(level) ? of(level).rain(pos.getX(), pos.getZ(), level.getGameTime()) > .4f : level.isRaining(); }

    private static float dim;

    /** Escuridao do eclipse no servidor, em niveis de luz do ceu. */
    public static int dim(Level level) { return level.isClientSide || !rules(level) ? 0 : (int) (11 * dim); }

    // ---------------------------------------------------------------- servidor

    private static ServerLevel world;

    private static void open(ServerLevel level) {
        world = level;
        SERVER.forced = List.of();
        var chart = level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g ? g.naturalBiomes().chart() : null;
        boolean on = chart != null && chart.atlas.version() == 2;
        SERVER.rules = new Rules(on, mix(level.getSeed() ^ 0x434C494D41L), on ? chart.atlas.barrier() : 0, on ? chart.atlas.polarStart() : 0);
        if (on) LogUtils.getLogger().info("SMP clima local ligado");
    }

    @SubscribeEvent static void stop(ServerStoppedEvent event) {
        world = null;
        SERVER.rules = null;
        SERVER.forced = List.of();
        dim = 0;
    }

    @SubscribeEvent static void join(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !NetworkRegistry.hasChannel(p.connection, Rules.TYPE.id())) return;
        var over = p.server.overworld();
        if (world != over) open(over);
        PacketDistributor.sendToPlayer(p, SERVER.rules);
        for (var f : SERVER.forced) PacketDistributor.sendToPlayer(p, f);
    }

    static void force(ServerLevel level, Kind kind, int x, int z, int radius, int ticks) {
        if (world != level) open(level);
        var f = new Forced(kind.ordinal(), x, z, radius, level.getGameTime(), level.getGameTime() + ticks);
        SERVER.force(f);
        for (var p : level.getServer().getPlayerList().getPlayers()) if (NetworkRegistry.hasChannel(p.connection, Forced.TYPE.id())) PacketDistributor.sendToPlayer(p, f);
    }

    static Kind kind(String name) { return Kind.valueOf(name.toUpperCase(Locale.ROOT)); }

    @SubscribeEvent static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (world != level) open(level);
        if (!SERVER.on()) return;
        long now = level.getGameTime(), day = level.getDayTime();
        // O tempo global fica desligado: quem decide e cada lugar.
        if (now % 20 == 0 && (level.isRaining() || level.getLevelData().isRaining())) level.setWeatherParameters(24000, 0, false, false);
        if (now % 10 == 0) {
            float most = 0;
            for (var p : level.players()) most = Math.max(most, SERVER.eclipse(p.getX(), p.getZ(), now, day));
            dim = most;
        }
        if (now % 20 != 5) return;
        for (var p : level.players()) {
            if (p.isSpectator()) continue;
            double x = p.getX(), z = p.getZ();
            float thunder = SERVER.thunder(x, z, now);
            if (thunder > .4f && level.random.nextInt(9) == 0) bolt(level, p, 24 + level.random.nextInt(130));
            if (now % 100 == 5) gifts(level, p, now, day);
            if (SERVER.stars(x, z, now, day) > .6f && level.random.nextInt(75) == 0) fall(level, p, now);
        }
    }

    private static void bolt(ServerLevel level, ServerPlayer p, double far) {
        double a = level.random.nextDouble() * Math.TAU;
        int x = Mth.floor(p.getX() + far * Math.cos(a)), z = Mth.floor(p.getZ() + far * Math.sin(a));
        if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) return;
        var at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        var bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(Vec3.atBottomCenterOf(at));
        // Em terra o raio so assusta: uma tempestade nao pode queimar vila nem floresta.
        bolt.setVisualOnly(level.getFluidState(at.below()).isEmpty());
        level.addFreshEntity(bolt);
    }

    /** O ceu bonito tambem ajuda: sorte sob a aurora, folego sob a mare de luz, medo sob o eclipse. */
    private static void gifts(ServerLevel level, ServerPlayer p, long now, long day) {
        double x = p.getX(), z = p.getZ();
        if (!level.canSeeSky(p.blockPosition())) return;
        if (SERVER.aurora(x, z, now, day) > .5f) {
            p.addEffect(new MobEffectInstance(MobEffects.LUCK, 260, 0, true, false, true));
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false, true));
        }
        if (SERVER.glow(x, z, now, day) > .5f && p.isInWaterOrBubble()) p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 160, 0, true, false, true));
    }

    /** Uma das estrelas chega ao chao, perto o bastante para correr atras dela. */
    private static void fall(ServerLevel level, ServerPlayer p, long now) {
        for (int n = 0; n < 14; n++) {
            double a = level.random.nextDouble() * Math.TAU, far = 34 + level.random.nextInt(60);
            int x = Mth.floor(p.getX() + far * Math.cos(a)), z = Mth.floor(p.getZ() + far * Math.sin(a));
            if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!level.getFluidState(new BlockPos(x, y - 1, z)).isEmpty()) continue;
            var star = new Star(x + .5, y + .2, z + .5, now + 40);
            for (var o : level.players()) if (o.distanceToSqr(x, y, z) < 300 * 300 && NetworkRegistry.hasChannel(o.connection, Star.TYPE.id())) PacketDistributor.sendToPlayer(o, star);
            LATE.add(star);
            return;
        }
    }

    private static final List<Star> LATE = new ArrayList<>();

    @SubscribeEvent static void land(LevelTickEvent.Post event) {
        if (LATE.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        long now = level.getGameTime();
        LATE.removeIf(s -> {
            if (s.at > now) return false;
            var r = level.random;
            var gifts = new ArrayList<ItemStack>(List.of(new ItemStack(ModRegistries.FRAGMENTO_ESTELAR.get(), 1 + r.nextInt(3))));
            gifts.add(new ItemStack(r.nextInt(5) == 0 ? Items.DIAMOND : r.nextBoolean() ? Items.RAW_GOLD : Items.RAW_IRON, 1 + r.nextInt(3)));
            for (var stack : gifts) {
                var item = new ItemEntity(level, s.x, s.y + .4, s.z, stack);
                item.setGlowingTag(true);
                item.setDeltaMovement((r.nextDouble() - .5) * .16, .28, (r.nextDouble() - .5) * .16);
                level.addFreshEntity(item);
            }
            level.explode(null, s.x, s.y, s.z, 0, Level.ExplosionInteraction.NONE);
            return true;
        });
    }

    /** Uma linha para o comando. */
    static String report(ServerLevel level, double x, double z) {
        if (world != level) open(level);
        long now = level.getGameTime(), day = level.getDayTime();
        if (!SERVER.on()) return "clima local desligado neste mundo";
        return String.format(Locale.ROOT, "chuva %.2f trovoada %.2f nevoeiro %.2f aurora %.2f eclipse %.2f estrelas %.2f mare de luz %.2f | mar %.2fx vento %.1f m/s",
                SERVER.rain(x, z, now), SERVER.thunder(x, z, now), SERVER.fog(x, z, now, day), SERVER.aurora(x, z, now, day), SERVER.eclipse(x, z, now, day),
                SERVER.stars(x, z, now, day), SERVER.glow(x, z, now, day), SERVER.swell(x, z, now, day), SERVER.wind(x, z, now, day));
    }
}
