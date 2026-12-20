package com.com.toin.tpirateswg.tpirateswg;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid=tpirateswg.MODID)
final class SmpLighthouseWreck {
    private static final String MAST="ilha_do_farol_mastro", CARGO="ilha_do_farol_carga";

    private static class Library {
        static final List<SmpModels.Model> mast=read("lithostitched",
                "overlay.breaks_seed_parity/data/minecraft/structure/shipwreck/with_mast_degraded.nbt",649);
        static final List<SmpModels.Model> cargo=read("t_and_t",
                "data/kaisyn/structure/ships/wreckage_ocean/wreckage_1.nbt",47);
    }

    static SmpModels.Model model(String name,int turn) {
        return switch(name) {
            case MAST -> Library.mast.isEmpty()?null:Library.mast.get(turn);
            case CARGO -> Library.cargo.isEmpty()?null:Library.cargo.get(turn);
            default -> SmpModels.coastal(name,turn);
        };
    }

    // Read only positions and states. Never run the source pools or copy container contents.
    private static List<SmpModels.Model> read(String id,String path,int expected) {
        try {
            var mod=ModList.get().getModFileById(id);
            if(mod==null)throw new IOException("Missing "+id);
            var file=mod.getFile().findResource(path.split("/"));
            var tag=NbtIo.readCompressed(file,NbtAccounter.create(4L<<20));
            var size=tag.getList("size",Tag.TAG_INT);
            var palette=tag.getList("palette",Tag.TAG_COMPOUND);
            var cells=new ArrayList<SmpModels.Cell>();
            for(var entry:tag.getList("blocks",Tag.TAG_COMPOUND)) {
                var block=(CompoundTag)entry;
                var raw=palette.getCompound(block.getInt("state"));
                if(raw.getString("Name").equals("minecraft:air") ||
                        raw.getString("Name").equals("minecraft:structure_block")) continue;
                var state=NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),raw);
                if(state.isAir() || state.hasBlockEntity() && !state.is(Blocks.CHEST) && !state.is(Blocks.BARREL))
                    throw new IOException("Unexpected state "+state);
                var xyz=block.getList("pos",Tag.TAG_INT);
                cells.add(new SmpModels.Cell(xyz.getInt(0),xyz.getInt(1),xyz.getInt(2),state));
            }
            if(cells.size()!=expected)throw new IOException("Changed layout "+path);
            var first=new SmpModels.Model(size.getInt(0),size.getInt(2),cells.toArray(SmpModels.Cell[]::new));
            var second=first.clockwise();
            var third=second.clockwise();
            return List.of(first,second,third,third.clockwise());
        } catch(IOException ex) {
            com.mojang.logging.LogUtils.getLogger().error("Missing lighthouse wreck {}",path,ex);
            return List.of();
        }
    }

    static double promontory(NaturalIslands.Island island,int x,int z,int shore) {
        for(int offset:new int[]{-23,0,23})
            if(island.interior(x+offset,z-16)<18 || island.interior(x+offset,z+13)<8)
                return Double.POSITIVE_INFINITY;

        double open=0;
        // Favor an open fan of water off the tower and a point that projects
        // seaward of the two neighboring shoulders.
        for(int offset:new int[]{-44,-22,0,22,44})for(int ahead:new int[]{12,28,46})
            open+=Math.max(0,island.interior(x+offset,shore+ahead));
        double projection=-Math.max(-24,island.interior(x-65,shore))
                -Math.max(-24,island.interior(x+65,shore));
        return 4*open-projection+.015*Math.abs(x-island.x());
    }

    // Verify the whole landing and approaches, not just the centre and corners.
    static boolean clearance(NaturalChunkGenerator generator,net.minecraft.world.level.LevelHeightAccessor level,
                             net.minecraft.world.level.levelgen.RandomState random,SmpModels.Model model,
                             int x,int z,int high) {
        var heights=new SmpRouteHeights(generator,level,random);
        int viable=0;
        for(int dx=-2;dx<=2;dx+=2)for(int dz=-2;dz<=2;dz+=2) {
            int low=320,top=-64;
            boolean fits=true;
            outer:for(int u=-model.width()/2;u<=(model.width()-1)/2;u++)
                for(int v=-model.length()/2;v<=(model.length()-1)/2;v++) {
                    int y=heights.at(x+dx+u,z+dz+v);
                    low=Math.min(low,y);
                    top=Math.max(top,y);
                    if(y<64 || top-low>1 || Math.abs(y-high+1)>1) {
                        fits=false;
                        break outer;
                    }
                }
            if(fits && ++viable>=3)return true;
        }
        return false;
    }

    static void draw(SmpFleet.Mooring ship,ChunkAccess chunk) {
        var m=model(ship.vessel().model(),ship.turn());
        if(!ship.near(chunk.getPos().getMiddleBlockX(),chunk.getPos().getMiddleBlockZ()))return;
        var wet=new ArrayList<SmpModels.Cell>();
        for(var c:m.cells()) {
            var state=c.state();
            if(state.hasProperty(BlockStateProperties.WATERLOGGED))
                state=state.setValue(BlockStateProperties.WATERLOGGED,ship.y()+c.y()<63);
            wet.add(new SmpModels.Cell(c.x(),c.y(),c.z(),state));
        }
        new SmpRoutes.Site(ship.vessel().model(),ship.x(),ship.y(),ship.z(),ship.turn(),
                new SmpModels.Model(m.width(),m.length(),wet.toArray(SmpModels.Cell[]::new))).draw(chunk);
    }

    @SubscribeEvent
    static void record(PlayerInteractEvent.RightClickBlock event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()
                || event.getHand()!=InteractionHand.MAIN_HAND || !event.getItemStack().is(Items.PAPER)
                || !(player.serverLevel().getChunkSource().getGenerator() instanceof NaturalChunkGenerator gen))return;
        var source=gen.naturalBiomes();
        if(source.chart()==null || source.chart().atlas.version()!=2)return;
        var pos=event.getPos();
        var island=source.layout().cellAt(pos.getX(),pos.getZ());
        if(!island.occupied() || island.biomeIndex()!=SmpPorts.kind("ilha_do_farol")
                || !player.canInteractWithBlock(pos,0))return;
        var level=player.serverLevel();
        var block=level.getBlockState(pos);
        var desk=block.is(Blocks.CRAFTING_TABLE)
                && (pos.equals(SmpLighthouseTower.part(level,island,Blocks.CRAFTING_TABLE))
                || pos.equals(SmpMarket.localCounter(island)));
        if(!desk && !block.is(Blocks.BARREL) && !block.is(Blocks.CHEST))return;
        var root=player.getPersistentData();
        var journal=root.getCompound(Player.PERSISTED_NBT_TAG);
        var key="tpirateswg.wreck."+Long.toHexString(island.salt());
        int bits=journal.getInt(key);
        var fleet=gen.fleet.plan(gen,island,level,level.getChunkSource().randomState());
        if(fleet.size()!=2)return;
        if(!desk) {
            int found=0;
            for(var ship:fleet) {
                var m=model(ship.vessel().model(),ship.turn());
                var lot=new SmpRoutes.Site(ship.vessel().model(),ship.x(),ship.y(),ship.z(),ship.turn(),m);
                for(var cell:m.cells())if(cell.state().is(block.getBlock()) && lot.at(cell).equals(pos))
                    found=ship.vessel().model().equals(MAST)?1:2;
            }
            if(found==0)return;
            bits|=found;
        }
        String hint;
        if(bits==7)hint="A carta dos recifes já está no arquivo do farol.";
        else if(bits==3 && desk) {
            bits=7;
            var compass=new ItemStack(Items.COMPASS);
            if(!player.addItem(compass))player.drop(compass,false);
            hint="Carta dos recifes concluída. O faroleiro entregou uma bússola.";
        } else if(bits==3)hint="Leve as duas marcas no papel de volta à bancada do faroleiro.";
        else if(bits==0)hint="Registre no papel o baú do mastro e o barril à deriva, um de cada lado do feixe.";
        else {
            var next=fleet.get(bits==1?1:0);
            hint=(bits==1?"Procure o barril":"Procure o baú do mastro")+
                    (next.x()<pos.getX()?" a oeste.":" a leste.");
        }
        journal.putInt(key,bits);
        root.put(Player.PERSISTED_NBT_TAG,journal);
        player.sendSystemMessage(Component.literal(hint));
        event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
