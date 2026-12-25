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

/** Os gestos: bater carteira, abrir cadeado, tocar, carregar alguem nos bracos e acordar na praia. */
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

    /** Pose fixa de quem esta numa cena gravada: "foto:corpo:bracos". Vale enquanto for renovada a cada quadro. */
    static void hold(UUID who, String body, String arms) {
        var level = Minecraft.getInstance().level;
        if (level != null) ACTS.put(who, new Act("foto:" + body + ":" + arms, level.getGameTime() - 100, level.getGameTime() + 5));
    }
    private static boolean strums(String what) { return what.equals("violao") || what.startsWith("foto:") && what.endsWith(":violao"); }

    /** O violao na mao principal, tocando ou so no colo. */
    private static net.minecraft.world.item.ItemStack guitar(LivingEntity e) { var s = e.isUsingItem() ? e.getUseItem() : e.getMainHandItem(); return s.is(FbItems.GUITAR.get()) ? s : net.minecraft.world.item.ItemStack.EMPTY; }
    /** 0 parado com ele no colo, 1 tocando. */
    private static float playing(LivingEntity e, float partial) { return e.isUsingItem() ? Mth.clamp((e.getTicksUsingItem() + partial) / 6f, 0, 1) : 0; }

    /** O gesto agora, ou "". */
    static String doing(LivingEntity e) {
        var posed = ACTS.get(e.getUUID());
        if (posed != null && posed.what.startsWith("foto:") && e.level().getGameTime() <= posed.to) return posed.what;
        var p = e.getFirstPassenger();
        if (e instanceof Player && !(p instanceof Player || p instanceof FbBody) && !guitar(e).isEmpty() && !e.isSleeping() && !e.isSwimming() && !e.isFallFlying()) return "violao";
        if (e instanceof Player && (p instanceof Player || p instanceof FbBody)) return "carregando";
        var a = ACTS.get(e.getUUID());
        if (a == null || e.level().getGameTime() > a.to) return "";
        // Sem a tela do cadeado nao ha gazua nenhuma, mesmo que o aviso do servidor atrase.
        if (a.what.equals("gazua") && e == Minecraft.getInstance().player && !(Minecraft.getInstance().screen instanceof FbPickScreen) && e.level().getGameTime() > a.from + 10) return "";
        return a.what;
    }

    /** Entrada e saida macias, 0 a 1. */
    private static float weight(LivingEntity e, String what, float partial) {
        if (what.equals("violao")) return 1;
        var a = ACTS.get(e.getUUID());
        if (a == null || !a.what.equals(what)) return 1;
        float t = e.level().getGameTime() + partial;
        return FbDraw.ease(Math.min((t - a.from) / 7f, (a.to - t) / 7f));
    }

    private static void turn(ModelPart m, float k, float x, float y, float z) { m.xRot = Mth.lerp(k, m.xRot, x); m.yRot = Mth.lerp(k, m.yRot, y); m.zRot = Mth.lerp(k, m.zRot, z); }

    private static void hip(HumanoidModel<?> m) { turn(m.leftArm, 1, .35f, .55f, -.85f); }
    public static void apply(HumanoidModel<?> m, LivingEntity e, float age) {
        String what = doing(e);
        if (what.isEmpty() && !(e.getVehicle() instanceof Player)) return;
        float partial = age - e.tickCount, k = weight(e, what, partial), t = age;
        if (what.startsWith("foto:")) { var w = what.split(":"); body(m, w[1], t); arms(m, w[2], t); }
        else switch (what) {
            // Os novos reis, cada funcao com a sua pose.
            case "rei0" -> { turn(m.rightArm, 1, -2.7f, 0, .25f); hip(m); }
            case "rei1" -> { turn(m.rightArm, 1, -1.05f, -.75f, 0); turn(m.leftArm, 1, -1.15f, .75f, 0); m.head.zRot = .12f; }
            case "rei2" -> { turn(m.rightArm, 1, -3f, 0, .18f); hip(m); }
            case "rei3" -> { turn(m.rightArm, 1, -1.45f, -.25f, 0); hip(m); }
            case "rei4" -> { turn(m.rightArm, 1, -1.25f, -.38f, 0); turn(m.leftArm, 1, -1.25f, .38f, 0); }
            case "rei5" -> { turn(m.rightArm, 1, -1.6f, .15f, 0); hip(m); }
            case "rei7" -> { turn(m.rightArm, 1, -2f, -.35f, 0); hip(m); }
            case "rei8" -> { turn(m.rightArm, 1, -.75f, 0, .4f); hip(m); }
            case "rei9" -> { turn(m.rightArm, 1, -2.35f, -.55f, 0); hip(m); }
            case "roubo" -> {
                float in = .5f + .5f * Mth.sin(t * .42f);
                turn(m.rightArm, k, -1.35f - .18f * in, -.25f + .08f * Mth.sin(t * .9f), .05f);
                turn(m.leftArm, k, -.55f, .35f, -.12f);
                m.body.xRot = Mth.lerp(k, m.body.xRot, .16f);
                m.head.yRot += k * .5f * Mth.sin(t * .23f);
            }
            case "gazua" -> {
                turn(m.rightArm, k, -1.05f + .05f * Mth.sin(t * .8f), -.42f, .06f * Mth.sin(t * 1.3f));
                turn(m.leftArm, k, -1.0f, .5f + .03f * Mth.sin(t * .5f), 0);
                m.head.xRot = Mth.lerp(k, m.head.xRot, .45f);
                m.head.yRot = Mth.lerp(k * .6f, m.head.yRot, 0);
            }
            case "violao" -> {
                float on = playing(e, partial), beat = on * Mth.sin(t * 1.5f);
                // Direita dedilha sobre a boca do violao; esquerda corre pelo braco do instrumento.
                turn(m.rightArm, k, -.80f + .09f * beat + T[16], -.44f + .05f * beat + T[17], T[18]);
                turn(m.leftArm, k, -1.30f + on * .03f * Mth.sin(t * .26f) + T[19], -.42f - on * .07f * Mth.sin(t * .26f) + T[20], T[21]);
                k *= .15f + .85f * on;
                m.head.zRot += k * .07f * Mth.sin(t * .37f);
                m.head.xRot = Mth.lerp(k * .7f, m.head.xRot, .28f + .04f * beat);
                m.head.yRot = Mth.lerp(k * .5f, m.head.yRot, -.35f);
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

    // ---- Poses das cenas finais -----------------------------------------------------------------------

    /** Pernas e tronco. O quanto o corpo desce ou deita fica em whole(). */
    private static void body(HumanoidModel<?> m, String what, float t) {
        float air = .5f + .5f * Mth.sin(t * .1f);
        switch (what) {
            case "senta" -> { turn(m.rightLeg, 1, -1.45f, .2f, 0); turn(m.leftLeg, 1, -1.45f, -.2f, 0); }
            case "borda" -> { turn(m.rightLeg, 1, -1.05f + .12f * Mth.sin(t * .08f), .12f, 0); turn(m.leftLeg, 1, -.8f - .12f * Mth.sin(t * .08f), -.12f, 0); }
            case "indio" -> { turn(m.rightLeg, 1, -1.42f, -.42f, 0); turn(m.leftLeg, 1, -1.5f, .42f, 0); }
            case "joelho" -> { turn(m.rightLeg, 1, -1.05f, .1f, 0); turn(m.leftLeg, 1, 1.05f, -.05f, 0); }
            case "pula" -> { turn(m.rightLeg, 1, -.75f, .1f, .1f); turn(m.leftLeg, 1, .85f, -.1f, -.1f); }
            case "estrela" -> { turn(m.rightLeg, 1, .1f, 0, .5f); turn(m.leftLeg, 1, .1f, 0, -.5f); }
            case "encosta" -> { turn(m.rightLeg, 1, -.32f, .05f, .03f); turn(m.leftLeg, 1, -.22f, -.05f, -.1f); }
            case "deita" -> { turn(m.rightLeg, 1, 0, 0, .06f); turn(m.leftLeg, 1, -.3f, 0, -.05f); m.head.zRot = -.55f; }
            case "firme" -> { turn(m.rightLeg, 1, 0, .1f, .12f); turn(m.leftLeg, 1, 0, -.1f, -.12f); }
            default -> { turn(m.rightLeg, 1, 0, .06f, .04f); turn(m.leftLeg, 1, 0, -.06f, -.04f); }
        }
    }
    private static void arms(HumanoidModel<?> m, String what, float t) {
        float s = .05f * Mth.sin(t * .09f);
        switch (what) {
            case "leme" -> { turn(m.rightArm, 1, -1.35f + s, -.12f, 0); turn(m.leftArm, 1, -1.05f - s, .12f, 0); }
            case "ergue" -> { turn(m.rightArm, 1, -2.85f + s, 0, -.25f); hip(m); }
            case "alto" -> { turn(m.rightArm, 1, -2.9f + s, 0, -.45f); turn(m.leftArm, 1, -2.9f - s, 0, .45f); }
            case "punho" -> { turn(m.leftArm, 1, -2.9f + 2 * s, 0, .25f); turn(m.rightArm, 1, -.25f, 0, .15f); }
            case "cruza" -> { turn(m.rightArm, 1, -.95f, -.72f, 0); turn(m.leftArm, 1, -1.08f, .72f, 0); }
            case "cintura" -> { turn(m.rightArm, 1, .35f, -.55f, .85f); hip(m); }
            case "acena" -> { turn(m.leftArm, 1, -2.75f, 0, .55f + .3f * Mth.sin(t * .35f)); turn(m.rightArm, 1, -.1f, 0, .12f); }
            case "abracad" -> { turn(m.rightArm, 1, -.1f, 0, 1.42f); turn(m.leftArm, 1, -.05f, 0, -.1f); }
            case "abracae" -> { turn(m.leftArm, 1, -.1f, 0, -1.42f); turn(m.rightArm, 1, -.05f, 0, .1f); }
            case "aponta" -> { turn(m.rightArm, 1, -1.6f + s, .1f, 0); hip(m); }
            case "luneta" -> { turn(m.rightArm, 1, -1.75f, -.3f, 0); hip(m); }
            case "baixo" -> { turn(m.rightArm, 1, -.6f + s, 0, .15f); hip(m); }
            case "colo" -> { turn(m.rightArm, 1, -.85f + s, -.15f, 0); turn(m.leftArm, 1, -.55f, .1f, -.05f); }
            case "apoia" -> { turn(m.rightArm, 1, .45f, 0, .3f); turn(m.leftArm, 1, .45f, 0, -.3f); }
            case "joelho" -> { turn(m.rightArm, 1, -.95f, .05f, 0); turn(m.leftArm, 1, -.15f, 0, -.25f); }
            case "asas" -> { turn(m.rightArm, 1, -.1f, 0, 1.75f + s); turn(m.leftArm, 1, -.1f, 0, -1.75f - s); }
            case "cabeca" -> { turn(m.leftArm, 1, -2.75f, 0, -.42f); turn(m.rightArm, 1, -.35f, 0, .1f); }
            case "violao" -> { turn(m.rightArm, 1, -.80f + .09f * Mth.sin(t * .75f), -.44f, 0); turn(m.leftArm, 1, -1.30f, -.42f, 0); }
            default -> { turn(m.rightArm, 1, s, 0, .08f); turn(m.leftArm, 1, -s, 0, -.08f); }
        }
    }
    /** Quanto o corpo desce para a pessoa apoiar de verdade no chao, em blocos. */
    private static float drop(String body) { return switch (body) { case "senta", "borda", "indio" -> .62f; case "joelho" -> .37f; case "encosta" -> .03f; default -> 0; }; }

    /** Giros do corpo inteiro, depois que o jogo ja virou a pessoa para a frente. */
    public static void whole(LivingEntity e, PoseStack pose, float partial) {
        String what = doing(e);
        if (what.startsWith("foto:")) {
            String b = what.split(":")[1];
            pose.translate(0, -drop(b), 0);
            // De costas no mastro: o pe fica a frente e as costas encostam.
            if (b.equals("encosta")) { pose.translate(0, 0, -.12); pose.mulPose(Axis.XP.rotationDegrees(9)); }
            if (b.equals("deita")) { pose.translate(-.9, .27, 0); pose.mulPose(Axis.ZP.rotationDegrees(-82)); }
            return;
        }
        if (!what.equals("deitado")) return;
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

    /** Violao atravessado no peito de quem toca, preso ao corpo e nao a mao. */
    static final class Guitar extends net.minecraft.client.renderer.entity.layers.RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Guitar(net.minecraft.client.renderer.entity.RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> r) { super(r); }
        @Override public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, float limb, float amount, float partial, float age, float yaw, float pitch) {
            if (p.isInvisible() || !strums(doing(p))) return;
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate((-3f + T[22]) / 16, (9.6f + T[23]) / 16f, (-5f + T[24]) / 16);
            pose.mulPose(Axis.YP.rotationDegrees(14 + T[25]));
            pose.mulPose(Axis.XP.rotationDegrees(-6 + T[26]));
            pose.mulPose(Axis.ZP.rotationDegrees(-114 + T[27]));
            pose.scale(.9f + T[28], .9f + T[28], .9f + T[28]);
            pose.translate(0, 6 / 16f, 0);
            Minecraft.getInstance().getItemRenderer().renderStatic(p, guitar(p), ItemDisplayContext.NONE, false, pose, buf, p.level(), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, p.getId());
            pose.popPose();
        }
    }

    @SuppressWarnings("unchecked")
    static void layers(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers e) {
        for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new Guitar(r));
    }

    // ---- Primeira pessoa ---------------------------------------------------------------------------

    /** Ajuste fino ao vivo, so nos testes. */
    static final float[] T = new float[32];

    private static boolean hidden() { String s = FbPerson.mine.state(); return FbScene.active() || s.equals("caido") || s.equals("fantasma"); }

    /** Nenhum mod de bracos desenha enquanto o gesto ou o mapa aberto esta na tela. Devolve se ja desenhou tudo. */
    public static boolean takeOver(float partial, PoseStack pose, MultiBufferSource.BufferSource buffers, net.minecraft.client.player.LocalPlayer me, int light, float mainDrop, float offDrop) {
        if (hidden()) return true;
        String what = doing(me);
        if (what.equals("roubo") || what.equals("gazua") || what.equals("violao") || what.equals("carregando")) {
            pose.pushPose();
            sway(me, pose, partial, .35f);
            hands(what, me, pose, buffers, light, partial);
            pose.popPose();
            return true;
        }
        var main = me.getMainHandItem();
        var off = me.getOffhandItem();
        if (!chart(main) && !chart(off)) return false;
        // O mapa desenha as proprias maos: entrega o quadro so para ele, com o balanco normal do jogo.
        pose.pushPose();
        sway(me, pose, partial, 1);
        float pitch = Mth.lerp(partial, me.xRotO, me.getXRot()), swing = me.getAttackAnim(partial);
        var swinging = me.swingingArm == null ? net.minecraft.world.InteractionHand.MAIN_HAND : me.swingingArm;
        boolean drew = net.neoforged.neoforge.client.ClientHooks.renderSpecificFirstPersonHand(net.minecraft.world.InteractionHand.MAIN_HAND, pose, buffers, light, partial, pitch, swinging == net.minecraft.world.InteractionHand.MAIN_HAND ? swing : 0, mainDrop, main);
        if (!off.isEmpty()) drew |= net.neoforged.neoforge.client.ClientHooks.renderSpecificFirstPersonHand(net.minecraft.world.InteractionHand.OFF_HAND, pose, buffers, light, partial, pitch, swinging == net.minecraft.world.InteractionHand.OFF_HAND ? swing : 0, offDrop, off);
        pose.popPose();
        return drew;
    }

    private static boolean chart(net.minecraft.world.item.ItemStack s) { return !s.isEmpty() && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("pirate_maps"); }

    /** O atraso das maos quando a camera gira. */
    private static void sway(net.minecraft.client.player.LocalPlayer me, PoseStack pose, float partial, float k) {
        float x = Mth.lerp(partial, me.xBobO, me.xBob), y = Mth.lerp(partial, me.yBobO, me.yBob);
        pose.mulPose(Axis.XP.rotationDegrees((me.getViewXRot(partial) - x) * .1f * k));
        pose.mulPose(Axis.YP.rotationDegrees((me.getViewYRot(partial) - y) * .1f * k));
    }

    private static void hands(String what, AbstractClientPlayer me, PoseStack pose, MultiBufferSource buf, int light, float partial) {
        float k = FbDraw.ease(weight(me, what, partial)), t = me.tickCount + partial, down = (1 - k) * .9f;
        switch (what) {
            case "roubo" -> {
                // A mao direita desliza para a frente, os dedos hesitam e voltam.
                float in = .5f + .5f * Mth.sin(t * .42f);
                arm(pose, buf, light, me, true, .26f - .1f * in, -.40f + .02f * Mth.sin(t * .9f) - down, -.70f - .30f * in * k, -76, 16, -10 + 5 * Mth.sin(t * 1.1f));
                arm(pose, buf, light, me, false, -.42f, -.56f - down, -.66f, -64, -22, 12);
            }
            case "gazua" -> {
                float wig = Mth.sin(t * .9f);
                arm(pose, buf, light, me, true, .20f, -.36f + .01f * wig - down, -.74f, -66, 34, -10 + 6 * wig);
                arm(pose, buf, light, me, false, -.20f, -.38f - down, -.78f, -66, -34, 8);
                item(pose, buf, light, me, new net.minecraft.world.item.ItemStack(FbItems.PICK.get()), .06f, -.22f + .01f * wig - down, -.86f, 10 + 5 * wig, 100, 20, .42f);
            }
            case "violao" -> {
                // Visto por quem toca: costas e quina de cima da caixa, encostadas no corpo. As cordas olham para fora, nunca para o rosto.
                float on = playing(me, partial), beat = on * Mth.sin(t * 1.5f), breathe = .008f * Mth.sin(t * .12f);
                float chord = on > 0 ? (float) Math.floor(t / 24) % 3 : 0, slide = on == 0 ? 0 : Mth.lerp(FbDraw.ease(Math.min(1, t % 24 / 5)), ((chord + 2) % 3), chord);
                pose.pushPose();
                pose.translate(.18f + T[0], -.45f + breathe - down + T[1], -.56f + T[2]);
                pose.mulPose(Axis.YP.rotationDegrees(-10 + T[3]));
                pose.mulPose(Axis.XP.rotationDegrees(30 + T[4]));
                pose.mulPose(Axis.ZP.rotationDegrees(80 + T[5]));
                pose.scale(1.02f, 1.02f, 1.02f);
                pose.translate(0, 6 / 16f, 0);
                Minecraft.getInstance().getItemRenderer().renderStatic(me, guitar(me), ItemDisplayContext.NONE, false, pose, buf, me.level(), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
                arm(pose, buf, light, me, true, .30f + .010f * beat + T[6], -.30f + .030f * beat + breathe - down + T[7], -.76f + T[8], -78 + T[9], 30 + T[10], -12 + 6 * beat);
                arm(pose, buf, light, me, false, -.42f + .05f * slide + T[11], -.33f - .009f * slide + breathe - down + T[12], -.68f + T[13], -60 + T[14], -10 + T[15], 24 + 3 * slide);
            }
            default -> {
                float sway = .015f * Mth.sin(t * .35f);
                arm(pose, buf, light, me, true, .36f, -.52f + sway, -.86f, -72, 14, 0);
                arm(pose, buf, light, me, false, -.36f, -.52f - sway, -.86f, -72, -14, 0);
            }
        }
    }

    /** Punho em (x, y, z); o braco volta dali para o ombro, embaixo e perto da camera. rx deita, ry abre para o lado, rz gira o pulso. */
    private static void arm(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, boolean right, float x, float y, float z, float rx, float ry, float rz) {
        if (p.isInvisible() || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r)) return;
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(ry));
        pose.mulPose(Axis.XP.rotationDegrees(rx));
        pose.mulPose(Axis.YP.rotationDegrees(rz));
        // No modelo o ombro fica em cima (y = 2) e a mao em y = 12: a mao vai para a origem.
        pose.translate(right ? 6 / 16f : -6 / 16f, -11 / 16f, 0);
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
