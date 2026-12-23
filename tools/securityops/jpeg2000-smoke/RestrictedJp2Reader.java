import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.imageio.*;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.spi.ImageReaderSpi;
import javax.imageio.stream.ImageInputStream;

/** Experimental test-only provider. Strict single-tile sRGB JP2, no raw J2K,
 * profiles/alpha/palettes or arbitrary component layouts. Not installed globally. */
public final class RestrictedJp2Reader extends ImageReader {
    static final int MAX_INPUT = 8 * 1024 * 1024;
    static final int MAX_PIXELS = 4 * 1024 * 1024;
    private final Path decoder, work;
    private byte[] encoded;
    private int width, height;
    private RestrictedJp2Reader(Spi spi) { super(spi); decoder=spi.decoder; work=spi.work; }
    public static final class Spi extends ImageReaderSpi {
        final Path decoder, work;
        public Spi(Path decoder, Path work) {
            super("Security Ops", "experimental", new String[]{"JPEG2000"},
                  new String[]{"jp2"}, new String[]{"image/jp2"},
                  RestrictedJp2Reader.class.getName(), new Class[]{ImageInputStream.class},
                  null,false,null,null,null,null,false,null,null,null,null);
            if (!decoder.isAbsolute() || !work.isAbsolute()) throw new IllegalArgumentException("Absolute paths required");
            this.decoder=decoder; this.work=work;
        }
        public boolean canDecodeInput(Object in) throws IOException {
            if (!(in instanceof ImageInputStream)) return false;
            ImageInputStream s=(ImageInputStream)in;
            long pos=s.getStreamPosition();
            try { byte[] sig=new byte[12]; s.readFully(sig); return Arrays.equals(sig,SIG); }
            catch(EOFException e) { return false; }
            finally { s.seek(pos); }
        }
        public ImageReader createReaderInstance(Object extension) { return new RestrictedJp2Reader(this); }
        public String getDescription(Locale locale) { return "Restricted JP2 test reader"; }
    }
    private static final byte[] SIG={0,0,0,12,106,80,32,32,13,10,(byte)135,10};
    @Override public void setInput(Object value, boolean seekForwardOnly, boolean ignoreMetadata) {
        super.setInput(value,seekForwardOnly,ignoreMetadata); encoded=null; width=height=0;
    }
    private static void require(boolean condition, String message) throws IOException {
        if (!condition) throw new IOException("Unsupported JP2: "+message);
    }
    private static int i32(byte[] b,int p) { return ByteBuffer.wrap(b,p,4).getInt(); }
    private static int u16(byte[] b,int p) { return ((b[p]&255)<<8)|(b[p+1]&255); }
    private static String four(byte[] b,int p) { return new String(b,p,4,StandardCharsets.US_ASCII); }
    private static int boxEnd(byte[] b,int p,int end) throws IOException {
        require(end-p>=8,"short box"); int size=i32(b,p);
        require(size>=8 && size<=end-p,"box size"); return p+size;
    }
    private void load() throws IOException {
        if(encoded!=null)return;
        require(input instanceof ImageInputStream,"missing stream");
        ImageInputStream s=(ImageInputStream)input;
        ByteArrayOutputStream buf=new ByteArrayOutputStream(); byte[] block=new byte[8192];
        for(int n;(n=s.read(block))!=-1;) {
            require(n>0 && buf.size()<=MAX_INPUT-n,"input limit"); buf.write(block,0,n);
        }
        byte[] b=buf.toByteArray();
        require(b.length>=12 && Arrays.equals(Arrays.copyOf(b,12),SIG),"signature");
        int p=12, q=boxEnd(b,p,b.length);
        require(four(b,p+4).equals("ftyp") && q-p==20 &&
                four(b,p+8).equals("jp2 ") && four(b,p+16).equals("jp2 "),"file type");
        p=q; q=boxEnd(b,p,b.length);
        require(four(b,p+4).equals("jp2h"),"header");
        int h=p+8, e=boxEnd(b,h,q);
        require(four(b,h+4).equals("ihdr") && e-h==22,"image header");
        int ht=i32(b,h+8), wt=i32(b,h+12);
        require(wt>0 && ht>0 && (long)wt*ht<=MAX_PIXELS,"pixel limit");
        require(u16(b,h+16)==3 && b[h+18]==7 && b[h+19]==7 &&
                b[h+20]==0 && b[h+21]==0,"component encoding");
        h=e; e=boxEnd(b,h,q);
        require(four(b,h+4).equals("colr") && e-h==15 && b[h+8]==1 &&
                b[h+9]==0 && b[h+10]==0 && i32(b,h+11)==16 && e==q,"sRGB only");
        p=q; q=boxEnd(b,p,b.length);
        require(four(b,p+4).equals("jp2c") && q==b.length,"single codestream");
        int c=p+8;
        require(q-c>=53 && u16(b,c)==0xff4f && u16(b,c+2)==0xff51 &&
                u16(b,c+4)==47 && u16(b,c+6)==0,"SIZ");
        require(i32(b,c+8)==wt && i32(b,c+12)==ht && i32(b,c+16)==0 &&
                i32(b,c+20)==0 && i32(b,c+24)==wt && i32(b,c+28)==ht &&
                i32(b,c+32)==0 && i32(b,c+36)==0 && u16(b,c+40)==3,"dimensions/tile");
        for(int k=42;k<51;k+=3) require(b[c+k]==7 && b[c+k+1]==1 && b[c+k+2]==1,"8-bit full samples");
        require(u16(b,q-2)==0xffd9,"end marker");
        width=wt; height=ht; encoded=b;
    }
    private void index(int i) { if(i!=0) throw new IndexOutOfBoundsException(); }
    public int getNumImages(boolean allowSearch) { return 1; }
    public int getWidth(int i)throws IOException { index(i);load();return width; }
    public int getHeight(int i)throws IOException { index(i);load();return height; }
    public Iterator<ImageTypeSpecifier> getImageTypes(int i)throws IOException {
        index(i);load();return Collections.singleton(ImageTypeSpecifier.createFromBufferedImageType(BufferedImage.TYPE_INT_RGB)).iterator();
    }
    public IIOMetadata getStreamMetadata(){return null;}
    public IIOMetadata getImageMetadata(int i){index(i);return null;}
    public boolean canReadRaster(){return true;}
    public Raster readRaster(int i,ImageReadParam param)throws IOException{return read(i,param).getRaster();}
    public BufferedImage read(int i,ImageReadParam param)throws IOException {
        index(i);load();
        ImageReadParam rp=param==null?getDefaultReadParam():param;
        require(rp.getDestination()==null && rp.getDestinationType()==null &&
                rp.getSourceBands()==null && rp.getDestinationBands()==null &&
                rp.getDestinationOffset().x==0 && rp.getDestinationOffset().y==0,"destination/bands");
        Rectangle src=new Rectangle(),dst=new Rectangle();
        computeRegions(rp,width,height,null,src,dst);
        Path dir=Files.createTempDirectory(work,"restricted-jp2.");
        Path infile=dir.resolve("image.jp2"), outfile=dir.resolve("image.ppm");
        Files.write(infile,encoded,StandardOpenOption.CREATE_NEW);
        ProcessBuilder pb=new ProcessBuilder("/bin/prlimit","--as=536870912","--cpu=10",
                "--fsize=16777216","--nofile=32","--",decoder.toString(),
                "-i",infile.toString(),"-o",outfile.toString(),"-threads","1");
        pb.directory(dir.toFile()); pb.environment().clear(); pb.environment().put("LC_ALL","C");
        pb.redirectErrorStream(true); pb.redirectOutput(dir.resolve("decoder.log").toFile());
        Process process=pb.start();
        try {
            if(!process.waitFor(20,TimeUnit.SECONDS)) {
                process.destroyForcibly(); throw new IOException("Decoder timeout");
            }
            require(process.exitValue()==0,"decoder failure");
        } catch(InterruptedException ex) {
            process.destroyForcibly(); Thread.currentThread().interrupt(); throw new IOException(ex);
        }
        byte[] header=("P6\n# OpenJPEG-2.5.4\n"+width+" "+height+"\n255\n").getBytes(StandardCharsets.US_ASCII);
        require(Files.size(outfile)==header.length+3L*width*height,"decoded output length");
        byte[] pixels=Files.readAllBytes(outfile);
        require(Arrays.equals(Arrays.copyOf(pixels,header.length),header),"decoded output header");
        BufferedImage image=new BufferedImage(dst.width,dst.height,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<dst.height;y++)for(int x=0;x<dst.width;x++){
            int pos=header.length+3*((src.y+y*rp.getSourceYSubsampling())*width+src.x+x*rp.getSourceXSubsampling());
            image.setRGB(x,y,0xff000000|((pixels[pos]&255)<<16)|((pixels[pos+1]&255)<<8)|(pixels[pos+2]&255));
        }
        return image;
    }
}
