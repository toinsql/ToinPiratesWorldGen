package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

/** The quay uses individual piles. The surrounding bank and bed remain in terrain generation. */
final class SmpPirateCove {
    private SmpPirateCove() {}

    static double berthDensity(NaturalIslands.Island island,int x,int y,int z,double density,boolean preliminary) {
        if(z<40 || z>82 || Math.abs(x)>17 || y<52)return density;
        double center=2*NaturalIslands.noise(island.salt(),z/15.,7);
        double swell=1.5*NaturalIslands.noise(island.salt(),x/8.,z/12.);
        double end=Math.min(z-40,82-z)/9.;
        double side=(17-Math.abs(x-center))/5.;
        double weight=NaturalIslands.fade(Math.clamp(Math.min(end,side),0,1));
        double bed=(57+swell-y)/8+(preliminary?.4:0);
        return Math.min(density,net.minecraft.util.Mth.lerp(weight,density,bed));
    }

    static void decks(SmpPorts port,NaturalIslands.Island island,ChunkAccess chunk) {
        int cx=port.centerX(island),cz=port.centerZ(island),y=port.floor();
        var cp=chunk.getPos();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++) {
            int u=x-cx,v=z-cz;
            boolean gangway=Math.abs(u)<=2 && v>=8 && v<=58;
            boolean beachLink=u>=-20 && u<=11 && v>=29 && v<=31;
            boolean westJetty=u>=-21 && u<=-17 && v>=32 && v<=45;
            boolean eastSteps=u>=8 && u<=11 && v>=32 && v<=37;
            if(!gangway && !beachLink && !westJetty && !eastSteps)continue;
            var at=new BlockPos(x,y,z);
            chunk.setBlockState(at,Blocks.SPRUCE_PLANKS.defaultBlockState(),false);
            boolean support=(u==-2 || u==2 || u==-21 || u==11) && v%6==0;
            if(!support)continue;
            for(int depth=1;depth<=18;depth++) {
                var below=at.below(depth);
                var old=chunk.getBlockState(below);
                if(!old.isAir() && !old.is(Blocks.WATER))break;
                chunk.setBlockState(below,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(),false);
            }
            if(chunk.getBlockState(at.above()).isAir())
                chunk.setBlockState(at.above(),Blocks.LANTERN.defaultBlockState(),false);
        }
    }
}
