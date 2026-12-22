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
    private final int width;

    SmpRouteHeights(NaturalChunkGenerator generator, LevelHeightAccessor level, RandomState random) {
        this.generator=generator;
        this.level=level;
        this.random=random;
        settings=generator.generatorSettings().value();
        noise=settings.noiseSettings().clampToHeightAccessor(level);
        width=noise.getCellWidth();
    }

    int at(int x,int z) {
        if(SmpTerrain.custom(generator.naturalBiomes(),x,z))
            return generator.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,level,random)-1;
        int u=Math.floorMod(x,width), v=Math.floorMod(z,width);
        var grid=cells.computeIfAbsent(ChunkPos.asLong(x-u,z-v),k->
                new SurfaceCell(random,x-u,z-v,noise,settings).sample(x-u,z-v,noise,settings));
        // Ilhas refeitas trocam o relevo depois do ruido: as pecas assentam no chao novo.
        double remade=SmpRemake.height(generator.naturalBiomes(),x,z,grid[v*width+u]);
        return Double.isNaN(remade) ? grid[v*width+u] : (int)Math.floor(remade);
    }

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

        SurfaceCell(RandomState random,int x,int z,NoiseSettings noise,NoiseGeneratorSettings settings) {
            super(1,random,x,z,noise,EMPTY,settings,
                    fluids(settings),Blender.empty());
        }

        private static Aquifer.FluidPicker fluids(NoiseGeneratorSettings settings) {
            var lava=new Aquifer.FluidStatus(-54,Blocks.LAVA.defaultBlockState());
            var sea=new Aquifer.FluidStatus(settings.seaLevel(),settings.defaultFluid());
            return (x,y,z)->y<Math.min(-54,settings.seaLevel())?lava:sea;
        }

        int[] sample(int x,int z,NoiseSettings noise,NoiseGeneratorSettings settings) {
            int width=noise.getCellWidth(),height=noise.getCellHeight();
            int[] floor=new int[width*width];
            Arrays.fill(floor,63);
            int left=floor.length;
            var solid=Heightmap.Types.OCEAN_FLOOR_WG.isOpaque();
            initializeForFirstCellX();
            advanceCellX(0);
            try {
                for(int cell=noise.height()/height-1;cell>=0 && left>0;cell--) {
                    int base=(Math.floorDiv(noise.minY(),height)+cell)*height;
                    if(base+height<=64)break;
                    selectCellYZ(cell,0);
                    for(int h=height-1;h>=0 && base+h>=64 && left>0;h--) {
                        updateForY(base+h,(double)h/height);
                        for(int u=0;u<width;u++) {
                            updateForX(x+u,(double)u/width);
                            for(int v=0;v<width;v++) {
                                int index=v*width+u;
                                if(floor[index]!=63)continue;
                                updateForZ(z+v,(double)v/width);
                                var block=getInterpolatedState();
                                if(solid.test(block==null?settings.defaultBlock():block)) {
                                    floor[index]=base+h;
                                    left--;
                                }
                            }
                        }
                    }
                }
                return floor;
            } finally {
                stopInterpolation();
            }
        }
    }
}
