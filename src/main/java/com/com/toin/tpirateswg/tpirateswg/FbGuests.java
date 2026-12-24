package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

/** Os mods convidados se comportam como parte do FLOODBORN: cada um no seu canto, sem perguntar nada e sem tomar tecla de ninguem. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbGuests {
    private static boolean keys, sound;
    private static Method active;
    private static volatile int progress = -1;
    private static int tries, wait;

    private FbGuests() {}

    /** As teclas de habilidade so existem com a fruta equipada e ativa. Fora disso, 1 a 7 sao da barra de itens e de mais ninguem. */
    private static final IKeyConflictContext FRUIT = new IKeyConflictContext() {
        @Override public boolean isActive() { return KeyConflictContext.IN_GAME.isActive() && fruit(); }
        @Override public boolean conflicts(IKeyConflictContext other) { return other == this; }
    };

    static boolean fruit() {
        var p = Minecraft.getInstance().player;
        if (p == null || active == null) return false;
        try { return (boolean) active.invoke(null, p); } catch (ReflectiveOperationException e) { return false; }
    }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (!keys) { keys = true; bind(); }
        if (wait > 0) { wait--; return; }
        if (!sound && Minecraft.getInstance().getOverlay() == null) { sound = true; radio(); }
    }

    private static void bind() {
        if (!ModList.get().isLoaded("spmovesets")) return;
        try {
            active = Class.forName("spmovesets.spmovesets.events.activar_fruta.FruitStateHelper").getMethod("isFruitActive", net.minecraft.world.entity.player.Player.class);
            var all = Class.forName("spmovesets.spmovesets.movesets.KeyBinds");
            for (int i = 1; i <= 7; i++) ((KeyMapping) all.getField("ABILITY_" + i).get(null)).setKeyConflictContext(FRUIT);
            KeyMapping.resetMapping();
        } catch (ReflectiveOperationException | ClassCastException x) { LogUtils.getLogger().warn("FLOODBORN: as teclas das frutas mudaram de lugar no SPMovesets", x); }
    }

    /** ffmpeg e yt-dlp do Analog Audio, do endereco oficial que o proprio mod usa. Baixa uma vez, sem travar o menu. */
    private static void radio() {
        if (!ModList.get().isLoaded("analoglib") && !ModList.get().isLoaded("analogaudio")) return;
        try {
            var lib = Class.forName("com.palm1.analoglib.client.audio.nativeaudio.NativeMediaBinaryManager");
            var bar = Class.forName("com.palm1.analoglib.util.FileDownloader$ProgressCallback");
            Thread.ofVirtual().start(() -> {
                try {
                    if ((boolean) lib.getMethod("isFullyAvailable").invoke(null)) return;
                    progress = 0;
                    var on = Proxy.newProxyInstance(bar.getClassLoader(), new Class<?>[]{bar}, (self, m, a) -> switch (m.getName()) {
                        case "onProgress" -> { progress = Math.clamp((int) a[0], 0, 100); yield null; }
                        case "hashCode" -> System.identityHashCode(self);
                        case "equals" -> self == a[0];
                        default -> "FLOODBORN";
                    });
                    Consumer<Boolean> end = ok -> {
                        progress = -1;
                        LogUtils.getLogger().info("FLOODBORN: ffmpeg e yt-dlp {}", ok ? "prontos" : "nao baixaram");
                        if (!ok && ++tries < 3) { wait = 1200; sound = false; }
                    };
                    lib.getMethod("triggerDownload", bar, Consumer.class).invoke(null, on, end);
                } catch (ReflectiveOperationException x) { progress = -1; LogUtils.getLogger().warn("FLOODBORN: o Analog Audio mudou por dentro", x); }
            });
        } catch (ClassNotFoundException x) { LogUtils.getLogger().warn("FLOODBORN: o Analog Audio mudou por dentro", x); }
    }

    /** Linha discreta para o menu, ou nada. */
    static String note() { int p = progress; return p < 0 ? "" : "Preparando o som dos rádios  " + p + "%"; }
}
