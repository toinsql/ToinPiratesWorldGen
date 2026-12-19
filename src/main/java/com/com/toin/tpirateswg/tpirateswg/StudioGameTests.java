package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.FeatureSorter;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(tpirateswg.MODID)
@PrefixGameTestTemplate(false)
public final class StudioGameTests {
    @GameTest(template = "natural_world_test")
    public static void studioUsesNativeTreeAndVillageTemplates(GameTestHelper test) {
        var tree = StudioTreePreview.tree(test.getLevel(), ResourceLocation.parse("minecraft:oak"));
        test.assertTrue(tree.getAsJsonArray("blocks").size() > 30 && tree.getAsJsonArray("palette").toString().contains("oak_log"),
                "Vanilla tree placement did not produce oak blocks");
        var village = StudioStructurePreview.assemble(test.getLevel(), ResourceLocation.parse("minecraft:village_plains"));
        test.assertTrue(village.getAsJsonArray("blocks").size() > 300 && village.getAsJsonArray("palette").toString().contains("facing="),
                "The village preview lost template geometry or block state properties");
        test.assertTrue(village.get("unsupported_pieces").getAsInt() == 0,
                "The vanilla village preview omitted " + village.get("unsupported_pieces") + " jigsaw pieces");
        test.succeed();
    }

    @GameTest(template = "natural_world_test")
    public static void regionsModelsCanDecoratePirateIslands(GameTestHelper test) {
        var registries = test.getLevel().registryAccess();
        var preset = registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(ResourceKey.create(
                Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "natural_islands")));
        var generator = (NaturalChunkGenerator) preset.value().createWorldDimensions().overworld();
        generator.validate();
        var base = generator.getBiomeSource().possibleBiomes();
        var selected = new ArrayList<>(base);
        for (var id : BiomeConfigDocuments.regionsUnexplored().keySet()) {
            selected.add(registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(ResourceKey.create(Registries.BIOME, id)));
        }
        var fixed = NaturalChunkGenerator.decorationSettings(selected);
        FeatureSorter.buildFeaturesPerStep(selected, biome -> fixed.getOrDefault(biome,
                biome.value().getGenerationSettings()).features(), true);
        if (net.neoforged.fml.ModList.get().isLoaded(BiomeConfigDocuments.BIOMES_WEVE_GONE)) {
            var source = generator.naturalBiomes();
            source.initialize(7);
            test.assertTrue(source.surfaceBiomeIds().stream().filter(
                    id -> id.getNamespace().equals(BiomeConfigDocuments.BIOMES_WEVE_GONE)).count() == 52,
                    "The surface catalog must count the 52 enabled BWG island biomes");
            boolean preferred = false;
            for (int i = -20; i <= 20; i += 2) {
                var cell = source.layout().cell(i, 0);
                if (!cell.occupied()) continue;
                var biome = source.islandBiome(cell).unwrapKey().orElseThrow().location();
                if (biome.getNamespace().equals(BiomeConfigDocuments.BIOMES_WEVE_GONE)) preferred = true;
            }
            test.assertTrue(preferred, "BWG must participate in surface placement");
        }
        test.succeed();
    }

    @GameTest(template = "natural_world_test")
    public static void assignedCavesRespectCoastAndDepth(GameTestHelper test) {
        var biomes = test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var ocean = biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.OCEAN);
        var surface = biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.FOREST);
        var id = ResourceLocation.parse("alexscaves:magnetic_caves");
        var cave = biomes.getHolder(ResourceKey.create(Registries.BIOME, id));
        if (cave.isEmpty()) {
            test.succeed();
            return;
        }
        var edits = TerrainEdits.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, JsonParser.parseString("""
                {"islands":[{"cell_x":0,"cell_z":0,"layer":{"caves":{
                  "biome":"alexscaves:magnetic_caves","min_y":-52,"max_y":4,"shore_buffer":48
                }}}]}
                """)).getOrThrow();
        var source = new NaturalBiomeSource(java.util.Collections.nCopies(5, ocean),
                java.util.Collections.nCopies(5, java.util.List.of(surface)), java.util.List.of(), edits,
                java.util.List.of(cave.get()), true, true);
        source.initialize(7);
        var island = source.layout().cell(0, 0);
        int x = island.x() >> 2;
        int z = island.z() >> 2;
        test.assertTrue(source.getNoiseBiome(x, -8, z, null).equals(cave.get()), "Configured cave missing");
        test.assertTrue(source.getNoiseBiome(x, 4, z, null).equals(surface), "Cave reached above its depth layer");
        test.assertTrue(!source.getNoiseBiome((island.x() + 600) >> 2, -8, z, null).equals(cave.get()), "Cave escaped the island");
        test.assertTrue(source.surfaceBiomeIds().contains(surface.unwrapKey().orElseThrow().location())
                && !source.surfaceBiomeIds().contains(id) && source.caveBiomeIds().contains(id),
                "Cave assignment was misclassified as a surface island");
        test.succeed();
    }

    @GameTest(template = "natural_world_test")
    public static void portableBiomeBooks(GameTestHelper test) throws Exception {
        var level = test.getLevel();
        var first = new ServerPlayer(level.getServer(), level,
                new GameProfile(UUID.randomUUID(), "StudioTestA"), ClientInformation.createDefault());
        var second = new ServerPlayer(level.getServer(), level,
                new GameProfile(UUID.randomUUID(), "StudioTestB"), ClientInformation.createDefault());
        var regions = BiomeConfigDocuments.regionsUnexplored();
        var biome = regions.values().stream().findFirst().orElseGet(() -> BiomeConfigDocuments.read(null)
                .get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "forestnew")));
        test.assertTrue(biome != null, "No packaged model was found");
        var firstDefinition = biome.deepCopy();
        var secondDefinition = biome.deepCopy();
        firstDefinition.addProperty("temperature", 0.6);
        secondDefinition.addProperty("temperature", 1.1);
        firstDefinition.add("pirate_studio_terrain", JsonParser.parseString(
                "{\"style\":{\"relief\":1.5,\"roughness\":1.1,\"elevation\":12}}"));
        String id = StudioBiomeStore.PROJECT_NAMESPACE + ":qa_shared_name";
        String firstCode = new StudioBiomeStore.Draft(id, firstDefinition).encode();
        String secondCode = new StudioBiomeStore.Draft(id, secondDefinition).encode();
        try {
            var a = StudioTransfers.handle(first, new StudioTransfers.Request(1, StudioTransfers.BOOK, firstCode));
            var b = StudioTransfers.handle(second, new StudioTransfers.Request(2, StudioTransfers.BOOK, secondCode));
            test.assertTrue(a.ok() && b.ok(), a.message() + " / " + b.message());
            test.assertTrue(!StudioTransfers.handle(second,
                    new StudioTransfers.Request(3, StudioTransfers.PUBLISH, firstCode)).ok(),
                    "A regular player was able to publish on the dedicated server");
            var cachedA = StudioBiomeStore.Draft.from(JsonParser.parseString(
                    Files.readString(StudioTransfers.draftPath(first, id))).getAsJsonObject());
            var cachedB = StudioBiomeStore.Draft.from(JsonParser.parseString(
                    Files.readString(StudioTransfers.draftPath(second, id))).getAsJsonObject());
            test.assertTrue(cachedA.biome().equals(firstDefinition) && cachedB.biome().equals(secondDefinition),
                    "Players overwrote each other's drafts");
            first.getInventory().clearContent();
            StudioTransfers.recover(first, id);
            var book = first.getInventory().getItem(0);
            test.assertTrue(book.is(Items.WRITTEN_BOOK), "A cached draft could not be recovered as a written book");
            var contents = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
            var copy = contents.pages().getFirst().raw().getSiblings().getFirst().getStyle().getClickEvent();
            var copied = StudioBiomeStore.decode(copy.getValue());
            test.assertTrue(id.equals(copied.id()) && firstDefinition.equals(copied.biome()),
                    "The book lost data from the original biome definition");
            test.succeed();
        } finally {
            Files.deleteIfExists(StudioTransfers.draftPath(first, id));
            Files.deleteIfExists(StudioTransfers.draftPath(second, id));
        }
    }
}
