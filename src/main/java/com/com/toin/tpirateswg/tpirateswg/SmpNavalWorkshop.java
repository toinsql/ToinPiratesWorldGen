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
    private static final java.util.Map<NaturalChunkGenerator,
            java.util.concurrent.ConcurrentMap<NaturalIslands.Island,java.util.List<BlockPos>>> COURSES=
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    static java.util.List<BlockPos> gates(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                          SmpPorts port,net.minecraft.world.level.LevelHeightAccessor level,
                                          net.minecraft.world.level.levelgen.RandomState random) {
        var plans=COURSES.computeIfAbsent(gen,ignored->new java.util.concurrent.ConcurrentHashMap<>());
        return plans.computeIfAbsent(island,key->{
            var seabed=new java.util.HashMap<SmpPathfinder.Point,Integer>();
            java.util.function.ToIntBiFunction<Integer,Integer> wet=(u,v)->seabed.computeIfAbsent(
                    new SmpPathfinder.Point(u,v),p->gen.getBaseHeight(p.x(),p.z(),
                            net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
            int x=port.centerX(key),z=port.centerZ(key);
            var spec=SmpTrials.course("naval").gates();
            for(int south:new int[]{0,8,16,24})for(int east:new int[]{0,-6,6,-12,12}) {
                var chosen=new java.util.ArrayList<BlockPos>();
                for(var gate:spec)chosen.add(new BlockPos(x+gate.x()+east,62,z+gate.z()+south));
                boolean fits=true;
                for(int i=0;i<chosen.size() && fits;i++) {
                    var from=chosen.get(i);
                    var to=chosen.get((i+1)%chosen.size());
                    for(int dx=-5;dx<=5;dx++)if(wet.applyAsInt(from.getX()+dx,from.getZ())>60)fits=false;
                    int count=Math.max(1,(int)Math.ceil(Math.hypot(to.getX()-from.getX(),to.getZ()-from.getZ())/3));
                    for(int n=0;n<=count && fits;n++) {
                        int px=from.getX()+(to.getX()-from.getX())*n/count;
                        int pz=from.getZ()+(to.getZ()-from.getZ())*n/count;
                        for(int dx:new int[]{-1,0,1})if(wet.applyAsInt(px+dx,pz)>60 ||
                                !gen.naturalBiomes().layout().cellAt(((px+dx)&~15)+8,(pz&~15)+8).equals(key))fits=false;
                    }
                }
                if(fits)return java.util.List.copyOf(chosen);
            }
            com.mojang.logging.LogUtils.getLogger().error("No continuous regatta course {}",key.salt());
            return java.util.List.of();
        });
    }

    static void drawGates(NaturalChunkGenerator gen,NaturalIslands.Island island,SmpPorts port,
                          net.minecraft.world.level.LevelHeightAccessor level,
                          net.minecraft.world.level.levelgen.RandomState random,
                          net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-port.centerX(island))>42
                || cp.getMiddleBlockZ()-port.centerZ(island)<76
                || cp.getMiddleBlockZ()-port.centerZ(island)>225)return;
        var gates=gates(gen,island,port,level,random);
        for(int i=0;i<gates.size();i++)for(int sign:new int[]{-1,1}) {
            var base=gates.get(i).offset(sign*5,0,0);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(base)))continue;
            if(!chunk.getBlockState(base).is(Blocks.WATER) || !chunk.getBlockState(base.above()).isAir()
                    || !chunk.getBlockState(base.above(2)).isAir())continue;
            chunk.setBlockState(base,Blocks.SPRUCE_PLANKS.defaultBlockState(),false);
            chunk.setBlockState(base.above(),(sign<0?Blocks.RED_WOOL:Blocks.BLUE_WOOL).defaultBlockState(),false);
            chunk.setBlockState(base.above(2),SmpTrials.marker(i).defaultBlockState(),false);
        }
    }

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
