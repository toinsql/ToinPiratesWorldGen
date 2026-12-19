package com.com.toin.tpirateswg.tpirateswg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

import static net.minecraft.world.level.block.Blocks.*;

/** A seed-local relief survey. Only foundations are level. No live chunk access during planning. */
final class SmpTown {
    private static final int R=350, W=2*R+1, COUNT=W*W;
    private static final String[] HOMES=("armorer_house_1 ctov_plains butcher_shop_1 cartographer_1 "
            +"fisher_cottage_1 fletcher_house_1 library_1 library_2 masons_house_1 medium_house_1 "
            +"medium_house_2 small_house_1 small_house_3 small_house_6 tool_smith_1 temple_3 "
            +"weaponsmith_1 ctov_beach house_2").split(" ");
    private final short[] height=new short[COUNT];
    private final byte[] surface=new byte[COUNT];
    private final java.util.BitSet castleBasement=new java.util.BitSet();
    private final ArrayList<SmpModels.Placement> pieces=new ArrayList<>();
    private final ArrayList<Integer> entrances=new ArrayList<>();
    record Site(String name, SmpModels.Placement building, int entrance) {}
    private final ArrayList<Site> sites=new ArrayList<>();
    java.util.List<Site> sites() { return java.util.List.copyOf(sites); }

    // A pier may extend beyond the natural coast. Empty corners of its box are still ocean.
    Site supportingSite(BlockPos floor) {
        for (var site : sites) {
            var p = site.building();
            int x = floor.getX()-p.x, z = floor.getZ()-p.z;
            if (x<0 || z<0 || x>=p.model.width() || z>=p.model.length()) continue;
            for (var c : p.model.cells())
                if (c.x()==x && c.z()==z && p.y+c.y()==floor.getY() && c.state().getFluidState().isEmpty()) return site;
        }
        return null;
    }
    private final long salt;
    final int landWidth, landLength;
    final SmpSkyline skyline;
    private final XoroshiroRandomSource random;
    private static final byte LOT=1, PATH=2, TREE=3;
    private static int index(int x,int z) { return (z+R)*W+x+R; }

    static double shore(long salt, double x, double z) {
        double a=Math.atan2(z,x);
        double coast=240 + 24*Math.sin(3*a+.5)+16*Math.cos(5*a-.8)
                +32*NaturalIslands.noise(salt+2,x/62,z/62)+9*NaturalIslands.noise(salt+5,x/16,z/16)
                - Math.hypot(x,z);
        // A west-facing cove. Make the mouth navigable even on seeds with a broad headland.
        double mouth=Math.max(x+193,Math.abs(z)-39+5*Math.sin(x/13));
        coast=Math.min(coast,mouth);
        double spit=42-Math.hypot((x+181)*1.25,(z-60)*.92)+6*NaturalIslands.noise(salt+13,x/23,z/23);
        double bluff=82-Math.hypot(x+111,z+40)+5*NaturalIslands.noise(salt+41,x/26,z/26);
        return Math.max(coast,Math.max(spit,bluff));
    }

    SmpTown(long seed) {
        salt=seed;
        random=new XoroshiroRandomSource(seed^8239217);
        int west=R,east=-R,north=R,south=-R;
        for(int z=-R;z<=R;z++) for(int x=-R;x<=R;x++) {
            double inland=shore(salt,x,z);
            double ridge=Math.max(0,1-Math.hypot(x,z+38)/233);
            double folds=16*noise(4,x,z,57)+5*noise(15,x,z,17)+1.5*noise(9,x,z,6);
            // A broad irregular shoulder carries the summit beyond the square template.
            double shoulder=49-.53*Math.max(0,Math.hypot(x+4,z+38)-59)
                    +5*noise(10,x,z,28)+2*noise(12,x,z,11);
            double land=63+Math.min(inland*.44,Math.max(4,Math.max(shoulder,7+ridge*48+folds)));
            height[index(x,z)]=(short)Math.floor(Math.max(25,inland<0?62+inland*.72:land));
            if(height[index(x,z)]>=63) {
                west=Math.min(west,x);
                east=Math.max(east,x);
                north=Math.min(north,z);
                south=Math.max(south,z);
            }
        }
        landWidth=east-west+1;
        landLength=south-north+1;

        var doors=entrances;
        // Coordinates are districts and entrances. All buildings, ships and trees are imported.
        place("fort",0,-40,110,0,0,doors);
        place("castle",-112,-36,87,0,4,doors);
        place("fountain_01",7,68,87,0,0,doors);
        place("meeting_point_2",114,-16,88,1,0,doors);
        place("port",-207,0,63,0,7,doors);
        int harbour=doors.isEmpty()?-1:doors.getLast();
        place("tower",-196,62,70,1,0,doors);
        float[] ceiling=blendHills(16);
        var landings=new ArrayList<SmpModels.Placement>();
        // Each floating landing follows its own beach. The approach stays off the ship's beam.
        for(int side=0;side<3;side++) {
            int dx=side==0?1:0, dz=side==1?1:side==2?-1:0;
            int r=160;
            while(r<311 && at(dx*r,dz*r)>62) r++;
            String name=new String[]{"market","center","cartographer_tower"}[side];
            var m=SmpModels.get(name,new int[]{1,0,1}[side]);
            if(m==null) continue;
            // Centre the deck entrance on the last dry column. The piers are asymmetric.
            int x=side==0?r+m.width()/2:side==1?m.width()/2-16:0;
            int z=side==0?m.length()/2-6:side==1?r+m.length()/2:-r-(m.length()-1)/2;
            var deck=new SmpModels.Placement(m,x,62,z);
            landings.add(deck);
            doors.add(index(dx*(r-1),dz*(r-1)));
            sites.add(new Site(name,deck,doors.size()-1));
            for(var c:m.cells()) surface[index(deck.x+c.x(),deck.z+c.z())]=LOT;
        }

        for(int attempt=0,count=0;attempt<6000 && count<89;attempt++) {
            int x=random.nextInt(409)-204, z=random.nextInt(393)-196;
            double r=Math.hypot(x,z);
            if (r>204 || at(x,z)<70 || noise(77,x,z,52)<-.43) continue;
            String id=HOMES[count%HOMES.length];
            if(id.startsWith("ctov_")) {
                // A furnished coastal house below the town, masonry on the higher slopes.
                id=at(x,z)<=78?"ctov_beach":"ctov_plains";
                if(SmpModels.get(id,0)==null) id="small_house_6";
            }
            int turns=random.nextInt(4);
            var m=SmpModels.get(id,turns);
            if (m==null) break;
            int w=m.width()/2, l=m.length()/2;
            if (!clear(x,z,w+8,l+8,65)) continue;
            // Prefer shoulders and saddles. Reject a steep site instead of cutting a cliff.
            int low=319, high=-64, cap=319;
            for(int b=z-l;b<=z+l;b++) for(int a=x-w;a<=x+w;a++) {
                int y=at(a,b);
                low=Math.min(low,y);
                high=Math.max(high,y);
                cap=Math.min(cap,(int)ceiling[index(a,b)]);
            }
            if(high-low>7) continue;
            int ground=(low+high+1)/2;
            if(ground>=cap || !fitsSlope(x,z,w,l,ground)) continue;
            place(id,x,z,ground,turns,0,doors);
            count++;
        }
        blendHills(4);
        if (!doors.isEmpty()) {
            // Secure a direct uphill route from the harbour before adding the neighbourhoods.
            if(SmpModels.get("fort",0)!=null && SmpModels.get("port",0)!=null)
                connect(java.util.List.of(doors.getFirst(),harbour));
            connect(doors);
            shortenDetours();
        }
        pieces.addAll(landings);
        moor(-270,53,1);
        moor(-265,-66,3);
        moor(78,278,2);
        int buildings=pieces.size();
        int lights=lightStreets();
        for(int n=0;n<14000;n++) {
            int x=random.nextInt(579)-289, z=random.nextInt(579)-289;
            if(at(x,z)<64 || noise(19,x,z,22)<-.45) continue;
            boolean palm=at(x,z)<90 && random.nextInt(3)!=0;
            String model=palm?"medium_jungle_palm":random.nextBoolean()?"small_oak_tree":"medium_oak_tree";
            int turn=random.nextInt(4);
            var tree=SmpModels.get(model,turn);
            if(tree==null) continue;
            int tx=x-tree.width()/2, tz=z-tree.length()/2;
            // Read the rotated roots, including the off-centre palm. Seat every root on soil.
            int base=319, high=-64;
            boolean free=true;
            for(var c:tree.cells()) {
                int a=tx+c.x(), b=tz+c.z();
                byte use=surface[index(a,b)];
                if(use==LOT || use==TREE || (use==PATH && c.y()<7)) { free=false; break; }
                if(c.y()==0) {
                    base=Math.min(base,at(a,b));
                    high=Math.max(high,at(a,b));
                }
            }
            if(!free || base<65 || high-base>1) continue;
            for(var c:tree.cells()) {
                int a=tx+c.x(), b=tz+c.z();
                if(pathAt(a,b) && base+c.y()<=at(a,b)+3) { free=false; break; }
            }
            if(!free) continue;
            add(model,x,base,z,turn);
            for(var c:tree.cells()) {
                int i=index(tx+c.x(),tz+c.z());
                if(surface[i]==0) surface[i]=TREE;
            }
        }
        skyline=SmpSkyline.survey(this);
        com.mojang.logging.LogUtils.getLogger().info("SMP kingdom {} built sites, {} lamps and {} trees",
                buildings,lights,pieces.size()-buildings-lights);
    }

    private int lightStreets() {
        var plaza=SmpModels.get("fountain_01",0);
        if(plaza==null) return 0;
        // Reuse the complete hanging lamp on the north side of the imported plaza.
        var cells=Arrays.stream(plaza.cells()).filter(c->c.x()==24 && c.z()<=1)
                .map(c->new SmpModels.Cell(0,c.y(),c.z(),c.state())).toArray(SmpModels.Cell[]::new);
        if(cells.length!=10) return 0;
        var lamps=new SmpModels.Model[4];
        lamps[0]=new SmpModels.Model(1,2,cells);
        for(int t=1;t<4;t++) lamps[t]=lamps[t-1].clockwise();
        var placed=new java.util.BitSet(COUNT);
        var rng=new XoroshiroRandomSource(salt^90767);
        var candidates=new ArrayList<Integer>();
        for(int i=0;i<COUNT;i++) if(surface[i]==PATH) candidates.add(i);
        int count=0;
        // The quay is part of the port template, outside the street grid. Keep the
        // stone deck at y=63 intact and face the suspended lights toward the walkway.
        for (var site : sites) if (site.name().equals("port")) {
            var port = site.building();
            for (int offset : new int[]{44,56}) {
                pieces.add(new SmpModels.Placement(lamps[0],port.x+offset,port.y+8,port.z+72));
                count++;
            }
        }
        while(!candidates.isEmpty()) {
            int n=rng.nextInt(candidates.size()), i=candidates.get(n);
            candidates.set(n,candidates.getLast());
            candidates.removeLast();
            int x=i%W-R, z=i/W-R;
            if(placed.get(i) || height[i]<63) continue;
            for(int turn=0;turn<4;turn++) {
                int dx=turn==1?1:turn==3?-1:0, dz=turn==0?-1:turn==2?1:0;
                int near=index(x-dx,z-dz), base=index(x-2*dx,z-2*dz);
                if(surface[near]!=0 || surface[base]!=0 || height[base]!=height[near]
                        || Math.abs(height[base]-height[i])>1) continue;
                pieces.add(new SmpModels.Placement(lamps[turn],x-dx+Math.max(0,-dx),
                        height[base],z-dz+Math.max(0,-dz)));
                surface[base]=surface[near]=LOT;
                // Block light loses one level per axis step. On bends and hills
                // horizontal Euclidean spacing left full darkness between lamps.
                int lx=x-dx, lz=z-dz;
                for(int a=-12;a<=12;a++) for(int b=-12;b<=12;b++) {
                    int j=index(lx+a,lz+b);
                    int distance=Math.abs(a)+Math.abs(b)+Math.abs(height[base]+4-(height[j]+1));
                    if(distance<=12 || a*a+b*b<=49) placed.set(j);
                }
                count++;
                break;
            }
        }
        return count;
    }

    private void moor(int x,int z,int turn) {
        var ship=SmpModels.get("ship",turn);
        if(ship==null) return;
        // Leave a block of water below the keel at Y=59. Stay inside the protected bay.
        for(int offset=0;offset<=40;offset++) {
            int cx=x<0?x-offset:x, cz=x<0?z:z+offset;
            int left=cx-ship.width()/2, north=cz-ship.length()/2;
            if(left < -294 || north+ship.length()-1>334) break;
            boolean clear=true;
            // The layout assigns ocean beyond the -120 contour to the default generator.
            // Check the same chunk centres as SmpTerrain, or part of a hull can disappear.
            for(int a=(left&~15)+8;a<left+ship.width()+8;a+=16)
                for(int b=(north&~15)+8;b<north+ship.length()+8;b+=16)
                    if(shore(salt,a,b)<=-120) clear=false;
            if(!clear) continue;
            for(var c:ship.cells()) {
                if(c.y()<=6 && at(cx-ship.width()/2+c.x(),cz-ship.length()/2+c.z())>57) {
                    clear=false;
                    break;
                }
            }
            if(clear) { add("ship",cx,57,cz,turn); return; }
        }
    }

    private boolean fitsSlope(int x,int z,int w,int l,int y) {
        // Each metre of vertical separation needs at least one free horizontal step.
        for(var p:pieces) {
            int dx=Math.max(0,Math.max(p.x-x-w,x-w-(p.x+p.model.width()-1)));
            int dz=Math.max(0,Math.max(p.z-z-l,z-l-(p.z+p.model.length()-1)));
            if(Math.abs(y-at(p.x,p.z))+2>dx+dz) return false;
        }
        return true;
    }

    // Relax at several scales before rounding. Integer-only averaging used to trap
    // large height errors in the first few columns outside rectangular foundations.
    private float[] blendHills(int radius) {
        float[] field=new float[COUNT], next=new float[COUNT];
        for(int i=0;i<COUNT;i++) field[i]=next[i]=height[i];
        for(int step=radius;step>=1;step/=2) {
            for(int pass=0;pass<4;pass++) {
                for(int z=-300;z<=300;z++) for(int x=-300;x<=300;x++) {
                    int i=index(x,z);
                    if(surface[i]==LOT || height[i]<=63) continue;
                    float mean=(field[i-step]+field[i+step]+field[i-step*W]+field[i+step*W])*.25f;
                    // Retain the original folds away from the sites and keep the shoreline fixed.
                    next[i]=Math.max(64,field[i]*.44f+mean*.48f+height[i]*.08f);
                }
                float[] swap=field; field=next; next=swap;
            }
        }
        // Propagate the upper and lower limits of each foundation out into the
        // hillside. Two scan directions suffice for Manhattan distance on this grid.
        float[] lower=new float[COUNT], upper=new float[COUNT];
        for(int i=0;i<COUNT;i++) {
            boolean fixed=surface[i]==LOT || height[i]<=63;
            lower[i]=fixed?height[i]:0;
            upper[i]=fixed?height[i]:320;
        }
        for(int d:new int[]{1,-1}) {
            for(int j=W+1;j<COUNT-W-1;j++) {
                int i=d==1?j:COUNT-1-j;
                lower[i]=Math.max(lower[i],Math.max(lower[i-d],lower[i-d*W])-1);
                upper[i]=Math.min(upper[i],Math.min(upper[i-d],upper[i-d*W])+1);
            }
        }
        for(int i=0;i<COUNT;i++) {
            if(surface[i]!=LOT && height[i]>63)
                field[i]=Math.max(64,Math.min(upper[i],Math.max(lower[i],field[i])));
        }
        for(int d:new int[]{1,-1}) {
            for(int j=W+1;j<COUNT-W-1;j++) {
                int i=d==1?j:COUNT-1-j;
                if(surface[i]!=LOT && height[i]>63)
                    field[i]=Math.min(field[i],1+Math.min(field[i-d],field[i-d*W]));
            }
        }
        for(int i=0;i<COUNT;i++) if(surface[i]!=LOT && height[i]>63)
            height[i]=(short)Math.max(64,Math.round(field[i]));
        return upper;
    }

    private void add(String id,int x,int y,int z,int turns) {
        var m=SmpModels.get(id,turns);
        if(m!=null) pieces.add(new SmpModels.Placement(m,x,y,z));
    }

    private void place(String id,int x,int z,int ground,int turn,int depth,ArrayList<Integer> doors) {
        var m=SmpModels.get(id,turn);
        if (m==null) return;
        var p=new SmpModels.Placement(m,x,ground-depth,z);
        pieces.add(p);
        boolean port=id.equals("port");
        for(int a=p.x;a<p.x+m.width();a++) for(int b=p.z;b<p.z+m.length();b++) {
            int idx=index(a,b);
            surface[idx]=LOT;
            height[idx]=(short)ground;
        }
        if(id.equals("castle")) {
            // The model omits air. Keep the void above the cellar floor and the
            // lower walkways, including ladders, without hollowing the whole courtyard.
            for(var c:m.cells()) if(c.y()<=1) castleBasement.set(index(p.x+c.x(),p.z+c.z()));
        }
        if(port) {
            // The port template supplies its own seabed, quay and water.
            doors.add(index(p.x+m.width(),z+29));
        } else if (id.equals("fort")) {
            // Gran Fuerte opens east. Its south facade is a solid wall.
            doors.add(index(p.x+m.width(),z));
        } else {
            // Surveyed edges of the paths in the source templates, before rotation.
            // A door inside the house can be several blocks away from the garden gate.
            int w=(turn%2==0?m.width():m.length()), l=(turn%2==0?m.length():m.width());
            int[] gate=switch(id) {
                case "armorer_house_1" -> new int[]{12,l};
                case "butcher_shop_1", "fletcher_house_1" -> new int[]{-1,8};
                case "cartographer_1" -> new int[]{14,l};
                case "fisher_cottage_1" -> new int[]{13,-1};
                case "library_1" -> new int[]{-1,11};
                case "library_2" -> new int[]{-1,10};
                case "masons_house_1", "weaponsmith_1" -> new int[]{3,-1};
                case "medium_house_1", "medium_house_2", "tool_smith_1" -> new int[]{7,-1};
                case "small_house_1", "small_house_6" -> new int[]{3,l};
                case "small_house_3" -> new int[]{-1,4};
                case "temple_3" -> new int[]{-1,5};
                case "tower", "ctov_beach" -> new int[]{5,-1};
                case "ctov_plains" -> new int[]{4,l};
                case "meeting_point_2" -> new int[]{12,l};
                default -> new int[]{w/2,l};
            };
            int u=gate[0], v=gate[1];
            for(int i=0;i<turn;i++) {
                int old=u;
                u=l-1-v;
                v=old;
                int oldLength=l;
                l=w;
                w=oldLength;
            }
            doors.add(index(p.x+u,p.z+v));
        }
        sites.add(new Site(id,p,doors.size()-1));
    }

    private boolean clear(int x,int z,int w,int l,int min) {
        for(int b=z-l;b<=z+l;b++) for(int a=x-w;a<=x+w;a++) {
            int i=index(a,b);
            if(surface[i]!=0 || height[i]<min) return false;
        }
        return true;
    }

    private double noise(int n,int x,int z,double scale) {
        return NaturalIslands.noise(salt+n,x/scale,z/scale);
    }

    private record Step(int i,int cost) {}
    private static final int[] CARDINAL={1,-1,W,-W};

    private static int blocks(int a,int b) {
        return Math.abs(a%W-b%W)+Math.abs(a/W-b/W);
    }

    private void pave(int i) {
        for(int a=-1;a<=1;a++) for(int b=-1;b<=1;b++) {
            int j=i+a+b*W;
            if(surface[j]!=LOT && height[j]>=63) surface[j]=PATH;
        }
    }

    // The initial spanning network can put neighbouring houses on opposite ends of a long walk.
    // Close short gaps first. Recheck the actual walk after each link so one lane can serve many pairs.
    private void shortenDetours() {
        record Pair(int from,int to,int direct) {}
        var pairs=new ArrayList<Pair>();
        for(int a=0;a<entrances.size();a++) for(int b=a+1;b<entrances.size();b++) {
            int from=entrances.get(a), to=entrances.get(b), direct=blocks(from,to);
            if(direct<=100) pairs.add(new Pair(from,to,direct));
        }
        pairs.sort(Comparator.comparingInt(Pair::direct));
        int[] distance=new int[COUNT], queue=new int[COUNT], parent=new int[COUNT];
        var frontier=new PriorityQueue<>(Comparator.comparingInt(Step::cost).thenComparingInt(Step::i));
        for(var pair:pairs) {
            int start=pair.from, goal=pair.to, limit=2*pair.direct+12;
            int tail=1;
            queue[0]=start;
            distance[start]=1;
            for(int head=0;head<tail && distance[goal]==0;head++) {
                int i=queue[head];
                if(distance[i]>limit) break;
                for(int d:CARDINAL) {
                    int j=i+d;
                    if(surface[j]!=PATH || distance[j]!=0 || Math.abs(height[i]-height[j])>1) continue;
                    distance[j]=distance[i]+1;
                    queue[tail++]=j;
                }
            }
            boolean served=distance[goal]!=0;
            for(int k=0;k<tail;k++) distance[queue[k]]=0;
            if(served) continue;

            // A* on dry ground only. Reuse paving and favour gentle slopes, without levelling terrain.
            // Six is the cheapest step. Allow for the extra cost of going around a large lot,
            // then check the actual step count before touching the street plan.
            frontier.clear();
            frontier.add(new Step(start,1+6*pair.direct));
            distance[start]=1;
            tail=1;
            while(!frontier.isEmpty()) {
                var step=frontier.remove();
                int i=step.i;
                if(step.cost!=distance[i]+6*blocks(i,goal)) continue;
                if(i==goal) {
                    int length=0;
                    for(int j=goal;j!=start;j=parent[j]) length++;
                    if(length<=limit) {
                        for(int j=goal;j!=start;j=parent[j]) if(surface[j]!=PATH) pave(j);
                    }
                    break;
                }
                for(int d:CARDINAL) {
                    int j=i+d, rise=Math.abs(height[i]-height[j]);
                    if(surface[j]==LOT || height[j]<63 || rise>1) continue;
                    if(distance[j]!=0 && distance[j]<=distance[i]+6) continue;
                    int cost=distance[i]+6;
                    if(surface[j]!=PATH) {
                        // Follow the folds between gardens instead of tracing foundation rectangles.
                        cost+=Math.max(1,5+rise*4+(int)(6*noise(29,j%W,j/W,10)));
                        for(int edge:CARDINAL) if(surface[j+edge]==LOT) cost+=4;
                    }
                    int estimate=cost+6*blocks(j,goal);
                    if(estimate>1+12*limit || distance[j]!=0 && distance[j]<=cost) continue;
                    if(distance[j]==0) queue[tail++]=j;
                    distance[j]=cost;
                    parent[j]=i;
                    frontier.add(new Step(j,estimate));
                }
            }
            for(int k=0;k<tail;k++) distance[queue[k]]=0;
        }
    }

    private void connect(java.util.List<Integer> doors) {
        // Grow streets to the nearest unserved entrance. Each new street becomes a
        // starting point, so neighbours share lanes instead of radiating from the fort.
        var frontier=new PriorityQueue<>(Comparator.comparingInt(Step::cost).thenComparingInt(Step::i));
        int[] distance=new int[COUNT], parent=new int[COUNT];
        boolean[] target=new boolean[COUNT];
        for(int door:doors) target[door]=true;
        int remaining=doors.size();
        Arrays.fill(distance,Integer.MAX_VALUE);
        int start=doors.getFirst();
        frontier.add(new Step(start,0));
        distance[start]=0;
        int[] offsets={1,-1,W,-W,W+1,W-1,-W+1,-W-1};
        while(!frontier.isEmpty()) {
            var step=frontier.remove();
            int i=step.i();
            if(distance[i]!=step.cost()) continue;
            if(target[i]) {
                target[i]=false;
                remaining--;
                for(int branch=i; ; branch=parent[branch]) {
                    pave(branch);
                    if(distance[branch]==0) break;
                    distance[branch]=0;
                    frontier.add(new Step(branch,0));
                }
                if(remaining==0) break;
            }
            for(int offset:offsets) {
                int j=i+offset;
                if(surface[j]==LOT || height[j]<63 || Math.abs(height[i]-height[j])>1) continue;
                int next=step.cost()+(surface[j]==PATH?2:(Math.abs(offset)==1||Math.abs(offset)==W?10:14)
                        +Math.abs(height[i]-height[j])*13+(int)(8*noise(29,j%W,j/W,10)));
                if(next>=distance[j]) continue;
                distance[j]=next;
                parent[j]=i;
                frontier.add(new Step(j,next));
            }
        }
    }

    int floor(int x,int z) {
        if (x>=-241 && x<=-174 && z>=-40 && z<=39 && SmpModels.get("port",0)!=null) return 55;
        if(Math.abs(x)<=R && Math.abs(z)<=R && castleBasement.get(index(x,z))) return at(x,z)-4;
        return at(x,z);
    }

    int at(int x,int z) {
        return Math.abs(x)>R || Math.abs(z)>R ? 25 : height[index(x,z)];
    }

    boolean pathAt(int x,int z) {
        return Math.abs(x)<=R && Math.abs(z)<=R && surface[index(x,z)]==PATH;
    }

    java.util.List<BlockPos> entrances() {
        return entrances.stream().map(i->new BlockPos(i%W-R,height[i],i/W-R)).toList();
    }

    java.util.List<SmpModels.Placement> placements() {
        return java.util.List.copyOf(pieces);
    }

    private static Block optional(String name,Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("biomesoplenty",name)).orElse(fallback);
    }

    // Read the finished plan on both sides of chunk boundaries. Keep doorsteps,
    // isolated bumps and changes of direction intact.
    private Direction uphill(int x, int z, int y) {
        Direction rise = null;
        for (var d : Direction.Plane.HORIZONTAL) {
            int dx = d.getStepX(), dz = d.getStepZ();
            if (!pathAt(x-dx,z-dz) || at(x-dx,z-dz) != y-1
                    || !pathAt(x+dx,z+dz) || at(x+dx,z+dz) < y) continue;
            if (rise != null) return null;
            rise = d;
        }
        return rise;
    }

    private Direction stairAt(int x, int z, int y) {
        var rise = uphill(x,z,y);
        if (rise == null || entrances.contains(index(x,z))) return null;
        for (int side = -1; side <= 1; side += 2) {
            int a = x + side*rise.getStepZ(), b = z + side*rise.getStepX();
            if (pathAt(a,b) && at(a,b) == y && !entrances.contains(index(a,b)) && uphill(a,b,y) == rise)
                return rise;
        }
        return null;
    }

    void decorate(ChunkAccess chunk) {
        var pos=new BlockPos.MutableBlockPos();
        var cp=chunk.getPos();
        var bush=optional("bush",SHORT_GRASS);
        for(int i=0;i<16;i++) for(int k=0;k<16;k++) {
            int x=cp.getBlockX(i),z=cp.getBlockZ(k), y=at(x,z);
            if(y<63) continue;
            byte area=surface[index(x,z)];
            if(area==LOT) continue;
            double scatter=noise(22,x,z,1.25);
            if(area==PATH) {
                Block paving=scatter>.36?COBBLESTONE:scatter<-.37?GRAVEL:noise(33,x,z,8)>.1?ANDESITE:DIRT_PATH;
                var rise = stairAt(x,z,y);
                var floor = rise == null ? paving.defaultBlockState()
                        : ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,rise);
                chunk.setBlockState(pos.set(x,y,z),floor,false);
            } else if(y>=65 && scatter>.05) {
                double patch=noise(17,x,z,6);
                Block plant=patch>.34?(scatter<.3?POPPY:noise(30,x,z,18)<0?OXEYE_DAISY:DANDELION)
                        : patch<-.28?bush:SHORT_GRASS;
                chunk.setBlockState(pos.set(x,y+1,z),plant.defaultBlockState(),false);
            }
        }
        for(var p:pieces) p.draw(chunk,pos);
    }
}
