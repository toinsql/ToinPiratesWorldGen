package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.logging.LogUtils;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.BitSet;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

/** Disposable QA server only. North is up, one block per pixel, missing chunks stay transparent. */
final class SmpBlockMap {
    private final int west, north, cols, rows, width;
    private final BufferedImage pixels;
    private final short[] heights;
    private final BitSet sampled = new BitSet();
    private final String filename;
    private int cursor, lastSnapshot = -1, stalledBatches;
    private final java.util.Map<Integer,CompletableFuture<net.minecraft.server.level.ChunkResult<ChunkAccess>>> pending =
            new java.util.LinkedHashMap<>();
    private CompletableFuture<?> loading;

    SmpBlockMap(ServerLevel level, SmpAtlas.Site site) {
        var island=site.island();
        // Use the contour only to bound the survey. Even the open water
        // inside the rectangle is read from a fully generated chunk.
        int radius=(int)Math.ceil(island.radius()*1.2)+96;
        int x0=island.x(),x1=x0,z0=island.z(),z1=z0;
        for(int dz=-radius;dz<=radius;dz+=8) for(int dx=-radius;dx<=radius;dx+=8) {
            int x=island.x()+dx,z=island.z()+dz;
            if(island.interior(x,z)<-16) continue;
            x0=Math.min(x0,x); x1=Math.max(x1,x);
            z0=Math.min(z0,z); z1=Math.max(z1,z);
        }
        int pad=island.radius()==1 ? 32 : 80;
        west=(x0-pad)>>4;
        north=(z0-pad)>>4;
        cols=((x1+pad)>>4)-west+1;
        rows=((z1+pad)>>4)-north+1;
        width=cols*16;
        pixels=new BufferedImage(width,rows*16,BufferedImage.TYPE_INT_ARGB);
        heights=new short[width*rows*16];
        filename=site.definition().id()+"@"+level.getSeed()+"@"+island.x()+"@"+island.z()+"@";
    }

    private void capture(ChunkAccess chunk,int index) {
        var pos=new BlockPos.MutableBlockPos();
        int x0=chunk.getPos().getMinBlockX(),z0=chunk.getPos().getMinBlockZ();
        for(int x=x0;x<x0+16;x++) for(int z=z0;z<z0+16;z++) {
            int u=x-west*16,v=z-north*16;
            int y=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x,z);
            for(;y>=chunk.getMinBuildHeight();y--) {
                var state=chunk.getBlockState(pos.set(x,y,z));
                var color=state.getMapColor(chunk,pos);
                if(color==MapColor.NONE) continue;
                int rgb=color.col;
                if(color==MapColor.WATER) {
                    int depth=0;
                    while(depth<12 && !chunk.getFluidState(pos.set(x,y-depth,z)).isEmpty()) depth++;
                    rgb=shade(rgb,255-7*depth);
                }
                heights[v*width+u]=(short)y;
                pixels.setRGB(u,v,0xff000000|rgb);
                break;
            }
        }
        sampled.set(index);
    }

    private static int shade(int rgb,int factor) {
        int rb=((rgb&0xff00ff)*factor>>>8)&0xff00ff;
        return rb|(((rgb&0xff00)*factor>>>8)&0xff00);
    }

    void visible(ServerLevel level,BlockPos center) {
        var cache=level.getChunkSource();
        int cx=(center.getX()>>4)-west,cz=(center.getZ()>>4)-north;
        for(int z=Math.max(0,cz-12);z<=Math.min(rows-1,cz+12);z++) {
            for(int x=Math.max(0,cx-12);x<=Math.min(cols-1,cx+12);x++) {
                int index=z*cols+x;
                if(sampled.get(index)) continue;
                var chunk=cache.getChunkNow(west+x,north+z);
                if(chunk!=null) capture(chunk,index);
            }
        }
    }

    // Called by the integrated server, never a worldgen worker. Keep one small batch in flight.
    boolean finish(ServerLevel level,boolean whole) {
        if(whole) {
            if(loading!=null) {
                if(!loading.isDone()) return false;
                loading.join();
                loading=null;
                // A FULL result can leave the live cache before a later sibling finishes.
                // Keep the returned object until the server has sampled it.
                int before=sampled.cardinality();
                for(var entry:pending.entrySet()) {
                    var chunk=entry.getValue().join().orElse(null);
                    if(chunk!=null) capture(chunk,entry.getKey());
                }
                pending.clear();
                if(sampled.cardinality()>before) stalledBatches=0;
                else if(++stalledBatches>=3) {
                    // Keep the evidence and let the executor report the absent full map.
                    LogUtils.getLogger().error("SMP incomplete map {} stopped at {}",filename,cursor);
                    write(false);
                    return true;
                }
            }
            cursor=sampled.nextClearBit(cursor);
            if(cursor<cols*rows) {
                if(lastSnapshot<0 || sampled.cardinality()-lastSnapshot>=1024) {
                    write(false);
                    lastSnapshot=sampled.cardinality();
                }
                var cache=level.getChunkSource();
                // Adjacent requests share the generation halo around the same tile.
                int u=cursor%cols, v=cursor/cols;
                for(int dz=v;dz<Math.min(v+8,rows);dz++)
                    for(int dx=u;dx<Math.min(u+8,cols);dx++) {
                    int i=dz*cols+dx;
                    if(sampled.get(i)) continue;
                    int x=west+i%cols,z=north+i/cols;
                    // Calling getChunkFuture on the main thread forces a managed wait.
                    pending.put(i,CompletableFuture.supplyAsync(()->cache.getChunkFuture(x,z,ChunkStatus.FULL,true))
                            .thenCompose(future->future));
                }
                loading=CompletableFuture.allOf(pending.values().toArray(CompletableFuture[]::new));
                return false;
            }
        }
        write(sampled.cardinality()==cols*rows);
        return true;
    }

    private void write(boolean complete) {
        if(sampled.isEmpty()) throw new IllegalStateException("Empty map "+filename);
        var shaded=new BufferedImage(width,rows*16,BufferedImage.TYPE_INT_ARGB);
        shaded.getRaster().setRect(pixels.getRaster());
        for(int y=1;y<pixels.getHeight();y++) for(int x=0;x<width;x++) {
            int c=pixels.getRGB(x,y);
            if(c==0 || pixels.getRGB(x,y-1)==0) continue;
            int i=y*width+x;
            int factor=Integer.compare(heights[i],heights[i-width])*28+227;
            shaded.setRGB(x,y,0xff000000|shade(c,factor));
        }
        try {
            var dir=Files.createDirectories(Path.of("island-maps"));
            var file=dir.resolve(filename+(complete?"full":"partial")+".png");
            var tmp=dir.resolve(filename+"writing.tmp");
            if(!ImageIO.write(shaded,"png",tmp.toFile())) throw new IOException("No PNG writer");
            Files.move(tmp,file,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(dir.resolve(filename+(complete?"full":"partial")+".txt"),
                    sampled.cardinality()+"/"+(cols*rows));
            LogUtils.getLogger().warn("SMP block map {} chunks={}/{}",file,sampled.cardinality(),cols*rows);
        } catch(IOException e) { throw new UncheckedIOException(e); }
    }
}
