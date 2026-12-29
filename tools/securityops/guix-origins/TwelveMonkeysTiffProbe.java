import com.twelvemonkeys.imageio.plugins.tiff.TIFFImageReaderSpi;
import com.twelvemonkeys.imageio.plugins.tiff.TIFFImageWriterSpi;
import javax.imageio.*;
import javax.imageio.stream.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
public class TwelveMonkeysTiffProbe {
    private static int checks;
    private static void check(boolean ok, String label) { if (!ok) throw new AssertionError(label); checks++; }
    private static BufferedImage fixture(int w,int h,int salt) {
        BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) im.setRGB(x,y,0xff000000|(((x*17+salt)&255)<<16)|(((y*23+salt)&255)<<8)|((x*y+salt)&255));
        return im;
    }
    private static byte[] write(ImageWriter writer,String compression, BufferedImage... images) throws IOException {
        ByteArrayOutputStream b=new ByteArrayOutputStream();
        try(ImageOutputStream out=new MemoryCacheImageOutputStream(b)) {
            writer.setOutput(out);writer.prepareWriteSequence(null);
            for(BufferedImage im:images) {
                ImageWriteParam p=writer.getDefaultWriteParam();p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);p.setCompressionType(compression);
                writer.writeToSequence(new IIOImage(im,null,null),p);
            }
            writer.endWriteSequence();out.flush();
        } finally {writer.dispose();}
        return b.toByteArray();
    }
    private static ImageWriter jdkWriter() {
        Iterator<ImageWriter> it=ImageIO.getImageWritersByFormatName("TIFF");
        while(it.hasNext()) {ImageWriter w=it.next();if(w.getClass().getName().startsWith("com.sun.imageio"))return w;w.dispose();}
        throw new AssertionError("JDK TIFF writer missing");
    }
    private static void read(byte[] bytes,BufferedImage... expected) throws Exception {
        byte[] sha=MessageDigest.getInstance("SHA-256").digest(bytes);
        ImageReader r=new TIFFImageReaderSpi().createReaderInstance();
        try(ImageInputStream in=new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            r.setInput(in);check(r.getNumImages(true)==expected.length,"page count");
            for(int i=0;i<expected.length;i++) {
                BufferedImage x=r.read(i),y=expected[i];
                check(x.getWidth()==y.getWidth()&&x.getHeight()==y.getHeight(),"dimensions");
                check(Arrays.equals(x.getRGB(0,0,x.getWidth(),x.getHeight(),null,0,x.getWidth()),y.getRGB(0,0,y.getWidth(),y.getHeight(),null,0,y.getWidth())),"pixels");
                check(r.getImageMetadata(i)!=null,"metadata");
            }
        } finally {r.dispose();}
        check(Arrays.equals(sha,MessageDigest.getInstance("SHA-256").digest(bytes)),"input unchanged");
    }
    public static void main(String[] args) throws Exception {
        ImageIO.setUseCache(false);
        BufferedImage a=fixture(31,29,3),b=fixture(17,13,7);
        for(String c:new String[]{"LZW","PackBits","Deflate"}) read(write(jdkWriter(),c,a,b),a,b);
        read(write(new TIFFImageWriterSpi().createWriterInstance(),"LZW",a,b),a,b);
        ImageReader r=new TIFFImageReaderSpi().createReaderInstance();
        try(ImageInputStream in=new MemoryCacheImageInputStream(new ByteArrayInputStream(new byte[]{'I','I',42,0}))) {
            r.setInput(in);try {r.read(0);throw new AssertionError("truncated input accepted");}catch(IOException expected){checks++;}
        } finally { r.dispose(); }
        System.out.println("TIFF_NATIVE_PASS checks="+checks);
    }
}
