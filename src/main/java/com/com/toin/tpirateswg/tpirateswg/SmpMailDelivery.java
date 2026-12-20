package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Each courier can complete one delivery per stamp, in either order. */
@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpMailDelivery {
    private static final String STAGE="tpirateswg.mail.stage";
    private static final String ROUTE="tpirateswg.mail.route";
    private static final String FIRST="tpirateswg.mail.first";
    private static final Block[] LECTERN={Blocks.OAK_LOG,null,null,Blocks.OAK_PLANKS,Blocks.SPRUCE_STAIRS,Blocks.SPRUCE_STAIRS};
    private static final Block[] TOWER={Blocks.SPRUCE_STAIRS,Blocks.OAK_LOG,null,Blocks.OAK_SLAB,Blocks.DARK_OAK_STAIRS,Blocks.DARK_OAK_STAIRS};
    private static final Block[] CART={Blocks.OAK_STAIRS,Blocks.OAK_STAIRS,null,Blocks.OAK_SLAB,Blocks.OAK_FENCE,null};
    private static final Block[] WORKSHOP={null,Blocks.DEEPSLATE_BRICKS,null,Blocks.DEEPSLATE_TILES,null,Blocks.DEEPSLATE_BRICKS};
    private static final int[][] OFFSETS={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};

    @SubscribeEvent
    static void interact(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown()
                || !event.getItemStack().is(Items.PAPER)
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator generator)) return;
        var source=generator.naturalBiomes();
        var chart=source.chart();
        if(chart==null || chart.atlas.version()!=2) return;
        var pos=event.getPos();
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || island.interior(pos.getX(),pos.getZ())<0
                || !chart.definition(island).id().equals("ilha_dos_correios")) return;
        var level=event.getLevel();
        var block=level.getBlockState(pos).getBlock();
        if(block!=Blocks.LECTERN && block!=Blocks.CARTOGRAPHY_TABLE
                && block!=Blocks.FLETCHING_TABLE && block!=Blocks.CHEST)return;
        var lots=generator.routes.plan(generator,island,player.serverLevel(),player.serverLevel().getChunkSource().randomState());
        var station=lots.stream().filter(lot->Math.abs(lot.x()-pos.getX())<=lot.model().width()/2
                && Math.abs(lot.z()-pos.getZ())<=lot.model().length()/2)
                .filter(lot->java.util.Arrays.stream(lot.model().cells()).anyMatch(c->c.state().is(block) && lot.at(c).equals(pos)))
                .findFirst().orElse(null);
        if(station==null)return;
        boolean pickup=station.name().equals("mail_tower") && block==Blocks.LECTERN && matches(level,pos,LECTERN);
        boolean tower=station.name().equals("mail_tower") && block==Blocks.CARTOGRAPHY_TABLE && matches(level,pos,TOWER);
        boolean cart=station.name().equals("mail_cart") && block==Blocks.CARTOGRAPHY_TABLE && matches(level,pos,CART);
        boolean delivery=station.name().equals("mail_quills") && block==Blocks.FLETCHING_TABLE && matches(level,pos,WORKSHOP);
        boolean sorting=station.name().equals("mail_sorters") && block==Blocks.CHEST;
        if(!pickup && !tower && !cart && !delivery && !sorting) return;
        var root=player.getPersistentData();
        var data=root.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
        int stage=data.getInt(STAGE);
        String message;
        // Older saves store only the last delivered route.
        if(stage==3 && !data.contains(FIRST) && !data.getString(ROUTE).isEmpty()) {
            data.putString(FIRST,data.getString(ROUTE));
            data.remove(ROUTE);
            data.putInt(STAGE,0);
            stage=0;
        }
        String first=data.getString(FIRST);
        if(stage>=3) message="complete";
        else if(sorting) message=stage==0?"need_pickup":stage==1?"need_route":"need_delivery";
        else if(pickup && stage==0) {
            data.putInt(STAGE,1);
            message=first.isEmpty() ? "pickup" : first.equals("tower") ? "need_cart" : "need_tower";
        } else if((tower || cart) && stage==1) {
            String route=tower ? "tower" : "cart";
            if(route.equals(first)) message=tower ? "need_cart" : "need_tower";
            else {
                data.putString(ROUTE,route);
                data.putInt(STAGE,2);
                message=route;
            }
        } else if(delivery && stage==2) {
            if(first.isEmpty()) {
                data.putString(FIRST,data.getString(ROUTE));
                data.remove(ROUTE);
                data.putInt(STAGE,0);
            } else data.putInt(STAGE,3);
            var reward=new ItemStack(Items.EMERALD,2);
            if(!player.addItem(reward)) player.drop(reward,false);
            message=first.isEmpty() ? "return" : "delivered";
        } else message=stage==0 ? "need_pickup" : stage==1 ? "need_route" : "need_delivery";
        root.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG,data);
        player.sendSystemMessage(Component.translatable("message.tpirateswg.mail."+message));
        int next=data.getInt(STAGE);
        for(var lot:lots) {
            if(next==1 && ((lot.name().equals("mail_cart") && !first.equals("cart"))
                    || (lot.name().equals("mail_tower") && !first.equals("tower")))
                    || next==2 && lot.name().equals("mail_quills")) {
                int east=lot.x()-pos.getX(),south=lot.z()-pos.getZ();
                if(next==1 && lot.name().equals("mail_tower"))
                    player.sendSystemMessage(Component.translatable("message.tpirateswg.mail.up"));
                else player.sendSystemMessage(Component.translatable(next==1?"message.tpirateswg.mail.to_cart":
                        "message.tpirateswg.mail.to_quills",east,south));
            }
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static boolean matches(Level level,BlockPos pos,Block[] signature) {
        for(int rotation=0;rotation<4;rotation++) {
            boolean match=true;
            for(int i=0;i<signature.length;i++) {
                if(signature[i]==null) continue;
                int x=OFFSETS[i][0], y=OFFSETS[i][1], z=OFFSETS[i][2];
                for(int r=0;r<rotation;r++) { int old=x; x=-z; z=old; }
                var at=pos.offset(x,y,z);
                if(!level.hasChunkAt(at) || !level.getBlockState(at).is(signature[i])) { match=false; break; }
            }
            if(match) return true;
        }
        return false;
    }
}

