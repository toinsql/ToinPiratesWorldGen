package com.com.toin.tpirateswg.tpirateswg;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Dirige o jogo completo por arquivo, uma ordem por linha. Parado sem -Dtpirateswg.roteiro=<arquivo>. */
@EventBusSubscriber(modid = tpirateswg.MODID, value = Dist.CLIENT)
final class FbRemoteQa {
    private static final String FILE = System.getProperty("tpirateswg.roteiro", "");
    static final boolean ON = !FILE.isEmpty();
    private static final ArrayDeque<String> TODO = new ArrayDeque<>();
    private static int read, wait, clock;

    private FbRemoteQa() {}

    /** Fotografa a pilha do servidor 40 vezes por segundo e diz onde ele gasta o tempo. */
    private static void profile(int seconds) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null) return;
        var worker = new Thread(() -> {
            var t = server.getRunningThread();
            var hits = new java.util.HashMap<String, Integer>();
            int all = 0, busy = 0;
            long end = System.nanoTime() + seconds * 1_000_000_000L;
            while (System.nanoTime() < end) {
                var s = t.getStackTrace();
                all++;
                boolean idle = false;
                for (var f : s) if (f.getMethodName().equals("waitUntilNextTick")) idle = true;
                if (!idle) {
                    busy++;
                    var seen = new java.util.HashSet<String>();
                    for (var f : s) { String k = f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + "." + f.getMethodName(); if (seen.add(k)) hits.merge(k, 1, Integer::sum); }
                }
                try { Thread.sleep(25); } catch (InterruptedException e) { return; }
            }
            int work = Math.max(1, busy);
            var out = new StringBuilder("perfil ocupado " + busy * 100 / Math.max(1, all) + "%");
            hits.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(90).forEach(e -> out.append(" | ").append(e.getValue() * 100 / work).append("% ").append(e.getKey()));
            log(out.toString());
        }, "perfil");
        worker.setDaemon(true);
        worker.start();
    }

    /** Vigia: quando o servidor para por mais de um segundo e meio, anota onde ele estava. */
    private static void watch() {
        var worker = new Thread(() -> {
            int tick = -1; long since = System.nanoTime(); var seen = new java.util.HashMap<String, Integer>(); int shots = 0;
            while (true) {
                try { Thread.sleep(50); } catch (InterruptedException e) { return; }
                var s = Minecraft.getInstance().getSingleplayerServer();
                if (s == null || !s.isReady()) { tick = -1; since = System.nanoTime(); continue; }
                double still = (System.nanoTime() - since) / 1e9;
                if (s.getTickCount() != tick) {
                    if (shots > 0 && still > 1.5) { int n = shots; var out = new StringBuilder(String.format("parada de %.1f s", still)); seen.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(26).forEach(e -> out.append(" | ").append(e.getValue() * 100 / n).append("% ").append(e.getKey())); log(out.toString()); }
                    tick = s.getTickCount(); since = System.nanoTime(); seen.clear(); shots = 0; continue;
                }
                if (still < .4) continue;
                shots++;
                var once = new java.util.HashSet<String>();
                for (var f : s.getRunningThread().getStackTrace()) { String c = f.getClassName(); if (c.startsWith("java.") || c.startsWith("jdk.")) continue; String k = c.substring(c.lastIndexOf('.') + 1) + "." + f.getMethodName(); if (!k.contains("lambda") && !k.contains("MinecraftServer") && !k.contains("EventLoop") && once.add(k)) seen.merge(k, 1, Integer::sum); }
            }
        }, "vigia");
        worker.setDaemon(true);
        worker.start();
    }
    private static boolean watching;

    private static int idle, held;
    private static float[] look;
    private static java.util.function.BooleanSupplier until;
    private static boolean forever;
    static void log(String s) { com.mojang.logging.LogUtils.getLogger().warn("ROTEIRO | {}", s); }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (FILE.isEmpty()) return;
        if (!watching) { watching = true; watch(); }
        var mc = Minecraft.getInstance();
        // O teste nao prende o mouse de quem esta usando o computador, nem deixa o mouse mexer na camera.
        if (mc.mouseHandler.isMouseGrabbed() && !mc.options.keyAttack.isDown()) mc.mouseHandler.releaseMouse();
        if (!follow.isEmpty() && mc.level != null && mc.player != null) for (var x : mc.level.entitiesForRendering()) if (x instanceof FbDivinity f) { var d = (f.stage() == 4 && f.form() == 1 ? net.minecraft.world.phys.Vec3.atBottomCenterOf(f.home()).add(0, 26, -70) : f.position().add(0, Double.parseDouble(follow), 0)).subtract(mc.player.getEyePosition()); look = new float[]{(float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()))}; }
        if (look != null && mc.player != null) { mc.player.setYRot(look[0]); mc.player.setXRot(look[1]); mc.player.yRotO = look[0]; mc.player.xRotO = look[1]; }
        if (++clock % 10 == 0) try {
            Path p = Path.of(FILE);
            if (Files.exists(p)) { var all = Files.readAllLines(p); for (; read < all.size(); read++) { var o = all.get(read).strip(); if (o.equals("corta")) { TODO.clear(); FbTake.forget(); wait = 0; until = null; log("cortou a fila"); } else if (!o.isEmpty()) TODO.add(o); } }
        } catch (Exception x) { log(x.toString()); }
        if (FbTake.on()) { for (var o : FbTake.due()) { var a = o.split(" ", 2); try { run(mc, a[0], a.length > 1 ? a[1] : ""); log("deixa " + o); } catch (Throwable x) { log("FALHA " + o + " " + x); } } return; }
        if (wait > 0) { wait--; idle = 0; return; }
        if (until != null) { idle = 0; if (!until.getAsBoolean() && ++held < (SmpErrandsQa.busy ? 16000 : 2400)) return; if (held > 0) log("chegou em " + held + " ticks"); until = null; held = 0; wait = quick ? 0 : 20; quick = false; return; }
        // Sem mais nada para fazer, devolve a vez a quem esta na fila.
        if (!TODO.isEmpty()) idle = 0; else if (read > 0 && !forever && ++idle == 100) { log("fim do roteiro"); mc.stop(); return; }
        while (wait == 0 && until == null && !FbTake.on() && !TODO.isEmpty()) {
            String[] a = TODO.poll().split(" ", 2); String v = a.length > 1 ? a[1] : "";
            try { run(mc, a[0], v); log("ok " + a[0] + " " + v); } catch (Throwable x) { log("FALHA " + a[0] + " " + v + " " + x); }
        }
    }

    /** Avisos de outros mods na primeira tela: fecha como a pessoa faria. */
    private static void pass(Minecraft mc) { if (mc.screen != null && mc.getOverlay() == null && !mc.screen.getClass().getName().startsWith("net.minecraft")) for (var w : java.util.List.copyOf(mc.screen.children()).reversed()) if (w instanceof net.minecraft.client.gui.components.Button b && b.active && b.visible) { log("aperta " + b.getMessage().getString()); b.onPress(); return; } }

    /** Ouve a resposta dos comandos, que nao aparece na tela. */
    private static final net.minecraft.commands.CommandSource EAR = new net.minecraft.commands.CommandSource() {
        @Override public void sendSystemMessage(net.minecraft.network.chat.Component c) { log("resposta " + c.getString()); }
        @Override public boolean acceptsSuccess() { return true; }
        @Override public boolean acceptsFailure() { return true; }
        @Override public boolean shouldInformAdmins() { return false; }
    };
    private static int asked;
    private static volatile boolean arrived;
    private static boolean quick;
    private static String follow = "";

    private static void run(Minecraft mc, String op, String v) throws Exception {
        switch (op) {
            case "abre" -> { mc.options.pauseOnLostFocus = false; if (mc.getOverlay() != null || !(mc.screen instanceof FbMenuScreen)) { TODO.addFirst("abre " + v); wait = 20; pass(mc); return; } wait = 40; mc.tell(() -> mc.createWorldOpenFlows().openWorld(v, () -> log("nao abriu"))); }
            case "conecta" -> { mc.options.pauseOnLostFocus = false; if (mc.getOverlay() != null || !(mc.screen instanceof FbMenuScreen)) { TODO.addFirst("conecta " + v); wait = 20; pass(mc); return; } wait = 40; mc.tell(() -> net.minecraft.client.gui.screens.ConnectScreen.startConnecting(mc.screen, mc, net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(v), new net.minecraft.client.multiplayer.ServerData("teste", v, net.minecraft.client.multiplayer.ServerData.Type.OTHER), false, null)); }
            // Mundo novo do SMP, com comandos, na semente pedida.
            case "cria" -> { mc.options.pauseOnLostFocus = false; if (mc.getOverlay() != null || !(mc.screen instanceof FbMenuScreen)) { TODO.addFirst("cria " + v); wait = 20; pass(mc); return; } wait = 60; long seed = Long.parseLong(v); mc.tell(() -> {
                var preset = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.WORLD_PRESET, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "smp"));
                mc.createWorldOpenFlows().createFreshLevel("filme", new net.minecraft.world.level.LevelSettings("filme", net.minecraft.world.level.GameType.CREATIVE, false, net.minecraft.world.Difficulty.NORMAL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT), new net.minecraft.world.level.levelgen.WorldOptions(seed, true, false),
                        r -> r.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).getHolderOrThrow(preset).value().createWorldDimensions(), mc.screen); }); }
            case "vivo" -> forever = true;
            case "comoeu" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); s.getCommands().performPrefixedCommand(me.createCommandSourceStack().withPermission(4).withSource(EAR), v); }); }
            case "poses" -> { if (v.equals("fim")) FbPoseShow.stop(); else FbPoseShow.start(v); }
            case "pose" -> FbTake.aim(v, false);
            case "trilho", "chapa" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { try { var l = s.getPlayerList().getPlayers().getFirst().serverLevel(); if (op.equals("trilho")) FbTake.rail(l, v); else FbTake.plate(l, v); } catch (Throwable x) { log("FALHA " + op + " " + v + " " + x); } }); }
            // solta_tripulacao: tira quem esta a bordo dos navios em volta, sem mexer nos atores.
            case "em" -> FbTake.cue(v);
            case "sem_deixas" -> FbTake.forget();
            case "ator" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { try { FbAtor.order(s, v); } catch (Throwable x) { log("FALHA ator " + v + " " + x + " " + (x.getCause() == null ? "" : x.getCause() + " " + x.getCause().getStackTrace()[0])); } }); }
            case "chegada" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); FbPerson.of(me).d.remove("acordou"); me.setOnGround(true); FbArrival.wake(me); }); }
            case "pesca" -> FbFishPilot.on = v.equals("1");
            // peixe TIPO [QUALIDADE] [item]: comeca o minigame na hora, com esse desafio.
            case "peixe" -> { var a = v.split(" "); var s = mc.getSingleplayerServer(); s.execute(() -> { try { FbFishPilot.start(s.getPlayerList().getPlayers().getFirst(), a[0], a.length > 1 ? a[1] : "SHINING", a.length > 2 ? a[2] : "minecraft:salmon"); } catch (Throwable x) { log("FALHA peixe " + x + " " + x.getCause()); } }); }
            // salva N: cada navio de NPC dispara N canhoes no vizinho.
            case "salva" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { try { log("salva " + FbSalva.fire(s.getPlayerList().getPlayers().getFirst().serverLevel(), Integer.parseInt(v))); } catch (Throwable x) { log("FALHA salva " + x + " " + x.getCause()); } }); }
            case "fisga" -> { quick = true; long end = System.nanoTime() + 240_000_000_000L; until = () -> { held = 0; return FbFishPilot.said.startsWith(v.isEmpty() ? "REEL" : v) || System.nanoTime() > end; }; }
            case "procurados" -> FbNet.up("mural");
            case "cego" -> mc.noRender = v.equals("1");
            // pronto [chunks] [limite]: espera o mundo em volta chegar e o desenho dele terminar. Enquanto falta chao, nao desenha nada.
            case "pronto" -> { var a = v.trim().split("\\s+"); int r = v.isBlank() ? mc.options.getEffectiveRenderDistance() - 1 : Integer.parseInt(a[0]); long end = System.nanoTime() + (a.length > 1 ? Long.parseLong(a[1]) : 420) * 1_000_000_000L; int[] calm = {0}; long[] full = {0}; quick = true; until = () -> {
                int cx = mc.player.getBlockX() >> 4, cz = mc.player.getBlockZ() >> 4, miss = 0; for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (x * x + z * z <= r * r && mc.level.getChunkSource().getChunk(cx + x, cz + z, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) == null) miss++;
                held = 0; boolean late = System.nanoTime() > end; mc.noRender = miss > 0 && !late; if (late) { log("pronto desistiu, faltam " + miss); return true; } if (miss > 0) { calm[0] = 0; full[0] = 0; return false; } if (full[0] == 0) full[0] = System.nanoTime();
                boolean drawn; try { var w = Class.forName("net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer"); drawn = (Boolean) w.getMethod("isTerrainRenderComplete").invoke(w.getMethod("instance").invoke(null)); } catch (ReflectiveOperationException x) { drawn = true; }
                calm[0] = drawn ? calm[0] + 1 : 0; return calm[0] > 40 && System.nanoTime() - full[0] > 6_000_000_000L; }; }
            case "ilhas" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var chart = ((NaturalChunkGenerator) s.overworld().getChunkSource().getGenerator()).naturalBiomes().chart(); var b = new StringBuilder(); chart.sites().forEach(q -> b.append(q.definition().id()).append(' ').append(q.definition().sea()).append(' ').append(q.island().x()).append(' ').append(q.island().z()).append(' ').append((int) q.island().radius()).append('\n'));
                b.append("pilares ").append(FbJets.spot(s.overworld())).append("\nvulcao ").append(SmpVolcanoGate.a0(chart)).append(' ').append(SmpVolcanoGate.a2(chart)).append(" cratera ").append(chart.volcanoX).append(' ').append(chart.volcanoZ).append(" inferno ").append(chart.hellEntryX).append(' ').append(chart.hellEntryZ).append(" nucleo ").append(chart.hellCoreX).append(' ').append(chart.hellCoreZ).append('\n');
                try { Files.writeString(mc.gameDirectory.toPath().resolve("medidas_ilhas.txt"), b); } catch (java.io.IOException x) { log("ilhas " + x); } }); }
            // chao x z passo n: alturas em volta, para nao enterrar a camera.
            case "chao" -> { var a = v.trim().split("\\s+"); int x0 = Integer.parseInt(a[0]), z0 = Integer.parseInt(a[1]), d = a.length > 2 ? Integer.parseInt(a[2]) : 8, k = a.length > 3 ? Integer.parseInt(a[3]) : 6; var b = new StringBuilder("chao " + x0 + " " + z0 + " passo " + d);
                for (int z = -k; z <= k; z++) { b.append("\n").append(String.format("%6d ", z0 + z * d)); for (int x = -k; x <= k; x++) b.append(String.format("%4d", mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x0 + x * d, z0 + z * d))); }
                try { Files.writeString(mc.gameDirectory.toPath().resolve("chao.txt"), b + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND); } catch (java.io.IOException x) { log("chao " + x); } }
            case "bichos" -> { var n = new java.util.TreeMap<String, String>(); for (var x : mc.level.entitiesForRendering()) n.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).toString(), "1@" + x.blockPosition().toShortString().replace(" ", ""), (p, q) -> (Integer.parseInt(p.split("@")[0]) + 1) + "@" + p.split("@")[1]); log("bichos " + n); }
            case "solta" -> FbTake.free();
            case "grava" -> { FbTake.aim(v, true); }
            case "navios" -> FbTake.chart();
            case "mapa" -> FbTake.deck(v);
            // Tela final com N pessoas inventadas; a primeira e quem joga.
            case "reis" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = new net.minecraft.nbt.ListTag(); int n = Integer.parseInt(v);
                String[] names = {"Capitã", "CapitaoGancho", "Maré", "Corvo_do_Mar", "Ana", "BarbaRuiva77", "Tito", "Sereia", "Papagaio", "Lua", "Bento", "Coral", "Zeca", "Perola", "Rex", "Onda", "Nico", "Duda", "Fumaça", "Sal"};
                for (int i = 0; i < n; i++) l.add(FbNet.tag("id", i == 0 ? me.getUUID() : java.util.UUID.nameUUIDFromBytes(names[i % 20].getBytes()), "n", names[i % 20], "f0", i % 10, "f1", (i + 3) % 10, "v", i == 1 ? 2 : 1));
                FbNet.send(me, "reis", FbNet.tag("q", l, "e", false, "jogo", FbKings.ingame(s))); }); }
            case "peso" -> { var r = Runtime.getRuntime(); long cpu = 0; var b = java.lang.management.ManagementFactory.getThreadMXBean(); for (long id : b.getAllThreadIds()) { var i = b.getThreadInfo(id); if (i != null && i.getThreadName().startsWith("tpirateswg cena")) cpu += b.getThreadCpuTime(id); }
                log("peso fps " + mc.getFps() + " memoria usada " + (r.totalMemory() - r.freeMemory() >> 20) + " MB, cena cpu " + cpu / 1000000 + " ms, tela " + mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight()); }
            case "firme" -> { FbTake.hold = v.equals("0") || v.equals("1") ? Double.NaN : -Math.toRadians(Double.parseDouble(v)); FbTake.firm = !v.equals("0"); }
            case "elenco" -> FbTake.rehearse(v);
            case "sol" -> FbTake.tilt = Float.parseFloat(v);
            case "cola" -> FbTake.glued = v.equals("1");
            case "velas" -> FbTake.sails(Double.parseDouble(v));
            case "eu" -> log("eu " + mc.player.position() + " olhando " + mc.player.getYRot() + " " + mc.player.getXRot() + " bioma " + mc.level.getBiome(mc.player.blockPosition()).getRegisteredName() + " hora " + mc.level.getDayTime() % 24000 + " fps " + mc.getFps());
            case "vai" -> { var p = v.split(" "); var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); me.teleportTo(me.serverLevel(), Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]), 0, 0); }); }
            // Conta tiques dos dois lados: com o servidor atrasado, espera ele tambem.
            case "espera" -> { int n = Integer.parseInt(v); var s = mc.getSingleplayerServer(); if (s == null || mc.level == null) { wait = n; } else { int from = s.getTickCount(); int[] mine = {0}; long end = System.nanoTime() + 150_000_000_000L; quick = true; until = () -> { held = 0; if (mc.isPaused() && mc.screen != null) { log("pausado por " + mc.screen); mc.setScreen(null); } return ++mine[0] >= n && s.getTickCount() - from >= n || System.nanoTime() > end; }; } }
            // Servidor dedicado: cria ou digita a senha de teste, como a pessoa faria. So existe com o roteiro ligado.
            case "senha" -> {
                if (!(mc.screen instanceof FbLoginScreen s)) { if (asked++ < 40) { TODO.addFirst(op); wait = 10; pass(mc); } return; } // o servidor lembra de quem acabou de sair
                for (char c : v.toCharArray()) s.charTyped(c, 0);
                s.keyPressed(258, 0, 0);
                for (char c : v.toCharArray()) s.charTyped(c, 0);
                s.keyPressed(257, 0, 0); wait = 40;
            }
            case "dentro" -> { if (mc.player == null || mc.level == null) { TODO.addFirst(op); wait = 10; } }
            case "cmd" -> mc.player.connection.sendCommand(v);
            case "op" -> { var s = mc.getSingleplayerServer(); s.execute(() -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSource(EAR), v)); }
            case "livre" -> look = null;
            case "foto" -> Screenshot.grab(mc.gameDirectory, "r_" + v + ".png", mc.getMainRenderTarget(), c -> {});
            case "camera" -> mc.options.setCameraType(CameraType.values()[Integer.parseInt(v)]);
            case "hud" -> mc.options.hideGui = v.equals("0");
            case "olha" -> { var p = v.split(" "); look = new float[]{Float.parseFloat(p[0]), Float.parseFloat(p[1])}; mc.player.setYRot(Float.parseFloat(p[0])); mc.player.setXRot(Float.parseFloat(p[1])); mc.player.yRotO = mc.player.getYRot(); mc.player.xRotO = mc.player.getXRot(); }
            case "slot" -> mc.player.getInventory().selected = Integer.parseInt(v);
            case "tecla" -> { var p = v.split(" "); if (v.equals("key.attack 1")) mc.mouseHandler.grabMouse(); for (KeyMapping k : mc.options.keyMappings) if (k.getName().equals(p[0])) { if (p.length > 1) k.setDown(p[1].equals("1")); else KeyMapping.click(k.getKey()); } }
            case "pegadas" -> log(FbFx.steps() + "; eu em " + mc.player.position() + " no chao " + mc.player.onGround() + " tela " + mc.screen);
            case "fecha" -> { if (mc.screen != null) mc.screen.onClose(); }
            case "pausa" -> mc.setScreen(new FbPauseScreen());
            case "opcoes" -> mc.setScreen(new net.minecraft.client.gui.screens.options.OptionsScreen(null, mc.options));
            case "tela" -> log("tela " + mc.screen + (mc.screen == null ? "" : " " + mc.screen.getTitle().getString()));
            case "botao" -> { for (var w : java.util.List.copyOf(mc.screen.children())) if (w instanceof net.minecraft.client.gui.components.AbstractButton b && b.getMessage().getString().matches(v)) { b.onPress(); break; } }
            case "clique" -> { var p = v.split(" "); double x = Double.parseDouble(p[0]) * mc.screen.width, y = Double.parseDouble(p[1]) * mc.screen.height; mc.screen.mouseClicked(x, y, 0); mc.screen.mouseReleased(x, y, 0); }
            case "digita" -> { for (char c : v.toCharArray()) mc.screen.charTyped(c, 0); }
            case "opcao" -> { var p = v.split(" "); if (p[0].equals("dist")) { mc.options.renderDistance().set(Integer.parseInt(p[1])); mc.options.broadcastOptions(); } if (p[0].equals("part")) mc.options.particles().set(net.minecraft.client.ParticleStatus.byId(Integer.parseInt(p[1]))); if (p[0].equals("vsync")) mc.options.enableVsync().set(p[1].equals("1")); if (p[0].equals("fps")) mc.options.framerateLimit().set(Integer.parseInt(p[1])); if (p[0].equals("graficos")) mc.options.graphicsMode().set(net.minecraft.client.GraphicsStatus.byId(Integer.parseInt(p[1]))); if (p[0].equals("sim")) mc.options.simulationDistance().set(Integer.parseInt(p[1])); }
            case "fichas" -> log("fichas " + SmpTileRepair.fixed);
            case "estado" -> {
                var s = mc.getSingleplayerServer(); var l = mc.level; var p = mc.player;
                int n = 0; var kinds = new java.util.HashMap<String, Integer>();
                if (s != null) for (var en : s.overworld().getAllEntities()) { n++; kinds.merge(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(en.getType()).toString(), 1, Integer::sum); }
                log("estado fps " + mc.getFps() + " mspt " + (s == null ? "?" : s.getAverageTickTimeNanos() / 1_000_000f) + " chunks " + (s == null ? "?" : s.overworld().getChunkSource().getLoadedChunksCount()) + " entidades " + n
                    + " em " + (p == null ? "?" : p.blockPosition() + " chao " + l.getBlockState(p.blockPosition().below()) + " vida " + p.getHealth()) + " " + kinds.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(14).toList());
            }
            case "soltos" -> {
                var s = mc.getSingleplayerServer(); var kinds = new java.util.HashMap<String, Integer>();
                if (s != null) for (var en : s.overworld().getAllEntities()) if (en instanceof net.minecraft.world.entity.item.ItemEntity it) kinds.merge(it.getItem().getItem() + " y" + (it.getBlockY() / 10 * 10), 1, Integer::sum);
                log("soltos " + kinds.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(24).toList());
            }
            case "caindo" -> {
                // De onde vem o que despenca: amostra com o bloco e o que ha em volta.
                var s = mc.getSingleplayerServer();
                s.execute(() -> { int n = 0; for (var en : s.overworld().getAllEntities()) if (en instanceof net.minecraft.world.entity.item.FallingBlockEntity f && n++ < 14) { var a = f.getStartPos(); log("caindo " + a.toShortString() + " agora " + f.getBlockY() + " " + f.getBlockState().getBlock() + " acima " + s.overworld().getBlockState(a.above()).getBlock() + " no lugar " + s.overworld().getBlockState(a).getBlock() + " bioma " + s.overworld().getBiome(a).unwrapKey().map(k -> k.location().toString()).orElse("?")); } log("caindo total " + n); });
            }
            case "glerro" -> {
                // Mostra quem provoca erro na placa: as tres primeiras pilhas.
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL43.GL_DEBUG_OUTPUT); org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL43.GL_DEBUG_OUTPUT_SYNCHRONOUS);
                var left = new int[]{3};
                org.lwjgl.opengl.GL43.glDebugMessageCallback((src, type, id, sev, len, msg, user) -> { if (type == org.lwjgl.opengl.GL43.GL_DEBUG_TYPE_ERROR && left[0]-- > 0) { var b = new StringBuilder("glerro " + org.lwjgl.system.MemoryUtil.memUTF8(msg, len)); var tr = Thread.currentThread().getStackTrace(); for (int i = 3; i < Math.min(tr.length, 34); i++) b.append("\n   ").append(tr[i]); log(b.toString()); } }, 0);
            }
            case "moradores" -> { var s = mc.getSingleplayerServer(); var at = mc.player.position(); s.execute(() -> log(SmpHomes.census(s.overworld(), at) + " hora " + s.overworld().getDayTime() % 24000)); }
            case "musica" -> log("musica " + FbScore.playing());
            case "quebra" -> { if (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult h) { log("quebra " + h.getBlockPos().toShortString() + " " + mc.level.getBlockState(h.getBlockPos()).getBlock()); var s = mc.getSingleplayerServer(); s.execute(() -> s.getPlayerList().getPlayers().getFirst().gameMode.destroyBlock(h.getBlockPos())); } }
            case "hora_menu" -> FbMenu.force = Integer.parseInt(v);
            case "encosta" -> { var s = mc.getSingleplayerServer(); s.execute(() -> {
                // Leva a pessoa ate a jangada mais proxima, de frente para ela, e diz onde a jangada esta.
                var me = s.getPlayerList().getPlayers().getFirst(); var l = s.overworld(); org.joml.Vector3dc at = null; double best = 1e9;
                for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l).getAllSubLevels()) { var q = sub.logicalPose().position(); double d = me.distanceToSqr(q.x(), q.y(), q.z()); if (d < best) { best = d; at = new org.joml.Vector3d(q); } }
                log("jangada " + (at == null ? "nenhuma" : String.format(java.util.Locale.ROOT, "%.2f %.2f %.2f distancia %.1f", at.x(), at.y(), at.z(), Math.sqrt(best))));
                if (at != null && v.equals("ir")) { double x = at.x() + 4.2, z = at.z(); int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)); me.teleportTo(l, x, Math.max(y, at.y() - 1), z, 90, 25); } }); }
            // Aperta e solta uma tecla pelo mesmo caminho do teclado de verdade.
            case "aperta" -> { int k = Integer.parseInt(v); long w = mc.getWindow().getWindow(); mc.keyboardHandler.keyPress(w, k, 0, 1, 0); mc.keyboardHandler.keyPress(w, k, 0, 0, 0); }
            case "espacos" -> { var m = mc.player.inventoryMenu; for (int i = 0; i < m.slots.size(); i++) { var q = m.slots.get(i); if (i > 45 || q.x == 77 || q.y == 44) log("espaco " + i + " " + q.x + "," + q.y + " " + q.getClass().getName() + " ativo " + q.isActive()); }
                if (mc.screen != null) for (var w : mc.screen.children()) log("botao " + w.getClass().getName() + (w instanceof net.minecraft.client.gui.components.AbstractWidget a ? " " + a.getX() + "," + a.getY() + " " + a.getWidth() + "x" + a.getHeight() + " " + a.visible : "")); }
            // Estado da luta final e golpes de mentira: "deus" conta, "fere 40" tira vida dela, "selos" quebra o que estiver de pe.
            case "deus", "fere", "selos" -> { var s = mc.getSingleplayerServer(); s.execute(() -> {
                var me = s.getPlayerList().getPlayers().getFirst(); FbDivinity b = null; int seals = 0;
                for (var w : s.getAllLevels()) for (var e : com.google.common.collect.Lists.newArrayList(w.getAllEntities())) { if (e instanceof FbDivinity d) b = d; if (e instanceof FbSeal q) { seals++; if (op.equals("selos")) { for (int i = 0; i < 40 && !q.isRemoved() && !q.dim(); i++) q.hurt(q.damageSources().playerAttack(me), 30); } } }
                if (b == null) { log("deus nenhuma; eu em " + me.serverLevel().dimension().location() + " " + me.blockPosition().toShortString()); return; }
                if (op.equals("fere")) for (int i = 0; i < Integer.parseInt(v); i++) { b.invulnerableTime = 0; b.hurt(b.damageSources().playerAttack(me), 60); }
                log("deus fase " + b.stage() + " " + b.phase() + " golpe " + b.doing() + " forma " + b.form() + " escudo " + b.shielded() + " vida " + (int) b.getHealth() + "/" + (int) b.getMaxHealth() + " selos " + seals + " eu " + me.serverLevel().dimension().location() + " " + me.blockPosition().toShortString() + " vida " + (int) me.getHealth() + " ela " + b.blockPosition().toShortString());
            }); }
            case "z", "zfere", "zgesto", "zquebra", "zvida", "zcai" -> { if (!FbZenith.ON) { log("sem zenith"); return; } var s = mc.getSingleplayerServer(); s.execute(() -> {
                var me = s.getPlayerList().getPlayers().getFirst();
                switch (op) { case "zfere" -> { var p = v.split(" "); FbDeluge.hit(me, Integer.parseInt(p[0]), Float.parseFloat(p[1])); } case "zgesto" -> FbDeluge.act(v); case "zquebra" -> log("quebrou " + FbDeluge.shatter(me)); case "zvida" -> FbDeluge.set(Float.parseFloat(v)); case "zcai" -> FbDeluge.drop(); default -> {} }
                log(FbDeluge.state(s) + " | eu " + me.serverLevel().dimension().location() + " " + me.blockPosition().toShortString() + " vida " + (int) me.getHealth() + " estado " + FbPerson.of(me).state());
            }); }
            // A luta de verdade, na prisao dela: leva ate la ("prisao") e acorda ("acorda"), sem o ritual das asas.
            case "prisao", "acorda" -> { var s = mc.getSingleplayerServer(); s.execute(() -> {
                var me = s.getPlayerList().getPlayers().getFirst(); var l = s.overworld(); var i = ((NaturalChunkGenerator) l.getChunkSource().getGenerator()).naturalBiomes().chart().findSite("prisao_da_divindade").island();
                if (op.equals("prisao")) { me.teleportTo(l, i.x() + .5, 260, i.z() + .5, 0, 0); return; }
                net.minecraft.core.BlockPos ped = null;
                for (int y = 60; y < 260 && ped == null; y++) if (l.getBlockState(new net.minecraft.core.BlockPos(i.x() - 16, y, i.z() - 16)).is(net.minecraft.world.level.block.Blocks.BLUE_ICE)) ped = new net.minecraft.core.BlockPos(i.x() - 16, y, i.z() - 16);
                if (ped == null) { log("sem pedestal em " + i.x() + " " + i.z()); return; }
                me.teleportTo(l, i.x() + .5, ped.getY() - 1.9, i.z() - 19.5, 0, -12);
                log("acorda em " + ped.toShortString() + " " + FbDivinity.wake(l, ped, i.x(), i.z()));
            }); }
            case "zolha" -> { var at = FbZenith.ON ? FbDelugeClient.face() : null; if (at != null) { var d = at.subtract(mc.player.getEyePosition()); look = new float[]{(float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()))}; } }
            case "teste" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); s.getCommands().performPrefixedCommand(me.createCommandSourceStack().withPermission(4), "teste " + v); }); }
            case "cena" -> { quick = true; until = () -> FbFilm.now().equals(v); }
            case "semcena" -> until = () -> !FbFilm.on();
            case "quadro" -> { int n = Integer.parseInt(v); quick = true; until = () -> FbFilm.time() >= n || !FbFilm.on(); }
            case "golpe" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { for (var w : s.getAllLevels()) for (var e : com.google.common.collect.Lists.newArrayList(w.getAllEntities())) if (e instanceof FbDivinity b) b.wish(v); }); }
            case "missoes" -> { SmpErrandsQa.busy = true; var s = mc.getSingleplayerServer(); s.execute(() -> SmpErrandsQa.run(s.getPlayerList().getPlayers().getFirst(), v)); until = () -> !SmpErrandsQa.busy; }
            case "pedido" -> { var s = mc.getSingleplayerServer(); s.execute(() -> log("pedido " + SmpRestaurant.qa(s.getPlayerList().getPlayers().getFirst(), v))); }
            case "fama" -> { var s = mc.getSingleplayerServer(); s.execute(() -> FbBounty.set(s.getPlayerList().getPlayers().getFirst(), Long.parseLong(v))); }
            // Quebra o bloco de ouro mais perto, como quem rouba a cidade.
            case "ouro" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = me.serverLevel(); for (var b : net.minecraft.core.BlockPos.withinManhattan(me.blockPosition(), 40, 16, 40)) if (l.getChunkSource().getChunkNow(b.getX() >> 4, b.getZ() >> 4) != null && l.getBlockState(b).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK) && l.getBlockState(b.above()).isAir()) { me.teleportTo(b.getX() + .5, b.getY() + 1, b.getZ() + .5); log("ouro " + b.toShortString() + " quebrou " + me.gameMode.destroyBlock(b)); return; } log("ouro nao achado"); }); }
            case "guardas" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = me.serverLevel(); int n = 0; var cell = FbPrison.at(l, me.blockPosition());
                log("eu " + me.blockPosition().toShortString() + " vida " + (int) me.getHealth() + " estado " + FbPerson.of(me).state() + " preso " + FbPerson.of(me).jailed() + " cela " + (cell == null ? "-" : cell.toShortString()) + " fama " + FbPerson.of(me).bounty() + " aldeoes " + l.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, me.getBoundingBox().inflate(48)).size());
                for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, me.getBoundingBox().inflate(40), FbPrison::captor)) if (n++ < 8) log("guarda " + m.getName().getString() + " a " + String.format("%.1f", m.distanceTo(me)) + " alvo " + (m.getTarget() == null ? "-" : m.getTarget().getName().getString()) + " em " + l.getBlockState(m.blockPosition()).getBlock().getDescriptionId() + "/" + l.getBlockState(m.blockPosition().above()).getBlock().getDescriptionId() + " vida " + (int) m.getHealth()); }); }
            case "portos" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var n = new java.util.TreeMap<String, String>(); for (var q : me.serverLevel().getEntitiesOfClass(SmpNpcEntity.class, me.getBoundingBox().inflate(400, 80, 400))) if (!q.role().key().equals("cozinheiro")) n.put(q.role().key(), q.blockPosition().toShortString()); log("portos " + n + " dados " + FbPort.Quay.get(s.overworld()).data.getAllKeys()); }); }
            // Navio no primeiro pilar do ceu, e depois quem testa em pe no conves.
            case "barco" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); log("barco " + FbPort.qa(me, Integer.parseInt(v.split(" ")[0]), FbJets.jets(FbJets.spot(s.overworld())).get(v.contains(" ") ? Integer.parseInt(v.split(" ")[1]) : 0))); }); }
            case "conves" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = me.serverLevel(); dev.ryanhcode.sable.sublevel.SubLevel best = null; double far = 1e9;
                for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l).getAllSubLevels()) { var q = sub.logicalPose().position(); double d = me.distanceToSqr(q.x(), q.y(), q.z()); if (d < far) { far = d; best = sub; } }
                if (best == null) { log("conves sem navio"); return; }
                var q = best.logicalPose().position(); double y = q.y() + (v.isEmpty() ? 6 : Double.parseDouble(v)); me.fallDistance = 0; me.teleportTo(l, q.x(), y, q.z(), 0, 0); log("conves em " + (int) q.x() + " " + (int) y + " " + (int) q.z()); }); }
            // Espera o servidor alcancar o cliente, depois de uma obra pesada.
            case "junto" -> { var done = new java.util.concurrent.atomic.AtomicInteger(); var s = mc.getSingleplayerServer(); s.execute(() -> s.tell(new net.minecraft.server.TickTask(s.getTickCount() + 20, () -> done.set(1)))); until = () -> done.get() == 1; }
            // Boiam mesmo? O relatorio do proprio Sable Seas e o vao seco do casco.
            case "casco" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = me.serverLevel();
                for (var sub : dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(l).getAllSubLevels()) { var q = sub.logicalPose().position(); if (me.distanceToSqr(q.x(), q.y(), q.z()) > 300 * 300) continue;
                    String all = "?"; try { all = String.valueOf(Class.forName("com.toin.piratesableseas.hull.NavalPhysics").getMethod("report", net.minecraft.server.level.ServerLevel.class, dev.ryanhcode.sable.sublevel.ServerSubLevel.class, boolean.class).invoke(null, l, sub, false)); } catch (ReflectiveOperationException x) { all = x.toString(); }
                    String dry = "?"; try { var map = Class.forName("com.toin.piratesableseas.hull.HullInteriorManager").getMethod("getOrComputeFloodInterior", net.minecraft.world.level.Level.class, Object.class, long.class).invoke(null, l, sub, l.getGameTime()); dry = map == null ? "sem mapa" : "" + map.getClass().getMethod("interiorCount").invoke(map); } catch (ReflectiveOperationException x) { dry = x.toString(); }
                    log(String.format("casco em %.1f %.1f %.1f seco %s relatorio %s", q.x(), q.y(), q.z(), dry, all.replace('\n', '/'))); } }); }
            // Vai para perto do evento em curso e olha para ele, do alto.
            case "mira" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var at = SmpEvents.where(me); if (at == null) { log("mira sem evento"); return; }
                double back = v.isEmpty() ? 9 : Double.parseDouble(v); var from = at.getCenter().add(0, back * .55, back); me.teleportTo(s.overworld(), from.x, from.y - 1.6, from.z, 180, 0); mc.execute(() -> look = new float[]{180, (float) Math.toDegrees(Math.atan2(.55, 1))}); log("mira " + at.toShortString()); }); }
            // Prova dos numeros: atributos, efeitos e quanto de um golpe de 10 passa.
            case "forca" -> { var s = mc.getSingleplayerServer(); s.execute(() -> {
                var me = s.getPlayerList().getPlayers().getFirst(); var out = new StringBuilder("forca " + v);
                for (var a : java.util.List.of(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, net.minecraft.world.entity.ai.attributes.Attributes.LUCK, net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_BREAK_SPEED))
                    out.append(' ').append(a.value().getDescriptionId().replaceAll(".*\\.", "")).append(' ').append(Math.round(me.getAttributeValue(a) * 1000) / 1000.0);
                for (var x : me.getActiveEffects()) out.append(" | ").append(x.getEffect().value().getDescriptionId()).append(' ').append(x.getAmplifier() + 1).append(" por ").append(x.getDuration() / 20).append("s");
                log(out.toString()); }); }
            // Confianca do navio em que a pessoa esta: "confia 1799" deixa a um segundo de "companheiros".
            case "confia" -> { var s = mc.getSingleplayerServer(); int n = Integer.parseInt(v); s.execute(() -> {
                var me = s.getPlayerList().getPlayers().getFirst(); var all = FbPerson.of(me).d.getList("navios", 10);
                var id = FbTrust.ship(me); for (var x : all) { var c = (net.minecraft.nbt.CompoundTag) x; if (c.getUUID("id").equals(id)) c.putInt("s", n * 3); }
                log("confia navio " + id + " navios " + all.size()); }); }
            case "voo" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var on = FbTrust.ship(me); log("voo eu " + me.blockPosition().toShortString() + " no navio " + (on != null) + " subidas " + FbJets.qa() + " confianca " + (on == null ? "-" : FbTrust.level(on, s.overworld().getGameTime()))); }); }
            case "garcons" -> { var s = mc.getSingleplayerServer(); s.execute(() -> SmpRestaurant.waiters(s.overworld()).forEach(x -> log("garcom " + x))); }
            case "segue" -> follow = v;
            // Afasta a pessoa da chefe, dentro do palco, para a foto pegar as duas.
            case "recua" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); for (var e : me.serverLevel().getAllEntities()) if (e instanceof FbDivinity b) {
                var h = b.home(); double r = Math.min(Double.parseDouble(v), FbDivineStage.radius(h) - 4); var d = b.position().subtract(h.getX() + .5, b.getY(), h.getZ() + .5).multiply(1, 0, 1); d = d.length() < 2 ? new net.minecraft.world.phys.Vec3(0, 0, 1) : d.normalize().scale(-1);
                me.teleportTo(h.getX() + .5 + d.x * r, h.getY() + .2, h.getZ() + .5 + d.z * r); return; } }); }
            case "vira" -> { FbDivinity b = null; for (var e : mc.level.entitiesForRendering()) if (e instanceof FbDivinity d) b = d; if (b != null) { var d = b.position().add(0, v.isEmpty() ? 7 : Double.parseDouble(v), 0).subtract(mc.player.getEyePosition()); look = new float[]{(float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()))}; } }
            case "costas" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { try {
                // Poe uma espada no espaco retirado e simula a entrada: ela tem de voltar para o inventario.
                var me = s.getPlayerList().getPlayers().getFirst(); var c = Class.forName("com.moonfazer.arsenal.backslot.BackSlot"); var P = net.minecraft.world.entity.player.Player.class;
                c.getMethod("set", P, net.minecraft.world.item.ItemStack.class).invoke(null, me, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
                FbReset.back(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(me));
                log("costas agora " + c.getMethod("get", P).invoke(null, me) + " espadas no inventario " + me.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND_SWORD));
            } catch (ReflectiveOperationException x) { log("costas " + x); } }); }
            case "mao" -> log("mao casa " + (mc.player.getInventory().selected + 1) + " fruta ativa " + FbGuests.fruit() + (mc.screen == null ? "" : " tela " + mc.screen));
            case "fruta" -> { var s = mc.getSingleplayerServer(); s.execute(() -> spmovesets.spmovesets.config.PlayerConfigOps.setFruit(s.getPlayerList().getPlayers().getFirst(), v == null || v.equals("nenhuma") ? "" : v)); }
            case "ajuste" -> { var p = v.split(" "); for (int i = 0; i + 1 < p.length; i += 2) FbPose.T[Integer.parseInt(p[i])] = Float.parseFloat(p[i + 1]); }
            case "gesto" -> { var p = v.split(" "); FbPose.act(mc.player.getUUID(), p[0], Integer.parseInt(p[1])); }
            case "vulcao" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var c = ((NaturalChunkGenerator) s.overworld().getChunkSource().getGenerator()).naturalBiomes().chart(); var a = SmpVolcanoGate.a0(c); log("vulcao " + a + " inferno " + SmpVolcanoGate.b0(c));
                me.teleportTo(s.overworld(), a.x, a.y + 1, a.z + Integer.parseInt(v.isEmpty() ? "20" : v), 180, 0);
                if (!v.startsWith("-")) { var boat = new net.minecraft.world.entity.vehicle.Boat(s.overworld(), a.x, a.y, a.z + Integer.parseInt(v.isEmpty() ? "20" : v)); boat.setYRot(180); s.overworld().addFreshEntity(boat); me.startRiding(boat, true); } }); }
            case "shader" -> { try { var iris = Class.forName("net.irisshaders.iris.Iris"); var conf = iris.getMethod("getIrisConfig").invoke(null);
                if (!v.equals("0")) for (var f : java.util.Objects.requireNonNull(mc.gameDirectory.toPath().resolve("shaderpacks").toFile().list())) if (f.endsWith(".zip") && f.toLowerCase().contains(v.toLowerCase())) conf.getClass().getMethod("setShaderPackName", String.class).invoke(conf, f);
                conf.getClass().getMethod("setShadersEnabled", boolean.class).invoke(conf, !v.equals("0")); conf.getClass().getMethod("save").invoke(conf); iris.getMethod("reload").invoke(null); } catch (Exception x) { log("shader " + x); } }
            case "janela" -> { var p = v.split(" "); mc.getWindow().setWindowed(Integer.parseInt(p[0]), Integer.parseInt(p[1])); }
            case "nuvens" -> { if (FbPackClouds.on() != v.equals("1")) FbPackClouds.toggle(); }
            case "acha" -> {
                // Para de frente para a peca com desenho proprio mais proxima do tipo pedido.
                var me = mc.player.blockPosition(); net.minecraft.core.BlockPos best = null; int seen = 0;
                for (int cx = -7; cx <= 7; cx++) for (int cz = -7; cz <= 7; cz++) for (var e : mc.level.getChunk((me.getX() >> 4) + cx, (me.getZ() >> 4) + cz).getBlockEntities().entrySet())
                    if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.getValue().getBlockState().getBlock()).getPath().contains(v)) { seen++; if (best == null || e.getKey().distSqr(me) < best.distSqr(me)) best = e.getKey().immutable(); }
                log("acha " + v + " " + seen + " " + best);
                if (best != null) {
                    var at = best; var c = net.minecraft.world.phys.Vec3.atCenterOf(at); net.minecraft.world.phys.Vec3 from = c.add(2.2, 1.6, 2.2); double far = 0;
                    for (int i = 0; i < 16; i++) { double a = i * Math.PI / 8; for (double up : new double[]{.6, 1.7}) { var to = c.add(Math.cos(a) * 3.2, up, Math.sin(a) * 3.2); var hit = mc.level.clip(new net.minecraft.world.level.ClipContext(c.add(0, .8, 0), to, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player)); double d = hit.getLocation().distanceTo(c); if (d > far) { far = d; from = hit.getLocation().subtract(to.subtract(c).normalize().scale(.3)); } } }
                    var f = from.add(0, -1.62, 0); var d = c.subtract(from);
                    float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
                    var s = mc.getSingleplayerServer(); s.execute(() -> { var p = s.getPlayerList().getPlayers().getFirst(); p.teleportTo(p.serverLevel(), f.x, f.y, f.z, yaw, pitch); });
                }
            }
            case "perfil" -> profile(Integer.parseInt(v));
            // mede <nome> [segundos] [amostras]: numeros da cena e, com o terceiro numero, onde cliente e servidor gastam o tempo.
            case "mede" -> { var a = v.split(" "); var done = new java.util.concurrent.atomic.AtomicBoolean(); quick = true; until = done::get; int extra = a.length > 2 ? Integer.parseInt(a[2]) : 0;
                FbProbe.run(a[0], a.length > 1 ? Integer.parseInt(a[1]) : 10, () -> { if (extra == 0) { done.set(true); return; } var s = mc.getSingleplayerServer(); if (s != null) FbProbe.sample(s.getRunningThread(), a[0] + "_servidor", extra, null); FbProbe.sample(Thread.currentThread(), a[0] + "_cliente", extra, () -> done.set(true)); }); }
            // mar <x> <z>: alto-mar perto do ponto, com o maior numero de ilhas ao longe e nenhuma em cima.
            case "mar" -> { arrived = false; until = () -> arrived && mc.player != null && mc.level.hasChunkAt(mc.player.blockPosition()); var a = v.split(" "); int ox = Integer.parseInt(a[0]), oz = Integer.parseInt(a[1]); var s = mc.getSingleplayerServer(); s.execute(() -> {
                var level = s.overworld(); var chart = ((NaturalChunkGenerator) level.getChunkSource().getGenerator()).naturalBiomes().chart(); var all = chart.sites().filter(q -> Math.abs(q.island().x()) < 40000).toList();
                int bx = ox, bz = oz, best = -1; double yaw = 0;
                for (int x = ox - 3000; x <= ox + 3000; x += 100) for (int z = oz - 3000; z <= oz + 3000; z += 100) {
                    int n = 0; double near = 1e9, to = 0;
                    for (var q : all) { double d = Math.hypot(q.island().x() - x, q.island().z() - z) - q.island().radius(); if (d < near) { near = d; to = Math.toDegrees(Math.atan2(q.island().z() - z, q.island().x() - x)) - 90; } if (d < 1000) n++; }
                    if (near > 230 && n > best) { best = n; bx = x; bz = z; yaw = to; }
                }
                float w = (float) yaw; log("mar " + bx + " " + bz + " ilhas " + best + " olhar " + (int) yaw); s.getPlayerList().getPlayers().getFirst().teleportTo(level, bx + .5, 72, bz + .5, w, 0); mc.execute(() -> look = new float[]{w, 0}); arrived = true; }); }
            // troca <chave> <0|1>: liga e desliga uma economia para medir com e sem, sem fechar o jogo.
            case "atlas" -> {
                var a = (net.minecraft.client.renderer.texture.TextureAtlas) mc.getTextureManager().getTexture(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS);
                var area = new java.util.HashMap<String, long[]>(); long all = 0, kept = 0;
                for (var id : a.getTextures().keySet()) {
                    var c = a.getSprite(id).contents(); long px = (long) c.width() * c.height(); all += px;
                    long own = (long) c.getOriginalImage().getWidth() * c.getOriginalImage().getHeight(); kept += own;
                    var parts = id.getPath().split("/");
                    var k = area.computeIfAbsent(id.getNamespace() + ":" + parts[0] + (parts.length > 2 ? "/" + parts[1] : "") + " " + c.width(), x -> new long[3]); k[0]++; k[1] += px; k[2] += own;
                }
                log("ATLAS " + a.getTextures().keySet().size() + " figuras, " + all / 1_000_000 + " MP em uso, imagens guardadas " + kept / 1_000_000 + " MP");
                area.entrySet().stream().sorted((x, y) -> Long.compare(y.getValue()[1], x.getValue()[1])).limit(30).forEach(e -> log("ATLAS " + e.getKey() + " | " + e.getValue()[0] + " figuras | " + e.getValue()[1] / 1000 + " mil px | guardadas " + e.getValue()[2] / 1000));
            }
            case "funcoes" -> { var a = v.split(" "); FbNet.up("funcoes", FbNet.tag("a", a[0], "b", a.length > 1 ? a[1] : "")); mc.setScreen(null); }
            case "grafico" -> { var p = v.split(" "); log(FbGraphics.set(p[0], Integer.parseInt(p[1]))); }
            case "graficos" -> mc.setScreen(new FbGraphics.Page(null));
            case "ondas" -> FbProfile.sea(v); // LOW MEDIUM HIGH ULTRA
            case "perfil_video" -> FbProfile.apply(FbProfile.Kind.valueOf(v));
            case "animacoes" -> log(FbAnimations.state());
            case "troca" -> { var a = v.split(" "); log(FbTune.set(a[0], a[1].equals("1"))); }
            case "memoria" -> FbProbe.memory(v);
            case "despejo" -> FbProbe.dump(v);
            case "no_menu" -> { if (mc.getOverlay() != null || !(mc.screen instanceof FbMenuScreen)) { TODO.addFirst(op); wait = 20; pass(mc); } }
            case "menu" -> mc.setScreen(new FbMenuScreen());
            case "livro" -> { FbBookScreen.shown = v.isEmpty() ? -1 : Integer.parseInt(v); mc.setScreen(new FbBookScreen()); }
            // Espera chegar perto de um ponto, com o chao embaixo ja carregado.
            case "chega" -> { var a = v.split(" "); int cx = Integer.parseInt(a[0]), cz = Integer.parseInt(a[1]); until = () -> mc.player != null && Math.hypot(mc.player.getX() - cx, mc.player.getZ() - cz) < 90 && mc.level.hasChunkAt(mc.player.blockPosition()); }
            case "sair_daqui" -> { double x0 = mc.player.getX(), z0 = mc.player.getZ(); until = () -> mc.player != null && Math.hypot(mc.player.getX() - x0, mc.player.getZ() - z0) > 300 && mc.level.hasChunkAt(mc.player.blockPosition()); }
            case "vila" -> { arrived = false; until = () -> { if (!arrived || mc.player == null) return false; int n = 0; for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) if (mc.level.hasChunk((mc.player.getBlockX() >> 4) + a, (mc.player.getBlockZ() >> 4) + b)) n++; return n >= 119; }; var s = mc.getSingleplayerServer(); s.execute(() -> {
                // vila <id> [dx dz dy]: em cima do povoado, ou do meio da ilha quando nao ha.
                var a = v.split(" "); var level = s.overworld(); var g = (NaturalChunkGenerator) level.getChunkSource().getGenerator(); var site = g.naturalBiomes().chart().findSite(a[0]);
                var t = SmpLife.town(g, site.island(), site.definition(), level);
                int x = (t == null ? site.island().x() : t.x()) + (a.length > 1 ? Integer.parseInt(a[1]) : 0), z = (t == null ? site.island().z() : t.z()) + (a.length > 1 ? Integer.parseInt(a[2]) : 0);
                int y = Math.max(64, g.getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState())) + (a.length > 3 ? Integer.parseInt(a[3]) : 2);
                log("vila " + a[0] + " " + t + " raio " + site.island().radius() + " em " + x + " " + y + " " + z + " grau " + String.format("%.2f", SmpTough.tier(level, x, z)));
                s.getPlayerList().getPlayers().getFirst().teleportTo(level, x + .5, y, z + .5, 0, 35); arrived = true;
            }); }
            case "baratie" -> { arrived = false; until = () -> arrived && mc.player != null && mc.level.hasChunkAt(mc.player.blockPosition()); var s = mc.getSingleplayerServer(); s.execute(() -> {
                // baratie x y z yaw pitch: ponto no espaco do navio; o olhar gira junto com ele.
                var a = v.split(" "); var level = s.overworld(); var g = (NaturalChunkGenerator) level.getChunkSource().getGenerator(); var island = g.naturalBiomes().chart().findSite("baratie").island();
                var at = SmpBaratie.point(island, Double.parseDouble(a[0]) + .5, Double.parseDouble(a[1]), Double.parseDouble(a[2]) + .5); var to = SmpBaratie.point(island, Double.parseDouble(a[3]) + .5, Double.parseDouble(a[4]), Double.parseDouble(a[5]) + .5);
                double dx = to.x - at.x, dy = to.y - at.y - 1.6, dz = to.z - at.z; float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90, pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
                s.getPlayerList().getPlayers().getFirst().teleportTo(level, at.x, at.y, at.z, yaw, pitch); mc.execute(() -> look = new float[]{yaw, pitch}); arrived = true;
            }); }
            case "torre" -> { arrived = false; until = () -> arrived && mc.player != null && mc.level.hasChunkAt(mc.player.blockPosition()); var s = mc.getSingleplayerServer(); s.execute(() -> { log("torre " + SmpLifeTower.qa(s.getPlayerList().getPlayers().getFirst(), v)); arrived = true; }); }
            case "pilares" -> { arrived = false; until = () -> arrived && mc.player != null && mc.level.hasChunkAt(mc.player.blockPosition()); var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var at = FbJets.spot(s.overworld()); log("pilares " + at + " chuva d'agua em " + (FbJets.QUIET + FbJets.WARN - FbJets.phase(0, s.overworld().getGameTime()))); me.teleportTo(s.overworld(), at.getX() + 70, 74, at.getZ() - 60, 48, -18); arrived = true; }); }
            case "jato" -> { var s = mc.getSingleplayerServer(); until = () -> { int t = FbJets.phase(0, mc.level.getGameTime()); return t > FbJets.QUIET + FbJets.WARN + Integer.parseInt(v.isEmpty() ? "30" : v) && t < FbJets.CYCLE - 40; }; }
            case "derruba" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); me.invulnerableTime = 0; me.hurt(me.damageSources().generic(), 9999); log("derrubado " + FbPerson.of(me).state()); }); }
            case "morre" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); me.hurt(me.damageSources().genericKill(), Float.MAX_VALUE); log("morreu " + me.isDeadOrDying() + " estado " + FbPerson.of(me).state()); }); }
            case "volta" -> mc.player.respawn();
            case "etiqueta" -> { for (var id : v.split(" ")) log("etiqueta " + id + " " + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getTag(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.parse(id))).map(x -> x.size()).orElse(-1)); }
            case "corpos" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); int n = 0; for (var l : s.getAllLevels()) for (var e : l.getAllEntities()) { if (e instanceof FbBody b) { n++; log("corpo " + b.ownerName() + " em " + b.blockPosition() + " com coisas " + b.hasThings()); } else if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("corpse")) log("CORPO DO OUTRO MOD " + e); } var st = me.getPersistentData().getCompound("pirate_maps_recovery"); log("corpos " + n + " bussola " + (st.contains("position") ? net.minecraft.core.BlockPos.of(st.getLong("position")) : "nada") + " fim " + st.getBoolean("done") + " itens " + me.getInventory().items.stream().filter(x -> !x.isEmpty()).count()); }); }
            case "revista" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); for (var e : me.serverLevel().getAllEntities()) if (e instanceof FbBody b && me.getUUID().equals(b.owner())) { b.search(me); break; } log("revista itens " + me.getInventory().items.stream().filter(x -> !x.isEmpty()).count()); }); }
            case "leva" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); for (var e : me.serverLevel().getAllEntities()) if (e instanceof FbBody b) { me.teleportTo(b.getX(), b.getY(), b.getZ()); FbFall.carry(me, b); break; } log("carrega " + me.getPassengers()); }); }
            case "calote" -> { var s = mc.getSingleplayerServer(); s.execute(() -> log("calote " + SmpRestaurant.brawl(s.getPlayerList().getPlayers().getFirst()))); }
            case "senta" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); for (var b : net.minecraft.core.BlockPos.withinManhattan(me.blockPosition(), 9, 2, 9)) if (me.level().getBlockState(b).getBlock() instanceof com.simibubi.create.content.contraptions.actors.seat.SeatBlock && !com.simibubi.create.content.contraptions.actors.seat.SeatBlock.isSeatOccupied(me.level(), b)) { com.simibubi.create.content.contraptions.actors.seat.SeatBlock.sitDown(me.level(), b.immutable(), me); log("sentou " + b.toShortString()); break; } }); }
            case "gente" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var n = new java.util.TreeMap<String, Integer>(); for (var q : me.serverLevel().getEntitiesOfClass(SmpNpcEntity.class, me.getBoundingBox().inflate(120))) n.merge(q.role().key() + (q.isPassenger() ? "_sentado" : ""), 1, Integer::sum); log("gente " + n); }); }
            case "recado" -> { var s = mc.getSingleplayerServer(); s.execute(() -> log("recado " + v + " " + SmpErrands.qa(s.getPlayerList().getPlayers().getFirst(), v))); }
            case "recados" -> { var s = mc.getSingleplayerServer(); s.execute(() -> log("recados " + SmpErrands.Log.get(s.overworld()).active(s.getPlayerList().getPlayers().getFirst().getUUID()))); }
            case "alvo" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = SmpErrands.Log.get(s.overworld()).active(me.getUUID()); if (!l.isEmpty()) { var q = l.getCompound(l.size() - 1); var b = net.minecraft.core.BlockPos.of(q.contains("alvo_pos") ? q.getLong("alvo_pos") : q.contains("marcos") ? q.getList("marcos", 10).getCompound(Math.min(q.getInt("v"), q.getInt("n") - 1)).getLong("p") : q.getLong("casa")); me.teleportTo(s.overworld(), b.getX() + 2.5, b.getY() + 1, b.getZ() + 2.5, 135, 20); } }); }
            case "casa" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { var me = s.getPlayerList().getPlayers().getFirst(); var l = SmpErrands.Log.get(s.overworld()).active(me.getUUID()); if (!l.isEmpty()) { var b = net.minecraft.core.BlockPos.of(l.getCompound(l.size() - 1).getLong("casa")); me.teleportTo(s.overworld(), b.getX() + .5, b.getY() + 1, b.getZ() + .5, 0, 10); } }); }
            case "evento" -> { var s = mc.getSingleplayerServer(); s.execute(() -> log("evento " + v + " " + SmpEvents.start(s.getPlayerList().getPlayers().getFirst(), v))); }
            case "conta" -> { var s = mc.getSingleplayerServer(); s.execute(() -> {
                var me = s.getPlayerList().getPlayers().getFirst(); var level = me.serverLevel(); var n = new java.util.TreeMap<String, Integer>(); int empty = 0, full = 0;
                for (int cx = -9; cx <= 9; cx++) for (int cz = -9; cz <= 9; cz++) { var c = level.getChunkSource().getChunkNow((me.getBlockX() >> 4) + cx, (me.getBlockZ() >> 4) + cz); if (c == null) continue; n.merge("chunks", 1, Integer::sum);
                    for (var b : c.getBlockEntities().values()) { String k = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(b.getType()).getPath(); if (k.equals("sign") || k.equals("bell") || k.equals("bed") || k.equals("campfire")) n.merge(k, 1, Integer::sum); if (b instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity r) { if (r.getLootTable() != null || !r.isEmpty()) full++; else { empty++; n.merge("vazio:" + k, 1, Integer::sum); } } }
                    for (var sec : c.getSections()) if (!sec.hasOnlyAir()) { for (var q : new net.minecraft.world.level.block.Block[]{FbBlocks.BILHETE.get(), FbBlocks.ALTAR.get()}) if (sec.maybeHas(z -> z.is(q))) sec.getStates().count((z, k) -> { if (z.is(q)) n.merge(q == FbBlocks.ALTAR.get() ? "altar" : "bilhete", k, Integer::sum); }); } }
                n.put("aldeoes", level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, me.getBoundingBox().inflate(150)).size()); n.put("sem_saque", empty); n.put("com_saque", full); log("conta " + n + " pequenos " + SmpTiny.DONE);
            }); }
            case "trava" -> { var s = mc.getSingleplayerServer(); s.execute(() -> { try { Thread.sleep(Integer.parseInt(v)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }); }
            // Salva e volta ao menu, como quem fecha o mundo.
            case "fora" -> { wait = 60; mc.tell(() -> { if (mc.level != null) mc.level.disconnect(); mc.disconnect(new FbMenuScreen()); }); }
            case "sai" -> mc.stop();
            default -> log("ordem desconhecida " + op);
        }
    }
}
