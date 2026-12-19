package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import static net.minecraft.world.level.block.Blocks.*;

/** One immutable catalogue for the additional Salmoura sites, exclusive to chart 2. */
record SmpPorts(String id, int kind, String theme, String layout, String landmark,
                List<String> outposts, List<String> trade, double spread, int footprint, int depth, int halfLength, List<Integer> market, String marketBlock, int coastSetback, boolean uniqueClearings, List<SmpFleet.Vessel> fleet, List<Plot> quarter, List<Resident> residents, Set<String> outpostSoils, Habitat habitat, boolean searchClearing, Streets streets) {
    record Streets(String road, String lamp, int lampSpacing, int innerRadius, int outerRadius,
                   int branches, String counterSite, Set<String> aboveGround, boolean faceNetwork) {
        Streets {
            aboveGround=aboveGround==null?Set.of():Set.copyOf(aboveGround);
        }
    }
    record Habitat(int stride,int shore,String coastal,String loot,List<String> canopy,int cover,int inland,boolean reserveLandmark) {}
    record Plot(String model,int x,int z,int turn) {}
    record Resident(String lot,int dx,int dy,int dz,boolean guard) {}
    // Existing prototypes only. Remove each id when its own settlement is ready.
    private static final Set<String> LEGACY_TOWNS=Set.of(
            "ilha_dos_homens","ilha_pirata","ilha_do_cassino",
            "ilha_da_favela","ilha_da_grecia","ilha_do_japao","ilha_dos_espadachins",
            "ilha_do_guarda_chuva");

    // Independent of model names, ordering, translation, reflection and rotation.
    static Set<List<String>> layouts(List<Plot> plots) {
        var result=new HashSet<List<String>>();
        for(int transform=0;transform<8;transform++) {
            int t=transform;
            int sx=(t&1)==0?1:-1, sz=(t&2)==0?1:-1;
            long minX=plots.stream().mapToLong(l->(long)sx*l.x).min().orElseThrow();
            long minZ=plots.stream().mapToLong(l->(long)sz*l.z).min().orElseThrow();
            result.add(plots.stream().map(l->{
                long x=(long)sx*l.x-minX, z=(long)sz*l.z-minZ;
                return t<4?x+","+z:z+","+x;
            }).sorted().toList());
        }
        return result;
    }
    private static final Map<Integer,SmpPorts> INDEX=new HashMap<>();
    private static final Map<String,Integer> IDS=new HashMap<>();
    static {
        // Only old catalogs select these two kinds. Their town and population stay unchanged.
        try(var legacy=new InputStreamReader(Objects.requireNonNull(SmpPorts.class.getResourceAsStream(
                "/data/tpirateswg/legacy_courts.json")),StandardCharsets.UTF_8)) {
            for(var p:new Gson().fromJson(legacy,SmpPorts[].class)) {
                if (INDEX.put(p.kind,p)!=null) throw new IllegalArgumentException(p.id);
            }
        } catch(java.io.IOException e) {throw new ExceptionInInitializerError(e);}
        try(var in=new InputStreamReader(Objects.requireNonNull(SmpPorts.class.getResourceAsStream(
                "/data/tpirateswg/salmoura.json")),StandardCharsets.UTF_8)) {
            var layouts=new HashMap<Set<List<String>>,String>();
            for(var p:new Gson().fromJson(in,SmpPorts[].class)) {
                if(p.repeat() && (p.habitat==null || p.habitat.stride<2 || p.habitat.shore<18
                        || !p.outposts.contains(p.habitat.coastal) || p.outposts.size()!=2
                        || !ResourceLocation.parse(p.habitat.loot).getNamespace().equals("tpirateswg")))
                    throw new IllegalArgumentException("Invalid habitat "+p.id);
                if(p.stilts()) {
                    if(!p.id.equals("ilha_dos_peixes") || p.coastSetback<36 || p.outposts.size()!=1
                            || p.streets==null || !p.landmark.equals(p.streets.counterSite)
                            || p.landmark.equals(p.outposts.getFirst()) || p.marketBlock==null)
                        throw new IllegalArgumentException("Invalid channel "+p.id);
                } else if(p.routes()) {
                    var streets=p.streets;
                    if(streets==null || streets.road==null || streets.lamp==null
                            || streets.innerRadius<8 || streets.outerRadius<streets.innerRadius
                            || streets.outerRadius>80 || streets.branches<1 || streets.branches>12
                            || streets.lampSpacing<6 || !p.outposts.contains(streets.counterSite)
                            || !p.outposts.containsAll(streets.aboveGround))
                        throw new IllegalArgumentException("Invalid street layout "+p.id);
                }
                if(p.town() && p.quarter==null && !LEGACY_TOWNS.contains(p.id))
                    throw new IllegalArgumentException("Missing island-specific settlement in "+p.id);
                if (p.quarter!=null && (!"town".equals(p.layout) || p.market==null || p.quarter.isEmpty()
                        || p.quarter.stream().anyMatch(lot->lot.model==null || lot.model.isBlank() || lot.turn<0 || lot.turn>3)
                        || p.quarter.stream().map(Plot::model).distinct().count()!=p.quarter.size()))
                    throw new IllegalArgumentException("Incomplete or duplicate lots in "+p.id);
                if(p.residents!=null) {
                    if(p.quarter==null || new HashSet<>(p.residents).size()!=p.residents.size())
                        throw new IllegalArgumentException("Invalid population in "+p.id);
                    for(var r:p.residents) if(p.quarter.stream().noneMatch(l->l.model.equals(r.lot)))
                        throw new IllegalArgumentException("Unknown resident lot "+r.lot);
                }
                if(p.quarter!=null) {
                    var previous=layouts.putIfAbsent(layouts(p.quarter),p.id);
                    if(previous!=null) throw new IllegalArgumentException("Repeated settlement in "+previous+" and "+p.id);
                }
                if (p.fleet!=null && (!p.uniqueClearings || p.coastSetback<=0 || p.fleet.size()!=2
                        || p.fleet.stream().map(SmpFleet.Vessel::model).distinct().count()!=p.fleet.size()
                        || p.fleet.stream().anyMatch(v->v.model()==null || v.draft()<1 || v.minDepth()<=v.draft()
                                || v.distance()<1 || v.distance()+p.coastSetback>130)))
                    throw new IllegalArgumentException("Invalid fleet for "+p.id);
                if(p.uniqueClearings && (p.repeat() && !p.searchClearing || new HashSet<>(p.outposts).size()!=p.outposts.size())
                        || p.kind>-30 || INDEX.put(p.kind,p)!=null || IDS.put(p.id,p.kind)!=null
                        || (p.amphitheatre() ? !p.outposts.isEmpty() || SmpEncounters.required(p.id)!=0 : p.outposts.isEmpty() == (SmpEncounters.required(p.id)==0)) || p.trade.size()!=(p.repeat()?0:8))
                    throw new IllegalArgumentException(p.id);
            }
        } catch(java.io.IOException e) {throw new ExceptionInInitializerError(e);}
    }
    static int kind(String id){return IDS.getOrDefault(id,0);}
    static SmpPorts get(int k){return k<=-30?INDEX.get(k):null;}
    Block counterBlock() {
        return marketBlock==null ? FLETCHING_TABLE :
                BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(marketBlock)).orElseThrow();
    }
    boolean amphitheatre(){return layout.equals("amphitheatre");}
    boolean repeat(){return layout.equals("repeat");}
    boolean port(){return layout.equals("port");}
    boolean stilts(){return layout.equals("stilts");}
    boolean routes(){return layout.equals("routes") || stilts();}
    boolean town(){return layout.equals("town") || port();}
    int floor(){return amphitheatre()||port()||layout.equals("water")?65:theme.equals("mangrove")?61:80;}
    // Project a district into the inner part of this specific island. No shared
    // mutable coordinates: terrain, gameplay and cameras must agree on the offset.
    int centerX(NaturalIslands.Island i) {return coastSetback>0?coastalSite(i).x:i.x()+offset(i,i.salt());}
    int centerZ(NaturalIslands.Island i) {
        if(theme.equals("umbrella") && routes())return SmpUmbrella.shore(i,centerX(i));
        return coastSetback>0?coastalSite(i).z:i.z()+offset(i,i.salt()>>>32);
    }

    private record Terrace(NaturalIslands.Island site,int x,int z) {}
    // Density sampling revisits a site many times. Cache only the last immutable result per worker.
    private static final ThreadLocal<Terrace> LAST_COAST=new ThreadLocal<>();
    private Terrace coastalSite(NaturalIslands.Island i) {
        var last=LAST_COAST.get();
        if(last!=null && last.site.equals(i))return last;
        int span=(int)(i.radius()*spread);
        Terrace chosen=searchTerrace(i,span,16);
        // A narrow cove can fall between the coarse samples. Search along the
        // wider southern arc before falling back to sheltered inland ground.
        if(chosen==null)chosen=searchTerrace(i,(int)(i.radius()*.65),256);
        if(chosen==null) {
            chosen=new Terrace(i,i.x(),i.z()+(int)(i.radius()*.5));
            com.mojang.logging.LogUtils.getLogger().error("SMP inland fallback {} {}",id,i.salt());
        }
        LAST_COAST.set(chosen);
        return chosen;
    }
    private Terrace searchTerrace(NaturalIslands.Island i,int span,int steps) {
        Terrace chosen=null;
        double best=Double.POSITIVE_INFINITY;
        for(int n=0;n<=steps;n++) {
            int x=i.x()-span+2*span*n/steps;
            int low=i.z(), high=i.z()+(int)i.radius()+151;
            while(high-low>1) {
                int mid=low+(high-low)/2;
                if(i.interior(x,mid)>0)low=mid;
                else high=mid;
            }
            int z=low-coastSetback;
            // Reject narrow spurs. Both wings must sit on land and the channel must face open sea.
            double score=0;
            for(int dx=-56;dx<=56;dx+=14) {
                double inland=i.interior(x+dx,z+24);
                if(inland<10 || i.interior(x+dx,z-75)<15) {score=Double.POSITIVE_INFINITY;break;}
                score+=Math.abs(inland-(coastSetback-24));
                if(Math.abs(dx)<=28 && i.interior(x+dx,high+36)>0)score+=200;
            }
            if(score<best) {
                chosen=new Terrace(i,x,z);
                best=score;
            }
        }
        return chosen;
    }
    private int offset(NaturalIslands.Island i,long bits) {
        int radius=(int)(i.radius()*spread);
        return radius==0?0:Math.floorMod((int)bits,2*radius+1)-radius;
    }
    int margin(int x,int z) {
        if(amphitheatre())return (int)Math.ceil(rim(x,z));
        if(halfLength>0) return Math.max(Math.abs(x)-footprint,Math.abs(z)-halfLength);
        if(footprint>0) return (int)Math.ceil(Math.hypot(x,z))-footprint;
        if(repeat() || routes()) return Integer.MAX_VALUE;
        if(port() || layout.equals("water")) {
            int quay=Math.max(Math.abs(x)-(theme.equals("galley")?25:22),Math.abs(z-54)-26);
            int village=Math.max(Math.abs(x)-(port()?51:theme.equals("galley")?9:21),
                    Math.abs(z-2)-(port()?31:27));
            return Math.min(village,quay);
        }
        if(quarter!=null) return Math.min(Math.max(Math.abs(x)-50,Math.abs(z+5)-29),
                Math.max(Math.abs(x)-26,Math.abs(z+49)-25));
        if(town()) return Math.min(Math.max(Math.abs(x)-50,Math.abs(z)-24),
                Math.max(Math.abs(x)-26,Math.abs(z+49)-25));
        int radius=switch(theme) {
            case "light" -> 27;
            case "mangrove" -> 12;
            case "seasons" -> 9;
            default -> 24;
        };
        return Math.max(Math.abs(x)-radius,Math.abs(z)-radius);
    }
    // Match the dredged bed at the quay, opening the southern mouth into the natural bay.
    int bed(int x,int z) {
        if(!(port() || layout.equals("water")) || z<66) return floor();
        int width=(theme.equals("galley")?21:18)+Math.max(0,z-80)/3;
        int depth=Math.min(12,Math.min(z-66,2*(width+6-Math.abs(x))));
        return floor()-Math.max(0,depth);
    }
    // The arena itself is the island. Its axes come from the selected template.
    private double rim(double x,double z) {
        return footprint*(Math.hypot(x/footprint,z/halfLength)-1);
    }
    double edge(double x,double z,double r,double d,double noise) {
        if(amphitheatre())return 7+noise*3-rim(x,z);
        double theta=Math.atan2(x,z);
        double shore=r*(.90+.064*Math.cos((3+Math.floorMod(kind,5))*theta+kind)
                +.033*Math.sin(2*theta-kind))-d+noise*20;
        if(port() || layout.equals("water")) {
            // Leave an open approach from the south, widening into the ocean.
            double bay=Math.max(39-z,Math.abs(x)-36-.45*Math.max(0,z-39));
            shore=Math.min(shore,bay);
        }
        return shore;
    }
    String post(long pick,double inland) {
        if(habitat==null)return post(pick);
        // The transition is irregular. Leave occasional discoveries across the boundary.
        boolean coast=inland<habitat.shore+Math.floorMod(pick>>32,41)-20;
        if(Math.floorMod(pick>>24,5)==0)coast=!coast;
        int index=outposts.indexOf(habitat.coastal);
        return outposts.get(coast?index:1-index);
    }
    String post(long pick){return outposts.isEmpty()?null:outposts.get(Math.floorMod(pick>>24,outposts.size()));}
    MerchantOffers offers() {
        var list=new MerchantOffers();
        for(int n=0;n<trade.size();n+=4) {
            var cost=BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(trade.get(n))).orElseThrow();
            var gain=BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(trade.get(n+2))).orElseThrow();
            list.add(new MerchantOffer(new ItemCost(cost,Integer.parseInt(trade.get(n+1))),
                    new ItemStack(gain,Integer.parseInt(trade.get(n+3))),Integer.MAX_VALUE,0,0));
        }
        return list;
    }

    boolean landing(NaturalIslands.Island island,int x,int z) {
        int dz=z-centerZ(island);
        // RU reef rocks may grow a palm and a pillar in the next chunk.
        if(theme.equals("light"))return dz>=24 && dz<=coastSetback+65 && Math.abs(x-centerX(island))<=32;
        return dz>=24 && dz<=coastSetback+24 && Math.abs(x-centerX(island))<=24;
    }

    // The terrain terrace includes empty corners. For forest origins use the
    // rotated model bounds instead, without shrinking the lake exclusion zone.
    boolean outsideCourt(NaturalIslands.Island island,int x,int z) {
        int dx=x-centerX(island), dz=z-centerZ(island);
        if (Math.abs(dx)<=24 && dz>=-49) return false;
        if (!clearOfModel(landmark,0,dx,dz+49)) return false;
        for (var lot:quarter)
            if (!clearOfModel(lot.model,lot.turn,dx-lot.x,dz-lot.z)) return false;
        return true;
    }

    private static boolean clearOfModel(String name,int turn,int dx,int dz) {
        var model=SmpModels.coastal(name,turn);
        // Eight blocks from chunk centre to edge, then eight for foliage.
        return model!=null && (Math.abs(dx)>model.width()/2+16 || Math.abs(dz)>model.length()/2+16);
    }

    void draw(ChunkAccess chunk,NaturalIslands.Island island) {
        if(!repeat() && !routes()) new District(this,chunk,island).build();
    }

    private static final class District {
        private final SmpPorts p;
        private final ChunkAccess chunk;
        private final NaturalIslands.Island site;
        private final int x0,z0,y;
        private final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
        private final BitSet reserved=new BitSet(256);
        District(SmpPorts p,ChunkAccess chunk,NaturalIslands.Island site) {
            this.p=p;this.chunk=chunk;this.site=site;
            x0=chunk.getPos().getMinBlockX()-p.centerX(site);
            z0=chunk.getPos().getMinBlockZ()-p.centerZ(site);
            y=p.floor();
        }
        void set(int x,int h,int z,Block b) {
            if(x<x0 || x>=x0+16 || z<z0 || z>=z0+16) return;
            var state=b.defaultBlockState();
            if(b instanceof net.minecraft.world.level.block.LeavesBlock)
                state=state.setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true);
            chunk.setBlockState(pos.set(p.centerX(site)+x,y+h,p.centerZ(site)+z),state,false);
        }
        // Match the forest floor outside imported footprints. Keep the launch path open.
        void forestField() {
            boolean blackForest=p.id.equals("ilha_real_dominada");
            // BWG peat belongs to minecraft:dirt. Keep the native surface intact.
            Block peat=blackForest ? BuiltInRegistries.BLOCK.getOptional(
                    ResourceLocation.fromNamespaceAndPath("biomeswevegone","peat")).orElse(null) : null;
            for(int n=reserved.nextClearBit(0);n<256;n=reserved.nextClearBit(n+1)) {
                int u=n/16,v=n%16;
                // Preserve the approach to the market from the water.
                if(Math.abs(x0+u)<=3 && z0+v>=-12) continue;
                int x=chunk.getPos().getBlockX(u), z=chunk.getPos().getBlockZ(v);
                double patch=NaturalIslands.noise(site.salt(),x/6.,z/6.);
                int roll=Math.floorMod(net.minecraft.util.Mth.getSeed(x,(int)site.salt(),z),100);
                if(roll>=24+27*patch) continue;
                int top=chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z);
                if(top<63 || top>=chunk.getMaxBuildHeight()-1) continue;
                var ground=chunk.getBlockState(pos.set(x,top,z));
                boolean bog=peat!=null && ground.is(peat) && ground.is(net.minecraft.tags.BlockTags.DIRT);
                if(!bog && !ground.is(GRASS_BLOCK) && !(blackForest && (ground.is(PODZOL) || ground.is(COARSE_DIRT)))) continue;
                if(!chunk.getBlockState(pos.set(x,top+1,z)).isAir()) continue;
                Block plant=blackForest ? (bog || patch>0 ? FERN : SHORT_GRASS)
                        : roll<4?(patch>.25?POPPY:DANDELION):SHORT_GRASS;
                chunk.setBlockState(pos,plant.defaultBlockState(),false);
            }
        }
        void model(String name,int x,int h,int z,int turn) {
            var m=SmpModels.coastal(name,turn);
            if(m==null)return;
            var placement=new SmpModels.Placement(m,p.centerX(site)+x,y+h,p.centerZ(site)+z);
            if(p.quarter!=null) {
                int u=x-m.width()/2-x0, v=z-m.length()/2-z0;
                for(int a=Math.max(0,u-1);a<Math.min(16,u+m.width()+1);a++)
                    for(int b=Math.max(0,v-1);b<Math.min(16,v+m.length()+1);b++)
                        reserved.set(16*a+b);
            }
            if(p.theme.equals("mangrove") && name.equals(p.landmark)) {
                // Trek includes a grass sample below the piles. Keep the riverbed
                // and flowing water instead of placing turf and flowers underwater.
                for(var cell:m.cells()) {
                    if(cell.y()==0 || cell.y()==1 && !cell.state().is(MANGROVE_LOG))continue;
                    pos.set(placement.x+cell.x(),placement.y+cell.y(),placement.z+cell.z());
                    if(chunk.getPos().x==(pos.getX()>>4) && chunk.getPos().z==(pos.getZ()>>4))
                        chunk.setBlockState(pos,cell.state(),false);
                }
                return;
            }
            if(name.equals("tide_grotto")) {
                // The waterlogged dripleaves start in the bottom layer of the ATi
                // template. Their substrate belongs to the wetland beneath it.
                for(var cell:m.cells()) {
                    if(cell.y()!=0 || !cell.state().is(SMALL_DRIPLEAF))continue;
                    pos.set(placement.x+cell.x(),placement.y-1,placement.z+cell.z());
                    if(chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(pos)))
                        chunk.setBlockState(pos,MOSS_BLOCK.defaultBlockState(),false);
                }
            }
            placement.draw(chunk,pos);
            boolean grotto=name.equals("tide_grotto");
            if((grotto || p.theme.equals("crown") && name.equals("keep"))
                    && chunk instanceof net.minecraft.world.level.chunk.ProtoChunk) {
                for(var cell:m.cells()) {
                    boolean chest=cell.state().is(CHEST);
                    if(!chest && !cell.state().is(BARREL))continue;
                    // One cache in each of three original chambers, leaving the market barrel alone.
                    if(grotto && !(chest && (cell.x()==23 && cell.y()==1 && cell.z()==26
                            || cell.x()==35 && cell.y()==15 && cell.z()==31
                            || cell.x()==42 && cell.y()==31 && cell.z()==42)))continue;
                    var at=new BlockPos(placement.x+cell.x(),placement.y+cell.y(),placement.z+cell.z());
                    if(!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(at)))continue;
                    // Only the two existing containers in the service rooms and the castle chests.
                    // Do not import the template's block entity payload or enable Trek's loot.
                    var tag=new net.minecraft.nbt.CompoundTag();
                    tag.putString("id",chest?"minecraft:chest":"minecraft:barrel");
                    tag.putInt("x",at.getX());
                    tag.putInt("y",at.getY());
                    tag.putInt("z",at.getZ());
                    tag.putString("LootTable",grotto ? (cell.y()==1?"minecraft:chests/buried_treasure":
                            cell.y()==15?"minecraft:chests/underwater_ruin_big":"minecraft:chests/shipwreck_supply")
                            :cell.y()>=23?"tpirateswg:chests/royal_tower":"tpirateswg:chests/royal_stores");
                    tag.putLong("LootTableSeed",site.salt() ^ at.asLong());
                    chunk.setBlockEntityNbt(tag);
                }
            }
        }
        void build() {
            String theme=p.theme;
            if(p.amphitheatre()) {
                // The biome's surface pass sometimes strips one layer of chalk.
                // Restore only shallow gaps under the arena, never the seeded beach.
                for(int x=x0;x<x0+16;x++) for(int z=z0;z<z0+16;z++) {
                    if(p.margin(x,z)>0)continue;
                    pos.set(p.centerX(site)+x,y,p.centerZ(site)+z);
                    if(!chunk.getBlockState(pos).isAir())continue;
                    var substrate=chunk.getBlockState(pos.below());
                    if(substrate.isSolidRender(chunk,pos.below()) && !substrate.hasBlockEntity())
                        chunk.setBlockState(pos,substrate,false);
                }
            }
            boolean port=p.port()||p.layout.equals("water");
            if(port) harbor();
            if(theme.equals("naval")) {
                var gates=SmpTrials.course(theme).gates();
                for(int n=0;n<gates.size();n++) {
                    var g=gates.get(n);
                    for(int side:new int[]{-5,5}) {
                        set(g.x()+side,-3,g.z(),SPRUCE_PLANKS);
                        set(g.x()+side,-2,g.z(),side<0?RED_WOOL:BLUE_WOOL);
                        set(g.x()+side,-1,g.z(),SmpTrials.marker(n));
                    }
                }
            }
            if(p.footprint>0) {
                int turn=p.halfLength>0?0:(int)(site.salt()>>>16);
                model(p.landmark,0,-p.depth,theme.equals("tide")?SmpTideCoast.grottoZ():0,turn);
                var main=SmpModels.coastal(p.landmark,turn);
                if(main!=null) for(var piece:main.companions(site.salt()))
                    model(piece.name(),piece.x(),piece.y()-p.depth,piece.z(),0);
            }
            else if(p.layout.equals("show")) spectacle();
            var course=SmpTrials.course(theme);
            if(course!=null && !p.amphitheatre() && !theme.equals("naval") && !theme.equals("park")) {
                for(int n=0;n<course.gates().size();n++) {
                    var g=course.gates().get(n);
                    for(int h=1;h<g.h();h++)set(g.x(),h,g.z(),OAK_PLANKS);
                    set(g.x(),g.h(),g.z(),SmpTrials.marker(n));
                }
            }
            if(p.layout.equals("wild")) {
                model(p.landmark,0,0,0,0);
            }
            if(!p.layout.equals("town"))return;
            int depth=theme.equals("dojo")?2:0;
            model(p.landmark,0,-depth,-49,0);
            if(p.quarter!=null) {
                for (var lot:p.quarter) model(lot.model,lot.x,0,lot.z,lot.turn);
                if(p.theme.equals("crown")) forestField();
                return;
            }
            for(int z=-49+SmpModels.coastal(p.landmark,0).length()/2;z<=-8;z++) for(int x=-2;x<=2;x++) {
                if(z>=-26 || Math.abs(x)<=1) {
                    int u=x+(z>=-21 && z<=-15?6:0);
                    if(z>=-23 && z<=-13 && Math.abs(x)>1)continue;
                    set(u,0,z,STONE_BRICKS);
                    if((z==-22 || z==-14) && x==0)for(int a=1;a<=7;a++)set(a,0,z,STONE_BRICKS);
                }
                if(z%6==0 && Math.abs(x)==2 && z>=-30) {
                    set(x,1,z,STONE_BRICK_WALL);set(x,2,z,LANTERN);
                }
            }
            switch(theme) {
                case "siege" -> {
                    set(6,1,-70,GILDED_BLACKSTONE);
                    for(int side:new int[]{-1,1}) {
                        set(side*21,1,-31,STONE_BRICKS);
                        for(int h=2;h<8;h++)set(side*21,h,-31,OAK_FENCE);
                        for(int t=1;t<5;t++)for(int h=5;h<=7;h++)
                            set(side*(21-t),h,-31,BLACK_WOOL);
                    }
                }
                case "marble" -> {
                    for(int x=-13;x<=13;x++)for(int z=-62;z<=-36;z++) {
                        set(x,0,z,CALCITE);
                        if((Math.abs(x)==12 && z%4==0)||(Math.abs(z+49)==12 && x%4==0))
                            for(int h=1;h<=10;h++)set(x,h,z,QUARTZ_PILLAR);
                        if(Math.abs(x)==12 || Math.abs(z+49)==12)set(x,11,z,QUARTZ_BRICKS);
                        set(x,12+(13-Math.abs(x))/3,z,BRICKS);
                    }
                }
                case "umbrella" -> {
                    for(int h=0;h<=27;h++)set(0,h,0,DARK_OAK_LOG);
                    for(int x=x0;x<x0+16;x++)for(int z=z0;z<z0+16;z++) {
                        double r=Math.hypot(x,z);
                        if(r<=23)set(x,27-(int)(r*r/65),z,
                                Math.floorMod((int)Math.floor(Math.atan2(z,x)*6/Math.PI),2)==0?CYAN_WOOL:WHITE_WOOL);
                    }
                }
                case "grain" -> {
                    model("mill",17,0,-42,0);
                    for(int x=11;x<=22;x++)for(int z=-36;z<=-32;z++) {
                        set(x,0,z,SPRUCE_PLANKS);
                        if(x==11 || x==22) {
                            if(z==-36 || z==-32)for(int h=1;h<=4;h++)set(x,h,z,OAK_LOG);
                        }
                        set(x,5,z,z%2==0?RED_TERRACOTTA:WHITE_TERRACOTTA);
                    }
                    millstone(16,-34);
                    for(int x=-23;x<=-11;x++)for(int z=-68;z<=-32;z++) {
                        if(x%5==0) {set(x,0,z,WATER);continue;}
                        set(x,0,z,FARMLAND);set(x,1,z,WHEAT);
                    }
                }
                case "dojo" -> { for(int x:new int[]{-12,-6,6,12}) {
                    set(x,1,-29,HAY_BLOCK);set(x,2,-29,TARGET);set(x,3,-29,REDSTONE_LAMP);
                }}
                case "heights" -> {
                    for(int i=0;i<3;i++)for(int side:new int[]{-1,1}) {
                        int x=side*14,z=-32-15*i;
                        for(int u=-6;u<=6;u++)for(int v=-6;v<=6;v++)for(int h=0;h<=4*i+2;h++)
                            set(x+u,h,z+v,i==0?ORANGE_TERRACOTTA:i==1?CYAN_TERRACOTTA:YELLOW_TERRACOTTA);
                        model("hut",x,4*i+2,z,0);
                        // Approach the terrace along its inner face. Keep the street clear.
                        for(int step=0;step<4*i+2;step++)for(int u=5;u<=7;u++)
                            for(int h=0;h<=step;h++) set(side*u,h,z+5-(4*i+2)+step,STONE_BRICKS);
                        for(int u=5;u<=14;u++)for(int h=0;h<=4*i+2;h++)
                            set(side*u,h,z+5,STONE_BRICKS);
                    }
                }
                case "mail" -> {for(int x:new int[]{-6,6}) {set(x,1,-35,BARREL);set(x,2,-35,LECTERN);}}
                case "casino" -> {
                    // Three numbered positions on the east side of the entrance, clear of the central stage.
                    for(int n=0;n<3;n++) {
                        int x=7+3*n;
                        for(int a=0;a<=n;a++) set(x,0,-23+a,YELLOW_CONCRETE);
                        set(x,1,-24,POLISHED_BLACKSTONE);
                        set(x,2,-24,TARGET);
                        set(x,3,-24,REDSTONE_LAMP);
                    }
                }
            }
        }
        // A hand crank on a vertical cog drives the millstone from the side.
        // Queue the normal vanilla block entity initialization on FULL promotion.
        void millstone(int x,int z) {
            var registry=BuiltInRegistries.BLOCK;
            var mill=registry.getOptional(ResourceLocation.parse("create:millstone"));
            var cog=registry.getOptional(ResourceLocation.parse("create:cogwheel"));
            var crank=registry.getOptional(ResourceLocation.parse("create:hand_crank"));
            if(mill.isEmpty() || cog.isEmpty() || crank.isEmpty())return;
            machine(x,1,z,mill.get().defaultBlockState());
            machine(x+1,1,z,cog.get().defaultBlockState().setValue(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS,net.minecraft.core.Direction.Axis.Y));
            machine(x+1,2,z,crank.get().defaultBlockState().setValue(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,net.minecraft.core.Direction.UP));
        }
        void machine(int x,int h,int z,net.minecraft.world.level.block.state.BlockState state) {
            if(x<x0 || x>=x0+16 || z<z0 || z>=z0+16)return;
            var at=new BlockPos(p.centerX(site)+x,y+h,p.centerZ(site)+z);
            chunk.setBlockState(at,state,false);
            if(chunk instanceof net.minecraft.world.level.chunk.ProtoChunk && state.hasBlockEntity()) {
                var tag=new net.minecraft.nbt.CompoundTag();
                tag.putString("id","DUMMY");
                tag.putInt("x",at.getX());
                tag.putInt("y",at.getY());
                tag.putInt("z",at.getZ());
                chunk.setBlockEntityNbt(tag);
            }
        }
        void harbor() {
            boolean table=p.theme.equals("galley");
            if(p.port())for(int z=8;z<29;z++)for(int x=-1;x<=1;x++)set(x,0,z,SANDSTONE);
            for(int x=x0;x<x0+16;x++)for(int z=z0;z<z0+16;z++) {
                int w=table?24:21;
                if(Math.abs(x)>w || z<29 || z>80)continue;
                for(int h=-11;h<=0;h++)set(x,h,z,h<=-3?WATER:AIR);
                set(x,-12,z,SAND);
                boolean pier=Math.abs(x)<=2 && z<59 || Math.abs(x)>=w-2 || z<32;
                if(table) {
                    if(Math.abs(x)>=w-2 && z>39)pier=false;
                    if(Math.abs(x)<=12 && z>=42 && z<=63)pier=true;
                }
                if(pier) {
                    set(x,0,z,SPRUCE_PLANKS);
                    if(z%6==0 && (Math.abs(x)==w-2 || Math.abs(x)==2 && z<42)) {
                        for(int h=-12;h<=1;h++)set(x,h,z,STRIPPED_SPRUCE_LOG);
                        set(x,2,z,LANTERN);
                    }
                }
            }
            if(table) {
                restaurant();
                model("kitchen",0,0,53,0);
                for(int side:new int[]{-1,1})for(int z=46;z<=58;z+=4) {
                    set(side*8,1,z,BARREL);set(side*8,2,z,WHITE_CARPET);
                    set(side*8,1,z+1,OAK_STAIRS);
                }
                for(int z=0;z<29;z++)for(int x=-1;x<=1;x++)set(x,0,z,DIRT_PATH);
            } else if(p.theme.equals("fish")) {
                model("fishing",-16,0,22,0);
                model("kitchen",14,0,22,0);
            } else {
                boolean corsair=p.theme.equals("pirate");
                // The gangplank ends at z=58. Three hull columns have a clear gunwale at z=-3.
                int berth=corsair?Math.floorMod(site.salt(),2):0;
                model("longship",berth,-5,corsair?62:65,0);
                if(p.theme.equals("pirate")) {
                    // A single original hold chest, beside the lectern, with no imported inventory.
                    var hold=new BlockPos(p.centerX(site)+berth+5,y-2,p.centerZ(site)+60);
                    if(chunk instanceof net.minecraft.world.level.chunk.ProtoChunk
                            && chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(hold))
                            && chunk.getBlockState(hold).is(CHEST)) {
                        var tag=new net.minecraft.nbt.CompoundTag();
                        tag.putString("id","minecraft:chest");
                        tag.putInt("x",hold.getX());
                        tag.putInt("y",hold.getY());
                        tag.putInt("z",hold.getZ());
                        tag.putString("LootTable","minecraft:chests/shipwreck_supply");
                        tag.putLong("LootTableSeed",site.salt()^hold.asLong());
                        chunk.setBlockEntityNbt(tag);
                    }
                    // Signal the black market at the left pier with a dark canopy and pennant.
                    for(int x=-21;x<=-13;x++)for(int z=35;z<=48;z++) {
                        set(x,0,z,DARK_OAK_PLANKS);
                        if((x==-21 || x==-13) && (z==35 || z==48)) {
                            for(int h=-12;h<6;h++)set(x,h,z,DARK_OAK_LOG);
                        }
                        set(x,6-Math.abs(x+17)/3,z,z%3==0?RED_WOOL:BLACK_WOOL);
                        if(x==-20 && z%3==0) {set(x,1,z,BARREL);set(x,2,z,LANTERN);}
                    }
                    for(int h=6;h<=15;h++)set(-17,h,42,DARK_OAK_FENCE);
                    for(int x=-16;x<=-10;x++)for(int h=12;h<=15;h++)
                        set(x,h,42,Math.abs(x+13)==Math.abs(h-13)?WHITE_WOOL:BLACK_WOOL);
                }
                for(int x:new int[]{-15,15})for(int z:new int[]{42,58,74}) {
                    set(x,-2,z,RED_WOOL);set(x,-1,z,WHITE_WOOL);set(x,0,z,LANTERN);
                }
                if(p.theme.equals("wreck")) {
                    model("saw",-14,0,0,0);
                    for(int z=16;z<=26;z+=2)for(int x=-7;x<=7;x++)
                        set(x,x*x/13,z,Math.abs(x)==7?IRON_BARS:SPRUCE_LOG);
                }
            }
        }
        void restaurant() {
            // Twin curved hulls at the waterline, with a covered promenade around the kitchen.
            for(int z=39;z<=70;z++) {
                int width=12-Math.max(0,z-62)-Math.max(0,42-z);
                for(int x=-width;x<=width;x++) {
                    int ax=Math.abs(x);
                    if(z<42 || z>63)set(x,0,z,BIRCH_PLANKS);
                    if(ax>=width-3)for(int h=-3;h<0;h++)
                        set(x,h,z,h==-2?RED_CONCRETE:DARK_OAK_PLANKS);
                    if(ax==width || z==70 || z==39 && ax>2) {
                        set(x,1,z,DARK_OAK_FENCE);
                        if(z%5==0)set(x,2,z,LANTERN);
                    }
                    if(z<43 || z>62)continue;
                    if(ax==10 && (z-43)%6==0) {
                        for(int h=1;h<=7;h++)set(x,h,z,STRIPPED_DARK_OAK_LOG);
                        set(x,4,z,SHROOMLIGHT);
                    }
                    if(ax<=11) {
                        int roof=8+(11-ax)/2;
                        set(x,roof,z,ax==11?DARK_OAK_PLANKS:ax==0?CUT_COPPER:
                                ((z-43)/2)%2==0?RED_WOOL:WHITE_WOOL);
                        if((z==43 || z==62) && ax<10)
                            for(int h=8;h<roof;h++)set(x,h,z,h==8?DARK_OAK_PLANKS:CYAN_STAINED_GLASS);
                    }
                }
            }
            for(int z:new int[]{43,61}) {
                for(int h=7;h<=20;h++)set(0,h,z,SPRUCE_LOG);
                for(int x=1;x<=6;x++)for(int h=17;h<=20;h++)
                    set(x,h,z,x==3 || h==18?WHITE_WOOL:CYAN_WOOL);
                for(int x=-10;x<=10;x++)set(x,7,z,STRIPPED_DARK_OAK_LOG);
            }
            for(int side:new int[]{-1,1}) {
                set(side*5,1,66,SMOKER);
                set(side*5,2,66,CAMPFIRE);
                set(side*5,1,64,BARREL);
                set(side*5,2,64,CAKE);
            }
            // Produce landing for deliveries from the island.
            model("fishing",-5,0,14,0);
            for(int z=3;z<28;z+=6) {
                set(3,1,z,BARREL);set(3,2,z,LANTERN);
            }
        }
        void spectacle() {
            boolean wheel=p.theme.equals("park");
            boolean dark=p.theme.equals("clown");
            var cloth=dark?PURPLE_WOOL:RED_WOOL;
            for(int x=x0;x<x0+16;x++)for(int z=z0;z<z0+16;z++) {
                double r=Math.hypot(x,z);
                if(r>23)continue;
                if(wheel) {
                    if(Math.abs(x)==16 && Math.abs(z)<=16 || Math.abs(z)==16 && Math.abs(x)<=16) {
                        int distance=Math.abs(x);
                        int lift=z==-16?Math.max(0,Math.min(7,11-distance)):0;
                        boolean slope=z==-16 && distance>=5 && distance<=11;
                        // Keep momentum to the next corner even when starting at the picnic stop.
                        boolean boost=(Math.abs(x)==16 ? Math.abs(z)%6==0 : distance%6==0) || slope;
                        for(int h=0;h<lift;h++)set(x,h,z,x%3==0?DARK_OAK_LOG:OAK_FENCE);
                        set(x,lift,z,boost?REDSTONE_BLOCK:SPRUCE_PLANKS);
                        var shape=Math.abs(x)==16?net.minecraft.world.level.block.state.properties.RailShape.NORTH_SOUTH:
                                net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST;
                        if(Math.abs(x)==16 && Math.abs(z)==16)
                            shape=x>0?(z>0?net.minecraft.world.level.block.state.properties.RailShape.NORTH_WEST:net.minecraft.world.level.block.state.properties.RailShape.SOUTH_WEST)
                                    :(z>0?net.minecraft.world.level.block.state.properties.RailShape.NORTH_EAST:net.minecraft.world.level.block.state.properties.RailShape.SOUTH_EAST);
                        if(slope)shape=x<0?net.minecraft.world.level.block.state.properties.RailShape.ASCENDING_EAST:
                                net.minecraft.world.level.block.state.properties.RailShape.ASCENDING_WEST;
                        chunk.setBlockState(pos.set(p.centerX(site)+x,y+lift+1,p.centerZ(site)+z),boost?
                                POWERED_RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.PoweredRailBlock.SHAPE,shape)
                                    .setValue(net.minecraft.world.level.block.PoweredRailBlock.POWERED,true):RAIL.defaultBlockState().setValue(
                                net.minecraft.world.level.block.RailBlock.SHAPE,shape),false);
                    }
                } else if(r<=18) {
                    int stripe=(int)Math.floor(Math.atan2(x,z)*8/Math.PI);
                    set(x,22-(int)(r*.68),z,(stripe&1)==0?cloth:WHITE_WOOL);
                    if(r>16 && Math.abs(x)>2 && Math.abs(z)>2)
                        for(int h=1;h<=10;h++)set(x,h,z,(stripe&1)==0?cloth:WHITE_WOOL);
                    if(r<8)set(x,0,z,(stripe&1)==0?cloth:WHITE_WOOL);
                    if(r>9 && r<12 && Math.abs(x)>2 && Math.abs(z)>2)set(x,1,z,OAK_PLANKS);
                }
            }
            if(wheel) {
                for(int x=-12;x<=12;x++)for(int h=-12;h<=12;h++) {
                    double radius=Math.hypot(x,h);
                    if(radius<=12.5 && (radius>=11.5 || x==0 || h==0 || Math.abs(h)==Math.abs(x)))
                        set(x,h+15,-4,radius>11?OXIDIZED_COPPER:Math.abs(x)+Math.abs(h)<3?SEA_LANTERN:STRIPPED_SPRUCE_LOG);
                    if(h<=0 && Math.abs(x)==-h/3)for(int z:new int[]{-5,-3})set(x,h+15,z,DARK_OAK_LOG);
                }
                for(int n=0;n<8;n++) {
                    int x=(int)Math.round(12*Math.cos(n*Math.PI/4)),h=15+(int)Math.round(12*Math.sin(n*Math.PI/4));
                    for(int u=-1;u<=1;u++)set(x+u,h,-3,n%2==0?RED_CONCRETE:BLUE_CONCRETE);
                    set(x,h+1,-3,SPRUCE_STAIRS);
                    for(int side:new int[]{-1,1})set(x+side,h+1,-3,DARK_OAK_FENCE);
                    if(n!=6)set(x,h+2,-3,SHROOMLIGHT);
                    else {
                        // Leave two clear blocks above the seat and a crawl-free dig from the side.
                        set(x,h+4,-3,SHROOMLIGHT);
                        for(int side:new int[]{-1,1}) {
                            set(x+side,h+2,-3,DARK_OAK_FENCE);
                            set(x+side,h+3,-3,DARK_OAK_FENCE);
                            set(x+side,h+4,-3,SPRUCE_SLAB);
                        }
                        for(int step=1;step<=h;step++) {
                            int approach=1-step;
                            for(int post=1;post<step;post++)set(x,post,approach,STRIPPED_SPRUCE_LOG);
                            set(x,step,approach,SPRUCE_STAIRS);
                        }
                        set(x,-1,-3,GOLD_BLOCK);
                    }
                }
                for(int h=1;h<=3;h++)for(int z:new int[]{-5,-3})for(int side:new int[]{-4,4})set(side,h,z,DARK_OAK_LOG);
                model("tent",-10,0,8,0);
                model("picnic",9,0,9,0);
                for(int side:new int[]{-1,1}) {
                    for(int h=1;h<=6;h++)set(4*side,h,19,STRIPPED_DARK_OAK_LOG);
                    set(side*4,7,19,SHROOMLIGHT);
                    set(side*5,1,19,BARREL);
                    set(side*5,2,19,CAKE);
                }
                for(int x=-3;x<=3;x++)set(x,6,19,x%2==0?RED_WOOL:WHITE_WOOL);
            } else {
                for(int h=1;h<=23;h++)set(0,h,0,STRIPPED_SPRUCE_LOG);
                if(dark)for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int h=-4;h<=4;h++)
                    if(x*x+z*z+h*h<=16)set(x,26+h,z,BLACK_CONCRETE);
            }
        }
    }
}
