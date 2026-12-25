package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * Poe as pessoas dentro de uma cena gravada. O arquivo da cena traz a camera de cada quadro, medida em blocos do proprio navio;
 * aqui a mesma camera desenha so as pessoas, nos lugares do elenco, com sombra no conves e escondidas por tras do que estiver na frente.
 */
final class FbCast {
    /** Lugar no navio (do canto do casco), para onde olha, corpo e bracos (FbPose). Pulo: altura e atraso. */
    record Spot(float x, float y, float z, float yaw, String body, String arms, float hop, float beat) {}
    record Actor(AbstractClientPlayer doll, Spot spot, String arms) {}
    /** Caixas do navio que podem ficar na frente de alguem. */
    private record Box(float x0, float y0, float z0, float x1, float y1, float z1) {}

    private static final Map<String, List<Spot>> SPOTS = new HashMap<>();
    private static final Map<String, List<Box>> BOXES = new HashMap<>();
    /** Cor de quem recebe a luz da cena e forca da sombra. */
    private static final Map<String, float[]> LIGHT = new HashMap<>();
    private static TextureTarget sheet;
    /** Ligado enquanto as pessoas da cena sao desenhadas. */
    static boolean busy;

    private FbCast() {}

    /** O elenco mora em cenas/elenco.txt: "lugar cena x y z rumo corpo bracos [pulo atraso]", "caixa cena x0 y0 z0 x1 y1 z1", "luz cena r g b contra sombra". */
    static void load() {
        SPOTS.clear(); BOXES.clear(); LIGHT.clear();
        try (var in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cenas/elenco.txt")).open()) {
            var own = Minecraft.getInstance().gameDirectory.toPath().resolve("elenco.txt");
            var text = FbRemoteQa.ON && Files.exists(own) ? Files.readString(own) : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            for (var line : text.lines().toList()) {
                var p = line.trim().split("\\s+"); if (p.length < 3 || line.startsWith("#")) continue;
                switch (p[0]) {
                    case "lugar" -> SPOTS.computeIfAbsent(p[1], k -> new ArrayList<>()).add(new Spot(f(p[2]), f(p[3]), f(p[4]), f(p[5]), p[6], p[7], p.length > 8 ? f(p[8]) : 0, p.length > 9 ? f(p[9]) : 0));
                    case "caixa" -> BOXES.computeIfAbsent(p[1], k -> new ArrayList<>()).add(new Box(f(p[2]), f(p[3]), f(p[4]), f(p[5]), f(p[6]), f(p[7])));
                    case "luz" -> LIGHT.put(p[1], new float[]{f(p[2]), f(p[3]), f(p[4]), f(p[5]), f(p[6])});
                    default -> {}
                }
            }
        } catch (java.io.IOException | RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] elenco da tela final: {}", e.toString()); }
    }
    private static float f(String s) { return Float.parseFloat(s); }
    static List<Spot> spots(String key) { return SPOTS.getOrDefault(key, List.of()); }
    static void close() { FbCastHull.close(); if (sheet != null) { sheet.destroyBuffers(); sheet = null; } }

    private static Matrix4f lens(float[] c, float[] crop) { return new Matrix4f().scale(1 / crop[0], 1 / crop[1], 1).perspective((float) Math.toRadians(c[9]), 16 / 9f, .05f, 120); }
    private static Matrix4f eye(float[] c) { return new Matrix4f().lookAlong(new Vector3f(c[3], c[4], c[5]), new Vector3f(c[6], c[7], c[8])).translate(-c[0], -c[1], -c[2]); }

    /** Onde um ponto do navio cai na tela: x e y de 0 a 1. */
    static float[] where(float[] c, float[] crop, float x, float y, float z) {
        var p = lens(c, crop).mul(eye(c)).transform(new org.joml.Vector4f(x, y, z, 1)); return new float[]{p.x / p.w * .5f + .5f, .5f - p.y / p.w * .5f};
    }

    /** Desenha todo mundo por cima da cena. c vem de FbReel.view: olho, frente, cima, abertura e sol. */
    static void draw(GuiGraphics g, String scene, float[] c, float[] crop, List<Actor> all, float time, float partial, float a) {
        if (all.isEmpty() || a <= .01f || c == null) return;
        g.flush();
        var mc = Minecraft.getInstance(); var main = mc.getMainRenderTarget();
        if (sheet == null) { sheet = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX); sheet.setClearColor(0, 0, 0, 0); }
        else if (sheet.width != main.width || sheet.height != main.height) sheet.resize(main.width, main.height, Minecraft.ON_OSX);
        var tone = LIGHT.getOrDefault(scene, new float[]{1, .87f, .74f, .45f, .5f});
        var sun = new Vector3f(c[12], Math.max(.05f, c[13]), c[14]).normalize();
        // A sombra nao passa de um bloco e pouco por bloco de altura, para ficar no conves.
        float flat = (float) Math.hypot(sun.x, sun.z), rise = Math.max(sun.y, flat / 1.15f);

        var oldLens = new Matrix4f(RenderSystem.getProjectionMatrix()); var oldSort = RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix(lens(c, crop), VertexSorting.DISTANCE_TO_ORIGIN);
        var stack = RenderSystem.getModelViewStack(); stack.pushMatrix(); stack.set(eye(c)); RenderSystem.applyModelViewMatrix();
        var who = mc.getEntityRenderDispatcher(); who.setRenderShadow(false); busy = true;
        try {
            // A limpeza da profundidade so vale com a mascara ligada, e a interface costuma deixar desligada.
            // Sombras: cada pessoa achatada no chao, uma vez na direcao do sol e outra reta para baixo.
            RenderSystem.depthMask(true); RenderSystem.colorMask(true, true, true, true); sheet.clear(Minecraft.ON_OSX); sheet.bindWrite(true);
            RenderSystem.enableDepthTest(); RenderSystem.depthMask(true);
            RenderSystem.setShaderColor(0, 0, 0, 1);
            for (var o : all) for (int k = 0; k < 2; k++) {
                if (o.spot.body.equals("borda")) continue; // sentada na beira: o chao dela esta longe
                var s = o.spot; float sx = k == 0 ? -sun.x / rise : 0, sz = k == 0 ? -sun.z / rise : 0;
                stack.pushMatrix(); stack.mul(new Matrix4f(1, 0, 0, 0, sx, .002f, sz, 0, 0, 0, 1, 0, -sx * s.y, s.y + .012f - .002f * s.y, -sz * s.y, 1)); RenderSystem.applyModelViewMatrix();
                body(who, new PoseStack(), o, time, partial);
                stack.popMatrix(); RenderSystem.applyModelViewMatrix();
            }
            RenderSystem.setShaderColor(1, 1, 1, 1);
            paint(main, tone[4] * a, true);

            RenderSystem.depthMask(true); RenderSystem.colorMask(true, true, true, true); sheet.clear(Minecraft.ON_OSX); sheet.bindWrite(true);
            RenderSystem.enableDepthTest(); RenderSystem.depthMask(true);
            hide(BOXES.getOrDefault(scene, List.of()));
            // Sol de um lado e um resto de ceu do lado da camera.
            RenderSystem.setShaderLights(new Vector3f(sun).mul(1.15f), new Vector3f(-c[3], .5f, -c[5]).normalize().mul(tone[3]));
            RenderSystem.setShaderColor(tone[0], tone[1], tone[2], 1);
            for (var o : all) body(who, new PoseStack(), o, time, partial);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            paint(main, a, false);
        } finally {
            busy = false; who.setRenderShadow(true); RenderSystem.setShaderColor(1, 1, 1, 1);
            stack.popMatrix(); RenderSystem.applyModelViewMatrix(); RenderSystem.setProjectionMatrix(oldLens, oldSort);
            main.bindWrite(true); com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        }
    }

    /** Altura do pulo agora: sobe rapido, para um tico no alto e cai. */
    static float hop(Spot s, float time) { if (s.hop <= 0) return 0; float k = Mth.frac(time / 26f + s.beat); return k > .62f ? 0 : s.hop * (1 - (float) Math.pow(Math.abs(k / .31f - 1), 2.4)); }

    private static void body(net.minecraft.client.renderer.entity.EntityRenderDispatcher who, PoseStack pose, Actor o, float time, float partial) {
        var d = o.doll; var s = o.spot; float up = hop(s, time);
        // Entre um pulo e outro a pessoa pisa no chao de pernas quase juntas.
        FbPose.hold(d.getUUID(), s.hop > 0 && up < .12f ? "pe" : s.body, o.arms);
        d.setPose(s.body.equals("agacha") ? net.minecraft.world.entity.Pose.CROUCHING : net.minecraft.world.entity.Pose.STANDING);
        d.tickCount = (int) time + Math.abs(d.getUUID().hashCode() % 200);
        d.yBodyRot = d.yBodyRotO = s.yaw; d.setYRot(s.yaw); d.yRotO = s.yaw; d.yHeadRot = d.yHeadRotO = s.yaw + 5 * Mth.sin((time + d.getUUID().hashCode() % 90) * .04f); d.setXRot(-3); d.xRotO = -3;
        // Bracos ocupados: a coisa da funcao fica guardada.
        var item = d.getMainHandItem(); boolean free = HOLDS.contains(o.arms); if (!free) d.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.EMPTY);
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        try { who.render(d, s.x, s.y + up, s.z, 0, partial, pose, buffers, LightTexture.FULL_BRIGHT); } catch (RuntimeException e) { com.mojang.logging.LogUtils.getLogger().debug("[floodborn] pessoa da tela final", e); }
        buffers.endBatch();
        if (!free) d.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, item);
    }
    static final java.util.Set<String> HOLDS = java.util.Set.of("ergue", "alto", "luneta", "baixo", "colo", "violao");

    /** So marca a profundidade das caixas: quem estiver atras delas some, e a imagem gravada aparece. */
    private static void hide(List<Box> boxes) {
        RenderSystem.colorMask(false, false, false, false); RenderSystem.disableCull(); RenderSystem.depthFunc(GL11.GL_LEQUAL);
        boolean whole = FbCastHull.draw();
        if (whole || boxes.isEmpty()) { RenderSystem.colorMask(true, true, true, true); RenderSystem.enableCull(); return; }
        RenderSystem.setShader(GameRenderer::getPositionShader);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (var q : boxes) {
            float[][] v = {{q.x0, q.y0, q.z0}, {q.x1, q.y0, q.z0}, {q.x1, q.y1, q.z0}, {q.x0, q.y1, q.z0}, {q.x0, q.y0, q.z1}, {q.x1, q.y0, q.z1}, {q.x1, q.y1, q.z1}, {q.x0, q.y1, q.z1}};
            for (int i : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 0, 1, 5, 4, 3, 2, 6, 7, 0, 3, 7, 4, 1, 2, 6, 5}) b.addVertex(v[i][0], v[i][1], v[i][2]);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.colorMask(true, true, true, true); RenderSystem.enableCull();
    }

    /** Passa a folha para a tela. Sombra sai em varias copias deslocadas, para a borda ficar macia. */
    private static void paint(com.mojang.blaze3d.pipeline.RenderTarget main, float a, boolean soft) {
        main.bindWrite(true);
        var lens = new Matrix4f(RenderSystem.getProjectionMatrix()); var sort = RenderSystem.getVertexSorting(); var stack = RenderSystem.getModelViewStack();
        stack.pushMatrix(); stack.identity(); RenderSystem.applyModelViewMatrix(); RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.disableDepthTest(); RenderSystem.depthMask(false); RenderSystem.enableBlend();
        // A folha ja guarda a cor multiplicada pela opacidade.
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader); RenderSystem.setShaderTexture(0, sheet.getColorTextureId());
        sheet.setFilterMode(GL11.GL_LINEAR);
        int n = soft ? 8 : 1; float r = main.height / 260f / main.height;
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < n; i++) {
            float dx = soft ? 2 * r * (float) Math.cos(i * Math.PI / 4) * main.height / main.width : 0, dy = soft ? 2 * r * (float) Math.sin(i * Math.PI / 4) : 0, k = a / n;
            b.addVertex(-1 + dx, -1 + dy, 0).setUv(0, 0).setColor(k, k, k, k); b.addVertex(1 + dx, -1 + dy, 0).setUv(1, 0).setColor(k, k, k, k); b.addVertex(1 + dx, 1 + dy, 0).setUv(1, 1).setColor(k, k, k, k); b.addVertex(-1 + dx, 1 + dy, 0).setUv(0, 1).setColor(k, k, k, k);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.defaultBlendFunc(); RenderSystem.depthMask(true);
        stack.popMatrix(); RenderSystem.applyModelViewMatrix(); RenderSystem.setProjectionMatrix(lens, sort);
    }
}
