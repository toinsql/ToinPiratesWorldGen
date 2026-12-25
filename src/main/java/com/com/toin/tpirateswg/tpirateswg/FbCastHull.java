package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A forma do galeao que foi filmado, sem cor nenhuma: serve para as pessoas da cena gravada passarem por tras do timao, do mastro e das grades. */
final class FbCastHull {
    private static VertexBuffer shape;
    private static boolean tried;
    private FbCastHull() {}

    static void close() { if (shape != null) shape.close(); shape = null; tried = false; }

    /** Desenha com a matriz que estiver valendo; quem chama ja desligou a cor. Falso: sem forma, valem as caixas do elenco. */
    static boolean draw() {
        if (!tried) { tried = true; try { build(); } catch (java.io.IOException | RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] forma do navio da tela final: {}", e.toString()); } }
        if (shape == null) return false;
        shape.bind();
        shape.drawWithShader(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix(), com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix(), net.minecraft.client.renderer.GameRenderer.getPositionShader());
        VertexBuffer.unbind(); return true;
    }

    private static void build() throws java.io.IOException {
        var mc = Minecraft.getInstance(); CompoundTag ship;
        try (var in = mc.getResourceManager().open(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cenas/galeao.nbt"))) { ship = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()); }
        var kinds = new java.util.ArrayList<BlockState>(); var known = mc.level.holderLookup(Registries.BLOCK);
        for (var p : ship.getList("palette", 10)) kinds.add(NbtUtils.readBlockState(known, (CompoundTag) p));
        var all = new HashMap<BlockPos, BlockState>();
        for (var b : ship.getList("blocks", 10)) { var c = (CompoundTag) b; var p = c.getList("pos", 3); var s = kinds.get(c.getInt("state")); if (!s.isAir()) all.put(new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)), s); }
        if (all.isEmpty()) return;
        var out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION); var luck = RandomSource.create(); var models = mc.getBlockRenderer();
        for (var e : all.entrySet()) {
            var pos = e.getKey(); var s = e.getValue(); String name = s.getBlock().getDescriptionId();
            if (name.endsWith("deck_wheel")) wheel(out, pos, s);
            // Desenho vazado (escada, enxarcia, vidro) taparia mais do que se ve.
            if (name.endsWith("ladder") || name.contains("ratline") || name.contains("glass")) continue;
            var model = models.getBlockModel(s);
            for (int i = 0; i < 7; i++) {
                var side = i == 6 ? null : Direction.values()[i];
                if (side != null) { var next = all.get(pos.relative(side)); if (next != null && next.canOcclude() && next.isCollisionShapeFullBlock(mc.level, BlockPos.ZERO)) continue; }
                luck.setSeed(42);
                for (var q : model.getQuads(s, side, luck, ModelData.EMPTY, null)) { var v = q.getVertices(); int step = v.length / 4; for (int k = 0; k < 4; k++) out.addVertex(pos.getX() + Float.intBitsToFloat(v[k * step]), pos.getY() + Float.intBitsToFloat(v[k * step + 1]), pos.getZ() + Float.intBitsToFloat(v[k * step + 2])); }
            }
        }
        shape = new VertexBuffer(VertexBuffer.Usage.STATIC); shape.bind(); shape.upload(out.buildOrThrow()); VertexBuffer.unbind();
    }

    /** O timao do Sable Seas e desenhado a parte, com a roda parada no meio. */
    private static void wheel(BufferBuilder out, BlockPos pos, BlockState s) {
        var face = s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var m = new Matrix4f().translate(pos.getX() + .5f, pos.getY() + 1.12f, pos.getZ() + .5f).rotateY((float) Math.toRadians(-face.toYRot())).translate(0, 0, .42f);
        box(out, m, 0, -.59f, -.41f, .30f, 1.05f, .31f); box(out, m, 0, -1.03f, -.41f, .65f, .18f, .63f); box(out, m, 0, 0, -.26f, .28f, .28f, .66f); box(out, m, 0, 0, 0, .19f, .19f, .19f);
        for (int i = 0; i < 16; i++) {
            box(out, m, 0, .44f, 0, .19f, .11f, .11f);
            if (i % 2 == 0) { box(out, m, 0, .30f, 0, .048f, .61f, .048f); box(out, m, 0, .56f, 0, .08f, .145f, .08f); }
            m.rotateZ((float) Math.toRadians(22.5));
        }
    }
    private static void box(BufferBuilder out, Matrix4f m, float x, float y, float z, float w, float h, float d) {
        var v = new Vector3f[8]; for (int i = 0; i < 8; i++) v[i] = m.transformPosition(new Vector3f(x + ((i & 1) == 0 ? -w : w) / 2, y + ((i & 2) == 0 ? -h : h) / 2, z + ((i & 4) == 0 ? -d : d) / 2));
        for (int i : new int[]{0, 1, 3, 2, 4, 5, 7, 6, 0, 1, 5, 4, 2, 3, 7, 6, 0, 2, 6, 4, 1, 3, 7, 5}) out.addVertex(v[i].x, v[i].y, v[i].z);
    }
}
