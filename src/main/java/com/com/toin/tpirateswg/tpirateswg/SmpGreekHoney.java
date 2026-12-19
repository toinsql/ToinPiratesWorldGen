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
final class SmpGreekHoney {
    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        var hand=event.getItemStack();
        if(!hand.is(Items.GLASS_BOTTLE) && !hand.is(Items.HONEY_BOTTLE))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_da_grecia")
                || !player.canInteractWithBlock(pos,0))return;
        var state=level.getBlockState(pos);
        boolean market=pos.equals(SmpRoutes.counter(level,island)) && state.is(Blocks.FLETCHING_TABLE);
        if(!market && !state.is(Blocks.BEEHIVE))return;
        var hive=gen.routes.plan(gen,island,level,level.getChunkSource().randomState()).stream()
                .filter(c->c.name().equals("apiary")).findFirst().orElse(null);
        if(hive==null)return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.attica."+Long.toHexString(island.salt());
        int stage=journal.getInt(key);
        if(stage==2)return;
        String hint;
        if(market) {
            if(stage==0) {
                var goal=new BlockPos(hive.x(),hive.y(),hive.z());
                int x=goal.getX()-pos.getX(), z=goal.getZ()-pos.getZ();
                hint="Procure a colmeia de pedra a "+Math.abs(x)+(x<0?" a oeste e ":" a leste e ")+
                        Math.abs(z)+(z<0?" ao norte.":" ao sul.")+" Mostre uma garrafa vazia ao encontrar as abelhas.";
            } else if(!hand.is(Items.HONEY_BOTTLE))hint="Traga uma garrafa de mel para a banca.";
            else {
                var jars=new ItemStack(Items.HONEY_BOTTLE);
                if(!player.addItem(jars))player.drop(jars,false);
                journal.putInt(key,2);
                hint="O apicultor completou seu par de garrafas. Troque as duas por cenouras douradas com a mão vazia.";
            }
        } else {
            if(java.util.Arrays.stream(hive.model().cells()).noneMatch(c->hive.at(c).equals(pos) && c.state().is(Blocks.BEEHIVE)) || !hand.is(Items.GLASS_BOTTLE)
                    || !level.getBlockState(pos.below(2)).is(Blocks.COBBLESTONE))return;
            if(level.getEntitiesOfClass(net.minecraft.world.entity.animal.Bee.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(16),b->b.isAlive() && player.hasLineOfSight(b)).isEmpty())
                hint="Aproxime uma abelha com flores e mostre a garrafa vazia junto à colmeia.";
            else {
                journal.putInt(key,1);
                hint="Colmeia localizada. Agache para colher mel quando estiver cheia e leve uma garrafa à banca.";
            }
        }
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal(hint));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
