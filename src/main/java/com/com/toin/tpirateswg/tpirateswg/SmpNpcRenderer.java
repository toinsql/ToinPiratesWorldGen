package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Aldeoes e moradores com corpo de gente. */
public final class SmpNpcRenderer extends LivingEntityRenderer<LivingEntity, PlayerModel<LivingEntity>> {
    private static SmpNpcRenderer instance;
    private final Body wide, slim;

    SmpNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context, false), .5f);
        wide = (Body) model;
        slim = new Body(context, true);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    /** Aldeao do jogo dentro do SMP usa este corpo; fora dele nada muda. */
    public static SmpNpcRenderer of(net.minecraft.world.entity.Entity e) { return instance != null && SmpNpcs.person(e) && !(e instanceof SmpNpcEntity) && SmpClimate.rules(e.level()) ? instance : null; }

    private static final class Body extends PlayerModel<LivingEntity> {
        Body(EntityRendererProvider.Context context, boolean slim) { super(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim); }

        @Override public void setupAnim(LivingEntity e, float swing, float amount, float age, float yaw, float pitch) {
            rightArmPose = e.getMainHandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
            super.setupAnim(e, swing, amount, age, yaw, pitch);
            float talk = SmpTalkClient.talking(e);
            if (talk > 0) {
                rightArm.xRot += (-.62f + .34f * Mth.sin(age * .33f)) * talk;
                rightArm.yRot += -.18f * talk;
                rightArm.zRot += (.10f + .14f * Mth.sin(age * .21f + 1)) * talk;
                leftArm.xRot += (-.22f + .20f * Mth.sin(age * .27f + 2)) * talk;
                head.xRot += .06f * Mth.sin(age * .46f) * talk;
                head.zRot = .05f * Mth.sin(age * .19f) * talk;
                hat.copyFrom(head);
                rightSleeve.copyFrom(rightArm);
                leftSleeve.copyFrom(leftArm);
            } else head.zRot = hat.zRot = 0;
        }
    }

    @Override public ResourceLocation getTextureLocation(LivingEntity e) { return SmpNpcSkins.skin(e).texture(); }

    @Override protected void scale(LivingEntity e, PoseStack pose, float partial) { pose.scale(.9375f, .9375f, .9375f); }

    @Override public void render(LivingEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        model = SmpNpcSkins.skin(e).slim() ? slim : wide;
        super.render(e, yaw, partial, pose, buffers, light);
        if (SmpQuestHud.hidden() && !e.isBaby() && !e.isInvisible() && !e.isSleeping() && !SmpTalkClient.active() && entityRenderDispatcher.distanceToSqr(e) < 400) mark(e, partial, pose, buffers);
    }

    /** Um sinal dourado que sobe e desce: esta pessoa tem um pedido a fazer. */
    private void mark(LivingEntity e, float partial, PoseStack pose, MultiBufferSource buffers) {
        float t = e.tickCount + partial;
        pose.pushPose();
        pose.translate(0, e.getBbHeight() + .62 + .05 * Mth.sin(t * .12f), 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        float s = .042f + .003f * Mth.sin(t * .24f);
        pose.scale(s, -s, s);
        getFont().drawInBatch8xOutline(Component.literal("!").getVisualOrderText(), -1, -4, 0xFFF4CA5E, 0xFF4A2F12, pose.last().pose(), buffers, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    @Override protected boolean shouldShowName(LivingEntity e) {
        var mc = Minecraft.getInstance();
        return Minecraft.renderNames() && !SmpTalkClient.active() && mc.crosshairPickEntity == e && !e.isInvisible() && !e.isSleeping();
    }

    @Override protected void renderNameTag(LivingEntity e, Component name, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        var t = SmpNpcSkins.title(e);
        super.renderNameTag(e, Component.literal(t.name()).withStyle(s -> s.withColor(0xF4CA5E)).append(t.job().isEmpty() ? Component.empty() : Component.literal("  " + t.job()).withStyle(s -> s.withColor(0xC9CFD6))), pose, buffers, light, partial);
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(ModRegistries.NPC.get(), SmpNpcRenderer::new); }
        @SubscribeEvent static void body(EntityRenderersEvent.AddLayers event) { instance = new SmpNpcRenderer(event.getContext()); }
    }
}
