import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Reproducible scaling of the released artwork; no generated/replaced brand design. */
public class GenerateLauncherIcons {
    // Round 10: shrink the round-9 mark by 5%, including antialiasing padding.
    // The M and note stay inside the central 66dp diameter safe circle.
    static final double ADAPTIVE_MARK = .535 * .95, LEGACY_MARK = .8025 * .95, NOTIFICATION_MARK = .80 * .95;
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args.length == 0 ? "." : args[0]);
        BufferedImage original = ImageIO.read(root.resolve("tools/artwork/moli-v1.2.0.png").toFile());
        int w = original.getWidth(), h = original.getHeight();
        int left = w, top = h, right = 0, bottom = 0;
        BufferedImage mark = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        // The released image has an ivory field and a white painted M/note in this central area.
        for (int y = 65; y < 130; y++) for (int x = 55; x < 140; x++) {
            int c = original.getRGB(x,y), r=(c>>>16)&255, g=(c>>>8)&255, b=c&255;
            int low=Math.min(r,Math.min(g,b)), high=Math.max(r,Math.max(g,b));
            if (low >= 246 && high-low <= 7) {
                int a = (int)Math.round(Math.min(1, (low-245)/10.0)*255);
                mark.setRGB(x,y,(a<<24)|0xffffff);
                left=Math.min(left,x); top=Math.min(top,y); right=Math.max(right,x+1); bottom=Math.max(bottom,y+1);
            }
        }
        if (right <= left || bottom <= top || right-left > 90) throw new IllegalStateException("Artwork extraction bounds changed");
        // A subpixel Gaussian reconstructs antialiasing from the small released bitmap.
        BufferedImage softened = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        for(int y=top-2;y<bottom+2;y++)for(int x=left-2;x<right+2;x++){
            double sum=0, weights=0;
            for(int dy=-2;dy<=2;dy++)for(int dx=-2;dx<=2;dx++){
                double weight=Math.exp(-(dx*dx+dy*dy)/.72);
                sum+=(mark.getRGB(x+dx,y+dy)>>>24)*weight;weights+=weight;
            }
            int alpha=(int)Math.round(Math.min(255,sum/weights*1.16));
            softened.setRGB(x,y,(alpha<<24)|0xffffff);
        }
        BufferedImage glyph = softened.getSubimage(left-2,top-2,right-left+4,bottom-top+4);
        // Remove only the small white glyph from the original glow, using its surrounding ring.
        BufferedImage bg = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D base = bg.createGraphics(); base.drawImage(original,0,0,null); base.dispose();
        for (int y=top-3;y<bottom+3;y++) for(int x=left-3;x<right+3;x++) {
            if ((original.getRGB(x,y)>>>24)==0) continue;
            boolean near=false;
            for(int dy=-3;dy<=3;dy++) for(int dx=-3;dx<=3;dx++)
                if(x+dx>=0&&x+dx<w&&y+dy>=0&&y+dy<h&&(mark.getRGB(x+dx,y+dy)>>>24)>0) near=true;
            if(!near) continue;
            long rs=0,gs=0,bs=0,count=0;
            for(int dy=-14;dy<=14;dy++) for(int dx=-14;dx<=14;dx++) {
                int xx=x+dx, yy=y+dy, d=dx*dx+dy*dy;
                if(xx<34||xx>=158||yy<34||yy>=158||d<64||d>196||(mark.getRGB(xx,yy)>>>24)>0) continue;
                int c=original.getRGB(xx,yy); rs+=(c>>>16)&255;gs+=(c>>>8)&255;bs+=c&255;count++;
            }
            if(count>0) bg.setRGB(x,y,0xff000000|((int)(rs/count)<<16)|((int)(gs/count)<<8)|(int)(bs/count));
        }
        // Crop out the baseline's baked transparent margin; backgrounds must fill every launcher mask.
        BufferedImage field=bg.getSubimage(34,34,124,124);
        String[] densities={"ldpi","mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi"};
        int[] sizes={36,48,72,96,144,192};
        for(int i=0;i<sizes.length;i++) {
            int size=sizes[i], adaptive=Math.round(size*108f/48f);
            Path dir=root.resolve("app/src/main/res/mipmap-"+densities[i]);
            write(dir.resolve("ic_launcher_foreground.png"),compose(null,glyph,adaptive,ADAPTIVE_MARK,false));
            write(dir.resolve("ic_launcher_background.png"),compose(field,null,adaptive,0,false));
            write(dir.resolve("ic_launcher.png"),compose(field,glyph,size,LEGACY_MARK,false));
            write(dir.resolve("ic_launcher_round.png"),compose(field,glyph,size,LEGACY_MARK,true));
            if(i>0) write(root.resolve("app/src/main/res/drawable-"+densities[i]+"/ic_notification_app_mark.png"),
                compose(null,glyph,size/2,NOTIFICATION_MARK,false));
        }
        System.out.printf("source mark %dx%d at %d,%d; adaptive=%.1f%% legacy=%.2f%% notification=%.0f%%%n",
            glyph.getWidth(),glyph.getHeight(),left,top,ADAPTIVE_MARK*100,LEGACY_MARK*100,NOTIFICATION_MARK*100);
    }
    static BufferedImage compose(BufferedImage bg,BufferedImage mark,int size,double fraction,boolean round) {
        BufferedImage out=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        if(round) g.setClip(new java.awt.geom.Ellipse2D.Double(0,0,size,size));
        if(bg!=null){g.setColor(new Color(0xfffaf6ee,true));g.fillRect(0,0,size,size);g.drawImage(bg,0,0,size,size,null);}
        if(mark!=null){int mw=(int)Math.round(size*fraction),mh=(int)Math.round(mw*(double)mark.getHeight()/mark.getWidth());
            g.drawImage(mark,(size-mw)/2,(size-mh)/2,mw,mh,null);}
        g.dispose();return out;
    }
    static void write(Path p,BufferedImage img)throws Exception{Files.createDirectories(p.getParent());ImageIO.write(img,"png",p.toFile());}
}
