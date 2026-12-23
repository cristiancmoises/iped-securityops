import java.nio.file.*;
import java.io.*;
import java.awt.Rectangle;
import javax.imageio.*;
import javax.imageio.spi.*;
import javax.imageio.stream.*;
import java.util.Arrays;
import org.apache.pdfbox.pdmodel.PDDocument;
import iped.parsers.util.PDFToThumb;
import org.apache.pdfbox.rendering.PDFRenderer;
public class Jp2PdfSmoke {
 static void check(boolean x,String m){if(!x)throw new AssertionError(m);}
 static void reject(RestrictedJp2Reader.Spi spi,byte[] data)throws Exception{
  try(var in=new MemoryCacheImageInputStream(new ByteArrayInputStream(data))){
   var reader=spi.createReaderInstance();reader.setInput(in);
   try{reader.getWidth(0);throw new AssertionError("invalid JP2 accepted");}
   catch(IOException expected){System.out.println("REJECTED "+expected.getMessage());}
   finally{reader.dispose();}
  }
 }
 public static void main(String[] args)throws Exception{
  Path fixtures=Path.of(args[0]), work=Path.of(args[2]);
  var spi=new RestrictedJp2Reader.Spi(Path.of(args[1]),work);
  byte[] jp2=Files.readAllBytes(fixtures.resolve("pattern.jp2"));
  byte[] ppm=Files.readAllBytes(fixtures.resolve("jp2-decoded.ppm"));
  int start=ppm.length-160*120*3;
  try(var in=new MemoryCacheImageInputStream(new ByteArrayInputStream(jp2))){
   var reader=spi.createReaderInstance();reader.setInput(in);
   var image=reader.read(0);
   for(int y=0;y<120;y++)for(int x=0;x<160;x++){
    int pos=start+3*(160*y+x);
    check((image.getRGB(x,y)&0xffffff)==((ppm[pos]&255)<<16| (ppm[pos+1]&255)<<8 | (ppm[pos+2]&255)),"pixel");
   }
   var param=reader.getDefaultReadParam();param.setSourceRegion(new Rectangle(3,5,40,40));param.setSourceSubsampling(2,3,1,2);
   var sub=reader.read(0,param);
   for(int y=0;y<sub.getHeight();y++)for(int x=0;x<sub.getWidth();x++)check(sub.getRGB(x,y)==image.getRGB(4+2*x,7+3*y),"subsample");
   reader.dispose();System.out.println("PIXELS_AND_REGION_OK");
  }
  long before;
  try(var paths=Files.list(work)){before=paths.count();}
  reject(spi,Arrays.copyOf(jp2,jp2.length-1));
  byte[] oversized=jp2.clone();oversized[52]=127;reject(spi,oversized);
  byte[] altered=jp2.clone();altered[72]=2;reject(spi,altered);
  reject(spi,Files.readAllBytes(fixtures.resolve("pattern.j2k")));
  byte[] mismatch=jp2.clone();mismatch[96]=1;reject(spi,mismatch);
  try(var paths=Files.list(work)){check(paths.count()==before,"invalid input launched decoder");}
  System.out.println("INVALID_INPUT_NO_DECODER");
  var registry=IIORegistry.getDefaultInstance();
  registry.registerServiceProvider(spi);
  try(var doc=PDDocument.load(fixtures.resolve("pattern.pdf").toFile())){
   var rendered=new PDFRenderer(doc).renderImageWithDPI(0,72);
   int pix=rendered.getRGB(20,20);
   check((pix&0xffffff)==0xffff00,"PDF JPX rendering");
   System.out.println("PDFBOX_JPX_OK "+rendered.getWidth()+"x"+rendered.getHeight());
  }
  try(var thumbnail=new PDFToThumb()){
   for(int size:new int[]{160,80}){
    var t=thumbnail.getPdfThumb(fixtures.resolve("pattern.pdf").toFile(),size);
    check(t.getWidth()==size && t.getHeight()==size*3/4,"thumbnail dimensions");
    int[] expected={0xffff00,0x00ff00|0x0000ff,0xff0000,0x0000ff};
    int[] observed={t.getRGB(size/8,size/8),t.getRGB(size*7/8,size/8),
       t.getRGB(size/8,size*5/8),t.getRGB(size*7/8,size*5/8)};
    for(int i=0;i<4;i++)check((observed[i]&0xffffff)==expected[i],"IPED thumbnail color "+i);
    System.out.println("IPED_PDF_THUMB_OK "+t.getWidth()+"x"+t.getHeight());
   }
  } finally {registry.deregisterServiceProvider(spi);}
 }
}
