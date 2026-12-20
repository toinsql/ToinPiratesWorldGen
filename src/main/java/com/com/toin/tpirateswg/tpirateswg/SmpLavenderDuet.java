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
final class SmpLavenderDuet {
    static final String STAGE="ilha_da_musica_coreto";
    static final String HALL="ilha_da_musica_sala";

    static boolean destination(String name) {
        return HALL.equals(name) || STAGE.equals(name);
    }

    static void support(SmpRoutes.Site site, net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var bounds=chunk.getPos();
        if(Math.abs(bounds.getMiddleBlockX()-site.x())>8+site.model().width()/2
                || Math.abs(bounds.getMiddleBlockZ()-site.z())>8+site.model().length()/2)return;
        for(var cell:site.model().cells()) {
            if(cell.y()!=0 || !cell.state().isSolid())continue;
            var pos=site.at(cell);
            if(!bounds.equals(new net.minecraft.world.level.ChunkPos(pos)))continue;
            for(int depth=1;depth<=4;depth++) {
                var below=pos.below(depth);
                if(chunk.getBlockState(below).blocksMotion())break;
                chunk.setBlockState(below,Blocks.DEEPSLATE_BRICKS.defaultBlockState(),false);
            }
        }
    }

    // The imported square pavilion faces the two existing voices. No cleared rectangle.
    static SmpModels.Model[] stage(SmpModels.Model original) {
        if(original.width()!=7 || original.length()!=7)throw new IllegalArgumentException(STAGE);
        var cells=new java.util.ArrayList<SmpModels.Cell>();
        for(var c:original.cells()) {
            var block=c.state();
            if(c.y()>=5 && block.is(Blocks.SPRUCE_STAIRS))block=Blocks.PURPUR_STAIRS.withPropertiesOf(block);
            if(c.y()>=5 && block.is(Blocks.SPRUCE_SLAB))block=Blocks.PURPUR_SLAB.withPropertiesOf(block);
            cells.add(new SmpModels.Cell(c.x()+2,c.y(),c.z(),block));
        }
        // The lower entrance is a passage between the two instruments. The stone
        // tread at its upper end meets the existing stair at z=6 of the bandstand.
        var north=Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(
                net.minecraft.world.level.block.StairBlock.FACING,net.minecraft.core.Direction.NORTH);
        for(int z=7;z<17;z++)for(int x=4;x<=6;x++) {
            cells.add(new SmpModels.Cell(x,0,z,(x==5?Blocks.STONE_BRICKS:Blocks.SPRUCE_PLANKS).defaultBlockState()));
            if(z==7)cells.add(new SmpModels.Cell(x,1,z,north));
        }
        for(int x:new int[]{4,6}) {
            cells.add(new SmpModels.Cell(x,1,8,Blocks.LANTERN.defaultBlockState()));
        }
        for(int x:new int[]{1,9})for(int n=0;n<8;n++) {
            var backing=x==1?Blocks.DIRT:Blocks.PACKED_ICE;
            var instrument=x==1?net.minecraft.world.level.block.state.properties.NoteBlockInstrument.HARP
                    :net.minecraft.world.level.block.state.properties.NoteBlockInstrument.CHIME;
            cells.add(new SmpModels.Cell(x,0,9+n,backing.defaultBlockState()));
            cells.add(new SmpModels.Cell(x,1,9+n,Blocks.NOTE_BLOCK.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.NoteBlock.INSTRUMENT,instrument)
                    .setValue(net.minecraft.world.level.block.NoteBlock.NOTE,(x==1?0:12)+n)));
        }
        var turns=new SmpModels.Model[4];
        turns[0]=new SmpModels.Model(11,17,cells.toArray(SmpModels.Cell[]::new));
        for(int i=1;i<4;i++)turns[i]=turns[i-1].clockwise();
        return turns;
    }

    static SmpPathfinder.Point cluster(String name,SmpRoutes.Site stage) {
        boolean hall=HALL.equals(stage.name());
        int side=switch(name) {
            case STAGE -> 0;
            case "bard" -> -18;
            case "ilha_da_musica_ensaios" -> 19;
            case "ilha_da_musica_moradia" -> -27;
            default -> 30;
        };
        if(hall && side!=0)side+=Integer.signum(side)*9;
        int behind=switch(name) {
            case STAGE -> -35;
            case "bard","ilha_da_musica_ensaios" -> -4;
            case "ilha_da_musica_moradia" -> -20;
            default -> -27;
        };
        return switch(stage.turn()) {
            case 1 -> new SmpPathfinder.Point(stage.x()-behind,stage.z()+side);
            case 2 -> new SmpPathfinder.Point(stage.x()-side,stage.z()-behind);
            case 3 -> new SmpPathfinder.Point(stage.x()+behind,stage.z()-side);
            default -> new SmpPathfinder.Point(stage.x()+side,stage.z()+behind);
        };
    }

    static java.util.List<BlockPos> residentSpots(SmpRoutes.Site site,BlockPos bed) {
        var found=new java.util.ArrayList<BlockPos>();
        var chunk=new net.minecraft.world.level.ChunkPos(bed);
        for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++)for(int dy=0;dy<=1;dy++) {
            var pos=bed.offset(dx,dy,dz);
            if(pos.distManhattan(bed)>5 || !chunk.equals(new net.minecraft.world.level.ChunkPos(pos))
                    || !SmpLanes.inside(site,new SmpPathfinder.Point(pos.getX(),pos.getZ())))continue;
            found.add(pos);
        }
        found.sort(java.util.Comparator.comparingInt(pos->pos.distManhattan(bed)));
        return found;
    }

    static double coastScore(SmpRoutes.Site stage,NaturalIslands.Island island,
                             SmpRouteHeights height,int shore) {
        int span=Math.max(20,shore+18-stage.z());
        double obstruction=0;
        for(int step=12;step<span;step+=4) {
            double deck=stage.y()+(HALL.equals(stage.name())?19.:7.);
            double view=deck+(65.-deck)*step/span;
            for(int offset:new int[]{-5,0,5})
                obstruction=Math.max(obstruction,height.at(stage.x()+offset,stage.z()+step)-view);
        }
        double depth=island.interior(stage.x(),stage.z());
        return obstruction*7+Math.max(0,depth-42)*3+Math.max(0,stage.y()-73)*6+(stage.turn()==0?0:28);
    }

    private static int voice(NaturalChunkGenerator gen,net.minecraft.server.level.ServerLevel level,
                             NaturalIslands.Island island,BlockPos pos) {
        for(var lot:gen.routes.plan(gen,island,level,level.getChunkSource().randomState())) {
            if(!lot.name().equals(STAGE))continue;
            for(var c:lot.model().cells())if(c.y()==1 && c.state().is(Blocks.NOTE_BLOCK) && lot.at(c).equals(pos))
                return c.state().getValue(net.minecraft.world.level.block.NoteBlock.NOTE);
        }
        return -1;
    }

    private static final int[] MELODY={1,3,5,8};
    private static int keyNumber(int start,int index) {
        return MELODY[start==1?index:3-index];
    }
    @SubscribeEvent
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || player.isCreative()
                || event.getHand()!=InteractionHand.MAIN_HAND || player.isShiftKeyDown())return;
        if(!event.getItemStack().is(Items.STICK) && !event.getItemStack().isEmpty())return;
        if(!player.serverLevel().getBlockState(event.getPos()).is(Blocks.NOTE_BLOCK))return;
        var level=player.serverLevel();
        if(!(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var src=gen.naturalBiomes();
        if(src.chart()==null || src.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=src.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || !src.chart().definition(island).id().equals("ilha_da_musica")
                || !player.canInteractWithBlock(pos,0))return;
        int expectedPitch=voice(gen,level,island,pos);
        if(expectedPitch<0 || !level.getBlockState(pos.above()).isAir())return;
        int x=expectedPitch<12?-4:4,step=expectedPitch%12;
        var data=player.getPersistentData();
        if(event.getItemStack().isEmpty()) {
            player.displayClientMessage(Component.literal("Use um graveto como baqueta. Comece na primeira grave ou na última aguda."),true);
            return;
        }
        var journal=data.getCompound(Player.PERSISTED_NBT_TAG);
        String key="tpirateswg.duet."+Long.toHexString(island.salt());
        int done=journal.getInt(key);
        int side=x<0?1:2;
        int pitch=level.getBlockState(pos).getValue(net.minecraft.world.level.block.NoteBlock.NOTE);
        int target=(x<0?0:12)+step;
        var sound=x<0?net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HARP:net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME;
        level.playSound(null,pos,sound.value(),net.minecraft.sounds.SoundSource.RECORDS,2f,
                (float)Math.pow(2,(pitch-12)/12.0));
        if(pitch!=target)player.displayClientMessage(Component.literal(
                "Afine esta tecla até a nota "+target+" com a mão livre."),true);
        else if(done!=3) {
            int start=journal.getInt(key+".start");
            int index=journal.getInt(key+".step");
            if(index==0 || level.getGameTime()-journal.getLong(key+".last")>400) {
                start=side;
                index=0;
            }
            int expected=keyNumber(start,index)-1;
            if(step!=expected || side!=((index&1)==0?start:3-start)) {
                player.sendSystemMessage(Component.literal("Alterne as fileiras com uma baqueta. Grave primeiro: 1, 3, 5, 8. Aguda primeiro: 8, 5, 3, 1. Conte a partir do coreto."));
                index=0;
            } else if(++index==4) {
                index=0;
                if((done&start)==0) {
                    done|=start;
                    journal.putInt(key,done);
                    var gift=new ItemStack(Items.LAPIS_LAZULI,6);
                    if(!player.addItem(gift))player.drop(gift,false);
                }
                player.sendSystemMessage(Component.literal(done==3?"As duas vozes do coreto estão completas.":
                        "A outra voz começa na fileira oposta. Inverta a ordem das teclas."));
            } else player.displayClientMessage(Component.literal(
                    "Responda na fileira "+(side==1?"aguda":"grave")+", tecla "+
                    keyNumber(start,index)+" a partir do coreto."),true);
            journal.putInt(key+".step",index);
            journal.putInt(key+".start",start);
            journal.putLong(key+".last",level.getGameTime());
            data.put(Player.PERSISTED_NBT_TAG,journal);
        }
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
