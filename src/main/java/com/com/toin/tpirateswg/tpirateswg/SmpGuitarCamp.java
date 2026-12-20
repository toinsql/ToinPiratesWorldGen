package com.com.toin.tpirateswg.tpirateswg;

import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;

final class SmpGuitarCamp {
    static List<SmpClearings.Site> plan(NaturalIslands.Island i,SmpRouteHeights heights) {
        var rng=new SplittableRandom(i.salt()^0x475549544152L);
        SmpClearings.Site best=null;
        double bestScore=Double.POSITIVE_INFINITY;
        var tried=new java.util.HashSet<ChunkPos>();
        for(int n=0;n<192;n++) {
            int x=i.x()+(int)(rng.nextDouble(-.08,.08)*i.radius());
            int z=i.z()-(int)(rng.nextDouble(.47,.91)*i.radius());
            var cp=new ChunkPos(x>>4,z>>4);
            x=cp.getMiddleBlockX();
            z=cp.getMiddleBlockZ();
            double inland=i.interior(x,z);
            if(inland<26 || !tried.add(cp))continue;
            int low=320,high=-64;
            for(int dx:new int[]{-5,0,5})for(int dz:new int[]{-5,0,5}) {
                int h=heights.at(x+dx,z+dz);
                low=Math.min(low,h);
                high=Math.max(high,h);
            }
            if(low<64 || high>240 || high-low>1)continue;
            double score=16*(high-low)+2*Math.max(0,80-low)+Math.max(0,45-inland);
            if(score>=bestScore)continue;
            bestScore=score;
            best=new SmpClearings.Site("wood_camp",cp,high,rng.nextInt(4));
            if(score==0)break;
        }
        if(best!=null)return List.of(best);
        com.mojang.logging.LogUtils.getLogger().error("SMP ilha_violao missing wood_camp");
        return List.of();
    }

    // Use one exposed log from the original pile. Leave the fire and moss intact.
    static void strings(ChunkAccess chunk,NaturalIslands.Island i,SmpModels.Placement placed,SmpModels.Model model) {
        if(!(chunk instanceof ProtoChunk))return;
        for(var cell:model.cells()) {
            if(cell.y()!=1 || !cell.state().is(Blocks.OAK_LOG))continue;
            var at=new BlockPos(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z());
            if(!chunk.getBlockState(at.above()).isAir())continue;
            chunk.setBlockState(at,Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING,Direction.UP),false);
            var tag=new CompoundTag();
            tag.putString("id","minecraft:barrel");
            tag.putInt("x",at.getX());
            tag.putInt("y",at.getY());
            tag.putInt("z",at.getZ());
            tag.putString("LootTable","tpirateswg:chests/ilha_violao_cordas");
            tag.putLong("LootTableSeed",i.salt()^at.asLong());
            chunk.setBlockEntityNbt(tag);
            return;
        }
        com.mojang.logging.LogUtils.getLogger().error("SMP ilha_violao missing strings {}",chunk.getPos());
    }
}
