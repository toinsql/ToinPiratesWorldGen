package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.Map;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** O jogo converte as estruturas de versoes antigas dos mods e guarda as contas para sempre (uns 150 MB). Com pouca memoria, solta depois de um minuto sem conta nova; se precisar, ele refaz igual. */
public final class FbOldPieces {
    private static final int EVERY = 1200, SMALL = 20_000;
    private static List<Map<?, ?>> kept;
    private static int last;

    private FbOldPieces() {}

    @SubscribeEvent static void rest(ServerTickEvent.Post e) {
        if (e.getServer().getTickCount() % EVERY != 0 || Runtime.getRuntime().maxMemory() > 4608L << 20) return;
        if (kept == null) kept = find();
        int now = 0;
        for (var m : kept) now += m.size();
        boolean idle = now == last;
        last = now;
        if (!idle || now < SMALL) return;
        kept.forEach(Map::clear);
        last = 0;
        com.mojang.logging.LogUtils.getLogger().info("Conversor de estruturas antigas: {} contas soltas", now);
    }

    private static List<Map<?, ?>> find() {
        try {
            var fold = Class.forName("com.mojang.datafixers.functions.Fold");
            return List.of(map(com.mojang.datafixers.types.Type.class, "REWRITE_CACHE"), map(fold, "HMAP_CACHE"), map(fold, "HMAP_APPLY_CACHE"));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            com.mojang.logging.LogUtils.getLogger().warn("Conversor de estruturas antigas: {}", ex.toString());
            return List.of();
        }
    }

    private static Map<?, ?> map(Class<?> owner, String name) throws ReflectiveOperationException {
        var f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return (Map<?, ?>) f.get(null);
    }
}
