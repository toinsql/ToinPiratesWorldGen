package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** Seeded moorings on either side of the settlement approach. No neighbouring chunk reads. */
final class SmpFleet {
    record Vessel(String model,int draft,int minDepth,int distance) {}
    record Mooring(Vessel vessel,int x,int y,int z,int turn) {
        boolean near(int cx,int cz) {
            var model=SmpLighthouseWreck.model(vessel.model,turn);
            return Math.abs(cx-x)<=model.width()/2+16 && Math.abs(cz-z)<=model.length()/2+16;
        }
        void draw(ChunkAccess chunk) {
            if(vessel.model.startsWith("ilha_do_farol_")) {
                SmpLighthouseWreck.draw(this,chunk);
                return;
            }
            var model=SmpModels.coastal(vessel.model,turn);
            var placement=new SmpModels.Placement(model,x,y,z);
            if(vessel.model.equals("royal_escort") || vessel.model.equals("royal_cutter")) {
                var pos=new BlockPos.MutableBlockPos();
                for(var cell:model.cells()) {
                    pos.set(placement.x+cell.x(),placement.y+cell.y(),placement.z+cell.z());
                    if(!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(pos)))continue;
                    var state=cell.state();
                    if(state.is(net.minecraft.world.level.block.Blocks.WHITE_WOOL)) {
                        boolean hem=Math.floorMod(cell.y()+2*(turn%2==0?cell.x():cell.z()),9)==0;
                        state=(hem?net.minecraft.world.level.block.Blocks.RED_WOOL:
                                net.minecraft.world.level.block.Blocks.BLACK_WOOL).defaultBlockState();
                    }
                    chunk.setBlockState(pos,state,false);
                }
            } else placement.draw(chunk,new BlockPos.MutableBlockPos());
        }
    }
    private final ConcurrentHashMap<NaturalIslands.Island,List<Mooring>> plans=new ConcurrentHashMap<>();

    List<Mooring> plan(NaturalChunkGenerator generator,NaturalIslands.Island island,
                       LevelHeightAccessor level,RandomState random) {
        var district=SmpPorts.get(island.biomeIndex());
        if(district==null || district.fleet()==null)return List.of();
        return plans.computeIfAbsent(island,i->{
            List<Mooring> ships=new ArrayList<>();
            var rng=new SplittableRandom(i.salt()^0x5341494cL);
            int side=rng.nextBoolean()?1:-1;
            for(var vessel:district.fleet()) {
                side=-side;
                for(int attempt=0;attempt<64;attempt++) {
                    int turn=rng.nextInt(4);
                    var model=SmpLighthouseWreck.model(vessel.model,turn);
                    if(model==null)break;
                    int x=district.centerX(i)+side*rng.nextInt(30,66);
                    int z=district.centerZ(i)+district.coastSetback()+vessel.distance+rng.nextInt(16)+attempt;
                    if(generator.naturalBiomes().layout().cellAt(x,z).equals(i)
                            && deep(generator,i,level,random,model,x,z,vessel.minDepth)) {
                        ships.add(new Mooring(vessel,x,generator.getSeaLevel()-vessel.draft,z,turn));
                        break;
                    }
                }
            }
            return List.copyOf(ships);
        });
    }

    private boolean deep(NaturalChunkGenerator generator,NaturalIslands.Island island,
                         LevelHeightAccessor level,RandomState random,SmpModels.Model model,int x,int z,int depth) {
        int rx=model.width()/2+2,rz=model.length()/2+2;
        // Decoration dispatch is by chunk centre. A valid keel can still cross
        // the edge of the maritime area owned by this island.
        for(int cx=(x-rx)>>4;cx<=(x+rx)>>4;cx++)
            for(int cz=(z-rz)>>4;cz<=(z+rz)>>4;cz++)
                if(!generator.naturalBiomes().layout().cellAt(cx*16+8,cz*16+8).equals(island))return false;
        for(int u:new int[]{-rx,0,rx})for(int v:new int[]{-rz,0,rz}) {
            if(island.interior(x+u,z+v)>(island.biomeIndex()==SmpPorts.kind("ilha_do_farol")?-52:-10)
                    || generator.getBaseHeight(x+u,z+v,
                    Heightmap.Types.OCEAN_FLOOR_WG,level,random)>generator.getSeaLevel()-depth)return false;
        }
        return true;
    }
}
