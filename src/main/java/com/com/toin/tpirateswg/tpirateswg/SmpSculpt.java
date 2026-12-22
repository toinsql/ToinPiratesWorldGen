package com.com.toin.tpirateswg.tpirateswg;

import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntBinaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;

/**
 * Escultura procedural em 3D, recortada por chunk (remake de 22/12): volumes matemáticos (tubos, elipsoides) para o que é
 * gigante e células soltas para construções. Tudo é função da ilha e da semente; nada lê nem escreve fora do chunk ativo.
 */
final class SmpSculpt {
    /** depth: 0 na casca, 1 no eixo. along: 0 em A, 1 em B. Nulo pula o bloco. */
    interface Paint { BlockState at(int x, int y, int z, double depth, double along); }
    interface Cell { void build(SmpSculpt model, int x, int z, SplittableRandom rng); }
    record Mob(BlockPos pos, String type, String name, double health, double damage, double scale, String tag) {}
    private record Scatter(int spacing, int reach, long salt, Cell cell, ConcurrentHashMap<Long, SmpSculpt> done) {}

    private final class Prim {
        final double ax, ay, az, dx, dy, dz, len2, ra, rb, sx, sy, sz, rough, ribs;
        final int x0, x1, y0, y1, z0, z1;
        final Paint paint;
        final boolean airOnly;

        Prim(double ax, double ay, double az, double bx, double by, double bz, double ra, double rb,
             double sx, double sy, double sz, double rough, double ribs, boolean airOnly, Paint paint) {
            this.ax = ax; this.ay = ay; this.az = az;
            dx = bx - ax; dy = by - ay; dz = bz - az;
            len2 = dx * dx + dy * dy + dz * dz;
            this.ra = ra; this.rb = rb; this.sx = sx; this.sy = sy; this.sz = sz;
            this.rough = rough; this.ribs = ribs; this.paint = paint; this.airOnly = airOnly;
            double grow = 1 + rough + (ribs > 0 ? .08 : 0);
            double r = Math.max(ra, rb) * grow;
            x0 = Mth.floor(Math.min(ax, bx) - r * sx); x1 = Mth.ceil(Math.max(ax, bx) + r * sx);
            y0 = Mth.floor(Math.min(ay, by) - r * sy); y1 = Mth.ceil(Math.max(ay, by) + r * sy);
            z0 = Mth.floor(Math.min(az, bz) - r * sz); z1 = Mth.ceil(Math.max(az, bz) + r * sz);
        }

        void draw(ChunkAccess chunk, BlockPos.MutableBlockPos pos) {
            var cp = chunk.getPos();
            int u0 = Math.max(x0, cp.getMinBlockX()), u1 = Math.min(x1, cp.getMaxBlockX());
            int w0 = Math.max(z0, cp.getMinBlockZ()), w1 = Math.min(z1, cp.getMaxBlockZ());
            int v0 = Math.max(y0, chunk.getMinBuildHeight() + 1), v1 = Math.min(y1, chunk.getMaxBuildHeight() - 1);
            for (int x = u0; x <= u1; x++) for (int z = w0; z <= w1; z++) for (int y = v0; y <= v1; y++) {
                double px = x + .5 - ax, py = y + .5 - ay, pz = z + .5 - az;
                double t = len2 == 0 ? 0 : Math.clamp((px * dx + py * dy + pz * dz) / len2, 0, 1);
                double qx = (px - dx * t) / sx, qy = (py - dy * t) / sy, qz = (pz - dz * t) / sz;
                double r = ra + (rb - ra) * t;
                double d2 = qx * qx + qy * qy + qz * qz, big = r * (1 + rough + .08);
                if (d2 > big * big) continue;
                if (rough > 0) r *= 1 + rough * grain(salt, x, y, z, Math.max(3, Math.max(ra, rb) * .45));
                if (ribs > 0) r *= 1 + .075 * Math.cos(ribs * Math.atan2(qz, qx));
                double d = Math.sqrt(d2) / Math.max(.01, r);
                if (d > 1) continue;
                var state = paint.at(x, y, z, 1 - d, t);
                if (state == null) continue;
                pos.set(x, y, z);
                if (airOnly && !chunk.getBlockState(pos).canBeReplaced()) continue;
                chunk.setBlockState(pos, state, false);
            }
        }
    }

    private static final BlockState AIR_STATE = Blocks.AIR.defaultBlockState();
    final long salt;
    /** Altura final (já remodelada) do bloco sólido do topo. */
    final IntBinaryOperator ground;
    final List<Mob> mobs = new ArrayList<>();
    private final List<Prim> prims = new ArrayList<>();
    private final Long2ObjectOpenHashMap<List<Prim>> index = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<Int2ObjectLinkedOpenHashMap<BlockState>> cells = new Long2ObjectOpenHashMap<>();
    private final List<Scatter> scatters = new ArrayList<>();
    String loot = "minecraft:chests/buried_treasure";

    SmpSculpt(long salt, IntBinaryOperator ground) { this.salt = salt; this.ground = ground; }

    static double grain(long salt, int x, int y, int z, double scale) {
        return .5 * (NaturalIslands.noise(salt, x / scale + y / (scale * 1.7), z / scale)
                + NaturalIslands.noise(salt ^ 911L, y / scale - x / (scale * 2.3), z / scale + 5.3));
    }

    /** Hash estável por bloco, 0..99. */
    static int roll(int x, int y, int z) { return (int) Math.floorMod(Mth.getSeed(x, y, z) >> 17, 100L); }

    static BlockState st(String id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElse(fallback).defaultBlockState();
    }

    static Paint mix(Object... parts) {
        var states = new BlockState[parts.length / 2];
        var weight = new int[parts.length / 2];
        int sum = 0;
        for (int i = 0; i < states.length; i++) {
            states[i] = parts[i * 2] instanceof Block b ? b.defaultBlockState() : (BlockState) parts[i * 2];
            weight[i] = sum += (Integer) parts[i * 2 + 1];
        }
        int total = sum;
        return (x, y, z, d, t) -> {
            int r = (int) Math.floorMod(Mth.getSeed(x, y, z) >> 17, (long) total);
            for (int i = 0; i < states.length; i++) if (r < weight[i]) return states[i];
            return states[0];
        };
    }

    static Paint solid(Block b) { var s = b.defaultBlockState(); return (x, y, z, d, t) -> s; }
    static final Paint AIR = solid(Blocks.AIR);

    /** Folhas: só a casca, com furos, para a copa não virar milhões de blocos nem um bloco sólido escuro. */
    static Paint leaves(BlockState a, BlockState b) {
        return (x, y, z, d, t) -> d > .42 || roll(x, y, z) < 9 ? null : roll(x >> 2, y >> 2, z >> 2) < 30 ? b : a;
    }

    static BlockState leaf(Block b) {
        var s = b.defaultBlockState();
        return s.hasProperty(BlockStateProperties.PERSISTENT) ? s.setValue(BlockStateProperties.PERSISTENT, true) : s;
    }

    static BlockState leaf(String id, Block fallback) { return leaf(st(id, fallback).getBlock()); }

    private void add(Prim p) {
        prims.add(p);
        for (int cx = p.x0 >> 4; cx <= p.x1 >> 4; cx++) for (int cz = p.z0 >> 4; cz <= p.z1 >> 4; cz++)
            index.computeIfAbsent(ChunkPos.asLong(cx, cz), k -> new ArrayList<>()).add(p);
    }

    void tube(double ax, double ay, double az, double bx, double by, double bz, double ra, double rb, double rough, Paint p) {
        add(new Prim(ax, ay, az, bx, by, bz, ra, rb, 1, 1, 1, rough, 0, false, p));
    }

    void ball(double x, double y, double z, double rx, double ry, double rz, double rough, Paint p) {
        double r = Math.max(rx, Math.max(ry, rz));
        add(new Prim(x, y, z, x, y, z, r, r, rx / r, ry / r, rz / r, rough, 0, false, p));
    }

    void canopy(double x, double y, double z, double rx, double ry, double rz, Paint p) {
        double r = Math.max(rx, Math.max(ry, rz));
        add(new Prim(x, y, z, x, y, z, r, r, rx / r, ry / r, rz / r, .28, 0, true, p));
    }

    void ribbed(double x, double y, double z, double r, double ry, double ribs, Paint p) {
        double m = Math.max(r, ry);
        add(new Prim(x, y, z, x, y, z, m, m, r / m, ry / m, r / m, 0, ribs, false, p));
    }

    /** Curva suave por vários pontos {x,y,z,raio}. */
    void path(double rough, Paint p, double[]... pts) {
        for (int i = 0; i + 1 < pts.length; i++) {
            var p0 = pts[Math.max(0, i - 1)]; var a = pts[i]; var b = pts[i + 1]; var p3 = pts[Math.min(pts.length - 1, i + 2)];
            int n = Math.max(2, (int) (Math.sqrt(Mth.square(b[0] - a[0]) + Mth.square(b[1] - a[1]) + Mth.square(b[2] - a[2])) / Math.max(2, a[3] * .7)));
            var last = a;
            for (int k = 1; k <= n; k++) {
                double t = k / (double) n;
                var q = new double[4];
                for (int c = 0; c < 4; c++)
                    q[c] = .5 * (2 * a[c] + (b[c] - p0[c]) * t + (2 * p0[c] - 5 * a[c] + 4 * b[c] - p3[c]) * t * t + (3 * a[c] - p0[c] - 3 * b[c] + p3[c]) * t * t * t);
                tube(last[0], last[1], last[2], q[0], q[1], q[2], Math.max(.6, last[3]), Math.max(.6, q[3]), rough, p);
                last = q;
            }
        }
    }

    void set(int x, int y, int z, BlockState s) {
        if (y < -63 || y > 478) return;
        var m = cells.computeIfAbsent(ChunkPos.asLong(x >> 4, z >> 4), k -> new Int2ObjectLinkedOpenHashMap<>());
        int key = (y + 64) << 8 | (x & 15) << 4 | z & 15;
        m.remove(key);
        m.put(key, s);
    }

    void set(int x, int y, int z, Block b) { set(x, y, z, b.defaultBlockState()); }

    BlockState get(int x, int y, int z) {
        var m = cells.get(ChunkPos.asLong(x >> 4, z >> 4));
        return m == null ? null : m.get((y + 64) << 8 | (x & 15) << 4 | z & 15);
    }

    void box(int x0, int y0, int z0, int x1, int y1, int z1, Paint p) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
                var s = p.at(x, y, z, 0, 0);
                if (s != null) set(x, y, z, s);
            }
    }

    void box(int x0, int y0, int z0, int x1, int y1, int z1, Block b) { box(x0, y0, z0, x1, y1, z1, solid(b)); }

    /** Disco ou anel horizontal. */
    void disc(int cx, int y, int cz, double inner, double outer, Paint p) {
        int r = Mth.ceil(outer);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > outer || d < inner) continue;
            var s = p.at(cx + x, y, cz + z, 1 - d / outer, 0);
            if (s != null) set(cx + x, y, cz + z, s);
        }
    }

    void line(double ax, double ay, double az, double bx, double by, double bz, BlockState s) {
        int n = Math.max(1, Mth.ceil(Math.max(Math.abs(bx - ax), Math.max(Math.abs(by - ay), Math.abs(bz - az)))));
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            set(Mth.floor(ax + (bx - ax) * t), Mth.floor(ay + (by - ay) * t), Mth.floor(az + (bz - az) * t), s);
        }
    }

    static BlockState stairs(Block b, Direction up) { return b.defaultBlockState().setValue(StairBlock.FACING, up); }

    /** Modelo pronto dos acervos, com a base em y. */
    boolean model(String library, String name, int turn, int x, int y, int z, boolean footing) {
        var m = library == null ? SmpModels.coastal(name, turn) : SmpModels.outer(library, name, turn);
        if (m == null) {
            com.mojang.logging.LogUtils.getLogger().warn("SMP remake sem modelo {}:{}", library, name);
            return false;
        }
        for (var c : m.cells()) {
            int u = x + c.x() - m.width() / 2, w = z + c.z() - m.length() / 2;
            set(u, y + c.y(), w, c.state());
            if (footing && c.y() == 0 && !c.state().isAir()) {
                int g = ground.applyAsInt(u, w);
                for (int v = y - 1; v > g && v > y - 26; v--) if (get(u, v, w) == null) set(u, v, w, Blocks.STONE_BRICKS);
            }
        }
        return true;
    }

    void mob(int x, int y, int z, String type, String name, double hp, double dmg, double scale, String tag) {
        mobs.add(new Mob(new BlockPos(x, y, z), type, name, hp, dmg, scale, tag));
    }

    void scatter(int spacing, int reach, Cell cell) {
        scatters.add(new Scatter(spacing, reach, salt ^ (spacing * 7919L + scatters.size() * 104729L), cell, new ConcurrentHashMap<>()));
    }

    private interface Visit { void at(SmpSculpt m); }

    private void near(ChunkPos cp, Visit v) {
        for (var s : scatters) {
            int gx0 = Math.floorDiv(cp.getMinBlockX() - s.reach, s.spacing), gx1 = Math.floorDiv(cp.getMaxBlockX() + s.reach, s.spacing);
            int gz0 = Math.floorDiv(cp.getMinBlockZ() - s.reach, s.spacing), gz1 = Math.floorDiv(cp.getMaxBlockZ() + s.reach, s.spacing);
            for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
                int ux = gx, uz = gz;
                long key = ChunkPos.asLong(gx, gz);
                var sub = s.done.get(key);
                if (sub == null) {
                    var made = new SmpSculpt(s.salt ^ key, ground);
                    var rng = new SplittableRandom(s.salt ^ Mth.getSeed(ux, 5, uz));
                    s.cell.build(made, ux * s.spacing + rng.nextInt(s.spacing), uz * s.spacing + rng.nextInt(s.spacing), rng);
                    var old = s.done.putIfAbsent(key, made);
                    sub = old == null ? made : old;
                }
                v.at(sub);
            }
        }
    }

    void draw(ChunkAccess chunk) {
        near(chunk.getPos(), m -> m.draw(chunk));
        long key = chunk.getPos().toLong();
        var pos = new BlockPos.MutableBlockPos();
        var list = index.get(key);
        if (list != null) for (var p : list) p.draw(chunk, pos);
        stamp(chunk);
    }

    /** Repete só as células (construções) depois da vegetação, para árvores não atravessarem telhados. */
    void stamp(ChunkAccess chunk) {
        var m = cells.get(chunk.getPos().toLong());
        if (m == null) return;
        var cp = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        // Onde o espaço é aberto, a árvore sai inteira: nada de copa flutuando sem tronco.
        for (var e : m.int2ObjectEntrySet()) {
            int k = e.getIntKey();
            if (!e.getValue().isAir() || m.containsKey(k + 256)) continue;
            int x = cp.getBlockX(k >> 4 & 15), z = cp.getBlockZ(k & 15), y = (k >> 8) - 63;
            for (int v = 0, gap = 0; v < 30 && gap < 9 && y + v < chunk.getMaxBuildHeight(); v++) {
                var b = chunk.getBlockState(pos.set(x, y + v, z));
                if (b.is(net.minecraft.tags.BlockTags.LEAVES) || b.is(net.minecraft.tags.BlockTags.LOGS) || b.is(Blocks.VINE)) { chunk.setBlockState(pos, AIR_STATE, false); gap = 0; }
                else gap++;
            }
        }
        for (var e : m.int2ObjectEntrySet()) {
            int k = e.getIntKey();
            pos.set(cp.getBlockX(k >> 4 & 15), (k >> 8) - 64, cp.getBlockZ(k & 15));
            if (pos.getY() >= chunk.getMaxBuildHeight()) continue;
            var s = e.getValue();
            chunk.setBlockState(pos, s, false);
            var b = s.getBlock();
            if (chunk instanceof ProtoChunk proto) {
                if (b instanceof CrossCollisionBlock || b instanceof WallBlock || b instanceof StairBlock) proto.markPosForPostprocessing(pos);
                if (b == Blocks.CHEST || b == Blocks.BARREL) {
                    var tag = new CompoundTag();
                    tag.putString("id", b == Blocks.CHEST ? "minecraft:chest" : "minecraft:barrel");
                    tag.putInt("x", pos.getX());
                    tag.putInt("y", pos.getY());
                    tag.putInt("z", pos.getZ());
                    tag.putString("LootTable", loot);
                    tag.putLong("LootTableSeed", salt ^ pos.asLong());
                    chunk.setBlockEntityNbt(tag);
                }
            }
        }
    }

    void collectMobs(ChunkPos cp, List<Mob> out) {
        near(cp, m -> m.collectMobs(cp, out));
        for (var m : mobs) if (m.pos.getX() >> 4 == cp.x && m.pos.getZ() >> 4 == cp.z) out.add(m);
    }
}
