package com.com.toin.tpirateswg.tpirateswg;

import dev.toin.zenith.entity.Ismare;
import dev.toin.zenith.entity.Titan;
import dev.toin.zenith.entity.ZBoss;
import dev.toin.zenith.entity.ZProp;
import dev.toin.zenith.net.Caption;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/**
 * A batalha do Zenith vista daqui: a camera das cenas segue a Ismare, as falas dela vao para a faixa do filme e a trilha e a nossa.
 * So e carregada com o Zenith instalado.
 */
final class FbDelugeClient {
    private static final int HEART = 8;
    private static Consumer<Caption> theirs;

    private FbDelugeClient() {}

    static void init(IEventBus bus) {
        bus.addListener(FbDelugeClient::words);
        bus.addListener(FbDelugeClient::quiet);
    }

    /** Durante uma cena a fala dela sai na faixa preta, e o nome da fase e o nosso. O resto continua na tela dele. */
    private static void words(ClientTickEvent.Post e) {
        var one = Minecraft.getInstance().level == null ? null : her();
        clouds = one == null && Minecraft.getInstance().level == null ? 1 : Mth.approach(clouds, one != null && one.phase() > 1 ? 0 : 1, .03f);
        if (theirs != null || Caption.handler == null || Minecraft.getInstance().level == null) return;
        theirs = Caption.handler;
        Caption.handler = c -> {
            boolean film = FbFilm.on() || FbKingsClient.on();
            if (film && c.kind() == Caption.Kind.SAY) FbDivine.line(c.text().getString());
            else if (!film || c.kind() == Caption.Kind.GOAL) theirs.accept(c);
        };
    }

    /** A trilha dela e a do FLOODBORN; a dos outros dez chefes segue a do Zenith. */
    private static void quiet(PlaySoundEvent e) {
        if (e.getOriginalSound() == null) return;
        var id = e.getOriginalSound().getLocation();
        if (id.getNamespace().equals("zenith")) switch (id.getPath()) { case "music_ismare", "music_deluge", "music_abyss", "music_veil", "music_cosmos", "music_era" -> e.setSound(null); default -> {} }
    }

    private static float clouds = 1;
    static float clouds() { return clouds; }

    static ZBoss her() {
        var l = Minecraft.getInstance().level;
        if (l != null) for (var e : l.entitiesForRendering()) if (e instanceof Ismare || e instanceof Titan) return (ZBoss) e;
        return null;
    }
    private static ZBoss other(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) if (e instanceof ZBoss b && !b.dormant() && !b.isCopy() && b.distanceToSqr(mc.player) < 150 * 150) return b;
        return null;
    }
    /** O gesto de agora e uma cena dela. */
    static boolean scene() { var b = her(); return b != null && switch (b.animator.clip()) { case "spawn", "ascend", "leave", "death" -> true; default -> false; }; }

    /** A trilha de agora: null se nao ha chefe do Zenith por perto, vazia se a musica e a dele. */
    static String music(Minecraft mc) {
        var b = her();
        if (b == null) return other(mc) == null ? null : "";
        String clip = b.animator.clip();
        if (b instanceof Titan) return clip.equals("silence") ? "epica.despertar" : clip.equals("death") ? "epica.reis" : "epica.espaco";
        boolean leaves = clip.equals("leave");
        return switch (b.phase()) { case 1 -> clip.equals("spawn") ? "epica.despertar" : "epica.divindade"; case 2 -> leaves ? "epica.fim" : "epica.diluvio"; default -> leaves ? "epica.espaco" : "epica.fim"; };
    }

    // ---- Cenas -------------------------------------------------------------------------------------------------------------------

    private static SmpTalkClient.Shot around(Vec3 c, double a, double r, double up, Vec3 to, float shake, float now) { return FbFilm.aim(c.add(Math.cos(a) * r, up, Math.sin(a) * r), to, shake, now); }

    /** Os mesmos planos das nossas cenas, no tempo dos gestos dela. null: a cena nao muda. */
    static SmpTalkClient.Shot shot(String id, Vec3 stage, float now, int length, float partial) {
        var mc = Minecraft.getInstance();
        var b = her();
        var her = b == null ? stage : b.getPosition(partial);
        float k = FbDraw.ease(now / length);
        switch (id) {
            // Ela bebe o mar: a camera fecha a volta e recua no estouro.
            case "queda" -> {
                float burst = FbDraw.ease((now - 98) / 16);
                return around(her, -1.9f + 1.5f * k, Mth.lerp(burst, Mth.lerp(FbDraw.ease(now / 96), 25, 17), 30), Mth.lerp(k, 1.4f, 6), her.add(0, Mth.lerp(burst, 7, 9.5f), 0), now > 86 && now < 124 ? .6f : 0, now);
            }
            // O ceu se abre em cima dela.
            case "rasgo" -> {
                return around(stage, 1.9f - .5f * k, 30, Mth.lerp(k, 2.6f, 5), her.add(0, Mth.lerp(FbDraw.ease((now - 44) / 60), 6, 17), 0), now > 60 ? .6f : .1f, now);
            }
            case "fenda" -> {
                if (now < 46) { float j = FbDraw.ease(now / 60); return FbFilm.aim(stage.add(Mth.lerp(j, -58, -38), Mth.lerp(j, 28, 13), Mth.lerp(j, 62, 45)), stage.add(0, 6, 0), .1f, now); }
                EnderDragon dragon = null;
                for (var e : mc.level.entitiesForRendering()) if (e instanceof EnderDragon d) dragon = d;
                if (now < 126 || dragon == null) { float j = FbDraw.ease((now - 46) / 100); return around(her, 1.25f + .55f * j, Mth.lerp(j, 24, 17), Mth.lerp(j, 5, 2.4f), her.add(0, 7, 0), now > 98 && now < 124 ? 1.1f : 0, now); }
                // O Dragao que ela chamou passa por cima do grupo.
                // Ele pode estar bem no alto: o olhar sobe com ele, sem nunca perder ela de vista.
                var d = dragon.getPosition(partial).add(0, 2, 0); d = new Vec3(d.x, Math.min(d.y, her.y + 24), d.z);
                float j = FbDraw.ease((now - 126) / 58);
                return FbFilm.aim(her.add(Mth.lerp(j, -13, -16), Mth.lerp(j, 3, 5), Mth.lerp(j, -13, -17)), her.add(0, 9, 0).lerp(d, .15 + .3 * j), .3f, now);
            }
            case "subida" -> {
                if (now < 50) return around(her, .9f + .35f * k, 19, 1.6, her.add(0, 8, 0), .3f, now);
                float j = FbDraw.ease((now - 50) / 76); var me = mc.player.getPosition(partial).add(0, 1, 0); double a = 2.3 - j * 1.1;
                return FbFilm.aim(me.add(Math.cos(a) * Mth.lerp(j, 9, 5.5f), Mth.lerp(j, 2.5f, .5f), Math.sin(a) * Mth.lerp(j, 9, 5.5f)), me.add(0, Mth.lerp(j, .3f, 5), 0), .3f, now);
            }
            // Um rochedo pequeno, e so depois o tamanho dela.
            case "noite" -> {
                if (now < 70) { float j = FbDraw.ease(now / 70); return FbFilm.aim(stage.add(Mth.lerp(j, 42, 16), Mth.lerp(j, 28, 10), Mth.lerp(j, 50, 36)), stage.add(0, Mth.lerp(j, -12, 4), Mth.lerp(j, 0, -10)), 0, now); }
                float j = FbDraw.ease((now - 70) / 96);
                return FbFilm.aim(stage.add(0, Mth.lerp(j, 8, 2.4f), Mth.lerp(j, 33, 24)), new Vec3(stage.x, stage.y + Mth.lerp(j, 5, 29), stage.z - 50), now > 128 && now < 176 ? .9f : 0, now);
            }
            // O coracao sobe, e com ele o olhar; no fim, a manha.
            case "fim" -> {
                Vec3 heart = null;
                for (var e : mc.level.entitiesForRendering()) if (e instanceof ZProp p && p.kind() == HEART) heart = p.getPosition(partial).add(0, 2.6, 0);
                var dawn = new Vec3(stage.x, stage.y + 20, stage.z - 60);
                if (heart != null) last = heart;
                float away = FbDraw.ease((now - 226) / 50), a = 1.57f + .5f * Mth.sin(k * 3) * (1 - away);
                double r = Mth.lerp(FbDraw.ease(now / 230), 11, 24);
                return FbFilm.aim(stage.add(Math.cos(a) * r, Mth.lerp(k, 2.2f, 6), Math.sin(a) * r), (last == null ? stage.add(0, 3, 0) : last).lerp(dawn, away), .05f + .5f * FbDraw.ease((now - 120) / 120) * (1 - away), now);
            }
            default -> { return null; }
        }
    }
    private static Vec3 last;
    static void begin() { last = null; }

    /** Para o QA: para onde olhar. */
    static Vec3 face() { var b = her(); return b == null ? null : b instanceof Titan ? b.position().add(0, 26, -46) : b.position().add(0, 6, 0); }
    static Entity prop() { for (var e : Minecraft.getInstance().level.entitiesForRendering()) if (e instanceof ZProp) return e; return null; }
}
