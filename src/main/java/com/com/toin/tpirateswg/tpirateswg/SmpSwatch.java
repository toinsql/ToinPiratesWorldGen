package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.mixin.WorldgenMailboxAccessor;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ChunkTaskPriorityQueueSorter;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.FluidState;

/**
 * Canteiro de amostra de um bioma, do tamanho de um pedaco da vista ao longe (64 x 64). Num terreno plano de mentira, fora do mundo,
 * roda as mesmas regras de solo e a mesma vegetacao que o gerador usa. Assim a vista sabe quais flores, folhas e solos o jogador vai
 * encontrar, de qualquer mod, sem adivinhar pelo nome do bioma. Feito uma vez por bioma; nada aqui toca chunks, entidades ou salvos.
 */
final class SmpSwatch {
    private static final int N = SmpLod.N, SIDE = 6;
    /** Solo e planta por celula, altura da copa acima do chao (0 = nao ha copa) e do vao embaixo dela. */
    final SmpPaint[] ground = new SmpPaint[N * N], leaf = new SmpPaint[N * N];
    final int[] crown = new int[N * N], under = new int[N * N];
    SmpPaint mean;

    private record Key(Biome biome, BlockState skin, boolean shore, int kind, int passes) {}
    private static final Map<Key, Optional<SmpSwatch>> ALL = new ConcurrentHashMap<>();
    private static final Set<String> BROKEN = ConcurrentHashMap.newKeySet();

    private SmpSwatch() {}

    static void clear() { ALL.clear(); }

    /** Para o QA: quantas amostras e quanto a mais demorada levou, com a espera na fila. */
    static volatile long slowest, total;
    static String stats() { return ALL.size() + " amostras, " + total + " ms, pior " + slowest + " ms, falhas " + ALL.values().stream().filter(Optional::isEmpty).count() + " fora " + BROKEN; }

    /** Celula do canteiro para a celula (i, j) do pedaco: oito orientacoes, para o desenho nao se repetir lado a lado. */
    static int cell(int tx, int tz, int i, int j) {
        int o = (int) (net.minecraft.util.Mth.getSeed(tx, 5, tz) >>> 20) & 7, u = (o & 1) == 0 ? i : N - 1 - i, v = (o & 2) == 0 ? j : N - 1 - j;
        return (o & 4) == 0 ? v * N + u : u * N + v;
    }

    /**
     * So a thread do LOD chama. {@code skin} troca as regras de solo por um bloco fixo; {@code shore} e a faixa rente ao mar.
     * Nulo se o bioma nao deixou amostrar: a vista volta a estimativa antiga.
     */
    static SmpSwatch of(ServerLevel level, NaturalChunkGenerator g, RandomState random, Holder<Biome> biome, BlockState skin, boolean shore, int passes,
                        NaturalIslands.Island island, int tx, int tz, int height, boolean sky) {
        int kind = passes > 0 && SmpFlashIslands02.blossoms(island) ? island.biomeIndex() : 0;
        var key = new Key(biome.value(), skin, shore, kind, passes);
        var ready = ALL.get(key);
        if (ready != null) return ready.orElse(null);
        SmpSwatch made = null;
        long t0 = System.nanoTime();
        try {
            int ox = tx * SmpLod.TILE, oz = tz * SmpLod.TILE, h = shore ? 64 : Math.clamp(height, 67, 180);
            if (!sky && kind == 0) {
                // As regras de solo so valem acima do relevo previsto para o lugar. Em mar aberto nada fica acima do canteiro,
                // e na altura da praia ele nao pega a neve do alto dos morros.
                var sea = sea(g.naturalBiomes(), ox, oz);
                ox = sea[0];
                oz = sea[1];
                h = shore ? 64 : 72;
            }
            made = grow(level, g, random, biome, skin, passes, kind == 0 ? null : island, ox, oz, h);
            LogUtils.getLogger().info("SMP LOD amostra {} {} em {} ms", biome.unwrapKey().map(k -> k.location().toString()).orElse("?"), shore ? "praia" : "terra", (System.nanoTime() - t0) / 1_000_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Throwable e) {
            LogUtils.getLogger().warn("SMP LOD sem amostra de {}", biome.unwrapKey().map(k -> k.location().toString()).orElse("?"), e);
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;
        total += ms;
        slowest = Math.max(slowest, ms);
        ALL.put(key, Optional.ofNullable(made));
        return made;
    }

    private static int[] sea(NaturalBiomeSource src, int x, int z) {
        for (int r = 0; r < 60; r++) for (int k = 0; k < 8; k++) {
            int a = x + SmpLod.TILE * 2 * r * Integer.signum((int) Math.round(2 * Math.cos(k * Math.PI / 4))), b = z + SmpLod.TILE * 2 * r * Integer.signum((int) Math.round(2 * Math.sin(k * Math.PI / 4)));
            boolean open = true;
            for (int q = 0; q < 9 && open; q++) open = src.coastDistance(a - 16 + 48 * (q % 3), b - 16 + 48 * (q / 3)) < -60;
            if (open) return new int[]{a, b};
        }
        return new int[]{x, z};
    }

    private static SmpSwatch grow(ServerLevel level, NaturalChunkGenerator g, RandomState random, Holder<Biome> biome, BlockState skin, int passes,
                                  NaturalIslands.Island blossom, int ox, int oz, int h) throws Exception {
        var plot = new Plot(level, biome, (ox >> 4) - 1, (oz >> 4) - 1);
        for (var c : plot.chunks) plot.fill(c, skin, h);
        // A vegetacao dos mods nunca roda em duas linhas ao mesmo tempo: entra na fila da propria geracao, em bocados curtos.
        for (int row = 0; row < 2 * SIDE; row++) {
            int from = row % SIDE * SIDE;
            boolean soil = row < SIDE;
            queue(level, plot.chunks[from].getPos(), () -> {
                for (int i = from; i < from + SIDE; i++) {
                    var c = plot.chunks[i];
                    if (!soil) { plot.decorate(g, c, passes, blossom); continue; }
                    if (skin == null) plot.surface(g, random, c);
                    Heightmap.primeHeightmaps(c, EnumSet.allOf(Heightmap.Types.class));
                    c.setPersistedStatus(ChunkStatus.FEATURES);
                }
            });
        }
        return new SmpSwatch().read(plot, SmpPaint.biome(level.registryAccess(), biome), h);
    }

    private static void queue(ServerLevel level, ChunkPos at, Runnable job) throws Exception {
        var done = new CompletableFuture<Void>();
        ((WorldgenMailboxAccessor) level.getChunkSource().chunkMap).tpirateswg$worldgen().tell(ChunkTaskPriorityQueueSorter.message(() -> {
            if (done.isDone()) return;
            SmpChunkWait.enter();
            try { job.run(); done.complete(null); }
            catch (Throwable e) { done.completeExceptionally(e); }
            finally { SmpChunkWait.leave(); }
        }, at.toLong(), () -> 0)); // na frente da fila: sao milissegundos, uma vez por bioma, e a ilha inteira espera por eles
        try { done.get(40, TimeUnit.SECONDS); }
        finally { done.cancel(false); }
    }

    // ---------------------------------------------------------------- leitura

    private SmpSwatch read(Plot plot, int biome, int h) {
        var all = new SmpPaint.Blend();
        var pos = new BlockPos.MutableBlockPos();
        var tops = new int[16];
        var lows = new int[16];
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            var soil = new SmpPaint.Blend();
            var leaves = new SmpPaint.Blend();
            int k = j * N + i, high = 0, hollow = 0;
            for (int s = 0; s < 16; s++) {
                int x = plot.minX + 16 + i * 4 + (s & 3), z = plot.minZ + 16 + j * 4 + (s >> 2);
                var chunk = plot.getChunk(x >> 4, z >> 4);
                int y = Math.max(h, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z));
                if (y > h + 1) {
                    tops[high++] = y - h;
                    leaves.add(chunk.getBlockState(pos.set(x, y, z)), 8);
                    int b = y;
                    while (b > h + 1 && chunk.getBlockState(pos.set(x, b - 1, z)).blocksMotion()) b--;
                    if (b > h + 1) lows[hollow++] = b - h;
                }
                int low = h + 1;
                while (low > h - 12 && !chunk.getBlockState(pos.set(x, low, z)).blocksMotion() && chunk.getBlockState(pos).getFluidState().isEmpty()) low--;
                var over = chunk.getBlockState(pos.set(x, low + 1, z));
                int plant = low > h ? 0 : cover(over);
                soil.add(over, plant);
                soil.add(chunk.getBlockState(pos.set(x, low, z)), 8 - plant);
            }
            if (high >= 8) {
                Arrays.sort(tops, 0, high);
                crown[k] = tops[high * 2 / 3];
                Arrays.sort(lows, 0, hollow);
                under[k] = hollow * 2 < high ? 1 : Math.min(lows[hollow / 3], crown[k]);
                leaf[k] = leaves.paint(biome);
                all.add(leaves);
            } else {
                // Arvore fina ou arbusto solto: vira tom no chao, na proporcao em que o cobre.
                soil.add(leaves);
                all.add(soil);
            }
            ground[k] = soil.paint(biome);
        }
        mean = all.paint(biome);
        return this;
    }

    /** Quanto da celula a planta esconde, em oitavos. Do convés a pessoa olha de lado, e a flor esconde mais do que vista de cima. */
    static final int HERB = 4;
    static int cover(BlockState plant) {
        if (plant.isAir() || !plant.getFluidState().isEmpty() || plant.blocksMotion()) return 0;
        var shape = plant.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return Block.isFaceFull(shape, net.minecraft.core.Direction.DOWN) ? 8 : HERB;
    }

    // ---------------------------------------------------------------- terreno de mentira

    private static final class Holding extends GenerationChunkHolder {
        final ChunkAccess chunk;
        Holding(ChunkAccess chunk) { super(chunk.getPos()); this.chunk = chunk; }
        @Override public ChunkAccess getChunkIfPresentUnchecked(ChunkStatus status) { return chunk; }
        @Override public ChunkAccess getChunkIfPresent(ChunkStatus status) { return chunk; }
        @Override public ChunkAccess getLatestChunk() { return chunk; }
        @Override public int getTicketLevel() { return 33; }
        @Override public int getQueueLevel() { return 33; }
    }

    /** Regiao de geracao com 6 x 6 chunks soltos. Tudo o que a vegetacao escreve fica neles e some com eles. */
    static final class Plot extends WorldGenRegion {
        final ProtoChunk[] chunks;
        final int minX, minZ;
        private final int cx, cz;
        private final Holder<Biome> biome;
        private ChunkPos center;

        Plot(ServerLevel level, Holder<Biome> biome, int cx, int cz) { this(level, biome, cx, cz, blank(level, cx, cz)); }

        private Plot(ServerLevel level, Holder<Biome> biome, int cx, int cz, ProtoChunk[] chunks) {
            super(level, StaticCache2D.create(cx + SIDE / 2, cz + SIDE / 2, SIDE + 10, (x, z) -> new Holding(chunks[slot(x, z, cx, cz)])),
                    ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FEATURES), chunks[SIDE * SIDE / 2 + SIDE / 2]);
            this.chunks = chunks;
            this.biome = biome;
            this.cx = cx;
            this.cz = cz;
            minX = cx << 4;
            minZ = cz << 4;
            center = chunks[0].getPos();
        }

        private static ProtoChunk[] blank(ServerLevel level, int cx, int cz) {
            var out = new ProtoChunk[SIDE * SIDE];
            var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
            for (int i = 0; i < out.length; i++) out[i] = new ProtoChunk(new ChunkPos(cx + i % SIDE, cz + i / SIDE), UpgradeData.EMPTY, level, biomes, null);
            return out;
        }

        /** Quem procura alem da borda encontra o chunk da beirada: o terreno continua plano. */
        private static int slot(int x, int z, int cx, int cz) { return Math.clamp(z - cz, 0, SIDE - 1) * SIDE + Math.clamp(x - cx, 0, SIDE - 1); }

        void fill(ProtoChunk c, BlockState skin, int h) {
            var stone = Blocks.STONE.defaultBlockState();
            var under = skin == null ? stone : skin.is(Blocks.GRASS_BLOCK) ? Blocks.DIRT.defaultBlockState() : skin;
            for (int y = h - 20; y <= h; y++) {
                var section = c.getSection(c.getSectionIndex(y));
                var state = skin != null && y == h ? skin : y > h - 4 ? under : stone;
                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) section.setBlockState(x, y & 15, z, state, false);
            }
            c.fillBiomesFromNoise((x, y, z, s) -> biome, net.minecraft.world.level.biome.Climate.empty());
            Heightmap.primeHeightmaps(c, EnumSet.allOf(Heightmap.Types.class));
        }

        void surface(NaturalChunkGenerator g, RandomState random, ProtoChunk c) {
            center = c.getPos();
            g.buildSurface(c, new WorldGenerationContext(g, this), random, getLevel().structureManager().forWorldGenRegion(this), getBiomeManager(),
                    registryAccess().registryOrThrow(Registries.BIOME), Blender.empty());
            ((com.com.toin.tpirateswg.tpirateswg.mixin.SpentNoiseMixin) (Object) c).tpirateswg$noise(null);
        }

        private static final GenerationStep.Decoration[] STEPS = {GenerationStep.Decoration.RAW_GENERATION, GenerationStep.Decoration.LOCAL_MODIFICATIONS,
                GenerationStep.Decoration.VEGETAL_DECORATION, GenerationStep.Decoration.TOP_LAYER_MODIFICATION};

        void decorate(NaturalChunkGenerator g, ProtoChunk c, int passes, NaturalIslands.Island blossom) {
            center = c.getPos();
            var steps = g.features(biome);
            var origin = new BlockPos(center.getMinBlockX(), getMinBuildHeight(), center.getMinBlockZ());
            var dice = new WorldgenRandom(new XoroshiroRandomSource(getSeed()));
            for (var step : STEPS) {
                int s = step.ordinal();
                if (passes == 0 && step != GenerationStep.Decoration.TOP_LAYER_MODIFICATION || s >= steps.size()) continue;
                for (int pass = 0; pass < (step == GenerationStep.Decoration.VEGETAL_DECORATION ? passes : 1); pass++) {
                    long seed = dice.setDecorationSeed(getSeed() + 31L * pass, origin.getX(), origin.getZ());
                    int index = 0;
                    for (var f : steps.get(s)) {
                        dice.setFeatureSeed(seed, index++, s);
                        place(g, f, dice, origin);
                    }
                }
            }
            if (blossom != null) try { SmpFlashIslands02.trees(this, g, blossom, c, (x, z) -> true); }
            catch (RuntimeException | LinkageError e) { LogUtils.getLogger().warn("SMP LOD sem as arvores da ilha", e); }
        }

        private void place(NaturalChunkGenerator g, Holder<PlacedFeature> f, WorldgenRandom dice, BlockPos origin) {
            String id = f.unwrapKey().map(k -> k.location().toString()).orElse("?");
            if (BROKEN.contains(id)) return;
            try { f.value().placeWithBiomeCheck(this, g, dice, origin); }
            catch (RuntimeException | LinkageError | StackOverflowError e) {
                if (BROKEN.add(id)) LogUtils.getLogger().info("SMP LOD deixa {} fora da amostra: {}", id, e.toString());
            }
        }

        @Override public ChunkPos getCenter() { return center == null ? super.getCenter() : center; }
        @Override public boolean isOldChunkAround(ChunkPos pos, int radius) { return false; }
        @Override public ChunkAccess getChunk(int x, int z) { return chunks[slot(x, z, cx, cz)]; }
        @Override public ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean require) { return getChunk(x, z); }
        @Override public boolean hasChunk(int x, int z) { return true; }
        @Override public BlockState getBlockState(BlockPos p) { return getChunk(p.getX() >> 4, p.getZ() >> 4).getBlockState(p); }
        @Override public FluidState getFluidState(BlockPos p) { return getBlockState(p).getFluidState(); }
        @Override public Holder<Biome> getNoiseBiome(int x, int y, int z) { return biome; }
        @Override public Holder<Biome> getUncachedNoiseBiome(int x, int y, int z) { return biome; }
        @Override public Holder<Biome> getBiome(BlockPos p) { return biome; }
        @Override public boolean addFreshEntity(Entity e) { return false; }

        @Override public boolean ensureCanWrite(BlockPos p) {
            return p.getX() >= minX && p.getZ() >= minZ && p.getX() < minX + SIDE * 16 && p.getZ() < minZ + SIDE * 16 && !isOutsideBuildHeight(p);
        }

        /** Sem avisar o mundo: o aviso comum anotaria colmeias e camas de mentira no salvo. */
        @Override public boolean setBlock(BlockPos p, BlockState state, int flags, int depth) {
            if (!ensureCanWrite(p)) return false;
            var chunk = getChunk(p.getX() >> 4, p.getZ() >> 4);
            var old = chunk.setBlockState(p, state, false);
            if (state.hasBlockEntity()) {
                var tag = new net.minecraft.nbt.CompoundTag();
                tag.putInt("x", p.getX());
                tag.putInt("y", p.getY());
                tag.putInt("z", p.getZ());
                tag.putString("id", "DUMMY");
                chunk.setBlockEntityNbt(tag);
            } else if (old != null && old.hasBlockEntity()) chunk.removeBlockEntity(p);
            return true;
        }
    }
}
