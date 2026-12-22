package com.com.toin.tpirateswg.tpirateswg;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Seamless same-Overworld traversal between Surface, Sky (X=+96000) and Inferno (X=-96000).
 * Supports both Sable vessels (via SmpTransit.Crossing) and players on foot/elytra/boats.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
public final class SmpRealmPortal {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, SmpTransit.Crossing> ACTIVE_CROSSINGS = new HashMap<>();

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        var level = server.getLevel(Level.OVERWORLD);
        if (level == null || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)) return;
        var chart = gen.naturalBiomes().chart();
        if (chart == null || chart.atlas.version() != 2) return;
        long now = level.getGameTime();

        // 1. Poll any in-flight Sable ship crossings
        if (!ACTIVE_CROSSINGS.isEmpty()) {
            var it = ACTIVE_CROSSINGS.entrySet().iterator();
            while (it.hasNext()) {
                var e = it.next();
                var res = e.getValue().poll();
                if (res != SmpTransit.Result.WAITING) {
                    COOLDOWNS.put(e.getKey(), now + 120L);
                    it.remove();
                }
            }
        }

        // Only scan every 4 ticks to keep MSPT near zero
        if ((now & 3L) != 0L) return;

        // 2. Scan players for Volcano <-> Inferno, Waterfall/Altitude -> Sky, and Sky Void -> Surface
        for (var player : level.players()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            if (COOLDOWNS.getOrDefault(player.getUUID(), 0L) > now) continue;

            double px = player.getX(), py = player.getY(), pz = player.getZ();
            int realm = chart.atlas.realm((int) Math.floor(px));

            if (realm == SmpAtlas.SURFACE) {
                // A. Vulcao -> Inferno: SmpVolcanoGate (translacao exata pelo gemeo da cratera).

                // B. Waterfall updraft -> Mar Claro (Porto Celeste)
                double dFall = Math.hypot(px - chart.waterfallX - 46.5, pz - chart.waterfallZ - 22.5); // coluna de luz ao lado do lago
                if (dFall <= 12) {
                    if (py >= 62 && py < 258 && !player.isShiftKeyDown()) {
                        var v = player.getDeltaMovement();
                        player.setDeltaMovement(v.x, Math.min(0.65, Math.max(v.y + 0.16, 0.25)), v.z);
                        player.hurtMarked = true;
                        level.sendParticles(ParticleTypes.CLOUD, px, py, pz, 4, 0.6, 0.2, 0.6, 0.02);
                    }
                    if (py >= 256) {
                        transferPlayerOrShip(level, player, chart.portoCelesteX, 148, chart.portoCelesteZ, false,
                                "§b✦ As correntes da Cachoeira levaram você ao Porto Celeste (Mar Claro)!");
                        COOLDOWNS.put(player.getUUID(), now + 120L);
                        continue;
                    }
                }

                // C. High-altitude free flight -> Sky (X + 96000)
                if (py >= (SmpRemakeWorld.tall(px, pz) ? 497 : 295)) {
                    int skyX = chart.atlas.offset() + Mth.clamp((int) Math.round(px / 4.0), -7000, 7000);
                    int skyZ = Mth.clamp((int) Math.round(pz / 3.0), -10000, 10000);
                    transferPlayerOrShip(level, player, skyX, 152, skyZ, false,
                            "§b✦ Você atravessou a camada de nuvens e alcançou os Mares do Céu!");
                    COOLDOWNS.put(player.getUUID(), now + 120L);
                }
            } else if (realm == SmpAtlas.HELL) {
                // D. Volta pelo mesmo gemeo da cratera (SmpVolcanoGate).
            } else if (realm == SmpAtlas.SKY) {
                // E. Falling below clouds (Y <= 4) -> Safe Slow-Falling descent back to Surface ocean
                if (py <= 4) {
                    int sx = Mth.clamp((int) Math.round((px - chart.atlas.offset()) * 2.0), -25000, 25000);
                    int sz = Mth.clamp((int) Math.round(pz * 2.0), -25000, 25000);
                    transferPlayerOrShip(level, player, sx, 260, sz, false,
                            "§b✦ Você caiu abaixo das nuvens — descida suavizada de volta à Superfície!");
                    COOLDOWNS.put(player.getUUID(), now + 120L);
                }
            }
        }
    }

    private static void transferPlayerOrShip(ServerLevel level, ServerPlayer player,
                                             int tx, int ty, int tz, boolean hell, String message) {
        // Attempt Sable ship translation first when Sable is loaded and player is aboard a vessel
        if (ModList.get().isLoaded("sable") && tryStartSableCrossing(level, player, tx, ty, tz, message)) {
            return;
        }
        player.addEffect(new MobEffectInstance(hell ? MobEffects.FIRE_RESISTANCE : MobEffects.SLOW_FALLING, 300, 0));
        player.fallDistance = 0;
        player.teleportTo(level, tx + 0.5, ty, tz + 0.5, player.getYRot(), player.getXRot());
        level.sendParticles(hell ? ParticleTypes.FLAME : ParticleTypes.CLOUD, tx + 0.5, ty + 1, tz + 0.5,
                28, 1.5, 1.0, 1.5, 0.05);
        level.playSound(null, new BlockPos(tx, ty, tz),
                hell ? SoundEvents.PORTAL_TRAVEL : SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, 0.8f, 1.1f);
        player.sendSystemMessage(Component.literal(message));
    }

    private static boolean tryStartSableCrossing(ServerLevel level, ServerPlayer player,
                                                 int tx, int ty, int tz, String message) {
        try {
            var tracked = dev.ryanhcode.sable.Sable.HELPER.getTrackingSubLevel(player);
            if (!(tracked instanceof ServerSubLevel ship)) return false;
            UUID sid = ship.getUniqueId();
            if (ACTIVE_CROSSINGS.containsKey(sid)) return true;
            var pos = ship.logicalPose().position();
            var offset = new BlockPos(tx - Mth.floor(pos.x()), ty - Mth.floor(pos.y()), tz - Mth.floor(pos.z()));
            var crossing = new SmpTransit.Crossing(ship, offset, 200);
            ACTIVE_CROSSINGS.put(sid, crossing);
            player.sendSystemMessage(Component.literal("§e✦ Preparando travessia da embarcação... " + message));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
