package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

/** QA do LOD: para em pontos escolhidos, fotografa com e sem a vista ao longe e mede os quadros por segundo dos dois. */
final class SmpLodQa {
    static final boolean ON = System.getenv().getOrDefault("PIRATES_QA_SURVIVE", "").startsWith("lod");
    /** Alvo, distancia ao centro, angulo, altura da camera, chunks de render, clima (0 limpo, 1 chuva, 2 tempestade), hora. */
    private record Scene(String id, String target, double far, double angle, double y, int chunks, int weather, int time) {}
    private static final java.util.Map<String, List<String>> COLORS = java.util.Map.of(
            "flores", List.of("bioma_poppy_fields", "ilha_linda", "ilha_dos_pandas_vermelhos", "bioma_lavender_field"),
            "cores", List.of("bioma_maple_forest", "ilha_do_amor", "bioma_aspen_boreal", "bioma_sunflower_plains", "bioma_prairie", "bioma_pumpkin_fields"),
            "vida", List.of("ilha_da_arvore_da_vida"));
    private static final int PERTO = Integer.getInteger("tpirateswg.lodPerto", Integer.parseInt(System.getenv().getOrDefault("PIRATES_QA_LOD_PERTO", "120")));
    private static final boolean CUSTO = List.of(System.getenv().getOrDefault("PIRATES_QA_SURVIVE", "").split("_")).contains("custo");
    private static final String[] PARTS = {"tudo", "nada", "sem mar", "sem ilhas", "sem marcos", "sem leitura da agua", "lados juntos", "so a nevoa", "nada outra vez"};
    private static final List<List<Long>> SPLIT = new ArrayList<>();
    /** Niveis a medir, um depois do outro na mesma cena: 0 desligada ate 4 alta. */
    private static final int[] LEVELS = Arrays.stream(System.getenv().getOrDefault("PIRATES_QA_LOD_NIVEIS", "3").split(",")).mapToInt(Integer::parseInt).toArray();
    private static List<Scene> scenes;
    private static int index, ticks, quiet;
    private static CompletableFuture<?> job;
    private static double tx, tz;
    private static boolean placed;
    private static final List<Long> ON_FRAMES = new ArrayList<>(), OFF_FRAMES = new ArrayList<>();
    private static List<Long> counting;
    private static long last;

    private SmpLodQa() {}

    private static void log(String s, Object... a) { LogUtils.getLogger().warn("SMP lod " + s, a); }

    static void frame() {
        long now = System.nanoTime();
        if (last != 0 && counting != null) counting.add(now - last);
        last = now;
    }

    private static String fps(List<Long> frames) {
        var f = frames.stream().mapToLong(Long::longValue).sorted().toArray();
        if (f.length < 20) return "poucos quadros";
        return String.format("mediana %.2f ms, pior 1%% %.2f ms, %.0f fps", f[f.length / 2] / 1e6, f[(int) (f.length * .99)] / 1e6, 1e9 / Arrays.stream(f).average().orElse(1));
    }

    private static List<Scene> all() {
        var out = new ArrayList<Scene>();
        var group = List.of(System.getenv("PIRATES_QA_SURVIVE").split("_"));
        if (group.contains("mar")) {
            for (int d : new int[]{180, 260, 320, 400}) out.add(new Scene("praia_" + d, "ilha_dos_campos", -d, .7, 72, 6, 0, 6000));
            out.add(new Scene("capital", "capital", 700, 2.3, 74, 6, 0, 6000));
            out.add(new Scene("capital_longe", "capital", 1090, 2.3, 74, 6, 0, 6000));
            out.add(new Scene("noite", "ilha_dos_campos", -200, .7, 72, 6, 0, 18000));
            out.add(new Scene("chuva", "ilha_dos_campos", -200, .7, 72, 6, 1, 6000));
        }
        if (group.contains("capital")) out.add(new Scene("capital", "capital", 700, 2.3, 74, 6, 0, 6000));
        if (group.contains("rever")) {
            out.add(new Scene("praia_180", "ilha_dos_campos", -180, .7, 72, 6, 0, 6000));
            // Chega na praia, carrega de verdade e volta: a vista tem de guardar a forma real.
            out.add(new Scene("perto", "ilha_dos_campos", 700, .7, 90, 6, 0, 6000));
            out.add(new Scene("volta", "ilha_dos_campos", -180, .7, 72, 6, 0, 6000));
            out.add(new Scene("noite", "ilha_dos_campos", -200, .7, 72, 6, 0, 18000));
            out.add(new Scene("capital", "capital", 700, 2.3, 74, 6, 0, 6000));
            out.add(new Scene("arvore_240", "ilha_da_arvore_da_vida", 240, 1.2, 80, 6, 0, 6000));
            out.add(new Scene("ceu", "porto_celeste", 330, 1, 200, 6, 0, 6000));
        }
        if (group.contains("junta")) {
            out.add(new Scene("perto", "ilha_dos_campos", 700, .7, 90, 6, 0, 6000));
            out.add(new Scene("elefante", "ilha_elefante", 230, 2, 82, 5, 0, 6000));
        }
        if (group.contains("volta")) {
            out.add(new Scene("perto", "ilha_dos_campos", 700, .7, 90, 6, 0, 6000));
            out.add(new Scene("volta", "ilha_dos_campos", -180, .7, 72, 6, 0, 6000));
            out.add(new Scene("elefante", "ilha_elefante", 230, 2, 82, 5, 0, 6000));
        }
        if (group.contains("marco")) {
            for (int d : new int[]{1700, 1100, 500, 240}) out.add(new Scene("arvore_" + d, "ilha_da_arvore_da_vida", d, 1.2, 80, 6, 0, 6000));
            out.add(new Scene("vulcao", "ilha_do_vulcao", 1500, 1, 76, 6, 0, 6000));
            out.add(new Scene("elefante", "ilha_elefante", 230, 2, 82, 5, 0, 6000));
            out.add(new Scene("escalada", "ilha_da_escalada", 1200, 0, 80, 6, 0, 6000));
        }
        if (group.contains("tempo")) {
            out.add(new Scene("areia", "deserto_infinito", 400, 1, 74, 6, 0, 6000));
            out.add(new Scene("neve", "ilha_da_nevoa", 200, 1, 74, 6, 0, 6000));
            out.add(new Scene("ceu", "porto_celeste", 330, 1, 200, 6, 0, 6000));
            out.add(new Scene("dezesseis", "ilha_dos_campos", -200, .7, 76, 16, 0, 6000));
        }
        // Cada ilha duas vezes do mesmo ponto: a vista ao longe e, com os chunks de verdade carregados, o gabarito.
        for (var g : group) if (COLORS.containsKey(g)) for (var id : COLORS.get(g)) {
            out.add(new Scene(id + "_lod", id, -PERTO, 2.2, 84, PERTO < 80 ? 3 : 4, 0, 6000));
            if (!group.contains("rapido")) out.add(new Scene(id + "_real", id, -PERTO, 2.2, 84, 10, 0, 6000));
        }
        if (group.contains("nevoa")) for (int d : new int[]{120, 200, 290}) for (int t : new int[]{6000, 12600})
            out.add(new Scene("nevoa_" + d + "_" + t, "bioma_maple_forest", -d, 2.2, 76, 5, 0, t));
        if (group.contains("pacote")) {
            out.add(new Scene("pacote_praia", "ilha_dos_campos", -200, .7, 72, 6, 0, 6000));
            out.add(new Scene("pacote_arvore", "ilha_da_arvore_da_vida", 1100, 1.2, 80, 6, 0, 6000));
            out.add(new Scene("pacote_noite", "ilha_dos_campos", -200, .7, 72, 6, 0, 18000));
        }
        var each = new ArrayList<Scene>();
        var only = System.getenv("PIRATES_QA_LOD_SO");
        for (var s : out) if (only == null || s.id.contains(only)) for (int n : LEVELS) each.add(new Scene(s.id + (LEVELS.length > 1 ? "@" + n : ""), s.target, s.far, s.angle, s.y, s.chunks, s.weather, s.time));
        return each;
    }

    static void tick(Minecraft mc, IntegratedServer server) {
        if (job != null && !job.isDone()) return;
        if (job != null && job.isCompletedExceptionally()) {
            try { job.join(); } catch (RuntimeException e) { LogUtils.getLogger().error("SMP lod erro", e); }
            index++;
            placed = false;
        }
        job = null;
        if (mc.screen != null) mc.setScreen(null);
        var level = server.overworld();
        var id = mc.player.getUUID();
        if (scenes == null) {
            scenes = all();
            mc.options.hideGui = true;
            mc.options.enableVsync().set(false);
            mc.options.framerateLimit().set(260);
            log("cenas={}", scenes.size());
        }
        if (index >= scenes.size()) {
            LogUtils.getLogger().warn("SMP coast completed");
            mc.stop();
            return;
        }
        var s = scenes.get(index);
        if (!placed) {
            placed = true;
            ticks = quiet = 0;
            FbGraphics.set("VISTA", s.id.contains("@") ? s.id.charAt(s.id.length() - 1) - '0' : LEVELS[0]);
            mc.options.renderDistance().set(s.chunks);
            job = server.submit(() -> place(level, server, s, id));
            return;
        }
        ticks++;
        mc.player.setDeltaMovement(0, 0, 0);
        float yaw = (float) Math.toDegrees(Math.atan2(tz - mc.player.getZ(), tx - mc.player.getX())) - 90;
        mc.player.setYRot(yaw);
        mc.player.setXRot(-3);
        boolean real = s.id.contains("_real");
        int r = real ? s.chunks - 3 : Math.min(5, s.chunks - 1), missing = 0;
        for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if (!SmpLodClient.loaded(mc.level, mc.player.chunkPosition().x + a, mc.player.chunkPosition().z + b)) missing++;
        quiet = missing == 0 && ticks > 60 ? quiet + 1 : 0;
        int limit = real ? 2600 : 900;
        if (quiet < 100 && ticks < limit) return;
        int t = quiet < 100 ? ticks - limit : quiet - 100;
        // Alterna com e sem a vista a cada segundo, para o servidor gerando chunks pesar igual nos dois lados.
        if (t == 0) { ON_FRAMES.clear(); OFF_FRAMES.clear(); }
        int turn = t / 20, inside = t % 20;
        if (t < 160 && inside == 0) { SmpLodClient.muted = (turn & 1) == 1; counting = null; }
        if (t < 160 && inside == 4) { counting = (turn & 1) == 1 ? OFF_FRAMES : ON_FRAMES; last = 0; }
        if (t == 119) shot(mc, s.id + "_sem");
        if (t == 139) shot(mc, s.id + "_com");
        if (t == 160) {
            counting = null;
            if (System.getenv("PIRATES_QA_LOD_GRAVA") != null) SmpLodClient.dump(new File(mc.gameDirectory, s.id.replace("@", "_") + ".bin"));
            SmpLodClient.muted = false;
            log("RESULTADO {} | com: {} | {} | sem: {}", s.id, fps(ON_FRAMES), SmpLodClient.stats() + " " + SmpSwatch.stats(), fps(OFF_FRAMES));
        }
        if (CUSTO && t >= 160 && t < 160 + 5 * PARTS.length * 20) {
            // Uma parte desligada por vez, em rodizio, na mesma cena: diz quanto cada uma custa.
            int part = (t - 160) / 20 % PARTS.length;
            while (SPLIT.size() < PARTS.length) SPLIT.add(new ArrayList<>());
            if (inside == 0) { counting = null; SmpLodClient.muted = part == 1 || part == 8; SmpLodClient.skip = part < 2 || part == 8 ? 0 : part == 7 ? 15 : 1 << part - 2; }
            if (inside == 4) { counting = SPLIT.get(part); last = 0; }
            return;
        }
        if (CUSTO) {
            counting = null;
            SmpLodClient.muted = false;
            SmpLodClient.skip = 0;
            for (int i = 0; i < SPLIT.size(); i++) log("CUSTO {} {}: {}", s.id, PARTS[i], fps(SPLIT.get(i)));
            SPLIT.clear();
        }
        if (t > 162) { index++; placed = false; }
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "lod_" + name + ".png", mc.getMainRenderTarget(), m -> {});
    }

    private static void place(ServerLevel level, IntegratedServer server, Scene s, java.util.UUID id) {
        var rules = level.getGameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        level.setDayTime(s.time);
        level.setWeatherParameters(s.weather == 0 ? 600000 : 0, s.weather == 0 ? 0 : 600000, s.weather > 0, s.weather > 1);
        SmpClimate.force(level, s.weather == 0 ? SmpClimate.Kind.LIMPO : SmpClimate.Kind.CHUVA, 0, 0, 200000, 1000000);
        var gen = (NaturalChunkGenerator) level.getChunkSource().getGenerator();
        double far = s.far, x = 0, z = 0;
        if (!s.target.equals("capital")) {
            var i = gen.naturalBiomes().chart().findSite(s.target).island();
            x = i.x();
            z = i.z();
            // Distancia negativa: contada a partir da praia, nao do centro.
            if (far < 0) { double d = 0; while (i.interior((int) (x + d * Math.cos(s.angle)), (int) (z + d * Math.sin(s.angle))) > 0) d += 4; far = d - far; }
        }
        tx = x;
        tz = z;
        double px = x + far * Math.cos(s.angle), pz = z + far * Math.sin(s.angle);
        double ground = gen.getBaseHeight((int) px, (int) pz, Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        var p = server.getPlayerList().getPlayer(id);
        p.setGameMode(GameType.CREATIVE);
        p.getAbilities().flying = true;
        p.onUpdateAbilities();
        p.teleportTo(level, px, Math.max(s.y, ground + 8), pz, 0, 0);
        log("cena {} em {},{} alvo {} a {}", s.id, (int) px, (int) pz, s.target, (int) far);
    }
}
