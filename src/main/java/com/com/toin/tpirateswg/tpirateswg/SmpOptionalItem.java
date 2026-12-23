package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Item de mod que pode nao estar instalado: some do sorteio em vez de invalidar a tabela inteira, como o jogo faz. */
final class SmpOptionalItem extends LootPoolSingletonContainer {
    static final MapCodec<SmpOptionalItem> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceLocation.CODEC.fieldOf("name").forGetter(e -> e.name)).and(singletonFields(i)).apply(i, SmpOptionalItem::new));
    private final ResourceLocation name;

    private SmpOptionalItem(ResourceLocation name, int weight, int quality, List<LootItemCondition> conditions, List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.name = name;
    }

    @Override public LootPoolEntryType getType() { return ModRegistries.OPTIONAL_ITEM.get(); }

    @Override public boolean expand(LootContext context, Consumer<LootPoolEntry> out) {
        return BuiltInRegistries.ITEM.containsKey(name) && super.expand(context, out);
    }

    @Override protected void createItemStack(Consumer<ItemStack> out, LootContext context) {
        BuiltInRegistries.ITEM.getOptional(name).ifPresent(item -> out.accept(new ItemStack(item)));
    }
}
