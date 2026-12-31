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

    /** Por celula de 4 blocos: topo, copa, lado de baixo da copa, base (0 = ate o mar) e do que sao feitos o chao e a copa. */
    record Tile(int x, int z, byte[] top, byte[] crown, byte[] under, byte[] base, SmpPaint[] ground, SmpPaint[] leaf) implements CustomPacketPayload {
        static final Type<Tile> TYPE = key("lod_tile");
        static final StreamCodec<FriendlyByteBuf, Tile> CODEC = StreamCodec.of(Tile::write, Tile::read);
        Tile(int x, int z) { this(x, z, new byte[N * N], new byte[N * N], new byte[N * N], new byte[N * N], new SmpPaint[N * N], new SmpPaint[N * N]); }
        @Override public Type<Tile> type() { return TYPE; }

        private static void write(FriendlyByteBuf b, Tile t) {
            b.writeVarInt(t.x); b.writeVarInt(t.z);
            b.writeBytes(t.top); b.writeBytes(t.crown); b.writeBytes(t.under); b.writeBytes(t.base);
            var known = new LinkedHashMap<SmpPaint, Integer>();
            var index = new int[2 * N * N];
            for (int k = 0; k < index.length; k++) {
                var paint = k < N * N ? t.ground[k] : t.leaf[k - N * N];
                index[k] = paint == null ? 0 : known.computeIfAbsent(paint, q -> known.size() + 1);
            }
            SmpPaint.write(b, java.util.List.copyOf(known.keySet()));
            for (int k : index) b.writeVarInt(k);
        }

        private static Tile read(FriendlyByteBuf b) {
            var t = new Tile(b.readVarInt(), b.readVarInt());
            b.readBytes(t.top); b.readBytes(t.crown); b.readBytes(t.under); b.readBytes(t.base);
            var known = SmpPaint.readAll(b);
            for (int k = 0; k < 2 * N * N; k++) {
                int i = b.readVarInt();
                if (i > 0) (k < N * N ? t.ground : t.leaf)[k % (N * N)] = known.get(i - 1);
            }
            return t;
        }

        boolean empty() {
            for (int i = 0; i < N * N; i++) if (top[i] != 0 || crown[i] != 0) return false;
            return true;
        }
    }

    /** Marco em cubos grandes, comprimido. Zero e vazio; os outros indices apontam para a paleta: ate solid e a escultura, dali em diante o chao. */
    record Voxels(String id, int x, int z, int range, int cell, int w, int h, int l, int solid, java.util.List<SmpPaint> palette, byte[] packed) implements CustomPacketPayload {
        static final Type<Voxels> TYPE = key("lod_marco");
        static final StreamCodec<FriendlyByteBuf, Voxels> CODEC = StreamCodec.of((b, p) -> {
            b.writeUtf(p.id); b.writeVarInt(p.x); b.writeVarInt(p.z); b.writeVarInt(p.range); b.writeVarInt(p.cell);
            b.writeVarInt(p.w); b.writeVarInt(p.h); b.writeVarInt(p.l); b.writeVarInt(p.solid); SmpPaint.write(b, p.palette); b.writeByteArray(p.packed);
        }, b -> new Voxels(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                SmpPaint.readAll(b), b.readByteArray(900_000)));
        @Override public Type<Voxels> type() { return TYPE; }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> key(String id) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id));
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("2").optional();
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
    /** Pedacos prontos servem a todos os jogadores. 2048 pedacos cabem em ~10 MB. */
    private static final Map<Long, Tile> TILES = java.util.Collections.synchronizedMap(new LinkedHashMap<>(256, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, Tile> e) { return size() > 2048; }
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
        SmpSwatch.clear();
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
        // O cliente joga o pedaco fora a 520 blocos (SmpLodClient). Aqui tem de esquecer antes, contando os 24 de folga entre um plano e outro,
        // senao quem se afasta e volta encontra a ilha com um buraco.
        v.sent.removeIf((long k) -> Math.hypot((ChunkPos.getX(k) + .5) * TILE - p.getX(), (ChunkPos.getZ(k) + .5) * TILE - p.getZ()) > reach + 40);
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

    static int shade(int rgb, double k) {
        return Math.min(255, (int) ((rgb >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((rgb >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((rgb & 255) * k));
    }

    /** Um byte por altura: exata ate 160 acima do mar, de 3 em 3 dali ate o teto do mundo. */
    static byte level(int y) { return (byte) Math.clamp(y - BASE <= 160 ? y - BASE : 160 + (y - BASE - 160) / 3, 0, 255); }

    static int lift(byte v) { return (v & 255) <= 160 ? v & 255 : 160 + ((v & 255) - 160) * 3; }

    /** So quando o bioma nao deixa amostrar (SmpSwatch): palpite pelo nome, com chao, copa e quanto dele e mata. */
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
        var painter = new Painter(level, g, random, tx, tz, sky);
        var statue = moon ? null : statue(level, g, random, island, ox, oz);
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            int x = ox + i * step + 2, z = oz + j * step + 2, k = j * N + i, y = heights[j * (N + 1) + i], under = 0;
            if (moon) {
                double r = SmpMoon.radius(island), d = Math.hypot(x - island.x(), z - island.z());
                if (d >= r) continue;
                int half = (int) Math.sqrt(r * r - d * d);
                out.top[k] = level(SmpMoon.CENTER_Y + half);
                out.base[k] = level(SmpMoon.CENTER_Y - half);
                out.ground[k] = SmpPaint.rgb(NaturalIslands.noise(island.salt(), x / 17., z / 17.) > .2 ? 0x8C8A86 : 0xC9C7C0);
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
            int slope = sky ? 0 : Math.max(Math.abs(heights[j * (N + 1) + i + 1] - y), Math.abs(heights[(j + 1) * (N + 1) + i] - y));
            out.top[k] = level(y);
            out.base[k] = level(under);
            boolean roofed = statue != null && summit(statue[j / 4 * 4 + i / 4], (i & 3) * 4 + 2, (j & 3) * 4 + 2) > BASE;
            if (!painter.paint(out, k, i, j, x, y, z, slope, column, roofed)) guess(out, k, src.islandBiome(x, z), x, y, z, slope, column, sky);
        }
        buildings(level, g, random, island, out, ox, oz, statue);
        return out;
    }

    /** Veste as celulas de um pedaco com o que o gerador poria ali: solo, flores, arvores, neve e barranco. */
    private static final class Painter {
        final ServerLevel level;
        final NaturalChunkGenerator g;
        final net.minecraft.world.level.levelgen.RandomState random;
        final int tx, tz;
        final boolean sky;
        final SmpRemake.Rework remade;
        final NaturalIslands.Island island;
        final int passes;
        final boolean[] open = new boolean[16];

        Painter(ServerLevel level, NaturalChunkGenerator g, net.minecraft.world.level.levelgen.RandomState random, int tx, int tz, boolean sky) {
            this.level = level; this.g = g; this.random = random; this.tx = tx; this.tz = tz; this.sky = sky;
            island = g.naturalBiomes().layout().cellAt(tx * TILE + TILE / 2, tz * TILE + TILE / 2);
            remade = SmpRemake.of(g.naturalBiomes(), island);
            passes = 1 + (remade == null ? 0 : Math.clamp(remade.vegetation, 0, 4));
            if (remade != null && remade.bare != null) for (int i = 0; i < 16; i++) open[i] = SmpRemake.open(g.naturalBiomes(), new ChunkPos(tx * 4 + (i & 3), tz * 4 + (i >> 2)));
        }

        /** {@code roofed}: ha escultura por cima. O gerador pousa as plantas no alto dela, e embaixo fica so o solo. */
        SmpSwatch swatch(net.minecraft.core.Holder<Biome> biome, BlockState skin, boolean shore, boolean roofed, int y) {
            return SmpSwatch.of(level, g, random, biome, skin, shore, roofed ? 0 : passes, island, tx, tz, y, sky);
        }

        /** Falso = o bioma nao deixou amostrar. */
        boolean paint(Tile out, int k, int i, int j, int x, int y, int z, int slope, SmpTerrain.Column column, boolean roofed) {
            var biome = g.naturalBiomes().islandBiome(x, z);
            int id = SmpPaint.biome(level.registryAccess(), biome);
            BlockState skin = null;
            if (column != null && column.top() >= 62 && !column.surface().defaultBlockState().isAir()) skin = column.surface().defaultBlockState();
            else if (remade != null && remade.relief != null) skin = remade.skin.at(SmpRemake.site(island), x, y, z, y, slope / 4);
            boolean soil = skin == null || skin.is(BlockTags.DIRT) || skin.is(BlockTags.SAND);
            // Ilha esculpida em bloco proprio nao recebe a mata do bioma; as do ceu recebem.
            if (!soil || column != null && !sky) {
                out.ground[k] = SmpPaint.of(id, skin == null ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : skin);
                return true;
            }
            var patch = swatch(biome, skin, !sky && y < 66, roofed, y);
            if (patch == null) return false;
            int q = SmpSwatch.cell(tx, tz, i, j);
            boolean cold = biome.value().coldEnoughToSnow(new BlockPos(x, y + 1, z)), white = cold && !biome.value().coldEnoughToSnow(new BlockPos(x, 70, z));
            var snow = SmpPaint.of(id, net.minecraft.world.level.block.Blocks.SNOW.defaultBlockState());
            // Em cima da encosta tambem ha capim e flores; terra e pedra aparecem no lado, que o cliente pinta.
            out.ground[k] = white ? snow : patch.ground[q];
            if (patch.crown[q] == 0 || slope > 9 || open[(j / 4) * 4 + i / 4] || !sky && SmpLife.thinned(g, level, new BlockPos(x & ~7, y, z & ~7))) return true;
            out.crown[k] = SmpLod.level(y + patch.crown[q]);
            out.under[k] = SmpLod.level(y + patch.under[q]);
            out.leaf[k] = white ? snow : patch.leaf[q];
            return true;
        }

        /** Tom medio do lugar, para os cubos grandes de um marco. */
        SmpPaint mean(int x, int y, int z, boolean roofed) {
            var src = g.naturalBiomes();
            var biome = src.islandBiome(x, z);
            int id = SmpPaint.biome(level.registryAccess(), biome);
            BlockState skin = null;
            if (SmpTerrain.custom(src, x, z)) skin = SmpTerrain.column(src, x, z).surface().defaultBlockState();
            else if (remade != null && remade.relief != null) skin = remade.skin.at(SmpRemake.site(island), x, y, z, y, 1);
            if (skin != null && !skin.isAir() && (SmpTerrain.custom(src, x, z) || !skin.is(BlockTags.DIRT) && !skin.is(BlockTags.SAND))) return SmpPaint.of(id, skin);
            var patch = swatch(biome, skin, y < 66, roofed, y);
            return patch == null ? null : biome.value().coldEnoughToSnow(new BlockPos(x, y + 1, z)) ? SmpPaint.of(id, net.minecraft.world.level.block.Blocks.SNOW.defaultBlockState()) : patch.mean;
        }
    }

    private static void guess(Tile out, int k, net.minecraft.core.Holder<Biome> biome, int x, int y, int z, int slope, SmpTerrain.Column column, boolean sky) {
        var look = look(biome);
        int color = look.snow || y > 210 ? 0xE9F0F2 : slope > 7 ? 0x84847F : !sky && y < 66 ? 0xD8CB97 : look.bare >= 0 ? look.bare : look.grass;
        out.ground[k] = SmpPaint.rgb(color);
        // Arvore solta num campo e palpite: vira so um tom no chao. Copa em relevo apenas onde o bioma e mata fechada.
        if (look.cover < .5) {
            if (slope <= 7 && y >= 66 && look.bare < 0) out.ground[k] = SmpPaint.rgb(mix(color, look.leaves, look.cover * .5));
            return;
        }
        double clump = .5 + .5 * NaturalIslands.noise(71, x / 38., z / 38.);
        int gx = Math.floorDiv(x, 8), gz = Math.floorDiv(z, 8);
        if (slope > 7 || y < 65 || hash(gx * 13 + 7, gz * 17 - 3) >= look.cover * (.55 + 1.1 * clump)) return;
        out.crown[k] = level(y + look.tall / 2 + (int) (look.tall * (.45 * hash(gz, gx) + .15 * hash(z, x))));
        out.under[k] = level(y + 1);
        out.leaf[k] = SmpPaint.rgb(look.snow ? mix(look.leaves, 0xE9F0F2, .45) : look.leaves);
    }

    static double hash(int x, int z) { return (Mth.getSeed(x, 11, z) >>> 16 & 1023) / 1023.0; }

    /** A escultura da ilha nos 16 chunks do pedaco, ou nulo se nao ha. */
    private static ProtoChunk[] statue(ServerLevel level, NaturalChunkGenerator g, net.minecraft.world.level.levelgen.RandomState random, NaturalIslands.Island island, int ox, int oz) {
        if (g.naturalBiomes().chart().definition(island) == null) return null;
        var sculpt = SmpRemake.model(g, island, level, random);
        if (sculpt == null) return null;
        var out = new ProtoChunk[16];
        for (int i = 0; i < 16; i++) sculpt.draw(out[i] = blank(level, new ChunkPos((ox >> 4) + (i & 3), (oz >> 4) + (i >> 2))));
        return out;
    }

    /** Esculturas e predios previstos entram com a forma real, desenhados num chunk vazio que nunca toca o mundo. */
    private static void buildings(ServerLevel level, NaturalChunkGenerator g, net.minecraft.world.level.levelgen.RandomState random, NaturalIslands.Island island, Tile out, int ox, int oz, ProtoChunk[] statue) {
        var src = g.naturalBiomes();
        var def = src.chart().definition(island);
        if (def == null) return;
        int biome = SmpPaint.biome(level.registryAccess(), src.islandBiome(ox + TILE / 2, oz + TILE / 2));
        // Marco gigante chega em cubos (Voxels), que guardam o vao embaixo da copa e da barriga.
        if (statue != null && !LANDMARKS.containsKey(def.id())) for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) {
            var chunk = statue[b * 4 + a];
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                int x = i * 4 + 2, z = j * 4 + 2, y = summit(chunk, x, z);
                if (y > BASE) raise(out, biome, (b * 4 + j) * N + a * 4 + i, y, chunk.getBlockState(new BlockPos(chunk.getPos().getMinBlockX() + x, y, chunk.getPos().getMinBlockZ() + z)),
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
                } else raise(out, biome, v * N + u, at.getY(), cell.state(), cell.state().getBlock() instanceof LeavesBlock ? at.getY() - 3 : BASE);
            }
            if (sky) for (int k = 0; k < N * N; k++) {
                if (roof[k] == null) continue;
                if (out.top[k] == 0) {
                    out.top[k] = level(high[k]);
                    out.base[k] = level(low[k]);
                    out.ground[k] = SmpPaint.of(biome, roof[k]);
                } else raise(out, biome, k, high[k], roof[k], low[k]);
            }
        }
    }

    /** low acima do mar = ha vao embaixo: entra como copa, com o lado de baixo aberto. */
    private static void raise(Tile out, int biome, int k, int y, BlockState state, int low) {
        int h = level(y) & 255;
        if (low > BASE + lift(out.top[k])) {
            if ((out.crown[k] & 255) < h) {
                int under = level(low) & 255, was = (out.crown[k] & 255) + 1 < under ? 255 : out.under[k] & 255;
                out.crown[k] = (byte) h;
                out.under[k] = (byte) Math.min(under, was);
                out.leaf[k] = SmpPaint.of(biome, state);
            }
        } else if ((out.top[k] & 255) < h) {
            out.top[k] = (byte) h;
            out.ground[k] = SmpPaint.of(biome, state);
            if ((out.crown[k] & 255) <= h) out.crown[k] = 0;
        }
    }

    /** So agrupa os cubos de um marco por tom; a cor final sai dos blocos, no cliente. */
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
        // O bloco que mais aparece em cada cubo, por votacao: basta um candidato e um saldo.
        var most = new int[n * n * h];
        var votes = new short[n * n * h];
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
                    int block = net.minecraft.world.level.block.Block.getId(state);
                    if (votes[k] == 0) { most[k] = block; votes[k] = 1; }
                    else votes[k] += (short) (most[k] == block ? 1 : -1);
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
        int solid = colors.size(), biome = SmpPaint.biome(level.registryAccess(), g.naturalBiomes().islandBiome(island.x(), island.z()));
        var blends = java.util.stream.Stream.generate(SmpPaint.Blend::new).limit(solid).toList();
        for (int k = 0; k < cells.length; k++) if (cells[k] != 0) blends.get((cells[k] & 255) - 1).add(net.minecraft.world.level.block.Block.stateById(most[k]), 1);
        var palette = new java.util.ArrayList<SmpPaint>();
        for (var blend : blends) palette.add(blend.paint(biome));
        var soil = new LinkedHashMap<SmpPaint, Integer>();
        var painter = new Painter(level, g, random, Math.floorDiv(island.x(), TILE), Math.floorDiv(island.z(), TILE), false);
        for (int v = 0; v < n; v++) for (int u = 0; u < n; u++) {
            int x = ox + u * s + s / 2, z = oz + v * s + s / 2;
            double edge = Math.hypot(x - island.x(), z - island.z()) / mark.radius;
            if (edge > 1 || island.interior(x, z) < 2) continue;
            int y = top(level, g, random, x, z);
            // O chao desce suave ate o mar na borda do recorte, para o marco nunca flutuar no horizonte.
            y = (int) (BASE + (y - BASE) * Math.min(1, (1 - edge) * 5));
            if (y < 64) continue;
            boolean roofed = false;
            for (int w = (y - BASE) / s + 1; w < h && !roofed; w++) roofed = cells[(w * n + v) * n + u] != 0;
            var paint = painter.mean(x, y, z, roofed);
            if (paint == null) {
                var look = look(g.naturalBiomes().islandBiome(x, z));
                paint = SmpPaint.rgb(look.snow || y > 210 ? 0xE9F0F2 : y > 120 ? 0x84847F : look.bare >= 0 ? look.bare : mix(look.grass, look.leaves, look.cover));
            }
            if (!soil.containsKey(paint) && soil.size() < 55) soil.put(paint, soil.size() + 1);
            int tone = soil.getOrDefault(paint, 1);
            for (int w = 0; w <= Math.min(h - 1, (y - BASE) / s); w++) {
                int k = (w * n + v) * n + u;
                if (cells[k] == 0) cells[k] = (byte) (solid + tone);
            }
        }
        palette.addAll(soil.keySet());
        if (System.getenv("PIRATES_QA_SURVIVE") != null) for (var paint : soil.keySet()) LogUtils.getLogger().warn("SMP LOD chao de {}: {}", id, paint.biome() < 0 ? "palpite" : java.util.stream.IntStream.range(0, paint.parts()).mapToObj(i -> net.minecraft.world.level.block.Block.stateById(paint.mix()[2 * i]) + " x" + paint.mix()[2 * i + 1]).toList());
        var zip = new Deflater(9);
        zip.setInput(cells);
        zip.finish();
        var buffer = new java.io.ByteArrayOutputStream();
        var part = new byte[16384];
        while (!zip.finished()) buffer.write(part, 0, zip.deflate(part));
        zip.end();
        LogUtils.getLogger().info("SMP LOD marco {} {}x{}x{} {} KB em {} ms", id, n, h, n, buffer.size() / 1024, (System.nanoTime() - t0) / 1_000_000);
        return new Voxels(id, ox, oz, mark.range, s, n, h, n, solid, palette, buffer.size() > 890_000 ? new byte[0] : buffer.toByteArray());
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
