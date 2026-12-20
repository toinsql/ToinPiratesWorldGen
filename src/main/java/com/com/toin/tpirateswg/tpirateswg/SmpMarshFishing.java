package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;

@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpMarshFishing {
    // A post belongs on a bank with a reachable edge and a genuine casting pocket.
    static boolean touchesChannel(net.minecraft.world.level.chunk.ChunkAccess chunk,
                                  int left,int north,SmpModels.Model model,int floor) {
        var cp=chunk.getPos();
        var p=new net.minecraft.core.BlockPos.MutableBlockPos();
        for(var facing:net.minecraft.core.Direction.Plane.HORIZONTAL) {
            int dx=facing.getStepX(), dz=facing.getStepZ();
            int width=dx==0?model.width():model.length();
            for(int edge=1;edge<width-1;edge++) {
                int x=left+(dx==0?edge:dx>0?model.width():-1);
                int z=north+(dz==0?edge:dz>0?model.length():-1);
                if((x>>4)!=cp.x || (z>>4)!=cp.z)continue;
                int bank=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
                while(bank>floor-1 && chunk.getBlockState(p.set(x,bank,z)).getFluidState().isEmpty()
                        && chunk.getBlockState(p).canBeReplaced())bank--;
                if(Math.abs(bank-floor)>1 || !chunk.getBlockState(p.set(x,bank,z))
                        .isFaceSturdy(chunk,p,net.minecraft.core.Direction.UP))continue;
                if(!passable(chunk,p.set(x,bank+1,z)) || !passable(chunk,p.set(x,bank+2,z)))continue;

                int wet=0;
                for(int ahead=1;ahead<=3;ahead++)for(int beside=-1;beside<=1;beside++) {
                    int u=x+dx*ahead-dz*beside,v=z+dz*ahead+dx*beside;
                    if((u>>4)!=cp.x || (v>>4)!=cp.z)continue;
                    int surface=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,u,v)+2;
                    // Find actual water through low leaves, duckweed and tall reeds.
                    // The casting lane still needs an unobstructed pocket at the surface.
                    while(surface<bank+1 && chunk.getBlockState(p.set(u,surface+1,v))
                            .getFluidState().is(net.minecraft.tags.FluidTags.WATER))surface++;
                    if(surface<61 || surface>bank+1 || bank-surface>7)continue;
                    if(chunk.getBlockState(p.set(u,surface,v)).getFluidState().is(net.minecraft.tags.FluidTags.WATER)
                            && chunk.getBlockState(p.set(u,surface-1,v)).getFluidState().is(net.minecraft.tags.FluidTags.WATER)
                            && passable(chunk,p.set(u,surface+1,v)))wet++;
                }
                if(wet>=4)return true;
            }
        }
        return false;
    }

    private static boolean passable(net.minecraft.world.level.chunk.ChunkAccess chunk,
                                    net.minecraft.core.BlockPos position) {
        var state=chunk.getBlockState(position);
        return state.getFluidState().isEmpty()
                && state.getCollisionShape(chunk,position).isEmpty();
    }

    static void hint(ServerPlayer player, NaturalIslands.Island marsh) {
        if(player.tickCount%100!=0 || player.fishing==null || !player.fishing.isInWater())return;
        var level=player.serverLevel();
        var hook=player.fishing;
        boolean visible=!level.getEntitiesOfClass(Frog.class,hook.getBoundingBox().inflate(6),
                f->f.isAlive() && player.hasLineOfSight(f)).isEmpty();
        String where=marsh.interior(hook.getBlockX(),hook.getBlockZ())<95?"da margem":"do interior";
        player.displayClientMessage(Component.literal(visible?"Fisgue um peixe junto ao sapo "+where+".":
                "Procure um sapo visível perto da boia, entre os juncos."),true);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    static void catchFish(ItemFishedEvent event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || !player.isAlive() || event.getDrops().stream().noneMatch(s->s.is(Items.COD)
                || s.is(Items.SALMON) || s.is(Items.TROPICAL_FISH) || s.is(Items.PUFFERFISH)))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var hook=event.getHookEntity();
        var pos=hook.blockPosition();
        var marsh=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!marsh.occupied() || marsh.biomeIndex()!=SmpPorts.kind("bioma_marsh")
                || !src.layout().cellAt(player.getBlockX(),player.getBlockZ()).equals(marsh)
                || pos.getY()<61 || hook.distanceToSqr(player)>256)return;
        double inland=marsh.interior(pos.getX(),pos.getZ());
        if(inland<0 || level.getEntitiesOfClass(Frog.class,hook.getBoundingBox().inflate(6),
                f->f.isAlive() && player.hasLineOfSight(f)).isEmpty())return;
        var data=player.getPersistentData();
        String key="tpirateswg.trip.bioma_marsh."+Long.toHexString(marsh.salt());
        if(data.getBoolean(key))return;
        int flags=data.getInt(key+".banks") | (inland<95?1:2);
        if(flags!=3) {
            data.putInt(key+".banks",flags);
            player.sendSystemMessage(Component.literal(flags==1?
                    "Sapo da margem registrado. Pesque agora num remanso do interior.":
                    "Sapo do interior registrado. Procure outro entre os juncos da margem."));
            return;
        }
        data.remove(key+".banks");
        data.putBoolean(key,true);
        var pads=new ItemStack(Items.LILY_PAD,4);
        player.sendSystemMessage(Component.translatable("trip.tpirateswg.found",pads.getHoverName(),4));
        if(!player.addItem(pads))player.drop(pads,false);
    }
}
