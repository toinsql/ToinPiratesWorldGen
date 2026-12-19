package com.com.toin.tpirateswg.tpirateswg;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Offline QA only. Sample the same signed contour used by the island owner.
 * The bands show distance to the planned coast, not elevation or loaded chunks. */
final class SmpSurveyMap {
    static void export(SmpAtlas.Chart chart, long seed) throws IOException {
        var folder=Files.createDirectories(Path.of("smp-maps-v"+chart.atlas.version(),Long.toString(seed)));
        for (var site:chart.sites().toList()) {
            var i=site.island();
            int scale=Math.max(1,(int)Math.ceil((i.radius()+Math.min(150,i.radius()*.3))/240));
            var map=new BufferedImage(512,580,BufferedImage.TYPE_INT_RGB);
            for(int row=0;row<512;row++) for(int col=0;col<512;col++) {
                int x=(col-256)*scale, z=(row-256)*scale;
                double d=i.interior(i.x()+x,i.z()+z);
                int color=d < -70 ? 0x113349 : d < -20 ? 0x155571 : d < 0 ? 0x228187 :
                        d < 9 ? 0xf3d89b : d < 45 ? 0xa4c779 : d < 110 ? 0x629963 : 0x386f56;
                if ((col%64==0 || row%64==0) && d<0) color=0x275469;
                map.setRGB(col,row,color);
            }
            var g=map.createGraphics();
            g.setColor(new Color(0x0c2431));
            g.fillRect(0,512,512,68);
            g.setColor(new Color(0xf9edcf));
            g.setFont(new Font("SansSerif",Font.BOLD,16));
            g.drawString(site.definition().name(),14,536);
            g.drawString("N ↑",460,28);
            g.setFont(new Font("SansSerif",Font.PLAIN,13));
            g.drawString("X "+i.x()+"   Z "+i.z()+"    •    Seed "+seed+"    •    Contorno calculado",14,561);
            g.fillRect(389,531,100,3);
            g.drawString((100*scale)+" blocos",400,556);
            g.dispose();
            ImageIO.write(map,"png",folder.resolve(site.definition().id()+"@"+i.x()+"_"+i.z()+".png").toFile());
        }
    }
}
