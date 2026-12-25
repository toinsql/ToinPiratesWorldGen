package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

/**
 * Cena gravada dentro do jogo e tocada pronta. Outra linha de execucao abre os quadros; a de desenho so troca duas folhas pequenas.
 * O arquivo e assets/tpirateswg/cenas/nome.m1v (feito por tools/filme/monta.py) e, ao lado, nome.txt com a camera de cada quadro (veja FbCast).
 */
final class FbReel implements AutoCloseable {
    private static final int AHEAD = 4;
    static final float FPS = 24;
    private static ShaderInstance shader;

    private record Leaf(FbReelCodec.Picture picture, int number) {}
    private final String name;
    private final boolean loop;
    private final ArrayDeque<Leaf> ready = new ArrayDeque<>();
    private final ArrayDeque<FbReelCodec.Picture> spare = new ArrayDeque<>();
    private volatile boolean closed, ended, failed;
    private volatile int width, height, stride, rows;
    /** Camera e sol, por quadro. */
    private volatile float[][] marks = {};
    private volatile int length;
    private int before, after; // texturas
    private int beforeAt = -1, afterAt = -1;
    private ByteBuffer page;

    FbReel(String name, boolean loop) {
        this.name = name; this.loop = loop;
        var worker = new Thread(this::work, "tpirateswg cena " + name);
        worker.setDaemon(true); worker.setPriority(Thread.NORM_PRIORITY - 1);
        worker.start();
    }

    // ---- Outra linha: abrir quadros -------------------------------------------------------------------------------------------

    private void work() {
        try {
            var res = Minecraft.getInstance().getResourceManager();
            var own = Minecraft.getInstance().gameDirectory.toPath().resolve("cenas"); boolean mine = FbRemoteQa.ON && java.nio.file.Files.exists(own.resolve(name + ".m1v"));
            byte[] data; try (var in = mine ? java.nio.file.Files.newInputStream(own.resolve(name + ".m1v")) : res.open(file(".m1v"))) { data = in.readAllBytes(); }
            try (var in = mine ? java.nio.file.Files.newInputStream(own.resolve(name + ".txt")) : res.open(file(".txt"))) {
                marks = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(l -> { var p = l.trim().split("[ ,]+"); var f = new float[p.length - 1]; for (int i = 0; i < f.length; i++) f[i] = Float.parseFloat(p[i + 1]); return f; }).toArray(float[][]::new);
            }
            var codec = new FbReelCodec(data);
            for (int n = 0; !closed; ) {
                synchronized (ready) { while (ready.size() >= AHEAD && !closed) ready.wait(500); }
                if (closed) return;
                var p = codec.read(() -> { synchronized (ready) { return spare.isEmpty() ? new FbReelCodec.Picture(codec.stride, codec.rows) : spare.poll(); } }, x -> {});
                if (p == null) { if (length == 0) length = n; if (n == 0) throw new IOException("sem quadros"); if (!loop) { ended = true; return; } codec.rewind(); continue; }
                stride = codec.stride; rows = codec.rows; width = codec.width; height = codec.height;
                synchronized (ready) { ready.add(new Leaf(p, n++)); }
            }
        } catch (IOException | RuntimeException e) { failed = true; LogUtils.getLogger().warn("[floodborn] cena {} nao abriu: {}", name, e.toString()); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    private ResourceLocation file(String end) { return ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cenas/" + name + end); }

    /** Ha quadro para mostrar. */
    boolean live() { return afterAt >= 0; }
    boolean failed() { return failed; }
    /** Adianta a primeira folha antes de a cena entrar. */
    void warm() { if (afterAt < 0) step(0); }

    // ---- Desenho -------------------------------------------------------------------------------------------------------------------

    /** Poe na placa o par de quadros em volta deste instante. */
    private void step(float at) {
        int want = (int) at + 1;
        while (afterAt < want) {
            Leaf l; boolean more;
            synchronized (ready) { l = ready.poll(); more = !ready.isEmpty(); ready.notifyAll(); }
            if (l == null) { if (ended && beforeAt != afterAt) { swap(); beforeAt = afterAt; } return; }
            // Atrasado: pula o que ja passou sem mandar para a placa.
            if (l.number < want - 1 && more) continue;
            swap(); beforeAt = afterAt; upload(l); afterAt = l.number;
        }
    }
    private void swap() { int t = before; before = after; after = t; }

    /** Uma folha so: Y em cima, Cb e Cr lado a lado embaixo. */
    private void upload(Leaf l) {
        int w = stride, h = rows * 3 / 2;
        if (page == null) page = MemoryUtil.memAlloc(w * h);
        page.clear();
        page.put(l.picture.y);
        for (int y = 0, half = w / 2; y < rows / 2; y++) { page.put(l.picture.cb, y * half, half); page.put(l.picture.cr, y * half, half); }
        page.flip();
        boolean born = after == 0;
        if (born) after = GlStateManager._genTexture();
        GlStateManager._activeTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
        GlStateManager._bindTexture(after);
        GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, 0);
        for (int k : new int[]{GL11.GL_UNPACK_ROW_LENGTH, GL11.GL_UNPACK_SKIP_PIXELS, GL11.GL_UNPACK_SKIP_ROWS}) GlStateManager._pixelStore(k, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 1);
        if (born) {
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR); GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE); GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_R8, w, h, 0, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE, page);
        } else GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, w, h, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE, page);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
        kept.add(l.picture);
        // O leitor ainda consulta os dois ultimos quadros de referencia: a folha so volta a ser usada bem depois.
        if (kept.size() > 6) synchronized (ready) { spare.add(kept.poll()); }
    }
    private final ArrayDeque<FbReelCodec.Picture> kept = new ArrayDeque<>();

    /** Cobre a tela inteira. seconds conta do comeco da cena; zoom 1 mostra o quadro todo. */
    void draw(GuiGraphics g, float seconds, float zoom, float light, float a) {
        float at = Math.max(0, seconds * FPS);
        if (!closed) step(at);
        if (afterAt < 0 || shader == null || a <= 0) return;
        g.flush();
        var win = Minecraft.getInstance().getWindow();
        float wide = win.getWidth() / (float) Math.max(1, win.getHeight()), film = width / (float) height;
        crop(wide, film, zoom);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> shader);
        RenderSystem.setShaderTexture(0, beforeAt < 0 ? after : before);
        RenderSystem.setShaderTexture(1, after);
        shader.safeGetUniform("Crop").set(cropX, cropY);
        shader.safeGetUniform("Sheet").set((float) stride, (float) rows, (float) width, (float) height);
        shader.safeGetUniform("Fade").set(light, a, afterAt - beforeAt <= 0 ? 1 : Math.clamp((at - beforeAt) / (afterAt - beforeAt), 0, 1));
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        b.addVertex(-1, -1, 0); b.addVertex(1, -1, 0); b.addVertex(1, 1, 0); b.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }
    private float cropX = 1, cropY = 1;
    /** Preenche a tela sem esticar: sobra cortada dos lados ou em cima. */
    private void crop(float wide, float film, float zoom) { cropX = Math.min(1, wide / film) / zoom; cropY = Math.min(1, film / wide) / zoom; }

    /** A camera deste instante, em blocos do navio: olho, frente, cima, abertura (o resto do trio e zero) e direcao do sol. Nula se a cena ainda nao abriu. */
    float[] view(float seconds) {
        var all = marks; if (all.length == 0 || afterAt < 0 || all[0].length < 15) return null;
        float at = Math.max(0, seconds * FPS); int i = (int) at; if (loop) i %= all.length; i = Math.min(i, all.length - 1);
        int j = loop ? (i + 1) % all.length : Math.min(i + 1, all.length - 1); float k = at - (int) at;
        var o = new float[15]; for (int n = 0; n < 15; n++) o[n] = all[i][n] + (all[j][n] - all[i][n]) * k;
        return o;
    }
    float[] crop() { return new float[]{cropX, cropY}; }

    @Override public void close() {
        closed = true; synchronized (ready) { ready.clear(); spare.clear(); ready.notifyAll(); }
        kept.clear();
        if (before != 0) GlStateManager._deleteTexture(before);
        if (after != 0) GlStateManager._deleteTexture(after);
        before = after = 0; beforeAt = afterAt = -1;
        if (page != null) { MemoryUtil.memFree(page); page = null; }
    }

    @EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent static void shaders(RegisterShadersEvent e) throws IOException { e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cena"), DefaultVertexFormat.POSITION), s -> shader = s); }
    }
}
