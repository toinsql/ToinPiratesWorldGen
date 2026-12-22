package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3i;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3d;

/**
 * QA da Garganta do Vulcão. Primeiro um navio Sable com casco de obsidiana (tripulante em pé no convés) desce
 * do canal do Vulcão até a doca do Inferno e volta; depois um barco comum faz o mesmo. Reprova se alguém sair
 * do veículo, cair abaixo do mapa ou não chegar. A imunidade a fogo e o barco invulnerável existem só no teste.
 */
final class SmpVolcanoGateQa {
    private enum Mode { SHIP, BOAT }
    private static Mode mode = Mode.SHIP;
    /** TPQA=1 no ambiente: confere só o teleporte, sem refazer a travessia. */
    private static int stage = System.getenv("TPQA") != null ? 20 : 0, ticks, boatId = -1, offDeck, idle, serverTick;
    private static ServerSubLevel ship;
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
        if (stage == 20) return teleport(client, server, gen, player, prefix);
        String tag = mode == Mode.SHIP ? "navio" : "barco";
        boolean hell = chart.atlas.realm((int) Math.floor(player.getX())) == SmpAtlas.HELL;
        boolean onShip = ship != null && !ship.isRemoved();
        // Durante o trilho o tripulante fica preso ao convés pelo cliente; fora dele vale o rastreio do Sable.
        boolean aboard = mode == Mode.SHIP ? onShip && (Sable.HELPER.getTrackingOrVehicleSubLevel(player) == ship
                || SmpVolcanoRide.riding(ship.getUniqueId()) && SmpVolcanoRide.pinned(player))
                : player.getVehicle() != null && player.getVehicle().getId() == boatId;
        java.util.UUID key = mode == Mode.SHIP ? (ship == null ? null : ship.getUniqueId())
                : player.getVehicle() == null ? null : player.getVehicle().getUUID();
        boolean riding = key != null && SmpVolcanoRide.riding(key);
        if (stage >= 3) {
            lowest = Math.min(lowest, player.getY());
            if (player.getY() < -60) return fail(client, tag + " caiu abaixo do mapa em " + player.position());
            // Conta ticks do servidor: com ele travado, o rastreio do jogador nao tem como atualizar.
            if (aboard) offDeck = 0;
            else if (serverTick != server.getTickCount()) offDeck++;
            serverTick = server.getTickCount();
            // O Sable pode perder o rastreio por um instante; reprova se durar mais de 2 s.
            if (offDeck > 40) return fail(client, tag + ": tripulante saiu do veiculo em " + player.position());
            if (ticks % 40 == 0)
                LogUtils.getLogger().warn("SMP volcano gate QA {} stage {} at {} riding={} fog={} shake={}", tag, stage, player.position(),
                        riding, SmpVolcanoSmokeClient.strength(), SmpVolcanoSmokeClient.shake());
        }
        switch (stage) {
            case 0 -> {
                double startZ = chart.volcanoZ + SmpVolcanoGate.PIT + 60.5;
                server.execute(() -> {
                    player.setGameMode(GameType.SURVIVAL);
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 1200, 4, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 1200, 0, false, false));
                    player.teleportTo(level, chart.volcanoX + 0.5, 67, startZ, 180f, 12f);
                });
                stage = 1; ticks = 0;
            }
            case 1 -> {
                if (ticks < 160) return true;
                server.execute(() -> {
                    if (mode == Mode.SHIP) {
                        ship = assembleShip(level, BlockPos.containing(chart.volcanoX, 63, player.getZ()));
                        if (ship != null) player.teleportTo(level, chart.volcanoX + 0.5, 64.2, player.getZ(), 180f, 12f);
                    } else {
                        var boat = new Boat(EntityType.BOAT, level);
                        boat.moveTo(player.getX(), 63.2, player.getZ(), 180f, 0f);
                        boat.setInvulnerable(true); // só no teste
                        level.addFreshEntity(boat);
                        player.startRiding(boat, true);
                        boatId = boat.getId();
                    }
                });
                stage = 2; ticks = 0;
            }
            case 2 -> {
                if (ticks < 60) return true;
                if (!aboard) return fail(client, tag + ": nao embarcou" + (mode == Mode.SHIP && ship == null ? " (navio nao montado)" : ""));
                stage = 3; ticks = 0;
            }
            case 3 -> { // avança para o norte até a descida começar
                drive(client, server, -1, riding);
                if (riding) { stage = 4; ticks = 0; LogUtils.getLogger().warn("SMP volcano gate QA {} ride started at {}", tag, player.position()); }
                if (ticks > 1600) return fail(client, tag + ": descida nao comecou; ultima posicao " + player.position());
            }
            case 4 -> { // ida
                client.options.keyUp.setDown(false);
                float fog = SmpVolcanoSmokeClient.strength();
                if (!hell && !tunnelShot && player.getY() < 20) { tunnelShot = true; grab(client, prefix + "-ilha_do_vulcao-garganta_" + tag + "_tunel.png"); }
                if (!smokeShot && fog > .85f) { smokeShot = true; grab(client, prefix + "-ilha_do_vulcao-garganta_" + tag + "_fumaca.png"); }
                if (hell && fog < .3f) client.player.setXRot(28f);
                if (hell && !vistaShot && fog < .15f && player.getY() < 236) { vistaShot = true; grab(client, prefix + "-anel_luxuria-garganta_" + tag + "_vista.png"); }
                if (hell && !chuteShot && player.getY() < 150) { chuteShot = true; grab(client, prefix + "-anel_luxuria-garganta_" + tag + "_calha.png"); }
                idle = riding ? 0 : idle + 1;
                if (idle > 30 && ticks > 40) { // o assento é refeito no salto: espera 1,5 s parado
                    if (!hell) return fail(client, tag + ": descida terminou fora do Inferno em " + player.position());
                    if (!smokeShot) return fail(client, tag + ": a fumaca nao apareceu no cliente");
                    LogUtils.getLogger().warn("SMP volcano gate QA {} arrived on the lava river {} after {} ticks, lowest y {}", tag, player.position(), ticks, lowest);
                    stage = 5; ticks = 0;
                }
                if (ticks > 20 * 240) return fail(client, tag + ": descida nao terminou em 4 min; posicao " + player.position());
            }
            case 5 -> {
                if (ticks == 60) grab(client, prefix + "-anel_luxuria-garganta_" + tag + "_rio.png");
                if (ticks > 80) { stage = 6; ticks = 0; tunnelShot = smokeShot = false; }
            }
            case 6 -> { // meia-volta para o sul e entra na calha
                drive(client, server, 1, riding);
                if (riding) stage = 7;
                if (ticks > 1600) return fail(client, tag + ": subida nao comecou; ultima posicao " + player.position());
            }
            case 7 -> { // volta
                client.options.keyUp.setDown(false);
                if (!smokeShot && SmpVolcanoSmokeClient.strength() > .85f) { smokeShot = true; grab(client, prefix + "-anel_luxuria-garganta_" + tag + "_fumaca_volta.png"); }
                idle = riding ? 0 : idle + 1;
                if (idle > 30 && ticks > 40) {
                    if (hell) return fail(client, tag + ": volta terminou no Inferno em " + player.position());
                    LogUtils.getLogger().warn("SMP volcano gate QA {} returned to the Volcano {} after {} ticks", tag, player.position(), ticks);
                    stage = 8; ticks = 0;
                }
                if (ticks > 20 * 240) return fail(client, tag + ": volta nao terminou em 4 min; posicao " + player.position());
            }
            case 8 -> {
                if (ticks == 40) grab(client, prefix + "-ilha_do_vulcao-garganta_" + tag + "_volta.png");
                if (ticks > 160) {
                    LogUtils.getLogger().warn("SMP volcano gate QA {} passed (lowest y {})", tag, lowest);
                    if (mode == Mode.SHIP) {
                        mode = Mode.BOAT; stage = 0; ticks = 0; lowest = 999;
                        tunnelShot = smokeShot = vistaShot = chuteShot = false;
                        server.execute(() -> { if (ship != null && !ship.isRemoved()) SubLevelContainer.getContainer(level).removeSubLevel(ship, dev.ryanhcode.sable.sublevel.storage.SubLevelRemovalReason.REMOVED); });
                    } else {
                        server.execute(player::stopRiding);
                        stage = 20; ticks = 0;
                    }
                }
            }
            default -> { }
        }
        return true;
    }

    /** Navio: empurra o casco a ~4 b/s; barco: rema com o barco virado para o rumo. */
    private static void drive(Minecraft client, IntegratedServer server, int dirZ, boolean riding) {
        if (mode == Mode.SHIP) {
            client.options.keyUp.setDown(false);
            if (riding || ship == null) return;
            server.execute(() -> {
                var body = RigidBodyHandle.of(ship);
                if (!body.isValid()) return;
                var v = body.getLinearVelocity(new Vector3d());
                body.addLinearAndAngularVelocity(new Vector3d(-v.x, 0, 4.0 * dirZ - v.z), new Vector3d());
            });
        } else {
            float yaw = dirZ < 0 ? 180f : 0f;
            if (client.player.getVehicle() != null) client.player.getVehicle().setYRot(yaw);
            client.player.setYRot(yaw);
            client.options.keyUp.setDown(!riding);
        }
    }

    /** Casco 5×9 com quilha e bordas de obsidiana, convés de tábuas. */
    private static ServerSubLevel assembleShip(ServerLevel level, BlockPos center) {
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return null;
        var blocks = new ArrayList<BlockPos>();
        for (int x = -2; x <= 2; x++) for (int z = -4; z <= 4; z++) {
            var pos = center.offset(x, 0, z);
            boolean edge = Math.abs(x) == 2 || Math.abs(z) == 4 || x == 0;
            level.setBlock(pos, (edge ? Blocks.OBSIDIAN : Blocks.SPRUCE_PLANKS).defaultBlockState(), 2);
            blocks.add(pos);
            if (Math.abs(x) == 2 || Math.abs(z) == 4) {
                var rim = pos.above();
                level.setBlock(rim, Blocks.OBSIDIAN.defaultBlockState(), 2);
                blocks.add(rim);
            }
        }
        try {
            return dev.ryanhcode.sable.api.SubLevelAssemblyHelper.assembleBlocks(level, center, blocks, BoundingBox3i.from(blocks));
        } catch (Throwable t) {
            LogUtils.getLogger().error("SMP volcano gate QA ship assembly failed", t);
            return null;
        }
    }

    private static boolean fail(Minecraft client, String why) {
        client.options.keyUp.setDown(false);
        LogUtils.getLogger().error("SMP volcano gate QA failed: {}", why);
        if (mode == Mode.SHIP) { // o barco ainda roda mesmo se o navio reprovar
            mode = Mode.BOAT; stage = 0; ticks = 0; lowest = 999; offDeck = 0;
            tunnelShot = smokeShot = vistaShot = chuteShot = false;
            return true;
        }
        stage = 20; ticks = 0;
        return true;
    }

    /** Usa o comando do jogador e confere chão firme, ar livre e que ele continua lá 5 s depois. */
    private static boolean teleport(Minecraft client, IntegratedServer server, NaturalChunkGenerator gen, ServerPlayer player, String prefix) {
        if (ticks == 1) server.execute(() -> {
            player.stopRiding();
            player.removeAllEffects();
            player.setHealth(player.getMaxHealth());
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), "pirates tp inferno");
            LogUtils.getLogger().warn("SMP tp inferno sent to {}", player.position());
        });
        if (ticks % 10 == 0) server.execute(() -> {
            var hit = player.getLastDamageSource();
            LogUtils.getLogger().warn("SMP tp inferno t={} server={} client={} v={} hp={} hit={} by={} vehicle={} effects={}", ticks, player.position(),
                    client.player.position(), client.player.getDeltaMovement(), player.getHealth(), hit == null ? null : hit.getMsgId(),
                    hit == null ? null : hit.getEntity(), player.getVehicle(), player.getActiveEffects());
        });
        if (ticks == 160) { // antes de a fauna poder interferir: aqui se confere o lugar, não o combate
            grab(client, prefix + "-anel_luxuria-tp_inferno.png");
            server.execute(() -> {
                var level = player.serverLevel();
                var at = player.blockPosition();
                boolean ok = gen.naturalBiomes().chart().atlas.realm(at.getX()) == SmpAtlas.HELL && player.onGround() && !player.isInLava()
                        && !player.isInWall() && player.isAlive();
                LogUtils.getLogger().warn("SMP tp inferno {} at {} on {} health={} onGround={} lava={}", ok ? "passed" : "FAILED", player.position(),
                        level.getBlockState(player.getOnPos()), player.getHealth(), player.onGround(), player.isInLava());
            });
        }
        if (ticks < 240) return true;
        done = true;
        return false;
    }

    private static void grab(Minecraft client, String name) {
        Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(),
                outcome -> LogUtils.getLogger().warn("[PiratesWG QA] {}", outcome.getString()));
    }
}
