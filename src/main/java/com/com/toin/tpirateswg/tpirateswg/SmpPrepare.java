package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Gera o mapa antes de os jogadores chegarem: ilhas, depois rotas, depois o mar aberto se alguem pedir.
 * A fila fica gravada no mundo e continua de onde parou; o ritmo cede sozinho quando o servidor aperta, falta memoria ou entra gente.
 */
@EventBusSubscriber(modid = tpirateswg.MODID)
final class SmpPrepare {
    private static final TicketType<ChunkPos> HOLD = TicketType.create("tpirateswg_preparo", Comparator.comparingLong(ChunkPos::toLong), 400);
    private static final List<String> SEAS = List.of("salmoura", "larimar", "heliotropio", "americio", "selenio", "ceu", "inferno");
    /** Folga em volta da ilha: a vista de quem chega ja nasce pronta. */
    private static final int ROOM = 160, WIDE = 6, MOST = 128, BAND = 48;
    private static final long FREE_DISK = 2L << 30;

    /** ilha: a b centro e c raio. rota: a b ate c d. agua: canto a b ate canto c d. Tudo em chunks. */
    private record Job(char kind, String id, int a, int b, int c, int d) {
        long steps() {
            return switch (kind) { case 'i' -> 1 + strips(2 * c + 1, 2 * c + 1); case 'r' -> (Math.max(Math.abs(c - a), Math.abs(d - b)) + 1L) * (2 * WIDE + 1); default -> strips(c - a + 1, d - b + 1); };
        }
        /** Quantos chunks de verdade ha no trabalho. */
        long chunks() { return kind == 'i' ? Math.round(Math.PI * (c + .5) * (c + .5)) : kind == 'r' ? steps() : (c - a + 1L) * (d - b + 1L); }

        private static long strips(int w, int h) { return (w + BAND - 1L) / BAND * BAND * h; }
        /**
         * Vai e volta em faixas largas. Um chunk so nasce com os vizinhos na memoria, e na faixa eles ainda estao la;
         * em caracol cada volta relia do disco tudo o que a anterior tinha guardado.
         */
        private static ChunkPos strip(long n, int x0, int z0, int w, int h) {
            long band = n / ((long) BAND * h), left = n % ((long) BAND * h);
            int x = (int) (band * BAND + left % BAND), z = (int) (left / BAND);
            return x >= w ? null : new ChunkPos(x0 + x, z0 + (band % 2 == 0 ? z : h - 1 - z));
        }
        /** Nulo quando o passo cai fora do desenho. */
        ChunkPos at(long n) {
            if (kind == 'i') {
                // O meio primeiro: o plano da ilha nasce dele.
                if (n == 0) return new ChunkPos(a, b);
                var at = strip(n - 1, a - c, b - c, 2 * c + 1, 2 * c + 1);
                if (at == null || at.x == a && at.z == b) return null;
                long x = at.x - a, z = at.z - b;
                return x * x + z * z > (c + .5) * (c + .5) ? null : at;
            }
            if (kind == 'r') {
                int len = Math.max(Math.abs(c - a), Math.abs(d - b)), step = (int) (n / (2 * WIDE + 1)), off = (int) (n % (2 * WIDE + 1)) - WIDE;
                int x = a + (len == 0 ? 0 : Math.round((c - a) * (step / (float) len))), z = b + (len == 0 ? 0 : Math.round((d - b) * (step / (float) len)));
                return Math.abs(c - a) >= Math.abs(d - b) ? new ChunkPos(x, z + off) : new ChunkPos(x + off, z);
            }
            return strip(n, a, b, c - a + 1, d - b + 1);
        }
    }
    private record Flight(ChunkPos at, int job, long step, int since) {}

    private static final List<Job> JOBS = new ArrayList<>();
    private static final LinkedHashMap<Long, Flight> FLYING = new LinkedHashMap<>();
    private static int job, wake;
    private static long step, made, before, total, clock;
    private static boolean running;
    private static float rate = 12;
    private static String brake = "";
    private static final long[] PACE = new long[61];
    private static int pace;
    private static volatile long[] disk;

    private SmpPrepare() {}

    // ---- Lista ------------------------------------------------------------------------------------------------------

    private static NaturalChunkGenerator gen(ServerLevel l) { return l.getChunkSource().getGenerator() instanceof NaturalChunkGenerator g && g.naturalBiomes().chart() != null ? g : null; }

    private static String sea(SmpAtlas.Chart chart, NaturalIslands.Island i) {
        int realm = chart.atlas.realm(i.x());
        if (realm == SmpAtlas.SKY) return "ceu";
        if (realm == SmpAtlas.HELL) return "inferno";
        return switch (chart.atlas.region(i.x(), i.z())) { case 0 -> "americio"; case 1 -> "larimar"; case 2 -> "salmoura"; case 3 -> "heliotropio"; default -> "selenio"; };
    }

    private static Job isle(SmpAtlas.Site s) { var i = s.island(); return new Job('i', s.definition().id(), i.x() >> 4, i.z() >> 4, (int) Math.ceil((i.radius() + ROOM) / 16.), 0); }

    /** Ilhas do mar pedido, da mais perto do meio dele para fora; no inferno entra tambem o rio. */
    private static List<Job> sea(SmpAtlas.Chart chart, String sea) {
        var out = new ArrayList<Job>();
        var all = chart.sites().filter(s -> sea(chart, s.island()).equals(sea)).toList();
        double x = all.stream().mapToInt(s -> s.island().x()).average().orElse(0), z = all.stream().mapToInt(s -> s.island().z()).average().orElse(0);
        if (sea.equals("inferno")) out.add(new Job('r', "rio_de_lava", chart.hellEntryX >> 4, chart.hellEntryZ >> 4, chart.hellCoreX >> 4, chart.hellCoreZ >> 4));
        all.stream().sorted(Comparator.comparingDouble(s -> Math.hypot(s.island().x() - x, s.island().z() - z))).forEach(s -> out.add(isle(s)));
        return out;
    }

    /** Cada ilha ligada as duas mais proximas do mesmo mar: e por ali que se navega. */
    private static List<Job> routes(SmpAtlas.Chart chart) {
        var out = new ArrayList<Job>();
        var seen = new java.util.HashSet<String>();
        var all = chart.sites().toList();
        for (var s : all) {
            var i = s.island();
            String sea = sea(chart, i);
            if (sea.equals("inferno")) continue;
            all.stream().filter(o -> o != s && sea(chart, o.island()).equals(sea)).sorted(Comparator.comparingDouble(o -> Math.hypot(o.island().x() - i.x(), o.island().z() - i.z()))).limit(2).forEach(o -> {
                var j = o.island();
                String key = i.x() < j.x() || i.x() == j.x() && i.z() < j.z() ? i.x() + " " + i.z() + " " + j.x() + " " + j.z() : j.x() + " " + j.z() + " " + i.x() + " " + i.z();
                double d = Math.hypot(j.x() - i.x(), j.z() - i.z()), a = i.radius() + ROOM - 32, b = d - j.radius() - ROOM + 32;
                if (b <= a || !seen.add(key)) return;
                double ux = (j.x() - i.x()) / d, uz = (j.z() - i.z()) / d;
                out.add(new Job('r', s.definition().id() + " a " + o.definition().id(), (int) (i.x() + ux * a) >> 4, (int) (i.z() + uz * a) >> 4, (int) (i.x() + ux * b) >> 4, (int) (i.z() + uz * b) >> 4));
            });
        }
        return out;
    }

    private static List<Job> water(SmpAtlas.Chart chart) {
        var out = new ArrayList<Job>();
        for (var sea : SEAS) {
            if (sea.equals("inferno")) continue;
            var box = chart.sites().map(SmpAtlas.Site::island).filter(i -> sea(chart, i).equals(sea)).toList();
            if (box.isEmpty()) continue;
            out.add(new Job('a', "agua de " + sea, box.stream().mapToInt(i -> (int) (i.x() - i.radius() - 600)).min().getAsInt() >> 4, box.stream().mapToInt(i -> (int) (i.z() - i.radius() - 600)).min().getAsInt() >> 4,
                    box.stream().mapToInt(i -> (int) (i.x() + i.radius() + 600)).max().getAsInt() >> 4, box.stream().mapToInt(i -> (int) (i.z() + i.radius() + 600)).max().getAsInt() >> 4));
        }
        return out;
    }

    // ---- Comando ----------------------------------------------------------------------------------------------------

    static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("preparar").requires(s -> s.hasPermission(2)).executes(c -> state(c.getSource()))
                .then(Commands.literal("estado").executes(c -> state(c.getSource())))
                .then(Commands.literal("parar").executes(c -> { if (!running) return say(c.getSource(), "Nada em andamento."); running = false; brake = ""; save(c.getSource().getServer()); return say(c.getSource(), "Preparo parado em " + percent() + ". Use /pirates preparar continuar para seguir daqui."); }))
                .then(Commands.literal("continuar").executes(c -> { if (JOBS.isEmpty()) return say(c.getSource(), "Não há preparo guardado."); running = true; save(c.getSource().getServer()); return say(c.getSource(), "Continuando de " + percent() + "."); }))
                .then(Commands.literal("tudo").executes(c -> whole(c.getSource(), false, false)).then(Commands.literal("confirmar").executes(c -> whole(c.getSource(), false, true)))
                        .then(Commands.literal("com_mar_aberto").executes(c -> whole(c.getSource(), true, false)).then(Commands.literal("confirmar").executes(c -> whole(c.getSource(), true, true)))))
                .then(Commands.literal("mar").then(Commands.argument("nome", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(SEAS, b)).executes(c -> {
                    var g = gen(c.getSource().getServer().overworld());
                    String name = StringArgumentType.getString(c, "nome").toLowerCase(Locale.ROOT);
                    if (g == null) return say(c.getSource(), "Só funciona no mundo do FLOODBORN.");
                    if (!SEAS.contains(name)) return say(c.getSource(), "Mar desconhecido. Use " + String.join(", ", SEAS) + ".");
                    return start(c.getSource(), sea(g.naturalBiomes().chart(), name));
                })))
                .then(Commands.literal("ilha").then(Commands.argument("id", StringArgumentType.word())
                        .suggests((c, b) -> { var g = gen(c.getSource().getServer().overworld()); return g == null ? b.buildFuture() : SharedSuggestionProvider.suggest(g.naturalBiomes().chart().sites().map(s -> s.definition().id()).distinct(), b); })
                        .executes(c -> {
                            var g = gen(c.getSource().getServer().overworld());
                            if (g == null) return say(c.getSource(), "Só funciona no mundo do FLOODBORN.");
                            var s = g.naturalBiomes().chart().findSite(StringArgumentType.getString(c, "id").toLowerCase(Locale.ROOT));
                            return s == null ? say(c.getSource(), "Ilha desconhecida.") : start(c.getSource(), List.of(isle(s)));
                        })));
    }

    private static int say(CommandSourceStack s, String text) { s.sendSuccess(() -> Component.literal(text), false); return 1; }

    private static int whole(CommandSourceStack s, boolean water, boolean go) {
        var g = gen(s.getServer().overworld());
        if (g == null) return say(s, "Só funciona no mundo do FLOODBORN.");
        var chart = g.naturalBiomes().chart();
        var all = new ArrayList<Job>();
        for (var sea : SEAS) all.addAll(sea(chart, sea));
        all.addAll(routes(chart));
        if (water) all.addAll(water(chart));
        if (go) return start(s, all);
        weigh(s.getServer(), () -> say(s, size(s.getServer(), all) + " Para começar: /pirates preparar tudo " + (water ? "com_mar_aberto " : "") + "confirmar"));
        return 1;
    }

    private static int start(CommandSourceStack s, List<Job> all) {
        var server = s.getServer();
        // Um pedido novo entra na frente do que ja estava guardado, sem perder o resto.
        var rest = running && job < JOBS.size() ? new ArrayList<>(JOBS.subList(job, JOBS.size())) : new ArrayList<Job>();
        rest.removeAll(all);
        drop(server.overworld());
        JOBS.clear(); JOBS.addAll(all); JOBS.addAll(rest);
        job = 0; step = made = before = 0; total = JOBS.stream().mapToLong(Job::chunks).sum(); rate = 12; pace = 0; running = true;
        save(server);
        weigh(server, () -> say(s, "Preparo começou. " + size(server, all)));
        return 1;
    }

    private static String size(MinecraftServer server, List<Job> all) {
        long n = all.stream().mapToLong(Job::chunks).sum(), each = disk == null || disk[1] < 2000 ? 17_000 : disk[0] / disk[1], room = room(server);
        return String.format(Locale.ROOT, "%d ilhas e %d trechos de mar, %,d chunks, cerca de %s em disco (livre: %s)%s.", all.stream().filter(j -> j.kind == 'i').count(), all.stream().filter(j -> j.kind != 'i').count(), n, bytes(n * each), bytes(room),
                speed() > 0 ? ", " + time((long) (n / speed())) + " no ritmo atual" : "");
    }

    private static String bytes(long b) { return b > 1L << 30 ? String.format(Locale.ROOT, "%.1f GB", b / (double) (1L << 30)) : (b >> 20) + " MB"; }
    private static String time(long s) { return s > 5400 ? String.format(Locale.ROOT, "%.1f horas", s / 3600.) : s > 90 ? s / 60 + " min" : s + " s"; }
    private static long room(MinecraftServer server) { try { return Files.getFileStore(server.getWorldPath(LevelResource.ROOT)).getUsableSpace(); } catch (IOException e) { return Long.MAX_VALUE; } }
    private static String percent() { return String.format(Locale.ROOT, "%.1f%%", total == 0 ? 0 : Math.min(100, (before + made) * 100. / total)); }

    /** Chunks por segundo no ultimo minuto. */
    private static double speed() {
        int n = Math.min(pace, 60);
        return n < 3 ? 0 : (PACE[(pace - 1) % 61] - PACE[(pace - 1 - (n - 1)) % 61]) / (double) (n - 1);
    }

    private static String line() {
        double v = speed();
        var now = job < JOBS.size() ? JOBS.get(job) : null;
        return "Preparo " + percent() + (now == null ? "" : " · " + now.id + " (" + (job + 1) + " de " + JOBS.size() + ")") + String.format(Locale.ROOT, " · %.1f chunks/s", v) + (v > 0 ? " · faltam " + time((long) (Math.max(0, total - before - made) / v)) : "") + (brake.isEmpty() ? "" : " · " + brake);
    }

    private static int state(CommandSourceStack s) {
        if (JOBS.isEmpty() || job >= JOBS.size()) return say(s, "Nenhum preparo em andamento. Use tudo, mar <nome> ou ilha <id>.");
        weigh(s.getServer(), () -> say(s, line() + (running ? "" : " · parado") + ". Gerados agora: " + made + " chunks. Mundo: " + (disk == null ? "?" : bytes(disk[0]) + " em " + String.format(Locale.ROOT, "%,d", disk[1]) + " chunks") + "."));
        return 1;
    }

    /** Tamanho medio de um chunk neste mundo, lido so do cabecalho dos arquivos. */
    private static void weigh(MinecraftServer server, Runnable then) {
        Path dir = server.getWorldPath(LevelResource.ROOT).resolve("region");
        net.minecraft.Util.ioPool().execute(() -> {
            long size = 0, n = 0;
            if (Files.isDirectory(dir)) try (var all = Files.newDirectoryStream(dir, "*.mca")) {
                for (var p : all) try (var f = new RandomAccessFile(p.toFile(), "r")) {
                    if (f.length() < 8192) continue;
                    size += f.length();
                    var head = new byte[4096];
                    f.readFully(head);
                    for (int i = 0; i < 4096; i += 4) if ((head[i + 3] & 255) >= 3) n++; // os menores sao vizinhos pela metade
                } catch (IOException ignored) { }
            } catch (IOException e) { LogUtils.getLogger().warn("[floodborn] preparo: {}", e.toString()); }
            disk = new long[]{size, n};
            server.execute(then);
        });
    }

    // ---- Ritmo ------------------------------------------------------------------------------------------------------

    private static void drop(ServerLevel l) {
        for (var f : FLYING.values()) l.getChunkSource().removeRegionTicket(HOLD, f.at, 0, f.at);
        FLYING.clear();
    }

    @SubscribeEvent static void tick(ServerTickEvent.Post e) {
        if (!running && FLYING.isEmpty()) return;
        var server = e.getServer();
        var l = server.overworld();
        var chunks = l.getChunkSource();
        int now = server.getTickCount();
        if (now < wake) return;
        for (var it = FLYING.values().iterator(); it.hasNext(); ) {
            var f = it.next();
            boolean there = chunks.getChunkNow(f.at.x, f.at.z) != null;
            if (!there && now - f.since < 12_000) { if ((now - f.since) % 200 == 199) chunks.addRegionTicket(HOLD, f.at, 0, f.at); continue; }
            if (there) made++; else LogUtils.getLogger().warn("[floodborn] preparo pulou o chunk {} de {}", f.at, JOBS.get(f.job).id);
            chunks.removeRegionTicket(HOLD, f.at, 0, f.at);
            it.remove();
        }
        if (!running) { drop(l); return; }
        if (now % 20 == 0) { PACE[pace++ % 61] = made; hold(server, l); }
        int room = brake.isEmpty() ? (int) rate - FLYING.size() : 0;
        for (int tries = 0; room > 0 && job < JOBS.size() && tries < 4000; tries++) {
            var j = JOBS.get(job);
            if (step >= j.steps()) { job++; step = 0; continue; }
            long n = step++;
            var at = j.at(n);
            if (at == null || FLYING.containsKey(at.toLong())) continue;
            if (chunks.getChunkNow(at.x, at.z) != null) { made++; continue; }
            chunks.addRegionTicket(HOLD, at, 0, at);
            FLYING.put(at.toLong(), new Flight(at, job, n, now));
            room--;
        }
        if (now % 40 == 0) for (var p : server.getPlayerList().getPlayers()) if (p.hasPermissions(2)) p.displayClientMessage(Component.literal(line()), true);
        if (now % 600 == 0) { save(server); LogUtils.getLogger().info("[floodborn] {}", line()); }
        if (job >= JOBS.size() && FLYING.isEmpty()) {
            running = false;
            String text = "Preparo terminado: " + (before + made) + " chunks prontos.";
            LogUtils.getLogger().info("[floodborn] {}", text);
            for (var p : server.getPlayerList().getPlayers()) if (p.hasPermissions(2)) p.sendSystemMessage(Component.literal(text));
            JOBS.clear(); job = 0; step = made = before = total = 0;
            save(server);
        }
    }

    /** Parte da memoria que sobrou ocupada depois da ultima limpeza do Java. */
    private static double live() {
        long when = -1, used = 0;
        for (var b : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) if (b instanceof com.sun.management.GarbageCollectorMXBean g && g.getLastGcInfo() != null && g.getLastGcInfo().getEndTime() > when) {
            var info = g.getLastGcInfo(); when = info.getEndTime(); used = 0;
            for (var u : info.getMemoryUsageAfterGc().entrySet()) if (HEAP.contains(u.getKey())) used += u.getValue().getUsed();
        }
        return used / (double) Runtime.getRuntime().maxMemory();
    }
    private static final java.util.Set<String> HEAP = java.lang.management.ManagementFactory.getMemoryPoolMXBeans().stream().filter(p -> p.getType() == java.lang.management.MemoryType.HEAP).map(java.lang.management.MemoryPoolMXBean::getName).collect(java.util.stream.Collectors.toSet());

    /** Uma vez por segundo: acelera devagar, freia depressa. */
    private static void hold(MinecraftServer server, ServerLevel l) {
        double ms = server.getAverageTickTimeNanos() / 1e6;
        double used = live();
        brake = ms > 35 ? "esperando o servidor respirar" : l.getChunkSource().getLoadedChunksCount() > 9000 ? "guardando chunks no disco" : "";
        if (clock++ % 15 == 0 && room(server) < FREE_DISK) { running = false; brake = ""; save(server); String text = "Preparo parado em " + percent() + ": menos de 2 GB livres no disco."; LogUtils.getLogger().warn("[floodborn] {}", text); for (var p : server.getPlayerList().getPlayers()) if (p.hasPermissions(2)) p.sendSystemMessage(Component.literal(text)); return; }
        int top = server.getPlayerCount() > 0 ? MOST / 2 : MOST;
        // Falta de memoria so segura o passo: parado de vez, o Java nunca limparia o lixo e a espera nao acabaria.
        if (used > .85) { rate = 6; return; }
        rate = !brake.isEmpty() || ms > 28 ? Math.max(6, rate * .7f) : Math.min(top, rate + (ms < 20 ? 3 : 1));
    }

    // ---- Disco ------------------------------------------------------------------------------------------------------

    private static Path file(MinecraftServer s) { return s.getWorldPath(LevelResource.ROOT).resolve("tpirateswg_preparo.dat"); }

    private static void save(MinecraftServer server) {
        try {
            if (JOBS.isEmpty()) { Files.deleteIfExists(file(server)); return; }
            var t = new CompoundTag();
            var list = new ListTag();
            // Quem ainda esta nascendo volta para a fila: guarda o mais antigo deles.
            var first = FLYING.isEmpty() ? null : FLYING.values().iterator().next();
            int from = first == null ? job : first.job;
            for (int i = from; i < JOBS.size(); i++) { var j = JOBS.get(i); var c = new CompoundTag(); c.putString("tipo", String.valueOf(j.kind)); c.putString("id", j.id); c.putIntArray("lugar", new int[]{j.a, j.b, j.c, j.d}); list.add(c); }
            t.put("fila", list);
            t.putLong("passo", first == null ? step : first.step);
            t.putLong("prontos", before + made);
            t.putLong("total", total);
            t.putBoolean("andando", running);
            NbtIo.writeCompressed(t, file(server));
        } catch (IOException e) { LogUtils.getLogger().warn("[floodborn] nao consegui guardar o preparo: {}", e.toString()); }
    }

    @SubscribeEvent static void load(ServerStartedEvent e) {
        JOBS.clear(); FLYING.clear(); running = false; job = 0; step = made = before = total = 0; pace = 0; rate = 12; brake = "";
        var file = file(e.getServer());
        if (!Files.exists(file) || gen(e.getServer().overworld()) == null) return;
        try {
            var t = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            for (var x : t.getList("fila", 10)) { var c = (CompoundTag) x; var at = c.getIntArray("lugar"); JOBS.add(new Job(c.getString("tipo").charAt(0), c.getString("id"), at[0], at[1], at[2], at[3])); }
            step = t.getLong("passo"); before = t.getLong("prontos"); total = t.getLong("total"); running = t.getBoolean("andando");
            // Meio minuto para o servidor terminar de abrir.
            wake = e.getServer().getTickCount() + 600;
            if (running) LogUtils.getLogger().info("[floodborn] preparo do mapa continua de {}", percent());
        } catch (IOException | RuntimeException x) { LogUtils.getLogger().warn("[floodborn] preparo guardado ilegivel: {}", x.toString()); JOBS.clear(); }
    }

    @SubscribeEvent static void stop(ServerStoppingEvent e) { if (!JOBS.isEmpty()) save(e.getServer()); FLYING.clear(); JOBS.clear(); running = false; }
}
