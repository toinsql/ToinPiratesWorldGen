package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import static com.com.toin.tpirateswg.tpirateswg.SmpSkyline.*;

/** Malha da capital vista do mar. SmpLodClient a desenha com a mesma nevoa do resto da vista. */
@EventBusSubscriber(modid=tpirateswg.MODID,value=Dist.CLIENT)
final class SmpSkylineClient {
    /** Perto, colunas de 2 blocos; longe, de 4, que ja dao menos de dois pixels. */
    private static VertexBuffer near, far;
    private static int quads;
    private static final int[] TINT={0x7a9b57,0x4f7a3a,0x9a7350,0xc2beb4};

    static VertexBuffer mesh(double distance) { return distance<560 ? near : far; }

    static int quads() { return quads; }

    @SubscribeEvent
    static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        if (near!=null) near.close();
        if (far!=null) far.close();
        near=far=null;
    }

    static void receive(SmpSkyline data) {
        clear();
        quads=0;
        near=build(data.cells(),1);
        far=build(data.cells(),2);
    }

    private static VertexBuffer build(byte[] cells,int f) {
        int n=WIDTH/f, s=STEP*f;
        var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        int[] ground=new int[n*n], tint=new int[n*n], leaf=new int[n*n], none=new int[n*n], under=new int[n*n], green=new int[n*n];
        for(int z=0;z<n;z++) for(int x=0;x<n;x++) {
            int k=z*n+x;
            for(int b=0;b<f;b++) for(int a=0;a<f;a++) {
                int i=((z*f+b)*WIDTH+x*f+a)*STRIDE, h=cells[i]&255, l=cells[i+2]&255;
                if(h>ground[k] || a+b==0) { ground[k]=h; tint[k]=TINT[cells[i+1]&3]; }
                if(l>h) leaf[k]=Math.max(leaf[k],l);
            }
            // Keep the space below the leaves open. Otherwise trees become solid cliffs.
            if(leaf[k]<=ground[k]) leaf[k]=0;
            else under[k]=Math.max(ground[k],leaf[k]-5);
            green[k]=TINT[1];
        }
        layer(out,n,s,ground,none,tint);
        layer(out,n,s,leaf,under,green);
        return upload(out);
    }

    private static final int[] DX={-1,1,0,0}, DZ={0,0,-1,1};
    private static final float[] SHADE={.93f,.78f,.85f,.97f};

    /** Funde faces vizinhas iguais numa so. */
    private static void layer(BufferBuilder out,int n,int s,int[] top,int[] base,int[] tint) {
        for(int z=1;z<n-1;z++) for(int x=1;x<n-1;) {
            int k=z*n+x, end=x+1;
            if(top[k]==0) { x++; continue; }
            while(end<n-1 && top[z*n+end]==top[k] && tint[z*n+end]==tint[k]) end++;
            float y=63+top[k], x0=x*s-HALF, x1=end*s-HALF, z0=z*s-HALF, z1=z0+s;
            quad(out,x0,y,z0,x0,y,z1,x1,y,z1,x1,y,z0,tint[k],1);
            x=end;
        }
        for(int d=0;d<4;d++) for(int line=1;line<n-1;line++) for(int p=1;p<n-1;) {
            boolean wide=d>1;
            int k=wide ? line*n+p : p*n+line, low=low(top,base,k,k+DZ[d]*n+DX[d]);
            if(low>=top[k]) { p++; continue; }
            int end=p+1;
            for(;end<n-1;end++) {
                int q=wide ? line*n+end : end*n+line;
                if(top[q]!=top[k] || tint[q]!=tint[k] || low(top,base,q,q+DZ[d]*n+DX[d])!=low) break;
            }
            float a=p*s-HALF, b=end*s-HALF, c=(line+(d==1||d==3 ? 1 : 0))*s-HALF, bottom=low==0 ? 62 : 63+low, y=63+top[k];
            switch(d) {
                case 0 -> quad(out,c,bottom,a,c,bottom,b,c,y,b,c,y,a,tint[k],SHADE[d]);
                case 1 -> quad(out,c,bottom,b,c,bottom,a,c,y,a,c,y,b,tint[k],SHADE[d]);
                case 2 -> quad(out,b,bottom,c,a,bottom,c,a,y,c,b,y,c,tint[k],SHADE[d]);
                default -> quad(out,a,bottom,c,b,bottom,c,b,y,c,a,y,c,tint[k],SHADE[d]);
            }
            p=end;
        }
    }

    /** Where overhanging foliage is higher than this layer, retain the side under it. */
    private static int low(int[] top,int[] base,int k,int neighbor) {
        return Math.max(base[k],base[k]>0 && top[neighbor]>top[k]+5 ? 0 : top[neighbor]);
    }

    private static void quad(BufferBuilder out,float ax,float ay,float az,float bx,float by,float bz,
                             float cx,float cy,float cz,float dx,float dy,float dz,int tint,float shade) {
        int color=0xff000000 | (int)((tint>>16&255)*shade)<<16 | (int)((tint>>8&255)*shade)<<8 | (int)((tint&255)*shade);
        out.addVertex(ax,ay,az).setColor(color);
        out.addVertex(bx,by,bz).setColor(color);
        out.addVertex(cx,cy,cz).setColor(color);
        out.addVertex(dx,dy,dz).setColor(color);
        quads++;
    }

    private static VertexBuffer upload(BufferBuilder vertices) {
        var result=new VertexBuffer(VertexBuffer.Usage.STATIC);
        try {
            result.bind();
            result.upload(vertices.buildOrThrow());
            return result;
        } catch (RuntimeException ex) {
            result.close();
            throw ex;
        } finally {
            VertexBuffer.unbind();
        }
    }
}
