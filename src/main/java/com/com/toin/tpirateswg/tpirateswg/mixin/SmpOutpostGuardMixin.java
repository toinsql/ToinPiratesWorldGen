package com.com.toin.tpirateswg.tpirateswg.mixin;

import com.com.toin.tpirateswg.tpirateswg.SmpOutpostGuard;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProtoChunk.class)
public abstract class SmpOutpostGuardMixin implements SmpOutpostGuard.Access {
    @Unique private volatile Map<Long,BlockState> tpirateswg$outpostCells;

    @Override
    public synchronized void tpirateswg$protectOutpost(Map<Long,BlockState> cells) {
        tpirateswg$extendOutpost(cells);
    }

    @Override
    public synchronized void tpirateswg$extendOutpost(Map<Long,BlockState> cells) {
        var previous=tpirateswg$outpostCells;
        if(previous==null)tpirateswg$outpostCells=cells;
        else {
            var merged=new java.util.HashMap<>(previous);
            cells.forEach(merged::putIfAbsent);
            tpirateswg$outpostCells=Map.copyOf(merged);
        }
    }

    @Inject(method="setBlockState",at=@At("HEAD"),cancellable=true)
    private void tpirateswg$keepOutpostCells(BlockPos pos,BlockState replacement,boolean moved,
                                             CallbackInfoReturnable<BlockState> result) {
        var cells=tpirateswg$outpostCells;
        if(cells==null)return;
        var current=cells.get(pos.asLong());
        if(current!=null && !current.equals(replacement) && !(current.isAir() && replacement.isAir()))
            result.setReturnValue(null);
    }
}
