package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpMapleWatch {
    private static final java.util.Map<NaturalChunkGenerator,
            java.util.Map<NaturalIslands.Island,java.util.Optional<SmpClearings.Site>>> PLANS=new java.util.WeakHashMap<>();

    static SmpClearings.Site lodge(NaturalChunkGenerator gen,NaturalIslands.Island island,
                                    net.minecraft.world.level.LevelHeightAccessor level,
                                    net.minecraft.world.level.levelgen.RandomState random) {
        java.util.Map<NaturalIslands.Island,java.util.Optional<SmpClearings.Site>> map;
        synchronized(PLANS) {
            map=PLANS.computeIfAbsent(gen,g->new java.util.concurrent.ConcurrentHashMap<>());
        }
        return map.computeIfAbsent(island,i->{
            var heights=new SmpRouteHeights(gen,level,random);
            var rng=new java.util.SplittableRandom(i.salt());
            SmpClearings.Site best=null;
            int score=Integer.MIN_VALUE;
            int reach=Math.max(1,(int)(i.radius()*1.12/16));
            for(int n=0;n<1000;n++) {
                var cp=new net.minecraft.world.level.ChunkPos((i.x()>>4)+rng.nextInt(-reach,reach+1),
                        (i.z()>>4)+rng.nextInt(-reach,reach+1));
                int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
                double inland=i.interior(x,z);
                if(inland<25 || inland>130 || z<i.z())continue;
                int y=heights.at(x,z);
                if(y<78 || y>140)continue;
                int turn=rng.nextInt(4);
                var model=SmpModels.coastal("lodge",turn);
                if(model==null)break;
                int hi=SmpFlashIslands02.fit(heights,model,x,z);
                if(hi==Integer.MIN_VALUE)continue;
                int rank=90-Math.abs(hi-85)*2-(int)Math.abs(inland-48);
                if(rank>score) {
                    score=rank;
                    best=new SmpClearings.Site("lodge",cp,hi,turn);
                }
                if(score>=83 && n>=80)break;
            }
            if(best==null)com.mojang.logging.LogUtils.getLogger().error("No maple lodge site {}",i.salt());
            else com.mojang.logging.LogUtils.getLogger().info("FLASH02 maple lodge {}",best);
            return java.util.Optional.ofNullable(best);
        }).orElse(null);
    }

    @SubscribeEvent
    static void visit(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%20!=0 ||
                !player.isAlive() || player.isCreative() || player.isSpectator())return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var source=gen.naturalBiomes();
        if(source.chart()==null || source.chart().atlas.version()!=2)return;
        var pos=player.blockPosition();
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || island.biomeIndex()!=SmpTerrain.MAPLES
                || pos.getY()<63 || island.interior(pos.getX(),pos.getZ())<8)return;
        var root=player.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.SmpMapleWatch."+Long.toHexString(island.salt());
        if(journal.getBoolean(key+".done"))return;
        // In the rotated lodge the two beds are upstairs. Stay outside until a sighting.
        var site=lodge(gen,island,level,level.getChunkSource().randomState());
        if(site==null)return;
        var lodge=new BlockPos(site.chunk().getMiddleBlockX(),site.y(),site.chunk().getMiddleBlockZ());
        if(!journal.getBoolean(key+".seen")) {
            if(player.tickCount%400==20)player.displayClientMessage(Component.translatableWithFallback(
                    "trip.tpirateswg.maple_watch","Nas encostas acima da praia, agache e observe um panda-vermelho entre os bordos."),true);
            if(!player.isShiftKeyDown() || pos.getY()<76)return;
            var animals=level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class,
                    player.getBoundingBox().inflate(14,7,14),a->a.isAlive()
                            && BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()).toString().equals("crittersandcompanions:red_panda")
                            && player.hasLineOfSight(a));
            if(animals.isEmpty())return;
            journal.putBoolean(key+".seen",true);
            player.displayClientMessage(Component.translatableWithFallback("trip.tpirateswg.maple_home",
                    "Panda-vermelho avistado. Suba ao dormitório do abrigo entre os bordos."),false);
        }
        if(lodge.above(5).closerToCenterThan(player.position(),8)) {
            boolean found=false;
            for(var bed:BlockPos.betweenClosed(pos.offset(-3,-1,-3),pos.offset(3,0,3))) {
                if(!site.chunk().equals(new net.minecraft.world.level.ChunkPos(bed)))continue;
                if(level.hasChunkAt(bed) && level.getBlockState(bed).is(Blocks.GRAY_BED)) {
                    found=true;
                    break;
                }
            }
            if(!found)return;
            journal.putBoolean(key+".done",true);
            var gift=new ItemStack(Items.SWEET_BERRIES,6);
            if(!player.addItem(gift))player.drop(gift,false);
            player.displayClientMessage(Component.translatableWithFallback("trip.tpirateswg.maple_food",
                    "Provisões do abrigo. Plante as bagas para a próxima subida."),false);
        } else if(player.tickCount%80==0) {
            var direction=net.minecraft.world.phys.Vec3.atCenterOf(lodge).subtract(player.position()).normalize();
            level.sendParticles(player,ParticleTypes.FALLING_HONEY,false,player.getX()+direction.x*2,
                    player.getEyeY()+direction.y*2,player.getZ()+direction.z*2,3,.1,.1,.1,.01);
        }
    }
}
