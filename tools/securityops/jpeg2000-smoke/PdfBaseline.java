import java.io.File;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
public class PdfBaseline {
 public static void main(String[] args)throws Exception {
  try(var doc=PDDocument.load(new File(args[0]))){
   var image=new PDFRenderer(doc).renderImageWithDPI(0,72);
   System.out.println("PDFBOX_WIDTH_HEIGHT "+image.getWidth()+"x"+image.getHeight());
   int pixel=image.getRGB(20,20);
   boolean color=((pixel>>16)&255)>200 && ((pixel>>8)&255)>200 && (pixel&255)<50;
   System.out.println("EXPECTED_COLORED_PIXEL "+color);
   if(!color)System.exit(2);
  }
 }
}
