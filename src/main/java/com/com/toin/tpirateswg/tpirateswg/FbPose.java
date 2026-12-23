package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Os gestos: bater carteira, abrir cadeado, tocar, carregar alguem nos bracos e acordar na praia. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbPose {
    private record Act(String what, long from, long to) {}
    private static final Map<UUID, Act> ACTS = new HashMap<>();

    private FbPose() {}

    static void act(UUID who, String what, int ticks) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (what.isEmpty()) { var a = ACTS.get(who); if (a != null) ACTS.put(who, new Act(a.what, a.from, Math.min(a.to, level.getGameTime() + 6))); }
        else ACTS.put(who, new Act(what, level.getGameTime(), level.getGameTime() + ticks));
    }

    static void clear() { ACTS.clear(); }

    /** O gesto agora, ou "". */
    static String doing(LivingEntity e) {
        if (e.isUsingItem() && e.getUseItem().is(FbItems.GUITAR.get())) return "violao";
        var p = e.getFirstPassenger();
        if (e instanceof Player && (p instanceof Player || p instanceof FbBody)) return "carregando";
        var a = ACTS.get(e.getUUID());
        return a == null || e.level().getGameTime() > a.to ? "" : a.what;
    }

    /** Entrada e saida macias, 0 a 1. */
    private static float weight(LivingEntity e, String what, float partial) {
        if (what.equals("violao")) return Mth.clamp((e.getTicksUsingItem() + partial) / 6f, 0, 1);
        var a = ACTS.get(e.getUUID());
        if (a == null || !a.what.equals(what)) return 1;
        float t = e.level().getGameTime() + partial;
        return FbDraw.ease(Math.min((t - a.from) / 7f, (a.to - t) / 7f));
    }

    private static void turn(ModelPart m, float k, float x, float y, float z) { m.xRot = Mth.lerp(k, m.xRot, x); m.yRot = Mth.lerp(k, m.yRot, y); m.zRot = Mth.lerp(k, m.zRot, z); }

    public static void apply(HumanoidModel<?> m, LivingEntity e, float age) {
        String what = doing(e);
        if (what.isEmpty() && !(e.getVehicle() instanceof Player)) return;
        float partial = age - e.tickCount, k = weight(e, what, partial), t = age;
        switch (what) {
            case "roubo" -> {
                float in = .5f + .5f * Mth.sin(t * .42f);
                turn(m.rightArm, k, -1.35f - .18f * in, -.25f + .08f * Mth.sin(t * .9f), .05f);
                turn(m.leftArm, k, -.55f, .35f, -.12f);
                m.body.xRot = Mth.lerp(k, m.body.xRot, .42f);
                m.head.yRot += k * .5f * Mth.sin(t * .23f);
            }
            case "gazua" -> {
                turn(m.rightArm, k, -1.05f + .05f * Mth.sin(t * .8f), -.42f, .06f * Mth.sin(t * 1.3f));
                turn(m.leftArm, k, -1.0f, .5f + .03f * Mth.sin(t * .5f), 0);
                m.head.xRot = Mth.lerp(k, m.head.xRot, .45f);
                m.head.yRot = Mth.lerp(k * .6f, m.head.yRot, 0);
            }
            case "violao" -> {
                float beat = Mth.sin(t * 1.5f);
                turn(m.rightArm, k, -.72f + .14f * beat, -.62f, .06f * beat);
                turn(m.leftArm, k, -1.12f, .72f + .06f * Mth.sin(t * .37f), -.12f);
                m.head.zRot += k * .09f * Mth.sin(t * .37f);
                m.head.xRot = Mth.lerp(k * .7f, m.head.xRot, .22f + .05f * beat);
            }
            case "carregando" -> {
                float sway = .04f * Mth.sin(t * .35f);
                turn(m.rightArm, 1, -.98f + sway, -.1f, 0);
                turn(m.leftArm, 1, -.98f - sway, .1f, 0);
            }
            case "deitado" -> { turn(m.rightArm, k, .1f, 0, .5f); turn(m.leftArm, k, -.3f, 0, -.9f); turn(m.rightLeg, k, 0, 0, .1f); turn(m.leftLeg, k, -.35f, 0, -.16f); m.head.yRot = Mth.lerp(k, m.head.yRot, .5f); }
            default -> { }
        }
        if (e.getVehicle() instanceof Player) {
            // Nos bracos de alguem: joelhos dobrados, um braco caido.
            float sway = .1f * Mth.sin(t * .3f);
            turn(m.rightArm, 1, .1f, 0, .35f + sway);
            turn(m.leftArm, 1, -.5f, .3f, -.3f);
            turn(m.rightLeg, 1, -.32f, 0, 0);
            turn(m.leftLeg, 1, -.2f, 0, 0);
            m.head.xRot = -.35f; m.head.yRot = .4f;
        }
        m.hat.copyFrom(m.head);
        if (m instanceof PlayerModel<?> p) { p.leftSleeve.copyFrom(p.leftArm); p.rightSleeve.copyFrom(p.rightArm); p.leftPants.copyFrom(p.leftLeg); p.rightPants.copyFrom(p.rightLeg); p.jacket.copyFrom(p.body); }
    }

    /** Giros do corpo inteiro, depois que o jogo ja virou a pessoa para a frente. */
    public static void whole(LivingEntity e, PoseStack pose, float partial) {
        if (!doing(e).equals("deitado")) return;
        float k = weight(e, "deitado", partial);
        pose.translate(0, .16 * k, .85 * k);
        pose.mulPose(Axis.XP.rotationDegrees(-90 * k));
    }

    /** Nos bracos de alguem: deitado de costas na altura do peito de quem leva, no lugar dos giros do jogo. */
    public static boolean cradle(LivingEntity e, PoseStack pose, float partial) {
        if (!(e.getVehicle() instanceof Player by)) return false;
        var to = by.getPosition(partial).subtract(e.getPosition(partial));
        pose.translate(to.x, to.y - (by.isCrouching() ? .2 : 0), to.z);
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, by.yBodyRotO, by.yBodyRot)));
        pose.translate(0, 1.16, -.46);
        pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.translate(0, -.86, 0);
        return true;
    }

    // ---- Primeira pessoa ---------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH) static void hands(RenderHandEvent event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (FbScene.active()) { event.setCanceled(true); return; }
        String state = FbPerson.mine.state();
        if (state.equals("caido") || state.equals("fantasma")) { event.setCanceled(true); return; }
        String what = doing(mc.player);
        if (!what.equals("roubo") && !what.equals("gazua") && !what.equals("violao") && !what.equals("carregando")) return;
        event.setCanceled(true);
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        float partial = event.getPartialTick(), k = FbDraw.ease(weight(mc.player, what, partial)), t = mc.player.tickCount + partial;
        var pose = event.getPoseStack();
        var buf = event.getMultiBufferSource();
        int light = event.getPackedLight();
        switch (what) {
            case "roubo" -> {
                // A mao direita desliza para a frente, os dedos hesitam e voltam.
                float in = .5f + .5f * Mth.sin(t * .42f);
                arm(pose, buf, light, mc.player, true, .34f - .1f * in, Mth.lerp(k, -1.5f, -.62f + .03f * Mth.sin(t * .9f)), -.62f - .34f * in * k, -72, 12, -8 + 3 * Mth.sin(t * 1.1f));
                arm(pose, buf, light, mc.player, false, -.6f, Mth.lerp(k, -1.6f, -.95f), -.72f, -60, -24, 14);
            }
            case "gazua" -> {
                float wig = Mth.sin(t * .9f);
                arm(pose, buf, light, mc.player, true, .30f, Mth.lerp(k, -1.5f, -.72f + .012f * wig), -.78f, -78, 26, -6 + 4 * wig);
                arm(pose, buf, light, mc.player, false, -.34f, Mth.lerp(k, -1.5f, -.74f), -.8f, -76, -28, 4);
                item(pose, buf, light, mc.player, new net.minecraft.world.item.ItemStack(FbItems.PICK.get()), .06f, Mth.lerp(k, -1.2f, -.30f + .01f * wig), -.95f, 10 + 5 * wig, 100, 20, .42f);
            }
            case "violao" -> {
                float beat = Mth.sin(t * 1.5f);
                item(pose, buf, light, mc.player, mc.player.getUseItem(), -.02f, Mth.lerp(k, -1.4f, -.56f), -.86f, 12, 176, -68 + 1.5f * Mth.sin(t * .37f), .98f);
                arm(pose, buf, light, mc.player, true, .42f + .03f * beat, Mth.lerp(k, -1.6f, -.74f + .05f * beat), -.52f, -64, 42, -4 + 8 * beat);
                arm(pose, buf, light, mc.player, false, -.72f, Mth.lerp(k, -1.6f, -.62f), -.86f, -84, -26, 18 + 2 * Mth.sin(t * .37f));
            }
            default -> {
                float sway = .02f * Mth.sin(t * .35f);
                arm(pose, buf, light, mc.player, true, .52f, -.82f + sway, -.72f, -70, 8, 0);
                arm(pose, buf, light, mc.player, false, -.52f, -.82f - sway, -.72f, -70, -8, 0);
            }
        }
    }

    private static void arm(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, boolean right, float x, float y, float z, float rx, float ry, float rz) {
        if (p.isInvisible() || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(ry));
        pose.mulPose(Axis.XP.rotationDegrees(rx));
        pose.mulPose(Axis.ZP.rotationDegrees(rz));
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        // O braco do modelo nasce no ombro; aqui o punho fica na origem.
        pose.translate(right ? 5 / 16f : -5 / 16f, -12 / 16f, 0);
        if (right) r.renderRightHand(pose, buf, light, p); else r.renderLeftHand(pose, buf, light, p);
        pose.popPose();
    }

    private static void item(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, net.minecraft.world.item.ItemStack s, float x, float y, float z, float rx, float ry, float rz, float scale) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.ZP.rotationDegrees(rz));
        pose.mulPose(Axis.YP.rotationDegrees(ry));
        pose.mulPose(Axis.XP.rotationDegrees(rx));
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(p, s, ItemDisplayContext.NONE, false, pose, buf, p.level(), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
