package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

/**
 * QA da travessia do Vulcão: o jogador rema um barco de verdade (tecla para frente no cliente) pelo canal sul,
 * cruza o plano central do poço e precisa aparecer no gêmeo do Inferno deslocado exatamente, ainda sentado no
 * mesmo barco e sem perder o rumo. Depois volta remando para o sul e precisa reaparecer no Vulcão.
 */
final class SmpVolcanoGateQa {
    private static int stage;
    private static int ticks;
    private static int boatId = -1;
    private static double startZ;
    private static double preX, preZ;
    private static float preYaw;
    private static boolean done;

    private SmpVolcanoGateQa() {}

    /** @return true enquanto o roteiro ocupa o cliente. */
    static boolean tick(Minecraft client, IntegratedServer server, String prefix) {
        if (done || client.player == null || client.level == null) return !done;
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level == null || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return true;
        var chart = gen.naturalBiomes().chart();
        ServerPlayer player = server.getPlayerList().getPlayer(client.player.getUUID());
        if (chart == null || player == null) return true;
        int vx = chart.volcanoX, vz = chart.volcanoZ, shift = chart.hellEntryX - chart.volcanoX;
        ticks++;
        switch (stage) {
            case 0 -> {
                startZ = vz + 70.5;
                server.execute(() -> {
                    player.setGameMode(GameType.SURVIVAL);
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, 4, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 600, 0, false, false));
                    player.teleportTo(level, vx + 0.5, 66, startZ, 180f, 10f);
                });
                stage = 1; ticks = 0;
            }
            case 1 -> {
                if (ticks < 160) return true; // chunks do canal e do gêmeo
                server.execute(() -> {
                    var boat = new Boat(EntityType.BOAT, level);
                    boat.moveTo(vx + 0.5, 63.2, startZ, 180f, 0f);
                    level.addFreshEntity(boat);
                    player.startRiding(boat, true);
                    boatId = boat.getId();
                });
                stage = 2; ticks = 0;
            }
            case 2 -> {
                if (ticks < 60) return true;
                if (!player.isPassenger()) return fail(client, "jogador nao embarcou");
                LogUtils.getLogger().warn("SMP volcano gate QA embarked at {}", player.position());
                stage = 3; ticks = 0;
            }
            case 3 -> { // rema para o norte até o plano
                client.player.setYRot(180f);
                client.options.keyUp.setDown(true);
                if (ticks % 40 == 0) LogUtils.getLogger().warn("SMP volcano gate QA rowing {}", player.position());
                if (player.getZ() < vz + 9 && player.getZ() > vz + 1 && preZ == 0) {
                    preX = player.getX(); preZ = player.getZ(); preYaw = player.getYRot();
                    grab(client, prefix + "-ilha_do_vulcao-portal_antes.png");
                }
                if (chart.atlas.realm((int) Math.floor(player.getX())) == SmpAtlas.HELL) {
                    var vehicle = player.getVehicle();
                    double dx = player.getX() - (preX + shift);
                    boolean seated = vehicle != null && vehicle.getId() == boatId;
                    LogUtils.getLogger().warn("SMP volcano gate QA arrived {} seated={} dx={} yaw {}->{}",
                            player.position(), seated, dx, preYaw, player.getYRot());
                    if (!seated) return fail(client, "saiu do barco na travessia");
                    if (Math.abs(dx) > 3) return fail(client, "deslocamento errado dx=" + dx);
                    stage = 4; ticks = 0;
                }
                if (ticks > 1600) return fail(client, "nao chegou ao plano em 80 s, ultima posicao " + player.position());
            }
            case 4 -> { // continua remando dentro do gêmeo, como se nada tivesse acontecido
                client.player.setYRot(180f);
                client.options.keyUp.setDown(true);
                if (ticks == 3) grab(client, prefix + "-anel_luxuria-portal_depois.png");
                if (ticks == 160) grab(client, prefix + "-anel_luxuria-portal_canal.png");
                if (ticks >= 170) { stage = 5; ticks = 0; }
            }
            case 5 -> { // meia-volta e retorno pelo mesmo plano
                client.player.setYRot(0f);
                client.options.keyUp.setDown(true);
                if (chart.atlas.realm((int) Math.floor(player.getX())) == SmpAtlas.SURFACE) {
                    var vehicle = player.getVehicle();
                    boolean seated = vehicle != null && vehicle.getId() == boatId;
                    LogUtils.getLogger().warn("SMP volcano gate QA returned {} seated={}", player.position(), seated);
                    if (!seated) return fail(client, "saiu do barco na volta");
                    stage = 6; ticks = 0;
                }
                if (ticks > 2400) return fail(client, "nao voltou em 120 s, ultima posicao " + player.position());
            }
            case 6 -> {
                client.options.keyUp.setDown(true);
                if (ticks == 40) grab(client, prefix + "-ilha_do_vulcao-portal_volta.png");
                if (ticks >= 50) {
                    client.options.keyUp.setDown(false);
                    LogUtils.getLogger().warn("SMP volcano gate QA passed");
                    server.execute(() -> player.stopRiding());
                    done = true;
                }
            }
            default -> { }
        }
        return true;
    }

    private static boolean fail(Minecraft client, String why) {
        client.options.keyUp.setDown(false);
        LogUtils.getLogger().error("SMP volcano gate QA failed: {}", why);
        done = true;
        return false;
    }

    private static void grab(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(),
                outcome -> LogUtils.getLogger().warn("[PiratesWG QA] {}", outcome.getString()));
    }
}
