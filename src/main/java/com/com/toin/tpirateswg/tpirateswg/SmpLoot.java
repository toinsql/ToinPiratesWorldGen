package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/** Autor 22/12: o que um bau entrega depende da distancia. O item forte demais vira algo do proprio mar. */
final class SmpLoot extends LootModifier {
    static final MapCodec<SmpLoot> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, SmpLoot::new));
    /** Chance de o item forte sobreviver, e so em ilha unica longe do centro. */
    static final double RELIC = 0.012, RELIC_GRADE = 2.4;
    private static final Pattern TREASURE = Pattern.compile("(^|/)(chests?|archaeology|pots|dispensers|vaults?|spawners|gameplay|barrels?|crates?)(/|$)|chest|fishing|reward|treasure|supply|vault|barrel");
    private record Entry(Item item, int min, int max, double level) {}
    private static final Map<String, List<Entry>> SEAS = load();

    SmpLoot(LootItemCondition[] conditions) { super(conditions); }

    @Override public MapCodec<? extends IGlobalLootModifier> codec() { return CODEC; }

    static boolean filtered(ResourceLocation table) {
        String path = table.getPath();
        return !table.getNamespace().equals(tpirateswg.MODID) && !path.startsWith("blocks/") && !path.startsWith("entities/")
                && TREASURE.matcher(path).find();
    }

    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        var out = change(loot, context);
        if (CHEST.matcher(context.getQueriedLootTableId().getPath()).find()) coins(out);
        return out;
    }

    /** Dinheiro achado em bau e Reri: uma barra de ouro na mao de um comerciante valeria uma fortuna. */
    private static void coins(List<ItemStack> loot) {
        int sum = 0;
        for (var it = loot.iterator(); it.hasNext();) {
            var s = it.next();
            int each = s.is(net.minecraft.world.item.Items.GOLD_NUGGET) ? 4 : s.is(net.minecraft.world.item.Items.GOLD_INGOT) || s.is(net.minecraft.world.item.Items.RAW_GOLD) ? 36 : s.is(net.minecraft.world.item.Items.GOLD_BLOCK) ? 324
                    : s.is(net.minecraft.world.item.Items.EMERALD) ? 30 : s.is(net.minecraft.world.item.Items.EMERALD_BLOCK) ? 270 : 0;
            if (each == 0) continue;
            sum += each * s.getCount();
            it.remove();
        }
        if (sum > 0) loot.add(FbMoney.of(sum));
    }

    private ObjectArrayList<ItemStack> change(ObjectArrayList<ItemStack> loot, LootContext context) {
        var origin = context.getParamOrNull(LootContextParams.ORIGIN);
        if (origin != null && context.getLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g) lost(loot, context, g, (int) Math.floor(origin.x), (int) Math.floor(origin.z));
        if (loot.isEmpty() || origin == null || !filtered(context.getQueriedLootTableId())
                || !(context.getLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return loot;
        if (CHEST.matcher(context.getQueriedLootTableId().getPath()).find() && context.getRandom().nextDouble() < .6) {
            var chart = generator.naturalBiomes().chart();
            double grade = chart == null ? 0 : chart.grade((int) Math.floor(origin.x), (int) Math.floor(origin.z));
            loot.add(FbMoney.of((int) ((40 + context.getRandom().nextInt(180)) * (1 + grade * .9))));
        }
        adapt(loot, generator.naturalBiomes(), (int) Math.floor(origin.x), (int) Math.floor(origin.z), context.getRandom());
        return loot;
    }

    /** Mapa de tesouro perdido no meio das coisas do bau. O proprio tesouro as vezes leva a outro, em outra ilha. */
    private static void lost(List<ItemStack> loot, LootContext context, NaturalChunkGenerator g, int x, int z) {
        var table = context.getQueriedLootTableId();
        boolean ours = table.getNamespace().equals(tpirateswg.MODID), chest = CHEST.matcher(table.getPath()).find();
        if (!ours && !(chest && filtered(table)) || context.getRandom().nextDouble() >= (ours ? .35 : .11)) return;
        var map = SmpLostMaps.find(g.naturalBiomes(), x, z, new java.util.SplittableRandom(context.getRandom().nextLong()), ours ? 0 : .45);
        if (!map.isEmpty()) loot.add(map);
    }

    private static final Pattern CHEST = Pattern.compile("chest|barrel|supply|treasure|tesouro|vault");

    static void adapt(List<ItemStack> loot, NaturalBiomeSource source, int x, int z, net.minecraft.util.RandomSource rng) {
        var chart = source.chart();
        if (chart == null || !chart.atlas.islets()) return;
        double allowed = chart.grade(x, z) + 1;
        var def = chart.definition(source.layout().cellAt(x, z));
        boolean relic = def != null && !def.repeatable() && allowed >= RELIC_GRADE + 1;
        String sea = SmpAtlas.SEAS.get(chart.regionAt(x, z));
        var options = SEAS.getOrDefault(sea, SEAS.get("salmoura")).stream().filter(e -> e.level <= allowed).toList();
        for (int n = 0; n < loot.size(); n++) {
            var stack = loot.get(n);
            if (stack.isEmpty() || level(stack) <= allowed || relic && rng.nextDouble() < RELIC) continue;
            if (options.isEmpty()) loot.set(n, ItemStack.EMPTY);
            else {
                var pick = options.get(rng.nextInt(options.size()));
                loot.set(n, new ItemStack(pick.item, Math.min(pick.item.getDefaultMaxStackSize(), pick.min + rng.nextInt(pick.max - pick.min + 1))));
            }
        }
        loot.removeIf(ItemStack::isEmpty);
    }

    /** O que se acha neste mar. */
    static List<String> items(String sea) { return SEAS.getOrDefault(sea, List.of()).stream().map(e -> BuiltInRegistries.ITEM.getKey(e.item()).toString()).toList(); }

    static double level(ItemStack stack) { return SmpGrades.item(BuiltInRegistries.ITEM.getKey(stack.getItem())); }

    private static Map<String, List<Entry>> load() {
        var out = new HashMap<String, List<Entry>>();
        JsonObject json = SmpGrades.read("sea_loot");
        for (var sea : json.entrySet()) {
            var list = new ArrayList<Entry>();
            for (var line : sea.getValue().getAsJsonArray()) {
                var part = line.getAsString().split(":");
                var id = ResourceLocation.fromNamespaceAndPath(part[0], part[1]);
                BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                        list.add(new Entry(item, Integer.parseInt(part[2]), Integer.parseInt(part[3]), SmpGrades.item(id))));
            }
            out.put(sea.getKey(), List.copyOf(list));
        }
        return Map.copyOf(out);
    }
}
