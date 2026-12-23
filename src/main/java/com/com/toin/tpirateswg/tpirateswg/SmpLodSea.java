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
 * Cada shaderpack pinta a agua de um jeito. Le uns pixels da agua de verdade na borda dos chunks, duas vezes por segundo,
 * e empresta essa cor ao mar de longe. A leitura vai para um buffer e so e aberta dez quadros depois: a placa nunca espera.
 */
final class SmpLodSea {
    private static final int W = 24, H = 4, BYTES = W * H * 4;
    private static final ByteBuffer DATA = BufferUtils.createByteBuffer(BYTES + 4);
    private static final float[] COLOR = new float[3];
    private static int buffer, wait, turn;
    private static float expected;
    private static long next;
    private static boolean known;

    private SmpLodSea() {}

    static void forget() { known = false; wait = 0; }

    /** Cor lida, ou nulo enquanto nenhuma amostra serviu. */
    static float[] color() { return known ? COLOR : null; }

    static void sample(Minecraft mc, Vec3 eye, float yaw, Matrix4f view, Matrix4f projection, int cut) {
        if (wait > 0) {
            if (--wait == 0) read();
            return;
        }
        long now = System.currentTimeMillis();
        if (now < next) return;
        next = now + 125;
        // Quatro direcoes em rodizio: uma ilha ou um navio na frente nao impede a leitura.
        double a = Math.toRadians(yaw + 90 + new int[]{0, 24, -24, 12}[turn++ & 3]), d = Math.max(24, cut);
        double x = eye.x + Math.cos(a) * d, z = eye.z + Math.sin(a) * d;
        var at = BlockPos.containing(x, 62, z);
        if (!SmpLodClient.loaded(mc.level, at.getX() >> 4, at.getZ() >> 4) || !mc.level.getFluidState(at).is(FluidTags.WATER) || !mc.level.getBlockState(at.above()).isAir()) return;
        var p = new Vector4f((float) (x - eye.x), (float) (62.89 - eye.y), (float) (z - eye.z), 1).mul(view).mul(projection);
        if (p.w <= 0) return;
        float u = p.x / p.w, v = p.y / p.w;
        if (Math.abs(u) > .92f || Math.abs(v) > .95f) return;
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

    private static void read() {
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, buffer);
        DATA.clear();
        GL15.glGetBufferSubData(GL21.GL_PIXEL_PACK_BUFFER, 0, DATA);
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        // Se a profundidade nao e a da agua, havia algo na frente.
        float ratio = (1 - DATA.getFloat(BYTES)) / expected;
        if (ratio < .8f || ratio > 1.3f) return;
        // Sargaco, vitoria-regia e barco nao sao agua: so valem pixels em que o azul nao perde para o verde.
        int[] sum = new int[3];
        int count = 0;
        for (int n = 0; n < W * H; n++) {
            int red = DATA.get(n * 4) & 255, green = DATA.get(n * 4 + 1) & 255, blue = DATA.get(n * 4 + 2) & 255;
            if (blue + 3 < green) continue;
            count++;
            sum[0] += red; sum[1] += green; sum[2] += blue;
        }
        if (count < W * H * .7f) return;
        next = System.currentTimeMillis() + 500;
        for (int c = 0; c < 3; c++) {
            float value = sum[c] / (255f * count);
            COLOR[c] = known ? Mth.lerp(.25f, COLOR[c], value) : value;
        }
        known = true;
    }
}
