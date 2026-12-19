package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.mixin.StudioPoolElementAccessor;
import com.com.toin.tpirateswg.tpirateswg.mixin.StudioListPoolAccessor;
import com.com.toin.tpirateswg.tpirateswg.mixin.StudioTemplatePieceAccessor;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.FeaturePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.ListPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

final class StudioStructurePreview {
    private StudioStructurePreview() {}

    static JsonObject assemble(ServerLevel level, ResourceLocation id) {
        var registries = level.registryAccess();
        var structure = registries.registryOrThrow(Registries.STRUCTURE).getOptional(id).orElseThrow();
        var chunks = level.getChunkSource();
        var biome = structure.biomes().stream().findFirst().orElseThrow();
        var generator = new MockChunkGenerator(chunks.getGenerator(), biome, level.getSeaLevel() + 20);
        var templates = level.getServer().getStructureManager();
        var start = structure.generate(registries, generator, generator.getBiomeSource(), chunks.randomState(),
                templates, 17L, new ChunkPos(0, 0), 0, level, ignored -> true);
        if (!start.isValid()) throw new IllegalArgumentException("A estrutura não forneceu peças para esta amostra.");
        var blocks = new LinkedHashMap<BlockPos, BlockState>();
        int unsupported = 0;
        for (var piece : start.getPieces()) {
            if (piece instanceof PoolElementStructurePiece pool) {
                unsupported += copyPool(pool.getElement(), pool, level, templates, blocks);
            } else if (piece instanceof TemplateStructurePiece template) {
                var nativePiece = (StudioTemplatePieceAccessor) template;
                copy(nativePiece.piratesStudioTemplate(), nativePiece.piratesStudioPosition(), template.placeSettings(), blocks);
            } else {
                unsupported++;
            }
        }
        if (blocks.isEmpty()) throw new IllegalArgumentException("O gerador não expôs templates para esta estrutura.");
        var result = StudioTreePreview.encode(blocks, 0);
        result.addProperty("name", id.toString());
        result.addProperty("unsupported_pieces", unsupported);
        return result;
    }

    private static int copyPool(StructurePoolElement element, PoolElementStructurePiece piece, ServerLevel level,
                                StructureTemplateManager templates, Map<BlockPos, BlockState> output) {
        if (element instanceof SinglePoolElement single) {
            copy(((StudioPoolElementAccessor) single).piratesStudioTemplate(templates), piece.getPosition(),
                    new StructurePlaceSettings().setRotation(piece.getRotation()), output);
            return 0;
        }
        if (element instanceof ListPoolElement list) {
            return ((StudioListPoolAccessor) list).piratesStudioElements().stream()
                    .mapToInt(child -> copyPool(child, piece, level, templates, output)).sum();
        }
        if (element instanceof EmptyPoolElement) return 0;
        if (element instanceof FeaturePoolElement feature) {
            var blocks = new LinkedHashMap<BlockPos, BlockState>();
            var origin = piece.getPosition();
            var random = net.minecraft.util.RandomSource.create(origin.asLong());
            try {
                var sandbox = StudioTreePreview.sandbox(level, blocks, origin, random);
                feature.place(templates, sandbox, level.structureManager(), level.getChunkSource().getGenerator(),
                        origin, origin, piece.getRotation(), piece.getBoundingBox(), random,
                        net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings.APPLY_WATERLOGGING, false);
                blocks.forEach((pos, state) -> { if (!state.isAir()) output.putIfAbsent(pos, state); });
                return 0;
            } catch (RuntimeException unsupported) {
                return 1;
            }
        }
        return 1;
    }

    private static void copy(StructureTemplate template, BlockPos origin, StructurePlaceSettings settings,
                             Map<BlockPos, BlockState> output) {
        var tag = template.save(new CompoundTag());
        var palette = tag.contains("palette") ? tag.getList("palette", Tag.TAG_COMPOUND)
                : tag.getList("palettes", Tag.TAG_LIST).getList(0);
        var states = palette.stream().map(value -> NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),
                (CompoundTag) value)).toList();
        for (var raw : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag) raw;
            var state = states.get(entry.getInt("state"));
            if (state.is(Blocks.STRUCTURE_VOID) || state.is(Blocks.STRUCTURE_BLOCK)) continue;
            if (state.is(Blocks.JIGSAW)) {
                try {
                    state = net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(
                            BuiltInRegistries.BLOCK.asLookup(), entry.getCompound("nbt").getString("final_state"), false).blockState();
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                    continue;
                }
            }
            var xyz = entry.getList("pos", Tag.TAG_INT);
            var local = new BlockPos(xyz.getInt(0), xyz.getInt(1), xyz.getInt(2));
            var world = StructureTemplate.calculateRelativePosition(settings, local).offset(origin);
            if (state.isAir()) output.remove(world);
            else output.put(world, state.mirror(settings.getMirror()).rotate(settings.getRotation()));
            if (output.size() > 120_000) throw new IllegalArgumentException("A estrutura excedeu 120.000 blocos na prévia.");
        }
    }
}
