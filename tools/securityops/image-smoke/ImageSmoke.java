import iped.utils.ExternalImageConverter;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
public class ImageSmoke {
 static void check(BufferedImage im) {
  if(im==null || im.getWidth()!=80 || im.getHeight()!=60)throw new AssertionError("incorrect converted image dimensions");
  int a=im.getRGB(10,10),b=im.getRGB(70,50);
  if(((a>>16)&255)<200 || ((a>>8)&255)<200 || (a&255)>50 || ((b>>16)&255)>50 || ((b>>8)&255)>50|| (b&255)<200)throw new AssertionError("incorrect image content");
 }
 public static void main(String[] args) throws Exception {
  var p=Path.of(args[0]);
  System.setProperty(ExternalImageConverter.enabledProp,"true");
  try(var c=new ExternalImageConverter()){
   check(c.getImage(p.toFile(),80,false,Files.size(p)));
   try(var s=Files.newInputStream(p)){check(c.getImage(s,80,false,Files.size(p)));}
   System.out.println("CONVERSION_PASS "+p.getFileName());
   try(var s=Files.newInputStream(p)){var dim=c.getDimension(s);if(!new Dimension(160,120).equals(dim))throw new AssertionError("incorrect dimension "+dim);}
   System.out.println("IDENTIFY_PASS "+p.getFileName());
  }
 }
}
