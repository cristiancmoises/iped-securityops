import java.io.*;
import java.nio.file.*;
import net.sf.oereader.*;

public final class VerifyDbxIndexed {
    interface Check { void run() throws Exception; }
    static void reject(Check c) throws Exception {
        try { c.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("invalid indexed object was not rejected");
    }
    static void read(Path f, int offset, int count) throws Exception {
        OEData d = new OEData(f.toFile());
        try {
            OEIndexedInfo i = new OEIndexedInfo(d, offset);
            if(i.entries != count) throw new AssertionError("entry count changed");
        } finally {d.close();}
    }
    public static void main(String[] args) throws Exception {
        Path p = Path.of(args[0]);
        read(p.resolve("valid"), 0, 1);
        reject(() -> read(p.resolve("valid"),-1,1));
        reject(() -> read(p.resolve("short-header"),0,0));
        reject(() -> read(p.resolve("short-table"),0,1));
        read(p.resolve("unsigned"),0,128);
        System.out.println("DBX_INDEXED_ADMISSION_PASS");
    }
}
