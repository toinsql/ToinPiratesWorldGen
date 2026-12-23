package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.random.RandomGenerator;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Mapas de tesouro perdidos. Cada um e uma folha rasgada do mod Pirate Maps, desenhada com o relevo verdadeiro em volta do bau
 * e um X de tinta em cima dele. Pode ser da propria ilha ou de outra. A folha so e desenhada quando alguem a pega.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpLostMaps {
    static final String LOST = "tpirateswg_mapa_perdido";
    private static final ResourceLocation CHART = ResourceLocation.fromNamespaceAndPath("pirate_maps", "chart");
    private static final java.util.Set<UUID> DRAWING = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static boolean broken;

    private SmpLostMaps() {}

    /** Uma folha qualquer: metade das vezes desta ilha, na outra metade de um lugar para onde vale viajar. */
    static ItemStack find(NaturalBiomeSource source, int x, int z, RandomGenerator rng, double home) {
        var chart = source.chart();
        if (chart == null || !chart.atlas.islets()) return ItemStack.EMPTY;
        var here = source.layout().cellAt(x, z);
        NaturalIslands.Island goal = null;
        if (rng.nextDouble() < home && chart.definition(here) != null && SmpTreasures.holds(chart, here)) goal = here;
        else {
            double grade = chart.grade(x, z);
            // Vizinhas valem mais que o outro lado do mundo, e o mapa nunca aponta para muito alem do que a pessoa aguenta.
            var options = chart.sites().filter(s -> chart.atlas.realm(s.island().x()) == chart.atlas.realm(x) && !s.island().equals(here) && SmpTreasures.holds(chart, s.island())
                    && chart.grade(s.island().x(), s.island().z()) <= grade + 2.2)
                    .sorted(java.util.Comparator.comparingDouble(s -> Math.hypot(s.island().x() - x, s.island().z() - z))).limit(14).toList();
            if (!options.isEmpty()) goal = options.get(rng.nextInt(options.size())).island();
        }
        return goal == null ? ItemStack.EMPTY : stack(chart, goal);
    }

    static ItemStack stack(SmpAtlas.Chart chart, NaturalIslands.Island island) {
        var def = chart.definition(island);
        var item = BuiltInRegistries.ITEM.getOptional(CHART).orElse(Items.PAPER);
        var out = new ItemStack(item);
        CustomData.update(DataComponents.CUSTOM_DATA, out, tag -> tag.putLong(LOST, ChunkPos.asLong(island.cellX(), island.cellZ())));
        out.set(DataComponents.ITEM_NAME, Component.literal("Mapa de tesouro perdido").withStyle(ChatFormatting.GOLD));
        out.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(def.name()).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(true)))));
        out.set(DataComponents.MAX_STACK_SIZE, 1);
        return out;
    }

    private static long key(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(LOST)) return Long.MIN_VALUE;
        return data.copyTag().getLong(LOST);
    }

    static boolean carries(ServerPlayer player, NaturalIslands.Island island) {
        long goal = ChunkPos.asLong(island.cellX(), island.cellZ());
        return player.getInventory().hasAnyMatching(s -> key(s) == goal);
    }

    @SubscribeEvent static void draw(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 3 || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g)
                || g.naturalBiomes().chart() == null) return;
        var bag = player.getInventory();
        for (int i = 0; i < bag.getContainerSize(); i++) {
            var stack = bag.getItem(i);
            long key = stack.isEmpty() ? Long.MIN_VALUE : key(stack);
            if (key == Long.MIN_VALUE || stack.get(DataComponents.CUSTOM_DATA).contains("drawn")) continue;
            var site = g.naturalBiomes().chart().site(ChunkPos.getX(key), ChunkPos.getZ(key));
            var island = site != null ? site.island() : null;
            if (island == null) continue;
            var spot = SmpTreasures.spot(g.naturalBiomes(), island);
            if (spot == null) continue;
            if (!stack.is(Items.PAPER) && !broken) { sheet(player, g, island, spot, stack); return; }
            // Sem o mod de mapas o papel guarda a pista por escrito.
            stack.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(g.naturalBiomes().chart().definition(island).name()).withStyle(ChatFormatting.GRAY),
                    Component.literal("Enterrado " + SmpTreasures.clue(island, spot)).withStyle(ChatFormatting.YELLOW))));
            CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.putBoolean("drawn", true));
        }
    }

    private static void sheet(ServerPlayer player, NaturalChunkGenerator g, NaturalIslands.Island island, ChunkPos spot, ItemStack stack) {
        if (!DRAWING.add(player.getUUID())) return;
        var level = player.serverLevel();
        String name = g.naturalBiomes().chart().definition(island).name(), clue = "Enterrado " + SmpTreasures.clue(island, spot);
        CompletableFuture.supplyAsync(() -> {
            try { return paint(level, g, island, spot, player.getUUID(), name, clue); }
            catch (ReflectiveOperationException | RuntimeException e) { throw new IllegalStateException(e); }
        }, Util.backgroundExecutor()).whenCompleteAsync((tag, error) -> {
            DRAWING.remove(player.getUUID());
            if (error != null) {
                broken = true;
                LogUtils.getLogger().warn("SMP: o Pirate Maps mudou por dentro, o mapa perdido fica so com a pista escrita", error);
                return;
            }
            // A folha ja pode ter saido da mochila enquanto era desenhada.
            if (!player.getInventory().contains(stack)) return;
            try {
                var type = Class.forName("br.com.toin.piratemaps.MapLibrary");
                var in = open(type, "in", ServerLevel.class);
                var load = open(type, "load", CompoundTag.class, net.minecraft.core.HolderLookup.Provider.class);
                var maps = type.getDeclaredField("maps");
                maps.setAccessible(true);
                var library = new CompoundTag();
                var rows = new ListTag();
                rows.add(tag);
                library.put("maps", rows);
                var page = ((java.util.Map<?, ?>) maps.get(load.invoke(null, library, level.registryAccess()))).values().iterator().next();
                open(type, "add", page.getClass()).invoke(in.invoke(null, level), page);
                open(Class.forName("br.com.toin.piratemaps.PirateMaps"), "assignId", ItemStack.class, UUID.class).invoke(null, stack, tag.getUUID("id"));
                CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.putBoolean("drawn", true));
                LogUtils.getLogger().info("SMP_MAPA ilha={} celulas={}", name, tag.getList("terrain", 10).size());
            } catch (ReflectiveOperationException | RuntimeException e) {
                broken = true;
                LogUtils.getLogger().warn("SMP: mapa perdido sem folha", e);
            }
        }, level.getServer());
    }

    private static Method open(Class<?> type, String name, Class<?>... args) throws NoSuchMethodException {
        var m = type.getDeclaredMethod(name, args);
        m.setAccessible(true);
        return m;
    }

    /** Folha rasgada, relevo de verdade e o X. Coordenadas em celulas de 16 blocos. */
    private static CompoundTag paint(ServerLevel level, NaturalChunkGenerator g, NaturalIslands.Island island, ChunkPos spot, UUID owner, String name, String clue) throws ReflectiveOperationException {
        var rng = new java.util.SplittableRandom(island.salt() ^ 0x4D415041L);
        var source = g.naturalBiomes();
        boolean sky = source.chart().atlas.realm(island.x()) == SmpAtlas.SKY;
        double half = Math.clamp(island.radius() * .62, 300, 660) / 16;
        // O X nunca fica no meio exato, para o rasgo parecer rasgo.
        double cx = spot.x + .5 + (island.x() / 16. - spot.x) * .45 + rng.nextDouble(-4, 4), cz = spot.z + .5 + (island.z() / 16. - spot.z) * .45 + rng.nextDouble(-4, 4);
        half = Math.max(half, Math.max(Math.abs(spot.x + .5 - cx), Math.abs(spot.z + .5 - cz)) + 5);
        int left = Math.floorDiv((int) Math.floor(cx - half - 3), 16) * 16, top = Math.floorDiv((int) Math.floor(cz - half - 3), 16) * 16;
        int right = -Math.floorDiv(-(int) Math.ceil(cx + half + 3), 16) * 16, bottom = -Math.floorDiv(-(int) Math.ceil(cz + half + 3), 16) * 16;
        var tag = new CompoundTag();
        tag.putUUID("id", UUID.randomUUID());
        tag.putUUID("owner", owner);
        tag.putString("dimension", level.dimension().location().toString());
        tag.putInt("left", left); tag.putInt("top", top); tag.putInt("right", right); tag.putInt("bottom", bottom);
        var symbol = open(Class.forName("br.com.toin.piratemaps.TerrainBiomes"), "symbol", Holder.class, boolean.class);
        var terrain = new ListTag();
        var random = level.getChunkSource().randomState();
        int x0 = (int) Math.floor(cx - half) - 3, z0 = (int) Math.floor(cz - half) - 3, n = (int) Math.ceil(half * 2) + 6, side = n / 2 + 2;
        var heights = new int[side * side];
        if (!sky) for (int j = 0; j < side; j++) for (int i = 0; i < side; i++) {
            int x = (x0 + i * 2) * 16 + 8, z = (z0 + j * 2) * 16 + 8;
            heights[j * side + i] = source.coastDistance(x, z) < -14 ? 40 : SmpLod.top(level, g, random, x, z);
        }
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int cellX = x0 + i, cellZ = z0 + j, x = cellX * 16 + 8, z = cellZ * 16 + 8, y;
            if (sky) {
                var column = SmpTerrain.column(source, x, z);
                y = column.top() < column.bottom() ? 0 : column.top();
            } else {
                int a = i / 2, b = j / 2, c = a + (i & 1), d = b + (j & 1);
                y = (heights[b * side + a] + heights[b * side + c] + heights[d * side + a] + heights[d * side + c]) >> 2;
            }
            var biome = source.islandBiome(x, z);
            boolean sea = y < 63;
            var cell = new CompoundTag();
            cell.putInt("x", cellX); cell.putInt("z", cellZ); cell.putInt("layer", Integer.MIN_VALUE);
            cell.putString("biome", biome.unwrapKey().map(k -> k.location().toString()).orElse("minecraft:plains"));
            cell.putString("symbol", sea ? "water" : (String) symbol.invoke(null, (Holder<Biome>) biome, y > 131 && !sky));
            cell.putInt("elevation", sea ? 62 : y);
            terrain.add(cell);
        }
        tag.put("terrain", terrain);
        var tear = new ListTag();
        int points = 46;
        double phase = rng.nextDouble(Math.TAU);
        for (int k = 0; k < points; k++) {
            double a = Math.TAU * k / points, c = Math.cos(a), s = Math.sin(a), box = 1 / Math.max(Math.abs(c), Math.abs(s));
            // Um canto rasgado de verdade e a borda toda mordida.
            double bite = .06 * rng.nextDouble() + .05 * (1 + Math.sin(a * 3 + phase)) + (Math.cos(a - phase) > .82 ? .16 : 0), r = half * Math.min(box, 1.28) * (1 - bite);
            tear.add(DoubleTag.valueOf(cx + r * c));
            tear.add(DoubleTag.valueOf(cz + r * s));
        }
        // O bau sempre cabe na folha.
        var sheet = new ListTag();
        sheet.add(tear);
        tag.put("sheet", sheet);
        var notes = new ListTag();
        notes.add(note(owner, 4, 0, clue, spot.x + .5, spot.z + .5, 14));
        notes.add(note(owner, 2, 3, name, cx - half * .55, cz - half * .62, 0));
        tag.put("notes", notes);
        tag.putLong("notesRevision", 1);
        tag.putLong("revision", 1);
        return tag;
    }

    private static CompoundTag note(UUID author, int tool, int size, String label, double x, double z, int color) throws ReflectiveOperationException {
        var point = Class.forName("br.com.toin.piratemaps.PaperShape$Point").getDeclaredConstructor(double.class, double.class);
        point.setAccessible(true);
        String text = label.length() > (tool == 4 ? 120 : 40) ? label.substring(0, tool == 4 ? 120 : 40) : label;
        var shape = open(Class.forName("br.com.toin.piratemaps.ChartNotes"), "paint", int.class, int.class, String.class, List.class).invoke(null, tool, size, text, List.of(point.newInstance(x, z)));
        var ink = open(Class.forName("br.com.toin.piratemaps.MapLibrary"), "writeShape", shape.getClass()).invoke(null, shape);
        var tag = new CompoundTag();
        tag.putUUID("id", UUID.randomUUID());
        tag.putUUID("author", author);
        tag.putInt("tool", tool);
        tag.putInt("layer", Integer.MIN_VALUE);
        tag.putInt("color", color);
        tag.putString("label", text);
        tag.putDouble("x", x);
        tag.putDouble("z", z);
        if (tool == 2) tag.putInt("size", size);
        tag.put("ink", (ListTag) ink);
        return tag;
    }
}
