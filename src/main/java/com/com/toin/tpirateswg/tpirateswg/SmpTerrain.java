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
        int remade = SmpRemake.contourCode(def.id());
        if (remade != 0) return remade;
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
        if (shape <= SmpRemake.PLAIN) return SmpRemake.contour(shape, x, z, distance, radius, salt);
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
        if (SmpAbyss.inside(source.chart(),x,z)) return true;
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
        int region=src.chart().regionAt(x,z);
        if (region>=8) {
            return hellColumn(src, x, z, region, n);
        }
        if (region>=5) return foreign(src, island, skyColumn(src, island, x, z, region, inland, n));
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
                if (src.chart().atlas.version()==2)
                    return SmpVolcanoGate.volcano(x-src.chart().volcanoX,z-src.chart().volcanoZ,src.chart().volcanoRadius,SmpVolcanoGate.salt(src.chart()));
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

    /** Biomas do End e do Nether no Ceu trocam a grama e a pedra pelo chao deles, mantendo a silhueta da ilha. */
    private static Column foreign(NaturalBiomeSource src, NaturalIslands.Island island, Column column) {
        var def = src.chart().definition(island);
        var palette = def == null || !def.islet() || column.top() < column.bottom() ? null : SmpGrades.surfaces().get(def.preferred());
        if (palette == null || column.surface() != GRASS_BLOCK && column.surface() != SNOW_BLOCK) return column;
        return new Column(column.bottom(), column.top(), palette.under(), palette.top(), AIR, false);
    }

    /** SKY realm (regions 5..7). Owned by the Sky terrain worker: edit only inside this method. */
    private static Column skyColumn(NaturalBiomeSource src, NaturalIslands.Island island, int x, int z,
                                    int region, double inland, double n) {
        if (!island.occupied()) return new Column(0, -1, AIR, AIR, AIR, false);
        var def = src.chart().definition(island);
        String id = def == null ? "" : def.id();
        String shape = def == null ? "" : def.shape();
        String biome = def == null ? "" : def.preferred().getPath();
        double detail = NaturalIslands.noise(island.salt() ^ 91L, x / 13.0, z / 13.0);
        boolean legacy = src.chart().atlas.version() != 2;
        boolean ringShape = shape.equals("rosquinha");
        if (inland < 0 && (legacy || !ringShape)) return new Column(0, -1, AIR, AIR, AIR, false);
        if (legacy && shape.equals("lua")) {
            double radius = island.radius();
            double vertical = Math.min(110, radius * 0.42);
            int half = (int)(vertical * Math.sqrt(Math.max(0, inland * (2 * radius - inland))) / radius);
            return new Column(156 - half, 156 + half, CALCITE, DIORITE, AIR, true);
        }
        if (legacy) {
            int top = 132 + (int)(6 * n + 2.5 * detail + Math.min(18, inland * 0.14));
            int depth = 5 + (int)Math.min(54, Math.sqrt(inland) * 3.9 + 5 * Math.abs(detail));
            if (region != 7) {
                Block core = biome.contains("chalk") ? CALCITE : STONE;
                Block face = biome.contains("snow") || id.equals("arena_glacial") ? SNOW_BLOCK : GRASS_BLOCK;
                return new Column(top - depth, top, core, face, AIR, false);
            }
            boolean rainbow = biome.contains("rainbow");
            boolean mirror = id.contains("espelhos");
            Block core = mirror ? PACKED_ICE : rainbow ? PRISMARINE : WHITE_WOOL;
            Block face = mirror ? BLUE_ICE : rainbow ? CALCITE : n > 0.35 ? AMETHYST_BLOCK : SNOW_BLOCK;
            return new Column(top - Math.max(4, depth / 2), top, core, face, AIR, false);
        }

        double dx = x - island.x(), dz = z - island.z(), radius = island.radius();
        double distance = Math.hypot(dx, dz);
        if (shape.equals("lua")) return new Column(0, -1, AIR, AIR, AIR, false); // esfera 3D em SmpMoon
        if (shape.equals("lua_coluna_antiga")) {
            // Principal 21/12 (autor reprovou a casca cinza lisa): esfera lunar com mares
            // escuros, muitas crateras em cima e embaixo e uma boca larga ao sul que mostra o laboratorio.
            double radial = distance / radius;
            if (radial >= 1.0) return new Column(0, -1, AIR, AIR, AIR, false);
            double dome = Math.sqrt(1.0 - radial * radial);
            double craterTop = 0, craterBottom = 0;
            java.util.Random cr = new java.util.Random(island.salt() ^ 0x4C554E41L);
            for (int i = 0; i < 16; i++) {
                double cx = cr.nextDouble() * 1.6 - 0.8, cz = cr.nextDouble() * 1.6 - 0.8;
                double width = 0.07 + cr.nextDouble() * (i < 4 ? 0.22 : 0.10);
                double depth = 6 + width * 70;
                boolean under = i % 3 == 2;
                double f = Math.hypot(dx / radius - cx, dz / radius - cz) / width;
                double cut = f < 1 ? -depth * (1 - f * f) : 0;
                double lip = Math.max(0, 1 - Math.abs(f - 1.0) / 0.25) * (2 + width * 12);
                if (under) craterBottom += cut + lip; else craterTop += cut + lip;
            }
            int bottom = 153 - (int)(radius * 0.95 * dome + craterBottom * dome);
            int top = Math.max(bottom + 3, 156 + (int)(radius * 0.85 * dome + craterTop * dome + 2 * detail));
            double maria = NaturalIslands.noise(island.salt() ^ 0x4D415245L, dx / 31.0, dz / 31.0) + 0.35 * detail;
            Block face = maria > 0.45 ? TUFF : maria > 0.15 ? ANDESITE : maria < -0.4 ? CALCITE : DIORITE;
            Block core = maria > 0.3 ? ANDESITE : maria < -0.2 ? CALCITE : DIORITE;
            int floor = 150;
            int ceiling = top - 8;
            // Boca larga ao sul: janela em arco de ~60% do raio que revela o laboratorio iluminado.
            double mouth = Math.hypot(dx / (radius * 0.42), 0) ;
            boolean portal = dz >= radius * 0.35 && mouth <= 1.0;
            if (portal) ceiling = Math.min(top - 4, floor + 10 + (int)(34 * Math.sqrt(Math.max(0, 1 - mouth * mouth))));
            if ((radial < 0.86 || portal) && bottom <= floor - 3 && ceiling > floor + 5)
                return new Column(bottom, top, core, face, AIR, false, floor, ceiling, CALCITE);
            return new Column(bottom, top, core, face, AIR, false);
        }

        double shelf = NaturalIslands.noise(island.salt() ^ 0x534B595249444745L, dx / 67, dz / 67);
        double pillars = NaturalIslands.noise(island.salt() ^ 0x524F434B4C4547L, dx / 23, dz / 35);
        if (ringShape) {
            // The through-hole and the outer rim share one annular profile.
            // Scale the rim with the site radius so compact atlases still read as a ring.
            double inner = radius * (0.54 + 0.025 * shelf);
            double outer = radius * (0.985 + 0.030 * shelf);
            double ring = Math.min(distance - inner, outer - distance);
            if (ring <= 0) return new Column(0, -1, AIR, AIR, AIR, false);
            double meaty = Math.clamp(2 * ring / (outer - inner), 0, 1);
            int top = (int)Math.round(138 + 30 * Math.sqrt(meaty) + 5 * shelf + 2 * detail);
            int base = (int)Math.round(135 - (26 + Math.min(radius, 260) * 0.085 + 7 * pillars)
                    * Math.pow(meaty, 0.86));
            return new Column(base, top, STONE, GRASS_BLOCK, AIR, false);
        }

        boolean islet = def != null && def.islet();
        if (region == 7 && !islet) {
            // Each outer puff shares a wide overlap with the central cloud.
            double cloud = NaturalIslands.noise(island.salt() ^ 0x434C4F55444CL, dx / 22, dz / 22);
            double phase = (island.salt() & 31L) * (Math.TAU / 32);
            double outline = radius * 0.79 - distance;
            double crown = 0;
            for (int i = 0; i < 3; i++) {
                double angle = phase + i * (Math.TAU / 3);
                double reach = radius * (0.46 + 0.04 * i);
                double width = radius * (0.43 - 0.03 * i);
                double separation = Math.hypot(dx - reach * Math.cos(angle), dz - reach * Math.sin(angle));
                outline = Math.max(outline, width - separation);
                double cap = Math.max(0, 1 - separation / (width * 1.14));
                crown = Math.max(crown, (16 - 3 * i) * cap * cap);
            }
            double edge = Math.min(inland, outline + radius * 0.045 * cloud);
            if (edge <= 0) return new Column(0, -1, AIR, AIR, AIR, false);
            boolean mirror = id.contains("espelhos");
            boolean rainbow = id.contains("arco_iris");
            double lobe = Math.clamp(edge / (radius * 0.48), 0, 1);
            double lip = Math.sqrt(Math.clamp(edge / (radius * 0.20), 0, 1));
            int top = (int)Math.round(127 + lip * (10 + crown + 6 * cloud) + 2 * detail);
            int depth = (int)Math.round(5 + 9 * lip + lobe * (21 + 9 * shelf));
            int bottom = top - depth;
            Block core = mirror && n > 0.23 ? PACKED_ICE : WHITE_WOOL;
            Block face = mirror && n > 0.23 ? BLUE_ICE : cloud > 0.08 ? CALCITE
                    : cloud < -0.19 ? SMOOTH_QUARTZ : SNOW_BLOCK;
            if (edge < radius * 0.44 && edge > 5 && cloud < -0.34 && n > 0.08) face = MOSS_BLOCK;

            // Sparse rooted clusters. Only the exposed caps use crystal blocks.
            if (def != null && def.repeatable() && edge > 7) {
                int grid = 24;
                int cellX = Math.floorDiv(x - island.x(), grid);
                int cellZ = Math.floorDiv(z - island.z(), grid);
                double site = NaturalIslands.noise(island.salt() ^ 0x4352595354414CL, cellX, cellZ);
                if (site > 0.24) {
                    double ox = cellX * grid + grid * 0.5 + 5 * shelf;
                    double oz = cellZ * grid + grid * 0.5 + 5 * cloud;
                    double spike = 1 - Math.hypot(dx - ox, dz - oz) / (3.4 + 2 * site);
                    if (spike > 0) {
                        Block crystal = mirror ? BLUE_ICE : rainbow && site < 0.63 ? PRISMARINE : AMETHYST_BLOCK;
                        int height = 1 + (int)(spike * (5 + 5 * site));
                        int cap = top + height;
                        return new Column(bottom, cap, core, crystal, AIR, false, cap - 2, cap - 2, crystal);
                    }
                }
            }
            return new Column(bottom, top, core, face, AIR, false);
        }

        boolean repeatable = def != null && def.repeatable();
        // A radial cap never lets neighbouring silhouettes meet. Small
        // satellites stay within the biome footprint and remain separated by air.
        double edge = Math.min(inland, radius * 0.98 - distance + 9 * shelf + 3 * detail);
        double bearing = (island.salt() & 63L) * (Math.TAU / 64);
        if (repeatable && (island.salt() >>> 9 & 3L) == 0 && distance > radius * 0.67) {
            double ux = Math.cos(bearing), uz = Math.sin(bearing);
            double along = dx * ux + dz * uz, across = -dx * uz + dz * ux;
            double satellite = radius * 0.091 - Math.hypot(along - radius * 0.87, across);
            if (along > radius * 0.66 && Math.abs(across) < radius * 0.28) {
                edge = Math.min(edge, radius * 0.74 - distance + 2 * detail);
                if (satellite > 0) {
                    int top = 117 + (int)(satellite * 0.33 + 3 * detail);
                    return new Column(top - 4 - (int)(1.8 * satellite), top,
                            STONE, GRASS_BLOCK, AIR, false);
                }
            }
        }
        if (edge <= 0) return new Column(0, -1, AIR, AIR, AIR, false);

        double interior = Math.clamp(edge / (radius * 0.79), 0, 1);
        double topFade = Math.clamp(edge / Math.min(30, radius * 0.34), 0, 1);
        boolean chalk = biome.contains("chalk");
        boolean snowy = biome.contains("snow") && !islet || id.equals("arena_glacial");
        boolean skyris = id.equals("sky_claro_skyris");
        boolean lush = id.equals("sky_branco_lush");
        boolean auroral = id.equals("sky_branco_auroral");
        boolean broadField = id.equals("sky_claro_lavender") || id.equals("sky_claro_flowers");
        double crest = Math.max(0, shelf + 0.28);
        boolean subduedRidge = lush || id.equals("ilha_das_baleias_voadoras");
        double ridge = (subduedRidge ? 16 : chalk ? 28 : broadField ? 11 : 22) * crest * crest;
        int altitude = repeatable ? 128 + Math.floorMod(island.salt() >>> 18, 14) : 135;
        int top = (int)Math.round(altitude + topFade * (7 + 12 * interior + ridge
                + (broadField ? 4 : 7) * n + 2.8 * detail));

        // A rocky shoulder supports the top. Below it, the mass narrows
        // into an off-centre point with smaller ribs along the flanks.
        double tipOffset = radius * (0.14 + 0.06 * Math.cos(bearing * 3));
        double tipDistance = Math.hypot(dx - tipOffset * Math.cos(bearing),
                dz - tipOffset * Math.sin(bearing));
        double taper = Math.max(0, 1 - tipDistance / (radius * 0.79));
        double root = Math.max(0, pillars + 0.19);
        double shoulder = 15 * Math.sqrt(topFade);
        double mass = interior * ((lush ? 66 : 55) + 14 * shelf);
        double point = 49 * taper * taper;
        double ribs = Math.sqrt(interior) * (8 * detail + 30 * root * root);
        double depthScale = Math.sqrt(Math.min(1, radius / 105));
        int depth = 5 + (int)Math.round(depthScale * (shoulder + mass + point + ribs));
        int bottom = Math.max(-16, top - Math.max(4, depth));
        Block core = chalk ? (shelf > -0.25 ? CALCITE : DIORITE)
                : snowy ? (pillars > 0.24 ? ANDESITE : DIORITE)
                : skyris ? (pillars > 0.05 ? TUFF : STONE)
                : auroral && pillars > 0.28 ? CALCITE : (pillars > 0.28 ? ANDESITE : STONE);
        Block face = snowy ? SNOW_BLOCK : skyris && n > 0.24 ? MOSS_BLOCK : GRASS_BLOCK;
        // Snowblossom trees and flowers need soil. Let snow collect in the
        // exposed strips and leave continuous rootable pockets on the slopes.
        if (id.equals("sky_branco_snowblossom") && edge > Math.max(4, radius * 0.10)
                && (distance < radius * 0.41 || shelf + 0.37 * detail + 0.26 * dx / radius > -0.26))
            face = GRASS_BLOCK;
        if (chalk && edge < 13 && detail > 0.02) face = CALCITE;
        if (auroral && n > 0.52 && edge < 19) face = CALCITE;

        // One shallow tarn on selected open plateaus. The dry, continuous
        // bank is level with the water and holds it at sky altitude.
        if (repeatable && (skyris || broadField || lush) && distance < radius * 0.52) {
            double basin = Math.hypot(dx - radius * 0.23, dz + radius * 0.15) / (radius * 0.115);
            if (basin < 1.52) {
                int level = altitude + 11;
                if (basin < 1) return new Column(bottom, level, core, WATER, AIR, false);
                double bank = Math.clamp((basin - 1.12) / 0.40, 0, 1);
                top = Math.max(level, (int)Math.round(level + (top - level) * bank));
                face = basin < 1.22 ? GRAVEL : face;
            }
        }
        return new Column(bottom, top, core, face, AIR, false);
    }

    /** HELL realm (regions 8..12). Owned by the Hell terrain worker: edit only inside this method. */
    private static Column hellColumn(NaturalBiomeSource src, int x, int z, int region, double n) {
        var chart = src.chart();
        if (chart.atlas.version() != 2) {
            var island = src.layout().cellAt(x, z);
            int h = (int)(Math.clamp(island.interior(x, z) * .58, -38, 22) + 62 + 6 * n);
            Block core = switch (region) { case 9 -> BASALT; case 11 -> BLACKSTONE; default -> NETHERRACK; };
            Block face = switch (region) { case 8 -> CRIMSON_NYLIUM; case 10 -> SOUL_SAND; case 11 -> BLACKSTONE; case 12 -> n > .45 ? GLOWSTONE : OBSIDIAN; default -> n < -.5 ? MAGMA_BLOCK : BASALT; };
            return new Column(-64, h, core, face, LAVA, false);
        }
        // Garganta do Vulcao: agulha, crista com a calha de lava e doca (SmpVolcanoGate).
        if (SmpVolcanoGate.inHellGorge(chart, x, z) && SmpVolcanoGate.hellColumn(chart, x, z) instanceof Column gorge)
            return gorge;
        int dx = x - chart.hellCoreX;
        int dz = z - chart.hellCoreZ;
        double dist = Math.hypot(dx, dz);
        int halfRiver = SmpAtlas.HELL_RIVER_HALF_WIDTH;
        boolean riverSpan = z >= chart.hellCoreZ + 165 && z <= SmpVolcanoGate.riverStartZ(chart);

        // Block centers put the fixed river axis between two columns: [-56, 56).
        if (riverSpan && dx >= -halfRiver && dx < halfRiver) {
            return new Column(-64, 44 + (int) (3 * n), BASALT, MAGMA_BLOCK, LAVA, false);
        }

        if (dist <= 78) {
            return new Column(-64, 66, BLACKSTONE, dist > 64 ? OBSIDIAN : POLISHED_BLACKSTONE_BRICKS, LAVA, false);
        }

        double seaEdge = SmpAtlas.HELL_RADIUS + 170;
        if (dist >= seaEdge) return new Column(-64, 45, NETHERRACK, MAGMA_BLOCK, LAVA, false);

        long terrainSalt = chart.hellEntryX * 341873128712L ^ chart.hellEntryZ * 132897987541L;
        double macro = NaturalIslands.noise(terrainSalt ^ 91234L, dx / 260.0, dz / 230.0);
        double detail = NaturalIslands.noise(terrainSalt ^ 45678L, dx / 48.0, dz / 57.0);
        double grain = NaturalIslands.noise(terrainSalt ^ 26931L, dx / 12.0, dz / 16.0);
        double ridge = 1 - Math.abs(NaturalIslands.noise(terrainSalt ^ 17028L, dx / 150.0, dz / 280.0));
        double height;
        Block core;
        Block face;
        Block subsoil = null;
        switch (region) {
            case 8 -> { // Luxuria: broad crimson hills with corridors between their feet.
                double hill = Math.max(0, .48 + .58 * macro + .16 * detail);
                height = 68 + 25 * hill * hill + 2.5 * detail;
                core = NETHERRACK;
                face = detail > -.62
                        ? SmpSkyHellData.block("regions_unexplored:brimsprout_nylium", CRIMSON_NYLIUM) : NETHERRACK;
                subsoil = NETHERRACK;
            }
            case 9 -> { // Flegetonte: irregular cone fields and lava in their lower runnels.
                int cellSize = 224;
                int cellX = Math.floorDiv(dx, cellSize);
                int cellZ = Math.floorDiv(dz, cellSize);
                double ventX = Math.floorMod(dx, cellSize) - 112 - 23 * NaturalIslands.noise(terrainSalt ^ 51082L, cellX, cellZ);
                double ventZ = Math.floorMod(dz, cellSize) - 112 - 23 * NaturalIslands.noise(terrainSalt ^ 71062L, cellX, cellZ);
                double cone = Math.hypot(ventX, ventZ) / (67 + 15 * NaturalIslands.noise(terrainSalt ^ 45317L, cellX, cellZ));
                double flank = Math.max(0, 1 - cone);
                height = 70 + 4 * macro + 3 * detail + 30 * flank - 12 * Math.max(0, 1 - 7 * cone);
                double runnel = Math.abs(NaturalIslands.noise(terrainSalt ^ 31417L, dx / 114.0, dz / 195.0));
                if (flank < .15) height -= 14 * (1 - NaturalIslands.fade(Math.clamp(runnel / .16, 0, 1)));
                core = BASALT;
                face = detail > .2 ? NETHERRACK : SmpSkyHellData.block("biomesoplenty:brimstone", NETHERRACK);
                subsoil = face;
            }
            case 10 -> { // Cemetery: low ash floors between steep, rounded escarpments.
                double cliff = NaturalIslands.fade(Math.clamp((ridge - .57) / .24, 0, 1));
                height = 68 + 24 * cliff + 3.5 * macro + 2 * detail;
                core = cliff > .46 ? BASALT : NETHERRACK;
                face = SmpSkyHellData.block("luminous_nether:solid_ash", SOUL_SOIL);
                subsoil = SmpSkyHellData.block("luminous_nether:charred_netherrack", NETHERRACK);
            }
            case 11 -> { // Limbo: broken shelves with deep clefts on a continuous solid foundation.
                double crack = NaturalIslands.noise(terrainSalt ^ 82219L, dx / 76.0, dz / 112.0);
                double disruption = Math.min(Math.abs(crack), Math.abs(detail + .18 * macro));
                double shelf = NaturalIslands.fade(Math.clamp((disruption - .024) / .15, 0, 1));
                height = 65 + shelf * (21 + 8 * macro) + 3 * grain;
                core = detail > .24 ? OBSIDIAN : BLACKSTONE;
                face = BLACKSTONE;
                subsoil = BLACKSTONE;
            }
            default -> { // Crystalline chasm outside the arena basin.
                height = 72 + 18 * ridge * ridge + 5 * macro + 2 * detail;
                core = BLACKSTONE;
                face = grain > .66 ? GLOWSTONE : (detail > .28 ? CRYING_OBSIDIAN : OBSIDIAN);
            }
        }

        // Autor 22/12: cada divisa de aneis e um fosso circular de lava, com margens irregulares.
        double border = SmpHell.fromDivide(dist) + 9 * detail + 4 * grain;
        if (border <= SmpHell.MOAT && dist >= 540)
            return new Column(-64, 44 + (int) (3 * grain), BASALT, MAGMA_BLOCK, LAVA, false);
        double ringBlend = NaturalIslands.fade(Math.clamp(border / 180, 0, 1));
        double ringHeight = Math.clamp(height, region == 9 && height < 63 ? 52 : 65, 96);
        // Lagos de lava espalhados pelos aneis, como no Nether.
        double lake = NaturalIslands.noise(terrainSalt ^ 0x4C414BL, dx / 118.0, dz / 104.0) + .18 * detail;
        ringHeight -= 26 * NaturalIslands.fade(Math.clamp((lake - .36) / .2, 0, 1));
        height = 72 + 4 * macro + 3 * detail;
        height += (ringHeight - height) * ringBlend;
        height = 50 + (height - 50) * NaturalIslands.fade(Math.clamp((border - SmpHell.MOAT) / 26, 0, 1));
        // Muralha externa: o chao sobe ate o teto e fecha o Inferno.
        height += 150 * NaturalIslands.fade(Math.clamp((dist - SmpAtlas.HELL_RADIUS - 24 + 8 * detail) / 80, 0, 1));

        if (dist < 540) {
            // Keep the island and moat around the arena, opening the latter into the main river.
            double moatOuter = 136 + 11 * detail + 7 * macro;
            if (dist <= moatOuter || (dist <= 235 && dz >= 120 && Math.abs(dx) <= halfRiver + 18)) {
                return new Column(-64, 44 + (int) (2 * grain), BASALT, MAGMA_BLOCK, LAVA, false);
            }
            double rim = dist - moatOuter;
            double foot = NaturalIslands.fade(Math.clamp(rim / 12, 0, 1));
            double lower = NaturalIslands.fade(Math.clamp((rim - 31) / 24, 0, 1));
            double upper = NaturalIslands.fade(Math.clamp((rim - 77) / 56, 0, 1));
            double shoulder = NaturalIslands.fade(Math.clamp((540 - dist) / 135, 0, 1));
            double basin = 53 + 13 * foot + 19 * lower + (34 + 18 * detail + 7 * grain) * upper;
            height += (basin - height) * shoulder;
            core = OBSIDIAN;
            face = rim <= 31 ? BLACKSTONE : (rim <= 77 || grain > .36 ? BASALT : OBSIDIAN);
        }

        // Alternate shelves and buttresses on each bank, with seed-stable side gullies.
        double bank = Math.abs(dx + .5) - halfRiver;
        if (riverSpan && bank < 176) {
            double lane = dz + (dx < 0 ? 117 : 0);
            double recess = NaturalIslands.noise(terrainSalt ^ 60829L, dx < 0 ? -2 : 2, lane / 95.0);
            double buttress = NaturalIslands.noise(terrainSalt ^ 33949L, dx / 26.0, lane / 65.0);
            double beachWidth = 6 + 17 * NaturalIslands.fade(Math.clamp(.5 + recess, 0, 1));
            double foot = bank - beachWidth;
            double first = NaturalIslands.fade(Math.clamp(foot / (13 + 6 * recess), 0, 1));
            double second = NaturalIslands.fade(Math.clamp((foot - 21 - 9 * recess) / 31, 0, 1));
            double crown = NaturalIslands.fade(Math.clamp((foot - 62) / 35, 0, 1));
            double spire = Math.max(0, (grain + .62 * buttress - .6) * 29) * first * (1 - crown);
            double wall = 63 + 14 * first + (36 + 14 * buttress) * second - 10 * crown + spire;
            double along = NaturalIslands.fade(Math.clamp((dz - 200) / 140, 0, 1))
                    * NaturalIslands.fade(Math.clamp((chart.hellEntryZ + 380 - z) / 180.0, 0, 1));
            double blend = along * NaturalIslands.fade(Math.clamp((176 - bank) / 58, 0, 1));
            height += (wall - height) * blend;
            if (blend >= .48) {
                int top = (int) Math.round(height);
                // Narrow lava falls descend over the terraces and reach the river at its edge.
                double spillLane = lane + 7 * Math.sin(bank / 15) + 5 * buttress;
                double spill = spillLane - 267 * Math.rint(spillLane / 267);
                if (Math.abs(spill) < 3.4 && bank < 91 && blend > .9
                        && Math.abs(z - chart.hellEntryZ) > 65) {
                    int spillTop = top - 4;
                    return new Column(-64, spillTop, BASALT, LAVA, LAVA, false, spillTop - 2, spillTop - 2, LAVA);
                }
                // The shore keeps its volcanic rock. Beyond the first terrace,
                // let each ring reach the canyon rim in irregular patches.
                double exposedBank = 39 + 14 * buttress + 6 * grain;
                if (region == 12 || foot < exposedBank) {
                    Block bankFace = foot <= 0 ? BLACKSTONE : (top < 77 && grain < -.29 ? MAGMA_BLOCK : BASALT);
                    // Keep the solid stratum beneath the selected surface block.
                    int layer = Math.min(top - 3, 75 + (int) (3 * buttress + 2 * recess));
                    return new Column(-64, top, BASALT, bankFace, LAVA, false, layer, layer, BLACKSTONE);
                }
            }
        }
        int top = (int) Math.round(height);
        if (region == 9 && top < 63) {
            face = MAGMA_BLOCK;
            subsoil = NETHERRACK;
        }
        // Inverted cavity bounds line Y=top-3 through Y=top-1 without opening a void.
        return new Column(-64, top, core, face, LAVA, false, top - 1, top - 3, subsoil);
    }

    static boolean hasSkyGround(NaturalBiomeSource src, ChunkAccess chunk) {
        var cp = chunk.getPos();
        for (int dx = 0; dx < 16; dx += 4) {
            for (int dz = 0; dz < 16; dz += 4) {
                var isl = src.layout().cellAt(cp.getBlockX(dx), cp.getBlockZ(dz));
                if (isl.occupied() && isl.interior(cp.getBlockX(dx), cp.getBlockZ(dz)) >= -4) return true;
            }
        }
        return false;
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
        Heightmap.primeHeightmaps(chunk,java.util.EnumSet.of(
                Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG,
                Heightmap.Types.WORLD_SURFACE, Heightmap.Types.OCEAN_FLOOR,
                Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES));
    }
}
