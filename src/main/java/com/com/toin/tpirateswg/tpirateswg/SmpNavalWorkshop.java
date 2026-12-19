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
final class SmpNavalWorkshop {
    static void finish(ServerPlayer player,NaturalIslands.Island island,long ticks) {
        if(player.isCreative() || ticks<=0)return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.regatta."+Long.toHexString(island.salt());
        long best=journal.getLong(key);
        if(best==0 || ticks<best)journal.putLong(key,ticks);
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal("Melhor volta na enseada: "+journal.getLong(key)/20.0+
                " s. Leve uma tábua de carvalho ao cortador de pedras da oficina a oeste do cais."));
    }

    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.OAK_PLANKS))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_dos_homens")
                || !player.canInteractWithBlock(pos,0))return;
        var port=SmpPorts.get(island.biomeIndex());
        if(!pos.equals(new BlockPos(port.centerX(island)-38,port.floor()+2,port.centerZ(island)+12))
                || !level.getBlockState(pos).is(Blocks.STONECUTTER))return;
        String key="tpirateswg.regatta."+Long.toHexString(island.salt());
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        long best=journal.getLong(key), logged=journal.getLong(key+".workshop");
        if(best==0)player.sendSystemMessage(Component.literal(
                "Largue de barco no par verde, cruze as quatro passagens e volte ao verde."));
        else if(logged==0 || best<logged) {
            journal.putLong(key+".workshop",best);
            root.put(Player.PERSISTED_NBT_TAG,journal);
            player.sendSystemMessage(Component.literal("Registro naval atualizado para "+best/20.0+" s."));
            if(logged==0) {
                event.getItemStack().shrink(1);
                var sail=new ItemStack(Items.OAK_CHEST_BOAT);
                if(!player.addItem(sail))player.drop(sail,false);
            }
        } else player.sendSystemMessage(Component.literal("Supere "+logged/20.0+" s para atualizar a marca da oficina."));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
