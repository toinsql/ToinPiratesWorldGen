package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Arvore da Vida (autor 24/12): sobe-se por dentro, andar por andar. Cada andar e um desafio diferente, o ambar so derrete quando ele acaba.
 * No setimo fica o povo da copa, com casas nos galhos e pontes entre eles; no alto, o coracao da arvore e a recompensa.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpLifeTower {
    static final String ID = "ilha_da_arvore_da_vida";
    static final double TALL = 262, WIDE = 46, CROWN = 300;
    private static final int[] FLOORS = {0, 24, 44, 64, 84, 104, 124, 148, 170, 192};
    static final int VILLAGE = 7, BOSS = 9;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState(), AMBER = Blocks.ORANGE_STAINED_GLASS.defaultBlockState();
    private static final String TAG = "tpirateswg_arvore";

    record Room(int x, int y, int z, int r) {
        boolean in(double px, double py, double pz) { return py >= y - .5 && py < y + 17 && Math.hypot(px - x - .5, pz - z - .5) < r + 1; }
        BlockPos at(double a, double d) { return BlockPos.containing(x + .5 + d * Math.cos(a), y + 1, z + .5 + d * Math.sin(a)); }
    }
    /** O que a geracao e as regras do jogo precisam saber da mesma arvore. */
    static final class Plan {
        final Room[] rooms = new Room[FLOORS.length];
        /** Rampa do andar i para o i+1: colunas e tampa de ambar. */
        final List<List<double[]>> ramps = new ArrayList<>();
        final List<List<BlockPos>> lids = new ArrayList<>();
        final List<BlockPos> bells = new ArrayList<>(), lamps = new ArrayList<>(), homes = new ArrayList<>(), door = new ArrayList<>();
        List<double[][]> wood;
        int gy;
        long salt;
    }
    private static final Map<NaturalIslands.Island, Plan> PLANS = new ConcurrentHashMap<>();

    private SmpLifeTower() {}

    static void clear() { PLANS.clear(); RUNS.clear(); }

    // ---------------------------------------------------------------- medidas

    /** Mesma curva de SmpSculpt.path, em pontos soltos. */
    static List<double[]> curve(double[]... pts) {
        var out = new ArrayList<double[]>();
        for (int i = 0; i + 1 < pts.length; i++) {
            var p0 = pts[Math.max(0, i - 1)]; var a = pts[i]; var b = pts[i + 1]; var p3 = pts[Math.min(pts.length - 1, i + 2)];
            for (int k = 0; k <= 60; k++) {
                double t = k / 60.0;
                var q = new double[4];
                for (int c = 0; c < 4; c++) q[c] = .5 * (2 * a[c] + (b[c] - p0[c]) * t + (2 * p0[c] - 5 * a[c] + 4 * b[c] - p3[c]) * t * t + (3 * a[c] - p0[c] - 3 * b[c] + p3[c]) * t * t * t);
                out.add(q);
            }
        }
        return out;
    }

    private static double[] axis(List<double[]> trunk, double y) { for (var q : trunk) if (q[1] >= y) return q; return trunk.getLast(); }

    private static Plan plan(int x, int gy, int z, long salt, List<double[][]> wood) {
        var p = new Plan();
        p.gy = gy; p.salt = salt; p.wood = wood;
        var trunk = curve(wood.getFirst());
        for (int i = 0; i < FLOORS.length; i++) {
            var q = i == 0 ? new double[]{x, 0, z, 40} : axis(trunk, gy + FLOORS[i] + 8);
            p.rooms[i] = new Room(Mth.floor(q[0]), gy + FLOORS[i], Mth.floor(q[2]), i == 0 ? 25 : (int) Math.clamp(q[3] * .7, 15, 26));
        }
        double a = salt % 628 / 100.0;
        for (int i = 0; i < FLOORS.length - 1; i++) {
            var lo = p.rooms[i]; var hi = p.rooms[i + 1];
            int rise = hi.y - lo.y;
            var ramp = new ArrayList<double[]>();
            var lid = new HashSet<BlockPos>();
            double at = a;
            for (double h = 0; h <= rise; ) {
                double t = h / rise, r = lo.r + (hi.r - lo.r) * t - 3, cx = lo.x + .5 + (hi.x - lo.x) * t, cz = lo.z + .5 + (hi.z - lo.z) * t;
                for (double d = -2.2; d <= 2.2; d += .5) {
                    double u = cx + (r + d) * Math.cos(at), w = cz + (r + d) * Math.sin(at);
                    ramp.add(new double[]{u, lo.y + h, w, d});
                    if (lo.y + h < hi.y - 1 && lo.y + h + 6 > hi.y - 1) lid.add(BlockPos.containing(u, hi.y - 1, w));
                }
                at += .45 / r;
                h += .45 * .5;
            }
            p.ramps.add(ramp);
            p.lids.add(List.copyOf(lid));
            a = at + .8;
        }
        var f = p.rooms[3];
        for (int i = 0; i < 5; i++) p.bells.add(f.at(i * Math.TAU / 5 + .3, 8).above());
        var d = p.rooms[6];
        for (int i = 0; i < 6; i++) p.lamps.add(d.at(i * Math.TAU / 6 + .2, i % 2 == 0 ? 15 : 6).above());
        return p;
    }

    // ---------------------------------------------------------------- construcao

    /** Passarelas: guarda cada coluna pisavel uma vez e poe corrimao so onde acaba o chao. */
    private static final class Deck {
        private record Step(double y, double lat, int kind) {}
        private final Map<Long, List<Step>> at = new LinkedHashMap<>();
        void put(double x, double y, double z, double lat, int kind) {
            var list = at.computeIfAbsent(BlockPos.asLong(Mth.floor(x), 0, Mth.floor(z)), k -> new ArrayList<>());
            for (int i = 0; i < list.size(); i++) if (Math.abs(list.get(i).y - y) < 5) { if (lat < list.get(i).lat) list.set(i, new Step(y, lat, kind)); return; }
            list.add(new Step(y, lat, kind));
        }
        void way(List<double[]> pts, double half, int kind) {
            for (int i = 0; i + 1 < pts.size(); i++) {
                var a = pts.get(i); var b = pts.get(i + 1);
                double dx = b[0] - a[0], dz = b[2] - a[2], len = Math.max(.01, Math.hypot(dx, dz));
                for (double s = 0; s <= len; s += .4) for (double k = -half; k <= half; k += .5) {
                    double t = s / len;
                    put(a[0] + dx * t - dz / len * k, a[1] + (b[1] - a[1]) * t, a[2] + dz * t + dx / len * k, Math.abs(k), kind);
                }
            }
        }
        void disc(double x, double y, double z, double in, double out, int kind) {
            for (int u = Mth.floor(x - out); u <= x + out; u++) for (int w = Mth.floor(z - out); w <= z + out; w++) { double d = Math.hypot(u + .5 - x, w + .5 - z); if (d <= out && d >= in) put(u, y, w, d / out, kind); }
        }
        private boolean open(int x, int z, double y) { var l = at.get(BlockPos.asLong(x, 0, z)); if (l != null) for (var s : l) if (Math.abs(s.y - y) <= 1.6) return true; return false; }
        void build(SmpSculpt m) {
            for (var e : at.entrySet()) for (var s : e.getValue()) for (int k = 1; k < 5; k++) m.set(BlockPos.getX(e.getKey()), Mth.floor(s.y) + k, BlockPos.getZ(e.getKey()), AIR);
            for (var e : at.entrySet()) for (var s : e.getValue()) {
                int x = BlockPos.getX(e.getKey()), z = BlockPos.getZ(e.getKey()), y = Mth.floor(s.y);
                boolean half = s.y - y >= .5, edge = s.kind != 2 && (!open(x + 1, z, s.y) || !open(x - 1, z, s.y) || !open(x, z + 1, s.y) || !open(x, z - 1, s.y));
                int q = SmpSculpt.roll(x, y, z);
                m.set(x, y, z, s.kind == 1 ? (q < 50 ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS) : s.kind == 2 ? (q < 60 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS) : q < 40 ? Blocks.SPRUCE_PLANKS : q < 75 ? Blocks.STRIPPED_OAK_WOOD : Blocks.MOSS_BLOCK);
                if (half) m.set(x, y + 1, z, (s.kind == 1 ? Blocks.OAK_SLAB : Blocks.SPRUCE_SLAB).defaultBlockState());
                if (s.kind == 1) { if (edge) m.set(x, y - 1, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP)); }
                else m.set(x, y - 1, z, edge ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_WOOD);
                if (edge) {
                    m.set(x, y + (half ? 2 : 1), z, Blocks.SPRUCE_FENCE);
                    if (half) m.set(x, y + 1, z, Blocks.SPRUCE_PLANKS);
                    if (Math.floorMod(x * 7 + z * 13, 17) == 0) m.set(x, y + (half ? 3 : 2), z, Blocks.LANTERN);
                }
            }
        }
    }

    static void build(SmpSculpt m, SmpRemake.Site s, int gy, List<double[][]> wood, SplittableRandom g) {
        var p = plan(s.x(), gy, s.z(), s.salt(), wood);
        PLANS.put(s.island(), p);
        m.loot = SmpStock.table(ID, false, s.salt()).location().toString();
        for (int i = 1; i < FLOORS.length; i++) room(m, p, i, g);
        // Rampas por cima de tudo, com o ambar fechando a passagem.
        for (int i = 0; i < p.ramps.size(); i++) {
            var ramp = p.ramps.get(i);
            for (var q : ramp) for (int k = 1; k < 7; k++) m.set(Mth.floor(q[0]), Mth.floor(q[1]) + k, Mth.floor(q[2]), AIR);
            for (var q : ramp) {
                int x = Mth.floor(q[0]), y = Mth.floor(q[1]), z = Mth.floor(q[2]);
                boolean half = q[1] - y >= .5, rail = q[3] < -1.9 && i > 0;
                m.set(x, y, z, SmpSculpt.roll(x, y, z) < 60 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
                m.set(x, y - 1, z, Blocks.SPRUCE_WOOD);
                m.set(x, y + 1, z, half ? Blocks.SPRUCE_SLAB.defaultBlockState() : AIR);
                if (rail && q[1] < p.rooms[i + 1].y - 5) m.set(x, y + (half ? 2 : 1), z, half ? Blocks.AIR : Blocks.SPRUCE_FENCE);
            }
            if (i > 0 && i != VILLAGE) for (var b : p.lids.get(i)) m.set(b.getX(), b.getY(), b.getZ(), AMBER);
        }
        branches(m, p, g);
        // Elevador de seiva: o mesmo disco dourado em cada andar.
        for (int i = 0; i < FLOORS.length; i++) if (i == 0 || i == VILLAGE || i == BOSS) { var pad = pad(p, i); m.disc(pad.getX(), pad.getY() - 1, pad.getZ(), 0, 1.5, SmpSculpt.solid(Blocks.HONEYCOMB_BLOCK)); m.set(pad.getX(), pad.getY() - 1, pad.getZ(), Blocks.OCHRE_FROGLIGHT); }
    }

    private static BlockPos pad(Plan p, int floor) { var r = p.rooms[floor]; return r.at(floor == 0 ? 2.6 : 1.2, floor == 0 ? 12 : 5); }

    private static void room(SmpSculpt m, Plan p, int i, SplittableRandom g) {
        var r = p.rooms[i];
        for (int y = 1; y < 16; y++) m.disc(r.x, r.y + y, r.z, 0, r.r + (y > 12 ? (12 - y) * 1.6 : 0), SmpSculpt.solid(Blocks.AIR));
        // Aneis de crescimento no chao, seiva acesa na parede.
        m.disc(r.x, r.y, r.z, 0, r.r + 1, (x, y, z, d, t) -> {
            int ring = (int) Math.hypot(x - r.x, z - r.z);
            return (i == 6 ? ring % 3 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.STRIPPED_DARK_OAK_WOOD : ring % 4 == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : ring % 4 == 2 ? Blocks.STRIPPED_OAK_WOOD : SmpSculpt.roll(x, y, z) < 12 ? Blocks.MOSS_BLOCK : Blocks.SPRUCE_PLANKS).defaultBlockState();
        });
        m.disc(r.x, r.y - 1, r.z, 0, r.r + 1, SmpSculpt.solid(Blocks.SPRUCE_WOOD));
        int veins = i == 6 ? 0 : 14;
        for (int v = 0; v < veins; v++) {
            double a = v * Math.TAU / veins;
            for (int y = 2; y < 12; y++) { a += .03 * Math.sin(y + v); var b = r.at(a, r.r + 1); m.set(b.getX(), r.y + y, b.getZ(), y % 3 == 0 ? Blocks.SHROOMLIGHT : Blocks.HONEYCOMB_BLOCK); }
        }
        // Luz da seiva: enche o salao sem lampada a vista. No andar dos vaga-lumes fica so um fiapo.
        int glow = i == 6 ? 4 : i == BOSS || i == VILLAGE ? 14 : 12;
        for (int u = -r.r; u <= r.r; u += 6) for (int w = -r.r; w <= r.r; w += 6) if (Math.hypot(u, w) < r.r - 2) for (int y = 4; y < 14; y += 7)
            m.set(r.x + u, r.y + y, r.z + w, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, glow));
        var c = new BlockPos(r.x, r.y + 1, r.z);
        switch (i) {
            case 1 -> { for (int k = 0; k < 9; k++) { var b = r.at(k * .7 + .2, 9 + k % 3 * 3); m.tube(b.getX(), r.y - 1, b.getZ(), b.getX() + g.nextInt(-3, 4), r.y + 16, b.getZ() + g.nextInt(-3, 4), 1.3, .8, .1, SmpSculpt.solid(Blocks.MANGROVE_ROOTS)); for (int y = 1; y < 15; y++) m.set(b.getX(), r.y + y, b.getZ(), Blocks.MUDDY_MANGROVE_ROOTS); } }
            case 2 -> { for (int k = 0; k < 90; k++) { var b = r.at(g.nextDouble(6.28), g.nextDouble(5, r.r - 1)); m.set(b.getX(), r.y + 1 + (k % 3 == 0 ? 0 : g.nextInt(3, 13)), b.getZ(), Blocks.COBWEB); } for (int k = 0; k < 5; k++) { var b = r.at(k * 1.25, 11); m.box(b.getX(), r.y + 1, b.getZ(), b.getX() + 1, r.y + 2, b.getZ() + 1, SmpSculpt.mix(Blocks.WHITE_WOOL, 70, Blocks.BONE_BLOCK, 30)); } }
            case 3 -> {
                Block[] tone = {Blocks.RED_GLAZED_TERRACOTTA, Blocks.YELLOW_GLAZED_TERRACOTTA, Blocks.LIME_GLAZED_TERRACOTTA, Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, Blocks.PURPLE_GLAZED_TERRACOTTA};
                for (int k = 0; k < 5; k++) { var b = p.bells.get(k); m.disc(b.getX(), r.y, b.getZ(), 0, 2, SmpSculpt.solid(tone[k])); m.set(b.getX(), r.y + 1, b.getZ(), tone[k]); m.set(b.getX(), r.y + 2, b.getZ(), Blocks.BELL); }
                for (int k = 0; k < 40; k++) { var b = r.at(g.nextDouble(6.28), g.nextDouble(12, r.r - 6)); m.set(b.getX(), r.y, b.getZ(), Blocks.MOSS_BLOCK); m.set(b.getX(), r.y + 1, b.getZ(), new Block[]{Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.BLUE_ORCHID, Blocks.PINK_TULIP}[k & 3]); }
            }
            case 4 -> { m.disc(c.getX(), r.y + 1, c.getZ(), 0, 3, SmpSculpt.solid(Blocks.MOSS_BLOCK)); m.disc(c.getX(), r.y + 2, c.getZ(), 0, 2, SmpSculpt.solid(Blocks.ROOTED_DIRT)); m.set(c.getX(), r.y + 3, c.getZ(), Blocks.FLOWERING_AZALEA); for (int k = 0; k < 4; k++) { var b = r.at(k * 1.57 + .78, 10); m.box(b.getX() - 1, r.y + 1, b.getZ() - 1, b.getX() + 1, r.y + 1, b.getZ() + 1, SmpSculpt.solid(Blocks.MOSSY_COBBLESTONE_WALL)); } }
            case 5 -> { for (int k = 0; k < 14; k++) { var b = r.at(g.nextDouble(6.28), g.nextDouble(4, r.r - 6)); m.set(b.getX(), r.y + 1, b.getZ(), k % 2 == 0 ? Blocks.BONE_BLOCK : Blocks.COARSE_DIRT); } for (int k = 0; k < 6; k++) { var b = r.at(k * 1.047, 12); for (int y = 1; y < 15; y++) m.set(b.getX(), r.y + y, b.getZ(), Blocks.STRIPPED_DARK_OAK_LOG); m.set(b.getX(), r.y + 4, b.getZ(), Blocks.SHROOMLIGHT); } }
            case 6 -> { for (var b : p.lamps) { m.set(b.getX(), r.y + 1, b.getZ(), Blocks.POLISHED_DEEPSLATE); m.set(b.getX(), r.y + 2, b.getZ(), Blocks.REDSTONE_LAMP); } for (int k = 0; k < 22; k++) { var b = r.at(k * 2.4, 4 + k % 7 * 2.3); if (p.lamps.stream().noneMatch(q -> q.distManhattan(b) < 4)) for (int y = 1; y < 16; y++) m.set(b.getX(), r.y + y, b.getZ(), Blocks.DARK_OAK_LOG); } }
            case VILLAGE -> {
                // Casa comunal: lareira, mesas compridas e cama para quem chegou ate aqui.
                m.disc(c.getX(), r.y + 1, c.getZ(), 0, 2, SmpSculpt.solid(Blocks.MOSSY_STONE_BRICKS)); m.set(c.getX(), r.y + 2, c.getZ(), Blocks.CAMPFIRE);
                for (int k = 0; k < 4; k++) { var b = r.at(k * 1.57 + .4, 11); for (int u = -2; u <= 2; u++) { m.set(b.getX() + u, r.y + 1, b.getZ(), Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP)); m.set(b.getX() + u, r.y + 1, b.getZ() + 2, SmpSculpt.stairs(Blocks.SPRUCE_STAIRS, net.minecraft.core.Direction.SOUTH)); m.set(b.getX() + u, r.y + 1, b.getZ() - 2, SmpSculpt.stairs(Blocks.SPRUCE_STAIRS, net.minecraft.core.Direction.NORTH)); } m.set(b.getX(), r.y + 2, b.getZ(), Blocks.LANTERN); }
                Block[] use = {Blocks.BARREL, Blocks.CRAFTING_TABLE, Blocks.SMOKER, Blocks.CARTOGRAPHY_TABLE, Blocks.CHEST, Blocks.BREWING_STAND, Blocks.LECTERN, Blocks.ANVIL, Blocks.BARREL, Blocks.LOOM};
                for (int k = 0; k < use.length; k++) { var b = r.at(k * .628 + .1, r.r - 7); m.set(b.getX(), r.y + 1, b.getZ(), use[k]); }
            }
            case 8 -> { for (int k = 0; k < 8; k++) { var b = r.at(k * .785, 10); m.set(b.getX(), r.y + 1, b.getZ(), Blocks.POLISHED_ANDESITE); m.set(b.getX(), r.y + 2, b.getZ(), Blocks.SOUL_LANTERN); } }
            case BOSS -> { m.disc(c.getX(), r.y, c.getZ(), 5, 6, SmpSculpt.solid(Blocks.GOLD_BLOCK)); m.disc(c.getX(), r.y, c.getZ(), 0, 1.5, SmpSculpt.solid(Blocks.SHROOMLIGHT)); for (int k = 0; k < 8; k++) { var b = r.at(k * .785 + .39, r.r - 1); m.tube(b.getX(), r.y, b.getZ(), r.x, r.y + 17, r.z, 1.6, .8, .1, SmpSculpt.solid(Blocks.STRIPPED_OAK_WOOD)); } }
            default -> { }
        }
    }

    private static void branches(SmpSculpt m, Plan p, SplittableRandom g) {
        var trunk = curve(p.wood.getFirst());
        var deck = new Deck();
        var lots = new ArrayList<double[]>();
        for (int level : new int[]{VILLAGE, BOSS}) {
            var r = p.rooms[level];
            double tr = axis(trunk, r.y)[3];
            deck.disc(r.x + .5, r.y, r.z + .5, tr + 1.5, tr + 9, 0);
            for (int k = 0; k < 4; k++) {
                // Quatro portas largas do salao para a varanda.
                double a = k * 1.5708 + .35, c = Math.cos(a), n = Math.sin(a);
                deck.way(List.of(new double[]{r.x + .5 + (r.r - 2) * c, r.y, r.z + .5 + (r.r - 2) * n}, new double[]{r.x + .5 + (tr + 3) * c, r.y, r.z + .5 + (tr + 3) * n}), 2, 2);
                if (level == BOSS) for (double u = -2.5; u <= 2.5; u += .5) for (int y = 1; y < 5; y++) p.door.add(BlockPos.containing(r.x + .5 + (r.r + 2) * c - n * u, r.y + y, r.z + .5 + (r.r + 2) * n + c * u));
            }
            for (int i = 1; i < p.wood.size(); i++) {
                var limb = p.wood.get(i);
                double exit = limb[0][1] - p.gy;
                // Galho baixo sai da varanda da vila; galho alto, da varanda do coracao.
                if (level == VILLAGE ? exit > 178 : exit < 182 || exit > 215) continue;
                var pts = new ArrayList<double[]>();
                double walked = 0, y = r.y;
                double[] last = null;
                for (var q : curve(limb)) {
                    double d = Math.hypot(q[0] - r.x, q[2] - r.z);
                    if (d < tr + 4) continue;
                    double top = Math.floor(q[1] + q[3]);
                    if (last == null) { double a = Math.atan2(q[2] - r.z, q[0] - r.x); pts.add(new double[]{r.x + .5 + (tr + 4) * Math.cos(a), r.y, r.z + .5 + (tr + 4) * Math.sin(a)}); last = pts.getFirst(); }
                    double step = Math.hypot(q[0] - last[0], q[2] - last[2]);
                    walked += step;
                    y = Math.clamp(top, y - step * .5, y + step * .5);
                    var at = new double[]{q[0], y, q[2]};
                    pts.add(at);
                    last = at;
                    if (q[3] < 7.5) break;
                }
                if (pts.size() < 12) continue;
                deck.way(pts, 2.5, 0);
                for (double t : new double[]{.52, .97}) {
                    var at = pts.get((int) ((pts.size() - 1) * t)); var from = pts.get((int) ((pts.size() - 1) * (t - .15)));
                    double y0 = Math.floor(at[1]);
                    deck.disc(at[0], y0, at[2], 0, t > .9 ? 11 : 9.5, 0);
                    lots.add(new double[]{at[0], y0, at[2], from[0], from[2], level, i, t});
                }
            }
        }
        for (var lot : lots) p.homes.add(new BlockPos(Mth.floor(lot[0]), (int) lot[1] + 1, Mth.floor(lot[2])));
        if (m == null) return;
        // Pontes: cada plataforma procura a vizinha mais proxima de outro galho.
        var linked = new HashSet<Long>();
        int bridges = 0;
        for (int i = 0; i < lots.size(); i++) for (int pass = 0; pass < 2; pass++) {
            int best = -1; double far = 118;
            for (int j = 0; j < lots.size(); j++) {
                var a = lots.get(i); var b = lots.get(j);
                double d = Math.hypot(a[0] - b[0], a[2] - b[2]);
                if (a[6] == b[6] || linked.contains((long) Math.min(i, j) << 32 | Math.max(i, j)) || d > far || d < 24 || Math.abs(a[1] - b[1]) > d * .4) continue;
                far = d; best = j;
            }
            if (best < 0) break;
            linked.add((long) Math.min(i, best) << 32 | Math.max(i, best));
            var a = lots.get(i); var b = lots.get(best);
            var line = new ArrayList<double[]>();
            double sag = Math.min(5, far * .06), dx = (b[0] - a[0]) / far, dz = (b[2] - a[2]) / far;
            for (int k = 0; k <= 24; k++) { double t = k / 24.0, d = 7 + (far - 14) * t; line.add(new double[]{a[0] + dx * d, a[1] + (b[1] - a[1]) * t - sag * 4 * t * (1 - t), a[2] + dz * d}); }
            deck.way(line, 2, 1);
            bridges++;
        }
        deck.build(m);
        int n = 0;
        for (var lot : lots) {
            int x = Mth.floor(lot[0]), y = (int) lot[1], z = Mth.floor(lot[2]);
            // Porta virada para o caminho por onde se chega.
            double dx = lot[3] - lot[0], dz = lot[4] - lot[2];
            int facing = Math.abs(dx) > Math.abs(dz) ? dx > 0 ? 3 : 1 : dz > 0 ? 0 : 2;
            if (n % 4 == 3) {
                // Mirante: telescopio, banco e baú do vigia.
                m.set(x, y + 1, z, Blocks.CARTOGRAPHY_TABLE);
                m.set(x + 2, y + 1, z, Blocks.CHEST);
                m.set(x - 2, y + 1, z, SmpSculpt.stairs(Blocks.SPRUCE_STAIRS, net.minecraft.core.Direction.WEST));
                m.set(x, y + 1, z + 3, FbBlocks.ALTAR.get());
            } else {
                int size = lot[7] > .9 ? 9 : 7;
                SmpRemakeTowns.house(m, x, y, z, size, size, n % 5 == 0 ? 9 : 5, facing, SmpRemakeTowns.WOOD, g);
            }
            n++;
        }
        // Tesouro na varanda alta, atras da porta de ambar.
        var top = p.rooms[BOSS];
        for (var b : p.door) m.set(b.getX(), b.getY(), b.getZ(), AMBER);
        double tr = axis(trunk, top.y)[3];
        for (int k = 0; k < 4; k++) { var b = top.at(k * 1.5708 + 1.1, tr + 5); m.set(b.getX(), b.getY(), b.getZ(), k % 2 == 0 ? Blocks.CHEST : Blocks.BARREL); }
        com.mojang.logging.LogUtils.getLogger().info("Arvore da Vida: {} plataformas, {} pontes", lots.size(), bridges);
    }

    // ---------------------------------------------------------------- memoria da arvore

    static final class Save extends SavedData {
        private static final Factory<Save> FACTORY = new Factory<>(Save::new, (t, r) -> { var s = new Save(); s.d.merge(t); return s; });
        final CompoundTag d = new CompoundTag();
        static Save get(ServerLevel l) { return l.getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_arvore_da_vida"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { return t.merge(d); }
    }

    private static final class Run {
        final NaturalIslands.Island island;
        final Plan p;
        int floor = -1, phase, clock, need, wrong, idle;
        final List<UUID> foes = new ArrayList<>();
        final List<Integer> tune = new ArrayList<>();
        int heard, played;
        boolean playing;
        UUID boss;
        final ServerBossEvent bar = new ServerBossEvent(Component.literal(""), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
        Run(NaturalIslands.Island i, Plan p) { island = i; this.p = p; }
        String key() { return island.x() + "," + island.z(); }
        void reset() { floor = -1; phase = clock = need = wrong = heard = played = idle = 0; foes.clear(); tune.clear(); playing = false; boss = null; bar.removeAllPlayers(); }
    }
    private static final Map<NaturalIslands.Island, Run> RUNS = new HashMap<>();
    private static final String[] NAMES = {"", "As raízes não dormem", "O ninho", "Os sinos da seiva", "A semente sitiada", "O dono da mata", "Os vaga-lumes apagados", "", "A guarda da copa", "O Coração da Árvore"};
    private static final String[] HINTS = {"", "Derrote quem mora nas raízes.", "Queime o caminho entre as teias.", "Escute a canção e toque os sinos na mesma ordem.", "Resista até a semente acordar.", "Só um de vocês sai daqui.", "Acenda as seis lamparinas.", "", "Eles nunca deixaram ninguém passar.", "Ela não quer ser salva."};

    private static NaturalIslands.Island here(ServerLevel level, double x, double z) {
        if (!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) || g.naturalBiomes().chart() == null) return null;
        var island = g.naturalBiomes().layout().cellAt(Mth.floor(x), Mth.floor(z));
        var def = g.naturalBiomes().chart().definition(island);
        return def != null && def.id().equals(ID) && Math.hypot(x - island.x(), z - island.z()) < 420 ? island : null;
    }

    private static Run run(ServerLevel level, NaturalIslands.Island island) {
        var r = RUNS.get(island);
        if (r != null) return r;
        var p = PLANS.get(island);
        if (p == null) {
            var g = (NaturalChunkGenerator) level.getChunkSource().getGenerator();
            int gy = Math.max(68, g.getBaseHeight(island.x(), island.z(), Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState()) - 1);
            p = plan(island.x(), gy, island.z(), island.salt(), SmpRemakeIslands.treeShape(island.x(), gy, island.z(), TALL, WIDE, CROWN, 21, .02, new SplittableRandom(island.salt())));
            branches(null, p, new SplittableRandom(island.salt()));
            PLANS.put(island, p);
        }
        r = new Run(island, p);
        RUNS.put(island, r);
        return r;
    }

    private static int cleared(ServerLevel level, Run r) { return Save.get(level).d.getCompound(r.key()).getInt("andar"); }

    private static void mark(ServerLevel level, Run r, int floor) {
        var s = Save.get(level);
        var t = s.d.getCompound(r.key());
        t.putInt("andar", floor);
        t.putLong("quando", level.getGameTime());
        s.d.put(r.key(), t);
        s.setDirty();
    }

    @SubscribeEvent static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 5 != 1 || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        var seen = new HashMap<NaturalIslands.Island, List<ServerPlayer>>();
        for (var p : level.players()) { var i = here(level, p.getX(), p.getZ()); if (i != null) seen.computeIfAbsent(i, k -> new ArrayList<>()).add(p); }
        for (var e : seen.entrySet()) step(level, run(level, e.getKey()), e.getValue());
        // Ninguem por perto: o andar em curso recomeca do zero.
        RUNS.values().removeIf(r -> { if (seen.containsKey(r.island)) return false; dismiss(level, r); r.reset(); return true; });
    }

    private static void dismiss(ServerLevel level, Run r) { for (var id : r.foes) if (level.getEntity(id) instanceof Mob m) m.discard(); r.foes.clear(); if (r.boss != null && level.getEntity(r.boss) instanceof Mob m) m.discard(); }

    private static void step(ServerLevel level, Run r, List<ServerPlayer> all) {
        int done = cleared(level, r);
        people(level, r);
        // Tres dias depois de alguem chegar ao fim a arvore se fecha e pode ser vencida de novo.
        if (done >= BOSS && level.getGameTime() - Save.get(level).d.getCompound(r.key()).getLong("quando") > 72000 && all.stream().noneMatch(p -> p.getY() > r.p.gy + 15)) {
            boolean ready = r.p.lids.stream().flatMap(List::stream).allMatch(level::isLoaded) && r.p.door.stream().allMatch(level::isLoaded);
            if (ready) {
                for (int i = 1; i < r.p.lids.size(); i++) if (i != VILLAGE) for (var b : r.p.lids.get(i)) if (level.getBlockState(b).isAir()) level.setBlock(b, AMBER, 2);
                for (var b : r.p.door) if (level.getBlockState(b).isAir()) level.setBlock(b, AMBER, 2);
                for (var b : r.p.lamps) if (level.getBlockState(b).is(Blocks.REDSTONE_LAMP)) level.setBlock(b, Blocks.REDSTONE_LAMP.defaultBlockState(), 18);
                mark(level, r, 0);
                r.reset();
                done = 0;
            }
        }
        for (var p : all) lift(level, r, p, done);
        if (r.floor < 0) {
            for (var p : all) for (int i = 1; i < r.p.rooms.length; i++) if (i != VILLAGE && i > done && (i == done + 1 || i == 8 && done == 6) && fit(p) && r.p.rooms[i].in(p.getX(), p.getY(), p.getZ()) && Math.hypot(p.getX() - r.p.rooms[i].x, p.getZ() - r.p.rooms[i].z) < r.p.rooms[i].r - 5) { begin(level, r, i, all); return; }
            return;
        }
        var room = r.p.rooms[r.floor];
        var inside = all.stream().filter(p -> room.in(p.getX(), p.getY(), p.getZ())).toList();
        for (var p : List.copyOf(r.bar.getPlayers())) if (!inside.contains(p)) r.bar.removePlayer(p);
        for (var p : inside) r.bar.addPlayer(p);
        // Todos cairam ou sairam: vinte segundos e tudo recomeca.
        if (inside.stream().noneMatch(SmpLifeTower::fit)) { if ((r.idle += 5) > 400) { dismiss(level, r); r.reset(); } return; }
        r.idle = 0;
        r.clock += 5;
        r.foes.removeIf(id -> !(level.getEntity(id) instanceof LivingEntity l) || !l.isAlive());
        // Bicho preso na parede volta para o meio.
        for (var id : r.foes) if (level.getEntity(id) instanceof Mob m && !room.in(m.getX(), m.getY(), m.getZ())) m.teleportTo(room.x + .5, room.y + 1, room.z + .5);
        play(level, r, room, inside);
    }

    private static boolean fit(ServerPlayer p) { return !p.isSpectator() && p.isAlive() && FbPerson.of(p).state().isEmpty() && (!p.isCreative() || !System.getProperty("tpirateswg.roteiro", "").isEmpty()); }

    private static void begin(ServerLevel level, Run r, int floor, List<ServerPlayer> all) {
        r.reset();
        r.floor = floor;
        r.bar.setName(Component.literal(floor + "º andar · " + NAMES[floor]));
        r.bar.setColor(floor == BOSS ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.GREEN);
        r.bar.setProgress(1);
        for (var p : all) if (r.p.rooms[floor].in(p.getX(), p.getY(), p.getZ())) {
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(HINTS[floor])));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(NAMES[floor]).withStyle(ChatFormatting.GREEN)));
        }
        var room = r.p.rooms[floor];
        level.playSound(null, room.x, room.y, room.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3, .6f);
    }

    private static void foe(ServerLevel level, Run r, String type, String name, double hp, double damage, double scale) {
        var room = r.p.rooms[r.floor];
        for (int t = 0; t < 12; t++) {
            var at = room.at(level.random.nextDouble() * Math.TAU, 4 + level.random.nextDouble() * (room.r - 11));
            if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty() || !level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty() || level.getNearestPlayer(at.getX(), at.getY(), at.getZ(), 4, false) != null) continue;
            var e = SmpRemake.summon(level, new SmpSculpt.Mob(at, type, name, hp, damage, scale, TAG));
            if (e == null) return;
            r.foes.add(e.getUUID());
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()), at.getX() + .5, at.getY() + .3, at.getZ() + .5, 30, .4, .3, .4, .1);
            if (e instanceof Mob m) m.setTarget(level.getNearestPlayer(m, 40));
            return;
        }
    }

    private static void play(ServerLevel level, Run r, Room room, List<ServerPlayer> inside) {
        int crowd = 2 * (inside.size() - 1);
        switch (r.floor) {
            case 1, 2, 8 -> {
                int waves = 3;
                if (r.foes.isEmpty()) {
                    if (r.phase == waves) { win(level, r, inside); return; }
                    r.phase++;
                    int n = 3 + r.phase + crowd;
                    for (int i = 0; i < n; i++) switch (r.floor) {
                        case 1 -> foe(level, r, i % 3 == 2 ? "luminous_monsters:dark_oak_skeleton|minecraft:skeleton" : "luminous_monsters:dark_oak_zombie|minecraft:zombie", null, 26, 5, 1);
                        case 2 -> foe(level, r, i == 0 && r.phase == 3 ? "minecraft:spider" : "minecraft:cave_spider", i == 0 && r.phase == 3 ? "Mãe do ninho" : null, i == 0 && r.phase == 3 ? 90 : 18, i == 0 && r.phase == 3 ? 9 : 4, i == 0 && r.phase == 3 ? 2.2 : 1);
                        default -> foe(level, r, i == 0 ? "luminous_beasts:woodland_witch_doctor|minecraft:witch" : i % 2 == 0 ? "mowziesmobs:umvuthana_raptor|minecraft:vindicator" : "luminous_monsters:cherry_skeleton|minecraft:stray", null, i == 0 ? 80 : 40, i == 0 ? 10 : 8, i == 0 ? 1.3 : 1);
                    }
                    r.need = r.foes.size();
                    level.playSound(null, room.x, room.y, room.z, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 3, 1.3f);
                }
                r.bar.setProgress(Mth.clamp((waves - r.phase + r.foes.size() / (float) Math.max(1, r.need)) / waves, 0, 1));
            }
            case 3 -> {
                if (r.phase == 0) { r.phase = 1; song(level, r, 3); }
                if (r.playing && r.clock % 15 == 0) {
                    if (r.played < r.tune.size()) ring(level, r, r.tune.get(r.played++));
                    else { r.playing = false; for (var p : inside) p.displayClientMessage(Component.literal("Sua vez.").withStyle(ChatFormatting.GREEN), true); r.clock = 1; }
                }
                // Demorou: a arvore canta de novo.
                if (!r.playing && r.clock > 400) { r.heard = 0; r.played = 0; r.playing = true; r.clock = 0; }
                r.bar.setProgress(Mth.clamp((r.phase - 1) / 3f + r.heard / (3f * Math.max(1, r.tune.size())), 0, 1));
                if (r.phase > 3) win(level, r, inside);
            }
            case 4 -> {
                int total = 1400;
                if (r.clock % 100 == 5 && r.foes.size() < 6 + crowd * 2 && r.clock < total - 100) foe(level, r, new String[]{"mowziesmobs:foliaath|minecraft:zombie", "luminous_monsters:swamp_zombie|minecraft:zombie", "minecraft:bogged", "luminous_monsters:savanna_skeleton|minecraft:skeleton"}[level.random.nextInt(4)], null, 28, 6, 1);
                if (r.clock % 40 == 0) level.sendParticles(ParticleTypes.HAPPY_VILLAGER, room.x + .5, room.y + 4, room.z + .5, 10 + r.clock / 40, 1, .8, 1, .1);
                r.bar.setProgress(Mth.clamp(r.clock / (float) total, 0, 1));
                if (r.clock >= total) { dismiss(level, r); win(level, r, inside); }
            }
            case 5 -> {
                if (r.phase == 0) { r.phase = 1; foe(level, r, "brazil_legends:mapinguari|minecraft:ravager", "Mapinguari", 220 + 90 * crowd / 2.0, 13, 1.5); if (r.foes.isEmpty()) r.phase = 0; }
                else if (r.foes.isEmpty()) { win(level, r, inside); return; }
                for (var id : r.foes) if (level.getEntity(id) instanceof LivingEntity l && l.getHealth() > 0 && l.hasCustomName()) r.bar.setProgress(Mth.clamp(l.getHealth() / l.getMaxHealth(), 0, 1));
                if (r.clock % 300 == 0 && r.foes.size() < 4) foe(level, r, "minecraft:wolf|luminous_monsters:dark_oak_zombie", null, 24, 5, 1);
            }
            case 6 -> {
                for (var p : inside) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, false));
                long lit = r.p.lamps.stream().filter(b -> level.getBlockState(b).getOptionalValue(BlockStateProperties.LIT).orElse(false)).count();
                for (var b : r.p.lamps) if (level.random.nextInt(4) == 0) level.sendParticles(ParticleTypes.WAX_ON, b.getX() + .5, b.getY() + 1.4, b.getZ() + .5, 1, .4, .4, .4, .01);
                if (r.clock % 160 == 0 && r.foes.size() < 5 + crowd) foe(level, r, "luminous_beasts:shadow|minecraft:enderman", null, 30, 7, 1);
                r.bar.setProgress(lit / 6f);
                if (lit >= 6) { dismiss(level, r); win(level, r, inside); }
            }
            case BOSS -> heart(level, r, room, inside, crowd);
            default -> { }
        }
    }

    private static void song(ServerLevel level, Run r, int notes) { r.tune.clear(); for (int i = 0; i < notes; i++) r.tune.add(level.random.nextInt(5)); r.heard = r.played = 0; r.playing = true; r.clock = 0; }

    private static void ring(ServerLevel level, Run r, int k) {
        var b = r.p.bells.get(k);
        level.playSound(null, b, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.RECORDS, 3, (float) Math.pow(2, new int[]{-5, -1, 2, 4, 7}[k] / 12.0));
        level.sendParticles(ParticleTypes.GLOW, b.getX() + .5, b.getY() + .8, b.getZ() + .5, 40, .4, .6, .4, .1);
        level.sendParticles(ParticleTypes.END_ROD, b.getX() + .5, b.getY() + 1, b.getZ() + .5, 16, .1, 1.6, .1, .02);
    }

    // ---------------------------------------------------------------- o coracao

    private static void heart(ServerLevel level, Run r, Room room, List<ServerPlayer> inside, int crowd) {
        if (r.boss == null) {
            r.foes.clear();
            var e = SmpRemake.summon(level, new SmpSculpt.Mob(new BlockPos(room.x, room.y + 1, room.z), "luminous_beasts:tree_ent|luminousworld:tree_ent|minecraft:iron_golem", "O Coração da Árvore", 420 + 160 * crowd / 2.0, 15, 1.9, TAG));
            if (!(e instanceof Mob m)) { win(level, r, inside); return; }
            r.boss = m.getUUID();
            m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            if (inside.size() > 0) m.setTarget(inside.getFirst());
            level.playSound(null, room.x, room.y, room.z, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 4, .7f);
            return;
        }
        if (!(level.getEntity(r.boss) instanceof Mob m) || !m.isAlive()) { win(level, r, inside); return; }
        float life = m.getHealth() / m.getMaxHealth();
        r.bar.setProgress(Mth.clamp(life, 0, 1));
        if (!room.in(m.getX(), m.getY(), m.getZ())) m.teleportTo(room.x + .5, room.y + 1, room.z + .5);
        // Raizes: o chao brilha um segundo e meio antes de subir.
        int beat = life < .33 ? 100 : life < .66 ? 140 : 180, t = r.clock % beat;
        if (t == 0) { SPOTS.clear(); for (var p : inside) if (fit(p)) SPOTS.add(p.blockPosition()); for (int i = 0; i < (life < .66 ? 5 : 3); i++) SPOTS.add(room.at(level.random.nextDouble() * 6.28, level.random.nextDouble() * (room.r - 4))); }
        if (t <= 30) for (var b : SPOTS) for (int k = 0; k < 16; k++) level.sendParticles(ParticleTypes.COMPOSTER, b.getX() + .5 + 2.6 * Math.cos(k * .3927), room.y + 1.15, b.getZ() + .5 + 2.6 * Math.sin(k * .3927), 1, 0, 0, 0, 0);
        if (t == 30) for (var b : SPOTS) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()), b.getX() + .5, room.y + 1.5, b.getZ() + .5, 120, 1.4, 1.2, 1.4, .3);
            level.playSound(null, b, SoundEvents.MANGROVE_ROOTS_BREAK, SoundSource.HOSTILE, 2, .5f);
            for (var p : inside) if (fit(p) && Math.hypot(p.getX() - b.getX() - .5, p.getZ() - b.getZ() - .5) < 2.7 && p.getY() < room.y + 3) { p.hurt(level.damageSources().mobAttack(m), 11); p.push(0, .85, 0); p.hurtMarked = true; }
        }
        // Dois terços e um terço: chama as mudas e se cura enquanto elas viverem.
        if (r.phase == 0 && life < .66 || r.phase == 1 && life < .33) {
            r.phase++;
            for (int i = 0; i < 4 + crowd; i++) foe(level, r, "mowziesmobs:baby_foliaath|luminous_monsters:dark_oak_zombie|minecraft:zombie", "Muda", 30, 6, 1.2);
            for (var p : inside) p.displayClientMessage(Component.literal("As mudas estão alimentando o Coração! Corte todas.").withStyle(ChatFormatting.RED), true);
            level.playSound(null, room.x, room.y, room.z, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 3, .7f);
        }
        if (!r.foes.isEmpty() && r.clock % 20 == 0) {
            m.heal(3 * r.foes.size());
            for (var id : r.foes) if (level.getEntity(id) instanceof LivingEntity l) { var d = m.position().add(0, 2, 0).subtract(l.position()); for (int k = 0; k < 10; k++) level.sendParticles(ParticleTypes.HAPPY_VILLAGER, l.getX() + d.x * k / 10, l.getY() + 1 + d.y * k / 10, l.getZ() + d.z * k / 10, 1, 0, 0, 0, 0); }
        }
    }
    private static final List<BlockPos> SPOTS = new ArrayList<>();

    // ---------------------------------------------------------------- vitoria

    private static void melt(ServerLevel level, List<BlockPos> cells) {
        for (var b : cells) if (level.isLoaded(b) && level.getBlockState(b).is(Blocks.ORANGE_STAINED_GLASS)) { level.setBlock(b, AIR, 3); level.sendParticles(ParticleTypes.FALLING_HONEY, b.getX() + .5, b.getY() + .4, b.getZ() + .5, 5, .4, .3, .4, 0); }
        if (!cells.isEmpty()) level.playSound(null, cells.getFirst(), SoundEvents.HONEY_BLOCK_BREAK, SoundSource.BLOCKS, 3, .6f);
    }

    private static void win(ServerLevel level, Run r, List<ServerPlayer> inside) {
        int f = r.floor;
        if (f < BOSS) melt(level, r.p.lids.get(f)); else melt(level, r.p.door);
        mark(level, r, f);
        double tier = SmpTough.tier(level, r.island.x(), r.island.z());
        for (var p : inside) {
            FbMoney.give(p, (int) (250 * f * (1 + tier / 3)));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(f == BOSS ? "A árvore respira de novo." : f == 6 ? "Há vozes lá em cima." : "O âmbar derreteu. Suba.")));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(f == BOSS ? "O Coração descansa" : "Andar vencido").withStyle(ChatFormatting.GOLD)));
            level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1, .8f);
            FbHorizon.deed(p, f == 3 || f == 6 ? FbPerson.Path.EXPLORADOR : FbPerson.Path.COMBATENTE, "arvore/" + f, f == BOSS ? 30 : 4 + f, f == BOSS ? "Venci o Coração da Árvore da Vida." : "Passei do " + f + "º andar da Árvore da Vida: " + NAMES[f] + ".");
            var mem = p.getPersistentData();
            mem.putInt("fb_arvore", Math.max(mem.getInt("fb_arvore"), f));
            if (f == BOSS && !mem.getBoolean("fb_semente")) {
                mem.putBoolean("fb_semente", true);
                var s = new ItemStack(FbItems.SEED.get());
                if (!p.getInventory().add(s)) p.drop(s, false);
            }
        }
        r.reset();
    }

    // ---------------------------------------------------------------- povo, elevador e regras

    private static final String[] JOBS = {"farmer", "librarian", "fletcher", "cleric", "butcher", "cartographer", "toolsmith", "leatherworker", "none", "mason"};

    private static void people(ServerLevel level, Run r) {
        if (level.getGameTime() % 40 != 1) return;
        var s = Save.get(level);
        var t = s.d.getCompound(r.key());
        var been = t.getCompound("gente");
        var homes = r.p.homes;
        var hall = r.p.rooms[VILLAGE]; var base = r.p.rooms[0];
        int n = 0;
        var rng = new SplittableRandom(r.p.salt ^ level.getGameTime());
        // Personagens fixos: quem explica embaixo e quem recebe em cima.
        var folk = new Object[][]{{SmpNpcEntity.Role.ARQUEOLOGA, base.at(4, 11)}, {SmpNpcEntity.Role.VIGIA, base.at(5.3, 12)}, {SmpNpcEntity.Role.TAVERNEIRA, hall.at(.4, 8)}, {SmpNpcEntity.Role.BARDO, hall.at(3.2, 6)}, {SmpNpcEntity.Role.MERCADOR, hall.at(4.6, 9)}, {SmpNpcEntity.Role.CAPITAO, hall.at(2, 9)}};
        boolean changed = false;
        for (var f : folk) {
            String k = "n" + n++;
            var at = (BlockPos) f[1];
            if (been.contains(k) || !level.isLoaded(at) || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at))) continue;
            if (SmpNpcs.place(level, at, (SmpNpcEntity.Role) f[0], rng) != null) { been.putBoolean(k, true); changed = true; }
        }
        if (homes.isEmpty()) { t.put("gente", been); s.d.put(r.key(), t); return; }
        for (int i = 0; i < homes.size() * 2 && !changed; i++) {
            String k = "m" + i;
            var at = homes.get(i / 2);
            if (been.contains(k) || !level.isLoaded(at) || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(at))) continue;
            var spot = SmpNpcs.free(level, at, EntityType.VILLAGER, rng, 40);
            if (spot == null || spot.getY() < at.getY() - 3) continue;
            var e = EntityType.loadEntityRecursive(SmpLife.villager(spot.getX(), spot.getY(), spot.getZ(), "jungle", JOBS[Math.floorMod(i * 7 + (int) r.p.salt, JOBS.length)], i % 7 == 6), level, x -> { x.moveTo(spot.getX() + .5, spot.getY(), spot.getZ() + .5, rng.nextInt(360), 0); return x; });
            if (e != null) level.addFreshEntity(e);
            been.putBoolean(k, true);
            changed = true;
        }
        if (changed) { t.put("gente", been); s.d.put(r.key(), t); s.setDirty(); }
    }

    private static void lift(ServerLevel level, Run r, ServerPlayer p, int done) {
        var mem = p.getPersistentData();
        int from = -1;
        for (int i : new int[]{0, VILLAGE, BOSS}) if (p.blockPosition().distManhattan(pad(r.p, i)) <= 1) from = i;
        if (from < 0) { mem.remove("fb_seiva"); return; }
        int best = Math.max(mem.getInt("fb_arvore"), 0), to = from == 0 ? best >= BOSS && done >= BOSS ? BOSS : best >= 6 ? VILLAGE : -1 : 0;
        if (to < 0) { if (level.getGameTime() % 60 == 1) p.displayClientMessage(Component.literal("A seiva só leva quem já chegou à copa."), true); return; }
        if (!p.isShiftKeyDown()) { mem.remove("fb_seiva"); p.displayClientMessage(Component.literal(to == 0 ? "Agache para descer com a seiva" : "Agache para subir com a seiva"), true); return; }
        int held = mem.getInt("fb_seiva") + 5;
        mem.putInt("fb_seiva", held);
        level.sendParticles(ParticleTypes.FALLING_HONEY, p.getX(), p.getY() + 2, p.getZ(), 12, .5, .5, .5, 0);
        if (held < 30) return;
        mem.remove("fb_seiva");
        var at = pad(r.p, to);
        p.teleportTo(level, at.getX() + .5, at.getY() + .1, at.getZ() + .5, p.getYRot(), 0);
        p.setShiftKeyDown(false);
        level.playSound(null, at, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 2, 1.4f);
        // Quem sobe pela seiva ja venceu ate ali: a arvore lembra.
        if (to == VILLAGE && done < 6) { for (int i = 1; i <= 6; i++) melt(level, r.p.lids.get(i)); mark(level, r, 6); r.reset(); }
    }

    private static Run around(net.minecraft.world.level.LevelAccessor l, BlockPos at) {
        if (!(l instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return null;
        var i = here(level, at.getX(), at.getZ());
        if (i == null) return null;
        var r = run(level, i);
        for (int k = 1; k < r.p.rooms.length; k++) { var m = r.p.rooms[k]; if (at.getY() > m.y - 5 && at.getY() < m.y + 20 && Math.hypot(at.getX() - m.x, at.getZ() - m.z) < m.r + 7) return r; }
        return null;
    }

    @SubscribeEvent static void broken(BlockEvent.BreakEvent e) {
        if (e.getPlayer().isCreative() || around(e.getLevel(), e.getPos()) == null || e.getState().is(Blocks.COBWEB)) return;
        e.setCanceled(true);
        e.getPlayer().displayClientMessage(Component.literal("A madeira viva se fecha sozinha."), true);
    }

    @SubscribeEvent static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.isCreative() || around(e.getLevel(), e.getPos()) == null) return;
        e.setCanceled(true);
        p.displayClientMessage(Component.literal("A madeira viva não aceita nada que não seja dela."), true);
    }

    @SubscribeEvent static void use(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        var b = e.getLevel().getBlockState(e.getPos());
        if (!b.is(Blocks.BELL) && !b.is(Blocks.REDSTONE_LAMP)) return;
        var level = p.serverLevel();
        var r = around(level, e.getPos());
        if (r == null) return;
        if (r.floor == 6 && b.is(Blocks.REDSTONE_LAMP) && r.p.lamps.contains(e.getPos())) {
            e.setCanceled(true);
            if (b.getValue(BlockStateProperties.LIT)) return;
            level.setBlock(e.getPos(), b.setValue(BlockStateProperties.LIT, true), 18);
            level.playSound(null, e.getPos(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.5f, 1.2f);
            foe(level, r, "luminous_beasts:shadow|minecraft:enderman", null, 30, 7, 1);
        } else if (r.floor == 3 && r.p.bells.contains(e.getPos())) {
            e.setCanceled(true);
            if (r.playing) { p.displayClientMessage(Component.literal("Escute primeiro."), true); return; }
            int k = r.p.bells.indexOf(e.getPos());
            ring(level, r, k);
            r.clock = 1;
            if (r.tune.isEmpty()) return;
            if (r.tune.get(r.heard) == k) { if (++r.heard == r.tune.size()) { r.phase++; if (r.phase <= 3) { p.displayClientMessage(Component.literal("Certo! Agora mais comprida.").withStyle(ChatFormatting.GREEN), true); song(level, r, 2 + r.phase); r.clock = -20; } } }
            else {
                p.displayClientMessage(Component.literal("Nota errada. A mata respondeu.").withStyle(ChatFormatting.RED), true);
                for (int i = 0; i < 2; i++) foe(level, r, "luminous_monsters:cherry_zombie|minecraft:zombie", null, 24, 5, 1);
                r.heard = r.played = 0; r.playing = true; r.clock = -20;
            }
        }
    }

    /** Semente da Vida: quem a carrega nao cai na primeira vez. Brota de novo depois de vinte minutos. */
    static boolean seed(ServerPlayer p) {
        var mem = p.getPersistentData();
        long now = p.serverLevel().getGameTime();
        if (mem.getLong("fb_semente_volta") > now || !p.getInventory().contains(s -> s.is(FbItems.SEED.get()))) return false;
        mem.putLong("fb_semente_volta", now + 24000);
        p.getCooldowns().addCooldown(FbItems.SEED.get(), 24000);
        p.setHealth(p.getMaxHealth() * .5f);
        p.clearFire();
        p.invulnerableTime = 60;
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 1));
        p.serverLevel().sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY() + 1.5, p.getZ(), 90, 1.2, 1, 1.2, .1);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1, 1.4f);
        p.displayClientMessage(Component.literal("A Semente da Vida brotou no seu lugar.").withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    // ---------------------------------------------------------------- teste

    /** torre <andar>: leva ao andar e diz onde ele esta. torre vence: conclui o andar em curso. */
    static String qa(ServerPlayer p, String what) {
        var level = p.serverLevel();
        var island = ((NaturalChunkGenerator) level.getChunkSource().getGenerator()).naturalBiomes().chart().findSite(ID).island();
        var r = run(level, island);
        if (what.equals("vence")) { if (r.floor < 0) return "nenhum andar em curso"; int f = r.floor; dismiss(level, r); win(level, r, List.of(p)); return "venceu " + f; }
        if (what.equals("estado")) return "andar " + r.floor + " fase " + r.phase + " bichos " + r.foes.size() + " vencido " + cleared(level, r) + " casas " + r.p.homes.size() + " relogio " + r.clock;
        if (what.startsWith("casa")) { var h = r.p.homes.get(Integer.parseInt(what.substring(4).trim())); p.teleportTo(level, h.getX() + .5, h.getY() + 14, h.getZ() - 15.5, 0, 38); return "casa " + h; }
        int f = Integer.parseInt(what);
        var m = r.p.rooms[f];
        p.teleportTo(level, m.x + .5, m.y + 1, m.z - m.r + 7.5, 0, 0);
        return "andar " + f + " " + m;
    }
}
