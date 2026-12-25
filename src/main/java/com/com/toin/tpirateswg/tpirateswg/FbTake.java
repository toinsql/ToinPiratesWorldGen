package com.com.toin.tpirateswg.tpirateswg;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Quaterniond;
import org.joml.Vector3d;

/**
 * Filmadora: grava o jogo quadro a quadro, com o tempo do cliente, do servidor e do shader andando juntos, por mais devagar que a maquina desenhe.
 * So existe na branch telas-gravador. Uso pelo roteiro: grava nome=x q=120 fps=24 aquece=24 base=navio de=x,y,z,yaw,pitch,fov ate=... pontos=x,y,z;x,y,z
 */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
public final class FbTake {
    private static final Semaphore TURN = new Semaphore(0);
    private static volatile boolean rolling;
    private static volatile long granted, done;
    private static float step = 1;
    private static int frame, frames, warm;
    private static double[] from, to;
    /** Caminho por varios pontos (k=) ou orbita em volta do alvo (orb=: angulo, distancia, altura, fov). */
    private static double[][] path; private static boolean orbit, still, bodyTurn; private static String aimAt = "", ease = "suave"; private static Vec3 plus = Vec3.ZERO, soften, first;
    private static double tx = .5, ty = .5, tx2 = .5, ty2 = .5, shake, tilt0, tilt1, glide = 1, turn0 = Double.NaN; private static int stamp = -1;
    /** Obturador: quantos retratos do jogo entram em cada quadro do video. */
    private static int blur = 1, sub; private static float whole = 1; private static int[] sum; private static int tock, ahead;
    private static final java.util.TreeMap<Integer, List<String>> CUES = new java.util.TreeMap<>();
    private static boolean aboard, beside, soft, save;
    private static double chase; private static Vec3 origin;
    private static String name = "", ship = "";
    private static List<Vec3> marks = List.of();
    private static final StringBuilder NOTES = new StringBuilder();
    private static Vec3 at = Vec3.ZERO;
    private static float yaw, pitch, roll;
    private static double fov = 60;
    /** Camera parada para as fotos de ensaio. */
    private static boolean posed;
    private static final java.util.concurrent.ExecutorService DISK = java.util.concurrent.Executors.newFixedThreadPool(2, r -> { var t = new Thread(r, "filme"); t.setDaemon(true); return t; });

    private FbTake() {}

    static boolean on() { return rolling; }
    static void free() { posed = false; path = null; Minecraft.getInstance().options.hideGui = false; }

    private static double[] nums(String s) { var p = s.split(","); var o = new double[p.length]; for (int i = 0; i < o.length; i++) o[i] = Double.parseDouble(p[i]); return o; }

    static void aim(String v, boolean film) {
        Map<String, String> m = new HashMap<>();
        for (var x : v.trim().split("\\s+")) { int i = x.indexOf('='); if (i > 0) m.put(x.substring(0, i), x.substring(i + 1)); }
        aboard = "navio".equals(m.get("base")); beside = "junto".equals(m.get("base")); chase = Double.parseDouble(m.getOrDefault("segue", "0")); origin = null; ship = m.getOrDefault("navio", "");
        path = null; orbit = false; aimAt = m.getOrDefault("alvo", ""); soften = first = null; turn0 = Double.NaN; stamp = -1; ease = m.getOrDefault("curva", "suave"); still = "0".equals(m.get("acompanha")); bodyTurn = "1".equals(m.get("gira"));
        plus = Vec3.ZERO; if (m.containsKey("mais")) { var n = nums(m.get("mais")); plus = new Vec3(n[0], n[1], n[2]); }
        tx = ty = tx2 = ty2 = .5; if (m.containsKey("quadro")) { var n = nums(m.get("quadro")); tx = tx2 = n[0]; ty = ty2 = n[1]; if (n.length > 3) { tx2 = n[2]; ty2 = n[3]; } }
        shake = Double.parseDouble(m.getOrDefault("mao", "0")); glide = Double.parseDouble(m.getOrDefault("macio", ".12")); tilt0 = tilt1 = 0; if (m.containsKey("rola")) { var n = nums(m.get("rola")); tilt0 = n[0]; tilt1 = n.length > 1 ? n[1] : n[0]; }
        if (m.containsKey("orb") || m.containsKey("k")) { orbit = m.containsKey("orb"); var l0 = new ArrayList<double[]>(); for (var q : m.get(orbit ? "orb" : "k").split(";")) l0.add(nums(q)); path = l0.toArray(new double[0][]); from = to = new double[]{0, 0, 0, 0, 0, 60}; }
        else { from = nums(m.get("de")); to = m.containsKey("ate") ? nums(m.get("ate")) : from; }
        soft = !"reta".equals(m.get("curva"));
        var l = new ArrayList<Vec3>();
        if (m.containsKey("pontos")) for (var p : m.get("pontos").split(";")) { var n = nums(p); l.add(new Vec3(n[0], n[1], n[2])); }
        marks = l;
        Minecraft.getInstance().options.hideGui = !m.containsKey("tela"); // tela=1 filma tambem a interface
        posed = !m.containsKey("tela") || path != null; bare = "2".equals(m.get("tela")); frame = 0; frames = 1; warm = 0;
        if (!film) return;
        name = m.get("nome"); frames = Integer.parseInt(m.get("q")); warm = Integer.parseInt(m.getOrDefault("aquece", "24")); whole = step = 20f / Float.parseFloat(m.getOrDefault("fps", "24")); blur = Math.max(1, Integer.parseInt(m.getOrDefault("borrao", "1"))); sub = 0; sum = null; ahead = Math.round(warm * whole); tock = -ahead; seconds = 0;
        save = true; frame = -warm; NOTES.setLength(0);
        TURN.drainPermits(); granted = done = 0; rolling = true;
    }

    // ---- Tempo ---------------------------------------------------------------------------------------------------------------

    /** O cliente anda sempre a mesma fracao de tique por quadro. */
    public static float step() { if (!rolling) return -1; if (blur > 1 && frame >= 0) step = sub == 0 ? whole / 2 + whole / (2 * blur) : whole / (2 * blur); else step = whole; return step; }
    /** Ordem marcada para um tique do filme: 0 e o primeiro quadro gravado, negativo e no aquecimento. */
    static void cue(String v) { var p = v.trim().split("\\s+", 2); CUES.computeIfAbsent(Integer.parseInt(p[0]), x -> new ArrayList<>()).add(p[1]); }
    static List<String> due() { if (!rolling) return List.of(); tock++; var out = new ArrayList<String>(); while (!CUES.isEmpty() && CUES.firstKey() <= tock) out.addAll(CUES.pollFirstEntry().getValue()); return out; }
    static void forget() { CUES.clear(); }
    static boolean posed() { return posed; } static Vec3 eye() { return at; }
    /** Um tique do servidor para cada tique do cliente. */
    public static void ticking(int n) {
        long end = System.nanoTime() + 120_000_000_000L;
        while (done < granted && System.nanoTime() < end) try { Thread.sleep(1); } catch (InterruptedException e) { return; }
        granted += n; TURN.release(n);
    }
    /** Leva quem filma junto com o navio, para ele nunca sair do alcance. */
    static volatile boolean glued, firm; static volatile double hold = Double.NaN; private static int beat;
    @SubscribeEvent static void follow(net.neoforged.neoforge.event.tick.LevelTickEvent.Post e) {
        if (firm && e.getLevel() instanceof net.minecraft.server.level.ServerLevel f) {
            // Segura o rumo do maior navio, para o sol ficar parado no quadro.
            dev.ryanhcode.sable.sublevel.SubLevel b = null; double m = 0;
            for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(f).getAllSubLevels()) { var z = sub.getPlot().getBoundingBox(); double v = (z.maxX() - z.minX() + 1.0) * (z.maxY() - z.minY() + 1) * (z.maxZ() - z.minZ() + 1); if (v > m) { m = v; b = sub; } }
            if (b instanceof dev.ryanhcode.sable.sublevel.ServerSubLevel ship) {
                var n = new Quaterniond(ship.logicalPose().orientation()).transform(new Vector3d(0, 0, -1)); double now = Math.atan2(n.x, n.z); if (Double.isNaN(hold)) hold = now;
                double off = Math.IEEEremainder(hold - now, Math.PI * 2); var body = dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle.of(ship);
                if (body != null) {
                    // Quase de pe: sobra so um balanco leve, para a foto nao sair torta.
                    var up = new Quaterniond(ship.logicalPose().orientation()).transform(new Vector3d(0, 1, 0)); var fix = up.cross(new Vector3d(0, 1, 0), new Vector3d()).mul(3); var w = body.getAngularVelocity(new Vector3d());
                    body.addLinearAndAngularVelocity(new Vector3d(), new Vector3d((fix.x - w.x) * .7, Math.clamp(off, -.6, .6) - w.y, (fix.z - w.z) * .7));
                }
            }
        }
        if (!glued || !(e.getLevel() instanceof net.minecraft.server.level.ServerLevel l) || l.players().isEmpty() || ++beat % 20 != 0) return;
        dev.ryanhcode.sable.sublevel.SubLevel best = null; double big = 0;
        for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l).getAllSubLevels()) { var z = sub.getPlot().getBoundingBox(); double v = (z.maxX() - z.minX() + 1.0) * (z.maxY() - z.minY() + 1) * (z.maxZ() - z.minZ() + 1); if (v > big) { big = v; best = sub; } }
        if (best != null) { var q = best.logicalPose().position(); l.players().getFirst().teleportTo(l, q.x(), 100, q.z(), 0, 0); }
    }
    // ---- Trilho: leva um navio por um caminho marcado, com um balanco leve ---------------------------------------------------------
    private static final class Rail { java.util.UUID id; double[][] pts; double speed, s, y; int at; boolean over; }
    private static final Map<java.util.UUID, Rail> RAILS = new java.util.concurrent.ConcurrentHashMap<>();
    /** Navio pela ordem de tamanho: 1 e o maior. */
    static dev.ryanhcode.sable.sublevel.SubLevel nth(Iterable<? extends dev.ryanhcode.sable.sublevel.SubLevel> all, String n) {
        var l = new ArrayList<dev.ryanhcode.sable.sublevel.SubLevel>(); all.forEach(l::add);
        l.sort(java.util.Comparator.comparingDouble(x -> { var z = x.getPlot().getBoundingBox(); return -(z.maxX() - z.minX() + 1.0) * (z.maxY() - z.minY() + 1) * (z.maxZ() - z.minZ() + 1); })); int i = Integer.parseInt(n) - 1; return i < l.size() ? l.get(i) : null;
    }
    static dev.ryanhcode.sable.sublevel.SubLevel served(net.minecraft.server.level.ServerLevel l, String id) {
        if (id.matches("[1-9]")) return nth(dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l).getAllSubLevels(), id);
        dev.ryanhcode.sable.sublevel.SubLevel best = null; double big = 0;
        for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l).getAllSubLevels()) { var z = sub.getPlot().getBoundingBox(); double v = (z.maxX() - z.minX() + 1.0) * (z.maxY() - z.minY() + 1) * (z.maxZ() - z.minZ() + 1); if (id.equals("maior") ? v > big : sub.getUniqueId().toString().startsWith(id)) { big = v; best = sub; } }
        return best;
    }
    /** trilho <navio|maior> <velocidade> <altura do centro ou 0> x,z;x,z;... | trilho <navio> para */
    static void rail(net.minecraft.server.level.ServerLevel l, String v) {
        var a = v.trim().split("\\s+"); var ship = served(l, a[0]); if (ship == null) { FbRemoteQa.log("trilho sem navio " + a[0]); return; }
        if (a[1].equals("para")) { RAILS.remove(ship.getUniqueId()); return; }
        var r = new Rail(); r.id = ship.getUniqueId(); r.speed = Double.parseDouble(a[1]); r.y = Double.parseDouble(a[2]); if (r.y == 0) r.y = ship.logicalPose().position().y();
        var l0 = new ArrayList<double[]>(); for (var q : a[3].split(";")) l0.add(nums(q)); r.pts = l0.toArray(new double[0][]); RAILS.put(r.id, r); FbRemoteQa.log("trilho " + r.id.toString().substring(0, 8) + " altura " + r.y);
    }
    @SubscribeEvent static void rails(net.neoforged.neoforge.event.tick.LevelTickEvent.Pre e) {
        if (RAILS.isEmpty() || !(e.getLevel() instanceof net.minecraft.server.level.ServerLevel l)) return;
        for (var r : RAILS.values()) {
            if (!(served(l, r.id.toString()) instanceof dev.ryanhcode.sable.sublevel.ServerSubLevel ship)) continue;
            r.s += r.speed / 20; double left = r.s; int i = 0; for (; i < r.pts.length - 2; i++) { double d = Math.hypot(r.pts[i + 1][0] - r.pts[i][0], r.pts[i + 1][1] - r.pts[i][1]); if (left < d) break; left -= d; }
            var p = r.pts[i]; var q = r.pts[i + 1]; double d = Math.max(.01, Math.hypot(q[0] - p[0], q[1] - p[1])), k = Math.min(1, left / d), t = l.getGameTime() / 20.0;
            double x = p[0] + (q[0] - p[0]) * k, z = p[1] + (q[1] - p[1]) * k, y = r.y + .22 * Math.sin(t * .9), way = Math.atan2(-(q[0] - p[0]), -(q[1] - p[1]));
            var o = new Quaterniond().rotateY(way).rotateX(Math.toRadians(1.1 * Math.sin(t * .8 + 1))).rotateZ(Math.toRadians(1.6 * Math.sin(t * .6)));
            var body = dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle.of(ship); if (!body.isValid()) continue;
            var from = ship.logicalPose().position(); double dx = x - from.x(), dy = y - from.y(), dz = z - from.z(); if (r.at++ > 0) { var turned = new Quaterniond(ship.logicalPose().orientation()).slerp(o, .1); o = turned; }
            for (var part : dev.ryanhcode.sable.api.SubLevelHelper.getConnectedChain(ship)) if (part instanceof dev.ryanhcode.sable.sublevel.ServerSubLevel s) {
                var b = dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle.of(s); if (!b.isValid()) continue; var c = s.logicalPose().position();
                b.teleport(new Vector3d(c.x() + dx, c.y() + dy, c.z() + dz), s == ship ? o : new Quaterniond(s.logicalPose().orientation()));
                double vx = (q[0] - p[0]) / d * r.speed, vz = (q[1] - p[1]) / d * r.speed; if (k >= 1) vx = vz = 0;
                b.addLinearAndAngularVelocity(new Vector3d(vx, 0, vz).sub(b.getLinearVelocity(new Vector3d())), b.getAngularVelocity(new Vector3d()).negate(new Vector3d()));
            }
        }
    }
    /** Troca a parte de fora do casco, ate a altura pedida, por outro bloco. */
    static void plate(net.minecraft.server.level.ServerLevel l, String v) {
        var a = v.trim().split("\\s+"); var ship = served(l, a[0]); if (ship == null) return; int top = Integer.parseInt(a[1]); var b = ship.getPlot().getBoundingBox(); var out = new ArrayList<net.minecraft.core.BlockPos>(); var p = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int y = b.minY(); y <= Math.min(b.maxY(), b.minY() + top); y++) for (int z = b.minZ(); z <= b.maxZ(); z++) for (int x = b.minX(); x <= b.maxX(); x++) {
            var st = l.getBlockState(p.set(x, y, z)); if (!st.isCollisionShapeFullBlock(l, p) || !(st.is(net.minecraft.tags.BlockTags.PLANKS) || st.is(net.minecraft.tags.BlockTags.LOGS)) && a.length < 4) continue;
            // De fora: em linha reta para algum lado (ou para baixo) nao ha mais nada.
            boolean seen = true; for (int q = x + 1; q <= b.maxX() && seen; q++) seen = l.getBlockState(p.set(q, y, z)).isAir(); if (!seen) { seen = true; for (int q = x - 1; q >= b.minX() && seen; q--) seen = l.getBlockState(p.set(q, y, z)).isAir(); }
            if (!seen) { seen = true; for (int q = y - 1; q >= b.minY() && seen; q--) seen = l.getBlockState(p.set(x, q, z)).isAir(); }
            if (!seen) { seen = true; for (int q = z - 1; q >= b.minZ() && seen; q--) seen = l.getBlockState(p.set(x, y, q)).isAir(); } if (!seen) { seen = true; for (int q = z + 1; q <= b.maxZ() && seen; q++) seen = l.getBlockState(p.set(x, y, q)).isAir(); }
            if (seen) out.add(new net.minecraft.core.BlockPos(x, y, z));
        }
        var to = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(a[2])).defaultBlockState(); int n = 0; for (var q : out) if (l.setBlock(q, to, 2 | 16)) n++;
        FbRemoteQa.log("casco " + n + " de " + a[2]);
    }

    /** Quem filma e fantasma e vai junto com a camera, para o mundo carregar em volta dela. */
    /** Nada de contorno de bloco mirado no filme. */
    @SubscribeEvent static void outline(net.neoforged.neoforge.client.event.RenderHighlightEvent.Block e) { if (on() || posed) e.setCanceled(true); }
    @SubscribeEvent static void along(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) { var p = Minecraft.getInstance().player; if (posed && path != null && p != null && p.isSpectator() && !glued && at.lengthSqr() > 1) { p.setDeltaMovement(Vec3.ZERO); var back = dir(yaw, 0); p.setPos(at.x - back.x * 7, at.y + 5, at.z - back.z * 7); } }
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void serve(ServerTickEvent.Pre e) {
        while (rolling) try { if (TURN.tryAcquire(200, TimeUnit.MILLISECONDS)) return; } catch (InterruptedException x) { return; }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void served(ServerTickEvent.Post e) { if (rolling) done++; }

    private static java.lang.reflect.Field last, count;
    private static Object clock;
    private static float seconds;
    /** O relogio do shader segue o filme e nao o da parede. */
    private static void shader() {
        try {
            if (clock == null) {
                var c = Class.forName("net.irisshaders.iris.uniforms.SystemTimeUniforms"); clock = c.getField("TIMER").get(null);
                last = clock.getClass().getDeclaredField("lastStartTime"); last.setAccessible(true); count = clock.getClass().getDeclaredField("frameTimeCounter"); count.setAccessible(true);
            }
            last.set(clock, java.util.OptionalLong.of(net.minecraft.Util.getNanos() - (long) (step * 50_000_000L))); count.setFloat(clock, 100 + (seconds += step * .05f));
        } catch (ReflectiveOperationException | LinkageError e) { FbRemoteQa.log("sem relogio do shader " + e); clock = null; }
    }

    // ---- Camera ----------------------------------------------------------------------------------------------------------------

    static dev.ryanhcode.sable.sublevel.SubLevel hull() {
        var mc = Minecraft.getInstance(); dev.ryanhcode.sable.sublevel.SubLevel best = null; double far = 1e12;
        if (ship.matches("[1-9]")) return nth(dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(mc.level).getAllSubLevels(), ship);
        for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(mc.level).getAllSubLevels()) {
            if (!ship.isEmpty() && !sub.getUniqueId().toString().startsWith(ship)) continue;
            var q = sub.logicalPose().position(); var z = sub.getPlot().getBoundingBox(); double d = ship.isEmpty() ? -(z.maxX() - z.minX() + 1.0) * (z.maxY() - z.minY() + 1) * (z.maxZ() - z.minZ() + 1) : mc.player.distanceToSqr(q.x(), q.y(), q.z()); if (d < far) { far = d; best = sub; }
        }
        return best;
    }

    /** Coordenada contada do canto do navio. */
    private static Vec3 plot(dev.ryanhcode.sable.sublevel.SubLevel sub, Vec3 v) { var b = sub.getPlot().getBoundingBox(); return v.add(b.minX(), b.minY(), b.minZ()); }
    private static Vec3 dir(double yaw, double pitch) { double y = Math.toRadians(yaw), p = Math.toRadians(pitch); return new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)); }

    static SmpTalkClient.Shot shot(float partial) {
        if (!posed) return null;
        if (path != null) return travel(partial);
        double k = frames <= 1 ? 0 : Math.clamp(frame / (double) (frames - 1), 0, 1); if (soft) k = k * k * (3 - 2 * k);
        var c = new double[6]; for (int i = 0; i < 6; i++) c[i] = from[i] + (to[i] - from[i]) * k;
        fov = c[5]; roll = 0;
        at = new Vec3(c[0], c[1], c[2]); yaw = (float) c[3]; pitch = (float) c[4];
        if (!aboard && !beside) return new SmpTalkClient.Shot(at, yaw, pitch);
        var sub = hull(); if (sub == null) return null;
        if (beside) {
            // Ao lado do navio: x e z contados dele no comeco da cena, y do mundo; segue diz quanto a camera acompanha.
            var here = sub.logicalPose().position(); var o = ((dev.ryanhcode.sable.sublevel.ClientSubLevel) sub).renderPose(partial).position();
            if (origin == null) origin = new Vec3(here.x(), 0, here.z());
            at = at.add(origin.x + (o.x() - origin.x) * chase, 0, origin.z + (o.z() - origin.z) * chase);
            return new SmpTalkClient.Shot(at, yaw, pitch);
        }
        var pose = ((dev.ryanhcode.sable.sublevel.ClientSubLevel) sub).renderPose(partial);
        at = pose.transformPosition(plot(sub, at));
        var q = new Quaterniond(pose.orientation());
        var f = q.transform(j(dir(c[3], c[4])));
        yaw = (float) Math.toDegrees(Math.atan2(-f.x, f.z)); pitch = (float) Math.toDegrees(-Math.asin(Math.clamp(f.y, -1, 1)));
        roll = 0; // O jogo ignora a inclinacao da camera aqui: o horizonte fica reto e o navio balanca.
        return new SmpTalkClient.Shot(at, yaw, pitch);
    }
    /** Catmull-Rom pelos pontos, com entrada e saida macias. */
    private static double[] along(double k) {
        int n = path.length; if (n == 1) return path[0].clone();
        double s = k * (n - 1); int i = Math.min(n - 2, (int) s); double u = s - i; var a = path[Math.max(0, i - 1)]; var b = path[i]; var c = path[i + 1]; var d = path[Math.min(n - 1, i + 2)]; var o = new double[b.length];
        for (int q = 0; q < o.length; q++) o[q] = n == 2 ? b[q] + (c[q] - b[q]) * u : .5 * (2 * b[q] + (c[q] - a[q]) * u + (2 * a[q] - 5 * b[q] + 4 * c[q] - d[q]) * u * u + (3 * b[q] - a[q] - 3 * c[q] + d[q]) * u * u * u);
        return o;
    }
    private static double eased(double k) { return switch (ease) { case "reta" -> k; case "entra" -> k * k * (2 - k); case "sai" -> 1 - (1 - k) * (1 - k) * (1 + k); case "leve" -> k + (k * k * (3 - 2 * k) - k) * .5; default -> k * k * (3 - 2 * k); }; }

    /** Quem a camera olha: x,y,z | eu | nome de ator | navio | navio:id | tipo de bicho | a|b para o meio dos dois. */
    private static float facing;
    static Vec3 subject(String who, float partial) {
        var mc = Minecraft.getInstance();
        if (who.contains("|")) { Vec3 all = Vec3.ZERO; var p = who.split("\\|"); for (var w : p) { var v = subject(w, partial); if (v == null) return null; all = all.add(v); } return all.scale(1.0 / p.length); }
        if (who.matches("[-0-9.,]+")) { var n = nums(who); facing = 0; return new Vec3(n[0], n[1], n[2]); }
        if (who.startsWith("navio")) {
            var keep = ship; ship = who.contains(":") ? who.substring(6) : ""; var h = hull(); ship = keep; if (h == null) return null;
            var pose = ((dev.ryanhcode.sable.sublevel.ClientSubLevel) h).renderPose(partial); var n = new Quaterniond(pose.orientation()).transform(new Vector3d(0, 0, -1)); facing = (float) Math.toDegrees(Math.atan2(-n.x, n.z));
            var b = h.getPlot().getBoundingBox(); var c = pose.transformPosition(new Vec3((b.minX() + b.maxX() + 1) / 2.0, b.minY() + (b.maxY() - b.minY()) * .3, (b.minZ() + b.maxZ() + 1) / 2.0)); return c;
        }
        net.minecraft.world.entity.Entity best = null; double far = 1e12;
        for (var e : mc.level.entitiesForRendering()) {
            boolean ok = who.equals("eu") ? e == mc.player : e instanceof net.minecraft.world.entity.player.Player p && p.getGameProfile().getName().equals(who) || !(e instanceof net.minecraft.world.entity.player.Player) && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().contains(who);
            if (ok && e.distanceToSqr(mc.player) < far) { far = e.distanceToSqr(mc.player); best = e; }
        }
        if (best == null) return null;
        facing = best instanceof net.minecraft.world.entity.LivingEntity l ? net.minecraft.util.Mth.rotLerp(partial, l.yBodyRotO, l.yBodyRot) : best.getViewYRot(partial);
        return best.getPosition(partial).add(0, best.getBbHeight() * .62, 0);
    }

    private static SmpTalkClient.Shot travel(float partial) {
        int now = frames <= 1 ? (int) (System.nanoTime() / 50_000_000L) : frame * blur + sub;
        if (now == stamp && at != null) return new SmpTalkClient.Shot(at, yaw, pitch);
        stamp = now;
        double raw = frames <= 1 ? 0 : Math.clamp((frame + (blur > 1 ? (sub + .5) / blur / 2 : 0)) / (double) (frames - 1), 0, 1), k = eased(raw); var c = along(k);
        Vec3 t = null;
        if (!aimAt.isEmpty()) {
            t = subject(aimAt, partial); if (t == null) { if (soften == null) return null; t = soften; } else t = t.add(plus);
            if (first == null) first = t; if (still) t = first;
            // O alvo treme a cada tique; o olhar vai atras dele devagar.
            if (soften == null || frames <= 1) soften = t; else soften = soften.lerp(t, Math.min(1, glide * 24 * step / 20 / Math.max(.2, 1)));
            t = soften;
        }
        if (Double.isNaN(turn0) || bodyTurn) turn0 = facing;
        double lens = orbit ? c[3] : c[5];
        if (orbit) { double a = Math.toRadians(turn0 + c[0]); at = t.add(-Math.sin(a) * c[1], c[2], Math.cos(a) * c[1]); }
        else if (aboard || beside) { var h = hull(); if (h == null) return null; var pose = ((dev.ryanhcode.sable.sublevel.ClientSubLevel) h).renderPose(partial);
            if (aboard) at = pose.transformPosition(plot(h, new Vec3(c[0], c[1], c[2]))); else { var o = pose.position(); if (origin == null) origin = new Vec3(o.x(), 0, o.z()); at = new Vec3(origin.x + (o.x() - origin.x) * chase + c[0], c[1], origin.z + (o.z() - origin.z) * chase + c[2]); } }
        else at = new Vec3(c[0], c[1], c[2]);
        fov = lens; double tall = Math.tan(Math.toRadians(fov / 2)), wide = tall * 16 / 9;
        if (t != null) {
            var d = t.subtract(at); double y = Math.toDegrees(Math.atan2(d.z, d.x)) - 90, p = -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
            double x0 = tx + (tx2 - tx) * k, y0 = ty + (ty2 - ty) * k;
            yaw = (float) (y - Math.toDegrees(Math.atan((x0 - .5) * 2 * wide)) / Math.max(.3, Math.cos(Math.toRadians(p)))); pitch = (float) (p - Math.toDegrees(Math.atan((y0 - .5) * 2 * tall)));
        } else { yaw = (float) c[3]; pitch = (float) c[4]; if (aboard) { var h = hull(); var f = new Quaterniond(((dev.ryanhcode.sable.sublevel.ClientSubLevel) h).renderPose(partial).orientation()).transform(j(dir(c[3], c[4]))); yaw = (float) Math.toDegrees(Math.atan2(-f.x, f.z)); pitch = (float) Math.toDegrees(-Math.asin(Math.clamp(f.y, -1, 1))); } }
        if (shake > 0) { double s = raw * frames / 24.0; yaw += (float) (shake * (Math.sin(s * 2.1) * .5 + Math.sin(s * 4.7 + 1) * .22 + Math.sin(s * 9.3 + 2) * .08)); pitch += (float) (shake * (Math.sin(s * 1.7 + 3) * .42 + Math.sin(s * 5.3 + 4) * .2 + Math.sin(s * 10.1) * .08)); }
        roll = (float) (tilt0 + (tilt1 - tilt0) * k);
        return new SmpTalkClient.Shot(at, yaw, pitch);
    }
    private static Vector3d j(Vec3 v) { return new Vector3d(v.x, v.y, v.z); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void angles(ViewportEvent.ComputeCameraAngles e) { if (posed) { e.setYaw(yaw); e.setPitch(pitch); e.setRoll(roll); } }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void lens(ViewportEvent.ComputeFov e) { if (posed) e.setFOV(fov); }

    /** Onde cada ponto do conves cai na tela: x e y de 0 a 1 e o tamanho de um bloco em alturas de tela. */
    static String project(float partial) {
        var s = new StringBuilder(); var mc = Minecraft.getInstance(); double wide = mc.getWindow().getWidth() / (double) mc.getWindow().getHeight(), t = Math.tan(Math.toRadians(fov / 2));
        var f = dir(yaw, pitch); var u0 = dir(yaw, pitch - 90); var r0 = f.cross(u0); double a = Math.toRadians(roll);
        var u = u0.scale(Math.cos(a)).add(r0.scale(Math.sin(a))); var r = r0.scale(Math.cos(a)).subtract(u0.scale(Math.sin(a)));
        for (var m : marks) {
            var p = m; if (aboard) { var sub = hull(); if (sub != null) p = ((dev.ryanhcode.sable.sublevel.ClientSubLevel) sub).renderPose(partial).transformPosition(plot(sub, m)); }
            var d = p.subtract(at); double z = d.dot(f);
            s.append(String.format(Locale.ROOT, " %.5f,%.5f,%.5f", .5 + d.dot(r) / z / t / wide / 2, .5 - d.dot(u) / z / t / 2, 1 / z / t / 2));
        }
        var v = view(partial); if (v != null) for (int i = 0; i < 15; i += 3) s.append(String.format(Locale.ROOT, " %.5f,%.5f,%.5f", v[i], v[i + 1], v[i + 2]));
        return s.toString();
    }
    /** A camera em blocos do navio, no formato de FbReel.view. O sol segue a inclinacao que o Photon usa. */
    static float tilt = -35;
    /** tela=2: some com vida, mira, barra e chat; fica so a interface dos mods de pesca. */
    static boolean bare;
    static float[] view(float partial) {
        var sub = aboard ? hull() : null; if (sub == null) return null; var mc = Minecraft.getInstance();
        double k = frames <= 1 ? 0 : Math.clamp(frame / (double) (frames - 1), 0, 1); if (soft) k = k * k * (3 - 2 * k);
        var q = new Quaterniond(((dev.ryanhcode.sable.sublevel.ClientSubLevel) sub).renderPose(partial).orientation()).conjugate();
        var f = q.transform(j(dir(yaw, pitch))); var u = q.transform(j(dir(yaw, pitch - 90)));
        var sun = new org.joml.Matrix4f().rotateY((float) -Math.PI / 2).rotateZ((float) Math.toRadians(tilt)).rotateX(mc.level.getTimeOfDay(partial) * (float) Math.PI * 2).transformDirection(new org.joml.Vector3f(0, 1, 0));
        var l = q.transform(new Vector3d(sun)); var o = new float[15];
        for (int i = 0; i < 3; i++) o[i] = (float) (from[i] + (to[i] - from[i]) * k);
        o[3] = (float) f.x; o[4] = (float) f.y; o[5] = (float) f.z; o[6] = (float) u.x; o[7] = (float) u.y; o[8] = (float) u.z; o[9] = (float) fov; o[12] = (float) l.x; o[13] = (float) l.y; o[14] = (float) l.z;
        return o;
    }

    /** Ensaio ao vivo: o elenco de uma lista por cima do mundo, com a camera parada. */
    static String stage = "", list = ""; static int people;
    private static final List<net.minecraft.client.player.AbstractClientPlayer> CAST = new ArrayList<>();
    static void rehearse(String v) { var p = v.trim().split("\\s+"); if (p.length < 3) { stage = ""; return; } stage = p[0]; list = p[1]; people = Integer.parseInt(p[2]); FbCast.load(); CAST.clear(); for (int i = 0; i < people; i++) CAST.add(FbKingsClient.extra(i)); Minecraft.getInstance().options.hideGui = false; }
    @SubscribeEvent static void quiet(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre e) { if (!stage.isEmpty() || bare && posed && !e.getName().getNamespace().startsWith("reel")) e.setCanceled(true); }
    @SubscribeEvent(priority = EventPriority.LOWEST) static void overlay(net.neoforged.neoforge.client.event.RenderGuiEvent.Post e) {
        if (stage.isEmpty() || rolling || !posed) return;
        float part = e.getPartialTick().getGameTimeDeltaPartialTick(true); var v = view(part); if (v == null) return;
        var spots = FbCast.spots(list); if (spots.isEmpty()) return; var l = new ArrayList<FbCast.Actor>();
        for (int i = 0; i < people; i++) { var s = spots.get(i % spots.size()); l.add(new FbCast.Actor(CAST.get(i), s, FbKingsClient.arms(FbPerson.Role.values()[i % 10], s.arms()))); }
        FbCast.draw(e.getGuiGraphics(), stage, v, new float[]{1, 1}, l, Minecraft.getInstance().level.getGameTime() + part, part, 1);
    }

    // ---- Quadros ------------------------------------------------------------------------------------------------------------------

    static float partial;
    @SubscribeEvent(priority = EventPriority.HIGHEST) static void pre(RenderFrameEvent.Pre e) { partial = e.getPartialTick().getGameTimeDeltaPartialTick(true); if (rolling) shader(); }

    @SubscribeEvent(priority = EventPriority.LOWEST) static void post(RenderFrameEvent.Post e) {
        if (!rolling) return;
        var mc = Minecraft.getInstance();
        if (frame >= 0) {
            var folder = mc.gameDirectory.toPath().resolve("filme/" + name);
            try { Files.createDirectories(folder); } catch (java.io.IOException x) { FbRemoteQa.log("filme " + x); }
            if (sub == 0) NOTES.append(frame).append(project(partial)).append('\n');
            var img = Screenshot.takeScreenshot(mc.getMainRenderTarget()); var file = folder.resolve(String.format("q%04d.png", frame));
            if (blur > 1) {
                int w = img.getWidth(), h = img.getHeight(); if (sum == null) sum = new int[w * h * 3]; var px = img.getPixelsRGBA();
                for (int i = 0; i < px.length; i++) { int v = px[i]; sum[i * 3] += v & 255; sum[i * 3 + 1] += v >> 8 & 255; sum[i * 3 + 2] += v >> 16 & 255; }
                if (++sub < blur) { img.close(); return; }
                for (int i = 0; i < px.length; i++) { img.setPixelRGBA(i % w, i / w, 0xFF000000 | sum[i * 3 + 2] / blur << 16 | sum[i * 3 + 1] / blur << 8 | sum[i * 3] / blur); }
                java.util.Arrays.fill(sum, 0); sub = 0;
            }
            DISK.submit(() -> { try (img) { img.writeToFile(file); } catch (Exception x) { FbRemoteQa.log("quadro " + x); } });
            if (frame % 24 == 0) FbRemoteQa.log("filme " + name + " " + frame + "/" + frames);
        }
        if (++frame >= frames) {
            rolling = false; frame = frames - 1;
            try { Files.writeString(mc.gameDirectory.toPath().resolve("filme/" + name + "/pontos.txt"), NOTES); } catch (java.io.IOException x) { FbRemoteQa.log("pontos " + x); }
            DISK.submit(() -> { try { Files.writeString(Path.of(mc.gameDirectory.getPath(), "filme", name, "pronto"), "ok"); } catch (java.io.IOException x) { FbRemoteQa.log("pronto " + x); } });
        }
    }

    /** O que ha a bordo: tamanho, rumo e um mapa do conves para escolher onde a camera e as pessoas ficam. */
    static void chart() {
        var mc = Minecraft.getInstance();
        for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(mc.level).getAllSubLevels()) {
            var q = sub.logicalPose().position(); var o = new Quaterniond(sub.logicalPose().orientation()); var n = o.transform(new Vector3d(0, 0, -1));
            FbRemoteQa.log(String.format(Locale.ROOT, "navio %s em %.1f %.1f %.1f norte dele aponta %.0f caixa %s dista %.0f", sub.getUniqueId().toString().substring(0, 8), q.x(), q.y(), q.z(), Math.toDegrees(Math.atan2(-n.x, n.z)), sub.getPlot().getBoundingBox(), Math.sqrt(mc.player.distanceToSqr(q.x(), q.y(), q.z()))));
        }
    }
    /** Abre ou recolhe todo o pano do maior navio, sem precisar de tripulacao. */
    static void sails(double share) {
        ship = ""; var h = hull(); if (h == null) return; var id = h.getUniqueId(); var server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> { for (var level : server.getAllLevels()) { var c = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(level); if (c == null) continue;
            for (var sub : c.getAllSubLevels()) if (sub.getUniqueId().equals(id)) try {
                var k = Class.forName("com.toin.piratesableseas.navigation.ShipControls");
                for (var m : k.getMethods()) if (m.getName().equals("canvas") && m.getParameterTypes()[1].isInstance(sub)) m.invoke(null, level, sub, share);
                for (var m : k.getMethods()) if (m.getName().equals("trimAll")) m.invoke(null, level, sub);
                FbRemoteQa.log("velas " + share);
            } catch (ReflectiveOperationException e) { FbRemoteQa.log("velas " + e); } } });
    }
    static void deck(String id) {
        ship = id; var sub = hull(); if (sub == null) return; var mc = Minecraft.getInstance(); var b = sub.getPlot().getBoundingBox(); var p = new net.minecraft.core.BlockPos.MutableBlockPos();
        var s = new StringBuilder("conves " + b + "\n");
        for (int z = b.minZ(); z <= b.maxZ(); z++) { s.append(String.format("%6d ", z)); for (int x = b.minX(); x <= b.maxX(); x++) {
            // Piso mais alto com tres blocos livres acima.
            int best = -1; for (int y = b.maxY(); y >= b.minY(); y--) if (!mc.level.getBlockState(p.set(x, y, z)).getCollisionShape(mc.level, p).isEmpty() && mc.level.getBlockState(p.set(x, y + 1, z)).getCollisionShape(mc.level, p).isEmpty() && mc.level.getBlockState(p.set(x, y + 2, z)).getCollisionShape(mc.level, p).isEmpty()) { best = y - b.minY(); break; }
            s.append(best < 0 ? " ." : best < 36 ? " " + Character.forDigit(best, 36) : " +"); } s.append('\n'); }
        try { Files.createDirectories(mc.gameDirectory.toPath().resolve("medidas")); Files.writeString(mc.gameDirectory.toPath().resolve("medidas/conves.txt"), s); } catch (java.io.IOException e) { FbRemoteQa.log("conves " + e); }
    }
}
