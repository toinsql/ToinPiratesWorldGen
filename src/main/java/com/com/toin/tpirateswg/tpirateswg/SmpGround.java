package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Altura do chao ja medida, guardada com o mundo. Escolher onde uma vila cabe exige medir dezenas de milhares de colunas; em Campos
 * isso levava quase dois minutos a cada vez que o servidor ligava. A conta e sempre a mesma, entao so e feita uma vez por mundo.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpGround {
    static final int NONE = Short.MIN_VALUE;
    private static final int LIMIT = 80_000, MAGIC = 0x46424752;
    private static final Map<RandomState, SmpGround> ALL = new WeakHashMap<>();

    private final ConcurrentHashMap<Long, short[]> chunks = new ConcurrentHashMap<>();
    private volatile boolean dirty;

    static SmpGround of(RandomState random) { synchronized (ALL) { return ALL.computeIfAbsent(random, r -> new SmpGround()); } }

    int get(int x, int z) {
        var c = chunks.get(ChunkPos.asLong(x >> 4, z >> 4));
        return c == null ? NONE : c[(z & 15) << 4 | x & 15];
    }

    void put(int x, int z, int h) {
        long key = ChunkPos.asLong(x >> 4, z >> 4);
        var c = chunks.get(key);
        if (c == null) {
            if (chunks.size() >= LIMIT) return;
            var fresh = new short[256];
            Arrays.fill(fresh, Short.MIN_VALUE);
            c = chunks.putIfAbsent(key, fresh);
            if (c == null) c = fresh;
        }
        c[(z & 15) << 4 | x & 15] = (short) h;
        dirty = true;
    }

    int size() { return chunks.size(); }

    // ---- Disco ---------------------------------------------------------------------------------------------------

    /** Qualquer mudanca de mod refaz as contas: um gerador diferente da outro chao. */
    private static String mark(ServerLevel level) {
        int mods = 0;
        for (var m : ModList.get().getMods()) mods += (m.getModId() + "@" + m.getVersion()).hashCode();
        long own = 0;
        try { own = Files.size(ModList.get().getModFileById(tpirateswg.MODID).getFile().getFilePath()); } catch (Exception ignored) {}
        return level.getSeed() + " " + mods + " " + own;
    }

    private static Path file(MinecraftServer server) { return server.getWorldPath(LevelResource.ROOT).resolve("tpirateswg_relevo.bin"); }

    private void read(Path file, String mark) {
        if (!Files.exists(file)) return;
        try (var in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file)), 1 << 16))) {
            if (in.readInt() != MAGIC || !in.readUTF().equals(mark)) return;
            int n = in.readInt();
            var raw = new byte[512];
            for (int i = 0; i < n && i < LIMIT; i++) {
                long key = in.readLong();
                in.readFully(raw);
                var c = new short[256];
                java.nio.ByteBuffer.wrap(raw).asShortBuffer().get(c);
                chunks.putIfAbsent(key, c);
            }
            com.mojang.logging.LogUtils.getLogger().info("[floodborn] relevo guardado: {} chunks", n);
        } catch (IOException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] relevo guardado ilegivel, sera refeito: {}", e.toString()); }
    }

    private synchronized void write(Path file, String mark) {
        if (!dirty) return;
        dirty = false;
        var next = file.resolveSibling(file.getFileName() + ".novo");
        try {
            try (var out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(next)) {{ def.setLevel(Deflater.BEST_SPEED); }}, 1 << 16))) {
                var all = Map.copyOf(chunks);
                out.writeInt(MAGIC);
                out.writeUTF(mark);
                out.writeInt(all.size());
                var raw = java.nio.ByteBuffer.allocate(512);
                for (var e : all.entrySet()) {
                    out.writeLong(e.getKey());
                    raw.asShortBuffer().put(e.getValue());
                    out.write(raw.array());
                }
            }
            Files.move(next, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) { dirty = true; com.mojang.logging.LogUtils.getLogger().warn("[floodborn] nao consegui guardar o relevo: {}", e.toString()); }
    }

    private static boolean ours(ServerLevel l) { return l.dimension() == net.minecraft.world.level.Level.OVERWORLD && l.getChunkSource().getGenerator() instanceof NaturalChunkGenerator; }

    @SubscribeEvent static void open(LevelEvent.Load e) {
        if (e.getLevel() instanceof ServerLevel l && ours(l)) of(l.getChunkSource().randomState()).read(file(l.getServer()), mark(l));
    }
    @SubscribeEvent static void save(LevelEvent.Save e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !ours(l)) return;
        var g = of(l.getChunkSource().randomState());
        if (!g.dirty) return;
        var file = file(l.getServer());
        var mark = mark(l);
        if (l.getServer().isRunning()) net.minecraft.Util.ioPool().execute(() -> g.write(file, mark)); else g.write(file, mark);
    }
    @SubscribeEvent static void stop(ServerStoppedEvent e) { synchronized (ALL) { ALL.clear(); } }
}
