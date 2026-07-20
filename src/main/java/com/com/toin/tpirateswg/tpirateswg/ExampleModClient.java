package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

public class ExampleModClient {

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModRegistries.LOGUE_POSE.get(),
                    ResourceLocation.withDefaultNamespace("angle"),
                    (stack, level, entity, seed) -> {
                        float defaultAngle = 0.0000001F;

                        if (entity == null && !stack.isFramed()) return defaultAngle;

                        boolean isCharging = false;
                        boolean isPaused = false;
                        boolean isDetecting = false;

                        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
                            CompoundTag tag = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();
                            isCharging = tag.contains("RechargeStart");
                            isPaused = tag.contains("RechargeDuration") && !isCharging;
                            isDetecting = tag.contains("DetectionStart");
                        }

                        long currentTime = level != null ? level.getGameTime() : 0;
                        long timeToUse = currentTime;

                        // Congela o tempo se estiver pausado (para a agulha travar no lugar exato)
                        if (isPaused && stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
                            CompoundTag tag = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();
                            if (tag.contains("PauseTick")) {
                                timeToUse = tag.getLong("PauseTick");
                            }
                        }

                        boolean isCrazy = isDetecting;

                        // Verifica se falta 1 minuto (1200 ticks) ou menos para terminar de gravar
                        if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
                            CompoundTag tag = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();
                            long duration = tag.contains("RechargeDuration") ? tag.getLong("RechargeDuration") : 0;
                            long elapsed = 0;

                            if (isCharging && tag.contains("RechargeStart")) {
                                elapsed = currentTime - tag.getLong("RechargeStart");
                            }

                            long remainingTicks = duration - elapsed;

                            // Se estiver gravando ou pausado com 1 minuto ou menos, fica louco!
                            if ((isCharging || isPaused) && remainingTicks <= 1200 && remainingTicks >= 0) {
                                isCrazy = true;
                            }
                        }

                        // ==========================================================
                        // 1. DETECTANDO ou ÚLTIMO MINUTO: Agulha Verdadeiramente Caótica
                        // ==========================================================
                        if (isCrazy) {
                            // A CORREÇÃO: Se estiver detectando, NÃO podemos usar o tempo congelado da pausa!
                            // A detecção é um processo ativo de 5 segundos, então tem que usar o currentTime.
                            long crazyTime = isDetecting ? currentTime : timeToUse;

                            long phase = crazyTime / 6L;
                            java.util.Random phaseRand = new java.util.Random(phase * 89347593L);

                            int behaviour = phaseRand.nextInt(3);

                            if (behaviour == 0) {
                                java.util.Random tickRand = new java.util.Random(crazyTime * 1234567L);
                                return Math.max(tickRand.nextFloat(), defaultAngle);
                            } else if (behaviour == 1) {
                                float baseAngle = phaseRand.nextFloat();
                                float sequence = (crazyTime % 6L) * (1.0f / 32.0f);
                                float finalAngle = baseAngle + sequence;
                                return Math.max((float) Mth.positiveModulo(finalAngle, 1.0D), defaultAngle);
                            } else {
                                float baseAngle = phaseRand.nextFloat();
                                float sequence = (crazyTime % 6L) * (1.0f / 32.0f);
                                float finalAngle = baseAngle - sequence;
                                return Math.max((float) Mth.positiveModulo(finalAngle, 1.0D), defaultAngle);
                            }
                        }

                        // ==========================================================
                        // 2. GRAVANDO OU PAUSADO (Cálculo Contínuo Perfeito)
                        // ==========================================================
                        if (isCharging || isPaused) {
                            if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
                                CompoundTag tag = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();

                                long duration = tag.contains("RechargeDuration") ? tag.getLong("RechargeDuration") : 0;
                                long elapsed = 0;

                                if (isCharging && tag.contains("RechargeStart")) {
                                    elapsed = currentTime - tag.getLong("RechargeStart");
                                }

                                long remainingTicks = duration - elapsed;

                                float timeAngle = (float) (((10000000L - remainingTicks) * 8L) % 360L) / 360.0F;

                                return Math.max(timeAngle, defaultAngle);
                            }
                        }

                        // ==========================================================
                        // 3. GUIANDO: Matemática Vanilla Exata apontando para o Alvo
                        // ==========================================================
                        LodestoneTracker tracker = stack.get(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER);
                        if (tracker == null || tracker.target().isEmpty()) return defaultAngle;

                        GlobalPos targetPos = tracker.target().get();
                        if (level == null || targetPos.dimension() != level.dimension()) return defaultAngle;

                        Vec3 entityPos = entity != null ? entity.position() : stack.getFrame().position();

                        double dX = targetPos.pos().getX() - entityPos.x();
                        double dZ = targetPos.pos().getZ() - entityPos.z();

                        double angleToTarget = Math.atan2(dZ, dX) / (Math.PI * 2.0D);
                        double playerYaw = Mth.wrapDegrees(entity != null ? entity.getYRot() : 0.0D) / 360.0D;

                        double mathValue = 1.0D - (playerYaw - 0.25D - angleToTarget);

                        float finalAngle = (float) Mth.positiveModulo(mathValue, 1.0D);

                        return Math.max(finalAngle, defaultAngle);
                    }
            );
        });

        tpirateswg.LOGGER.info("LOGUE POSE: Matemática Visual (com surto de 1 min) Registrada com Sucesso!");
    }
}