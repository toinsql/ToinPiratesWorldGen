package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Walk from the equipment stall, then reload only the new world owned by this QA session. */
final class SmpClientQaLap {
    private static final List<Vec3> path=new ArrayList<>();
    private static int next, ticks, stopped;
    private static long best;
    private static UUID buyer;
    private static CompletableFuture<Long> check;
    private static boolean reopening, saving;
    private static int standStep;
    private static boolean restored, photographed;

    private static boolean visitStand(Minecraft mc, IntegratedServer server, BlockPos stall) {
        var player=mc.player;
        var center=stall.offset(0,-1,-94);
        // Approach the foot squarely, clear the stone lip and turn onto the front row.
        int[][] route={{-19,0},{-21,0},{-28,0},{-28,4}};
        if(standStep<route.length) {
            var goal=Vec3.atBottomCenterOf(center.offset(route[standStep][0],0,route[standStep][1]));
            var delta=goal.subtract(player.position());
            boolean arrived=delta.horizontalDistance()<.28;
            player.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
            player.setXRot(6);
            mc.options.keyUp.setDown(!arrived);
            mc.options.keySprint.setDown(false);
            mc.options.keyJump.setDown(standStep==2 && player.getX()<center.getX()-24.2
                    && player.getX()>center.getX()-25.9 && player.onGround());
            if(arrived && player.onGround()) {
                System.out.println("SMP stand approach "+standStep+" at "+player.position());
                standStep++;
            }
            return false;
        }
        player.setYRot(-90);
        player.setXRot(12);
        if(check==null) {
            check=server.submit(()->{
                var p=server.getPlayerList().getPlayer(buyer);
                if(p==null || p.gameMode.getGameModeForPlayer()!=GameType.SURVIVAL
                        || !p.onGround() || !p.level().getBlockState(p.blockPosition().below()).is(net.minecraft.world.level.block.Blocks.BIRCH_PLANKS))
                    throw new IllegalStateException("Runner did not reach a birch seat");
                return (long)p.getBlockY();
            });
            return false;
        }
        if(!check.isDone() || ++stopped<20)return false;
        if(!photographed) {
            System.out.println("SMP stand survival reached birch Y="+check.join());
            photographed=saving=true;
            Screenshot.grab(mc.gameDirectory,"coliseu-assento.png",mc.getMainRenderTarget(),
                    ignored->mc.execute(()->saving=false));
            return false;
        }
        return !saving;
    }

    private static void prepare(BlockPos stall) {
        var center=stall.offset(0,-1,-94);
        // The two bends through the south gallery are checked separately against saved blocks.
        for(int[] point:new int[][]{{0,99},{4,99},{4,60},{2,60},{2,56},{0,56},{0,35}})
            path.add(Vec3.atBottomCenterOf(center.offset(point[0],0,point[1])));
        var gates=SmpTrials.course("arena").gates();
        for(int n=0;n<=gates.size();n++) {
            var gate=gates.get(n%gates.size());
            path.add(Vec3.atBottomCenterOf(center.offset(gate.x(),gate.h(),gate.z())));
        }
    }

    static boolean tick(Minecraft mc, IntegratedServer server, String world, BlockPos stall) {
        var player=mc.player;
        if(path.isEmpty()) {
            prepare(stall);
            buyer=player.getUUID();
            System.out.println("SMP arena walking from "+player.position());
        }
        if(++ticks>2600 || !player.isAlive() || !buyer.equals(player.getUUID()))
            throw new IllegalStateException("Arena step "+next+" at "+player.position());
        if(mc.screen!=null)return false;
        if(restored)return visitStand(mc,server,stall);
        if(next<path.size()) {
            var delta=path.get(next).subtract(player.position());
            if(delta.horizontalDistance()<.36) {
                System.out.println("SMP arena waypoint "+next+" at "+player.position());
                next++;
                mc.options.keyUp.setDown(false);
                mc.options.keySprint.setDown(false);
                return false;
            }
            player.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
            player.setXRot(4);
            mc.options.keyUp.setDown(true);
            mc.options.keySprint.setDown(next>=8);
            return false;
        }
        if(++stopped<40 || saving)return false;
        if(check==null) {
            check=server.submit(()->{
                var p=server.getPlayerList().getPlayer(buyer);
                if(p==null || p.gameMode.getGameModeForPlayer()!=GameType.SURVIVAL
                        || p.position().distanceToSqr(path.getLast())>4 || SmpTrials.running(p))
                    throw new IllegalStateException("Unexpected runner state at finish, reopening="+reopening);
                return SmpTrials.recordLap(p.getPersistentData(),0);
            });
            return false;
        }
        if(!check.isDone())return false;
        long time=check.join();
        if(time<=0)throw new IllegalStateException("No timed lap");
        if(reopening) {
            if(time!=best)throw new IllegalStateException("Lost lap "+best+" -> "+time);
            System.out.println("SMP arena rejoined with idle finish ticks="+time);
            restored=true;
            check=null;
            stopped=0;
            return false;
        }
        if(best==0) {
            best=time;
            System.out.println("SMP arena survival lap ticks="+best);
            saving=true;
            Screenshot.grab(mc.gameDirectory,"coliseu-volta.png",mc.getMainRenderTarget(),
                    ignored->mc.execute(()->saving=false));
            return false;
        }
        reopening=true;
        stopped=0;
        check=null;
        mc.level.disconnect();
        mc.disconnect();
        mc.setScreen(new TitleScreen());
        mc.createWorldOpenFlows().openWorld(world,()->{
            System.err.println("SMP arena reload failed");
            mc.stop();
        });
        return false;
    }
}
