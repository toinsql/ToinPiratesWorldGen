package com.com.toin.tpirateswg.tpirateswg;

import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpDojoTraining {
    static final String DOJO="ilha_dos_espadachins_dojo";
    static final int MAX_SLOPE=5;

    static boolean fits(SmpRoutes.Site site,SmpRouteHeights terrain) {
        for(var cell:site.model().cells()) {
            if(cell.y()!=-2 || cell.state().isAir())continue;
            var base=site.at(cell);
            int ground=terrain.at(base.getX(),base.getZ());
            if(ground<64 || ground>site.y() || site.y()-ground>MAX_SLOPE)return false;
        }
        return true;
    }

    private static Point rotate(SmpRoutes.Site site,int dx,int dz) {
        return switch(site.turn()) {
            case 1 -> new Point(site.x()-dz,site.z()+dx);
            case 2 -> new Point(site.x()-dx,site.z()-dz);
            case 3 -> new Point(site.x()+dz,site.z()-dx);
            default -> new Point(site.x()+dx,site.z()+dz);
        };
    }

    static List<Point> entries(SmpRoutes.Site site,Set<Point> network) {
        var result=new ArrayList<Point>();
        for(int side:new int[]{0,-1,1}) {
            result.add(rotate(site,-2+side,15));
            result.add(rotate(site,-2+side,-15));
        }
        result.add(rotate(site,18,0));
        result.sort(Comparator.comparingInt(point->SmpPathfinder.distance(point,network)));
        return result;
    }

    static int threshold(SmpRoutes.Site site,Point access) {
        return site.y()-(access.equals(rotate(site,18,0))?2:0);
    }

    static void support(SmpRoutes.Site site,ChunkAccess chunk) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-site.x())>8+site.model().width()/2
                || Math.abs(cp.getMiddleBlockZ()-site.z())>8+site.model().length()/2)return;
        for(var cell:site.model().cells()) {
            if(cell.y()!=-2 || cell.state().isAir())continue;
            var base=site.at(cell);
            if(!cp.equals(new ChunkPos(base)))continue;
            for(int depth=1;depth<=MAX_SLOPE-2;depth++) {
                var foot=base.below(depth);
                var block=chunk.getBlockState(foot);
                if(block.isFaceSturdy(chunk,foot,net.minecraft.core.Direction.UP)) {
                    for(int step=1;step<depth;step++)
                        chunk.setBlockState(base.below(step),Blocks.STONE_BRICKS.defaultBlockState(),false);
                    break;
                }
                if(!block.isAir())break;
            }
        }
    }

    static SmpRoutes.Site bridge(Point shore, int ground, SmpRouteHeights heights, Set<Point> reserved,
                                java.util.function.ToIntFunction<Point> seabed,
                                java.util.function.Predicate<Point> owned) {
        var name="ilha_dos_espadachins_ponte";
        var model=SmpModels.coastal(name,0);
        if(model==null || ground<63 || ground>65)return null;
        int y=Math.min(64,ground);
        int z=shore.z()+1;
        for(int dx=-1;dx<=1;dx++) {
            var launch=new Point(shore.x()+dx,z+model.length());
            if(seabed.applyAsInt(launch)>61)return null;
        }
        for(var cell:model.cells()) {
            if(cell.state().isAir())continue;
            var p=new Point(shore.x()-model.width()/2+cell.x(),z+cell.z());
            if(reserved.contains(p) || !owned.test(p))return null;
            int surface=heights.at(p.x(),p.z());
            if(surface<=63)surface=seabed.applyAsInt(p);
            if(surface>y+cell.y() || surface==y+cell.y() && cell.z()>1)return null;
        }
        return new SmpRoutes.Site(name,shore.x(),y,z+model.length()/2,0,model);
    }

    static void drawBridge(SmpRoutes.Site bridge,ChunkAccess chunk) {
        if(bridge==null)return;
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-bridge.x())>10 || Math.abs(cp.getMiddleBlockZ()-bridge.z())>16)return;
        bridge.draw(chunk);
        for(var cell:bridge.model().cells()) {
            if(cell.y()>1 || !cell.state().is(Blocks.STRIPPED_SPRUCE_LOG))continue;
            var foot=bridge.at(cell);
            if(!cp.equals(new ChunkPos(foot)))continue;
            for(var pos=foot.below();pos.getY()>=44;pos=pos.below()) {
                var block=chunk.getBlockState(pos);
                if(!block.isAir() && !block.is(Blocks.WATER))break;
                chunk.setBlockState(pos,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(),false);
            }
        }
    }

    static SmpPathfinder.Point coastLot(SmpRoutes.Site dojo,int index,boolean range) {
        int side=index%2==0?1:-1;
        int distance=range?32:22+4*(index/2);
        return new SmpPathfinder.Point(dojo.x()+side*distance,dojo.z()+(range?10:8-3*(index/2)));
    }

    static double approachScore(SmpRoutes.Site site,SmpPathfinder.Point entry,
                                SmpRouteHeights heights,int coastZ) {
        int span=Math.max(20,coastZ+12-site.z());
        double obstruction=0;
        for(int step=16;step<span;step+=4) {
            double fraction=(double)step/span;
            double view=(site.y()+22)*(1-fraction)+65*fraction;
            for(int side:new int[]{-6,0,6})
                obstruction=Math.max(obstruction,heights.at(site.x()+side,site.z()+step)-view);
        }
        return obstruction*8+(entry.z()<site.z()?32:0)+Math.max(0,site.y()-79)*4;
    }

    @SubscribeEvent
    static void consult(PlayerInteractEvent.EntityInteract event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || event.getHand()!=InteractionHand.MAIN_HAND || !event.getItemStack().isEmpty()
                || !event.getTarget().getTags().contains("tpirateswg_dojo_master")
                || !player.hasLineOfSight(event.getTarget()))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var island=src.layout().cellAt(player.getBlockX(),player.getBlockZ());
        if(island.biomeIndex()!=SmpPorts.kind("ilha_dos_espadachins"))return;
        for(var lot:gen.routes.plan(gen,island,level,level.getChunkSource().randomState())) {
            if(!lot.name().equals("ilha_dos_espadachins_dojo"))continue;
            for(var cell:lot.model().cells())if(cell.state().is(Blocks.SMITHING_TABLE)) {
                var bench=lot.at(cell);
                player.sendSystemMessage(Component.literal("Mestre da lâmina — Leve uma espada de ferro à bancada do dojo em "+
                        bench.toShortString()+". Se preferir, comece pelos dois alvos do campo."));
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        var held=event.getItemStack();
        if(!held.is(Items.IRON_SWORD) && !held.is(Items.IRON_INGOT))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_dos_espadachins")
                || !player.canInteractWithBlock(pos,0))return;
        if(!level.getBlockState(pos).is(Blocks.SMITHING_TABLE) && !level.getBlockState(pos).is(Blocks.TARGET))return;
        var lots=gen.routes.plan(gen,island,level,level.getChunkSource().randomState());
        var dojo=lots.stream().filter(s->s.name().equals("ilha_dos_espadachins_dojo")).findFirst().orElse(null);
        if(dojo==null)return;
        boolean forge=java.util.Arrays.stream(dojo.model().cells())
                .anyMatch(c->c.state().is(Blocks.SMITHING_TABLE) && dojo.at(c).equals(pos))
                && level.getBlockState(pos).is(Blocks.SMITHING_TABLE);
        if(!forge && (!held.is(Items.IRON_SWORD) || !level.getBlockState(pos).is(Blocks.TARGET)))return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.dojo."+Long.toHexString(island.salt());
        if(journal.getBoolean(key+".forged"))return;
        var range=lots.stream().filter(site->site.name().equals("archery")).findFirst().orElse(null);
        if(range==null)return;
        String hint;
        if(forge) {
            if(!journal.getBoolean(key+".trained")) {
                int east=range.x()-pos.getX();
                int south=range.z()-pos.getZ();
                hint="Toque os dois alvos com a espada de ferro em até cinco segundos. Campo a "+
                        Math.abs(east)+(east<0?" a oeste e ":" a leste e ")+Math.abs(south)+(south<0?" ao norte.":" ao sul.");
            } else if(!held.is(Items.IRON_INGOT) || held.getCount()<3) {
                hint="Volte à forja com três lingotes de ferro para a sua katana.";
            } else {
                var katana=net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(
                        net.minecraft.resources.ResourceLocation.parse("simplyswords:iron_katana"));
                if(katana.isEmpty())return;
                held.shrink(3);
                var reward=new ItemStack(katana.get());
                if(!player.addItem(reward))player.drop(reward,false);
                journal.putBoolean(key+".forged",true);
                hint="A oficina do dojo forjou sua katana.";
            }
        } else {
            if(java.util.Arrays.stream(range.model().cells()).noneMatch(
                    c->c.state().is(Blocks.TARGET) && range.at(c).equals(pos)))return;
            BlockPos other=null;
            for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                var pair=pos.relative(dir,2);
                if(level.hasChunkAt(pair) && level.hasChunkAt(pos.relative(dir))
                        && java.util.Arrays.stream(range.model().cells()).anyMatch(
                                c->c.state().is(Blocks.TARGET) && range.at(c).equals(pair))
                        && level.getBlockState(pos.relative(dir)).is(Blocks.SPRUCE_FENCE)
                        && level.getBlockState(pair).is(Blocks.TARGET))other=pair;
            }
            if(other==null)return;
            long elapsed=level.getGameTime()-journal.getLong(key+".tick");
            if(journal.contains(key+".first") && journal.getLong(key+".first")==other.asLong()
                    && elapsed>0 && elapsed<=100) {
                journal.putBoolean(key+".trained",true);
                journal.remove(key+".first");
                journal.remove(key+".tick");
            }
            if(journal.getBoolean(key+".trained"))hint="Volte à bancada de ferraria do dojo com três lingotes de ferro.";
            else {
                journal.putLong(key+".first",pos.asLong());
                journal.putLong(key+".tick",level.getGameTime());
                hint="Toque o outro alvo com a espada antes de cinco segundos.";
            }
        }
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal(hint));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
