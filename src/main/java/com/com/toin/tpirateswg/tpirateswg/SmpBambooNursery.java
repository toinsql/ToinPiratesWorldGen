package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
final class SmpBambooNursery {
    static void grow(net.minecraft.world.level.chunk.ChunkAccess chunk,NaturalIslands.Island island) {
        var cp=chunk.getPos();
        fillCreek(chunk,island);
        var rng=new java.util.SplittableRandom(island.salt()^cp.toLong());
        var p=new BlockPos.MutableBlockPos();
        for(int n=0;n<28;n++) {
            int x=cp.getBlockX(rng.nextInt(16)),z=cp.getBlockZ(rng.nextInt(16));
            // Leave sunlit openings in the native forest and a fringe at the water.
            double inland=island.interior(x,z);
            double edge=19+12*NaturalIslands.noise(island.salt(),x/41.,z/41.);
            double grove=NaturalIslands.noise(island.salt(),x/23.,z/23.);
            double openings=NaturalIslands.noise(island.salt()^731L,x/55.,z/55.);
            if(inland<edge || grove<.18 || openings<-.32)continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x&15,z&15);
            if(y<64 || y>chunk.getMaxBuildHeight()-17 ||
                    !chunk.getBlockState(p.set(x,y,z)).is(net.minecraft.tags.BlockTags.BAMBOO_PLANTABLE_ON)
                    || chunk.getBlockState(p).is(Blocks.BAMBOO) || chunk.getBlockState(p).is(Blocks.BAMBOO_SAPLING))continue;
            int height=inland<edge+28?rng.nextInt(4,9):rng.nextInt(7,16);
            boolean open=true;
            for(int h=1;h<=height;h++)if(!chunk.getBlockState(p.setY(y+h)).isAir()){open=false;break;}
            if(!open)continue;
            for(int h=1;h<=height;h++) {
                var leaves=h==height?net.minecraft.world.level.block.state.properties.BambooLeaves.LARGE:
                        h>=height-2?net.minecraft.world.level.block.state.properties.BambooLeaves.SMALL:
                        net.minecraft.world.level.block.state.properties.BambooLeaves.NONE;
                var stalk=Blocks.BAMBOO.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.BambooStalkBlock.AGE,1)
                        .setValue(net.minecraft.world.level.block.BambooStalkBlock.LEAVES,leaves)
                        .setValue(net.minecraft.world.level.block.BambooStalkBlock.STAGE,h==height?1:0);
                chunk.setBlockState(p.setY(y+h),stalk,false);
            }
        }
    }

    // Shape one tidal creek before vegetation is generated. It follows a seeded
    // meander and blends into the original terrain on either bank.
    static double creek(NaturalIslands.Island island,int x,int y,int z,int seaLevel,double density) {
        double dx=x-island.x(), dz=z-island.z();
        double radius=island.radius();
        if(dz<radius*.35 || dz>radius*1.25 || y<seaLevel-9)return density;
        double t=Math.clamp((dz-radius*.35)/(radius*.65),0.,1.);
        double bank=creekBank(island,dx,dz,t);
        double head=NaturalIslands.fade(Math.clamp((dz-radius*.35)/24.,0.,1.));
        double influence=head*(1-NaturalIslands.fade(Math.clamp(bank/15.,0.,1.)));
        if(influence<=0)return density;
        double bed=seaLevel-2-2*t+NaturalIslands.noise(island.salt(),x/12.,z/12.);
        double limit=(bed-y)/5.;
        return density+(Math.min(density,limit)-density)*influence;
    }

    private static double creekBank(NaturalIslands.Island island,double dx,double dz,double t) {
        double radius=island.radius();
        double lateral=radius*.11*Math.sin(island.salt()*.000000013);
        double center=lateral+radius*.09*Math.sin(dz/38.
                +NaturalIslands.noise(island.salt(),0,1)*Math.PI);
        double width=5+5*t+3*NaturalIslands.noise(island.salt()^972L,dx/25.,dz/25.);
        return Math.abs(dx-center)-Math.max(3,width);
    }

    private static void fillCreek(net.minecraft.world.level.chunk.ChunkAccess chunk,NaturalIslands.Island island) {
        var cp=chunk.getPos();
        var pos=new BlockPos.MutableBlockPos();
        double radius=island.radius();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
            double dx=x-island.x(),dz=z-island.z();
            if(dz<radius*.35+24 || dz>radius*1.25)continue;
            double t=Math.clamp((dz-radius*.35)/(radius*.65),0.,1.);
            if(creekBank(island,dx,dz,t)>0)continue;
            int bed=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,x&15,z&15);
            // Fill only the exposed shallow bed. Deep caves, plants, and solid blocks stay intact.
            if(bed<57 || bed>62 || !chunk.getBlockState(pos.set(x,bed,z)).isSolid())continue;
            for(int y=bed+1;y<=63;y++) {
                var block=chunk.getBlockState(pos.setY(y));
                if(block.isAir())chunk.setBlockState(pos,Blocks.WATER.defaultBlockState(),false);
                else if(!block.is(Blocks.WATER))break;
            }
        }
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
        if(!island.occupied() || island.biomeIndex()!=SmpTerrain.BAMBOO
                || pos.getY()<63 || island.interior(pos.getX(),pos.getZ())<8)return;
        var root=player.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.SmpBambooNursery."+Long.toHexString(island.salt());
        if(journal.getBoolean(key))return;
        if(!player.isShiftKeyDown() || !player.getMainHandItem().is(Items.BAMBOO)) {
            if(player.tickCount%600==20)player.displayClientMessage(Component.translatableWithFallback(
                    "trip.tpirateswg.bamboo_watch","Agache com bambu perto de um panda. Procure oito brotos altos ao redor dele."),true);
            return;
        }
        var pandas=level.getEntitiesOfClass(net.minecraft.world.entity.animal.Panda.class,
                player.getBoundingBox().inflate(10,4,10),p->p.isAlive() && player.hasLineOfSight(p));
        int best=0;
        for(var panda:pandas) {
            var feet=panda.blockPosition();
            int stalks=0;
            // One rooted stalk per column. A tall culm never counts as several plants.
            for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++) {
                var at=feet.offset(x,0,z);
                if(!level.hasChunkAt(at))continue;
                for(int dy=-2;dy<=2;dy++) {
                    var base=at.above(dy);
                    if(level.getBlockState(base).is(Blocks.BAMBOO) && level.getBlockState(base.above()).is(Blocks.BAMBOO)
                            && !level.getBlockState(base.below()).is(Blocks.BAMBOO)) {
                        stalks++;
                        break;
                    }
                }
            }
            best=Math.max(best,stalks);
            if(stalks<8)continue;
            journal.putBoolean(key,true);
            level.sendParticles(player,ParticleTypes.HAPPY_VILLAGER,false,panda.getX(),panda.getEyeY(),panda.getZ(),9,.4,.2,.4,.01);
            var gift=new ItemStack(Items.BONE_MEAL,4);
            if(!player.addItem(gift))player.drop(gift,false);
            player.displayClientMessage(Component.translatableWithFallback("trip.tpirateswg.bamboo_nursery",
                    "Clareira de criação encontrada. Use a farinha de osso para recuperar outro bambuzal."),false);
            return;
        }
        if(!pandas.isEmpty())player.displayClientMessage(Component.translatableWithFallback(
                "trip.tpirateswg.bamboo_stems","Bambus altos perto do panda · %s/8",best),true);
    }
}
