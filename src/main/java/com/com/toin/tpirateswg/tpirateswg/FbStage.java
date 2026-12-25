package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Tela final dentro do jogo: um galeao de verdade aparece no mar, so no jogo de quem assiste, e as pessoas posam nele com a luz, a sombra e a profundidade do proprio jogo.
 * O servidor nao fica sabendo; no fim cada bloco volta ao que era. As cameras sao as mesmas das cenas gravadas.
 */
final class FbStage {
    private record Put(BlockPos pos, BlockState state, CompoundTag data) {}
    /** Quanto do casco fica dentro da agua. */
    private static final int DRAFT = 2, PER_TICK = 500;
    private static final ArrayDeque<Put> TODO = new ArrayDeque<>();
    private static final Map<BlockPos, Put> BEFORE = new HashMap<>();
    private static final Map<String, float[][]> PATHS = new HashMap<>();
    /** Por identidade: o jogo compara entidades pelo numero, e o numero muda aqui. */
    private static final Map<Player, ItemStack> HELD = new java.util.IdentityHashMap<>();
    private static BlockPos base; private static ClientLevel where; private static BlockPos wheel;
    private static long clock = -1; private static float rain, thunder;
    private static TextureTarget still; private static boolean kept;

    private FbStage() {}

    static boolean up() { return base != null; }
    static boolean ready() { return base != null && TODO.isEmpty(); }

    // ---- Navio ---------------------------------------------------------------------------------------------------------------------

    /** Escolhe um pedaco de mar carregado perto da pessoa e poe o navio na fila. Falso: melhor usar as cenas gravadas. */
    static boolean raise() {
        clear();
        var mc = Minecraft.getInstance(); var l = mc.level; if (l == null || mc.player == null || l.dimension() != Level.OVERWORLD) { why("fora do mar"); return false; }
        CompoundTag ship;
        try (var in = mc.getResourceManager().open(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cenas/galeao.nbt"))) { ship = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()); }
        catch (java.io.IOException | RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] sem navio para a tela final: {}", e.toString()); return false; }
        var size = ship.getList("size", 3); int sx = size.getInt(0), sy = size.getInt(1), sz = size.getInt(2);
        var at = place(l, mc.player.blockPosition(), sx, sz, mc.options.getEffectiveRenderDistance() * 16); if (at == null) { why("sem mar livre carregado"); return false; }
        var blocks = l.holderLookup(Registries.BLOCK); var kinds = new ArrayList<BlockState>(); int lost = 0;
        for (var p : ship.getList("palette", 10)) { var c = (CompoundTag) p; var s = NbtUtils.readBlockState(blocks, c); if (s.isAir() && !c.getString("Name").endsWith("air")) lost++; kinds.add(s); }
        if (lost > 6) { why(lost + " blocos do navio nao existem aqui"); return false; }
        var full = new HashMap<BlockPos, Put>();
        for (var b : ship.getList("blocks", 10)) { var c = (CompoundTag) b; var p = c.getList("pos", 3); var pos = at.offset(p.getInt(0), p.getInt(1), p.getInt(2)); var s = kinds.get(c.getInt("state")); if (!s.isAir()) full.put(pos, new Put(pos, s, c.contains("nbt") ? furled(s, c.getCompound("nbt")) : null)); if (s.getBlock().getDescriptionId().endsWith("deck_wheel")) wheel = pos; }
        // Em volta fica so mar e ceu, mesmo que ali houvesse outra coisa.
        int sea = at.getY() + DRAFT;
        for (var p : BlockPos.betweenClosed(at.offset(-2, 0, -4), at.offset(sx + 1, sy, sz + 1))) {
            if (full.containsKey(p)) continue; var now = l.getBlockState(p); if (now.isAir() || p.getY() < sea && !now.getFluidState().isEmpty()) continue;
            var pos = p.immutable(); full.put(pos, new Put(pos, (pos.getY() < sea ? Blocks.WATER : Blocks.AIR).defaultBlockState(), null));
        }
        // De baixo para cima, para nada aparecer solto.
        full.values().stream().sorted(java.util.Comparator.comparingInt(p -> p.pos.getY())).forEach(TODO::add);
        base = at; where = l; return true;
    }

    /** A vela da proa fica enrolada e reta em cima do gurupes, onde a pessoa pisa: aberta, ela taparia quem posa la. */
    private static CompoundTag furled(BlockState s, CompoundTag t) { if (s.getBlock().getDescriptionId().endsWith("bowsprit") && t.contains("Hung")) { t = t.copy(); t.putInt("Opening", 0); t.putInt("Target", 0); t.putInt("Angle", 0); t.putInt("TrimTarget", 0); } return t; }
    private static void why(String s) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] tela final dentro do jogo: {}", s); }

    private static BlockPos place(ClientLevel l, BlockPos me, int sx, int sz, int far) {
        int y = l.getSeaLevel() - DRAFT; BlockPos best = null; double least = 1500;
        for (int r = 40; r <= Math.max(56, far - 40) && r <= 112; r += 8) for (int k = 0; k < 16; k++) {
            int x = me.getX() + (int) (r * Math.cos(k * Math.PI / 8)) - sx / 2, z = me.getZ() + (int) (r * Math.sin(k * Math.PI / 8)) - sz / 2;
            double cost = r * .15; boolean loaded = true;
            // Conta o que ha acima do mar no lugar do navio e, valendo menos, no horizonte que as cameras mostram.
            for (int dx = -24; dx <= sx + 48 && loaded; dx += 4) for (int dz = -16; dz <= sz + 40; dz += 4) {
                boolean hull = dx > -5 && dx < sx + 5 && dz > -6 && dz < sz + 6;
                if (!l.getChunkSource().hasChunk(x + dx >> 4, z + dz >> 4)) { if (hull) { loaded = false; break; } cost += .4; continue; }
                int high = l.getHeight(Heightmap.Types.MOTION_BLOCKING, x + dx, z + dz) - l.getSeaLevel(); if (high > 0) cost += Math.min(high, 12) * (hull ? 6 : .5);
            }
            if (loaded && cost < least) { least = cost; best = new BlockPos(x, y, z); }
        }
        com.mojang.logging.LogUtils.getLogger().info("[floodborn] tela final: navio em {}, custo {}", best, least);
        return best;
    }

    static void tick() {
        if (base == null) return;
        if (Minecraft.getInstance().level != where) { drop(); return; }
        for (int i = 0; i < PER_TICK && !TODO.isEmpty(); i++) set(TODO.poll(), true);
    }
    private static void set(Put p, boolean save) {
        try {
            if (save && !BEFORE.containsKey(p.pos)) { var old = where.getBlockEntity(p.pos); BEFORE.put(p.pos, new Put(p.pos, where.getBlockState(p.pos), old == null ? null : old.saveWithFullMetadata(where.registryAccess()))); }
            where.setBlock(p.pos, p.state, 2 | 16);
            if (p.data != null) { var e = where.getBlockEntity(p.pos); if (e != null) e.loadWithComponents(p.data, where.registryAccess()); }
        } catch (RuntimeException e) { com.mojang.logging.LogUtils.getLogger().debug("[floodborn] bloco da tela final", e); }
    }

    /** Devolve o mar como estava. */
    static void clear() {
        if (base != null && where == Minecraft.getInstance().level) { TODO.clear(); BEFORE.values().stream().sorted(java.util.Comparator.comparingInt((Put p) -> p.pos.getY()).reversed()).forEach(p -> set(p, false)); calm(); }
        drop();
    }
    private static void drop() { HELD.forEach((d, i) -> d.setItemSlot(EquipmentSlot.MAINHAND, i)); for (var d : HELD.keySet()) if (d.level() == Minecraft.getInstance().level && Minecraft.getInstance().level != null) Minecraft.getInstance().level.removeEntity(d.getId(), net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); HELD.clear(); TODO.clear(); BEFORE.clear(); base = null; where = null; wheel = null; clock = -1; }
    static void close() { clear(); if (still != null) { still.destroyBuffers(); still = null; } kept = false; }

    /** Se o pedaco do navio em volta das pessoas desta cena ja foi montado para desenhar. */
    static boolean built(List<FbCast.Actor> here, boolean waited) {
        var draw = Minecraft.getInstance().levelRenderer; if (!waited && !draw.hasRenderedAllSections()) return false;
        for (var a : here) { var s = a.spot(); if (!draw.isSectionCompiled(base.offset(Mth.floor(s.x()), Mth.floor(s.y()) - 1, Mth.floor(s.z())))) return false; }
        return true;
    }

    /** Para entender um navio que demora: o que ja foi montado e a fila de quem monta. */
    static String state(List<FbCast.Actor> here) {
        var draw = Minecraft.getInstance().levelRenderer; var o = new StringBuilder("fila vazia " + draw.hasRenderedAllSections());
        for (var a : here) { var s = a.spot(); var p = base.offset(Mth.floor(s.x()), Mth.floor(s.y()) - 1, Mth.floor(s.z())); o.append(" | ").append(p.toShortString()).append(' ').append(where.getBlockState(p).getBlock()).append(" montado ").append(draw.isSectionCompiled(p)).append(" carregado ").append(where.getChunkSource().hasChunk(p.getX() >> 4, p.getZ() >> 4)); }
        int yes = 0, all = 0; for (var p : BlockPos.betweenClosed(base, base.offset(12, 29, 46))) if ((p.getX() & 15) == 8 && (p.getY() & 15) == 8 && (p.getZ() & 15) == 8) { all++; if (draw.isSectionCompiled(p)) yes++; }
        o.append(" | pedacos ").append(yes).append('/').append(all).append(" camera ").append(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
        try { var w = Class.forName("net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer").getMethod("instance").invoke(null); o.append(" | ").append(w.getClass().getMethod("getDebugStrings").invoke(w)); } catch (ReflectiveOperationException | LinkageError e) { o.append(" | sem sodium"); }
        return o.toString();
    }

    // ---- Luz -------------------------------------------------------------------------------------------------------------------------

    /** Hora de cada cena, em tiques do dia. */
    static final Map<String, Long> HOURS = new HashMap<>(Map.of("proa", 23900L, "leme", 23850L, "canhao", 12000L, "mastro", 12000L, "reis", 11950L, "frota", 11950L));
    static void light(String scene) {
        if (where == null) return;
        if (clock < 0) { clock = where.getDayTime(); rain = where.getRainLevel(1); thunder = where.getThunderLevel(1); }
        where.setDayTime(where.getDayTime() / 24000 * 24000 + HOURS.getOrDefault(scene, 23700L)); where.setRainLevel(0); where.setThunderLevel(0);
    }
    static void calm() { if (clock >= 0 && where != null) { where.setDayTime(clock); where.setRainLevel(rain); where.setThunderLevel(thunder); } clock = -1; }

    // ---- Camera ------------------------------------------------------------------------------------------------------------------------

    /** O caminho da camera gravado com a cena: olho, frente, cima, abertura e sol. */
    static float[] path(String scene, float seconds, boolean loop) {
        var all = PATHS.computeIfAbsent(scene, k -> {
            try (var in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "cenas/" + k + ".txt"))) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(l -> { var p = l.trim().split("[ ,]+"); var f = new float[p.length - 1]; for (int i = 0; i < f.length; i++) f[i] = Float.parseFloat(p[i + 1]); return f; }).toArray(float[][]::new);
            } catch (java.io.IOException | RuntimeException e) { return new float[0][]; }
        });
        if (all.length == 0 || all[0].length < 15) return null;
        float at = Math.max(0, seconds * FbReel.FPS); int i = (int) at; if (loop) i %= all.length; i = Math.min(i, all.length - 1); int j = loop ? (i + 1) % all.length : Math.min(i + 1, all.length - 1);
        var o = new float[15]; for (int n = 0; n < 15; n++) o[n] = Mth.lerp(at - (int) at, all[i][n], all[j][n]); return o;
    }
    static SmpTalkClient.Shot shot(float[] c) {
        return new SmpTalkClient.Shot(new Vec3(base.getX() + c[0], base.getY() + c[1], base.getZ() + c[2]), (float) Math.toDegrees(Math.atan2(-c[3], c[5])), (float) -Math.toDegrees(Math.asin(Mth.clamp(c[4], -1, 1))));
    }

    // ---- Pessoas -----------------------------------------------------------------------------------------------------------------------

    /** Poe cada pessoa no seu lugar, no mundo de verdade; quem nao aparece nesta cena espera no porao. */
    static void people(List<FbCast.Actor> here, List<? extends Player> all, String scene, float time) {
        if (base == null || where == null) return;
        for (var p : all) if (p != null && !HELD.containsKey(p)) { p.setId(-770_000 - HELD.size()); HELD.put(p, p.getMainHandItem().copy()); stand(p, 6.5, 1.2, 20, 0); where.addEntity(p); }
        for (var p : all) if (p != null && here.stream().noneMatch(a -> a.doll() == p)) stand(p, 6.5, 1.2, 20, 0);
        for (var a : here) {
            var d = a.doll(); var s = a.spot(); float up = FbCast.hop(s, time);
            FbPose.hold(d.getUUID(), s.hop() > 0 && up < .12f ? "pe" : s.body(), a.arms());
            var item = FbCast.HOLDS.contains(a.arms()) ? HELD.get(d) : ItemStack.EMPTY; if (d.getMainHandItem() != item) d.setItemSlot(EquipmentSlot.MAINHAND, item);
            stand(d, s.x(), s.y() + up, s.z(), s.yaw()); seen(d);
            d.yHeadRot = d.yHeadRotO = s.yaw() + 5 * Mth.sin((time + (d.getUUID().hashCode() & 63)) * .04f);
        }
        // O timao do Sable Seas ja sabe por as maos de quem pilota nos punhos da roda.
        if (wheel != null && where.getBlockEntity(wheel) != null) {
            int hand = scene.equals("leme") && !here.isEmpty() ? here.getFirst().doll().getId() : -1;
            if (hand != helm) { helm = hand; var t = new CompoundTag(); t.putInt("DeckOperator", hand); try { where.getBlockEntity(wheel).handleUpdateTag(t, where.registryAccess()); } catch (RuntimeException e) { com.mojang.logging.LogUtils.getLogger().warn("[floodborn] timao da tela final: {}", e.toString()); } }
        }
    }
    private static int helm = -1;
    private static java.lang.reflect.Method timeout; private static boolean looked;
    /** O EntityCulling esconde quem estava fora da tela ate conferir de novo: no corte de cena, isso some com a pessoa por um instante. */
    private static void seen(Player d) {
        if (!looked) { looked = true; try { timeout = d.getClass().getMethod("setTimeout"); } catch (NoSuchMethodException e) { timeout = null; } }
        if (timeout != null) try { timeout.invoke(d); } catch (ReflectiveOperationException e) { timeout = null; }
    }
    private static void stand(Player d, double x, double y, double z, float yaw) {
        d.setPos(base.getX() + x, base.getY() + y, base.getZ() + z); d.xo = d.xOld = d.getX(); d.yo = d.yOld = d.getY(); d.zo = d.zOld = d.getZ();
        d.yBodyRot = d.yBodyRotO = d.yHeadRot = d.yHeadRotO = d.yRotO = yaw; d.setYRot(yaw); d.setXRot(-3); d.xRotO = -3; d.setOnGround(true);
    }

    /** Sem shader, um calor de sol baixo por cima da cena: so soma luz, mais forte no alto. */
    static void glow(GuiGraphics g, int w, int h, float a) {
        if (a <= .01f || SmpLodClient.shaderpack()) return;
        g.flush(); RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE); RenderSystem.disableDepthTest(); RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
        var m = g.pose().last().pose(); var b = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
        b.addVertex(m, 0, h, 0).setColor(1, .55f, .22f, .07f * a); b.addVertex(m, w, h, 0).setColor(1, .55f, .22f, .07f * a); b.addVertex(m, w, 0, 0).setColor(1, .6f, .28f, .2f * a); b.addVertex(m, 0, 0, 0).setColor(1, .6f, .28f, .2f * a);
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(b.buildOrThrow()); RenderSystem.defaultBlendFunc(); RenderSystem.enableDepthTest();
    }

    // ---- Troca de cena ------------------------------------------------------------------------------------------------------------------

    /** Guarda o que esta na tela, para a cena que sai continuar inteira enquanto a proxima entra. */
    static void keep() {
        var main = Minecraft.getInstance().getMainRenderTarget();
        if (still == null) still = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX); else if (still.width != main.width || still.height != main.height) still.resize(main.width, main.height, Minecraft.ON_OSX);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId); GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, still.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(true); kept = true;
    }
    static void last(GuiGraphics g, int w, int h, float a) {
        if (!kept || a <= .01f) return;
        g.flush(); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableDepthTest(); RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader); RenderSystem.setShaderTexture(0, still.getColorTextureId());
        var m = g.pose().last().pose(); var b = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
        b.addVertex(m, 0, h, 0).setUv(0, 0).setColor(1, 1, 1, a); b.addVertex(m, w, h, 0).setUv(1, 0).setColor(1, 1, 1, a); b.addVertex(m, w, 0, 0).setUv(1, 1).setColor(1, 1, 1, a); b.addVertex(m, 0, 0, 0).setUv(0, 1).setColor(1, 1, 1, a);
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(b.buildOrThrow()); RenderSystem.enableDepthTest();
    }
}
