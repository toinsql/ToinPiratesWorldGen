package com.com.toin.tpirateswg.tpirateswg;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

final class NaturalBiomeMapReport {
    private static final int START = -1000;
    private static final int STEP = 20;
    private static final int PIXELS = 150;
    private static final int SEA = NaturalIslands.SEA_LEVEL - 1;
    private static final int LEGACY_SEA = 192;
    private static final int OCEAN = 0x193a55;
    private static final int BARRIER = 0x969080;
    private static final Path REPORT = Path.of("reports", "biomas");
    private static final LevelHeightAccessor HEIGHT = LevelHeightAccessor.create(-64, 384);
    private final StringBuilder sections = new StringBuilder();
    private final Map<String, Integer> colors = new LinkedHashMap<>(Map.of(
            "tpirateswg:forestnew", 0x7ab363,
            "tpirateswg:plainsnew", 0xe1c363,
            "tpirateswg:candy_land", 0xd984af,
            "tpirateswg:birchnew", 0xc2c597,
            "tpirateswg:snowytaiganew", 0xd3e9e8,
            "tpirateswg:cat_island", 0xcd9b67,
            "tpirateswg:mar_radioativo", 0x89d385));
    private boolean mismatch;

    void add(long seed, NaturalChunkGenerator generator, RandomState random, HolderLookup.Provider registries,
             int caves, int floodedCaves, int low, int high, GameTestHelper test) throws IOException {
        Files.createDirectories(REPORT);
        long started = System.nanoTime();
        var profile = NaturalNoise.preview(generator.naturalBiomes(), random);
        var source = generator.naturalBiomes();
        var biomeManager = new BiomeManager(
                (x, y, z) -> source.getNoiseBiome(x, y, z, random.sampler()), BiomeManager.obfuscateSeed(seed));
        var image = new BufferedImage(PIXELS, PIXELS, BufferedImage.TYPE_INT_RGB);
        var old = new BufferedImage(PIXELS, PIXELS, BufferedImage.TYPE_INT_RGB);
        var byIsland = new LinkedHashMap<Long, String>();
        int land = 0;
        int invalid = 0;
        for (int row = 0; row < PIXELS; row++) {
            for (int col = 0; col < PIXELS; col++) {
                int x = START + col * STEP;
                int z = START + row * STEP;
                int estimated = profile.applyAsInt(x, z);
                // Native column checks at coastal tiles cover the transition that matters to BiomeManager.
                int y = Math.abs(estimated - SEA) <= 3
                        ? generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, HEIGHT, random) - 1
                        : estimated;
                int original = PiratesChunkGenerator.getIslandHeight(x, z);
                old.setRGB(col, row, original <= LEGACY_SEA ? OCEAN : new Color(65, Math.min(230, 93 + (original - LEGACY_SEA) / 2), 57).getRGB());
                if (y <= SEA) {
                    image.setRGB(col, row, OCEAN);
                    continue;
                }
                if (generator.hasSeaBarriers() && SeaBarriers.contains(z,generator.naturalBiomes().barrier())) {
                    image.setRGB(col, row, BARRIER);
                    continue;
                }
                var p = new BlockPos(x, y, z);
                var expected = source.islandBiome(x, z);
                boolean caveMatches = biomeManager.getBiome(p.atY(-25)).equals(expected);
                var biome = biomeManager.getBiome(p);
                if (!biome.equals(expected) || !caveMatches) {
                    int actual = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, HEIGHT, random) - 1;
                    if (actual <= SEA) {
                        image.setRGB(col, row, OCEAN);
                        continue;
                    }
                    p = p.atY(actual);
                    biome = biomeManager.getBiome(p);
                }
                land++;
                var owner = source.layout().cellAt(x, z);
                long cell = NaturalIslands.key(owner.cellX(), owner.cellZ());
                String id = biome.unwrapKey().orElseThrow().location().toString();
                boolean wrong = !biome.equals(expected) || !caveMatches;
                if (wrong) {
                    if (invalid < 3) com.mojang.logging.LogUtils.getLogger().warn(
                            "Biome map seed {} at {}: expected {}, got {}", seed, p, expected, biome);
                    invalid++;
                } else {
                    byIsland.putIfAbsent(cell, id);
                }
                int color = colors.computeIfAbsent(id,
                        name -> Color.HSBtoRGB((name.hashCode() & 1023) / 1024f, .45f, .79f));
                image.setRGB(col, row, wrong ? 0xff4d4d : color);
            }
        }
        long millis = (System.nanoTime() - started) / 1_000_000;
        int memory = (int) ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576);
        ImageIO.write(image, "png", REPORT.resolve("seed-" + seed + ".png").toFile());
        ImageIO.write(old, "png", REPORT.resolve("legacy-" + seed + ".png").toFile());

        var island = source.layout().cell(0, 0);
        var cross = new BufferedImage(97, 320, BufferedImage.TYPE_INT_RGB);
        int baseY = -64;
        for (int col = 0; col < cross.getWidth(); col++) {
            int x = island.x() + (col - 48) * 4;
            var column = generator.getBaseColumn(x, island.z(), HEIGHT, random);
            for (int row = 0; row < cross.getHeight(); row++) {
                int y = baseY + cross.getHeight() - 1 - row;
                var block = column.getBlock(y);
                int rgb = !block.getFluidState().isEmpty() ? OCEAN : block.isAir() ? 0x1a2024
                        : y < SEA ? 0x98958a : 0xb5ad87;
                cross.setRGB(col, row, rgb);
            }
        }
        ImageIO.write(cross, "png", REPORT.resolve("corte-" + seed + ".png").toFile());
        mismatch |= invalid != 0;
        sections.append("""
                <section><h2>Seed %d</h2>
                <p>%d ilhas amostradas · %d pontos em terra · %d divergências de bioma</p>
                <div class="maps">
                <figure><img src="seed-%d.png" alt="Vista superior do gerador de ilhas naturais"><figcaption>Ilhas naturais · cor por bioma</figcaption></figure>
                <figure><img src="legacy-%d.png" alt="Vista superior do gerador legado"><figcaption>Legado · cor por altitude</figcaption></figure>
                <figure><img src="corte-%d.png" alt="Corte vertical de uma ilha"><figcaption>Corte vertical do gerador novo</figcaption></figure>
                </div>
                <p>Altitude do transecto Y=%d–%d · %d amostras de cavernas secas · %d inundadas</p>
                <p>Amostragem %d ms · heap usado no servidor de testes %d MiB</p>
                </section>
                """.formatted(seed, byIsland.size(), land, invalid, seed, seed, seed, low, high,
                        caves, floodedCaves, millis, memory));
        test.assertTrue(land > 60 && byIsland.size() >= 2, "Biome map did not cover enough land or islands");
    }

    void write(GameTestHelper test) throws IOException {
        var legend = new StringBuilder("<li><i style='background:#193a55'></i>Oceano</li>");
        legend.append("<li><i style='background:#969080'></i>Muralha marítima</li>");
        colors.forEach((id, color) -> legend.append("<li><i style='background:#%06x'></i>%s</li>"
                .formatted(color & 0xffffff, id)));
        legend.append("<li><i style='background:#ff4d4d'></i>Divergência entre a ilha e o bioma amostrado</li>");
        Files.writeString(REPORT.resolve("index.html"), """
                <!doctype html><html lang="pt-BR"><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Mapa de biomas · PiratesWorldGen</title>
                <style>
                body{font:16px/1.5 system-ui;color:#ecf0e7;background:#151c1b;margin:36px auto;padding:0 20px;max-width:1100px}
                h1{margin-bottom:0}p,figcaption{color:#b9c5ba}.maps{display:grid;grid-template-columns:1fr 1fr .7fr;gap:14px;align-items:end}
                figure{margin:0}img{display:block;width:100%%;height:290px;object-fit:contain;object-position:bottom center;background:#111715;image-rendering:pixelated}
                section{background:#202a25;padding:18px 20px;margin:22px 0;border-radius:10px}
                ul{display:flex;list-style:none;padding:0;gap:8px 18px;flex-wrap:wrap} i{display:inline-block;width:13px;height:13px;margin-right:6px}
                @media(max-width:650px){.maps{grid-template-columns:1fr 1fr}img{height:auto}}
                </style><body><h1>Mapa de biomas</h1>
                <p>Norte para cima · X e Z de -1000 a 1980 · passo de 20 blocos. As divergências de bioma são conferidas com as colunas nativas.
                Os biomas são lidos com o deslocamento que o Minecraft usa em jogo, na superfície e no subsolo.</p><ul>%s</ul>%s</body></html>
                """.formatted(legend, sections));
        test.assertTrue(!mismatch, "A biome crossed onto an island. See reports/biomas/index.html");
    }
}
