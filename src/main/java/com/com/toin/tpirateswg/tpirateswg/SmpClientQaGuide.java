package com.com.toin.tpirateswg.tpirateswg;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class SmpClientQaGuide {
    private static void checkLayout(Minecraft mc, SmpAtlas.Chart chart) {
        var log = new SmpCartography();
        var empty = new SmpCartography();
        var reader = mc.player.getUUID();
        var sites = chart.sites().toList();
        for (var site : sites) log.recordVisit(reader, chart, site.island());
        int count = 0, max = 0;
        for (var site : sites) {
            var pages = (site.definition().hub() ? log : empty).pages(reader, chart, site.island());
            // Only the kingdom has a directory. Check the common journal once.
            for (var page : pages) {
                int lines = mc.font.split(page,114).size();
                if (lines>14) throw new IllegalStateException("Book overflow "+lines+" "+page.getString());
                count++;
                max=Math.max(max,lines);
            }
        }
        System.out.println("SMP chart layout checked "+count+" pages, max lines "+max);
    }

    private static CompletableFuture<SmpAtlas.Chart> atlas;
    private static CompletableFuture<BlockPos> target;
    private static int ticks, stable, page;
    private static boolean saving, used, done;

    static void tick(Minecraft mc, IntegratedServer server) {
        if (saving || done) return;
        try {
            if (++ticks>1200) throw new IllegalStateException("Chart timeout at "+mc.player.position()+" "+mc.screen);
            if (target==null) {
                var id=mc.player.getUUID();
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.options.hideGui=false;
                atlas=server.submit(()->((NaturalChunkGenerator)server.overworld().getChunkSource()
                        .getGenerator()).naturalBiomes().chart());
                System.out.println("SMP client completed local return");
                target=server.submit(()->{
                    var level=server.overworld();
                    var source=((NaturalChunkGenerator)level.getChunkSource().getGenerator()).naturalBiomes();
                    var town=source.chart().town();
                    System.out.println("SMP guide coastline "+town.landWidth+" x "+town.landLength);
                    var landing=town.sites().stream().filter(s->s.name().equals("center")).findFirst().orElseThrow().building();
                    var table=new BlockPos(landing.x+13,landing.y+1,landing.z+11);
                    server.getPlayerList().getPlayer(id).teleportTo(level,table.getX()+.5,table.getY()+1.1,table.getZ()+2.5,180,40);
                    return table;
                });
                return;
            }
            if (!target.isDone()) return;
            var table=target.join();
            if (!used) {
                if (!mc.player.onGround() || !mc.player.blockPosition().closerThan(table,4)
                        || !mc.level.getBlockState(table).is(Blocks.CARTOGRAPHY_TABLE)) return;
                mc.player.getInventory().selected=7;
                mc.options.keyShift.setDown(true);
                var hit=Vec3.atBottomCenterOf(table.above());
                mc.player.lookAt(Anchor.EYES,hit);
                if (++stable<60) return;
                mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(hit,Direction.UP,table,false));
                System.out.println("SMP guide used table "+table);
                used=true;
                stable=0;
                return;
            }
            mc.options.keyShift.setDown(false);
            if (!(mc.screen instanceof BookViewScreen book)) return;
            if (page==3) {
                if (book.setPage(3)) throw new IllegalStateException("Unexpected additional visits");
                checkLayout(mc,atlas.join());
                System.out.println("SMP guide completed");
                done=true;
                mc.stop();
                return;
            }
            if (stable++==0 && page>0 && !book.setPage(page)) throw new IllegalStateException("Missing page "+page);
            if (stable<10) return;
            saving=true;
            Screenshot.grab(mc.gameDirectory,"guia-"+page+".png",mc.getMainRenderTarget(),
                    result->mc.execute(()->{page++;stable=0;saving=false;}));
        } catch (RuntimeException error) {
            tpirateswg.LOGGER.error("SMP chart failed",error);
            mc.options.keyShift.setDown(false);
            done=true;
            mc.stop();
        }
    }
}
