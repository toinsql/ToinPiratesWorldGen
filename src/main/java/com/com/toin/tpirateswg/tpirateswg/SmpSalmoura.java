package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import static net.minecraft.world.level.block.Blocks.*;
import static com.com.toin.tpirateswg.tpirateswg.SmpTerrain.*;
import static com.com.toin.tpirateswg.tpirateswg.SmpTerrain.BAMBOO;

/** Salmoura's coastal settlements and food islands. All offsets are local to the site. */
final class SmpSalmoura {
    private record Lot(String model,int x,int z,int turns,int depth) {}
    // Rows face a winding high street. The entrance is at local -Z on beach models,
    // +Z on plains houses. Each lane ends at the last occupied lot.
    private static final Lot[] BEACH_HOUSES={
            new Lot("beach_center",0,29,0,0),new Lot("sea_loft",-42,24,2,0),new Lot("sea_books",-24,18,2,1),
            new Lot("villa",-12,17,2,0),new Lot("sea_pair",12,18,2,0),
            new Lot("sea_orchard",25,19,2,1),new Lot("sea_hut",37,15,2,0),
            new Lot("fishing",-38,41,0,0),new Lot("sea_hut",-23,38,0,0),
            new Lot("sea_inn",-10,42,0,0),new Lot("sea_loft",12,43,0,0),
            new Lot("villa",25,39,0,0),new Lot("sea_pair",38,34,0,0)};
    private static final Lot[] SQUARE={
            new Lot("plains_center",0,0,0,0),new Lot("hut",-42,-9,0,0),new Lot("books",-28,-15,0,0),
            new Lot("loft",-13,-14,0,0),new Lot("bandstand",0,-18,0,0),
            new Lot("duplex",15,-11,0,0),new Lot("cottage",30,-9,0,0),
            new Lot("hut",42,-14,0,0),new Lot("maps",-41,11,2,0),
            new Lot("cottage",-26,8,2,0),new Lot("hut",-14,9,2,0),
            new Lot("alehouse",16,15,0,0),new Lot("loft",31,13,2,0),
            new Lot("cottage",43,9,2,0)};
    private static final Lot[] BOWYERS={
            new Lot("plains_center",0,0,0,0),new Lot("archery",0,-16,0,0),
            new Lot("cottage",-14,-11,0,0),new Lot("hut",-26,-10,0,0),
            new Lot("books",-39,-14,0,0),new Lot("loft",14,-12,0,0),
            new Lot("hall",27,-12,0,0),new Lot("bungalow",39,-12,0,0),
            new Lot("duplex",-29,12,2,0),new Lot("lodge",-15,13,0,0),
            new Lot("maps",19,12,0,0),new Lot("villa",35,10,0,0)};
    private static final Lot[] WORKSHOP={new Lot("bard",0,-39,0,0)};
    private static final Lot[] GROVE={new Lot("orchard",0,-18,0,0)};
    private static final Lot[] HILLS={new Lot("lodge",0,-16,2,0)};
    private static final Lot[] EMPTY={};
    private static final Lot[] HARBOR={
            new Lot("beach_center",0,0,0,0), new Lot("sea_pair",-39,-14,2,0),
            new Lot("sea_books",-23,-12,2,1),new Lot("villa",-10,-11,2,0),
            new Lot("kitchen",12,-13,2,0),new Lot("sea_orchard",26,-10,2,1),
            new Lot("sea_hut",40,-12,2,0),new Lot("saw",-38,12,0,0),
            new Lot("sea_hut",-24,9,0,0),new Lot("sea_loft",-10,12,0,0),
            new Lot("sea_inn",13,12,0,0),new Lot("villa",29,10,0,0),
            new Lot("fishing",41,14,0,0)};
    // Leave a sightline down the central mole to the bell. Service doors face the quay.
    private static final Lot[] CORSAIRS={
            new Lot("sea_books",-30,-14,2,1),new Lot("sea_loft",-15,-9,2,0),
            new Lot("kitchen",5,-12,2,0),new Lot("sea_inn",20,-8,2,0),
            new Lot("sea_pair",34,-14,2,0),new Lot("villa",-26,12,0,0),
            new Lot("sea_hut",-10,9,0,0),new Lot("bungalow",17,14,0,0)};
    private static final Lot[] BLOSSOM={
            new Lot("plains_center",0,0,0,0),new Lot("sakura",-40,-12,2,0),
            new Lot("sakura",-25,-13,2,0),new Lot("books",-12,-12,0,0),
            new Lot("sakura",14,-10,2,0),new Lot("sakura",30,-14,2,0),
            new Lot("sakura",42,-9,2,0),new Lot("maps",-39,12,2,0),
            new Lot("sakura",-26,10,0,0),new Lot("loft",-13,12,2,0),
            new Lot("cottage",13,11,2,0),new Lot("sakura",27,11,0,0),
            new Lot("sakura",41,9,0,0)};
    private static Lot[] lots(int kind) {
        var region=SmpPorts.get(kind);
        if(region!=null) {
            if(region.port())return region.theme().equals("pirate")?CORSAIRS:HARBOR;
            if(region.theme().equals("sakura") || region.theme().equals("dojo"))return BLOSSOM;
            return region.town() && region.quarter()==null?SQUARE:EMPTY;
        }
        return switch(kind) {
            case RESORT -> BEACH_HOUSES;
            case BIRDS -> GROVE;
            case MAPLES -> HILLS;
            case GUITAR -> WORKSHOP;
            case ARCHERY -> BOWYERS;
            case MUSIC -> SQUARE;
            default -> EMPTY;
        };
    }

    // Signed distance from the area occupied by the actual imported models.
    // Keep natural hills, carvers and biome features outside the landing.
    static int margin(int kind,int x,int z) {
        var region=SmpPorts.get(kind);
        if(region!=null)return region.margin(x,z);
        return switch(kind) {
            case ARCHERY -> Math.min(Math.max(Math.abs(x)-46,Math.abs(z+2)-22),
                    Math.max(Math.abs(x)-9,Math.abs(z-30)-21));
            case GUITAR -> Math.min(Math.max(Math.abs(x)-8,Math.abs(z+32)-6),
                    Math.max(Math.abs(x)-4,Math.abs(z+39)-4));
            case FIELDS -> Math.max(Math.abs(x)-52,Math.abs(z-11)-50);
            case RESORT -> Math.max(Math.abs(x)-48,Math.abs(z-29)-20);
            case MUSIC -> Math.max(Math.abs(x)-49,Math.abs(z)-24);
            case MAPLES -> Integer.MAX_VALUE;
            case BIRDS -> Math.max(Math.abs(x)-11,Math.abs(z+18)-10);
            default -> Integer.MAX_VALUE;
        };
    }

    static int floor(int kind,int x,int z) {
        var region=SmpPorts.get(kind);
        if(region!=null)return region.floor();
        return switch(kind) {
            case FIELDS -> SmpFields.floor(x,z);
            case RESORT -> 80;
            case MAPLES -> 91;
            default -> 81;
        };
    }

    static boolean natural(int kind) {
        return SmpPorts.get(kind)!=null || kind==EGG || kind==BAMBOO || kind==MAPLES || kind==ROSES || kind==MEADOW || kind==GUITAR || margin(kind,0,0)!=Integer.MAX_VALUE;
    }

    static int chunkReach(NaturalIslands.Island island) {
        // A chunk corner is sqrt(8²+8²) from its sampled center. The elliptical
        // distance is 1-Lipschitz because its minor axis is the unit scale.
        var district=SmpPorts.get(island.biomeIndex());
        // A surface lake originating just outside a protected chunk can carve
        // through the mason's house. Keep one more chunk of low meadow around the lots.
        if(district!=null && district.quarter()!=null) return 24;
        return district!=null && district.amphitheatre()?12:8;
    }

    static int margin(NaturalIslands.Island i,int wx,int wz) {
        var region=SmpPorts.get(i.biomeIndex());
        if(region!=null) {
            // This terrain has no forced foundation. Avoid coastal searches during density sampling.
            if(region.routes() && region.footprint()==0 && region.theme().equals("umbrella"))return Integer.MAX_VALUE;
            return region.margin(wx-region.centerX(i),wz-region.centerZ(i));
        }
        int z=wz-i.z()-(i.biomeIndex()==GUITAR?SmpGuitarCamp.workshopOffset(i):0);
        return margin(i.biomeIndex(),wx-i.x(),z);
    }

    static double foundation(NaturalIslands.Island i,int wx,int y,int wz,double density,boolean preliminary,boolean expanded) {
        if(expanded && (i.biomeIndex()==BIRDS || i.biomeIndex()==SmpPorts.kind("ilha_do_farol")
                && SmpLighthouseTower.available()))return density;
        int distance=margin(i,wx,wz);
        if(distance>=(expanded?92:36) || y<50) return density;
        var district=SmpPorts.get(i.biomeIndex());
        double h=district==null?floor(i.biomeIndex(),wx-i.x(),wz-i.z()):district.bed(wx-i.x(),wz-i.z());
        if(expanded && district!=null && district.theme().equals("park")) {
            // Keep the slope. The ride builder puts support only under the blocks it installs.
            return density;
        }
        if(expanded && district!=null && district.id().equals("ilha_pirata")) {
            int dx=wx-district.centerX(i),dz=wz-district.centerZ(i);
            if(dz>=34)return SmpPirateCove.berthDensity(i,dx,y,dz,density,preliminary);
        }
        if(district!=null && district.theme().equals("mangrove")) {
            // Keep the piles on the mudflat. The creek widens towards the sea.
            int dx=wx-district.centerX(i), dz=wz-district.centerZ(i);
            double bank=Math.abs(dx)-10.-Math.max(0,dz)*.14
                    +3*NaturalIslands.noise(i.salt(),wx/17.,wz/19.);
            double edge=Math.max(bank,Math.max(-dz-10,dz-district.coastSetback()-26));
            double channel=(h+.5-y-Mth.clamp((dz-9.)/7.,0.,6.))/8.+(preliminary?.4:0);
            double fade=NaturalIslands.fade(Mth.clamp(edge/28.,0.,1.));
            double outer=NaturalIslands.fade(Mth.clamp((distance-4.)/56.,0.,1.));
            double rise=Math.min(22.,Math.max(0,edge)*.41);
            double hill=(h+.5+rise-y)/8.+(preliminary?.4:0);
            return Mth.lerp(fade,channel,Mth.lerp(outer,hill,density));
        }
        if(district!=null && district.amphitheatre()) {
            // Keep the original floor at the arches. A narrow seeded strand then drops
            // below sea level and blends into the submerged shelf.
            double beach=4+2*NaturalIslands.noise(i.salt(),wx/16.,wz/16.);
            double drop=Math.max(0,distance-beach);
            double shore=(h+.5-y-Math.min(32,drop*.78))/8+(preliminary?.4:0);
            if(distance<=32)return shore;
            return Mth.lerp(NaturalIslands.fade(Math.min(1,(distance-32)/32.)),shore,density);
        }
        if(district!=null && district.halfLength()>0) {
            var map=SmpModels.coastal(district.landmark(),0);
            if(map!=null && map.terrain()!=null) {
                int dx=wx-district.centerX(i),dz=wz-district.centerZ(i);
                h=district.floor()-district.depth();
                if(distance<=0) h+=map.heightAt(dx,dz);
                else h+=map.edgeHeight(dx,dz,distance)
                        +Math.min(3.,distance*.24)*NaturalIslands.noise(i.salt(),wx/13.,wz/13.);
            }
        }
        double target=(h+.5-y)/8+(preliminary?.4:0);
        if(distance<=0) return target;
        // Fade the height constraint into the existing terrain without a vertical wall.
        int x=wx-i.x(), z=wz-i.z();
        // The new scale leaves room for a wooded apron on the uphill side.
        double reach=expanded?76+15*NaturalIslands.noise(i.salt(),x/32.,z/32.)
                :28+7*NaturalIslands.noise(i.salt(),x/19.,z/19.);
        if(district!=null && (district.port() || district.layout().equals("water")) && z>80)
            reach=Math.max(24,reach-(z-80)*2);
        double curved=Math.min(1.,distance/reach);
        double blend=NaturalIslands.fade(curved);
        if(expanded) {
            double normal=Mth.lerp(blend,target/(1+blend*6),density);
            if(district!=null && district.coastSetback()>0 && !district.theme().equals("casino")) {
                int dx=Math.abs(wx-district.centerX(i)), dz=wz-district.centerZ(i);
                int setback=district.coastSetback();
                if(district.quarter()!=null && dz<8 && distance<92) {
                    // Blending 3-D cave noise straight into a level terrace can expose
                    // the roof of a cavern as a vertical escarpment. Shape the lower
                    // hillside first, then yield to the native ridge away from the lots.
                    double inland=NaturalIslands.fade(Mth.clamp((8.-dz)/58.,0.,1.));
                    double outer=NaturalIslands.fade(Mth.clamp((92.-distance)/38.,0.,1.));
                    double rise=.34+.10*NaturalIslands.noise(i.salt()^211L,wx/32.,wz/32.);
                    double shoulder=distance*rise+Math.min(3.,distance*.13)
                            *NaturalIslands.noise(i.salt()^311L,wx/12.,wz/12.);
                    double hill=(h+.5+shoulder-y)/8.+(preliminary?.4:0);
                    normal=Mth.lerp(inland*outer,normal,hill);
                }
                // The reef rises again offshore. Keep a narrow navigable channel
                // through it, tapering back into native density on both flanks.
                boolean beacon=district.theme().equals("light");
                int extension=beacon?54:28;
                if(dz>24 && dx<74 && dz<setback+extension) {
                    // Descend only in front of the settlement, retaining the adjacent headlands.
                    // Break up contours between the last house and the beach. The displacement
                    // vanishes at both ends so doors, the water line and adjoining chunks agree.
                    // Vary the lip of the slope, leaving the central approach gentle.
                    double flank=NaturalIslands.fade(Math.min(1.,dx/22.));
                    double lip=24.+flank*7.*(1.+NaturalIslands.noise(i.salt()^853L,wx/13.,i.z()/32.));
                    double t=Mth.clamp((dz-lip)/(setback-lip),0.,1.);
                    double bend=.19*NaturalIslands.noise(i.salt()^137L,wx/21.,wz/29.)
                            +.055*NaturalIslands.noise(i.salt()^719L,wx/7.,wz/11.);
                    double slope=NaturalIslands.fade(t+4*t*(1-t)*bend*(.28+.72*flank));
                    double depth=beacon?Math.min(8.,Math.max(0.,(dz-setback)*.42)):0.;
                    double shore=(h+.5-y-19*slope-depth)/8.+(preliminary?.4:0);
                    double edge=beacon?Math.max((dx-15.)/31.,(dz-setback-35.)/19.)
                            :Math.max((dx-46.)/28.,(dz-setback)/28.);
                    edge=Math.max(edge,Math.min(1.,(36.-dz)/12.));
                    return Mth.lerp(NaturalIslands.fade(Math.max(0.,edge)),shore,normal);
                }
            }
            return normal;
        }
        return Mth.lerp(blend,target,(8-7*blend)*density);
    }

    static Column terrain(NaturalIslands.Island i,int x,int z,double d) {
        long s=i.salt();
        int kind=i.biomeIndex();
        if(d<0) {
            int bed=(int)Math.max(33+NaturalIslands.noise(s,x/29.,z/29.)*2,Math.floor(62+d*.58));
            return new Column(-64,bed,STONE,bed<49?GRAVEL:SAND,WATER,false);
        }
        double n=NaturalIslands.noise(s,x/36.,z/36.);
        double detail=NaturalIslands.noise(s+71,x/13.,z/13.);
        if(kind==COCONUT) {
            double r=Math.min(92,i.radius()*.53);
            double arc=Math.sqrt(Math.max(0,1-Math.pow(1-d/r,2)));
            int top=63+(int)(arc*r*.77);
            // The tunnel meets the southern beach. The inner flesh is harvestable.
            boolean door=Math.abs(x)<=3 && z>0;
            int roof=door ? Math.max(69,top-6) : top-6;
            return new Column(-64,top,BROWN_TERRACOTTA,COARSE_DIRT,
                    WATER,false,63,roof,roof>65 ? MELON:null);
        }
        if(kind==CHEESE) {
            int top=64+(int)Math.min(31,d*1.9);
            int u=Math.floorMod(x+15,31)-15,v=Math.floorMod(z+18,37)-18;
            double hole=Math.hypot(u+3*n,v+3*detail);
            if(hole<6 && d>13) top-= (int)((6-hole)*1.6);
            boolean tunnel=Math.abs(x+5*n)<5 && z<0 || Math.abs(z+32+4*n)<5;
            int roof=tunnel?Math.max(70,top-9):top-9;
            return new Column(-64,top,STONE,YELLOW_CONCRETE,WATER,false,64,roof,
                    roof>66 && (tunnel || hole<10) ? YELLOW_TERRACOTTA:null);
        }
        throw new IllegalArgumentException("Expected a food island");
    }

    private final ChunkAccess chunk;
    private final NaturalIslands.Island island;
    private final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
    private final int originX,originZ;
    private SmpSalmoura(ChunkAccess c,NaturalIslands.Island i) {
        chunk=c;
        island=i;
        var district=SmpPorts.get(i.biomeIndex());
        originX=district!=null && district.town()?district.centerX(i):i.x();
        originZ=district!=null && district.town()?district.centerZ(i):
                i.z()+(i.biomeIndex()==GUITAR?SmpGuitarCamp.workshopOffset(i):0);
    }
    private void put(int x,int y,int z,BlockState state) {
        pos.set(x+originX,y,z+originZ);
        if(chunk.getPos().x==(pos.getX()>>4) && chunk.getPos().z==(pos.getZ()>>4))
            chunk.setBlockState(pos,state,false);
    }
    private Column ground(int x,int z) {
        return terrain(island,x,z,island.interior(x+island.x(),z+island.z()));
    }
    static void decorate(ChunkAccess c,NaturalIslands.Island i) {
        decorate(c,i,false);
    }

    static void decorate(ChunkAccess c,NaturalIslands.Island i,boolean naturalCove) {
        new SmpSalmoura(c,i).paint(naturalCove);
    }
    static int street(int k,int x) {
        return (k==RESORT ? 29:0)+(int)Math.round(2.6*Math.sin(x/8.));
    }

    // Restore the low meadow where tree origins were suppressed near the houses.
    static void lavenderEdge(ChunkAccess chunk,NaturalIslands.Island island) {
        var lavender=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(
                net.minecraft.resources.ResourceLocation.parse("biomesoplenty:lavender"));
        if(lavender.isEmpty()) return;
        var p=new BlockPos.MutableBlockPos();
        for(int u=0;u<16;u++) for(int v=0;v<16;v++) {
            int x=chunk.getPos().getBlockX(u),z=chunk.getPos().getBlockZ(v);
            int edge=margin(island,x,z);
            if(edge < -11 || Math.abs(z-island.z()-street(MUSIC,x-island.x()))<=3) continue;
            double patch=NaturalIslands.noise(island.salt(),x/6.,z/6.);
            if(edge+patch*8< -5 || Math.floorMod(Mth.getSeed(x,3,z),100)>45+patch*31) continue;
            int y=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z);
            if(y<63 || !chunk.getBlockState(p.set(x,y,z)).is(GRASS_BLOCK)) continue;
            if(chunk.getBlockState(p.set(x,y+1,z)).isAir())
                chunk.setBlockState(p,lavender.get().defaultBlockState(),false);
        }
    }

    private void village(int k,int x0,int z0) {
        boolean beach=k==RESORT || SmpPorts.get(k)!=null && SmpPorts.get(k).port();
        int y=floor(k,0,0);
        for(int x=x0;x<x0+16;x++) for(int z=z0;z<z0+16;z++) {
            if(margin(k,x,z)>0) continue;
            var district=SmpPorts.get(k);
            if(district!=null && (district.port()?z>22:z<-24))continue;
            int offset=z-street(k,x);
            long seed=Mth.getSeed(x,0,z)^island.salt();
            boolean lane=Math.abs(x)<=(beach?42:44) && Math.abs(offset)<=1;
            if(Math.abs(x)<=1 && !beach && z>=-15 && z<=15) lane=true;
            boolean square=Math.abs(x)<=6 && Math.abs(offset)<=(beach?4:5);
            boolean plot=false;
            for(var lot:lots(k)) {
                var m=SmpModels.coastal(lot.model,lot.turns);
                if(m==null) continue;
                int dx=x-lot.x+m.width()/2, dz=z-lot.z+m.length()/2;
                if(dx>=0 && dx<m.width() && dz>=0 && dz<m.length()) {
                    plot=true;
                    break;
                }
                if(Math.abs(x-lot.x)<=1 && (z-lot.z)*offset<=0) lane=true;
            }
            if(plot) continue;
            if(square || lane) {
                put(x,y,z,(beach ? (seed%4==0?SMOOTH_SANDSTONE:SANDSTONE) :
                        square ? (seed%5==0?ANDESITE:COBBLESTONE) : seed%6==0?COARSE_DIRT:DIRT_PATH).defaultBlockState());
            } else if(Math.abs(offset)==2 && Math.floorMod(x+5,15)==0 && Math.abs(x)>6) {
                put(x,y+1,z,OAK_FENCE.defaultBlockState());
                put(x,y+2,z,OAK_FENCE.defaultBlockState());
                put(x,y+3,z,LANTERN.defaultBlockState());
            } else if(Math.abs(offset)>2 && (beach && district!=null ?
                    Math.abs(x)>7 && NaturalIslands.noise(island.salt(),x/4.,z/4.)>.44 : seed%3==0)) {
                var plant=(beach ? JUNGLE_LEAVES : seed%7==0?ALLIUM:SHORT_GRASS).defaultBlockState();
                if(beach) plant=plant.setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
                if(beach || chunk.getBlockState(pos.set(originX+x,y,originZ+z)).is(GRASS_BLOCK))
                    put(x,y+1,z,plant);
            }
        }
    }

    // One deterministic candidate per patch. Inspect the rotated footprint after
    // native features, without touching adjacent chunks, trees or water.
    private static final boolean SURVEY = !System.getProperty("tpirateswg.islandsQa","").isBlank();

    static boolean outpost(ChunkAccess c,NaturalIslands.Island i,boolean landmarkOnly) {
        var cp=c.getPos();
        int k=i.biomeIndex(), x=cp.getMiddleBlockX(), z=cp.getMiddleBlockZ();
        double inland=i.interior(x,z);
        if(k==BAMBOO) {
            if(!landmarkOnly)SmpBambooNursery.grow(c,i);
            return false;
        }
        if(inland<18) return false;
        var district=SmpPorts.get(k);
        int stride=district!=null && district.habitat()!=null?district.habitat().stride():k==EGG ? 4 : 6;
        long pick=Mth.getSeed(Math.floorDiv(cp.x,stride),0,Math.floorDiv(cp.z,stride))^i.salt();
        boolean primary=Math.floorMod(cp.x,stride)==Math.floorMod(pick,stride)
                && Math.floorMod(cp.z,stride)==Math.floorMod(pick>>12,stride);
        if(!primary && (k!=SmpPorts.kind("bioma_marsh") || cp.x%2!=0 || cp.z%2!=0))return false;
        int variant=Math.floorMod(pick>>24,3);
        String name=switch(k) {
            case FIELDS -> variant==0 ? "coop" : variant==1 ? "apiary" : "hut";
            case RESORT -> inland<90 ? "fishing" : variant==0 ? "sea_hut" : "bungalow";
            case MUSIC -> variant==0 ? "bandstand" : variant==1 ? "bard" : "apiary";
            case BIRDS -> variant==0 ? "wood_camp" : "sea_orchard";
            case BAMBOO -> variant==0 ? "garden_ruin" : "wood_camp";
            case MAPLES -> null;
            case EGG -> variant==0 ? "picnic" : "coop";
            case ARCHERY -> variant==0 ? "archery" : variant==1 ? "wood_camp" : "coop";
            case GUITAR -> variant==0 ? "bard" : "wood_camp";
            case ROSES -> variant==0 ? "bandstand" : variant==1 ? "apiary" : "picnic";
            case MEADOW -> variant==0 ? "picnic" : "garden_ruin";
            default -> SmpPorts.get(k)==null ? null : SmpPorts.get(k).post(pick,inland);
        };
        if(name==null || landmarkOnly && (district==null || !name.equals(district.landmark()))) return false;
        boolean lavenderApiary = k == SmpPorts.kind("bioma_lavender_field") && name.equals("apiary");
        if (lavenderApiary || district != null && district.searchClearing()) {
            int turn=Math.floorMod((int)(pick>>32),4);
            if(placeClearing(c,i,new SmpClearings.Site(name,cp,0,turn)))return true;
            return k==SmpPorts.kind("bioma_marsh") && SmpMarshFishing.place(c,name,turn);
        }
        var m=SmpModels.coastal(name,(int)(pick>>32));
        if(m==null || m.width()>14 || m.length()>14) return false;
        // Search within this chunk only. A tree at the chosen centre need not
        // exclude a neighbouring opening, but never cut its trunk or canopy.
        for(int n=0;n<5;n++) {
            int u=x+(n==0?0:n%2==1?-2:2);
            int v=z+(n==0?0:n<3?-2:2);
            int left=u-m.width()/2,north=v-m.length()/2;
            if(left<=cp.getMinBlockX() || north<=cp.getMinBlockZ()
                    || left+m.width()>cp.getMaxBlockX() || north+m.length()>cp.getMaxBlockZ()) continue;
            if(tryOutpost(c,i,k,u,v,name,variant,m)) return true;
        }
        return false;
    }

    static boolean placeClearing(ChunkAccess c,NaturalIslands.Island i,SmpClearings.Site site) {
        return placeClearing(c,i,site,null);
    }

    static boolean placeClearing(ChunkAccess c,NaturalIslands.Island i,SmpClearings.Site site,
                                 java.util.function.Consumer<SmpRoutes.Site> onPlacement) {
        var cp=c.getPos();
        if(!cp.equals(site.chunk()))return false;
        if (i.biomeIndex() == SmpPorts.kind("ilha_do_mangue"))
            return SmpMangroveLanding.placeBank(c,site);
        for(int turn=0;turn<4;turn++) {
            int rotation=(turn+site.turn())%4;
            var m=SmpEggPasture.model(site.model(),rotation);
            if(m==null)continue;
            for(int r=0;r<=6;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++) {
                if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
                int x=cp.getMiddleBlockX()+dx,z=cp.getMiddleBlockZ()+dz;
                int left=x-m.width()/2,north=z-m.length()/2;
                int rim=i.biomeIndex()==GUITAR || site.model().equals("sea_pair") && i.biomeIndex()==SmpPorts.kind("ilha_do_farol")?0:1;
                if(left<cp.getMinBlockX()+rim || north<cp.getMinBlockZ()+rim
                        || left+m.width()+rim>cp.getMaxBlockX()+1 || north+m.length()+rim>cp.getMaxBlockZ()+1)continue;
                if(i.biomeIndex()==MEADOW) {
                    if(tryOutpost(c,i,MEADOW,x,z,site.model(),2,m,rotation,onPlacement))return true;
                    continue;
                }
                if(tryOutpost(c,i,i.biomeIndex(),x,z,site.model(),0,m,rotation,onPlacement)) {
                    if(i.biomeIndex()==ROSES)return true;
                    if(i.biomeIndex()==GUITAR)return true;
                    if(SURVEY)com.mojang.logging.LogUtils.getLogger().warn(
                            "SMP clearing {} {} turn={} x={} z={}",i.biomeIndex()==EGG?"ilha_do_ovo":SmpPorts.get(i.biomeIndex()).id(),site.model(),rotation,x,z);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean tryOutpost(ChunkAccess c,NaturalIslands.Island i,int k,int x,int z,
                                      String name,int variant,SmpModels.Model m) {
        return tryOutpost(c,i,k,x,z,name,variant,m,0,null);
    }

    private static boolean tryOutpost(ChunkAccess c,NaturalIslands.Island i,int k,int x,int z,
                                      String name,int variant,SmpModels.Model m,int turn,
                                      java.util.function.Consumer<SmpRoutes.Site> onPlacement) {
        int left=x-m.width()/2, north=z-m.length()/2;
        var p=new BlockPos.MutableBlockPos();
        boolean checkVoxels=k==GUITAR && name.equals("wood_camp");
        int lo=320,hi=-64;
        boolean fishing=k==SmpPorts.kind("ilha_pirata") && name.equals("fishing");
        boolean extraDiscovery=SmpRepeatBiomes.extra(name);
        boolean exactCanopy=extraDiscovery || checkVoxels || fishing || k==SmpPorts.kind("bioma_marsh")
                || k==SmpPorts.kind("ilha_do_cassino") && (name.equals("bard") || name.equals("bandstand"));
        var columns=new java.util.BitSet(m.width()*m.length());
        for(var cell:m.cells())if(!cell.state().isAir())columns.set(cell.z()*m.width()+cell.x());
        if(columns.isEmpty())return false;
        for(int a=columns.nextSetBit(0);a>=0;a=columns.nextSetBit(a+1)) {
            int u=left+a%m.width(),v=north+a/m.width();
            int h=c.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,u,v);
            while(h>62) {
                var cover=c.getBlockState(p.set(u,h,v));
                if(!cover.getFluidState().isEmpty() || cover.is(net.minecraft.tags.BlockTags.LEAVES)
                        || cover.is(net.minecraft.tags.BlockTags.LOGS)) {
                    if(!exactCanopy || !cover.getFluidState().isEmpty())return false;
                    h--;
                    continue;
                }
                if(!(cover.canBeReplaced() || cover.is(net.minecraft.tags.BlockTags.FLOWERS)
                        || cover.getBlock() instanceof net.minecraft.world.level.block.BushBlock)) break;
                h--;
            }
            var soil=c.getBlockState(p.set(u,h,v));
            var profile=SmpPorts.get(k);
            boolean local=profile!=null && profile.outpostSoils()!=null && profile.outpostSoils().contains(
                    net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(soil.getBlock()).toString());
            var soilKey=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(soil.getBlock());
            boolean mapleSoil=k==MAPLES && soilKey.getNamespace().equals("regions_unexplored")
                    && java.util.Set.of("silt_dirt","silt_grass_block","silt_podzol").contains(soilKey.getPath());
            boolean beach=(fishing || k==SmpPorts.kind("ilha_pirata")
                    && (name.equals("tent") || name.equals("pirata_bote") || name.equals("pirata_facho")))
                    && soil.is(net.minecraft.tags.BlockTags.SAND);
            boolean rock=k==SmpPorts.kind("ilha_do_cassino") && name.equals("bard")
                    && soil.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD);
            boolean forest=k==SmpPorts.kind("ilha_real_dominada") && SmpRealDominadaLanding.forestSoil(soil);
            boolean shipyard=k==SmpPorts.kind(SmpShipyardSite.ID) && SmpShipyardSite.isMeadowSoil(soil);
            if(h<63 || !(soil.is(net.minecraft.tags.BlockTags.DIRT) || k==RESORT && soil.is(SAND) || local || mapleSoil || beach || rock || forest || shipyard))return false;
            lo=Math.min(lo,h);
            hi=Math.max(hi,h);
            if(hi-lo>1) return false;
        }
        // The taiga lodge's door faces inward. Follow its rotated normal out to
        // the first two cells beyond the eaves. A blocked exit rejects this fit.
        if(name.equals("fox_lodge") && k==SmpPorts.kind("bioma_woodland")) {
            for(var cell:m.cells()) {
                if(cell.y()!=1 || !(cell.state().getBlock() instanceof net.minecraft.world.level.block.DoorBlock))continue;
                var axis=cell.state().getValue(net.minecraft.world.level.block.DoorBlock.FACING);
                var out=axis.getAxis().isHorizontal() && axis.getStepX()!=0
                        ? (cell.x()<m.width()/2?net.minecraft.core.Direction.WEST:net.minecraft.core.Direction.EAST)
                        : (cell.z()<m.length()/2?net.minecraft.core.Direction.NORTH:net.minecraft.core.Direction.SOUTH);
                var door=new BlockPos(left+cell.x(),hi,north+cell.z());
                int previous=hi;
                for(int step=1;step<=4;step++) {
                    var foot=door.relative(out,step);
                    if(!c.getPos().equals(new net.minecraft.world.level.ChunkPos(foot)))return false;
                    int ground=c.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,
                            foot.getX()&15,foot.getZ()&15);
                    var soil=c.getBlockState(foot.atY(ground));
                    if(Math.abs(ground-previous)>1 || !soil.isSolid())return false;
                    int walk=step<=2?hi:ground;
                    for(int dy=1;dy<=2;dy++) {
                        var head=c.getBlockState(foot.atY(walk+dy));
                        if(!head.getFluidState().isEmpty() || !head.isAir() && !head.canBeReplaced())return false;
                    }
                    previous=walk;
                }
            }
        }
        // A foundation can rest on a one-block step. Never level the site.
        int floor=hi;
        if(k==SmpPorts.kind("bioma_marsh") && !extraDiscovery && !SmpMarshFishing.touchesChannel(c,left,north,m,floor))
            return false;
        // Match the turf in the imported CTOV profiles, including the pond bed.
        int buried=switch(name) {
            case "tide_fisher", "sea_orchard" -> 1;
            default -> 0;
        };
        boolean savanna=k==SmpPorts.kind("bioma_baobab_savanna")
                && (name.equals("savanna_shelter") || name.equals("savanna_fold"));
        if(savanna) {
            for(var cell:m.cells()) {
                int u=left+cell.x(),v=north+cell.z();
                if(cell.y()==1 && !cell.state().isAir() && !c.getBlockState(p.set(u,floor,v)).isSolid())return false;
                if(cell.y()!=0)continue;
                var state=cell.state();
                if(state.is(WATER)) {
                    // The stock pond must not leak through a one-block drop at the rim.
                    if(!c.getBlockState(p.set(u,floor-1,v)).isSolid())return false;
                    for(var direction:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                        int nx=u+direction.getStepX(),nz=v+direction.getStepZ();
                        if(!c.getPos().equals(new net.minecraft.world.level.ChunkPos(nx,nz))
                                || !c.getBlockState(p.set(nx,floor,nz)).isSolid())return false;
                    }
                }
                if(state.is(STONE_BRICKS) && !c.getBlockState(p.set(u,floor-1,v)).isSolid())return false;
            }
        }
        if(k==SmpPorts.kind("ilha_das_estacoes") && !SmpSeasonCamp.hasOpenApproach(c,left,floor,north,name,m))
            return false;
        var placed=new SmpModels.Placement(m,x,floor-buried,z);
        if(!SmpOutpostGuard.canFitRange(c,k,name,placed,turn))return false;
        // An overhanging crown is harmless when every occupied voxel clears it.
        if (k == SmpPorts.kind("bioma_lavender_field") && name.equals("apiary")
                && !SmpLavenderApiary.hasAccess(c, placed, m)) return false;
        if(exactCanopy) {
            for(var cell:m.cells()) {
                if(cell.state().isAir())continue;
                var old=c.getBlockState(p.set(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z()));
                if(old.is(net.minecraft.tags.BlockTags.LEAVES) || old.is(net.minecraft.tags.BlockTags.LOGS))
                    return false;
            }
        }
        if(checkVoxels || extraDiscovery) {
            for(var cell:m.cells()) {
                if(cell.state().isAir())continue;
                var old=c.getBlockState(p.set(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z()));
                if(!old.getFluidState().isEmpty() || old.is(net.minecraft.tags.BlockTags.LOGS)
                        || old.is(net.minecraft.tags.BlockTags.LEAVES)
                        || cell.y()>0 && !old.isAir() && !old.canBeReplaced())return false;
            }
        }
        for(var cell:m.cells()) {
            if(cell.state().isAir())continue;
            // The CTOV grass border is source terrain, not part of the acacia shelter.
            if(savanna && cell.y()==0 && (cell.state().is(GRASS_BLOCK) || cell.state().is(DIRT)))continue;
            c.setBlockState(p.set(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z()),cell.state(),false);
        }
        if(k==SmpPorts.kind("ilha_das_estacoes"))SmpSeasonCamp.lightPost(c,placed,m,name);
        if(k==ROSES && c instanceof net.minecraft.world.level.chunk.ProtoChunk
                && (name.equals("bandstand") || name.equals("picnic"))) {
            boolean concert=name.equals("bandstand");
            // Keep the two seats and the original jukebox free. Light the post under
            // the corner flowerpot, and the place where guests open the basket.
            for(var cell:m.cells()) {
                if(!cell.state().is(concert?POTTED_PINK_TULIP:BARREL))continue;
                var foot=new BlockPos(placed.x+cell.x(),placed.y+cell.y()-1,placed.z+cell.z());
                var old=c.getBlockState(foot);
                if(old.is(OAK_LOG) || old.is(GRASS_BLOCK) || old.is(OAK_PLANKS))
                    c.setBlockState(foot,SHROOMLIGHT.defaultBlockState(),false);
            }
            for(var cell:m.cells()) {
                if(!cell.state().is(concert?CHEST:BARREL))continue;
                var at=new BlockPos(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z());
                if(!c.getBlockState(at.above()).isAir())continue;
                var tag=new net.minecraft.nbt.CompoundTag();
                tag.putString("id",concert?"minecraft:chest":"minecraft:barrel");
                tag.putInt("x",at.getX());
                tag.putInt("y",at.getY());
                tag.putInt("z",at.getZ());
                tag.putString("LootTable","tpirateswg:chests/ilha_do_amor_"+(concert?"coreto":"cesta"));
                tag.putLong("LootTableSeed",i.salt()^at.asLong());
                c.setBlockEntityNbt(tag);
                break;
            }
        }
        var region=SmpPorts.get(k);
        if(k==GUITAR && name.equals("wood_camp"))SmpGuitarCamp.strings(c,i,placed,m);
        if(region!=null && region.habitat()!=null && c instanceof net.minecraft.world.level.chunk.ProtoChunk) {
            // Only existing storage, one rolled cache per structure.
            for(var cell:m.cells()) {
                if(!cell.state().is(CHEST) && !cell.state().is(BARREL))continue;
                var at=new BlockPos(placed.x+cell.x(),placed.y+cell.y(),placed.z+cell.z());
                if(!c.getPos().equals(new net.minecraft.world.level.ChunkPos(at)))continue;
                var tag=new net.minecraft.nbt.CompoundTag();
                tag.putString("id",cell.state().is(CHEST)?"minecraft:chest":"minecraft:barrel");
                tag.putInt("x",at.getX());
                tag.putInt("y",at.getY());
                tag.putInt("z",at.getZ());
                tag.putString("LootTable",region.habitat().loot());
                tag.putLong("LootTableSeed",i.salt()^at.asLong());
                c.setBlockEntityNbt(tag);
                break;
            }
        }
        if(SURVEY) com.mojang.logging.LogUtils.getLogger().warn(
                "SMP outpost center={},{} piece={} pos={},{},{} rise={}",i.x(),i.z(),name,x,placed.y,z,hi-lo);
        // Rare, recoverable flower treasure hidden beneath the smallest ruin.
        if(k==MEADOW && name.equals("garden_ruin") && variant==2) {
            // The intact cobble nearest the centre is sometimes under a slab after rotation.
            // A lit amber pane takes only the existing, exposed paving cell.
            for(var stone:m.cells()) {
                if(stone.y()!=0 || !stone.state().is(COBBLESTONE))continue;
                int u=placed.x+stone.x(),v=placed.z+stone.z();
                if(!c.getBlockState(p.set(u,floor+1,v)).isAir())continue;
                var bed=c.getBlockState(p.set(u,floor-1,v));
                if(!bed.is(net.minecraft.tags.BlockTags.DIRT) && !bed.is(STONE))continue;
                // The amber pane is the clue and the cover of the single buried chest.
                var treasure=p.immutable();
                if(!(c instanceof net.minecraft.world.level.chunk.ProtoChunk))continue;
                c.setBlockState(treasure,CHEST.defaultBlockState(),false);
                var tag=new net.minecraft.nbt.CompoundTag();
                tag.putString("id","minecraft:chest");
                tag.putInt("x",treasure.getX());
                tag.putInt("y",treasure.getY());
                tag.putInt("z",treasure.getZ());
                tag.putString("LootTable","tpirateswg:chests/ilha_linda_tesouro");
                tag.putLong("LootTableSeed",i.salt()^treasure.asLong());
                c.setBlockEntityNbt(tag);
                var under=treasure.below();
                var soil=c.getBlockState(under);
                if(soil.is(net.minecraft.tags.BlockTags.DIRT) || soil.is(STONE))
                    c.setBlockState(under,OCHRE_FROGLIGHT.defaultBlockState(),false);
                c.setBlockState(p.set(u,floor,v),YELLOW_STAINED_GLASS.defaultBlockState(),false);
                break;
            }
        }
        SmpOutpostGuard.reserve(c,k,name,placed,turn);
        if(onPlacement!=null)onPlacement.accept(new SmpRoutes.Site(name,x,placed.y,z,turn,m));
        return true;
    }

    private void paint(boolean naturalCove) {
        int k=island.biomeIndex();
        int x0=chunk.getPos().getMinBlockX()-originX,z0=chunk.getPos().getMinBlockZ()-originZ;
        if(k==COCONUT || k==CHEESE) {
            int floor=k==CHEESE?64:63;
            for(int x=x0;x<x0+16;x++) for(int z=z0;z<z0+16;z++) {
                var g=ground(x,z);
                if(g.lining()==null) continue;
                if(x%12==0 && z%12==0) put(x,floor,z,SHROOMLIGHT.defaultBlockState());
                else if(k==COCONUT && Math.hypot(x,z)<9) put(x,floor,z,SMOOTH_SANDSTONE.defaultBlockState());
                else if(k==CHEESE && x%7==0 && z%7==0) put(x,floor+1,z,CAKE.defaultBlockState());
            }
            if(k==COCONUT) put(0,64,0,CAKE.defaultBlockState());
            return;
        }
        if(margin(island,chunk.getPos().getMiddleBlockX(),chunk.getPos().getMiddleBlockZ())>chunkReach(island)) return;
        if(k==GUITAR) {
            int y=floor(k,0,-32);
            // The CTOV bard stall opens south. Keep both approaches free to play notes.
            for(int x=-7;x<=7;x++) for(int z=-35;z<=-27;z++) {
                int dz=z+32;
                if(Math.abs(x)>7-Math.max(0,Math.abs(dz)-2)*2) continue;
                boolean line=Math.abs(x)%2==1 && Math.abs(x)<=5 && dz<=2;
                put(x,y,z,(line ? BIRCH_PLANKS : SPRUCE_PLANKS).defaultBlockState());
            }
            for(int side:new int[]{-1,1}) {
                for(int z:new int[]{-34,-30}) {
                    int x=side*7;
                    put(x,y+1,z,OAK_LOG.defaultBlockState());
                    put(x,y+2,z,LANTERN.defaultBlockState());
                }
                put(side*2,y+1,-28,OAK_LOG.defaultBlockState());
                put(side*2,y+2,-28,LANTERN.defaultBlockState());
            }
            // A low veranda faces the sound hole while keeping access to all six notes.
            for(int x=-5;x<=5;x++)put(x,y,-27,SPRUCE_PLANKS.defaultBlockState());
            for(int x=-3;x<=3;x++)put(x,y,-26,SPRUCE_PLANKS.defaultBlockState());
            for(int side:new int[]{-1,1}) {
                int x=side*5;
                put(x,y+1,-27,SPRUCE_STAIRS.defaultBlockState().setValue(
                        net.minecraft.world.level.block.StairBlock.FACING,net.minecraft.core.Direction.NORTH));
                put(x,y+1,-28,STRIPPED_SPRUCE_LOG.defaultBlockState());
                put(x,y+2,-28,LANTERN.defaultBlockState());
            }
            for (int n=0;n<6;n++) {
                int x=n*2-5;
                put(x,y,-32,WHITE_WOOL.defaultBlockState());
                put(x,y+1,-32,NOTE_BLOCK.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.NoteBlock.INSTRUMENT,
                                net.minecraft.world.level.block.state.properties.NoteBlockInstrument.GUITAR)
                        .setValue(net.minecraft.world.level.block.NoteBlock.NOTE,SmpMarket.pitch(n)-1-n%3));
            }
        }
        var region=SmpPorts.get(k);
        if(region!=null && (region.quarter()!=null || region.theme().equals("casino"))) {
            region.draw(chunk,island);
            return;
        }
        if(k==MUSIC || k==RESORT || k==ARCHERY || region!=null && region.town()) village(k,x0,z0);
        if(region!=null)region.draw(chunk,island,naturalCove);
        if(k==ARCHERY) {
            // Three sightlines from a shared firing line, with a wool backstop and hit light.
            int y=floor(k,0,0);
            for(int lane=0;lane<3;lane++) {
                int x=(lane-1)*6,z=28+lane*10;
                for(int dx=-1;dx<=1;dx++) {
                    put(x+dx,y,16,WHITE_WOOL.defaultBlockState());
                    for(int h=1;h<=3;h++) {
                        put(x+dx,y+h,z,dx==0 && h==2 ? TARGET.defaultBlockState() : HAY_BLOCK.defaultBlockState());
                        put(x+dx,y+h,z+1,RED_WOOL.defaultBlockState());
                    }
                }
                put(x,y+3,z,REDSTONE_LAMP.defaultBlockState());
                for(int u=17;u<z;u++) put(x,y+1,u,AIR.defaultBlockState());
            }
        }
        if(naturalCove && region!=null
                && region.theme().equals("pirate"))return;
        for(var lot:lots(k)) {
            var m=SmpModels.coastal(lot.model,lot.turns);
            if(m!=null) new SmpModels.Placement(m,originX+lot.x,floor(k,lot.x,lot.z)-lot.depth,
                    originZ+lot.z).draw(chunk,pos);
        }
        if(k==MUSIC) {
            for(int x:new int[]{-4,4}) for(int z=10;z<=17;z++)
                put(x, floor(k,x,z)+1,z,NOTE_BLOCK.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.NoteBlock.NOTE,(x<0?0:12)+z-10));
        }
    }
}
