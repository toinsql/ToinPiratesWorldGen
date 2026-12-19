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
        var district=SmpPorts.get(island.biomeIndex());
        var bench=new BlockPos(district.centerX(island)-9,district.floor()+1,district.centerZ(island)-49);
        boolean forge=pos.equals(bench) && level.getBlockState(pos).is(Blocks.SMITHING_TABLE);
        if(!forge && (!held.is(Items.IRON_SWORD) || !level.getBlockState(pos).is(Blocks.TARGET)))return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.dojo."+Long.toHexString(island.salt());
        if(journal.getBoolean(key+".forged"))return;
        var range=gen.clearings.plan(gen,island,level,level.getChunkSource().randomState()).stream()
                .filter(site->site.model().equals("archery")).findFirst().orElse(null);
        if(range==null)return;
        String hint;
        if(forge) {
            if(!journal.getBoolean(key+".trained")) {
                int east=range.chunk().getMiddleBlockX()-pos.getX();
                int south=range.chunk().getMiddleBlockZ()-pos.getZ();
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
            if(!range.chunk().equals(new net.minecraft.world.level.ChunkPos(pos)))return;
            BlockPos other=null;
            for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                var pair=pos.relative(dir,2);
                if(range.chunk().equals(new net.minecraft.world.level.ChunkPos(pair))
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
