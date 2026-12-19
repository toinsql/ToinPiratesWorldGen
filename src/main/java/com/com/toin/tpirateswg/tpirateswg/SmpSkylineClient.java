package com.com.toin.tpirateswg.tpirateswg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import static com.com.toin.tpirateswg.tpirateswg.SmpSkyline.*;

/** Low-detail background behind the real chunks, limited to the initial sea crossing. */
@EventBusSubscriber(modid=tpirateswg.MODID,value=Dist.CLIENT)
final class SmpSkylineClient {
    private static VertexBuffer mesh, horizon;
    private static final int[] TINT={0x85a9a5,0x6a9699,0x95818a,0xb3bac2};

    @SubscribeEvent
    static void leave(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        if (mesh!=null) mesh.close();
        if (horizon!=null) horizon.close();
        mesh=null;
        horizon=null;
    }

    static void receive(SmpSkyline data) {
        clear();
        var cells=data.cells();
        // The real water stops at the last streamed chunk. Carry it to the distant beach.
        var water=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int k=0;k<48;k++) {
            double a=k*Math.PI/24, b=(k+1)*Math.PI/24;
            edge(water,a,1,0xff6199b8);
            edge(water,b,1,0xff6199b8);
            edge(water,b,5,0xff81b6cf);
            edge(water,a,5,0xff81b6cf);
        }
        horizon=upload(water);
        var vertices=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(int z=1;z<WIDTH-1;z++) for(int x=1;x<WIDTH-1;x++) {
            int i=(z*WIDTH+x)*STRIDE;
            int u=x*STEP-HALF, v=z*STEP-HALF;
            if (cells[i]!=0) column(vertices,cells,i,u,v,0,TINT[cells[i+1]&3]);
            // Keep the space below the leaves open. Otherwise trees become solid cliffs.
            if ((cells[i+2]&255)>(cells[i]&255))
                column(vertices,cells,i+2,u,v,Math.max(cells[i]&255,(cells[i+2]&255)-5),TINT[1]);
        }
        mesh=upload(vertices);
    }

    private static void edge(BufferBuilder out,double angle,int radius,int color) {
        out.addVertex((float)Math.cos(angle)*radius,0,(float)Math.sin(angle)*radius).setColor(color);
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

    private static void column(BufferBuilder out,byte[] cells,int i,int x,int z,int base,int tint) {
        int top=cells[i]&255, y=63+top, east=x+STEP, south=z+STEP;
        int color=tint|0xff000000;
        out.addVertex(x,y,z).setColor(color);
        out.addVertex(x,y,south).setColor(color);
        out.addVertex(east,y,south).setColor(color);
        out.addVertex(east,y,z).setColor(color);
        side(out,x,z,x,south,top,base,cells[i-STRIDE]&255,tint,.93f);
        side(out,east,south,east,z,top,base,cells[i+STRIDE]&255,tint,.78f);
        side(out,east,z,x,z,top,base,cells[i-STRIDE*WIDTH]&255,tint,.85f);
        side(out,x,south,east,south,top,base,cells[i+STRIDE*WIDTH]&255,tint,.97f);
    }

    private static void side(BufferBuilder out,int x,int z,int endX,int endZ,int top,int base,int neighbor,int tint,float shade) {
        // Where overhanging foliage is higher than this layer, retain the side under it.
        int low=Math.max(base,base>0 && neighbor>top+5 ? 0 : neighbor);
        if (low>=top) return;
        int bottom=low==0?62:63+low;
        int color=0xff000000 | ((int)((tint>>16)*shade)<<16)
                | ((int)(((tint>>8)&255)*shade)<<8) | (int)((tint&255)*shade);
        out.addVertex(x,bottom,z).setColor(color);
        out.addVertex(endX,bottom,endZ).setColor(color);
        out.addVertex(endX,63+top,endZ).setColor(color);
        out.addVertex(x,63+top,z).setColor(color);
    }

    @SubscribeEvent
    static void draw(RenderLevelStageEvent event) {
        if (mesh==null || event.getStage()!=RenderLevelStageEvent.Stage.AFTER_SKY) return;
        var level=Minecraft.getInstance().level;
        var camera=event.getCamera();
        if (level==null || level.dimension()!=Level.OVERWORLD || camera.getFluidInCamera()!=FogType.NONE) return;
        var eye=camera.getPosition();
        double distance=Math.hypot(eye.x,eye.z);
        if (distance<=300 || distance>=940 || eye.y<63 || eye.y>140) return;
        float fade=(float)Math.min(1,Math.min((distance-300)/70,(940-distance)/180));
        float sun=Math.clamp((float)Math.cos(level.getSunAngle(1))*1.6f+.25f,0,1);
        float light=(.12f+.88f*sun)*(1-.37f*level.getRainLevel(1));
        var view=new Matrix4f(event.getModelViewMatrix()).translate((float)-eye.x,(float)-eye.y,(float)-eye.z);
        // Keep the camera's horizontal and vertical projection. Pack depth just inside
        // the sky so closer terrain can occlude it even at low render distances.
        var projection=new Matrix4f(event.getProjectionMatrix()).m22(-1f).m32(-.024f);
        var previous=RenderSystem.getShaderColor().clone();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShaderColor(light,light,light+.035f,fade);
            float radius=Math.max(24,Minecraft.getInstance().options.getEffectiveRenderDistance()*11f);
            var seaView=new Matrix4f(event.getModelViewMatrix()).translate(0,62.8f-(float)eye.y,0)
                    .scale(radius,1,radius);
            RenderSystem.depthMask(false);
            horizon.bind();
            horizon.drawWithShader(seaView,projection,GameRenderer.getPositionColorShader());
            RenderSystem.depthMask(true);
            mesh.bind();
            mesh.drawWithShader(view,projection,GameRenderer.getPositionColorShader());
        } finally {
            VertexBuffer.unbind();
            RenderSystem.depthMask(true);
            RenderSystem.setShaderColor(previous[0],previous[1],previous[2],previous[3]);
            RenderSystem.disableBlend();
        }
    }
}
