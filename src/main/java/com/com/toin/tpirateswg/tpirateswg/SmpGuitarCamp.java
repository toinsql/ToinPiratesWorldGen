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
    private record Workshop(NaturalIslands.Island island,int offset) {}
    private static final ThreadLocal<Workshop> LAST_WORKSHOP=new ThreadLocal<>();

    static int workshopOffset(NaturalIslands.Island island) {
        var last=LAST_WORKSHOP.get();
        if(last!=null && last.island().equals(island))return last.offset();
        // The north edge of the sound hole is only a few blocks south of the centre.
        // Keep the stage footprint on land even when the rim varies with seed.
        int limit=(int)(island.radius()*.13);
        int offset=0;
        for(int z=-16;z<=limit;z++) {
            if(island.interior(island.x()-8,island.z()+z)<7
                    || island.interior(island.x()+8,island.z()+z)<7) {
                offset=Math.clamp(z+21,0,35);
                break;
            }
        }
        LAST_WORKSHOP.set(new Workshop(island,offset));
        return offset;
    }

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
        var sites=new java.util.ArrayList<SmpClearings.Site>();
        if(best!=null)sites.add(best);
        else com.mojang.logging.LogUtils.getLogger().error("SMP ilha_violao missing wood_camp");
        for(String name:List.of("villa","bandstand","loft","apiary","coop","lodge")) {
            var choice=pickSite(i,heights,name,sites);
            if(choice!=null)sites.add(choice);
            else com.mojang.logging.LogUtils.getLogger().warn("SMP ilha_violao no dry site {}",name);
        }
        return List.copyOf(sites);
    }

    private static SmpClearings.Site pickSite(NaturalIslands.Island i,SmpRouteHeights heights,
                                               String name,List<SmpClearings.Site> used) {
        boolean annex=name.equals("villa");
        var rng=new SplittableRandom(i.salt()^name.hashCode());
        int x0=i.x(), z0=i.z()+workshopOffset(i)-32;
        double best=Double.POSITIVE_INFINITY;
        SmpClearings.Site result=null;
        var tried=new java.util.HashSet<ChunkPos>();
        for(int attempt=0;attempt<200;attempt++) {
            int dx=rng.nextInt(annex?-66:-210,annex?67:211);
            int dz=rng.nextInt(annex?-52:-240,annex?26:370);
            var cp=new ChunkPos((x0+dx)>>4,(z0+dz)>>4);
            int x=cp.getMiddleBlockX(),z=cp.getMiddleBlockZ();
            if(!tried.add(cp) || i.interior(x,z)<16 || SmpSalmoura.margin(i,x,z)<18
                    || used.stream().anyMatch(site->cp.getChessboardDistance(site.chunk())<(annex?2:4)))continue;
            int turn=rng.nextInt(4);
            var model=SmpModels.coastal(name,turn);
            if(model==null)break;
            int lo=320,hi=-64;
            for(int u:new int[]{-model.width()/2,0,(model.width()-1)/2})
                for(int v:new int[]{-model.length()/2,0,(model.length()-1)/2}) {
                    int y=heights.at(x+u,z+v);
                    lo=Math.min(lo,y);
                    hi=Math.max(hi,y);
                }
            if(lo<64 || hi>225 || hi-lo>1)continue;
            double score=(hi-lo)*14+(annex?Math.hypot(x-x0,z-z0)+2*Math.abs(hi-81):
                    Math.abs(i.interior(x,z)-58));
            if(score<best) {
                best=score;
                result=new SmpClearings.Site(name,cp,hi,turn);
            }
            if(!annex && best<8)break;
        }
        return result;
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
