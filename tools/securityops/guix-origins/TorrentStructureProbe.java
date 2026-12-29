import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.nio.ByteBuffer;
import iped.parsers.bittorrent.BencodedIncompleteInputStream;
import iped.parsers.bittorrent.TorrentFileParser;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;

public class TorrentStructureProbe {
    interface Check { void run() throws Exception; }
    static int passed, failed;
    static ByteArrayInputStream input(String s) {
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.US_ASCII));
    }
    static void check(String label, Check c) {
        try { c.run(); passed++; System.out.println(label+" PASS"); }
        catch (Exception | AssertionError e) { failed++; System.out.println(label+" FAIL "+e); }
    }
    static void require(boolean c, String message) { if(!c) throw new AssertionError(message); }
    static void record(String label, String value, boolean incomplete) {
        check(label, () -> {
            var r = new BencodedIncompleteInputStream(input(value), StandardCharsets.UTF_8, true);
            var map = r.readDictionary();
            require(r.isIncomplete() == incomplete, "incorrect incomplete flag");
            require(map.get("a") instanceof ByteBuffer, "lost recovered prefix");
            require(java.util.Arrays.equals(((ByteBuffer)map.get("a")).array(), new byte[]{'x'}), "changed recovered prefix");
        });
    }
    static void parse(String name, String data, boolean incomplete) {
        check(name, () -> {
            var metadata = new Metadata();
            var handler = new BodyContentHandler(-1);
            new TorrentFileParser().parse(input(data), handler, metadata, new ParseContext());
            require(("true".equals(metadata.get("incompleteTorrent"))) == incomplete, "incorrect parser incomplete metadata");
            require(handler.toString().contains("evidence.txt"), "lost recovered filename");
        });
    }
    public static void main(String[] args) {
        System.out.println("Reader origin "+BencodedIncompleteInputStream.class.getProtectionDomain().getCodeSource().getLocation());
        record("valid", "d1:a1:xe", false);
        record("valid nested", "d1:a1:x1:bd1:c1:yee", false);
        record("valid list", "d1:a1:x1:bli1e1:yee", false);
        record("outer EOF", "d1:a1:x", true);
        record("nested EOF", "d1:a1:x1:bd1:c1:y", true);
        record("outer EOF after complete child", "d1:a1:x1:bd1:c1:ye", true);
        record("list EOF", "d1:a1:x1:bli1e", true);
        record("number EOF", "d1:a1:x1:bi12", true);
        record("missing value", "d1:a1:x1:b", true);
        record("unknown value", "d1:a1:x1:bxe", true);
        record("truncated key", "d1:a1:x3:b", true);
        record("truncated payload", "d1:a1:x1:b4:xy", true);
        final String info="d4:infod6:lengthi16e4:name12:evidence.txt12:piece lengthi16e6:pieces20:abcdefghijklmnopqrst";
        parse("torrent complete",info+"ee",false);
        parse("torrent missing outer terminator",info+"e",true);
        parse("torrent missing both terminators",info,true);
        parse("torrent malformed trailing value",info+"e1:bxe",true);
        System.out.println("passed="+passed+" failed="+failed);
        if(failed!=0) System.exit(1);
    }
}
