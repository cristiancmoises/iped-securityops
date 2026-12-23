import java.nio.file.Path;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.sf.oereader.OEData;
import net.sf.oereader.OEMessage;
public final class VerifyDbxSegments {
    private interface Check { void run() throws Exception; }
    private static final class StrictData extends OEData {
        StrictData(File f) throws IOException { super(f); }
        @Override public byte get(int i) {
            if (i < 0 || (long)i >= length) throw new AssertionError("read outside file");
            return super.get(i);
        }
        @Override public byte[] get(int off, int len) {
            if (off < 0 || len < 0 || (long)off+len > length) throw new AssertionError("read outside file");
            return super.get(off,len);
        }
    }
    private static String read(Path filename, int offset) throws Exception {
        OEData d=new StrictData(filename.toFile());
        try { return new String(new OEMessage(d,offset).bytes.toByteArray(),StandardCharsets.US_ASCII); }
        finally { d.close(); }
    }
    private static void reject(Check c) throws Exception {
        try { c.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("expected invalid segment rejection");
    }
    public static void main(String[] args) throws Exception {
        Path p=Path.of(args[0]);
        if (!"hello".equals(read(p.resolve("single"),8)) || !"hello world".equals(read(p.resolve("chain"),8)))
            throw new AssertionError("valid chain changed");
        reject(()->read(p.resolve("single"),-1));
        reject(()->read(p.resolve("short-next"),8));
        reject(()->read(p.resolve("invalid-length"),8));
        reject(()->read(p.resolve("cycle"),8));
        System.out.println("DBX_SEGMENT_BOUNDS_PASS");
    }
}
