import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import iped.parsers.bittorrent.TorrentFileParser;

public class TorrentRawInfoHashProbe {
    static final String BODY="6:lengthi16e4:name12:evidence.txt12:piece lengthi16e6:pieces20:abcdefghijklmnopqrst";
    static final String INFO="d"+BODY+"e";
    static int passed,failed;
    static byte[] ascii(String s){return s.getBytes(StandardCharsets.US_ASCII);}
    static String hash(String s) throws Exception {return HexFormat.of().withUpperCase().formatHex(MessageDigest.getInstance("SHA-1").digest(ascii(s)));}
    static class Fragmented extends FilterInputStream {
        final int max; Fragmented(String s,int n){super(new ByteArrayInputStream(ascii(s)));max=n;}
        @Override public int read(byte[] b,int o,int l)throws IOException{return super.read(b,o,Math.min(l,max));}
    }
    static void probe(String label,String data,String rawInfo,int fragment,boolean incomplete) {
        try {
            var m=new Metadata(); var out=new BodyContentHandler(-1);
            new TorrentFileParser().parse(new Fragmented(data,fragment),out,m,new ParseContext());
            String found=m.get(TorrentFileParser.TORRENT_INFO_HASH);
            String expected=rawInfo==null?null:hash(rawInfo);
            if(!java.util.Objects.equals(expected,found))throw new AssertionError("expected="+expected+" actual="+found);
            if(!out.toString().contains("evidence.txt"))throw new AssertionError("lost filename");
            if(("true".equals(m.get("incompleteTorrent")))!=incomplete)throw new AssertionError("incorrect incomplete flag");
            if(expected!=null&&!out.toString().contains(expected))throw new AssertionError("hash not in report");
            passed++;System.out.println(label+" PASS");
        }catch(Exception|AssertionError e){failed++;System.out.println(label+" FAIL "+e);}
    }
    public static void main(String[] args) {
        System.out.println("Parser origin "+TorrentFileParser.class.getProtectionDomain().getCodeSource().getLocation());
        for(int chunk:new int[]{1,3,Integer.MAX_VALUE})probe("canonical "+chunk,"d4:info"+INFO+"e",INFO,chunk,false);
        String noncanonical="d4:name12:evidence.txt6:lengthi16e12:piece lengthi16e6:pieces20:abcdefghijklmnopqrste";
        for(int chunk:new int[]{1,7,Integer.MAX_VALUE})probe("unsorted raw "+chunk,"d4:info"+noncanonical+"e",noncanonical,chunk,false);
        String leading="d"+BODY.replace("i16e","i016e")+"e";
        probe("leading zeros","d4:info"+leading+"e",leading,2,false);
        probe("complete inner outer EOF","d4:info"+INFO,INFO,3,true);
        probe("complete inner malformed trailer","d4:info"+INFO+"1:zxe",INFO,3,true);
        probe("inner EOF","d4:info"+"d"+BODY,null,2,true);
        probe("partial pieces","d4:info"+"d"+BODY.substring(0,BODY.length()-4),null,1,true);
        probe("duplicate info","d4:info"+INFO+"4:info"+INFO+"e",null,7,false);
        probe("duplicate info partial","d4:info"+INFO+"4:info"+"d"+BODY,null,7,true);
        probe("nested unrelated info","d1:ad4:info"+INFO+"e4:info"+leading+"e",leading,4,false);
        System.out.println("passed="+passed+" failed="+failed);
        if(failed!=0)System.exit(1);
    }
}
