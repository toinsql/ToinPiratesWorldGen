package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** O que se ve da Divindade: corpo, sinais no chao, onda, raios, agua, falas e as duas cenas (despertar e nova era). */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbDivine {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "divindade"), "main");
    private static final ResourceLocation BODY = ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/entity/divindade.png"), GLOW = ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/entity/divindade_brilho.png");
    private static final String[] WING = {"silencio", "ruina", "ascensao", "cinzas"};
    private static final int[] TINT = {0x7FD4FF, 0x6FD36A, 0xB48CFF, 0xFF9A4A};
    private static final int[][] POSTS = {{-16, -16}, {-16, 16}, {16, 16}, {16, -16}};

    private FbDivine() {}

    // ---- Corpo ------------------------------------------------------------------------------------------------

    static LayerDefinition mesh() {
        var mesh = new MeshDefinition();
        var made = new HashMap<String, PartDefinition>();
        made.put("root", mesh.getRoot());
        try (var in = FbDivine.class.getResourceAsStream("/assets/tpirateswg/models/entity/divindade.json")) {
            var o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : o.getAsJsonArray("parts")) {
                var p = e.getAsJsonObject();
                var b = CubeListBuilder.create();
                for (var x : p.getAsJsonArray("b")) { var a = x.getAsJsonArray(); b.texOffs(a.get(6).getAsInt(), a.get(7).getAsInt()).addBox(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.get(3).getAsFloat(), a.get(4).getAsFloat(), a.get(5).getAsFloat()); }
                var at = p.getAsJsonArray("o"); var r = p.getAsJsonArray("r");
                made.put(p.get("n").getAsString(), made.get(p.get("p").getAsString()).addOrReplaceChild(p.get("n").getAsString(), b, PartPose.offsetAndRotation(at.get(0).getAsFloat(), at.get(1).getAsFloat(), at.get(2).getAsFloat(), r.get(0).getAsFloat(), r.get(1).getAsFloat(), r.get(2).getAsFloat())));
            }
            return LayerDefinition.create(mesh, o.get("w").getAsInt(), o.get("h").getAsInt());
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }

    static final class Model extends EntityModel<FbDivinity> {
        private final ModelPart root, body, head, heart, halo, halo2;
        private final ModelPart[] shoulder = new ModelPart[2], arm = new ModelPart[2], hand = new ModelPart[2], wing = new ModelPart[4];
        private final List<ModelPart> skirt = new ArrayList<>(), hair = new ArrayList<>(), chain = new ArrayList<>();
        /** Posicao mostrada dos bracos: ombro x, ombro z, cotovelo x. Vai atras do gesto. */
        private final Map<Integer, float[]> pose = new HashMap<>();
        private final Map<Integer, float[]> grown = new HashMap<>();
        /** Mao solta e coracao solto, para a ultima fase. */
        void palm(PoseStack p, VertexConsumer b, int color) { hand[0].resetPose(); hand[0].setPos(0, 0, 0); hand[0].xRot = -Mth.HALF_PI; hand[0].yRot = hand[0].zRot = 0; hand[0].render(p, b, 15728640, OverlayTexture.NO_OVERLAY, color); }
        void core(PoseStack p, VertexConsumer b, int color, float age) { heart.resetPose(); heart.setPos(0, 0, 0); heart.xRot = age * .05f; heart.yRot = age * .07f; heart.xScale = heart.yScale = heart.zScale = 1 + .22f * (float) Math.pow(Math.max(0, Mth.sin(age * .35f)), 4); heart.render(p, b, 15728640, OverlayTexture.NO_OVERLAY, color); }

        Model(ModelPart root) {
            super(RenderType::entityTranslucent);
            this.root = root;
            body = root.getChild("tronco"); head = body.getChild("cabeca"); heart = body.getChild("coracao"); halo = head.getChild("halo"); halo2 = head.getChild("halo2");
            for (int i = 0; i < 2; i++) { String s = i == 0 ? "e" : "d"; shoulder[i] = body.getChild("ombro_" + s); arm[i] = shoulder[i].getChild("antebraco_" + s); hand[i] = arm[i].getChild("mao_" + s); }
            for (int i = 0; i < 4; i++) wing[i] = body.getChild("asa_" + WING[i]);
            for (int j = 0; j < 3; j++) for (int i = 0; i < 8 + 2 * j; i++) skirt.add(root.getChild("saia_" + j + "_" + i));
            for (int i = 0; i < 9; i++) { var h = head.getChild("cabelo_" + i); hair.add(h); hair.add(h.getChild("cabelo_" + i + "_b")); }
            for (int i = 0; i < 4; i++) chain.add(root.getChild("corrente_" + i));
        }

        @Override public void setupAnim(FbDivinity e, float limb, float amount, float age, float yaw, float pitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            float t = (float) (e.level().getGameTime() - e.since()) + age % 1;
            var act = e.phase();
            var move = e.doing();
            float sx = .12f + .05f * Mth.sin(age * .05f), sz = .1f, ex = 0;
            float tilt = 0, nod = .08f, twist = 0;
            boolean one = false;
            switch (move) {
                case LANCAS -> { sx = -2.55f; sz = .45f; ex = -.3f; nod = -.35f; }
                case MARE -> { if (t < 20) { sx = -1.1f; sz = -.55f; ex = -.7f; nod = .3f; } else { sx = -.6f; sz = 1.25f; ex = .2f; nod = -.1f; } }
                case MAO -> { one = true; sx = t < 20 ? -2.9f : -.5f; ex = t < 20 ? -.5f : .3f; sz = .1f; tilt = t < 20 ? -.14f : .4f; twist = t < 20 ? .3f : -.3f; }
                case OLHAR -> { sx = -.35f; sz = 1.45f; ex = .1f; nod = -.05f; tilt = -.08f; }
                case SUBIR -> { sx = -1.6f - .8f * Mth.clamp(t / 90, 0, 1); sz = .9f; ex = -.2f; nod = -.45f; }
                case GEISER -> { one = true; sx = t % 20 < 9 ? -2.7f : -.35f; ex = t % 20 < 9 ? -.4f : .35f; tilt = t % 20 < 9 ? -.08f : .3f; nod = .2f; }
                case VORTICE -> { sx = -1.5f + .25f * Mth.sin(t * .22f); sz = 1.35f; ex = -.35f; nod = t < 118 ? .35f : -.6f; tilt = t < 118 ? .12f : -.3f; twist = .22f * Mth.sin(t * .11f); }
                case INVESTIDA -> { boolean go = t > (act == FbDivinity.Act.CORPO ? 27 : 19); sx = go ? 1.05f : -.9f; sz = go ? .35f : 1.1f; ex = go ? .1f : -.9f; tilt = go ? 1.05f : -.35f; nod = go ? -.7f : .1f; }
                case GRITO -> { boolean out = t > 22; float throb = out ? Mth.sin(t * .8f) * .08f : 0; sx = out ? .25f : -1.5f; sz = out ? 1.15f + throb : -.35f; ex = out ? .1f : -1.5f; tilt = out ? .22f : -.25f; nod = out ? -.35f + throb : .7f; }
                case NAUFRAGIO -> { sx = t < 50 ? -2.9f : -.8f; sz = t < 50 ? .6f : .9f; ex = -.2f; nod = t < 50 ? -.6f : .25f; tilt = t < 50 ? -.18f : .25f; }
                case MERGULHO -> { boolean up = t < 34; sx = up ? -2.8f : -.3f; sz = up ? .3f : 1.2f; tilt = up ? -.2f : .8f; nod = up ? -.5f : .3f; }
                case SUMIR -> { one = true; sx = t < 18 ? -2.6f : .4f; sz = .5f; ex = -.3f; tilt = t < 18 ? -.1f : .55f; twist = t < 18 ? .7f : -.8f; }
                case PESO -> { sx = t < 60 ? -2.9f : -.2f; sz = .15f; ex = -.6f; nod = t < 60 ? -.4f : .5f; tilt = t < 60 ? -.15f : .5f; }
                case BOLHA, FENDAS -> { sx = -1.5f; sz = .5f; ex = -.7f - .3f * Mth.sin(t * .3f); nod = .2f; }
                case ERUPCAO -> { sx = t < 16 ? -2.4f : .2f; sz = t < 16 ? .2f : .7f; tilt = t < 16 ? -.2f : .7f; nod = .3f; }
                case PALMA, VARRER -> { one = true; sx = -1.75f; sz = .25f; ex = -.2f; tilt = .32f; nod = .35f; }
                case RAIO -> { sx = -.3f; sz = 1.3f; nod = .25f; tilt = .1f; }
                case ESTRELAS, ESTRELA -> { sx = -2.7f; sz = .9f; ex = -.2f; nod = -.2f; tilt = -.12f; }
                case JULGAMENTO -> { sx = -1.3f; sz = 1.1f; ex = -.5f; nod = .45f; tilt = .18f; }
                case TONTA -> { sx = .5f; sz = .05f; ex = -.6f; tilt = .5f + .05f * Mth.sin(t * .2f); nod = .75f; twist = .12f * Mth.sin(t * .15f); }
                default -> {}
            }
            if (e.stage() == 4 && move != FbDivinity.Move.TONTA) { nod += .22f; tilt += .1f; }
            if (act == FbDivinity.Act.QUEDA || act == FbDivinity.Act.RASGO) { boolean out = t > 58; sx = out ? -2.4f : -1.6f; sz = out ? 1.2f : -.3f; ex = out ? .1f : -1.6f; nod = out ? -.8f : .8f; tilt = out ? -.25f : .4f; }
            if (act == FbDivinity.Act.SUBIDA) { sx = .3f; sz = 1.3f; nod = -.6f; tilt = -.3f; twist = .15f * Mth.sin(t * .6f); }
            if (act == FbDivinity.Act.CORRENTES) { sx = -1.2f; sz = .9f; ex = -.8f; nod = .3f; }
            if (act == FbDivinity.Act.ABISMO && e.level().getGameTime() - e.since() < 80 && move == FbDivinity.Move.NADA && e.sinking()) { sx = -1.7f; sz = .2f; ex = -1.9f; nod = .9f; tilt = .4f; }
            if (act == FbDivinity.Act.ASAS) { sx = -.2f; sz = .8f; nod = .25f; }
            if (act == FbDivinity.Act.CAIDA) { sx = .5f; sz = .05f; ex = -.6f; tilt = .55f; nod = .75f; }
            if (act == FbDivinity.Act.FIM) { sx = -.6f; sz = 1.3f; nod = -.7f; tilt = -.2f; }
            if (act == FbDivinity.Act.DESPERTAR) { float k = FbDraw.ease((e.tickCount - FbDivinity.INTRO - 150) / 70f); sx = Mth.lerp(k, -.5f, -.3f); sz = Mth.lerp(k, -.5f, 1.2f); ex = Mth.lerp(k, -1.9f, 0); nod = Mth.lerp(k, .9f, -.2f); tilt = .35f * (1 - k); }
            var p = pose.computeIfAbsent(e.getId(), k -> new float[]{.1f, .1f, 0, 0, .08f, 0, .1f, age});
            float dt = Mth.clamp(age - p[7], 0, 4), q = 1 - (float) Math.pow(move == FbDivinity.Move.MAO && t >= 20 ? .45 : .8, dt);
            p[7] = age;
            float[] to = {sx, sz, ex, tilt, nod, twist, one ? .15f : sx};
            for (int i = 0; i < 7; i++) p[i] += (to[i] - p[i]) * q;
            body.xRot += p[3]; body.yRot += p[5]; body.y += .6f * Mth.sin(age * .06f);
            // Cabelo como dentro d'agua, sempre um pouco atras do corpo; correntes pesadas, quase paradas.
            for (int i = 0; i < hair.size(); i++) { boolean end = (i & 1) == 1; float w = age * .055f + i * .8f; hair.get(i).xRot += (end ? .22f : .10f) * Mth.sin(w - (end ? .9f : 0)) + (end ? .18f : .22f) + .55f * Math.max(0, p[3]); hair.get(i).zRot += (end ? .16f : .07f) * Mth.sin(w * .7f + 2); }
            for (int i = 0; i < 4; i++) { chain.get(i).xRot += .05f * Mth.sin(age * .04f + i * 1.9f) - .5f * p[3]; chain.get(i).zRot += .06f * Mth.sin(age * .033f + i); }
            head.xRot += p[4] - p[3] * .6f; head.yRot += .06f * Mth.sin(age * .031f); head.zRot += .04f * Mth.sin(age * .023f);
            if (e.stage() == 4) { var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(); head.yRot -= Mth.clamp((float) (cam.x - e.home().getX()) * .012f, -.4f, .4f); }
            for (int i = 0; i < 2; i++) {
                float s = i == 0 ? 1 : -1;
                shoulder[i].xRot += i == 1 ? p[0] : p[6]; shoulder[i].zRot += s * p[1] + s * .03f * Mth.sin(age * .07f + i);
                arm[i].xRot += p[2]; arm[i].y += 1 + .8f * Mth.sin(age * .08f + i * 2);
                hand[i].y += 1.6f + 1.1f * Mth.sin(age * .09f + i * 2.4f); hand[i].xRot += .15f * Mth.sin(age * .06f + i);
            }
            halo.zRot = age * .008f; halo2.zRot = -age * .013f; halo2.zScale = halo2.xScale = halo2.yScale = 1 + .04f * Mth.sin(age * .05f);
            heart.xRot = age * .05f; heart.yRot = age * .07f; heart.xScale = heart.yScale = heart.zScale = 1 + .16f * (float) Math.pow(Math.max(0, Mth.sin(age * (e.phase() == FbDivinity.Act.ABISMO ? .5f : e.phase() == FbDivinity.Act.DILUVIO ? .28f : .14f))), 4);
            for (int i = 0; i < skirt.size(); i++) { var s = skirt.get(i); s.xRot += .07f * Mth.sin(age * .08f + i * 1.3f) + (act == FbDivinity.Act.CAIDA ? .35f : .06f * p[3]); }
            var g = grown.computeIfAbsent(e.getId(), k -> new float[4]);
            for (int i = 0; i < 4; i++) {
                boolean on = e.stage() > 2 || act == FbDivinity.Act.QUEDA || act == FbDivinity.Act.RASGO || (e.wings() & 1 << i) != 0;
                g[i] += ((on ? 1 : 0) - g[i]) * (1 - (float) Math.pow(on ? .9 : .7, dt));
                wing[i].visible = g[i] > .02f;
                wing[i].xScale = wing[i].yScale = wing[i].zScale = Math.max(.01f, g[i]);
                float side = i < 2 ? -1 : 1, up = i % 2 == 0 ? 1 : -1;
                wing[i].yRot += side * (.18f * Mth.sin(age * .07f + i * .6f)); wing[i].zRot += side * up * -.06f * Mth.sin(age * .07f + i * .6f + 1);
            }
        }
        @Override public void renderToBuffer(PoseStack pose, VertexConsumer b, int light, int overlay, int color) { root.render(pose, b, light, overlay, color); }
    }

    static final class Renderer extends LivingEntityRenderer<FbDivinity, Model> {
        Renderer(EntityRendererProvider.Context c) {
            super(c, new Model(c.bakeLayer(LAYER)), 2.6f);
            addLayer(new RenderLayer<>(this) {
                @Override public void render(PoseStack pose, MultiBufferSource buf, int light, FbDivinity e, float limb, float amount, float partial, float age, float yaw, float pitch) {
                    float k = e.phase() == FbDivinity.Act.CAIDA ? .35f : e.phase() == FbDivinity.Act.DESPERTAR ? FbDraw.ease((e.tickCount - FbDivinity.INTRO - 120) / 80f) : .8f + .2f * Mth.sin(age * .1f);
                    int v = (int) (255 * k);
                    getParentModel().renderToBuffer(pose, buf.getBuffer(RenderType.eyes(GLOW)), 15728640, OverlayTexture.NO_OVERLAY, e.phase() == FbDivinity.Act.ABISMO || e.stage() == 4 && e.getHealth() < e.getMaxHealth() * .35f ? 0xFF000000 | v << 16 | (int) (v * .34f) << 8 | (int) (v * .42f) : 0xFF000000 | v << 16 | v << 8 | v);
                }
            });
        }
        /** Na ultima fase o corpo fica longe, do tamanho de uma montanha; no palco so entram a mao ou o coracao. */
        private boolean huge;
        @Override public void render(FbDivinity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
            if (e.stageOnly()) return;
            if (e.stage() < 4) { super.render(e, yaw, partial, pose, buf, light); return; }
            var at = e.getPosition(partial); var h = Vec3.atBottomCenterOf(e.home());
            float age = e.tickCount + partial, fade = e.phase() == FbDivinity.Act.FIM ? FbDraw.ease((FbClient.clock() + partial - e.since()) / 210f) : 0;
            pose.pushPose();
            pose.translate(h.x - at.x, h.y - 66 - 40 * fade - at.y + .8 * Mth.sin(age * .03f), h.z - 84 - at.z);
            huge = true; try { super.render(e, yaw, partial, pose, buf, light); } finally { huge = false; }
            pose.popPose();
            var move = e.doing(); boolean hand = e.form() == 2 || e.form() == 1 && (move == FbDivinity.Move.PALMA || move == FbDivinity.Move.VARRER);
            if (hand) {
                pose.pushPose(); pose.translate(0, 2.6, 0); if (move == FbDivinity.Move.VARRER) pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90)); pose.translate(0, 0, 9); pose.scale(-24, -24, 24);
                getModel().palm(pose, buf.getBuffer(RenderType.entityTranslucent(BODY)), e.hurtTime > 0 ? 0xFFFF9A9A : -1);
                getModel().palm(pose, buf.getBuffer(RenderType.eyes(GLOW)), -1);
                pose.popPose();
            }
            if (e.form() == 3) {
                float beat = 1 + .5f * fade;
                pose.pushPose(); pose.translate(0, 1.9, 0); pose.scale(-14 * beat, -14 * beat, 14 * beat);
                getModel().core(pose, buf.getBuffer(RenderType.entityTranslucent(BODY)), e.hurtTime > 0 ? 0xFFFFC0C0 : -1, age * (1 + fade * 3));
                getModel().core(pose, buf.getBuffer(RenderType.eyes(GLOW)), -1, age * (1 + fade * 3));
                pose.popPose();
            }
        }
        @Override protected void setupRotations(FbDivinity e, PoseStack pose, float bob, float yaw, float partial, float scale) { super.setupRotations(e, pose, bob, huge ? 0 : yaw, partial, scale); }
        @Override public ResourceLocation getTextureLocation(FbDivinity e) { return BODY; }
        @Override protected void scale(FbDivinity e, PoseStack pose, float partial) { float s = huge ? 21 : 3.3f; pose.scale(s, s, s); }
        @Override protected boolean shouldShowName(FbDivinity e) { return false; }
        @Override protected int getBlockLightLevel(FbDivinity e, net.minecraft.core.BlockPos pos) { return 13; }
        @Override protected float getFlipDegrees(FbDivinity e) { return 0; }
    }

    static void register(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(FbEntities.DIVINITY.get(), Renderer::new); e.registerEntityRenderer(FbEntities.SEAL.get(), FbSealView::new); }
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) { e.registerLayerDefinition(LAYER, FbDivine::mesh); }

    // ---- Sinais ----------------------------------------------------------------------------------------------------

    private record Sign(Vec3 at, float r, long born, int delay, int kind, int hold) {}
    private static final List<Sign> SIGNS = new ArrayList<>();
    private record Lane(Vec3 at, float angle, float length, float wide, long born, int delay, int kind) {}
    /** Pedaco de chao arrancado por um golpe. So desenho. */
    private static final class Chunk { Vec3 at, old, v; final float spin, turn; final net.minecraft.world.level.block.state.BlockState what; int age; final int life; final float size; Chunk(Vec3 at, Vec3 v, net.minecraft.world.level.block.state.BlockState what, java.util.Random r) { this.at = old = at; this.v = v; this.what = what; spin = r.nextFloat() * 24 - 12; turn = r.nextFloat() * 360; life = 26 + r.nextInt(22); size = .45f + r.nextFloat() * .5f; } }
    private static final List<Chunk> CHUNKS = new ArrayList<>();
    private static final List<Lane> LANES = new ArrayList<>();
    private static final List<Object[]> WAVES = new ArrayList<>();
    private static Vec3 water;
    private static long waterAt;
    private static String line = "";
    private static int lineAge;
    private static int dawn = -1;
    private static List<String> names = List.of();

    static void init() {
        FbNet.onClient("presagio", t -> { SIGNS.add(new Sign(new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")), t.getFloat("r"), FbClient.clock(), t.getInt("t"), t.getInt("k"), t.getInt("d"))); });
        FbNet.onClient("presagio_onda", t -> WAVES.add(new Object[]{new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")), FbClient.clock(), t.contains("v") ? t.getFloat("v") : .62f}));
        FbNet.onClient("presagio_agua", t -> { water = new Vec3(t.getInt("x") + .5, t.getInt("y"), t.getInt("z") + .5); waterAt = FbClient.clock(); });
        FbNet.onClient("presagio_fim", t -> { SIGNS.clear(); WAVES.clear(); LANES.clear(); water = null; });
        FbNet.onClient("presagio_linha", t -> LANES.add(new Lane(new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")), t.getFloat("a"), t.getFloat("l"), t.getFloat("w"), FbClient.clock(), t.getInt("t"), t.getInt("k"))));
        FbNet.onClient("div_blocos", t -> fling(new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")), t.getFloat("r"), t.getFloat("p")));
        FbFilm.init(); FbDivineHud.init(); FbKingsClient.init();
        if (FbZenith.ON) FbDelugeClient.init(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
        FbNet.onClient("divindade_fala", t -> { line = t.getString("t"); lineAge = 0; });
        FbNet.onClient("nova_era", t -> {
            var l = t.getList("n", 8); names = l.stream().map(net.minecraft.nbt.Tag::getAsString).toList();
            var me = Minecraft.getInstance().player;
            if (me != null && names.contains(me.getGameProfile().getName())) { dawn = 0; Minecraft.getInstance().setScreen(null); }
            else FbClient.era(String.join(", ", names));
        });
    }

    /** Na batalha final nenhuma faixa cobre a Divindade; as estrelas esperam o fim. */
    static boolean near() {
        for (var e : Minecraft.getInstance().level.entitiesForRendering()) if (e instanceof FbDivinity || FbZenith.goddess(e)) return true;
        return false;
    }
    /** Fala dela na tela, letra por letra. */
    static void line(String s) { line = s; lineAge = 0; }
    static boolean scene() { return FbFilm.on() || dawn >= 0 || FbKingsClient.on(); }

    private static final java.util.Random DICE = new java.util.Random();
    /** Copia blocos do chao de verdade e joga para cima. */
    private static void fling(Vec3 at, float r, float power) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        int n = Math.min((int) ((6 + r * 3.2f) * FbGraphics.of(FbGraphics.Opt.PEDACOS, 0, .35f, 1)), 260 - CHUNKS.size());
        for (int i = 0; i < n; i++) {
            double a = DICE.nextDouble() * Math.PI * 2, d = Math.sqrt(DICE.nextDouble()) * r, x = at.x + Math.cos(a) * d, z = at.z + Math.sin(a) * d;
            var pos = net.minecraft.core.BlockPos.containing(x, at.y + .5, z);
            var s = level.getBlockState(pos);
            for (int y = 0; y < 3 && s.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL; y++) { pos = pos.below(); s = level.getBlockState(pos); }
            if (s.isAir() || s.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL) continue;
            double up = power * (.22 + .3 * DICE.nextDouble()) * (1.2 - .5 * d / Math.max(1, r)), out = .05 + .12 * DICE.nextDouble() * power;
            CHUNKS.add(new Chunk(new Vec3(x, pos.getY() + 1.1, z), new Vec3(Math.cos(a) * out, up, Math.sin(a) * out), s, DICE));
        }
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { SIGNS.clear(); WAVES.clear(); LANES.clear(); CHUNKS.clear(); water = null; line = ""; dawn = -1; }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        long now = FbClient.clock();
        SIGNS.removeIf(s -> now - s.born > s.delay + s.hold + 6 || s.born > now + 5);
        WAVES.removeIf(w -> now - (Long) w[1] > 46 / (Float) w[2]);
        LANES.removeIf(l -> now - l.born > l.delay + 12 || l.born > now + 5);
        if (water != null && now - waterAt > 260) water = null;
        if (!line.isEmpty() && ++lineAge > 110) line = "";
        float fall = mc.level.dimension() == net.minecraft.world.level.Level.END && mc.player.getX() < 0 ? .022f : .055f;
        CHUNKS.removeIf(c -> ++c.age > c.life);
        for (var c : CHUNKS) { c.old = c.at; c.at = c.at.add(c.v); c.v = c.v.add(0, -fall, 0); }
        if (dawn >= 0) { dawn++; if (dawn == 1) FbDraw.sound(SoundEvents.TOTEM_USE, .5f, .8f); if (dawn == 70) FbDraw.sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .6f, 1); if (dawn > 420) dawn = -1; }
    }

    /** O angulo final com menos pilares entre a camera e ela no trecho em que ela aparece. */
    static float clearest(Vec3 stage) {
        var mc = Minecraft.getInstance();
        float best = -1.2f; int least = Integer.MAX_VALUE;
        for (int i = 0; i < 25; i++) {
            // Ela desperta virada para o norte: a camera fica na frente dela.
            float end = (float) -Math.PI / 2 + (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * .075f; int hits = 0;
            for (int j = 0; j < 14; j++) {
                float k = .55f + j * .45f / 13, a = end + Mth.lerp(k, -.75f, 0), r = Mth.lerp(k, 46, 23);
                var at = stage.add(Math.cos(a) * r, Mth.lerp(k, 6, 3.2f), Math.sin(a) * r);
                for (int side = -1; side <= 1; side++) {
                    // So interessa o que fica fora do nucleo, que ja caiu quando ela aparece.
                    var to = stage.add(-Math.sin(a) * side * 6, 6, Math.cos(a) * side * 6);
                    var near = to.add(at.subtract(to).normalize().scale(13));
                    if (mc.level.clip(new net.minecraft.world.level.ClipContext(at, near, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) hits += side == 0 ? 3 : 1;
                }
            }
            if (hits < least) { least = hits; best = end; }
        }
        return best;
    }

    static SmpTalkClient.Shot shot(float partial) { return FbFilm.shot(partial); }
    /** Longe e baixo, a esfera enche o quadro; ela racha enquanto a camera chega. */
    static SmpTalkClient.Shot rise(Vec3 stage, float turn, float t) {
        float k = FbDraw.ease(t / 236), a = turn + Mth.lerp(k, -.75f, 0), r = Mth.lerp(k, 56, 33);
        var at = stage.add(Math.cos(a) * r, Mth.lerp(k, 6, 4.5f), Math.sin(a) * r);
        // A Ismare do Zenith nasce de pe na arena: no fim o quadro desce ate caber da coroa a barra do vestido.
        var to = stage.add(0, Mth.lerp(FbDraw.ease((t - 60) / 130), FbZenith.ON ? 14 : 20, FbZenith.ON ? 7 : 11), 0).subtract(at);
        float shake = t > 60 && t < 165 ? .5f : 0;
        return new SmpTalkClient.Shot(at, (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90 + shake * Mth.sin(t * 2.3f), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())) + shake * Mth.sin(t * 3.1f));
    }

    @SubscribeEvent(priority = EventPriority.HIGH) static void clean(RenderGuiLayerEvent.Pre event) { if (scene()) event.setCanceled(true); }

    @SubscribeEvent(priority = EventPriority.LOW) static void draw(RenderGuiEvent.Post event) {
        var g = event.getGuiGraphics();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        int w = g.guiWidth(), h = g.guiHeight();
        if (!line.isEmpty() && dawn < 0) {
            float t = lineAge + partial, a = Math.min(Math.min(1, t / 8), (110 - t) / 18);
            String s = line.substring(0, Math.min(line.length(), (int) (t * 1.6f) + 1));
            float sc = Math.min(1.5f, w * .82f / Math.max(1, FbDraw.width(line, FbDraw.SLANT)));
            FbDraw.text(g, s, FbDraw.SLANT, w / 2f - FbDraw.width(line, FbDraw.SLANT) * sc / 2, FbFilm.on() ? h * .905f : h - 74, sc, 0xDDF4FF, a, true);
        }
        if (dawn >= 0) dawn(g, w, h, dawn + partial);
    }

    /** Fim da historia: clarao, mar calmo, o sol nascendo e os nomes de quem estava la. */
    private static void dawn(GuiGraphics g, int w, int h, float t) {
        float in = FbDraw.ease(t / 12), out = 1 - FbDraw.ease((t - 380) / 38), sun = FbDraw.ease((t - 20) / 230);
        g.pose().pushPose(); g.pose().translate(0, 0, 700);
        float sea = h * .62f;
        int top = FbFx.mix(0x0B1530, 0x3E78B4, sun), low = FbFx.mix(0x2A2A50, 0xFFCF8A, sun), deep = FbFx.mix(0x06101F, 0x1B5A7E, sun);
        g.fillGradient(0, 0, w, (int) sea, SmpQuestHud.alpha(top, in * out), SmpQuestHud.alpha(low, in * out));
        float sy = sea + 16 - sun * h * .26f;
        FbDraw.glow(g, w / 2f, sy, h * .55f, 0xFFD890, .7f * in * out);
        FbDraw.disc(g, w / 2f, sy, h * .085f, SmpQuestHud.alpha(0xFFF6D8, in * out));
        g.fillGradient(0, (int) sea, w, h, SmpQuestHud.alpha(FbFx.mix(low, deep, .45f), in * out), SmpQuestHud.alpha(deep, in * out));
        for (int i = 0; i < 26; i++) { float y = sea + 2 + i * i * .17f + i, ww = (6 + i * 3.4f) * (.75f + .25f * Mth.sin(t * .07f + i * 1.9f)); if (y < h) FbDraw.rect(g, w / 2f - ww + 4 * Mth.sin(t * .04f + i), y, w / 2f + ww, y + 1 + i * .05f, SmpQuestHud.alpha(0xFFE2A8, .5f * in * out * (1 - i / 30f))); }
        if (t < 40) g.fill(0, 0, w, h, SmpQuestHud.alpha(0xFFFFFF, 1 - FbDraw.ease(t / 40)));
        FbDraw.center(g, "A Nova Era", FbDraw.PIRATE, w / 2f, h * .13f, 3.6f, 0xFFF4DC, FbDraw.ease((t - 80) / 30) * out, true);
        FbDraw.center(g, "O silêncio acabou. O mar ficou.", FbDraw.SLANT, w / 2f, h * .13f + 44, 1.1f, 0xFFF4DC, FbDraw.ease((t - 120) / 30) * out, true);
        for (int i = 0; i < names.size() && i < 12; i++) FbDraw.center(g, names.get(i), FbDraw.BOOK, w / 2f + (names.size() > 6 ? (i % 2 == 0 ? -70 : 70) : 0), h * .74f + (names.size() > 6 ? i / 2 : i) * 12, 1.1f, 0xFFF0D0, FbDraw.ease((t - 170 - i * 9) / 20) * out, true);
        g.pose().popPose();
    }

    // ---- No mundo ------------------------------------------------------------------------------------------------------

    @SubscribeEvent static void world(RenderLevelStageEvent event) {
        if (!FbInk.now(event, RenderLevelStageEvent.Stage.AFTER_PARTICLES)) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        FbDivinity boss = null;
        for (var e : mc.level.entitiesForRendering()) if (e instanceof FbDivinity d) { boss = d; break; }
        boolean space = boss != null && boss.stage() == 4, idle = SIGNS.isEmpty() && WAVES.isEmpty() && LANES.isEmpty() && water == null;
        if (idle && !space && !FbFilm.now().equals("rasgo") && (boss == null || boss.doing() != FbDivinity.Move.OLHAR && !boss.shielded())) return;
        var eye = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false), now = FbClient.clock() + partial;
        FbInk.on(event);
        if (space) heaven(eye, Vec3.atBottomCenterOf(boss.home()), now);
        if (FbFilm.now().equals("rasgo")) tear(eye, FbFilm.time() + partial);
        if (water != null) water(eye, now - waterAt);
        for (var w : WAVES) wave(((Vec3) w[0]).subtract(eye), 2 + (Float) w[2] * (now - (Long) w[1]));
        for (int tex = 0; tex < 5; tex++) {
            var b = begin("presagio_" + tex);
            for (var s : SIGNS) {
                if (s.kind == 4 || tex(s.kind) != tex) continue;
                float t = now - s.born, k = Mth.clamp(t / s.delay, 0, 1), a = t > s.delay + s.hold ? 1 - (t - s.delay - s.hold) / 6 : .45f + .55f * k, r = s.r;
                int c = switch (s.kind) { case 0 -> FbFx.mix(0x6FD0F0, 0xFFFFFF, k * k); case 2 -> FbFx.mix(0x2E8FD8, 0xBFF4FF, k); case 6 -> FbFx.mix(0xFFE08A, 0xFFB42A, k); case 7 -> FbFx.mix(0x7A35C8, 0xD07BFF, .5f + .5f * Mth.sin(t * .2f)); case 8 -> FbFx.mix(0x4FC3FF, 0xE4FBFF, k); case 9 -> FbFx.mix(0xFFD890, 0xFF7A3A, k); default -> FbFx.mix(0xF2C75C, 0xFF3A2A, k); };
                flat(b, s.at.subtract(eye).add(0, .07, 0), r, t * (tex == 0 ? .03f : tex == 3 ? -.12f : -.02f), SmpQuestHud.alpha(c, a));
                if (s.kind != 7) flat(b, s.at.subtract(eye).add(0, .1, 0), r * k, -t * .04f, SmpQuestHud.alpha(c, a * .7f));
            }
            end(b);
        }
        for (var s : SIGNS) if (s.kind == 4) vortex(s.at.subtract(eye), now - s.born, s.r);
        if (!LANES.isEmpty()) {
            var b = begin("onda");
            for (var l : LANES) lane(b, l, l.at.subtract(eye), now - l.born);
            end(b);
        }
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        var b = begin("raio");
        // Jorro: coluna que sobe do chao e desaba.
        for (var s : SIGNS) if (s.kind == 2) { float t = now - s.born - s.delay + 2; if (t > 0 && t < 9) { var c = s.at.subtract(eye); float k = Mth.sin(t / 9 * Mth.PI); column(b, c, eye, 1.25f * (.6f + .4f * k), 9 * k, SmpQuestHud.alpha(0x8FE0FF, .9f * k)); column(b, c, eye, .55f, 11 * k, SmpQuestHud.alpha(0xFFFFFF, .8f * k)); } }
        for (var s : SIGNS) if (s.kind == 0) { float t = now - s.born - s.delay + 5; if (t > 0 && t < 11) { var c = s.at.subtract(eye); float a = 1 - Math.abs(t - 5) / 6; column(b, c, eye, .75f * a + .1f, 34, SmpQuestHud.alpha(0xBFEFFF, a)); } }
        if (water != null) for (int i = 0; i < 4; i++) { float t = now - waterAt; column(b, water.add(POSTS[i][0], 1, POSTS[i][1]).subtract(eye), eye, 1.1f, 40, SmpQuestHud.alpha(TINT[i], .75f * FbDraw.ease(t / 20) * (1 - FbDraw.ease((t - 220) / 30)))); }
        if (boss != null && boss.doing() == FbDivinity.Move.OLHAR && boss.stage() < 4) gaze(b, boss, eye, now, partial);
        for (var s : SIGNS) {
            float t = now - s.born; var c = s.at.subtract(eye);
            if (s.kind == 6 || s.kind == 8) column(b, c, eye, .5f, 16, SmpQuestHud.alpha(s.kind == 6 ? 0xFFC850 : 0x6FD8FF, .75f * Mth.clamp(t / 8, 0, 1) * Mth.clamp((s.delay - t) / 4 + 1, 0, 1)));
            if (s.kind == 9 && t > s.delay - 9 && t < s.delay + 4) { float k = (s.delay - t) / 9; streak(b, c.add(k * -14, Math.max(0, k) * 34, k * -10), c.add((k + .7f) * -14, (k + .7f) * 34, (k + .7f) * -10), .9f, SmpQuestHud.alpha(0xFFE0A0, 1)); }
            if (s.kind == 5 && t > s.delay && t < s.delay + 6) column(b, c, eye, s.r * .5f, 20, SmpQuestHud.alpha(0xFFE8C0, .8f * (1 - (t - s.delay) / 6)));
        }
        if (space) for (var l : LANES) if (l.kind == 2) {
            float t = now - l.born - l.delay; if (t < -3 || t > 9) continue;
            var from = Vec3.atBottomCenterOf(boss.home()).add(0, 34, -72).subtract(eye); var c = l.at.subtract(eye); float a = 1 - Math.abs(t - 2) / 8, k = Mth.clamp((t + 3) / 5, 0, 1);
            var to = c.add(Math.cos(l.angle) * l.length * k, .3, Math.sin(l.angle) * l.length * k);
            streak(b, from, to, 1.6f, SmpQuestHud.alpha(0xBFF0FF, a)); streak(b, c.add(0, .4, 0), to, 2.4f, SmpQuestHud.alpha(0x8FE0FF, a));
        }
        if (boss != null && boss.shielded() && boss.stage() < 4) bubble(b, boss.getPosition(partial).add(0, 7.5, 0).subtract(eye), 10, now);
        end(b);
        FbInk.off();
    }

    private static int tex(int kind) { return switch (kind) { case 0, 2 -> 0; case 6 -> 2; case 7 -> 3; case 8 -> 4; default -> 1; }; }

    /** Facho entre dois pontos, de frente para quem olha. */
    static void streak(BufferBuilder b, Vec3 from, Vec3 to, float w, int color) {
        var way = to.subtract(from); var side = way.cross(from.add(to).scale(.5)).normalize().scale(w);
        put(b, from.x - side.x, from.y - side.y, from.z - side.z, 0, 0, color); put(b, from.x + side.x, from.y + side.y, from.z + side.z, 0, 1, color);
        put(b, to.x + side.x, to.y + side.y, to.z + side.z, 2, 1, color); put(b, to.x - side.x, to.y - side.y, to.z - side.z, 2, 0, color);
    }

    /** Casca de luz do escudo. */
    private static void bubble(BufferBuilder b, Vec3 c, float r, float now) {
        int n = 20, m = 8;
        for (int j = 0; j < m; j++) for (int i = 0; i < n; i++) {
            double p0 = -Math.PI / 2 + j * Math.PI / m, p1 = p0 + Math.PI / m, a0 = i * 2 * Math.PI / n + now * .01, a1 = a0 + 2 * Math.PI / n;
            float glow = .16f + .14f * Mth.sin(now * .15f + i * .9f + j * 1.7f); int col = SmpQuestHud.alpha(0x7FD8FF, glow);
            put(b, c.x + Math.cos(p0) * Math.cos(a0) * r, c.y + Math.sin(p0) * r, c.z + Math.cos(p0) * Math.sin(a0) * r, 0, .25f, col); put(b, c.x + Math.cos(p0) * Math.cos(a1) * r, c.y + Math.sin(p0) * r, c.z + Math.cos(p0) * Math.sin(a1) * r, 1, .25f, col);
            put(b, c.x + Math.cos(p1) * Math.cos(a1) * r, c.y + Math.sin(p1) * r, c.z + Math.cos(p1) * Math.sin(a1) * r, 1, .75f, col); put(b, c.x + Math.cos(p1) * Math.cos(a0) * r, c.y + Math.sin(p1) * r, c.z + Math.cos(p1) * Math.sin(a0) * r, 0, .75f, col);
        }
    }

    /** O ceu rasgado, no fim da segunda fase. */
    private static void tear(Vec3 eye, float t) {
        float a = FbDraw.ease((t - 52) / 24); if (a <= .01f) return;
        var c = FbFilm.stage().add(0, 44, 0).subtract(eye);
        var b = begin("presagio_3");
        for (int i = 0; i < 4; i++) flat(b, c.add(0, i * 3, 0), (38 - i * 7) * a, t * (.05f + .03f * i), SmpQuestHud.alpha(i % 2 == 0 ? 0x7A2AE0 : 0xE09AFF, a * .95f));
        end(b);
    }

    /** O espaco em volta do rochedo: casca de estrelas e, la embaixo, o mundo afogado. */
    private static void heaven(Vec3 eye, Vec3 home, float now) {
        RenderSystem.disableBlend();
        var b = begin("espaco");
        int n = 24, m = 12; double r = 190; float spin = now * .00004f;
        for (int j = 0; j < m; j++) for (int i = 0; i < n; i++) {
            double p0 = -Math.PI / 2 + j * Math.PI / m, p1 = p0 + Math.PI / m, a0 = i * 2 * Math.PI / n, a1 = a0 + 2 * Math.PI / n;
            float u0 = i / (float) n * 2 + spin, u1 = (i + 1) / (float) n * 2 + spin, v0 = 1 - j / (float) m, v1 = 1 - (j + 1) / (float) m;
            put(b, Math.cos(p0) * Math.cos(a0) * r, Math.sin(p0) * r, Math.cos(p0) * Math.sin(a0) * r, u0, v0, -1); put(b, Math.cos(p0) * Math.cos(a1) * r, Math.sin(p0) * r, Math.cos(p0) * Math.sin(a1) * r, u1, v0, -1);
            put(b, Math.cos(p1) * Math.cos(a1) * r, Math.sin(p1) * r, Math.cos(p1) * Math.sin(a1) * r, u1, v1, -1); put(b, Math.cos(p1) * Math.cos(a0) * r, Math.sin(p1) * r, Math.cos(p1) * Math.sin(a0) * r, u0, v1, -1);
        }
        end(b);
        RenderSystem.enableBlend();
        // Longe demais para a distancia de visao: o mundo entra menor e mais perto, na mesma direcao.
        var way = home.add(70, -150, 40).subtract(eye).normalize().scale(170);
        var right = way.cross(new Vec3(0, 1, 0)).normalize().scale(74); var up = right.cross(way).normalize().scale(74);
        b = begin("planeta");
        put(b, way.x - right.x - up.x, way.y - right.y - up.y, way.z - right.z - up.z, 0, 1, -1); put(b, way.x + right.x - up.x, way.y + right.y - up.y, way.z + right.z - up.z, 1, 1, -1);
        put(b, way.x + right.x + up.x, way.y + right.y + up.y, way.z + right.z + up.z, 1, 0, -1); put(b, way.x - right.x + up.x, way.y - right.y + up.y, way.z - right.z + up.z, 0, 0, -1);
        end(b);
    }

    /** O redemoinho: aneis de espuma que afundam girando, cada vez mais rapidos. */
    private static void vortex(Vec3 c, float t, float r) {
        float a = Mth.clamp(t / 20, 0, 1) * Mth.clamp((136 - t) / 6, 0, 1);
        if (a <= 0) return;
        var b = begin("onda");
        int n = 56;
        for (int layer = 0; layer < 7; layer++) {
            float cycle = (layer / 7f + t * .011f) % 1, rr = Mth.lerp(cycle, 40, 1.5f), next = Math.max(.6f, rr - 4.6f), fade = a * Mth.sin(cycle * Mth.PI), spin = t * (.05f + .0008f * t) + layer * 1.7f;
            int col = SmpQuestHud.alpha(FbFx.mix(0x6FC8EC, 0xFFFFFF, cycle), fade * .85f), in = SmpQuestHud.alpha(0x1D5F96, fade * .5f);
            for (int i = 0; i < n; i++) {
                double a0 = spin + i * 2 * Math.PI / n, a1 = spin + (i + 1) * 2 * Math.PI / n;
                float u0 = i / 5f, u1 = (i + 1) / 5f; double y = c.y + .12 + layer * .012;
                put(b, c.x + Math.cos(a0) * rr, y, c.z + Math.sin(a0) * rr, u0, 0, col); put(b, c.x + Math.cos(a1) * rr, y, c.z + Math.sin(a1) * rr, u1, 0, col);
                put(b, c.x + Math.cos(a1 + .35) * next, y, c.z + Math.sin(a1 + .35) * next, u1, 1, in); put(b, c.x + Math.cos(a0 + .35) * next, y, c.z + Math.sin(a0 + .35) * next, u0, 1, in);
            }
        }
        end(b);
        // A borda de onde o estouro alcanca.
        float k = Mth.clamp(t / 130, 0, 1);
        var e = begin("presagio_1");
        flat(e, c.add(0, .2, 0), r, t * .02f, SmpQuestHud.alpha(FbFx.mix(0xF2C75C, 0xFF3A2A, k), a * (.4f + .6f * k)));
        end(e);
    }

    /** A linha da investida: enche do pe dela ate a ponta. */
    private static void lane(BufferBuilder b, Lane l, Vec3 c, float t) {
        float k = Mth.clamp(t / l.delay, 0, 1), a = t > l.delay ? 1 - (t - l.delay) / 12 : .5f + .5f * k;
        double dx = Math.cos(l.angle), dz = Math.sin(l.angle), w = l.wide;
        for (int pass = 0; pass < 2; pass++) {
            double len = pass == 0 ? l.length : l.length * k, y = c.y + .1 + pass * .03;
            int soft = l.kind == 1 ? 0xB98CFF : l.kind == 2 ? 0x7FD0FF : 0xF2C75C, hot = l.kind == 1 ? 0xD8B0FF : l.kind == 2 ? 0xE0F8FF : 0xFF3326;
            int near = SmpQuestHud.alpha(pass == 0 ? soft : FbFx.mix(soft, hot, k), a * (pass == 0 ? .35f : .8f)), far = SmpQuestHud.alpha(pass == 0 ? soft : hot, a * (pass == 0 ? .1f : .5f));
            float run = -t * .05f;
            put(b, c.x - dz * w, y, c.z + dx * w, run, 0, near); put(b, c.x + dz * w, y, c.z - dx * w, run, 1, near);
            put(b, c.x + dx * len + dz * w, y, c.z + dz * len - dx * w, run + 5, 1, far); put(b, c.x + dx * len - dz * w, y, c.z + dz * len + dx * w, run + 5, 0, far);
        }
    }

    // ---- Cascos que caem, com blocos de verdade ---------------------------------------------------------------------------

    /** Metade de um navio partido: x, y, z e o bloco. A quilha aponta para baixo. */
    private static final List<Object[]> WRECK = new ArrayList<>();
    static {
        var plank = net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS.defaultBlockState(); var log = net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(); var moss = net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE.defaultBlockState(); var wool = net.minecraft.world.level.block.Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
        for (int z = -4; z <= 4; z++) {
            int half = z > 2 ? 4 - z : 2;
            for (int y = 0; y < 4; y++) for (int x = -half; x <= half; x++) {
                boolean side = Math.abs(x) == half || y == 0 && Math.abs(x) <= Math.max(0, half - 1), hole = (x * 7 + y * 13 + z * 5 & 15) < 3;
                if (!side || hole || y == 0 && Math.abs(x) == half && half > 0) continue;
                WRECK.add(new Object[]{x, y, z, (x + y * 3 + z * 7 & 7) == 0 ? moss : plank});
            }
            if (z % 3 == 0) for (int y = 0; y < 5; y++) WRECK.add(new Object[]{half, y, z, log});
        }
        for (int y = 1; y < 9; y++) WRECK.add(new Object[]{0, y, -1, log});
        for (int x = -2; x <= 2; x++) for (int y = 5; y < 8; y++) if ((x + y & 3) != 0) WRECK.add(new Object[]{x, y, 0, wool});
    }

    @SubscribeEvent static void wrecks(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        boolean any = !CHUNKS.isEmpty();
        for (var s : SIGNS) any |= s.kind == 3;
        if (!any) return;
        var mc = Minecraft.getInstance();
        var eye = event.getCamera().getPosition();
        float now = FbClient.clock() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var pose = event.getPoseStack();
        var buf = mc.renderBuffers().bufferSource();
        float part = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (var c : CHUNKS) {
            var at = c.old.lerp(c.at, part).subtract(eye); float age = c.age + part, s = c.size * Math.min(1, (c.life - age) / 6);
            if (s <= .02f) continue;
            pose.pushPose(); pose.translate(at.x, at.y, at.z);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(c.turn + age * c.spin)); pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(age * c.spin * .8f)); pose.scale(s, s, s); pose.translate(-.5, -.5, -.5);
            mc.getBlockRenderer().renderSingleBlock(c.what, pose, buf, net.minecraft.client.renderer.LevelRenderer.getLightColor(mc.level, net.minecraft.core.BlockPos.containing(c.at.x, c.at.y + .5, c.at.z)), OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
            pose.popPose();
        }
        for (var s : SIGNS) {
            if (s.kind != 3) continue;
            float left = s.delay - (now - s.born);
            if (left < 0 || left > 34) continue;
            float k = left / 34;
            pose.pushPose();
            pose.translate(s.at.x - eye.x, s.at.y - eye.y + 60 * k * (.35f + .65f * k), s.at.z - eye.z);
            float seed = (float) (s.at.x * 12.3 + s.at.z * 7.7);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(seed * 40));
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-38 + left * 1.6f));
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(18 + left * .8f));
            pose.translate(-.5, -1, -.5);
            for (var w : WRECK) { pose.pushPose(); pose.translate((int) w[0], (int) w[1], (int) w[2]); mc.getBlockRenderer().renderSingleBlock((net.minecraft.world.level.block.state.BlockState) w[3], pose, buf, 15728880, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null); pose.popPose(); }
            pose.popPose();
        }
        buf.endBatch();
    }

    static BufferBuilder begin(String tex) { RenderSystem.setShaderTexture(0, FbDraw.art(tex)); return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); }
    static void end(BufferBuilder b) { var m = b.build(); if (m != null) BufferUploader.drawWithShader(m); }
    private static void put(BufferBuilder b, double x, double y, double z, float u, float v, int c) { b.addVertex((float) x, (float) y, (float) z).setUv(u, v).setColor(c); }

    private static void flat(BufferBuilder b, Vec3 c, float r, float turn, int color) {
        for (int i = 0; i < 4; i++) { double a = turn + Math.PI / 4 + i * Math.PI / 2; put(b, c.x + Math.cos(a) * r * 1.4142, c.y, c.z + Math.sin(a) * r * 1.4142, i == 1 || i == 2 ? 0 : 1, i < 2 ? 1 : 0, color); }
    }

    /** Facho em pe, sempre de frente para quem olha. */
    private static void column(BufferBuilder b, Vec3 c, Vec3 eye, float w, float h, int color) {
        double l = Math.max(.01, Math.hypot(c.x, c.z)), px = -c.z / l * w, pz = c.x / l * w;
        put(b, c.x - px, c.y, c.z - pz, 0, 0, color); put(b, c.x + px, c.y, c.z + pz, 0, 1, color);
        put(b, c.x + px, c.y + h, c.z + pz, 2, 1, color & 0xFFFFFF | 2 << 24); put(b, c.x - px, c.y + h, c.z - pz, 2, 0, color & 0xFFFFFF | 2 << 24);
    }

    private static void wave(Vec3 c, float r) {
        float a = Mth.clamp((46 - r) / 9, 0, 1) * Mth.clamp((r - 1) / 4, 0, 1);
        var b = begin("onda");
        int n = 72;
        for (int layer = 0; layer < 2; layer++) {
            float rr = r - layer * .7f, high = layer == 0 ? 1.7f : 1.15f, lean = .5f;
            for (int i = 0; i < n; i++) {
                double a0 = i * 2 * Math.PI / n, a1 = (i + 1) * 2 * Math.PI / n;
                float u0 = i / 9f + layer * .4f, u1 = (i + 1) / 9f + layer * .4f;
                int col = SmpQuestHud.alpha(0xFFFFFF, a * (layer == 0 ? 1 : .6f));
                put(b, c.x + Math.cos(a0) * (rr + lean), c.y + high, c.z + Math.sin(a0) * (rr + lean), u0, 0, col); put(b, c.x + Math.cos(a1) * (rr + lean), c.y + high, c.z + Math.sin(a1) * (rr + lean), u1, 0, col);
                put(b, c.x + Math.cos(a1) * rr, c.y, c.z + Math.sin(a1) * rr, u1, 1, col); put(b, c.x + Math.cos(a0) * rr, c.y, c.z + Math.sin(a0) * rr, u0, 1, col);
            }
        }
        end(b);
    }

    private static void water(Vec3 eye, float t) {
        float up = FbDraw.ease((t - 30) / 70) * (1 - FbDraw.ease((t - 225) / 32));
        if (up <= .01f) return;
        var c = water.subtract(eye);
        double y = c.y - .1 + 1.45 * up + .05 * Mth.sin(t * .1f);
        for (int layer = 0; layer < 2; layer++) {
            var b = begin("agua");
            int n = 48; float s = layer == 0 ? .14f : .09f, dx = t * (layer == 0 ? .006f : -.004f);
            int col = SmpQuestHud.alpha(layer == 0 ? 0xFFFFFF : 0xBFE8FF, (layer == 0 ? .82f : .5f) * up), edge = col & 0xFFFFFF | 4 << 24;
            double yy = y + layer * .04;
            for (int i = 0; i < n; i++) {
                double a0 = i * 2 * Math.PI / n, a1 = (i + 1) * 2 * Math.PI / n;
                double[][] q = {{0, 0}, {Math.cos(a0) * 40, Math.sin(a0) * 40}, {Math.cos(a1) * 40, Math.sin(a1) * 40}, {0, 0}};
                for (var p : q) put(b, c.x + p[0], yy, c.z + p[1], (float) p[0] * s + dx, (float) p[1] * s + dx, col);
                double[][] o = {{Math.cos(a0) * 40, Math.sin(a0) * 40}, {Math.cos(a0) * 48, Math.sin(a0) * 48}, {Math.cos(a1) * 48, Math.sin(a1) * 48}, {Math.cos(a1) * 40, Math.sin(a1) * 40}};
                for (int j = 0; j < 4; j++) put(b, c.x + o[j][0], yy, c.z + o[j][1], (float) o[j][0] * s + dx, (float) o[j][1] * s + dx, j == 0 || j == 3 ? col : edge);
            }
            end(b);
        }
    }

    /** Dois raios opostos: facho do coracao ate a borda, cortina baixa e risco no chao. */
    private static void gaze(BufferBuilder b, FbDivinity e, Vec3 eye, float now, float partial) {
        float t = now - e.since(), a = FbDraw.ease((t - 6) / 24) * (1 - FbDraw.ease((t - 184) / 8));
        if (a <= .01f) return;
        boolean live = t >= 30;
        var c = e.getPosition(partial).subtract(eye);
        double ang = Math.toRadians(Mth.rotLerp(partial, e.yRotO, e.getYRot()) + 90), floor = c.y - 2.4;
        for (int s = 0; s < 2; s++) {
            double dx = Math.cos(ang + s * Math.PI), dz = Math.sin(ang + s * Math.PI), r = 46, w = live ? 1.5 : .35;
            int col = SmpQuestHud.alpha(live ? 0x9FEFFF : 0x4FA8D0, a * (live ? 1 : .5f)), far = col & 0xFFFFFF | 40 << 24;
            float run = -now * .12f;
            // No chao.
            put(b, c.x - dz * w, floor + .1, c.z + dx * w, run, 0, col); put(b, c.x + dz * w, floor + .1, c.z - dx * w, run, 1, col); put(b, c.x + dx * r + dz * w, floor + .1, c.z + dz * r - dx * w, run + 7, 1, far); put(b, c.x + dx * r - dz * w, floor + .1, c.z + dz * r + dx * w, run + 7, 0, far);
            if (!live) continue;
            // Cortina ate a altura do peito.
            put(b, c.x, floor, c.z, run, .5f, col); put(b, c.x, floor + 4.5, c.z, run, .98f, col); put(b, c.x + dx * r, floor + 4.5, c.z + dz * r, run + 7, .98f, far); put(b, c.x + dx * r, floor, c.z + dz * r, run + 7, .5f, far);
            // Do coracao.
            put(b, c.x, c.y + 9.3, c.z, run, 0, col); put(b, c.x, c.y + 7.9, c.z, run, 1, col); put(b, c.x + dx * r, floor + .2, c.z + dz * r, run + 7, 1, far); put(b, c.x + dx * r, floor + 1.6, c.z + dz * r, run + 7, 0, far);
        }
    }
}
