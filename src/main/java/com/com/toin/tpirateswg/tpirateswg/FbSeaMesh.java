package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * A malha do mar do Sable Seas e refeita inteira em todo quadro. Guardada no video, ela serve tambem ao quadro seguinte, so deslocada pelo passo da camera.
 * Quem decide quando repetir e FbPace. Para a borda da tela nao abrir quando a camera gira, a malha guardada nasce com uma margem de poucos graus.
 */
public final class FbSeaMesh {
    /** Margem da malha guardada, e quanto a camera pode virar (graus) e andar (blocos ao quadrado) ate ela deixar de servir: curta com folga, larga quando os quadros demoram e a camera vira mais entre um e outro. */
    private static float wide() { return FbPace.mean() > 24 ? .74f : .88f; }
    private static float turn() { return wide < .8f ? 6.5f : 2.6f; }
    private static double walk() { return wide < .8f ? 2.3 : .5; }
    private static float wide = .88f;
    private static final class Part { VertexBuffer buffer; RenderType type; boolean live; }
    private static final Part[] PARTS = {new Part(), new Part(), new Part()};
    private static MethodHandle spray, flush, uniforms, marine, window;
    private static boolean broken, valid, building;
    private static int next;
    private static Object level;
    private static Vec3 eye = Vec3.ZERO;
    private static float yaw, pitch;
    private static long made;
    static int again, built;

    private FbSeaMesh() {}

    static float age(long now) { return valid ? (now - made) / 1e6f : Float.MAX_VALUE; }
    private static boolean ready() {
        if (broken) return false;
        if (spray != null) return true;
        try {
            String base = "com.toin.piratesableseas.client.";
            var all = MethodHandles.lookup();
            Class<?> impact = Class.forName(base + "WaveImpactRenderer"), foam = Class.forName(base + "OceanFoamRenderType");
            var a = impact.getDeclaredMethod("render", RenderLevelStageEvent.class); a.setAccessible(true);
            var b = impact.getDeclaredMethod("flushImpact"); b.setAccessible(true);
            flush = all.unreflect(b);
            uniforms = all.findStatic(foam, "updateUniforms", MethodType.methodType(void.class, float.class, double.class, double.class, double.class));
            marine = all.findStatic(Class.forName(base + "MarineViewRenderer"), "captureOceanDepth", MethodType.methodType(void.class));
            window = all.findStatic(Class.forName(base + "ShipWindowViewRenderer"), "captureOceanDepth", MethodType.methodType(void.class));
            spray = all.unreflect(a);
            return true;
        } catch (Throwable t) { broken = true; com.mojang.logging.LogUtils.getLogger().warn("Malha do mar sem repeticao: {}", t.toString()); return false; }
    }

    /** Margem da malha que esta nascendo; fora dela, ou com folga, nada muda. */
    public static Matrix4f wide(Matrix4f projection) { return building ? new Matrix4f().scaling(wide, wide, 1).mul(projection) : projection; }
    public static Frustum wide(Frustum was) {
        if (!building || was == null) return was;
        var wide = new Frustum(new Matrix4f(view), wide(RenderSystem.getProjectionMatrix()));
        wide.prepare(eye.x, eye.y, eye.z);
        return wide;
    }
    private static final Matrix4f view = new Matrix4f();

    /** Verdadeiro quando a malha guardada serviu e o quadro ja tem mar. */
    public static boolean replay(RenderLevelStageEvent e) {
        // Iris usa buffers proprios antes de desenhar agua e espuma em passes diferentes.
        if (SmpLodClient.shaderpack()) { valid = building = false; return false; }
        var c = e.getCamera(); var p = c.getPosition();
        if (FbPace.reuse() && valid && level == Minecraft.getInstance().level && p.distanceToSqr(eye) < walk()
                && Math.abs(net.minecraft.util.Mth.wrapDegrees(c.getYRot() - yaw)) < turn() && Math.abs(c.getXRot() - pitch) < turn()) try {
            spray.invoke(e);
            Minecraft.getInstance().renderBuffers().bufferSource().endBatch(RenderType.solid());
            var at = new Matrix4f(RenderSystem.getModelViewMatrix()).translate((float) (eye.x - p.x), (float) (eye.y - p.y), (float) (eye.z - p.z));
            for (int i = 0; i < PARTS.length; i++) {
                if (i == 1) uniforms.invoke((Minecraft.getInstance().level.getGameTime() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) / 20f, eye.x, eye.y, eye.z);
                if (PARTS[i].live) draw(PARTS[i], at);
            }
            flush.invoke(); marine.invoke(); window.invoke();
            again++; FbPace.drawn(true);
            return true;
        } catch (Throwable t) { broken = true; valid = false; com.mojang.logging.LogUtils.getLogger().warn("Malha do mar deixou de repetir: {}", t.toString()); }
        valid = false; next = 0;
        building = FbPace.level() > 0 && ready();
        if (building) { wide = wide(); eye = p; yaw = c.getYRot(); pitch = c.getXRot(); level = Minecraft.getInstance().level; view.set(RenderSystem.getModelViewMatrix()); for (var x : PARTS) x.live = false; }
        FbPace.drawn(false); built++;
        return false;
    }

    public static void done() { building = false; }

    /** Troca o envio direto por um que fica guardado no video. */
    public static boolean keep(MultiBufferSource.BufferSource from, RenderType type) {
        if (!building || type == RenderType.solid() || next >= PARTS.length) return false;
        int i = type.toString().contains("whitecap") ? 2 : next == 0 ? 0 : 1;
        next++;
        if (i == 0) { valid = true; made = System.nanoTime(); }
        var b = from.startedBuilders.remove(type);
        var mesh = b == null ? null : b.build();
        if (mesh == null) return true;
        var part = PARTS[i];
        if (part.buffer == null) part.buffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        part.type = type; part.live = true;
        part.buffer.bind(); part.buffer.upload(mesh);
        draw(part, RenderSystem.getModelViewMatrix());
        return true;
    }

    private static void draw(Part p, Matrix4f at) {
        p.type.setupRenderState();
        p.buffer.bind();
        p.buffer.drawWithShader(at, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        VertexBuffer.unbind();
        p.type.clearRenderState();
    }
}
