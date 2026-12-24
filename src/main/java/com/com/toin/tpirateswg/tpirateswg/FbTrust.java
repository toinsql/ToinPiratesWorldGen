package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Confianca entre a pessoa e o navio: cresce com o tempo de mar juntos. O navio e reconhecido pela silhueta vista de cima, de lado e de frente,
 * entao mexer por dentro nao muda nada e reformas pequenas sao aceitas; um navio com outra forma e outro navio.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class FbTrust {
    static final int[] STEPS = {600, 1800, 4500, 9000, 18000};
    static final String[] NAMES = {"estranhos", "conhecidos", "companheiros", "leais", "irmãos de mar", "uma alma só"};
    private static final String[] WORDS = {"", "Vocês já se conhecem. Ele responde mais rápido ao leme.", "Ele aguenta melhor as pancadas quando você está a bordo.", "Ele se endireita sozinho nas ondas para não derrubar você.",
            "Poucos barcos correm assim. Ele corre por você.", "Você ouviu marteladas no porão? Não havia ninguém lá. O casco vai se remendar sozinho."};
    private static final int GRID = 48, CELL = 2;
    private static final Map<UUID, Long> CHECKED = new HashMap<>();
    /** Navio: nivel de quem esta a bordo e ate quando vale. */
    private static final Map<UUID, long[]> ABOARD = new HashMap<>();
    private static final boolean SABLE = ModList.get().isLoaded("sable");

    private FbTrust() {}

    static int level(int seconds) { int n = 0; while (n < STEPS.length && seconds >= STEPS[n]) n++; return n; }
    static int level(UUID ship, long now) { var v = ABOARD.get(ship); return v == null || v[1] < now ? 0 : (int) v[0]; }

    @SubscribeEvent static void tick(PlayerTickEvent.Post e) {
        if (!SABLE || !(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || (p.tickCount + p.getId()) % 20 != 0 || !SmpNpcs.smp(p.level())) return;
        Ships.second(p);
    }

    static UUID ship(ServerPlayer p) { if (!SABLE) return null; var s = FbShips.on(p); return s == null ? null : Ships.id(s); }

    /** O casco de quem confia segura parte das pancadas. Chamado pelo mod de avaria. */
    public static boolean holds(ServerLevel level, BlockPos pos) { return SABLE && Ships.holds(level, pos); }

    // ---- Forma ------------------------------------------------------------------------------------

    /** Tres silhuetas: de cima (x,z), de lado (x,y) e de frente (z,y). */
    record Shape(BitSet top, BitSet side, BitSet front) {
        CompoundTag save() { var t = new CompoundTag(); t.putLongArray("c", top.toLongArray()); t.putLongArray("l", side.toLongArray()); t.putLongArray("f", front.toLongArray()); return t; }
        static Shape read(CompoundTag t) { return new Shape(BitSet.valueOf(t.getLongArray("c")), BitSet.valueOf(t.getLongArray("l")), BitSet.valueOf(t.getLongArray("f"))); }
        /** 0 nada a ver, 1 igual; tenta as quatro direcoes, porque o navio pode ter sido montado virado. */
        double like(Shape o) {
            double best = 0;
            for (int r = 0; r < 4; r++) {
                var t = new BitSet();
                for (int i = o.top.nextSetBit(0); i >= 0; i = o.top.nextSetBit(i + 1)) {
                    int x = i % GRID, z = i / GRID, m = GRID - 1;
                    int nx = r == 0 ? x : r == 1 ? m - z : r == 2 ? m - x : z, nz = r == 0 ? z : r == 1 ? x : r == 2 ? m - z : m - x;
                    t.set(nz * GRID + nx);
                }
                var s = r == 0 ? o.side : r == 1 ? flip(o.front) : r == 2 ? flip(o.side) : o.front;
                var f = r == 0 ? o.front : r == 1 ? o.side : r == 2 ? flip(o.front) : flip(o.side);
                best = Math.max(best, share(top, t) * .5 + share(side, s) * .25 + share(front, f) * .25);
            }
            return best;
        }
        private static BitSet flip(BitSet b) { var out = new BitSet(); for (int i = b.nextSetBit(0); i >= 0; i = b.nextSetBit(i + 1)) out.set(i / GRID * GRID + GRID - 1 - i % GRID); return out; }
        /** Parte em comum, na melhor posicao: um mastro novo desloca o centro e nao pode virar outro navio por isso. */
        private static double share(BitSet a, BitSet b) {
            double best = 0;
            for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) {
                int both = 0;
                for (int i = b.nextSetBit(0); i >= 0; i = b.nextSetBit(i + 1)) {
                    int x = i % GRID + dx, y = i / GRID + dy;
                    if (x >= 0 && y >= 0 && x < GRID && y < GRID && a.get(y * GRID + x)) both++;
                }
                best = Math.max(best, (double) both / Math.max(1, a.cardinality() + b.cardinality() - both));
            }
            return best;
        }
    }

    static Shape draw(List<int[]> cells) {
        double sx = 0, sy = 0, sz = 0;
        for (var c : cells) { sx += c[0]; sy += c[1]; sz += c[2]; }
        int n = Math.max(1, cells.size()), half = GRID / 2 * CELL;
        int ox = (int) Math.round(sx / n) - half, oy = (int) Math.round(sy / n) - half, oz = (int) Math.round(sz / n) - half;
        var top = new BitSet(); var side = new BitSet(); var front = new BitSet();
        for (var c : cells) {
            int x = Math.clamp((c[0] - ox) / CELL, 0, GRID - 1), y = Math.clamp((c[1] - oy) / CELL, 0, GRID - 1), z = Math.clamp((c[2] - oz) / CELL, 0, GRID - 1);
            top.set(z * GRID + x); side.set(y * GRID + x); front.set(y * GRID + z);
        }
        return new Shape(top, side, front);
    }

    // ---- Navios ------------------------------------------------------------------------------------

    private static final class Ships {
        static List<int[]> cells(ServerSubLevel ship) {
            var out = new java.util.ArrayList<int[]>();
            var plot = ship.getPlot();
            var a = plot.getChunkMin(); var b = plot.getChunkMax();
            for (int x = a.x; x <= b.x; x++) for (int z = a.z; z <= b.z; z++) {
                var holder = plot.getChunkHolder(plot.toLocal(new ChunkPos(x, z)));
                if (holder == null || holder.getChunk() == null) continue;
                var chunk = holder.getChunk();
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    var s = chunk.getSection(i);
                    if (!s.hasOnlyAir()) for (int k = 0; k < 4096; k++) if (!s.getBlockState(k & 15, k >> 8, k >> 4 & 15).isAir())
                        out.add(new int[]{(x << 4) + (k & 15), (chunk.getSectionYFromSectionIndex(i) << 4) + (k >> 8), (z << 4) + (k >> 4 & 15)});
                }
            }
            return out;
        }

        private static CompoundTag find(ListTag all, UUID id) { for (var t : all) if (((CompoundTag) t).getUUID("id").equals(id)) return (CompoundTag) t; return null; }

        static void second(ServerPlayer p) {
            var ship = FbShips.Hull.of(p);
            if (ship == null) return;
            long now = p.level().getGameTime();
            var id = ship.getUniqueId();
            var me = FbPerson.of(p);
            var all = me.d.getList("navios", Tag.TAG_COMPOUND);
            var mine = find(all, id);
            var key = new UUID(id.getMostSignificantBits() ^ p.getUUID().getMostSignificantBits(), id.getLeastSignificantBits() ^ p.getUUID().getLeastSignificantBits());
            if (mine == null || CHECKED.getOrDefault(key, -9999L) + 3600 < now) { CHECKED.put(key, now); mine = check(p, ship, all, mine); if (mine == null) return; me.d.put("navios", all); }
            boolean sailing = FbShips.Hull.steering(p) || ship.latestLinearVelocity.lengthSquared() > .6;
            int was = mine.getInt("s"), s = was + (sailing ? 3 : 1);
            // Conta em tercos de segundo: parado no porto vale um terco do tempo de mar.
            mine.putInt("s", s);
            int old = level(was / 3), n = level(s / 3);
            me.d.putInt("navio_nivel", n);
            if (n > old) {
                me.touch(false);
                FbRoles.tell(p, "Você e o navio agora são " + NAMES[n] + ". " + WORDS[n]);
                p.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, .8f, 1.3f);
                FbHorizon.deed(p, FbPerson.Path.NAVEGADOR, "navio/" + n, 6 + n * 6, "Eu e meu navio somos " + NAMES[n] + ".");
            }
            for (var part : FbShips.Hull.parts(ship)) {
                var v = ABOARD.get(part.getUniqueId());
                if (v == null || v[1] < now || v[0] <= n) ABOARD.put(part.getUniqueId(), new long[]{n, now + 45});
            }
            boolean king = FbKings.king(p, FbPerson.Role.CARPINTEIRO), divine = FbRelics.divine(p.serverLevel(), id);
            if (king) for (var part : FbShips.Hull.parts(ship)) ABOARD.put(part.getUniqueId(), new long[]{9, now + 45});
            if ((king || divine) && n < 5 && now % 200 < 20) spirit(p, ship);
            if (n >= 3 && FbShips.Hull.steering(p)) FbShips.Hull.calm(p);
            if (n >= 5 && now % 800 < 20) spirit(p, ship);
        }

        private static CompoundTag check(ServerPlayer p, ServerSubLevel ship, ListTag all, CompoundTag mine) {
            var cells = cells(ship);
            if (cells.size() < 30) return null;
            var shape = draw(cells);
            if (mine != null) {
                double same = shape.like(Shape.read(mine.getCompound("forma")));
                if (same >= .7) { mine.put("forma", shape.save()); return mine; }
                if (same >= .45) {
                    mine.putInt("s", mine.getInt("s") * 7 / 10);
                    mine.put("forma", shape.save());
                    FbRoles.tell(p, "O navio estranhou a reforma. Parte da confiança se perdeu.");
                    return mine;
                }
                all.remove(mine);
                FbRoles.tell(p, "De fora, este já não é o mesmo navio. Vocês vão ter que se conhecer de novo.");
            } else {
                // Desmontado e montado outra vez ganha outro numero, mas a silhueta entrega quem ele e.
                CompoundTag best = null;
                double top = .7;
                var here = FbYard.present(p.serverLevel());
                for (var t : all) { var c = (CompoundTag) t; if (here.contains(c.getUUID("id"))) continue; double k = shape.like(Shape.read(c.getCompound("forma"))); if (k >= top) { top = k; best = c; } }
                if (best != null) { best.putUUID("id", ship.getUniqueId()); best.put("forma", shape.save()); return best; }
            }
            var t = new CompoundTag();
            t.putUUID("id", ship.getUniqueId());
            t.put("forma", shape.save());
            all.add(t);
            // Guarda os cinco navios com mais historia.
            while (all.size() > 5) { int worst = 0; for (int i = 0; i < all.size() - 1; i++) if (all.getCompound(i).getInt("s") < all.getCompound(worst).getInt("s")) worst = i; all.remove(worst); }
            return t;
        }

        static UUID id(Object ship) { return ((ServerSubLevel) ship).getUniqueId(); }

        static boolean holds(ServerLevel level, BlockPos pos) {
            var s = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, pos);
            if (s == null) return false;
            int n = level(s.getUniqueId(), level.getGameTime());
            if (n >= 9 || FbRelics.divine(level, s.getUniqueId())) return true;
            return n >= 2 && level.random.nextFloat() < n * .13f;
        }

        /** O espirito do navio: um remendo de cada vez, quando ninguem esta olhando. */
        private static void spirit(ServerPlayer p, ServerSubLevel ship) {
            for (var part : FbShips.Hull.parts(ship)) {
                BlockPos at = FbYard.patchOne(p.serverLevel(), part);
                if (at == null) continue;
                var w = part.logicalPose().transformPosition(new org.joml.Vector3d(at.getX() + .5, at.getY() + .5, at.getZ() + .5));
                p.serverLevel().playSound(null, w.x, w.y, w.z, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.2f, .7f);
                p.serverLevel().sendParticles(ParticleTypes.SOUL, w.x, w.y + .4, w.z, 8, .4, .4, .4, .02);
                return;
            }
        }
    }
}
