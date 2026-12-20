package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpDojoTraining {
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
        return obstruction*5+(entry.z()<site.z()?24:0);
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
