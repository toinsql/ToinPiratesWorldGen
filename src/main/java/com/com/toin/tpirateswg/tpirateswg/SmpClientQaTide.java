package com.com.toin.tpirateswg.tpirateswg;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;

/** Disposable client only. Set up each side independently, then walk out with normal input. */
final class SmpClientQaTide {
    private static CompletableFuture<BlockPos> pending;
    private static int phase, ticks, delay;

    static boolean tick(Minecraft client, IntegratedServer server) {
        if (++ticks>600) throw new IllegalStateException("Tide timeout phase "+phase);
        if (pending!=null) {
            if (!pending.isDone()) return false;
            var door=pending.join();
            if (phase==3) {
                client.options.keyUp.setDown(true);
                if(client.player.getZ()>door.getZ()-.6)return false;
                client.options.keyUp.setDown(false);
            }
            if (phase==4)return true;
            pending=null;
            phase++;
            delay=35;
        }
        if(delay-->0)return false;
        var id=client.player.getUUID();
        int step=phase;
        pending=server.submit(()->{
            var level=server.overworld();
            var source=((NaturalChunkGenerator)level.getChunkSource().getGenerator()).naturalBiomes();
            var site=source.chart().sites().filter(s->s.definition().id().equals("ilha_das_mares")).findFirst().orElseThrow();
            var door=SmpTrials.tideDoor(site.island());
            var player=server.getPlayerList().getPlayer(id);
            if(step==0) {
                level.setWeatherParameters(6000,0,false,false);
                level.setDayTime(1000);
                player.teleportTo(level,door.getX()+.5,door.getY()+.05,door.getZ()-1.5f,0,0);
                player.setGameMode(GameType.SURVIVAL);
                return door;
            }
            for(var pos:java.util.List.of(door,door.above())) {
                var state=level.getBlockState(pos);
                if(!state.is(Blocks.IRON_DOOR) || state.getValue(DoorBlock.OPEN)!=(step==1 || step==3))
                    throw new IllegalStateException("Tide phase "+step+" "+pos+" "+state);
            }
            if(step==1)level.setDayTime(7000);
            if(step==2)player.teleportTo(level,door.getX()+.5,door.getY()+.05,door.getZ()+2.5f,180,0);
            if(step==4) {
                if(!player.isAlive() || !player.gameMode.isSurvival() || player.getZ()>=door.getZ()
                        || SmpTrials.lowTide(level.getDayTime(),level.isThundering()))
                    throw new IllegalStateException("Failed tide exit "+player.position());
                System.out.println("SMP tide exit passed "+door+" "+player.position());
            }
            return door;
        });
        return false;
    }
}
