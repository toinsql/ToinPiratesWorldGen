package com.com.toin.tpirateswg.tpirateswg.mixin;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Alex's Caves: quem veste ferro procurava ima em 2.662 blocos por tique. A lista de tipos de cada secao ja diz se ha algum
 * ima ali: sem nenhum, a resposta e a mesma (nada) sem olhar bloco por bloco.
 */
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.util.MagnetUtil", remap = false)
public class MagnetScanMixin {
    @Unique private static Set<Block> tpirateswg$magnets;

    @Unique private static Set<Block> tpirateswg$list() {
        return BuiltInRegistries.BLOCK.stream().filter(b -> {
            var k = BuiltInRegistries.BLOCK.getKey(b);
            return k.getNamespace().equals("alexscaves") && k.getPath().contains("neodymium")
                    || b.getStateDefinition().getPossibleStates().stream().anyMatch(s -> PoiTypes.forState(s).flatMap(h -> h.unwrapKey()).filter(p -> p.location().getNamespace().equals("alexscaves")).isPresent());
        }).collect(Collectors.toCollection(it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet::new));
    }

    @Inject(method = {"getNearbyAttractingMagnets", "getNearbyRepellingMagnets"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void tpirateswg$anyHere(BlockPos at, ServerLevel level, int range, CallbackInfoReturnable<Stream<BlockPos>> cir) {
        if (tpirateswg$magnets == null) tpirateswg$magnets = tpirateswg$list();
        int y0 = Math.max(level.getMinSection(), SectionPos.blockToSectionCoord(at.getY() - range)), y1 = Math.min(level.getMaxSection() - 1, SectionPos.blockToSectionCoord(at.getY() + range));
        for (int x = at.getX() - range >> 4; x <= at.getX() + range >> 4; x++) for (int z = at.getZ() - range >> 4; z <= at.getZ() + range >> 4; z++) {
            var chunk = level.getChunkSource().getChunkNow(x, z);
            if (chunk == null) return;
            for (int y = y0; y <= y1; y++) {
                var s = chunk.getSection(level.getSectionIndexFromSectionY(y));
                if (!s.hasOnlyAir() && s.maybeHas(b -> tpirateswg$magnets.contains(b.getBlock()))) return;
            }
        }
        cir.setReturnValue(Stream.empty());
    }
}
