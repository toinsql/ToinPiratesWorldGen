package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

/**
 * Ilha Móvel: um pedaço de terra que troca de lugar entre Salmoura, Larimar e Heliotrópio. Surge longe da vista, nunca se
 * mexe com alguém em cima e, quando o último visitante a perde de vista, some e reaparece em outro mar.
 */
final class SmpDriftIsland extends SavedData {
    static final int R = 46, LOW = 38, HIGH = 104;
    private static final long REST = 24000;
    private int index, x, z;
    private boolean built, visited, placed;
    private long since;

    private static List<long[]> shape;
    private static int cursor = -1;
    private static boolean erasing;

    static void clear() { cursor = -1; erasing = false; }

    private static SmpDriftIsland load(CompoundTag t, HolderLookup.Provider p) {
        var d = new SmpDriftIsland();
        d.index = t.getInt("Index"); d.x = t.getInt("X"); d.z = t.getInt("Z");
        d.built = t.getBoolean("Built"); d.visited = t.getBoolean("Visited"); d.placed = t.getBoolean("Placed"); d.since = t.getLong("Since");
        return d;
    }

    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider p) {
        t.putInt("Index", index); t.putInt("X", x); t.putInt("Z", z);
        t.putBoolean("Built", built); t.putBoolean("Visited", visited); t.putBoolean("Placed", placed); t.putLong("Since", since);
        return t;
    }

    static SmpDriftIsland get(ServerLevel level) { return level.getDataStorage().computeIfAbsent(new Factory<>(SmpDriftIsland::new, SmpDriftIsland::load), "tpirateswg_ilha_movel"); }

    BlockPos where() { return new BlockPos(x, 66, z); }

    /** Próxima parada em mar aberto, longe de qualquer ilha. O sorteio alterna os três mares. */
    private void hop(ServerLevel level, long now) {
        var src = ((NaturalChunkGenerator) level.getChunkSource().getGenerator()).naturalBiomes();
        var g = new SplittableRandom(level.getSeed() ^ ++index * 0x9E3779B97F4A7C15L);
        int barrier = src.chart().atlas.barrier(), polar = src.chart().atlas.polarStart();
        for (int i = 0; i < 400; i++) {
            int sea = (index + i / 200) % 3;
            int u = g.nextInt(-22000, 22000), v = sea == 0 ? g.nextInt(-barrier + 900, barrier - 900) : (sea == 1 ? -1 : 1) * g.nextInt(barrier + 1200, polar - 1200);
            boolean open = true;
            for (int k = 0; k < 9 && open; k++) {
                int a = u + (k % 3 - 1) * 260, b = v + (k / 3 - 1) * 260;
                var island = src.layout().cellAt(a, b);
                open = !island.occupied() || island.interior(a, b) < -100;
            }
            if (!open || level.players().stream().anyMatch(p -> Math.hypot(p.getX() - u, p.getZ() - v) < 700)) continue;
            x = u; z = v;
            break;
        }
        built = visited = false;
        placed = true;
        since = now;
        setDirty();
        com.mojang.logging.LogUtils.getLogger().info("SMP ilha movel em {} {}", x, z);
    }

    static void tick(ServerLevel level, long now) {
        var d = get(level);
        if (!d.placed) d.hop(level, now);
        if (cursor >= 0) { d.work(level, now); return; }
        if (now % 10 != 0) return;
        double near = 1e9;
        boolean aboard = false, seen = false;
        for (var p : level.players()) {
            double q = Math.hypot(p.getX() - d.x, p.getZ() - d.z);
            near = Math.min(near, q);
            aboard |= q < R + 14 && p.getY() > LOW && p.getY() < HIGH + 40;
            seen |= q < 300 && looking(p, d, q);
        }
        if (!d.built) {
            // Nasce assim que os chunks em volta carregam: na borda da distância de visão, antes de alguém enxergar.
            if (near < 420 && loaded(level, d) && !seen) { cursor = 0; erasing = false; }
            else if (near > 900 && now - d.since > REST) d.hop(level, now);
            return;
        }
        if (aboard) { if (!d.visited) { d.visited = true; d.setDirty(); } return; }
        if (seen || !loaded(level, d) && near < 420) return;
        if (d.visited || now - d.since > REST) {
            if (loaded(level, d)) { cursor = 0; erasing = true; }
            else for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) level.getChunk((d.x >> 4) + a, (d.z >> 4) + b);
        }
    }

    private static boolean looking(ServerPlayer p, SmpDriftIsland d, double far) {
        if (far < 90) return true;
        var to = new Vec3(d.x - p.getX(), 0, d.z - p.getZ()).normalize();
        var look = p.getLookAngle().multiply(1, 0, 1).normalize();
        return far < p.server.getPlayerList().getViewDistance() * 16 + 40 && to.dot(look) > .3;
    }

    private static boolean loaded(ServerLevel level, SmpDriftIsland d) {
        for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) if (level.getChunkSource().getChunkNow((d.x >> 4) + a, (d.z >> 4) + b) == null) return false;
        return true;
    }

    private void work(ServerLevel level, long now) {
        if (shape == null) shape = sculpt();
        if (!loaded(level, this)) { if (level.players().stream().allMatch(p -> Math.hypot(p.getX() - x, p.getZ() - z) > 420)) cursor = -1; return; }
        if (erasing && level.players().stream().anyMatch(p -> Math.hypot(p.getX() - x, p.getZ() - z) < R + 14)) { erasing = false; cursor = 0; }
        var pos = new BlockPos.MutableBlockPos();
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS, end = Math.min(shape.size(), cursor + 9000);
        for (; cursor < end; cursor++) {
            var c = shape.get(erasing ? shape.size() - 1 - cursor : cursor);
            pos.set(x + (int) c[0], (int) c[1], z + (int) c[2]);
            level.setBlock(pos, erasing ? pos.getY() < 63 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState() : Block.stateById((int) c[3]), flags);
        }
        if (cursor < shape.size()) return;
        cursor = -1;
        if (erasing) {
            level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(x - R, LOW, z - R, x + R, HIGH + 30, z + R),
                    e -> !(e instanceof ServerPlayer) && (e instanceof net.minecraft.world.entity.item.ItemEntity || e.getTags().contains("tpirateswg_movel"))).forEach(net.minecraft.world.entity.Entity::discard);
            hop(level, now);
        } else {
            built = true;
            since = now;
            setDirty();
            chests(level);
            for (int i = 0; i < 5; i++) {
                int u = x + i * 6 - 12, w = z + 8 - i * 3;
                SmpRemake.summon(level, new SmpSculpt.Mob(new BlockPos(u, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, u, w), w), i == 0 ? "minecraft:wandering_trader" : "minecraft:parrot", i == 0 ? "Náufrago da Ilha Móvel" : null, 0, 0, 0, "tpirateswg_movel"));
            }
        }
    }

    private void chests(ServerLevel level) {
        for (var c : shape) if (Block.stateById((int) c[3]).is(Blocks.CHEST) && level.getBlockEntity(new BlockPos(x + (int) c[0], (int) c[1], z + (int) c[2])) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box)
            box.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, net.minecraft.resources.ResourceLocation.parse("minecraft:chests/buried_treasure")), level.random.nextLong());
    }

    /** Desenhada uma vez: colina com cachoeira de cipós, árvores, casa de náufrago, faróis de coral e casco de rocha. */
    private static List<long[]> sculpt() {
        var out = new ArrayList<long[]>();
        var top = new int[R * 2 + 1][R * 2 + 1];
        for (int u = -R; u <= R; u++) for (int w = -R; w <= R; w++) {
            double d = Math.hypot(u, w), n = NaturalIslands.noise(9191, u / 13., w / 13.), edge = R - 3 + 4 * n - d;
            top[u + R][w + R] = -99;
            if (edge < 0) continue;
            int h = (int) (63 + Math.min(3, edge * .5) + 15 * SmpRemake.fade((24 - Math.hypot(u + 9, w + 10)) / 22) + 2 * n), low = (int) (62 - Math.min(22, edge * 1.3) - 2 * n);
            top[u + R][w + R] = h;
            for (int y = low; y <= h; y++) {
                Block b = y == h ? edge < 5 ? Blocks.SAND : Blocks.GRASS_BLOCK : y > h - 4 ? edge < 5 ? Blocks.SAND : Blocks.DIRT : y < low + 3 ? SmpSculpt.roll(u, y, w) < 30 ? Blocks.PRISMARINE : Blocks.MOSSY_COBBLESTONE : Blocks.STONE;
                add(out, u, y, w, b.defaultBlockState());
            }
            if (edge > 6 && SmpSculpt.roll(u, 3, w) < 22) add(out, u, h + 1, w, (SmpSculpt.roll(u, 4, w) < 70 ? Blocks.SHORT_GRASS : SmpSculpt.roll(u, 5, w) < 50 ? Blocks.POPPY : Blocks.BLUE_ORCHID).defaultBlockState());
        }
        var g = new SplittableRandom(77);
        for (int i = 0; i < 17; i++) {
            double a = i * 2.39996, d = 13 + i * 1.5;
            int u = (int) (d * Math.cos(a)), w = (int) (d * Math.sin(a)), y = top[u + R][w + R], h = 8 + g.nextInt(6);
            if (y < 65 || Math.hypot(u - 14, w - 12) < 9) continue;
            for (int k = 1; k <= h; k++) add(out, u + k / 5, y + k, w, Blocks.JUNGLE_LOG.defaultBlockState());
            for (int q = 0; q < 8; q++) for (int k = 1; k < 7; k++) add(out, u + h / 5 + (int) Math.round(k * Math.cos(q * .785)), y + h + 1 - k * k / 12, w + (int) Math.round(k * Math.sin(q * .785)), SmpSculpt.leaf(Blocks.JUNGLE_LEAVES));
        }
        int hy = 67;
        for (int u = 9; u <= 19; u++) for (int w = 8; w <= 16; w++) for (int y = hy - 2; y <= hy + 8; y++) {
            boolean side = u == 9 || u == 19 || w == 8 || w == 16;
            int roof = hy + 5 + 4 - Math.abs(w - 12);
            BlockState s = y < hy ? Blocks.SPRUCE_LOG.defaultBlockState() : y == hy ? Blocks.SPRUCE_PLANKS.defaultBlockState() : y == roof ? Blocks.BAMBOO_MOSAIC.defaultBlockState()
                    : y < roof && side && !(u == 14 && w == 16 && y < hy + 3) ? (y == hy + 2 && (u + w) % 3 == 0 ? Blocks.AIR : Blocks.STRIPPED_JUNGLE_WOOD).defaultBlockState() : Blocks.AIR.defaultBlockState();
            add(out, u, y, w, s);
        }
        add(out, 11, hy + 1, 10, Blocks.CHEST.defaultBlockState());
        add(out, 17, hy + 1, 10, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        add(out, 14, hy + 4, 12, Blocks.SHROOMLIGHT.defaultBlockState());
        for (int e = -1; e <= 1; e += 2) for (int y = 58; y < 82; y++) add(out, e * 30, y, 14, (y > 79 ? Blocks.SEA_LANTERN : y % 5 == 0 ? Blocks.FIRE_CORAL_BLOCK : Blocks.PRISMARINE_BRICKS).defaultBlockState());
        return out;
    }

    private static void add(List<long[]> out, int x, int y, int z, BlockState s) { out.add(new long[]{x, y, z, Block.getId(s)}); }
}
