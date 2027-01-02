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
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * O que fica por cima do mundo (barra, vida, bussola, textos, F3) vai para uma folha transparente, e nos outros quadros a folha pronta e so colada, um
 * desenho no lugar de dezenas. No painel aliviado ela e refeita nove vezes por segundo; no suave, um quadro sim e outro nao, que o olho nao separa.
 * Telas abertas continuam desenhadas na hora.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = tpirateswg.MODID, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class FbHud {
    /** Quanto a folha serve: no aliviado, um tempo fixo; no suave, pouco mais de um quadro, entre 28 e 50 ms. */
    private static long every() { return FbGraphics.get(FbGraphics.Opt.PAINEL) == 0 ? 110_000_000L : (long) (Math.clamp(1.5f * FbPace.mean(), 28, 50) * 1e6f); }
    /** A mira inverte a cor do mundo e a borda escura o multiplica: nenhuma das duas cabe numa folha transparente. Saem dela e sao desenhadas a cada quadro. */
    private static LayeredDraw.Layer edges, cross;
    private static RenderTarget sheet;
    private static boolean taking, broken, inner;
    private static long taken;
    private static int slot;
    private static Object screen;

    private FbHud() {}

    private static boolean fits() {
        return !broken && FbPace.on && FbGraphics.get(FbGraphics.Opt.PAINEL) < 2 && FbPace.mean() > 9 && !FbQuiet.bar() && !FbQuiet.jailed() && !SmpLodClient.shaderpack();
    }

    @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST) static void live(RenderGuiLayerEvent.Pre e) {
        if (!taking) return;
        if (e.getName().equals(VanillaGuiLayers.CAMERA_OVERLAYS)) edges = e.getLayer();
        else if (e.getName().equals(VanillaGuiLayers.CROSSHAIR)) cross = e.getLayer();
        else return;
        e.setCanceled(true);
    }

    /** Uma camada fora da folha, com os mesmos avisos que o jogo da aos outros mods. */
    private static void live(GuiGraphics g, DeltaTracker time, net.minecraft.resources.ResourceLocation name, LayeredDraw.Layer layer) {
        if (layer == null || NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Pre(g, time, name, layer)).isCanceled()) return;
        layer.render(g, time);
        NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Post(g, time, name, layer));
    }

    public static void draw(GuiGraphics g, DeltaTracker time, Runnable hud) {
        if (!fits()) { taken = 0; hud.run(); return; }
        var mc = Minecraft.getInstance(); var main = mc.getMainRenderTarget();
        int w = main.width, h = main.height, at = mc.player == null ? 0 : mc.player.getInventory().selected;
        long now = System.nanoTime();
        g.flush();
        if (sheet == null || sheet.width != w || sheet.height != h || now - taken > every() || at != slot || mc.screen != screen) {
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
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        live(g, time, VanillaGuiLayers.CAMERA_OVERLAYS, edges); live(g, time, VanillaGuiLayers.CROSSHAIR, cross);
        g.flush();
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
