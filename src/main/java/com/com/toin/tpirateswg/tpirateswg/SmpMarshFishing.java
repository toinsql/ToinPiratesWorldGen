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
    static boolean place(net.minecraft.world.level.chunk.ChunkAccess chunk,String name,int firstTurn) {
        boolean pier=name.equals("fishing");
        if(!pier && !name.equals("marsh_chart"))return false;
        var cp=chunk.getPos();
        for(int n=0;n<4;n++) {
            int turn=(firstTurn+n)&3;
            var model=SmpModels.coastal(name,turn);
            if(model==null)continue;
            for(int x=cp.getMinBlockX()+model.width()/2;x<=cp.getMaxBlockX()-(model.width()-1)/2;x++)
                for(int z=cp.getMinBlockZ()+model.length()/2;z<=cp.getMaxBlockZ()-(model.length()-1)/2;z++) {
                    var fit=bank(chunk,name,model,turn,x,z,pier);
                    if(fit==null)continue;
                    draw(chunk,fit,pier);
                    if(!System.getProperty("tpirateswg.islandsQa","").isBlank())
                        com.mojang.logging.LogUtils.getLogger().warn("SMP clearing bioma_marsh {} turn={} x={} z={}",
                                name,turn,x,z);
                    return true;
                }
        }
        return false;
    }

    private static SmpRoutes.Site bank(net.minecraft.world.level.chunk.ChunkAccess chunk,String name,
                                       SmpModels.Model model,int turn,int x,int z,boolean pier) {
        int left=x-model.width()/2,north=z-model.length()/2;
        int low=320,high=-64;
        int wet=0,dry=0;
        var surveyed=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(var cell:model.cells()) {
            if(cell.y()>1 || cell.state().isAir() || cell.state().is(net.minecraft.world.level.block.Blocks.WATER))continue;
            var column=new net.minecraft.core.BlockPos(left+cell.x(),0,north+cell.z());
            if(!surveyed.add(column))continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,column.getX(),column.getZ());
            var above=chunk.getBlockState(column.atY(y+1));
            if(above.getFluidState().is(net.minecraft.tags.FluidTags.WATER))wet++;
            else {
                if(!chunk.getBlockState(column.atY(y)).isFaceSturdy(chunk,column.atY(y),net.minecraft.core.Direction.UP))
                    return null;
                dry++;
                low=Math.min(low,y);
                high=Math.max(high,y);
            }
        }
        if(dry<5 || high<63 || high-low>3 || (pier?wet<2:wet>0))return null;
        int floor=high;
        if(!touchesChannel(chunk,left,north,model,floor))return null;
        var lot=new SmpRoutes.Site(name,x,floor,z,turn,model);
        for(var cell:model.cells()) {
            if(cell.state().isAir() || cell.state().is(net.minecraft.world.level.block.Blocks.WATER))continue;
            var pos=lot.at(cell);
            var existing=chunk.getBlockState(pos);
            if(existing.is(net.minecraft.tags.BlockTags.LOGS) || existing.is(net.minecraft.tags.BlockTags.LEAVES))return null;
            if(cell.y()>0 && !existing.isAir() && !existing.canBeReplaced())return null;
        }
        return lot;
    }

    private static void draw(net.minecraft.world.level.chunk.ChunkAccess chunk,SmpRoutes.Site lot,boolean pier) {
        var blocks=net.minecraft.world.level.block.Blocks.WATER;
        var model=lot.model();
        var cells=java.util.Arrays.stream(model.cells())
                .filter(cell->!cell.state().is(blocks)).toArray(SmpModels.Cell[]::new);
        var dryModel = new SmpModels.Model(model.width(),model.length(),cells);
        new SmpRoutes.Site(lot.name(),lot.x(),lot.y(),lot.z(),lot.turn(),dryModel).draw(chunk);
        var placement = new SmpModels.Placement(dryModel,lot.x(),lot.y(),lot.z());
        SmpOutpostGuard.reserve(chunk,SmpPorts.kind(SmpRepeatBiomes.MARSH),lot.name(),placement,lot.turn());
        for(var cell:cells) {
            if(cell.y()!=0 || cell.state().isAir()
                    || pier && !cell.state().is(net.minecraft.tags.BlockTags.LOGS))continue;
            var base=lot.at(cell);
            for(int rise=1;rise<=8;rise++) {
                var below=base.below(rise);
                var soil=chunk.getBlockState(below);
                if(soil.isFaceSturdy(chunk,below,net.minecraft.core.Direction.UP)) {
                    var material=pier?net.minecraft.world.level.block.Blocks.STRIPPED_JUNGLE_LOG
                            :net.minecraft.world.level.block.Blocks.STONE_BRICKS;
                    for(int fill=1;fill<rise;fill++)chunk.setBlockState(base.below(fill),material.defaultBlockState(),false);
                    break;
                }
                if(!soil.isAir() && !soil.is(blocks))break;
            }
        }
    }

    static void growBank(net.minecraft.world.level.WorldGenLevel level,NaturalChunkGenerator gen,
                         net.minecraft.world.level.chunk.ChunkAccess chunk,NaturalIslands.Island island) {
        var cp=chunk.getPos();
        var rng=new net.minecraft.world.level.levelgen.XoroshiroRandomSource(cp.toLong()^island.salt()^0x4d41525348L);
        if(rng.nextInt(3)!=0)return;
        var tree=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE)
                .getHolderOrThrow(net.minecraft.data.worldgen.features.TreeFeatures.SWAMP_OAK).value();
        for(int n=0;n<4;n++) {
            int x=cp.getBlockX(3+rng.nextInt(10)),z=cp.getBlockZ(3+rng.nextInt(10));
            if(island.interior(x,z)<16)continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,x,z);
            if(y<60 || y>84)continue;
            var root=new net.minecraft.core.BlockPos(x,y,z);
            if(!chunk.getBlockState(root).is(net.minecraft.tags.BlockTags.DIRT))continue;
            if(!chunk.getBlockState(root.above()).isAir())continue;
            boolean wet=false;
            for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL)
                if(chunk.getBlockState(root.relative(side,3)).getFluidState().is(net.minecraft.tags.FluidTags.WATER))
                    wet=true;
            if(wet && tree.place(level,gen,rng,root.above()))return;
        }
    }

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
