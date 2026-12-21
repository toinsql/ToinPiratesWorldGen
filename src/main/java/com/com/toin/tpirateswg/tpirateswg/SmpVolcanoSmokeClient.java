package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Fumaça e tremor da Garganta, só no cliente: névoa espessa cinza-avermelhada, nuvens de fumaça e brasas em
 * volta da câmera, estrondos e câmera tremendo. Nada vai para o mundo; o custo é de partículas locais.
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpVolcanoSmokeClient {
    private static float target, current, shakeTarget, shake;
    private static final RandomSource RANDOM = RandomSource.create();

    private SmpVolcanoSmokeClient() {}

    static void set(float strength, float shakeAmount) {
        target = Math.clamp(strength, 0f, 1f);
        shakeTarget = Math.clamp(shakeAmount, 0f, 1f);
    }

    static float strength() { return current; }
    static float shake() { return shake; }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        current += Math.clamp(target - current, -.04f, .06f);
        shake += Math.clamp(shakeTarget - shake, -.05f, .08f);
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        if (shake > .05f && RANDOM.nextFloat() < .04f + .08f * shake)
            mc.level.playLocalSound(eye.x, eye.y - 3, eye.z, RANDOM.nextBoolean() ? SoundEvents.LAVA_AMBIENT : SoundEvents.BASALT_BREAK,
                    SoundSource.AMBIENT, .6f + shake, .5f + RANDOM.nextFloat() * .3f, false);
        if (current < .03f) return;
        int n = (int) (current * 30);
        for (int i = 0; i < n; i++) {
            double r = 1.5 + RANDOM.nextDouble() * 9;
            double a = RANDOM.nextDouble() * Math.PI * 2;
            double x = eye.x + Math.cos(a) * r, y = eye.y + (RANDOM.nextDouble() - .45) * 7, z = eye.z + Math.sin(a) * r;
            var type = i % 5 == 0 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : i % 2 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE;
            mc.level.addParticle(type, true, x, y, z, (RANDOM.nextDouble() - .5) * .04, .02 + RANDOM.nextDouble() * .05,
                    (RANDOM.nextDouble() - .5) * .04);
            if (i % 6 == 0) mc.level.addParticle(ParticleTypes.LAVA, x, y - 1, z, 0, 0, 0);
            if (i % 9 == 0) mc.level.addParticle(ParticleTypes.ASH, x, y, z, 0, 0, 0);
        }
    }

    @SubscribeEvent
    static void onFog(ViewportEvent.RenderFog event) {
        if (current < .01f) return;
        float far = event.getFarPlaneDistance();
        float k = current * current * (3 - 2 * current);
        float end = far + (2.2f - far) * k;
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), -2f * k));
        event.setFarPlaneDistance(end);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (current < .01f) return;
        float k = current;
        event.setRed(event.getRed() + (.27f - event.getRed()) * k);
        event.setGreen(event.getGreen() + (.18f - event.getGreen()) * k);
        event.setBlue(event.getBlue() + (.14f - event.getBlue()) * k);
    }

    @SubscribeEvent
    static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shake < .01f) return;
        double t = (Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime()) + event.getPartialTick();
        float amp = 1.6f * shake;
        float yaw = (float) (Math.sin(t * 1.9) * .5 + Math.sin(t * 4.7 + 1.3) * .35 + Math.sin(t * 11.3) * .15);
        float pitch = (float) (Math.sin(t * 2.3 + .7) * .5 + Math.sin(t * 6.1) * .35 + Math.sin(t * 13.7 + 2.1) * .15);
        float roll = (float) (Math.sin(t * 1.3 + 2.0) * .6 + Math.sin(t * 5.3) * .4);
        event.setYaw(event.getYaw() + yaw * amp);
        event.setPitch(event.getPitch() + pitch * amp);
        event.setRoll(event.getRoll() + roll * amp * 1.4f);
    }
}
