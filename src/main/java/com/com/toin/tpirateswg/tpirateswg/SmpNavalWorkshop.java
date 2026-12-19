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
    static void launch(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts port,
                       net.minecraft.world.level.LevelHeightAccessor level,
                       net.minecraft.world.level.levelgen.RandomState random,
                       java.util.List<SmpRoutes.Site> lots,java.util.List<java.util.List<SmpPathfinder.Point>> paths,
                       java.util.Set<SmpPathfinder.Point> network,
                       java.util.function.ToIntFunction<SmpPathfinder.Point> ground,SmpRouteHeights heights) {
        if(lots.isEmpty())return;
        var model=SmpModels.coastal("longship",0);
        if(model==null)return;
        int cx=port.centerX(island),cz=port.centerZ(island);
        var randomSite=new java.util.SplittableRandom(island.salt());
        var beach=SmpMailCoast.landing(lots.getFirst(),cz+port.coastSetback(),network,ground,heights,
                p->Math.abs(p.x()-cx)<28);
        if(!beach.isEmpty())paths.add(beach);
        for(int n=0;n<96;n++) {
            int x=cx+randomSite.nextInt(-21,22),z=cz+randomSite.nextInt(57,75);
            if(lots.stream().anyMatch(s->s.overlaps(x,z,model)))continue;
            boolean clear=true;
            for(int dx:new int[]{-10,0,10})for(int dz:new int[]{-6,0,6})
                if(!gen.naturalBiomes().layout().cellAt(x+dx,z+dz).equals(island)
                        || gen.getBaseHeight(x+dx,z+dz,net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,
                        level,random)>59)clear=false;
            if(!clear)continue;
            lots.addFirst(new SmpRoutes.Site("longship",x,60,z,0,model));
            return;
        }
        com.mojang.logging.LogUtils.getLogger().error("Missing naval launch {}",island.salt());
    }

    private static boolean workshop(NaturalChunkGenerator gen,net.minecraft.server.level.ServerLevel level,
                                    NaturalIslands.Island island,BlockPos pos) {
        for(var lot:gen.routes.plan(gen,island,level,level.getChunkSource().randomState()))
            if(lot.name().equals("ilha_dos_homens_oficina"))
                for(var c:lot.model().cells())if(c.state().is(Blocks.STONECUTTER) && pos.equals(lot.at(c)))return true;
        return false;
    }

    static void finish(ServerPlayer player,NaturalIslands.Island island,long ticks) {
        if(player.isCreative() || ticks<=0)return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.regatta."+Long.toHexString(island.salt());
        long best=journal.getLong(key);
        if(best==0 || ticks<best)journal.putLong(key,ticks);
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal("Melhor volta na enseada: "+journal.getLong(key)/20.0+
                " s. Leve uma tábua de carvalho ao cortador de pedras da oficina da enseada."));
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
        if(!workshop(gen,level,island,pos)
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
