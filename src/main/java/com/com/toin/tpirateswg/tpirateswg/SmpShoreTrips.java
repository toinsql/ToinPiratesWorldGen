package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Personal discoveries. Only inspect existing blocks and real catches on the server. */
@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpShoreTrips {
    private static CompoundTag journal(ServerPlayer player) {
        var root=player.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static void tell(ServerPlayer player,String key) {
        player.displayClientMessage(Component.translatable("shore.tpirateswg."+key),false);
    }

    private static void give(ServerPlayer player,ItemStack reward) {
        if(!player.addItem(reward))player.drop(reward,false);
    }

    private static NaturalIslands.Island site(ServerPlayer player,BlockPos pos) {
        if(player.isCreative() || player.isSpectator() || !player.isAlive()
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return null;
        var source=gen.naturalBiomes();
        if(source.chart()==null || source.chart().atlas.version()!=2)return null;
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        return island.occupied()?island:null;
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    static void catchFish(ItemFishedEvent event) {
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var hook=event.getHookEntity().blockPosition();
        var island=site(player,hook);
        if(island==null || island.biomeIndex()!=SmpPorts.kind("ilha_dos_peixes"))return;
        var p=SmpPorts.get(island.biomeIndex());
        int x=hook.getX()-p.centerX(island),z=hook.getZ()-p.centerZ(island);
        if(Math.abs(x)>42 || z<12 || z>102)return;
        var data=journal(player);
        String key="tpirateswg.bayou."+Long.toHexString(island.salt());
        int caught=data.getInt(key);
        if(caught==3)return;
        boolean inner=z<(p.stilts()?p.coastSetback()+27:52);
        if(event.getDrops().stream().noneMatch(s->s.is(Items.COD) || s.is(Items.SALMON)
                || s.is(Items.TROPICAL_FISH)))return;
        if((caught&(inner?1:2))!=0) {
            tell(player,inner?"outer":"inner");
            return;
        }
        caught|=inner?1:2;
        data.putInt(key,caught);
        if(caught==3)give(player,new ItemStack(Items.BUCKET));
        tell(player,caught==3?"bucket":inner?"outer":"inner");
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    static void salvage(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || event.getHand()!=InteractionHand.MAIN_HAND
                || !event.getItemStack().is(Items.SHEARS))return;
        var at=event.getPos();
        var island=site(player,at);
        if(island==null || island.biomeIndex()!=SmpPorts.kind("ilha_dos_estaleiros_abandonados"))return;
        var p=SmpPorts.get(island.biomeIndex());
        int dx=at.getX()-p.centerX(island),dz=at.getZ()-p.centerZ(island);
        if(Math.abs(dx)!=7 || at.getY()!=p.floor()+3 || dz<16 || dz>26 || dz%2!=0
                || !player.canInteractWithBlock(at,0) || !player.serverLevel().getBlockState(at).is(Blocks.IRON_BARS))return;
        var data=journal(player);
        String key="tpirateswg.ribs."+Long.toHexString(island.salt());
        int bit=1<<((dz-16)/2+(dx>0?6:0));
        int ribs=data.getInt(key);
        if((ribs&bit)!=0) {
            tell(player,"empty");
            // Point only this player to the nearest unclaimed rib in the same wreck.
            BlockPos next=null;
            for(int n=0;n<12;n++)if((ribs&(1<<n))==0) {
                var rib=new BlockPos(p.centerX(island)+(n<6?-7:7),p.floor()+3,p.centerZ(island)+16+2*(n%6));
                if(player.serverLevel().hasChunkAt(rib) && player.serverLevel().getBlockState(rib).is(Blocks.IRON_BARS)
                        && (next==null || rib.distSqr(at)<next.distSqr(at)))next=rib;
            }
            if(next!=null)player.serverLevel().sendParticles(player,net.minecraft.core.particles.ParticleTypes.WAX_OFF,
                    false,next.getX()+.5,next.getY()+1.1,next.getZ()+.5,7,.15,.12,.15,.01);
        }
        else {
            ribs|=bit;
            data.putInt(key,ribs);
            event.getItemStack().hurtAndBreak(1,player,EquipmentSlot.MAINHAND);
            give(player,new ItemStack(Items.IRON_NUGGET));
            if(ribs==4095) {
                give(player,new ItemStack(Items.CHAIN));
                tell(player,"chain");
            } else player.displayClientMessage(Component.translatable("shore.tpirateswg.ribs",Integer.bitCount(ribs)),true);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    static void visit(ServerPlayer player,NaturalIslands.Island island,SmpPorts p) {
        if(player.isCreative() || !island.occupied())return;
        var level=player.serverLevel();
        var at=player.blockPosition();
        if(island.biomeIndex()==SmpTerrain.TINY) {
            var grass=new BlockPos(island.x(),63,island.z());
            if(!grass.closerToCenterThan(player.position(),5) || !level.hasChunkAt(grass)
                    || !level.getBlockState(grass).is(Blocks.GRASS_BLOCK))return;
            var data=journal(player);
            if(data.getBoolean("tpirateswg.tiny.dived")) {
                // The hidden chart is still useful on later voyages.
                if(player.getOnPos().equals(grass) && player.tickCount%120==0
                        && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())
                    player.displayClientMessage(Component.translatableWithFallback("shore.tpirateswg.tiny_chart",
                            "Agache e use a grama com as duas mãos vazias para consultar a carta."),true);
                return;
            }
            if(player.getOnPos().equals(grass) && player.tickCount%80==0)tell(player,"dive");
            // Choose an open side of the block from the seed, then lead the diver back under it.
            for(int n=0;n<4;n++) {
                var side=net.minecraft.core.Direction.from2DDataValue((int)(island.salt()+n)&3);
                var edge=grass.relative(side).below();
                if(!level.hasChunkAt(edge) || !level.getFluidState(edge).is(net.minecraft.tags.FluidTags.WATER))continue;
                level.sendParticles(player,net.minecraft.core.particles.ParticleTypes.SPLASH,
                        false,edge.getX()+.5,63.02,edge.getZ()+.5,5,.12,.02,.12,.01);
                for(int depth=1;depth<=3;depth++) {
                    var point=depth==1?edge:grass.below(depth);
                    if(level.getFluidState(point).is(net.minecraft.tags.FluidTags.WATER))
                        level.sendParticles(player,net.minecraft.core.particles.ParticleTypes.BUBBLE,
                                false,point.getX()+.5,point.getY()+.35,point.getZ()+.5,4,.12,.15,.12,.01);
                }
                break;
            }
            if(player.isUnderWater() && at.getX()==grass.getX() && at.getZ()==grass.getZ()
                    && at.getY()<=60 && level.getFluidState(at).is(net.minecraft.tags.FluidTags.WATER)) {
                data.putBoolean("tpirateswg.tiny.dived",true);
                give(player,new ItemStack(Items.NAUTILUS_SHELL));
                tell(player,"shell");
            }
            return;
        }
        if(p==null || !(p.theme().equals("fish") || p.theme().equals("wreck") || p.theme().equals("umbrella"))
                || (!p.stilts() && !p.theme().equals("umbrella") && island.interior(at.getX(),at.getZ())<0))return;
        int x=at.getX()-p.centerX(island),z=at.getZ()-p.centerZ(island);
        if(p.theme().equals("fish") && player.tickCount%120==0 && Math.abs(x)<=32 && z>=12 && z<=86
                && player.getMainHandItem().is(Items.FISHING_ROD)
                && journal(player).getInt("tpirateswg.bayou."+Long.toHexString(island.salt()))==0)tell(player,"cast");
        if(p.theme().equals("wreck") && player.tickCount%120==0 && Math.abs(x)<=10 && z>=14 && z<=28
                && journal(player).getInt("tpirateswg.ribs."+Long.toHexString(island.salt()))!=4095)tell(player,"shears");
        if(!p.theme().equals("umbrella") || !level.isRaining()
                || !(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen)
                || gen.naturalBiomes().chart().atlas.version()!=2
                || Math.max(Math.abs(x),Math.abs(z))>240)return;
        var sites=gen.routes.plan(gen,island,level,level.getChunkSource().randomState());
        if(sites.isEmpty() || !sites.getFirst().name().equals("bandstand"))return;
        var hub=sites.getFirst();
        x=at.getX()-hub.x();
        z=at.getZ()-hub.z();
        if(Math.hypot(x,z)>122)return;
        var data=journal(player);
        String key="tpirateswg.rain."+Long.toHexString(island.salt());
        if(data.getBoolean(key+".done"))return;
        long now=level.getGameTime();
        double radius=Math.hypot(x,z);
        if(radius>30 && (player.onGround() || player.isInWater() || player.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat)
                && level.isRainingAt(player.isInWater()?at.above():at) && x!=0) {
            if(data.getLong(key+".until")<=now) {
                tell(player,"shelter");
                data.putLong(key+".until",now+600);
                data.putInt(key+".side",Integer.signum(x));
            }
        } else if(radius<10 && player.onGround() && Math.abs(at.getY()-hub.y())<=10 && !level.canSeeSky(at) && data.getLong(key+".until")>now) {
            double inland=island.interior(at.getX(),at.getZ());
            int roof=SmpUmbrella.roofY(island,at.getX(),at.getZ(),inland);
            boolean sheltered=SmpUmbrella.covers(inland)
                    && level.getBlockState(at.atY(roof-2)).is(Blocks.SMOOTH_BASALT);
            for(int h=23;!sheltered && h<=36;h++) {
                var layer=level.getBlockState(new BlockPos(at.getX(),hub.y()+h,at.getZ()));
                if(layer.is(Blocks.SMOOTH_BASALT) || layer.is(Blocks.TUFF)) {
                    sheltered=true;
                    break;
                }
            }
            if(!sheltered)return;
            data.putBoolean(key+".done",true);
            boolean west=data.getInt(key+".side")<0;
            give(player,west?new ItemStack(Items.SCAFFOLDING,6):new ItemStack(Items.WHITE_WOOL,2));
            tell(player,west?"scaffold":"wool");
        }
    }
}
