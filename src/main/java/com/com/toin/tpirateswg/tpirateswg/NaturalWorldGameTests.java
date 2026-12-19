package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.serialization.JsonOps;
import com.google.gson.JsonArray;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.DeflaterOutputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.neoforged.neoforge.common.IOUtilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(tpirateswg.MODID)
@PrefixGameTestTemplate(false)
public class NaturalWorldGameTests {
    /** Every column of the planned island, including seams. The separate chunk test below
     * checks the actual blocks written by the generator and the imported templates. */
    private static void surveyTown(GameTestHelper test, SmpTown town, long seed) throws IOException {
        int radius=350, width=2*radius+1, center=radius*width+radius;
        var map=new java.awt.image.BufferedImage(width,width,java.awt.image.BufferedImage.TYPE_INT_RGB);
        boolean[] roads=new boolean[width*width];
        int land=0, paths=0, cliffs=0, trees=0, roots=0, maxRise=0, lamps=0;
        String worst="";
        for(int z=-radius;z<=radius;z++) for(int x=-radius;x<=radius;x++) {
            int y=town.at(x,z);
            int color=y<63?0x175073:y<65?0xeed89c:0x508447+(y-65)*0x020102;
            if(y>=63) {
                land++;
                for(int dir=0;dir<2;dir++) {
                    int other=dir==0?town.at(x+1,z):town.at(x,z+1);
                    if(other<63) continue;
                    int rise=Math.abs(y-other);
                    if(rise>maxRise) {
                        maxRise=rise;
                        worst=x+","+z+" "+y+" to "+other;
                    }
                    if(rise>1) { cliffs++; color=0xff2440; }
                }
            }
            if(town.pathAt(x,z)) {
                roads[center+x+z*width]=true;
                paths++;
                color=0xffd776;
            }
            map.setRGB(x+radius,z+radius,color);
        }
        for(var p:town.placements()) {
            boolean tree=false;
            for(String id:List.of("medium_jungle_palm","medium_oak_tree","small_oak_tree"))
                for(int turn=0;turn<4;turn++) if(p.model==SmpModels.get(id,turn)) tree=true;
            if(tree) trees++;
            boolean lamp=p.model.width()*p.model.length()==2;
            if(lamp) lamps++;
            boolean ship=p.model==SmpModels.get("ship",1) || p.model==SmpModels.get("ship",2)
                    || p.model==SmpModels.get("ship",3);
            for(var c:p.model.cells()) {
                int x=p.x+c.x(), z=p.z+c.z();
                if(c.state().is(Blocks.COBWEB) || c.state().is(Blocks.CRACKED_STONE_BRICKS)
                        || c.state().is(Blocks.POTTED_DEAD_BUSH) || c.state().is(Blocks.POTTED_WITHER_ROSE))
                    test.fail("Neglected building in inhabited kingdom "+x+","+z);
                if(lamp && (town.at(x,z)!=p.y && town.supportingSite(new BlockPos(x,p.y-1,z))==null || town.pathAt(x,z)))
                    test.fail("Misplaced lantern "+x+","+z+" on "+seed);
                if(tree && c.y()==0) {
                    roots++;
                    if(p.y>town.at(x,z)) test.fail("Floating root "+x+","+z+" on "+seed);
                }
                if(tree && town.pathAt(x,z) && p.y+c.y()<=town.at(x,z)+3)
                    test.fail("Tree obstructs street "+x+","+z+" on "+seed);
                if(ship) {
                    if(c.y()<=6 && town.at(x,z)>57) test.fail("Grounded ship "+x+","+z+" on "+seed);
                }
                map.setRGB(x+radius,z+radius,tree?0x185937:lamp?0xfff9ca:0x995140);
            }
        }
        if (SmpModels.get("fort",0)!=null) surveyLocalRoutes(test,town,seed,roads,width,center,map);
        var file=java.nio.file.Path.of("smp-reino-"+seed+".png");
        javax.imageio.ImageIO.write(map,"png",file.toFile());
        System.out.println("SMP kingdom survey seed="+seed+" land="+land+" paths="+paths+" trees="+trees
                +" roots="+roots+" lamps="+lamps+" risesOverOne="+cliffs+" maxRise="+maxRise+" at "+worst);
        if(SmpModels.get("fort",0)==null) return;
        test.assertTrue(cliffs==0,"Abrupt kingdom slope on "+seed+" at "+worst);
        test.assertTrue(trees>0 && roots>=trees && paths>0 && lamps>0,"Missing gardens, lamps or streets");
        // Only cardinal moves, no jumping across diagonal gaps or walking through lots.
        var queue=new java.util.ArrayDeque<Integer>();
        int gate=center+52-40*width;
        test.assertTrue(roads[gate],"No road at east gate");
        roads[gate]=false;
        queue.add(gate);
        int reached=0;
        int[] steps=new int[roads.length];
        int[] directions={1,-1,width,-width};
        while(!queue.isEmpty()) {
            int i=queue.removeFirst();
            reached++;
            for(int d:directions) if(roads[i+d]) {
                steps[i+d]=steps[i]+1;
                queue.add(i+d);
                roads[i+d]=false;
            }
        }
        test.assertTrue(reached==paths,"Disconnected paving "+reached+"/"+paths+" seed "+seed);
        int portSteps=steps[center-173+29*width];
        System.out.println("SMP kingdom entrances="+town.entrances().size()+" gate to port="+portSteps+" seed="+seed);
        test.assertTrue(portSteps>0 && portSteps<450,"Excessive port detour "+portSteps+" seed "+seed);
        for(var entry:town.entrances()) {
            test.assertTrue(town.pathAt(entry.getX(),entry.getZ()),"Unserved entrance "+entry+" seed "+seed);
        }
        for(int[] access:new int[][]{{-173,29},{-112,-2},{7,92},{89,-28}}) {
            test.assertTrue(town.pathAt(access[0],access[1]),"Missing district road "+java.util.Arrays.toString(access));
        }
    }

    /** Independent four-way walking distances. The planning PNG can hide roads under foliage. */
    private static void surveyLocalRoutes(GameTestHelper test,SmpTown town,long seed,boolean[] roads,int width,int center,
                                          java.awt.image.BufferedImage map) throws IOException {
        var entries=town.entrances();
        var rows=new ArrayList<String>();
        rows.add("x1,z1,x2,z2,manhattan,steps");
        int[] steps=new int[roads.length], queue=new int[roads.length], offsets={1,-1,width,-width};
        int longRoutes=0;
        for (int i=0;i<roads.length;i++) if (roads[i]) map.setRGB(i%width,i/width,0xffd776);
        for (int a=0;a<entries.size();a++) {
            var from=entries.get(a);
            int start=center+from.getX()+from.getZ()*width;
            java.util.Arrays.fill(steps,-1);
            steps[start]=0;
            queue[0]=start;
            int tail=1;
            for (int head=0;head<tail;head++) {
                int i=queue[head];
                for (int d:offsets) if (roads[i+d] && steps[i+d]<0) {
                    steps[i+d]=steps[i]+1;
                    queue[tail++]=i+d;
                }
            }
            map.setRGB(start%width,start/width,0xffffff);
            for (int b=a+1;b<entries.size();b++) {
                var to=entries.get(b);
                int direct=Math.abs(from.getX()-to.getX())+Math.abs(from.getZ()-to.getZ());
                if (direct>100) continue;
                int walked=steps[center+to.getX()+to.getZ()*width];
                if(walked>3*direct || walked<0) longRoutes++;
                rows.add(from.getX()+","+from.getZ()+","+to.getX()+","+to.getZ()+","+direct+","+walked);
            }
        }
        java.nio.file.Files.write(java.nio.file.Path.of("smp-reino-rotas-"+seed+".csv"),rows);
        System.out.println("SMP local routes seed="+seed+" overTriple="+longRoutes+"/"+(rows.size()-1));
        test.assertTrue(longRoutes==0,"Severe neighbourhood detours on "+seed+": "+longRoutes);
    }

    /** Walk the decorated ProtoChunks one at a time. No live chunks or saves are touched. */
    private static void surveyTownBlocks(GameTestHelper test, NaturalChunkGenerator generator, long seed) throws IOException {
        var source=generator.naturalBiomes();
        var town=source.chart().town();
        var biomes=test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var map=new java.awt.image.BufferedImage(704,704,java.awt.image.BufferedImage.TYPE_INT_RGB);
        var cuts=new java.awt.image.BufferedImage(704,440,java.awt.image.BufferedImage.TYPE_INT_RGB);
        var pos=new BlockPos.MutableBlockPos();
        int paved=0, surveyed=0, stairs=0;
        var routes = new SmpSiteGameTest(town);
        var counter = town.sites().stream().map(SmpMarket::counter).filter(java.util.Objects::nonNull)
                .findFirst().orElseThrow();
        var offers = SmpMarket.provisions();
        for (var offer : offers) {
            var payment = offer.getCostA().copy();
            var empty = net.minecraft.world.item.ItemStack.EMPTY;
            payment.shrink(1);
            int before = payment.getCount();
            test.assertTrue(!offer.take(payment, empty) && payment.getCount() == before, "Partial payment");
            payment.grow(1);
            test.assertTrue(offer.take(payment, empty) && payment.isEmpty(), "Exact payment");
            for (var other : offers)
                test.assertTrue(!other.getResult().is(offer.getCostA().getItem()), "Market trade loop");
        }
        offers.getFirst().increaseUses();
        test.assertTrue(offers.size() == 5 && SmpMarket.provisions().getFirst().getUses() == 0,
                "Shared market session");
        boolean checkedMarket = false;
        int[] heights=new int[704*704];
        for(int cz=-22;cz<22;cz++) for(int cx=-22;cx<22;cx++) {
            var cp=new ChunkPos(cx,cz);
            // The square also spans deep ocean outside the hub's generator. Do not
            // invoke the vanilla noise pipeline with a synthetic structure manager.
            if(!SmpTerrain.custom(source,cp.getMiddleBlockX(),cp.getMiddleBlockZ())) {
                for(int dz=0;dz<16;dz++) for(int dx=0;dx<16;dx++) {
                    int x=cp.getBlockX(dx),z=cp.getBlockZ(dz);
                    if(town.at(x,z)>=63 || town.pathAt(x,z)) test.fail("Uncovered land "+x+","+z);
                    map.setRGB(x+352,z+352,0x19354e);
                    if(z==-40 || x==0) for(int h=10;h<230;h++) {
                        if(z==-40) cuts.setRGB(x+352,229-h,0x19354e);
                        if(x==0) cuts.setRGB(z+352,449-h,0x19354e);
                    }
                }
                for(var p:town.placements()) {
                    if(p.x>cp.getMaxBlockX() || p.z>cp.getMaxBlockZ() ||
                            p.x+p.model.width()<=cp.getMinBlockX() || p.z+p.model.length()<=cp.getMinBlockZ()) continue;
                    for(var c:p.model.cells()) if(((p.x+c.x())>>4)==cx && ((p.z+c.z())>>4)==cz)
                        test.fail("Uncovered model "+cp);
                }
                continue;
            }
            surveyed++;
            var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
            generator.fillFromNoise(Blender.empty(),null,null,chunk).join();
            SmpLandmarks.decorate(source,chunk);
            routes.inspect(chunk);
            if (new ChunkPos(counter).equals(cp)) {
                test.assertTrue(chunk.getBlockState(counter).is(Blocks.FLETCHING_TABLE)
                        && chunk.getBlockState(counter.above()).isAir()
                        && chunk.getBlockState(counter.above(2)).isAir()
                        && SmpKingdom.contains(source, counter)
                        && counter.equals(SmpMarket.counter(town.supportingSite(counter))),
                        "Missing or blocked market counter " + counter);
                checkedMarket = true;
            }
            for(int dz=0;dz<16;dz++) for(int dx=0;dx<16;dx++) {
                int x=cp.getBlockX(dx), z=cp.getBlockZ(dz), ground=town.at(x,z);
                if (x==-197 || x==-185) {
                    if (z==31) test.assertTrue(chunk.getBlockState(pos.set(x,68,z)).is(Blocks.LANTERN),
                            "Missing quay lantern "+x);
                    if (z==32) test.assertTrue(chunk.getBlockState(pos.set(x,63,z)).is(Blocks.STONE_BRICKS)
                            && chunk.getBlockState(pos.set(x,64,z)).is(Blocks.SPRUCE_FENCE),
                            "Missing quay support "+x);
                }
                if(town.pathAt(x,z)) {
                    var floor=chunk.getBlockState(pos.set(x,ground,z));
                    if (floor.is(Blocks.ANDESITE_STAIRS)) {
                        var dir=floor.getValue(net.minecraft.world.level.block.StairBlock.FACING);
                        int sx=dir.getStepX(), sz=dir.getStepZ();
                        test.assertTrue(town.pathAt(x-sx,z-sz) && town.at(x-sx,z-sz)==ground-1
                                && town.pathAt(x+sx,z+sz) && town.at(x+sx,z+sz)>=ground,
                                "Wrong uphill direction "+pos);
                        stairs++;
                    } else if(!floor.is(Blocks.GRAVEL) && !floor.is(Blocks.COBBLESTONE)
                            && !floor.is(Blocks.ANDESITE) && !floor.is(Blocks.DIRT_PATH))
                        test.fail("Missing paving "+pos+" "+floor);
                    for(int y=ground+1;y<=ground+3;y++)
                        if(!chunk.getBlockState(pos.set(x,y,z)).isAir()) test.fail("Blocked street "+pos);
                    paved++;
                }
                int u=x+352, v=z+352, i=v*704+u;
                int y=chunk.getMaxBuildHeight()-1;
                while(y>62 && chunk.getBlockState(pos.set(x,y,z)).isAir()) y--;
                var top=chunk.getBlockState(pos.set(x,y,z));
                if(top.isAir()) test.fail("Gap in terrain or ocean "+pos);
                heights[i]=y;
                int color=top.getMapColor(chunk,pos).col;
                int shade=v==0?0:Math.clamp((y-heights[i-704])*14,-48,32);
                int rgb=0;
                for(int shift=0;shift<=16;shift+=8)
                    rgb|=Math.clamp(((color>>shift)&255)+shade,0,255)<<shift;
                map.setRGB(u,v,rgb);
                if(z==-40 || x==0) for(int h=10;h<230;h++) {
                    var block=chunk.getBlockState(pos.set(x,h,z));
                    int paint=block.isAir()?0xbde5ff:block.getMapColor(chunk,pos).col;
                    if(z==-40) cuts.setRGB(u,229-h,paint);
                    if(x==0) cuts.setRGB(v,449-h,paint);
                }
            }
        }
        test.assertTrue(checkedMarket, "Unvisited market chunk");
        test.assertTrue(stairs>0, "No street stairs");
        System.out.println("SMP uphill stairs seed=" + seed + " count=" + stairs);
        System.out.println("SMP market counter seed=" + seed + " " + counter);
        javax.imageio.ImageIO.write(cuts,"png",java.nio.file.Path.of("smp-reino-cortes-"+seed+".png").toFile());
        javax.imageio.ImageIO.write(map,"png",java.nio.file.Path.of("smp-reino-blocos-"+seed+".png").toFile());
        System.out.println("SMP kingdom blocks "+surveyed+" chunks, "+(surveyed*256)+" columns, "+paved+" paved with headroom");
        routes.verify(test,seed);
    }

    private static void verifyTown(GameTestHelper test, NaturalChunkGenerator generator) {
        var source=generator.naturalBiomes();
        var town=source.chart().town();
        var biomes=test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var chunks=new java.util.HashMap<ChunkPos,ProtoChunk>();
        java.util.function.Function<BlockPos,BlockState> state=pos -> chunks.computeIfAbsent(new ChunkPos(pos), cp -> {
            var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
            generator.fillFromNoise(Blender.empty(),null,null,chunk).join();
            SmpLandmarks.decorate(source,chunk);
            return chunk;
        }).getBlockState(pos);
        test.assertTrue(town.at(0,-40)>=town.at(-207,0)+40, "Missing hill above the port");
        if (SmpModels.get("fort",0)!=null) {
            test.assertTrue(state.apply(new BlockPos(-29,215,-45)).is(Blocks.WHITE_WOOL),"Missing high flag");
            test.assertTrue(state.apply(new BlockPos(-112,122,-42)).is(Blocks.LANTERN),"Missing castle roof");
            test.assertTrue(state.apply(new BlockPos(-120,83,-43)).is(Blocks.COBBLESTONE)
                    && state.apply(new BlockPos(-120,87,-43)).is(Blocks.POLISHED_ANDESITE),"Castle cellar damaged");
            for(int y=84;y<=86;y++) test.assertTrue(state.apply(new BlockPos(-120,y,-43)).isAir(),
                    "Soil in the castle cellar at Y="+y);
            test.assertTrue(state.apply(new BlockPos(-134,85,-35)).is(Blocks.LADDER)
                    && state.apply(new BlockPos(-136,85,-44)).isAir()
                    && state.apply(new BlockPos(-136,86,-44)).isAir(),"Blocked lower walkway");
            test.assertTrue(state.apply(new BlockPos(-187,74,-28)).is(Blocks.JUNGLE_STAIRS),"Missing warehouse");
            for(int x=-265;x<=-232;x++) for(int z=-8;z<=-2;z++) {
                for(int y=60;y<=65;y++) {
                    var b=state.apply(new BlockPos(x,y,z));
                    test.assertTrue(y<=62?b.is(Blocks.WATER):b.isAir(),
                            "Blocked port approach at "+x+" "+y+" "+z+" "+b);
                }
            }
        }
        if (SmpModels.get("fountain_01",0)!=null) {
            test.assertTrue(state.apply(new BlockPos(12,113,56)).is(Blocks.MANGROVE_TRAPDOOR),
                    "Missing square from Epic Structures");
        }
        System.out.println("SMP kingdom relief and templates verified across "+chunks.size()+" chunks");
    }

    private static void verifyBeachClearance(GameTestHelper test, NaturalChunkGenerator generator, long seed) {
        var biomes = test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var chunks = new java.util.HashMap<ChunkPos, ProtoChunk>();
        java.util.function.Function<BlockPos, BlockState> state = pos -> chunks.computeIfAbsent(
                new ChunkPos(pos), cp -> {
                    var chunk = new ProtoChunk(cp, UpgradeData.EMPTY, HEIGHT, biomes, null);
                    generator.fillFromNoise(Blender.empty(), null, null, chunk).join();
                    SmpLandmarks.decorate(generator.naturalBiomes(), chunk);
                    return chunk;
                }).getBlockState(pos);
        for (int slot = 0; slot < 9; slot++) {
            boolean launchable = false;
            for (int attempt = 0; attempt < SmpArrival.BERTH_COUNT; attempt++) {
                var berth = SmpArrival.berth(slot, attempt);
                for (var p : BlockPos.betweenClosed(berth.offset(-1,-1,-2), berth.offset(1,3,2))) {
                    var block = state.apply(p);
                    test.assertTrue(p.getY() < berth.getY() ? block.is(Blocks.SAND) : block.isAir(),
                            "Decorated berth obstructed at " + p + " by " + block + " seed " + seed);
                }
                if (launchable) continue;
                var launch = SmpArrival.launchPoint(slot, attempt);
                launchable = true;
                for (var p : BlockPos.betweenClosed(launch.offset(-2,-2,-3), launch.offset(2,2,3))) {
                    var block = state.apply(p);
                    if (p.getY() < launch.getY() ? !block.is(Blocks.WATER) : !block.isAir()) {
                        launchable = false;
                        break;
                    }
                }
            }
            test.assertTrue(launchable, "No clear water after decoration, slot " + slot + " seed " + seed);
        }
        for(int side=0;side<4;side++) {
            var center=SmpArrival.beach(side);
            var trunks=new java.util.HashSet<BlockPos>();
            var rooted=new java.util.ArrayDeque<BlockPos>();
            var cursor=new BlockPos.MutableBlockPos();
            for(int x=center.getX()-25;x<=center.getX()+25;x++)
                for(int z=center.getZ()-25;z<=center.getZ()+25;z++)
                    for(int y=59;y<=96;y++) {
                        var block=state.apply(cursor.set(x,y,z));
                        if(block.isAir() || block.is(Blocks.WATER)) continue;
                        if(!block.is(Blocks.JUNGLE_LOG) && !net.minecraft.core.registries.BuiltInRegistries.BLOCK
                                .getKey(block.getBlock()).getPath().equals("palm_log")) continue;
                        var log=cursor.immutable();
                        trunks.add(log);
                        if(state.apply(log.below()).is(Blocks.SAND)) rooted.add(log);
                    }
            int roots=rooted.size(),logs=trunks.size();
            while(!rooted.isEmpty()) {
                var log=rooted.removeFirst();
                if(trunks.remove(log)) for(var dir:net.minecraft.core.Direction.values()) {
                    var next=log.relative(dir);
                    if(trunks.contains(next)) rooted.add(next);
                }
            }
            System.out.println("SMP palms seed="+seed+" side="+side+" rooted="+roots+" logs="+logs+" floating="+trunks.size()
                    +" example="+trunks.stream().limit(2).toList());
            test.assertTrue(roots>0 && trunks.isEmpty(),"Unsupported beach trunks "+trunks.stream().limit(3).toList());
        }
        System.out.println("SMP verified 27 decorated sand berths and 9 launch lanes for seed " + seed);
    }

    private static final LevelHeightAccessor HEIGHT = LevelHeightAccessor.create(-64, 384);

    @net.minecraft.gametest.framework.GameTestGenerator
    public static List<net.minecraft.gametest.framework.TestFunction> smpRaftTests() {
        if (!Boolean.getBoolean("tpirateswg.navalQa")) return List.of();
        if (!net.neoforged.fml.ModList.get().isLoaded("sable")) throw new IllegalStateException("Naval QA needs Sable");
        return List.of(new net.minecraft.gametest.framework.TestFunction("smpPhysics", "smpRaft",
                "tpirateswg:smp_raft_test", 42000, 0, true, SmpRaftGameTest::run),
                new net.minecraft.gametest.framework.TestFunction("smpFlotilla", "smpFlotilla",
                        "tpirateswg:smp_raft_test", 20000, 0, true, SmpRaftGameTest::flotilla),
                new net.minecraft.gametest.framework.TestFunction("smpCrew", "smpCrew",
                        "tpirateswg:smp_raft_test", 25000, 0, true, SmpRaftGameTest::crew),
                new net.minecraft.gametest.framework.TestFunction("smpMill", "smpMill",
                        "tpirateswg:smp_raft_test", 500, 0, true, SmpRaftGameTest::mill),
                new net.minecraft.gametest.framework.TestFunction("smpBearing", "smpBearing",
                        "tpirateswg:smp_raft_test", 500, 0, true, SmpRaftGameTest::bearing),
                new net.minecraft.gametest.framework.TestFunction("smpTraffic", "smpTraffic",
                        "tpirateswg:smp_raft_test", 2500, 0, true, SmpRaftGameTest::traffic),
                new net.minecraft.gametest.framework.TestFunction("smpCrewEdge", "smpCrewEdge",
                        "tpirateswg:smp_raft_test", 25000, 0, true, SmpRaftGameTest::crewEdge));
    }

    @GameTest(template = "natural_world_test")
    public static void smpArrivals(GameTestHelper test) throws IOException {
        var level = test.getLevel();
        var dir = Files.createTempDirectory("smp-arrivals-");
        var fixer = level.getServer().getFixerUpper();
        var storage = new DimensionDataStorage(dir.toFile(), fixer, level.registryAccess());
        var state = SmpArrival.data(storage);
        var log = SmpCartography.data(storage);
        var explorer = new UUID(1,0);
        var origin = new BlockPos(-112,83,-36);
        test.assertTrue(log.discoverStructure(explorer,origin) && !log.discoverStructure(explorer,origin),
                "Duplicate structure discovery");
        test.assertTrue(log.discover(explorer,12L) && !log.discover(explorer,12L)
                && log.discover(explorer,13L),"Duplicate discovery");
        var counts = new java.util.HashMap<net.minecraft.core.BlockPos, Integer>();
        for (int i = 0; i < 9; i++) {
            UUID id = new UUID(1, i);
            test.assertTrue(state.assign(id) == i && state.assign(id) == -1, "Reassigned player " + i);
            counts.merge(SmpArrival.beach(i), 1, Integer::sum);
            // The other players disconnected before the beach was ready.
            if (i % 2 == 0) state.recordRaft(id, new UUID(2, i));
        }
        test.assertTrue(counts.values().stream().sorted().toList().equals(List.of(2, 2, 2, 3)), "Uneven beaches");
        storage.save();
        IOUtilities.waitUntilIOWorkerComplete();
        var reloaded = new DimensionDataStorage(dir.toFile(), fixer, level.registryAccess());
        var savedLog = SmpCartography.data(reloaded);
        test.assertTrue(!savedLog.discoverStructure(explorer,origin)
                && savedLog.discoverStructure(explorer,origin.east())
                && savedLog.discoverStructure(new UUID(1,1),origin),"Lost or shared structure discovery");
        test.assertTrue(!savedLog.discover(explorer,12L) && !savedLog.discover(explorer,13L)
                && savedLog.discover(new UUID(1,1),12L),"Lost or shared discovery");
        state = SmpArrival.data(reloaded);
        for (int i = 8; i >= 0; i--) {
            UUID id = new UUID(1, i);
            test.assertTrue(state.assign(id) == -1, "Lost login " + i);
            if (i % 2 == 0) {
                test.assertTrue(new UUID(2, i).equals(state.raft(id)) && state.pendingSlot(id) == null
                        && Integer.valueOf(i).equals(state.launchSlot(id)), "Lost raft " + i);
                state.launched(id);
            } else {
                test.assertTrue(Integer.valueOf(i).equals(state.pendingSlot(id)), "Lost pending berth " + i);
                state.recordRaft(id, new UUID(2, i));
            }
        }
        reloaded.save();
        IOUtilities.waitUntilIOWorkerComplete();
        state = SmpArrival.data(new DimensionDataStorage(dir.toFile(), fixer, level.registryAccess()));
        for (int i = 0; i < 9; i++) {
            var id = new UUID(1, i);
            test.assertTrue(new UUID(2, i).equals(state.raft(id)) && state.pendingSlot(id) == null
                    && (i % 2 == 0 ? state.launchSlot(id) == null : Integer.valueOf(i).equals(state.launchSlot(id))),
                    "Redelivery or launch reset " + i);
        }
        test.assertTrue(state.assign(new UUID(1, 9)) == 9, "Arrival counter reset");
        IOUtilities.waitUntilIOWorkerComplete();
        Files.delete(dir.resolve("tpirateswg_smp_arrivals.dat"));
        Files.delete(dir.resolve("tpirateswg_smp_cartography.dat"));
        Files.delete(dir);
        test.succeed();
    }

    /** Sample real SMP noise, not tree tops or the height of a tower. Never assert a
     * particular peak height until the corresponding island has a relief specification. */
    private static void surveySalmoura(GameTestHelper test, NaturalChunkGenerator generator, long seed) throws IOException {
        var source=generator.naturalBiomes();
        var random=RandomState.create(generator.generatorSettings().value(),
                test.getLevel().registryAccess().lookupOrThrow(Registries.NOISE),seed);
        var ids=java.util.Set.of("ilha_dos_campos","ilha_tropical","ilha_dos_papagaios","ilha_dos_pandas",
                "ilha_dos_pandas_vermelhos","ilha_do_ovo","ilha_do_queijo","ilha_da_preguica","ilha_coco","ilha_da_musica","ilha_violao","ilha_do_amor","ilha_linda","ilha_das_mulheres");
        int seen=0;
        var biomes=test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        for(var site:source.chart().sites().toList()) {
            String id=site.definition().id();
            if(!ids.contains(id)) continue;
            seen++;
            var island=site.island();
            int kind=island.biomeIndex(), cx=island.x(), cz=island.z();
            test.assertTrue(kind<0 && site.definition().sea().equals("salmoura"),"Missing profile "+id);
            if(SmpSalmoura.natural(kind)) {
                var actual=source.islandBiome(island).unwrapKey().orElseThrow().location();
                var expected=site.definition().preferred();
                if(biomes.containsKey(expected)) test.assertTrue(actual.equals(expected),"Fallback biome "+id+" actual="+actual+" expected="+expected+" possible="+source.possibleBiomes().size());
                test.assertTrue(!SmpTerrain.custom(source,cx,cz),"Lost natural decoration "+id);
                int samples=0, peak=0;
                int step=Math.max(1,(int)island.radius()/8);
                for(int a=-8;a<=8;a++) for(int b=-8;b<=8;b++) {
                    int x=cx+a*step,z=cz+b*step;
                    if(island.interior(x,z)<0) continue;
                    int h=generator.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random)-1;
                    if(h>=63) samples++;
                    peak=Math.max(peak,h);
                }
                test.assertTrue(samples>(kind==SmpTerrain.GUITAR ? 32 : 50),"Submerged "+id);
                for(int x=-50;x<=50;x+=5) for(int z=-35;z<=60;z+=5) {
                    if(SmpSalmoura.margin(kind,x,z)>0) continue;
                    int h=generator.getBaseHeight(cx+x,cz+z,Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random)-1;
                    test.assertTrue(h==SmpSalmoura.floor(kind,x,z),"Foundation "+id+" "+seed+" "+x+","+z+" Y="+h);
                }
                var counter=SmpMarket.localCounter(island);
                if(counter!=null) {
                    test.assertTrue(SmpMarket.localOffers(kind).size()==2,"Local offers "+id);
                    var counters=new ProtoChunk(new ChunkPos(counter),UpgradeData.EMPTY,HEIGHT,biomes,null);
                    SmpLandmarks.decorate(source,counters);
                    test.assertTrue(counters.getBlockState(counter).is(Blocks.FLETCHING_TABLE),"Blocked counter "+id);
                    if (kind==SmpTerrain.GUITAR) {
                        var instrument=new java.util.HashMap<ChunkPos,ProtoChunk>();
                        java.util.function.Function<BlockPos,net.minecraft.world.level.block.state.BlockState> read =
                                pos -> instrument.computeIfAbsent(new ChunkPos(pos), cp -> {
                                    var part=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
                                    SmpLandmarks.decorate(source,part);
                                    return part;
                                }).getBlockState(pos);
                        for (int n=0;n<6;n++) {
                            var p=counter.offset(2*n-5,0,-4);
                            test.assertTrue(SmpMarket.firstUntuned(read,counter)==n,"Wrong string hint "+n);
                            var note=read.apply(p);
                            test.assertTrue(note.is(Blocks.NOTE_BLOCK) && read.apply(p.below()).is(Blocks.WHITE_WOOL),
                                    "Missing string "+n);
                            instrument.get(new ChunkPos(p)).setBlockState(p,note.setValue(
                                    net.minecraft.world.level.block.NoteBlock.NOTE,SmpMarket.pitch(n)),false);
                        }
                        test.assertTrue(SmpMarket.firstUntuned(read,counter)==-1,"Tuned guitar rejected");
                        test.assertTrue(read.apply(counter.offset(1,0,-10)).is(Blocks.JUKEBOX),
                                "Missing bard jukebox");
                        test.assertTrue(read.apply(counter.offset(2,1,0)).is(Blocks.LANTERN),"Dark workshop");
                        var lid=counter.offset(5,1,-4);
                        instrument.get(new ChunkPos(lid)).setBlockState(lid,Blocks.STONE.defaultBlockState(),false);
                        test.assertTrue(SmpMarket.firstUntuned(read,counter)==5,"Muted guitar accepted");
                    }
                }
                if(kind==SmpTerrain.ARCHERY) {
                    var parts=new java.util.HashMap<ChunkPos,ProtoChunk>();
                    java.util.function.Function<BlockPos,net.minecraft.world.level.block.state.BlockState> read =
                            pos -> parts.computeIfAbsent(new ChunkPos(pos), cp -> {
                                var part=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
                                SmpLandmarks.decorate(source,part);
                                return part;
                            }).getBlockState(pos);
                    int floor=SmpSalmoura.floor(kind,0,0);
                    for(int lane=0;lane<3;lane++) {
                        int x=cx+(lane-1)*6;
                        var target=new BlockPos(x,floor+2,cz+28+10*lane);
                        test.assertTrue(read.apply(target).is(Blocks.TARGET) && read.apply(target.above()).is(Blocks.REDSTONE_LAMP),
                                "Missing target "+lane);
                        test.assertTrue(read.apply(new BlockPos(x,floor,cz+16)).is(Blocks.WHITE_WOOL),"Missing line");
                        for(int z=cz+16;z<target.getZ();z++)
                            test.assertTrue(read.apply(new BlockPos(x,floor+2,z)).isAir(),"Blocked lane "+lane);
                    }
                }
                if(kind==SmpTerrain.ARCHERY || kind==SmpTerrain.MUSIC || kind==SmpTerrain.RESORT) {
                    int beds=0,doors=0;
                    for(int u=(cx-50)>>4;u<=(cx+50)>>4;u++) for(int v=(cz-24)>>4;v<=(cz+48)>>4;v++) {
                        var cp=new ChunkPos(u,v);
                        var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
                        SmpLandmarks.decorate(source,chunk);
                        var cursor=new BlockPos.MutableBlockPos();
                        for(int a=0;a<16;a++) for(int b=0;b<16;b++) {
                            int x=cp.getBlockX(a),z=cp.getBlockZ(b);
                            int y=SmpSalmoura.floor(kind,x-cx,z-cz);
                            for(int h=y;h<=y+15;h++) {
                                var state=chunk.getBlockState(cursor.set(x,h,z));
                                if(state.getBlock() instanceof net.minecraft.world.level.block.BedBlock) beds++;
                                if(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) doors++;
                            }
                        }
                    }
                    System.out.println("SMP settlement "+id+" bedParts="+beds+" doorParts="+doors);
                    test.assertTrue(doors>=14 && beds>=8,"Village incomplete "+id);
                }
                System.out.println("SMP Salmoura seed="+seed+" id="+id+" biome="+actual+" drySamples="+samples+" peak="+peak);
                continue;
            }
            int range=(int)(island.radius()*1.3)+32;
            int size=range*2+1;
            var map=new java.awt.image.BufferedImage(size,size+200,java.awt.image.BufferedImage.TYPE_INT_RGB);
            int dry=0,peak=0,ore=0;
            var cursor=new BlockPos.MutableBlockPos();
            for(int u=(cx-range)>>4;u<=(cx+range)>>4;u++) for(int v=(cz-range)>>4;v<=(cz+range)>>4;v++) {
                var cp=new ChunkPos(u,v);
                int mx=cp.getMiddleBlockX(), mz=cp.getMiddleBlockZ();
                if(island.interior(mx,mz)<-24) continue;
                test.assertTrue(SmpTerrain.custom(source,mx,mz) && source.layout().cellAt(mx,mz).equals(island),
                        "Unowned coastal chunk "+id+" "+cp);
                var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
                SmpTerrain.fill(source,chunk);
                SmpLandmarks.decorate(source,chunk);
                SmpEcology.ores(source,chunk);
                for(int a=0;a<16;a++) for(int b=0;b<16;b++) {
                    int x=cp.getBlockX(a),z=cp.getBlockZ(b);
                    int px=x-cx+range,pz=z-cz+range;
                    if(px<0 || px>=size || pz<0 || pz>=size) continue;
                    int y=chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG,a,b);
                    peak=Math.max(peak,y);
                    if(y>=63) dry++;
                    int value=Math.clamp(55+2*(y-62),0,255);
                    map.setRGB(px,pz,y<63?0x164766:value*0x010101);
                    if(x!=cx && z!=cz) continue;
                    for(int h=-60;h<140;h++) {
                        var block=chunk.getBlockState(cursor.set(x,h,z));
                        int color=block.isAir()?0x101018:block.is(Blocks.WATER)?0x176b98:0x82776a;
                        if(block.is(net.minecraft.tags.BlockTags.COAL_ORES) || block.is(net.minecraft.tags.BlockTags.IRON_ORES)
                                || block.is(net.minecraft.tags.BlockTags.COPPER_ORES) || block.is(net.minecraft.tags.BlockTags.LAPIS_ORES)) {
                            var key=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block.getBlock());
                            test.assertTrue(site.definition().ores().contains(key),"Forbidden ore "+id+" "+key);
                            ore++;
                            color=0xfbc751;
                        }
                        if(x==cx) map.setRGB(pz,size+139-h,color);
                        if(z==cz && kind==SmpTerrain.COCONUT && x==cx && (h==65 || h==66))
                            test.assertTrue(block.isAir(),"Obstructed coconut centre");
                    }
                }
            }
            test.assertTrue(kind==SmpTerrain.TINY?dry==1:dry>1000,"Dry footprint "+id+" "+dry);
            System.out.println("SMP Salmoura seed="+seed+" id="+id+" dry="+dry+" peak="+peak+" sectionOres="+ore);
            javax.imageio.ImageIO.write(map,"png",java.nio.file.Path.of("smp-"+id+"-"+seed+".png").toFile());
        }
        test.assertTrue(seen==ids.size(),"Incomplete Salmoura batch");
        var times=new net.minecraft.nbt.CompoundTag();
        test.assertTrue(SmpTrials.recordLap(times,420)==420 && SmpTrials.recordLap(times,530)==420
                && SmpTrials.recordLap(times,390)==390 && SmpTrials.recordLap(times.copy(),0)==390,
                "Arena personal best must survive slower laps and data copies");
        for(int deadline=0;deadline<12;deadline++)for(int step=1;step<5;step++)
            test.assertTrue(SmpTrials.target(deadline,step)!=SmpTrials.target(deadline,step-1),"Repeated target");
        test.assertTrue(SmpTrials.lowTide(5999,false) && !SmpTrials.lowTide(6000,false)
                && SmpTrials.lowTide(12000,false) && !SmpTrials.lowTide(12000,true),"Tide windows");
        var checked=new java.util.HashSet<String>();
        for(var site:source.chart().sites().toList()) {
            var i=site.island();
            var p=SmpPorts.get(i.biomeIndex());
            if(p==null)continue;
            var def=site.definition();
            boolean first=checked.add(def.id());
            test.assertTrue(p.id().equals(def.id()) && p.repeat()==def.repeatable(),"Wrong district "+def.id());
            test.assertTrue(java.util.Collections.disjoint(def.surfaceMobs(),def.caveMobs()),"Mixed fauna "+def.id());
            if(biomes.containsKey(def.preferred()))
                test.assertTrue(source.islandBiome(i).unwrapKey().orElseThrow().location().equals(def.preferred()),"Wrong biome "+def.id());
            if(p.routes()) {
                var routeSites=generator.routes.plan(generator,i,HEIGHT,random);
                var remaining=new java.util.HashSet<>(p.outposts());
                remaining.add(p.landmark());
                var occupied=new java.util.HashSet<BlockPos>();
                boolean staffed=false;
                for(var lot:routeSites) {
                    test.assertTrue(remaining.remove(lot.name()),"Unexpected site "+lot.name());
                    for(var cell:lot.model().cells()) {
                        if(cell.state().isAir())continue;
                        var at=lot.at(cell);
                        test.assertTrue(occupied.add(at),"Overlapping route "+at);
                        if(lot.name().equals(p.theme().equals("mail")?"mail_quills":"grain_wheat")
                                && cell.state().is(p.counterBlock())) {
                            var stage=new ProtoChunk(new ChunkPos(at),UpgradeData.EMPTY,HEIGHT,biomes,null);
                            lot.draw(stage);
                            staffed=stage.getBlockState(at).is(p.counterBlock());
                        }
                    }
                }
                test.assertTrue(remaining.isEmpty() && staffed && SmpMarket.localOffers(i.biomeIndex()).size()==2,
                        "Incomplete route "+p.id()+" "+remaining);
                continue;
            }
            for(String model:p.outposts()) {
                var m=SmpModels.coastal(model,0);
                test.assertTrue(m!=null && m.width()<=14 && m.length()<=14,"Unplaceable post "+model);
            }
            if(p.theme().equals("seasons") && biomes.containsKey(def.preferred())) {
                var seasons=new java.util.HashSet<Object>();
                for(int u:new int[]{-80,80})for(int v:new int[]{-80,80})
                    seasons.add(source.islandBiome(i.x()+u,i.z()+v).unwrapKey().orElseThrow());
                test.assertTrue(seasons.size()==4,"Missing seasons "+seasons);
            }
            var course=SmpTrials.course(p.theme());
            if(course!=null) {
                var route=new java.util.HashSet<BlockPos>();
                for(int n=0;n<course.gates().size();n++) {
                    var gate=course.gates().get(n);
                    var mark=new BlockPos(p.centerX(i)+gate.x(),p.floor()+gate.h(),p.centerZ(i)+gate.z());
                    if(p.theme().equals("naval"))mark=mark.offset(5,2,0);
                    var stage=new ProtoChunk(new ChunkPos(mark),UpgradeData.EMPTY,HEIGHT,biomes,null);
                    p.draw(stage,i);
                    test.assertTrue(route.add(mark) && (p.amphitheatre() ?
                            stage.getBlockState(mark.above()).isAir() && generator.getBaseHeight(mark.getX(),mark.getZ(),
                                    Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random)==mark.getY()+1 :
                            stage.getBlockState(mark).is(p.theme().equals("park")?Blocks.REDSTONE_BLOCK:SmpTrials.marker(n))),"Missing gate "+p.id()+" "+n);
                    test.assertTrue(stage.getBlockState(mark.above(2)).isAir(),"Blocked gate "+p.id()+" "+n);
                }
            }
            if(p.port() || p.layout().equals("water")) {
                for(int z=78;z<=112;z+=4) {
                    int bed=generator.getBaseHeight(i.x(),i.z()+z,Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random);
                    test.assertTrue(bed<=60,"Blocked harbour "+p.id()+" z="+z+" height="+bed);
                }
            }
            if(first && p.amphitheatre()) {
                var arena=SmpModels.coastal(p.landmark(),0);
                test.assertTrue(arena.width()==2*p.footprint()-1 && arena.length()==2*p.halfLength()-1,"Arena axes");
                for(int n=0;n<32;n++) {
                    double angle=n*Math.PI/16;
                    for(int offset:new int[]{0,16}) {
                        int x=i.x()+(int)Math.round((p.footprint()+offset)*Math.cos(angle));
                        int z=i.z()+(int)Math.round((p.halfLength()+offset)*Math.sin(angle));
                        int top=generator.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random)-1;
                        test.assertTrue(offset==0?top==p.floor():top<63,"Arena shoreline "+seed+" "+n+" "+offset+" Y="+top);
                    }
                }
            } else if(first && p.uniqueClearings()) {
                if (p.fleet()!=null) {
                    var fleet=generator.fleet.plan(generator,i,HEIGHT,random);
                    test.assertTrue(fleet.stream().map(SmpFleet.Mooring::vessel).toList().equals(p.fleet()),
                            "Missing mooring "+p.id()+" seed "+seed);
                    test.assertTrue(fleet.equals(new SmpFleet().plan(generator,i,HEIGHT,random)),
                            "Unstable moorings "+seed);
                }
                var sites=generator.clearings.plan(generator,i,HEIGHT,random);
                test.assertTrue(sites.size()==p.outposts().size() && sites.stream().map(SmpClearings.Site::model).toList().equals(p.outposts()),
                        "Missing clearing "+p.id());
                test.assertTrue(sites.equals(new SmpClearings().plan(generator,i,HEIGHT,random)),"Unstable clearings "+p.id());
            } else if(first && SmpEncounters.required(p.id())>0) {
                var plan=generator.encounters.plan(generator,i,HEIGHT,random);
                test.assertTrue(!p.repeat() && p.outposts().isEmpty() && p.post(i.salt())==null,"Mixed post rules "+p.id());
                test.assertTrue(plan.size()==SmpEncounters.required(p.id()),"Incomplete encounters "+p.id());
                var replay=new SmpEncounters().plan(generator,i,HEIGHT,random);
                test.assertTrue(plan.equals(replay),"Unstable encounter positions "+p.id());
                test.assertTrue(plan.stream().map(SmpEncounters.Spot::chunk).distinct().count()==plan.size(),
                        "Overlapping encounters "+p.id());
            } else if(first) {
                // Use real rotated models on a flowery, level clearing. Never access a live chunk.
                boolean placed=false;
                var pos=new BlockPos.MutableBlockPos();
                int ax=Math.floorDiv(i.x(),96),az=Math.floorDiv(i.z(),96);
                for(int a=1;a<=3 && !placed;a++)for(int b=1;b<=3 && !placed;b++) {
                    long salt=net.minecraft.util.Mth.getSeed(ax+a,0,az+b)^i.salt();
                    var cp=new ChunkPos((ax+a)*6+Math.floorMod(salt,6),(az+b)*6+Math.floorMod(salt>>12,6));
                    var meadow=new ProtoChunk(cp,UpgradeData.EMPTY,HEIGHT,biomes,null);
                    for(int u=0;u<16;u++)for(int v=0;v<16;v++) {
                        meadow.setBlockState(pos.set(cp.getBlockX(u),80,cp.getBlockZ(v)),Blocks.GRASS_BLOCK.defaultBlockState(),false);
                        meadow.setBlockState(pos.setY(81),Blocks.OXEYE_DAISY.defaultBlockState(),false);
                    }
                    Heightmap.primeHeightmaps(meadow,java.util.EnumSet.of(Heightmap.Types.WORLD_SURFACE));
                    placed=SmpSalmoura.outpost(meadow,i,false);
                    if(placed) {
                        int changed=0;
                        for(int u=0;u<16;u++)for(int v=0;v<16;v++) {
                            var state=meadow.getBlockState(pos.set(cp.getBlockX(u),81,cp.getBlockZ(v)));
                            if(!state.isAir() && !state.is(Blocks.OXEYE_DAISY))changed++;
                        }
                        test.assertTrue(changed>0,"Empty post "+p.id());
                    }
                }
                test.assertTrue(placed,"No post in clearing "+p.id());
            }
            test.assertTrue(SmpModels.coastal(p.landmark(),0)!=null,"Missing landmark "+p.landmark());
            var counter=SmpMarket.localCounter(i);
            if(p.repeat()) {
                test.assertTrue(counter==null && !def.surfaceMobs().isEmpty() && !def.caveMobs().isEmpty(),"Repeat "+p.id());
                continue;
            }
            test.assertTrue(counter!=null && SmpMarket.localOffers(i.biomeIndex()).size()==2,"Trade "+p.id());
            if(first && p.quarter()!=null) {
                var original=SmpPorts.layouts(p.quarter());
                var copy=p.quarter().reversed().stream()
                        .map(l->new SmpPorts.Plot("other",37-l.z(),l.x()-11,0)).toList();
                test.assertTrue(original.equals(SmpPorts.layouts(copy)),"Rotated town missed "+p.id());
                var changed=new java.util.ArrayList<>(copy);
                changed.set(0,new SmpPorts.Plot("other",900,900,0));
                test.assertTrue(!original.equals(SmpPorts.layouts(changed)),"Different town rejected "+p.id());
            }
            if(first && p.market()!=null) {
                for(var offer:SmpMarket.localOffers(i.biomeIndex())) {
                    var payment=offer.getCostA().copy();
                    int price=payment.getCount();
                    payment.shrink(1);
                    var empty=net.minecraft.world.item.ItemStack.EMPTY;
                    test.assertTrue(!offer.take(payment,empty) && payment.getCount()==price-1,
                            "Short payment accepted or consumed "+p.id());
                    payment=offer.getCostA().copy();
                    payment.grow(1);
                    var reward=offer.assemble();
                    test.assertTrue(offer.take(payment,empty) && payment.getCount()==1 && !reward.isEmpty(),
                            "Wrong payment or empty reward "+p.id());
                    reward.shrink(1);
                    test.assertTrue(offer.assemble().getCount()==reward.getCount()+1,
                            "Reward mutated next trade "+p.id());
                }
            }
            var proto=new ProtoChunk(new ChunkPos(counter),UpgradeData.EMPTY,HEIGHT,biomes,null);
            SmpLandmarks.decorate(source,proto);
            test.assertTrue(proto.getBlockState(counter).is(p.counterBlock()),"Counter "+p.id());
            int h=generator.getBaseHeight(counter.getX(),counter.getZ(),Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random);
            boolean hillside=p.theme().equals("hills");
            int expected=hillside?p.floor()-p.depth()+SmpModels.coastal(p.landmark(),0).heightAt(p.market().get(0),p.market().get(2))+1
                    :p.amphitheatre() || p.layout().equals("wild") || p.layout().equals("grotto")?p.floor()+1:counter.getY();
            test.assertTrue(h==expected,"Foundation "+p.id()+" "+h);
            if(hillside) {
                var map=SmpModels.coastal(p.landmark(),0);
                var grove=map.companions(i.salt());
                test.assertTrue(grove.length==2 && !grove[0].name().equals(grove[1].name()),"Missing ridge trees");
                for(var piece:grove) {
                    var tree=SmpModels.coastal(piece.name(),0);
                    var trunk=java.util.Arrays.stream(tree.cells()).filter(c->c.y()==1
                            && c.state().is(Blocks.DARK_OAK_WOOD)).findFirst().orElseThrow();
                    var root=new BlockPos(p.centerX(i)+piece.x()+trunk.x()-tree.width()/2,
                            p.floor()-p.depth()+piece.y()+1,p.centerZ(i)+piece.z()+trunk.z()-tree.length()/2);
                    var patch=new ProtoChunk(new ChunkPos(root),UpgradeData.EMPTY,HEIGHT,biomes,null);
                    SmpLandmarks.decorate(source,patch);
                    test.assertTrue(patch.getBlockState(root).is(Blocks.DARK_OAK_WOOD)
                            && !patch.getBlockState(root.below()).isAir(),"Floating tree "+piece.name());
                }
                var access=counter.north();
                var part=new ProtoChunk(new ChunkPos(access),UpgradeData.EMPTY,HEIGHT,biomes,null);
                for(int dy=0;dy<2;dy++) part.setBlockState(access.above(dy),Blocks.STONE.defaultBlockState(),false);
                SmpLandmarks.decorate(source,part);
                test.assertTrue(part.getBlockState(access.below()).is(Blocks.OAK_PLANKS)
                        && part.getBlockState(access).isAir() && part.getBlockState(access.above()).isAir(),
                        "Inaccessible hillside market "+p.id());
            }
        }
        test.assertTrue(checked.size()==29 && !checked.contains("ilha_real"),"Missing districts "+checked.size());
        System.out.println("SMP Salmoura additional profiles="+checked.size()+" seed="+seed);
    }

    private static void measureMountainSites(GameTestHelper test, NaturalChunkGenerator generator,
                                             long seed, StringBuilder report) {
        var source=generator.naturalBiomes();
        var random=RandomState.create(generator.generatorSettings().value(),
                test.getLevel().registryAccess().lookupOrThrow(Registries.NOISE),seed);
        var ids=java.util.Set.of("ilha_da_escalada","montanhas_de_gelo","ilha_do_oeste","ilha_dos_pandas_vermelhos");
        int visited=0;
        for(var site:source.chart().sites().toList()) {
            String id=site.definition().id();
            if(!ids.contains(id)) continue;
            var island=site.island();
            int peak=-65, px=0, pz=0, land=0, low=320, samples=0;
            int step=Math.max(1,(int)island.radius()/10);
            for(int a=-10;a<=10;a++) for(int b=-10;b<=10;b++) {
                int x=island.x()+a*step, z=island.z()+b*step;
                if(island.interior(x,z)<0) continue;
                samples++;
                int y=generator.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,HEIGHT,random)-1;
                if(y>=63) { land++; low=Math.min(low,y); }
                if(y>peak) { peak=y; px=x; pz=z; }
            }
            test.assertTrue(samples>0 && peak<=319,"Invalid relief sample "+id);
            report.append(seed+","+id+","+step+","+samples+","+land+","+(land==0?"":low)+","+peak+","+px+","+pz+"\n");
            visited++;
        }
        test.assertTrue(visited==ids.size(),"Missing mountain candidates");
    }

    private static void verifyRoyalLoot(GameTestHelper test) {
        var level = test.getLevel();
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.ZERO)
                .create(LootContextParamSets.CHEST);
        for (String name : List.of("royal_stores", "royal_tower")) {
            var key = ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "chests/" + name));
            var table = level.getServer().reloadableRegistries().getLootTable(key);
            boolean horn = false;
            for (long seed = 1; seed <= 64; seed++) {
                var inventory = new net.minecraft.world.SimpleContainer(27);
                // Adjacent Java seeds have correlated first draws for power-of-two weights.
                table.fill(inventory, params, seed * 0x9e3779b97f4a7c15L);
                int total = 0;
                for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                    var stack = inventory.getItem(slot);
                    total += stack.getCount();
                    if (stack.is(Items.GOAT_HORN)) {
                        horn = true;
                        test.assertTrue(stack.has(net.minecraft.core.component.DataComponents.INSTRUMENT),
                                "Royal horn has no instrument");
                    }
                }
                int paper = inventory.countItem(Items.PAPER);
                test.assertTrue(name.equals("royal_stores") ? total == 2
                                : paper >= 3 && paper <= 6 && total == paper + 1,
                        "Unexpected loot in " + name + " seed " + seed);
            }
            if (name.equals("royal_tower")) test.assertTrue(horn, "Never rolled royal horn");
        }
    }

    @GameTest(template = "natural_world_test")
    public static void smpAtlas(GameTestHelper test) throws IOException {
        verifyRoyalLoot(test);
        var key = ResourceKey.create(Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID,"smp"));
        var preset = test.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET).getOrThrow(key);
        var generator = (NaturalChunkGenerator) preset.createWorldDimensions().overworld();
        var source = generator.naturalBiomes();
        var atlas = source.chart().atlas;
        generator.validate();
        test.assertTrue(!generator.generatorSettings().value().oreVeinsEnabled(),"Natural veins leaked into SMP");
        var biomeRegistry = test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var chart = source.chart();
        var book = new SmpCartography();
        var reader = new UUID(1,0);
        var hub = source.layout().cellAt(0,0);
        var first = book.pages(reader,chart,hub);
        test.assertTrue(first.size()==2,"Leaked undiscovered islands");
        test.assertTrue(book.recordVisit(reader,chart,hub)==SmpCartography.Visit.REGION
                && book.recordVisit(reader,chart,hub)==SmpCartography.Visit.REPEAT,"Duplicate region credit");
        test.assertTrue(book.pages(reader,chart,hub).size()==3
                && book.pages(new UUID(1,1),chart,hub).size()==2,"Charts not personal");
        var regions = new java.util.HashSet<String>();
        regions.add("salmoura");
        var allSites = chart.sites().toList();
        for (var site : allSites) {
            if (site.definition().hub()) continue;
            var expected = regions.add(site.definition().sea()) ? SmpCartography.Visit.REGION : SmpCartography.Visit.ISLAND;
            test.assertTrue(book.recordVisit(reader,chart,site.island())==expected,"Wrong discovery "+site.definition().id());
        }
        var full = book.pages(reader,chart,hub);
        test.assertTrue(regions.size()==13 && full.get(2).getSiblings().size()==26,"Incomplete region index");
        for (int i=1;i<26;i+=2) {
            var entry = full.get(2).getSiblings().get(i);
            int target = Integer.parseInt(entry.getStyle().getClickEvent().getValue())-1;
            var back = full.get(target).getSiblings().get(2);
            test.assertTrue(back.getString().equals(entry.getString())
                    && "3".equals(back.getStyle().getClickEvent().getValue()),"Broken chart link");
        }
        String text = full.stream().skip(3).map(net.minecraft.network.chat.Component::getString)
                .collect(java.util.stream.Collectors.joining("\n"));
        for (var site : allSites) {
            String line = site.definition().name()+"\nX "+site.island().x()+"  Z "+site.island().z()+"\n";
            test.assertTrue((text+"\n").contains(line),"Missing visit "+line);
        }
        var second = new UUID(1,1);
        if (SmpModels.get("fort",0)!=null) {
            for (var lot : chart.town().sites()) {
                var b=lot.building();
                book.discoverStructure(reader,new net.minecraft.core.BlockPos(b.x,b.y,b.z));
            }
            test.assertTrue(book.pages(reader,chart,hub).get(1).getString().chars().filter(c->c=='✓').count()==6
                    && !book.pages(second,chart,hub).get(1).getString().contains("✓"),"Wrong personal directory marks");
        }
        test.assertTrue(book.pages(second,chart,hub).size()==2
                && book.recordVisit(second,chart,hub)==SmpCartography.Visit.REGION,"Shared region credit");
        System.out.println("SMP chart checked "+allSites.size()+" visits, "+regions.size()+" regions and private links");
        for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var end = BlockPos.ZERO.relative(direction, SmpKingdom.PIER_END);
            test.assertTrue(SmpKingdom.contains(source, end) && SmpKingdom.contains(source, end.relative(direction.getClockWise(),5))
                    && !SmpKingdom.contains(source,end.relative(direction)) && !SmpKingdom.contains(source,end.relative(direction.getClockWise(),6)),
                    "Incorrect pier boundary " + direction);
        }
        test.assertTrue(SmpKingdom.contains(source, BlockPos.ZERO)
                && !SmpKingdom.contains(source, SmpArrival.beach(0))
                && !SmpKingdom.contains(source, SmpArrival.launchPoint(0,0)), "Protection reached spawn or missed kingdom");
        var spawn=generator.findSpawn(HEIGHT,null);
        test.assertTrue(spawn!=null && spawn.getY()==67 && spawn.getX()==650,"Beach spawn missing");
        for (var site : chart.sites().toList()) {
            var island=site.island();
            var def=site.definition();
            int x=island.x(), z=island.z();
            if (!SmpTerrain.custom(source,x,z)) continue;
            var cp=new net.minecraft.world.level.ChunkPos(x>>4,z>>4);
            var proto=new net.minecraft.world.level.chunk.ProtoChunk(cp,net.minecraft.world.level.chunk.UpgradeData.EMPTY,
                    HEIGHT,biomeRegistry,null);
            generator.fillFromNoise(net.minecraft.world.level.levelgen.blending.Blender.empty(),null,null,proto).join();
            var column=generator.getBaseColumn(x,z,HEIGHT,null);
            int top=generator.getBaseHeight(x,z,Heightmap.Types.WORLD_SURFACE_WG,HEIGHT,null);
            for (int y=-64;y<320;y++) {
                test.assertTrue(column.getBlock(y)==proto.getBlockState(new net.minecraft.core.BlockPos(x,y,z)),
                        "Divergent column "+def.id());
            }
            test.assertTrue(top==proto.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x&15,z&15)+1,"Divergent height "+def.id());
            if (def.beach()) test.assertTrue(top==67 && column.getBlock(66).is(net.minecraft.world.level.block.Blocks.SAND),"Beach");
            if (def.shape().equals("rosquinha")) {
                test.assertTrue(top==-64,"Closed ring");
                test.assertTrue(generator.getBaseHeight(x+(int)(island.radius()*.7),z,Heightmap.Types.WORLD_SURFACE_WG,
                        HEIGHT,null)>100,"Missing ring");
            }
            if (def.shape().equals("lua")) test.assertTrue(column.getBlock(153).isAir(),"Solid Moon");
            SmpLandmarks.decorate(source,proto);
            if (def.hub()) test.assertTrue(top>100,"Missing stronghold ridge");
        }
        test.assertTrue(generator.getBaseColumn(-atlas.offset()+2000,0,HEIGHT,null).getBlock(62).getFluidState()
                .is(Fluids.LAVA),"Lava channel missing");
        for (var site : chart.sites().toList()) {
            var def = site.definition();
            if (def.fallenKingdom()) {
                var old = new SmpAtlas.Definition(def.id(),def.name(),def.sea(),def.preferred(),def.base(),
                        def.cave(),def.ores(),"natural",false,def.surfaceMobs(),def.caveMobs());
                var court = SmpPorts.get(site.island().biomeIndex());
                test.assertTrue(SmpTerrain.shape(old)==-32 && SmpPorts.get(-32).landmark().equals("occupied")
                        && SmpPorts.get(-31).id().equals("ilha_real") && !old.fallenKingdom()
                        && court.kind()==-60 && court.quarter()!=null && court.residents().size()==8,
                        "Old and occupied court profiles must remain separate");
                var guard = net.minecraft.world.entity.EntityType.VINDICATOR.create(test.getLevel());
                SmpEcology.reinforce(guard);
                SmpEcology.reinforce(guard);
                test.assertTrue(guard.getArmorValue()==10 && guard.getAttributeValue(
                        net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE)>=40,"Court guard reinforcement");
            }
            if (def.id().equals("ilha_dos_pequeninos")) {
                var cave=new BlockPos(site.island().x(),15,site.island().z());
                var skeleton=net.minecraft.resources.ResourceLocation.parse("minecraft:skeleton");
                var spider=net.minecraft.resources.ResourceLocation.parse("minecraft:spider");
                for (var reason:List.of(net.minecraft.world.entity.MobSpawnType.NATURAL,
                        net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION)) {
                    test.assertTrue(SmpEcology.forbidden(source,cave,reason,skeleton)
                            && !SmpEcology.forbidden(source,cave,reason,spider)
                            && SmpEcology.forbidden(source,cave.atY(70),reason,spider),"Pequeninos habitat "+reason);
                }
                test.assertTrue(!SmpEcology.forbidden(source,cave,net.minecraft.world.entity.MobSpawnType.BREEDING,
                        skeleton),"Natural spawn filter affected breeding");
            }
            if (SmpSalmoura.natural(site.island().biomeIndex()) && SmpPorts.get(site.island().biomeIndex())==null) {
                // The origin of the guitar is on the edge of the sound hole.
                var island=site.island();
                int inlandZ=island.z()+(island.biomeIndex()==SmpTerrain.GUITAR ? (int)(island.radius()*.47) : 0);
                var point = new BlockPos(island.x(),70,inlandZ);
                test.assertTrue(island.interior(point.getX(),point.getZ())>28,"No inland cave sample "+def.id());
                test.assertTrue(def.surfaceMobs().size()>=3 && def.caveMobs().size()>=3
                        && java.util.Collections.disjoint(def.surfaceMobs(),def.caveMobs()),"Habitats "+def.id());
                test.assertTrue(SmpEcology.species(source,point).equals(def.surfaceMobs())
                        && SmpEcology.species(source,point.atY(0)).equals(def.caveMobs()),"Habitat selection "+def.id());
            }
            if (!def.repeatable() && !def.hub() && !def.beach()) continue;
            var center = new net.minecraft.core.BlockPos(site.island().x(),70,site.island().z());
            test.assertTrue(SmpEcology.species(source,center).equals(def.surfaceMobs()),"Surface pool "+def.id());
            test.assertTrue(SmpEcology.species(source,center.atY(0)).equals(def.caveMobs()),
                    "Cave pool "+def.id());
            var biome = source.islandBiome(site.island());
            for (var pos : List.of(center,center.atY(0))) {
                int count=0;
                for (var category : net.minecraft.world.entity.MobCategory.values()) {
                    for (var entry : generator.getMobsAt(biome,null,category,pos).unwrap()) {
                        count++;
                        test.assertTrue(SmpEcology.species(source,pos).contains(
                                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entry.type)),def.id());
                    }
                }
                if (def.beach()) {
                    test.assertTrue(def.surfaceMobs().equals(List.of(ResourceLocation.parse("minecraft:turtle"),
                            ResourceLocation.parse("minecraft:tropical_fish"))) && def.caveMobs().isEmpty(),
                            "Unexpected beach species");
                    test.assertTrue(count == (pos.getY() > 40 ? 2 : 0), "Beach pool at " + pos);
                } else test.assertTrue(def.repeatable() ? count>0 : count==0,"Spawn count "+def.id());
            }
            var cp = new net.minecraft.world.level.ChunkPos(center);
            var chunk = new net.minecraft.world.level.chunk.ProtoChunk(cp,net.minecraft.world.level.chunk.UpgradeData.EMPTY,
                    HEIGHT,biomeRegistry,null);
            var rock = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
            var start = new net.minecraft.core.BlockPos(cp.getMinBlockX(),-60,cp.getMinBlockZ());
            var end = start.offset(15,121,15);
            for (var pos : net.minecraft.core.BlockPos.betweenClosed(start,end)) chunk.setBlockState(pos,rock,false);
            SmpEcology.ores(source,chunk);
            int found=0;
            for (var pos : net.minecraft.core.BlockPos.betweenClosed(start,end)) {
                var state = chunk.getBlockState(pos);
                if (state==rock) continue;
                found++;
                test.assertTrue(def.ores().contains(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock())),
                        "Forbidden ore "+def.id()+" "+state);
            }
            test.assertTrue(def.repeatable() ? found>0 : found==0,"Ore count "+def.id());
        }
        var summary = new StringBuilder("seed,sites,minimum_distance,profile\n");
        var detail = new StringBuilder("seed,sea,id,x,z,radius,repeatable\n");
        source.initialize(2); // Regression: a narrow bluff used to cut off the west castle.
        surveyTown(test,source.chart().town(),2);
        var mountains=new StringBuilder("seed,island,step,samples,dry,low_dry_y,max_y,x_at_max,z_at_max\n");
        for (long seed : new long[]{0, 2235, -117}) {
            source.initialize(seed);
            surveySalmoura(test,generator,seed);
            measureMountainSites(test,generator,seed,mountains);
            for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                boolean custom=SmpTerrain.custom(source,dir.getStepX()*310,dir.getStepZ()*310);
                for (int r=311;r<=604;r++) {
                    boolean next=SmpTerrain.custom(source,dir.getStepX()*r,dir.getStepZ()*r);
                    if (custom!=next) System.out.println("SMP seabed boundary seed="+seed+" "+dir+" "+(r-1)+"->"+r);
                    custom=next;
                }
                for (int radius=340;radius<=604;radius+=4) {
                    var sea=BlockPos.ZERO.relative(dir,radius);
                    var water=source.getNoiseBiome(sea.getX()>>2,15,sea.getZ()>>2,null);
                    test.assertTrue(source.oceanBiomeIds().contains(water.unwrapKey().orElseThrow().location()),
                            "Land biome on sea approach "+sea+" seed "+seed);
                }
            }
            var relief=source.chart().town().skyline.cells();
            int summit=0;
            for (int i=0;i<relief.length;i+=SmpSkyline.STRIDE) summit=Math.max(summit,relief[i]&255);
            test.assertTrue(summit>=(SmpModels.get("fort",0)==null?48:80) && relief[0]==0,
                    "Invalid capital skyline "+summit);
            System.out.println("SMP skyline seed="+seed+" summit="+(62+summit)+" bytes="+relief.length);
            verifyBeachClearance(test, generator, seed);
            surveyTown(test,source.chart().town(),seed);
            verifyTown(test, generator);
            if(SmpModels.get("fort",0)!=null) surveyTownBlocks(test,generator,seed);
        }
        Files.writeString(java.nio.file.Path.of("smp-mountains.csv"),mountains);
        for (long seed = 0; seed < 100; seed++) {
            source.initialize(seed);
            var deck = new java.util.HashSet<net.minecraft.core.BlockPos>();
            for (int i = 0; i < 9; i++) {
                var spawnPoint = SmpArrival.beach(i);
                var beach = SmpTerrain.column(source, spawnPoint.getX(), spawnPoint.getZ());
                test.assertTrue(beach.top() + 1 == spawnPoint.getY() && beach.surface() == net.minecraft.world.level.block.Blocks.SAND,
                        "Unsafe beach " + i + " seed " + seed);
                for (int attempt = 0; attempt < SmpArrival.BERTH_COUNT; attempt++) {
                    var center = SmpArrival.berth(i, attempt);
                    for (int dx = -1; dx <= 1; dx++) for (int dz = -2; dz <= 2; dz++) {
                        var p = center.offset(dx, 0, dz);
                        var dry = SmpTerrain.column(source, p.getX(), p.getZ());
                        test.assertTrue(deck.add(p) && dry.state(p.getY()) == net.minecraft.world.level.block.Blocks.AIR
                                && dry.state(p.getY() - 1) == net.minecraft.world.level.block.Blocks.SAND,
                                "Missing dry berth " + p + " seed " + seed);
                        p = SmpArrival.launchPoint(i,attempt).offset(dx,0,dz);
                        var water = SmpTerrain.column(source, p.getX(), p.getZ());
                        test.assertTrue(deck.add(p) && water.state(p.getY()) == net.minecraft.world.level.block.Blocks.AIR
                                && water.state(p.getY() - 1) == net.minecraft.world.level.block.Blocks.WATER,
                                "Blocked berth " + p + " seed " + seed);
                    }
                }
            }
            var sites = source.chart().sites().toList();
            if (seed==0) SmpSurveyMap.export(source.chart(),seed);
            test.assertTrue(sites.equals(new SmpAtlas.Chart(atlas,seed).sites().toList()),"Layout changed: "+seed);
            test.assertTrue(sites.stream().anyMatch(site -> site.definition().id().equals("ilha_do_vulcao")
                    && site.definition().sea().equals("heliotropio")
                    && SmpAtlas.SEAS.get(atlas.region(site.island().x(), site.island().z())).equals("heliotropio")),
                    "Ilha do Vulcão must be in Heliotrópio, seed " + seed);
            if (atlas.version()==2) {
                test.assertTrue(sites.stream().noneMatch(s -> s.definition().id().equals("ilha_real")),
                        "Legacy court on a new chart");
                for (var sea : java.util.List.of("larimar","heliotropio","salmoura")) {
                    boolean fallen = sea.equals("salmoura");
                    String id = fallen ? "ilha_real_dominada" : "ilha_real_"+sea;
                    var matches = sites.stream().filter(s -> s.definition().id().equals(id)).toList();
                    test.assertTrue(matches.size()==1,"Royal site count "+id+" "+matches.size());
                    var site = matches.getFirst();
                    var island = site.island();
                    test.assertTrue(site.definition().sea().equals(sea) && island.radius()>=1000
                            && site.definition().ores().isEmpty() && site.definition().fallenKingdom()==fallen
                            && (!fallen || Math.abs(island.x())>=35000), "Royal placement "+id+" seed "+seed);
                    System.out.println("SMP royal "+id+" seed="+seed+" x="+island.x()+" z="+island.z()+" radius="+island.radius());
                }
                int clear=Integer.MAX_VALUE;
                for (int a=0; a<sites.size(); a++) {
                    var site=sites.get(a);
                    var i=site.island();
                    var def=site.definition();
                    if (def.beach() || def.hub()) continue;
                    var district=SmpPorts.get(i.biomeIndex());
                    if(district!=null && district.coastSetback()>0) {
                        int tx=district.centerX(i),tz=district.centerZ(i);
                        int edge=tz+district.coastSetback();
                        test.assertTrue(i.interior(tx,edge)>0 && i.interior(tx,edge+1)<=0,
                                "Coast not aligned "+def.id()+" seed "+seed);
                        for(int dx=-56;dx<=56;dx+=14) {
                            test.assertTrue(i.interior(tx+dx,tz+24)>=10 && i.interior(tx+dx,tz-75)>=15,
                                    "Settlement outside terrace "+def.id()+" seed "+seed);
                        }
                        test.assertTrue(source.layout().cellAt(tx,tz).equals(i)
                                && SmpMarket.localCounter(i).equals(new BlockPos(tx+district.market().get(0),district.floor()-district.depth()+district.market().get(1),tz+district.market().get(2))),
                                "Detached market "+def.id()+" seed "+seed);
                    }
                    if (!java.util.Set.of("ilha_da_preguica","ilha_coco","ilha_do_queijo","ilha_movel").contains(def.id()))
                        test.assertTrue(i.radius()>=500 && i.radius()<=1450,"Wrong radius "+def.id());
                    int reach=(int)i.radius()+150;
                    for (int sign : new int[]{-1,1}) {
                        test.assertTrue(atlas.region(i.x(),i.z()+sign*reach)==i.climate()
                                && atlas.region(i.x()+sign*reach,i.z())==i.climate(),"Cross-sea footprint "+def.id());
                    }
                    if (atlas.realm(i.x())==0) {
                        test.assertTrue(Math.abs(i.x())+reach<=atlas.extent() && Math.abs(i.z())+reach<=atlas.extent()
                                && SeaBarriers.distance(i.z(),atlas.barrier())>=reach+SeaBarriers.HALF_WIDTH+SeaBarriers.COAST_CLEARANCE,
                                "Boundary overlap "+def.id());
                    }
                    for (int b=0; b<a; b++) {
                        var other=sites.get(b).island();
                        int gap=(int)(Math.hypot(i.x()-other.x(),i.z()-other.z())-reach-other.radius()-150);
                        clear=Math.min(clear,gap);
                        test.assertTrue(gap>=1000,"Narrow channel "+def.id()+" "+sites.get(b).definition().id()+" "+gap);
                    }
                }
                System.out.println("SMP v2 seed="+seed+" guaranteed channel="+clear);
            }
            int minimum = Integer.MAX_VALUE;
            String closest = "";
            for (var def : atlas.islands()) {
                var matches = sites.stream().filter(t -> t.definition()==def).map(SmpAtlas.Site::island).toList();
                test.assertTrue(def.repeatable() ? matches.size() >= 2 : matches.size()==(def.beach()?4:1),
                        "Occurrence count: "+def.id()+" seed "+seed);
                if (def.repeatable()) test.assertTrue(!def.ores().isEmpty() && !def.surfaceMobs().isEmpty()
                        && !def.caveMobs().isEmpty(),"Missing profile: "+def.id());
                for (var island : matches) {
                    int x=island.x(), z=island.z();
                    // The lagoon at the centre of a large annulus is open water.
                    int landX = island.biomeIndex()==SmpTerrain.RING ? x+(int)(island.radius()*.7) : x;
                    test.assertTrue(source.layout().cellAt(landX,z).equals(island),"Wrong owner "+def.id()+" seed "+seed);
                    if (landX!=x) {
                        test.assertTrue(island.interior(landX,z)>0 && island.interior(x,z)<0,"Broken annulus "+def.id());
                        test.assertTrue(source.layout().cellAt(2*x-landX,z).equals(island),"Missing western rim "+def.id());
                    }
                    test.assertTrue(SmpAtlas.SEAS.get(atlas.region(x,z)).equals(def.sea()),"Wrong region "+def.id());
                    if (seed<3) detail.append(seed+","+def.sea()+","+def.id()+","+x+","+z+","+island.radius()+","+def.repeatable()+"\n");
                    if (!def.repeatable()) continue;
                    for (var other : matches) {
                        if (other==island) continue;
                        int distance=(int)Math.hypot(x-other.x(),z-other.z());
                        if (distance<minimum) { minimum=distance; closest=def.id(); }
                    }
                }
            }
            test.assertTrue(minimum>=3000,"Nearby copies "+closest+" seed "+seed+" distance "+minimum);
            summary.append(seed+","+sites.size()+","+minimum+","+closest+"\n");
        }
        java.nio.file.Files.writeString(java.nio.file.Path.of("smp-layout.csv"),detail);
        java.nio.file.Files.writeString(java.nio.file.Path.of("smp-separation.csv"),summary);
        test.succeed();
    }

    @GameTest(template = "natural_world_test")
    public static void classicChart(GameTestHelper test) {
        var chart = new NaturalIslands(1, true);
        var otherSeed = new NaturalIslands(-7729, true);
        int inner = 0;
        int outer = 0;
        for (int cz = -20; cz <= 20; cz++) {
            for (int cx = -20; cx <= 20; cx++) {
                var old = IslandMath.getCachedIslandData(cx, cz);
                var island = chart.cell(cx, cz);
                test.assertTrue(old.isValid == island.occupied(), "Island validity changed at " + cx + "," + cz);
                test.assertTrue(old.centerX == island.x() && old.centerZ == island.z(), "Island coordinates changed");
                test.assertTrue(old.islandDiameter == 2 * island.radius(), "Island diameter changed");
                if (!island.occupied()) continue;
                test.assertTrue(chart.cellAt(island.x(), island.z()).equals(island), "Island lost ownership of its center");
                var same = otherSeed.cell(cx, cz);
                test.assertTrue(same.x() == island.x() && same.z() == island.z() && same.radius() == island.radius(),
                        "Terrain seed moved a charted island");
                boolean salmoura = Math.abs(island.z()) <= 2000;
                int stride = salmoura ? 2 : 3;
                test.assertTrue(cx % stride == 0 && cz % stride == 0, "Invalid sea spacing");
                test.assertTrue(island.radius() * 2 >= (salmoura ? 250 : 400), "Base island diameter too small");
                if (salmoura) inner++;
                else outer++;
            }
        }
        test.assertTrue(inner > 0 && outer > 0, "Both navigation grids must be present");
        test.succeed();
    }

    @GameTest(template = "natural_world_test")
    public static void coastalTerrainAndBiomes(GameTestHelper test) throws IOException {
        var registries = test.getLevel().registryAccess();
        var key = ResourceKey.create(Registries.WORLD_PRESET,
                ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "natural_islands"));
        var preset = registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(key).value();
        var generator = (NaturalChunkGenerator) preset.createWorldDimensions().overworld();
        test.assertTrue(generator.usesCoastalSettings(), "The new world preset did not select coastal terrain");
        var source = generator.naturalBiomes();
        test.assertTrue(!SmpKingdom.contains(source, BlockPos.ZERO), "SMP protections in Natural preset");
        var report = new NaturalBiomeMapReport();
        int allDryCaves = 0;
        for (long seed : new long[]{1L, 486957L, -192004481L}) {
            source.initialize(seed);
            var random = RandomState.create(generator.generatorSettings().value(), registries.lookupOrThrow(Registries.NOISE), seed);
            var island = source.layout().cell(0, 0);
            var spawn = generator.findSpawn(HEIGHT, random);
            test.assertTrue(spawn != null, "No dry land where the player can spawn for seed " + seed);
            int x = spawn.getX();
            int z = spawn.getZ();
            var center = generator.getBaseColumn(x, z, HEIGHT, random);
            int top = spawn.getY() - 1;
            test.assertTrue(top >= NaturalIslands.SEA_LEVEL && top <= NaturalIslands.MAX_BUILD_Y,
                    "Spawn is outside the dry land for seed " + seed + " (Y=" + top + ")");
            test.assertTrue(center.getBlock(top).blocksMotion(), "The surface height disagrees with the noise column");
            var ocean = generator.getBaseColumn(-3, -3, HEIGHT, random);
            test.assertTrue(ocean.getBlock(62).getFluidState().is(Fluids.WATER), "Vanilla sea level is not Y=62");
            test.assertTrue(ocean.getBlock(63).isAir(), "Water exceeded sea level");
            if (seed == 1) {
                var coastalColumn = generator.getBaseColumn(-900, -860, HEIGHT, random);
                test.assertTrue(!coastalColumn.getBlock(63).blocksMotion(),
                        "Aquifer pressure raised the ocean biome above the waterline");
            }
            var expected = source.getNoiseBiome(x >> 2, top >> 2, z >> 2, random.sampler());
            int land = 0;
            int caves = 0;
            int floodedCaves = 0;
            int low = top;
            int high = top;
            for (int offset = -96; offset <= 96; offset += 8) {
                int sx = x + offset;
                int y = generator.getBaseHeight(sx, z, Heightmap.Types.OCEAN_FLOOR_WG, HEIGHT, random) - 1;
                if (y < NaturalIslands.SEA_LEVEL) continue;
                low = Math.min(low, y);
                high = Math.max(high, y);
                land++;
                test.assertTrue(source.getNoiseBiome(sx >> 2, y >> 2, z >> 2, random.sampler()).equals(expected),
                        "Another biome reached emergent land");
                test.assertTrue(source.getNoiseBiome(sx >> 2, -12, z >> 2, random.sampler()).equals(expected),
                        "Island gained a second biome underground");
                var column = generator.getBaseColumn(sx, z, HEIGHT, random);
                for (int cy = -40; cy < y - 12; cy++) {
                    if (column.getBlock(cy).isAir()) caves++;
                    if (column.getBlock(cy).getFluidState().is(Fluids.WATER)) floodedCaves++;
                }
            }
            test.assertTrue(land > 0, "Spawn cross-section lacks dry terrain");
            for (int dz : new int[]{-48, 48}) {
                for (int dx = -84; dx <= 84; dx += 12) {
                    var column = generator.getBaseColumn(x + dx, z + dz, HEIGHT, random);
                    int roof = generator.getBaseHeight(x + dx, z + dz, Heightmap.Types.OCEAN_FLOOR_WG, HEIGHT, random);
                    if (roof <= NaturalIslands.SEA_LEVEL) continue;
                    for (int cy = -45; cy < roof - 14; cy++) {
                        if (column.getBlock(cy).isAir()) caves++;
                        if (column.getBlock(cy).getFluidState().is(Fluids.WATER)) floodedCaves++;
                    }
                }
            }
            allDryCaves += caves;
            report.add(seed, generator, random, registries, caves, floodedCaves, low, high, test);
            test.assertTrue(source.layout().cellAt(-1, -1).equals(source.layout().cell(-1, -1)),
                    "Negative coordinates entered the wrong cell");
            test.assertTrue(new NaturalIslands(seed, true).cell(0, 0).equals(island),
                    "Island generation depends on query order");
        }
        report.write(test);
        test.assertTrue(allDryCaves > 20, "No dry noise caves found across three seeds");
        test.succeed();
    }

    @GameTest(template = "natural_world_test")
    public static void seaBarriers(GameTestHelper test) {
        var registries = test.getLevel().registryAccess();
        var key = ResourceKey.create(Registries.WORLD_PRESET,
                ResourceLocation.fromNamespaceAndPath(tpirateswg.MODID, "natural_islands"));
        var generator = (NaturalChunkGenerator) registries.registryOrThrow(Registries.WORLD_PRESET)
                .getHolderOrThrow(key).value().createWorldDimensions().overworld();
        test.assertTrue(generator.hasSeaBarriers(), "The natural world preset must include both seawalls");
        generator.naturalBiomes().initialize(32141);
        var random = RandomState.create(generator.generatorSettings().value(),
                registries.lookupOrThrow(Registries.NOISE), 32141);
        int sea = generator.getSeaLevel();
        for (int z : new int[]{SeaBarriers.NORTH, SeaBarriers.SOUTH}) {
            var crest = generator.getBaseColumn(240, z, HEIGHT, random);
            test.assertTrue(crest.getBlock(sea + 150).blocksMotion(), "Missing wall crest at Z=" + z);
            for (int x : new int[]{-45, 0, 45}) {
                for (int dz : new int[]{-74, -16, 0, 16, 74}) {
                    var column = generator.getBaseColumn(x, z + dz, HEIGHT, random);
                    test.assertTrue(column.getBlock(sea).isAir() && column.getBlock(sea + 60).isAir(),
                            "Blocked seawall passage at X=" + x + ", Z=" + (z + dz));
                }
            }
            var arch = generator.getBaseColumn(0, z, HEIGHT, random);
            var jamb = generator.getBaseColumn(46, z, HEIGHT, random);
            test.assertTrue(arch.getBlock(sea + 129).blocksMotion() && jamb.getBlock(sea + 60).blocksMotion(),
                    "The legacy arch outline is missing");
            for (int side : new int[]{-1, 1}) {
                var buffer = generator.getBaseColumn(-970, z + side * 85, HEIGHT, random);
                test.assertTrue(!buffer.getBlock(sea - 1).blocksMotion() && buffer.getBlock(sea).isAir(),
                        "The seawall joined land across its water lane");
            }
        }
        test.succeed();
    }

    @GameTest(template = "natural_world_test", timeoutTicks = 200)
    public static void generatedWorldFromStudioDatapack(GameTestHelper test) {
        String integration = System.getProperty("tpirateswg.integration", "");
        if (integration.isEmpty()) {
            test.succeed();
            return;
        }
        var level = test.getLevel();
        if ("coastal".equals(integration)) {
            testGeneratedCoast(test);
            return;
        }
        if ("legacy".equals(integration)) {
            test.assertTrue(level.getChunkSource().getGenerator() instanceof PiratesChunkGenerator,
                    "Legacy save lost its original chunk generator");
            var chunk = level.getChunk(0, 0);
            test.assertTrue(chunk.getBlockState(new net.minecraft.core.BlockPos(8, 192, 8)).getFluidState().is(Fluids.WATER),
                    "The legacy ocean changed");
            test.succeed();
            return;
        }
        test.assertTrue(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator,
                "Integration world did not load the natural generator");
        // GameTests run on the server thread, where loading the test chunk is safe.
        var island = level.getChunk(502 >> 4, 503 >> 4);
        int top = island.getHeight(Heightmap.Types.OCEAN_FLOOR, 502 & 15, 503 & 15);
        test.assertTrue(top == 203, "Studio summit in the generated chunk differs from Y=203: " + top);
        var ocean = level.getChunk(-3 >> 4, -3 >> 4);
        var waterline = new net.minecraft.core.BlockPos(-3, 62, -3);
        var surface = ocean.getBlockState(waterline);
        boolean ice = surface.is(net.minecraft.world.level.block.Blocks.ICE)
                || surface.is(net.minecraft.world.level.block.Blocks.PACKED_ICE)
                || surface.is(net.minecraft.world.level.block.Blocks.BLUE_ICE);
        test.assertTrue(ice || surface.getFluidState().is(Fluids.WATER), "No ocean surface at Y=62");
        test.assertTrue(level.getSeaLevel() == 63 && ocean.getFluidState(waterline.above()).isEmpty(),
                "Water exceeded vanilla sea level");
        var expectedBiome = ResourceKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath("tpirateswg_studio", "qa_enseada"));
        var summit = new net.minecraft.core.BlockPos(502, 203, 503);
        test.assertTrue(level.getBiome(summit).is(expectedBiome), "The generated surface lost the Studio biome");
        test.assertTrue(level.getBiome(summit.atY(-32)).is(expectedBiome), "The generated cave lost the Studio biome");
        test.assertTrue(level.getSharedSpawnPos().getY() > NaturalIslands.SEA_LEVEL, "Integration spawn is under water");
        var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var portal = structures.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE,
                ResourceLocation.withDefaultNamespace("ruined_portal")));
        var chunks = level.getChunkSource();
        var set = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)
                .get(ResourceLocation.fromNamespaceAndPath("tpirateswg_studio", "qa_portals"));
        test.assertTrue(set != null, "Integration datapack is missing its portal structure set");
        var placement = (net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement) set.placement();
        var state = chunks.getGeneratorState();
        var pos = placement.getPotentialStructureChunk(state.getLevelSeed(), 32, 32);
        var candidate = level.getChunk(pos.x, pos.z);
        // GameTestServer disables structure generation in WorldOptions. Run the same
        // structure-start step on its real chunk and notify vanilla's locate index.
        chunks.getGenerator().createStructures(level.registryAccess(), state, level.structureManager(),
                candidate, level.getServer().getStructureManager());
        test.assertTrue(candidate.getStartForStructure(portal.value()) != null, "No portal start in the integration chunk");
        level.onStructureStartsAvailable(candidate);
        var found = chunks.getGenerator().findNearestMapStructure(level,
                net.minecraft.core.HolderSet.direct(portal), pos.getMiddleBlockPosition(90), 1, false);
        test.assertTrue(found != null, "The locate search did not find the integration portal");
        var located = found.getFirst();
        var structureChunk = level.getChunk(located);
        test.assertTrue(structureChunk.getStartForStructure(portal.value()) != null,
                "The located chunk did not retain its structure start");
        test.succeed();
    }

    private static void testGeneratedCoast(GameTestHelper test) {
        var level = test.getLevel();
        test.assertTrue(level.getChunkSource().getGenerator() instanceof NaturalChunkGenerator,
                "The integration level did not use the island generator");
        var generator = (NaturalChunkGenerator) level.getChunkSource().getGenerator();
        test.assertTrue(generator.usesCoastalSettings(), "The integration level did not use coastal settings");
        var source = generator.naturalBiomes();
        var origin = source.layout().cell(0, 0);
        var expected = source.islandBiome(origin.x(), origin.z());
        var pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        int land = 0;
        int oceanFloor = 0;
        for (int dz : new int[]{-224, -144, -64, 0, 64, 144, 224}) {
            for (int dx : new int[]{-224, -144, -64, 0, 64, 144, 224}) {
                if (dx != 0 && dz != 0 && Math.abs(dx) != Math.abs(dz)) continue;
                // GameTests run on the server thread. Decorations and carvers run normally for these chunks.
                var chunk = level.getChunk((origin.x() + dx) >> 4, (origin.z() + dz) >> 4);
                for (int lz = 0; lz < 16; lz++) {
                    for (int lx = 0; lx < 16; lx++) {
                        int x = chunk.getPos().getBlockX(lx);
                        int z = chunk.getPos().getBlockZ(lz);
                        int y = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, lx, lz);
                        if (y < generator.getSeaLevel()) {
                            oceanFloor++;
                            continue;
                        }
                        var block = chunk.getBlockState(pos.set(x, y, z));
                        if (block.is(net.minecraft.tags.BlockTags.ICE) || block.is(net.minecraft.tags.BlockTags.LOGS)
                                || block.is(net.minecraft.tags.BlockTags.LEAVES)
                                || block.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK)) continue;
                        land++;
                        test.assertTrue(level.getBiome(pos.set(x, y + 1, z)).equals(expected),
                                "Surface column changed biomes at " + pos);
                        test.assertTrue(level.getBiome(pos.set(x, -24, z)).equals(expected),
                                "Cave column changed biomes at " + pos);
                    }
                }
            }
        }
        test.assertTrue(land >= 1024 && oceanFloor >= 256, "Generated chunk audit missed the shoreline");
        com.mojang.logging.LogUtils.getLogger().warn("Coastal chunk audit: {} dry columns, {} submerged columns", land, oceanFloor);
        testLogPose(test, origin);
        test.succeed();
    }

    private static void testLogPose(GameTestHelper test, NaturalIslands.Island origin) {
        var level = test.getLevel();
        var navigation = new IslandNavigation(level);
        var home = navigation.island(origin.cellX(), origin.cellZ());
        var ground = navigation.destination(home);
        test.assertTrue(ground != null, "The charted origin has no dry destination");
        var chunk = level.getChunk(ground);
        int groundY = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, ground.getX() & 15, ground.getZ() & 15);
        var shore = ground.atY(groundY);
        var feet = shore.above();
        var sandBefore = level.getBlockState(shore);
        var feetBefore = level.getBlockState(feet);
        level.setBlockAndUpdate(shore, net.minecraft.world.level.block.Blocks.SAND.defaultBlockState());

        var player = test.makeMockPlayer(net.minecraft.world.level.GameType.CREATIVE);
        double x = shore.getX() + .5, z = shore.getZ() + .5;
        player.setPos(x, feet.getY(), z);
        var salmoura = ModRegistries.LOGUE_POSE.get().getDefaultInstance();
        var larimar = ModRegistries.LOGUE_POSE_LARIMAR.get().getDefaultInstance();
        var triple = ModRegistries.TRIPLE_POSE_SALMOURA.get().getDefaultInstance();

        try {
            player.setOnGround(false);
            test.assertTrue(!tickPose(level, player, salmoura).contains("RechargeStart"), "Flying over dry land started recording");
            player.setOnGround(true);
            level.setBlockAndUpdate(feet, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
            test.assertTrue(!tickPose(level, player, salmoura).contains("RechargeStart"), "Water contact started the Log Pose");
            level.setBlockAndUpdate(feet, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            var state = tickPose(level, player, salmoura);
            test.assertTrue(state.contains("RechargeStart") && state.getInt("RecordingCx") == home.cellX()
                    && state.getInt("RecordingCz") == home.cellZ(), "Touching the beach did not start the Log Pose immediately");
            test.assertTrue(!tickPose(level, player, larimar).contains("RechargeStart"), "A Larimar pose accepted a Salmoura island");

            var tripleState = tickPose(level, player, triple);
            test.assertTrue(tripleState.contains("RechargeStart"), "The triple pose did not start its shared recording");
            verifyPoseRoutes(test, navigation, tripleState, LogPoseSea.SALMOURA, 3);
            verifyPoseRoutes(test, navigation, tickPose(level, player, larimar), LogPoseSea.LARIMAR, 1);
            verifyPoseRoutes(test, navigation, tickPose(level, player, ModRegistries.TRIPLE_POSE_HELIOTROPIO.get().getDefaultInstance()),
                    LogPoseSea.HELIOTROPIO, 3);

            long start = state.getLong("RechargeStart");
            level.setBlockAndUpdate(feet, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
            test.assertTrue(tickPose(level, player, salmoura).getLong("RechargeStart") == start, "Water inside the island interrupted recording");
            player.setPos(x, Math.min(0, feet.getY() - 4), z);
            test.assertTrue(tickPose(level, player, salmoura).getLong("RechargeStart") == start, "The subterranean field interrupted recording");
            player.setOnGround(false);
            player.setPos(x, feet.getY() + 400, z);
            test.assertTrue(tickPose(level, player, salmoura).getLong("RechargeStart") == start, "The 400-block altitude boundary interrupted recording");
            player.setPos(x, feet.getY() + 401, z);
            var paused = tickPose(level, player, salmoura);
            test.assertTrue(!paused.contains("RechargeStart") && paused.contains("PauseTick"), "The Log Pose kept recording beyond the altitude limit");
            player.setPos(x, feet.getY() + 300, z);
            test.assertTrue(tickPose(level, player, salmoura).contains("RechargeStart"), "The timer did not resume inside the same magnetic field");
            player.setPos(origin.x() + 680.5, level.getSeaLevel(), origin.z() + .5);
            test.assertTrue(tickPose(level, player, triple).contains("PauseTick"), "Leaving the island did not pause all three heads");

            player.setPos(x, feet.getY(), z);
            state = tickPose(level, player, salmoura);
            state.putLong("RechargeDuration", 0);
            salmoura.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.of(state));
            state = tickPose(level, player, salmoura);
            test.assertTrue(state.getLongArray("Visited").length == 1 && state.contains("TargetCellX"),
                    "The completed Log Pose did not remember the island and open a new route");
            verifyPoseRoutes(test, navigation, state, LogPoseSea.SALMOURA, 1);
            var target = navigation.island(state.getInt("TargetCellX"), state.getInt("TargetCellZ"));
            var tracker = salmoura.get(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER);
            test.assertTrue(!home.equals(target) && tracker != null && tracker.target().orElseThrow().pos().equals(navigation.destination(target)),
                    "The next destination was not dry terrain");

            var boat = net.minecraft.world.entity.EntityType.BOAT.create(level);
            boat.setPos(x + .8, shore.getY() + .5, z);
            player.setPos(x + .8, feet.getY(), z);
            test.assertTrue(player.startRiding(boat, true), "The docking fixture could not seat its player");
            try {
                var dockedSingle = ModRegistries.LOGUE_POSE.get().getDefaultInstance();
                var dockedTriple = ModRegistries.TRIPLE_POSE_SALMOURA.get().getDefaultInstance();
                test.assertTrue(!tickPose(level, player, dockedSingle).contains("RechargeStart"), "Boat contact started an ordinary Log Pose");
                var docked = tickPose(level, player, dockedTriple);
                test.assertTrue(docked.contains("RechargeStart"), "Docking at land did not start the three heads");
                verifyPoseRoutes(test, navigation, docked, LogPoseSea.SALMOURA, 3);
            } finally {
                player.stopRiding();
            }
        } finally {
            level.setBlockAndUpdate(feet, feetBefore);
            level.setBlockAndUpdate(shore, sandBefore);
        }
    }

    private static net.minecraft.nbt.CompoundTag tickPose(net.minecraft.server.level.ServerLevel level,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.item.ItemStack stack) {
        ((LoguePoseItem) stack.getItem()).inventoryTick(stack, level, player, 0, true);
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
    }

    private static void verifyPoseRoutes(GameTestHelper test, IslandNavigation navigation, net.minecraft.nbt.CompoundTag state,
                                         LogPoseSea sea, int count) {
        var targets = state.getList(LoguePoseItem.DESTINATIONS, net.minecraft.nbt.Tag.TAG_COMPOUND);
        test.assertTrue(targets.size() == count, "Wrong number of destinations for " + sea);
        var cells = new java.util.HashSet<Long>();
        for (int i = 0; i < targets.size(); i++) {
            var target = targets.getCompound(i);
            var island = navigation.island(target.getInt("CellX"), target.getInt("CellZ"));
            test.assertTrue(island != null && sea.contains(island.z()), "A needle pointed outside its own sea");
            test.assertTrue(cells.add(NaturalIslands.key(island.cellX(), island.cellZ())), "Two heads pointed to the same island");
            test.assertTrue(target.getInt("Instability") >= 0 && target.getInt("Instability") <= 3, "Invalid needle tremor value");
        }
    }

    @GameTest(template = "natural_world_test")
    public static void exactSculptedColumns(GameTestHelper test) throws IOException {
        var registries = test.getLevel().registryAccess();
        var plains = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        var ocean = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.DEEP_OCEAN);
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(new DeflaterOutputStream(bytes))) {
            for (int z = 0; z < 1000; z++) {
                for (int x = 0; x < 1000; x++) {
                    out.writeShort(z == 503 && x == 502 ? 319 : z == 503 && x == 503 ? 63
                            : z == 503 && x == 504 ? 62 : 26);
                }
            }
        }
        var encoded = new JsonArray();
        encoded.add(Base64.getEncoder().encodeToString(bytes.toByteArray()));
        var heights = SculptedIsland.Heights.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
        List<Holder<Biome>> pool = List.of(plains);
        var source = new NaturalBiomeSource(List.of(ocean, ocean, ocean, ocean, ocean),
                List.of(pool, pool, pool, pool, pool), List.of(new SculptedIsland(-1, 0, plains, heights, Optional.empty())));
        var base = registries.registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD);
        var generator = new NaturalChunkGenerator(source, base);
        source.initialize(123);
        var random = RandomState.create(generator.generatorSettings().value(), registries.lookupOrThrow(Registries.NOISE), 123);
        for (int x = -498; x <= -496; x++) {
            int expected = x == -498 ? 319 : x == -497 ? 63 : 62;
            test.assertTrue(generator.getBaseHeight(x, 503, Heightmap.Types.OCEAN_FLOOR_WG, HEIGHT, random) - 1 == expected,
                    "Sculpted column missed target " + expected + " at x=" + x);
            test.assertTrue(source.getNoiseBiome(x >> 2, -12, 503 >> 2, random.sampler()).equals(plains),
                    "Sculpted biomes differ from the assigned biome");
        }
        test.assertTrue(source.sculptureAt(502, 503) == null, "The sculpture escaped its selected cell");
        test.succeed();
    }
}
