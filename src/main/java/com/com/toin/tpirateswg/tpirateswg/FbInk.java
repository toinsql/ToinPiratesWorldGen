package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Desenhos transparentes no chao (pegadas, mira, avisos de golpe). Um pacote de shader corta o que e quase transparente
 * e o desenho piscava ao sumir; por isso, com pacote, ele entra por cima da imagem pronta, ainda atras do que o cobre.
 */
final class FbInk {
    private FbInk() {}

    static boolean late() { return SmpLodClient.shaderpack(); }
    static boolean now(RenderLevelStageEvent e, RenderLevelStageEvent.Stage plain) { return e.getStage() == (late() ? RenderLevelStageEvent.Stage.AFTER_LEVEL : plain); }

    /**
     * Prende o desenho ao mundo. Conforme o momento do quadro, o jogo ja guardou ou nao a rotacao da camera aqui; somar a
     * nossa por cima a aplicava duas vezes e o desenho andava junto com a tela. Por isso sempre troca, nunca multiplica.
     */
    static void view(RenderLevelStageEvent e) { RenderSystem.getModelViewStack().pushMatrix().set(e.getModelViewMatrix()); RenderSystem.applyModelViewMatrix(); }
    static void unview() { RenderSystem.getModelViewStack().popMatrix(); RenderSystem.applyModelViewMatrix(); }

    /** Custom geometry uses the resolved world depth, never the shadow or deferred targets. */
    static void world(RenderLevelStageEvent event, Runnable draw) {
        if (SmpLodClient.shadowPass()) return;
        boolean pack = late();
        if (pack) Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        float[] old = RenderSystem.getShaderColor();
        float r = old[0], g = old[1], b = old[2], a = old[3];
        view(event);
        if (pack) {
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), com.mojang.blaze3d.vertex.VertexSorting.DISTANCE_TO_ORIGIN);
        }
        try {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            draw.run();
        } finally {
            RenderSystem.setShaderColor(r, g, b, a);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            if (pack) RenderSystem.restoreProjectionMatrix();
            unview();
        }
    }

    static void on(RenderLevelStageEvent e) {
        if (late()) Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        view(e);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        // Varios pacotes tremem a profundidade um pouco a cada quadro: a folga evita que o chao engula a tinta.
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(late() ? -4 : -1, late() ? -24 : -8);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
    }

    static void off() {
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
        unview();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /** Luz do lugar para tinta desenhada depois do pacote, 0 a 1. */
    static float light(net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.core.BlockPos at) {
        int l = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, at);
        float sky = net.minecraft.client.renderer.LightTexture.sky(l) / 15f * Math.clamp(level.getSkyDarken(1), .12f, 1), block = net.minecraft.client.renderer.LightTexture.block(l) / 15f;
        return Math.max(.08f, Math.max(sky, block));
    }
}
