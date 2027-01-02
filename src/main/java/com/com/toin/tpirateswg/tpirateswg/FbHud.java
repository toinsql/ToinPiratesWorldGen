package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.mixin.MainTargetAccessor;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;

/**
 * Painel aliviado: o que fica por cima do mundo (barra, vida, bussola, textos, F3) vai para uma folha transparente, refeita algumas vezes por segundo.
 * Nos outros quadros a folha pronta e so colada, um desenho no lugar de dezenas. Telas abertas continuam desenhadas na hora.
 */
public final class FbHud {
    private static final long EVERY = 110_000_000L;
    private static RenderTarget sheet;
    private static boolean taking, broken, inner;
    private static long taken;
    private static int slot;
    private static Object screen;

    private FbHud() {}

    private static boolean fits() {
        return !broken && FbPace.on && FbGraphics.get(FbGraphics.Opt.PAINEL) == 0 && FbPace.mean() > 9 && !FbQuiet.bar() && !FbQuiet.jailed() && !SmpLodClient.shaderpack();
    }

    public static void draw(GuiGraphics g, Runnable hud) {
        if (!fits()) { taken = 0; hud.run(); return; }
        var mc = Minecraft.getInstance(); var main = mc.getMainRenderTarget();
        int w = main.width, h = main.height, at = mc.player == null ? 0 : mc.player.getInventory().selected;
        long now = System.nanoTime();
        g.flush();
        if (sheet == null || sheet.width != w || sheet.height != h || now - taken > EVERY || at != slot || mc.screen != screen) {
            if (sheet == null) sheet = new TextureTarget(w, h, true, Minecraft.ON_OSX);
            else if (sheet.width != w || sheet.height != h) sheet.resize(w, h, Minecraft.ON_OSX);
            slot = at; screen = mc.screen; taken = now;
            sheet.setClearColor(0, 0, 0, 0);
            sheet.clear(Minecraft.ON_OSX);
            ((MainTargetAccessor) mc).tpirateswg$main(sheet);
            sheet.bindWrite(true);
            taking = true;
            try { RenderSystem.defaultBlendFunc(); hud.run(); g.flush(); }
            catch (RuntimeException e) { broken = true; throw e; }
            finally {
                taking = false;
                ((MainTargetAccessor) mc).tpirateswg$main(main);
                main.bindWrite(true);
            }
        }
        RenderSystem.enableBlend();
        // A folha ja guarda a cor multiplicada pela transparencia.
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        // Nao serve a colagem do jogo: o Sodium a troca por uma copia, que apagaria o mundo.
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, sheet.getColorTextureId());
        var at4 = g.pose().last().pose(); 
        // A tela pode ter um resto que nao fecha um ponto inteiro da interface.
        double scale = mc.getWindow().getGuiScale(); float x = (float) (w / scale), y = (float) (h / scale);
        var quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(at4, 0, y, 0).setUv(0, 0); quad.addVertex(at4, x, y, 0).setUv(1, 0); quad.addVertex(at4, x, 0, 0).setUv(1, 1); quad.addVertex(at4, 0, 0, 0).setUv(0, 1);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
    }

    /** Enquanto a folha e feita, a transparencia dela tem de somar certo, seja qual for a mistura que cada desenho pede. Verdadeiro quando ja misturou. */
    public static boolean blend(int source, int target) {
        if (!taking || inner) return false;
        inner = true;
        // So cobre quem pinta por cima (cor pura ou cor vezes transparencia) e a mira, que inverte. Quem soma luz ou escurece o fundo deixa a transparencia como estava.
        try { if (!((source == 1 || source == 770) && (target == 771 || target == 0) || source == 775)) GlStateManager._blendFuncSeparate(source, target, 0, 1); else GlStateManager._blendFuncSeparate(source, target, 1, 771); }
        finally { inner = false; }
        return true;
    }
}
