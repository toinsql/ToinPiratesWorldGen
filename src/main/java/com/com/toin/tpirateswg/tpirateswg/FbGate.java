package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Path;
import com.com.toin.tpirateswg.tpirateswg.FbPerson.Title;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Voo, motores e canhoes grandes esperam o horizonte. Dois jeitos de chegar: o titulo ou as estrelas do caminho certo. Lista em horizonte_itens.json. */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbGate {
    record Need(Title title, Path path, int stars) {
        boolean met(FbPerson me) { return me.title().ordinal() >= title.ordinal() || FbHorizon.star(me.path(path)) >= stars; }
        String text() { return "Pede ser " + title.label + ", ou " + stars + (stars == 1 ? " ponta" : " pontas") + " na estrela de " + path.label; }
    }

    private static final Map<Item, Need> ITEMS = new HashMap<>();
    private static boolean loaded;

    private FbGate() {}

    private static Need need(ItemStack s) {
        if (s.isEmpty()) return null;
        if (!loaded) {
            loaded = true;
            for (var e : SmpGrades.read("horizonte_itens").getAsJsonArray("grupos")) {
                var o = e.getAsJsonObject();
                var n = new Need(Title.valueOf(o.get("titulo").getAsString()), Path.valueOf(o.get("caminho").getAsString()), o.get("pontas").getAsInt());
                for (var i : o.getAsJsonArray("itens")) {
                    String id = i.getAsString();
                    // "mod:*_envelope" vale para todas as cores.
                    if (id.contains("*")) { var part = id.split(":"); var rx = java.util.regex.Pattern.compile(part[1].replace("*", ".*")); for (var k : BuiltInRegistries.ITEM.keySet()) if (k.getNamespace().equals(part[0]) && rx.matcher(k.getPath()).matches()) ITEMS.putIfAbsent(BuiltInRegistries.ITEM.get(k), n); }
                    else BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).ifPresent(x -> ITEMS.put(x, n));
                }
            }
        }
        return ITEMS.get(s.getItem());
    }

    /** null se pode usar. */
    static String locked(Player p, ItemStack s) {
        if (p.isCreative() || p.isSpectator()) return null;
        var n = need(s);
        return n == null || n.met(FbPerson.of(p)) ? null : n.text();
    }

    private static boolean deny(Player p, ItemStack s) {
        String why = locked(p, s);
        if (why == null || !SmpNpcs.smp(p.level()) && !p.level().isClientSide) return false;
        if (p instanceof ServerPlayer sp && sp.tickCount % 2 == 0) FbRoles.tell(sp, why + ".");
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void block(PlayerInteractEvent.RightClickBlock e) {
        if (!e.isCanceled() && deny(e.getEntity(), e.getItemStack())) { e.setUseItem(net.neoforged.neoforge.common.util.TriState.FALSE); if (e.getEntity().isSecondaryUseActive() || !e.getLevel().getBlockState(e.getPos()).hasBlockEntity()) { e.setCanceled(true); e.setCancellationResult(InteractionResult.FAIL); } }
    }
    @SubscribeEvent(priority = EventPriority.HIGH) static void air(PlayerInteractEvent.RightClickItem e) { if (!e.isCanceled() && deny(e.getEntity(), e.getItemStack())) { e.setCanceled(true); e.setCancellationResult(InteractionResult.FAIL); } }

    /** Asas e botas: saem do corpo e voltam para a mochila. */
    @SubscribeEvent static void worn(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 7 || !SmpNpcs.smp(p.level())) return;
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var s = p.getItemBySlot(slot);
            if (!deny(p, s)) continue;
            p.setItemSlot(slot, ItemStack.EMPTY);
            FbTheft.give(p, s);
        }
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
    static final class Hint {
        @SubscribeEvent static void tip(ItemTooltipEvent e) {
            var n = need(e.getItemStack());
            if (n == null || e.getEntity() == null) return;
            boolean ok = n.met(FbPerson.mine);
            e.getToolTip().add(Component.literal(ok ? "Seu horizonte já alcança isto" : n.text()).withStyle(ok ? ChatFormatting.DARK_GREEN : ChatFormatting.RED));
        }
    }
}
