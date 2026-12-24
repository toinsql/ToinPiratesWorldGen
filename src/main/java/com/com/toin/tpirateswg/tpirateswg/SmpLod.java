package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.Deflater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * Vista ao longe do SMP (autor 22/12). Ilhas comuns aparecem ate {@link #RANGE} blocos do jogador; so os marcos gigantes
 * de {@link #LANDMARKS} vao alem. O servidor estima o relevo em segundo plano, sem gerar nem carregar chunk nenhum, e manda
 * cada pedaco uma unica vez. O que o jogador ja viu de perto e fotografado pelo proprio cliente (SmpLodClient).
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpLod {
    static final int TILE = 64, N = 16, RANGE = 350, BASE = 62;
    /** Distancia (do centro do marco) em que ele ainda pode ser visto, raio desenhado e lado do cubo. */
    record Landmark(int range, int radius, int cell) {}
    static final Map<String, Landmark> LANDMARKS = Map.of(
            "ilha_da_arvore_da_vida", new Landmark(1800, 300, 6),
            "ilha_do_vulcao", new Landmark(1700, 700, 12),
            "ilha_da_escalada", new Landmark(1500, 420, 9),
            "ilha_da_arvore_gigante", new Landmark(1500, 260, 6),
            "ilha_elefante", new Landmark(1300, 300, 4),
            "ilha_das_torres_gigantes", new Landmark(1300, 400, 7),
            "ilha_da_mao", new Landmark(1200, 260, 4));

    record Hello(boolean on) implements CustomPacketPayload {
        static final Type<Hello> TYPE = key("lod_hello");
        static final StreamCodec<FriendlyByteBuf, Hello> CODEC = StreamCodec.of((b, p) -> b.writeBoolean(p.on), b -> new Hello(b.readBoolean()));
        @Override public Type<Hello> type() { return TYPE; }
    }

    /** Por celula de 4 blocos: topo, copa, lado de baixo da copa, base (0 = ate o mar) e as duas cores em 565. */
    record Tile(int x, int z, byte[] top, byte[] crown, byte[] under, byte[] base, short[] ground, short[] leaf) implements CustomPacketPayload {
        static final Type<Tile> TYPE = key("lod_tile");
        static final StreamCodec<FriendlyByteBuf, Tile> CODEC = StreamCodec.of(Tile::write, Tile::read);
        Tile(int x, int z) { this(x, z, new byte[N * N], new byte[N * N], new byte[N * N], new byte[N * N], new short[N * N], new short[N * N]); }
        @Override public Type<Tile> type() { return TYPE; }

        private static void write(FriendlyByteBuf b, Tile t) {
            b.writeVarInt(t.x); b.writeVarInt(t.z);
            b.writeBytes(t.top); b.writeBytes(t.crown); b.writeBytes(t.under); b.writeBytes(t.base);
            for (short s : t.ground) b.writeShort(s);
            for (short s : t.leaf) b.writeShort(s);
        }

        private static Tile read(FriendlyByteBuf b) {
            var t = new Tile(b.readVarInt(), b.readVarInt());
            b.readBytes(t.top); b.readBytes(t.crown); b.readBytes(t.under); b.readBytes(t.base);
            for (int i = 0; i < N * N; i++) t.ground[i] = b.readShort();
            for (int i = 0; i < N * N; i++) t.leaf[i] = b.readShort();
            return t;
        }

        boolean empty() {
            for (int i = 0; i < N * N; i++) if (top[i] != 0 || crown[i] != 0) return false;
            return true;
        }
    }

    /** Marco em cubos grandes, comprimido. Zero e vazio; os outros indices apontam para a paleta: ate solid e a escultura, dali em diante o chao. */
    record Voxels(String id, int x, int z, int range, int cell, int w, int h, int l, int solid, int[] palette, byte[] packed) implements CustomPacketPayload {
        static final Type<Voxels> TYPE = key("lod_marco");
        static final StreamCodec<FriendlyByteBuf, Voxels> CODEC = StreamCodec.of((b, p) -> {
            b.writeUtf(p.id); b.writeVarInt(p.x); b.writeVarInt(p.z); b.writeVarInt(p.range); b.writeVarInt(p.cell);
            b.writeVarInt(p.w); b.writeVarInt(p.h); b.writeVarInt(p.l); b.writeVarInt(p.solid); b.writeVarIntArray(p.palette); b.writeByteArray(p.packed);
        }, b -> new Voxels(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                b.readVarIntArray(256), b.readByteArray(900_000)));
        @Override public Type<Voxels> type() { return TYPE; }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> key(String id) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id));
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(Hello.TYPE, Hello.CODEC, (p, c) -> SmpLodClient.hello(p));
        r.playToClient(Tile.TYPE, Tile.CODEC, (p, c) -> SmpLodClient.receive(p));
        r.playToClient(Voxels.TYPE, Voxels.CODEC, (p, c) -> SmpLodClient.receive(p));
    }

    // ---------------------------------------------------------------- servidor: quem precisa do que

    private static final class Viewer {
        final LongOpenHashSet sent = new LongOpenHashSet();
        final java.util.HashSet<String> marks = new java.util.HashSet<>();
        final ArrayDeque<CustomPacketPayload> ready = new ArrayDeque<>();
        double x = 1e9, z = 1e9;
    }

    private static final Map<UUID, Viewer> VIEWERS = new HashMap<>();
    /** Pedacos prontos servem a todos os jogadores. 4096 pedacos cabem em ~7 MB. */
    private static final Map<Long, Tile> TILES = java.util.Collections.synchronizedMap(new LinkedHashMap<>(256, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, Tile> e) { return size() > 4096; }
    });
    private static final Map<String, Voxels> MARKS = new ConcurrentHashMap<>();
    private static volatile ExecutorService worker;

    @SubscribeEvent static void join(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        VIEWERS.remove(p.getUUID());
        var chart = chart(p.serverLevel());
        if (NetworkRegistry.hasChannel(p.connection, Hello.TYPE.id())) PacketDistributor.sendToPlayer(p, new Hello(chart != null && chart.atlas.version() == 2));
    }

    @SubscribeEvent static void leave(PlayerEvent.PlayerLoggedOutEvent event) { VIEWERS.remove(event.getEntity().getUUID()); }

    @SubscribeEvent static void change(PlayerEvent.PlayerChangedDimensionEvent event) { VIEWERS.remove(event.getEntity().getUUID()); }

    @SubscribeEvent static void stop(ServerStoppedEvent event) {
        if (worker != null) worker.shutdownNow();
        worker = null;
        VIEWERS.clear();
        surveyed = null;
        survey = null;
        TILES.clear();
        MARKS.clear();
    }

    private static SmpAtlas.Chart chart(ServerLevel level) {
        return level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g ? g.naturalBiomes().chart() : null;
    }

    private static void later(Runnable job) {
        if (worker == null) worker = Executors.newSingleThreadExecutor(r -> {
            var t = new Thread(r, "SMP LOD");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 2);
            return t;
        });
        worker.execute(() -> {
            long t0 = System.nanoTime();
            try { job.run(); }
            catch (Throwable e) { LogUtils.getLogger().warn("SMP LOD descartou um pedaco", e); }
            // Metade do tempo parado: o gerador de chunks sempre tem prioridade.
            try { Thread.sleep(Math.min(400, (System.nanoTime() - t0) / 1_000_000)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
    }

    @SubscribeEvent static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 10 != 0) return;
        var level = p.serverLevel();
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)) return;
        var chart = g.naturalBiomes().chart();
        if (chart == null || chart.atlas.version() != 2 || !NetworkRegistry.hasChannel(p.connection, Tile.TYPE.id())) return;
        var v = VIEWERS.computeIfAbsent(p.getUUID(), id -> new Viewer());
        synchronized (v.ready) {
            for (int n = 0; n < 6 && !v.ready.isEmpty(); n++) PacketDistributor.sendToPlayer(p, v.ready.poll());
        }
        if (chart.atlas.realm(p.getBlockX()) == SmpAtlas.HELL || SmpAbyss.inside(chart, p.getBlockX(), p.getBlockZ())) return;
        if (Math.hypot(p.getX() - v.x, p.getZ() - v.z) < 24) return;
        v.x = p.getX(); v.z = p.getZ();
        plan(p, v, level, g, chart);
    }

    private static final java.util.Set<NaturalChunkGenerator> FIELDS = java.util.Collections.synchronizedSet(java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));

    private static void plan(ServerPlayer p, Viewer v, ServerLevel level, NaturalChunkGenerator g, SmpAtlas.Chart chart) {
        var layout = g.naturalBiomes().layout();
        // Folga de um pedaco e meio: o relevo chega antes de entrar no alcance e aparece ja nascendo da nevoa.
        double reach = RANGE + 100;
        int inside = Math.min(level.getServer().getPlayerList().getViewDistance(), p.requestedViewDistance()) * 16 - 24;
        int tx = Math.floorDiv(p.getBlockX(), TILE), tz = Math.floorDiv(p.getBlockZ(), TILE), r = (int) reach / TILE + 1;
        v.sent.removeIf((long k) -> Math.hypot((ChunkPos.getX(k) + .5) * TILE - p.getX(), (ChunkPos.getZ(k) + .5) * TILE - p.getZ()) > reach + 260);
        var wanted = new java.util.ArrayList<long[]>();
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            int cx = (tx + dx) * TILE + TILE / 2, cz = (tz + dz) * TILE + TILE / 2;
            double d = Math.hypot(cx - p.getX(), cz - p.getZ());
            long key = ChunkPos.asLong(tx + dx, tz + dz);
            if (d > reach || d < inside - 46 || v.sent.contains(key)) continue;
            var island = layout.cellAt(cx, cz);
            // A capital tem a vista propria (SmpSkyline), com predios e telhados.
            if (Math.max(Math.abs(cx), Math.abs(cz)) < SmpSkyline.HALF - TILE / 2) continue;
            if (!island.occupied() || island.interior(cx, cz) < -48) continue;
            wanted.add(new long[]{(long) d, key});
        }
        wanted.sort(java.util.Comparator.comparingLong(a -> a[0]));
        for (var w : wanted) {
            long key = w[1];
            v.sent.add(key);
            var done = TILES.get(key);
            if (done != null) { offer(v, done); continue; }
            later(() -> {
                var tile = TILES.get(key);
                if (tile == null) TILES.put(key, tile = estimate(level, g, ChunkPos.getX(key), ChunkPos.getZ(key)));
                offer(v, tile);
            });
        }
        if (chart.atlas.realm(p.getBlockX()) != SmpAtlas.SURFACE) return;
        // O celeiro dos Campos leva dezenas de segundos para achar lugar. Comeca com o navio ainda longe, fora da fila de chunks.
        var fields = FIELDS.contains(g) ? null : chart.findSite("ilha_dos_campos");
        if (fields != null && Math.hypot(fields.island().x() - p.getX(), fields.island().z() - p.getZ()) < 1800 && FIELDS.add(g))
            java.util.concurrent.CompletableFuture.runAsync(() -> SmpFieldsCoast.plan(g, fields.island(), level, level.getChunkSource().randomState()));
        LANDMARKS.forEach((id, mark) -> {
            var site = v.marks.contains(id) ? null : chart.findSite(id);
            if (site == null || Math.hypot(site.island().x() - p.getX(), site.island().z() - p.getZ()) > mark.range + 250) return;
            v.marks.add(id);
            later(() -> {
                var voxels = MARKS.computeIfAbsent(id, k -> carve(level, g, site.island(), k, mark));
                if (voxels.packed.length > 0) synchronized (v.ready) { v.ready.addFirst(voxels); }
            });
        });
    }

    private static void offer(Viewer v, Tile tile) {
        if (tile.empty()) return;
        synchronized (v.ready) { v.ready.add(tile); }
    }

    // ---------------------------------------------------------------- estimativa em segundo plano

    static short pack(int rgb) { return (short) ((rgb >> 19 & 31) << 11 | (rgb >> 10 & 63) << 5 | rgb >> 3 & 31); }

    static int unpack(short c) { return ((c >> 11 & 31) * 255 / 31) << 16 | ((c >> 5 & 63) * 255 / 63) << 8 | (c & 31) * 255 / 31; }

    static int shade(int rgb, double k) {
        return Math.min(255, (int) ((rgb >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((rgb >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((rgb & 255) * k));
    }

    /** Um byte por altura: exata ate 160 acima do mar, de 3 em 3 dali ate o teto do mundo. */
    static byte level(int y) { return (byte) Math.clamp(y - BASE <= 160 ? y - BASE : 160 + (y - BASE - 160) / 3, 0, 255); }

    static int lift(byte v) { return (v & 255) <= 160 ? v & 255 : 160 + ((v & 255) - 160) * 3; }

    /** Paisagem de um bioma vista de longe: chao, copa e quanto dele e mata. */
    record Look(int grass, int leaves, double cover, int tall, boolean snow, int bare) {}
    private static final Map<Biome, Look> LOOKS = new ConcurrentHashMap<>();

    static Look look(net.minecraft.core.Holder<Biome> holder) {
        return LOOKS.computeIfAbsent(holder.value(), b -> {
            String id = holder.unwrapKey().map(k -> k.location().getPath()).orElse("");
            var fx = b.getSpecialEffects();
            double t = Math.clamp(b.getBaseTemperature(), 0, 1), wet = Math.clamp(b.getModifiedClimateSettings().downfall(), 0, 1) * t;
            // Aproximacao do mapa de cores do jogo, que so existe no cliente.
            int grass = fx.getGrassColorOverride().orElse(mix(mix(0x80B497, 0xBFB755, t), mix(0x80B497, 0x59C93C, t), wet));
            int leaves = fx.getFoliageColorOverride().orElse(shade(grass, .88));
            if (has(id, "cherry", "sakura", "snowblossom", "magnolia")) leaves = 0xE79FC0;
            else if (has(id, "jacaranda", "lavender", "wisteria", "amaranth", "mauve")) leaves = 0x9F7BC9;
            else if (has(id, "golden", "aspen", "yellow")) leaves = 0xD9B13A;
            else if (has(id, "maple", "autumn", "auburn", "cika", "zelkova", "araucaria")) leaves = 0xC8642B;
            else if (has(id, "crimson", "visceral", "inferno")) leaves = 0x8E1F26;
            else if (has(id, "warped")) leaves = 0x16827E;
            boolean desert = has(id, "desert", "dune", "beach", "outback", "atacama", "mojave", "dead_sea"), mesa = has(id, "badlands", "red_rock", "arid_mountains");
            double cover = has(id, "field", "plains", "meadow", "prairie", "grassland", "pasture", "steppe", "clover") && !has(id, "forest") ? .012 : desert || mesa || has(id, "peaks", "slopes", "spikes", "tundra", "snowy_plains", "deltas", "barren", "ocean", "gravel", "shore") ? .02
                    : has(id, "jungle", "rainforest", "mangrove", "redwood", "old_growth", "swamp", "bayou", "cypress") ? .72
                    : has(id, "forest", "taiga", "grove", "wood", "orchard", "conifer", "boreal", "aspen", "maple", "thicket", "woods") ? .55
                    : has(id, "savanna", "shrub", "scrub", "glade", "clearing", "highland", "hills", "bog", "fen", "marsh") ? .2 : .07;
            int tall = has(id, "redwood", "old_growth", "jungle", "rainforest") ? 20 : has(id, "taiga", "conifer", "boreal", "pine", "fir") ? 13 : 9;
            var palette = holder.unwrapKey().map(k -> SmpGrades.surfaces().get(k.location())).orElse(null);
            int bare = palette != null ? color(palette.top().defaultBlockState()) : mesa ? 0xB5673A : desert ? 0xDCCF9C : -1;
            return new Look(shade(grass, .64), shade(leaves, .60), cover, tall, b.getBaseTemperature() < .15f, bare);
        });
    }

    private static boolean has(String id, String... parts) {
        for (var p : parts) if (id.contains(p)) return true;
        return false;
    }

    static int mix(int a, int b, double k) {
        int out = 0;
        for (int s = 0; s <= 16; s += 8) out |= (int) Mth.lerp(k, a >> s & 255, b >> s & 255) << s;
        return out;
    }

    static int color(BlockState state) {
        var c = state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return c.col == 0 ? 0x8A8A86 : shade(c.col, .88);
    }

    private static NaturalChunkGenerator surveyed;
    private static java.util.function.IntBinaryOperator survey;

    /** So a thread do LOD usa. Pergunta direto a densidade do terreno, sem montar a coluna de ruido do jogo. */
    static int top(ServerLevel level, NaturalChunkGenerator g, net.minecraft.world.level.levelgen.RandomState random, int x, int z) {
        var src = g.naturalBiomes();
        var remade = SmpTerrain.custom(src, x, z) ? null : SmpRemake.of(src, src.layout().cellAt(x & ~15 | 8, z & ~15 | 8));
        if (SmpTerrain.custom(src, x, z) || remade != null && remade.relief != null) return g.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random) - 1;
        if (surveyed != g) { survey = NaturalNoise.preview(src, random); surveyed = g; }
        return survey.applyAsInt(x, z);
    }

    static Tile estimate(ServerLevel level, NaturalChunkGenerator g, int tx, int tz) { return estimate(level, g, level.getChunkSource().randomState(), tx, tz); }

    static Tile estimate(ServerLevel level, NaturalChunkGenerator g, net.minecraft.world.level.levelgen.RandomState random, int tx, int tz) {
        var out = new Tile(tx, tz);
        var src = g.naturalBiomes();
        int ox = tx * TILE, oz = tz * TILE, step = TILE / N;
        boolean sky = src.chart().atlas.realm(ox) == SmpAtlas.SKY;
        var island = src.layout().cellAt(ox + TILE / 2, oz + TILE / 2);
        boolean moon = SmpMoon.isMoon(src, island);
        var heights = new int[(N + 1) * (N + 1)];
        // O ruido custa caro: uma amostra a cada 8 blocos e o meio sai por interpolacao.
        if (!sky) for (int j = 0; j <= N; j += 2) for (int i = 0; i <= N; i += 2) {
            int x = ox + i * step, z = oz + j * step;
            heights[j * (N + 1) + i] = src.coastDistance(x, z) < -14 ? 40 : top(level, g, random, x, z);
        }
        if (!sky) for (int j = 0; j <= N; j++) for (int i = 0; i <= N; i++) if ((i & 1) + (j & 1) > 0) {
            int a = i & ~1, b = j & ~1, c = a + (i & 1) * 2, d = b + (j & 1) * 2;
            heights[j * (N + 1) + i] = (heights[b * (N + 1) + a] + heights[b * (N + 1) + c] + heights[d * (N + 1) + a] + heights[d * (N + 1) + c]) >> 2;
        }
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            int x = ox + i * step + 2, z = oz + j * step + 2, k = j * N + i, y = heights[j * (N + 1) + i], under = 0;
            if (moon) {
                double r = SmpMoon.radius(island), d = Math.hypot(x - island.x(), z - island.z());
                if (d >= r) continue;
                int half = (int) Math.sqrt(r * r - d * d);
                out.top[k] = level(SmpMoon.CENTER_Y + half);
                out.base[k] = level(SmpMoon.CENTER_Y - half);
                out.ground[k] = pack(NaturalIslands.noise(island.salt(), x / 17., z / 17.) > .2 ? 0x8C8A86 : 0xC9C7C0);
                continue;
            }
            SmpTerrain.Column column = null;
            if (sky) {
                column = SmpTerrain.column(src, x, z);
                if (column.top() < column.bottom()) continue;
                y = column.top();
                under = column.bottom();
            } else if (y < 63) continue;
            // Ilha de relevo proprio (o vulcao, por exemplo): a coluna ja sabe qual bloco fica por cima.
            else if (SmpTerrain.custom(src, x, z)) column = SmpTerrain.column(src, x, z);
            var look = look(src.islandBiome(x, z));
            int slope = sky ? 0 : Math.max(Math.abs(heights[j * (N + 1) + i + 1] - y), Math.abs(heights[(j + 1) * (N + 1) + i] - y));
            int color = column != null && column.top() >= 62 && !column.surface().defaultBlockState().isAir() && !column.surface().defaultBlockState().is(BlockTags.DIRT) ? color(column.surface().defaultBlockState())
                    : look.snow || y > 210 ? 0xE9F0F2 : slope > 7 ? 0x84847F : !sky && y < 66 ? 0xD8CB97 : look.bare >= 0 ? look.bare : look.grass;
            out.top[k] = level(y);
            out.base[k] = level(under);
            out.ground[k] = pack(shade(color, .93 + .12 * hash(x, z)));
            // Arvore solta num campo e palpite: vira so um tom no chao. Copa em relevo apenas onde o bioma e mata fechada.
            boolean rock = column != null && !column.surface().defaultBlockState().is(BlockTags.DIRT) && !sky;
            if (look.cover < .5 || rock) {
                if (!rock && slope <= 7 && y >= 66 && look.bare < 0) out.ground[k] = pack(shade(mix(color, look.leaves, look.cover * .5), .93 + .12 * hash(x, z)));
                continue;
            }
            double clump = .5 + .5 * NaturalIslands.noise(71, x / 38., z / 38.);
            int gx = Math.floorDiv(x, 8), gz = Math.floorDiv(z, 8);
            if (slope <= 7 && y >= 65 && hash(gx * 13 + 7, gz * 17 - 3) < look.cover * (.55 + 1.1 * clump)) {
                out.crown[k] = level(y + look.tall / 2 + (int) (look.tall * (.45 * hash(gz, gx) + .15 * hash(z, x))));
                // A copa desce ate o chao: nunca uma caixa solta no ar.
                out.under[k] = level(y + 1);
                out.leaf[k] = pack(shade(look.snow ? mix(look.leaves, 0xE9F0F2, .45) : look.leaves, .92 + .22 * hash(x * 3, z)));
            }
        }
        buildings(level, g, random, island, out, ox, oz);
        return out;
    }

    private static double hash(int x, int z) { return (Mth.getSeed(x, 11, z) >>> 16 & 1023) / 1023.0; }

    /** Esculturas e predios previstos entram com a forma real, desenhados num chunk vazio que nunca toca o mundo. */
    private static void buildings(ServerLevel level, NaturalChunkGenerator g, net.minecraft.world.level.levelgen.RandomState random, NaturalIslands.Island island, Tile out, int ox, int oz) {
        var src = g.naturalBiomes();
        var def = src.chart().definition(island);
        if (def == null) return;
        var sculpt = SmpRemake.model(g, island, level, random);
        // Marco gigante chega em cubos (Voxels), que guardam o vao embaixo da copa e da barriga.
        if (sculpt != null && !LANDMARKS.containsKey(def.id())) for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) {
            var chunk = blank(level, new ChunkPos((ox >> 4) + a, (oz >> 4) + b));
            sculpt.draw(chunk);
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                int x = i * 4 + 2, z = j * 4 + 2, y = summit(chunk, x, z);
                if (y > BASE) raise(out, (b * 4 + j) * N + a * 4 + i, y, chunk.getBlockState(new BlockPos(chunk.getPos().getMinBlockX() + x, y, chunk.getPos().getMinBlockZ() + z)),
                        lower(chunk, x, y, z));
            }
        }
        boolean sky = src.chart().atlas.realm(ox) == SmpAtlas.SKY;
        java.util.List<SmpRoutes.Site> sites = sky
                ? g.skyHell.skyPlan(src, island, def).stream().map(SmpSkyHell.Placed::site).toList()
                : SmpOuterSeas.isOuterSurface(def) && SmpRemake.keepOuter(src, island)
                ? g.outerSeas.plan(g, island, def, level, random).stream().map(SmpOuterSeas.Placed::site).toList() : java.util.List.of();
        for (var site : sites) {
            var m = site.model();
            if (site.x() + m.width() < ox || site.x() - m.width() > ox + TILE || site.z() + m.length() < oz || site.z() - m.length() > oz + TILE) continue;
            // No ceu a peca pode passar da borda da ilha: a coluna vai so do piso ao telhado dela.
            int[] low = sky ? new int[N * N] : null, high = sky ? new int[N * N] : null;
            var roof = sky ? new BlockState[N * N] : null;
            for (var cell : m.cells()) {
                if (cell.state().isAir() || !cell.state().getFluidState().isEmpty()) continue;
                var at = site.at(cell);
                int u = Math.floorDiv(at.getX() - ox, 4), v = Math.floorDiv(at.getZ() - oz, 4);
                if (u < 0 || v < 0 || u >= N || v >= N || !cell.state().blocksMotion()) continue;
                int k = v * N + u, y = at.getY();
                if (sky) {
                    if (roof[k] == null || y > high[k]) { high[k] = y; roof[k] = cell.state(); }
                    low[k] = low[k] == 0 ? y : Math.min(low[k], y);
                } else raise(out, v * N + u, at.getY(), cell.state(), cell.state().getBlock() instanceof LeavesBlock ? at.getY() - 3 : BASE);
            }
            if (sky) for (int k = 0; k < N * N; k++) {
                if (roof[k] == null) continue;
                if (out.top[k] == 0) {
                    out.top[k] = level(high[k]);
                    out.base[k] = level(low[k]);
                    out.ground[k] = pack(tone(roof[k]));
                } else raise(out, k, high[k], roof[k], low[k]);
            }
        }
    }

    /** low acima do mar = ha vao embaixo: entra como copa, com o lado de baixo aberto. */
    private static void raise(Tile out, int k, int y, BlockState state, int low) {
        int h = level(y) & 255;
        if (low > BASE + lift(out.top[k])) {
            if ((out.crown[k] & 255) < h) {
                int under = level(low) & 255, was = (out.crown[k] & 255) + 1 < under ? 255 : out.under[k] & 255;
                out.crown[k] = (byte) h;
                out.under[k] = (byte) Math.min(under, was);
                out.leaf[k] = pack(tone(state));
            }
        } else if ((out.top[k] & 255) < h) {
            out.top[k] = (byte) h;
            out.ground[k] = pack(tone(state));
            if ((out.crown[k] & 255) <= h) out.crown[k] = 0;
        }
    }

    /** Folha e grama do mapa do jogo sao um verde puro que nao existe no mundo: aqui viram o tom que a pessoa ve. */
    private static int tone(BlockState state) {
        var map = state.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return map == net.minecraft.world.level.material.MapColor.PLANT ? 0x46702F : map == net.minecraft.world.level.material.MapColor.GRASS ? 0x62803A : color(state);
    }

    private static ProtoChunk blank(ServerLevel level, ChunkPos cp) {
        return new ProtoChunk(cp, UpgradeData.EMPTY, level, level.registryAccess().registryOrThrow(Registries.BIOME), null);
    }

    private static int summit(ProtoChunk chunk, int x, int z) {
        for (int s = chunk.getSectionsCount() - 1; s >= 0; s--) {
            var section = chunk.getSection(s);
            if (section.hasOnlyAir()) continue;
            int bottom = chunk.getSectionYFromSectionIndex(s) << 4;
            for (int y = 15; y >= 0; y--) if (section.getBlockState(x, y, z).blocksMotion()) return bottom + y;
        }
        return -64;
    }

    /** Onde termina o corpo macico sob o topo, para a barriga do elefante e a copa da arvore nao virarem parede. */
    private static int lower(ProtoChunk chunk, int x, int y, int z) {
        var pos = new BlockPos(chunk.getPos().getMinBlockX() + x, y, chunk.getPos().getMinBlockZ() + z);
        for (int d = 1; y - d > BASE; d++) if (!chunk.getBlockState(pos.below(d)).blocksMotion()) return y - d + 1;
        return BASE;
    }

    private static Voxels carve(ServerLevel level, NaturalChunkGenerator g, NaturalIslands.Island island, String id, Landmark mark) {
        long t0 = System.nanoTime();
        int s = mark.cell, n = 2 * mark.radius / s, h = (478 - BASE) / s, ox = island.x() - n * s / 2, oz = island.z() - n * s / 2;
        var random = level.getChunkSource().randomState();
        var count = new short[n * n * h];
        // Soma das cores de cada cubo: a media vale mais que o ultimo bloco, que enchia o elefante de manchas.
        var red = new int[n * n * h];
        var green = new int[n * n * h];
        var blue = new int[n * n * h];
        var sculpt = SmpRemake.model(g, island, level, random);
        if (sculpt != null) for (int cx = ox >> 4; cx <= ox + n * s >> 4; cx++) for (int cz = oz >> 4; cz <= oz + n * s >> 4; cz++) {
            var chunk = blank(level, new ChunkPos(cx, cz));
            sculpt.draw(chunk);
            for (int si = 0; si < chunk.getSectionsCount(); si++) {
                var section = chunk.getSection(si);
                if (section.hasOnlyAir()) continue;
                int y0 = chunk.getSectionYFromSectionIndex(si) << 4;
                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = 0; y < 16; y++) {
                    int u = Math.floorDiv(cx * 16 + x - ox, s), v = Math.floorDiv(cz * 16 + z - oz, s), w = Math.floorDiv(y0 + y - BASE, s);
                    if (u < 0 || v < 0 || w < 0 || u >= n || v >= n || w >= h) continue;
                    var state = section.getBlockState(x, y, z);
                    if (!state.blocksMotion()) continue;
                    int k = (w * n + v) * n + u;
                    count[k]++;
                    int c = tone(state);
                    red[k] += c >> 16 & 255;
                    green[k] += c >> 8 & 255;
                    blue[k] += c & 255;
                }
            }
        }
        int need = Math.max(4, s * s / 2);
        var colors = new it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap();
        var cells = new byte[n * n * h];
        for (int k = 0; k < cells.length; k++) if (count[k] >= need)
            cells[k] = (byte) index(colors, shade(red[k] / count[k] << 16 | green[k] / count[k] << 8 | blue[k] / count[k], 1.12) & 0xF0F0F0 | 0x080808, 200);
        int solid = colors.size();
        var soil = new it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap();
        for (int v = 0; v < n; v++) for (int u = 0; u < n; u++) {
            int x = ox + u * s + s / 2, z = oz + v * s + s / 2;
            double edge = Math.hypot(x - island.x(), z - island.z()) / mark.radius;
            if (edge > 1 || island.interior(x, z) < 2) continue;
            int y = top(level, g, random, x, z);
            // O chao desce suave ate o mar na borda do recorte, para o marco nunca flutuar no horizonte.
            y = (int) (BASE + (y - BASE) * Math.min(1, (1 - edge) * 5));
            if (y < 64) continue;
            var look = look(g.naturalBiomes().islandBiome(x, z));
            int color = look.snow || y > 210 ? 0xE9F0F2 : id.equals("ilha_do_vulcao") ? (hash(u >> 2, v >> 2) > .5 ? 0x3E3A3C : 0x4A4446) : y > 120 ? 0x84847F : look.bare >= 0 ? look.bare : mix(look.grass, look.leaves, look.cover);
            for (int w = 0; w <= Math.min(h - 1, (y - BASE) / s); w++) {
                int k = (w * n + v) * n + u;
                if (cells[k] == 0) cells[k] = (byte) (solid + index(soil, shade(color, .94 + .1 * hash(u >> 2, v >> 2)), 55));
            }
        }
        var zip = new Deflater(9);
        zip.setInput(cells);
        zip.finish();
        var buffer = new java.io.ByteArrayOutputStream();
        var part = new byte[16384];
        while (!zip.finished()) buffer.write(part, 0, zip.deflate(part));
        zip.end();
        LogUtils.getLogger().info("SMP LOD marco {} {}x{}x{} {} KB em {} ms", id, n, h, n, buffer.size() / 1024, (System.nanoTime() - t0) / 1_000_000);
        return new Voxels(id, ox, oz, mark.range, s, n, h, n, solid, java.util.stream.IntStream.concat(colors.keySet().intStream(), soil.keySet().intStream()).toArray(), buffer.size() > 890_000 ? new byte[0] : buffer.toByteArray());
    }

    private static int index(it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap colors, int rgb, int limit) {
        rgb &= 0xF8F8F8;
        if (!colors.containsKey(rgb)) {
            if (colors.size() >= limit) {
                int best = 0, near = Integer.MAX_VALUE;
                for (int c : colors.keySet()) {
                    int d = Math.abs((c >> 16) - (rgb >> 16)) + Math.abs((c >> 8 & 255) - (rgb >> 8 & 255)) + Math.abs((c & 255) - (rgb & 255));
                    if (d < near) { near = d; best = c; }
                }
                return colors.get(best);
            }
            colors.put(rgb, colors.size() + 1);
        }
        return colors.get(rgb);
    }
}
