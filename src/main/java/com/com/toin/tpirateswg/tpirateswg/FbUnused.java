package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Pecas de outros mods que repetem o que ja existe aqui: sem receita, fora das listas e sem uso. Lista em desativados.json. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbUnused {
    private static Set<Item> items;
    private static String why = "";
    private FbUnused() {}

    static synchronized Set<Item> all() {
        if (items != null) return items;
        var out = new HashSet<Item>();
        var o = SmpGrades.read("desativados");
        why = o.get("aviso").getAsString();
        for (var e : o.getAsJsonArray("itens")) {
            var rx = Pattern.compile(e.getAsString().replace(".", "\\.").replace("*", ".*"));
            for (var k : BuiltInRegistries.ITEM.keySet()) if (rx.matcher(k.toString()).matches()) out.add(BuiltInRegistries.ITEM.get(k));
        }
        return items = out;
    }

    static boolean is(ItemStack s) { return !s.isEmpty() && all().contains(s.getItem()); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void recipes(AddReloadListenerEvent e) {
        var recipes = e.getServerResources().getRecipeManager();
        e.addListener((ResourceManagerReloadListener) m -> {
            var keep = new java.util.ArrayList<net.minecraft.world.item.crafting.RecipeHolder<?>>();
            int gone = 0;
            for (var r : recipes.getRecipes()) {
                boolean cut = false;
                try { cut = is(r.value().getResultItem(e.getRegistryAccess())); } catch (RuntimeException ignored) { }
                if (cut) gone++; else keep.add(r);
            }
            if (gone > 0) recipes.replaceRecipes(keep);
            LogUtils.getLogger().info("Pecas desativadas: {} itens, {} receitas", all().size(), gone);
        });
    }

    @SubscribeEvent static void use(PlayerInteractEvent.RightClickBlock e) {
        if (!is(e.getItemStack()) || e.getEntity().isCreative()) return;
        e.setUseItem(net.neoforged.neoforge.common.util.TriState.FALSE);
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 4 == 0) FbRoles.tell(p, why);
    }

    static void tabs(BuildCreativeModeTabContentsEvent e) {
        for (var s : List.copyOf(e.getParentEntries())) if (is(s)) e.remove(s, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        for (var s : List.copyOf(e.getSearchEntries())) if (is(s)) e.remove(s, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
    }
}
