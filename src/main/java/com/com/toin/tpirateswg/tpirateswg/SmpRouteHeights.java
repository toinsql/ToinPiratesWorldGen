package com.com.toin.tpirateswg.tpirateswg;

import java.util.Arrays;
import java.util.HashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;

/**
 * Local to one layout computation. Sample all columns of the same noise cell
 * together instead of constructing a fresh interpolation graph for every step.
 * No chunk lookups. Terrain below the minimum dry foundation is unusable.
 */
final class SmpRouteHeights {
    private final NaturalChunkGenerator generator;
    private final LevelHeightAccessor level;
    private final RandomState random;
    private final NoiseGeneratorSettings settings;
    private final NoiseSettings noise;
    private final HashMap<Long,int[]> cells=new HashMap<>();
    private final it.unimi.dsi.fastutil.longs.LongOpenHashSet touched=new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
    /** Altura preliminar por quarto de chunk. O jogo a refaz em cada NoiseChunk, e e ela que custa caro. */
    private final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap preliminary=new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();
    private final int width;
    private final SmpGround ground;

    SmpRouteHeights(NaturalChunkGenerator generator, LevelHeightAccessor level, RandomState random) {
        this.generator=generator;
        this.level=level;
        this.random=random;
        settings=generator.generatorSettings().value();
        noise=settings.noiseSettings().clampToHeightAccessor(level);
        width=noise.getCellWidth();
        ground=SmpGround.of(random);
    }

    int at(int x,int z) {
        int known=ground.get(x,z);
        if(SmpTerrain.custom(generator.naturalBiomes(),x,z)) {
            if(known!=SmpGround.NONE)return known;
            known=generator.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
            ground.put(x,z,known);
            return known;
        }
        if(known!=SmpGround.NONE) {
            double changed=SmpRemake.height(generator.naturalBiomes(),x,z,known);
            return Double.isNaN(changed) ? known : (int)Math.floor(changed);
        }
        int u=Math.floorMod(x,width), v=Math.floorMod(z,width);
        var grid=cells.get(ChunkPos.asLong(x-u,z-v));
        if(grid==null) {
            // Vizinhanca visitada pela segunda vez: o chunk inteiro sai junto, com os cantos divididos entre as celulas.
            int count=touched.add(ChunkPos.asLong(x>>4,z>>4)) || 16%width!=0 ? 1 : 16/width;
            int x0=count==1 ? x-u : x & ~15, z0=count==1 ? z-v : z & ~15;
            measure(x0,z0,count);
            grid=cells.get(ChunkPos.asLong(x-u,z-v));
        }
        // Ilhas refeitas trocam o relevo depois do ruido: as pecas assentam no chao novo.
        double remade=SmpRemake.height(generator.naturalBiomes(),x,z,grid[v*width+u]);
        return Double.isNaN(remade) ? grid[v*width+u] : (int)Math.floor(remade);
    }

    private void measure(int x0,int z0,int count) {
        // Acima do topo possivel so ha ar. Mede de 48 ate uma folga sobre a altura preliminar; se o chao
        // encostar no limite, a folga nao bastou e a coluna inteira e medida de novo.
        int size=count*width, high=64;
        if(noise.minY()<=48 && noise.minY()%16==0) {
            var probe=new SurfaceCell(count,random,x0,z0,noise,settings,preliminary);
            for(int a=0;a<=size;a+=4)for(int b=0;b<=size;b+=4)high=Math.max(high,probe.preliminarySurfaceLevel(x0+a,z0+b));
        }
        // O jogo devolve MAX_VALUE quando a coluna nao tem chao previsto (mar fundo): ai vale a altura toda.
        int full=noise.minY()+noise.height(), top=high>=full ? full : Math.floorDiv(high+ROOM+15,16)*16;
        int[] floor=null;
        if(noise.minY()<=48 && top<full) {
            var band=new NoiseSettings(48,top-48,noise.noiseSizeHorizontal(),noise.noiseSizeVertical());
            floor=new SurfaceCell(count,random,x0,z0,band,settings,preliminary).sample(x0,z0,band,settings,count);
            for(int h:floor)if(h>=top-16) {floor=null;break;}
        }
        if(floor==null)floor=new SurfaceCell(count,random,x0,z0,noise,settings,preliminary).sample(x0,z0,noise,settings,count);
        for(int a=0;a<count;a++)for(int b=0;b<count;b++) {
            var grid=new int[width*width];
            for(int v=0;v<width;v++)for(int u=0;u<width;u++)grid[v*width+u]=floor[(b*width+v)*size+a*width+u];
            cells.putIfAbsent(ChunkPos.asLong(x0+a*width,z0+b*width),grid);
            for(int v=0;v<width;v++)for(int u=0;u<width;u++) {
                int px=x0+a*width+u, pz=z0+b*width+v;
                // Chao proprio da ilha nao vem do ruido: cada um guarda o seu.
                if(!SmpTerrain.custom(generator.naturalBiomes(),px,pz))ground.put(px,pz,grid[v*width+u]);
            }
        }
    }

    /** Folga sobre a altura preliminar, que nao conta picos irregulares. */
    private static final int ROOM=64;

    int verify(java.util.Set<SmpPathfinder.Point> points) {
        int n=0;
        for(var p:points) {
            int expected=generator.getBaseHeight(p.x(),p.z(),Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
            if(expected!=at(p.x(),p.z()))throw new IllegalStateException("Surface mismatch "+p);
            n++;
        }
        return n;
    }

    private static final class SurfaceCell extends NoiseChunk {
        // Base height ignores structure terrain adjustments.
        private static final DensityFunctions.BeardifierOrMarker EMPTY=new DensityFunctions.BeardifierOrMarker() {
            public double compute(DensityFunction.FunctionContext ctx) { return 0; }
            public double minValue() { return 0; }
            public double maxValue() { return 0; }
        };

        private final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap shared;

        SurfaceCell(int count,RandomState random,int x,int z,NoiseSettings noise,NoiseGeneratorSettings settings,
                it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap shared) {
            super(count,random,x,z,noise,EMPTY,settings,
                    fluids(settings),Blender.empty());
            this.shared=shared;
        }

        @Override
        public int preliminarySurfaceLevel(int x,int z) {
            if(shared==null)return super.preliminarySurfaceLevel(x,z);
            int u=x & ~3, v=z & ~3;
            long key=ChunkPos.asLong(u,v);
            if(shared.containsKey(key))return shared.get(key);
            int value=super.preliminarySurfaceLevel(x,z);
            shared.put(key,value);
            return value;
        }

        private static Aquifer.FluidPicker fluids(NoiseGeneratorSettings settings) {
            var lava=new Aquifer.FluidStatus(-54,Blocks.LAVA.defaultBlockState());
            var sea=new Aquifer.FluidStatus(settings.seaLevel(),settings.defaultFluid());
            return (x,y,z)->y<Math.min(-54,settings.seaLevel())?lava:sea;
        }

        int[] sample(int x,int z,NoiseSettings noise,NoiseGeneratorSettings settings,int count) {
            int width=noise.getCellWidth(),height=noise.getCellHeight(),size=width*count;
            int[] floor=new int[size*size];
            Arrays.fill(floor,63);
            var solid=Heightmap.Types.OCEAN_FLOOR_WG.isOpaque();
            initializeForFirstCellX();
            try {
                for(int a=0;a<count;a++) {
                    advanceCellX(a);
                    for(int b=0;b<count;b++) {
                        int left=width*width;
                        for(int cell=noise.height()/height-1;cell>=0 && left>0;cell--) {
                            int base=(Math.floorDiv(noise.minY(),height)+cell)*height;
                            if(base+height<=64)break;
                            selectCellYZ(cell,b);
                            for(int h=height-1;h>=0 && base+h>=64 && left>0;h--) {
                                updateForY(base+h,(double)h/height);
                                for(int u=0;u<width;u++) {
                                    updateForX(x+a*width+u,(double)u/width);
                                    for(int v=0;v<width;v++) {
                                        int index=(b*width+v)*size+a*width+u;
                                        if(floor[index]!=63)continue;
                                        updateForZ(z+b*width+v,(double)v/width);
                                        var block=getInterpolatedState();
                                        if(solid.test(block==null?settings.defaultBlock():block)) {
                                            floor[index]=base+h;
                                            left--;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    swapSlices();
                }
                return floor;
            } finally {
                stopInterpolation();
            }
        }
    }
}
