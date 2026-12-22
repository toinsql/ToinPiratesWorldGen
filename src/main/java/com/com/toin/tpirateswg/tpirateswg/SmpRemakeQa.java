package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/** Câmeras do QA das ilhas refeitas: nome-rkN (N = distância de visão em chunks), posição e alvo no mundo. */
final class SmpRemakeQa {
    static final boolean ON = "1".equals(System.getenv("PIRATES_QA_REMAKE"));

    record View(String name, double[] v) {}

    /** "sufixo chunks cx cy cz tx ty tz"; y começando em g é relativo ao chão, senão é absoluto. */
    private static final Map<String, String> VIEWS = Map.ofEntries(
            Map.entry("ilha_da_escalada", "longe 22 260 130 270 0 270 0;topo 14 60 485 80 0 452 0;subida 12 150 g14 150 60 g60 60"),
            Map.entry("ilha_da_cachoeira", "frente 14 50 105 150 0 115 -40;perto 9 34 76 46 0 110 -40;luz 12 150 120 90 46 110 22"),
            Map.entry("ilha_do_redemoinho_de_areia", "longe 18 200 150 200 0 40 0;borda 12 110 72 100 0 10 0;sala 7 24 -34 34 0 -40 0"),
            Map.entry("ilha_dos_redemoinhos", "longe 20 230 170 230 0 50 0;funil 12 62 84 62 0 34 0;fundo 8 14 46 14 0 14 0"),
            Map.entry("cactos_finados", "mar 20 0 74 380 0 100 0;vila 12 60 g26 90 0 g4 0;alto 22 260 220 260 0 80 0"),
            Map.entry("ilha_elefante", "longe 22 230 170 270 0 120 20;lado 22 0 130 420 0 110 0;perto 14 120 g40 130 0 120 0"),
            Map.entry("ilha_da_mao", "alto 28 20 440 20 0 63 0;longe 20 300 190 300 0 80 0"),
            Map.entry("ilha_da_arvore_da_vida", "longe 26 0 190 390 0 170 0;chao 12 90 g8 110 0 g20 0"),
            Map.entry("ilha_da_arvore_gigante", "longe 20 230 200 230 0 190 0;chao 14 120 g10 130 0 140 0"),
            Map.entry("massive_garden", "longe 18 220 170 220 0 100 0;chao 12 30 g4 60 0 g26 0"),
            Map.entry("ilha_de_cabeca_para_baixo", "longe 20 220 130 220 0 150 0;baixo 18 170 72 170 0 150 0"),
            Map.entry("far_islands", "mar 20 -700 130 260 -400 150 80;dentro 12 -300 140 40 -200 130 0;arena 14 440 325 70 400 296 0"),
            Map.entry("jaya", "alto 28 20 440 20 0 63 0;rocha 16 190 150 190 0 90 0"),
            Map.entry("cidade_de_ouro", "alto 20 300 230 300 0 90 0;centro 14 90 g36 120 0 g30 0;muralha 14 60 g20 420 0 90 300"),
            Map.entry("ilha_da_fonte", "longe 14 120 140 130 0 85 0;perto 10 50 g10 60 0 g20 0"),
            Map.entry("ilha_do_parque", "alto 20 190 180 190 0 80 0;centro 14 40 g30 150 0 g14 0"),
            Map.entry("ilha_pirata", "alto 17 0 150 590 0 70 340;centro 12 60 g18 420 0 g5 330"),
            Map.entry("montanhas_de_gelo", "longe 18 230 g90 230 0 170 0"),
            Map.entry("little_garden", "longe 17 -110 g80 -70 -335 150 -295;chao 12 40 g40 60 -60 g10 -60"),
            Map.entry("cemiterio_das_baleias", "alto 20 200 150 200 0 70 0;perto 12 60 g22 80 0 g6 0"),
            Map.entry("ilha_dos_fosseis_subaquaticos", "mar 14 120 110 130 0 60 0;fundo 10 60 46 70 0 38 0"),
            Map.entry("fortaleza_subaquatica", "mar 13 236 96 91 186 55 11;fundo 9 220 48 56 186 42 11"),
            Map.entry("ilha_dos_olhos", "alto 14 120 g95 120 0 g110 0;chao 12 40 g34 90 0 g90 0"),
            Map.entry("ilha_da_aurora_morta", "ceu 20 90 g6 260 0 190 0"),
            Map.entry("deserto_infinito", "chao 12 0 g4 40 0 g6 0"), Map.entry("ilha_da_nevoa", "chao 12 0 g4 40 0 g6 0"),
            Map.entry("ilha_das_miragens", "chao 9 0 g6 40 0 g2 0;outro 10 -90 g9 -60 -50 g2 -20"),
            Map.entry("ilha_do_tornado", "longe 15 200 g75 170 270 g45 0;perto 10 250 g34 90 280 g40 0"),
            Map.entry("ilha_dos_palhacos", "vista 13 -540 126 -270 -410 110 -270;perto 9 -490 104 -250 -430 108 -270"));
    private static final String DEFAULT = "longe 13 115 g55 115 0 g8 0;chao 10 24 g5 60 0 g10 0";

    static List<View> views(ServerLevel level, NaturalChunkGenerator gen, String id, NaturalIslands.Island island) {
        var out = new ArrayList<View>();
        var random = level.getChunkSource().randomState();
        if (id.equals("inicio_do_arco_iris")) {
            var roads = SmpRainbow.roads(gen.naturalBiomes());
            for (int i = 0; i < Math.min(2, roads.size()); i++) {
                var r = roads.get(i);
                var a = r.at(.04, 60); var b = r.at(.1, 0); var c = r.at(.5, 34); var d = r.at(.5 + 70 / r.length(), 0);
                out.add(new View("estrada" + i + "-rk22", new double[]{a[0], a[1] + 50, a[2], b[0], b[1], b[2]}));
                out.add(new View("meio" + i + "-rk14", new double[]{c[0], c[1] + 16, c[2], d[0], d[1], d[2]}));
            }
            return out;
        }
        if (id.equals("ilha_de_poseidon")) {
            int x = island.x(), z = island.z();
            while (island.interior(x, z) > -34) z++;
            z += 26;
            out.add(new View("tridente-rk18", new double[]{x + 150, 170, z - 190, x, 165, z}));
            out.add(new View("avenida-rk14", new double[]{x + .5, 84, z - 150, x + .5, 135, z}));
            return out;
        }
        if (id.equals("ilha_rosquinha")) {
            for (double[] v : new double[][]{{90, 210, 90, 0, 140, 0}, {4, 158, 46, 0, 146, 0}}) out.add(new View((v[0] > 50 ? "ponte" : "perto") + "-rk16", new double[]{island.x() + v[0], v[1], island.z() + v[2], island.x(), v[4], island.z()}));
            return out;
        }
        for (String line : VIEWS.getOrDefault(id, DEFAULT).split(";")) {
            var f = line.split(" ");
            var v = new double[6];
            for (int i = 0; i < 6; i++) {
                String q = f[i + 2];
                if (i % 3 != 1) v[i] = Double.parseDouble(q) + (i % 3 == 0 ? island.x() : island.z()) + .5;
            }
            for (int i = 1; i < 6; i += 3) {
                String q = f[i + 2];
                v[i] = q.startsWith("g") ? Math.max(63, gen.getBaseHeight(Mth.floor(v[i - 1]), Mth.floor(v[i + 1]), Heightmap.Types.WORLD_SURFACE_WG, level, random)) + Double.parseDouble(q.substring(1)) : Double.parseDouble(q);
            }
            out.add(new View(f[0] + "-rk" + f[1], v));
        }
        if (id.equals("ilha_dos_redemoinhos")) {
            int x = SmpAbyss.X, z = SmpAbyss.Z;
            out.add(new View("reino-rk12", new double[]{x + 60, 22, z + 150, x, -14, z}));
            out.add(new View("bolhas-rk10", new double[]{SmpAbyss.exit(1).getX() + 24, 0, SmpAbyss.exit(1).getZ() + 26, SmpAbyss.exit(1).getX(), -6, SmpAbyss.exit(1).getZ()}));
            out.add(new View("chegada-rk12", new double[]{x + .5, 9, z + 250, x, -10, z}));
        }
        if (id.equals("ilha_do_parque")) {
            var d = SmpDriftIsland.get(level).where();
            LogUtils.getLogger().warn("SMP remake QA ilha movel {}", d);
            double x = d.getX(), z = d.getZ();
            out.add(new View("movelcostas-rk16", new double[]{x + 130, 90, z + 130, x + 260, 80, z + 260}));
            out.add(new View("movel-rk14", new double[]{x + 70, 104, z + 76, x, 74, z}));
            out.add(new View("movelabordo-rk14", new double[]{x + 26, 92, z + 32, x + 5, 72, z}));
            out.add(new View("movelsai-rk16", new double[]{x + 130, 90, z + 130, x + 260, 80, z + 260}));
            out.add(new View("movelsumiu-rk14", new double[]{x + 70, 104, z + 76, x, 66, z}));
        }
        return out;
    }
}
