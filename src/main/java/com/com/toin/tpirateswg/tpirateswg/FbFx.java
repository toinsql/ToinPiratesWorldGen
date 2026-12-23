package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.FbPerson.Role;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

/** Desenhos dentro do mundo: olhos sobre quem desconfia, pegadas, arco do canhao e marcas de lugares. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbFx {
    private static final class Eye { float k, shown; boolean sees; int left; }
    private static final Map<Integer, Eye> EYES = new HashMap<>();
    private record Print(UUID ship, Vec3 at, float yaw, boolean left, float loud, int tint, long born) {}
    private static final ArrayDeque<Print> PRINTS = new ArrayDeque<>();
    private static final Map<Integer, Vec3> LAST = new HashMap<>();
    private static final Map<Integer, Boolean> FOOT = new HashMap<>();
    private static List<Vec3> arc = List.of();
    private static boolean lands;
    private static int arcLeft;
    /** Marca projetada na tela. */
    private static final class Mark { Vec3 at; int entity = -1; String icon, text; int color, left, total; boolean far; float radius; }
    private static final List<Mark> MARKS = new ArrayList<>();
    private static final Matrix4f VIEW = new Matrix4f();
    private static Vec3 eye = Vec3.ZERO;

    private FbFx() {}

    static void init() {
        FbNet.onClient("olhos", t -> {
            for (var x : t.getList("l", Tag.TAG_COMPOUND)) { var c = (CompoundTag) x; var e = EYES.computeIfAbsent(c.getInt("i"), k -> new Eye()); e.k = c.getFloat("k"); e.sees = c.getBoolean("v"); e.left = 24; }
        });
        FbNet.onClient("arco", t -> {
            var out = new ArrayList<Vec3>();
            for (long v : t.getLongArray("p")) out.add(new Vec3((v >> 42) / 8.0, (v & 0xFFFFF) / 8.0 - 128, (v << 22 >> 42) / 8.0));
            arc = out; lands = t.getBoolean("fim"); arcLeft = 24;
        });
        FbNet.onClient("alvo", t -> mark(new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")), -1, "f_artilheiro", "Alvo marcado", 0xE0644F, t.getInt("t"), true));
        FbNet.onClient("afundados", t -> { MARKS.removeIf(m -> "bau".equals(m.icon)); for (long v : t.getLongArray("l")) mark(BlockPos.of(v).getCenter(), -1, "bau", "", 0xF2D06B, t.getInt("t"), false); });
        FbNet.onClient("ilhas", t -> { MARKS.removeIf(m -> m.radius > 0); for (var x : t.getList("l", Tag.TAG_COMPOUND)) { var c = (CompoundTag) x; mark(new Vec3(c.getInt("x"), 92, c.getInt("z")), -1, "f_navegador", c.getString("n").isEmpty() ? "Ilha desconhecida" : c.getString("n"), FbDraw.CREAM, t.getInt("t"), true).radius = c.getInt("r"); } });
        FbNet.onClient("socorro", t -> { mark(new Vec3(t.getDouble("x"), t.getDouble("y") + 1, t.getDouble("z")), -1, "f_medico", t.getString("n") + " caiu", 0xE0644F, 1200, true); FbDraw.sound(net.minecraft.sounds.SoundEvents.BELL_BLOCK, .7f, .7f); });
        FbNet.onClient("viu", t -> mark(Vec3.ZERO, t.getInt("i"), "olho_2", "Viu você", 0xF2C75C, t.getInt("t"), false));
        FbNet.onClient("grito", t -> mark(Vec3.ZERO, t.getInt("i"), "olho_2", "Guardas!", 0xE0644F, 60, false));
        FbNet.onClient("bolso", t -> { MARKS.removeIf(m -> m.entity == t.getInt("i") && "bolso".equals(m.icon)); mark(Vec3.ZERO, t.getInt("i"), "bolso", FbMoney.text(t.getLong("n")), FbDraw.GOLD, 12, false); });
        FbNet.onClient("costas", t -> mark(Vec3.ZERO, t.getInt("i"), "f_ladrao", "Pelas costas", 0xE0644F, 26, false));
    }

    private static Mark mark(Vec3 at, int entity, String icon, String text, int color, int ticks, boolean far) {
        var m = new Mark();
        m.at = at; m.entity = entity; m.icon = icon; m.text = text; m.color = color; m.left = m.total = ticks; m.far = far;
        if (entity >= 0) MARKS.removeIf(o -> o.entity == entity);
        MARKS.add(m);
        return m;
    }

    static void dropRescue() { MARKS.removeIf(m -> "f_medico".equals(m.icon)); }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut e) { EYES.clear(); PRINTS.clear(); LAST.clear(); FOOT.clear(); MARKS.clear(); arc = List.of(); }

    // ---- Apelido atras da parede ----------------------------------------------------------------

    private static final Map<Integer, long[]> SIGHT = new HashMap<>();
    @SubscribeEvent static void name(RenderNameTagEvent event) {
        var mc = Minecraft.getInstance();
        if (!(event.getEntity() instanceof Player p) || mc.player == null || p == mc.player || mc.player.isSpectator()) return;
        var s = SIGHT.computeIfAbsent(p.getId(), k -> new long[]{-99, 0});
        long now = mc.level.getGameTime();
        if (now - s[0] >= 5) { s[0] = now; s[1] = !p.isCrouching() && !FbItems.masked(p) && mc.player.hasLineOfSight(p) ? 1 : 0; }
        if (s[1] == 0) event.setCanRender(TriState.FALSE);
    }

    // ---- Tick --------------------------------------------------------------------------------------

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        EYES.values().removeIf(e -> --e.left < 0 && e.shown < .02f);
        for (var e : EYES.values()) e.shown += ((e.left > 0 ? e.k : 0) - e.shown) * .3f;
        MARKS.removeIf(m -> --m.left < 0 || m.entity >= 0 && mc.level.getEntity(m.entity) == null);
        if (arcLeft > 0 && --arcLeft == 0) arc = List.of();
        long now = mc.level.getGameTime();
        while (!PRINTS.isEmpty() && now - PRINTS.peekFirst().born > 180) PRINTS.removeFirst();
        for (var p : mc.level.players()) {
            if (!p.onGround() || p.isSpectator() || p.isInvisible() || p.isInWater() || p.isPassenger() || p.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) > 48 * 48) { LAST.remove(p.getId()); continue; }
            if (role(p, Role.LADRAO) || p.getItemBySlot(EquipmentSlot.FEET).isEmpty() && p.isCrouching()) continue;
            var ship = ModList.get().isLoaded("sable") ? Decks.of(p) : null;
            var at = ship == null ? p.position() : Decks.local(p);
            var last = LAST.get(p.getId());
            if (last == null || last.distanceToSqr(at) > 36) { LAST.put(p.getId(), at); continue; }
            double d = at.subtract(last).horizontalDistance();
            if (d < (p.isSprinting() ? 1.15 : .72)) continue;
            LAST.put(p.getId(), at);
            var under = ship == null ? mc.level.getBlockState(p.getOnPos()) : net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState();
            boolean soft = under.is(net.minecraft.tags.BlockTags.SAND) || under.is(net.minecraft.tags.BlockTags.DIRT) || under.is(net.minecraft.tags.BlockTags.SNOW) || under.is(net.minecraft.world.level.block.Blocks.GRAVEL) || under.is(net.minecraft.world.level.block.Blocks.MUD);
            float yaw = (float) Math.toDegrees(Math.atan2(at.z - last.z, at.x - last.x)) - 90;
            boolean left = FOOT.merge(p.getId(), true, (a, b) -> !a);
            double side = left ? .13 : -.13, r = Math.toRadians(yaw);
            PRINTS.add(new Print(ship, at.add(Math.cos(r) * side, .012, Math.sin(r) * side), yaw, left, soft ? .62f : .26f, tint(p, soft), now));
            while (PRINTS.size() > 400) PRINTS.removeFirst();
        }
    }

    private static boolean role(Player p, Role r) { var t = FbPerson.other(p); return t.getString("f0").equals(r.key()) || t.getString("f1").equals(r.key()); }

    /** Cada bota deixa uma marca: couro clara, ferro escura, ouro dourada, diamante azulada, netherita quase preta. */
    private static int tint(Player p, boolean soft) {
        var s = p.getItemBySlot(EquipmentSlot.FEET);
        if (!(s.getItem() instanceof net.minecraft.world.item.ArmorItem a)) return 0x6A5442;
        var m = a.getMaterial();
        return m.is(net.minecraft.world.item.ArmorMaterials.GOLD) ? 0x9A7428 : m.is(net.minecraft.world.item.ArmorMaterials.DIAMOND) ? 0x2C5F66 : m.is(net.minecraft.world.item.ArmorMaterials.NETHERITE) ? 0x1E181C : m.is(net.minecraft.world.item.ArmorMaterials.LEATHER) ? 0x5C3D26 : 0x2E2A2C;
    }

    /** Navios no cliente. Separado para so carregar com o Sable. */
    private static final class Decks {
        static UUID of(Entity e) { var s = dev.ryanhcode.sable.Sable.HELPER.getTrackingSubLevel(e); return s == null ? null : s.getUniqueId(); }
        static Vec3 local(Entity e) { return dev.ryanhcode.sable.Sable.HELPER.getTrackingSubLevel(e).logicalPose().transformPositionInverse(e.position()); }
        static Vec3[] world(UUID ship, Vec3[] pts, float partial) {
            var c = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(Minecraft.getInstance().level);
            if (c == null || !(c.getSubLevel(ship) instanceof dev.ryanhcode.sable.sublevel.ClientSubLevel s) || s.isRemoved()) return null;
            var pose = s.renderPose(partial);
            var out = new Vec3[pts.length];
            for (int i = 0; i < pts.length; i++) out[i] = pose.transformPosition(pts[i]);
            return out;
        }
    }

    // ---- No mundo --------------------------------------------------------------------------------------

    @SubscribeEvent static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        Camera cam = event.getCamera();
        eye = cam.getPosition();
        VIEW.set(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
        if (mc.level == null || PRINTS.isEmpty() && EYES.isEmpty() && arc.isEmpty()) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var pose = new PoseStack();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.mul(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        if (!PRINTS.isEmpty()) prints(pose, mc.level.getGameTime() + partial, partial);
        if (!arc.isEmpty()) arc(pose, cam, mc.level.getGameTime() + partial);
        if (!EYES.isEmpty()) eyes(pose, cam, partial, mc.level.getGameTime() + partial);
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static BufferBuilder begin(String tex) { RenderSystem.setShaderTexture(0, FbDraw.art(tex)); return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); }
    private static void end(BufferBuilder b) { var m = b.build(); if (m != null) BufferUploader.drawWithShader(m); }

    private static void prints(PoseStack pose, float now, float partial) {
        var b = begin("pegada");
        for (var p : PRINTS) {
            float age = now - p.born, a = p.loud * Math.min(1, (180 - age) / 70f);
            if (a <= .01f) continue;
            double r = Math.toRadians(p.yaw), c = Math.cos(r), s = Math.sin(r), w = .1, h = .17;
            var pts = new Vec3[4];
            double[][] q = {{-w, h}, {w, h}, {w, -h}, {-w, -h}};
            for (int i = 0; i < 4; i++) pts[i] = p.at.add(q[i][0] * c - q[i][1] * s, 0, q[i][0] * s + q[i][1] * c);
            if (p.ship != null) { pts = Decks.world(p.ship, pts, partial); if (pts == null) continue; }
            int col = SmpQuestHud.alpha(p.tint, a);
            float u0 = p.left ? 0 : 1, u1 = 1 - u0;
            for (int i = 0; i < 4; i++) b.addVertex(pose.last(), (float) (pts[i].x - eye.x), (float) (pts[i].y - eye.y), (float) (pts[i].z - eye.z)).setUv(i == 0 || i == 3 ? u0 : u1, i < 2 ? 0 : 1).setColor(col);
        }
        end(b);
    }

    private static void board(BufferBuilder b, PoseStack pose, Quaternionf rot, Vec3 at, float w, float h, float v0, float v1, int color) {
        pose.pushPose();
        pose.translate(at.x - eye.x, at.y - eye.y, at.z - eye.z);
        pose.mulPose(rot);
        var m = pose.last();
        b.addVertex(m, -w, h, 0).setUv(0, v0).setColor(color);
        b.addVertex(m, w, h, 0).setUv(1, v0).setColor(color);
        b.addVertex(m, w, -h, 0).setUv(1, v1).setColor(color);
        b.addVertex(m, -w, -h, 0).setUv(0, v1).setColor(color);
        pose.popPose();
    }

    /** O olho abre conforme a suspeita: fechado, entreaberto, arregalado. */
    private static void eyes(PoseStack pose, Camera cam, float partial, float now) {
        var mc = Minecraft.getInstance();
        boolean sneaky = mc.player.isCrouching() || role(mc.player, Role.LADRAO);
        RenderSystem.disableDepthTest();
        for (int pass = 0; pass < 3; pass++) {
            var b = begin("olho_" + pass);
            for (var it : EYES.entrySet()) {
                var e = it.getValue();
                int stage = e.shown < .12f ? 0 : e.shown < .62f ? 1 : 2;
                if (stage != pass || !sneaky && (e.shown < .06f || e.shown > .985f) || !(mc.level.getEntity(it.getKey()) instanceof Entity m)) continue;
                double d = m.distanceTo(mc.player);
                float a = (float) Mth.clamp(1.15 - d / 22, .25, 1) * (e.left > 6 ? 1 : e.left / 6f) * (stage == 0 ? .5f : 1);
                int c = mix(0xF4F1E8, 0xF2B23A, Mth.clamp(e.shown * 1.8f, 0, 1));
                if (e.shown > .6f) c = mix(c, 0xE23A2E, (e.shown - .6f) / .35f);
                float s = .24f + (stage == 2 ? .05f + .02f * Mth.sin(now * .7f) : 0);
                board(b, pose, cam.rotation(), m.getPosition(partial).add(0, m.getBbHeight() + .55, 0), s, s, 0, 1, SmpQuestHud.alpha(c, a));
            }
            end(b);
        }
        RenderSystem.enableDepthTest();
    }

    static int mix(int a, int b, float t) { t = Mth.clamp(t, 0, 1); int r = 0; for (int i = 0; i < 24; i += 8) r |= (int) Mth.lerp(t, a >> i & 255, b >> i & 255) << i; return r; }

    private static void arc(PoseStack pose, Camera cam, float now) {
        float fade = Math.min(1, arcLeft / 8f);
        var b = begin("estrela");
        for (int i = 1; i < arc.size() - 1; i++) {
            var p = arc.get(i);
            double d = p.distanceTo(eye);
            float s = (float) (.05 + d * .0035), run = .55f + .45f * Mth.sin(i * .6f - now * .45f);
            board(b, pose, cam.rotation(), p, s, s, 0, 1, SmpQuestHud.alpha(mix(0xF2C75C, 0xE0644F, i / (float) arc.size()), fade * run * (i < 3 ? .3f : .9f)));
        }
        end(b);
        if (!lands || arc.isEmpty()) return;
        var c = arc.get(arc.size() - 1);
        b = begin("anel_mira");
        float r = 2.2f + .25f * Mth.sin(now * .25f);
        int col = SmpQuestHud.alpha(0xE0644F, fade * .95f);
        float x = (float) (c.x - eye.x), y = (float) (c.y - eye.y) + .12f, z = (float) (c.z - eye.z);
        var m = pose.last();
        b.addVertex(m, x - r, y, z - r).setUv(0, 0).setColor(col); b.addVertex(m, x + r, y, z - r).setUv(1, 0).setColor(col); b.addVertex(m, x + r, y, z + r).setUv(1, 1).setColor(col); b.addVertex(m, x - r, y, z + r).setUv(0, 1).setColor(col);
        end(b);
    }

    // ---- Marcas na tela ----------------------------------------------------------------------------------

    /** {x, y, visivel} em unidades da interface. Fora do quadro, encosta na borda. */
    static float[] project(Vec3 at, int w, int h, boolean edge) {
        var v = new Vector4f((float) (at.x - eye.x), (float) (at.y - eye.y), (float) (at.z - eye.z), 1).mul(VIEW);
        boolean back = v.w <= 0;
        float x = v.x / Math.abs(v.w), y = v.y / Math.abs(v.w);
        if (!back && Math.abs(x) < 1 && Math.abs(y) < 1) return new float[]{(x + 1) / 2 * w, (1 - y) / 2 * h, 1};
        if (!edge) return null;
        if (back) y = -Math.abs(y) - .2f;
        float k = .9f / Math.max(Math.abs(x), Math.abs(y));
        return new float[]{(x * k + 1) / 2 * w, (1 - y * k) / 2 * h, 0};
    }

    @SubscribeEvent static void marks(RenderGuiEvent.Pre event) {
        var mc = Minecraft.getInstance();
        if (MARKS.isEmpty() || mc.player == null || mc.options.hideGui || FbScene.active()) return;
        GuiGraphics g = event.getGuiGraphics();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        int w = g.guiWidth(), h = g.guiHeight();
        for (Iterator<Mark> it = MARKS.iterator(); it.hasNext(); ) {
            var m = it.next();
            var at = m.at;
            if (m.entity >= 0) { var e = mc.level.getEntity(m.entity); if (e == null) continue; at = e.getPosition(partial).add(0, e.getBbHeight() + (m.icon.equals("bolso") ? .5 : .95), 0); }
            double d = at.distanceTo(eye);
            var p = project(at, w, h, m.far && m.radius == 0);
            if (p == null) continue;
            float a = Math.min(1, Math.min(m.left / 10f, (m.total - m.left + 1) / 6f)), size = m.icon.equals("bau") ? (float) Mth.clamp(70 / d, 5, 13) : 13;
            if (m.icon.equals("bau")) { FbDraw.glow(g, p[0], p[1], size, m.color, a * .8f); FbDraw.image(g, "estrela", p[0] - size / 4, p[1] - size / 4, size / 2, size / 2, 0xFFF6D8, a); continue; }
            if (!m.icon.equals("bolso")) { FbDraw.image(g, "anel", p[0] - size * .8f, p[1] - size * .8f, size * 1.6f, size * 1.6f, 0xFFFFFF, a); FbDraw.image(g, m.icon, p[0] - size / 2, p[1] - size / 2, size, size, m.icon.startsWith("olho") ? 0x3A2218 : 0xFFFFFF, a); }
            if (!m.text.isEmpty()) FbDraw.center(g, m.text, m.icon.equals("bolso") ? FbDraw.WANTED : FbDraw.PIRATE, p[0], p[1] + (m.icon.equals("bolso") ? -4 : 11), .85f, m.color, a, true);
            if (m.far && d > 12) FbDraw.center(g, d >= 1000 ? String.format(java.util.Locale.GERMANY, "%.1f km", d / 1000) : Math.round(d) + " m", FbDraw.BOOK, p[0], p[1] + 21, .7f, FbDraw.CREAM, a * .85f, true);
        }
    }
}
