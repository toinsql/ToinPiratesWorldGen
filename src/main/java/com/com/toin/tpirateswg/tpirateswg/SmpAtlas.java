package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import java.util.*;
import java.util.stream.Stream;

/** The saved generator codec owns its catalog. Layouts never share mutable state across saves. */
record SmpAtlas(int extent, int polarStart, int scale, int version, List<Definition> islands) {
    static final int OFFSET = 60000;
    static final int STRAND = 650;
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
            Definition.CODEC.listOf(1, 1024).fieldOf("catalog").forGetter(SmpAtlas::islands)
    ).apply(i, SmpAtlas::new));

    record Definition(String id, String name, String sea, ResourceLocation preferred, Holder<Biome> base,
                      ResourceLocation cave, List<ResourceLocation> ores, String shape, boolean repeatable,
                      List<ResourceLocation> surfaceMobs, List<ResourceLocation> caveMobs) {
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
                ResourceLocation.CODEC.listOf(0,32).fieldOf("cave_mobs").forGetter(Definition::caveMobs)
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
                    "ilha_real", "ilha_real_dominada", "cidade_de_ouro", "cidade_dourada_celeste",
                    "cidade_dos_habitantes_do_ceu", "ilha_do_vulcao", "ilha_da_arvore_da_vida",
                    "ilha_da_arvore_gigante", "santuario_da_asa_norte", "santuario_da_asa_sul" -> rng.nextInt(1000,1451);
            case "ilha_tropical", "ilha_da_musica", "ilha_dos_campos", "ilha_das_mulheres",
                    "ilha_dos_homens", "ilha_pirata", "ilha_do_japao", "ilha_da_grecia",
                    "ilha_dos_espadachins", "ilha_do_coliseu", "ilha_dos_peixes", "porto_celeste" -> rng.nextInt(700,1001);
            default -> switch (def.sea) {
                case "americio", "selenio" -> rng.nextInt(1000,1351);
                case "larimar", "heliotropio" -> rng.nextInt(750,1051);
                default -> rng.nextInt(500,701);
            };
        };
    }

    int region(int x, int z) {
        int skyBand = version == 2 ? 8820 : 4500;
        return switch (realm(x)) {
            case SKY -> z < -skyBand ? 7 : z > skyBand ? 5 : 6;
            case HELL -> 12 - Math.min(4,(int)(Math.hypot(x+offset(),z) * 5 / extent));
            default -> z < -polarStart ? 0 : z < -barrier() ? 1 :
                    z <= barrier() ? 2 : z <= polarStart ? 3 : 4;
        };
    }

    double danger(int x, int z) {
        int r = region(x,z);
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
        private final long seed;

        private volatile SmpTown town;
        SmpTown town() {
            var current=town;
            if (current!=null) return current;
            synchronized (this) {
                if (town==null) town=new SmpTown(seed);
                return town;
            }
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
                for (int x=-3*step; x<=3*step; x+=step)
                    for (int z=-5*step; z<=5*step; z+=step) {
                        if (Math.abs(z)==2*step) continue;
                        slots.get(atlas.region(origin+x,z)).add(new Slot(origin+x,z,0));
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
            }
            for (int r=0; r<5; r++) {
                int count = r==0 ? 1 : 8*r;
                for (int n=0;n<count;n++) {
                    double angle = n*Math.PI*2/count;
                    double radius = r==0 ? 0 : (r+.5)*atlas.extent/5;
                    slots.get(12-r).add(new Slot(-origin+(int)(radius*Math.cos(angle)),(int)(radius*Math.sin(angle)),190));
                }
            }
            var central = atlas.islands.stream().filter(Definition::hub).findFirst().orElseThrow();
            var beach = atlas.islands.stream().filter(Definition::beach).findFirst().orElseThrow();
            add(0,0,340,central);
            for (int s : new int[]{-1,1}) {
                add(STRAND*s,0,24,beach);
                add(0,STRAND*s,24,beach);
            }
            for (int r=0;r<slots.size();r++) {
                String sea = SEAS.get(r);
                List<Definition> pool = atlas.islands.stream().filter(d -> d.sea.equals(sea) && !d.hub() && !d.beach()).toList();
                var available = slots.get(r);
                var biomes = new ArrayList<>(pool.stream().filter(Definition::repeatable).toList());
                int required = pool.size() + biomes.size();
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
                for (var def : pool) {
                    if (def.repeatable || (def.fallenKingdom() && assigned.containsValue(def))) continue;
                    // Preserve the progression order for first occurrences. Separate shared templates.
                    var slot = farthest(available, assigned, def);
                    assigned.put(slot,def);
                    available.remove(slot);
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
                    add(x,z,radius,def);
                }
            }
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
            var island = new NaturalIslands.Island(x,z,cx,cz,atlas.region(x,z),true,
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
