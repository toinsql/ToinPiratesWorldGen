package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Fumaça da Garganta feita só no cliente: névoa espessa cinza-avermelhada e algumas partículas em volta da
 * câmera. Nada é enviado ao mundo, então o custo fica em dezenas de partículas locais por tick.
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpVolcanoSmokeClient {
    private static float target, current;
    private static final RandomSource RANDOM = RandomSource.create();

    private SmpVolcanoSmokeClient() {}

    static void set(float strength) {
        target = Math.clamp(strength, 0f, 1f);
    }

    static float strength() {
        return current;
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        current += Math.clamp(target - current, -.05f, .05f);
        var mc = Minecraft.getInstance();
        if (current < .03f || mc.level == null || mc.player == null || mc.isPaused()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        int n = (int) (current * 10);
        for (int i = 0; i < n; i++) {
            double x = eye.x + (RANDOM.nextDouble() - .5) * 12, y = eye.y + (RANDOM.nextDouble() - .4) * 6,
                    z = eye.z + (RANDOM.nextDouble() - .5) * 12;
            mc.level.addParticle(i % 3 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE,
                    x, y, z, (RANDOM.nextDouble() - .5) * .02, .03 + RANDOM.nextDouble() * .03, (RANDOM.nextDouble() - .5) * .02);
            if (i % 4 == 0) mc.level.addParticle(ParticleTypes.LAVA, x, y - 2, z, 0, 0, 0);
        }
    }

    @SubscribeEvent
    static void onFog(ViewportEvent.RenderFog event) {
        if (current < .01f) return;
        float far = event.getFarPlaneDistance();
        float end = far + (3.5f - far) * current;
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), end * .05f));
        event.setFarPlaneDistance(end);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (current < .01f) return;
        float k = current;
        event.setRed(event.getRed() + (.24f - event.getRed()) * k);
        event.setGreen(event.getGreen() + (.17f - event.getGreen()) * k);
        event.setBlue(event.getBlue() + (.14f - event.getBlue()) * k);
    }
}
