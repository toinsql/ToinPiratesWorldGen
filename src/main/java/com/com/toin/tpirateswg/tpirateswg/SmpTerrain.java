package com.com.toin.tpirateswg.tpirateswg;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

import static net.minecraft.world.level.block.Blocks.*;

final class SmpTerrain {
    static final int GUITAR=-18, ROSES=-19, MEADOW=-20, ARCHERY=-21;
    static final int WHIRLPOOL=-22, HAND=-23, SPLIT=-24, ARCHIPELAGO=-25, COVE=-26;
    static final int FIELDS = -10;
    static final int RESORT=-11, BIRDS=-12, BAMBOO=-13, MAPLES=-14, CHEESE=-15, COCONUT=-16, MUSIC=-17;
    static final int BEACH=-1, RING=-2, STAR=-3, EGG=-4, SKULL=-5, TINY=-6, HUB=-7, VOLCANO=-8, TREE=-9;
    static int shape(SmpAtlas.Definition def) {
        if (def.id().equals("ilha_real")) return -31;
        if (def.id().equals("ilha_real_dominada") && !def.fallenKingdom()) return -32;
        if (def.hub()) return HUB;
        if (def.beach()) return BEACH;
        if (def.id().equals("ilha_dos_campos")) return FIELDS;
        if (def.id().equals("ilha_da_arvore_da_vida")) return TREE;
        int outerShape = SmpOuterSeas.contourCode(def.id());
        if (outerShape != 0) return outerShape;
        return switch (def.shape()) {
            case "rosquinha" -> RING;
            case "estrela" -> STAR;
            case "ovo" -> EGG;
            case "jaya" -> SKULL;
            case "preguica" -> TINY;
            case "vulcao" -> VOLCANO;
            case "redemoinhos" -> WHIRLPOOL;
            case "mao" -> HAND;
            default -> switch (def.id()) {
                case "ilha_das_mulheres" -> SmpWomenOrchard.KIND;
                case "ilha_violao" -> GUITAR;
                case "ilha_do_amor" -> ROSES;
                case "ilha_linda" -> MEADOW;
                case "ilha_tropical" -> RESORT;
                case "ilha_dos_papagaios" -> BIRDS;
                case "ilha_dos_pandas" -> BAMBOO;
                case "ilha_dos_pandas_vermelhos" -> MAPLES;
                case "ilha_do_queijo" -> CHEESE;
                case "ilha_coco" -> COCONUT;
                case "ilha_da_musica" -> MUSIC;
                default -> SmpPorts.kind(def.id());
            };
        };
    }

    static double contour(int shape, double x, double z, double distance, double radius, long salt) {
        double n = NaturalIslands.noise(salt,x/42,z/42);
        return switch (shape) {
            case HUB -> SmpTown.shore(salt,x,z);
            case BEACH -> radius-distance + 3.4*NaturalIslands.noise(salt,x/12,z/12)
                    + 1.6*NaturalIslands.noise(salt+37,x/5,z/5);
            case FIELDS -> radius - Math.hypot(x*.96,z*1.08) + 14*n
                    + 4*NaturalIslands.noise(salt+7,x/16,z/16);
            case RESORT, -311 -> Math.min(radius-distance+13*n,
                    Math.hypot(x*.92,z-radius*.91)-radius*.38+5*n);
            case BIRDS -> radius*(.90+.12*Math.sin(5*Math.atan2(x,z)))-distance+17*n;
            case BAMBOO -> radius-Math.hypot(x*1.15,z*.95)+14*n;
            case MAPLES -> radius-Math.hypot(x*.93,z*1.12)+21*n;
            case GUITAR -> {
                double lower=.48*radius-Math.hypot(x,z-.47*radius);
                double upper=.36*radius-Math.hypot(x,z+.04*radius);
                double neck=Math.min(.095*radius-Math.abs(x),.89*radius-Math.abs(z));
                double head=.15*radius-Math.hypot(x,z+.84*radius);
                double body=Math.max(Math.max(lower,upper),Math.max(neck,head));
                yield Math.min(body,Math.hypot(x,z-.13*radius)-.115*radius)+5*n;
            }
            case ARCHERY, SmpWomenOrchard.KIND -> radius*(.89+.07*Math.cos(3*Math.atan2(x,z))+.04*Math.sin(5*Math.atan2(x,z)))
                    -Math.hypot(x*1.04,z*.97)+19*n;
            case ROSES -> radius-Math.hypot(x*.96,z*1.06)+17*n;
            case MEADOW -> radius*(.90+.07*Math.cos(5*Math.atan2(z,x)))-distance+15*n;
            case MUSIC, -117 -> radius*(.87+.10*Math.cos(3*Math.atan2(x,z)))-distance+9*n;
            case CHEESE -> Math.min(radius-distance,Math.abs(x)-.55*z);
            case COCONUT -> Math.min(92,radius*.53)-distance+3*n;
            case RING -> Math.min(radius-distance+8*n,distance-radius*.41+4*n);
            case STAR -> radius*(.72+.26*Math.sin(5*Math.atan2(x,z)))-distance+5*n;
            case EGG -> radius-Math.hypot(x*(1.25-.2*z/radius),z)+4*n;
            case SKULL -> {
                double cranium = radius * 0.84 - Math.hypot(x * 0.96, z + radius * 0.16);
                double jaw = Math.min(radius * 0.44 - Math.abs(x), radius * 0.93 - z);
                double teethCut = z > radius * 0.70
                        ? (radius * 0.93 - z) - radius * 0.085 * Math.pow(Math.sin(x / (radius * 0.11) * Math.PI), 2)
                        : jaw;
                double lowerJaw = Math.min(jaw, teethCut);
                double body = Math.max(cranium, z > 0 ? lowerJaw : -radius);
                double eyes = Math.hypot(Math.abs(x) - 0.30 * radius, z + 0.06 * radius) - 0.16 * radius;
                double nose = Math.hypot(x * 1.45, z - 0.22 * radius) - 0.095 * radius;
                yield Math.min(body, Math.min(eyes, nose)) + 4 * n;
            }
            case TINY -> .5-distance;
            case WHIRLPOOL -> {
                double a = Math.atan2(z, x);
                double arm = Math.sin(2 * a + distance / (radius * 0.17));
                double outer = radius * (0.86 + 0.12 * arm) - distance;
                double vortex = distance - radius * (0.28 + 0.06 * Math.cos(a * 3));
                yield Math.min(outer, vortex) + 7 * n;
            }
            case HAND -> {
                double palm = radius * 0.44 - Math.hypot(x * 1.05, z - radius * 0.24);
                double f1 = radius * 0.14 - Math.hypot((x + radius * 0.50) * 1.1, (z - radius * 0.02) * 0.65);
                double f2 = radius * 0.13 - Math.hypot((x + radius * 0.26) * 1.5, (z + radius * 0.40) * 0.42);
                double f3 = radius * 0.13 - Math.hypot(x * 1.5, (z + radius * 0.50) * 0.38);
                double f4 = radius * 0.13 - Math.hypot((x - radius * 0.26) * 1.5, (z + radius * 0.42) * 0.42);
                double f5 = radius * 0.12 - Math.hypot((x - radius * 0.48) * 1.4, (z + radius * 0.22) * 0.52);
                yield Math.max(palm, Math.max(Math.max(f1, f2), Math.max(f3, Math.max(f4, f5)))) + 6 * n;
            }
            case SPLIT -> Math.min(radius - distance + 14 * n,
                    Math.abs(x - 24 * Math.sin(z / (radius * 0.25))) - radius * 0.095);
            case ARCHIPELAGO -> {
                double main = radius * 0.50 - Math.hypot(x, z + radius * 0.10);
                double best = main;
                for (int k = 0; k < 5; k++) {
                    double ang = k * Math.TAU / 5.0 + (salt & 15) * 0.4;
                    double ox = radius * 0.60 * Math.cos(ang);
                    double oz = radius * 0.60 * Math.sin(ang);
                    best = Math.max(best, radius * 0.27 - Math.hypot(x - ox, z - oz));
                }
                yield best + 10 * n;
            }
            case COVE -> Math.min(radius - distance + 15 * n,
                    Math.hypot(x * 0.90, z - radius * 0.82) - radius * 0.42 + 6 * n);
            default -> SmpPorts.get(shape)!=null ? SmpPorts.get(shape).edge(x,z,radius,distance,n) : radius-distance+12*n;
        };
    }

    // Snap the dispatch decision to chunks so height queries agree with fillFromNoise.
    static boolean custom(NaturalBiomeSource source, int x, int z) {
        if (source.chart()==null) return false;
        x=(x & ~15)+8;
        z=(z & ~15)+8;
        if (source.chart().atlas.realm(x)!=SmpAtlas.SURFACE) return true;
        var island=source.layout().cellAt(x,z);
        return switch (island.biomeIndex()) {
            case HUB -> Math.abs(x)<=376 && Math.abs(z)<=376;
            case BEACH, VOLCANO, TREE, TINY, CHEESE, COCONUT ->
                    island.interior(x,z)>-80;
            default -> false;
        };
    }

    static boolean inStartingSea(int x,int z) {
        return Math.abs(x)<=SmpAtlas.STRAND+150 && Math.abs(z)<=SmpAtlas.STRAND+150;
    }

    record Column(int bottom, int top, Block core, Block surface, Block liquid, boolean hollow,
                  int cavityFloor, int cavityCeiling, Block lining) {
        Column(int bottom, int top, Block core, Block surface, Block liquid, boolean hollow) {
            this(bottom,top,core,surface,liquid,hollow,0,0,null);
        }
        Block state(int y) {
            if (y<bottom) return AIR;
            if (y>top) return y<63 ? liquid : AIR;
            if (bottom==-64 && y==-64) return BEDROCK;
            if (lining!=null && y>=cavityFloor-2 && y<=cavityCeiling+2 && y<=top)
                return y>cavityFloor && y<cavityCeiling ? AIR : lining;
            if (hollow && y>bottom+6 && y<top-6) return AIR;
            if (y==top) return surface;
            if (surface==YELLOW_CONCRETE && y>=60) return YELLOW_TERRACOTTA;
            if (surface==SAND && y>=top-3) return SAND;
            if (surface==GRASS_BLOCK && y>=top-3) return DIRT;
            return core;
        }

        NoiseColumn sample(LevelHeightAccessor height) {
            var states = new BlockState[height.getHeight()];
            for (int i=0;i<states.length;i++) states[i]=state(height.getMinBuildHeight()+i).defaultBlockState();
            return new NoiseColumn(height.getMinBuildHeight(),states);
        }
    }

    static Column column(NaturalBiomeSource src,int x,int z) {
        var island=src.layout().cellAt(x,z);
        double inland=island.interior(x,z);
        double n=NaturalIslands.noise(island.salt(),x/27.,z/27.);
        int region=src.chart().atlas.region(x,z);
        if (region>=8) {
            int h=(int)(Math.clamp(inland*.58,-38,22)+62+6*n);
            Block core=switch(region) {
                case 9 -> BASALT;
                case 11 -> BLACKSTONE;
                default -> NETHERRACK;
            };
            Block face=switch(region) {
                case 8 -> CRIMSON_NYLIUM;
                case 10 -> SOUL_SAND;
                case 11 -> BLACKSTONE;
                case 12 -> n>.45 ? GLOWSTONE : OBSIDIAN;
                default -> n<-.5 ? MAGMA_BLOCK : BASALT;
            };
            return new Column(-64,h,core,face,LAVA,false);
        }
        if (region>=5) {
            if (inland<0) return new Column(0,-1,AIR,AIR,AIR,false);
            if (src.chart().definition(island).shape().equals("lua")) {
                double vertical=Math.min(160, island.radius()*.5);
                int half=(int)(vertical*Math.sqrt(Math.max(0,inland*(2*island.radius()-inland)))/island.radius());
                return new Column(153-half,153+half,CALCITE,DIORITE,AIR,true);
            }
            int top=128+(int)(7*n+Math.min(14,inland*.16));
            int depth=3+(int)Math.min(68,Math.sqrt(inland)*4.6);
            return region==7 ? new Column(top-depth/3,top,WHITE_WOOL,SNOW_BLOCK,AIR,false)
                    : new Column(top-depth,top,STONE,region==5?GRASS_BLOCK:SNOW_BLOCK,AIR,false);
        }
        int h=(int)Math.floor(Math.max(25,62+inland*.65));
        switch(island.biomeIndex()) {
            case BEACH -> {
                // Keep a low, open slope towards the three berths. The sand used to hide the raft.
                double dx = x-island.x(), dz = z-island.z();
                double r = Math.hypot(dx,dz);
                double forward = -dx*Integer.signum(island.x()) - dz*Integer.signum(island.z());
                double side = dx*Integer.signum(island.z()) - dz*Integer.signum(island.x());
                // The three dry lanes have flat sand under every log including alternate berths.
                int pad = SmpArrival.sandHeight(island.x()==0, (int)forward, (int)side);
                if (pad >= 0) h = pad;
                else if (r <= 3) h = 66;
                else if (inland >= 0) {
                    double dune = NaturalIslands.noise(island.salt()+18, dx/7, dz/7);
                    h = Math.min(h, (int)Math.floor(63 + inland*.16 + .8*dune));
                    if (forward > r*.55) {
                        double slope = 67.5 - r*.185 + .65*dune;
                        h = Math.min(h, (int)Math.floor(slope));
                        if (r < 19) h = Math.max(h,(int)Math.floor(slope-.4));
                    }
                    h = Math.clamp(h,62,67);
                }
            }
            case HUB -> h=src.chart().town().floor(x,z);
            case CHEESE, COCONUT -> {
                return SmpSalmoura.terrain(island,x-island.x(),z-island.z(),inland);
            }
            case TINY -> h=25;
            case TREE -> h=Math.min(74,h);
            case VOLCANO -> {
                double r=Math.hypot(x-island.x(),z-island.z())/island.radius();
                if (r<1) h=(int)(63+118*Math.min((1-r)/.76,.48+2.2*r)+n*5);
                return new Column(-64,h,BASALT,r<.22?MAGMA_BLOCK:BLACKSTONE,WATER,false);
            }
            default -> h=25;
        }
        // The submerged shelf controlled by NaturalNoise approaches Y=33 offshore.
        // Match it before dispatch returns to vanilla, including the outer columns
        // of a custom chunk whose centre still belongs to the capital.
        if (h<40 && inStartingSea(x,z) && (!island.occupied() || island.biomeIndex()==HUB
                || island.biomeIndex()==BEACH)) {
            int bed=33+(int)Math.round(n*1.5);
            h=Math.max(h,bed);
            if (h<=bed+1) return new Column(-64,h,STONE,GRAVEL,WATER,false);
        }
        return new Column(-64,h,STONE,h<=64 || island.biomeIndex()==BEACH ? SAND:GRASS_BLOCK,WATER,false);
    }

    static void fill(NaturalBiomeSource src,ChunkAccess chunk) {
        var cp=chunk.getPos();
        var pos=new BlockPos.MutableBlockPos();
        for (int i=0;i<16;i++) for (int k=0;k<16;k++) {
            int x=cp.getBlockX(i), z=cp.getBlockZ(k);
            var c=column(src,x,z);
            int max=c.liquid==AIR ? c.top : Math.max(62,c.top);
            for (int y=c.bottom;y<=max;y++) {
                var block=c.state(y);
                if (block!=AIR) chunk.setBlockState(pos.set(x,y,z),block.defaultBlockState(),false);
            }
        }
        Heightmap.primeHeightmaps(chunk,java.util.EnumSet.of(Heightmap.Types.WORLD_SURFACE_WG,Heightmap.Types.OCEAN_FLOOR_WG));
    }
}
