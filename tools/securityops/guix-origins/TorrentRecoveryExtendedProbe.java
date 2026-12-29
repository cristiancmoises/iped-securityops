import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import iped.parsers.bittorrent.BencodedIncompleteInputStream;
import iped.parsers.bittorrent.TorrentFileParser;
public class TorrentRecoveryExtendedProbe {
    interface Check { void run() throws Exception; }
    static int passed,failed;
    static byte[] ascii(String s){return s.getBytes(StandardCharsets.US_ASCII);}
    static class Fragmented extends FilterInputStream {
        final int chunk;
        Fragmented(byte[] data,int chunk){super(new ByteArrayInputStream(data));this.chunk=chunk;}
        @Override public int read(byte[] b,int off,int len)throws IOException{return super.read(b,off,Math.min(len,chunk));}
    }
    static void probe(String name,Check action) {
        try {action.run();System.out.println(name+" PASS");passed++;}
        catch(Exception|AssertionError e){System.out.println(name+" FAIL "+e.getClass().getSimpleName()+": "+e.getMessage());failed++;}
    }
    static void require(boolean c,String desc){if(!c) throw new AssertionError(desc);}
    public static void main(String[] args) {
        System.out.println("Reader source "+BencodedIncompleteInputStream.class.getProtectionDomain().getCodeSource().getLocation());
        for(int chunk:new int[]{1,2,3,7,11,20,Integer.MAX_VALUE}) {
            probe("string "+chunk,()->{
                var stream=new BencodedIncompleteInputStream(new Fragmented(ascii("12:evidence.txt"),chunk),StandardCharsets.UTF_8,true);
                require(Arrays.equals(ascii("evidence.txt"),stream.readStringBytes().array()),"payload differs");
                require(!stream.isIncomplete(),"valid marked incomplete");
            });
            probe("torrent "+chunk,()->{
                String torrent="d4:infod6:lengthi16e4:name12:evidence.txt12:piece lengthi16e6:pieces20:abcdefghijklmnopqrstee";
                var meta=new Metadata();var out=new BodyContentHandler(-1);
                new TorrentFileParser().parse(new Fragmented(ascii(torrent),chunk),out,meta,new ParseContext());
                require(out.toString().contains("evidence.txt"),"missing filename");
                require(out.toString().toLowerCase(java.util.Locale.ROOT).contains("6162636465666768696a6b6c6d6e6f7071727374"),"missing piece");
                require(meta.get("incompleteTorrent")==null,"valid marked incomplete");
            });
        }
        for(String data:new String[]{"5:ab","5:","0:"}) {
            for(int chunk:new int[]{1,2,Integer.MAX_VALUE}) probe("partial "+data+" "+chunk,()->{
                var stream=new BencodedIncompleteInputStream(new Fragmented(ascii(data),chunk),StandardCharsets.UTF_8,true);
                require(Arrays.equals(ascii(data.substring(2)),stream.readStringBytes().array()),"partial payload differs");
                require(stream.isIncomplete()==!data.equals("0:"),"incorrect incomplete flag");
            });
        }
        for(String data:new String[]{"5:abcde","5:ab","5:"}) probe("zero bulk read "+data,()->{
            var fragmented=new FilterInputStream(new ByteArrayInputStream(ascii(data))) {
                boolean first=true;
                @Override public int read(byte[] b,int off,int len)throws IOException {
                    if(first && len>0){first=false;return 0;}
                    return super.read(b,off,len);
                }
            };
            var stream=new BencodedIncompleteInputStream(fragmented,StandardCharsets.UTF_8,true);
            require(Arrays.equals(ascii(data.substring(2)),stream.readStringBytes().array()),"payload differs after zero return");
            require(stream.isIncomplete()==(data.length()<7),"incorrect incomplete flag");
        });
        System.out.println("passed="+passed+" failed="+failed);
        if(failed!=0) System.exit(1);
    }
}
