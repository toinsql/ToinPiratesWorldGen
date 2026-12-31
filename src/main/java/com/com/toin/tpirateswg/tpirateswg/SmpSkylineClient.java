package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import static com.com.toin.tpirateswg.tpirateswg.SmpSkyline.*;

/** Malha da capital vista do mar. SmpLodClient a desenha com a mesma nevoa do resto da vista. */
@EventBusSubscriber(modid=tpirateswg.MODID,value=Dist.CLIENT)
final class SmpSkylineClient {
    /** Colunas de 2, 4 e 8 blocos: vale a maior que ainda aparece pequena na tela. */
    private static final SmpLodClient.Mesh[] SIZES=new SmpLodClient.Mesh[3];
    private static int quads;
    private static final int[] TINT={0x7a9b57,0x4f7a3a,0x9a7350,0xc2beb4};

    static SmpLodClient.Mesh mesh(double dots,float most,int faces) {
        int i=2;
        while(i>0 && STEP*(1<<i)*dots>most) i--;
        while(i<2 && SIZES[i]!=null && SIZES[i].first[6]>faces && STEP*(2<<i)*dots<=most*1.7) i++;
        return SIZES[i];
    }

    static String sizes() {
        var out=new StringBuilder();
        for(var m:SIZES) if(m!=null) out.append(' ').append(m.first[6]);
        return out.toString();
    }

    static int quads() { return quads; }

    @SubscribeEvent
    static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        for(int i=0;i<3;i++) {
            if (SIZES[i]!=null) SIZES[i].close();
            SIZES[i]=null;
        }
    }

    static void receive(SmpSkyline data) {
        clear();
        quads=0;
        for(int i=0;i<3;i++) SIZES[i]=build(data.cells(),1<<i);
    }

    private static SmpLodClient.Mesh build(byte[] cells,int f) {
        int n=WIDTH/f, s=STEP*f;
        var out=new SmpLodClient.Faces();
        int[] ground=new int[n*n], tint=new int[n*n], leaf=new int[n*n], none=new int[n*n], under=new int[n*n], green=new int[n*n];
        for(int z=0;z<n;z++) for(int x=0;x<n;x++) {
            int k=z*n+x;
            for(int b=0;b<f;b++) for(int a=0;a<f;a++) {
                int i=((z*f+b)*WIDTH+x*f+a)*STRIDE, h=cells[i]&255, l=cells[i+2]&255;
                if(h>ground[k] || a+b==0) { ground[k]=h; tint[k]=TINT[cells[i+1]&3]; }
                if(l>h) leaf[k]=Math.max(leaf[k],l);
            }
            green[k]=TINT[1];
        }
        // Telhado e copa com um degrau de diferenca viram um plano so.
        SmpLodMesh.settle(ground,n,f);
        SmpLodMesh.settle(leaf,n,f);
        // Keep the space below the leaves open. Otherwise trees become solid cliffs.
        for(int k=0;k<n*n;k++) under[k]=leaf[k]>ground[k] ? Math.max(ground[k],leaf[k]-5) : (leaf[k]=0);
        layer(out,n,s,ground,none,tint);
        layer(out,n,s,leaf,under,green);
        return upload(out);
    }

    private static final int[] DX={-1,1,0,0}, DZ={0,0,-1,1};
    private static final float[] SHADE={.93f,.78f,.85f,.97f};

    /** Funde faces vizinhas iguais numa so. */
    private static void layer(SmpLodClient.Faces out,int n,int s,int[] top,int[] base,int[] tint) {
        for(int z=1;z<n-1;z++) for(int x=1;x<n-1;) {
            int k=z*n+x, end=x+1;
            if(top[k]==0) { x++; continue; }
            while(end<n-1 && top[z*n+end]==top[k] && tint[z*n+end]==tint[k]) end++;
            float y=63+top[k], x0=x*s-HALF, x1=end*s-HALF, z0=z*s-HALF, z1=z0+s;
            quad(out,4,x0,y,z0,x0,y,z1,x1,y,z1,x1,y,z0,tint[k],1);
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
                case 0 -> quad(out,d,c,bottom,a,c,bottom,b,c,y,b,c,y,a,tint[k],SHADE[d]);
                case 1 -> quad(out,d,c,bottom,b,c,bottom,a,c,y,a,c,y,b,tint[k],SHADE[d]);
                case 2 -> quad(out,d,b,bottom,c,a,bottom,c,a,y,c,b,y,c,tint[k],SHADE[d]);
                default -> quad(out,d,a,bottom,c,b,bottom,c,b,y,c,a,y,c,tint[k],SHADE[d]);
            }
            p=end;
        }
    }

    /** Where overhanging foliage is higher than this layer, retain the side under it. */
    private static int low(int[] top,int[] base,int k,int neighbor) {
        return Math.max(base[k],base[k]>0 && top[neighbor]>top[k]+5 ? 0 : top[neighbor]);
    }

    private static void quad(SmpLodClient.Faces out,int side,float ax,float ay,float az,float bx,float by,float bz,
                             float cx,float cy,float cz,float dx,float dy,float dz,int tint,float shade) {
        SmpLodClient.quad(out,side,ax,ay,az,bx,by,bz,cx,cy,cz,dx,dy,dz,tint,0,shade);
        quads++;
    }

    private static SmpLodClient.Mesh upload(SmpLodClient.Faces faces) {
        var result=new SmpLodClient.Mesh();
        try (var memory=new ByteBufferBuilder(1<<20)) {
            var data=SmpLodClient.pack(faces,memory,result.first);
            result.bind();
            result.upload(java.util.Objects.requireNonNull(data));
            return result;
        } catch (RuntimeException ex) {
            result.close();
            throw ex;
        } finally {
            VertexBuffer.unbind();
        }
    }
}
