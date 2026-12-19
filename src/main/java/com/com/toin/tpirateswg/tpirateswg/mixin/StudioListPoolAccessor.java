package com.com.toin.tpirateswg.tpirateswg.mixin;

import java.util.List;
import net.minecraft.world.level.levelgen.structure.pools.ListPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ListPoolElement.class)
public interface StudioListPoolAccessor {
    @Accessor("elements")
    List<StructurePoolElement> piratesStudioElements();
}
