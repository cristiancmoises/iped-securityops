import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import iped.parsers.bittorrent.TorrentFileParser;
import iped.parsers.util.IgnoreCorruptedCarved;
import com.dampcake.bencode.BencodeInputStream;
public class TorrentStrictProbe {
    private static final byte[] INFO = "d6:lengthi16e4:name12:evidence.txt12:piece lengthi16e6:pieces20:abcdefghijklmnopqrste".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] VALID = ("d4:info"+new String(INFO,StandardCharsets.US_ASCII)+"e").getBytes(StandardCharsets.US_ASCII);
    private static class ShortRead extends FilterInputStream {
        final int max;
        ShortRead(byte[] b, int max) {super(new ByteArrayInputStream(b));this.max=max;}
        @Override public int read(byte[] b,int off,int len) throws IOException {return super.read(b,off,Math.min(max,len));}
    }
    static void check(byte[] bytes,int fragment,boolean strict) throws Exception {
        Metadata metadata = new Metadata(); ParseContext context = new ParseContext();
        if(strict) context.set(IgnoreCorruptedCarved.class,new IgnoreCorruptedCarved());
        BodyContentHandler out = new BodyContentHandler(-1);
        new TorrentFileParser().parse(new ShortRead(bytes,fragment),out,metadata,context);
        String hash=HexFormat.of().withUpperCase().formatHex(MessageDigest.getInstance("SHA-1").digest(INFO));
        String output=out.toString();
        if(!output.contains("evidence.txt") || !output.contains(hash) || !output.toLowerCase(java.util.Locale.ROOT).contains("6162636465666768696a6b6c6d6e6f7071727374")) throw new AssertionError("metadata or pieces differ");
    }
    public static void main(String[] args) throws Exception {
        System.out.println("Bencode source: "+BencodeInputStream.class.getProtectionDomain().getCodeSource().getLocation());
        int passed=0,failed=0;
        for(int fragment:new int[]{Integer.MAX_VALUE,1,2,3,7,11,20}) {
            try {check(VALID,fragment,true);System.out.println("strict "+fragment+" PASS");passed++;}
            catch(Exception|AssertionError e){System.out.println("strict "+fragment+" FAIL "+e.getClass().getSimpleName());failed++;}
        }
        try {check(VALID,Integer.MAX_VALUE,false);System.out.println("recovery normal PASS");passed++;} catch(Exception|AssertionError e){System.out.println("recovery normal FAIL "+e.getClass().getSimpleName());failed++;}
        for(int cut:new int[]{3,5,12,22}) {
            try {check(Arrays.copyOf(VALID,VALID.length-cut),Integer.MAX_VALUE,true);System.out.println("truncated "+cut+" FAIL accepted");failed++;}
            catch(org.apache.tika.exception.TikaException expected){System.out.println("truncated "+cut+" PASS rejected");passed++;}
            catch(Exception|AssertionError e){System.out.println("truncated "+cut+" FAIL unexpected "+e.getClass().getSimpleName());failed++;}
        }
        System.out.println("passed="+passed+" failed="+failed);
        if(failed!=0) System.exit(1);
    }
}
