package com.com.toin.tpirateswg.tpirateswg;

import java.util.*;
import com.com.toin.tpirateswg.tpirateswg.SmpPathfinder.Point;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.RandomState;

/** Postal branches and hillside farms, shared by world generation, merchants and the survey. */
final class SmpRoutes {
    record Site(String name, int x, int y, int z, int turn, SmpModels.Model model) {
        BlockPos at(SmpModels.Cell cell) {
            return new BlockPos(x-model.width()/2+cell.x(),y+cell.y(),z-model.length()/2+cell.z());
        }
        boolean overlaps(int u,int v,SmpModels.Model m) {
            return Math.abs(x-u)<(model.width()+m.width()+1)/2+5 &&
                   Math.abs(z-v)<(model.length()+m.length()+1)/2+5;
        }
        boolean exposedFlowers() {
            for(var c:model.cells()) {
                if(!(c.state().getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock))continue;
                var p=at(c);
                int u=p.getX()&15,v=p.getZ()&15;
                if(u<2 || u>13 || v<2 || v>13)return true;
            }
            return false;
        }
        void draw(ChunkAccess chunk) {
            var cp=chunk.getPos();
            if(Math.abs(cp.getMiddleBlockX()-x)>8+model.width()/2 ||
                    Math.abs(cp.getMiddleBlockZ()-z)>8+model.length()/2)return;
            var p=new BlockPos.MutableBlockPos();
            for(var c:model.cells()) {
                if(c.state().isAir())continue;
                int wx=x-model.width()/2+c.x(), wz=z-model.length()/2+c.z();
                if(wx<cp.getMinBlockX() || wx>cp.getMaxBlockX() || wz<cp.getMinBlockZ() || wz>cp.getMaxBlockZ())continue;
                chunk.setBlockState(p.set(wx,y+c.y(),wz),c.state(),false);
                // Let the owning level instantiate machinery and containers on promotion.
                // Never import the source world's inventories or entity payloads.
                if(chunk instanceof net.minecraft.world.level.chunk.ProtoChunk && c.state().hasBlockEntity()) {
                    var tag=new net.minecraft.nbt.CompoundTag();
                    tag.putString("id","DUMMY");
                    tag.putInt("x",wx);
                    tag.putInt("y",p.getY());
                    tag.putInt("z",wz);
                    chunk.setBlockEntityNbt(tag);
                }
            }
        }
    }
    private final Map<NaturalIslands.Island,List<List<Point>>> circusWalks = new ConcurrentHashMap<>();
    private final Map<NaturalIslands.Island,Point> orchardLandings=new ConcurrentHashMap<>();
    private final Map<NaturalIslands.Island,Site> piers=new ConcurrentHashMap<>();
    private final Map<NaturalIslands.Island,Site> greekQuays=new ConcurrentHashMap<>();
    private final Map<NaturalIslands.Island,List<Site>> plans=new ConcurrentHashMap<>();

    List<Site> plan(NaturalChunkGenerator gen, NaturalIslands.Island island, LevelHeightAccessor level, RandomState random) {
        return plans.computeIfAbsent(island,i->{
            var district=SmpPorts.get(i.biomeIndex());
            if(district.stilts())return SmpFishChannel.plan(gen,i,level,random,district);
            if(district.id().equals("ilha_dos_moinhos")) {
                for(int offset:new int[]{0,-112,112}) {
                    var coastal=solve(gen,i,level,random,district,offset);
                    if(coastal!=null)return coastal;
                }
            }
            return solve(gen,i,level,random,district,Integer.MIN_VALUE);
        });
    }

    private List<Site> solve(NaturalChunkGenerator gen, NaturalIslands.Island i, LevelHeightAccessor level,
                             RandomState random, SmpPorts district, int offset) {
            boolean orchard=district.id().equals(SmpWomenOrchard.ID);
            boolean coastalMill=offset!=Integer.MIN_VALUE;
            var result=new ArrayList<Site>();
            long begin=System.nanoTime();
            var heights=new SmpRouteHeights(gen,level,random);
            var names=new ArrayList<String>();
            if(!district.theme().equals("naval"))names.add(district.landmark());
            names.addAll(district.outposts());
            var style=district.streets();
            boolean postal=district.id().equals("ilha_dos_correios");
            int coastZ=postal ? district.centerZ(i)+district.coastSetback() : 0;
            var network=new java.util.LinkedHashSet<Point>();
            List<Point> postalLanding=List.of();
            var plots=new java.util.HashSet<Point>();
            var paths=new ArrayList<List<Point>>();
            java.util.function.ToIntFunction<Point> surface=p->{
                if(plots.contains(p) || i.interior(p.x(),p.z())<4) return SmpPathfinder.BLOCKED;
                int y=heights.at(p.x(),p.z());
                return y>=64 && y<=245 ? y : SmpPathfinder.BLOCKED;
            };
            double angle=new SplittableRandom(i.salt()).nextDouble(Math.PI*2);
            for(int index=0;index<names.size();index++) {
                String name=names.get(index);
                boolean dojo=SmpDojoTraining.DOJO.equals(name);
                boolean pavilion = SmpCircusPavilion.NAME.equals(name);
                var rng=new SplittableRandom(i.salt()^name.hashCode());
                Site best=null;
                List<Point> bestLanding=List.of();
                boolean range=SmpWomenOrchard.RANGE.equals(name);
                double min=Double.POSITIVE_INFINITY;
                List<Point> bestPath=List.of();
                // The island defines the density, not the coordinates of individual buildings.
                int branches=style.branches();
                double bearing=(postal && index>0 ? (index%2==1?.18:.82)*Math.PI+.05*angle : angle+Math.PI*2*((index-1)%branches)/branches)
                        +rng.nextDouble(-.38,.38);
                double radius=index==0?0:style.innerRadius()+(style.outerRadius()-style.innerRadius())
                        *(index-1.)/Math.max(1,names.size()-2);
                if(district.theme().equals("resort") && index>0) {
                    // The fishing counter faces the bay. Bedrooms follow two inland arcs.
                    bearing=(name.equals("fishing")?Math.PI*.5:Math.PI*(.94+.14*(index-2)))
                            +rng.nextDouble(-.12,.12);
                    if(name.equals("fishing"))radius=27;
                }
                int ox=result.isEmpty()?district.centerX(i):result.getFirst().x();
                int oz=result.isEmpty()?district.centerZ(i):result.getFirst().z();
                if(coastalMill && index==0) {
                    ox+=offset;
                    oz=SmpGrainIsland.coastalTarget(i,ox);
                }
                if(postal && index>0 && !postalLanding.isEmpty()) {
                    var frontage=SmpMailCoast.frontage(postalLanding,result.getFirst(),name,index);
                    ox=frontage.x();
                    oz=frontage.z();
                    radius=0;
                }
                if(district.theme().equals("naval") && index==0)oz+=28;
                if(SmpLavenderDuet.STAGE.equals(name))oz+=31;
                if(district.theme().equals("lavender") && index>0 && !result.isEmpty()) {
                    var aim=SmpLavenderDuet.cluster(name,result.getFirst());
                    ox=aim.x();
                    oz=aim.z();
                    radius=0;
                }
                int tx=ox+(int)(radius*Math.cos(bearing)),tz=oz+(int)(radius*Math.sin(bearing));
                if(coastalMill && index>0 && !result.isEmpty()) {
                    int[] off=SmpGrainIsland.lotOffset(i,name);
                    if(off!=null) {
                        tx=result.getFirst().x()+off[0]+rng.nextInt(-3,4);
                        tz=result.getFirst().z()+off[1]+rng.nextInt(-3,4);
                    }
                }
                boolean marbleHall=SmpGreekExchange.NAME.equals(name);
                if(marbleHall)tz+=46;
                if (orchard && index==0) tz=SmpGrainIsland.coastalTarget(i,ox);
                // Only widen the search after the compact postal district fails to fit.
                int attempts = marbleHall ? 1200 : dojo ? 840 : pavilion ? 820 : district.id().equals("ilha_do_circo") ? 480 : postal && index>0 ? 560 : coastalMill && index>0 ? 420 : 240;
                if (orchard) attempts=index==0?760:range?680:430;
                for(int n=0;n<attempts;n++) {
                    if(n>(pavilion ? 170 : postal && index>0?120:60) && best!=null)break;
                    int turn=rng.nextInt(4);
                    if(coastalMill && index==0 || orchard && (index==0 || range))turn=0;
                    boolean hall=SmpGreekExchange.NAME.equals(name);
                    if(hall)turn=0;
                    var source=hall?SmpGreekExchange.model(turn):SmpModels.coastal(name,turn);
                    if(source==null)break;
                    var model=orchard && !range ? SmpWomenOrchard.architecture(source)
                            : district.theme().equals("heights")?SmpFavela.facade(name,source):source;
                    int span = marbleHall || dojo ? Math.min(300,54+n/2) : pavilion ? Math.min(330,54+n/2) : index==0?54+n/2:postal?10+n/6:10+n/3;
                    int lateral=marbleHall?span+30:span;
                    int x=tx+rng.nextInt(-lateral,lateral+1),z=tz+rng.nextInt(-span,span+1);
                    if(marbleHall && n<120 && i.interior(x,z)>108)continue;
                    if(i.interior(x,z)<Math.max(model.width(),model.length())+16 ||
                            result.stream().anyMatch(site->postal ?
                                    Math.abs(x-site.x())<(model.width()+site.model().width()+1)/2+2 &&
                                    Math.abs(z-site.z())<(model.length()+site.model().length()+1)/2+2 :
                                    site.overlaps(x,z,model)))continue;
                    if (orchard && index>0 && z>oz && Math.abs(x-ox)<model.width()/2+14)continue;
                    if(coastalMill && index>0 && z>oz && Math.abs(x-ox+5)<model.width()/2+8
                            && !name.equals("grain_wheat") && !name.equals("grain_harvest"))continue;
                    double distance=Math.hypot(x-tx,z-tz);
                    // A saddle under the previous front door is preferable to a second flat row.
                    boolean downhill=district.theme().equals("heights") && index>0;
                    if(index>0 && distance>=min) {
                        if(n>=24 && min<12)break;
                        continue;
                    }
                    if(index==0 && district.theme().equals("umbrella")) {
                        // Favor sight of open water but retain inland candidates if the bank is steep.
                        distance+=5*Math.abs(i.interior(x,z)-25);
                        if(i.interior(x,z+38)>0)distance+=90;
                    }
                    int maxSlope = marbleHall ? SmpGreekExchange.SUPPORT_DEPTH
                            : dojo ? SmpDojoTraining.MAX_SLOPE : pavilion ? SmpCircusPavilion.MAX_SUPPORT + 3 : range ? 3 : coastalMill && index>0 ? 4 : 1;
                    int lo=320,hi=-64;
                    int dx=Math.max(1,model.width()/2-1),dz=Math.max(1,model.length()/2-1);
                    for(int k=0;k<9;k++) {
                        int u=x+(k%3-1)*dx,v=z+(k/3-1)*dz;
                        int h=heights.at(u,v);
                        lo=Math.min(lo,h);
                        hi=Math.max(hi,h);
                        if(lo<64 || hi-lo>maxSlope || index>0 && distance+32*(hi-lo)>=min)break;
                    }
                    if(lo<64 || hi-lo>maxSlope || hi>245 || index>0 && distance+32*(hi-lo)>=min)continue;
                    if((coastalMill || orchard) && index==0 && !SmpGrainIsland.visible(heights,x,hi,z,i,gen,level,random))continue;
                    if(coastalMill && index>0 && SmpGrainIsland.hasCliff(heights,name,x,z,model,lo,hi,n))continue;
                    double score=32*(hi-lo)+distance;
                    if(index==0) {
                        score-=(postal ? .5 : 2)*(lo-64);
                        if(district.theme().equals("heights")) {
                            // Give the lower houses a view corridor through the sea-facing saddle.
                            int coast=district.centerZ(i)+district.coastSetback();
                            int run=Math.max(16,coast+24-z);
                            for(int step=12;step<run;step+=12) {
                                double view=lo+8+(65-lo-8)*(double)step/run;
                                score+=Math.max(0,heights.at(x,z+step)-view)*.8;
                            }
                        }
                    } else if(downhill) {
                        int wanted=result.getFirst().y()-2-2*((index-1)/branches);
                        score+=Math.abs(hi-wanted)*4;
                    } else if(coastalMill) score+=SmpGrainIsland.terracePenalty(result.getFirst(),name,x,z,lo,hi,heights,model);
                    else score+=Math.abs(hi-result.getFirst().y())*2;
                    if(district.id().equals("ilha_do_japao")) {
                        if(index==0)score-=3*(lo-64);
                        else score+=Math.max(0,hi+Math.min(index,5)-result.getFirst().y())*4;
                    }
                    if(district.theme().equals("resort") && index==0) {
                        // Prefer a bay-facing roof that can be seen from the tide line.
                        int coast=district.centerZ(i)+district.coastSetback();
                        int run=Math.max(16,coast+24-z);
                        score+=Math.max(0,district.centerZ(i)-z)*1.25;
                        for(int step=8;step<run;step+=8) {
                            double view=lo+5+(65-lo-5)*(double)step/run;
                            score+=Math.max(0,heights.at(x,z+step)-view);
                        }
                    }
                    if(score<min) {
                        int floor=style.aboveGround().contains(name)?lo+1:lo;
                        // Tall landmarks have several foundation levels. Sample both faces of
                        // every ground-level doorway before accepting a shallow depression.
                        if(!dojo && !pavilion && (index==0 || Arrays.stream(model.cells()).anyMatch(c->c.y()==1 && c.state().getBlock() instanceof net.minecraft.world.level.block.DoorBlock))) {
                            floor=hi;
                            var proposed=new Site(name,x,floor,z,turn,model);
                            for(var cell:model.cells()) {
                                if(cell.y()!=1 || !(cell.state().getBlock() instanceof
                                        net.minecraft.world.level.block.DoorBlock))continue;
                                var normal=cell.state().getValue(net.minecraft.world.level.block.DoorBlock.FACING);
                                for(int side:new int[]{-1,1}) {
                                    var approach=proposed.at(cell).relative(normal,side);
                                    int u=approach.getX(),v=approach.getZ();
                                    int h=heights.at(u,v);
                                    lo=Math.min(lo,h);
                                    floor=Math.max(floor,h);
                                }
                            }
                            if(floor-lo>maxSlope)continue;
                        }
                        if (pavilion) {
                            floor = SmpCircusPavilion.floor(model,x,lo,z,heights);
                            if (floor == Integer.MIN_VALUE) continue;
                        }
                        var site=new Site(name,x,range||dojo||coastalMill&&index>0?hi:floor,z,turn,model);
                        if(dojo && !SmpDojoTraining.fits(site,heights))continue;
                        if (range && !SmpWomenOrchard.rangeFits(site,heights))continue;
                        if(site.exposedFlowers() || network.stream().anyMatch(p->SmpLanes.inside(site,p)))continue;
                        java.util.function.ToIntFunction<Point> ground=p->
                                SmpLanes.inside(site,p)?SmpPathfinder.BLOCKED:surface.applyAsInt(p);
                        var accesses = pavilion ? SmpCircusPavilion.entries(site,heights,network)
                                : dojo ? SmpDojoTraining.entries(site,network) : SmpLanes.entrances(site,network);
                        for(var access:accesses) {
                            int lowerBound=network.isEmpty()?0:SmpPathfinder.distance(access,network);
                            if(score+(lowerBound+1)*.18>=min)continue;
                            int entryHeight=ground.applyAsInt(access);
                            int threshold=dojo?SmpDojoTraining.threshold(site,access):site.y();
                            if(entryHeight==SmpPathfinder.BLOCKED || Math.abs(entryHeight-threshold)>1)continue;
                            var route=network.isEmpty()?List.of(access):SmpPathfinder.link(access,network,ground,6000);
                            if(route.isEmpty())continue;
                            double cost=score+route.size()*.18;
                            if(style.faceNetwork() && !network.isEmpty()) {
                                // Prefer a short frontage toward the existing street over a
                                // back entrance requiring a walk around the entire building.
                                int setback=lowerBound-SmpPathfinder.distance(new Point(x,z),network);
                                cost+=Math.max(0,setback+4)*2.5;
                            }
                            if(postal)cost+=SmpMailCoast.penalty(site,access,heights,
                                    result.isEmpty()?null:result.getFirst(),coastZ);
                            if(SmpGreekExchange.NAME.equals(name))
                                cost+=SmpGreekExchange.seaView(site,i,heights,district.centerZ(i)+district.coastSetback());
                            if(name.equals("ilha_dos_espadachins_dojo"))
                                cost+=SmpDojoTraining.approachScore(site,access,heights,
                                        district.centerZ(i)+district.coastSetback());
                            if(SmpLavenderDuet.STAGE.equals(name))
                                cost+=SmpLavenderDuet.coastScore(site,i,heights,
                                        district.centerZ(i)+district.coastSetback());
                            if(name.equals("ilha_dos_homens_oficina"))
                                cost+=SmpNavalWorkshop.workshopSlope(site,access,i,heights,
                                        district.centerZ(i)+district.coastSetback());
                            if(cost<min) {
                                List<Point> landing=List.of();
                                if (orchard && index==0) {
                                    landing=SmpWomenOrchard.landing(site,SmpGrainIsland.coastalTarget(i,x)+84,
                                            access,ground,heights);
                                    if (landing.isEmpty())continue;
                                }
                                bestLanding=landing;
                                min=cost;
                                best=site;
                                bestPath=route;
                            }
                            break;
                        }
                    }
                    if(n>=24 && best!=null && min<12)break;
                }
                if(best==null && coastalMill)return null;
                if (best == null && district.id().equals("ilha_do_circo")) {
                    circusWalks.remove(i);
                    lanes.put(i, new SmpLanes(List.of(), style, List.of(), Set.of()));
                    com.mojang.logging.LogUtils.getLogger().warn("SMP circus setup rejected {} missing {}", i.salt(), name);
                    return List.of();
                }
                if(best==null) {
                    com.mojang.logging.LogUtils.getLogger().error("SMP route missing {} {}",district.id(),name);
                    if(result.isEmpty()) {
                        lanes.put(i,new SmpLanes(List.of(),style,List.of(),Set.of()));
                        return List.of();
                    }
                }
                else {
                    result.add(best);
                    SmpLanes.reserve(best,plots);
                    network.addAll(bestPath);
                    paths.add(bestPath);
                    if (!bestLanding.isEmpty()) {
                        orchardLandings.put(i,bestLanding.getFirst());
                        paths.add(bestLanding);
                        network.addAll(bestLanding);
                    }
                    if (pavilion) {
                        var entrances = SmpCircusPavilion.entries(best,heights,Set.of());
                        network.addAll(entrances);
                        circusWalks.put(i,SmpCircusPavilion.paths(best,heights));
                        com.mojang.logging.LogUtils.getLogger().info("Circus pavilion {} x={} y={} z={} turn={} entries={}",
                                i.salt(),best.x(),best.y(),best.z(),best.turn(),entrances.size());
                    }
                    if(postal && index==0) {
                        var bottom=new HashMap<Point,Integer>();
                        java.util.function.ToIntFunction<Point> seabed=p->bottom.computeIfAbsent(p,q->gen.getBaseHeight(
                                q.x(),q.z(),net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
                        java.util.function.ToIntFunction<Point> bank=p->{
                            if(plots.contains(p) || !gen.naturalBiomes().layout()
                                    .cellAt((p.x()&~15)+8,(p.z()&~15)+8).equals(i))return SmpPathfinder.BLOCKED;
                            int y=heights.at(p.x(),p.z());
                            if(y<=63)y=seabed.applyAsInt(p);
                            return y>=63 && y<=245 ? y : SmpPathfinder.BLOCKED;
                        };
                        var shore=SmpMailCoast.landing(best,coastZ,network,bank,heights,start->{
                            var pier=SmpMailPier.fit(start,heights,(u,v)->seabed.applyAsInt(new Point(u,v)));
                            if(pier==null || result.stream().anyMatch(l->l.overlaps(pier.x(),pier.z(),pier.model())))return false;
                            piers.put(i,pier);
                            SmpLanes.reserve(pier,plots);
                            return true;
                        });
                        if(!piers.containsKey(i))com.mojang.logging.LogUtils.getLogger().warn("SMP missing postal pier {}",i.salt());
                        if(!shore.isEmpty()) {
                            postalLanding=shore;
                            network.addAll(shore);
                            paths.add(shore);
                        } else com.mojang.logging.LogUtils.getLogger().warn("SMP no dry postal landing {}",i.salt());
                    }
                }
            }
            if(coastalMill && !result.isEmpty()) {
                var dock=SmpGrainIsland.quay(i,heights,gen,level,random,result.getFirst(),plots,network,paths);
                if(dock!=null)quays.put(i,dock);
                else com.mojang.logging.LogUtils.getLogger().warn("No supported grain quay {}",i.salt());
            }
            if(district.theme().equals("naval"))
                SmpNavalWorkshop.launch(gen,i,district,level,random,result,paths,network,surface,heights);
            if(district.theme().equals("resort") && !result.isEmpty()) {
                int shoreZ=district.centerZ(i)+district.coastSetback();
                var path=SmpMailCoast.landing(result.getFirst(),shoreZ,network,surface,heights,start->true);
                network.addAll(path);
                if(!path.isEmpty())paths.add(path);
                else com.mojang.logging.LogUtils.getLogger().warn("SMP ilha_tropical no dry landing {}",i.salt());
            }
            if(district.theme().equals("marble") && !result.isEmpty()
                    && SmpGreekExchange.NAME.equals(result.getFirst().name())) {
                var reserved=new HashSet<>(plots);
                reserved.addAll(network);
                var bottom=new HashMap<Point,Integer>();
                java.util.function.ToIntFunction<Point> seabed=p->bottom.computeIfAbsent(p,q->gen.getBaseHeight(
                        q.x(),q.z(),net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1);
                var quay=SmpGreekQuay.find(result.getFirst(),paths.getFirst().getFirst(),district.centerZ(i)+district.coastSetback(),
                        heights,surface,seabed,reserved,p->gen.naturalBiomes().layout()
                                .cellAt((p.x()&~15)+8,(p.z()&~15)+8).equals(i));
                if(quay!=null) {
                    greekQuays.put(i,quay.site());
                    SmpLanes.reserve(quay.site(),plots);
                    paths.add(quay.path());
                } else com.mojang.logging.LogUtils.getLogger().error("SMP missing Greek quay {}",i.salt());
            }
            if(district.theme().equals("dojo") && !result.isEmpty() && !paths.isEmpty()
                    && result.getFirst().name().equals("ilha_dos_espadachins_dojo")) {
                var landing=SmpMailCoast.landing(result.getFirst(),district.centerZ(i)+district.coastSetback(),
                        Set.of(paths.getFirst().getFirst()),surface,heights,start->true);
                if(!landing.isEmpty()) {
                    paths.add(landing);
                    network.addAll(landing);
                }
            }
            if(district.theme().equals("umbrella") && !result.isEmpty()) {
                var hub=result.getFirst();
                int shoreZ=SmpUmbrella.shore(i,hub.x())+30;
                var path=SmpMailCoast.landing(hub,shoreZ,network,surface,heights,start->true);
                network.addAll(path);
                if(!path.isEmpty())paths.add(path);
                else com.mojang.logging.LogUtils.getLogger().warn("SMP ilha_do_guarda_chuva no dry landing {}",i.salt());
            }
            if(district.theme().equals("lavender") && !result.isEmpty() && !paths.isEmpty()
                    && SmpLavenderDuet.STAGE.equals(result.getFirst().name())) {
                var dry=SmpMailCoast.landing(result.getFirst(),district.centerZ(i)+district.coastSetback(),
                        Set.of(paths.getFirst().getFirst()),surface,heights,start->gen.getBaseHeight(
                                start.x(),start.z()+2,net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG,
                                level,random)-1<=61);
                if(!dry.isEmpty()) {
                    paths.add(dry);
                    network.addAll(dry);
                }
            }
            lanes.put(i,new SmpLanes(result,style,paths,plots));
            if("1".equals(System.getenv("PIRATES_QA_PATHS"))) {
                long elapsed=(System.nanoTime()-begin)/1_000_000;
                int probes=heights.verify(network);
                System.out.println("SMP streets "+district.id()+" ms="+elapsed+" probes="+probes+" cells="+network.size());
            }
            return List.copyOf(result);
    }

    // The largest search displacement is 173 + 80 + 89, plus model and chunk radii.
    void drawPier(NaturalIslands.Island i,ChunkAccess chunk) {
        SmpMailPier.draw(piers.get(i),chunk);
    }

    static boolean nearby(SmpPorts district,NaturalIslands.Island i,ChunkPos cp) {
        if(district.id().equals("ilha_dos_moinhos") &&
                Math.abs(cp.getMiddleBlockX()-district.centerX(i))<=560 &&
                Math.abs(cp.getMiddleBlockZ()-SmpGrainIsland.coastalTarget(i,district.centerX(i)))<=600)return true;
        int reach = district.id().equals("ilha_do_circo") ? 560 : 440;
        return Math.abs(cp.getMiddleBlockX()-district.centerX(i))<=reach
            && Math.abs(cp.getMiddleBlockZ()-district.centerZ(i))<=reach;
    }

    private final Map<NaturalIslands.Island,Site> quays=new ConcurrentHashMap<>();
    private final Map<NaturalIslands.Island,SmpLanes> lanes=new ConcurrentHashMap<>();

    void draw(NaturalChunkGenerator gen,NaturalIslands.Island island,LevelHeightAccessor level,
              RandomState random,ChunkAccess chunk) {
        var district=SmpPorts.get(island.biomeIndex());
        if(district.theme().equals("naval"))SmpNavalWorkshop.drawGates(gen,island,district,level,random,chunk);
        boolean umbrella=district.theme().equals("umbrella");
        if(!nearby(district,island,chunk.getPos())) {
            if(umbrella)SmpUmbrella.grow(chunk,island,district.centerX(island));
            return;
        }
        if(district.theme().equals("marble")) {
            var greekSites=plan(gen,island,level,random);
            drawGreekQuay(island,chunk);
            if(!greekSites.isEmpty() && SmpGreekExchange.NAME.equals(greekSites.getFirst().name())) {
                SmpGreekExchange.support(greekSites.getFirst(),chunk);
            }
        }
        var sites=plan(gen,island,level,random);
        if (district.id().equals(SmpWomenOrchard.ID)) SmpWomenOrchard.grow(island,sites,chunk);
        if(!district.stilts())lanes.get(island).draw(chunk,umbrella);
        else SmpFishChannel.mark(sites,chunk);
        for(var site:sites) {
            if (SmpCircusPavilion.NAME.equals(site.name())) SmpCircusPavilion.footings(site, chunk);
            if (SmpWomenOrchard.RANGE.equals(site.name())) SmpWomenOrchard.supportTargets(site,chunk);
            site.draw(chunk);
            if(umbrella)SmpUmbrella.lightPlotApproach(chunk,site);
            if(district.id().equals("ilha_dos_moinhos") && !site.name().equals("grain_mill"))SmpGrainIsland.support(site,chunk);
            if(site.name().equals(SmpDojoTraining.DOJO))SmpDojoTraining.support(site,chunk);
            if (SmpCircusPavilion.NAME.equals(site.name())) {
                SmpCircusPavilion.access(site,chunk,circusWalks.getOrDefault(island,List.of()));
                SmpCircusPavilion.stage(site,chunk);
            }
            if(district.stilts())SmpFishChannel.support(site,chunk);
        }
        // Read ground for lanes and lamp foundations before this roof changes the heightmaps.
        if(umbrella)SmpUmbrella.grow(chunk,island,district.centerX(island));
        if(district.id().equals("ilha_dos_moinhos")) {
            var dock=quays.get(island);
            if(dock!=null)dock.draw(chunk);
            SmpGrainIsland.sow(chunk,island,sites);
        }
    }

    void drawGreekQuay(NaturalIslands.Island island,ChunkAccess chunk) {
        SmpGreekQuay.draw(greekQuays.get(island),chunk);
    }

    Point orchardLanding(NaturalIslands.Island island) {
        return orchardLandings.get(island);
    }

    BlockPos streetView(NaturalIslands.Island island,Site landmark) {
        if(SmpPorts.get(island.biomeIndex()).stilts())return SmpFishChannel.landing(landmark);
        return lanes.get(island).streetView(landmark);
    }

    static BlockPos counter(ServerLevel level,NaturalIslands.Island island) {
        var gen=(NaturalChunkGenerator)level.getChunkSource().getGenerator();
        var district=SmpPorts.get(island.biomeIndex());
        String name=district.streets().counterSite();
        for(var site:gen.routes.plan(gen,island,level,level.getChunkSource().randomState()))
            if(site.name().equals(name))for(var cell:site.model().cells())
                if(cell.state().is(district.counterBlock()))return site.at(cell);
        return null;
    }
}
