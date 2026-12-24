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

    private static int idle, held;
    private static float[] look;
    private static java.util.function.BooleanSupplier until;
    static void log(String s) { com.mojang.logging.LogUtils.getLogger().warn("ROTEIRO | {}", s); }

    @SubscribeEvent static void tick(ClientTickEvent.Post e) {
        if (FILE.isEmpty()) return;
        var mc = Minecraft.getInstance();
        // O teste nao prende o mouse de quem esta usando o computador, nem deixa o mouse mexer na camera.
        if (mc.mouseHandler.isMouseGrabbed() && !mc.options.keyAttack.isDown()) mc.mouseHandler.releaseMouse();
        if (look != null && mc.player != null) { mc.player.setYRot(look[0]); mc.player.setXRot(look[1]); mc.player.yRotO = look[0]; mc.player.xRotO = look[1]; }
        if (++clock % 10 == 0) try {
            Path p = Path.of(FILE);
            if (Files.exists(p)) { var all = Files.readAllLines(p); for (; read < all.size(); read++) if (!all.get(read).isBlank()) TODO.add(all.get(read).strip()); }
        } catch (Exception x) { log(x.toString()); }
        if (wait > 0) { wait--; idle = 0; return; }
        if (until != null) { idle = 0; if (!until.getAsBoolean() && ++held < 2400) return; log("chegou em " + held + " ticks"); until = null; held = 0; wait = 20; return; }
        // Sem mais nada para fazer, devolve a vez a quem esta na fila.
        if (!TODO.isEmpty()) idle = 0; else if (read > 0 && ++idle == 100) { log("fim do roteiro"); mc.stop(); return; }
        while (wait == 0 && until == null && !TODO.isEmpty()) {
            String[] a = TODO.poll().split(" ", 2); String v = a.length > 1 ? a[1] : "";
            try { run(mc, a[0], v); log("ok " + a[0] + " " + v); } catch (Throwable x) { log("FALHA " + a[0] + " " + v + " " + x); }
        }
    }

    /** Avisos de outros mods na primeira tela: fecha como a pessoa faria. */
    private static void pass(Minecraft mc) { if (mc.screen != null && mc.getOverlay() == null && !mc.screen.getClass().getName().startsWith("net.minecraft")) for (var w : java.util.List.copyOf(mc.screen.children()).reversed()) if (w instanceof net.minecraft.client.gui.components.Button b && b.active && b.visible) { log("aperta " + b.getMessage().getString()); b.onPress(); return; } }

    private static void run(Minecraft mc, String op, String v) throws Exception {
        switch (op) {
            case "abre" -> { mc.options.pauseOnLostFocus = false; if (mc.getOverlay() != null || !(mc.screen instanceof FbMenuScreen)) { TODO.addFirst("abre " + v); wait = 20; pass(mc); return; } wait = 40; mc.tell(() -> mc.createWorldOpenFlows().openWorld(v, () -> log("nao abriu"))); }
            case "espera" -> wait = Integer.parseInt(v);
            case "dentro" -> { if (mc.player == null || mc.level == null) { TODO.addFirst(op); wait = 10; } }
            case "cmd" -> mc.player.connection.sendCommand(v);
            case "op" -> { var s = mc.getSingleplayerServer(); s.execute(() -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), v)); }
            case "livre" -> look = null;
            case "foto" -> Screenshot.grab(mc.gameDirectory, "r_" + v + ".png", mc.getMainRenderTarget(), c -> {});
            case "camera" -> mc.options.setCameraType(CameraType.values()[Integer.parseInt(v)]);
            case "hud" -> mc.options.hideGui = v.equals("0");
            case "olha" -> { var p = v.split(" "); look = new float[]{Float.parseFloat(p[0]), Float.parseFloat(p[1])}; mc.player.setYRot(Float.parseFloat(p[0])); mc.player.setXRot(Float.parseFloat(p[1])); mc.player.yRotO = mc.player.getYRot(); mc.player.xRotO = mc.player.getXRot(); }
            case "slot" -> mc.player.getInventory().selected = Integer.parseInt(v);
            case "tecla" -> { var p = v.split(" "); if (v.equals("key.attack 1")) mc.mouseHandler.grabMouse(); for (KeyMapping k : mc.options.keyMappings) if (k.getName().equals(p[0])) { if (p.length > 1) k.setDown(p[1].equals("1")); else KeyMapping.click(k.getKey()); } }
            case "fecha" -> { if (mc.screen != null) mc.screen.onClose(); }
            case "tela" -> log("tela " + mc.screen + (mc.screen == null ? "" : " " + mc.screen.getTitle().getString()));
            case "botao" -> { for (var w : java.util.List.copyOf(mc.screen.children())) if (w instanceof net.minecraft.client.gui.components.AbstractButton b && b.getMessage().getString().matches(v)) { b.onPress(); break; } }
            case "clique" -> { var p = v.split(" "); double x = Double.parseDouble(p[0]) * mc.screen.width, y = Double.parseDouble(p[1]) * mc.screen.height; mc.screen.mouseClicked(x, y, 0); mc.screen.mouseReleased(x, y, 0); }
            case "digita" -> { for (char c : v.toCharArray()) mc.screen.charTyped(c, 0); }
            case "opcao" -> { var p = v.split(" "); if (p[0].equals("dist")) mc.options.renderDistance().set(Integer.parseInt(p[1])); if (p[0].equals("sim")) mc.options.simulationDistance().set(Integer.parseInt(p[1])); }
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
            case "menu" -> mc.setScreen(new FbMenuScreen());
            case "livro" -> { FbBookScreen.shown = v.isEmpty() ? -1 : Integer.parseInt(v); mc.setScreen(new FbBookScreen()); }
            // Espera chegar perto de um ponto, com o chao embaixo ja carregado.
            case "chega" -> { var a = v.split(" "); int cx = Integer.parseInt(a[0]), cz = Integer.parseInt(a[1]); until = () -> mc.player != null && Math.hypot(mc.player.getX() - cx, mc.player.getZ() - cz) < 90 && mc.level.hasChunkAt(mc.player.blockPosition()); }
            case "sair_daqui" -> { double x0 = mc.player.getX(), z0 = mc.player.getZ(); until = () -> mc.player != null && Math.hypot(mc.player.getX() - x0, mc.player.getZ() - z0) > 300 && mc.level.hasChunkAt(mc.player.blockPosition()); }
            case "sai" -> mc.stop();
            default -> log("ordem desconhecida " + op);
        }
    }
}
