package com.com.toin.tpirateswg.tpirateswg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TemplateStructurePiece.class)
public interface StudioTemplatePieceAccessor {
    @Accessor("template") StructureTemplate piratesStudioTemplate();
    @Accessor("templatePosition") BlockPos piratesStudioPosition();
}
