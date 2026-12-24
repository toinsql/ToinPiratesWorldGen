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
            Map.entry(FbPrison.class, "CHASES CROWDS"), Map.entry(FbPush.class, "LAST"), Map.entry(FbRoles.class, "ON SCARED"),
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

    /** Alguns guardam a lista numa classe de dentro. */
    private static java.util.List<Class<?>> family(Class<?> c) { var all = new java.util.ArrayList<Class<?>>(java.util.List.of(c)); all.addAll(java.util.List.of(c.getDeclaredClasses())); return all; }
}
