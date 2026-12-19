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
final class SmpSakuraBell {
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
        if(!island.occupied() || island.biomeIndex()!=SmpPorts.kind("ilha_do_japao")
                || pos.getY()<63 || island.interior(pos.getX(),pos.getZ())<8)return;
        var root=player.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.SmpSakuraBell."+Long.toHexString(island.salt());
        var district=SmpPorts.get(island.biomeIndex());
        if(!SmpRoutes.nearby(district,island,player.chunkPosition()))return;
        var sites=gen.routes.plan(gen,island,level,level.getChunkSource().randomState());
        if(sites.isEmpty() || !sites.getFirst().name().equals("shrine"))return;
        var shrine=sites.getFirst();
        // The Trek temple's central bell is on the upper landing in every rotation.
        var bell=new BlockPos(shrine.x(),shrine.y()+11,shrine.z());
        if(!bell.closerToCenterThan(player.position(),75))return;
        long day=Math.floorDiv(level.getDayTime(),24000);
        if(journal.contains(key) && journal.getLong(key)==day)return;
        if(!bell.closerToCenterThan(player.position(),4) || !level.hasChunkAt(bell)
                || !level.getBlockState(bell).is(Blocks.BELL)) {
            if(player.tickCount%400==20)player.displayClientMessage(Component.translatableWithFallback(
                    "trip.tpirateswg.sakura_bell","Suba até o sino do santuário. Agache com pétalas para fazer uma oferenda."),true);
            return;
        }
        var petals=player.getMainHandItem();
        if(!player.isShiftKeyDown() || !petals.is(Items.PINK_PETALS) || !player.canInteractWithBlock(bell,0))return;
        if(!((net.minecraft.world.level.block.BellBlock)Blocks.BELL).attemptToRing(player,level,bell,null))return;
        petals.shrink(1);
        journal.putLong(key,day);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES,bell.getX()+.5,bell.getY()+.3,bell.getZ()+.5,28,1,.4,1,.025);
        var gift=new ItemStack(Items.CHERRY_SAPLING);
        if(!player.addItem(gift))player.drop(gift,false);
        player.displayClientMessage(Component.translatableWithFallback("trip.tpirateswg.sakura_sapling",
                "Uma muda do santuário para plantar. O sino aceita outra oferenda amanhã."),false);
    }
}
