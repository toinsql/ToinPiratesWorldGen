package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Porto da capital: quatro navios a venda atracados no pier sul e a doca de conserto no pier leste. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbPort {
    static final String[] SLOTS = {"pequeno", "medio", "grande", "especial"};
    /** Tres dias reais por oferta especial. */
    private static final long OFFER = 3 * 86_400_000L;
    private static final int PIER = SmpKingdom.PIER_END, FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private static final boolean READY = ModList.get().isLoaded("sable") && ModList.get().isLoaded("sableseas") && ModList.get().isLoaded("create");

    record Piece(BlockPos at, BlockState state, CompoundTag nbt) {}
    /** Navio pronto para montar: blocos no eixo do modelo, com a proa virada para bow. */
    record Hull(String id, String title, String text, int price, Direction bow, int waterline, List<Piece> blocks, BlockPos min, BlockPos max, BlockPos bearing, BlockPos anchor, int sails, int area, List<int[]> cloth, int color, String mark, boolean own, List<CompoundTag> extras) {
        int length() { return (bow.getAxis() == Direction.Axis.X ? max.getX() - min.getX() : max.getZ() - min.getZ()) + 1; }
        int beam() { return (bow.getAxis() == Direction.Axis.X ? max.getZ() - min.getZ() : max.getX() - min.getX()) + 1; }
        int draft() { return waterline - min.getY(); }
        int tall() { return Math.min(max.getY() - waterline, 30); }
    }

    /** Navio da pasta do autor: onde fica a venda, o casco lido e o que atrapalhou a leitura. */
    record Own(String id, String slot, JsonObject side, Hull hull, List<String> missing, String error) {}

    private static final Map<String, Hull> FIXED = new HashMap<>();
    static final Map<String, Own> OWN = new LinkedHashMap<>();
    private static final List<Hull> SPECIAL = new ArrayList<>();

    private FbPort() {}

    static Path folder() { return FMLPaths.CONFIGDIR.get().resolve(tpirateswg.MODID).resolve("navios"); }

    // ---- Catalogo -----------------------------------------------------------------------------------------------

    @SubscribeEvent static void start(ServerStartedEvent event) { reload(event.getServer()); }

    static boolean ready() { return READY; }

    /** Le de novo os navios do mod e os da pasta. A vitrine troca sozinha na proxima visita. */
    static void reload(MinecraftServer server) {
        FIXED.clear();
        SPECIAL.clear();
        OWN.clear();
        if (!READY) return;
        server.getResourceManager().listResources("navios", id -> id.getNamespace().equals(tpirateswg.MODID) && id.getPath().endsWith(".json")).forEach((id, res) -> {
            try (var in = res.openAsReader()) {
                var o = JsonParser.parseReader(in).getAsJsonObject();
                var hull = recipe(server, id.getPath().substring(7, id.getPath().length() - 5), o);
                if (hull != null) shelve(o.get("vaga").getAsString(), hull);
            } catch (Exception e) { LogUtils.getLogger().error("Navio {} ignorado", id, e); }
        });
        own(server);
        try {
            // O navio que aparece no menu: o maior dos construidos pelo autor. Sem nenhum, o menu monta o galeao do porto.
            var all = OWN.values().stream().map(Own::hull).filter(java.util.Objects::nonNull).max(java.util.Comparator.comparingInt(h -> h.blocks.size())).orElse(null);
            if (all != null) NbtIo.writeCompressed(model(all), FMLPaths.CONFIGDIR.get().resolve(tpirateswg.MODID).resolve("menu_navio.nbt"));
        } catch (Exception e) { LogUtils.getLogger().warn("Navio do menu nao gravado: {}", e.toString()); }
        LogUtils.getLogger().info("Porto: {} navios fixos, {} especiais", FIXED.size(), SPECIAL.size());
    }

    private static void shelve(String slot, Hull hull) { if (slot.equals("especial")) SPECIAL.add(hull); else FIXED.put(slot, hull); }

    /** NBT do autor: pequeno.nbt, medio.nbt e grande.nbt trocam a vaga; qualquer outro entra no rodizio de especiais. */
    private static void own(MinecraftServer server) {
        try {
            Files.createDirectories(folder());
            var help = folder().resolve("LEIA-ME.txt");
            if (!Files.exists(help)) Files.writeString(help, """
                    Navios do porto (.nbt salvo com bloco de estrutura ou Create).

                    O jeito mais facil e pelo jogo: /floodborn navios abre o menu, arraste o arquivo para a janela.
                    Tambem da para colocar os arquivos aqui e reiniciar o mundo:

                    pequeno.nbt, medio.nbt, grande.nbt  trocam os tres navios fixos do porto da capital.
                    qualquer outro nome                 entra no rodizio de ofertas especiais.

                    Opcional: um .json com o mesmo nome, por exemplo pequeno.json
                    {"titulo": "Minha Chalupa", "texto": "Uma frase.", "preco": 150000, "proa": "north", "agua": 2, "vaga": "pequeno"}
                    proa = para onde o navio aponta (north, south, east, west). agua = quantos blocos ficam embaixo d'agua.
                    vaga = pequeno, medio, grande, especial ou guardado (guardado nao vai a venda).
                    """);
            try (var list = Files.list(folder())) {
                for (var f : list.filter(p -> p.toString().endsWith(".nbt")).sorted().toList()) {
                    String name = f.getFileName().toString().replace(".nbt", "");
                    var o = new JsonObject();
                    String slot = "especial";
                    try {
                        var side = folder().resolve(name + ".json");
                        if (Files.exists(side)) o = JsonParser.parseString(Files.readString(side)).getAsJsonObject();
                        slot = o.has("vaga") ? o.get("vaga").getAsString() : List.of(SLOTS).contains(name) ? name : "especial";
                        var missing = new ArrayList<String>();
                        var hull = read(server, name, o, Files.readAllBytes(f), missing);
                        OWN.put(name, new Own(name, slot, o, hull, missing, ""));
                        if (slot.equals("especial")) SPECIAL.add(hull); else if (List.of(SLOTS).contains(slot)) FIXED.put(slot, hull);
                    } catch (Exception e) {
                        LogUtils.getLogger().error("Navio {} ignorado", f, e);
                        OWN.put(name, new Own(name, slot, o, null, List.of(), e instanceof IllegalArgumentException && e.getMessage() != null ? e.getMessage() : "Não consegui ler este arquivo."));
                    }
                }
            }
        } catch (java.io.IOException e) { LogUtils.getLogger().warn("Pasta de navios indisponivel", e); }
    }

    /** Le o .nbt inteiro: blocos, cola, quadros e o que falta de mod. Reclama em portugues quando nao serve. */
    static Hull read(MinecraftServer server, String name, JsonObject o, byte[] file, List<String> missing) throws java.io.IOException {
        boolean zip = file.length > 2 && (file[0] & 255) == 0x1f && (file[1] & 255) == 0x8b;
        var heap = NbtAccounter.create(256L << 20);
        var in = new java.io.ByteArrayInputStream(file);
        var tag = zip ? NbtIo.readCompressed(in, heap) : NbtIo.read(new java.io.DataInputStream(in), heap);
        if (!tag.contains("blocks") || !tag.contains("palette") && !tag.contains("palettes")) throw new IllegalArgumentException("Este arquivo não é uma estrutura do bloco de estrutura nem do Create.");
        for (var s : tag.contains("palette") ? tag.getList("palette", 10) : tag.getList("palettes", 9).getList(0)) {
            var id = ResourceLocation.tryParse(((CompoundTag) s).getString("Name"));
            if (id != null && !BuiltInRegistries.BLOCK.containsKey(id) && !missing.contains(id.toString())) missing.add(id.toString());
        }
        var extras = new ArrayList<CompoundTag>();
        for (var e : tag.getList("entities", 10)) {
            String id = ((CompoundTag) e).getCompound("nbt").getString("id");
            if (id.endsWith("_glue") || id.endsWith("item_frame") || id.equals("minecraft:painting") || id.equals("minecraft:armor_stand")) extras.add((CompoundTag) e);
        }
        var map = cells(server.getStructureManager().readStructure(tag));
        if (!o.has("proa")) for (var p : map.values()) if (is(p.state, "sableseas:deck_wheel"))
            o.addProperty("proa", p.state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.SOUTH).getOpposite().getName());
        var hull = finish(name, o, map, List.of(), null, null, extras, crc(file) + o.toString().hashCode());
        if (hull == null) throw new IllegalArgumentException("O arquivo não tem nenhum bloco que este jogo conheça.");
        return hull;
    }

    static boolean is(BlockState s, String id) { return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals(id); }
    private static String crc(byte[] b) { var c = new java.util.zip.CRC32(); c.update(b); return Long.toHexString(c.getValue()); }

    private static Map<BlockPos, Piece> cells(StructureTemplate t) {
        var out = new LinkedHashMap<BlockPos, Piece>();
        var tag = t.save(new CompoundTag());
        var pal = tag.contains("palette") ? tag.getList("palette", 10) : tag.getList("palettes", 9).getList(0);
        var states = new ArrayList<BlockState>();
        for (var s : pal) states.add(net.minecraft.nbt.NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) s));
        for (var e : tag.getList("blocks", 10)) {
            var b = (CompoundTag) e;
            var p = b.getList("pos", 3);
            var at = new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2));
            var state = states.get(b.getInt("state"));
            var nbt = b.contains("nbt") ? b.getCompound("nbt").copy() : null;
            if (state.is(Blocks.JIGSAW)) { state = parse(nbt == null ? "minecraft:air" : nbt.getString("final_state")); nbt = null; }
            out.put(at, new Piece(at, state, nbt));
        }
        return out;
    }

    static BlockState parse(String s) {
        try { return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState(); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { LogUtils.getLogger().warn("Bloco de navio desconhecido: {}", s); return Blocks.AIR.defaultBlockState(); }
    }

    private static BlockPos pos(JsonArray a) { return new BlockPos(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt()); }

    private static Hull recipe(MinecraftServer server, String id, JsonObject o) {
        return recipe(server.getStructureManager().get(ResourceLocation.parse(o.get("modelo").getAsString())).orElse(null), id, o);
    }

    private static final Set<String> FRAMED = Set.of("jangada", "veleiro", "almirante");

    /** O navio do menu, em blocos, sem mundo aberto: o do autor guardado na ultima partida, ou o galeao lido do mod instalado. */
    static CompoundTag menuShip(String name) throws java.io.IOException {
        var kept = FMLPaths.CONFIGDIR.get().resolve(tpirateswg.MODID).resolve("menu_navio.nbt");
        if (name == null && Files.exists(kept)) return NbtIo.readCompressed(kept, NbtAccounter.create(64L << 20));
        try (var in = FbPort.class.getResourceAsStream("/data/tpirateswg/" + (FRAMED.contains(name == null ? "" : name) ? "quadros/" : "navios/") + (name == null ? "galeao" : name) + ".json")) {
            var o = JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var id = ResourceLocation.parse(o.get("modelo").getAsString());
            // A pasta de dados nem sempre tem o nome do mod: procura em todos.
            String path = "data/" + id.getNamespace() + "/structure/" + id.getPath() + ".nbt";
            var file = net.neoforged.fml.ModList.get().getModFiles().stream().map(m -> m.getFile().findResource(path)).filter(Files::exists).findFirst().orElse(null);
            if (file == null) return null;
            var t = new StructureTemplate();
            try (var raw = Files.newInputStream(file)) { t.load(BuiltInRegistries.BLOCK.asLookup(), NbtIo.readCompressed(raw, NbtAccounter.create(64L << 20))); }
            var hull = recipe(t, "galeao", o);
            return hull == null ? null : model(hull);
        }
    }

    private static Hull recipe(StructureTemplate t, String id, JsonObject o) {
        if (t == null) { LogUtils.getLogger().warn("Navio {} sem o mod do casco {}", id, o.get("modelo")); return null; }
        var map = cells(t);
        // So para ver no quadro: o modelo como o mod fez, sem agua nem marcas de montagem.
        if (o.has("quadro")) {
            var keep = o.has("caixa") ? o.getAsJsonArray("caixa") : null;
            map.values().removeIf(p -> p.state.is(Blocks.JIGSAW) || p.state.is(Blocks.STRUCTURE_BLOCK) || p.state.is(Blocks.ICE) || p.state.is(net.minecraft.tags.BlockTags.CORAL_BLOCKS) || p.state.is(Blocks.KELP) || p.state.is(Blocks.SEAGRASS)
                    || keep != null && (p.at.getX() < keep.get(0).getAsInt() || p.at.getY() < keep.get(1).getAsInt() || p.at.getZ() < keep.get(2).getAsInt() || p.at.getX() > keep.get(3).getAsInt() || p.at.getY() > keep.get(4).getAsInt() || p.at.getZ() > keep.get(5).getAsInt()));
            return finish(id, o, map, List.of(), null, null, null, id);
        }
        for (var r : o.getAsJsonArray("tira")) { var a = r.getAsJsonArray(); for (int x = a.get(0).getAsInt(); x <= a.get(3).getAsInt(); x++) map.remove(new BlockPos(x, a.get(1).getAsInt(), a.get(2).getAsInt())); }
        var pal = new ArrayList<BlockState>();
        for (var s : o.getAsJsonArray("paleta")) pal.add(parse(s.getAsString()));
        for (var r : o.getAsJsonArray("poe")) {
            var a = r.getAsJsonArray();
            var at = pos(a);
            CompoundTag nbt = null;
            if (a.size() > 4) {
                var j = a.get(4).getAsJsonObject();
                nbt = (CompoundTag) com.mojang.serialization.JsonOps.INSTANCE.convertTo(net.minecraft.nbt.NbtOps.INSTANCE, j);
            }
            map.put(at, new Piece(at, pal.get(a.get(3).getAsInt()), nbt));
        }
        var cloth = new ArrayList<int[]>();
        for (var v : o.getAsJsonArray("velas")) { var a = v.getAsJsonArray(); cloth.add(new int[]{a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt(), a.get(3).getAsInt(), a.get(4).getAsInt()}); }
        return finish(id, o, map, cloth, pos(o.getAsJsonArray("mancal")), pos(o.getAsJsonArray("ancora")), null, crc(o.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }

    private static final Set<String> LOOT = Set.of("LootTable", "LootTableSeed", "Items", "loot_table", "item", "TargetSpawnpoint");
    /** Rede de rotacao do Create: guarda lugares do mundo onde foi salva. Sem ela as pecas se ligam de novo sozinhas. */
    private static final Set<String> MOVING = Set.of("Source", "Network", "Speed", "NeedsSpeedUpdate", "Running");

    private static Hull finish(String id, JsonObject o, Map<BlockPos, Piece> map, List<int[]> cloth, BlockPos bearing, BlockPos anchor, List<CompoundTag> extras, String mark) {
        boolean own = extras != null;
        var list = new ArrayList<Piece>();
        int[] lo = {999, 999, 999}, hi = {-999, -999, -999};
        int area = 0;
        boolean read = cloth.isEmpty();
        cloth = new ArrayList<>(cloth);
        for (var p : map.values()) {
            var s = p.state;
            if (s.isAir() || s.is(Blocks.STRUCTURE_VOID) || s.liquid() || s.is(Blocks.SPAWNER)) continue;
            if (s.hasProperty(BlockStateProperties.WATERLOGGED)) s = s.setValue(BlockStateProperties.WATERLOGGED, false);
            var nbt = p.nbt;
            if (nbt != null) {
                nbt = nbt.copy();
                var name = BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();
                if (own) {
                    nbt.remove("LootTable"); nbt.remove("LootTableSeed");
                    if (nbt.contains("Network") || nbt.contains("Speed") || nbt.contains("Running")) MOVING.forEach(nbt::remove);
                } else LOOT.forEach(nbt::remove);
                if (name.equals("create:mechanical_bearing") && bearing == null) bearing = p.at;
                if (nbt.getBoolean("Hung") && read) cloth.add(new int[]{p.at.getX(), p.at.getY(), p.at.getZ(), nbt.getInt("Width"), nbt.getInt("Height")});
            }
            if (is(s, "sableseas:anchor")) { if (anchor == null) anchor = p.at; if (own) nbt = null; } // corrente e guias sao ligadas de novo na agua
            list.add(new Piece(p.at, s, nbt));
            int[] v = {p.at.getX(), p.at.getY(), p.at.getZ()};
            for (int i = 0; i < 3; i++) { lo[i] = Math.min(lo[i], v[i]); hi[i] = Math.max(hi[i], v[i]); }
        }
        if (list.isEmpty()) return null;
        if (hi[0] - lo[0] > 120 || hi[1] - lo[1] > 120 || hi[2] - lo[2] > 120 || list.size() > 40_000) throw new IllegalArgumentException("Grande demais: " + (hi[0] - lo[0] + 1) + " x " + (hi[1] - lo[1] + 1) + " x " + (hi[2] - lo[2] + 1) + ", " + list.size() + " blocos. O limite é 121 de lado e 40 mil blocos.");
        for (var c : cloth) area += c[3] * c[4];
        var bow = o.has("proa") ? Direction.byName(o.get("proa").getAsString()) : Direction.NORTH;
        return new Hull(id, o.has("titulo") ? o.get("titulo").getAsString() : id.replace('_', ' '), o.has("texto") ? o.get("texto").getAsString() : "", o.has("preco") ? o.get("preco").getAsInt() : Math.max(100_000, list.size() * 900),
                bow == null || bow.getAxis().isVertical() ? Direction.NORTH : bow, o.has("linha") ? o.get("linha").getAsInt() : lo[1] + (o.has("agua") ? o.get("agua").getAsInt() : 2), List.copyOf(list), new BlockPos(lo[0], lo[1], lo[2]), new BlockPos(hi[0], hi[1], hi[2]), bearing, anchor, cloth.size(), area, cloth, o.has("cor") ? o.get("cor").getAsInt() : 0xFFF1D5, mark, own, own ? List.copyOf(extras) : List.of());
    }

    static Hull offer(int slot) {
        if (slot < 3) return FIXED.get(SLOTS[slot]);
        return SPECIAL.isEmpty() ? null : SPECIAL.get((int) (System.currentTimeMillis() / OFFER % SPECIAL.size()));
    }
    private static long ends() { return OFFER - System.currentTimeMillis() % OFFER; }
    /** A oferta sai 30% mais barata. Fama assusta o vendedor: ate 25% de desconto. */
    static int price(ServerPlayer p, int slot, Hull h) { double v = h.price * (slot == 3 ? .7 : 1) * (1 - .25 * FbBounty.fear(p)); return (int) (Math.round(v / 1000) * 1000); }

    // ---- Montagem ------------------------------------------------------------------------------------------------------

    private static Rotation turn(Direction from, Direction to) { return Rotation.values()[Math.floorMod(to.get2DDataValue() - from.get2DDataValue(), 4)]; }
    private static BlockPos spin(BlockPos p, Rotation r) { return StructureTemplate.transform(p, net.minecraft.world.level.block.Mirror.NONE, r, BlockPos.ZERO); }

    /** Canto do modelo para que o meio do casco caia em center com a linha d'agua no nivel do mar. */
    private static BlockPos origin(Hull h, Rotation r, BlockPos center, int sea) {
        var a = spin(h.min, r); var b = spin(h.max, r);
        return new BlockPos(center.getX() - (a.getX() + b.getX()) / 2, sea - h.waterline, center.getZ() - (a.getZ() + b.getZ()) / 2);
    }

    private static List<BlockPos> stamp(ServerLevel level, Hull h, Rotation r, BlockPos origin, int open) {
        var out = new ArrayList<BlockPos>(h.blocks.size());
        var drums = new HashMap<UUID, UUID>(); // cada copia tem seus proprios guinchos
        for (var p : h.blocks) {
            var at = origin.offset(spin(p.at, r));
            var state = p.state.rotate(level, at, r);
            level.setBlock(at, state, FLAGS);
            out.add(at);
        }
        for (var p : h.blocks) {
            if (p.nbt == null) continue;
            var at = origin.offset(spin(p.at, r));
            var be = level.getBlockEntity(at);
            if (be == null) continue;
            var nbt = p.nbt.copy();
            if (open == 60) LOOT.forEach(nbt::remove); // vitrine nao entrega carga
            if (nbt.hasUUID("DrumId")) nbt.putUUID("DrumId", drums.computeIfAbsent(nbt.getUUID("DrumId"), k -> UUID.randomUUID()));
            if (nbt.contains("winch")) {
                int[] v = nbt.getIntArray("winch").length == 3 ? nbt.getIntArray("winch") : ints(nbt.get("winch"));
                nbt.remove("winch");
                nbt.putLong("Line", spin(new BlockPos(v[0], v[1], v[2]), r).asLong());
                nbt.putUUID("DrumId", UUID.randomUUID());
                nbt.putInt("RouteFacing", level.getBlockState(at).getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH).get2DDataValue());
            }
            if (nbt.getBoolean("Hung") && open >= 0) { nbt.putInt("Opening", open); nbt.putInt("Target", open); }
            nbt.putInt("x", at.getX()); nbt.putInt("y", at.getY()); nbt.putInt("z", at.getZ());
            be.loadWithComponents(nbt, level.registryAccess());
            be.setChanged();
            level.sendBlockUpdated(at, be.getBlockState(), be.getBlockState(), 2);
        }
        return out;
    }

    /** Cola do Create, quadros e molduras do navio do autor. O Sable leva junto quando monta. */
    private static void extras(ServerLevel level, Hull h, Rotation r, BlockPos origin) {
        for (var e : h.extras) {
            var pos = e.getList("pos", 6); var cell = e.getList("blockPos", 3);
            var nbt = e.getCompound("nbt").copy();
            nbt.remove("UUID");
            var v = StructureTemplate.transform(new net.minecraft.world.phys.Vec3(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)), net.minecraft.world.level.block.Mirror.NONE, r, BlockPos.ZERO).add(origin.getX(), origin.getY(), origin.getZ());
            var list = new ListTag();
            for (double d : new double[]{v.x, v.y, v.z}) list.add(net.minecraft.nbt.DoubleTag.valueOf(d));
            nbt.put("Pos", list);
            var tile = origin.offset(spin(new BlockPos(cell.getInt(0), cell.getInt(1), cell.getInt(2)), r));
            nbt.putInt("TileX", tile.getX()); nbt.putInt("TileY", tile.getY()); nbt.putInt("TileZ", tile.getZ());
            net.minecraft.world.entity.EntityType.create(nbt, level).ifPresent(x -> {
                float yaw = x.rotate(r) + x.mirror(net.minecraft.world.level.block.Mirror.NONE) - x.getYRot();
                x.moveTo(v.x, v.y, v.z, yaw, x.getXRot());
                level.addFreshEntity(x);
            });
        }
    }

    private static int[] ints(net.minecraft.nbt.Tag t) {
        if (t instanceof net.minecraft.nbt.CollectionTag<?> l) { var v = new int[l.size()]; for (int i = 0; i < v.length; i++) v[i] = ((net.minecraft.nbt.NumericTag) l.get(i)).getAsInt(); return v; }
        return new int[3];
    }

    /** Vaga livre na agua perto daqui: {centro, proa}, ou null. */
    static Object[] berth(ServerLevel level, BlockPos near, Hull h, int from, int to) {
        int depth = h.draft() + 2, half = h.length() / 2 + 2, side = h.beam() / 2 + 2, tall = h.tall();
        // O navio do autor desce virado como foi construido, quando couber: menos pecas para girar.
        if (h.own) for (var bow : new Direction[]{h.bow, h.bow.getOpposite()}) { var at = berth(level, near, h, from, to, depth, half, side, tall, new Direction[]{bow}); if (at != null) return at; }
        return berth(level, near, h, from, to, depth, half, side, tall, new Direction[]{Direction.SOUTH, Direction.EAST});
    }

    private static Object[] berth(ServerLevel level, BlockPos near, Hull h, int from, int to, int depth, int half, int side, int tall, Direction[] bows) {
        int sea = level.getSeaLevel();
        Object[] best = null;
        double close = Double.MAX_VALUE;
        for (int dx = -to; dx <= to; dx += 4) for (int dz = -to; dz <= to; dz += 4) {
            double d = Math.hypot(dx, dz);
            if (d < from || d > to || d >= close) continue;
            for (var bow : bows) {
                int rx = bow.getAxis() == Direction.Axis.X ? half : side, rz = bow.getAxis() == Direction.Axis.X ? side : half;
                if (!clear(level, near.getX() + dx, near.getZ() + dz, rx, rz, sea, depth, tall)) continue;
                if (!fits(level, h, new BlockPos(near.getX() + dx, sea, near.getZ() + dz), bow)) continue;
                close = d;
                best = new Object[]{new BlockPos(near.getX() + dx, sea, near.getZ() + dz), bow};
                break;
            }
        }
        return best;
    }

    /** Bloco por bloco: um mastro fino da vitrine passa entre as amostras de clear, mas nao por aqui. */
    private static boolean fits(ServerLevel level, Hull h, BlockPos center, Direction bow) {
        var r = turn(h.bow, bow);
        var o = origin(h, r, center, level.getSeaLevel());
        var p = new BlockPos.MutableBlockPos();
        for (var b : h.blocks) {
            var at = o.offset(spin(b.at, r));
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                var s = level.getBlockState(p.set(at.getX() + dx, at.getY(), at.getZ() + dz));
                if (!s.isAir() && !s.canBeReplaced()) return false;
            }
        }
        return true;
    }

    private static boolean clear(ServerLevel level, int cx, int cz, int rx, int rz, int sea, int depth, int tall) {
        var p = new BlockPos.MutableBlockPos();
        for (int x = -rx; ; x = Math.min(rx, x + 3)) {
            for (int z = -rz; ; z = Math.min(rz, z + 3)) {
                if (level.getChunkSource().getChunkNow(cx + x >> 4, cz + z >> 4) == null) return false;
                if (!level.getFluidState(p.set(cx + x, sea - 1, cz + z)).is(net.minecraft.tags.FluidTags.WATER) || !level.getFluidState(p.set(cx + x, sea - depth, cz + z)).is(net.minecraft.tags.FluidTags.WATER)) return false;
                for (int y = 0; y < tall; y += 5) if (!level.isEmptyBlock(p.set(cx + x, sea + y, cz + z))) return false;
                if (z == rz) break;
            }
            if (x == rx) break;
        }
        return !FbYard.busy(level, new AABB(cx - rx, sea - depth, cz - rz, cx + rx, sea + 12, cz + rz));
    }

    /** Monta no ar, bem acima do porto, vira navio e desce na vaga. */
    private static BlockPos moored = BlockPos.ZERO;
    static String launch(ServerPlayer p, Hull h, BlockPos near) {
        var level = p.serverLevel();
        var spot = berth(level, near, h, 14, 100);
        if (spot == null) return "Não há vaga livre no cais. Tire um navio daqui e volte.";
        var r = turn(h.bow, (Direction) spot[1]);
        var center = (BlockPos) spot[0];
        moored = center;
        int lift = level.getMaxBuildHeight() - (h.max.getY() - h.min.getY()) - 6;
        var sky = origin(h, r, center, lift + h.waterline - h.min.getY());
        var sea = origin(h, r, center, level.getSeaLevel());
        for (var b : h.blocks) if (!level.isEmptyBlock(sky.offset(spin(b.at, r)))) return "O céu sobre o cais está ocupado.";
        var cells = stamp(level, h, r, sky, 0);
        extras(level, h, r, sky);
        return FbYard.assemble(p, h, cells, sky, sea) ? null : "O estaleiro não conseguiu montar o casco.";
    }

    /** Teste dirigido: o navio nasce exatamente neste ponto do mar. */
    static String qa(ServerPlayer p, int slot, BlockPos center) {
        var level = p.serverLevel(); var h = offer(slot);
        if (h == null) return "sem navio " + slot;
        var r = Rotation.NONE;
        int lift = level.getMaxBuildHeight() - (h.max.getY() - h.min.getY()) - 6;
        var sky = origin(h, r, center, lift + h.waterline - h.min.getY());
        var cells = stamp(level, h, r, sky, 0);
        extras(level, h, r, sky);
        return h.title + " " + cells.size() + " blocos, montou " + FbYard.assemble(p, h, cells, sky, origin(h, r, center, level.getSeaLevel()));
    }

    /** Solta o navio do menu de debug na agua mais perto de quem testa. */
    static String trial(ServerPlayer p, Hull h) {
        String fail = launch(p, h, p.blockPosition());
        if (fail != null) return fail.startsWith("Não há vaga") ? "Não achei água livre e funda a menos de cem passos. Vá para perto do mar aberto e teste de novo." : fail;
        FbNet.send(p, "porto_feito", FbNet.tag("n", h.title, "x", moored.getX(), "z", moored.getZ()));
        return null;
    }

    // ---- Vitrine e doca ----------------------------------------------------------------------------------------------------

    /** O que o porto construiu: cada vaga guarda o navio exposto e as celulas ocupadas. */
    static final class Quay extends SavedData {
        private static final Factory<Quay> FACTORY = new Factory<>(Quay::new, (t, r) -> { var q = new Quay(); q.data = t.getCompound("d"); return q; });
        CompoundTag data = new CompoundTag();
        private Set<Long> guard;
        static Quay get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "tpirateswg_porto"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { t.put("d", data); return t; }
        Set<Long> guard() {
            if (guard == null) { guard = new HashSet<>(); for (var k : data.getAllKeys()) for (long v : data.getCompound(k).getLongArray("c")) guard.add(v); }
            return guard;
        }
    }

    /** Navio exposto e estacas da doca nao podem ser quebrados. */
    static boolean guarded(ServerLevel level, BlockPos pos) { return Math.abs(pos.getX()) < PIER + 90 && Math.abs(pos.getZ()) < PIER + 90 && Quay.get(level).guard().contains(pos.asLong()); }

    private static final double[][] SHOW = {{1, .16}, {1, .62}, {-1, .24}, {-1, .74}};

    @SubscribeEvent static void visit(PlayerTickEvent.Post event) {
        if (!READY || !(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 100 != 47 || Math.abs(p.getBlockX()) > PIER + 260 || Math.abs(p.getBlockZ()) > PIER + 260) return;
        var level = p.serverLevel();
        if (!SmpNpcs.smp(level) || !SmpKingdom.contains(((NaturalChunkGenerator) level.getChunkSource().getGenerator()).naturalBiomes(), BlockPos.ZERO)) return;
        var quay = Quay.get(level);
        // Os dois portos existem desde a primeira visita, venha a pessoa de onde vier: um de cada vez, com o trecho carregado de proposito.
        boolean south = !quay.data.contains("cais_navios") || !quay.data.contains("armador") || p.getBlockZ() > PIER - 130 && Math.abs(p.getBlockX()) < 90;
        if (south) {
            if (!quay.data.contains("armador")) hold(level, new BlockPos(0, 0, PIER - 60));
            if (!pier(level, quay, "cais_navios", Direction.SOUTH)) return;
            staff(level, quay, "armador", new BlockPos(0, 0, PIER - 14), SmpNpcEntity.Role.ARMADOR);
            for (int i = 0; i < 4; i++) if (show(level, quay, i)) return;
            if (!quay.data.contains("armador")) return;
        }
        if (!quay.data.contains("cais_doca") || !quay.data.contains("carpinteiro") || !quay.data.contains("doca") || p.getBlockX() > PIER - 130 && Math.abs(p.getBlockZ()) < 90) {
            if (!quay.data.contains("carpinteiro") || !quay.data.contains("doca")) hold(level, new BlockPos(PIER - 60, 0, 0));
            if (!pier(level, quay, "cais_doca", Direction.EAST)) return;
            staff(level, quay, "carpinteiro", new BlockPos(PIER - 14, 0, 0), SmpNpcEntity.Role.CARPINTEIRO);
            docks(level, quay);
        }
    }

    private static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> HOLD = net.minecraft.server.level.TicketType.create("tpirateswg_porto", java.util.Comparator.comparingLong(net.minecraft.world.level.ChunkPos::toLong), 260);
    static void hold(ServerLevel level, BlockPos at) { var c = new net.minecraft.world.level.ChunkPos(at); level.getChunkSource().addRegionTicket(HOLD, c, 9, c); }

    private static void staff(ServerLevel level, Quay quay, String key, BlockPos at, SmpNpcEntity.Role role) {
        if (quay.data.contains(key) || level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) == null) return;
        var top = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
        if (SmpNpcs.place(level, top, role, new SplittableRandom(key.hashCode())) == null) return;
        quay.data.put(key, FbNet.tag("ok", 1));
        quay.setDirty();
    }

    static boolean ready(ServerLevel level, int x0, int z0, int x1, int z1) {
        for (int x = x0 >> 4; x <= x1 >> 4; x++) for (int z = z0 >> 4; z <= z1 >> 4; z++) if (level.getChunkSource().getChunkNow(x, z) == null) return false;
        return true;
    }

    /** Navio de verdade em blocos, amarrado de proa para o pier, com as velas abertas. */
    private static boolean show(ServerLevel level, Quay quay, int slot) {
        var h = offer(slot);
        if (h == null) return false;
        var old = quay.data.getCompound(SLOTS[slot]);
        if (old.getString("id").equals(h.id) && old.getString("m").equals(h.mark)) return false;
        long now = level.getGameTime();
        if (old.getLong("tenta") > now) return false;
        int sea = level.getSeaLevel(), sign = (int) SHOW[slot][0];
        // O Sable olha os blocos vizinhos de cada tabua: sem o trecho em volta pronto o servidor inteiro espera por ele.
        int wide = Math.max(h.length(), h.beam()) + 20, mid = (int) (SHOW[slot][0] * (SmpKingdom.PIER_HALF_WIDTH + 3 + (h.length() + 1) / 2));
        if (!ready(level, mid - wide / 2 - 4, PIER - 58 - wide / 2, mid + wide / 2 + 4, PIER + wide / 2 + 48)) { hold(level, new BlockPos(mid, 0, PIER - 30)); return true; }
        for (long c : old.getLongArray("c")) { var at = BlockPos.of(c); level.setBlock(at, at.getY() < sea ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), FLAGS); }
        var bow = sign > 0 ? Direction.WEST : Direction.EAST;
        var r = turn(h.bow, bow);
        int x = sign * (SmpKingdom.PIER_HALF_WIDTH + 3 + (h.length() + 1) / 2), base = PIER - 58 + (int) (SHOW[slot][1] * 58);
        BlockPos center = null;
        for (int k = 0; k < 24 && center == null; k++) {
            int z = base + (k % 2 == 0 ? k / 2 : -(k + 1) / 2) * 4;
            if (clear(level, x, z, h.length() / 2 + 1, h.beam() / 2 + 1, sea, h.draft() + 1, h.tall())) center = new BlockPos(x, sea, z);
        }
        if (center == null) { quay.data.put(SLOTS[slot], FbNet.tag("tenta", now + 1200)); quay.guard = null; quay.setDirty(); return true; }
        var origin = origin(h, r, center, sea);
        var cells = new HashSet<Long>();
        for (var b : stamp(level, h, r, origin, 60)) cells.add(b.asLong());
        dry(level, cells, origin.offset(spin(h.min, r)), origin.offset(spin(h.max, r)), sea);
        var t = FbNet.tag("id", h.id, "m", h.mark);
        t.put("c", new LongArrayTag(cells.stream().mapToLong(v -> v).toArray()));
        quay.data.put(SLOTS[slot], t);
        quay.guard = null;
        quay.setDirty();
        return true;
    }

    /** Tira a agua de dentro do casco: o que nao se alcanca por fora fica seco. */
    private static void dry(ServerLevel level, Set<Long> solid, BlockPos a, BlockPos b, int sea) {
        int x0 = Math.min(a.getX(), b.getX()) - 1, x1 = Math.max(a.getX(), b.getX()) + 1, z0 = Math.min(a.getZ(), b.getZ()) - 1, z1 = Math.max(a.getZ(), b.getZ()) + 1, y0 = Math.min(a.getY(), b.getY()) - 1;
        var wet = new HashSet<Long>();
        var todo = new java.util.ArrayDeque<BlockPos>();
        todo.add(new BlockPos(x0, y0, z0));
        wet.add(todo.peek().asLong());
        while (!todo.isEmpty()) {
            var p = todo.poll();
            for (var d : Direction.values()) {
                var q = p.relative(d);
                if (q.getX() < x0 || q.getX() > x1 || q.getZ() < z0 || q.getZ() > z1 || q.getY() < y0 || q.getY() >= sea || solid.contains(q.asLong()) || !wet.add(q.asLong())) continue;
                todo.add(q);
            }
        }
        var dry = new ArrayList<Long>();
        for (int y = y0; y < sea; y++) for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            var q = new BlockPos(x, y, z);
            if (solid.contains(q.asLong()) || wet.contains(q.asLong()) || level.isEmptyBlock(q)) continue;
            level.setBlock(q, Blocks.AIR.defaultBlockState(), FLAGS);
            dry.add(q.asLong());
        }
        solid.addAll(dry);
    }

    /** O cais inteiro, da areia ate a agua funda: tabuado, estacas ate o fundo, lanternas, carga e a barraca de quem atende. */
    private static boolean pier(ServerLevel level, Quay quay, String key, Direction out) {
        if (quay.data.contains(key)) return true;
        int sea = level.getSeaLevel(), half = SmpKingdom.PIER_HALF_WIDTH, land = PIER;
        var side = out.getClockWise();
        // Anda da ponta para a ilha ate pisar em terra firme.
        for (int n = PIER; n > PIER - 200; n--) {
            var at = BlockPos.ZERO.relative(out, n);
            var chunk = level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4);
            if (chunk == null) return false;
            land = n;
            if (chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, at.getX() & 15, at.getZ() & 15) >= sea) break;
        }
        // Os vizinhos de cada tabua tambem precisam estar prontos: sem isso o servidor inteiro espera por eles.
        var from = BlockPos.ZERO.relative(out, land - 2); var to = BlockPos.ZERO.relative(out, PIER);
        if (!ready(level, Math.min(from.getX(), to.getX()) - half - 16, Math.min(from.getZ(), to.getZ()) - half - 16, Math.max(from.getX(), to.getX()) + half + 16, Math.max(from.getZ(), to.getZ()) + half + 16)) return false;
        var rng = new SplittableRandom(key.hashCode());
        var todo = new ArrayList<Piece>();
        var axis = out.getAxis();
        for (int n = land - 2; n <= PIER; n++) for (int w = -half; w <= half; w++) {
            var at = BlockPos.ZERO.relative(out, n).relative(side, w).atY(sea);
            if (level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) == null) return false;
            boolean rim = Math.abs(w) == half, beam = rim || n == PIER, post = rim && (PIER - n) % 8 == 0;
            if (!level.getBlockState(at).isAir() && !level.getBlockState(at).canBeReplaced()) continue;
            var deck = beam ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, rim ? axis : side.getAxis())
                    : rng.nextInt(9) == 0 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
            todo.add(new Piece(at, deck, null));
            if (post || w == 0 && (PIER - n) % 16 == 8) for (int y = sea - 1; y > sea - 44 && !level.getBlockState(at.atY(y)).isFaceSturdy(level, at.atY(y), Direction.UP); y--) todo.add(new Piece(at.atY(y), Blocks.DARK_OAK_LOG.defaultBlockState(), null));
            if (post) {
                todo.add(new Piece(at.above(), Blocks.DARK_OAK_LOG.defaultBlockState(), null));
                boolean light = (PIER - n) % 16 == 0;
                todo.add(new Piece(at.above(2), light ? Blocks.SPRUCE_FENCE.defaultBlockState() : Blocks.SPRUCE_SLAB.defaultBlockState(), null));
                if (light) todo.add(new Piece(at.above(3), Blocks.LANTERN.defaultBlockState(), null));
            } else if (Math.abs(w) == half - 1 && n < PIER - 24 && rng.nextInt(17) == 0) {
                // Carga esperando navio.
                var goods = rng.nextBoolean() ? Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, rng.nextInt(3) == 0 ? out : Direction.UP) : rng.nextInt(3) == 0 ? Blocks.HAY_BLOCK.defaultBlockState() : Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, side);
                todo.add(new Piece(at.above(), goods, null));
                if (rng.nextInt(3) == 0) todo.add(new Piece(at.above(2), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), null));
            }
        }
        var cells = new HashSet<Long>();
        for (var b : todo) { level.setBlock(b.at, b.state, FLAGS); cells.add(b.at.asLong()); }
        // Barraca do Dungeons and Taverns, com o toldo listrado de azul.
        var stall = level.getStructureManager().get(ResourceLocation.parse("nova_structures:tavern/tavern_event_trader_car_fisher_spruce")).orElse(null);
        if (stall != null) {
            var size = stall.getSize();
            var spot = BlockPos.ZERO.relative(out, PIER - 9).relative(side, 2);
            var origin = new BlockPos(spot.getX() - size.getX() / 2, sea + 1, spot.getZ() - size.getZ() / 2);
            var rules = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setIgnoreEntities(true)
                    .addProcessor(net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor.INSTANCE);
            stall.placeInWorld(level, origin, origin, rules, RandomSource.create(1), FLAGS);
            for (var at : BlockPos.betweenClosed(origin, origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) if (!level.isEmptyBlock(at)) cells.add(at.asLong());
        }
        var t = new CompoundTag();
        t.put("c", new LongArrayTag(cells.stream().mapToLong(v -> v).toArray()));
        quay.data.put(key, t);
        quay.guard = null;
        quay.setDirty();
        return true;
    }

    static final int[][] BAYS = {{14, 26}, {22, 42}, {32, 58}};

    /** Tres aberturas no pier leste, uma para cada porte: passarelas com estacas e lanternas, agua livre no meio. */
    private static void docks(ServerLevel level, Quay quay) {
        if (quay.data.contains("doca")) return;
        int sea = level.getSeaLevel();
        var cells = new HashSet<Long>();
        var todo = new ArrayList<Piece>();
        var plank = Blocks.SPRUCE_PLANKS.defaultBlockState(); var log = Blocks.DARK_OAK_LOG.defaultBlockState();
        // Pequena e media do lado sul, grande do lado norte.
        int[] start = {PIER - 6, PIER - 6 - BAYS[0][0] - 3, PIER - 6}, side = {1, 1, -1};
        int reach = SmpKingdom.PIER_HALF_WIDTH + 1 + BAYS[2][1] + 16;
        if (!ready(level, PIER - 6 - BAYS[2][0] - BAYS[1][0] - 24, -reach, PIER + 16, reach)) return;
        for (int k = 0; k < 3; k++) {
            int wide = BAYS[k][0], deep = BAYS[k][1];
            for (int arm = 0; arm < 2; arm++) {
                if (k == 1 && arm == 0) continue; // divide a passarela com a vizinha
                int x = start[k] - arm * (wide + 3);
                for (int n = 0; n <= deep; n++) for (int w = 0; w < 3; w++) {
                    var at = new BlockPos(x - w, sea, side[k] * (SmpKingdom.PIER_HALF_WIDTH + 1 + n));
                    if (level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) == null) return;
                    if (!level.isEmptyBlock(at)) continue;
                    boolean post = n % 8 == 0 && w != 1;
                    todo.add(new Piece(at, post ? log : plank, null));
                    if (!post) continue;
                    for (int y = sea - 1; y > sea - 40 && !level.getBlockState(at.atY(y)).isFaceSturdy(level, at.atY(y), Direction.UP); y--) todo.add(new Piece(at.atY(y), log, null));
                    todo.add(new Piece(at.above(), Blocks.SPRUCE_FENCE.defaultBlockState(), null));
                    if (n % 16 == 0) todo.add(new Piece(at.above(2), Blocks.LANTERN.defaultBlockState(), null));
                }
            }
        }
        for (var b : todo) { level.setBlock(b.at, b.state, FLAGS); cells.add(b.at.asLong()); }
        var t = new CompoundTag();
        t.put("c", new LongArrayTag(cells.stream().mapToLong(v -> v).toArray()));
        quay.data.put("doca", t);
        quay.guard = null;
        quay.setDirty();
    }

    // ---- Balcao ---------------------------------------------------------------------------------------------------------------

    static void init() {
        if (READY) FbYard.glue();
        FbNet.onServer("porto_casco", (p, t) -> {
            var h = offer(Math.clamp(t.getInt("s"), 0, 3));
            if (h == null || clerk(p, SmpNpcEntity.Role.ARMADOR) == null) return;
            var out = model(h);
            out.putInt("s", t.getInt("s"));
            FbNet.send(p, "porto_casco", out);
        });
        FbNet.onServer("porto_compra", (p, t) -> buy(p, Math.clamp(t.getInt("s"), 0, 3), t.getString("id")));
        FbOwnShips.init();
    }

    /** O casco em miniatura que a tela desenha. */
    static CompoundTag model(Hull h) {
            var pal = new LinkedHashMap<BlockState, Integer>();
            var v = new int[h.blocks.size()];
            int i = 0;
            for (var b : h.blocks) { int s = pal.computeIfAbsent(b.state, k -> pal.size()); var q = b.at.subtract(h.min); v[i++] = q.getX() | q.getY() << 7 | q.getZ() << 14 | s << 21; }
            var names = new ListTag();
            pal.keySet().forEach(s -> names.add(net.minecraft.nbt.NbtUtils.writeBlockState(s)));
            var cloth = new ListTag();
            for (var c : h.cloth) cloth.add(new net.minecraft.nbt.IntArrayTag(new int[]{c[0] - h.min.getX(), c[1] - h.min.getY(), c[2] - h.min.getZ(), c[3], c[4]}));
            var out = FbNet.tag("proa", h.bow.get2DDataValue(), "cor", h.color, "linha", h.waterline - h.min.getY());
            out.put("p", names); out.putIntArray("b", v); out.put("v", cloth);
            return out;
    }

    static SmpNpcEntity clerk(ServerPlayer p, SmpNpcEntity.Role role) {
        for (var n : p.serverLevel().getEntitiesOfClass(SmpNpcEntity.class, p.getBoundingBox().inflate(12), n -> n.role() == role)) return n;
        return null;
    }

    static void open(ServerPlayer p) {
        var list = new ListTag();
        for (int i = 0; i < 4; i++) {
            var h = offer(i);
            if (h == null) { list.add(new CompoundTag()); continue; }
            list.add(FbNet.tag("id", h.id, "n", h.title, "t", h.text, "p", price(p, i, h), "q", h.price, "b", h.blocks.size(), "v", h.sails, "a", h.area, "c", h.length(), "l", h.beam()));
        }
        var t = FbNet.tag("fim", ends());
        t.put("l", list);
        FbNet.send(p, "porto", t);
    }

    private static final Map<UUID, Long> LAST = new HashMap<>();

    private static void buy(ServerPlayer p, int slot, String id) {
        var h = offer(slot);
        var seller = clerk(p, SmpNpcEntity.Role.ARMADOR);
        if (h == null || seller == null) return;
        if (!h.id.equals(id)) { FbRoles.tell(p, "Essa oferta acabou de sair."); open(p); return; }
        long now = p.level().getGameTime();
        if (LAST.getOrDefault(p.getUUID(), -999L) + 100 > now) return;
        LAST.put(p.getUUID(), now);
        int price = price(p, slot, h);
        if (!p.isCreative() && FbMoney.count(p) < price) { FbRoles.tell(p, "Faltam " + FbMoney.text(price - FbMoney.count(p)) + "."); return; }
        String fail = launch(p, h, seller.blockPosition());
        if (fail != null) { FbRoles.tell(p, fail); return; }
        if (!p.isCreative()) FbMoney.take(p, price);
        p.serverLevel().playSound(null, seller.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1, .9f);
        p.serverLevel().playSound(null, seller.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2, .8f);
        FbHorizon.deed(p, FbPerson.Path.NAVEGADOR, "navio_proprio", 25, "Comprei meu primeiro navio: " + h.title + ".");
        FbNet.send(p, "porto_feito", FbNet.tag("n", h.title, "x", moored.getX(), "z", moored.getZ()));
    }

    /** Pecas soltas para quem quer construir ou trocar. {item, quantidade, preco} */
    static final Object[][] PARTS = {
            {"minecraft:white_wool", 16, 400}, {"sableseas:mast", 8, 600}, {"sableseas:yard", 8, 600}, {"sableseas:sail_loft", 1, 1500}, {"sableseas:sail_winch", 1, 900}, {"sableseas:rigging_tool", 1, 500},
            {"sableseas:deck_wheel", 1, 2500}, {"sableseas:rudder", 4, 800}, {"create:mechanical_bearing", 1, 1800}, {"create:shaft", 16, 500}, {"create:gearbox", 2, 700}, {"create:fluid_pipe", 8, 600},
            {"sableseas:anchor", 1, 2200}, {"sableseas:anchor_head_small", 1, 1500}, {"sableseas:anchor_head", 1, 4000}, {"sableseas:anchor_head_large", 1, 9000}, {"sableseas:steel_rope", 1, 1200}, {"sableseas:cable_guide", 4, 500},
            {"sableseas:keel", 4, 700}, {"sableseas:repair_plank", 8, 600}, {"sableseas:sail_patch", 1, 400}, {"sableseas:ship_repair_kit", 1, 3000}};

    static void parts(net.minecraft.world.item.trading.MerchantOffers offers) {
        for (var a : PARTS) BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse((String) a[0])).ifPresent(i ->
                offers.add(new net.minecraft.world.item.trading.MerchantOffer(FbMoney.cost((int) a[2]), new ItemStack(i, Math.min((int) a[1], i.getDefaultMaxStackSize())), 16, 2, 0)));
    }

    /** Trabalhos da doca: erguer, baixar e consertar. */
    static String work(ServerPlayer p, String job) { return READY ? FbYard.work(p, job) : "A doca está fechada."; }
    static String quote(ServerPlayer p) { return READY ? FbYard.quote(p) : ""; }
}
