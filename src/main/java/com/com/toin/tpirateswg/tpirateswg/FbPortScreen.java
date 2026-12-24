package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

/** Balcao do porto: o navio gira sobre a agua, os numeros ao lado e a compra em dois toques. */
final class FbPortScreen extends Screen {
    private static final String[] TABS = {"Pequeno", "Médio", "Grande", "Oferta"};
    private static final Map<Integer, Hull> HULLS = new HashMap<>();
    private CompoundTag data;
    private long opened = System.currentTimeMillis();
    private int slot;
    private float age, turn = 35, tilt = 20, shown, zoom = 1, sure;
    private boolean drag;
    private final float[] lift = new float[5];

    FbPortScreen(CompoundTag data) { super(Component.literal("Porto")); this.data = data; }

    void refresh(CompoundTag t) { data = t; opened = System.currentTimeMillis(); }

    @Override public boolean isPauseScreen() { return false; }
    @Override protected void renderBlurredBackground(float partial) {}
    @Override protected void init() { drop(); ask(); }
    @Override public void removed() { drop(); }

    private static void drop() { HULLS.values().forEach(Hull::close); HULLS.clear(); }
    private CompoundTag offer(int i) { return data.getList("l", Tag.TAG_COMPOUND).getCompound(i); }
    private boolean has(int i) { return !offer(i).getString("id").isEmpty(); }
    private void ask() { if (has(slot) && !HULLS.containsKey(slot)) FbNet.up("porto_casco", FbNet.tag("s", slot)); }

    static void hull(CompoundTag t) {
        if (!(Minecraft.getInstance().screen instanceof FbPortScreen)) return;
        var old = HULLS.put(t.getInt("s"), new Hull(t));
        if (old != null) old.close();
    }

    private void pick(int i) {
        if (i == slot || !has(i)) return;
        slot = i; shown = 0; sure = 0;
        FbDraw.sound(SoundEvents.BOOK_PAGE_TURN, 1.1f, .8f);
        ask();
    }

    void look(int i) { pick(i); }

    // ---- Desenho ------------------------------------------------------------------------------------------------

    private float panel() { return width * .62f; }
    private float tabW() { return Math.min(92, (width - 40) / 4f); }
    private float tabX(int i) { return width / 2f + (i - 2) * tabW(); }
    private float tabY() { return height - 34; }
    private float buyY() { return height - 74; }
    private float buyW() { return Math.min(150, width - panel() - 16); }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        age += partial;
        if (!drag) turn += partial * .45f;
        sure = Math.max(0, sure - partial);
        float in = FbDraw.ease(age / 10);
        int half = Math.round(height * .6f);
        g.fillGradient(0, 0, width, half, SmpQuestHud.alpha(0x0B1526, .97f * in), SmpQuestHud.alpha(0x1C4258, .95f * in));
        g.fillGradient(0, half, width, height, SmpQuestHud.alpha(0x1C4258, .95f * in), SmpQuestHud.alpha(0x0A1A2A, .98f * in));
        FbDraw.glow(g, panel() * .5f, height * .5f, height * .55f, 0x6FC4D8, .28f * in);
        var o = offer(slot);
        var hull = HULLS.get(slot);
        if (hull != null) {
            shown = Math.min(1, shown + partial / 9);
            float grow = FbDraw.ease(shown);
            g.flush();
            hull.draw(g.pose(), panel() * .5f, height * .56f, Math.min(panel() * .92f, height * 1.05f) * zoom * (.86f + .14f * grow), turn, tilt, age, grow);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        } else if (has(slot)) FbDraw.spin(g, "anel", panel() * .5f, height * .5f, 26, age * 9, FbDraw.CREAM, .7f * in);
        FbDraw.image(g, "vinheta", 0, 0, width, height, 0, .55f * in);

        FbDraw.text(g, "Porto da Capital", FbDraw.PIRATE, 14, 9, 1.25f, FbDraw.GOLD, in, true);
        String cash = FbMoney.text(FbMoney.count(minecraft.player));
        FbDraw.text(g, cash, FbDraw.BOOK, width - 14 - FbDraw.width(cash, FbDraw.BOOK), 11, 1, FbDraw.CREAM, in, true);
        if (has(slot)) sheet(g, o, mx, my, in, partial);
        for (int i = 0; i < 4; i++) {
            boolean on = i == slot, over = FbDraw.over(mx, my, tabX(i), tabY(), tabW() - 4, 26) && has(i);
            lift[i] += ((on ? 1 : over ? .5f : 0) - lift[i]) * Math.min(1, .3f * partial);
            float a = in * (has(i) ? 1 : .35f), ty = tabY() - 3 * lift[i], mid = tabX(i) + tabW() / 2 - 2;
            FbDraw.rect(g, tabX(i), ty, tabX(i) + tabW() - 4, ty + 26, SmpQuestHud.alpha(FbFx.mix(0x0E1C2B, i == 3 ? 0x6A3B22 : 0x24556B, lift[i]), .85f * a));
            FbDraw.rect(g, tabX(i), ty, tabX(i) + tabW() - 4, ty + 1, SmpQuestHud.alpha(FbFx.mix(0x5E7A84, FbDraw.GOLD, lift[i]), a));
            FbDraw.center(g, TABS[i], FbDraw.PIRATE, mid, ty + 4, 1, on ? FbDraw.GOLD : FbDraw.CREAM, a, true);
            if (has(i)) FbDraw.center(g, FbMoney.text(offer(i).getInt("p")), FbDraw.BOOK, mid, ty + 16, .72f, 0xA9C3CB, a, false);
        }
    }

    private void sheet(GuiGraphics g, CompoundTag o, int mx, int my, float in, float partial) {
        float x = panel(), y = height * .16f, w = width - x - 14;
        if (slot == 3) FbDraw.text(g, "Só por " + FbPowers.hours(Math.max(0, data.getLong("fim") - (System.currentTimeMillis() - opened))), FbDraw.SLANT, x, y - 17, 1, 0xF0A35C, in, true);
        String name = o.getString("n");
        float s = Math.min(2, w / Math.max(1, FbDraw.width(name, FbDraw.PIRATE)));
        FbDraw.text(g, name, FbDraw.PIRATE, x, y, s, FbDraw.CREAM, in, true);
        y += 11 * s + 5;
        FbDraw.wrap(g, o.getString("t"), FbDraw.BOOK, x, y, (int) w, 1, 10, 0xC9D8DC, in, false);
        y += FbDraw.lines(o.getString("t"), FbDraw.BOOK, (int) w) * 10 + 8;
        String[][] rows = {{"Velas", o.getInt("v") + (o.getInt("v") == 1 ? " vela" : " velas") + " (" + o.getInt("a") + " m²)"}, {"Comprimento", o.getInt("c") + " blocos"}, {"Largura", o.getInt("l") + " blocos"},
                {"Casco", String.format(java.util.Locale.GERMANY, "%,d", o.getInt("b")) + " blocos"}};
        for (var r : rows) {
            if (y > buyY() - 42) break;
            FbDraw.text(g, r[0], FbDraw.SLANT, x, y, 1, 0x8FB2BC, in, true);
            FbDraw.text(g, r[1], FbDraw.BOOK, x + w - FbDraw.width(r[1], FbDraw.BOOK), y, 1, FbDraw.CREAM, in, true);
            FbDraw.rect(g, x, y + 10.5f, x + w, y + 11, SmpQuestHud.alpha(0x8FB2BC, .25f * in));
            y += 15;
        }
        y = buyY(); w = buyW();
        int price = o.getInt("p");
        long cash = FbMoney.count(minecraft.player);
        boolean rich = minecraft.player.isCreative() || cash >= price, over = rich && FbDraw.over(mx, my, x, y, w, 24);
        lift[4] += ((over ? 1 : 0) - lift[4]) * Math.min(1, .3f * partial);
        if (o.getInt("q") > price) {
            String was = FbMoney.text(o.getInt("q"));
            FbDraw.text(g, was, FbDraw.BOOK, x, y - 27, .85f, 0x9AA9AD, in, true);
            FbDraw.rect(g, x, y - 23.5f, x + FbDraw.width(was, FbDraw.BOOK) * .85f, y - 22.7f, SmpQuestHud.alpha(0xE07A5A, in));
        }
        FbDraw.text(g, FbMoney.text(price), FbDraw.WANTED, x, y - 17, 1.35f, FbDraw.GOLD, in, true);
        int fill = !rich ? 0x26323A : FbFx.mix(sure > 0 ? 0x8A4A22 : 0x6B4526, 0xA86A34, lift[4]);
        FbDraw.rect(g, x - 1, y - 1, x + w + 1, y + 25, SmpQuestHud.alpha(rich ? FbDraw.GOLD : 0x55656C, in * (.65f + .35f * lift[4])));
        FbDraw.rect(g, x, y, x + w, y + 24, SmpQuestHud.alpha(fill, in));
        FbDraw.rect(g, x, y, x + w, y + 1, SmpQuestHud.alpha(0xFFFFFF, .16f * in));
        FbDraw.center(g, !rich ? "Faltam " + FbMoney.brief(price - cash) : sure > 0 ? "Fechar negócio" : "Comprar", FbDraw.PIRATE, x + w / 2, y + 7, 1.15f, rich ? FbDraw.CREAM : 0x93A3AA, in, true);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < 4; i++) if (FbDraw.over(mx, my, tabX(i), tabY() - 3, tabW() - 4, 29)) { pick(i); return true; }
        if (has(slot) && FbDraw.over(mx, my, panel(), buyY(), buyW(), 24)) { deal(); return true; }
        drag = mx < panel();
        return true;
    }

    /** Primeiro toque arma o botao, o segundo fecha a compra. */
    void deal() {
        if (!minecraft.player.isCreative() && FbMoney.count(minecraft.player) < offer(slot).getInt("p")) { FbDraw.sound(SoundEvents.VILLAGER_NO, 1, .7f); return; }
        if (sure <= 0) { sure = 70; FbDraw.sound(SoundEvents.UI_BUTTON_CLICK.value(), .9f, .5f); return; }
        sure = 0;
        FbNet.up("porto_compra", FbNet.tag("s", slot, "id", offer(slot).getString("id")));
    }

    @Override public boolean mouseReleased(double mx, double my, int button) { drag = false; return true; }
    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) { if (drag) { turn += (float) dx * .8f; tilt = Mth.clamp(tilt + (float) dy * .5f, -5, 70); } return true; }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { zoom = Mth.clamp(zoom + (float) sy * .1f, .7f, 2.2f); return true; }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_A) { for (int i = slot - 1; i >= 0; i--) if (has(i)) { pick(i); break; } return true; }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_D) { for (int i = slot + 1; i < 4; i++) if (has(i)) { pick(i); break; } return true; }
        if (key == GLFW.GLFW_KEY_ENTER) { deal(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    // ---- Casco em miniatura ------------------------------------------------------------------------------------------

    static final class Hull implements BlockAndTintGetter {
        private final Map<BlockPos, BlockState> cells = new HashMap<>();
        private final Map<RenderType, VertexBuffer> mesh = new LinkedHashMap<>();
        private final List<int[]> cloth = new ArrayList<>();
        Direction bow;
        int line;
        boolean arrow, sea = true;
        private static final net.minecraft.resources.ResourceLocation WHITE = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "textures/misc/branco.png");
        private LevelLightEngine dark;
        private final int color;
        private final float cx, cy, cz, size;

        Hull(CompoundTag t) {
            var pal = new ArrayList<BlockState>();
            for (var s : t.getList("p", Tag.TAG_COMPOUND)) pal.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) s));
            int x = 0, y = 0, z = 0;
            for (int v : t.getIntArray("b")) {
                var at = new BlockPos(v & 127, v >> 7 & 127, v >> 14 & 127);
                cells.put(at, pal.get(v >>> 21));
                x = Math.max(x, at.getX()); y = Math.max(y, at.getY()); z = Math.max(z, at.getZ());
            }
            for (var c : t.getList("v", Tag.TAG_INT_ARRAY)) cloth.add(((IntArrayTag) c).getAsIntArray());
            bow = Direction.from2DDataValue(t.getInt("proa"));
            color = t.getInt("cor");
            line = t.getInt("linha");
            cx = (x + 1) / 2f; cy = (y + 1) / 2f; cz = (z + 1) / 2f;
            size = Math.max(y + 1, (float) Math.hypot(x + 1, z + 1) * .92f);
            build();
        }

        private void build() {
            var blocks = Minecraft.getInstance().getBlockRenderer();
            var memory = new HashMap<RenderType, ByteBufferBuilder>();
            var out = new LinkedHashMap<RenderType, BufferBuilder>();
            var rng = RandomSource.create();
            var pose = new PoseStack();
            for (var e : cells.entrySet()) {
                var s = e.getValue();
                if (s.getRenderShape() != RenderShape.MODEL) continue;
                var at = e.getKey();
                var model = blocks.getBlockModel(s);
                long seed = s.getSeed(at);
                rng.setSeed(seed);
                for (var type : model.getRenderTypes(s, rng, ModelData.EMPTY)) {
                    var layer = type == RenderType.translucent() || type == RenderType.tripwire() ? RenderType.cutout() : type;
                    var b = out.computeIfAbsent(layer, k -> new BufferBuilder(memory.computeIfAbsent(k, m -> new ByteBufferBuilder(1 << 18)), VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK));
                    pose.pushPose();
                    pose.translate(at.getX(), at.getY(), at.getZ());
                    rng.setSeed(seed);
                    blocks.getModelRenderer().tesselateBlock(this, model, s, at, pose, b, true, rng, seed, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
                    pose.popPose();
                }
            }
            out.forEach((type, b) -> {
                var data = b.build();
                if (data == null) return;
                var vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
                vb.bind();
                vb.upload(data);
                mesh.put(type, vb);
            });
            VertexBuffer.unbind();
            memory.values().forEach(ByteBufferBuilder::close);
        }

        void draw(PoseStack p, float x, float y, float wide, float turn, float tilt, float time, float a) {
            p.pushPose();
            p.translate(x, y, 400);
            float s = wide / size;
            p.scale(s, -s, s);
            p.mulPose(Axis.XP.rotationDegrees(tilt));
            p.mulPose(Axis.YP.rotationDegrees(turn));
            p.mulPose(Axis.ZP.rotationDegrees(1.4f * Mth.sin(time * .05f)));
            p.translate(-cx, -cy + .25f * Mth.sin(time * .04f), -cz);
            RenderSystem.enableDepthTest();
            float fog = RenderSystem.getShaderFogStart();
            RenderSystem.setShaderFogStart(1e9f);
            var view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(p.last().pose());
            mesh.forEach((type, vb) -> {
                type.setupRenderState();
                // A hora do mundo nao escurece a miniatura.
                RenderSystem.setShaderTexture(2, WHITE);
                var shader = RenderSystem.getShader();
                if (shader != null) {
                    if (shader.CHUNK_OFFSET != null) shader.CHUNK_OFFSET.set(0f, 0f, 0f);
                    vb.bind();
                    vb.drawWithShader(view, RenderSystem.getProjectionMatrix(), shader);
                }
                type.clearRenderState();
            });
            VertexBuffer.unbind();
            RenderSystem.setShaderFogStart(fog);
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            sails(p.last().pose(), time);
            if (sea) water(p.last().pose(), time, a);
            RenderSystem.enableCull();
            p.popPose();
        }

        /** Tamanho em blocos, para quem monta a propria camera. */
        float size() { return size; }

        /**
         * O mesmo casco visto por uma camera de verdade, com a agua no zero da altura e o centro do casco na origem. Virado, desenha o
         * reflexo: o que esta acima da agua aparece embaixo dela.
         */
        void sail(Matrix4f view, Matrix4f proj, float time, boolean mirrored) {
            var m = new Matrix4f(view);
            if (mirrored) m.scale(1, -1, 1);
            m.translate(-cx, -line - .55f, -cz);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            float fog = RenderSystem.getShaderFogStart();
            RenderSystem.setShaderFogStart(1e9f);
            if (mirrored) org.lwjgl.opengl.GL11.glFrontFace(org.lwjgl.opengl.GL11.GL_CW);
            mesh.forEach((type, vb) -> {
                type.setupRenderState();
                RenderSystem.setShaderTexture(2, WHITE);
                var shader = RenderSystem.getShader();
                if (shader != null) {
                    if (shader.CHUNK_OFFSET != null) shader.CHUNK_OFFSET.set(0f, 0f, 0f);
                    vb.bind();
                    vb.drawWithShader(m, proj, shader);
                }
                type.clearRenderState();
            });
            VertexBuffer.unbind();
            org.lwjgl.opengl.GL11.glFrontFace(org.lwjgl.opengl.GL11.GL_CCW);
            RenderSystem.setShaderFogStart(fog);
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            sails(m, time);
            RenderSystem.enableCull();
        }

        private void sails(Matrix4f m, float time) {
            if (cloth.isEmpty()) return;
            var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            int fx = bow.getStepX(), fz = bow.getStepZ(), n = 8;
            for (var c : cloth) for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) for (int k = 0; k < 4; k++) {
                float u = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) n, v = (j + (k >= 2 ? 1 : 0)) / (float) n;
                float full = Math.min(2.2f, c[3] * .17f) * (1 + .06f * Mth.sin(time * .07f + c[1]));
                float belly = .55f + full * Mth.sin(Mth.PI * u) * Mth.sin(Mth.PI * (.12f + .8f * v)), side = (u - .5f) * c[3];
                // Pano mais claro em cima, costura escura entre as tiras.
                float shade = 1.02f - .3f * v - .16f * Math.abs(u - .5f) - (i % 2 == 0 ? 0 : .035f);
                int r = Math.min(255, (int) ((color >> 16 & 255) * shade)), g = Math.min(255, (int) ((color >> 8 & 255) * shade)), l = Math.min(255, (int) ((color & 255) * shade));
                b.addVertex(m, c[0] + .5f + fx * belly + Math.abs(fz) * side, c[1] - v * c[4], c[2] + .5f + fz * belly + Math.abs(fx) * side).setColor(r, g, l, 255);
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
        }

        private void water(Matrix4f m, float time, float a) {
            var b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            float far = size * .72f;
            int rings = 14, arcs = 40;
            for (int i = 0; i < rings; i++) for (int j = 0; j < arcs; j++) for (int k = 0; k < 4; k++) {
                float d = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) rings, w = (j + (k >= 2 ? 1 : 0)) * Mth.TWO_PI / arcs, x = Mth.cos(w) * d * far, z = Mth.sin(w) * d * far;
                float wave = Mth.sin(x * .55f + time * .09f) * Mth.cos(z * .45f - time * .07f), crest = Mth.clamp(wave * .5f + .5f, 0, 1);
                float alpha = a * .82f * FbDraw.ease((1 - d) * 2.4f);
                b.addVertex(m, cx + x, line + .18f * wave - .1f, cz + z).setColor((int) Mth.lerp(crest, 22, 74), (int) Mth.lerp(crest, 92, 168), (int) Mth.lerp(crest, 128, 190), (int) (alpha * 255));
            }
            if (arrow) {
                // Seta dourada na agua, para onde a proa aponta.
                float dx = bow.getStepX(), dz = bow.getStepZ(), from = Math.abs(dx) * cx + Math.abs(dz) * cz + 1.5f, y = line + .5f, w = Math.max(1.2f, size * .05f);
                float[][] pts = {{from, .4f}, {from + 1.6f * w, .4f}, {from + 1.6f * w, -.4f}, {from, -.4f}, {from + 1.6f * w, 1}, {from + 3.2f * w, 0}, {from + 3.2f * w, 0}, {from + 1.6f * w, -1}};
                for (var q : pts) b.addVertex(m, cx + dx * q[0] - dz * q[1] * w, y, cz + dz * q[0] + dx * q[1] * w).setColor(255, 205, 96, (int) (a * 255));
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
        }

        /** Quanto a linha da agua fica abaixo do centro do desenho, para um dado tamanho na tela. */
        float sink(float wide) { return (cy - line) * wide / size; }
        void close() { mesh.values().forEach(VertexBuffer::close); mesh.clear(); }

        @Override public BlockState getBlockState(BlockPos p) { return cells.getOrDefault(p, Blocks.AIR.defaultBlockState()); }
        @Override public FluidState getFluidState(BlockPos p) { return Fluids.EMPTY.defaultFluidState(); }
        @Override public BlockEntity getBlockEntity(BlockPos p) { return null; }
        @Override public float getShade(Direction d, boolean shade) { return !shade ? 1 : switch (d) { case DOWN -> .55f; case UP -> 1; case NORTH, SOUTH -> .82f; default -> .66f; }; }
        @Override public LevelLightEngine getLightEngine() { var mc = Minecraft.getInstance();
            if (mc.level != null) return mc.level.getLightEngine();
            var self = this;
            return dark == null ? dark = new LevelLightEngine(new net.minecraft.world.level.chunk.LightChunkGetter() {
                @Override public net.minecraft.world.level.chunk.LightChunk getChunkForLighting(int x, int z) { return null; }
                @Override public net.minecraft.world.level.BlockGetter getLevel() { return self; }
            }, false, false) : dark; }
        @Override public int getBlockTint(BlockPos p, ColorResolver r) { var mc = Minecraft.getInstance(); return mc.level == null || mc.player == null ? 0x6FA04A : mc.level.getBlockTint(mc.player.blockPosition(), r); }
        @Override public int getBrightness(LightLayer l, BlockPos p) { return 15; }
        @Override public int getRawBrightness(BlockPos p, int dark) { return 15; }
        @Override public int getHeight() { return 384; }
        @Override public int getMinBuildHeight() { return -64; }
    }
}
