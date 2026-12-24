package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** O clima do lugar onde a camera esta: chuva, luz, nevoa e particulas. O desenho do ceu fica em SmpSkyClient. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class SmpClimateClient {
    private static final RandomSource RANDOM = RandomSource.create();
    static float rain, thunder, fog, eclipse, aurora, stars, glow, rainbow;
    private static float flash;

    private SmpClimateClient() {}

    public static float eclipse() { return eclipse; }
    public static float glow() { return SmpLodClient.shaderpack() ? 0 : glow; }

    /** Hora do mundo, sem o relogio local das ilhas estranhas. */
    static long day() { return SmpRemakeClient.realDay(); }

    /** O ceu daqui e o do mundo? Nos polos e nas ilhas de tempo proprio o sol e outro. */
    static boolean honest() { return !SmpRemakeClient.ownTime(); }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        SmpClimate.CLIENT.rules = null;
        SmpClimate.CLIENT.forced = java.util.List.of();
        rain = thunder = fog = eclipse = aurora = stars = glow = rainbow = flash = 0;
    }

    private static float ease(float v, float goal, float step) { return v + Math.clamp(goal - v, -step, step); }

    @SubscribeEvent(priority = EventPriority.HIGH) static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null || mc.player == null || mc.isPaused()) return;
        if (!SmpClimate.rules(level)) { rain = thunder = fog = eclipse = aurora = stars = glow = rainbow = 0; return; }
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        var c = SmpClimate.CLIENT;
        long now = level.getGameTime(), day = day(), shown = level.getDayTime();
        double x = eye.x, z = eye.z;
        boolean own = !honest();
        rain = ease(rain, c.rain(x, z, now), .01f);
        thunder = ease(thunder, c.thunder(x, z, now), .01f);
        fog = ease(fog, c.fog(x, z, now, day) * FbGraphics.of(FbGraphics.Opt.NEVOA, 0, .5f, 1), .006f);
        eclipse = ease(eclipse, own ? c.forced(SmpClimate.Kind.ECLIPSE, x, z, now) : c.eclipse(x, z, now, day), .02f);
        // A noite que conta para a aurora e a que a pessoa esta vendo.
        aurora = ease(aurora, c.aurora(x, z, now, own ? shown : day), .01f);
        stars = ease(stars, c.stars(x, z, now, day), .01f);
        glow = ease(glow, FbGraphics.on(FbGraphics.Opt.MAR) ? c.glow(x, z, now, own ? shown : day) : 0, .01f);
        rainbow = ease(rainbow, own ? 0 : c.rainbow(x, z, now, day), .004f);
        level.setRainLevel(Math.max(rain, FbJuice.rain));
        level.setThunderLevel(Math.max(thunder, FbJuice.thunder));
        flash = Math.max(0, flash - .12f);
        if (glow > .1f && FbGraphics.get(FbGraphics.Opt.MAR) > 1) tide(level, eye);
        if (stars > .3f && FbGraphics.on(FbGraphics.Opt.CADENTES) && RANDOM.nextInt(4) == 0 && level.canSeeSky(mc.player.blockPosition()))
            level.addParticle(ParticleTypes.END_ROD, x + (RANDOM.nextDouble() - .5) * 40, eye.y + 6 + RANDOM.nextDouble() * 12, z + (RANDOM.nextDouble() - .5) * 40, 0, -.04, 0);
    }

    /** O mar aceso: cada crista solta faiscas, e quem nada deixa um rastro. */
    private static void tide(Level level, Vec3 eye) {
        var pos = new BlockPos.MutableBlockPos();
        for (int n = 0; n < (int) (46 * glow); n++) {
            double a = RANDOM.nextDouble() * Math.TAU, d = 3 + 34 * Math.sqrt(RANDOM.nextDouble());
            int x = Mth.floor(eye.x + d * Math.cos(a)), z = Mth.floor(eye.z + d * Math.sin(a)), y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            if (y > eye.y + 8 || !level.getFluidState(pos.set(x, y, z)).is(FluidTags.WATER)) continue;
            level.addParticle(n % 3 == 0 ? ParticleTypes.GLOW : ParticleTypes.GLOW_SQUID_INK, true, x + RANDOM.nextDouble(), y + (n % 3 == 0 ? .95 : .6), z + RANDOM.nextDouble(), 0, n % 3 == 0 ? .03 : -.02, 0);
        }
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, net.minecraft.world.phys.AABB.ofSize(eye, 40, 16, 40), e -> e.isInWater() && e.getDeltaMovement().horizontalDistanceSqr() > .001))
            for (int k = 0; k < 2; k++) level.addParticle(ParticleTypes.GLOW, true, e.getRandomX(.8), e.getY(.7), e.getRandomZ(.8), 0, .04, 0);
    }

    /** Forca escolhida para a aurora. A musica e o evento seguem o clima de verdade. */
    static float north() { return FbGraphics.of(FbGraphics.Opt.AURORA, 0, .5f, 1, 1.5f); }

    /** Cor do ceu e das nuvens com o sol coberto ou a aurora acesa. */
    public static Vec3 sky(Vec3 c, boolean cloud) {
        if (eclipse > 0) {
            double k = .94 * eclipse;
            c = new Vec3(Mth.lerp(k, c.x, cloud ? .07 : .018), Mth.lerp(k, c.y, cloud ? .06 : .022), Mth.lerp(k, c.z, cloud ? .10 : .07));
        }
        float lit = aurora * north();
        if (lit > 0) c = c.add(.004 * lit, .035 * lit, .035 * lit);
        return c;
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void color(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        if (eclipse > 0) {
            // Por do sol em volta do horizonte inteiro.
            float k = .9f * eclipse;
            event.setRed(Mth.lerp(k, event.getRed(), .20f)); event.setGreen(Mth.lerp(k, event.getGreen(), .095f)); event.setBlue(Mth.lerp(k, event.getBlue(), .085f));
        }
        if (fog > .01f) {
            var level = Minecraft.getInstance().level;
            float light = level == null ? 1 : Math.clamp(level.getSkyDarken(1), .08f, 1), k = .75f * fog;
            event.setRed(Mth.lerp(k, event.getRed(), .80f * light)); event.setGreen(Mth.lerp(k, event.getGreen(), .85f * light)); event.setBlue(Mth.lerp(k, event.getBlue(), .88f * light));
        }
        if (aurora * north() > .01f) event.setGreen(Math.min(1, event.getGreen() + .03f * aurora * north()));
    }

    @SubscribeEvent(priority = EventPriority.LOW) static void fog(ViewportEvent.RenderFog event) {
        if (fog < .02f || event.getType() != FogType.NONE || event.getCamera().getPosition().y > 140) return;
        float end = 74, far = event.getFarPlaneDistance();
        event.setNearPlaneDistance(Mth.lerp(fog, event.getNearPlaneDistance(), 2));
        event.setFarPlaneDistance(Mth.lerp(fog, far, Math.min(far, end)));
        event.setCanceled(true);
    }
}
