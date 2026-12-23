import iped.engine.task.video.*;
import iped.engine.config.VideoThumbsConfig;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.util.List;
public class VideoSmoke {
 public static void main(String[] args) throws Exception {
   var maker = new VideoThumbsMaker();
   maker.setMPlayer(args[0]);
   var version = maker.getVersion();
   if (version == null || !version.contains("MPlayer")) throw new AssertionError("MPlayer not detected");
   var input=Path.of(args[1]);
   var dir=Path.of(args[2]);
   var output=dir.resolve("contact-sheet.jpg").toFile();
   var cfg=new VideoThumbsOutputConfig(output,new VideoThumbsConfig(),2);
   cfg.setRows(2); cfg.setColumns(2); cfg.setThumbSize(160);
   var result=maker.createThumbs(input.toFile(),dir.toFile(),List.of(cfg),0);
   if (!result.isSuccess() || result.isTimeout() || result.getDimension()==null ||
       result.getDimension().width!=160 || result.getDimension().height!=120 ||
       Math.abs(result.getVideoDuration()-12000)>1000 || Math.abs(result.getFPS()-12)>0.5)
       throw new AssertionError("Incorrect video metadata: "+result.getDimension()+" "+result.getVideoDuration()+" "+result.getFPS());
   var sheet=ImageIO.read(output);
   if (sheet==null || sheet.getWidth()<300 || sheet.getHeight()<200) throw new AssertionError("contact sheet missing or malformed");
   long colored=0; for(int y=0;y<sheet.getHeight();y++)for(int x=0;x<sheet.getWidth();x++){int rgb=sheet.getRGB(x,y); int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;if(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>40)colored++;}
   if(colored<1000) throw new AssertionError("contact sheet lacks generated color frames");
   System.out.println("VIDEO_SMOKE_PASS "+version+" "+result.getDimension()+" duration_ms="+result.getVideoDuration()+" fps="+result.getFPS()+" sheet="+sheet.getWidth()+"x"+sheet.getHeight()+" colored="+colored);
   System.out.println("MAKER_CODE_SOURCE "+VideoThumbsMaker.class.getProtectionDomain().getCodeSource().getLocation());
 }
}
