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
    static void free() { posed = false; Minecraft.getInstance().options.hideGui = false; }

    private static double[] nums(String s) { var p = s.split(","); var o = new double[p.length]; for (int i = 0; i < o.length; i++) o[i] = Double.parseDouble(p[i]); return o; }

    static void aim(String v, boolean film) {
        Map<String, String> m = new HashMap<>();
        for (var x : v.trim().split("\\s+")) { int i = x.indexOf('='); if (i > 0) m.put(x.substring(0, i), x.substring(i + 1)); }
        aboard = "navio".equals(m.get("base")); beside = "junto".equals(m.get("base")); chase = Double.parseDouble(m.getOrDefault("segue", "0")); origin = null; ship = m.getOrDefault("navio", "");
        from = nums(m.get("de")); to = m.containsKey("ate") ? nums(m.get("ate")) : from;
        soft = !"reta".equals(m.get("curva"));
        var l = new ArrayList<Vec3>();
        if (m.containsKey("pontos")) for (var p : m.get("pontos").split(";")) { var n = nums(p); l.add(new Vec3(n[0], n[1], n[2])); }
        marks = l;
        Minecraft.getInstance().options.hideGui = !m.containsKey("tela"); // tela=1 filma tambem a interface
        posed = !m.containsKey("tela"); frame = 0; frames = 1; warm = 0;
        if (!film) return;
        name = m.get("nome"); frames = Integer.parseInt(m.get("q")); warm = Integer.parseInt(m.getOrDefault("aquece", "24")); step = 20f / Float.parseFloat(m.getOrDefault("fps", "24"));
        save = true; frame = -warm; NOTES.setLength(0);
        TURN.drainPermits(); granted = done = 0; rolling = true;
    }

    // ---- Tempo ---------------------------------------------------------------------------------------------------------------

    /** O cliente anda sempre a mesma fracao de tique por quadro. */
    public static float step() { return rolling ? step : -1; }
    /** Um tique do servidor para cada tique do cliente. */
    public static void ticking(int n) {
        long end = System.nanoTime() + 60_000_000_000L;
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
    @SubscribeEvent static void quiet(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre e) { if (!stage.isEmpty()) e.setCanceled(true); }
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
            NOTES.append(frame).append(project(partial)).append('\n');
            var img = Screenshot.takeScreenshot(mc.getMainRenderTarget()); var file = folder.resolve(String.format("q%04d.png", frame));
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
