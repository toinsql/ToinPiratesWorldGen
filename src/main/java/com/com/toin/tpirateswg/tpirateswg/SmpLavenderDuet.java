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
final class SmpLavenderDuet {
    private static final int[] MELODY={1,3,5,8};
    private static int keyNumber(int start,int index) {
        return MELODY[start==1?index:3-index];
    }
    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.STICK) && !event.getItemStack().isEmpty())return;
        if(!player.serverLevel().getBlockState(event.getPos()).is(Blocks.NOTE_BLOCK))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_da_musica")
                || !player.canInteractWithBlock(pos,0))return;
        int x=pos.getX()-island.x(), step=pos.getZ()-island.z()-10;
        if(Math.abs(x)!=4 || step<0 || step>7 || pos.getY()!=SmpSalmoura.floor(SmpTerrain.MUSIC,x,step+10)+1
                || !level.getBlockState(pos).is(Blocks.NOTE_BLOCK) || !level.getBlockState(pos.above()).isAir())return;
        var data=player.getPersistentData();
        if(event.getItemStack().isEmpty()) {
            player.displayClientMessage(Component.literal("Use um graveto como baqueta. Comece na primeira grave ou na última aguda."),true);
            return;
        }
        var journal=data.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.duet."+Long.toHexString(island.salt());
        int done=journal.getInt(key);
        int side=x<0?1:2;
        int pitch=level.getBlockState(pos).getValue(net.minecraft.world.level.block.NoteBlock.NOTE);
        int target=(x<0?0:12)+step;
        var sound=x<0?net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HARP:net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME;
        level.playSound(null,pos,sound.value(),net.minecraft.sounds.SoundSource.RECORDS,2f,
                (float)Math.pow(2,(pitch-12)/12.0));
        if(pitch!=target)player.displayClientMessage(Component.literal(
                "Afine esta tecla até a nota "+target+" com a mão livre."),true);
        else if(done!=3) {
            int start=journal.getInt(key+".start");
            int index=journal.getInt(key+".step");
            if(index==0 || level.getGameTime()-journal.getLong(key+".last")>400) {
                start=side;
                index=0;
            }
            int expected=keyNumber(start,index)-1;
            if(step!=expected || side!=((index&1)==0?start:3-start)) {
                player.sendSystemMessage(Component.literal("Alterne as fileiras com uma baqueta. Grave primeiro: 1, 3, 5, 8. Aguda primeiro: 8, 5, 3, 1. Conte do norte."));
                index=0;
            } else if(++index==4) {
                index=0;
                if((done&start)==0) {
                    done|=start;
                    journal.putInt(key,done);
                    var gift=new ItemStack(Items.LAPIS_LAZULI,6);
                    if(!player.addItem(gift))player.drop(gift,false);
                }
                player.sendSystemMessage(Component.literal(done==3?"As duas vozes do coreto estão completas.":
                        "A outra voz começa na fileira oposta. Inverta a ordem das teclas."));
            } else player.displayClientMessage(Component.literal(
                    "Responda na fileira "+(side==1?"aguda":"grave")+", tecla "+
                    keyNumber(start,index)+" a partir do norte."),true);
            journal.putInt(key+".step",index);
            journal.putInt(key+".start",start);
            journal.putLong(key+".last",level.getGameTime());
            data.put(Player.PERSISTED_NBT_TAG,journal);
        }
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
