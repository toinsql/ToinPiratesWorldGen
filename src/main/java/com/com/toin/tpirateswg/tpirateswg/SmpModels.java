package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.fml.loading.FMLPaths;

/** Read only the private, preflighted visual palette. No block entity data or executable packs. */
final class SmpModels {
    record Cell(int x, int y, int z, BlockState state) {}
    record Companion(String name,int x,int y,int z) {}
    /**
     * Um modelo guarda um numero por bloco e a lista de blocos diferentes. As quatro viradas usam a mesma lista de posicoes, e o vetor de
     * Cell que o resto do codigo le e montado na hora e solto quando falta memoria.
     */
    static final class Model {
        private final int width, length, turn;
        private final int[] at, terrain, rows;
        private final char[] id;
        private final BlockState[] states;
        private final Companion[][] variants;
        private java.lang.ref.SoftReference<Cell[]> open;

        Model(int width,int length,Cell[] cells) { this(width,length,cells,null,null,new Companion[][]{new Companion[0]}); }

        Model(int width,int length,Cell[] cells,int[] terrain,int[] rows,Companion[][] variants) {
            this.width=width; this.length=length; this.terrain=terrain; this.rows=rows; this.variants=variants; turn=0;
            at=new int[cells.length]; id=new char[cells.length];
            var seen=new it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap<BlockState>(); seen.defaultReturnValue(-1);
            var kinds=new java.util.ArrayList<BlockState>();
            for(int n=0;n<cells.length;n++) {
                var c=cells[n]; int x=c.x+128, y=c.y+512, z=c.z+128;
                if((x&~1023)!=0 || (y&~2047)!=0 || (z&~1023)!=0) throw new IllegalArgumentException("Model cell out of range "+c);
                int k=seen.getInt(c.state);
                if(k<0) { k=kinds.size(); if(k>65535) throw new IllegalArgumentException("Model palette"); seen.put(c.state,k); kinds.add(c.state); }
                at[n]=x|z<<10|y<<20; id[n]=(char)k;
            }
            states=kinds.toArray(BlockState[]::new);
        }

        private Model(Model from) {
            width=from.length; length=from.width; turn=from.turn+1; at=from.at; id=from.id; terrain=null; rows=null; variants=new Companion[][]{new Companion[0]};
            states=new BlockState[from.states.length];
            for(int n=0;n<states.length;n++) states[n]=from.states[n].rotate(Rotation.CLOCKWISE_90);
        }

        int width() { return width; }
        int length() { return length; }
        int[] terrain() { return terrain; }
        int[] rows() { return rows; }
        Companion[][] variants() { return variants; }

        // Medidas antes da virada: nas viradas impares largura e comprimento trocam.
        private int x(int p) { int x=(p&1023)-128, z=(p>>>10&1023)-128; return switch(turn) { case 0 -> x; case 1 -> width-1-z; case 2 -> width-1-x; default -> z; }; }
        private int z(int p) { int x=(p&1023)-128, z=(p>>>10&1023)-128; return switch(turn) { case 0 -> z; case 1 -> x; case 2 -> length-1-z; default -> length-1-x; }; }
        private static int y(int p) { return (p>>>20)-512; }

        Cell[] cells() {
            var held=open; var got=held==null?null:held.get();
            if(got!=null) return got;
            got=new Cell[at.length];
            for(int n=0;n<got.length;n++) got[n]=new Cell(x(at[n]),y(at[n]),z(at[n]),states[id[n]]);
            open=new java.lang.ref.SoftReference<>(got);
            return got;
        }

        Companion[] companions(long salt) {
            return variants[Math.floorMod(salt,variants.length)];
        }
        int heightAt(int dx,int dz) {
            int u=Math.clamp(dx+width/2,0,width-1);
            int v=Math.clamp(dz+length/2,0,length-1);
            return terrain[v*width+u];
        }
        // Widen a triangular filter along the boundary as the terrain recedes.
        // A clamped lookup alone projects each stair step into a long straight ridge.
        double edgeHeight(int dx,int dz,int distance) {
            int r=Math.min(20,distance);
            int sum=0;
            for(int n=-r;n<=r;n++) {
                int x=Math.clamp(dx+width/2+n,0,width-1);
                int z=Math.clamp(dz+length/2+n,0,length-1);
                sum+=terrain[z*width+x]*(r+1-Math.abs(n));
            }
            return sum/((r+1.)*(r+1.));
        }
        Model clockwise() { return turn==3 ? rebuilt() : new Model(this); }
        private Model rebuilt() { return new Model(new Model(width,length,cells())); }
    }

    static final class Placement {
        final Model model;
        final int x, y, z;
        Placement(Model model, int x, int y, int z) {
            this.model=model;
            this.x=x-model.width/2;
            this.y=y;
            this.z=z-model.length/2;
        }

        void draw(ChunkAccess chunk, BlockPos.MutableBlockPos pos) {
            int u=chunk.getPos().getMinBlockX()-x, v=chunk.getPos().getMinBlockZ()-z;
            if (u>=model.width || v>=model.length || u<=-16 || v<=-16) return;
            int first=model.rows==null?0:model.rows[Math.max(0,v)];
            int end=model.rows==null?model.at.length:model.rows[Math.min(model.length,v+16)];
            for (int n=first;n<end;n++) {
                int p=model.at[n], cx=model.x(p), cz=model.z(p);
                if (cx<u || cx>=u+16 || cz<v || cz>=v+16) continue;
                chunk.setBlockState(pos.set(x+cx,y+Model.y(p),z+cz),model.states[model.id[n]],false);
            }
        }
    }

    // One immutable snapshot per server process. Rotate states before placement, never by hand.
    private static final Map<String, Model[]> LIBRARY = load("reino");
    private static final class Salmoura {
        static final Map<String, Model[]> MODELS = load("salmoura");
    }

    private static final class Fish {
        static final Map<String, Model[]> MODELS = loadFish();
    }
    private static final class Dojo {
        static final Map<String, Model[]> MODELS = load("ilha_dos_espadachins");
    }
    private static final class Naval {
        static final Map<String, Model[]> MODELS = load("ilha_dos_homens");
    }
    private static final class Lighthouse {
        static final Map<String, Model[]> MODELS = load("ilha_do_farol");
    }
    private static final class Descobertas01 {
        static final Map<String, Model[]> MODELS = load("ilha_01_descobertas");
    }
    private static final class Circus {
        static final Map<String, Model[]> MODELS = load("ilha_do_circo");
    }

    private static final Map<String,java.lang.ref.SoftReference<Map<String,Model[]>>> FLASH = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String,java.lang.ref.SoftReference<Map<String,Model[]>>> OUTER = new java.util.concurrent.ConcurrentHashMap<>();

    /** Acervo por ilha: fica guardado enquanto houver memória e é relido do JAR se o jogo precisar dela. */
    private static Map<String,Model[]> shelf(Map<String,java.lang.ref.SoftReference<Map<String,Model[]>>> cache,String library) {
        var held=cache.get(library);
        var models=held==null?null:held.get();
        if(models!=null)return models;
        var out=new Object(){ Map<String,Model[]> value; };
        cache.compute(library,(key,old)->{
            out.value=old==null?null:old.get();
            if(out.value!=null)return old;
            out.value=load(key);
            return new java.lang.ref.SoftReference<>(out.value);
        });
        return out.value;
    }

    static Model outer(String library,String name,int turn) {
        if(library==null || name==null)return null;
        var variants=shelf(OUTER,library).get(name);
        return variants==null?null:variants[Math.floorMod(turn,4)];
    }

    static Model flash(String id,String name,int turn) {
        var ilha01=Descobertas01.MODELS.get(id+"_descoberta_"+name);
        if(ilha01!=null)return ilha01[Math.floorMod(turn,4)];
        var variants=shelf(FLASH,id+"_flash").get(name);
        return variants==null?null:variants[Math.floorMod(turn,4)];
    }

    static Model coastal(String name, int turns) {
        if (SmpWomenOrchard.RANGE.equals(name)) return SmpWomenOrchard.range();
        if (SmpCircusPavilion.NAME.equals(name)) {
            var models = Circus.MODELS.get(name);
            return models == null ? null : models[Math.floorMod(turns, 4)];
        }
        if(name!=null && (name.equals("ilha_do_farol_torre") || name.equals("ilha_do_farol_refugio"))) {
            var models=Lighthouse.MODELS.get(name);
            return models==null ? null : models[Math.floorMod(turns,4)];
        }
        if(name!=null && name.startsWith("ilha_dos_homens_")) {
            var models=Naval.MODELS.get(name);
            return models==null ? null : models[Math.floorMod(turns,4)];
        }
        if(name!=null && name.startsWith("ilha_dos_espadachins_") && !name.equals("ilha_dos_espadachins_dojo")) {
            var models=Dojo.MODELS.get(name);
            return models==null ? null : models[Math.floorMod(turns,4)];
        }
        var rotations = (name!=null && name.startsWith("ilha_dos_peixes_") ? Fish.MODELS : Salmoura.MODELS).get(name);
        return rotations == null ? null : rotations[Math.floorMod(turns, 4)];
    }

    private static Map<String, Model[]> loadFish() {
        var models=new HashMap<>(load("ilha_dos_peixes"));
        models.putAll(load("ilha_dos_peixes_cabanas"));
        return Map.copyOf(models);
    }

    static Model get(String name, int turns) {
        var rotations=LIBRARY.get(name);
        return rotations==null ? null : rotations[Math.floorMod(turns,4)];
    }

    private static final class Baratie {
        static final Map<String, Model[]> MODELS = load(SmpBaratie.ID);
    }

    static Model baratie(int turns) {
        var models = Baratie.MODELS.get(SmpBaratie.ID);
        return models == null ? null : models[Math.floorMod(turns, 4)];
    }

    static Model boat(int kind, int turns) { var m = Baratie.MODELS.get("barco_" + kind); return m == null ? null : m[Math.floorMod(turns, 4)]; }

    /** Os modelos vem dentro do JAR. Um arquivo de mesmo nome em config/tpirateswg/smp-structures passa na frente. */
    static java.nio.file.Path file(String name) {
        var own=FMLPaths.CONFIGDIR.get().resolve("tpirateswg/smp-structures").resolve(name);
        if (Files.isRegularFile(own)) return own;
        var mod=net.neoforged.fml.ModList.get().getModFileById(tpirateswg.MODID);
        return mod==null ? own : mod.getFile().findResource("smp-structures",name);
    }

    private static Map<String, Model[]> load(String library) {
        var path=file(library+".nbt");
        if (!Files.isRegularFile(path)) {
            LogUtils.getLogger().warn("SMP missing private structure library {}",path);
            return Map.of();
        }
        try {
            var root=NbtIo.readCompressed(path,NbtAccounter.create(128L<<20));
            var models=new HashMap<String, Model[]>();
            if(library.equals("salmoura")) {
                models.putAll(load("ilha_da_grecia"));
                models.putAll(SmpGreekQuay.streetFurniture());
            }
            for (String name:root.getAllKeys()) {
                // Retired from the inhabited capital. Keep the private source file intact.
                if(name.equals("house_1") || name.equals("big_house_1")) continue;
                var tag=root.getCompound(name);
                var dims=tag.getIntArray("size");
                var blocks=tag.getIntArray("pos");
                var states=tag.getIntArray("states");
                if (dims.length!=3 || blocks.length!=states.length) throw new IOException(name);
                for (int d:dims) if (d<1 || d>256) throw new IOException(name);
                var palette=tag.getList("palette",Tag.TAG_COMPOUND);
                var decoded=new BlockState[palette.size()];
                var cells=new Cell[blocks.length];
                for (int i=0;i<cells.length;i++) {
                    int p=blocks[i], id=states[i];
                    if (p<0 || p>=dims[0]*dims[1]*dims[2] || id<0 || id>=decoded.length) throw new IOException(name);
                    if (decoded[id]==null) {
                        var entry=palette.getCompound(id);
                        var state=NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),entry);
                        if (state.isAir()) state=switch(entry.getString("Name")) {
                            case "minecraft:air","minecraft:cave_air" -> Blocks.AIR.defaultBlockState();
                            case "farmersdelight:stove" -> Blocks.SMOKER.defaultBlockState();
                            case "farmersdelight:cutting_board" -> Blocks.OAK_PRESSURE_PLATE.defaultBlockState();
                            case "farmersdelight:cooking_pot" -> Blocks.CAULDRON.defaultBlockState();
                            case "cataclysm:altar_of_fire" -> Blocks.RESPAWN_ANCHOR.defaultBlockState();
                            case "skyarena:altar_battle" -> Blocks.ENCHANTING_TABLE.defaultBlockState();
                            case "skyarena:altar_battle_top" -> Blocks.BEACON.defaultBlockState();
                            // Mobilia de um mod que este pacote nao tem: fica o lugar vazio, a construcao continua.
                            default -> { if (net.neoforged.fml.ModList.get().isLoaded(entry.getString("Name").split(":")[0])) throw new IOException(name+" unknown block "+entry); yield Blocks.AIR.defaultBlockState(); }
                        };
                        if (state.is(Blocks.LAVA_CAULDRON)) state=Blocks.CAULDRON.defaultBlockState();
                        // The abandoned dry dock keeps the weathering shown in the author's reference.
                        if (!name.equals("wreck_drydock") && !name.startsWith("linda_") && (state.is(Blocks.CRACKED_STONE_BRICKS)
                                || state.is(Blocks.MOSSY_STONE_BRICKS)))
                            state=Blocks.STONE_BRICKS.defaultBlockState();
                        if (state.is(Blocks.POTTED_DEAD_BUSH) || state.is(Blocks.POTTED_WITHER_ROSE))
                            state=Blocks.POTTED_POPPY.defaultBlockState();
                        decoded[id]=state;
                    }
                    cells[i]=new Cell(p%dims[0],p/dims[0]/dims[2],p/dims[0]%dims[2],decoded[id]);
                }
                var modelsByTurn=new Model[4];
                modelsByTurn[0]=new Model(dims[0],dims[2],java.util.Arrays.stream(cells)
                        .filter(c->!c.state().is(Blocks.COBWEB)).toArray(Cell[]::new));
                if (tag.contains("terrain")) {
                    // Terrain-anchored maps keep the original orientation and are indexed by row.
                    var relief=tag.getIntArray("terrain");
                    if (relief.length!=dims[0]*dims[2]) throw new IOException(name+" invalid relief");
                    for(int h:relief) if(h<0||h>=dims[1]) throw new IOException(name+" height");
                    var sorted=modelsByTurn[0].cells().clone();
                    java.util.Arrays.sort(sorted,java.util.Comparator.comparingInt(Cell::z));
                    int[] rows=new int[dims[2]+1];
                    for(var c:sorted) rows[c.z+1]++;
                    for(int n=1;n<rows.length;n++)rows[n]+=rows[n-1];
                    var names=tag.getList("companions",Tag.TAG_STRING);
                    var options=tag.getList("variants",Tag.TAG_INT_ARRAY);
                    if(options.isEmpty() || names.isEmpty()) throw new IOException(name+" missing variants");
                    var variants=new Companion[options.size()][names.size()];
                    for(int n=0;n<options.size();n++) {
                        int[] group=options.getIntArray(n);
                        if(group.length!=3*names.size()) throw new IOException(name+" incomplete variant");
                        for(int k=0;k<names.size();k++) variants[n][k]=new Companion(
                                names.getString(k),group[k*3],group[k*3+1],group[k*3+2]);
                    }
                    modelsByTurn[0]=new Model(dims[0],dims[2],sorted,relief,rows,variants);
                } else for (int i=1;i<4;i++) modelsByTurn[i]=modelsByTurn[i-1].clockwise();
                models.put(name,modelsByTurn);
            }
            if(library.equals("salmoura"))models.putAll(load("ilha_da_musica"));
            if(library.equals("salmoura") && models.containsKey("bandstand"))
                models.put(SmpLavenderDuet.STAGE,SmpLavenderDuet.stage(models.get("bandstand")[0]));
            for(var rotations:models.values()) {
                var base=rotations[0];
                for(var option:base.variants) for(var item:option) {
                    var group=models.get(item.name);
                    if(group==null || group[0].terrain!=null) throw new IOException("Invalid companion "+item.name);
                    var piece=group[0];
                    int x=item.x+base.width/2-piece.width/2, z=item.z+base.length/2-piece.length/2;
                    if(x<0 || z<0 || x+piece.width>base.width || z+piece.length>base.length)
                        throw new IOException("Out of bounds "+item.name);
                }
            }
            LogUtils.getLogger().info("SMP loaded {} private templates from {}",models.size(),path);
            if(library.equals("salmoura") && models.containsKey("dojo")) {

                // Keep the two foundation levels while aligning the smithy with the hillside.
                var tower=models.get("dojo");
                var shifted=new Model[4];
                for(int t=0;t<4;t++) {
                    var original=tower[t];
                    shifted[t]=new Model(original.width(),original.length(),java.util.Arrays.stream(original.cells())
                            .map(c->new Cell(c.x(),c.y()-2,c.z(),c.state())).toArray(Cell[]::new));
                }
                models.put("ilha_dos_espadachins_dojo",shifted);
            }
            return Map.copyOf(models);
        } catch(IOException e) {
            throw new IllegalStateException("Invalid private structure library "+path,e);
        }
    }
}
