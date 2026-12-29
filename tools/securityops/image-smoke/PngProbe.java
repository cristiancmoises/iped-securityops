import java.awt.image.BufferedImage;
import java.io.*;
import java.security.MessageDigest;
import java.nio.ByteBuffer;
import java.util.*;
import javax.imageio.*;
import javax.imageio.stream.*;
public class PngProbe {
 static final String READER="com.sun.imageio.plugins.png2.PNGImageReader";
 static ImageReader reader() {
  Iterator<ImageReader> it=ImageIO.getImageReadersByFormatName("png");
  while(it.hasNext()) { ImageReader r=it.next(); if(r.getClass().getName().equals(READER)) return r; r.dispose(); }
  throw new AssertionError("PNG plugin not found");
 }
 static BufferedImage decode(byte[] bytes) throws IOException {
  ImageReader r=reader();
  try(ImageInputStream in=new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
   r.setInput(in); return r.read(0);
  } finally { r.dispose(); }
 }
 static String pixels(BufferedImage im) throws Exception {
  MessageDigest h=MessageDigest.getInstance("SHA-256"); ByteBuffer b=ByteBuffer.allocate(4);
  for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++){ b.clear(); b.putInt(im.getRGB(x,y)); h.update(b.array()); }
  StringBuilder s=new StringBuilder();for(byte v:h.digest())s.append(String.format("%02x",v&255));return s.toString();
 }
 public static void main(String[] args) throws Exception {
  ImageIO.setUseCache(false); ImageReader first=reader();
  System.err.println("LOADED="+first.getClass().getProtectionDomain().getCodeSource().getLocation());first.dispose();
  int[] types={BufferedImage.TYPE_INT_RGB,BufferedImage.TYPE_INT_ARGB,BufferedImage.TYPE_BYTE_GRAY,BufferedImage.TYPE_USHORT_GRAY,BufferedImage.TYPE_BYTE_INDEXED,BufferedImage.TYPE_BYTE_BINARY};
  byte[] sample=null;
  for(int kind:types)for(int[] size:new int[][]{{1,1},{17,13},{64,33}}){
   BufferedImage im=new BufferedImage(size[0],size[1],kind);
   for(int y=0;y<size[1];y++)for(int x=0;x<size[0];x++)im.setRGB(x,y,((x*23+y*11+31)&255)<<24|((x*41+y*17)&255)<<16|((x*3+y*53)&255)<<8|((x*37+y*7)&255));
   ByteArrayOutputStream out=new ByteArrayOutputStream();if(!ImageIO.write(im,"png",out))throw new AssertionError("writer missing");
   sample=out.toByteArray();BufferedImage got=decode(sample);
   if(got.getWidth()!=size[0]||got.getHeight()!=size[1]||!pixels(im).equals(pixels(got)))throw new AssertionError("pixel mismatch type "+kind+" "+Arrays.toString(size));
   System.out.println("PASS "+kind+" "+Arrays.toString(size)+" "+pixels(got));
  }
  for(int n:new int[]{0,1,7,8,12,16,24}){
   try { decode(Arrays.copyOf(sample,n)); throw new AssertionError("truncated header accepted "+n); }
   catch(IOException expected){System.out.println("REJECT "+n+" "+expected.getClass().getName());}
  }
  byte[] corrupt=sample.clone();corrupt[0]=0;
  try { decode(corrupt); throw new AssertionError("bad signature accepted"); }catch(IOException expected){System.out.println("REJECT bad-signature "+expected.getClass().getName());}
  System.out.println("PNG_PROBE_PASS");
 }
}
