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
    private static final class Eye { float k, shown, pop = -99; int stage; boolean sees; int left; }
    private static final Map<Integer, Eye> EYES = new HashMap<>();
    private record Print(UUID ship, Vec3 at, float yaw, float loud, int tint, long born) {}
    private static final ArrayDeque<Print> PRINTS = new ArrayDeque<>();
    /** Sangue de quem esta caido: gotas pelo caminho e poca onde a pessoa para. */
    private record Blood(UUID ship, Vec3 at, float turn, float size, int shape, long born) {}
    private static final ArrayDeque<Blood> BLOOD = new ArrayDeque<>();
    private static final int WET = 3600, DRY = 700;
    private static final Map<Integer, Object[]> BLED = new HashMap<>();
    private static final Map<Integer, Vec3> LAST = new HashMap<>();
    private static final java.util.Set<Integer> ALOFT = new java.util.HashSet<>();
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

    private static void clearSteps() {
        PRINTS.clear();
        LAST.clear();
        FOOT.clear();
        ALOFT.clear();
    }

    @SubscribeEvent static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e) {
        if (!(e.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel)) return;
        clearSteps();
        EYES.clear();
        BLOOD.clear();
        BLED.clear();
        MARKS.clear();
        arc = List.of();
        arcLeft = 0;
    }

    // ---- Apelido atras da parede ----------------------------------------------------------------

    private static final Map<Integer, long[]> SIGHT = new HashMap<>();
    @SubscribeEvent static void name(RenderNameTagEvent event) {
        if (FbCast.busy || event.getEntity().getId() <= -770_000) { event.setCanRender(TriState.FALSE); return; } // na foto final o nome vai na legenda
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
        while (!BLOOD.isEmpty() && now - BLOOD.peekFirst().born > WET) BLOOD.removeFirst();
        for (var p : mc.level.players()) bleed(mc, p, now);
        int steps = FbGraphics.get(FbGraphics.Opt.PEGADAS), walk = steps == 1 ? 16 : 48;
        if (steps == 0) clearSteps();
        else for (var p : mc.level.players()) {
            if (p.isSpectator() || p.isInvisible() || p.isInWater() || p.isPassenger() || p.getAbilities().flying || p.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) > walk * walk) { LAST.remove(p.getId()); ALOFT.remove(p.getId()); continue; }
            // No ar guarda o ultimo passo: quem anda pulando so encosta um instante, e esse toque tambem marca.
            if (!p.onGround()) { ALOFT.add(p.getId()); continue; }
            boolean landed = ALOFT.remove(p.getId());
            if (role(p, Role.LADRAO) || p.getItemBySlot(EquipmentSlot.FEET).isEmpty() && p.isCrouching()) continue;
            var ship = ModList.get().isLoaded("sable") ? Decks.of(p) : null;
            var at = ship == null ? p.position() : Decks.local(p);
            var last = LAST.get(p.getId());
            if (last == null || last.distanceToSqr(at) > 100) { LAST.put(p.getId(), at); continue; }
            double d = at.subtract(last).horizontalDistance();
            if (d < (landed ? .08 : p.isSprinting() ? 1.15 : .72)) continue;
            LAST.put(p.getId(), at);
            var under = ship == null ? mc.level.getBlockState(p.getOnPos()) : net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState();
            boolean soft = under.is(net.minecraft.tags.BlockTags.SAND) || under.is(net.minecraft.tags.BlockTags.DIRT) || under.is(net.minecraft.tags.BlockTags.SNOW) || under.is(net.minecraft.world.level.block.Blocks.GRAVEL) || under.is(net.minecraft.world.level.block.Blocks.MUD);
            float yaw = (float) Math.toDegrees(Math.atan2(at.z - last.z, at.x - last.x)) - 90;
            boolean left = FOOT.merge(p.getId(), true, (a, b) -> !a);
            double side = left ? .13 : -.13, r = Math.toRadians(yaw);
            var foot = at.add(Math.cos(r) * side, 0, Math.sin(r) * side);
            // So fica marca onde a sola inteira cabe na mesma face do chao.
            Double ground = ship == null ? floor(mc.level, foot, r) : Double.valueOf(at.y);
            if (ground == null) continue;
            PRINTS.add(new Print(ship, new Vec3(foot.x, ground, foot.z), yaw, soft ? .55f : .20f, tint(p, soft), now));
            while (PRINTS.size() > 400) PRINTS.removeFirst();
        }
    }

    private static void bleed(Minecraft mc, Player p, long now) {
        if (!FbPerson.stateOf(p).equals("caido") || p.isSpectator() || p.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) > 64 * 64) { if (!BLED.isEmpty()) BLED.remove(p.getId()); return; }
        var r = mc.level.random;
        if (p.isInWater()) { if (now % 6 == 0) mc.level.addParticle(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.45f, .02f, .02f), 1.6f), true, p.getRandomX(.7), p.getY() + .1, p.getRandomZ(.7), 0, .02, 0); return; }
        if (now % 9 == 0) mc.level.addParticle(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.5f, .02f, .02f), .7f), true, p.getRandomX(.4), p.getY() + .28, p.getRandomZ(.4), 0, -.05, 0);
        if (!p.onGround() && !p.isPassenger()) return;
        var ship = ModList.get().isLoaded("sable") ? Decks.of(p) : null;
        var at = ship == null ? p.position() : Decks.local(p);
        var old = BLED.get(p.getId());
        boolean first = old == null || !java.util.Objects.equals(old[0], ship) || ((Vec3) old[1]).distanceToSqr(at) > 60;
        double moved = first ? 9 : at.distanceTo((Vec3) old[1]);
        long since = first ? 99 : now - (Long) old[2];
        // Carregada nas costas de alguem, ela pinga de longe em longe; rastejando, deixa uma trilha; parada, faz poca.
        if (moved < .32 && since < 24 || p.isPassenger() && since < 12) return;
        BLED.put(p.getId(), new Object[]{ship, at, now});
        int n = moved < .32 ? 1 : 2;
        for (int i = 0; i < n; i++) {
            double spread = moved < .32 ? .45 : .2, a = r.nextDouble() * Math.TAU, d = spread * Math.sqrt(r.nextDouble());
            float size = moved < .32 ? .26f + r.nextFloat() * .22f : i == 0 ? .2f + r.nextFloat() * .16f : .07f + r.nextFloat() * .07f;
            var spot = at.add(d * Math.cos(a), 0, d * Math.sin(a));
            if (ship == null) {
                Double y = p.isPassenger() ? drop(mc.level, spot) : Double.valueOf(spot.y);
                if (y == null) continue;
                y = floor(mc.level, new Vec3(spot.x, y, spot.z), 0, size * .85, size * .85);
                if (y == null) { size = .09f; y = floor(mc.level, new Vec3(spot.x, spot.y, spot.z), 0, size, size); }
                if (y == null) continue;
                spot = new Vec3(spot.x, y, spot.z);
            }
            BLOOD.add(new Blood(ship, spot, r.nextInt(4) * Mth.HALF_PI, size, r.nextInt(4), now));
        }
        while (BLOOD.size() > 700) BLOOD.removeFirst();
    }

    private static Double drop(net.minecraft.world.level.Level level, Vec3 at) {
        var hit = level.clip(new net.minecraft.world.level.ClipContext(at.add(0, .1, 0), at.add(0, -4, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? null : hit.getLocation().y;
    }

    private static void stains(float now, float partial) {
        var b = begin("sangue");
        var level = Minecraft.getInstance().level;
        int k = 0;
        for (var p : BLOOD) {
            float age = now - p.born, a = .86f * Math.min(1, (WET - age) / DRY), grow = SmpQuestHud.out(Math.min(1, age / 14));
            if (a <= .01f || p.ship == null && p.at.distanceToSqr(eye) > 48 * 48) continue;
            double c = Math.cos(p.turn) * p.size * grow, s = Math.sin(p.turn) * p.size * grow, up = .003 + (k++ % 16) * .0004;
            var pts = new Vec3[]{p.at.add(-c + s, up, -s - c), p.at.add(c + s, up, s - c), p.at.add(c - s, up, s + c), p.at.add(-c - s, up, -s + c)};
            if (p.ship != null) { pts = Decks.world(p.ship, pts, partial); if (pts == null) continue; }
            else if (level.getBlockState(BlockPos.containing(p.at.x, p.at.y - .01, p.at.z)).isAir()) continue;
            // Fresco e vivo, depois escurece e seca.
            float lit = FbInk.light(level, BlockPos.containing(pts[0].x, pts[0].y + .3, pts[0].z)), u = (p.shape & 1) * .5f, v = (p.shape >> 1) * .5f;
            int col = SmpQuestHud.alpha(mix(0, mix(0xA01010, 0x4A0E0A, Math.min(1, age / 1600)), lit), a);
            for (int i = 0; i < 4; i++) b.addVertex((float) (pts[i].x - eye.x), (float) (pts[i].y - eye.y), (float) (pts[i].z - eye.z)).setUv(u + (i == 1 || i == 2 ? .5f : 0), v + (i > 1 ? .5f : 0)).setColor(col);
        }
        end(b);
    }

    private static final double SOLE = 2.0 / 16;

    /** Altura do chao sob os quatro cantos da sola; nula se ela passaria da beirada, cairia em planta ou em degrau. */
    private static Double floor(net.minecraft.world.level.Level level, Vec3 at, double r) { return floor(level, at, r, SOLE, SOLE); }
    private static Double floor(net.minecraft.world.level.Level level, Vec3 at, double r, double wide, double tall) {
        double c = Math.cos(r), s = Math.sin(r), y = Double.NaN;
        for (int i = 0; i < 4; i++) {
            double qx = (i & 1) == 0 ? -wide : wide, qz = i < 2 ? -tall : tall, x = at.x + qx * c - qz * s, z = at.z + qx * s + qz * c, top = Double.NaN;
            for (int dy = 0; dy < 2 && Double.isNaN(top); dy++) {
                var pos = BlockPos.containing(x, at.y - .01 - dy, z);
                var shape = level.getBlockState(pos).getCollisionShape(level, pos);
                if (shape.isEmpty()) continue;
                double lx = x - pos.getX(), lz = z - pos.getZ();
                for (var b : shape.toAabbs()) if (lx >= b.minX && lx <= b.maxX && lz >= b.minZ && lz <= b.maxZ) top = Double.isNaN(top) ? pos.getY() + b.maxY : Math.max(top, pos.getY() + b.maxY);
            }
            if (Double.isNaN(top) || Math.abs(top - at.y) > .07 || !Double.isNaN(y) && Math.abs(top - y) > .001) return null;
            y = top;
        }
        return y;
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

    static final String[] EYE = {"olho_fechado", "olho_desconfiado", "olho_alerta"};
    private static net.minecraft.client.resources.model.ModelResourceLocation model(int i) { return net.minecraft.client.resources.model.ModelResourceLocation.standalone(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "item/" + EYE[i])); }
    static void models(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional e) { for (int i = 0; i < 3; i++) e.register(model(i)); }

    @SubscribeEvent static void render(RenderLevelStageEvent event) {
        if (SmpLodClient.shadowPass()) return;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) { eye = event.getCamera().getPosition(); VIEW.set(event.getProjectionMatrix()).mul(event.getModelViewMatrix()); return; }
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Camera cam = event.getCamera();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false), now = mc.level.getGameTime() + partial;
        boolean latePrints = !PRINTS.isEmpty() && FbInk.late();
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES && (!EYES.isEmpty() || !latePrints && !PRINTS.isEmpty())) {
            // Os olhos sao pecas de verdade: junto das criaturas valem com e sem shader.
            eye = cam.getPosition();
            var buf = mc.renderBuffers().bufferSource();
            // Mesmo passe e mesma camera das entidades, inclusive com Iris.
            if (!latePrints && !PRINTS.isEmpty()) {
                prints(buf, now, partial);
                buf.endBatch(net.minecraft.client.renderer.RenderType.entityTranslucent(FbDraw.art("pegada")));
            }
            if (!EYES.isEmpty()) eyes(new PoseStack(), buf, partial, now);
            if (!EYES.isEmpty()) buf.endBatch();
        }
        if (!FbInk.now(event, RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) || arc.isEmpty() && BLOOD.isEmpty() && !latePrints) return;
        eye = cam.getPosition();
        FbInk.on(event);
        try {
            // Alguns pacotes tratam alpha de entidade como recorte: a sola ficava preta ate sumir.
            if (latePrints) prints(null, now, partial);
            if (!BLOOD.isEmpty()) stains(now, partial);
            if (!arc.isEmpty()) arc(cam, now);
        } finally { FbInk.off(); }
    }

    private static BufferBuilder begin(String tex) { RenderSystem.setShaderTexture(0, FbDraw.art(tex)); return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); }
    private static void end(BufferBuilder b) { var m = b.build(); if (m != null) BufferUploader.drawWithShader(m); }

    static String steps() { var p = PRINTS.peekLast(); return PRINTS.size() + " pegadas" + (p == null ? "" : ", a ultima em " + p.at); }

    private static void prints(net.minecraft.client.renderer.MultiBufferSource buf, float now, float partial) {
        var ink = buf == null ? begin("pegada") : null;
        var b = ink != null ? ink : buf.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(FbDraw.art("pegada")));
        var level = Minecraft.getInstance().level;
        for (var p : PRINTS) {
            float age = now - p.born, a = p.loud * Math.min(1, (180 - age) / 70f);
            if (a <= .01f || p.ship == null && p.at.distanceToSqr(eye) > 40 * 40) continue;
            double r = Math.toRadians(p.yaw), c = Math.cos(r), s = Math.sin(r);
            var pts = new Vec3[4];
            for (int i = 0; i < 4; i++) { double qx = i == 0 || i == 3 ? -SOLE : SOLE, qz = i < 2 ? SOLE : -SOLE; pts[i] = p.at.add(qx * c - qz * s, .002, qx * s + qz * c); }
            if (p.ship != null) { pts = Decks.world(p.ship, pts, partial); if (pts == null) continue; }
            else if (level.getBlockState(BlockPos.containing(p.at.x, p.at.y - .01, p.at.z)).isAir()) continue;
            var pos = BlockPos.containing(pts[0].add(0, .1, 0));
            int light = ink == null ? net.minecraft.client.renderer.LevelRenderer.getLightColor(level, pos) : 0;
            int tint = ink == null ? p.tint : mix(0, p.tint, FbInk.light(level, pos));
            int col = SmpQuestHud.alpha(tint, a);
            Vec3 normal = pts[1].subtract(pts[0]).cross(pts[3].subtract(pts[0])).normalize();
            // Desenho unilateral: por baixo de um conves nao se ve a sola.
            if (ink != null && normal.dot(eye.subtract(pts[0])) <= 0) continue;
            for (int i = 0; i < 4; i++) {
                Vec3 v = pts[i].subtract(eye);
                b.addVertex((float) v.x, (float) v.y, (float) v.z).setColor(col)
                    .setUv(i == 0 || i == 3 ? 0 : 1, i < 2 ? 0 : 1);
                if (ink == null) b.setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal((float) normal.x, (float) normal.y, (float) normal.z);
            }
        }
        if (ink != null) end(ink);
    }

    /** O olho e uma peca pequena de verdade em cima da cabeca: fechado, desconfiado, arregalado. */
    private static void eyes(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buf, float partial, float now) {
        var mc = Minecraft.getInstance();
        boolean sneaky = mc.player.isCrouching() || role(mc.player, Role.LADRAO);
        var stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_EYE);
        for (var it : EYES.entrySet()) {
            var e = it.getValue();
            int stage = e.shown < .12f ? 0 : e.shown < .62f ? 1 : 2;
            if (!sneaky && (e.shown < .06f || e.shown > .985f) || !(mc.level.getEntity(it.getKey()) instanceof Entity m)) continue;
            if (stage != e.stage) { e.stage = stage; e.pop = now; }
            float in = Math.min(1, e.left / 5f), pop = Math.max(0, 1 - (now - e.pop) / 6f), size = in * (.42f + .16f * pop + (stage == 2 ? .05f : 0));
            if (size < .02f) continue;
            var at = m.getPosition(partial);
            pose.pushPose();
            pose.translate(at.x - eye.x, at.y - eye.y + m.getBbHeight() + .42 + .035 * Mth.sin(now * .09f + it.getKey()) + .1 * pop, at.z - eye.z);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(eye.x - at.x, eye.z - at.z)) + (stage == 2 ? 5 * Mth.sin(now * 1.4f) : 0)));
            pose.scale(size, size, size);
            int light = net.minecraft.client.renderer.LevelRenderer.getLightColor(mc.level, BlockPos.containing(at.x, at.y + m.getBbHeight() + .4, at.z));
            // Quem procura brilha um pouco no escuro.
            light = net.minecraft.client.renderer.LightTexture.pack(Math.max(net.minecraft.client.renderer.LightTexture.block(light), stage * 4 + 3), net.minecraft.client.renderer.LightTexture.sky(light));
            mc.getItemRenderer().render(stack, net.minecraft.world.item.ItemDisplayContext.NONE, false, pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, mc.getModelManager().getModel(model(stage)));
            pose.popPose();
        }
    }

    static int mix(int a, int b, float t) { t = Mth.clamp(t, 0, 1); int r = 0; for (int i = 0; i < 24; i += 8) r |= (int) Mth.lerp(t, a >> i & 255, b >> i & 255) << i; return r; }

    private static void arc(Camera cam, float now) {
        float fade = Math.min(1, arcLeft / 8f);
        var b = begin("estrela");
        var pose = new PoseStack();
        for (int i = 1; i < arc.size() - 1; i++) {
            var p = arc.get(i);
            double d = p.distanceTo(eye);
            float s = (float) (.05 + d * .0035), run = .55f + .45f * Mth.sin(i * .6f - now * .45f);
            int col = SmpQuestHud.alpha(mix(0xF2C75C, 0xE0644F, i / (float) arc.size()), fade * run * (i < 3 ? .3f : .9f));
            pose.pushPose();
            pose.translate(p.x - eye.x, p.y - eye.y, p.z - eye.z);
            pose.mulPose(cam.rotation());
            for (int q = 0; q < 4; q++) b.addVertex(pose.last(), q == 0 || q == 3 ? -s : s, q < 2 ? s : -s, 0).setUv(q == 0 || q == 3 ? 0 : 1, q < 2 ? 0 : 1).setColor(col);
            pose.popPose();
        }
        end(b);
        if (!lands || arc.isEmpty()) return;
        var c = arc.get(arc.size() - 1);
        b = begin("anel_mira");
        float r = 2.2f + .25f * Mth.sin(now * .25f), x = (float) (c.x - eye.x), y = (float) (c.y - eye.y) + .06f, z = (float) (c.z - eye.z);
        int col = SmpQuestHud.alpha(0xE0644F, fade * .95f);
        for (int q = 0; q < 4; q++) b.addVertex(q == 0 || q == 3 ? x - r : x + r, y, q < 2 ? z - r : z + r).setUv(q == 0 || q == 3 ? 0 : 1, q < 2 ? 0 : 1).setColor(col);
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
