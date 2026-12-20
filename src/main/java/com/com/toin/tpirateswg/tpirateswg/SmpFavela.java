package com.com.toin.tpirateswg.tpirateswg;

import java.util.concurrent.ConcurrentHashMap;
import static net.minecraft.world.level.block.Blocks.*;

/** Keep the rotated CTOV doors, wood frames, roofs, balconies and usable rooms. */
final class SmpFavela {
    private static final ConcurrentHashMap<SmpModels.Model,SmpModels.Model> WALLS=new ConcurrentHashMap<>();

    static SmpModels.Model facade(String name,SmpModels.Model model) {
        var plaster=switch(name) {
            case "loft" -> CYAN_TERRACOTTA;
            case "maps" -> LIGHT_BLUE_TERRACOTTA;
            case "duplex" -> ORANGE_TERRACOTTA;
            case "hut" -> RED_TERRACOTTA;
            case "books" -> YELLOW_TERRACOTTA;
            case "alehouse" -> LIME_TERRACOTTA;
            case "cottage" -> PINK_TERRACOTTA;
            case "hall" -> MAGENTA_TERRACOTTA;
            case "kitchen" -> WHITE_TERRACOTTA;
            case "coop" -> BROWN_TERRACOTTA;
            case "sea_books" -> GREEN_TERRACOTTA;
            default -> null;
        };
        if(plaster==null)return model;
        return WALLS.computeIfAbsent(model,m->{
            var cells=m.cells().clone();
            var walls=new java.util.HashSet<net.minecraft.core.BlockPos>();
            for(var c:cells)if(c.state().is(OAK_PLANKS))
                walls.add(new net.minecraft.core.BlockPos(c.x(),c.y(),c.z()));
            for(int n=0;n<cells.length;n++) {
                var c=cells[n];
                if(!c.state().is(OAK_PLANKS) || c.y()<1)continue;
                int edge=Math.min(Math.min(c.x(),m.width()-1-c.x()),Math.min(c.z(),m.length()-1-c.z()));
                if(edge>1) {
                    var at=new net.minecraft.core.BlockPos(c.x(),c.y(),c.z());
                    if(!(walls.contains(at.above()) && walls.contains(at.below())))continue;
                    if(walls.contains(at.north()) && walls.contains(at.south())
                            && walls.contains(at.west()) && walls.contains(at.east()))continue;
                }
                cells[n]=new SmpModels.Cell(c.x(),c.y(),c.z(),plaster.defaultBlockState());
            }
            return new SmpModels.Model(m.width(),m.length(),cells,m.terrain(),m.rows(),m.variants());
        });
    }
}
