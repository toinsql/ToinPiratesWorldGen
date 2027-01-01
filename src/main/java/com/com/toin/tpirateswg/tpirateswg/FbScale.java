package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.com.toin.tpirateswg.tpirateswg.mixin.MainTargetAccessor;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

/**
 * Quando o video nao da conta, so o mundo e desenhado um pouco menor e ampliado; a interface continua na resolucao da janela.
 * Com folga no video, ou com shader ligado, nada disto acontece.
 */
public final class FbScale {
    private static final float[] STEPS = {1, .9f, .8f, .7f, .6f, .5f};
    private static final int[][] ASK = new int[4][];
    private static final boolean[] SENT = new boolean[4];
    static int fixed = -1;
    private static int step, slot, calm, pause;
    private static double video;
    private static RenderTarget small;
    private static boolean broken;

    private FbScale() {}

    static double video() { return video; }
    static float now() { return FbPace.on && !broken && (fixed >= 0 || !FbGraphics.on(FbGraphics.Opt.RESOLUCAO)) ? STEPS[fixed >= 0 ? Math.min(fixed, STEPS.length - 1) : step] : 1; }

    static void begin() {
        slot = (slot + 1) % ASK.length;
        if (ASK[slot] == null) { ASK[slot] = new int[2]; GL33.glGenQueries(ASK[slot]); }
        else if (SENT[slot] && GL33.glGetQueryObjecti(ASK[slot][1], GL33.GL_QUERY_RESULT_AVAILABLE) != 0) {
            double ms = (GL33.glGetQueryObjectui64(ASK[slot][1], GL33.GL_QUERY_RESULT) - GL33.glGetQueryObjectui64(ASK[slot][0], GL33.GL_QUERY_RESULT)) / 1e6;
            if (ms >= 0 && ms < 400) video = video == 0 ? ms : video + (ms - video) * Math.clamp(ms / 350, .04, .25);
        }
        SENT[slot] = false;
        GL33.glQueryCounter(ASK[slot][0], GL33.GL_TIMESTAMP);
    }
    static void end() { if (ASK[slot] != null) { GL33.glQueryCounter(ASK[slot][1], GL33.GL_TIMESTAMP); SENT[slot] = true; } }

    /** Duas vezes por segundo. Desce logo, sobe devagar e so com folga prevista no tamanho maior. */
    static void judge() {
        if (pause > 0) { pause--; return; }
        // O ultimo tamanho ja se nota, entao so entra quando sem ele nem 30 quadros cabem no video.
        int last = video > 22 || step == STEPS.length - 1 ? STEPS.length - 1 : STEPS.length - 2;
        if (video > 13.5 && step < last) {
            // Vai direto ao tamanho que a medida pede: um passo por vez levava meio minuto em PC fraco.
            double here = STEPS[step];
            do step++; while (step < STEPS.length - 2 && video * Math.pow(STEPS[step] / here, 2) > 12.5);
            video *= Math.pow(STEPS[step] / here, 2); pause = 3; calm = 0;
        }
        else if (step > 0 && video * Math.pow(STEPS[step - 1] / STEPS[step], 2) < 10.5) { if (++calm > 10) { step--; pause = 3; calm = 0; } }
        else calm = 0;
    }
    static void rest() { step = 0; video = 0; }

    public static void world(Runnable draw) {
        float f = now();
        var mc = Minecraft.getInstance();
        if (f >= 1 || SmpLodClient.shaderpack()) { draw.run(); return; }
        var window = mc.getWindow(); var main = mc.getMainRenderTarget();
        int w = window.getWidth(), h = window.getHeight(), a = Math.max(320, Math.round(w * f)), b = Math.max(180, Math.round(h * f));
        if (small == null) small = new TextureTarget(a, b, true, Minecraft.ON_OSX);
        else if (small.width != a || small.height != b) small.resize(a, b, Minecraft.ON_OSX);
        ((MainTargetAccessor) mc).tpirateswg$main(small);
        window.setWidth(a); window.setHeight(b);
        try { small.setClearColor(0, 0, 0, 0); small.clear(Minecraft.ON_OSX); small.bindWrite(true); draw.run(); }
        finally {
            ((MainTargetAccessor) mc).tpirateswg$main(main);
            window.setWidth(w); window.setHeight(h);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, small.frameBufferId);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
            GL30.glDisable(GL30.GL_SCISSOR_TEST);
            GlStateManager._glBlitFrameBuffer(0, 0, a, b, 0, 0, w, h, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_LINEAR);
            main.bindWrite(true);
        }
    }
}
