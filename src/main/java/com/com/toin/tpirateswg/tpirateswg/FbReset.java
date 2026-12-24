package com.com.toin.tpirateswg.tpirateswg;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.Collection;
import java.util.Map;

/**
 * Sair de um mundo e entrar em outro no mesmo jogo levava junto o que o servidor anterior lembrava: alarmes, prisoes, recargas e
 * quedas marcadas com a hora do outro mundo. Tudo que e do momento some quando o servidor fecha.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class FbReset {
    private static final Map<Class<?>, String> MOMENT = Map.ofEntries(
            Map.entry(FbBounty.class, "PENDING"), Map.entry(FbCook.class, "MADE SEASONED"), Map.entry(FbCrew.class, "INVITES"),
            Map.entry(FbFall.class, "DOWN FINAL FREE"), Map.entry(FbGold.class, "ALARM"), Map.entry(FbGunner.class, "MARKED SHOTS"),
            Map.entry(FbLocks.class, "JOBS"), Map.entry(FbLogin.class, "WAIT SHUT"), Map.entry(FbPatio.class, "LATER WAITS"),
            Map.entry(FbPrison.class, "CHASES CROWDS PRY"), Map.entry(FbPush.class, "LAST"), Map.entry(FbRoles.class, "ON SCARED"),
            Map.entry(FbShips.class, "DRIVE DRIVE_UNTIL DOCKS"), Map.entry(FbStealth.class, "SEEN NOISE LAST"), Map.entry(FbTheft.class, "HANDS WITNESSES"),
            Map.entry(SmpPurpose.class, "READY SHOWN SEEN"), Map.entry(SmpRealmPortal.class, "COOLDOWNS ACTIVE_CROSSINGS"),
            Map.entry(SmpTalk.class, "TALKS SONGS"), Map.entry(SmpVolcanoRide.class, "RIDES LAST COOLDOWN"));

    private FbReset() {}

    @SubscribeEvent static void stop(ServerStoppedEvent e) {
        MOMENT.forEach((type, names) -> {
            for (var name : names.split(" ")) try {
                for (var c : family(type)) for (var f : c.getDeclaredFields()) if (f.getName().equals(name)) {
                    f.setAccessible(true);
                    var v = f.get(null);
                    if (v instanceof Map<?, ?> m) m.clear(); else if (v instanceof Collection<?> l) l.clear();
                }
            } catch (ReflectiveOperationException | RuntimeException x) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] {} {} ficou: {}", type.getSimpleName(), name, x.toString()); }
        });
    }

    /** Quem tinha arma no espaco das costas do Arsenal, que saiu do inventario, recebe de volta ao entrar. */
    @SubscribeEvent static void back(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) {
        if (!net.neoforged.fml.ModList.get().isLoaded("arsenal") || !(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)) return;
        try {
            var slot = Class.forName("com.moonfazer.arsenal.backslot.BackSlot");
            var player = net.minecraft.world.entity.player.Player.class; var stack = net.minecraft.world.item.ItemStack.class;
            var held = (net.minecraft.world.item.ItemStack) slot.getMethod("get", player).invoke(null, p);
            if (held.isEmpty()) return;
            slot.getMethod("set", player, stack).invoke(null, p, net.minecraft.world.item.ItemStack.EMPTY);
            p.getInventory().placeItemBackInInventory(held.copy());
        } catch (ReflectiveOperationException x) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] o espaco das costas do Arsenal mudou: {}", x.toString()); }
    }

    /** Tudo o que se veste fora do inventario: armas do estilo de luta, amuletos, aneis, cinto. */
    static void strip(net.minecraft.server.level.ServerPlayer p, java.util.List<net.minecraft.world.item.ItemStack> out) {
        var mods = net.neoforged.fml.ModList.get();
        if (mods.isLoaded("fightingarts")) Style.take(p, out);
        if (mods.isLoaded("curios")) Charms.take(p, out);
        if (mods.isLoaded("cosmeticarmorreworked")) disguise(p, out);
    }

    /** Roupa por cima da armadura tambem fica no bau do carcereiro. */
    private static void disguise(net.minecraft.server.level.ServerPlayer p, java.util.List<net.minecraft.world.item.ItemStack> out) {
        try {
            var set = Class.forName("lain.mods.cos.api.CosArmorAPI").getMethod("getCAStacks", java.util.UUID.class).invoke(null, p.getUUID());
            if (!(set instanceof net.neoforged.neoforge.items.IItemHandlerModifiable h)) return;
            for (int i = 0; i < h.getSlots(); i++) { var s = h.getStackInSlot(i); if (!s.isEmpty()) { out.add(s.copy()); h.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY); } }
        } catch (ReflectiveOperationException | RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("Roupa cosmetica fora do alcance da cadeia: {}", e.toString()); }
    }

    private static final class Style {
        static void take(net.minecraft.server.level.ServerPlayer p, java.util.List<net.minecraft.world.item.ItemStack> out) {
            FbPowers.sheathe(p);
            var w = fightingarts.StyleWeapons.of(p);
            for (int i = 0; i < w.getContainerSize(); i++) { var s = w.getItem(i); if (!s.isEmpty()) { out.add(s.copy()); w.setItem(i, net.minecraft.world.item.ItemStack.EMPTY); } }
            w.setChanged();
        }
    }

    private static final class Charms {
        static void take(net.minecraft.server.level.ServerPlayer p, java.util.List<net.minecraft.world.item.ItemStack> out) {
            top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).ifPresent(all -> {
                var h = all.getEquippedCurios();
                for (int i = 0; i < h.getSlots(); i++) { var s = h.getStackInSlot(i); if (!s.isEmpty()) { out.add(s.copy()); h.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY); } }
            });
        }
    }

    /** Alguns guardam a lista numa classe de dentro. */
    private static java.util.List<Class<?>> family(Class<?> c) { var all = new java.util.ArrayList<Class<?>>(java.util.List.of(c)); all.addAll(java.util.List.of(c.getDeclaredClasses())); return all; }
}
