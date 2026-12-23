package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import java.util.*;
import java.util.stream.Stream;

/** The saved generator codec owns its catalog. Layouts never share mutable state across saves. */
record SmpAtlas(int extent, int polarStart, int scale, int version, boolean islets, List<Definition> islands) {
    static final int OFFSET = 60000;
    static final int STRAND = 650;
    static final int HELL_RADIUS = 5000;
    static final int HELL_RING = 1000;
    static final int HELL_RIVER_HALF_WIDTH = 56;
    /** Autor 21/12: bioma das ilhas em volta de cada marco do Ceu (marco sempre no centro do grupo). */
    static final Map<String, String> SKY_GROUP_BIOME = Map.ofEntries(
            Map.entry("porto_celeste", "sky_claro_sakura"),
            Map.entry("inicio_do_arco_iris", "sky_claro_sakura"),
            Map.entry("ilha_dos_aeronautas", "sky_claro_chalk"),
            Map.entry("cidade_dourada_celeste", "sky_claro_flowers"),
            Map.entry("ilha_rosquinha", "sky_claro_skyris"),
            Map.entry("ilha_do_deus_do_mar_claro", "sky_claro_lavender"),
            Map.entry("ilha_da_lua", "sky_branco_auroral"),
            Map.entry("ilha_das_baleias_voadoras", "sky_branco_lush"),
            Map.entry("estaleiro_das_nuvens", "sky_branco_enchanted"),
            Map.entry("ilha_do_deus_do_mar_branco", "sky_branco_snowblossom"),
            Map.entry("arena_glacial", "sky_branco_snowblossom"),
            Map.entry("arena_celestial", "sky_branco_mystic"),
            Map.entry("final_do_arco_iris", "sky_afrodite_arco_iris"),
            Map.entry("ilha_dos_anjos_biblicos", "sky_afrodite_nuvens"),
            Map.entry("ilha_do_deus_de_afrodite", "sky_afrodite_espelhos"),
            Map.entry("prisao_da_divindade", "sky_afrodite_nuvens"));
    static final int SKY_BAND_V2 = 3500;
    static final List<String> SEA_NAMES = List.of("Américio","Larimar","Salmoura","Heliotrópio","Selênio",
            "Mar Claro","Mar Branco","Afrodite","Luxúria","Flegetonte","Cemitério","Limbo","Núcleo");
    static final int SKY = 1, HELL = -1, SURFACE = 0;
    static final List<String> SEAS = List.of("americio","larimar","salmoura","heliotropio","selenio",
            "claro","branco","afrodite","luxuria","flegetonte","cemiterio","limbo","nucleo");
    static final Codec<SmpAtlas> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(15000, 37800).fieldOf("extent").forGetter(SmpAtlas::extent),
            Codec.intRange(13000, 27300).fieldOf("polar_start").forGetter(SmpAtlas::polarStart),
            Codec.intRange(100, 135).fieldOf("size_percent").forGetter(SmpAtlas::scale),
            Codec.intRange(1, 2).optionalFieldOf("layout_version", 1).forGetter(SmpAtlas::version),
            // Autor 22/12: ilhotas entre as ilhas grandes, mares com regioes e valor por distancia. Saves antigos ficam sem.
            Codec.BOOL.optionalFieldOf("islets", false).forGetter(SmpAtlas::islets),
            Definition.CODEC.listOf(1, 1024).fieldOf("catalog").forGetter(SmpAtlas::islands)
    ).apply(i, SmpAtlas::new));

    record Definition(String id, String name, String sea, ResourceLocation preferred, Holder<Biome> base,
                      ResourceLocation cave, List<ResourceLocation> ores, String shape, boolean repeatable,
                      List<ResourceLocation> surfaceMobs, List<ResourceLocation> caveMobs, boolean islet) {
        Definition(String id, String name, String sea, ResourceLocation preferred, Holder<Biome> base,
                   ResourceLocation cave, List<ResourceLocation> ores, String shape, boolean repeatable,
                   List<ResourceLocation> surfaceMobs, List<ResourceLocation> caveMobs) {
            this(id, name, sea, preferred, base, cave, ores, shape, repeatable, surfaceMobs, caveMobs, false);
        }
        static final Codec<Definition> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("id").forGetter(Definition::id),
                Codec.STRING.fieldOf("name").forGetter(Definition::name),
                Codec.STRING.fieldOf("sea").forGetter(Definition::sea),
                ResourceLocation.CODEC.fieldOf("preferred").forGetter(Definition::preferred),
                Biome.CODEC.fieldOf("base").forGetter(Definition::base),
                ResourceLocation.CODEC.fieldOf("cave").forGetter(Definition::cave),
                ResourceLocation.CODEC.listOf(0, 8).fieldOf("ores").forGetter(Definition::ores),
                Codec.STRING.optionalFieldOf("shape","natural").forGetter(Definition::shape),
                Codec.BOOL.fieldOf("repeatable").forGetter(Definition::repeatable),
                ResourceLocation.CODEC.listOf(0,32).fieldOf("surface_mobs").forGetter(Definition::surfaceMobs),
                ResourceLocation.CODEC.listOf(0,32).fieldOf("cave_mobs").forGetter(Definition::caveMobs),
                Codec.BOOL.optionalFieldOf("islet", false).forGetter(Definition::islet)
        ).apply(i, Definition::new));
        boolean beach() { return id.equals("quatro_ilhas_dos_naufragos"); }
        // Stored in the world's catalog. Old v2 saves have the ordinary natural profile.
        boolean regionalKingdom() { return id.equals("ilha_real_larimar") || id.equals("ilha_real_heliotropio"); }
        boolean fallenKingdom() { return id.equals("ilha_real_dominada") && shape.equals("fallen_kingdom"); }
        boolean hub() { return id.equals("reino_central"); }
    }

    SmpAtlas {
        islands = List.copyOf(islands);
        if (version == 2 && (extent != 37800 || polarStart != 27300 || scale != 100))
            throw new IllegalArgumentException("Layout 2 requires extent 37800, polar_start 27300 and size_percent 100");
        if (version == 1 && (extent > 27000 || polarStart > 25000))
            throw new IllegalArgumentException("Expanded oceans require layout_version 2");
        if (extent - polarStart < 2000) throw new IllegalArgumentException("Polar bands require 2000 blocks");
        Set<String> ids = new HashSet<>();
        for (var def : islands) {
            if (def.repeatable && (def.beach() || def.hub() || !def.shape.equals("natural")))
                throw new IllegalArgumentException("Only ordinary biomes can repeat: " + def.id);
            if (!SEAS.contains(def.sea) || !ids.add(def.id) || !def.id.matches("[a-z0-9_]+"))
                throw new IllegalArgumentException("Invalid SMP entry " + def.id);
        }
    }

    int offset() { return version == 2 ? 96000 : OFFSET; }
    int barrier() { return version == 2 ? 6300 : SeaBarriers.SOUTH; }
    int realm(int x) { return x >= offset()/2 ? SKY : x < -offset()/2 ? HELL : SURFACE; }

    // Radii, in blocks. The introductory archipelago and intentionally small
    // silhouettes retain their own physical constraints.
    static int radiusV2(Definition def, Random rng) {
        return switch (def.id) {
            case "ilha_da_preguica" -> 1;
            case "ilha_movel" -> 45;
            // Keep the old random draw so later islands keep their original slots and seeds.
            case "ilha_das_mares" -> 500 + rng.nextInt(500,701);
            case "ilha_coco", "ilha_do_queijo" -> rng.nextInt(125,221);
            case "ilha_real_larimar", "ilha_real_heliotropio",
                    "ilha_real", "ilha_real_dominada", "cidade_de_ouro",
                    "ilha_do_vulcao", "ilha_da_arvore_da_vida",
                    "ilha_da_arvore_gigante", "santuario_da_asa_norte", "santuario_da_asa_sul" -> rng.nextInt(1000,1451);
            case "ilha_tropical", "ilha_da_musica", "ilha_dos_campos", "ilha_das_mulheres",
                    "ilha_dos_homens", "ilha_pirata", "ilha_do_japao", "ilha_da_grecia",
                    "ilha_dos_espadachins", "ilha_do_coliseu", "ilha_dos_peixes" -> rng.nextInt(700,1001);
            // Autor 21/12 (referencias conceitos/): ilha do Ceu pouco maior que o marco; vizinhas variadas e menores.
            case "ilha_rosquinha" -> 140;
            case "ilha_da_lua" -> 110;
            case "cidade_dourada_celeste" -> rng.nextInt(130, 151);
            case "porto_celeste", "arena_celestial", "arena_glacial",
                    "ilha_das_baleias_voadoras", "estaleiro_das_nuvens",
                    "ilha_do_deus_do_mar_claro", "ilha_do_deus_do_mar_branco",
                    "ilha_do_deus_de_afrodite", "prisao_da_divindade" -> rng.nextInt(95, 126);
            default -> switch (def.sea) {
                case "americio", "selenio" -> rng.nextInt(1000,1351);
                case "larimar", "heliotropio" -> rng.nextInt(750,1051);
                case "claro", "branco", "afrodite" -> def.repeatable ? rng.nextInt(45, 86) : rng.nextInt(95, 126);
                case "nucleo" -> 240;
                case "luxuria", "flegetonte", "cemiterio", "limbo" -> 240;
                default -> rng.nextInt(500,701);
            };
        };
    }

    int region(int x, int z) {
        int skyBand = version == 2 ? SKY_BAND_V2 : 4500;
        return switch (realm(x)) {
            case SKY -> z < -skyBand ? 7 : z > skyBand ? 5 : 6;
            case HELL -> 12 - Math.min(4,(int)(Math.hypot(x+offset(),z) * 5 / (version == 2 ? HELL_RADIUS : extent)));
            default -> z < -polarStart ? 0 : z < -barrier() ? 1 :
                    z <= barrier() ? 2 : z <= polarStart ? 3 : 4;
        };
    }

    double danger(int x, int z) {
        int r = region(x,z);
        if (islets && r >= 5 && r < 8) return r + 1.2 * Math.min(1, Math.hypot(x - offset(), z) / 11000);
        double fraction = Math.hypot(x - realm(x)*offset(),z) / extent;
        return r >= 8 ? 3 + 5 * Math.max(0, 1 - fraction)
                : (r < 5 ? Math.abs(2-r) * 1.5 : r-2) + 3 * fraction;
    }

    record Site(NaturalIslands.Island island, Definition definition) {}
    record Slot(int x, int z, int radius) {}

    static final class Chart {
        final SmpAtlas atlas;
        private final Map<Long, Site> cells = new HashMap<>();
        private final Map<Long, List<NaturalIslands.Island>> neighbors = new HashMap<>();
        private final Map<Integer, Definition> hellRings = new HashMap<>();
        private final long seed;
        final int volcanoX, volcanoZ, volcanoRadius;
        final int waterfallX, waterfallZ;
        final int portoCelesteX, portoCelesteZ;
        final int hellEntryX, hellEntryZ, hellCoreX, hellCoreZ;

        private volatile SmpTown town;
        SmpTown town() {
            var current=town;
            if (current!=null) return current;
            synchronized (this) {
                if (town==null) town=new SmpTown(seed);
                return town;
            }
        }

        /** Valor de 0 (reino) a 9 (nucleo): decide minerio, estrutura, loot e campeoes. */
        double grade(int x, int z) {
            if (atlas.version == 2 && atlas.realm(x) == HELL)
                return Math.clamp(9 - Math.hypot(x - hellCoreX, z - hellCoreZ) / HELL_RING, 4.5, 9);
            return atlas.danger(x, z);
        }

        Chart(SmpAtlas atlas, long seed) {
            this.atlas = atlas;
            this.seed = seed;
            var slots = new ArrayList<List<Slot>>();
            for (int r=0; r<SEAS.size(); r++) slots.add(new ArrayList<>());
            int origin = atlas.offset();
            if (atlas.version == 2) {
                // 17 columns, 50 free Salmoura slots, four rows in each
                // intermediate sea and two at each pole. Jitter is at most 95.
                int step = 4410;
                for (int x=-8*step; x<=8*step; x+=step) {
                    for (int z=-step; z<=step; z+=step)
                        if (x!=0 || z!=0) slots.get(2).add(new Slot(x,z,0));
                    for (int sign : new int[]{-1,1}) {
                        for (int row=0; row<4; row++)
                            slots.get(2+sign).add(new Slot(x,sign*(8820+row*step),0));
                        for (int row=0; row<2; row++)
                            slots.get(2+2*sign).add(new Slot(x,sign*(30240+row*step),0));
                    }
                }
            } else {
                int edge = atlas.extent - 650;
                int polar = atlas.polarStart;
                for (int x = -edge/1500*1500; x <= edge; x+=1500)
                    for (int z=-1500; z<=1500; z+=1500)
                        if (x!=0 || z!=0) slots.get(2).add(new Slot(x,z,125));
                for (int x = -edge/2250*2250; x<=edge; x+=2250) {
                    for (int sign : new int[]{-1,1}) {
                        for (int z=3000; z<=polar-650; z+=2250)
                            slots.get(2+sign).add(new Slot(x,z*sign,200));
                        for (int z=polar+1000; z<=edge; z+=2250)
                            slots.get(2+sign*2).add(new Slot(x,z*sign,200));
                    }
                }
                for (int x=-6750; x<=6750; x+=2250)
                    for (int z=-11250; z<=11250; z+=2250) {
                        if (Math.abs(z)==4500) continue;
                        slots.get(atlas.region(OFFSET+x,z)).add(new Slot(OFFSET+x,z,120));
                    }
                for (int r=0; r<5; r++) {
                    int count = r==0 ? 1 : 8*r;
                    for (int n=0;n<count;n++) {
                        double angle = n*Math.PI*2/count;
                        double radius = r==0 ? 0 : (r+.5)*atlas.extent/5;
                        slots.get(12-r).add(new Slot(-origin+(int)(radius*Math.cos(angle)),(int)(radius*Math.sin(angle)),190));
                    }
                }
            }
            var central = atlas.islands.stream().filter(Definition::hub).findFirst().orElseThrow();
            var beach = atlas.islands.stream().filter(Definition::beach).findFirst().orElseThrow();
            add(0,0,340,central);
            for (int s : new int[]{-1,1}) {
                add(STRAND*s,0,24,beach);
                add(0,STRAND*s,24,beach);
            }
            int foundVolcX = 0, foundVolcZ = 17640, foundVolcR = 1200;
            int foundFallX = 0, foundFallZ = -13230;
            int foundPortoX = origin, foundPortoZ = 6750;
            int limitRegions = atlas.version == 2 ? 5 : slots.size();
            for (int r=0;r<limitRegions;r++) {
                String sea = SEAS.get(r);
                List<Definition> pool = atlas.islands.stream().filter(d -> d.sea.equals(sea) && !d.hub() && !d.beach()).toList();
                var available = slots.get(r);
                // Os biomas novos ocupam tambem a malha de ilhotas; os antigos seguem o sorteio de sempre.
                var added = pool.stream().filter(d -> atlas.islets && d.islet).toList();
                var biomes = new ArrayList<>(pool.stream().filter(d -> d.repeatable && !added.contains(d)).toList());
                int required = pool.size() + biomes.size() - (atlas.islets ? added.size() : 0);
                if (pool.isEmpty() || required > available.size())
                    throw new IllegalArgumentException("SMP capacity " + sea + " " + required + "/" + available.size());
                var rng = new Random(seed ^ (r+1)*0x632be59bd9b4e019L);
                Collections.shuffle(available,rng);
                available.sort(Comparator.comparingInt(t -> (int)(Math.hypot(t.x-atlas.realm(t.x)*origin,t.z)/2500)));
                var assigned = new LinkedHashMap<Slot,Definition>();
                // Reserve the outermost column before other unique sites compete for it.
                // Equal distances retain the shuffled order, so both coasts are possible.
                if (atlas.version == 2 && sea.equals("salmoura")) {
                    for (var def : pool) if (def.fallenKingdom()) {
                        var edge = Collections.max(available, Comparator.comparingInt(t -> Math.abs(t.x)));
                        assigned.put(edge, def);
                        available.remove(edge);
                    }
                }
                // Reserve Volcano on Heliotropio middle row (Z=17640, |X|<=13230): midpoint between entrance and Polo Selenio.
                if (atlas.version == 2 && sea.equals("heliotropio")) {
                    for (var def : pool) if (def.id.equals("ilha_do_vulcao")) {
                        var midRow = available.stream().filter(t -> t.z == 17640 && Math.abs(t.x) <= 13230).toList();
                        var pick = midRow.isEmpty() ? available.get(0) : midRow.get(rng.nextInt(midRow.size()));
                        assigned.put(pick, def);
                        available.remove(pick);
                    }
                }
                for (var def : pool) {
                    if (def.repeatable || assigned.containsValue(def)) continue;
                    // Preserve the progression order for first occurrences. Separate shared templates.
                    var slot = farthest(available, assigned, def);
                    assigned.put(slot,def);
                    available.remove(slot);
                }
                var small = new HashSet<Slot>();
                if (atlas.islets) {
                    // Mesmos sorteios do layout anterior, para as ilhas unicas ficarem exatamente onde estavam.
                    for (int n = available.size(); n > 0 && !biomes.isEmpty(); n -= biomes.size()) Collections.shuffle(biomes, rng);
                    var spread = new Random(seed ^ (r+1)*0x49534C4554L);
                    small.addAll(isletSlots(r));
                    available.addAll(small);
                    Collections.shuffle(available, spread);
                    biomes.addAll(added);
                    while (!available.isEmpty()) {
                        Collections.shuffle(biomes, spread);
                        // Uma rodada completa dos novos primeiro: nenhum bioma pode ficar de fora.
                        biomes.sort(Comparator.comparing(d -> !added.contains(d) || assigned.containsValue(d)));
                        for (var def : biomes) {
                            if (available.isEmpty()) break;
                            var slot = farthest(available, assigned, def);
                            assigned.put(slot, def);
                            available.remove(slot);
                        }
                    }
                }
                while (!biomes.isEmpty() && !available.isEmpty()) {
                    Collections.shuffle(biomes,rng);
                    for (var def : biomes) {
                        if (available.isEmpty()) break;
                        var slot = farthest(available, assigned, def);
                        assigned.put(slot,def);
                        available.remove(slot);
                    }
                }
                separateCopies(assigned);
                for (var item : assigned.entrySet()) {
                    var slot = item.getKey();
                    var def = item.getValue();
                    int x=slot.x+rng.nextInt(-95,96), z=slot.z+rng.nextInt(-95,96);
                    int radius=atlas.version==2 ? radiusV2(def,rng) : (slot.radius+rng.nextInt(slot.radius+1))*atlas.scale/100;
                    if (atlas.version==1 && r==2 && slot.z!=0) radius=Math.min(radius,220);
                    if (r==12) { x=-origin; z=0; }
                    if (def.id.equals("ilha_da_preguica")) radius=1;
                    if (small.contains(slot)) radius=rng.nextInt(400,601);
                    add(x,z,radius,def);
                    if (def.id.equals("ilha_do_vulcao")) { foundVolcX = x; foundVolcZ = z; foundVolcR = radius; }
                    if (def.id.equals("ilha_da_cachoeira")) { foundFallX = x; foundFallZ = z; }
                }
            }
            this.volcanoX = foundVolcX;
            this.volcanoZ = foundVolcZ;
            this.volcanoRadius = foundVolcR;
            this.waterfallX = foundFallX;
            this.waterfallZ = foundFallZ;
            this.hellEntryX = foundVolcX - origin;
            this.hellEntryZ = foundVolcZ;
            this.hellCoreX = hellEntryX;
            this.hellCoreZ = hellEntryZ - HELL_RADIUS;

            if (atlas.version == 2) {
                // === SKY (3 seas: Mar Claro, Mar Branco, Afrodite) with clustered regional biome archipelagos ===
                // Anchors spaced by 3000 blocks (4 cells of 750) so every repeatable cluster (3x3 cell footprint) never overlaps!
                int[][] skyBands = {
                        {5, 5250, 9750},    // Mar Claro (south)
                        {6, -2250, 2250},   // Mar Branco (center)
                        {7, -9750, -5250}   // Afrodite (north)
                };
                int[][] clusterOffsets = {{0,0}, {1,0}, {-1,0}, {0,1}, {0,-1}, {1,1}};
                for (var band : skyBands) {
                    int r = band[0];
                    String sea = SEAS.get(r);
                    var pool = atlas.islands.stream().filter(d -> d.sea.equals(sea)).toList();
                    var uniques = pool.stream().filter(d -> !d.repeatable).toList();
                    var clusters = pool.stream().filter(Definition::repeatable).toList();
                    var rng = new Random(seed ^ (r + 31L) * 0x517cc1b727220a95L);
                    var anchors = new ArrayList<Slot>();
                    for (int gx = -6000; gx <= 6000; gx += 3000) {
                        for (int gz = band[1]; gz <= band[2]; gz += 2250) {
                            anchors.add(new Slot(origin + gx, gz, 0));
                        }
                    }
                    Collections.shuffle(anchors, rng);
                    // Autor 21/12: cada grupo do Ceu tem UM marco no centro e ilhas de UM bioma em volta.
                    // Grupos que compartilham bioma ficam em ancoras vizinhas (bioma nunca espalhado longe).
                    var byId = new HashMap<String, Definition>();
                    for (var d : clusters) byId.put(d.id, d);
                    var biomeAnchor = new HashMap<String, Slot>();
                    for (var def : uniques) {
                        String biomeId = SKY_GROUP_BIOME.get(def.id);
                        Slot anchor;
                        if (def.id.equals("porto_celeste")) {
                            anchor = anchors.stream().min(Comparator.comparingInt(
                                    a -> Math.abs(a.x - origin) + Math.abs(a.z - 6750))).orElseThrow();
                        } else if (biomeId != null && biomeAnchor.containsKey(biomeId)) {
                            var near = biomeAnchor.get(biomeId);
                            anchor = anchors.stream().min(Comparator.comparingLong(
                                    a -> (long) (a.x - near.x) * (a.x - near.x) + (long) (a.z - near.z) * (a.z - near.z))).orElseThrow();
                        } else {
                            anchor = anchors.get(0);
                        }
                        anchors.remove(anchor);
                        if (biomeId != null) biomeAnchor.putIfAbsent(biomeId, anchor);
                        int cx = Math.floorDiv(anchor.x + 375, 750);
                        int cz = Math.floorDiv(anchor.z + 375, 750);
                        int x = cx * 750 + rng.nextInt(-40, 41);
                        int z = cz * 750 + rng.nextInt(-40, 41);
                        add(x, z, radiusV2(def, rng), def);
                        if (def.id.equals("porto_celeste")) { foundPortoX = x; foundPortoZ = z; }
                        var biome = biomeId == null ? null : byId.get(biomeId);
                        if (biome == null) continue;
                        int count = sea.equals("afrodite") ? 4 : 5;
                        for (int k = 1; k <= count; k++) {
                            int ix = cx + clusterOffsets[k][0];
                            int iz = cz + clusterOffsets[k][1];
                            // Puxa as vizinhas para o marco: vaos de ceu de ~120-280 blocos entre as ilhas do grupo.
                            int sx = ix * 750 - clusterOffsets[k][0] * 230 + rng.nextInt(-55, 56);
                            int sz = iz * 750 - clusterOffsets[k][1] * 230 + rng.nextInt(-55, 56);
                            if (site(Math.floorDiv(sx + 375, 750), Math.floorDiv(sz + 375, 750)) == null) {
                                add(sx, sz, radiusV2(biome, rng), biome);
                            }
                        }
                    }
                }
                if (atlas.islets) skyIslets(origin);
                // === INFERNO (5 concentric rings aligned directly beneath ilha_do_vulcao) ===
                for (int r = 8; r <= 12; r++) {
                    String sea = SEAS.get(r);
                    var def = atlas.islands.stream().filter(d -> d.sea.equals(sea)).findFirst().orElse(null);
                    if (def == null) continue;
                    hellRings.put(r, def);
                    if (r == 12) {
                        add(hellCoreX, hellCoreZ, 240, def);
                    } else {
                        // Anchor waypoint along the east bank of the Straight Lava River inside each ring
                        int ringIdx = 12 - r; // 1=Limbo, 2=Cemiterio, 3=Flegetonte, 4=Luxuria
                        int wz = hellCoreZ + ringIdx * HELL_RING + HELL_RING / 2;
                        int wx = hellCoreX + 260;
                        add(wx, wz, 220, def);
                    }
                }
            }
            this.portoCelesteX = foundPortoX;
            this.portoCelesteZ = foundPortoZ;
        }

        /** Malha deslocada meio passo: cai no meio de quatro ilhas grandes, a mais de 900 blocos de todas. */
        private static List<Slot> isletSlots(int region) {
            var out = new ArrayList<Slot>();
            int half = 2205;
            int[] rows = switch (region) {
                case 0, 4 -> new int[]{32445, 36855};
                case 1, 3 -> new int[]{11025, 15435, 19845, 24255};
                default -> new int[]{-half, half};
            };
            int sign = region < 2 ? -1 : 1;
            for (int column = -8; column < 8; column++)
                for (int row : rows) out.add(new Slot(column * 4410 + half, row * sign, 0));
            return out;
        }

        /** Grupos de ilhotas de um bioma so nas ancoras livres do Ceu. */
        private void skyIslets(int origin) {
            int[][] around = {{0,0},{1,0},{-1,0},{0,1},{0,-1}};
            int[][] bands = {{5, 5250, 9750}, {6, -2250, 2250}, {7, -9750, -5250}};
            for (var band : bands) {
                var pool = new ArrayList<>(atlas.islands.stream().filter(d -> d.sea.equals(SEAS.get(band[0])) && d.islet).toList());
                if (pool.isEmpty()) continue;
                var rng = new Random(seed ^ (band[0] + 77L) * 0x517cc1b727220a95L);
                Collections.shuffle(pool, rng);
                int next = 0;
                for (int gx = -6000; gx <= 6000; gx += 3000) for (int gz = band[1]; gz <= band[2]; gz += 2250) {
                    int cx = Math.floorDiv(origin + gx + 375, 750), cz = Math.floorDiv(gz + 375, 750);
                    boolean free = true;
                    for (int i = -2; i <= 2; i++) for (int j = -1; j <= 1; j++) free &= site(cx + i, cz + j) == null;
                    if (!free) continue;
                    var def = pool.get(next++ % pool.size());
                    for (var o : around) {
                        int x = (cx + o[0]) * 750 - o[0] * 230 + rng.nextInt(-55, 56);
                        int z = (cz + o[1]) * 750 - o[1] * 230 + rng.nextInt(-55, 56);
                        if (site(Math.floorDiv(x + 375, 750), Math.floorDiv(z + 375, 750)) == null)
                            add(x, z, radiusV2(def, rng), def);
                    }
                }
            }
        }

        int regionAt(int x, int z) {
            if (atlas.version == 2 && atlas.realm(x) == HELL) {
                double d = Math.hypot(x - hellCoreX, z - hellCoreZ);
                return 12 - Math.min(4, (int) (d / HELL_RING));
            }
            return atlas.region(x, z);
        }

        Definition hellRingDef(int region) {
            return hellRings.get(region);
        }

        boolean inLavaRiver(int x, int z) {
            return atlas.version == 2 && atlas.realm(x) == HELL
                    && Math.abs(x - hellCoreX) <= HELL_RIVER_HALF_WIDTH
                    && z >= hellCoreZ + 165 && z <= hellEntryZ - 700;
        }

        Site findSite(String id) {
            for (var s : cells.values()) if (s.definition.id.equals(id)) return s;
            return null;
        }

        private static long separation(Slot slot, Slot exclude, Definition def, Map<Slot,Definition> assigned) {
            long min = Long.MAX_VALUE;
            for (var entry : assigned.entrySet()) {
                var other = entry.getKey();
                if (other == slot || other == exclude || !entry.getValue().preferred.equals(def.preferred)) continue;
                long dx = slot.x - other.x, dz = slot.z - other.z;
                min = Math.min(min,dx*dx + dz*dz);
            }
            return min;
        }

        private static Slot farthest(List<Slot> available, Map<Slot,Definition> assigned, Definition def) {
            return Collections.max(available, Comparator.comparingLong(t -> separation(t,null,def,assigned)));
        }

        // Only exchange repeatable assignments. Ties follow seeded slot order, never hash iteration order.
        private static void separateCopies(Map<Slot,Definition> assigned) {
            for (int pass=0; pass<4; pass++) {
                boolean changed = false;
                for (var a : assigned.entrySet()) {
                    if (!a.getValue().repeatable) continue;
                    var x = a.getKey();
                    long best = separation(x,null,a.getValue(),assigned);
                    Map.Entry<Slot,Definition> swap = null;
                    for (var b : assigned.entrySet()) {
                        if (!b.getValue().repeatable || b.getValue()==a.getValue()) continue;
                        var y = b.getKey();
                        long after = Math.min(separation(x,y,b.getValue(),assigned),separation(y,x,a.getValue(),assigned));
                        if (after > best) {
                            best = after;
                            swap = b;
                        }
                    }
                    if (swap != null) {
                        a.setValue(swap.setValue(a.getValue()));
                        changed = true;
                    }
                }
                if (!changed) break;
            }
        }

        private void add(int x,int z,int radius,Definition def) {
            int cx=Math.floorDiv(x+375,750), cz=Math.floorDiv(z+375,750);
            long key=NaturalIslands.key(cx,cz);
            var island = new NaturalIslands.Island(x,z,cx,cz,regionAt(x,z),true,
                    seed ^ (x*341873128712L) ^ (z*132897987541L),radius,1,1,0,
                    atlas.version==2 && (def.id().equals("ilha_tropical") || SmpTerrain.shape(def)==SmpTerrain.MUSIC) ? SmpPorts.kind(def.id()) :
                    atlas.version==1 && SmpTerrain.shape(def)<=SmpTerrain.GUITAR ? 0 : SmpTerrain.shape(def),0);
            if (cells.putIfAbsent(key,new Site(island,def))!=null)
                throw new IllegalArgumentException("SMP overlap " + def.id);
            for (int ix=Math.floorDiv(x-radius-180,750);ix<=Math.floorDiv(x+radius+180,750);ix++)
                for (int iz=Math.floorDiv(z-radius-180,750);iz<=Math.floorDiv(z+radius+180,750);iz++)
                    neighbors.computeIfAbsent(NaturalIslands.key(ix,iz), k->new ArrayList<>()).add(island);
        }

        Stream<Site> sites() { return cells.values().stream().sorted(Comparator.comparingLong(
                s -> NaturalIslands.key(s.island.cellX(),s.island.cellZ()))); }
        Site site(int cx,int cz) { return cells.get(NaturalIslands.key(cx,cz)); }
        Definition definition(NaturalIslands.Island island) {
            return island.occupied() ? site(island.cellX(),island.cellZ()).definition : null;
        }
        List<NaturalIslands.Island> nearby(int cx,int cz) {
            return neighbors.getOrDefault(NaturalIslands.key(cx,cz),List.of());
        }
    }
}
