package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;

/** Landing shown in the author's cais-grecia.png. The bow in the image is contextual. */
final class SmpGreekQuay {
    private static final String NAME="ilha_da_grecia_cais";
    static final String ROAD="ilha_da_grecia_via", LAMP="ilha_da_grecia_poste";
    private static final int WIDTH=15,LENGTH=22,FLOOR=62,STREET=67;
    private static final BlockState STAIRS=Blocks.QUARTZ_STAIRS.defaultBlockState()
            .setValue(StairBlock.FACING,Direction.NORTH);

    record Landing(SmpRoutes.Site site,List<Point> path) {}

    private static final class Template {
        static final SmpModels.Model MODEL=build();
    }

    static Landing find(SmpRoutes.Site temple,Point entrance,int coastZ,SmpRouteHeights heights,
                        ToIntFunction<Point> ground,ToIntFunction<Point> seabed,
                        Set<Point> plots,Predicate<Point> owns) {
        for(int offset:new int[]{-18,18,-26,26,-34,34,-10,10,-42,42,-50,50,-60,60,-74,74,-92,92,-116,116,-140,140,-170,170}) {
            int x=temple.x()+offset;
            for(int z=Math.max(temple.z()+25,coastZ-34);z<=coastZ+184;z++) {
                var bank=new Point(x,z-1);
                int y=ground.applyAsInt(bank);
                if(y<STREET-1 || y>STREET+1 || heights.at(x+3,z+LENGTH)>63
                        || seabed.applyAsInt(new Point(x+3,z+LENGTH))>61)continue;
                int north=z;
                ToIntFunction<Point> dry=p->inside(x,north,p)?SmpPathfinder.BLOCKED:ground.applyAsInt(p);
                if(!fits(x,z,heights,seabed,plots,owns))continue;
                var path=SmpPathfinder.link(bank,Set.of(entrance),dry,5600);
                if(!path.isEmpty())return new Landing(new SmpRoutes.Site(NAME,x,FLOOR,z+LENGTH/2,0,
                        Template.MODEL),path);
            }
        }
        return null;
    }

    private static boolean inside(int x,int z,Point p) {
        return Math.abs(p.x()-x)<=WIDTH/2 && p.z()>=z && p.z()<z+LENGTH;
    }

    private static boolean fits(int x,int z,SmpRouteHeights heights,ToIntFunction<Point> seabed,
                                Set<Point> plots,Predicate<Point> owns) {
        for(int u=0;u<WIDTH;u++)for(int v=0;v<LENGTH;v++) {
            var p=new Point(x+u-WIDTH/2,z+v);
            if(!owns.test(p) || plots.contains(p))return false;
            int deck=deck(u,v);
            if(deck<0)continue;
            int soil=heights.at(p.x(),p.z());
            if(soil<=63)soil=seabed.applyAsInt(p);
            if(soil>FLOOR+deck || soil<FLOOR-12)return false;
        }
        for(int xoff=1;xoff<=5;xoff++)for(int outward=0;outward<4;outward++)
            if(seabed.applyAsInt(new Point(x+xoff,z+LENGTH+outward))>61)return false;
        return true;
    }

    private static int deck(int u,int v) {
        if(v<5)return 5;
        if(v==5)return 4;
        if(v<18)return 3;
        return u>=8 && u<=14?21-v:-1;
    }

    private static SmpModels.Model build() {
        var blocks=new LinkedHashMap<BlockPos,BlockState>();
        for(int u=0;u<WIDTH;u++)for(int v=0;v<LENGTH;v++) {
            int deck=deck(u,v);
            if(deck<0)continue;
            for(int h=0;h<deck;h++)
                if(u==0 || u==WIDTH-1 || v==17 || v==0 || u%4==2 && v%4==2 || v>=18)
                    put(blocks,u,h,v,h==0 && v>=8 ? Blocks.MOSSY_STONE_BRICKS
                            : (u+v+h)%5==0 ? Blocks.CUT_SANDSTONE : Blocks.QUARTZ_BRICKS);
            var step=deck==0?STAIRS.setValue(StairBlock.WATERLOGGED,true):STAIRS;
            blocks.put(new BlockPos(u,deck,v),v==5 || v==6 || v>=18?step:
                    (u+v)%9==0?Blocks.CALCITE.defaultBlockState():
                            u==0 || u==WIDTH-1 || v==17?Blocks.CUT_SANDSTONE.defaultBlockState():
                                    Blocks.SMOOTH_QUARTZ.defaultBlockState());
        }
        // Side rails flank the cargo platform and leave both stairways open.
        for(int u:new int[]{0,14})for(int v=6;v<=15;v++) {
            put(blocks,u,4,v,v%3==0?Blocks.DIORITE_WALL:Blocks.QUARTZ_PILLAR);
            put(blocks,u,5,v,Blocks.QUARTZ_SLAB);
        }
        for(int u:new int[]{4,10}) {
            put(blocks,u,5,4,Blocks.CHISELED_QUARTZ_BLOCK);
            blocks.put(new BlockPos(u,6,4),Blocks.CAMPFIRE.defaultBlockState()
                    .setValue(CampfireBlock.SIGNAL_FIRE,false));
        }
        // Pergola on the west side. Keep the central procession and the east steps clear.
        for(int u:new int[]{1,5})for(int v:new int[]{8,13}) {
            put(blocks,u,4,v,Blocks.QUARTZ_PILLAR);
            put(blocks,u,5,v,Blocks.QUARTZ_PILLAR);
            put(blocks,u,6,v,Blocks.CHISELED_QUARTZ_BLOCK);
        }
        for(int v=8;v<=13;v++)for(int u=1;u<=5;u++) {
            if(u==1 || u==5 || v%2==0)put(blocks,u,6,v,
                    (u+v)%3==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.DARK_OAK_SLAB);
        }
        for(int v:new int[]{9,12}) {
            put(blocks,4,6,v,Blocks.DARK_OAK_SLAB);
            blocks.put(new BlockPos(4,5,v),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true));
        }
        // The open central landing stays clear between the two timber moorings.
        for(int u:new int[]{1,6}) {
            put(blocks,u,4,16,Blocks.STRIPPED_DARK_OAK_LOG);
            put(blocks,u,5,16,Blocks.LANTERN);
            blocks.put(new BlockPos(u,2,18),Blocks.CHAIN.defaultBlockState()
                    .setValue(ChainBlock.AXIS,Direction.Axis.Y));
        }
        for(int v:new int[]{7,14}) {
            put(blocks,14,4,v,Blocks.CHISELED_QUARTZ_BLOCK);
            put(blocks,14,5,v,Blocks.SMOOTH_SANDSTONE_SLAB);
        }
        put(blocks,2,4,11,Blocks.BARREL);
        put(blocks,3,4,12,Blocks.CHEST);
        put(blocks,1,4,10,Blocks.POTTED_ALLIUM);
        for(int u:new int[]{2,5,8,14}) {
            put(blocks,u,4,17,Blocks.STRIPPED_DARK_OAK_LOG);
            if(u>=8)put(blocks,u,deck(u,20)+1,20,Blocks.DARK_OAK_FENCE);
        }
        for(int v:new int[]{10,14})
            blocks.put(new BlockPos(14,2,v),Blocks.CHAIN.defaultBlockState()
                    .setValue(ChainBlock.AXIS,Direction.Axis.Z));
        for(var entry:blocks.entrySet())if(entry.getValue().is(Blocks.FLOWERING_AZALEA_LEAVES))
            entry.setValue(entry.getValue().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true));
        var cells=blocks.entrySet().stream().map(e->new SmpModels.Cell(e.getKey().getX(),
                e.getKey().getY(),e.getKey().getZ(),e.getValue())).toArray(SmpModels.Cell[]::new);
        return new SmpModels.Model(WIDTH,LENGTH,cells);
    }

    static Map<String,SmpModels.Model[]> streetFurniture() {
        var path=new ArrayList<SmpModels.Cell>();
        for(int x=0;x<3;x++)for(int z=0;z<4;z++)
            path.add(new SmpModels.Cell(x,0,z,(x==1?Blocks.SMOOTH_QUARTZ:Blocks.QUARTZ_BRICKS).defaultBlockState()));
        var post=new SmpModels.Cell[]{
                new SmpModels.Cell(0,0,0,Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState()),
                new SmpModels.Cell(0,1,0,Blocks.DIORITE_WALL.defaultBlockState()),
                new SmpModels.Cell(0,2,0,Blocks.LANTERN.defaultBlockState())
        };
        return Map.of(ROAD,turns(new SmpModels.Model(3,4,path.toArray(SmpModels.Cell[]::new))),
                LAMP,turns(new SmpModels.Model(1,1,post)));
    }

    private static SmpModels.Model[] turns(SmpModels.Model first) {
        var models=new SmpModels.Model[4];
        models[0]=first;
        for(int i=1;i<4;i++)models[i]=models[i-1].clockwise();
        return models;
    }

    private static void put(Map<BlockPos,BlockState> states,int x,int y,int z,Block block) {
        states.put(new BlockPos(x,y,z),block.defaultBlockState());
    }

    static void draw(SmpRoutes.Site site,ChunkAccess chunk) {
        if(site==null)return;
        var cp=chunk.getPos();
        if(Math.abs(cp.getMiddleBlockX()-site.x())>WIDTH/2+8 ||
                Math.abs(cp.getMiddleBlockZ()-site.z())>LENGTH/2+8)return;
        site.draw(chunk);
        for(var cell:site.model().cells()) {
            if(cell.y()!=0)continue;
            var foot=site.at(cell);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(foot)))continue;
            var supports=new ArrayList<BlockPos>();
            for(var p=foot.below();p.getY()>=FLOOR-12;p=p.below()) {
                var below=chunk.getBlockState(p);
                if(below.isFaceSturdy(chunk,p,Direction.UP)) {
                    for(var support:supports)
                        chunk.setBlockState(support,Blocks.QUARTZ_BRICKS.defaultBlockState(),false);
                    break;
                }
                if(!below.isAir() && !below.is(Blocks.WATER))break;
                supports.add(p);
            }
        }
    }
}
