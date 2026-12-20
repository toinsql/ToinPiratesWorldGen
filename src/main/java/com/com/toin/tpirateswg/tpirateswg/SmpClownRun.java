package com.com.toin.tpirateswg.tpirateswg;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

/** The public route starts at the waterfront mouth and ends through the opposite face. */
final class SmpClownRun {
    private record Attempt(BlockPos start,long time,int next) {}
    private static final Map<ServerPlayer,Attempt> RUNS=new WeakHashMap<>();
    private static final String BEST="tpirateswg.clownBestTicks";

    private static SmpClownPlacement.Plan venue(ServerLevel level,NaturalChunkGenerator gen,NaturalIslands.Island island) {
        return gen.clownPlacement.plan(gen,island,level,level.getChunkSource().randomState()).orElse(null);
    }

    static BlockPos counter(ServerLevel level,NaturalChunkGenerator gen,NaturalIslands.Island island) {
        var plan=venue(level,gen,island);
        return plan==null?null:plan.anchor(SmpClownModel.get().counter());
    }

    static void visit(ServerPlayer player,NaturalChunkGenerator gen,NaturalIslands.Island island) {
        if(player.isSpectator() || player.isCreative() || player.getAbilities().flying || player.isPassenger()) {
            RUNS.remove(player);
            return;
        }
        var level=player.serverLevel();
        var plan=venue(level,gen,island);
        if(plan==null)return;
        var gates=SmpClownModel.get().gates();
        var first=plan.anchor(gates.getFirst());
        if(!first.closerToCenterThan(player.position(),92)) {
            RUNS.remove(player);
            return;
        }
        var attempt=RUNS.get(player);
        long now=level.getGameTime();
        if(attempt!=null && (!attempt.start.equals(first) || now-attempt.time>3600)) {
            RUNS.remove(player);
            attempt=null;
        }
        int index=attempt==null?0:attempt.next;
        var gate=plan.anchor(gates.get(index));
        if(!level.hasChunkAt(gate) || !level.getBlockState(gate).is(Blocks.YELLOW_TERRACOTTA))return;
        if(player.tickCount%10==0 && gate.closerToCenterThan(player.position(),48))
            level.sendParticles(player,ParticleTypes.WAX_ON,false,
                    gate.getX()+.5,gate.getY()+1.2,gate.getZ()+.5,7,.38,.25,.38,.07);
        if(!player.onGround() || !gate.equals(player.getOnPos()))return;
        if(attempt==null) {
            RUNS.put(player,new Attempt(first,now,1));
            player.displayClientMessage(Component.translatable("trial.tpirateswg.clown"),true);
        } else if(index==gates.size()-1) {
            RUNS.remove(player);
            long ticks=now-attempt.time;
            var data=player.getPersistentData();
            long best=data.getLong(BEST);
            if(ticks>0 && (best<=0 || ticks<best))data.putLong(BEST,ticks);
            player.displayClientMessage(Component.translatable("trial.tpirateswg.finish",ticks/20.0),false);
            var cache=plan.anchor(SmpClownModel.get().cache());
            if(level.hasChunkAt(cache) && level.getBlockState(cache).is(Blocks.CHEST))
                level.sendParticles(player,ParticleTypes.END_ROD,false,cache.getX()+.5,cache.getY()+1.2,
                        cache.getZ()+.5,22,.5,.3,.5,.1);
        } else {
            RUNS.put(player,new Attempt(first,attempt.time,index+1));
            player.displayClientMessage(Component.translatable("trial.tpirateswg.gate",index+1,gates.size()),true);
        }
    }
}
