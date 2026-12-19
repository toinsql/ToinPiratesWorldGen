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
final class SmpPastureCoops {
    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.EGG) && !event.getItemStack().is(Items.WHEAT_SEEDS))return;
        if(!player.serverLevel().getBlockState(event.getPos()).is(Blocks.HAY_BLOCK))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_do_ovo")
                || !player.canInteractWithBlock(pos,0))return;
        var sites=gen.clearings.plan(gen,island,level,level.getChunkSource().randomState());
        var home=sites.stream().filter(s->s.chunk().equals(new net.minecraft.world.level.ChunkPos(pos))
                && !s.model().equals("picnic")).findFirst().orElse(null);
        if(home==null)return;
        boolean alpine=home.model().equals(SmpEggPasture.SECOND);
        if(!level.getBlockState(pos.below()).is(alpine?Blocks.SPRUCE_PLANKS:Blocks.STONE_BRICKS))return;
        int fences=0;
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var adjacent=pos.relative(d);
            if(level.hasChunkAt(adjacent) && level.getBlockState(adjacent).is(Blocks.OAK_FENCE))fences++;
        }
        if(!alpine && fences!=2)return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.pasture."+Long.toHexString(island.salt());
        if(journal.getBoolean(key+".done"))return;
        var birds=level.getEntitiesOfClass(net.minecraft.world.entity.animal.Chicken.class,
                new net.minecraft.world.phys.AABB(pos).inflate(8,4,8),c->c.isAlive() && !c.isBaby());
        String hint;
        if(!journal.contains(key+".nest")) {
            if(!event.getItemStack().is(Items.WHEAT_SEEDS) || birds.isEmpty())
                hint="Atraia uma galinha adulta com sementes de trigo. Use as sementes no feno do galinheiro.";
            else {
                var next=sites.stream().filter(s->!s.model().equals(home.model()) && !s.model().equals("picnic"))
                        .findFirst().orElse(null);
                if(next==null)return;
                journal.putLong(key+".nest",pos.asLong());
                event.getItemStack().shrink(1);
                int dx=next.chunk().getMiddleBlockX()-pos.getX(), dz=next.chunk().getMiddleBlockZ()-pos.getZ();
                hint="Leve um ovo ao feno do outro galinheiro, "+Math.abs(dx)+(dx<0?" a oeste e ":" a leste e ")+
                        Math.abs(dz)+(dz<0?" ao norte.":" ao sul.");
            }
        } else {
            var first=BlockPos.of(journal.getLong(key+".nest"));
            if(Math.hypot(first.getX()-pos.getX(),first.getZ()-pos.getZ())<32)
                hint="Procure o segundo galinheiro do outro lado da pastagem.";
            else if(!event.getItemStack().is(Items.EGG))hint="Use um ovo no feno para completar a troca entre ninhos.";
            else {
                event.getItemStack().shrink(1);
                journal.putBoolean(key+".done",true);
                journal.remove(key+".nest");
                var gift=new ItemStack(Items.CAKE);
                if(!player.addItem(gift))player.drop(gift,false);
                hint="O ovo chegou ao segundo ninho. Você recebeu o bolo da pastagem.";
            }
        }
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal(hint));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
