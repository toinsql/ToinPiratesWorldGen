package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Gente nas ilhas (autor 24/12). Povoados com ruas que seguem o relevo e casas prontas dos mods instalados, viradas para a rua;
 * fora deles, santuarios, acampamentos, placas de seta, sinais no chao e bilhetes nas arvores.
 * Cada peca cabe num chunk, entao nada depende de chunk vizinho. Estilo e tamanho por ilha em tools/conteudo/vida.txt.
 */
final class SmpLife {
    private record Kind(String e, int n) {}
    private record File(Map<String, List<String>> estilos, Map<String, Kind> ilhas) {}
    private static final File DATA = new Gson().fromJson(SmpGrades.read("vida"), new TypeToken<File>() {}.getType());
    record Town(int x, int z, double r, String style, int level, long salt) {}
    private record Cell(int x, int y, int z, BlockState s, CompoundTag nbt) {}
    /** ground = camada que encosta no chao; door = casa logo fora da entrada, ja no sentido da rua. */
    private record House(int w, int l, int h, int ground, int dx, int dz, Direction out, List<Cell> cells) {}

    private static final Map<NaturalIslands.Island, Optional<Town>> TOWNS = new ConcurrentHashMap<>();
    private static final Map<String, Optional<House[]>> HOUSES = new ConcurrentHashMap<>();

    private SmpLife() {}

    static void clear() { TOWNS.clear(); HAMLETS.clear(); }
    private static final Map<NaturalIslands.Island, List<Town>> HAMLETS = new ConcurrentHashMap<>();

    static boolean populated(String id) { var k = DATA.ilhas.get(id); return k != null && (k.n >= 2 || id.equals("reino_central") || id.equals("baratie") || id.equals("ilha_dos_pequeninos")); }
    static int level(String id) { var k = DATA.ilhas.get(id); return k == null ? 0 : k.n; }

    // ---------------------------------------------------------------- lugar do povoado

    static Town town(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def, WorldGenLevel level) {
        if (def == null || def.repeatable()) return null;
        var kind = DATA.ilhas.get(def.id());
        if (kind == null || kind.n < 2) return null;
        return TOWNS.computeIfAbsent(island, k -> Optional.ofNullable(settle(gen, island, def, kind, level))).orElse(null);
    }

    /** Vilarejos em volta da cidade: a ilha inteira habitada, cada um com a sua praca e as suas ladeiras. */
    static List<Town> hamlets(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def, WorldGenLevel level) {
        var main = town(gen, island, def, level);
        if (main == null) return List.of();
        return HAMLETS.computeIfAbsent(island, k -> {
            var random = level.getLevel().getChunkSource().randomState();
            var out = new ArrayList<Town>();
            var rng = new SplittableRandom(island.salt() ^ 0x68616D6CL);
            boolean sky = gen.naturalBiomes().chart().atlas.realm(island.x()) == SmpAtlas.SKY;
            int want = main.style.equals("japao") ? 7 : main.level >= 3 ? 4 : 2;
            for (int n = 0; n < 60 && out.size() < want; n++) {
                double a = rng.nextDouble(Math.TAU), d = island.radius() * .86 * Math.sqrt(rng.nextDouble()), r = 46 + rng.nextInt(22);
                int x = island.x() + (int) (d * Math.cos(a)), z = island.z() + (int) (d * Math.sin(a));
                if (island.interior(x, z) < 50 || Math.hypot(x - main.x, z - main.z) < main.r + r + 40 || out.stream().anyMatch(t -> Math.hypot(x - t.x, z - t.z) < t.r + r + 60)) continue;
                int mid = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random), cost = 0;
                if (!sky && mid < 65 || sky && mid < 1) continue;
                for (int q = 0; q < 8; q++) { int h = gen.getBaseHeight(x + (int) (r * .6 * Math.cos(q * .785)), z + (int) (r * .6 * Math.sin(q * .785)), Heightmap.Types.OCEAN_FLOOR_WG, level, random); cost += Math.min(30, Math.abs(h - mid)) + (!sky && h < 64 || h < 1 ? 25 : 0); }
                if (cost < 75) out.add(new Town(x, z, r, main.style, 1, SmpClimate.mix(island.salt() + 7919L * n)));
            }
            return List.copyOf(out);
        });
    }

    /** Povoado mais perto deste ponto, medido da beira dele. */
    static Town around(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def, WorldGenLevel level, double x, double z) {
        var best = town(gen, island, def, level);
        if (best == null) return null;
        for (var t : hamlets(gen, island, def, level)) if (Math.hypot(x - t.x, z - t.z) - t.r < Math.hypot(x - best.x, z - best.z) - best.r) best = t;
        return best;
    }

    private static Town settle(NaturalChunkGenerator gen, NaturalIslands.Island island, SmpAtlas.Definition def, Kind kind, WorldGenLevel level) {
        var random = level.getLevel().getChunkSource().randomState();
        double want = kind.n >= 3 ? 158 : 96, r = Math.min(want, island.radius() * .55);
        var rng = new SplittableRandom(island.salt() ^ 0x7664616CL);
        boolean sky = gen.naturalBiomes().chart().atlas.realm(island.x()) == SmpAtlas.SKY;
        double best = Double.MAX_VALUE;
        int bx = 0, bz = 0;
        for (int n = 0; n < 34; n++) {
            double a = rng.nextDouble(Math.TAU), d = island.radius() * .72 * Math.sqrt(rng.nextDouble());
            int x = island.x() + (int) (d * Math.cos(a)), z = island.z() + (int) (d * Math.sin(a));
            if (island.interior(x, z) < Math.min(60, r * .6)) continue;
            double cost = 0;
            int mid = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
            if (!sky && mid < 65) continue;
            for (int k = 0; k < 16; k++) {
                double b = Math.TAU * k / 8, e = k < 8 ? r * .35 : r * .8;
                int h = gen.getBaseHeight(x + (int) (e * Math.cos(b)), z + (int) (e * Math.sin(b)), Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                cost += Math.min(30, Math.abs(h - mid)) + (!sky && h < 64 || h < 0 ? 22 : 0);
            }
            // Longe do que a ilha ja tem de proprio, mas perto o bastante para fazer parte da visita.
            cost += Math.max(0, 70 - Math.hypot(x - island.x(), z - island.z())) * 1.2;
            if (cost < best) { best = cost; bx = x; bz = z; }
        }
        if (best > 300) return null;
        return new Town(bx, bz, r, kind.e, kind.n, island.salt());
    }

    private static final java.util.Set<NaturalIslands.Island> ASKED = ConcurrentHashMap.newKeySet();
    private static boolean known(NaturalIslands.Island island, SmpAtlas.Definition def) {
        if (def == null || def.repeatable()) return true;
        var kind = DATA.ilhas.get(def.id());
        if (kind == null || kind.n < 2) return true;
        var town = TOWNS.get(island);
        return town != null && (town.isEmpty() || HAMLETS.containsKey(island));
    }

    /** Dentro do povoado a mata se abre: nada de tronco na rua, na praca ou no lote. */
    static boolean clearing(NaturalChunkGenerator gen, WorldGenLevel level, BlockPos pos) {
        var island = gen.naturalBiomes().layout().cellAt(pos.getX(), pos.getZ());
        var def = gen.naturalBiomes().chart().definition(island);
        // Muda crescendo num mundo ja pronto: achar o povoado custa segundos, entao a conta vai para tras e a muda tenta de novo depois.
        if (level instanceof net.minecraft.server.level.ServerLevel && !known(island, def)) {
            if (ASKED.add(island)) net.minecraft.Util.backgroundExecutor().execute(() -> { try { hamlets(gen, island, def, level); } finally { ASKED.remove(island); } });
            return true;
        }
        return thinned(gen, level, pos);
    }

    /** O mesmo, esperando o povoado ser achado se preciso. Fora das threads do jogo. */
    static boolean thinned(NaturalChunkGenerator gen, WorldGenLevel level, BlockPos pos) {
        var island = gen.naturalBiomes().layout().cellAt(pos.getX(), pos.getZ());
        var t = around(gen, island, gen.naturalBiomes().chart().definition(island), level, pos.getX(), pos.getZ());
        if (t == null) return false;
        double d = Math.hypot(pos.getX() - t.x, pos.getZ() - t.z);
        if (d > t.r + 230) return false;
        double road = road(t, pos.getX(), pos.getZ());
        if (d > t.r) return road < 4;
        return d < 20 || road < 5 || Math.floorMod(SmpClimate.mix(pos.getX() * 341873128712L ^ pos.getZ() * 132897987541L), 100) < 72;
    }

    /** Distancia ate o eixo da rua mais proxima: aneis tortos em volta da praca e ladeiras que saem dela. */
    static double road(Town t, double x, double z) {
        double dx = x - t.x, dz = z - t.z, d = Math.hypot(dx, dz);
        double bent = d + 7 * NaturalIslands.noise(t.salt ^ 5, x / 44, z / 44) + 2.5 * NaturalIslands.noise(t.salt ^ 6, x / 17, z / 17);
        double best = 999;
        if (bent < t.r + 4 && bent > 4) best = Math.abs(bent - 13 - 29 * Math.max(0, Math.round((bent - 13) / 29)));
        if (d > 8) {
            double a = Math.atan2(dz, dx) + .32 * NaturalIslands.noise(t.salt ^ 7, d / 52, 3) + (t.salt >>> 9 & 255) / 255. * Math.TAU;
            int k = t.level >= 3 ? 8 : t.level == 1 ? 4 : 5;
            double step = Math.TAU / k, off = a / step - Math.round(a / step);
            // Duas das ladeiras seguem para fora do povoado, ate a costa.
            boolean far = Math.floorMod(Math.round(a / step), k) % 4 == 0;
            if (d < t.r || far && d < t.r + 220) best = Math.min(best, d * Math.abs(Math.sin(off * step)));
        }
        return best;
    }

    // ---------------------------------------------------------------- casas

    private static House[] house(WorldGenLevel level, String id) {
        return HOUSES.computeIfAbsent(id, k -> Optional.ofNullable(load(level, k))).orElse(null);
    }

    private static House[] load(WorldGenLevel level, String id) {
        var template = level.getLevel().getStructureManager().get(ResourceLocation.parse(id)).orElse(null);
        if (template == null) return null;
        var tag = template.save(new CompoundTag());
        var pal = tag.contains("palette") ? tag.getList("palette", 10) : tag.getList("palettes", 9).getList(0);
        var lookup = level.registryAccess().lookupOrThrow(Registries.BLOCK);
        var states = new BlockState[pal.size()];
        for (int i = 0; i < states.length; i++) states[i] = NbtUtils.readBlockState(lookup, pal.getCompound(i));
        var size = template.getSize();
        var cells = new ArrayList<Cell>();
        int ground = -1, ex = -1, ey = 1, ez = -1, dy = 999, ddx = 0, ddz = 0;
        Direction out = null, doorway = null;
        for (var b : tag.getList("blocks", 10)) {
            var c = (CompoundTag) b;
            var p = c.getList("pos", 3);
            var s = states[c.getInt("state")];
            int x = p.getInt(0), y = p.getInt(1), z = p.getInt(2);
            var nbt = c.contains("nbt") ? c.getCompound("nbt") : null;
            if (s.is(Blocks.JIGSAW)) {
                if (nbt != null && nbt.getString("name").endsWith("building_entrance") && out == null) {
                    out = s.getValue(net.minecraft.world.level.block.JigsawBlock.ORIENTATION).front();
                    if (out.getAxis().isVertical()) out = null; else { ex = x; ey = y; ez = z; }
                }
                s = nbt == null ? Blocks.AIR.defaultBlockState() : parse(lookup, nbt.getString("final_state"));
                nbt = null;
            }
            if (s.is(Blocks.STRUCTURE_VOID) || s.is(Blocks.STRUCTURE_BLOCK)) continue;
            if (s.is(BlockTags.DOORS) && s.hasProperty(DoorBlock.HALF) && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && y < dy) { dy = y; ddx = x; ddz = z; doorway = s.getValue(DoorBlock.FACING).getOpposite(); }
            if (s.is(Blocks.SPAWNER)) continue;
            cells.add(new Cell(x, y, z, s, nbt));
        }
        if (cells.isEmpty()) return null;
        ground = dy < 5 ? Math.max(0, dy - 1) : Math.max(0, ey - 1);
        if (out == null) {
            out = doorway == null ? Direction.SOUTH : doorway;
            ex = doorway == null ? size.getX() / 2 : ddx; ez = doorway == null ? size.getZ() / 2 : ddz;
        }
        // A saida fica na borda do lote, em frente a porta.
        if (out.getAxis() == Direction.Axis.X) ex = out == Direction.EAST ? size.getX() : -1; else ez = out == Direction.SOUTH ? size.getZ() : -1;
        var first = new House(size.getX(), size.getZ(), size.getY(), ground, ex, ez, out, cells);
        var all = new House[4];
        all[0] = first;
        for (int i = 1; i < 4; i++) all[i] = turn(all[i - 1]);
        return all;
    }

    private static BlockState parse(net.minecraft.core.HolderLookup<Block> lookup, String text) {
        try { return net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(lookup, text, true).blockState(); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { return Blocks.AIR.defaultBlockState(); }
    }

    private static House turn(House h) {
        var cells = new ArrayList<Cell>(h.cells.size());
        for (var c : h.cells) cells.add(new Cell(h.l - 1 - c.z, c.y, c.x, c.s.rotate(Rotation.CLOCKWISE_90), c.nbt));
        return new House(h.l, h.w, h.h, h.ground, h.l - 1 - h.dz, h.dx, h.out.getClockWise(), cells);
    }

    // ---------------------------------------------------------------- decoracao

    /** Terreno do chunk: altura do topo, se e natural e a distancia ate a rua. */
    static final class Land {
        final ChunkAccess chunk;
        final int x0, z0;
        final int[] top = new int[256];
        final boolean[] ok = new boolean[256];
        final double[] road = new double[256];
        final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int good;
        final Map<Long, BlockState> kept = new HashMap<>();
        Land(ChunkAccess chunk, Town town, boolean sky) {
            this.chunk = chunk;
            x0 = chunk.getPos().getMinBlockX(); z0 = chunk.getPos().getMinBlockZ();
            for (int i = 0; i < 256; i++) {
                int x = x0 + (i & 15), z = z0 + (i >> 4), y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                // Mato e neve nao contam como chao.
                while (y > chunk.getMinBuildHeight() + 2 && !chunk.getBlockState(p.set(x, y, z)).isSolid()) y--;
                top[i] = y;
                road[i] = town == null ? 999 : road(town, x + .5, z + .5);
                var s = chunk.getBlockState(p.set(x, y, z));
                var above = chunk.getBlockState(p.set(x, y + 1, z));
                ok[i] = (sky ? y > 1 : y >= 63) && soil(s) && above.getFluidState().isEmpty() && !above.isSolid();
                if (ok[i]) good++;
            }
        }
        /** Depois de tudo pronto: so gramado livre, sem copa em cima. */
        Land(ChunkAccess chunk) {
            this.chunk = chunk;
            x0 = chunk.getPos().getMinBlockX(); z0 = chunk.getPos().getMinBlockZ();
            for (int i = 0; i < 256; i++) {
                int x = x0 + (i & 15), z = z0 + (i >> 4), y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                top[i] = y;
                road[i] = 999;
                var s = chunk.getBlockState(p.set(x, y, z));
                var above = chunk.getBlockState(p.set(x, y + 1, z));
                ok[i] = y >= 63 && (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.DIRT)) && above.getFluidState().isEmpty() && (above.isAir() || above.canBeReplaced() || above.is(BlockTags.FLOWERS));
                for (int v = 2; v < 9 && ok[i]; v++) { var o = chunk.getBlockState(p.set(x, y + v, z)); if (!o.isAir() && !o.canBeReplaced() && !o.is(BlockTags.FLOWERS)) ok[i] = false; }
                if (ok[i]) good++;
            }
        }
        BlockState get(int x, int y, int z) { return chunk.getBlockState(p.set(x0 + x, y, z0 + z)); }
        void set(int x, int y, int z, BlockState s) { if (x >= 0 && x < 16 && z >= 0 && z < 16) { chunk.setBlockState(p.set(x0 + x, y, z0 + z), s, false); kept.put(p.asLong(), s); } }
        void soft(int x, int y, int z, BlockState s) { if (x >= 0 && x < 16 && z >= 0 && z < 16) { var o = get(x, y, z); if (o.isAir() || o.canBeReplaced() && o.getFluidState().isEmpty()) set(x, y, z, s); } }
        int y(int x, int z) { return top[z << 4 | x]; }
        void data(int x, int y, int z, CompoundTag t) {
            if (x < 0 || x > 15 || z < 0 || z > 15) return;
            t.putInt("x", x0 + x); t.putInt("y", y); t.putInt("z", z0 + z);
            chunk.setBlockEntityNbt(t);
        }
        /** Lote plano de lado 2k+1; devolve a altura ou o minimo quando nao serve. */
        int flat(int cx, int cz, int k, int slack) {
            int lo = 999, hi = -999;
            for (int x = cx - k; x <= cx + k; x++) for (int z = cz - k; z <= cz + k; z++) {
                if (x < 0 || x > 15 || z < 0 || z > 15 || !ok[z << 4 | x]) return Integer.MIN_VALUE;
                lo = Math.min(lo, y(x, z)); hi = Math.max(hi, y(x, z));
            }
            return hi - lo <= slack ? y(cx, cz) : Integer.MIN_VALUE;
        }
    }

    private static boolean soil(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA) || s.is(BlockTags.SNOW) || s.is(BlockTags.NYLIUM) || s.is(Blocks.GRAVEL) || s.is(Blocks.SANDSTONE)
                || s.is(Blocks.RED_SANDSTONE) || s.is(Blocks.CLAY) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.PACKED_ICE) || s.is(Blocks.CALCITE) || s.is(Blocks.DIRT_PATH)
                || (BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals("minecraft") ? false : s.is(BlockTags.ANIMALS_SPAWNABLE_ON) || s.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES));
    }

    /** Antes da vegetacao: a mata cresce em volta do que foi posto, em vez de por cima. */
    static void before(NaturalChunkGenerator gen, WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        var src = gen.naturalBiomes();
        var chart = src.chart();
        if (DATA == null || chart == null || chart.atlas.version() != 2 || !(chunk instanceof ProtoChunk proto)) return;
        var cp = chunk.getPos();
        int mx = cp.getMiddleBlockX(), mz = cp.getMiddleBlockZ(), realm = chart.atlas.realm(mx);
        if (realm == SmpAtlas.HELL) return;
        var island = src.layout().cellAt(mx, mz);
        var def = chart.definition(island);
        if (def == null || def.hub() || island.interior(mx, mz) < 14) return;
        int kind = def.repeatable() ? 1 : level(def.id());
        if (kind < 0) return;
        var town = around(gen, island, def, level, mx, mz);
        double d = town == null ? 9999 : Math.hypot(mx - town.x, mz - town.z);
        var land = new Land(chunk, d < (town == null ? 0 : town.r + 240) ? town : null, realm == SmpAtlas.SKY);
        if (land.good < 60 || taken(gen, level, island, cp, structures, land)) return;
        fill(gen, level, land, island, def, town, d, kind, new SplittableRandom(SmpClimate.mix(island.salt() ^ cp.toLong() * 0x9E3779B97F4A7C15L)));
        // Copa e raiz de vizinhas nao atravessam o que foi posto.
        SmpFlashDiscoveries.protect(chunk, land.kept);
    }

    private static void fill(NaturalChunkGenerator gen, WorldGenLevel level, Land land, NaturalIslands.Island island, SmpAtlas.Definition def, Town town, double d, int kind, SplittableRandom rng) {
        String style = def.repeatable() ? "" : DATA.ilhas.get(def.id()).e;
        if (town != null && d < town.r + 230) {
            if (d < 12) { plaza(land, town, rng); return; }
            boolean built = d < town.r && rng.nextDouble() < .97 - .42 * d / town.r && build(level, land, town, def, rng);
            pave(land, town, d);
            if (built) return;
            if (d < town.r) { if (rng.nextInt(3) == 0) stall(land, town, rng); return; }
            if (d < town.r + 24 && rng.nextInt(4) == 0) { sign(gen, land, island, def, town, rng); return; }
        }
        if (def.id().equals("ilha_dos_pequeninos")) { if (rng.nextInt(26) == 0) sign(gen, land, island, def, town, rng); return; }
        if (kind == 0) { if (rng.nextInt(60) == 0) sign(gen, land, island, def, town, rng); return; }
        int roll = rng.nextInt(def.repeatable() ? 420 : 200);
        // No Japao, um santuario a cada poucos passos e placas altas em toda encruzilhada.
        if (style.equals("japao")) roll = roll < 22 ? 0 : roll < 34 ? 12 : roll;
        if (roll < 6) shrine(land, style, rng);
        else if (roll < 11) camp(land, def, style, rng);
        else if (roll < 15) sign(gen, land, island, def, town, rng);
        else if (roll < 26) trace(gen, land, island, town, rng);
        else if (roll < 30 && !def.repeatable()) lonely(level, land, town, def, style, rng);
    }

    /** Estruturas do jogo, bairros proprios e clareiras continuam donos do lugar deles. */
    private static boolean taken(NaturalChunkGenerator gen, WorldGenLevel level, NaturalIslands.Island island, net.minecraft.world.level.ChunkPos cp, StructureManager structures, Land land) {
        var box = new net.minecraft.world.level.levelgen.structure.BoundingBox(cp.getMinBlockX() - 2, 50, cp.getMinBlockZ() - 2, cp.getMaxBlockX() + 2, 319, cp.getMaxBlockZ() + 2);
        for (var start : structures.startsForStructure(cp, s -> true)) if (start.getBoundingBox().intersects(box)) for (var piece : start.getPieces()) if (piece.getBoundingBox().intersects(box) && piece.getBoundingBox().maxY() > land.y(8, 8) - 5) return true;
        return gen.reserved(level, island, cp);
    }

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private static BlockState st(Block b) { return b.defaultBlockState(); }

    private record Look(Block road, Block mix, Block post, Block lamp, Block log, Block planks, Block stairs, Block slab, Block wall, Block sign, Block base, String folk) {}
    private static final Map<String, Look> LOOKS = new HashMap<>();
    static {
        look("classico", Blocks.DIRT_PATH, Blocks.GRAVEL, Blocks.OAK_FENCE, Blocks.LANTERN, Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.COBBLESTONE_WALL, Blocks.OAK_WALL_SIGN, Blocks.COBBLESTONE, "plains");
        look("rustico", Blocks.DIRT_PATH, Blocks.COARSE_DIRT, Blocks.SPRUCE_FENCE, Blocks.LANTERN, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.MOSSY_COBBLESTONE_WALL, Blocks.SPRUCE_WALL_SIGN, Blocks.COBBLESTONE, "plains");
        look("polinesia", Blocks.SAND, Blocks.DIRT_PATH, Blocks.BAMBOO_FENCE, Blocks.LANTERN, Blocks.JUNGLE_LOG, Blocks.BAMBOO_PLANKS, Blocks.BAMBOO_STAIRS, Blocks.BAMBOO_SLAB, Blocks.BAMBOO_FENCE, Blocks.BAMBOO_WALL_SIGN, Blocks.JUNGLE_LOG, "jungle");
        look("tribal", Blocks.DIRT_PATH, Blocks.ROOTED_DIRT, Blocks.JUNGLE_FENCE, Blocks.LANTERN, Blocks.JUNGLE_LOG, Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_STAIRS, Blocks.JUNGLE_SLAB, Blocks.MOSSY_COBBLESTONE_WALL, Blocks.JUNGLE_WALL_SIGN, Blocks.JUNGLE_LOG, "jungle");
        look("japao", Blocks.GRAVEL, Blocks.STONE_BRICKS, Blocks.DARK_OAK_FENCE, Blocks.LANTERN, Blocks.STRIPPED_MANGROVE_LOG, Blocks.CHERRY_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.STONE_BRICK_WALL, Blocks.CHERRY_WALL_SIGN, Blocks.STONE_BRICKS, "plains");
        look("suico", Blocks.DIRT_PATH, Blocks.STONE_BRICKS, Blocks.SPRUCE_FENCE, Blocks.LANTERN, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.STONE_BRICK_WALL, Blocks.SPRUCE_WALL_SIGN, Blocks.STONE_BRICKS, "taiga");
        look("mediterraneo", Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.BIRCH_FENCE, Blocks.LANTERN, Blocks.STRIPPED_BIRCH_LOG, Blocks.BIRCH_PLANKS, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.SANDSTONE_WALL, Blocks.BIRCH_WALL_SIGN, Blocks.SANDSTONE, "plains");
        look("iberico", Blocks.BRICKS, Blocks.SMOOTH_SANDSTONE, Blocks.ACACIA_FENCE, Blocks.LANTERN, Blocks.DARK_OAK_LOG, Blocks.ACACIA_PLANKS, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.BRICK_WALL, Blocks.ACACIA_WALL_SIGN, Blocks.SANDSTONE, "savanna");
        look("romeno", Blocks.DIRT_PATH, Blocks.COBBLESTONE, Blocks.BIRCH_FENCE, Blocks.LANTERN, Blocks.BIRCH_LOG, Blocks.BIRCH_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.COBBLESTONE_WALL, Blocks.BIRCH_WALL_SIGN, Blocks.COBBLESTONE, "plains");
        look("sueco", Blocks.GRAVEL, Blocks.COBBLESTONE, Blocks.SPRUCE_FENCE, Blocks.LANTERN, Blocks.SPRUCE_LOG, Blocks.MANGROVE_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.COBBLESTONE_WALL, Blocks.SPRUCE_WALL_SIGN, Blocks.COBBLESTONE, "taiga");
        look("tudor", Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.DARK_OAK_FENCE, Blocks.LANTERN, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.STONE_BRICK_WALL, Blocks.DARK_OAK_WALL_SIGN, Blocks.STONE_BRICKS, "plains");
        look("salem", Blocks.PODZOL, Blocks.COARSE_DIRT, Blocks.DARK_OAK_FENCE, Blocks.SOUL_LANTERN, Blocks.DARK_OAK_LOG, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.MOSSY_COBBLESTONE_WALL, Blocks.DARK_OAK_WALL_SIGN, Blocks.COBBLED_DEEPSLATE, "swamp");
        look("pantano", Blocks.MUD_BRICKS, Blocks.PACKED_MUD, Blocks.MANGROVE_FENCE, Blocks.LANTERN, Blocks.MANGROVE_LOG, Blocks.MANGROVE_PLANKS, Blocks.MANGROVE_STAIRS, Blocks.MANGROVE_SLAB, Blocks.MUD_BRICK_WALL, Blocks.MANGROVE_WALL_SIGN, Blocks.MANGROVE_LOG, "swamp");
        look("savana", Blocks.DIRT_PATH, Blocks.COARSE_DIRT, Blocks.ACACIA_FENCE, Blocks.LANTERN, Blocks.ACACIA_LOG, Blocks.ACACIA_PLANKS, Blocks.ACACIA_STAIRS, Blocks.ACACIA_SLAB, Blocks.COBBLESTONE_WALL, Blocks.ACACIA_WALL_SIGN, Blocks.COBBLESTONE, "savanna");
        look("cogumelo", Blocks.DIRT_PATH, Blocks.MOSS_BLOCK, Blocks.CRIMSON_FENCE, Blocks.LANTERN, Blocks.MUSHROOM_STEM, Blocks.CHERRY_PLANKS, Blocks.CRIMSON_STAIRS, Blocks.CRIMSON_SLAB, Blocks.MOSSY_COBBLESTONE_WALL, Blocks.CRIMSON_WALL_SIGN, Blocks.MUSHROOM_STEM, "swamp");
        look("neve", Blocks.STONE_BRICKS, Blocks.GRAVEL, Blocks.SPRUCE_FENCE, Blocks.LANTERN, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.DIORITE_WALL, Blocks.SPRUCE_WALL_SIGN, Blocks.STONE_BRICKS, "snow");
        look("viking", Blocks.GRAVEL, Blocks.COARSE_DIRT, Blocks.SPRUCE_FENCE, Blocks.LANTERN, Blocks.SPRUCE_LOG, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.COBBLESTONE_WALL, Blocks.SPRUCE_WALL_SIGN, Blocks.COBBLESTONE, "snow");
        look("skyris", Blocks.CALCITE, Blocks.GRAVEL, Blocks.WARPED_FENCE, Blocks.SOUL_LANTERN, Blocks.WARPED_STEM, Blocks.WARPED_PLANKS, Blocks.WARPED_STAIRS, Blocks.WARPED_SLAB, Blocks.DIORITE_WALL, Blocks.WARPED_WALL_SIGN, Blocks.CALCITE, "plains");
        look("polones", Blocks.DIRT_PATH, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_FENCE, Blocks.LANTERN, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.MOSSY_COBBLESTONE_WALL, Blocks.SPRUCE_WALL_SIGN, Blocks.MOSSY_COBBLESTONE, "taiga");
        look("deserto", Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.ACACIA_FENCE, Blocks.LANTERN, Blocks.STRIPPED_ACACIA_LOG, Blocks.ACACIA_PLANKS, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, Blocks.SANDSTONE_WALL, Blocks.ACACIA_WALL_SIGN, Blocks.SANDSTONE, "desert");
        look("nilotico", Blocks.PACKED_MUD, Blocks.SMOOTH_SANDSTONE, Blocks.JUNGLE_FENCE, Blocks.LANTERN, Blocks.STRIPPED_JUNGLE_LOG, Blocks.JUNGLE_PLANKS, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, Blocks.SANDSTONE_WALL, Blocks.JUNGLE_WALL_SIGN, Blocks.SANDSTONE, "desert");
        look("oeste", Blocks.COARSE_DIRT, Blocks.DIRT_PATH, Blocks.ACACIA_FENCE, Blocks.LANTERN, Blocks.STRIPPED_OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.RED_SANDSTONE_WALL, Blocks.OAK_WALL_SIGN, Blocks.RED_SANDSTONE, "savanna");
        look("tenda", Blocks.DIRT_PATH, Blocks.COARSE_DIRT, Blocks.OAK_FENCE, Blocks.LANTERN, Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.MOSSY_COBBLESTONE_WALL, Blocks.OAK_WALL_SIGN, Blocks.DIRT, "savanna");
        look("doce", Blocks.PINK_CONCRETE_POWDER, Blocks.WHITE_CONCRETE_POWDER, Blocks.CHERRY_FENCE, Blocks.SEA_LANTERN, Blocks.STRIPPED_CHERRY_LOG, Blocks.CHERRY_PLANKS, Blocks.CHERRY_STAIRS, Blocks.CHERRY_SLAB, Blocks.QUARTZ_BLOCK, Blocks.CHERRY_WALL_SIGN, Blocks.PINK_TERRACOTTA, "plains");
    }
    private static void look(String k, Block road, Block mix, Block post, Block lamp, Block log, Block planks, Block stairs, Block slab, Block wall, Block sign, Block base, String folk) { LOOKS.put(k, new Look(road, mix, post, lamp, log, planks, stairs, slab, wall, sign, base, folk)); }
    private static Look look(String style, long salt) {
        var l = LOOKS.get(style);
        if (l != null) return l;
        var all = List.of("classico", "rustico", "tribal", "viking");
        return LOOKS.get(all.get((int) Math.floorMod(salt, (long) all.size())));
    }

    private static boolean build(WorldGenLevel level, Land land, Town town, SmpAtlas.Definition def, SplittableRandom rng) {
        var names = DATA.estilos.get(town.style);
        for (int n = 0; n < 5; n++) if (raise(level, land, town, def.id(), names.get(rng.nextInt(names.size())), rng, 8, true)) return true;
        return false;
    }

    private static void lonely(WorldGenLevel level, Land land, Town town, SmpAtlas.Definition def, String style, SplittableRandom rng) {
        if (DATA.ilhas.get(def.id()).n < 1) return;
        var names = DATA.estilos.get(style);
        for (int n = 0; n < 3; n++) if (raise(level, land, town, def.id(), names.get(rng.nextInt(names.size())), rng, 9999, true)) return;
    }

    /** Escolhe giro e lugar com menos desnivel e a porta mais perto da rua. */
    private static boolean raise(WorldGenLevel level, Land land, Town town, String island, String id, SplittableRandom rng, double reach, boolean folk) {
        var all = house(level, id);
        if (all == null) return false;
        House best = null;
        int bx = 0, bz = 0, by = 0;
        double top = 1e9;
        for (var h : all) {
            if (h.w > 16 || h.l > 16) return false;
            int mx = h.w <= 14 ? 1 : 0, mz = h.l <= 14 ? 1 : 0;
            for (int ox = mx; ox + h.w <= 16 - mx; ox++) for (int oz = mz; oz + h.l <= 16 - mz; oz++) {
                int ex = Math.clamp(ox + h.dx, 0, 15), ez = Math.clamp(oz + h.dz, 0, 15);
                double away = land.road[ez << 4 | ex];
                if (away > reach) continue;
                int lo = 999, hi = -999, sum = 0;
                boolean ok = true;
                for (int z = oz; z < oz + h.l && ok; z++) for (int x = ox; x < ox + h.w; x++) {
                    int i = z << 4 | x;
                    if (!land.ok[i] || land.road[i] < 2) { ok = false; break; }
                    lo = Math.min(lo, land.top[i]); hi = Math.max(hi, land.top[i]); sum += land.top[i];
                    if (hi - lo > 5) { ok = false; break; }
                }
                if (!ok) continue;
                int y = Math.round(sum / (float) (h.w * h.l));
                double cost = 2.4 * (hi - lo) + Math.min(away, 12) * 1.1 + 1.5 * Math.abs(land.y(ex, ez) - y) + rng.nextDouble();
                if (cost < top) { top = cost; best = h; bx = ox; bz = oz; by = y; }
            }
        }
        if (best == null) return false;
        var look = look(town == null ? "" : town.style, rng.nextLong());
        int base = by - best.ground;
        for (var c : best.cells) {
            int x = bx + c.x, z = bz + c.z, y = base + c.y;
            if (c.s.isAir()) { if (c.y > best.ground) land.set(x, y, z, AIR); continue; }
            if (c.y < best.ground && !land.get(x, y, z).isAir() && c.s.is(BlockTags.DIRT)) continue;
            land.set(x, y, z, c.s);
            if (c.s.hasBlockEntity()) land.data(x, y, z, entity(c, island, rng));
            // Alicerce so ate encostar no chao.
            if (c.y == 0 && c.s.isSolid()) for (int v = y - 1, n = 0; v > land.top[z << 4 | x] && n < 9; v--, n++) land.set(x, v, z, c.s.is(BlockTags.DIRT) ? st(Blocks.DIRT) : st(look.base));
        }
        walk(land, bx + best.dx, bz + best.dz, by, best.out, look);
        // Alguem mora aqui em pouco mais da metade das casas.
        if (folk && rng.nextInt(100) < 58) resident(land, best, bx, bz, base, look.folk, rng);
        return true;
    }

    /** Da porta ate a rua, um passo de cada vez para onde a rua fica mais perto. */
    private static void walk(Land land, int x, int z, int y, Direction out, Look look) {
        for (int n = 0; n < 10 && x >= 0 && x < 16 && z >= 0 && z < 16; n++) {
            int i = z << 4 | x;
            if (!land.ok[i]) return;
            int h = land.top[i];
            // Degrau quando a porta fica acima ou abaixo da rua.
            if (n == 0 && h == y - 1) land.set(x, y, z, look.stairs.defaultBlockState().setValue(StairBlock.FACING, out.getOpposite()));
            else if (n == 0 && h > y) for (int v = y + 1; v <= Math.min(h, y + 3); v++) land.set(x, v, z, AIR);
            else land.set(x, h, z, st(look.road));
            if (land.road[i] < 1.8) return;
            int nx = x, nz = z;
            double best = land.road[i];
            for (var d : Direction.Plane.HORIZONTAL) {
                int u = x + d.getStepX(), v = z + d.getStepZ();
                if (u < 0 || u > 15 || v < 0 || v > 15 || !land.ok[v << 4 | u] || land.road[v << 4 | u] >= best || Math.abs(land.y(u, v) - h) > 1) continue;
                best = land.road[v << 4 | u]; nx = u; nz = v;
            }
            if (nx == x && nz == z) return;
            x = nx; z = nz;
        }
    }

    private static CompoundTag entity(Cell c, String island, SplittableRandom rng) {
        var t = c.nbt == null ? new CompoundTag() : c.nbt.copy();
        t.remove("Items"); t.remove("x"); t.remove("y"); t.remove("z");
        if (!t.contains("id")) t.putString("id", "DUMMY");
        if (c.s.is(Blocks.CHEST) || c.s.is(Blocks.BARREL) || c.s.is(Blocks.TRAPPED_CHEST)) {
            if (c.s.is(Blocks.TRAPPED_CHEST)) t.putString("id", "minecraft:trapped_chest"); else t.putString("id", c.s.is(Blocks.CHEST) ? "minecraft:chest" : "minecraft:barrel");
            t.putString("LootTable", SmpStock.table(island, c.s.is(Blocks.BARREL), rng.nextLong()).location().toString());
            t.putLong("LootTableSeed", rng.nextLong());
        }
        return t;
    }

    private static final String[] JOBS = {"farmer", "fisherman", "shepherd", "fletcher", "librarian", "cartographer", "cleric", "armorer", "weaponsmith", "toolsmith", "butcher", "leatherworker", "mason"};

    private static void resident(Land land, House h, int bx, int bz, int base, String folk, SplittableRandom rng) {
        if (!(land.chunk instanceof ProtoChunk proto)) return;
        for (int n = 0; n < 40; n++) {
            int x = bx + 1 + rng.nextInt(Math.max(1, h.w - 2)), z = bz + 1 + rng.nextInt(Math.max(1, h.l - 2)), y = base + h.ground + 1;
            if (!land.get(x, y, z).isAir() || !land.get(x, y + 1, z).isAir() || !land.get(x, y - 1, z).isSolid()) continue;
            proto.addEntity(villager(land.x0 + x, y, land.z0 + z, folk, JOBS[rng.nextInt(JOBS.length)], rng.nextInt(9) == 0));
            return;
        }
    }

    static CompoundTag villager(int x, int y, int z, String folk, String job, boolean child) {
        var t = new CompoundTag();
        t.putString("id", "minecraft:villager");
        var pos = new ListTag();
        pos.add(DoubleTag.valueOf(x + .5)); pos.add(DoubleTag.valueOf(y)); pos.add(DoubleTag.valueOf(z + .5));
        t.put("Pos", pos);
        var data = new CompoundTag();
        data.putString("type", "minecraft:" + folk); data.putString("profession", "minecraft:" + (child ? "none" : job)); data.putInt("level", child ? 1 : 2);
        t.put("VillagerData", data);
        t.putInt("Xp", child ? 0 : 12);
        if (child) t.putInt("Age", -24000);
        t.putBoolean("PersistenceRequired", true);
        return t;
    }

    private static void pave(Land land, Town town, double far) {
        var look = LOOKS.get(town.style);
        for (int i = 0; i < 256; i++) {
            if (!land.ok[i] || land.road[i] > 3.4) continue;
            int x = i & 15, z = i >> 4, y = land.top[i];
            if (!soil(land.get(x, y, z)) || land.get(x, y + 1, z).isSolid()) continue;
            long k = SmpClimate.mix((land.x0 + x) * 341873128712L ^ (land.z0 + z) * 132897987541L);
            double edge = 1.25 + .75 * NaturalIslands.noise(town.salt ^ 9, (land.x0 + x) / 5., (land.z0 + z) / 5.) + (far < 40 ? .5 : 0);
            if (land.road[i] < edge) {
                var b = Math.floorMod(k, 5) == 0 ? look.mix : look.road;
                land.set(x, y, z, st(b));
                var above = land.get(x, y + 1, z);
                if (!above.isAir() && above.getFluidState().isEmpty()) land.set(x, y + 1, z, AIR);
            } else if (land.road[i] > 2.3 && land.road[i] < 3 && Math.floorMod(k, 53) == 0 && far < town.r + 10 && land.get(x, y + 1, z).canBeReplaced()) {
                // Poste de rua.
                for (int v = 1; v <= 3; v++) land.set(x, y + v, z, st(look.post));
                land.set(x, y + 4, z, st(look.lamp));
            }
        }
    }

    // ---------------------------------------------------------------- praca, barracas

    private static void plaza(Land land, Town town, SplittableRandom rng) {
        var look = LOOKS.get(town.style);
        int cx = Math.clamp(town.x - land.x0, 5, 10), cz = Math.clamp(town.z - land.z0, 5, 10);
        for (int i = 0; i < 256; i++) if (land.ok[i]) {
            int x = i & 15, z = i >> 4;
            double d = Math.hypot(land.x0 + x - town.x, land.z0 + z - town.z);
            if (d > 11.5) continue;
            long k = SmpClimate.mix((land.x0 + x) * 73856093L ^ (land.z0 + z) * 19349663L);
            land.set(x, land.top[i], z, st(Math.abs(d - 7) < .8 || Math.floorMod(k, 4) == 0 ? look.mix : look.road));
        }
        int y = land.y(cx, cz);
        if (!land.ok[cz << 4 | cx] || Math.hypot(land.x0 + cx - town.x, land.z0 + cz - town.z) > 6) return;
        switch ((int) Math.floorMod(town.salt >>> 13, 5L)) {
            case 0 -> { // poco coberto
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                    boolean rim = Math.max(Math.abs(x), Math.abs(z)) == 2;
                    for (int v = land.y(cx + x, cz + z); v < y; v++) land.set(cx + x, v + 1, cz + z, st(look.base));
                    land.set(cx + x, y, cz + z, rim ? st(look.base) : Blocks.WATER.defaultBlockState());
                    land.set(cx + x, y + 1, cz + z, rim ? st(look.wall) : AIR);
                    if (rim && Math.abs(x) == 2 && Math.abs(z) == 2) for (int v = 2; v <= 4; v++) land.set(cx + x, y + v, cz + z, st(look.post));
                    land.set(cx + x, y + 5, cz + z, st(look.slab));
                }
                land.set(cx, y + 6, cz, st(look.lamp));
            }
            case 1 -> { // obelisco com luz
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) land.set(cx + x, y + 1, cz + z, Math.max(Math.abs(x), Math.abs(z)) == 2 ? st(look.slab) : st(look.base));
                for (int v = 2; v <= 7; v++) land.set(cx, y + v, cz, st(v % 3 == 1 ? look.log : look.base));
                for (var d : Direction.Plane.HORIZONTAL) { land.set(cx + d.getStepX(), y + 2, cz + d.getStepZ(), look.stairs.defaultBlockState().setValue(StairBlock.FACING, d.getOpposite())); land.set(cx + d.getStepX(), y + 6, cz + d.getStepZ(), st(look.lamp)); }
                land.set(cx, y + 8, cz, st(look.lamp));
            }
            case 2 -> { // canteiro com bancos
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                    int m = Math.max(Math.abs(x), Math.abs(z));
                    if (m < 2) { land.set(cx + x, y + 1, cz + z, st(m == 0 ? Blocks.GRASS_BLOCK : look.base)); if (m == 1) land.set(cx + x, y + 2, cz + z, st(rng.nextInt(3) == 0 ? Blocks.POTTED_RED_TULIP : rng.nextBoolean() ? Blocks.POTTED_FERN : Blocks.POTTED_CORNFLOWER)); }
                    else if (m == 3 && (Math.abs(x) < 2 ^ Math.abs(z) < 2)) land.soft(cx + x, land.y(cx + x, cz + z) + 1, cz + z, look.stairs.defaultBlockState().setValue(StairBlock.FACING, Math.abs(x) < 2 ? z < 0 ? Direction.NORTH : Direction.SOUTH : x < 0 ? Direction.WEST : Direction.EAST));
                }
                for (int v = 2; v <= 6; v++) land.set(cx, y + v, cz, st(look.log));
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int v = 5; v <= 8; v++) if (x * x + z * z + (v - 6.5) * (v - 6.5) < 7) land.soft(cx + x, y + v, cz + z, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true));
            }
            case 3 -> { // coreto
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                    int m = Math.abs(x) + Math.abs(z);
                    if (m > 5) continue;
                    land.set(cx + x, y + 1, cz + z, st(look.planks));
                    boolean corner = Math.abs(x) == 3 && Math.abs(z) == 2 || Math.abs(x) == 2 && Math.abs(z) == 3;
                    if (corner) for (int v = 2; v <= 4; v++) land.set(cx + x, y + v, cz + z, st(look.post));
                    land.set(cx + x, y + 5, cz + z, st(look.slab));
                    if (m < 3) land.set(cx + x, y + 6, cz + z, st(look.slab));
                }
                land.set(cx, y + 2, cz, st(Blocks.NOTE_BLOCK)); land.set(cx + 1, y + 2, cz, st(Blocks.JUKEBOX));
                land.set(cx, y + 4, cz, st(look.lamp).hasProperty(BlockStateProperties.HANGING) ? st(look.lamp).setValue(BlockStateProperties.HANGING, true) : st(look.lamp));
            }
            default -> { // fogueira comunal com assentos
                land.set(cx, y, cz, st(Blocks.HAY_BLOCK)); land.set(cx, y + 1, cz, st(Blocks.CAMPFIRE));
                for (int k = 0; k < 12; k++) { int x = cx + (int) Math.round(3.4 * Math.cos(Math.TAU * k / 12)), z = cz + (int) Math.round(3.4 * Math.sin(Math.TAU * k / 12)); if (x >= 0 && x < 16 && z >= 0 && z < 16 && k % 3 != 0) land.soft(x, land.y(x, z) + 1, z, st(look.slab)); }
            }
        }
        // Sino chama e protege o povoado.
        int bx = Math.clamp(cx + 4, 0, 15), by = land.y(bx, cz);
        land.set(bx, by + 1, cz, st(look.base));
        land.set(bx, by + 2, cz, Blocks.BELL.defaultBlockState());
    }

    private static final Block[] CLOTH = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.LIME_WOOL, Blocks.ORANGE_WOOL, Blocks.PURPLE_WOOL, Blocks.CYAN_WOOL};
    private static final Block[] GOODS = {Blocks.MELON, Blocks.PUMPKIN, Blocks.HAY_BLOCK, Blocks.BARREL, Blocks.HONEYCOMB_BLOCK, Blocks.DRIED_KELP_BLOCK, Blocks.BOOKSHELF, Blocks.DECORATED_POT};

    private static void stall(Land land, Town town, SplittableRandom rng) {
        var look = LOOKS.get(town.style);
        for (int n = 0; n < 20; n++) {
            int cx = 2 + rng.nextInt(12), cz = 2 + rng.nextInt(12), y = land.flat(cx, cz, 2, 1);
            if (y == Integer.MIN_VALUE || land.road[cz << 4 | cx] < 4 || land.road[cz << 4 | cx] > 7) continue;
            var c = CLOTH[rng.nextInt(CLOTH.length)];
            for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) {
                int g = land.y(cx + x, cz + z);
                if (Math.abs(x) == 2 && z != 0) for (int v = g + 1; v <= y + 3; v++) land.set(cx + x, v, cz + z, st(look.post));
                land.set(cx + x, y + 4, cz + z, st((x & 1) == 0 ? c : Blocks.WHITE_WOOL));
                if (z == 1 && Math.abs(x) < 2) { for (int v = g + 1; v <= y; v++) land.set(cx + x, v, cz + z, st(look.base)); var good = GOODS[rng.nextInt(GOODS.length)]; land.set(cx + x, y + 1, cz + z, st(good)); if (good == Blocks.BARREL) land.data(cx + x, y + 1, cz + z, entity(new Cell(0, 0, 0, st(good), null), "", rng)); }
            }
            if (land.chunk instanceof ProtoChunk proto && rng.nextInt(3) > 0) proto.addEntity(villager(land.x0 + cx, y + 1, land.z0 + cz, look.folk, JOBS[rng.nextInt(JOBS.length)], false));
            return;
        }
    }

    // ---------------------------------------------------------------- santuarios, acampamentos

    private static void shrine(Land land, String style, SplittableRandom rng) {
        for (int n = 0; n < 24; n++) {
            int cx = 4 + rng.nextInt(8), cz = 4 + rng.nextInt(8), y = land.flat(cx, cz, 4, 3);
            if (y == Integer.MIN_VALUE) continue;
            var look = look(style, rng.nextLong());
            var f = Direction.from2DDataValue(rng.nextInt(4));
            var s = f.getClockWise();
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int x = cx + a, z = cz + b; for (int v = land.y(x, z); v <= y; v++) land.set(x, v, z, st(look.base)); }
            land.set(cx, y + 1, cz, FbBlocks.ALTAR.get().defaultBlockState());
            if (style.equals("japao")) {
                // Torii na frente, telhado baixo sobre o altar e lanternas de pedra.
                var red = st(Blocks.STRIPPED_MANGROVE_LOG);
                int tx = cx + f.getStepX() * 4, tz = cz + f.getStepZ() * 4;
                for (int k = -2; k <= 2; k += 4) { int x = tx + s.getStepX() * k, z = tz + s.getStepZ() * k; for (int v = land.y(x, z) + 1; v <= y + 4; v++) land.set(x, v, z, red); }
                for (int k = -3; k <= 3; k++) land.set(tx + s.getStepX() * k, y + 5, tz + s.getStepZ() * k, st(Math.abs(k) == 3 ? Blocks.DARK_OAK_SLAB : Blocks.MANGROVE_PLANKS));
                for (int k = -1; k <= 1; k++) land.set(tx + s.getStepX() * k, y + 3, tz + s.getStepZ() * k, st(Blocks.MANGROVE_PLANKS));
                for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) for (int v = 1; v <= 3; v++) land.set(cx + a, y + v, cz + b, st(Blocks.MANGROVE_FENCE));
                for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) land.set(cx + a, y + 4, cz + b, Math.max(Math.abs(a), Math.abs(b)) == 2 ? st(Blocks.DARK_OAK_SLAB) : st(Blocks.DARK_OAK_PLANKS));
                for (int k = 2; k <= 3; k++) { int x = cx + f.getStepX() * k, z = cz + f.getStepZ() * k; land.set(x, land.y(x, z), z, st(Blocks.GRAVEL)); }
                for (int k = -2; k <= 2; k += 4) { int x = cx + f.getStepX() * 2 + s.getStepX() * k, z = cz + f.getStepZ() * 2 + s.getStepZ() * k, g = land.y(x, z); land.set(x, g + 1, z, st(Blocks.STONE_BRICK_WALL)); land.set(x, g + 2, z, st(Blocks.LANTERN)); }
            } else switch (rng.nextInt(3)) {
                case 0 -> { // arco de pedra atras do altar
                    for (int k = -2; k <= 2; k += 4) { int x = cx - f.getStepX() * 2 + s.getStepX() * k, z = cz - f.getStepZ() * 2 + s.getStepZ() * k; for (int v = land.y(x, z) + 1; v <= y + 4; v++) land.set(x, v, z, st(rng.nextInt(4) == 0 ? Blocks.MOSSY_STONE_BRICKS : look.base)); }
                    for (int k = -2; k <= 2; k++) land.set(cx - f.getStepX() * 2 + s.getStepX() * k, y + 5, cz - f.getStepZ() * 2 + s.getStepZ() * k, st(look.base));
                    int x = cx - f.getStepX() * 2, z = cz - f.getStepZ() * 2;
                    land.set(x, y + 4, z, st(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true));
                }
                case 1 -> { // roda de pedras em pe
                    for (int k = 0; k < 8; k++) { int x = cx + (int) Math.round(3.6 * Math.cos(Math.TAU * k / 8)), z = cz + (int) Math.round(3.6 * Math.sin(Math.TAU * k / 8)), g = land.y(x, z), h = 1 + rng.nextInt(3); for (int v = 1; v <= h; v++) land.set(x, g + v, z, st(rng.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE)); if (k % 4 == 0) land.set(x, g + h + 1, z, st(Blocks.CANDLE).setValue(BlockStateProperties.LIT, true)); }
                }
                default -> { // totem de madeira com oferendas
                    int x = cx - f.getStepX() * 2, z = cz - f.getStepZ() * 2;
                    for (int v = land.y(x, z) + 1; v <= y + 5; v++) land.set(x, v, z, st(look.log));
                    land.set(x, y + 4, z, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f));
                    land.set(x + s.getStepX(), y + 5, z + s.getStepZ(), st(look.post)); land.set(x - s.getStepX(), y + 5, z - s.getStepZ(), st(look.post));
                    land.set(x, y + 6, z, st(look.lamp));
                    for (int k = -2; k <= 2; k += 4) { int u = cx + s.getStepX() * k, w = cz + s.getStepZ() * k; land.set(u, land.y(u, w) + 1, w, st(Blocks.DECORATED_POT)); }
                }
            }
            return;
        }
    }

    private static void camp(Land land, SmpAtlas.Definition def, String style, SplittableRandom rng) {
        for (int n = 0; n < 24; n++) {
            int cx = 5 + rng.nextInt(6), cz = 5 + rng.nextInt(6), y = land.flat(cx, cz, 4, 2);
            if (y == Integer.MIN_VALUE) continue;
            var c = CLOTH[rng.nextInt(CLOTH.length)];
            var look = look(style, rng.nextLong());
            land.set(cx, y + 1, cz, st(Blocks.CAMPFIRE));
            boolean ew = rng.nextBoolean();
            for (int k = -1; k <= 1; k++) for (int a = -2; a <= 2; a++) {
                // Barraca baixa a tres blocos do fogo.
                int x = cx + (ew ? -3 : a), z = cz + (ew ? a : -3), v = 2 - Math.abs(a);
                x += ew ? k : 0; z += ew ? 0 : k;
                if (x < 0 || x > 15 || z < 0 || z > 15) continue;
                land.soft(x, y + 1 + v, z, st(c));
            }
            int px = cx + 2, pz = cz + 1;
            land.set(px, land.y(px, pz) + 1, pz, st(Blocks.BARREL));
            land.data(px, land.y(px, pz) + 1, pz, entity(new Cell(0, 0, 0, st(Blocks.BARREL), null), def.id(), rng));
            land.soft(cx + 1, land.y(cx + 1, cz + 2) + 1, cz + 2, st(look.log).hasProperty(BlockStateProperties.AXIS) ? st(look.log).setValue(BlockStateProperties.AXIS, Direction.Axis.X) : st(look.log));
            if (rng.nextInt(100) < 55 && land.chunk instanceof ProtoChunk proto) proto.addEntity(villager(land.x0 + cx + 1, y + 1, land.z0 + cz + 1, look.folk, JOBS[rng.nextInt(JOBS.length)], false));
            return;
        }
    }

    // ---------------------------------------------------------------- placas e sinais

    private static CompoundTag text(String... lines) {
        var side = new CompoundTag();
        var list = new ListTag();
        for (int i = 0; i < 4; i++) list.add(StringTag.valueOf(net.minecraft.network.chat.Component.Serializer.toJson(net.minecraft.network.chat.Component.literal(i < lines.length ? lines[i] : ""), net.minecraft.core.RegistryAccess.EMPTY)));
        side.put("messages", list);
        side.putString("color", "black");
        var t = new CompoundTag();
        t.putString("id", "minecraft:sign");
        t.put("front_text", side);
        t.put("back_text", side.copy());
        t.putBoolean("is_waxed", true);
        return t;
    }

    private static String[] wrap(String s) {
        var out = new ArrayList<String>();
        var line = new StringBuilder();
        for (var w : s.split(" ")) { if (line.length() + w.length() > 13 && !line.isEmpty()) { out.add(line.toString()); line.setLength(0); } line.append(line.isEmpty() ? "" : " ").append(w); }
        out.add(line.toString());
        return out.toArray(String[]::new);
    }

    /** Poste alto com tabuas em seta. Cada tabua aponta de verdade para o lugar escrito nela. */
    private static void sign(NaturalChunkGenerator gen, Land land, NaturalIslands.Island island, SmpAtlas.Definition def, Town town, SplittableRandom rng) {
        for (int n = 0; n < 20; n++) {
            int cx = 5 + rng.nextInt(6), cz = 5 + rng.nextInt(6), y = land.flat(cx, cz, 1, 1);
            if (y == Integer.MIN_VALUE || land.road[cz << 4 | cx] < 2.2) continue;
            var look = look(def.repeatable() ? "" : DATA.ilhas.get(def.id()).e, island.salt());
            int wx = land.x0 + cx, wz = land.z0 + cz;
            record Mark(String name, double x, double z) {}
            var marks = new ArrayList<Mark>();
            if (town != null && Math.hypot(town.x - wx, town.z - wz) > 30) marks.add(new Mark(town.level >= 3 ? "Cidade" : town.level == 1 ? "Povoado" : "Vila", town.x, town.z));
            var chart = gen.naturalBiomes().chart();
            var near = chart.sites().filter(s -> !s.definition().repeatable() && s.island() != island && chart.atlas.realm(s.island().x()) == chart.atlas.realm(wx)).sorted(java.util.Comparator.comparingDouble(s -> Math.hypot(s.island().x() - wx, s.island().z() - wz))).limit(3).toList();
            for (var s : near) marks.add(new Mark(s.definition().name(), s.island().x(), s.island().z()));
            if (marks.isEmpty()) return;
            int count = Math.min(marks.size(), 2 + rng.nextInt(2)), tall = 3 + count * 2;
            land.set(cx, y, cz, st(look.base));
            for (int v = 1; v <= tall; v++) land.set(cx, y + v, cz, st(look.log));
            land.set(cx, y + tall + 1, cz, st(look.lamp));
            for (int k = 0; k < count; k++) {
                var m = marks.get(k);
                var d = Direction.getNearest((float) (m.x - wx), 0, (float) (m.z - wz));
                int v = y + tall - 2 * k;
                // Corpo de tres tabuas e ponta de escada: a seta se le de longe.
                for (int a = 1; a <= 3; a++) land.soft(cx + d.getStepX() * a, v, cz + d.getStepZ() * a, st(look.planks));
                land.soft(cx + d.getStepX() * 4, v, cz + d.getStepZ() * 4, look.stairs.defaultBlockState().setValue(StairBlock.FACING, d.getOpposite()));
                land.soft(cx + d.getStepX() * 3, v + 1, cz + d.getStepZ() * 3, look.stairs.defaultBlockState().setValue(StairBlock.FACING, d.getOpposite()));
                land.soft(cx - d.getStepX(), v, cz - d.getStepZ(), st(look.slab));
                double far = Math.hypot(m.x - wx, m.z - wz);
                var lines = new ArrayList<>(Arrays.asList(wrap(m.name)));
                if (lines.size() < 4) lines.add(far > 950 ? String.format(java.util.Locale.GERMANY, "%.1f km", far / 1000) : Math.round(far / 10) * 10 + " m");
                for (var side : new Direction[]{d.getClockWise(), d.getCounterClockWise()}) {
                    int x = cx + d.getStepX() * 2 + side.getStepX(), z = cz + d.getStepZ() * 2 + side.getStepZ();
                    if (x < 0 || x > 15 || z < 0 || z > 15 || !land.get(x, v, z).canBeReplaced()) continue;
                    land.set(x, v, z, look.sign.defaultBlockState().setValue(net.minecraft.world.level.block.WallSignBlock.FACING, side));
                    land.data(x, v, z, text(lines.toArray(String[]::new)));
                }
            }
            return;
        }
    }

    /** Sinais deixados por quem passou: pilha de pedras, fita amarrada ou seta riscada no chao, apontando para algo que existe. */
    private static void trace(NaturalChunkGenerator gen, Land land, NaturalIslands.Island island, Town town, SplittableRandom rng) {
        int cx = 5 + rng.nextInt(6), cz = 5 + rng.nextInt(6), y = land.flat(cx, cz, 2, 2);
        if (y == Integer.MIN_VALUE) return;
        int wx = land.x0 + cx, wz = land.z0 + cz;
        var spot = SmpTreasures.spot(gen.naturalBiomes(), island);
        double tx = spot != null && (town == null || rng.nextInt(3) == 0) ? spot.getMiddleBlockX() : town != null ? town.x : island.x(), tz = spot != null && (town == null || rng.nextInt(3) == 0) ? spot.getMiddleBlockZ() : town != null ? town.z : island.z();
        var d = Direction.getNearest((float) (tx - wx), 0, (float) (tz - wz));
        var s = d.getClockWise();
        switch (rng.nextInt(3)) {
            case 0 -> { // seta de pedra no chao
                var b = st(rng.nextBoolean() ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE);
                for (int a = -2; a <= 2; a++) mark(land, cx + d.getStepX() * a, cz + d.getStepZ() * a, b);
                for (int k = 1; k <= 2; k++) { mark(land, cx + d.getStepX() * (2 - k) + s.getStepX() * k, cz + d.getStepZ() * (2 - k) + s.getStepZ() * k, b); mark(land, cx + d.getStepX() * (2 - k) - s.getStepX() * k, cz + d.getStepZ() * (2 - k) - s.getStepZ() * k, b); }
            }
            case 1 -> { // pedras empilhadas, com a menor caida para o lado certo
                land.soft(cx, y + 1, cz, st(Blocks.COBBLESTONE)); land.soft(cx, y + 2, cz, st(Blocks.COBBLESTONE_WALL)); land.soft(cx, y + 3, cz, st(Blocks.STONE_BUTTON).setValue(BlockStateProperties.ATTACH_FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
                int x = cx + d.getStepX(), z = cz + d.getStepZ();
                land.soft(x, land.y(x, z) + 1, z, st(Blocks.COBBLESTONE_SLAB));
            }
            default -> { // estaca com fita vermelha
                land.soft(cx, y + 1, cz, st(Blocks.OAK_FENCE)); land.soft(cx, y + 2, cz, st(Blocks.OAK_FENCE));
                land.soft(cx + d.getStepX(), y + 2, cz + d.getStepZ(), Blocks.RED_WALL_BANNER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d));
                land.data(cx + d.getStepX(), y + 2, cz + d.getStepZ(), dummy());
            }
        }
    }

    private static CompoundTag dummy() { var t = new CompoundTag(); t.putString("id", "DUMMY"); return t; }

    private static void mark(Land land, int x, int z, BlockState s) { if (x >= 0 && x < 16 && z >= 0 && z < 16 && land.ok[z << 4 | x]) land.set(x, land.y(x, z), z, s); }

    // ---------------------------------------------------------------- bilhetes nas arvores

    /** Depois da vegetacao: um papel pregado num tronco, a altura dos olhos. */
    static void after(NaturalChunkGenerator gen, WorldGenLevel level, ChunkAccess chunk) {
        var src = gen.naturalBiomes();
        var chart = src.chart();
        if (DATA == null || chart == null || chart.atlas.version() != 2) return;
        var cp = chunk.getPos();
        int mx = cp.getMiddleBlockX(), mz = cp.getMiddleBlockZ();
        if (chart.atlas.realm(mx) == SmpAtlas.HELL) return;
        var island = src.layout().cellAt(mx, mz);
        var def = chart.definition(island);
        if (def == null || island.interior(mx, mz) < 4 || !def.repeatable() && level(def.id()) < 0 && !def.hub()) return;
        // As casinhas vem depois da mata e do que a ilha ja tinha: ocupam os gramados que sobraram.
        if (def.id().equals(SmpTiny.ID) && chunk instanceof ProtoChunk && island.interior(mx, mz) > 14) SmpTiny.put(new Land(chunk), island, gen.reserved(level, island, cp), new SplittableRandom(SmpClimate.mix(island.salt() ^ 0x74696E79L ^ cp.toLong() * 0x9E3779B97F4A7C15L)));
        var rng = new SplittableRandom(SmpClimate.mix(island.salt() ^ 0x70617065L ^ cp.toLong() * 0x9E3779B97F4A7C15L));
        if (rng.nextInt(def.repeatable() ? 34 : def.id().equals("ilha_do_japao") ? 6 : 17) != 0) return;
        var p = new BlockPos.MutableBlockPos();
        for (int n = 0; n < 60; n++) {
            int x = cp.getMinBlockX() + 1 + rng.nextInt(14), z = cp.getMinBlockZ() + 1 + rng.nextInt(14), y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!chunk.getBlockState(p.set(x, y, z)).is(BlockTags.LOGS)) continue;
            int foot = y;
            while (foot > y - 40 && chunk.getBlockState(p.set(x, foot, z)).is(BlockTags.LOGS)) foot--;
            if (y - foot < 3) continue;
            for (var d : Direction.Plane.HORIZONTAL) {
                int u = x + d.getStepX(), w = z + d.getStepZ();
                if (!chunk.getBlockState(p.set(u, foot + 2, w)).isAir() || !chunk.getBlockState(p.set(u, foot + 1, w)).getFluidState().isEmpty()) continue;
                chunk.setBlockState(p.set(u, foot + 2, w), FbBlocks.BILHETE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d), false);
                return;
            }
        }
    }
}
