import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import net.sf.oereader.OEBase;
import net.sf.oereader.OEData;

public final class VerifyDbxMetadata extends OEBase {
    private static final class StrictData extends OEData {
        StrictData(File f) throws IOException { super(f); }
        @Override public byte get(int i) {
            if (i < 0 || i >= length) throw new AssertionError("read outside file");
            return super.get(i);
        }
    }
    private interface Check { void run() throws Exception; }
    private static void reject(Check c) throws Exception {
        try { c.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("expected a bounded metadata rejection");
    }
    private void check(Path root) throws Exception {
        var a = new StrictData(root.resolve("terminated").toFile());
        var b = new StrictData(root.resolve("cp1252").toFile());
        var e = new StrictData(root.resolve("empty").toFile());
        var u = new StrictData(root.resolve("unterminated").toFile());
        var l = new StrictData(root.resolve("over-limit").toFile());
        try {
            if (!"ABC".equals(toString(a, 0)) || !"ABC".equals(toString2(a, 0)) ||
                !"€".equals(toString2(b, 0)) || !"".equals(toString(e, 0)) || !"".equals(toString2(e, 0)))
                throw new AssertionError("valid metadata changed");
            reject(() -> toString(a,-1));
            reject(() -> toString2(a,4));
            reject(() -> toString(u,0));
            reject(() -> toString2(u,0));
            reject(() -> toString2(l,0));
            System.out.println("DBX_METADATA_BOUNDS_PASS");
        } finally { a.close(); b.close(); e.close(); u.close(); l.close(); }
    }
    public static void main(String[] args) throws Exception { new VerifyDbxMetadata().check(Path.of(args[0])); }
}
