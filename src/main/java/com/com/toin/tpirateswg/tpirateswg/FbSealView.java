package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Selos, correntes, bolha e estrela: blocos de verdade girando, com a ligacao ate quem eles seguram. */
final class FbSealView extends EntityRenderer<FbSeal> {
    private static final ResourceLocation WATER = FbDraw.art("agua");
    private static final List<int[]> ROCK = new ArrayList<>();
    static { for (int x = -4; x <= 4; x++) for (int y = -4; y <= 4; y++) for (int z = -4; z <= 4; z++) { double d = Math.sqrt(x * x + y * y + z * z) + .6 * Math.sin(x * 1.7 + z) * Math.cos(y * 1.3); if (d < 4.3 && d > 3.1) ROCK.add(new int[]{x, y, z, (x * 7 + y * 13 + z * 5 & 7)}); } }

    FbSealView(EntityRendererProvider.Context c) { super(c); }
    @Override public ResourceLocation getTextureLocation(FbSeal e) { return WATER; }
    @Override public boolean shouldRender(FbSeal e, Frustum f, double x, double y, double z) { return true; }

    private static void cube(PoseStack pose, MultiBufferSource buf, BlockState s, float size, int light) {
        pose.pushPose(); pose.scale(size, size, size); pose.translate(-.5, -.5, -.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(s, pose, buf, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
        pose.popPose();
    }

    @Override public void render(FbSeal e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        float age = e.tickCount + partial, hurt = 1 - e.life();
        switch (e.kind()) {
            case ESCUDO, CORRENTE -> {
                boolean chain = e.kind() == FbSeal.Kind.CORRENTE;
                float s = e.dim() ? .55f : 1 + .06f * Mth.sin(age * .2f), jit = hurt * .12f * Mth.sin(age * 2.7f);
                pose.pushPose(); pose.translate(jit, 1.7 + .15 * Mth.sin(age * .08f), 0);
                pose.pushPose(); pose.mulPose(Axis.YP.rotationDegrees(age * (3 + 9 * hurt))); pose.mulPose(Axis.XP.rotationDegrees(45)); pose.mulPose(Axis.ZP.rotationDegrees(35.3f)); cube(pose, buf, (chain ? Blocks.CRYING_OBSIDIAN : Blocks.SEA_LANTERN).defaultBlockState(), 1.15f * s, 15728880); pose.popPose();
                pose.pushPose(); pose.mulPose(Axis.YP.rotationDegrees(-age * 4)); pose.mulPose(Axis.ZP.rotationDegrees(45)); cube(pose, buf, (e.dim() ? Blocks.TINTED_GLASS : chain ? Blocks.MAGENTA_STAINED_GLASS : Blocks.LIGHT_BLUE_STAINED_GLASS).defaultBlockState(), 2 * s, 15728880); pose.popPose();
                for (int i = 0; i < 4; i++) { pose.pushPose(); pose.mulPose(Axis.YP.rotationDegrees(age * 5 + i * 90)); pose.translate(1.9, .5 * Mth.sin(age * .12f + i), 0); pose.mulPose(Axis.XP.rotationDegrees(age * 7)); cube(pose, buf, (chain ? Blocks.OBSIDIAN : Blocks.PRISMARINE_BRICKS).defaultBlockState(), .36f, light); pose.popPose(); }
                pose.popPose();
                var boss = e.boss();
                Vec3 to = null;
                if (boss != null) to = boss.getPosition(partial).add(0, 7, 0);
                if (chain) for (var d : Minecraft.getInstance().level.entitiesForRendering()) if (d instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon && d.distanceToSqr(e) < 160 * 160) { to = d.getPosition(partial).add(0, 2, 0); break; }
                if (to != null && !e.dim()) link(e.getPosition(partial).add(0, 1.7, 0), to, pose, buf, chain, age);
            }
            case BOLHA -> {
                pose.pushPose(); pose.translate(0, 1.5, 0); pose.mulPose(Axis.YP.rotationDegrees(age * 2)); float w = 1 + .05f * Mth.sin(age * .3f) + .1f * hurt * Mth.sin(age * 1.9f); pose.scale(w, 2 - w, w);
                ball(pose, buf.getBuffer(RenderType.entityTranslucent(WATER)), 1.75f, SmpQuestHud.alpha(0xBFEFFF, .5f), age * .01f); pose.popPose();
            }
            case ESTRELA -> {
                pose.pushPose(); pose.translate(0, 6.5, 0); pose.mulPose(Axis.XP.rotationDegrees(age * 1.7f)); pose.mulPose(Axis.ZP.rotationDegrees(age)); pose.scale(1.55f, 1.55f, 1.55f);
                for (var r : ROCK) { pose.pushPose(); pose.translate(r[0], r[1], r[2]); cube(pose, buf, (r[3] < 2 + hurt * 5 ? Blocks.MAGMA_BLOCK : r[3] == 6 ? Blocks.SHROOMLIGHT : r[3] == 7 ? Blocks.CRYING_OBSIDIAN : Blocks.BLACKSTONE).defaultBlockState(), 1, 15728880); pose.popPose(); }
                pose.popPose();
            }
        }
    }

    /** Elos ate o dragao, ou um fio de luz ate ela. */
    private static void link(Vec3 from, Vec3 to, PoseStack pose, MultiBufferSource buf, boolean chain, float age) {
        var d = to.subtract(from); double l = d.length(); if (l > 190) return;
        if (!chain) {
            var b = buf.getBuffer(RenderType.lightning()); var m = pose.last().pose(); var eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            var side = d.cross(from.subtract(eye)).normalize(); float w = .16f + .05f * Mth.sin(age * .4f);
            for (int pass = 0; pass < 2; pass++) { var s = side.scale(pass == 0 ? w * 2.4 : w); int c = SmpQuestHud.alpha(pass == 0 ? 0x2F9FE8 : 0xD8F8FF, pass == 0 ? .35f : .8f);
                b.addVertex(m, (float) -s.x, 1.7f - (float) s.y, (float) -s.z).setColor(c); b.addVertex(m, (float) s.x, 1.7f + (float) s.y, (float) s.z).setColor(c); b.addVertex(m, (float) (d.x + s.x), (float) (1.7 + d.y + s.y), (float) (d.z + s.z)).setColor(c); b.addVertex(m, (float) (d.x - s.x), (float) (1.7 + d.y - s.y), (float) (d.z - s.z)).setColor(c); }
            return;
        }
        int n = (int) Math.min(42, l / 1.5);
        for (int i = 1; i < n; i++) {
            double k = i / (double) n, sag = -Math.sin(k * Math.PI) * l * .06;
            pose.pushPose(); pose.translate(d.x * k, 1.7 + d.y * k + sag, d.z * k);
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z))); pose.mulPose(Axis.XP.rotation((float) (Math.PI / 2 - Math.atan2(d.y, Math.hypot(d.x, d.z))))); pose.mulPose(Axis.YP.rotationDegrees(i % 2 * 90));
            cube(pose, buf, Blocks.CHAIN.defaultBlockState(), 1.9f, 15728880); pose.popPose();
        }
    }

    private static void ball(PoseStack pose, VertexConsumer b, float r, int c, float u) {
        var m = pose.last(); int n = 14, h = 8;
        for (int j = 0; j < h; j++) for (int i = 0; i < n; i++) {
            double p0 = -Math.PI / 2 + j * Math.PI / h, p1 = p0 + Math.PI / h, a0 = i * 2 * Math.PI / n, a1 = a0 + 2 * Math.PI / n;
            put(m, b, p0, a0, r, i / (float) n + u, j / (float) h, c); put(m, b, p0, a1, r, (i + 1) / (float) n + u, j / (float) h, c); put(m, b, p1, a1, r, (i + 1) / (float) n + u, (j + 1) / (float) h, c); put(m, b, p1, a0, r, i / (float) n + u, (j + 1) / (float) h, c);
        }
    }
    private static void put(PoseStack.Pose m, VertexConsumer b, double p, double a, float r, float u, float v, int c) { float x = (float) (Math.cos(p) * Math.cos(a)), y = (float) Math.sin(p), z = (float) (Math.cos(p) * Math.sin(a)); b.addVertex(m, x * r, y * r, z * r).setColor(c).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(m, x, y, z); }
}
