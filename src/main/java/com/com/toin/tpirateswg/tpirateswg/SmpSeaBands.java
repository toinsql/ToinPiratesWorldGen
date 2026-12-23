package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * Um mar para cada lugar no Sable Seas: Salmoura normal, Larimar e Heliotropio agitados, polos gigantes, e o clima local por cima.
 * O Sable Seas ja sabe usar um perfil de onda por coluna de 4 blocos; aqui cada coluna recebe a altura exata do lugar, em passos
 * tao pequenos que a agua nunca faz degrau. O desenho das ondas so muda dentro dos cinturoes calmos entre os mares.
 */
public final class SmpSeaBands {
    private static final int STEPS = 40;
    private static final Map<Long, Object> BANDS = new ConcurrentHashMap<>();
    private static boolean broken, ready;
    private static Field server, client, biomes, published, bandWaves, serverThread, dedicated;
    private static Constructor<?> band;
    private static Class<?> bandType;
    private static Method octaves, withHeight, withSpeed, withAngle, withDistance;
    private static Object sailing;
    private static final long[] SHAPE = new long[2];

    private SmpSeaBands() {}

    private static void bind() throws ReflectiveOperationException {
        var sea = Class.forName("com.toin.piratesableseas.ocean.RegionalSea");
        String pack = "com.toin.piratesableseas.ocean.";
        var loader = sea.getClassLoader();
        var state = Class.forName(pack + "RegionalSea$State", true, loader);
        bandType = Class.forName(pack + "RegionalSea$Band", true, loader);
        var config = Class.forName(pack + "OceanConfig", true, loader);
        server = open(sea.getDeclaredField("SERVER"));
        client = open(sea.getDeclaredField("CLIENT"));
        serverThread = open(sea.getDeclaredField("serverThread"));
        dedicated = open(sea.getDeclaredField("dedicated"));
        biomes = open(state.getDeclaredField("biomes"));
        published = open(state.getDeclaredField("published"));
        bandWaves = open(bandType.getDeclaredField("waves"));
        band = bandType.getDeclaredConstructor(config);
        band.setAccessible(true);
        octaves = Class.forName(pack + "GerstnerOcean", true, loader).getMethod("generateOctavesFromConfig", config, double.class);
        withHeight = config.getMethod("withHeightScale", double.class);
        withSpeed = config.getMethod("withWindSpeed", double.class);
        withAngle = config.getMethod("withWindAngle", double.class);
        withDistance = config.getMethod("withDistance", double.class);
        sailing = config.getField("SAILING").get(null);
        ready = true;
    }

    private static Field open(Field f) { f.setAccessible(true); return f; }

    /** Chamado no lugar da escolha global de clima do Sable Seas. Falso deixa o mod seguir como sempre. */
    public static boolean tick(Level level) {
        if (broken || !SmpClimate.rules(level)) return false;
        try {
            if (!ready) bind();
            boolean remote = level.isClientSide;
            if (!remote) {
                serverThread.set(null, Thread.currentThread());
                dedicated.setBoolean(null, level.getServer().isDedicatedServer());
            }
            var state = (remote ? client : server).get(null);
            @SuppressWarnings("unchecked") var known = (Long2ObjectOpenHashMap<String[]>) biomes.get(state);
            long now = level.getGameTime();
            int side = remote ? 1 : 0;
            @SuppressWarnings("unchecked") var before = (Long2ObjectOpenHashMap<Object[]>) published.get(state);
            // Uma vez por segundo basta para a altura; chunk novo entra no tique seguinte.
            boolean slow = now % 20 == 0 || SHAPE[side] == 0;
            long shape;
            synchronized (state) { shape = known.size() * 31L + 1; }
            if (!slow && shape == SHAPE[side]) return true;
            SHAPE[side] = shape;
            long[] keys;
            synchronized (state) { keys = known.keySet().toLongArray(); }
            var table = new Long2ObjectOpenHashMap<Object[]>(keys.length);
            var clima = SmpClimate.of(level);
            // O dia que vale e o do mundo: o relogio doido dos polos e so vista.
            long day = level.isClientSide ? SmpClimateClient.day() : level.getDayTime();
            boolean same = before != null && before.size() == keys.length;
            var corner = new Long2ObjectOpenHashMap<double[]>();
            for (long key : keys) {
                int cx = ChunkPos.getX(key), cz = ChunkPos.getZ(key);
                double x = cx * 16, z = cz * 16;
                if (Math.abs(x) > 47000) continue;
                var c = new double[4][];
                for (int k = 0; k < 4; k++) {
                    int qx = cx + (k & 1), qz = cz + (k >> 1);
                    c[k] = corner.computeIfAbsent(ChunkPos.asLong(qx, qz), q -> new double[]{clima.swell(qx * 16, qz * 16, now, day),
                            clima.wind(qx * 16, qz * 16, now, day), clima.angle(qx * 16, qz * 16, now)});
                }
                int sea3 = Math.abs(z + 8) < clima.rules.barrier() ? 0 : Math.abs(z + 8) < clima.rules.polar() ? 1 : 2;
                var row = (Object[]) Array.newInstance(bandType, 16);
                for (int i = 0; i < 16; i++) {
                    double u = ((i & 3) + .5) / 4, v = ((i >> 2) + .5) / 4;
                    double h = Mth.lerp2(u, v, c[0][0], c[1][0], c[2][0], c[3][0]);
                    row[i] = band(sea3, (int) Math.round(h * STEPS), (int) Math.round(c[0][1]), (int) Math.round(c[0][2] / 4));
                }
                if (same) {
                    var old = before.get(key);
                    for (int i = 0; old != null && i < 16 && same; i++) same = old[i] == row[i];
                    if (old == null) same = false;
                }
                table.put(key, row);
            }
            // A tabela so troca quando algo mudou: cada troca custa ao Sable Seas o cache das ondas.
            if (!same) published.set(state, table.isEmpty() ? null : table);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            LogUtils.getLogger().warn("SMP: Sable Seas mudou por dentro, os mares voltam ao padrao dele", e);
            return false;
        }
    }

    private static final double[] DISTANCE = {2, 2.7, 4.2};

    /** O perfil de um mar numa altura, com o vento do momento para as velas e o som. */
    private static Object band(int sea, int height, int wind, int angle) throws ReflectiveOperationException {
        long key = (long) sea << 48 | (long) height << 24 | (long) wind << 12 | angle & 0xFFF;
        var known = BANDS.get(key);
        if (known != null) return known;
        if (BANDS.size() > 6000) BANDS.clear();
        // SAILING ja vale 2 de altura; os polos chegam perto do teto do mod.
        double h = Math.min(5, 2.0 * height / STEPS);
        var shape = withHeight.invoke(withDistance.invoke(sailing, DISTANCE[sea]), h);
        var full = withAngle.invoke(withSpeed.invoke(shape, (double) Math.clamp(wind, 1, 50)), angle * 4.0);
        var out = band.newInstance(full);
        bandWaves.set(out, octaves.invoke(null, shape, 1.0));
        BANDS.put(key, out);
        return out;
    }
}
