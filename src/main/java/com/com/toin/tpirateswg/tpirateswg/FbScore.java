package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashMap;
import java.util.Map;

/** Trilha dos momentos grandes: descida do vulcao, chefes, a Divindade em cada ato e a vitoria. Uma passa para a outra sem corte. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbScore {
    private static final Map<String, Track> ON = new HashMap<>();
    /** Quanto tempo a batalha segura a trilha depois do ultimo golpe perto. */
    private static int fight, victory;
    private static float fightK;
    private static LivingEntity rival;
    /** A trilha da entrada do Inferno segue ate o fim dela depois que a pessoa volta a mandar no barco. */
    private static final int HELL = 2682;
    private static int hell;

    private FbScore() {}

    private static int kings;
    private static String last = "";
    /** A tela dos novos reis leva a trilha dela ate o fim. */
    static void kings(int ticks) { kings = ticks; victory = fight = 0; }
    static void win() { victory = 20 * 48; fight = 0; }
    /** Ha trilha de momento tocando: a musica do lugar espera. */
    static String playing() { return ON.keySet().toString(); }
    static boolean busy() { return guest || !ON.isEmpty(); }
    /** Um chefe do Zenith por perto toca a musica dele. */
    private static boolean guest;

    private static String want(Minecraft mc) {
        var p = mc.player;
        for (var e : mc.level.entitiesForRendering()) if (e instanceof FbDivinity d) return switch (d.phase()) {
            case DESPERTAR, JUNTOS -> "epica.despertar";
            case FIM -> "epica.reis";
            case CORPO, ASAS, CAIDA -> "epica.divindade";
            case QUEDA, DILUVIO, ABISMO -> "epica.diluvio";
            case RASGO, FENDA, DRAGAO, CORRENTES, LIVRE -> "epica.fim";
            case SUBIDA, NOITE, ESPACO -> "epica.espaco";
        };
        guest = false;
        if (FbZenith.ON && kings <= 0) { String own = FbDelugeClient.music(mc); if (own != null) { fight = 0; guest = own.isEmpty(); return own; } }
        if (kings > 0) { kings--; return "epica.reis"; }
        if (FbFilm.on()) return last;
        if (victory > 0) { victory--; return "epica.vitoria"; }
        if (SmpVolcanoSmokeClient.riding()) {
            if (!SmpVolcanoSmokeClient.hellSide()) { hell = 0; return "epica.vulcao"; }
            hell++;
            return "epica.inferno";
        }
        if (hell > 0) { if (p.getX() < -47000 && p.isAlive() && hell++ < HELL) return "epica.inferno"; hell = 0; }
        if (mc.level.getGameTime() % 10 == 0) {
            rival = null;
            double near = 44 * 44;
            for (var e : mc.level.entitiesForRendering())
                if (e instanceof LivingEntity b && b instanceof Enemy && b.isAlive() && b.getMaxHealth() >= 150 && b.distanceToSqr(p) < near && (b.hurtTime > 0 || b.getHealth() < b.getMaxHealth() || b instanceof net.minecraft.world.entity.Mob m && m.isAggressive())) { near = b.distanceToSqr(p); rival = b; }
            if (rival != null) fight = 160;
        }
        if (fight > 0) { fight--; return "epica.chefe"; }
        return "";
    }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        String id = want(mc);
        last = id;
        ON.values().removeIf(Track::isStopped);
        ON.forEach((k, t) -> t.goal = k.equals(id) ? 1 : 0);
        if (id.isEmpty()) return;
        mc.getMusicManager().stopPlaying();
        if (!ON.containsKey(id)) { var t = new Track(id); ON.put(id, t); mc.getSoundManager().play(t); }
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { ON.values().forEach(Track::end); ON.clear(); fight = victory = hell = kings = 0; guest = false; rival = null; last = ""; }

    private static final class Track extends AbstractTickableSoundInstance {
        float goal = 1;
        Track(String id) {
            super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, id)), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            looping = true; relative = true; attenuation = Attenuation.NONE; volume = .01f;
        }
        @Override public boolean canStartSilent() { return true; }
        void end() { stop(); }
        @Override public void tick() {
            volume = Mth.approach(volume, goal, goal > volume ? .03f : .018f);
            if (goal == 0 && volume <= .001f) stop();
        }
    }
}
