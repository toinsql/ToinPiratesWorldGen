package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Static view of the protected capital. Never loads chunks or sends the seed or interiors. */
record SmpSkyline(byte[] cells) implements CustomPacketPayload {
    // Ground/roof height and material, then the canopy height, per two-block square.
    /** Reino visivel ate aqui, uns 500 blocos alem das ilhas iniciais (autor 22/12). */
    static final int RANGE=1150;
    static final int STEP=2, WIDTH=336, HALF=WIDTH*STEP/2, STRIDE=3, SIZE=STRIDE*WIDTH*WIDTH;
    private static final Type<SmpSkyline> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID,"skyline"));
    private static final StreamCodec<FriendlyByteBuf,SmpSkyline> CODEC=StreamCodec.of(
            (buf,p)->buf.writeByteArray(p.cells),buf->new SmpSkyline(buf.readByteArray(SIZE)));

    SmpSkyline {
        if (cells.length!=SIZE) throw new IllegalArgumentException("Invalid capital skyline size");
    }

    @Override public Type<SmpSkyline> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE,CODEC,(packet,ctx)->SmpSkylineClient.receive(packet));
    }

    static void send(ServerPlayer player) {
        if (NetworkRegistry.hasChannel(player.connection,TYPE.id())
                && player.serverLevel().getServer().overworld().getChunkSource().getGenerator() instanceof NaturalChunkGenerator g
                && g.naturalBiomes().chart()!=null)
            PacketDistributor.sendToPlayer(player,g.naturalBiomes().chart().town().skyline);
    }

    static SmpSkyline survey(SmpTown town) {
        var result=new SmpSkyline(new byte[SIZE]);
        for(int z=-HALF;z<HALF;z+=STEP) for(int x=-HALF;x<HALF;x+=STEP)
            result.raise(x,z,town.at(x+1,z+1),0);
        for(var p:town.placements()) for(var c:p.model.cells()) {
            var state=c.state();
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;
            int kind=state.is(BlockTags.LEAVES)?1:state.is(BlockTags.PLANKS)||state.is(BlockTags.WOODEN_STAIRS)
                    ||state.is(BlockTags.LOGS)?2:3;
            result.raise(p.x+c.x(),p.z+c.z(),p.y+c.y(),kind);
        }
        return result;
    }

    private void raise(int x,int z,int y,int kind) {
        if (y<63 || x< -HALF || x>=HALF || z< -HALF || z>=HALF) return;
        int i=STRIDE*((z+HALF)/STEP*WIDTH+(x+HALF)/STEP);
        if (kind==1) {
            cells[i+2]=(byte)Math.max(cells[i+2]&255,Math.min(255,y-62));
            return;
        }
        if ((cells[i]&255)>=y-62) return;
        cells[i]=(byte)Math.min(255,y-62);
        cells[i+1]=(byte)kind;
    }
}
