package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;

/**
 * Cada shaderpack pinta a agua de um jeito. Le uns pixels da agua de verdade na borda dos chunks, a cada dois segundos,
 * e empresta essa cor ao mar de longe. A leitura vai para um buffer e so e aberta dez quadros depois: a placa nunca espera.
 */
final class SmpLodSea {
    private static final int W = 24, H = 4, BYTES = W * H * 4;
    private static final ByteBuffer DATA = BufferUtils.createByteBuffer(BYTES + 4);
    private static final float[] COLOR = new float[3];
    /** Ultimas leituras. Vale a do meio: um rochedo escuro no fundo ou uma ilha rasa pega so algumas delas. */
    private static final float[][] PAST = new float[8][];
    private static final int[] SIDES = {0, 24, -24, 12, -12, 34, -34, 6};
    private static int buffer, wait, turn, count;
    private static float expected;
    private static long next;
    private static boolean known;

    private SmpLodSea() {}

    static void forget() { known = false; wait = 0; count = 0; }

    /** Cor lida, ou nulo enquanto nenhuma amostra serviu. */
    static float[] color() { return known ? COLOR : null; }

    static float dusk;

    static void sample(Minecraft mc, Vec3 eye, float yaw, Matrix4f view, Matrix4f projection, int cut) {
        if (wait > 0) {
            if (--wait == 0) read();
            return;
        }
        long now = System.currentTimeMillis();
        if (now < next) return;
        next = now + (known ? 1000 : 125);
        // Direcoes em rodizio: uma ilha ou um navio na frente nao impede a leitura. Do alto o ponto de costume sai da tela por baixo, e serve um mais longe.
        double a = Math.toRadians(yaw + 90 + SIDES[turn++ & 7]);
        Vector4f p = null;
        float u = 0, v = 0;
        for (double d = Math.max(24, cut), last = mc.options.getEffectiveRenderDistance() * 16 - 8; d <= last; d += 16) {
            double x = eye.x + Math.cos(a) * d, z = eye.z + Math.sin(a) * d;
            var at = BlockPos.containing(x, 62, z);
            if (!SmpLodClient.loaded(mc.level, at.getX() >> 4, at.getZ() >> 4)) return;
            p = new Vector4f((float) (x - eye.x), (float) (62.89 - eye.y), (float) (z - eye.z), 1).mul(view).mul(projection);
            u = p.x / p.w; v = p.y / p.w;
            if (p.w > 0 && Math.abs(u) <= .92f && Math.abs(v) <= .95f) {
                if (!mc.level.getFluidState(at).is(FluidTags.WATER) || !mc.level.getBlockState(at.above()).isAir()) return;
                break;
            }
            p = null;
        }
        if (p == null) return;
        var target = mc.getMainRenderTarget();
        int px = Mth.clamp((int) ((u * .5f + .5f) * target.width) - W / 2, 0, target.width - W), py = Mth.clamp((int) ((v * .5f + .5f) * target.height) - H / 2, 0, target.height - H);
        expected = 1 - (p.z / p.w * .5f + .5f);
        if (buffer == 0) {
            buffer = GlStateManager._glGenBuffers();
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffer);
            GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER, BYTES + 4, GL15.GL_STREAM_READ);
        } else GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffer);
        GL11.glReadPixels(px, py, W, H, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, 0L);
        GL11.glReadPixels(px + W / 2, py + H / 2, 1, 1, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, BYTES);
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        wait = 10;
    }

    private static com.mojang.blaze3d.pipeline.TextureTarget scene;
    private static boolean broken;

    /** Guarda em meia resolucao a imagem que o pacote acabou de pintar. Falso se a placa recusar. */
    static boolean copy(Minecraft mc) {
        if (broken) return false;
        var main = mc.getMainRenderTarget();
        int w = Math.max(1, main.width / 2), h = Math.max(1, main.height / 2);
        if (scene == null || scene.width != w || scene.height != h) {
            if (scene != null) scene.destroyBuffers();
            scene = new com.mojang.blaze3d.pipeline.TextureTarget(w, h, true, Minecraft.ON_OSX);
            scene.setFilterMode(GL11.GL_LINEAR);
            if (main.isStencilEnabled()) scene.enableStencil();
        }
        while (GL11.glGetError() != 0) { }
        GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER, scene.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, w, h, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, w, h, GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);
        int error = GL11.glGetError();
        if (error != 0) {
            broken = true;
            com.mojang.logging.LogUtils.getLogger().warn("SMP LOD: a placa nao copiou a cena ({}), o mar de longe usa a cor media", error);
        }
        return !broken;
    }

    static int picture() { return scene.getColorTextureId(); }
    static int depth() { return scene.getDepthTextureId(); }

    static void bind(net.minecraft.client.renderer.ShaderInstance shader) {
        shader.setSampler("Scene", scene.getColorTextureId());
        shader.setSampler("SceneDepth", scene.getDepthTextureId());
    }

    private static void read() {
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffer);
        DATA.clear();
        GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER, 0, DATA);
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        // Se a profundidade nao e a da agua, havia algo na frente.
        float ratio = (1 - DATA.getFloat(BYTES)) / expected;
        if (ratio < .8f || ratio > 1.3f) return;
        // Sargaco, vitoria-regia e barco nao sao agua: so valem pixels em que o azul nao perde para o verde.
        var pixels = new java.util.ArrayList<int[]>(W * H);
        for (int n = 0; n < W * H; n++) {
            int red = DATA.get(n * 4) & 255, green = DATA.get(n * 4 + 1) & 255, blue = DATA.get(n * 4 + 2) & 255;
            if (dusk < .5f && blue + 3 < green) continue;
            pixels.add(new int[]{red, green, blue});
        }
        if (pixels.size() < W * H * .7f) return;
        // A espuma e branca e clareava a media: sai o quarto mais claro, e um pouco do mais escuro para nao puxar.
        pixels.sort(java.util.Comparator.comparingInt(p -> p[0] * 2 + p[1] * 5 + p[2]));
        int from = pixels.size() / 8, many = pixels.size() * 5 / 8;
        int[] sum = new int[3];
        for (int n = 0; n < many; n++) for (int c = 0; c < 3; c++) sum[c] += pixels.get(from + n)[c];
        PAST[count++ & 7] = new float[]{sum[0] / (255f * many), sum[1] / (255f * many), sum[2] / (255f * many)};
        int full = Math.min(count, 8);
        next = System.currentTimeMillis() + (full < 8 ? 200 : 1500);
        var order = java.util.Arrays.copyOf(PAST, full);
        java.util.Arrays.sort(order, java.util.Comparator.comparingDouble(c -> c[0] * 2 + c[1] * 5 + c[2]));
        // Entre as duas do meio fica a mais clara: o que engana e sempre fundo escuro, a espuma ja saiu.
        var middle = order[full / 2];
        for (int c = 0; c < 3; c++) COLOR[c] = known ? Mth.lerp(.4f, COLOR[c], middle[c]) : middle[c];
        known = true;
    }
}
