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
final class SmpJacarandaOrchard {
    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.WHEAT_SEEDS))return;
        var block=player.serverLevel().getBlockState(event.getPos());
        if(!block.is(Blocks.COMPOSTER) && !block.is(net.minecraft.tags.BlockTags.LEAVES))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_dos_papagaios")
                || !player.canInteractWithBlock(pos,0))return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.orchard."+Long.toHexString(island.salt());
        int flags=journal.getInt(key);
        if(flags==7)return;
        String hint;
        if(block.is(Blocks.COMPOSTER)) {
            var orchard=SmpModels.coastal("orchard",0);
            boolean store=false;
            if(orchard!=null) {
                var grove=new SmpRoutes.Site("orchard",island.x(),SmpSalmoura.floor(SmpTerrain.BIRDS,0,-18),
                        island.z()-18,0,orchard);
                for(var cell:orchard.cells())
                    if(cell.state().is(Blocks.COMPOSTER) && grove.at(cell).equals(pos))store=true;
            }
            for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                var p=pos.relative(d);
                if(level.hasChunkAt(p) && level.getBlockState(p).is(Blocks.CHEST)
                        && level.getBlockState(pos.below()).is(Blocks.JUNGLE_PLANKS))store=true;
            }
            if(!store)return;
            if(flags!=3)hint="Com sementes de trigo, toque as folhas do jacarandá perto de um papagaio e de um tucano.";
            else {
                flags=7;
                var fruit=new ItemStack(Items.GOLDEN_APPLE);
                if(!player.addItem(fruit))player.drop(fruit,false);
                hint="As duas aves revelaram a reserva de frutas junto à composteira.";
            }
        } else {
            var id=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block.getBlock());
            if(!id.getPath().endsWith("jacaranda_leaves"))return;
            var birds=level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(14),b->b.isAlive() && player.hasLineOfSight(b));
            for(var bird:birds) {
                if(bird instanceof net.minecraft.world.entity.animal.Parrot)flags|=1;
                if(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(bird.getType())
                        .toString().equals("alexsmobs:toucan"))flags|=2;
            }
            hint=switch(flags) {
                case 0 -> "Procure um papagaio ou tucano visível entre as copas.";
                case 1 -> "O papagaio deixou uma pista. Observe o tucano entre os jacarandás.";
                case 2 -> "O tucano deixou uma pista. Procure o papagaio entre as copas.";
                default -> "Volte com as sementes à composteira do pomar.";
            };
        }
        journal.putInt(key,flags);
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal(hint));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
