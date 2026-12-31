package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.BitSet;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Uma textura so com as cores de todos os pedacos montados. Cada um tem o seu quadro, devolvido quando ele sai de perto. */
final class SmpLodAtlas {
    private static final int SIDE = 2048, ROW = SIDE / SmpLodMesh.PAGE;
    private static final BitSet USED = new BitSet(ROW * ROW);
    private static int id;

    private SmpLodAtlas() {}

    static int texture() { return id; }

    static void clear() { USED.clear(); }

    static void free(int page) { if (page >= 0) USED.clear(page); }

    static float x(int page) { return page % ROW * SmpLodMesh.PAGE; }

    static float y(int page) { return page / ROW * SmpLodMesh.PAGE; }

    /** Quadro livre, ou -1 se acabou: o pedaco espera outro sair. */
    static int take() {
        int page = USED.nextClearBit(0);
        if (page >= ROW * ROW) return -1;
        USED.set(page);
        return page;
    }

    static void upload(int page, ByteBuffer[] sizes) {
        if (id == 0) {
            id = GlStateManager._genTexture();
            RenderSystem.bindTexture(id);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, SmpLodMesh.MIPS - 1);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST_MIPMAP_NEAREST);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            for (int m = 0; m < SmpLodMesh.MIPS; m++) GlStateManager._texImage2D(GL11.GL_TEXTURE_2D, m, GL11.GL_RGBA8, SIDE >> m, SIDE >> m, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, null);
        } else RenderSystem.bindTexture(id);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
        for (int m = 0; m < sizes.length; m++)
            GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, m, (int) x(page) >> m, (int) y(page) >> m, SmpLodMesh.PAGE >> m, SmpLodMesh.PAGE >> m, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, sizes[m]);
    }
}
