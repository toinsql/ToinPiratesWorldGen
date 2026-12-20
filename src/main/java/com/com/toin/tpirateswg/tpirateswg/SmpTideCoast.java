package com.com.toin.tpirateswg.tpirateswg;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import static net.minecraft.world.level.block.Blocks.*;

/** South-facing tidal shelf on new charts. All positions are relative to the selected bay. */
final class SmpTideCoast {
    private record Piece(String model,int x,int z,int y,int turn,String zone,String loot) {}
    private record Plan(int harborOffset,int harborDrift,int grottoZ,List<Piece> pieces) {}
    private record Lot(Piece piece,SmpModels.Placement placement,BitSet cells) {}
    private static final Map<SmpModels.Model,BitSet> MASKS=new java.util.concurrent.ConcurrentHashMap<>();
    private static BitSet mask(SmpModels.Model model) {
        return MASKS.computeIfAbsent(model,m->{
            var cells=new BitSet();
            for(var c:m.cells())if(!c.state().isAir())
                cells.set((c.y()*m.length()+c.z())*m.width()+c.x());
            return cells;
        });
    }
    private static final Plan PLAN=read();
    private static Plan read() {
        try(var reader=new InputStreamReader(Objects.requireNonNull(SmpTideCoast.class.getResourceAsStream(
                "/data/tpirateswg/tide_coast.json")),StandardCharsets.UTF_8)) {
            var plan=new Gson().fromJson(reader,Plan.class);
            var names=new HashSet<String>();
            for(var p:plan.pieces)
                if(!names.add(p.model) || !Set.of("land","water","sea","path","peak","cavern").contains(p.zone))
                    throw new IllegalArgumentException(p.model);
            return plan;
        } catch(java.io.IOException e) {throw new ExceptionInInitializerError(e);}
    }
    static int grottoZ() {return PLAN.grottoZ;}
    static int vaultDrift(long seed) {
        return Math.floorMod((int)(seed>>>24),7)-3;
    }
    static int harbor(NaturalIslands.Island i) {
        return PLAN.harborOffset+Math.floorMod((int)(i.salt()>>>16),2*PLAN.harborDrift+1)-PLAN.harborDrift;
    }
    static void residents(net.minecraft.server.level.ServerLevel level,net.minecraft.world.level.ChunkPos cp,
                          NaturalIslands.Island island,SmpPorts district) {
        var road=PLAN.pieces.stream().filter(p->p.zone.equals("path")).findFirst().orElseThrow();
        var server=level.getServer();
        for(int dz:new int[]{-3,0,3}) {
            var feet=new BlockPos(district.centerX(island)+harbor(island)+road.x+Integer.signum(dz),
                    road.y+1,district.centerZ(island)+road.z+dz);
            if(!cp.equals(new net.minecraft.world.level.ChunkPos(feet)))continue;
            server.tell(new net.minecraft.server.TickTask(server.getTickCount(),()->{
                var chunk=level.getChunkSource().getChunkNow(cp.x,cp.z);
                if(chunk==null || !chunk.getBlockState(feet.below()).is(COBBLESTONE)
                        || !chunk.getBlockState(feet).isAir() || !chunk.getBlockState(feet.above()).isAir())return;
                var role=dz<0?VillagerProfession.CARTOGRAPHER:dz>0?VillagerProfession.FISHERMAN:VillagerProfession.FARMER;
                var resident=EntityType.VILLAGER.spawn(level,feet,MobSpawnType.STRUCTURE);
                if(resident!=null) {
                    resident.setVillagerData(resident.getVillagerData().setProfession(role));
                    resident.setPersistenceRequired();
                    resident.addTag("tpirateswg_ilha_das_mares_resident");
                    com.mojang.logging.LogUtils.getLogger().info("SMP tide market {} {}",role,feet);
                }
            }));
        }
    }
    static boolean near(NaturalIslands.Island i,SmpPorts p,int x,int z,int buffer) {
        return Math.abs(x-p.centerX(i))<=196+buffer && Math.abs(z-p.centerZ(i)+12)<=176+buffer;
    }

    private final int cx,cz,port;
    private final long seed;
    private final List<Lot> lots=new ArrayList<>();
    private final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
    private final ChunkAccess chunk;
    private SmpTideCoast(ChunkAccess chunk,NaturalIslands.Island island,SmpPorts district) {
        this.chunk=chunk;
        cx=district.centerX(island);
        cz=district.centerZ(island);
        port=harbor(island);
        seed=island.salt();
        for(var p:PLAN.pieces) {
            var model=Objects.requireNonNull(SmpModels.coastal(p.model,p.turn),p.model);
            int dx=switch(p.zone) {
                case "peak" -> p.x;
                // The full stair and vault fit inside the naturally open span at all seven offsets.
                case "cavern" -> p.x+vaultDrift(seed);
                case "sea" -> p.x+Math.floorMod((int)seed,19)-9;
                default -> port+p.x;
            };
            lots.add(new Lot(p,new SmpModels.Placement(model,cx+dx,p.y,cz+p.z),mask(model)));
        }
    }
    static void decorate(ChunkAccess chunk,NaturalIslands.Island island,SmpPorts district) {
        var coast=new SmpTideCoast(chunk,island,district);
        var cp=chunk.getPos();
        for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)
            for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++)coast.column(x-coast.cx,z-coast.cz);
        coast.palms();
        for(var lot:coast.lots)coast.place(lot);
        coast.bankLights();
        if(Math.abs(cp.getMiddleBlockX()-coast.cx)<=32
                && Math.abs(cp.getMiddleBlockZ()-coast.cz-grottoZ())<=32)
            district.draw(chunk,island);
    }

    private double noise(int x,int z,double scale,int salt) {
        return NaturalIslands.noise(seed^salt,x/scale,z/scale);
    }
    private static double fade(double t) {return NaturalIslands.fade(Mth.clamp(t,0.,1.));}
    private static double sq(double x) {return x*x;}
    private static double dome(double x,double z,double rx,double rz) {
        return Math.sqrt(Math.max(0,1-sq(x/rx)-sq(z/rz)));
    }
    private int shelf(int x,int z) {
        double grain=noise(x,z,5,31), ripple=noise(x,z,17,73);
        double shore=23+11*ripple+4*grain+8*Math.sin(x*.077);
        double inland=shore-z;
        double height=56+12*fade((inland+12)/21)+19*fade(inland/60)+grain*1.8+ripple*3;
        // Weathered headlands rise out of the limestone. The crest recedes inland.
        double ridge=66+85*dome(x+18+ripple*8,z+90+grain*5,117,59)+13*ripple+6*grain;
        if(z< -30)height=Math.max(height,ridge);
        double head=dome(x+44+grain*1.4,z+31+ripple*2,34,37);
        if(head>0)height=Math.max(height,78+68*Math.pow(head,.53)+grain*2);
        height=Mth.lerp(fade((12-Math.hypot(x+44,z+31))/5),height,145);
        double spur=dome(x+83+grain*2,z+8,26,53);
        if(spur>0)height=Math.max(height,62+53*Math.sqrt(spur)+ripple*6+grain*2);
        // Offset buttresses on the sea face break the uniform arch silhouette.
        double spine=x+112+grain*3;
        // Scour behind the sea bridge opens a daylight channel to the cove.
        double inlet=dome(x+115+4*ripple,z-10+4*grain,33,42);
        if(inlet>0)height=Mth.lerp(fade(inlet*2.2),height,53+grain*3);
        // A bend to the west connects the back of the bridge to open water.
        double outlet=fade((-x-110)/21.)*fade((27-Math.abs(z+4+5*ripple+.12*(x+132)))/12.);
        height=Mth.lerp(outlet,height,53+grain*2+ripple);
        double arch=dome(spine,z-35+ripple*5+spine*.17,45,10+2*ripple);
        if(arch>0)height=Math.max(height,54+51*Math.pow(arch,.62)+grain*5+7*ripple+.21*spine);
        double seaward=dome(x+142+3*grain,z-44+4*ripple,15,17);
        double landward=dome(x+84+4*ripple,z-28+3*grain,18,22);
        if(seaward>0)height=Math.max(height,57+44*seaward+4*grain);
        if(landward>0)height=Math.max(height,56+61*landward+5*ripple);
        double stacks=dome(x-116+grain*3,z-16,26,44);
        if(stacks>0)height=Math.max(height,61+43*Math.sqrt(stacks)+grain*4);
        // Low sand spits break up the approach without closing the boat channel.
        height+=14*dome(x+64+grain*3,z-67+ripple*4,15,10)
                +13*dome(x-106,z-85+grain,12,10)+12*dome(x+91,z-101,8,7);
        // Fan of scree below the cave mouth, with a rounded crest descending to the beach.
        double toe=Math.max(0,z-6);
        if(z>=0 && z<41 && Math.abs(x+44)<20) {
            double axis=x+44-3*Math.sin(toe*.17);
            double fan=85.0-.74*toe-.064*sq(axis)+.6*ripple*fade(toe/15);
            height=Math.max(height,fan);
        }
        // The old tidal chamber sits behind the ridge. Follow the gully up from the docks.
        double channel=x-6*Math.sin((z+40)*.13)-2*ripple;
        if(z>=grottoZ()+24 && z<4) {
            double bed=65+10*fade((z+40)/24.)+grain;
            height=Mth.lerp(fade((17-Math.abs(channel))/9.)*fade((4.-z)/13),height,bed);
        }
        double market=64+Math.max(0,24-z)*.31+Math.max(0,Math.abs(x-port)-12)*.22+grain*.65;
        double local=Math.max(Math.abs(x-port)-26,Math.max(-z-10,z-25));
        height=Mth.lerp(fade((10-local)/10),height,market);
        double bay=fade(((x>=port?74:40)-Math.abs(x-port))/9.);
        // Pale submerged shoals flank the deeper approach to the wharf.
        double fairway=x-port-16-7*Math.sin(z*.05);
        double shoal=fade((z-27)/14.)*fade((119-z)/24.)*fade((Math.abs(fairway)-8)/17.);
        height=Mth.lerp(fade((z-21-2*ripple)/7.)*bay,height,55+ripple*2+shoal*(4+grain));
        if(z>=25 && z<=28 && Math.abs(x-port)<3)height=64-(z-25);
        for(var lot:lots) {
            var p=lot.piece;
            if(!p.zone.equals("land") && !p.zone.equals("path"))continue;
            var b=lot.placement;
            int u=x+cx-b.x,v=z+cz-b.z;
            if(u>=0 && u<b.model.width() && v>=0 && v<b.model.length()
                    && lot.cells.get(v*b.model.width()+u))return p.y;
        }
        return (int)Math.round(height);
    }
    private boolean occupied(int x,int y,int z) {
        if(x>=-24 && x<24 && z>=grottoZ()-24 && z<grottoZ()+24 && y>=50 && y<98) {
            var grotto=SmpModels.coastal("tide_grotto",0);
            if(mask(grotto).get(((y-50)*48+z-grottoZ()+24)*48+x+24))return true;
        }
        for(var lot:lots) {
            var b=lot.placement;
            int u=x+cx-b.x,v=z+cz-b.z;
            if(y>=b.y && u>=0 && u<b.model.width() && v>=0 && v<b.model.length()
                    && lot.cells.get(((y-b.y)*b.model.length()+v)*b.model.width()+u))return true;
        }
        return false;
    }

    private void set(int x,int y,int z,Block block) {
        pos.set(cx+x,y,cz+z);
        if(!chunk.getBlockState(pos).is(block))chunk.setBlockState(pos,block.defaultBlockState(),false);
    }
    private void column(int x,int z) {
        int edge=Math.min(196-Math.abs(x),176-Math.abs(z+12));
        if(edge<=0)return;
        int old=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,cx+x,cz+z);
        int top=(int)Math.round(Mth.lerp(fade(edge/38.),old,shelf(x,z)));
        double grain=noise(x,z,5,31), ripple=noise(x,z,17,73);
        int jitter=(int)Math.round(ripple*2);
        int roll=Math.floorMod((int)(seed^(x*73428767L)^(z*912931L)^(x*z*971L)),997);
        boolean cliff=top>85 && (Math.abs(x+44)<35 && z> -47 || x< -67 || x>83);
        boolean beach=top<=66+jitter;
        boolean voidBelow=false;
        int from=Math.max(40,Math.min(49,top-5));
        for(int y=from;y<=Math.max(Math.max(62,old),top);y++) {
            Block b;
            boolean nextVoid=false;
            if(y>top)b=y<=62?WATER:AIR;
            // A vaulted karst pocket behind the ravine lets the upper canopy breathe.
            else if(y>=98 && y<115 && sq((x+grain*3)/26.)+sq((z-grottoZ()+ripple*5)/30.)
                    +sq((y-96)/18.)<1)b=AIR;
            else {
                double a=x+44+.10*(z+6), h=y-113;
                // Eroded sockets, nasal cleft and the vaulted lower sea cave.
                boolean face=z>=-29 && z<=10 && Math.abs(a)<30;
                double eye=Math.abs(a)-8;
                double socketHeight=h-6-.24*eye;
                double brow=sq(eye/5.2)+sq(socketHeight/(socketHeight>0?4.3:5.0));
                boolean socket=face && (brow<1+ripple*.07
                        || Math.abs(a)<(116-y)*.43 && y>=106 && y<116 && (y>107 || Math.abs(a)>1));
                // The cheekbones project beyond the jaw. Above them the forehead curves back into the ridge.
                double width=y>=139 ? 0 : y>=113 ? Math.sqrt(Math.max(0,1-sq((y-113)/26.)))*18
                        : 13+5*fade((y-101)/10.);
                boolean bone=face && y>=96 && Math.abs(a)<width;
                boolean recess=face && y>=99 && y<139 && z> -9
                        && Math.abs(a)<19 && (Math.abs(a)>width || z>5-.021*sq(a)-.015*sq(y-115));
                boolean vault=face && y>85 && sq((x+44)/14.)+sq((y-90)/13.)<1+ripple*.1
                        && !(y>98 && Math.floorMod(x,4)<2 && z> -10);
                boolean bridge=x< -82 && z>3+5*ripple && z<62+4*grain && y>=52
                        && sq((x+112-.20*(y-64)+2.6*grain+2*ripple)/(18+2*ripple))
                           +sq(Math.max(0,y-66)/(22+3*grain))<1+ripple*.13;
                // A dogleg at the back of the waterfall connects the gallery to the arch.
                // Its low ceiling hides the second opening from boats outside the cove.
                boolean passage=x>=-113 && x<=-80 && y>=55 && y<=73
                        && sq((z-5-4*Math.sin((x+113)*.16)-grain)/6.)
                        +sq((y-62)/9.)<1+ripple*.1;
                boolean grotto=passage || (Math.abs(x+82)<21 && z> -11 && z<50
                        && sq((x+82)/15.)+sq((y-62)/17.)<1+ripple*.12)
                        || (Math.abs(x-108)<23 && z>7 && z<67
                        && sq((x-108)/14.)+sq((y-63)/14.)<1+ripple*.14);
                if(socket||vault||bridge||grotto||recess) {
                    b=y<=62?WATER:AIR;
                    if(grotto && roll%13==0 && !voidBelow)b=SEA_LANTERN;
                    if(vault && y==86 && Math.abs(x+44)>=9 && roll%7==0)b=SHROOMLIGHT;
                } else if(voidBelow && y>=94 && y<=105 && face && Math.abs(a)<15 && roll%11==0)
                    b=SHROOMLIGHT;
                else if(voidBelow && y<84 && (x>85 || x< -64) && roll%5==0)
                    b=roll%3==0?SEA_LANTERN:PRISMARINE;
                else if(y==top && top<=59 && top>=52 && x>port-35 && x<port+66 && z>28 && z<109) {
                    // Pale shallows with scattered light under the reef, outside the western gallery.
                    double reef=noise(x,z,12,461);
                    b=reef>.18 && roll%23==0 ? SEA_LANTERN :
                            reef>.12 && grain>.03 ? PRISMARINE_BRICKS : SAND;
                }
                else if(y==top)b=beach?SAND:cliff && roll%5==0?MOSS_BLOCK:GRASS_BLOCK;
                else if(y>=top-3 && !cliff)b=beach?SANDSTONE:DIRT;
                else if(bone && z>=-21) {
                    double weather=noise(x,y,6,237)+ripple*.35;
                    b=weather>.32 && (Math.abs(a)>12 || y>126) ? MOSS_BLOCK :
                            weather<-.36 ? TUFF : weather<.08 ? ANDESITE :
                            weather>.54 && roll%4==0 ? CALCITE : DIORITE;
                }
                else if(x< -67 && z>11 && z<64 && y>61) {
                    double seam=noise(x+z/2,y,8,415)+grain*.35+.25*ripple;
                    b=seam>.49 && y>72 ? MOSS_BLOCK : seam<-.44 ? TUFF :
                            seam<-.17 ? ANDESITE : roll%7==0 ? CALCITE : DIORITE;
                } else if(y>68 && y<top && z>-55 && z<54 && (x< -20 || x>74)) {
                    // Weathered limestone shelves change with height instead of vertical rock stripes.
                    double seam=noise(x+z/3,y,9,419)+ripple*.32;
                    boolean wet=Math.abs(x+80)<9 || Math.abs(x-106)<10;
                    b=seam>(wet?.16:.44) ? MOSS_BLOCK : seam<-.43 ? TUFF :
                            seam<-.12 ? ANDESITE : (roll+y)%9==0 ? DIORITE : STONE;
                } else b=Math.floorMod(y+jitter,11)<2?ANDESITE:roll%9==0?TUFF:STONE;
                boolean cavity=socket||vault||bridge||grotto;
                nextVoid=cavity;
            }
            set(x,y,z,b);
            // Grow from the actual underside of the limestone, never from open sky.
            boolean ceiling=voidBelow;
            voidBelow=nextVoid;
            if(ceiling && b!=AIR && b!=WATER && y>72 && y<135 && roll%11==0
                    && !(Math.abs(x+112)<12 && z>0)
                    && (x< -68 || x>90 || x< -25 && Math.abs(x+44)>14)) {
                int length=2+roll%5;
                for(int h=1;h<=length;h++) {
                    int v=y-h;
                    if(v<=65 || occupied(x,v,z) || !chunk.getBlockState(pos.set(cx+x,v,cz+z)).isAir())break;
                    boolean tip=h==length || v<=66 || occupied(x,v-1,z)
                            || !chunk.getBlockState(pos.set(cx+x,v-1,cz+z)).isAir();
                    var vine=(tip?CAVE_VINES:CAVE_VINES_PLANT).defaultBlockState()
                            .setValue(net.minecraft.world.level.block.CaveVines.BERRIES,(roll+h)%5==0);
                    chunk.setBlockState(pos.set(cx+x,v,cz+z),vine,false);
                    if(tip)break;
                }
            }
        }
        if(edge<9 || occupied(x,top+1,z))return;
        // Springs on the lips of two escarpments. Let the fluid engine follow the rock.
        if((x>=-81 && x<=-79 && z==13 || x>=106 && x<=107 && z==34) && top>80) {
            set(x,top,z,WATER);
            set(x,top+1,z,WATER);
            chunk.markPosForPostprocessing(pos.immutable());
            return;
        }
        if(top<61 && top>=51 && noise(x,z,12,461)>.33 && roll%5!=0
                && Math.abs(x-port-16-7*Math.sin(z*.05))>9) {
            // Colonies share a colour, broken up by smaller contrasting polyps.
            int colony=(int)Math.floor(8*noise(x,z,6,463));
            var coral=switch(Math.floorMod(colony+(roll%7==0?1:0),5)) {
                case 0 -> BRAIN_CORAL_BLOCK;
                case 1 -> FIRE_CORAL_BLOCK;
                case 2 -> BUBBLE_CORAL_BLOCK;
                case 3 -> TUBE_CORAL_BLOCK;
                default -> HORN_CORAL_BLOCK;
            };
            set(x,top+1,z,roll%19==0 ? SEA_LANTERN : coral);
            if(roll%4==0 && top<=59 && !occupied(x,top+2,z))
                set(x,top+2,z,roll%8==0 ? BRAIN_CORAL : TUBE_CORAL);
        } else if(top>=67 && !beach && roll%3!=0
                && chunk.getBlockState(pos.set(cx+x,top,cz+z)).is(net.minecraft.tags.BlockTags.DIRT)) {
            boolean thicket=noise(x,z,9,971)>-.04 && !(Math.abs(x+44)<6 && z>3 && z<38);
            boolean flowers=noise(x,z,4,974)>.24;
            set(x,top+1,z,thicket && (flowers || roll%7==0)?FLOWERING_AZALEA:thicket?AZALEA:
                    flowers ? (roll%2==0?TORCHFLOWER:BLUE_ORCHID) : roll%2==0?FERN:SHORT_GRASS);
        }
    }

    private void palms() {
        // Resolve the same root and slope for all chunks touched by one crown.
        var cp=chunk.getPos();
        int left=cp.getMinBlockX()-cx,north=cp.getMinBlockZ()-cz;
        for(int i=Math.floorDiv(left-4,8);i<=Math.floorDiv(left+19,8);i++)
            for(int j=Math.floorDiv(north-4,8);j<=Math.floorDiv(north+19,8);j++) {
                var rng=new SplittableRandom(seed^i*341873128712L^j*132897987541L);
                int x=i*8+rng.nextInt(1,7),z=j*8+rng.nextInt(1,7);
                if(Math.abs(x)>151 || Math.abs(z+12)>131 || rng.nextInt(6)==0)continue;
                var model=SmpModels.coastal("tide_palm"+rng.nextInt(6),rng.nextInt(4));
                int low=320,high=-64;
                for(var cell:model.cells())if(cell.y()==0) {
                    int h=shelf(x+cell.x()-3,z+cell.z()-3);
                    low=Math.min(low,h);
                    high=Math.max(high,h);
                }
                if(low<63 || high-low>3)continue;
                boolean fits=true;
                for(var cell:model.cells()) {
                    int u=x+cell.x()-3,v=z+cell.z()-3;
                    if(occupied(u,low+cell.y(),v) || (cell.y()>=5 && shelf(u,v)>=low+cell.y())) {
                        fits=false;
                        break;
                    }
                }
                if(!fits)continue;
                new SmpModels.Placement(model,cx+x,low,cz+z).draw(chunk,pos);
            }
    }
    // Seek a bare shoulder above each service, keeping the lamp and its base in this chunk.
    private void bankLights() {
        var cp=chunk.getPos();
        for(var lot:lots) {
            String light=switch(lot.piece.model) {
                case "tide_fruit", "sea_books", "tide_cloth" -> "tide_reed_light";
                case "tide_pilot", "kitchen", "tide_inn", "sea_loft" -> "tide_oak_light";
                case "tide_forge", "sea_pair", "tide_watch" -> "tide_torch_light";
                default -> null;
            };
            if(light==null)continue;
            var b=lot.placement;
            int x=b.x+b.model.width()/2,z=b.z+b.model.length()/2;
            if((x>>4)!=cp.x || (z>>4)!=cp.z)continue;
            var rng=new SplittableRandom(seed^light.hashCode()^lot.piece.model.hashCode());
            var lamp=Objects.requireNonNull(SmpModels.coastal(light,rng.nextInt(4)));
            int best=Integer.MAX_VALUE;
            SmpModels.Placement choice=null;
            for(int u=cp.getMinBlockX()+1;u<cp.getMaxBlockX();u++)
                outer:for(int v=cp.getMinBlockZ()+1;v<cp.getMaxBlockZ();v++) {
                    int distance=Math.abs(x-u)+Math.abs(z-v);
                    if(distance>13 || distance<3)continue;
                    int h=chunk.getHeight(Heightmap.Types.OCEAN_FLOOR,u,v);
                    if(h<63 || h>b.y+10 || h<b.y-3 || occupied(u-cx,h,v-cz))continue;
                    var soil=chunk.getBlockState(pos.set(u,h,v));
                    if(!soil.is(SAND) && !soil.is(GRASS_BLOCK))continue;
                    var piece=new SmpModels.Placement(lamp,u,h+1,v);
                    for(var cell:lamp.cells()) {
                        if(cell.state().isAir())continue;
                        int wx=piece.x+cell.x(),wy=piece.y+cell.y(),wz=piece.z+cell.z();
                        if(!chunk.getBlockState(pos.set(wx,wy,wz)).isAir()
                                || occupied(wx-cx,wy,wz-cz))continue outer;
                    }
                    int score=distance+2*Math.abs(h-b.y-6)+Math.abs(v-z+5)+rng.nextInt(4);
                    if(score<best) {best=score;choice=piece;}
                }
            if(choice!=null)choice.draw(chunk,pos);
            else com.mojang.logging.LogUtils.getLogger().warn("SMP missing bank light {}",light);
        }
    }

    // The dock templates mark their perimeter piles with bars at the waterline.
    // Continue only these anchors through uninterrupted water to the first solid bed.
    private void moor(SmpModels.Placement b) {
        var cp=chunk.getPos();
        for(var c:b.model.cells()) {
            if(c.y()!=0 || !c.state().is(IRON_BARS))continue;
            int x=b.x+c.x(),z=b.z+c.z();
            if((x>>4)!=cp.x || (z>>4)!=cp.z)continue;
            int bed=b.y-1;
            while(bed>49 && chunk.getBlockState(pos.set(x,bed,z)).is(WATER))bed--;
            if(bed<=49 || !chunk.getBlockState(pos.set(x,bed,z)).isFaceSturdy(
                    chunk,pos,net.minecraft.core.Direction.UP))continue;
            for(int h=bed+1;h<b.y;h++)
                chunk.setBlockState(pos.set(x,h,z),STRIPPED_SPRUCE_LOG.defaultBlockState(),false);
        }
    }

    // Suspend lights below the seaward eaves. Require clear headroom and
    // the original solid beam. Never replace porch furniture, plants or windows.
    private void lightPorch(SmpModels.Placement b) {
        var cp=chunk.getPos();
        for(var c:b.model.cells()) {
            if(c.y()<3 || c.y()>9 || c.state().isAir())continue;
            if(Math.floorMod(7*c.x()+11*c.z()+c.y(),c.y()<=5?3:6)!=0)continue;
            if(c.z()<b.model.length()/2)continue;
            int u=b.x+c.x(),v=b.z+c.z(),h=b.y+c.y();
            if((u>>4)!=cp.x || (v>>4)!=cp.z)continue;
            var beam=chunk.getBlockState(pos.set(u,h,v));
            if(beam.is(net.minecraft.tags.BlockTags.UNSTABLE_BOTTOM_CENTER)
                    || !beam.isFaceSturdy(chunk,pos,net.minecraft.core.Direction.DOWN,
                            net.minecraft.world.level.block.SupportType.CENTER))continue;
            if(!chunk.getBlockState(pos.set(u,h-1,v)).isAir()
                    || !chunk.getBlockState(pos.set(u,h-2,v)).isAir()
                    || !chunk.getBlockState(pos.set(u,h-3,v)).isAir())continue;
            chunk.setBlockState(pos.set(u,h-1,v),LANTERN.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.LanternBlock.HANGING,true),false);
        }
    }

    private void lightMooring(SmpModels.Placement placement) {
        // Light the faces encountered on arrival. The original fence post carries the lantern.
        var active=chunk.getPos();
        SmpModels.Cell marker=null;
        for(var cell:placement.model.cells()) {
            if(cell.y()<1 || cell.y()>4 || !cell.state().is(net.minecraft.tags.BlockTags.WOODEN_FENCES))continue;
            boolean free=java.util.Arrays.stream(placement.model.cells()).noneMatch(other->
                    other.x()==cell.x() && other.z()==cell.z() && other.y()==cell.y()+1 && !other.state().isAir());
            if(free && (marker==null || cell.z()>marker.z() || cell.z()==marker.z() && cell.x()<marker.x()))
                marker=cell;
        }
        if(marker==null)return;
        int x=placement.x+marker.x(), z=placement.z+marker.z(), y=placement.y+marker.y()+1;
        if((x>>4)!=active.x || (z>>4)!=active.z)return;
        pos.set(x,y,z);
        if(chunk.getBlockState(pos).isAir() && chunk.getBlockState(pos.below()).isFaceSturdy(
                chunk,pos.below(),net.minecraft.core.Direction.UP,net.minecraft.world.level.block.SupportType.CENTER))
            chunk.setBlockState(pos,LANTERN.defaultBlockState(),false);
    }

    private void place(Lot lot) {
        var b=lot.placement;
        var p=lot.piece;
        var cp=chunk.getPos();
        if(b.x>cp.getMaxBlockX() || b.x+b.model.width()<=cp.getMinBlockX()
                || b.z>cp.getMaxBlockZ() || b.z+b.model.length()<=cp.getMinBlockZ())return;
        b.draw(chunk,pos);
        if(p.zone.equals("water")) {
            moor(b);
            lightMooring(b);
        }
        if(p.zone.equals("land") || p.zone.equals("water"))lightPorch(b);
        if(p.loot==null || !(chunk instanceof ProtoChunk))return;
        // Select one authored container per destination independently of chunk order.
        for(var c:b.model.cells()) {
            boolean barrel=p.zone.equals("cavern") && c.state().is(BARREL);
            if(!barrel && !c.state().is(CHEST))continue;
            if(p.zone.equals("sea") && c.y()!=6 || p.zone.equals("peak") && c.y()!=18)continue;
            var at=new BlockPos(b.x+c.x(),b.y+c.y(),b.z+c.z());
            if(cp.getMinBlockX()>at.getX() || cp.getMaxBlockX()<at.getX()
                    || cp.getMinBlockZ()>at.getZ() || cp.getMaxBlockZ()<at.getZ())return;
            var tag=new CompoundTag();
            tag.putString("id",barrel?"minecraft:barrel":"minecraft:chest");
            tag.putInt("x",at.getX());
            tag.putInt("y",at.getY());
            tag.putInt("z",at.getZ());
            tag.putString("LootTable","minecraft:chests/"+p.loot);
            tag.putLong("LootTableSeed",seed^at.asLong());
            chunk.setBlockEntityNbt(tag);
            com.mojang.logging.LogUtils.getLogger().info("SMP tide cache {} {} {}",p.model,at,p.loot);
            return;
        }
    }
}
