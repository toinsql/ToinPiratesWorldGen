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
 * QA da Garganta do Vulcão: o jogador rema um barco pelo canal até o lago de lava, a descida em trilho o leva
 * pelo túnel, pela fumaça, para fora da agulha do Inferno e pela calha até a doca; depois ele vira o barco e
 * volta pelo mesmo caminho. Reprova se sair do barco, se cair abaixo do mapa ou se não chegar.
 */
final class SmpVolcanoGateQa {
    private static int stage, ticks, boatId = -1;
    private static boolean done, tunnelShot, smokeShot, vistaShot, chuteShot;
    private static double lowest = 999;

    private SmpVolcanoGateQa() {}

    /** @return true enquanto o roteiro ocupa o cliente. */
    static boolean tick(Minecraft client, IntegratedServer server, String prefix) {
        if (done) return false;
        if (client.player == null || client.level == null) return true;
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level == null || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return true;
        var chart = gen.naturalBiomes().chart();
        ServerPlayer player = server.getPlayerList().getPlayer(client.player.getUUID());
        if (chart == null || player == null) return true;
        ticks++;
        boolean hell = chart.atlas.realm((int) Math.floor(player.getX())) == SmpAtlas.HELL;
        var vehicle = player.getVehicle();
        boolean seated = vehicle != null && vehicle.getId() == boatId;
        boolean riding = vehicle != null && SmpVolcanoRide.riding(vehicle.getUUID());
        if (stage >= 3) {
            lowest = Math.min(lowest, player.getY());
            if (player.getY() < -60) return fail(client, "caiu abaixo do mapa em " + player.position());
            if (!seated) return fail(client, "saiu do barco em " + player.position());
            if (ticks % 40 == 0)
                LogUtils.getLogger().warn("SMP volcano gate QA stage {} at {} riding={} fog={}", stage, player.position(), riding,
                        SmpVolcanoSmokeClient.strength());
        }
        switch (stage) {
            case 0 -> {
                double startZ = chart.volcanoZ + SmpVolcanoGate.PIT + 60.5;
                server.execute(() -> {
                    player.setGameMode(GameType.SURVIVAL);
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 900, 4, false, false));
                    player.teleportTo(level, chart.volcanoX + 0.5, 66, startZ, 180f, 15f);
                });
                stage = 1; ticks = 0;
            }
            case 1 -> {
                if (ticks < 160) return true;
                server.execute(() -> {
                    var boat = new Boat(EntityType.BOAT, level);
                    boat.moveTo(player.getX(), 63.2, player.getZ(), 180f, 0f);
                    level.addFreshEntity(boat);
                    player.startRiding(boat, true);
                    boatId = boat.getId();
                });
                stage = 2; ticks = 0;
            }
            case 2 -> {
                if (ticks < 60) return true;
                if (!seated) return fail(client, "jogador nao embarcou");
                stage = 3; ticks = 0;
            }
            case 3 -> { // rema para o norte até a descida começar
                client.options.keyUp.setDown(!riding);
                if (riding) { stage = 4; ticks = 0; LogUtils.getLogger().warn("SMP volcano gate QA ride started at {}", player.position()); }
                if (ticks > 1600) return fail(client, "descida nao comecou; ultima posicao " + player.position());
            }
            case 4 -> { // ida
                client.options.keyUp.setDown(false);
                float fog = SmpVolcanoSmokeClient.strength();
                if (!hell && !tunnelShot && player.getY() < 20) { tunnelShot = true; grab(client, prefix + "-ilha_do_vulcao-garganta_tunel.png"); }
                if (!smokeShot && fog > .85f) { smokeShot = true; grab(client, prefix + "-ilha_do_vulcao-garganta_fumaca.png"); }
                if (hell && !vistaShot && fog < .15f && player.getY() < 236) { vistaShot = true; grab(client, prefix + "-anel_luxuria-garganta_vista.png"); }
                if (hell && !chuteShot && player.getY() < 150) { chuteShot = true; grab(client, prefix + "-anel_luxuria-garganta_calha.png"); }
                if (!riding && ticks > 40) {
                    if (!hell) return fail(client, "descida terminou fora do Inferno em " + player.position());
                    LogUtils.getLogger().warn("SMP volcano gate QA arrived at dock {} after {} ticks, lowest y {}",
                            player.position(), ticks, lowest);
                    stage = 5; ticks = 0;
                }
                if (ticks > 20 * 240) return fail(client, "descida nao terminou em 4 min; posicao " + player.position());
            }
            case 5 -> {
                if (ticks == 60) grab(client, prefix + "-anel_luxuria-garganta_doca.png");
                if (ticks > 80) { stage = 6; ticks = 0; }
            }
            case 6 -> { // vira o barco para o sul e volta à calha
                if (client.player.getVehicle() != null) client.player.getVehicle().setYRot(0f);
                client.player.setYRot(0f);
                client.options.keyUp.setDown(!riding);
                if (riding) { stage = 7; ticks = 0; tunnelShot = smokeShot = false; }
                if (ticks > 1600) return fail(client, "subida nao comecou; ultima posicao " + player.position());
            }
            case 7 -> { // volta
                client.options.keyUp.setDown(false);
                if (!smokeShot && SmpVolcanoSmokeClient.strength() > .85f) { smokeShot = true; grab(client, prefix + "-anel_luxuria-garganta_fumaca_volta.png"); }
                if (!riding && ticks > 40) {
                    if (hell) return fail(client, "volta terminou no Inferno em " + player.position());
                    LogUtils.getLogger().warn("SMP volcano gate QA returned to the Volcano {} after {} ticks", player.position(), ticks);
                    stage = 8; ticks = 0;
                }
                if (ticks > 20 * 240) return fail(client, "volta nao terminou em 4 min; posicao " + player.position());
            }
            case 8 -> {
                if (ticks == 40) grab(client, prefix + "-ilha_do_vulcao-garganta_volta.png");
                if (ticks > 50) {
                    LogUtils.getLogger().warn("SMP volcano gate QA passed (lowest y {})", lowest);
                    server.execute(player::stopRiding);
                    done = true;
                    return false;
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
